package darktorch.garden.dim;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

/**
 * The record of every household and every nook (the Dark Room spec, section 12), saved with the world. Bodies come and
 * go; this is what a Dim is. What isn't saved (checks waiting, bodies, timers) hangs here too, so it goes with the server.
 */
public final class Roost extends SavedData {
    private final Map<UUID, Household> households = new HashMap<>();
    final List<Nook> nooks = new ArrayList<>();
    private long made;
    /** Households that couldn't be read, written back as they were. */
    private final List<CompoundTag> unread = new ArrayList<>();

    /** The lights in windows that have been drunk from, or drunk dark ({@link Drinking}). */
    final Map<ResourceKey<Level>, Map<BlockPos, Drinking.Light>> lights = new HashMap<>();

    /** Counts up with every light put in to be drunk. */
    long poured;

    // Not saved.
    /** The lights that are in no registered window just now, as of this tick. */
    final Map<ResourceKey<Level>, List<BlockPos>> loose = new HashMap<>();
    /** What draws the four odd ones here, once somebody has asked ({@link Oddities}). */
    @Nullable List<Oddities.Odd> odd;
    private final Map<ResourceKey<Level>, Long2ObjectOpenHashMap<List<Nook>>> watched = new HashMap<>();
    /** Who set down the last piece of a window that isn't registered yet, by the first of its cells. */
    final Map<ResourceKey<Level>, Map<BlockPos, UUID>> finished = new HashMap<>();
    /** Places to look at again soon, by level and position. */
    final Map<ResourceKey<Level>, Map<BlockPos, Nooks.Look>> looks = new LinkedHashMap<>();
    final List<Nooks.Later> later = new ArrayList<>();
    /** The last torch or lantern somebody set down by hand ({@link Show}). */
    Show.@Nullable SetDown setDown;
    /** First-night meetings going on, by player. */
    final Map<UUID, FirstNight> meetings = new HashMap<>();

    static final Codec<Roost> CODEC = CompoundTag.CODEC.xmap(Roost::load, Roost::save);
    private static final SavedDataType<Roost> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_dim_roost"), Roost::new, CODEC);

    public static Roost of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    /** A player's household, new and empty if they have none yet. */
    public Household household(UUID owner) {
        return households.computeIfAbsent(owner, id -> {
            setDirty();
            return new Household(id);
        });
    }

    /** A player's household, or null if they have none yet. */
    @Nullable Household known(UUID owner) {
        return households.get(owner);
    }

    /** Adds a nook that has just come to life. */
    Nook add(ResourceKey<Level> level, Nook.Shape shape, UUID owner) {
        Nook n = new Nook(level, owner, ++made);
        n.shape(shape);
        nooks.add(n);
        reindex();
        return n;
    }

    void drop(Nook n) {
        nooks.remove(n);
        reindex();
    }

    /** Works out again which nooks each block belongs to: their cells, and everything touching one. */
    void reindex() {
        watched.clear();
        for (Nook n : nooks) {
            var map = watched.computeIfAbsent(n.level, k -> new Long2ObjectOpenHashMap<>());
            for (BlockPos c : n.cells()) {
                watch(map, c, n);
                for (Direction d : Direction.values()) watch(map, c.relative(d), n);
            }
        }
        setDirty();
    }

    private static void watch(Long2ObjectOpenHashMap<List<Nook>> map, BlockPos pos, Nook n) {
        List<Nook> at = map.computeIfAbsent(pos.asLong(), k -> new ArrayList<>(1));
        if (!at.contains(n)) at.add(n);
    }

    /** The nooks this block is part of or touches. */
    List<Nook> touching(ResourceKey<Level> level, BlockPos pos) {
        var map = watched.get(level);
        List<Nook> at = map == null ? null : map.get(pos.asLong());
        return at == null ? List.of() : at;
    }

    /** The nook with this cell, or null. */
    @Nullable Nook withCell(ResourceKey<Level> level, BlockPos cell) {
        for (Nook n : touching(level, cell)) if (n.cells().contains(cell)) return n;
        return null;
    }

    public List<Nook> nooksOf(UUID owner) {
        List<Nook> out = new ArrayList<>();
        for (Nook n : nooks) if (n.owner.equals(owner)) out.add(n);
        return out;
    }

    CompoundTag save() {
        CompoundTag t = new CompoundTag();
        ListTag homes = new ListTag();
        for (Household h : households.values()) homes.add(h.save());
        for (CompoundTag u : unread) homes.add(u.copy());
        t.put("households", homes);
        ListTag places = new ListTag();
        for (Nook n : nooks) places.add(n.save());
        t.put("nooks", places);
        t.putLong("made", made);
        t.put("lights", Drinking.save(this));
        return t;
    }

    static Roost load(CompoundTag t) {
        Roost r = new Roost();
        ListTag homes = t.getListOrEmpty("households");
        for (int i = 0; i < homes.size(); i++) {
            CompoundTag saved = homes.getCompoundOrEmpty(i);
            if (saved.isEmpty()) continue;
            Household h = null;
            // One household that can't be read must not take the others with it: a record that throws is saved over, empty.
            try {
                h = Household.load(saved);
            } catch (RuntimeException e) {
                DarkTorchMod.LOGGER.warn("A household of Dims can't be read", e);
            }
            if (h != null) r.households.putIfAbsent(h.owner, h);
            else r.unread.add(saved);
        }
        ListTag places = t.getListOrEmpty("nooks");
        for (int i = 0; i < places.size(); i++) {
            Nook n = null;
            try {
                n = Nook.load(places.getCompoundOrEmpty(i));
            } catch (RuntimeException e) {
                DarkTorchMod.LOGGER.warn("A nook can't be read", e);
            }
            // Touching its glass finds it again.
            if (n != null) r.nooks.add(n);
            else DarkTorchMod.LOGGER.warn("A nook is left out of the Dark Room's record; its Dims are safe in theirs");
        }
        for (Household h : r.households.values()) for (Resident who : h.each()) for (Nook n : r.nooks) {
            BlockPos home = BlockPos.of(who.wasAt);
            if (who.wasIn == n.number && who.out == Resident.Out.HOME && n.owner.equals(h.owner) && n.cells().contains(home)) Nooks.moveIn(who, n, home);
        }
        Drinking.load(r, t.getCompoundOrEmpty("lights"));
        r.made = t.getLongOr("made", r.nooks.size());
        r.reindex();
        r.setDirty(false);
        return r;
    }
}
