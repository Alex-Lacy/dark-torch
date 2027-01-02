package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPose;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.more.MarksOneActs;
import java.util.Map;
import net.minecraft.util.Mth;

/** How the wants and the moves of the marks wave, flame, crown, wheel, oar and rain look. */
public final class MarksOnePoses {
    private MarksOnePoses() {}

    /** By act. */
    public static final Map<Integer, ActPose> ALL = Map.ofEntries(
            Map.entry(MarksOneActs.PADDLES, (b, t, m) -> paddles(b, t)), Map.entry(MarksOneActs.UNDER, (b, t, m) -> under(b, t)), Map.entry(MarksOneActs.KICKS, (b, t, m) -> kicks(b, t)),
            Map.entry(MarksOneActs.SKATES, (b, t, m) -> skates(b, t)), Map.entry(MarksOneActs.HOPES, (b, t, m) -> hopes(b, t)), Map.entry(MarksOneActs.SPRAYS, (b, t, m) -> sprays(b, t)),
            Map.entry(MarksOneActs.WARMS, (b, t, m) -> warms(b, t)), Map.entry(MarksOneActs.FANS, (b, t, m) -> fans(b, t)), Map.entry(MarksOneActs.RUBS, (b, t, m) -> rubs(b, t)),
            Map.entry(MarksOneActs.SHOOS, (b, t, m) -> shoos(b, t)), Map.entry(MarksOneActs.NODS, (b, t, m) -> nods(b, t)), Map.entry(MarksOneActs.WHEELS, (b, t, m) -> wheels(b, t)),
            Map.entry(MarksOneActs.LANDS, (b, t, m) -> lands(b, t, 1)), Map.entry(MarksOneActs.DIZZY, (b, t, m) -> dizzy(b, t)), Map.entry(MarksOneActs.ROWS, (b, t, m) -> rows(b, t)),
            Map.entry(MarksOneActs.DRIPS, (b, t, m) -> drips(b, t)));

    /** How far back a crowned head is held, in degrees. */
    private static final float PROUD = 9;

    /** Run every frame for every makeshift, after its walk and before its act: for what shows whatever it is doing. */
    public static void always(Body b, Makeshift m, float partial) {
        if (m.mark() == Mark.CROWN && m.act() == 0) b.pitched[HEAD] -= PROUD;
    }

    /** A signature move. {@code light} is 1 in wool, and a tenth in copper. */
    public static void move(Move move, Body b, float t, Makeshift m, float light) {
        switch (move) {
            case SPLASH -> splash(b, t, light);
            case WARM -> warm(b, t, light);
            case REGAL -> regal(b, t, light);
            case CARTWHEEL -> cartwheel(b, t, light);
            case ROW -> row(b, t, light);
            case DRIZZLE -> drizzle(b, t, light);
            default -> {}
        }
    }

    // ---- What they share ----

    /** How high its middle is, and how far it is from there to a side of it, in pixels. */
    private static final float MIDDLE = 11, SIDE = 4;

    /** Turned over sideways about its own middle by this many degrees, its lowest corner on the ground. */
    private static void over(Body b, float degrees, float lifted) {
        float a = degrees * Mth.DEG_TO_RAD, sin = Mth.sin(a), cos = Mth.cos(a);
        // Between feet and mitts it is up on the edge of a wheel as wide as it is tall, so it never sinks to its side.
        float high = Math.max(MIDDLE * 0.82f, Math.abs(cos) * MIDDLE + Math.abs(sin) * SIDE) + lifted;
        b.tip += degrees;
        b.up += high * cos - MIDDLE;
        for (int i = 0; i < 3; i++) b.x[i] -= high * sin;
    }

    /** Down on its bottom with its feet out in front. */
    private static void sits(Body b, float on) {
        b.stub *= 1 - on;
        b.stubZ[0] += 2.5f * on;
        b.stubZ[1] += 2.5f * on;
        b.squash(FEET, 1 - 0.08f * on);
    }

