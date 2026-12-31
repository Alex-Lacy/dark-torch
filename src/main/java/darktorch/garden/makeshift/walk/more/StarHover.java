package darktorch.garden.makeshift.walk.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.more.FamiliesOne;
import darktorch.garden.makeshift.play.more.FamiliesOneFlights;
import darktorch.garden.makeshift.walk.Held;
import darktorch.garden.makeshift.walk.Walk;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Star: it hangs a little off the ground and glides. With nothing over it but the sky it is quicker, crosses a gap one block wide, and comes down slowly from anywhere. */
public final class StarHover extends Walk {
    /** Blocks a tick, under the sky and under a roof. */
    private static final double QUICK = 1.4 / 20, SLOW = 1.1 / 20;
    private static final double SINKS = 0.08;
    /** Ticks between one look at the sky and the next. */
    private static final int LOOKS = 20;
    /** Ticks a gap takes, and how near its edge it must be to set out over it. */
    private static final int CROSSING = 24;
    private static final double EDGE = 0.75;

    private boolean open;
    private @Nullable Vec3 goal, over;
    private int crossing;

    public StarHover() {
        super(40, 44.8f, 1);
        floats = true;
        draws = 0.1;
    }

    @Override
    public double pace() {
        return open ? QUICK : SLOW;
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
        crossing = 0;
        goal = null;
    }

    @Override
    public void tick(Makeshift m) {
        if (m.tickCount % LOOKS == 0 || m.tickCount < 2) open = FamiliesOne.underTheSky(m);
        if (crossing > 0) {
            Vec3 left = over.subtract(m.position());
            // Nothing pulls it down in a tick before it has moved.
            m.setDeltaMovement(left.x / crossing, 0, left.z / crossing);
            if (--crossing == 0 && goal != null) super.go(m, goal);
            return;
        }
        if (!open) return;
        Vec3 v = m.getDeltaMovement();
        if (!m.onGround() && !m.isInWater() && v.y < -SINKS && !FamiliesOneFlights.flies(m)) m.setDeltaMovement(v.x, -SINKS, v.z);
        if (goal == null || Held.still(m) || !m.onGround()) return;
        Vec3 left = goal.subtract(m.position());
        if (left.horizontalDistance() < 1.5) return;
        Direction way = Direction.getApproximateNearest(left.x, 0, left.z);
        BlockPos here = m.blockPosition(), gap = here.relative(way), far = gap.relative(way);
        if (Standing.floor(m, gap) || !Standing.clear(m, gap) || !Standing.clear(m, gap.above()) || !Standing.stands(m, far)) return;
        double before = Math.abs(way.getStepX() * (gap.getX() + 0.5 - m.getX()) + way.getStepZ() * (gap.getZ() + 0.5 - m.getZ())) - 0.5;
        // While there is a way on, only from the edge.
        if (super.going(m) && before > EDGE) return;
        face(m, way.getStepX(), way.getStepZ(), 180);
        m.getNavigation().stop();
        over = Vec3.atBottomCenterOf(far);
        crossing = CROSSING;
    }
}
