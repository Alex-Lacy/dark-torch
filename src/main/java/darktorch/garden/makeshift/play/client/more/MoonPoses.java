package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;
import static darktorch.garden.makeshift.play.more.MarksTwoActs.*;

import darktorch.garden.makeshift.client.Body;

/** The moon: as if there were hardly anything holding it down. Everything floats, and it comes to rest on one foot. */
final class MoonPoses {
    private MoonPoses() {}

    /** The move: how high wool floats, in pixels, and how much of that copper does. */
    private static final float HIGH = 8, LEAST = 0.3f;
    private static final float CROUCHES = 0.32f, TEETERS = 9;

    /** The real one is carried through the air. This is how it holds itself. */
    static void leaps(Body b, float t) {
        float end = CROUCH + LEAP_FLIGHT;
        b.squash(1 - CROUCHES * held(t, 0, CROUCH - 2, CROUCH, CROUCH + 3));
        float air = held(t, CROUCH, CROUCH + 6, end - 5, end);
        floats(b, air, t);
        // Leaning into it going up, and back from it coming down.
        b.lean += 12 * held(t, CROUCH, CROUCH + 6, CROUCH + 12, CROUCH + 20) - 9 * held(t, CROUCH + 14, end - 6, end - 1, end + 4);
        lands(b, t, end - 3, end + SETTLE);
    }

    static void move(Body b, float t, float light) {
        b.squash(1 - CROUCHES * held(t, 0, 4, 5, 8));
        // Up, and there it hangs, and down.
        float up = held(t, 5, 13, 17, 25);
        b.up += HIGH * (LEAST + (1 - LEAST) * light) * up;
        floats(b, up, t);
        lands(b, t, 23, 30);
    }

    private static void floats(Body b, float on, float t) {
        if (on <= 0) return;
        b.gap[BELLY] += 1.4f * on;
        b.gap[HEAD] += (2.4f + 0.6f * wave(t / 20)) * on;
        b.stub += on;
        b.stubLean[0] += 14 * on;
        b.stubLean[1] -= 14 * on;
        mitts(b, on, 7.5f, 3 + 2 * wave(t / 24), 0);
        b.lookY = Math.max(b.lookY, 0.6f * on);
    }

    /** On its left foot, with the other up, and then on both. */
    private static void lands(Body b, float t, float from, float to) {
        float on = held(t, from, from + 2.5f, to - 4, to);
        b.tip += TEETERS * on;
        b.edge = on > 0 ? 1.6f : b.edge;
        b.stubUp[1] += 1.8f * on;
        mitts(b, Math.max(b.mittOut[0], on), 7, 3, 0);
        b.squash(1 - 0.08f * bump(part(t, from + 1, to)));
    }

    /** Nowhere higher to go: it leans back with its head tipped up. */
    static void looksUp(Body b, float t) {
        float on = held(t, 0, 10, 40, 50);
        b.pitched[HEAD] -= 22 * on;
        b.lean -= 6 * on;
        b.tip += 2 * wave(t / 25) * on;
        mitts(b, on, 1.8f, 1, 5);
        b.lookY = Math.max(b.lookY, on);
        b.shut *= 1 - on;
    }

    /** Down, with its mitts over its head, looking up as it goes over. */
    static void ducks(Body b, float t) {
        float on = held(t, 2, 9, 32, 39);
        b.squash(1 - 0.24f * on);
        mitts(b, on, 4.4f, 9, 1);
        b.pitched[HEAD] -= 14 * on;
        b.lookY = Math.max(b.lookY, on);
    }
}