    /** One stroke, from 0 to 1: forward with straight arms, and back with a heave. Rocks this many degrees all told. */
    private static void stroke(Body b, float s, float on, float rocks) {
        float reach = 1 - smooth(part(s, 0.2f, 0.6f)) + smooth(part(s, 0.68f, 1));
        b.lean += rocks * (reach - 0.55f) * on;
        float down = held(s, 0.12f, 0.24f, 0.56f, 0.68f);
        mitts(b, on, 3.2f, 1.6f - 1.6f * down, 3 + 4.5f * reach);
        b.squash(BELLY, 1 - 0.07f * held(s, 0.2f, 0.4f, 0.55f, 0.7f) * on);
        b.pitched[HEAD] -= rocks * 0.4f * (reach - 0.55f) * on;
    }

    // ---- The wave ----

    /** Low in the water with its chin up, one mitt round and then the other. */
    private static void paddles(Body b, float t) {
        float on = smooth(part(t, 0, 6)), round = t / 18;
        b.lean += (22 + 3 * wave(round * 2)) * on;
        b.pitched[HEAD] -= 18 * on;
        for (int k = 0; k < 2; k++) {
            float s = round + 0.5f * k;
            mitt(b, k, on, 5.5f, 1 + 2.5f * wave(s), 2.5f + 4 * wave(s + 0.25f));
            b.stubLean[k] += 35 * wave(round * 2 + 0.5f * k) * on;
        }
        b.tip += 4 * wave(round) * on;
        b.lookY = Math.max(b.lookY, 0.4f * on);
    }

    /** Quite still on the bottom, head right back, a mitt going up after the bubbles. */
    private static void under(Body b, float t) {
        float on = smooth(part(t, 0, 12)), after = 0.5f + 0.5f * wave(t / 50);
        b.pitched[HEAD] -= 24 * on;
        b.lean -= 5 * on;
        b.lookY = Math.max(b.lookY, on);
        mitt(b, 0, on, 4.5f, 5 + 6 * after, 3);
        mitt(b, 1, on * 0.8f, 6, 1 + 0.7f * wave(t / 34), 0.5f);
        b.shut = Math.min(b.shut, 0.4f);
    }

    /** Back on one foot, and the other through the water. */
    private static void kicks(Body b, float t) {
        float back = held(t, 0, 5, 6, 8), on = held(t, 6, MarksOneActs.KICKED, 12, 19);
        b.stubLean[0] += -30 * back + 75 * on;
        b.stubZ[0] += -2 * back + 4 * on;
        b.stubUp[0] += 0.8f * back + 1.8f * on;
        b.lean += 6 * back - 14 * on;
        b.tip += -7 * Math.max(back, on);
        b.edge = -3;
        mitts(b, held(t, 0, 4, 15, 21), 6.5f, 2 + 3 * on, 0);
        b.squash(1 - 0.08f * back);
    }

    /** Frozen in its push: leaning back, one foot out behind, arms wide. */
    private static void skates(Body b, float t) {
        float on = smooth(part(t, 0, 7));
        b.lean += 9 * on;
        b.tip += 6 * wave(t / 44) * on;
        b.stubZ[1] -= 4 * on;
        b.stubUp[1] += 1.4f * on;
        b.stubLean[1] -= 25 * on;
        mitts(b, on, 7.5f, 1.5f, 0);
        b.pitched[HEAD] -= 7 * on;
    }

    /** One mitt out, palm up. It looks up, and at its mitt, and up. */
    private static void hopes(Body b, float t) {
        float on = held(t, 0, 7, 50, 59), up = held(t, 4, 9, 24, 28) + held(t, 38, 42, 48, 54);
        mitt(b, 0, on, 6, 2.5f, 4.5f);
        b.pitched[HEAD] -= 20 * up;
        b.lookY = Math.max(b.lookY, up);
        float at = held(t, 26, 30, 36, 40);
        b.turned[HEAD] += 26 * at;
        b.pitched[HEAD] += 12 * at;
    }

    /** Down, and both mitts up through it at somebody. */
    private static void sprays(Body b, float t) {
        float down = held(t, 0, 3, 3.5f, MarksOneActs.SPRAYED), up = held(t, 3.5f, MarksOneActs.SPRAYED + 1, 10, 17);
        b.squash(1 - 0.24f * down);
        b.squash(1 + 0.1f * up);
        mitts(b, held(t, 0, 2, 12, 17), 3.5f, -2.5f + 9.5f * up, 3 + 4 * up);
        b.lean += 8 * down - 8 * up;
        b.lookY = Math.max(b.lookY, up);
    }

