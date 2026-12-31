package darktorch.garden.makeshift.walk.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.walk.Walk;
import net.minecraft.world.phys.Vec3;

/** Mercystone: sloshes along like a full bucket. It floats with little more than its head out, and is quicker in water than out of it. */
public final class MercySlosh extends Walk {
    /** How much of it is under water, in blocks, and how much quicker it is there. */
    private static final double DRAWS = 0.9, SWIMS = 1.33;

    private boolean swims;

    public MercySlosh() {
        super(18, 14.4f, 0.85f);
        floats = true;
        draws = DRAWS;
    }

    @Override
    public double pace() {
        return super.pace() * (swims ? SWIMS : 1);
    }

    @Override
    protected void step(Makeshift m, Vec3 to) {
        swims = m.isInWater();
        super.step(m, to);
    }
}
