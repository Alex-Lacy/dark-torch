package darktorch.garden.goat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The blocks a game of Follow can be played on: which can be stood on, which can be reached, and which a goat likes best (goat concept, section 8). */
final class Perches {
    private Perches() {}

    /** What somebody can jump: as far as {@link #reach} says, and never more than this up or down. A longer fall would hurt. */
    private static final double RISE = 1.2, FALL = 3;
    /** The shortest and longest gaps a goat asks of anybody. */
    static final int LEAST = 2, MOST = 4;
    /** The places it looks at, at most, when it works out how to get somewhere. */
    private static final int LOOKS = 300;
    /** How far up and down a game goes. */
    private static final int HIGH = 8;

    /** One she'd ask somebody to stand on. Only a goat that's led by its thorns asks for the top of a fence. */
    static boolean perch(ServerLevel level, BlockPos p, @Nullable Mark lead) {
        if (!stands(level, p)) return false;
        BlockState s = level.getBlockState(p);
        return (lead == Mark.PRICKED || !s.is(BlockTags.FENCES) && !s.is(BlockTags.WALLS));
    }

    /** In reach of the middle of the game. */
    static boolean within(BlockPos p, BlockPos middle, int within) {
        int x = p.getX() - middle.getX(), z = p.getZ() - middle.getZ();
        return x * x + z * z <= within * within && Math.abs(p.getY() - middle.getY()) <= HIGH;
    }

    /** Somebody and a goat can both stand on top of it, and nothing there hurts or opens. */
    static boolean stands(ServerLevel level, BlockPos p) {
        if (!level.isPositionEntityTicking(p)) return false;
        BlockState s = level.getBlockState(p);
        if (s.isAir() || s.is(BlockTags.CAMPFIRES) || s.is(Blocks.MAGMA_BLOCK) || s.is(Blocks.CACTUS) || s.is(BlockTags.TRAPDOORS) || s.is(BlockTags.FENCE_GATES) || Hop.top(level, p) == null) return false;
        if (!s.isFaceSturdy(level, p, Direction.UP) && !s.is(BlockTags.FENCES) && !s.is(BlockTags.WALLS) && !s.is(BlockTags.SLABS) && !s.is(BlockTags.STAIRS)) return false;
        for (int k = 1; k <= 2; k++) {
            BlockPos at = p.above(k);
            BlockState over = level.getBlockState(at);
            if (!over.getCollisionShape(level, at).isEmpty() || !over.getFluidState().isEmpty() || over.is(BlockTags.FIRE) || over.is(Blocks.SWEET_BERRY_BUSH) || over.is(Blocks.WITHER_ROSE) || over.is(Blocks.COBWEB)) return false;
        }
        return true;
    }

    /** The widest gap a goat asks for: two blocks to begin with, and then one more than the widest in a route that was followed cleanly, up to four. */
    static int reach(List<BlockPos> clean) {
        double most = 0;
        for (int k = 1; k < clean.size(); k++) most = Math.max(most, HopKind.gap(clean.get(k - 1), clean.get(k)));
        return Math.clamp((int) Math.floor(most) + 1, LEAST, MOST);
    }

    /** A block's gap between them, or one higher than the other. From one to the next on the flat is only a step. */
    static boolean apart(BlockPos a, BlockPos b) {
        return a.getY() != b.getY() || HopKind.gap(a, b) >= 1;
    }

    /** Whether a player could jump from one to the other. */
    static boolean jumps(ServerLevel level, BlockPos from, BlockPos to, int reach) {
        Vec3 a = Hop.top(level, from), b = Hop.top(level, to);
        if (a == null || b == null || from.equals(to)) return false;
        double rise = b.y - a.y;
        return rise <= RISE && rise >= -FALL && HopKind.gap(from, to) <= (rise > 0.5 ? Math.min(3, reach) : reach);
    }

    /** Whether one hop of a goat's could cover it, whatever's in the way. */
    static boolean hops(ServerLevel level, BlockPos from, BlockPos to) {
        Vec3 a = Hop.top(level, from), b = Hop.top(level, to);
        if (a == null || b == null || from.equals(to)) return false;
        double rise = b.y - a.y;
        return rise <= Kid.HOP_UP && rise >= -Kid.HOP_DOWN && b.subtract(a).horizontalDistance() <= Kid.HOP_FAR + 1;
    }