    /** Crouches, sweeps both mitts up, and then hides its dots from what comes down again. */
    private static void splash(Body b, float t, float light) {
        float down = held(t, 0, 7, 8, 12), up = held(t, 8, 13, 16, 20), hides = held(t, 17, 21, 29, 35);
        b.squash(1 - (0.12f + 0.2f * light) * down);
        b.squash(1 + (0.03f + 0.15f * light) * up);
        b.up += 5 * light * bump(part(t, 10, 18));
        b.lean += (5 + 8 * light) * down - (4 + 6 * light) * up;
        if (hides > 0.02f) covers(b, hides);
        else mitts(b, Math.max(down, up), 4.5f, -2 + 11 * smooth(part(t, 8, 13)), 4.5f);
        b.squash(1 - (0.05f + 0.13f * light) * hides);
        // It feels each drop.
        b.tip += (1 + 3 * light) * wave(t / 5) * hides;
    }

    // ---- The flame ----

    /** Sat with both mitts out to it and its dots half shut. */
    private static void warms(Body b, float t) {
        float on = smooth(part(t, 0, 10)), turns = 0.5f + 0.5f * wave(t / 52);
        sits(b, on);
        b.lean += 4 * on;
        mitts(b, on, 2.8f, 1 + 0.8f * turns, 5 + 0.7f * turns);
        b.squash(BELLY, 1 + 0.03f * wave(t / 60) * on);
        b.pitched[HEAD] += 4 * wave(t / 104) * on;
        b.shut = Math.max(b.shut, 0.5f * on);
    }

    /** Sat well back from it, leaning away, flapping a mitt at its face. */
    private static void fans(Body b, float t) {
        float on = smooth(part(t, 0, 10));
        sits(b, on);
        b.lean -= 9 * on;
        mitt(b, 0, on, 3.8f + 1.8f * wave(t / 7), 7, 5);
        mitt(b, 1, on * 0.7f, 5.5f, -1.5f, -1);
        b.turned[HEAD] -= 14 * on;
        b.rolled[HEAD] += 5 * wave(t / 40) * on;
        b.shut = Math.max(b.shut, 0.35f * on);
    }

    /** Mitts together and rubbed, then up to its face to be blown on, twice over. */
    private static void rubs(Body b, float t) {
        float on = held(t, 0, 5, 53, 59), blows = held(t, 18, 22, 27, 30) + held(t, 42, 45, 50, 53);
        float rub = 1.3f * wave(t / 5) * (1 - blows);
        mitt(b, 0, on, 1.4f, 1 + rub + 4 * blows, 5);
        mitt(b, 1, on, 1.4f, 1 - rub + 4 * blows, 5);
        b.squash(1 - 0.06f * on);
        b.pitched[HEAD] += 11 * blows;
        b.squash(HEAD, 1 + 0.08f * blows);
        b.tip += 1.2f * wave(t / 4) * on * (1 - blows);
    }

    /** Off you go: both arms, twice. */
    private static void shoos(Body b, float t) {
        float on = held(t, 0, 2, 14, 18), out = held(t, 2, MarksOneActs.SHOOED, 7, 9) + held(t, 9, 12, 13, 17);
        mitts(b, on, 4.5f, 1.5f + 1.5f * (1 - out), 1.5f + 6 * out);
        b.lean += 11 * out;
        b.pitched[HEAD] -= 6 * out;
    }

