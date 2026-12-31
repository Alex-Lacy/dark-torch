package darktorch.garden.goat;

import darktorch.darkness.DarknessField;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

/** How the mark that leads a goat has it choose the perches of its route (goat spec, R39, R133 and section 19). It's only a taste: with nothing of the kind about, anything it can reach will do. */
final class Styles {
    private Styles() {}

    /** What a perch that's just right is worth, one that's quite wrong, and one that turns a zigzag round, which it only does when nothing further on will do. Being raised at all is worth less than the one and more than the other. */
    private static final double RIGHT = 6, WRONG = -26, TURNS = -22;
    /** Perches in a ring before it turns for where it began. */
    static final int ROUND = 4;

    /**
     * What it goes by.
     *
     * @param route  the route so far, which it's about to add to
     * @param middle the post, or whatever else it plays round, or null
     * @param p      where whoever follows it is, or null
     * @param proven the widest gap they've followed it over
     * @param again  the kind of the last hop they led, or null
     */
    record Look(@Nullable Mark lead, List<BlockPos> route, @Nullable BlockPos middle, @Nullable Vec3 p, double proven, @Nullable HopKind again) {
        static Look of(@Nullable Mark lead) {
            return new Look(lead, List.of(), null, null, Perches.LEAST, null);
        }

        @Nullable BlockPos first() {
            return route.isEmpty() ? null : route.getFirst();
        }
    }

    static double likes(ServerLevel level, BlockPos from, BlockPos to, @Nullable BlockPos before, Look look) {
        if (look.lead == null) return 0;
        HopKind kind = HopKind.of(from, to, before);
        BlockPos way = HopKind.way(from, to);
        double gap = HopKind.gap(from, to);
        int rise = to.getY() - from.getY();
        return switch (look.lead) {
            // Never two level ones running.
            case BLASTED -> kind == HopKind.UP ? RIGHT : rise == 0 && look.route.size() > 1 && look.route.get(look.route.size() - 2).getY() == from.getY() ? WRONG : 0;
            case FELL -> (kind == HopKind.DROP ? RIGHT : 0) + rise * 1.5;
            case STRUCK -> zigzag(from, to, before, look);
            case DIZZY -> crosses(look.route, from, to) ? -WRONG : reels(way, before, look);
            case SHOT -> (gap >= 2 ? 2 + gap : 0) + (before != null && !HopKind.turns(way, before) ? 3 : 0);
            case WEBBED -> walled(level, to) == null ? 0 : RIGHT;
            case DARK -> (15 - level.getMaxLocalRawBrightness(to.above())) * 0.5 + (level.canSeeSky(to.above()) ? 0 : 3) + (DarknessField.of(level).darknessIgnoring(to.getX(), to.getY() + 1, to.getZ(), -1) > 0 ? 3 : 0);
            case PRICKED -> narrow(level.getBlockState(to)) ? RIGHT : 0;
            case DROWNED -> watery(level, to) ? RIGHT : 0;
            case FROZEN -> slide(level, from, to) == null ? 0 : RIGHT;
            // The one nearest whoever follows, for the last of a route is always the one it has just added.
            case HUNGRY -> look.p == null ? 0 : -1.5 * Vec3.atBottomCenterOf(to.above()).distanceTo(look.p);
            case WHEEL -> ring(from, to, before, look);
            case CHOKMAH -> look.first() == null || sees(level, look.first(), to) ? RIGHT : WRONG;
            case BINAH -> rise > 0 ? WRONG : RIGHT;
            case CHESED -> green(level, to) ? RIGHT : 0;
            // No shorter than the last, and none longer than they've shown they can do.
            case GEVURAH -> (gap < Math.min(look.proven, last(look)) - 0.01 || gap > look.proven + 0.01 ? WRONG : 0) - 4 * Math.abs(gap - look.proven) + (Math.abs(turn(before, way)) >= 45 ? RIGHT : 0);
            case TIFERET -> arch(from, rise, look) + (level.canSeeSky(to.above()) ? 2.5 : 0);
            // The same sort of hop as its owner's last, somewhere else.
            case HOD -> kind == look.again ? -WRONG : 0;
            case YESOD -> moon(level, to) * 5 * rise;
            case MALKUTH -> quarters(to, look) - 4 * Math.abs(high(level, to) - 1);
            // What the others do is in how they go, not where.
            default -> 0;
        };
    }

