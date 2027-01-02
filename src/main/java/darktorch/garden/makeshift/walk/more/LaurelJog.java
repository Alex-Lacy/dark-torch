package darktorch.garden.makeshift.walk.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.walk.Held;
import darktorch.garden.makeshift.walk.Walk;
import net.minecraft.world.phys.Vec3;

/** Laurelwood: jogs without ever stopping, and hops up a step without breaking stride. */
public final class LaurelJog extends Walk {
    private static final double DRAWS = 0.6;
    /** Up at this many blocks a tick it clears one block, and it sets off for one from this near, in blocks. */
    private static final double HOP = 0.44, NEAR = 1.1;
    /** Higher than this is a step. */
    private static final double STEP = 0.6;

    public LaurelJog() {
        super(10, 10.4f, 1);
        floats = true;
        draws = DRAWS;
    }

    @Override
    protected void step(Makeshift m, Vec3 to) {
        if (Held.still(m)) return;
        double rise = to.y - m.getY();
        if (m.onGround() && rise > STEP && to.subtract(m.position()).horizontalDistance() < NEAR) m.setDeltaMovement(m.getDeltaMovement().x, HOP, m.getDeltaMovement().z);
        // It climbs only out of water. Up a step, it has its hop.
        climbs = m.isInWater() ? 1 : 0;
        super.step(m, to);
        climbs = 1;
    }
}
