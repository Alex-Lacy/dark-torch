package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;
import static darktorch.garden.makeshift.play.more.MarksTwoActs.*;

import darktorch.garden.makeshift.client.Body;

/** The puff: down over it, up off it with everything a little apart, and down again under its own mitts. */
final class PuffPoses {
    private PuffPoses() {}

    /** The move: how high wool goes, in pixels, and how much of that copper does. */
    private static final float HIGH = 10, LEAST = 0.3f;
    private static final float SQUATS = 0.3f, LANDS = 0.2f;

    static void move(Body b, float t, float light) {
        float down = held(t, 0, 8, 9, 11), up = bump(part(t, 10, 22));
        b.squash(1 - SQUATS * down);
        b.up += HIGH * (LEAST + (1 - LEAST) * light) * up;
        air(b, up);
        b.squash(1 - (LANDS - 0.08f * light) * bump(part(t, 21.5f, 27)));
    }

    /** The real one goes up by itself. This is only how it holds itself on the way. */
    static void pops(Body b, float t, float light) {
        float down = held(t, 0, CROUCH - 1, CROUCH, CROUCH + 2);
        b.squash(1 - (SQUATS + 0.05f) * down);
        mitts(b, down, 5, -2, 2);
        float burst = held(t, CROUCH, CROUCH + 3, CROUCH + 7, CROUCH + 13), end = CROUCH + POP_FLIGHT;
        b.squash(1 + 0.16f * burst);
        float air = held(t, CROUCH, CROUCH + 4, end - 3, end);
        air(b, Math.max(air, b.mittOut[0] * down));
        // Drifting down it rocks like a leaf.
        float drifts = held(t, CROUCH + 10, CROUCH + 16, end - 5, end);
        b.tip += 6 * wave((t - CROUCH - 10) / 18) * drifts;
        b.pitched[HEAD] += 10 * drifts;
        b.lookY = Math.max(-1, b.lookY - drifts);
        b.squash(1 - (0.28f - 0.1f * light) * bump(part(t, end - 0.5f, end + SETTLE - 1)));
    }

    /** Off the ground: gaps between its blocks, its feet hanging, and its mitts up like the edge of an umbrella. */
    private static void air(Body b, float on) {
        if (on <= 0) return;
        b.gap[BELLY] += 1.2f * on;
        b.gap[HEAD] += 2.2f * on;
        b.stub += 0.8f * on;
        mitts(b, Math.max(b.mittOut[0], on), 7, 6, 0);
    }

    /** Leans over it with its mitts down, and swings them up as it goes off. */
    static void blows(Body b, float t) {
        float down = held(t, 0, 7, BLOWN - 1, BLOWN + 1), up = held(t, BLOWN - 1, BLOWN + 2, 18, 25);
        b.squash(1 - 0.22f * down);
        b.lean += 14 * down - 7 * up;
        mitts(b, Math.max(down, up), 2.5f + 2 * up, -4 * down + 8 * up, 6);
        b.lookY = up - down;
        b.squash(1 + 0.08f * up);
    }
}