    /** Round and round the same way, neither straight on nor back, and home at last to where it began. */
    private static double ring(BlockPos from, BlockPos to, @Nullable BlockPos before, Look look) {
        double home = look.first() == null || look.route.size() < ROUND ? 0 : 3 - Math.sqrt(to.distSqr(look.first()));
        if (before == null) return home;
        double turn = turn(before, HopKind.way(from, to));
        return home + (turn >= 20 && turn <= 120 ? RIGHT * 2 : turn > 0 ? 0 : turn == 0 ? -RIGHT : WRONG);
    }

    /** How far round one way is from another, in degrees: more than nothing one way round and less the other. */
    static double turn(@Nullable BlockPos before, BlockPos way) {
        return before == null ? 0 : Math.toDegrees(Math.atan2(before.getX() * way.getZ() - before.getZ() * way.getX(), before.getX() * way.getX() + before.getZ() * way.getZ()));
    }

    /** The gap before this one, or nothing. */
    private static double last(Look look) {
        int n = look.route.size();
        return n < 2 ? 0 : HopKind.gap(look.route.get(n - 2), look.route.get(n - 1));
    }

    /** Left and then right, and further each time from where it set out, or from where it last turned round. With no more ground that way it turns round. */
    private static double zigzag(BlockPos from, BlockPos to, @Nullable BlockPos before, Look look) {
        double turn = turn(before, HopKind.way(from, to)), was = turned(look), ground = 0;
        if (!look.route.isEmpty()) {
            BlockPos set = look.route.getFirst();
            for (int k = 2; k < look.route.size(); k++) if (look.route.get(k).distSqr(set) <= look.route.get(k - 1).distSqr(set)) set = look.route.get(k - 1);
            if (to.distSqr(set) <= from.distSqr(set)) ground = TURNS;
        }
        if (Math.abs(turn) < 30) return ground - (before == null ? 0 : 3 * RIGHT);
        return ground + (was * turn > 0 ? -4 : Math.abs(turn) > 100 && ground == 0 ? 1 : 2) * RIGHT;
    }

    /** How far round it turned before this. */
    private static double turned(Look look) {
        int n = look.route.size();
        return n < 3 ? 0 : turn(HopKind.way(look.route.get(n - 3), look.route.get(n - 2)), HopKind.way(look.route.get(n - 2), look.route.get(n - 1)));
    }

    /** Nearly back the way it came, and always the same way round: that soon brings it over its own path. */
    private static double reels(BlockPos way, @Nullable BlockPos before, Look look) {
        double turn = turn(before, way);
        return !HopKind.turns(way, before) ? 0 : Math.abs(turn) > 100 && Math.abs(turn) < 170 && turn * turned(look) >= 0 ? 2 * RIGHT : RIGHT;
    }

    /** Whether that hop goes over one that's in the route already, seen from above. */
    static boolean crosses(List<BlockPos> route, BlockPos from, BlockPos to) {
        for (int k = 1; k < route.size() - 1; k++) {
            BlockPos a = route.get(k - 1), b = route.get(k);
            if (side(a, b, from) * side(a, b, to) < 0 && side(from, to, a) * side(from, to, b) < 0) return true;
        }
        return false;
    }

    private static int side(BlockPos a, BlockPos b, BlockPos p) {
        return Integer.signum((b.getX() - a.getX()) * (p.getZ() - a.getZ()) - (b.getZ() - a.getZ()) * (p.getX() - a.getX()));
    }

    /** Up for as long as there's anything higher, and from then on down. */
    private static double arch(BlockPos from, int rise, Look look) {
        boolean over = look.route.stream().anyMatch(q -> q.getY() > from.getY());
        return over ? rise < 0 ? RIGHT : rise > 0 ? WRONG : 0 : rise > 0 ? -WRONG : rise < 0 ? RIGHT : 0;
    }

    /** One in each quarter round the middle, and then round again. From where none of those is in reach, towards the nearest. */
    private static double quarters(BlockPos to, Look look) {
        if (look.middle == null) return 0;
        List<BlockPos> now = new ArrayList<>(look.route.subList(look.route.size() - look.route.size() % 4, look.route.size()));
        double near = nearest(to, now, look.middle);
        if (near > 0) return -2 * near;
        // And of those the one that's nearest what will be left.
        now.add(to);
        return -WRONG - (now.size() == 4 ? 0 : 2 * nearest(to, now, look.middle));
    }

    /** Blocks to the nearest quarter that none of these is in. */
    private static double nearest(BlockPos to, List<BlockPos> now, BlockPos middle) {
        double near = 100;
        for (int q = 0; q < 4; q++) {
            int at = q, x = to.getX() - middle.getX(), z = to.getZ() - middle.getZ();
            if (now.stream().noneMatch(p -> quarter(p, middle) == at)) near = Math.min(near, Math.hypot(Math.max(0, (q & 1) == 0 ? -x : x + 1), Math.max(0, (q & 2) == 0 ? -z : z + 1)));
        }
        return near;
    }

