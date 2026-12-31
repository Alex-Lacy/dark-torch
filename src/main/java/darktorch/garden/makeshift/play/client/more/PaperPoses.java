package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.walk.Walk;
import darktorch.garden.makeshift.walk.Walks;
import net.minecraft.util.Mth;

/** Whitewash and plaster and shelves of paper, which weigh nothing: how it slips along edge on, answers a hand, is blown about, and files itself away. */
public final class PaperPoses {
    private PaperPoses() {}

    private static final Walk SLIP = Walks.of(Family.PAPER);
    /** How thick it is edge on, and how many degrees it tips forward as it darts. */
    private static final float THIN = 0.4f, TILTS = 25;
    /** Ticks into its walk: edge on by here, off, there, and square again by the time it is still. */
    private static final float TURNED = 1.6f, GOES = 1, THERE = 5, TURNS_BACK = 4.4f;
    /** Pixels it flutters up in the wind of a knock. */
    private static final float FLUTTERS = 4;
    /** Pixels to its left that it files itself. */
    static final float FAR = 16;
    /** Pixels it is lifted as it goes there and back, light, and how much of its height it sinks by, heavy. */
    private static final float LIFTED = 2.5f, SINKS = 0.12f;

    /** Edge on, a dart, and square again, looking straight ahead. */
    public static final WalkPose WALK = PaperPoses::slip;

    private static void slip(Body b, float p, WalkPose.Going g) {
        float t = p * SLIP.cycle, ends = SLIP.hold * SLIP.cycle, w = g.walking();
        b.forward = SLIP.stride * smooth(part(t, GOES, THERE));
        float edge = smooth(part(t, 0, TURNED)) * (1 - smooth(part(t, TURNS_BACK, ends))) * w;
        edgeOn(b, edge, 1);
        tilts(b, TILTS * bump(part(t, GOES, THERE)) * w);
        if (edge > 0) b.askew *= 1 - edge;
    }

    /** Turned this much of a quarter to one side, and that much thinner for it. */
    private static void edgeOn(Body b, float much, float side) {
        b.turn += 90 * side * much;
        for (int i = 0; i < 3; i++) b.deep[i] = Mth.lerp(much, b.through(i), THIN);
    }

    /** Edge on to its left, forward is to its own right: all of it is tipped that way as one, from the ground. */
    private static void tilts(Body b, float degrees) {
        float a = degrees * Mth.DEG_TO_RAD, high = b.stub;
        for (int i = 0; i < 3; i++) {
            b.x[i] -= Mth.sin(a) * high;
            b.rolled[i] += degrees;
            if (i > 0) b.gap[i] -= SIZE[i - 1] * (1 - Mth.cos(a));
            high += SIZE[i];
        }
    }

    /** It lies flat on the water, a little less tall for it. */
    static void afloat(Body b, float much, float time) {
        for (int i = 0; i < 3; i++) b.tall[i] *= 1 - 0.1f * much;
        b.stub *= 1 - much;
        b.tip += 3 * wave(time / 60) * much;
    }

    /** Its blocks fan round a quarter turn one after another, as a deck of cards is fanned, and shut again. */
    public static void pat(Body b, float t) {
        for (int i = 0; i < 3; i++) {
            float on = held(t, 1 + 3 * i, 6 + 3 * i, 17 + 2 * i, 23 + 2 * i);
            b.turned[i] += 90 * on;
            b.gap[i] += i == 0 ? 0 : 0.8f * on;
        }
        b.up += 1.2f * bump(part(t, 0, 6));
    }

    /** A fall, or sent back by something soft: it sways down. */
    public static void knocked(Body b, float t) {
        flutters(b, t, held(t, 0, 4, 24, 38));
    }

    private static void flutters(Body b, float t, float much) {
        b.up += (FLUTTERS + 0.9f * wave(t / 9)) * much;
        b.tip += 17 * wave(t / 13) * much;
        b.turn += 28 * wave(t / 21) * much;
        b.lean -= 9 * much;
        b.gap[BELLY] += (0.8f + 0.5f * wave(t / 7)) * much;
        b.gap[HEAD] += (0.8f - 0.5f * wave(t / 7)) * much;
        for (int i = 0; i < 3; i++) {
            b.rolled[i] += 8 * wave(t / 9 + i * 0.3f) * much;
            b.deep[i] = Mth.lerp(much * (0.5f + 0.5f * wave(t / 21)), b.through(i), THIN);
        }
        mitts(b, much, 6, 2 + 2 * wave(t / 6), 0);
    }

    static void blown(Body b, float t) {
        FamiliesTwoPoses.quiet(b);
        flutters(b, t, out(part(t, 0, 4)));
    }

    /** Down in two swings, each smaller. */
    static void lands(Body b, float t) {
        FamiliesTwoPoses.quiet(b);
        float left = 1 - smooth(part(t, 0, 9));
        flutters(b, 4 + t, left);
        b.squash(1 - 0.1f * bump(part(t, 8, 12)));
    }

    /** Edge on and away to its left, square; edge on and back. A heavy one doesn't get as far, and nor does one with a wall there. */
    static void file(Body b, float t, float light, float room) {
        FamiliesTwoPoses.quiet(b);
        float out = held(t, 0, 4, 14, 18), back = held(t, 21, 25, 36, 40), far = Math.min(FAR * (0.5f + 0.5f * light), room);
        float gone = far * smooth(part(t, 4, 14)) * (1 - smooth(part(t, 25, 36)));
        edgeOn(b, out, 1);
        edgeOn(b, back, -1);
        // Light, it is lifted a little each time it goes. Heavy, it sinks onto its feet as it stops.
        b.up += LIFTED * light * (bump(part(t, 4, 14)) + bump(part(t, 25, 36)));
        b.squash(1 - SINKS * (1 - light) * (bump(part(t, 14, 19)) + bump(part(t, 35, 40))));
        float a = b.turn * Mth.DEG_TO_RAD;
        for (int i = 0; i < 3; i++) {
            b.x[i] += gone * Mth.cos(a);
            b.z[i] += gone * Mth.sin(a);
        }
        b.askew *= 1 - Math.max(out, back);
        b.lookY = Math.max(b.lookY, 0.5f * held(t, 16, 18, 21, 23));
    }
}
