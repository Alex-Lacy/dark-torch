package darktorch.garden.makeshift.game.visit;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.life.Living;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The end of a visit: it waves, walks off, and is gone in a puff of soot. A game it is in the middle of is finished first. */
final class Leaves implements Doing {
    private static final double THERE = 1.5;
    private static final int AGAIN = 20;

    private @Nullable Vec3 to;

    @Override
    public boolean wants(Makeshift m) {
        return Visits.leaving(m) && !m.headOut();
    }

    @Override
    public void start(Makeshift m) {
        m.walk().halt(m);
        to = null;
        m.act(Visits.WAVES_OFF);
    }

    @Override
    public void tick(Makeshift m, int t) {
        if (!(m.notes.get(Visits.NOTE) instanceof Visit v)) return;
        if (t < Visits.WAVING) {
            Player p = v.player();
            if (p != null) Living.turn(m, p.position(), 15);
            return;
        }
        if (to == null) to = v.away(m);
        if (to == null || t > Visit.WALKS_OFF || m.position().distanceTo(to) < THERE) {
            // The rest of its tick still wants a body.
            v.away.add(m);
            return;
        }
        if (t % AGAIN == 0 && !m.walk().going(m) || t == Visits.WAVING) m.walk().go(m, to);
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return !Visits.leaving(m);
    }

    @Override
    public void stop(Makeshift m) {
        m.walk().halt(m);
        if (m.act() == Visits.WAVES_OFF) m.act(Acts.NONE);
        m.home = m.position();
    }

    @Override
    public boolean holds() {
        return true;
    }
}
