package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;

/** Plays its signature moves and what it has learned, in turn, each after a moment's warning. {@link Learning} says when one is due. */
public final class Performs implements Doing {
    public static boolean ready(Makeshift m) {
        return PlayActs.idle(m) && m.onGround() && !Knocked.sliding(m) && Learning.due(m);
    }

    /** What its mark wants can go on for minutes. Then it plays one in the middle of that, whatever it is standing there doing. */
    public static void within(Makeshift m) {
        if (m.act() != 0 && m.act() != PlayActs.STARE && m.act() != PlayActs.PEEK) return;
        if (m.onGround() && !Knocked.sliding(m) && !Learning.performing(m) && Learning.due(m)) Learning.tell(m, Learning.next(m));
    }

    @Override
    public boolean wants(Makeshift m) {
        return ready(m);
    }

    @Override
    public void start(Makeshift m) {
        Learning.tell(m, Learning.next(m));
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return !Learning.performing(m);
    }

    @Override
    public boolean holds() {
        return true;
    }
}
