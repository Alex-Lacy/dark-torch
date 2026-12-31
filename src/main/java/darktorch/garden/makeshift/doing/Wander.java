package darktorch.garden.makeshift.doing;

import darktorch.garden.makeshift.Makeshift;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

/** Potters about near home. */
final class Wander implements Doing {
    private static final double ROAMS = 12;
    private static final int LONGEST = 400;

    @Override
    public boolean wants(Makeshift m) {
        return !m.stays && m.getRandom().nextInt(6) == 0;
    }

    @Override
    public void start(Makeshift m) {
        Vec3 to = m.home != null && m.position().distanceTo(m.home) > ROAMS ? m.home : LandRandomPos.getPos(m, 6, 3);
        if (to != null) m.walk().go(m, to);
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return m.stays || t > LONGEST || !m.walk().going(m);
    }

    @Override
    public void stop(Makeshift m) {
        m.walk().halt(m);
    }
}
