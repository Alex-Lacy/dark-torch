package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * The only way a {@link YardChild} gets about (The Yard, section 4): short arcs from one place she can stand to another, each tried for room
 * along its whole length before she goes, and routes made of them. Minecraft's own pathfinding is never asked.
 */
public final class Hops {
    private Hops() {}

    /** How far one hop goes, in blocks: along, up and down. */
    public static final double FAR = 3.5, UP = 1.25, DOWN = 4;
    /** Ticks in the air. */
    static final int LEAST = 5, MOST = 12;
    /** How big a child is. */
    public static final float WIDE = 0.5f, TALL = 1.05f;
    /** How far from home a route may go, and how many places it may try before it gives up. */
    static final int REACH = 16, TRIES = 2500;
    /** Touching isn't being inside. */
    private static final double HAIR = 0.002;
    /** How far out from her middle there must be floor, and how level it must be. */
    private static final double FOOTING = 0.2, LEVEL = 0.07;
    /** Each hop is tried low and straight first, then going straight up for a part of its time before it goes across, then higher. */
    private static final double[] RISES = {0.3, 0.55, 0.9}, LATE = {0, 0.12, 0.25};

    /** A way through the air, or down a slide: where she is each tick, the first being where she starts. */
    public record Arc(Vec3[] at) {
        public Vec3 from() {
            return at[0];
        }

        public Vec3 to() {
            return at[at.length - 1];
        }

        public int ticks() {
            return at.length - 1;
        }
    }

    public static AABB box(Vec3 at) {
        double r = WIDE / 2.0 - HAIR;
        return new AABB(at.x - r, at.y + HAIR, at.z - r, at.x + r, at.y + TALL, at.z + r);
    }

    // ---- Room ----

