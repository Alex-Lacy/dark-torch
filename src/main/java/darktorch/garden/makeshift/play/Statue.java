package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;

/** On gilt marble feet, with too little light to be admired in, it stands quite still where it was, and goes on when the light comes back. */
final class Statue implements Doing {
    private static final int DIM = 3;

    private static boolean dim(Makeshift m) {
        return m.family(Makeshift.FEET) == Family.GILT && (m.level().getMaxLocalRawBrightness(m.blockPosition()) <= DIM || Stilts.drunk(m) >= 2);
    }

    @Override
    public boolean wants(Makeshift m) {
        return PlayActs.free(m) && !Knocked.sliding(m) && dim(m);
    }

    @Override
    public void start(Makeshift m) {
        m.walk().halt(m);
    }

    @Override
    public void tick(Makeshift m, int t) {
        // Knocked or patted, it goes back to how it stood.
        if (m.act() == 0) m.act(PlayActs.STATUE);
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return !PlayActs.free(m) || t % 10 == 9 && !dim(m);
    }

    @Override
    public int act() {
        return PlayActs.STATUE;
    }

    @Override
    public boolean holds() {
        return true;
    }
}
