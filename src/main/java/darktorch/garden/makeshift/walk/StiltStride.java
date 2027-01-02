package darktorch.garden.makeshift.walk;

import darktorch.garden.makeshift.Makeshift;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Strides on stilts of soot: up a whole block or over a fence without a hop, and across a gap one block wide. */
final class StiltStride extends Walk {
    /** Ticks a gap takes, and how near its edge it must be to set out over it. */
    private static final int CROSSING = 8;
    private static final double EDGE = 0.75;

    private @Nullable Vec3 goal, over;
    private int crossing;

    StiltStride() {
        super(24, 23, 0.85f);
        climbs = 1.6f;
    }

    @Override
    public void begin(Makeshift m) {
        super.begin(m);
        fences(m, true);
    }

    private static void fences(Makeshift m, boolean on) {
        ((Feet) m.getNavigation()).setCanWalkOverFences(on);
        m.setPathfindingMalus(PathType.FENCE, on ? 0 : -1);
    }

    @Override
    public boolean go(Makeshift m, Vec3 to) {
        goal = to;
        return super.go(m, to);
    }

    @Override
    public boolean going(Makeshift m) {
        return crossing > 0 || super.going(m);
    }

    @Override
    public void halt(Makeshift m) {
        super.halt(m);
        fences(m, false);
        land(m);
        goal = null;
    }

    private void land(Makeshift m) {
        if (crossing > 0) m.setNoGravity(false);
        crossing = 0;
    }

    /** Its way ends at the edge of a gap: with ground at the same height two blocks on, it steps across. */
    @Override
    public void tick(Makeshift m) {
        if (crossing > 0) {
            Vec3 left = over.subtract(m.position());
            m.setDeltaMovement(left.x / crossing, 0, left.z / crossing);
            if (--crossing == 0) {
                m.setNoGravity(false);
                if (goal != null) super.go(m, goal);
            }
            return;
        }
        if (goal == null || Held.still(m) || !m.onGround()) return;
        Vec3 left = goal.subtract(m.position());
        if (left.horizontalDistance() < 1.5) return;
        Direction way = Direction.getApproximateNearest(left.x, 0, left.z);
        BlockPos here = m.blockPosition(), gap = here.relative(way), far = gap.relative(way);
        if (stands(m, gap) || !clear(m, gap) || !stands(m, far) || !clear(m, far)) return;
        Vec3 to = Vec3.atBottomCenterOf(far);
        double before = Math.abs(way.getStepX() * (gap.getX() + 0.5 - m.getX()) + way.getStepZ() * (gap.getZ() + 0.5 - m.getZ())) - 0.5;
        if (super.going(m) && before > EDGE) return;
        face(m, way.getStepX(), way.getStepZ(), 180);
        m.getNavigation().stop();
        over = to;
        crossing = CROSSING;
        m.setNoGravity(true);
    }

    private static boolean stands(Makeshift m, BlockPos at) {
        BlockPos under = at.below();
        return m.level().getBlockState(under).isFaceSturdy(m.level(), under, Direction.UP);
    }

    private static boolean clear(Makeshift m, BlockPos at) {
        return m.level().getBlockState(at).getCollisionShape(m.level(), at).isEmpty() && m.level().getBlockState(at.above()).getCollisionShape(m.level(), at.above()).isEmpty();
    }
}
