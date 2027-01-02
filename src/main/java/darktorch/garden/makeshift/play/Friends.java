package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import org.jspecify.annotations.Nullable;

/** Goes over to its best friend: to greet it when they've been apart, and otherwise, now and then, to stand beside it. */
public final class Friends implements Doing {
    private static final double SEES = 20, APART = 9, BESIDE = 1.1;
    private static final int LONGEST = 300, REST = 600, SOON = 40;

    private @Nullable Makeshift friend;
    private boolean apart, met;
    private long next;

    @Override
    public boolean wants(Makeshift m) {
        if (!PlayActs.idle(m) || m.stays) return false;
        friend = Habits.friend(m, SEES);
        if (friend == null || friend.distanceTo(m) > APART) apart = true;
        long now = m.level().getGameTime();
        return friend != null && !friend.isRemoved() && (apart || now >= next && friend.distanceTo(m) > BESIDE + 0.6);
    }

    @Override
    public void start(Makeshift m) {
        met = false;
        m.walk().go(m, friend.position());
    }

    @Override
    public void tick(Makeshift m, int t) {
        if (met || friend.isRemoved()) return;
        if (friend.distanceTo(m) < BESIDE + 0.4) {
            met = true;
            m.walk().halt(m);
            Knocked.turn(m, friend.position().subtract(m.position()));
            Habits.settlesBeside(m, apart);
            if (!apart) return;
            apart = false;
            PlayActs.play(m, PlayActs.GREET);
            if (PlayActs.idle(friend)) {
                Knocked.turn(friend, m.position().subtract(friend.position()));
                PlayActs.play(friend, PlayActs.GREET);
            }
        } else if (t % 20 == 19) m.walk().go(m, friend.position());
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return met || t > LONGEST || friend.isRemoved();
    }

    @Override
    public void stop(Makeshift m) {
        // Called away on the way there, it soon sets off again.
        next = m.level().getGameTime() + (met ? REST + m.getRandom().nextInt(REST) : SOON);
        m.walk().halt(m);
    }
}