    /** The first block that a box is inside, or null if there's room. but: one that doesn't count. Land that isn't loaded is in the way. */
    public static @Nullable BlockPos inTheWay(Level level, AABB box, @Nullable BlockPos but) {
        // From one lower, for fences, which are taller than their block.
        for (BlockPos p : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY) - 1, Mth.floor(box.minZ), Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            if (p.equals(but)) continue;
            if (!level.isLoaded(p)) return p.immutable();
            BlockState state = level.getBlockState(p);
            if (state.isAir()) continue;
            if ((state.is(Blocks.POWDER_SNOW) || state.is(Blocks.COBWEB)) && new AABB(p).intersects(box)) return p.immutable();
            VoxelShape shape = state.getCollisionShape(level, p);
            if (shape.isEmpty()) continue;
            if (shape == Shapes.block()) {
                if (new AABB(p).intersects(box)) return p.immutable();
                continue;
            }
            for (AABB part : shape.toAabbs()) if (part.move(p).intersects(box)) return p.immutable();
        }
        return null;
    }

    /** What stops her going straight from one place to another nearby. */
    static @Nullable BlockPos between(Level level, Vec3 from, Vec3 to, @Nullable BlockPos but) {
        AABB all = box(from).minmax(box(to));
        if (inTheWay(level, all, but) == null) return null;
        int n = Math.max(1, Mth.ceil(from.distanceTo(to) / 0.05));
        for (int i = 0; i <= n; i++) {
            BlockPos hit = inTheWay(level, box(from.lerp(to, i / (double) n)), but);
            if (hit != null) return hit;
        }
        return null;
    }

    /** What's in the way anywhere along it. */
    static @Nullable BlockPos along(Level level, Vec3[] at) {
        for (int i = 1; i < at.length; i++) {
            BlockPos hit = between(level, at[i - 1], at[i], null);
            if (hit != null) return hit;
        }
        return null;
    }

    // ---- Places to stand ----

    /** The height of the floor in one block under a point, or NaN. */
    private static double floor(Level level, BlockPos p, double x, double z) {
        VoxelShape shape = level.getBlockState(p).getCollisionShape(level, p);
        if (shape == Shapes.block()) return p.getY() + 1;
        double top = Double.NaN, lx = x - p.getX(), lz = z - p.getZ();
        for (AABB part : shape.toAabbs())
            if (lx >= part.minX && lx <= part.maxX && lz >= part.minZ && lz <= part.maxZ && !(part.maxY <= top)) top = part.maxY;
        return p.getY() + top;
    }

    private static boolean held(Level level, Vec3 at) {
        for (int i = 0; i < 5; i++) {
            double x = at.x + (i == 0 ? 0 : i < 3 ? FOOTING : -FOOTING), z = at.z + (i == 0 ? 0 : i % 2 == 0 ? FOOTING : -FOOTING);
            BlockPos p = BlockPos.containing(x, at.y - 0.01, z);
            if (!level.isLoaded(p) || !(Math.abs(floor(level, p, x, z) - at.y) < LEVEL)) return false;
        }
        return true;
    }

    /** Whether she can stand just there: floor under all of her, room for all of her, and nothing wet or burning. */
    public static boolean stands(Level level, Vec3 at) {
        if (!held(level, at)) return false;
        BlockPos feet = BlockPos.containing(at.x, at.y + 0.05, at.z), under = BlockPos.containing(at.x, at.y - 0.01, at.z);
        if (!level.getFluidState(feet).isEmpty() || level.getBlockState(feet).is(BlockTags.FIRE)) return false;
        BlockState on = level.getBlockState(under);
        if (on.is(Blocks.CACTUS) || on.is(Blocks.MAGMA_BLOCK) || on.is(BlockTags.CAMPFIRES)) return false;
        return inTheWay(level, box(at), null) == null;
    }

    /** Every place to stand in columns of blocks, looked at once each. Good for one tick. */
    static final class Tops {
        private final Level level;
        private final int low, high;
        private final Map<Long, List<Vec3>> seen = new HashMap<>();

        Tops(Level level, int low, int high) {
            this.level = level;
            this.low = Math.max(low, level.getMinY());
            this.high = Math.min(high, level.getMaxY());
        }

        /** The highest first. */
        List<Vec3> in(int x, int z) {
            return seen.computeIfAbsent(BlockPos.asLong(x, 0, z), k -> look(x, z));
        }

        private List<Vec3> look(int x, int z) {
            if (!level.hasChunk(x >> 4, z >> 4)) return List.of();
            List<Vec3> found = new ArrayList<>();
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int y = high; y >= low; y--) {
                BlockState state = level.getBlockState(p.set(x, y, z));
                if (state.isAir()) continue;
                VoxelShape shape = state.getCollisionShape(level, p);
                if (shape.isEmpty()) continue;
                List<Vec3> here = new ArrayList<>();
                // A stair has two places: its own step, and the half below it.
                if (state.getBlock() instanceof StairBlock) for (Direction d : Direction.Plane.HORIZONTAL) here.add(new Vec3(x + 0.5 + d.getStepX() * 0.25, 0, z + 0.5 + d.getStepZ() * 0.25));
                here.add(new Vec3(x + 0.5, 0, z + 0.5));
                List<Vec3> stand = new ArrayList<>();
                for (Vec3 h : here) {
                    double top = floor(level, p, h.x, h.z);
                    if (Double.isNaN(top) || top > y + 1.001) continue;
                    Vec3 at = new Vec3(h.x, top, h.z);
                    if (stands(level, at)) stand.add(at);
                }
                stand.sort(Comparator.comparingDouble(v -> -v.y));
                found.addAll(stand);
            }
            return found;
        }
    }

    /** The nearest place to stand, or null if there's none that near. */
    public static @Nullable Vec3 nearest(Level level, Vec3 to, int within, Predicate<Vec3> allowed) {
        if (stands(level, to) && allowed.test(to)) return to;
        Tops tops = new Tops(level, Mth.floor(to.y) - within - 1, Mth.floor(to.y) + within);
        Vec3 best = null;
        int x = Mth.floor(to.x), z = Mth.floor(to.z);
        for (int dx = -within; dx <= within; dx++) for (int dz = -within; dz <= within; dz++)
            for (Vec3 at : tops.in(x + dx, z + dz)) if (allowed.test(at) && (best == null || at.distanceToSqr(to) < best.distanceToSqr(to))) best = at;
        return best;
    }

    // ---- One hop ----

    static boolean within(Vec3 from, Vec3 to) {
        return within(from, to, FAR);
    }

    static boolean within(Vec3 from, Vec3 to, double far) {
        double up = to.y - from.y;
        return up <= UP + 0.001 && up >= -DOWN - 0.001 && from.subtract(to).horizontalDistance() <= far + 0.001;
    }

    /** A hop from one place to another, clear all along it, or null if every way of making it is blocked, or it's too far. */
    public static @Nullable Arc hop(Level level, Vec3 from, Vec3 to) {
        if (!within(from, to)) return null;
        for (double rise : RISES) for (double late : LATE) {
            Vec3[] at = arc(from, to, rise, late);
            if (along(level, at) == null) return new Arc(at);
        }
        return null;
    }

    /** What stops her hopping there. */
    static @Nullable BlockPos refusal(Level level, Vec3 from, Vec3 to) {
        BlockPos hit = inTheWay(level, box(to), null);
        return hit != null ? hit : along(level, arc(from, to, RISES[0], LATE[0]));
    }

    /** Up and down as a thrown thing goes. late: for how much of it she goes only up before she goes across, or, going down, only down at the end. */
    private static Vec3[] arc(Vec3 from, Vec3 to, double rise, double late) {
        double far = to.subtract(from).horizontalDistance(), dy = to.y - from.y;
        int ticks = Mth.clamp((int) Math.round(LEAST + 2.4 * Math.max(0, far - 1) + 1.2 * Math.abs(dy)), LEAST, MOST);
        double top = Math.max(from.y, to.y) + rise, up = top - from.y, down = top - to.y;
        double turns = Math.sqrt(up) / (Math.sqrt(up) + Math.sqrt(down));
        Vec3[] at = new Vec3[ticks + 1];
        for (int i = 0; i <= ticks; i++) {
            double t = i / (double) ticks, k = t < turns ? 1 - t / turns : (t - turns) / (1 - turns);
            double s = Mth.clamp(dy >= 0 ? (t - late) / (1 - late) : t / (1 - late), 0, 1);
            at[i] = new Vec3(Mth.lerp(s, from.x, to.x), top - (t < turns ? up : down) * k * k, Mth.lerp(s, from.z, to.z));
        }
        at[0] = from;
        at[ticks] = to;
        return at;
    }

    // ---- A route ----

    private record Node(Vec3 at, @Nullable Node from, double cost, double guess) {}

    private static long key(Vec3 v) {
        return BlockPos.asLong(Mth.floor(v.x * 4 + 0.01), Mth.floor(v.y * 16 + 0.01), Mth.floor(v.z * 4 + 0.01));
    }

    /**
     * The places to hop to, one after another, to get somewhere, not counting where she is. Empty if she's there; null if there's no way.
     * It keeps within reach of home and off the places it's told to.
     */
    public static @Nullable List<Vec3> route(Level level, Vec3 from, Vec3 to, Vec3 home, Collection<Vec3> taken) {
        return route(level, from, to, home, taken, FAR, v -> true);
    }

    /** far: the longest hop she can make. allowed: where she'll go. */
    static @Nullable List<Vec3> route(Level level, Vec3 from, Vec3 to, Vec3 home, Collection<Vec3> taken, double far, Predicate<Vec3> allowed) {
        if (from.distanceToSqr(to) < 0.01) return List.of();
        if (!stands(level, to)) return null;
        double low = Math.min(from.y, to.y), high = Math.max(from.y, to.y);
        Tops tops = new Tops(level, Mth.floor(low) - 6, Mth.floor(high) + 5);
        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingDouble(Node::guess));
        Set<Long> done = new HashSet<>();
        open.add(new Node(from, null, 0, 0));
        for (int tries = 0; tries < TRIES && !open.isEmpty(); tries++) {
            Node n = open.poll();
            if (done.contains(key(n.at))) continue;
            // Whether the hop here is clear is only asked once it looks worth making.
            if (n.from != null && hop(level, n.from.at, n.at) == null) continue;
            done.add(key(n.at));
            if (n.at.distanceToSqr(to) < 0.0025) {
                List<Vec3> way = new ArrayList<>();
                for (Node m = n; m.from != null; m = m.from) way.add(m.at);
                Collections.reverse(way);
                return way;
            }
            int x = Mth.floor(n.at.x), z = Mth.floor(n.at.z);
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) for (Vec3 next : tops.in(x + dx, z + dz)) next(open, done, n, next, to, home, taken, far, allowed);
            next(open, done, n, to, to, home, taken, far, allowed);
        }
        return null;
    }

    private static void next(PriorityQueue<Node> open, Set<Long> done, Node n, Vec3 at, Vec3 to, Vec3 home, Collection<Vec3> taken, double far, Predicate<Vec3> allowed) {
        if (done.contains(key(at)) || !within(n.at, at, far) || !allowed.test(at)) return;
        if (Math.abs(at.x - home.x) > REACH + 1 || Math.abs(at.z - home.z) > REACH + 1) return;
        for (Vec3 t : taken) if (t.distanceToSqr(at) < 0.5) return;
        double d = at.subtract(n.at).horizontalDistance();
        // Hops of a block or two are the best looking.
        double cost = n.cost + 1 + 0.3 * d * d + 0.25 * Math.abs(at.y - n.at.y);
        open.add(new Node(at, n, cost, cost + 1.09 * at.subtract(to).horizontalDistance()));
    }
}
