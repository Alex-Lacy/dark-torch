package darktorch.fight;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/** The ground a boss is fought on, as offsets from its place. It's put down a few hundred blocks at a time, and again whenever the boss comes back to it. */
public final class Arena {
    private static final int EACH_TICK = 500;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
    private boolean sparing;

    /** Leaves any chest that's already there where it is. */
    public Arena sparing() {
        sparing = true;
        return this;
    }

    public Arena set(int x, int y, int z, BlockState what) {
        blocks.put(new BlockPos(x, y, z), what);
        return this;
    }

    public Arena set(int x, int y, int z, Block what) {
        return set(x, y, z, what.defaultBlockState());
    }

    public Arena box(int x0, int y0, int z0, int x1, int y1, int z1, Block what) {
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) set(x, y, z, what);
        return this;
    }

    public boolean has(BlockPos offset) {
        return blocks.containsKey(offset);
    }

    public Map<BlockPos, BlockState> blocks() {
        return blocks;
    }

    /** All of it at once. */
    public void now(ServerLevel level, BlockPos at) {
        blocks.forEach((o, s) -> lays(level, at.offset(o), s));
    }

    /** One block of it, unless there's a chest there that it's to spare. */
    void lays(ServerLevel level, BlockPos p, BlockState s) {
        if (!sparing || !(level.getBlockEntity(p) instanceof net.minecraft.world.Container)) put(level, p, s);
    }

    private static void put(ServerLevel level, BlockPos p, BlockState s) {
        if (level.getBlockState(p) != s) level.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    // ---- A little at a time ----

    private static final class Work {
        final ArrayDeque<Map.Entry<BlockPos, BlockState>> left;
        final Arena of;
        final BlockPos at;
        final Runnable then;

        Work(Arena a, BlockPos at, Runnable then) {
            left = new ArrayDeque<>(a.blocks.entrySet());
            of = a;
            this.at = at;
            this.then = then;
        }
    }

    private static final Map<ServerLevel, ArrayDeque<Work>> WORKS = new java.util.WeakHashMap<>();

    /** Puts it down over the next few ticks, and then does something. */
    void slowly(ServerLevel level, BlockPos at, Runnable then) {
        WORKS.computeIfAbsent(level, l -> new ArrayDeque<>()).add(new Work(this, at, then));
    }

    private static void tick(ServerLevel level) {
        ArrayDeque<Work> all = WORKS.get(level);
        if (all == null || all.isEmpty()) return;
        Work w = all.peek();
        for (int k = 0; k < EACH_TICK && !w.left.isEmpty(); ) {
            var e = w.left.poll();
            BlockPos p = w.at.offset(e.getKey());
            if (level.getBlockState(p) != e.getValue()) k += 1;
            w.of.lays(level, p, e.getValue());
        }
        if (!w.left.isEmpty()) return;
        all.poll();
        w.then.run();
    }

    // ---- Kept as it is while the boss is there ----

    /** Every boss that's anywhere, so that a broken block can ask. */
    static final java.util.Set<Fight<?>> ABOUT = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    /** One that hasn't settled anywhere yet, such as one whose land is loaded but not ticking, has no place to keep. */
    private static boolean holds(Fight<?> f, net.minecraft.world.level.LevelAccessor level, BlockPos p) {
        return !f.isRemoved() && f.level() == level && f.home() != null && f.keeps(p);
    }

    /** Whether a boss's arena holds a place as it is, whoever asks. */
    public static boolean holds(Level level, BlockPos p) {
        if (level.isClientSide()) return false;
        for (Fight<?> f : new ArrayList<>(ABOUT)) if (holds(f, level, p)) return true;
        return false;
    }

    private static boolean kept(Level level, BlockPos p, Entity by) {
        if (level.isClientSide() || by instanceof Player q && q.hasInfiniteMaterials()) return false;
        for (Fight<?> f : new ArrayList<>(ABOUT)) if (holds(f, level, p)) return true;
        return false;
    }

    static void register(IEventBus bus) {
        bus.addListener((net.neoforged.neoforge.event.tick.LevelTickEvent.Post e) -> {
            if (e.getLevel() instanceof ServerLevel l) tick(l);
        });
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> {
            WORKS.clear();
            ABOUT.clear();
            AtBay.forgetWorld();
            Glutton.forgetWorld();
        });
        bus.addListener((BreakBlockEvent e) -> {
            for (Fight<?> f : new ArrayList<>(ABOUT)) if (holds(f, e.getLevel(), e.getPos()) && f.gives(e.getPos())) return;
            stops(e, e.getLevel(), e.getPos(), e.getPlayer());
        });
        bus.addListener((BlockEvent.EntityPlaceEvent e) -> {
            for (Fight<?> f : new ArrayList<>(ABOUT)) if (holds(f, e.getLevel(), e.getPos()) && f.lets(e.getPos())) return;
            stops(e, e.getLevel(), e.getPos(), e.getEntity());
        });
        bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) -> {
            if (!(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p) || e.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
            for (Fight<?> f : new ArrayList<>(ABOUT)) if (holds(f, p.level(), e.getPos()) && f.touched(p.level(), p, e.getPos())) {
                e.setCanceled(true);
                e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
                return;
            }
        });
        bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock e) -> {
            if (!(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p) || e.getAction() != net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock.Action.START) return;
            for (Fight<?> f : new ArrayList<>(ABOUT)) if (holds(f, p.level(), e.getPos())) f.hitsGround(p.level(), p, e.getPos());
        });
        bus.addListener((net.neoforged.neoforge.event.level.ExplosionEvent.Detonate e) -> e.getAffectedBlocks().removeIf(p -> kept(e.getLevel(), p, null)));
    }

    private static void stops(ICancellableEvent e, net.minecraft.world.level.LevelAccessor level, BlockPos p, Entity by) {
        if (level instanceof Level l && kept(l, p, by)) e.setCanceled(true);
    }
}
