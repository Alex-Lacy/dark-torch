package darktorch.garden.makeshift.walk;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Acts;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Hops along the flat, and crouches and leaps at anything higher, up to two blocks, or three off something with a spring in it. */
public final class WoolBounce extends Walk {
    /** Ticks it crouches before a leap. */
    private static final int CROUCH = 3;
    /** Up at this many blocks a tick, it clears three blocks, two, and one; and how much harder it goes up off a spring. */
    private static final double THREE = 0.75, TWO = 0.62, ONE = 0.46, SPRUNG = 0.1;
    /** How high it gets, in blocks, off anything, and off a spring. */
    private static final float HIGH = 2.1f, HIGHER = 3.1f;

    private int crouch;

    WoolBounce() {
        super(12, 14.4f, 0.99f);
        climbs = HIGHER;
        floats(0.3);
    }

    /** Beds, slime and wool throw it higher. */
    public static boolean springs(BlockState under) {
        return under.getBlock() instanceof BedBlock || under.is(Blocks.SLIME_BLOCK) || under.is(BlockTags.WOOL);
    }

    @Override
    public double climbsOff(BlockState under) {
        return springs(under) ? HIGHER : HIGH;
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
            boolean sprung = springs(m.level().getBlockState(m.getOnPos()));
            m.setDeltaMovement(0, rise > HIGH ? THREE : (rise > 1.2 ? TWO : ONE) + (sprung ? SPRUNG : 0), 0);
        }
        // It climbs only out of water. Up a wall, it has its leap or nothing.
        climbs = m.isInWater() ? 1 : 0;
        super.step(m, to);
        climbs = HIGHER;
    }
}
