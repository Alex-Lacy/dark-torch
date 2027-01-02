package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;
import static darktorch.garden.makeshift.play.client.more.FamiliesOnePoses.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.game.GameActs;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.more.StarHover;
import net.minecraft.util.Mth;

/** Star: off the ground, with air between its blocks, always. It only comes down to sleep, to be rebuilt, and to stand in a stack. */
public final class StarPoses {
    private StarPoses() {}

    /** Pixels off the ground, and between its blocks; and how far it goes up and down, and in how many ticks. */
    private static final float HIGH = 5, APART = 2, BOBS = 1, EVERY = 40;
    /** Degrees it leans into a turn, for how many degrees turned in a tick, and how much of all this it can take up in a tick. */
    private static final float LEANS = 4, TURNING = 6, SETTLES = 0.12f, TAKEN = 0.2f;

    public static final WalkPose WALK = StarPoses::glides;
    private static final float STRIDE = new StarHover().stride;

    private static void glides(Body b, float p, WalkPose.Going g) {
        b.forward = STRIDE * p;
        b.lean += 3 * g.walking();
    }

    private static final class Up {
        final Clock clock = new Clock();
        float much = -1, over;
    }

    private static final class Borne {
        final Clock clock = new Clock();
        float much, way = 1;
    }

    private static boolean comesDown(Makeshift m) {
        int act = m.act();
        return m.stilts() || m.isNoGravity() || act >= 10 && act < 30 || act == GameActs.STACKED || act >= GameActs.BOING && act <= GameActs.TROUBLED;
    }

    static void hovers(Body b, Makeshift m, float partial) {
        Up u = (Up) m.notes.computeIfAbsent("hovers", k -> new Up());
        float since = u.clock.since(m, partial);
        // Seen for the first time, it is already as it should be.
        if (u.much < 0) u.much = comesDown(m) ? 0 : 1;
        u.much = after(u.much, comesDown(m) ? 0 : 1, SETTLES * since);
        float turning = Mth.wrapDegrees(m.yBodyRot - m.yBodyRotO);
        u.over = after(u.over, -LEANS * Math.clamp(turning / TURNING, -1, 1), 0.6f * since);
        float on = smooth(u.much);
        // Its two gaps breathe a little after it does.
        float now = m.tickCount + partial + m.getId() * 7;
        b.up += (HIGH + BOBS * wave(now / EVERY)) * on;
        b.gap[BELLY] += (APART + 0.3f * wave(now / EVERY - 0.15f)) * on;
        b.gap[HEAD] += (APART + 0.4f * wave(now / EVERY - 0.3f)) * on;
        if (!m.stilts()) b.stub *= 1 - 0.6f * on;
        b.tip += u.over * on;
        b.askew *= 1 - 0.5f * on;
    }

    /** Its dots go wide, and it is drawn up after the sparks. */
    public static void pat(Body b, float t) {
        float on = held(t, 0, 4, 20, 28);
        b.dotsWide = Math.max(b.dotsWide, on);
        b.up += 1.5f * on;
        b.gap[BELLY] += on;
        b.gap[HEAD] += on;
        b.turned[HEAD] += 12 * wave(t / 24) * on;
    }

    /** Borne along upright with its mitts out, for as long as it goes on, and settled again after it. */
    static void borne(Body b, Makeshift m, float partial) {
        Borne at = (Borne) m.notes.computeIfAbsent("borne", k -> new Borne());
        boolean on = m.act() == PlayActs.KNOCKED_ON, goes = on || m.act() == PlayActs.KNOCKED;
        if (goes) at.way = on ? 1 : -1;
        at.much = after(at.much, goes ? 1 : 0, (goes ? TAKEN : SETTLES) * at.clock.since(m, partial));
        if (at.much <= 0) return;
        float much = smooth(at.much), t = m.tickCount + partial;
        b.lean += at.way * -6 * much;
        b.gap[BELLY] += 0.8f * much;
        b.gap[HEAD] += 1.4f * much;
        b.tip += 4 * wave(t / 30) * much;
        mitts(b, much, 6.5f, 1.5f + wave(t / 24), 0);
        b.dotsWide = Math.max(b.dotsWide, 0.5f * much);
    }

    /** The jolt it starts with. The rest of it lasts as long as it drifts: see {@link #borne}. */
    public static void knocked(Body b, float t, float way) {
        b.lean += way * 5 * bump(part(t, 0, 8));
        b.gap[HEAD] += bump(part(t, 0, 10));
    }

    /** Its head lifts, goes once all the way round it, looking out, and sets itself down again. */
    static void orbit(Body b, float t, float light) {
        float far = 10 * smooth(part(t, 6, 14)) * (1 - smooth(part(t, 36, 44))), round = 360 * smooth(part(t, 8, 42));
        float a = round * Mth.DEG_TO_RAD, lifts = held(t, 0, 6, 42, 48);
        b.gap[HEAD] += (2 + 3 * light) * lifts;
        b.x[HEAD] += far * Mth.sin(a);
        b.z[HEAD] += far * Mth.cos(a);
        b.turned[HEAD] += round;
        // The rest leans the other way, and a heavy head pulls it further.
        b.tip += (3 + 5 * (1 - light)) * Mth.sin(a) * -part(far, 0, 10);
        mitts(b, held(t, 4, 10, 40, 47), 6, 3, 0);
        b.squash(1 - 0.1f * bump(part(t, 44, 48)));
    }
}