    /** Higher than some of the ground beside it, so that somebody has to mean to stand there. */
    static boolean raised(ServerLevel level, BlockPos p) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos by = p.relative(d);
            if (level.getBlockState(by).getCollisionShape(level, by).isEmpty() && level.getBlockState(by.above()).getCollisionShape(level, by.above()).isEmpty()) return true;
        }
        return false;
    }

    /**
     * Where a goat might lead next, the best first. What it likes depends on the mark that leads it: {@link Styles}.
     *
     * @param from   the perch it's on
     * @param before the way the last hop went, or null
     * @param not    perches it has used already: a notch is only for different ones
     * @param liked  what its owner has just built or stood on
     */
    static List<BlockPos> next(ServerLevel level, BlockPos from, @Nullable BlockPos before, BlockPos middle, int within, int reach, Collection<BlockPos> not, Set<BlockPos> liked, @Nullable Mark lead, RandomSource random) {
        return styled(level, from, before, middle, within, reach, not, liked, Styles.Look.of(lead), random);
    }

    /** The same for one that knows more of how the route goes than the last hop: {@link Styles} says what that's for. */
    static List<BlockPos> styled(ServerLevel level, BlockPos from, @Nullable BlockPos before, BlockPos middle, int within, int reach, Collection<BlockPos> not, Set<BlockPos> liked, Styles.Look look, RandomSource random) {
        Map<BlockPos, Double> all = new HashMap<>();
        for (int x = -reach - 1; x <= reach + 1; x++) for (int z = -reach - 1; z <= reach + 1; z++) for (int y = 1; y >= -FALL; y--) {
            BlockPos p = from.offset(x, y, z);
            if (x == 0 && z == 0 || not.contains(p) || !within(p, middle, within) || !apart(from, p) || !perch(level, p, look.lead()) || !jumps(level, from, p, reach) || !hops(level, from, p)) continue;
            all.put(p, Styles.likes(level, from, p, before, look) + (liked.contains(p) ? 5 : 0) + (raised(level, p) ? 20 : 0) + (HopKind.gap(from, p) < 1 ? -2 : 0) + random.nextDouble() * 2);
        }
        List<BlockPos> out = new ArrayList<>(all.keySet());
        out.sort(Comparator.comparingDouble(p -> -all.get(p)));
        return out;
    }

    private record Way(BlockPos at, @Nullable Way from, int hops, double left) {}

    /** The hops that take a goat from one block to another, the last being that block; none if it's there already, or null if it can't get there. */
    static @Nullable List<BlockPos> path(ServerLevel level, BlockPos from, BlockPos goal) {
        return path(level, from, goal, p -> true);
    }

    /** The same for a goat where it stands. The first hop is one it really can do, whatever hangs or stands in the way, and not onto another goat. */
    static @Nullable List<BlockPos> path(Kid kid, BlockPos goal) {
        return path((ServerLevel) kid.level(), kid.standing(), goal, p -> kid.could(p) && (p.equals(goal) || !kid.taken(p)));
    }

    private static @Nullable List<BlockPos> path(ServerLevel level, BlockPos from, BlockPos goal, java.util.function.Predicate<BlockPos> first) {
        if (from.equals(goal)) return List.of();
        PriorityQueue<Way> open = new PriorityQueue<>(Comparator.comparingDouble(w -> w.hops + w.left));
        Map<BlockPos, Integer> been = new HashMap<>();
        open.add(new Way(from, null, 0, away(from, goal)));
        been.put(from, 0);
        for (int looks = 0; looks < LOOKS && !open.isEmpty(); looks++) {
            Way w = open.poll();
            if (w.at.equals(goal)) {
                List<BlockPos> out = new ArrayList<>();
                for (Way k = w; k.from != null; k = k.from) out.addFirst(k.at);
                return out;
            }
            if (hops(level, w.at, goal) && (w.from != null || first.test(goal))) steps(open, been, w, goal, goal);
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int far = 1; far <= 3; far++) {
                if (x == 0 && z == 0) continue;
                for (int y = 2; y >= -3; y--) {
                    BlockPos p = w.at.offset(x * far, y, z * far);
                    if (!stands(level, p) || !hops(level, w.at, p) || w.from == null && !first.test(p)) continue;
                    steps(open, been, w, p, goal);
                    break;
                }
            }
        }
        return null;
    }

    /** Everywhere it can get to from where it stands, the nearest first, as far as it's worth looking. */
    static Set<BlockPos> reached(Kid kid) {
        ServerLevel level = (ServerLevel) kid.level();
        Set<BlockPos> out = new java.util.LinkedHashSet<>(List.of(kid.standing()));
        java.util.Deque<BlockPos> open = new java.util.ArrayDeque<>(out);
        for (int looks = 0; looks < LOOKS * 2 && !open.isEmpty(); looks++) {
            BlockPos at = open.poll();
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int far = 1; far <= 3; far++) {
                if (x == 0 && z == 0) continue;
                for (int y = 2; y >= -3; y--) {
                    BlockPos p = at.offset(x * far, y, z * far);
                    if (!stands(level, p) || !hops(level, at, p) || looks == 0 && (!kid.could(p) || kid.taken(p))) continue;
                    if (out.add(p)) open.add(p);
                    break;
                }
            }
        }
        return out;
    }

    private static void steps(PriorityQueue<Way> open, Map<BlockPos, Integer> been, Way from, BlockPos to, BlockPos goal) {
        if (been.getOrDefault(to, Integer.MAX_VALUE) <= from.hops + 1) return;
        been.put(to, from.hops + 1);
        open.add(new Way(to, from, from.hops + 1, away(to, goal)));
    }

    private static double away(BlockPos a, BlockPos b) {
        return Math.sqrt(a.distSqr(b)) / 3;
    }
}
