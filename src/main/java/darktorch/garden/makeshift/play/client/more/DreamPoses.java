package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.game.GameActs;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.play.more.DreamSleeps;
import darktorch.garden.makeshift.walk.Walk;
import darktorch.garden.makeshift.walk.Walks;

/** Violet rock and moon salt, which are half asleep: how it walks in its sleep, opens its dots, answers a hand and a knock, floats, and nods off. */
public final class DreamPoses {
    private DreamPoses() {}

    private static final Walk SLEEPWALK = Walks.of(Family.DREAM);
    /** Degrees it leans back, sways to each side, and lolls its head the other way. */
    private static final float BACK = 8, SWAYS = 5, LOLLS = 8;
    /** Pixels: how far out in front its mitts are, how much longer its feet are on tiptoe, and how they step. */
    private static final float MITTS_ON = 8, TIPTOE = 1.2f, REACH = 3, LIFTS = 1;
    /** Ticks for one dot to open, and for the other to begin to after it. */
    private static final float OPENS = 3, THEN = 7;
    /** How flat on its back it floats, in degrees, and how far up out of the water that puts it, in pixels. */
    private static final float FLAT = 80, FLOATS = 4;
    private static final String NOTE = "dream.dots";

    /** Leaning back with both mitts out in front, swaying as it comes. */
    public static final WalkPose WALK = DreamPoses::sleepwalk;

    private static void sleepwalk(Body b, float p, WalkPose.Going g) {
        float u = part(p, 0, SLEEPWALK.hold), w = g.walking();
        b.forward = SLEEPWALK.stride * smooth(u);
        b.lean = -BACK * w;
        b.tip = SWAYS * wave(u) * w;
        b.rolled[HEAD] = LOLLS * wave(u) * w;
        b.stub += TIPTOE * w;
        FamiliesTwoPoses.steps(b, u, REACH * w, LIFTS * w);
        mitts(b, w, 2.4f, 2, MITTS_ON);
    }

    /** On its back in the water, with its face to the sky. */
    static void afloat(Body b, float much) {
        if (much <= 0) return;
        b.forward *= 1 - much;
        b.tip *= 1 - much;
        b.lean *= 1 - much;
        falls(b, -FLAT * much);
        b.up += FLOATS * much;
        b.stubZ[0] *= 1 - much;
        b.stubZ[1] *= 1 - much;
        mitts(b, 1 - 0.4f * much, 5, 0, 1);
    }

    // ---- Its dots ----

    private static final class Dots {
        /** Ticks into opening them, out of all it takes. */
        float much, at;
    }

    /** Whether its dots would be open just now, on feet that sleepwalk. */
    public static boolean awake(Makeshift m) {
        int act = m.act();
        return DreamSleeps.open(m) || m.headOut() || act == GameActs.SERVE || act == GameActs.PUT_ON
                || act >= PlayActs.HABIT && act < PlayActs.HABIT + Makeshift.HABITS || act == PlayActs.FLOURISH
                || Move.ofAct(act) instanceof Move move && move != Move.DOZE;
    }

    static void dots(Body b, Makeshift m, float partial) {
        Dots d = (Dots) m.notes.computeIfAbsent(NOTE, k -> new Dots());
        float now = m.tickCount + partial, since = Math.max(0, now - d.at);
        d.at = now;
        d.much = Math.clamp(d.much + (awake(m) ? since : -since), 0, THEN + OPENS);
        open(b, part(d.much, 0, OPENS), part(d.much, THEN, THEN + OPENS));
    }

    private static void open(Body b, float left, float right) {
        b.shutEach[0] = 1 - left;
        b.shutEach[1] = 1 - right;
    }

    // ---- Its belly's answers ----

    /** One dot, then the other, a yawn, and it looks at you. */
    public static void pat(Body b, float t) {
        // On other feet they were open already, and go shut for a moment first.
        open(b, Math.max(1 - part(t, 0, 2), part(t, 4, 7)), Math.max(1 - part(t, 0, 2), part(t, 9, 12)));
        float yawn = held(t, 12, 17, 19, 24);
        b.pitched[HEAD] -= 17 * yawn;
        b.gap[HEAD] += 1.4f * yawn;
        b.squash(BELLY, 1 + 0.12f * yawn);
        b.shut = Math.max(b.shut, 0.8f * yawn);
        mitts(b, yawn, 5, 7, 1);
    }

    /** A fall doesn't wake it at once either. */
    public static void knocked(Body b, float t) {
        open(b, Math.max(1 - part(t, 0, 1), part(t, 20, 23)), Math.max(1 - part(t, 0, 1), part(t, 26, 29)));
        b.squash(1 - 0.2f * held(t, 0, 2, 3, 8));
        b.tip += 4 * shake(t, 14, 36);
    }

    /** Bolt upright and sound asleep, however fast it goes. */
    static void slid(Body b, float t) {
        FamiliesTwoPoses.quiet(b);
        open(b, 0, 0);
        b.shut = Math.max(b.shut, part(t, 0, 1));
        b.stub *= 1 - 0.6f * part(t, 0, 3);
        b.rolled[HEAD] += 5 * wave(t / 24);
    }

    /** One dot, the other, and it looks about: this isn't where it was. */
    static void wakes(Body b, float t) {
        FamiliesTwoPoses.quiet(b);
        open(b, part(t, 2, 5), part(t, 8, 11));
        b.stub *= 0.4f + 0.6f * part(t, 0, 4);
        float left = held(t, 11, 14, 17, 20), right = held(t, 18, 21, 25, 29);
        b.turned[HEAD] += 38 * (left - right);
        b.lookX = left - right;
        b.shut = 0;
    }

    /** All its weight against a leg, and breathing. */
    static void leansOn(Body b, float t) {
        float on = held(t, 0, 9, 60, 69);
        b.lean += 11 * on;
        b.rolled[HEAD] += 10 * on;
        b.squash(BELLY, 1 + 0.03f * wave(t / 40) * on);
        b.shut = Math.max(b.shut, 0.5f * on);
    }

    /** Its head goes down, a little more each time, and it catches itself. A heavy one's goes down further. */
    static void doze(Body b, float t, float light) {
        float deep = 25 + 8 * (1 - light), down = deep * (0.35f * held(t, 2, 10, 12, 15) + smooth(part(t, 16, 34)) * (1 - part(t, 36, 38)));
        b.pitched[HEAD] += down;
        b.lean += 0.3f * down;
        float up = bump(part(t, 36, 43));
        b.up += 2 * light * up;
        b.squash(1 + 0.08f * up);
        b.shutEach[0] = Math.max(b.shutEach[0], part(t, 2, 8) * (1 - part(t, 36, 37)));
        b.shutEach[1] = Math.max(b.shutEach[1], part(t, 5, 11) * (1 - part(t, 36, 37)));
        if (t >= 36 && t < 46) open(b, 1, 1);
        mitts(b, up, 5, 2, 1);
    }
}
