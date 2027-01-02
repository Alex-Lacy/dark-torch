package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.walk.Walk;
import darktorch.garden.makeshift.walk.Walks;

/** Mercystone, which goes about like a bucket too full to carry: how it walks, answers a hand and a knock, and shakes itself. */
public final class MercyPoses {
    private MercyPoses() {}

    private static final Walk SLOSH = Walks.of(Family.MERCY);
    /** Pixels: how high it steps, how far its belly swings fore and aft against its feet, and its head after it. Degrees its belly tilts as it goes. */
    private static final float STEP = 1, REACH = 3, SWINGS = 4, HEAD_SWINGS = 3, TILTS = 7;
    /** How far behind its belly its head is, as a part of the swing. */
    private static final float LATE = 0.25f;
    /** Degrees each way it shakes itself, light and heavy, how many times, and how many ticks each takes. */
    private static final float SHAKES = 25, TIMES = 4, EACH = 6;

    /** Its feet step on, its belly swings behind them and then past them, and its head comes after. */
    public static final WalkPose WALK = MercyPoses::slosh;

    private static void slosh(Body b, float p, WalkPose.Going g) {
        float u = part(p, 0, SLOSH.hold), w = g.walking(), in = held(u, 0, 0.2f, 0.8f, 1);
        b.forward = SLOSH.stride * smooth(u);
        FamiliesTwoPoses.steps(b, u, REACH * w, STEP * w);
        b.up += STEP * (bump(part(u, 0, 0.5f)) + bump(part(u, 0.5f, 1))) * w;
        b.z[BELLY] = -SWINGS * wave(u) * w;
        b.pitched[BELLY] = -TILTS * wave(u) * w;
        b.z[HEAD] = -HEAD_SWINGS * wave(u - LATE) * in * w;
        b.squash(BELLY, 1 - 0.08f * Math.abs(wave(u)) * w);
    }

    /** Down with a squelch, and then it shakes like a dog. */
    public static void pat(Body b, float t) {
        float down = held(t, 0, 3, 4, 8);
        b.squash(1 - 0.3f * down);
        b.squash(1 + 0.08f * bump(part(t, 6, 11)));
        shakes(b, t - 10, 16, 20);
    }

    /** A fall: right down, and it wobbles as it comes up. */
    public static void knocked(Body b, float t) {
        b.squash(1 - 0.45f * held(t, 0, 2, 4, 9));
        b.squash(1 + 0.12f * shake(Math.max(0, t - 8), 8, 26));
    }

    /** From its head down, dying away as {@code lasts} runs out. Each block hears of it a little after the one above. */
    private static void shakes(Body b, float t, float lasts, float degrees) {
        if (t <= 0) return;
        float on = held(t, 0, 2, lasts - 5, lasts);
        for (int i = 0; i < 3; i++) b.turned[i] += degrees * (0.6f + 0.2f * i) * wave((t - (2 - i) * 0.7f) / EACH) * on;
    }

    /** It leans to whoever it was, reaches out, and pats them twice. */
    static void patsBack(Body b, float t) {
        FamiliesTwoPoses.quiet(b);
        float on = held(t, 2, 8, 22, 30), pats = bump(part(t, 8, 13)) + bump(part(t, 14, 19));
        mitt(b, 0, on, 1.5f, 8 - 3 * pats, 9);
        b.lean += 9 * on;
        b.squash(1 - 0.1f * bump(part(t, 0, 5)));
        b.pitched[HEAD] += 6 * pats;
        b.lookX = 0;
    }

    /** One mitt out in front, for anybody to take. */
    static void holdsOut(Body b, float t) {
        FamiliesTwoPoses.quiet(b);
        float on = held(t, 1, 8, 31, 39);
        mitt(b, 0, on, 2, 1.5f + 0.5f * wave(t / 16), 9);
        b.lean += 5 * on;
        b.rolled[HEAD] += 9 * on;
        b.squash(1 - 0.12f * bump(part(t, 0, 6)));
        b.lookY = Math.max(b.lookY, 0.8f * on);
    }

    /** Four shakes, and stops dead. A heavy one can't get so far round. */
    static void shakesOff(Body b, float t, float light) {
        float on = held(t, 0, 3, TIMES * EACH - 1, TIMES * EACH), far = SHAKES * (0.6f + 0.4f * light);
        for (int i = 0; i < 3; i++) b.turned[i] += far * wave((t - (2 - i) * 0.5f) / EACH) * on;
        b.squash(1 - 0.07f * on);
        b.shut = Math.max(b.shut, on);
        b.up += 1.5f * light * Math.abs(wave(t / EACH)) * on;
    }
}
