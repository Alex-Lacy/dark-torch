package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;

/** On feet of night, with rain falling on it, it stands quite still and looks up, and goes on when the rain has passed. */
public final class NightStands implements Doing {
    private static boolean stands(Makeshift m) {
        return m.family(Makeshift.FEET) == Family.NIGHT && FamiliesOne.rainedOn(m);
    }

    @Override
    public boolean wants(Makeshift m) {
        return PlayActs.free(m) && !m.headOut() && m.ride().lengthSquared() == 0 && !Knocked.sliding(m) && stands(m);
    }

    @Override
    public void start(Makeshift m) {
        m.walk().halt(m);
    }

    @Override
    public void tick(Makeshift m, int t) {
        // Knocked or patted, it goes back to how it stood.
        if (m.act() == 0) m.act(FamiliesOne.STANDS_IN_RAIN);
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return !PlayActs.free(m) || t % 10 == 9 && !stands(m);
    }

    @Override
    public int act() {
        return FamiliesOne.STANDS_IN_RAIN;
    }
}