    /** Mitts out to the fire, and then right round to do its back. */
    private static void warm(Body b, float t, float light) {
        float rubs = held(t, 0, 3, 6, 9), out = held(t, 6, 9, 15, 19), round = smooth(part(t, 17, 23)), again = smooth(part(t, 33, 39));
        float rub = 1.4f * wave(t / 4) * rubs;
        mitt(b, 0, Math.max(rubs, out), 1.5f + 1.7f * out, 1 + rub, 5 + 1.5f * out);
        mitt(b, 1, Math.max(rubs, out), 1.5f + 1.7f * out, 1 - rub, 5 + 1.5f * out);
        if (t >= 19) mitts(b, held(t, 20, 23, 32, 36), 4, -1, -4.5f);
        b.turn += 180 * (round + again);
        b.up += 3.5f * light * (bump(part(t, 17, 23)) + bump(part(t, 33, 39)));
        // It bends over to give it all of its back, and breathes out.
        float toasts = held(t, 22, 26, 31, 35);
        b.lean += (9 + 9 * light) * toasts;
        b.squash(1 - (0.03f + 0.12f * light) * bump(part(t, 25, 34)));
        b.shut = Math.max(b.shut, 0.6f * Math.max(out, toasts));
    }

    // ---- The crown ----

    private static void nods(Body b, float t) {
        float up = held(t, 0, 5, 8, 11), down = held(t, 8, 12, 15, 22);
        b.pitched[HEAD] += -12 * up + 24 * down;
        b.lean += 6 * down;
        mitt(b, 0, held(t, 6, 11, 16, 23), 2.2f, 1.5f, 5);
        b.shut = Math.max(b.shut, 0.7f * down);
    }

    /** How high over its head it holds the crown nobody can see, and how high its head is, both in pixels from the middle of its belly. */
    private static final float CROWN = 8, TOP = 11.5f;

    /** Both mitts right up, slowly down with it, and it is on. Chin up, one slow turn of the head, and a nod. */
    private static void regal(Body b, float t, float light) {
        float up = smooth(part(t, 1, 11)), set = smooth(part(t, 13, 21)), away = smooth(part(t, 23, 29));
        float back = held(t, 17, 23, 36, 40), nod = bump(part(t, 38, 46));
        mitts(b, up * (1 - away), 4.6f, up * TOP + CROWN * up * (1 - set), 0.5f);
        b.squash(1 + (0.02f + 0.07f * light) * held(t, 4, 11, 14, 20));
        b.squash(HEAD, 1 - (0.04f + 0.1f * light) * bump(part(t, 19, 24)));
        b.pitched[HEAD] += -20 * back + (12 + 6 * light) * nod;
        b.turned[HEAD] += 28 * (held(t, 24, 28, 29, 32) - held(t, 30, 34, 35, 38));
        b.up += 3 * light * bump(part(t, 24, 31));
        b.lean += (2 + 5 * (1 - light)) * nod;
        b.lookY = Math.max(b.lookY, held(t, 2, 8, 14, 20));
        b.shut = Math.max(b.shut, 0.55f * back);
    }

    // ---- The wheel ----

    /** Over and over to its left, arms and legs out like spokes. */
    private static void wheels(Body b, float t) {
        float on = smooth(part(t, 0, 4));
        over(b, 360 * Mth.frac(t / MarksOneActs.TURN), 0);
        spokes(b, on);
    }

    private static void spokes(Body b, float on) {
        mitts(b, on, 5.5f, 12, 0);
        b.stubUp[0] -= 0.8f * on;
        b.stubUp[1] -= 0.8f * on;
        b.askew *= 1 - on;
        b.lookX = b.lookY = 0;
    }

    /** Up on its feet with its arms out: there. */
    private static void lands(Body b, float t, float light) {
        float on = held(t, 0, 3, 12, 19);
        b.squash(1 - (0.06f + 0.16f * light) * bump(part(t, 0, 6)));
        mitts(b, on, 7.5f, 5, 0);
        b.tip += 7 * shake(t, 9, 16);
        b.lookY = Math.max(b.lookY, 0.5f * on);
    }

    /** Down on its bottom, its head going round by itself, one dot and then the other. */
    private static void dizzy(Body b, float t) {
        float on = held(t, 0, 5, 32, 39), a = t / 15;
        sits(b, on);
        b.squash(1 - 0.16f * bump(part(t, 2, 8)));
        b.pitched[HEAD] += 13 * wave(a) * on;
        b.rolled[HEAD] += 13 * wave(a + 0.25f) * on;
        b.tip += 5 * wave(a + 0.1f) * on;
        mitts(b, on, 6, -1.5f, 1);
        b.shutEach[0] = Math.max(b.shutEach[0], (0.4f + 0.4f * wave(t / 11)) * on);
        b.shutEach[1] = Math.max(b.shutEach[1], (0.4f - 0.4f * wave(t / 11)) * on);
    }

