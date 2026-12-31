package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;

/** Plays one of its signature moves, now and then. */
final class Performs implements Doing {
    private static final int REST = 160, RANGE = 200;

    private long next;

    @Override
    public boolean wants(Makeshift m) {
        long now = m.level().getGameTime();
        if (next == 0) next = now + 60 + m.getRandom().nextInt(RANGE);
        return now >= next && PlayActs.idle(m) && m.onGround() && !Knocked.sliding(m);
    }

    @Override
    public void start(Makeshift m) {
        Learning.perform(m, Learning.next(m));
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return !Learning.performing(m);
    }

    @Override
    public void stop(Makeshift m) {
        next = m.level().getGameTime() + REST + m.getRandom().nextInt(RANGE);
    }

    @Override
    public boolean holds() {
        return true;
    }
}
