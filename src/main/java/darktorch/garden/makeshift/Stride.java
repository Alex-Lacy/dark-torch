package darktorch.garden.makeshift;

import darktorch.garden.makeshift.walk.Walk;
import net.minecraft.util.Mth;

/**
 * Where a makeshift is in its walk, on the side that draws it. The cycle is driven by how far it has gone. Going slower than its walk's own
 * speed, it makes its moves as fast as ever and waits longer in the still part of the cycle, so nothing plays in slow motion.
 */
public final class Stride {
    /** Further than this in a tick, it was put there. In blocks. */
    private static final double PUT = 1;
    /** Stood this many ticks, it has stopped. */
    private static final int STOPPED = 2;

    /** Cycles walked as posed, and cycles' worth of ground covered: they agree at its own speed. */
    private double posed, posed0, gone, gone0;
    /** Pixels the drawn body is still off from where it stands, closing. */
    private float slip, slip0;
    private float going, going0, air, air0;
    private int still, aloft;
    /** Ticks since it last came down from a real fall or leap. */
    private int landed = 100;
    private double x, y, z;
    private boolean begun;

    void tick(Makeshift m, Walk walk) {
        double dx = m.getX() - x, dz = m.getZ() - z, far = Math.sqrt(dx * dx + dz * dz);
        x = m.getX();
        y = m.getY();
        z = m.getZ();
        if (!begun || far > PUT) {
            begun = true;
            far = 0;
            posed = gone = Math.ceil(posed);
            slip = 0;
        }
        posed0 = posed;
        gone0 = gone;
        slip0 = slip;
        going0 = going;
        air0 = air;
        slip *= 0.7f;
        boolean moving = far > 0.002, up = !m.onGround() && !m.isInWater() && !m.horizontalCollision;
        still = moving ? 0 : still + 1;
        going = Mth.approach(going, still < STOPPED ? 1 : 0, 0.25f);
        aloft = up ? aloft + 1 : aloft;
        if (!up) {
            landed = aloft > 4 ? 0 : landed + 1;
            aloft = 0;
        }
        air = Mth.approach(air, aloft > 1 ? 1 : 0, 0.34f);

        double d = far * 16 / walk.stride, pace = 1.0 / walk.cycle;
        if (walk.hold >= 1) {
            // It has no still part, so it takes shorter steps instead.
            if (moving) posed += Math.max(d, pace);
            gone = posed;
            return;
        }
        gone += d;
        double cycle = Math.floor(posed), into = posed - cycle;
        if (moving || into > 0) posed = Math.min(posed + Math.max(d, pace), Math.max(cycle + walk.hold, gone));
        if (gone - posed > 0.5) posed += (gone - posed) * 0.2;
        if (landed == 0 || still >= STOPPED && (into == 0 || posed - cycle >= walk.hold)) {
            double end = into == 0 ? cycle : cycle + 1;
            slip += (float) (end - gone) * walk.stride;
            slip0 = slip;
            posed = posed0 = gone = gone0 = end;
        }
    }

    /** How far through the cycle, 0 to 1. */
    public float phase(float partial) {
        return (float) Mth.frac(Mth.lerp(partial, posed0, posed));
    }

    /** Pixels forward from where it stands to where this cycle began. What is planted there then stays put on the ground. */
    public float back(float partial, Walk walk) {
        double p = Mth.lerp(partial, posed0, posed);
        return (float) (Math.floor(p) - Mth.lerp(partial, gone0, gone)) * walk.stride + Mth.lerp(partial, slip0, slip);
    }

    /** 0 standing, 1 walking. */
    public float going(float partial) {
        return Mth.lerp(partial, going0, going);
    }

    /** 0 on something, 1 off the ground by leaping or falling. */
    public float air(float partial) {
        return Mth.lerp(partial, air0, air);
    }

    public float landed(float partial) {
        return landed + partial;
    }
}
