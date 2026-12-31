package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;
import static darktorch.garden.makeshift.play.client.more.FamiliesOnePoses.*;

import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.walk.more.SlimeSquelch;

/** Slime: everything it does it does twice, the second time smaller. */
public final class SlimePoses {
    private SlimePoses() {}

    /** Its feet are held until here, and it is down again there. */
    private static final float LETS_GO = 0.4f, DOWN = 0.65f, STILL = 0.85f;
    /** How tall it is pulled out to, how far its head gets ahead of its feet, and how high it goes as they let go, in pixels. */
    private static final float PULLED = 1.3f, AHEAD = 5, HIGH = 3;
    /** Ticks in one wobble. */
    private static final float WOBBLES = 6.5f;

    public static final WalkPose WALK = SlimePoses::squelch;
    private static final float STRIDE = new SlimeSquelch().stride;

    private static void squelch(Body b, float p, WalkPose.Going g) {
        float w = g.walking() * (1 - g.air()), pulls = smooth(part(p, 0, LETS_GO)) * (1 - smooth(part(p, LETS_GO, LETS_GO + 0.1f))) * w;
        float hop = part(p, LETS_GO, DOWN);
        b.forward = STRIDE * smooth(hop);
        b.up = HIGH * 4 * hop * (1 - hop) * w;
        float tall = keys(p, 0, 1, LETS_GO, PULLED, LETS_GO + 0.1f, 1.04f, DOWN, 1, 0.70f, 0.8f, 0.76f, 1.1f, 0.81f, 0.95f, STILL, 1);
        b.squash(some(w, tall));
        b.z[BELLY] += AHEAD * 0.45f * pulls;
        b.z[HEAD] += AHEAD * pulls;
        b.pitched[BELLY] += 8 * pulls;
        b.pitched[HEAD] += 6 * pulls;
        // Down from any height, it only gives.
        b.squash(1 - 0.35f * bump(part(g.landed(), 0, 5)) + 0.16f * bump(part(g.landed(), 5, 9)));
    }

    private static void wobbles(Body b, float t, float much, float lasts) {
        float a = much * shake(t, WOBBLES, lasts);
        b.squash(FEET, 1 - a);
        b.squash(BELLY, 1 + a);
        b.squash(HEAD, 1 - 0.6f * a);
    }

    /** It sticks to the hand, comes away after it, and snaps back. */
    static void pulledAfter(Body b, float t) {
        float after = keys(t, 0, 0, 3, 0, 10, 1, 12, 0);
        b.z[HEAD] += 3 * after;
        b.z[BELLY] += 1.5f * after;
        b.pitched[HEAD] -= 9 * after;
        b.squash(1 + 0.12f * after);
        b.squash(1 - 0.12f * held(t, 0, 2, 3, 5));
        if (t > 12) wobbles(b, t - 12, 0.2f, 17);
    }

    public static void pat(Body b, float t) {
        pulledAfter(b, t);
    }

    /** It gives where it is struck, and does not move. */
    public static void knocked(Body b, float t) {
        b.squash(1 - 0.22f * held(t, 0, 2, 3, 7));
        wobbles(b, t, 0.24f, 36);
        b.shut = 0;
        b.dotsWide = Math.max(b.dotsWide, 0.7f * held(t, 0, 3, 20, 30));
    }

    /** Its face is in it. Both of them wobble together, and then off it comes, long, and lands flat. */
    static void stuck(Body b, float t) {
        float on = held(t, 0, 2, 19, 21);
        b.lean += 11 * on;
        b.z[HEAD] += 1.5f * on;
        wobbles(b, Math.min(t, 21), 0.2f * on, 60);
        mitts(b, on, 6.5f, 2 + 2 * wave(t / 5), 2);
        b.squash(1 + 0.26f * bump(part(t, 19, 28)));
        b.lean -= 12 * bump(part(t, 21, 31));
        b.squash(1 - 0.28f * bump(part(t, 30, 36)));
    }

    /** Three jiggles where it stands. */
    static void wobble(Body b, float t, float light) {
        float[] high = {0.15f, 0.08f, 0.03f};
        float big = 0.45f + 0.95f * light;
        for (int k = 0; k < 3; k++) {
            float u = part(t, k * 10, k * 10 + 10);
            if (u <= 0 || u >= 1) continue;
            float a = high[k] * big * wave(u);
            b.squash(1 + a);
            b.tip += (k % 2 == 0 ? 60 : -60) * a * 0.5f;
        }
        b.up += 2.5f * light * bump(part(t, 0, 8));
        mitts(b, held(t, 0, 3, 22, 29), 6, 1 + 2 * wave(t / 10), 1);
    }
}
