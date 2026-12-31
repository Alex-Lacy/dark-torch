package darktorch.garden.goat;

import darktorch.darkness.DarknessField;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

/** How the mark that leads a goat has it choose the perches of its route (goat spec, R39 and R133). It's only a taste: with nothing of the kind about, anything it can reach will do. */
final class Styles {
    private Styles() {}

    /** What a perch that's just right is worth, and one that's quite wrong. Being raised at all is worth less than the one and more than the other. */
    private static final double RIGHT = 6, WRONG = -26;
    /** Perches in a ring before it turns for where it began. */
    private static final int ROUND = 4;

    /**
     * What it goes by.
     *
     * @param first  where the route starts, or null if this is the start
     * @param size   how long the route is so far
     * @param p      where whoever follows it is, or null
     * @param proven the widest gap they've followed it over
     * @param led    the last hops they led, each as the way from one block to the next
     */
    record Look(@Nullable Mark lead, @Nullable BlockPos first, int size, @Nullable Vec3 p, double proven, List<BlockPos> led) {
        static Look of(@Nullable Mark lead) {
            return new Look(lead, null, 0, null, Perches.LEAST, List.of());
        }
    }

    static double likes(ServerLevel level, BlockPos from, BlockPos to, @Nullable BlockPos before, Look look) {
        if (look.lead == null) return 0;
        HopKind kind = HopKind.of(from, to, before);
        BlockPos way = HopKind.way(from, to);
        double gap = HopKind.gap(from, to);
        int rise = to.getY() - from.getY();
        return switch (look.lead) {
            case BLASTED -> kind == HopKind.UP ? RIGHT : 0;
            case FELL -> (kind == HopKind.DROP ? RIGHT : 0) + rise * 1.5;
            case STRUCK, DIZZY -> HopKind.turns(way, before) ? RIGHT : 0;
            case SHOT -> (gap >= 2 ? 2 + gap : 0) + (before != null && !HopKind.turns(way, before) ? 3 : 0);
            case WEBBED -> walled(level, to) == null ? 0 : RIGHT;
            case DARK -> (15 - level.getMaxLocalRawBrightness(to.above())) * 0.5 + (level.canSeeSky(to.above()) ? 0 : 3) + (DarknessField.of(level).darknessIgnoring(to.getX(), to.getY() + 1, to.getZ(), -1) > 0 ? 3 : 0);
            case PRICKED -> narrow(level.getBlockState(to)) ? RIGHT : 0;
            case DROWNED -> watery(level, to) ? RIGHT : 0;
            case FROZEN -> slide(level, from, to) == null ? 0 : RIGHT;
            // The one nearest whoever follows, for the last of a route is always the one it has just added.
            case HUNGRY -> look.p == null ? 0 : -1.5 * Vec3.atBottomCenterOf(to.above()).distanceTo(look.p);
            case WHEEL -> ring(from, to, before, look);
            case CHOKMAH -> look.first == null || sees(level, look.first, to) ? RIGHT : WRONG;
            case BINAH -> rise > 0 ? WRONG : RIGHT;
            case CHESED -> green(level, to) ? RIGHT : 0;
            case GEVURAH -> -4 * Math.abs(gap - look.proven);
            case TIFERET -> level.canSeeSky(to.above()) ? RIGHT : 0;
            // Its owner's own hops again, from wherever it is now.
            case HOD -> look.led.contains(to.subtract(from)) ? -WRONG : 0;
            case YESOD -> moon(level, to) * 3 * rise;
            case MALKUTH -> -3 * Math.abs(high(level, to) - 1);
            // What the others do is in how they go, not where.
            default -> 0;
        };
    }

    /** Round and round the same way, neither straight on nor back, and home at last to where it began. */
    private static double ring(BlockPos from, BlockPos to, @Nullable BlockPos before, Look look) {
        double home = look.first == null || look.size < ROUND ? 0 : 3 - Math.sqrt(to.distSqr(look.first));
        if (before == null) return home;
        BlockPos way = HopKind.way(from, to);
        double turn = Math.toDegrees(Math.atan2(before.getX() * way.getZ() - before.getZ() * way.getX(), before.getX() * way.getX() + before.getZ() * way.getZ()));
        return home + (turn >= 20 && turn <= 120 ? RIGHT * 2 : turn > 0 ? 0 : -RIGHT);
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

    /** Grass or something growing here or beside it, or water. */
    static boolean green(ServerLevel level, BlockPos p) {
        if (level.getBlockState(p).is(BlockTags.GRASS_BLOCKS) || grows(level.getBlockState(p)) || grows(level.getBlockState(p.above())) || watery(level, p)) return true;
        for (Direction d : Direction.Plane.HORIZONTAL) if (grows(level.getBlockState(p.relative(d))) || grows(level.getBlockState(p.above().relative(d)))) return true;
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
