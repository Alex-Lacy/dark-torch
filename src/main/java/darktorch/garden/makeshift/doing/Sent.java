package darktorch.garden.makeshift.doing;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.walk.Held;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Goes where it was told to, by its own walk. */
final class Sent implements Doing {
    private static final double THERE = 0.8;
    private static final int TRIES = 12;

    private @Nullable Vec3 to;
    private int tries;

    @Override
    public boolean wants(Makeshift m) {
        return m.sent != null;
    }

    @Override
    public void start(Makeshift m) {
        to = m.sent;
        tries = 0;
        m.walk().go(m, to);
    }

    @Override
    public void tick(Makeshift m, int t) {
        if (m.sent != null && m.sent != to) start(m);
        // Stopped to look at something, it hasn't failed to get there.
        else if (t % 10 == 9 && !m.walk().going(m) && !Held.still(m)) {
            tries++;
            m.walk().go(m, to);
        }
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return m.sent == null || tries > TRIES || m.position().subtract(to).horizontalDistance() < THERE && Math.abs(m.getY() - to.y) < 1.2 && !m.walk().going(m);
    }

    @Override
    public void stop(Makeshift m) {
        m.walk().halt(m);
        m.sent = null;
        m.home = m.position();
    }

    @Override
    public boolean holds() {
        return true;
    }
}
