package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import java.util.ArrayDeque;
import org.jspecify.annotations.Nullable;

/** The echo: whatever the nearest makeshift does, it does too, two seconds late. */
final class EchoWant implements Doing {
    private static final double HEARS = 8;
    static final int LATE = 40;
    private static final int LONGEST = 600;

    private record Heard(int act, float yaw, long at) {}

    private final ArrayDeque<Heard> heard = new ArrayDeque<>();
    private @Nullable Makeshift other;
    private long began;

    @Override
    public boolean wants(Makeshift m) {
        other = nearest(m);
        return other != null && PlayActs.idle(m) && !Knocked.sliding(m);
    }

    private static @Nullable Makeshift nearest(Makeshift m) {
        Makeshift best = null;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(HEARS), o -> o != m && m.hasLineOfSight(o))) if (best == null || o.distanceToSqr(m) < best.distanceToSqr(m)) best = o;
        return best;
    }

    @Override
    public void start(Makeshift m) {
        heard.clear();
        began = -1;
        m.walk().halt(m);
        Knocked.turn(m, other.position().subtract(m.position()));
    }

    @Override
    public void tick(Makeshift m, int t) {
        long now = m.level().getGameTime(), since = now - (long) other.into(0);
        // Only what it does in play: it doesn't go to sleep because another did, and it doesn't echo an echo.
        if (PlayActs.ours(other.act()) && since != began) {
            began = since;
            if (other.mark() != m.mark()) heard.add(new Heard(other.act(), other.yBodyRot, since));
        }
        if (heard.isEmpty() || heard.peek().at + LATE > now) return;
        Heard h = heard.poll();
        if (!PlayActs.free(m) || Knocked.sliding(m)) return;
        Move move = Move.ofAct(h.act);
        if (move != null) Learning.perform(m, move);
        else if (h.act >= PlayActs.HABIT && h.act < PlayActs.GREET) Habits.show(m, h.act - PlayActs.HABIT);
        else {
            PlayActs.play(m, h.act);
            if (h.act == PlayActs.SING) Noise.sing(m, 12, 0.7f);
        }
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return other.isRemoved() || other.distanceTo(m) > HEARS + 2 || t > LONGEST && heard.isEmpty() || !PlayActs.free(m);
    }

    @Override
    public void stop(Makeshift m) {
        if (m.act() == PlayActs.PEEK || m.act() == PlayActs.STARE || m.act() == PlayActs.STATUE) m.act(0);
    }
}
