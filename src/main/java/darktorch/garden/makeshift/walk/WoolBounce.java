package darktorch.garden.makeshift.walk;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Acts;
import net.minecraft.world.phys.Vec3;

/** Hops along the flat, and crouches and leaps at anything higher, up to two blocks. */
final class WoolBounce extends Walk {
    /** Ticks it crouches before a leap. */
    private static final int CROUCH = 3;
    /** Up at this many blocks a tick, it clears two blocks, and one. */
    private static final double TWO = 0.62, ONE = 0.46;

    private int crouch;

    WoolBounce() {
        super(12, 14.4f, 0.99f);
        climbs = 2.1f;
        floats(0.3);
    }

    @Override
    protected void step(Makeshift m, Vec3 to) {
        double rise = to.y - m.getY(), dx = to.x - m.getX(), dz = to.z - m.getZ();
        if (m.onGround() && rise > 0.6 && dx * dx + dz * dz < 1.3) {
            if (crouch == 0) m.act(Acts.CROUCH);
            face(m, dx, dz, 30);
            if (++crouch <= CROUCH) {
                m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
                return;
            }
            crouch = 0;
            m.setDeltaMovement(0, rise > 1.2 ? TWO : ONE, 0);
        }
        // It climbs only out of water. Up a wall, it has its leap or nothing.
        climbs = m.isInWater() ? 1 : 0;
        super.step(m, to);
        climbs = 2.1f;
    }
}
