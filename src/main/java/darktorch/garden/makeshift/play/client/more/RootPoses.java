package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.play.client.Hold;
import java.util.Arrays;

/** The root: down into the ground with a wriggle until only its head is out, and whoever pulls at it. */
final class RootPoses {
    private RootPoses() {}

    /** How far down it goes, in pixels, with its head's own bottom at the ground. */
    private static final float DEEP = STUB + SIZE[FEET] + SIZE[BELLY];
    private static final float WRIGGLES = 15, EVERY = 7;
    /** Everyone pulls at the same moment: ticks from one pull to the next. */
    private static final float PULL = 20;
    /** The move goes down no further than this. */
    private static final float SHALLOW = 6;

    private static void wriggles(Body b, float t, float much) {
        b.turned[FEET] += WRIGGLES * wave(t / EVERY) * much;
        b.turned[BELLY] -= WRIGGLES * wave(t / EVERY) * much;
        b.turned[HEAD] += 0.7f * WRIGGLES * wave(t / EVERY - 0.2f) * much;
        b.tip += 3 * wave(t / EVERY) * much;
    }

    static void plants(Body b, float t) {
        still(b);
        // By fits and starts: down a little with each wriggle.
        float p = part(t, 2, 29);
        b.up = -DEEP * Math.clamp(p + 0.035f * wave(t / EVERY * 2), 0, 1);
        wriggles(b, t, held(t, 0, 3, 25, 30));
        mitts(b, held(t, 0, 4, 14, 20), 6, 5, 0);
        b.sprout = 0;
    }

    /** Only its head. It has all the time in the world to look about. */
    static void planted(Body b, float t) {
        sunk(b);
        b.sprout = out(part(t, 0, 8));
        b.squash(HEAD, 1 + 0.02f * wave(t / 50));
        b.turned[HEAD] += 32 * wave(t / 130) * smooth(part(t, 10, 30));
        b.lookY = Math.max(b.lookY, 0.4f);
    }

    /** It comes up a little with each pull and goes down again, its dots screwed up. */
    static void tugged(Body b, float t, Makeshift m) {
        sunk(b);
        b.sprout = 1;
        float pull = pulls(t, m), more = part(t, 0, 60);
        b.up += (1 + 2.5f * more) * pull;
        b.squash(HEAD, 1 + 0.16f * pull);
        b.tip += (1 + 4 * more) * wave(t / 9);
        for (int k = 0; k < 2; k++) b.shutEach[k] = Math.max(b.shutEach[k], 0.5f * pull);
    }

    private static void sunk(Body b) {
        still(b);
        b.stub = STUB;
        Arrays.fill(b.stubLean, 0);
        b.up = -DEEP;
        mitts(b, 0, 0, 0, 0);
    }

    /** 0 slack, 1 hauling, at the same moment for everyone on the line. */
    private static float pulls(float t, Makeshift m) {
        float at = (m.level().getGameTime() % 100000 + t % 1) % PULL;
        return held(at, 0, 7, 12, PULL) * smooth(part(t, 0, 5));
    }

    /** Out all at once, right up off the ground, and round. */
    static void comesOut(Body b, float t, float light) {
        float free = part(t, 0, 4), up = bump(part(t, 2, 18));
        b.up += -DEEP * (1 - free) + (5 + 7 * light) * up;
        b.turn += 360 * smooth(part(t, 3, 18));
        mitts(b, held(t, 2, 6, 18, 28), 6.5f, 8, 0);
        b.gap[HEAD] += 1.5f * up;
        b.sprout = 1 - smooth(part(t, 16, 28));
        b.squash(1 - (0.24f - 0.12f * light) * bump(part(t, 17.5f, 25)));
        b.lookY = Math.max(b.lookY, held(t, 2, 6, 18, 28));
    }

    static void move(Body b, float t, float light) {
        float down = smooth(part(t, 2, 16)) * (1 - part(t, 41, 43.5f)), up = bump(part(t, 42, 52)), in = held(t, 0, 3, 14, 18);
        b.up += -SHALLOW * down + (2 + 7 * light) * up;
        wriggles(b, t, in * (0.6f + 0.6f * light));
        b.sprout = out(part(t, 14, 20)) * (1 - smooth(part(t, 48, 55)));
        b.turned[HEAD] += 34 * (held(t, 19, 23, 27, 31) - held(t, 29, 33, 37, 41));
        mitts(b, Math.max(in, held(t, 42, 44, 49, 54)), 6, 5, 0);
        b.squash(1 - (0.22f - 0.12f * light) * bump(part(t, 51.5f, 56)));
    }

    // ---- The others ----

    /** Both mitts on the one in front. */
    static void holdsOn(Body b, float t) {
        float on = smooth(part(t, 0, 7));
        mitts(b, on, 2.4f, 1, 6.5f);
        b.lean += 5 * on;
    }

    /** Heels in, and right back on them. */
    static void tugs(Body b, float t, Makeshift m) {
        float pull = pulls(t, m), in = smooth(part(t, 0, 5));
        mitts(b, 1, 2.4f, 1, 6.5f);
        b.lean += 5 - 5 * in + (4 * (1 - pull) - 20 * pull) * in;
        for (int k = 0; k < 2; k++) b.stubZ[k] += 2 * in;
        b.squash(1 - 0.1f * pull);
        b.pitched[HEAD] -= 8 * pull;
        b.shut = Math.max(b.shut, 0.8f * pull);
    }

    /** Down where it is, puffing. */
    static void tired(Body b, float t) {
        float on = held(t, 0, 7, 50, 59);
        b.stub *= 1 - on;
        b.squash(1 - 0.12f * bump(part(t, 4, 10)) - 0.06f * on);
        b.squash(BELLY, 1 + 0.08f * wave(t / 12) * on);
        b.pitched[HEAD] += 16 * on;
        b.lean += 4 * on;
        for (int k = 0; k < 2; k++) b.stubZ[k] += 2 * on;
        mitts(b, on, 4.4f, -2.5f, 2);
        b.shut = Math.max(b.shut, 0.45f * on);
    }

    /** Let go of all at once: over on its back, and up again. */
    static void falls(Body b, float t) {
        float over = part(t, 0, 8);
        backward(b, over, t);
        mitts(b, held(t, 0, 3, 28, 40), 7, 5, 0);
        for (int k = 0; k < 2; k++) b.stubUp[k] += 1.4f * Math.abs(wave(t / 14 + k * 0.25f)) * held(t, 9, 12, 22, 27);
        b.shut = Math.max(b.shut, held(t, 6, 8, 12, 15));
    }

    private static void backward(Body b, float over, float t) {
        Hold.falls(b, -86 * over * over * (1 - smooth(part(t, 28, 43))) + 7 * bump(part(t, 8, 13)));
    }

    /** Nothing doing: two taps at the ground, a look at whoever is there, and it sits. */
    static void taps(Body b, float t) {
        float down = held(t, 0, 5, 20, 25), taps = bump(part(t, 5, 12)) + bump(part(t, 13, 20)), sits = held(t, 26, 33, 50, 59);
        b.lean += 20 * down;
        mitt(b, 0, down, 3, -3 - 3.5f * taps, 6);
        b.lookY = Math.max(-1, b.lookY - down);
        b.stub *= 1 - sits;
        b.squash(1 - 0.14f * bump(part(t, 30, 37)) - 0.05f * sits);
        b.turned[HEAD] += 12 * wave(t / 9) * held(t, 35, 37, 44, 47);
    }
}