    static int quarter(BlockPos p, BlockPos middle) {
        return (p.getX() < middle.getX() ? 1 : 0) | (p.getZ() < middle.getZ() ? 2 : 0);
    }

    /** From one at the full moon to minus one at the new, by even steps. */
    static double moon(ServerLevel level, BlockPos at) {
        return full(level.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, Vec3.atCenterOf(at)).index());
    }

    static double full(int phase) {
        return 1 - Math.min(phase, 8 - phase) / 2.0;
    }

    /** Nothing stands between the two for somebody on the first of them. */
    static boolean sees(ServerLevel level, BlockPos first, BlockPos to) {
        Vec3 eye = Hop.top(level, first), at = Hop.top(level, to);
        return eye != null && at != null && level.clip(new ClipContext(eye.add(0, 1.2, 0), at.add(0, 0.4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    /** How far it is down to the ground from here, on the side where that's furthest, up to four. */
    static int high(ServerLevel level, BlockPos p) {
        int most = 0;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos by = p.relative(d);
            int k = 0;
            while (k < 4 && level.getBlockState(by).getCollisionShape(level, by).isEmpty()) {
                k++;
                by = by.below();
            }
            most = Math.max(most, k);
        }
        return most;
    }

    static boolean narrow(BlockState s) {
        return s.is(BlockTags.FENCES) || s.is(BlockTags.WALLS);
    }

    /** The side that has a wall to lean on, for somebody standing here, or null. */
    static @Nullable Direction walled(ServerLevel level, BlockPos p) {
        for (Direction d : Direction.Plane.HORIZONTAL) if (level.getBlockState(p.above().relative(d)).isFaceSturdy(level, p.above().relative(d), d.getOpposite())) return d;
        return null;
    }

    static boolean watery(ServerLevel level, BlockPos p) {
        for (Direction d : Direction.values()) if (level.getFluidState(p.relative(d)).is(FluidTags.WATER)) return true;
        return false;
    }

    /** Something growing. */
    static boolean grows(BlockState s) {
        return s.is(BlockTags.LEAVES) || s.is(BlockTags.FLOWERS) || s.is(BlockTags.CROPS) || s.is(BlockTags.SAPLINGS) || s.getBlock() instanceof VegetationBlock;
    }

    private static boolean moss(BlockState s) {
        return s.is(Blocks.MOSS_BLOCK) || s.is(Blocks.MOSS_CARPET) || s.is(Blocks.PALE_MOSS_BLOCK) || s.is(Blocks.PALE_MOSS_CARPET);
    }

    /** Leaves, moss or a plant, here or beside it. Not grass, nor water, or everywhere would do and planting wouldn't steer it. */
    static boolean green(ServerLevel level, BlockPos p) {
        for (BlockPos q : List.of(p, p.above())) {
            if (grows(level.getBlockState(q)) || moss(level.getBlockState(q))) return true;
            for (Direction d : Direction.Plane.HORIZONTAL) if (grows(level.getBlockState(q.relative(d))) || moss(level.getBlockState(q.relative(d)))) return true;
        }
        return false;
    }

    /** The block it comes down on to slide the last of the way, level with where it stops and on the near side, or null if there's none. */
    static @Nullable BlockPos slide(ServerLevel level, BlockPos from, BlockPos to) {
        int x = from.getX() - to.getX(), z = from.getZ() - to.getZ();
        BlockPos on = Math.abs(x) >= Math.abs(z) ? to.offset(Integer.signum(x), 0, 0) : to.offset(0, 0, Integer.signum(z));
        if (on.equals(from) || on.equals(to) || !Perches.stands(level, on)) return null;
        Vec3 a = Hop.top(level, on), b = Hop.top(level, to);
        return a != null && b != null && Math.abs(a.y - b.y) < 0.1 ? on : null;
    }

    /** How its hops look while it leads, as {@link GoatRecord#practised} numbers them, or -1 for the ones it has practised. */
    static int hop(@Nullable Mark lead) {
        return lead == null ? -1 : switch (lead) {
            case BLASTED -> Hop.UP;
            case FELL, WEBBED -> Hop.DROP;
            case SHOT, GEVURAH -> Hop.LONG;
            case DIZZY -> Hop.TWIST;
            case FROZEN -> Hop.PLAIN;
            default -> -1;
        };
    }
}
