package darktorch.garden.dim;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.block.DarkSource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

/**
 * The household's own work (the Dark Room spec, section 16.3): an ordinary light put through the glass is drunk, sip by
 * sip, until it goes dark. It is a dark light only in that window: whatever way it leaves, it is the ordinary one again.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public final class Drinking {
    private Drinking() {}

    /** Off, ordinary lights are nothing to a window, as before; those already drunk become ordinary again. */
    public static final boolean ON = true;
    /** Sips in one light, and the time between those that one of them takes unasked, in ticks. */
    static final int SIPS = 12, EVERY = 200;
    /** From the last sip to the light going dark: the time its last stream takes. */
    static final int EMPTIES = 16;
    /** How long after what a player did the sips are, so that the answer to it is seen first. */
    static final int AFTER = 14;
    /** Nothing is drunk with the owner further away than this, in blocks; and how near anyone must be to hear how much is left. */
    static final double HOME = 32, TOLD = 48;
    /** How often every light is looked over, and how many times one may be found in no window before it is let go. */
    private static final int LOOKED_OVER = 20, LOST = 4;

    /** A light in a window's cell that has been drunk from, or drunk dark. */
    static final class Light {
        /** Sips left; at 0 it is dark, or about to be. */
        int left;
        // Not saved.
        long emptyAt;
        private int lost;

        Light(int left) {
            this.left = left;
        }
    }

    /** The dark block each ordinary light turns into. */
    private static volatile @Nullable Map<Block, Block> twins;

    private static Map<Block, Block> twins() {
        Map<Block, Block> t = twins;
        if (t != null) return t;
        t = new HashMap<>();
        for (var held : ModBlocks.BLOCKS.getEntries()) {
            Block b = held.get();
            // A redstone lamp gives no light by itself, so there would be nothing to drink.
            if (b instanceof DarkSource d && d.twin() != Blocks.REDSTONE_LAMP && !darktorch.block.Absorption.isAbyssal(b.defaultBlockState()) && Arrivals.family(d.twin()) != null) t.putIfAbsent(d.twin(), b);
        }
        return twins = t;
    }

    /** Whether this is an ordinary light the Dims could drink. */
    public static boolean ordinary(Block b) {
        return ON && twins().containsKey(b);
    }

    /** What an ordinary light is once it has been drunk, or null for anything else. */
    static @Nullable BlockState dark(BlockState s) {
        Block b = twins().get(s.getBlock());
        return b == null ? null : b.withPropertiesOf(s);
    }

    /** The ordinary light a dark one was, or null if it is no dark light that could have been drunk. */
    private static @Nullable BlockState was(BlockState s) {
        return s.getBlock() instanceof DarkSource d && twins().containsKey(d.twin()) ? d.twin().withPropertiesOf(s) : null;
    }

    // ---- The record ----

    private static Map<BlockPos, Light> lights(ServerLevel level) {
        return Roost.of(level.getServer()).lights.computeIfAbsent(level.dimension(), k -> new HashMap<>());
    }

    static @Nullable Light at(ServerLevel level, BlockPos pos) {
        var in = Roost.of(level.getServer()).lights.get(level.dimension());
        return in == null ? null : in.get(pos);
    }

    /** Whether what stands here is an ordinary light that has been drunk dark. */
    static boolean drunk(ServerLevel level, BlockPos pos) {
        Light l = at(level, pos);
        return l != null && l.left == 0 && was(level.getBlockState(pos)) != null;
    }

    /** What stands here is gone, or something else does now. */
    static void forget(ServerLevel level, BlockPos pos) {
        if (lights(level).remove(pos) != null) Roost.of(level.getServer()).setDirty();
    }

    static CompoundTag save(Roost roost) {
        CompoundTag t = new CompoundTag();
        roost.lights.forEach((level, in) -> {
            ListTag list = new ListTag();
            in.forEach((pos, l) -> {
                CompoundTag one = new CompoundTag();
                one.putLong("at", pos.asLong());
                one.putInt("left", l.left);
                list.add(one);
            });
            if (!list.isEmpty()) t.put(level.identifier().toString(), list);
        });
        return t;
    }

    static void load(Roost roost, CompoundTag t) {
        for (String where : t.keySet()) {
            Identifier id = Identifier.tryParse(where);
            if (id == null) continue;
            var in = roost.lights.computeIfAbsent(ResourceKey.create(Registries.DIMENSION, id), k -> new HashMap<>());
            ListTag list = t.getListOrEmpty(where);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag one = list.getCompoundOrEmpty(i);
                one.getLong("at").ifPresent(at -> in.put(BlockPos.of(at), new Light(Math.clamp(one.getIntOr("left", SIPS), 0, SIPS))));
            }
        }
    }

    // ---- In ----

    /** Whether an ordinary light may be put in a window: a live one, with somebody in it to drink. */
    static boolean takes(ServerLevel level, @Nullable Nook n) {
        return ON && n != null && n.live() && Roost.of(level.getServer()).household(n.owner).each().stream().anyMatch(r -> r.nook == n);
    }

    /** Finds the ordinary lights that stand lit in a window's cells and aren't known yet: they are full. */
    static void found(ServerLevel level, Nook n) {
        if (!ON) return;
        for (BlockPos c : n.cells()) {
            BlockState s = level.getBlockState(c);
            if (!ordinary(s.getBlock()) || s.getLightEmission(level, c) == 0) continue;
            Light l = at(level, c);
            if (l != null) continue;
            lights(level).put(c, new Light(SIPS));
            Roost.of(level.getServer()).setDirty();
            shows(level, n, c, SIPS, s);
        }
    }

    // ---- Sips ----

    /** The cells of the lights in a window with anything left in them. */
    private static List<BlockPos> full(ServerLevel level, Nook n) {
        List<BlockPos> out = new ArrayList<>();
        var in = Roost.of(level.getServer()).lights.get(level.dimension());
        if (in == null || in.isEmpty()) return out;
        for (BlockPos c : n.cells()) {
            Light l = in.get(c);
            if (l != null && l.left > 0 && level.isLoaded(c) && ordinary(level.getBlockState(c).getBlock())) out.add(c);
        }
        return out;
    }

    private static boolean home(ServerLevel level, Nook n) {
        Player owner = level.getPlayerByUUID(n.owner);
        return owner != null && n.distance(owner.position()) <= HOME;
    }

    /** Whoever lives in a window and is awake there. */
    private static List<Resident> drinkers(ServerLevel level, Nook n) {
        List<Resident> out = new ArrayList<>();
        for (Resident r : Roost.of(level.getServer()).household(n.owner).all())
            if (r.nook == n && r.body() != null && !r.body.is(Dim.OUTLINE) && !r.body.is(Dim.ASLEEP)) out.add(r);
        return out;
    }

    /** A Dim here has answered something a player did: everyone in the window takes a sip. */
    static void answered(ServerLevel level, Nook n) {
        if (!ON || !n.live() || full(level, n).isEmpty() || !home(level, n)) return;
        Nooks.later(level, AFTER, () -> {
            if (!n.live() || !Roost.of(level.getServer()).nooks.contains(n)) return;
            boolean heard = false;
            for (Resident r : drinkers(level, n)) heard |= sip(level, n, r, !heard);
        });
    }

    /** One Dim drinks from the nearest light with anything in it, the emptiest first of two as near. False if there is none. */
    private static boolean sip(ServerLevel level, Nook n, Resident r, boolean aloud) {
        BlockPos from = null;
        int best = Integer.MAX_VALUE;
        for (BlockPos c : full(level, n)) {
            int d = c.distManhattan(r.at) * (SIPS + 1) + at(level, c).left;
            if (d >= best) continue;
            best = d;
            from = c;
        }
        if (from == null) return false;
        Light l = at(level, from);
        BlockState s = level.getBlockState(from);
        long now = level.getGameTime();
        l.left--;
        if (l.left == 0) l.emptyAt = now + EMPTIES;
        Roost.of(level.getServer()).setDirty();
        DimNet.show(level, new DimNet.Fx(DimNet.Fx.TORCH_STREAM, from, n.front().get2DDataValue(), 0.5f, 0.5f, colour(s), r.body.getId()));
        if (l.left > 0) shows(level, n, from, l.left, s);
        if (aloud) Hands.sound(level, from, DimSounds.SIP.get(), 1.6f);
        // In a game, a show or the heap they have something else to do with themselves, and only the light is seen to go.
        int lands = r.body.hopping() ? r.body.hopTick() + r.body.hopLength() - r.body.now() : 0;
        BlockPos at = from;
        // Whoever is on the way to the glass presses its face to it first.
        if (lands > 0) Nooks.later(level, lands + AFTER, () -> swallows(level, n, r, at));
        else swallows(level, n, r, at);
        return true;
    }

    /** It turns to the light, and its belly swells and glows for a moment. */
    private static void swallows(ServerLevel level, Nook n, Resident r, BlockPos from) {
        if (n.held || n.show != null || n.heap != null || r.nook != n || r.body() == null || r.body.hopping()) return;
        long now = level.getGameTime();
        r.body.lookAt(from);
        r.body.act(Dim.DRINK, 0);
        r.body.bright(Nooks.FED);
        n.quietUntil = Math.max(n.quietUntil, now + 24);
        Nooks.later(level, 24, () -> {
            if (r.body() != null && !n.held && n.show == null) r.body.bright(Nooks.brightness(level, r));
        });
    }

    private static int colour(BlockState s) {
        Kind k = Arrivals.family(s.getBlock());
        return k == null ? Kind.STUB.tuft : k.tuft;
    }

    private static DimNet.Fx fx(Nook n, BlockPos cell, int left, BlockState s) {
        return new DimNet.Fx(DimNet.Fx.LEVEL, n.pane(cell), n.front().get2DDataValue(), 0.5f, 0.5f, colour(s), left);
    }

    private static void shows(ServerLevel level, Nook n, BlockPos cell, int left, BlockState s) {
        DimNet.show(level, fx(n, cell, left, s));
    }

    /** Called every ten ticks for a window: somebody new to it hears how much is left, and one of the residents may take a sip unasked. */
    static void think(ServerLevel level, Nook n) {
        if (!ON) return;
        List<BlockPos> full = full(level, n);
        if (full.isEmpty()) {
            n.told.clear();
            n.sipAt = 0;
            return;
        }
        n.told.removeIf(id -> level.getPlayerByUUID(id) == null);
        for (ServerPlayer p : level.players()) {
            // As DimNet.show: whoever is this near hears every change too.
            boolean near = p.blockPosition().closerThan(n.pane(n.cells().getFirst()), TOLD) && p.blockPosition().closerThan(n.pane(n.cells().getLast()), TOLD);
            if (!near) n.told.remove(p.getUUID());
            else if (n.told.add(p.getUUID()) && p.connection.hasChannel(DimNet.Fx.TYPE))
                for (BlockPos c : full) PacketDistributor.sendToPlayer(p, fx(n, c, at(level, c).left, level.getBlockState(c)));
        }
        long now = level.getGameTime();
        // Time with the owner away doesn't count.
        if (n.sipAt == 0 || !n.live() || !home(level, n)) n.sipAt = now + EVERY;
        if (now < n.sipAt) return;
        n.sipAt = now + EVERY;
        List<Resident> in = drinkers(level, n);
        if (!in.isEmpty()) sip(level, n, in.get(level.getRandom().nextInt(in.size())), true);
    }

    /** Called every tick: what has been drunk goes dark, and what is in no window any more is ordinary again. */
    static void tick(ServerLevel level, Roost roost) {
        var in = roost.lights.get(level.dimension());
        if (in == null || in.isEmpty()) return;
        long now = level.getGameTime();
        boolean over = now % LOOKED_OVER == 0;
        for (var e : List.copyOf(in.entrySet())) {
            BlockPos pos = e.getKey();
            Light l = e.getValue();
            if (!over && (l.left > 0 || now != l.emptyAt) || !level.isLoaded(pos)) continue;
            BlockState s = level.getBlockState(pos), was = was(s);
            Nook n = roost.withCell(level.dimension(), pos);
            if (!ordinary(s.getBlock()) && (l.left > 0 || was == null)) {
                forget(level, pos);
            } else if (n == null || !ON) {
                // A wall put up in the middle leaves a window without a record for a moment.
                if (ON && ++l.lost < LOST) continue;
                forget(level, pos);
                if (l.left == 0 && was != null) level.setBlock(pos, was, 3);
            } else {
                l.lost = 0;
                if (l.left == 0 && was == null && now >= l.emptyAt) pops(level, n, pos, s);
            }
        }
    }

    /** The last sip is taken: it goes dark where it stands, and from now on it draws its kind like any dark light. */
    private static void pops(ServerLevel level, Nook n, BlockPos pos, BlockState s) {
        level.setBlock(pos, dark(s), 3);
        shows(level, n, pos, 0, s);
        Hands.sound(level, pos, DimSounds.POP.get(), 1.4f);
        Nooks.changed(level, pos, n.owner);
    }

    // ---- Out ----

    /** The ordinary light that went in, as it is given back. */
    static ItemStack back(BlockState drunk) {
        BlockState was = was(drunk);
        ItemStack out = new ItemStack(was.getBlock());
        if (was.getBlock() instanceof CandleBlock) out.setCount(was.getValue(CandleBlock.CANDLES));
        return out;
    }

    /** Mined, or dropped because the floor went from under it: never a dark one. */
    @SubscribeEvent(priority = EventPriority.LOW)
    static void onDrops(BlockDropsEvent event) {
        ServerLevel level = event.getLevel();
        BlockPos pos = event.getPos();
        Light l = at(level, pos);
        if (l == null) return;
        boolean dark = l.left == 0 && was(event.getState()) != null;
        forget(level, pos);
        if (!dark || event.getDrops().isEmpty()) return;
        Vec3 at = event.getDrops().getFirst().position();
        event.getDrops().clear();
        ItemEntity one = new ItemEntity(level, at.x, at.y, at.z, back(event.getState()));
        one.setDefaultPickUpDelay();
        event.getDrops().add(one);
    }

    /** Something else has been set down there by hand, through an open wall. A candle added to a drunk one is no new light. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof ServerLevel level && at(level, event.getPos()) != null && !event.getPlacedBlock().is(event.getBlockSnapshot().getState().getBlock())) forget(level, event.getPos());
    }

    /** Whether a light is still in the record, as it is for a moment after its window has gone: nothing moves it or blows it up. */
    static boolean kept(ServerLevel level, BlockPos pos) {
        return at(level, pos) != null;
    }
}
