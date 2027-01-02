package darktorch.garden.makeshift.game.client;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPose;
import darktorch.garden.makeshift.game.visit.Visits;
import java.util.Map;

// First draft by Opus: needs Astra review
/** How the acts of a visit look, and of a toss: the one who catches still has its own head on. */
public final class VisitPoses {
    private VisitPoses() {}

    /** Pixels, from the middle of the belly: mitts held ready in front, up over its head with something in them, and flung out as it throws. */
    private static final float READY_X = 4.4f, READY_Y = 5.5f, READY_Z = 3.5f, OVER_X = 3.4f, OVER_Y = 11, THROWN_Y = 7, THROWN_Z = 6;
    /** How often it shifts from foot to foot while it waits, in ticks. */
    private static final float SHIFTS = 16;
    /** How high it jumps for joy, in pixels, and the ticks of each jump. */
    private static final float JUMPS = 5, JUMP = 11;
    /** A wave of goodbye: how high the mitt is, how far it goes to and fro, and the ticks of each. */
    private static final float WAVE_Y = 10, WAVES = 2.6f, WAVE = 11;

    /** By act. */
    public static final Map<Integer, ActPose> ALL = Map.of(
            Visits.READY, (b, t, m) -> ready(b, t),
            Visits.CATCHES, (b, t, m) -> catches(b, t),
            Visits.HURRAH, (b, t, m) -> hurrah(b, t, m),
            Visits.WAVES_OFF, (b, t, m) -> wavesOff(b, t));

    /** Run every frame for every makeshift, after its walk and before its act: for what shows whatever it is doing. */
    public static void always(Body b, Makeshift m, float partial) {}

    private static void mitts(Body b, float out, float x, float y, float z) {
        for (int k = 0; k < 2; k++) {
            b.mittOut[k] = out;
            b.mittX[k] = k == 0 ? x : -x;
            b.mittY[k] = y;
            b.mittZ[k] = z;
        }
    }

    /** Down a little, dots wide and up, both mitts held up in front, shifting from foot to foot. */
    private static void ready(Body b, float t) {
        float on = smooth(part(t, 0, 5)), shift = wave(t / SHIFTS);
        mitts(b, on, READY_X, READY_Y + 0.5f * shift, READY_Z);
        b.squash(FEET, 1 - 0.12f * on);
        b.lean -= 4 * on;
        b.pitched[HEAD] -= 10 * on;
        b.x[BELLY] += 0.7f * shift * on;
        b.x[HEAD] += 0.9f * shift * on;
        for (int k = 0; k < 2; k++) b.stubUp[k] += Math.max(0, k == 0 ? shift : -shift) * on;
        b.lookY = Math.max(b.lookY, on);
        b.dotsWide = Math.max(b.dotsWide, 0.6f * on);
        b.shut = 0;
    }

    /** To 4 it has it over its head and gives under it. By 6 it has thrown it, and leans after it. */
    private static void catches(Body b, float t) {
        float give = bump(part(t, 0, 4)), go = out(part(t, 3.5f, 6)), back = smooth(part(t, 8, 12));
        mitts(b, 1 - back, OVER_X, OVER_Y * (1 - go) + THROWN_Y * go - 1.5f * give, THROWN_Z * go);
        b.squash(1 - 0.18f * give);
        b.squash(BELLY, 1 + 0.15f * bump(part(t, 3.5f, 8)));
        b.lean += (-8 * smooth(part(t, 1, 3.5f)) * (1 - go) + 14 * go) * (1 - back);
        b.up += 1.5f * bump(part(t, 4, 8));
        b.lookY = Math.max(b.lookY, 1 - back);
        b.dotsWide = Math.max(b.dotsWide, 0.6f * (1 - back));
        b.shut = 0;
    }

    /** Two jumps with both mitts flung up, a quarter turned one way and then the other. */
    private static void hurrah(Body b, float t, Makeshift m) {
        float p = (t % JUMP) / JUMP, up = bump(part(p, 0.18f, 0.88f)), down = bump(part(p, 0, 0.22f)) + bump(part(p, 0.84f, 1));
        b.up += JUMPS * up;
        b.squash(1 - 0.22f * down + 0.08f * up);
        b.turn += (t < JUMP == ((m.getId() & 1) == 0) ? 16 : -16) * up;
        mitts(b, 1, 4.8f, 3 + 7 * up, 1);
        b.pitched[HEAD] -= 8 * up;
        b.shut = Math.max(b.shut, up > 0.3f ? 0.5f : 0);
    }

    /** One mitt high over its head, slowly to and fro three times, and its head going with it. Then a small bow. */
    private static void wavesOff(Body b, float t) {
        float on = smooth(part(t, 0, 6)) * (1 - smooth(part(t, 34, 38))), side = wave(t / WAVE) * on, bow = bump(part(t, 35, Visits.WAVING));
        b.mittOut[0] = on;
        b.mittX[0] = 5 + WAVES * side;
        b.mittY[0] = WAVE_Y - 0.8f * Math.abs(side);
        b.mittZ[0] = 1;
        b.rolled[HEAD] += 7 * side;
        b.x[BELLY] += 0.6f * side;
        b.lean += 14 * bow;
        b.pitched[HEAD] += 10 * bow;
    }
}
