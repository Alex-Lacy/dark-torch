package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import java.util.ArrayDeque;
import org.jspecify.annotations.Nullable;

/** The echo: whatever the nearest makeshift does, it does too, two seconds late. */
public final class EchoWant implements Doing {
    private static final double HEARS = 8;
    public static final int LATE = 40;
    private static final int LONGEST = 600, REST = 120;

    private record Heard(int act, float yaw, long at) {}

    private final ArrayDeque<Heard> heard = new ArrayDeque<>();
    private @Nullable Makeshift other;
    private long began, next;

    @Override
    public boolean wants(Makeshift m) {
        other = nearest(m);
        return m.level().getGameTime() >= next && other != null && PlayActs.idle(m) && !Knocked.sliding(m);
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
        if (PlayActs.echoes(other.act()) && since != began) {
            began = since;
            if (other.mark() != m.mark()) heard.add(new Heard(other.act(), other.yBodyRot, since));
        }
        // It does as others do, but not so much that it never does anything of its own.
        if (Learning.late(m)) heard.clear();
        if (heard.isEmpty()) Performs.within(m);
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
        // Room for a nap, or a game of its own.
        next = m.level().getGameTime() + REST;
        // What lasts until something ends it ends here.
        if (PlayActs.echoes(m.act()) && PlayActs.length(m.act()) == 0) m.act(0);
    }
}
