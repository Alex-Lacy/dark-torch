package darktorch.garden.goat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

/** Every goat there is, saved with the world. Which of them can be seen just now is {@link Views}, and isn't saved. */
public final class Fold extends SavedData {
    private final Map<UUID, GoatRecord> goats = new LinkedHashMap<>();
    final Views views = new Views(this);
    /** Whoever is owed a red thread, because their post was undone while they were away. */
    final java.util.Set<UUID> owed = new java.util.HashSet<>();

    /** The tricks that each owner's goats know, one bit to a {@link Flourish}. */
    private final Map<UUID, Integer> tricks = new LinkedHashMap<>();

    static final Codec<Fold> CODEC = RecordCodecBuilder.create(i -> i.group(GoatRecord.CODEC.listOf().fieldOf("goats").forGetter(f -> List.copyOf(f.goats.values())),
            UUIDUtil.STRING_CODEC.listOf().optionalFieldOf("owed", List.of()).forGetter(f -> List.copyOf(f.owed)),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT).optionalFieldOf("tricks", Map.of()).forGetter(f -> Map.copyOf(f.tricks))).apply(i, (saved, owed, tricks) -> {
        Fold f = new Fold();
        for (GoatRecord g : saved) f.goats.put(g.id, g);
        f.owed.addAll(owed);
        f.tricks.putAll(tricks);
        return f;
    }));

    static final SavedDataType<Fold> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_goat_fold"), Fold::new, CODEC);

    public static Fold of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public Collection<GoatRecord> goats() {
        return List.copyOf(goats.values());
    }

    public List<GoatRecord> of(UUID owner) {
        return goats.values().stream().filter(g -> !g.old && g.owner.equals(owner)).toList();
    }

    public @Nullable GoatRecord get(UUID id) {
        return goats.get(id);
    }

    public void add(GoatRecord g) {
        goats.put(g.id, g);
        setDirty();
    }

    /** A new kid for somebody, waiting for them at a spot with no post yet. The page and the first lick are what end its waiting (`waits = null`). */
    public GoatRecord arrive(ServerPlayer owner, BlockPos at) {
        GoatRecord g = blank(owner);
        g.name = named(owner.getUUID());
        g.waits = GlobalPos.of(owner.level().dimension(), at);
        add(g);
        return g;
    }

    /** What somebody's next goat is called until they say otherwise. */
    String named(UUID owner) {
        return "Goat " + (of(owner).size() + 1);
    }

    /** A kid with nothing on it yet, not kept until it's added. Its blanket is three colours of its owner's own until they're read from the skin. */
    static GoatRecord blank(ServerPlayer owner) {
        int h = owner.getUUID().hashCode();
        return new GoatRecord(UUID.randomUUID(), owner.getUUID(), owner.getGameProfile().name(), "Goat", null, new int[] {h & 0xFFFFFF, h * 31 & 0xFFFFFF, h * 961 & 0xFFFFFF});
    }

    /** What a goat may do on its hops: whatever its owner has been taught, or an old one's own. */
    List<Flourish> tricks(GoatRecord g) {
        if (g.old) return Flourish.of(g.floor) instanceof Flourish f ? List.of(f) : List.of();
        int known = tricks.getOrDefault(g.owner, 0);
        return known == 0 ? List.of() : java.util.Arrays.stream(Flourish.values()).filter(f -> (known >> f.ordinal() & 1) != 0).toList();
    }

    void learns(UUID owner, Flourish f) {
        tricks.merge(owner, 1 << f.ordinal(), (a, b) -> a | b);
        setDirty();
    }

    /** Only for tests: a goat is never lost in play. */
    void forget(UUID id) {
        goats.remove(id);
        setDirty();
    }

    /** It goes to live on a floor of the Abyss. */
    public void send(GoatRecord g, int floor) {
        g.floor = floor;
        g.went = true;
        views.gone(g.id);
        setDirty();
    }

    /** It comes home, wherever it was. */
    public void call(GoatRecord g) {
        g.floor = GoatRecord.HOME;
        g.beaded();
        views.gone(g.id);
        setDirty();
    }
}