    /** Down, over once to its left, and up with its arms out. Light ones leave the ground. Heavy ones only just get round. */
    private static void cartwheel(Body b, float t, float light) {
        float late = 2 * (1 - light), round = smooth(part(t, 3 + late, 23 + late));
        b.squash(1 - (0.05f + 0.17f * light) * held(t, 0, 3, 3, 6));
        if (round > 0 && round < 1) over(b, 360 * round, 5 * light * bump(round));
        float on = held(t, 1, 5, 21, 25);
        if (t < 24 + late) spokes(b, on);
        else lands(b, (t - 24 - late) * 2.4f, light);
        if (t >= 30) for (int k = 0; k < 2; k++) b.mittOut[k] *= 1 - part(t, 30, 32);
    }

    // ---- The oar ----

    private static void rows(Body b, float t) {
        float on = smooth(part(t, 0, 6));
        sits(b, on);
        stroke(b, Mth.frac(t / MarksOneActs.STROKE), on, 20);
        // Every third, a look over its shoulder at where it's going.
        float third = t % (MarksOneActs.STROKE * MarksOneActs.LOOKS) - MarksOneActs.STROKE * (MarksOneActs.LOOKS - 1);
        shoulder(b, held(third, 1, 5, 14, 19));
    }

    private static void shoulder(Body b, float on) {
        b.turned[HEAD] += 105 * on;
        b.turned[BELLY] += 18 * on;
    }

    /** Two strokes, and a look over its shoulder. */
    private static void row(Body b, float t, float light) {
        float on = held(t, 0, 4, 34, 39);
        sits(b, on);
        if (t < 36) stroke(b, Mth.frac(t / 18), on, 20 * (0.7f + 0.3f * light));
        shoulder(b, held(t, 21, 25, 32, 37));
        // A light one is lifted off the ground by it, a heavy one only strains.
        b.up += 4 * light * (bump(part(t, 4, 11)) + bump(part(t, 22, 29)));
        b.squash(1 - 0.06f * (1 - light) * (bump(part(t, 4, 11)) + bump(part(t, 22, 29))));
    }

    // ---- The rain ----

    /** Looks up at it, gives in to it, and then shakes itself from the head down. */
    private static void drips(Body b, float t) {
        float up = held(t, 0, 5, 9, 14), sags = held(t, 9, 15, MarksOneActs.SHAKES - 2, MarksOneActs.SHAKES + 2);
        b.pitched[HEAD] += -16 * up + 9 * sags;
        b.lookY = Math.max(b.lookY, up);
        b.squash(1 - 0.09f * sags);
        b.shut = Math.max(b.shut, 0.75f * sags);
        shakesItself(b, t - MarksOneActs.SHAKES, 1);
    }

    private static final float SHAKES = 14;

    private static void shakesItself(Body b, float t, float light) {
        if (t <= 0 || t >= SHAKES) return;
        float much = (9 + 13 * light) * bump(t / SHAKES);
        for (int i = 0; i < 3; i++) b.turned[i] += much * (0.5f + 0.3f * i) * wave((t - (2 - i) * 0.7f) / 3.6f);
        b.shut = Math.max(b.shut, bump(t / SHAKES));
    }

    /** Looks up, a mitt out for the drops, and shakes them off. */
    private static void drizzle(Body b, float t, float light) {
        float on = held(t, 2, 8, 28, 33), up = held(t, 0, 6, 27, 32);
        b.pitched[HEAD] -= 17 * up;
        b.lookY = Math.max(b.lookY, up);
        mitt(b, 0, on, 6, 3, 4.5f);
        // It gives a little under each drop, the heavy ones hardly at all.
        float drops = t > 9 && t < 33 ? bump(Mth.frac((t - 9) / 3)) : 0;
        b.squash(1 - (0.02f + 0.09f * light) * drops);
        b.tip += (2 + 4 * light) * wave(t / 22) * on;
        b.up += 3 * light * bump(part(t, 30, 37));
        shakesItself(b, t - 30, light);
    }
}
