package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.client.Body;

/** The laurel: two hops with its mitts over its head, and right round. */
final class LaurelMarkPoses {
    private LaurelMarkPoses() {}

    /** Ticks a hop takes, and pixels wool goes up; then what the heaviest does. */
    private static final float HOP = 14, HIGH = 7, LEAST = 1.5f;
    /** Mitts straight up over its head: out from the middle, and up from the middle of its belly. */
    private static final float OVER_X = 3.6f, OVER_Y = 12.5f;

    static void cheer(Body b, float t, float light) {
        float on = held(t, 0, 4, 41, 47);
        hops(b, t, LEAST + (HIGH - LEAST) * light);
        overhead(b, on, t);
        b.turn += 360 * smooth(part(t, 29, 42));
        b.up += 1.5f * light * bump(part(t, 29, 42));
        b.lookY = Math.max(b.lookY, 0.6f * on);
    }

    /** One that joins in only hops. */
    static void joins(Body b, float t, float light) {
        hops(b, t, LEAST + (HIGH - LEAST) * light);
        overhead(b, held(t, 0, 4, 23, 29), t);
    }

    private static void hops(Body b, float t, float high) {
        for (int k = 0; k < 2; k++) {
            float s = t - k * HOP;
            if (s <= 0 || s >= HOP + 4) continue;
            float air = part(s, 3, HOP - 1), up = 4 * air * (1 - air);
            b.squash(1 - 0.16f * held(s, 0, 2, 2.5f, 4.5f));
            b.up += high * up;
            b.gap[HEAD] += 0.12f * high * up;
            b.squash(1 - 0.16f * bump(part(s, HOP - 1, HOP + 4)));
        }
    }

    private static void overhead(Body b, float on, float t) {
        mitts(b, on, OVER_X + 0.9f * Math.abs(wave(t / HOP)), OVER_Y, 0);
        b.pitched[HEAD] -= 7 * on;
    }

    /** Three claps, right out in front, with its dots on whoever they are for. */
    static void claps(Body b, float t) {
        float on = held(t, 0, 4, 25, 30), shut = Math.max(0, wave(t / 7 - 0.4f));
        mitts(b, on, 4.4f - 3 * shut, 4, 5.5f);
        b.squash(BELLY, 1 + 0.05f * shut * on);
        b.lean += 4 * shut * on;
        b.up += 1.2f * shut * on;
        b.lookY = Math.max(b.lookY, 0.7f * on);
    }
}
