package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.walk.Walk;
import darktorch.garden.makeshift.walk.Walks;

/** Wrathstone, which is cross: how it marches, answers a hand and a knock, cools, and fumes; and how the others shuffle back from it. */
public final class WrathPoses {
    private WrathPoses() {}

    private static final Walk MARCH = Walks.of(Family.WRATH);
    /** Degrees it leans into it. Pixels: how high it lifts a foot, how far on, how far it comes up with that and how far its head drops at the stamp. */
    private static final float LEANS = 8, LIFTS = 2.6f, REACH = 3.5f, RISES = 1, JOLTS = 3;
    /** In each step: up and over by here, down by here, and dead still from there. */
    private static final float OVER = 0.45f, STAMPS = 0.6f;

    /** One foot up and slammed down, and dead still; and then the other. */
    public static final WalkPose WALK = WrathPoses::march;

    private static void march(Body b, float p, WalkPose.Going g) {
        float u = part(p, 0, MARCH.hold) * 2, w = g.walking();
        int foot = u < 1 ? 0 : 1;
        float s = u < 1 ? u : Math.min(1, u - 1), up = out(part(s, 0, OVER)), down = part(s, OVER, STAMPS), high = up * (1 - down * down);
        b.forward = MARCH.stride / 2 * (foot + smooth(part(s, 0, STAMPS)));
        b.lean = LEANS * w;
        b.stubUp[foot] = LIFTS * high * w;
        // One foot out in front, and then both under it.
        float far = foot == 0 ? smooth(part(s, 0, STAMPS)) : 1 - smooth(part(s, 0, STAMPS));
        b.stubZ[0] = REACH * far * w;
        b.stubZ[1] = -REACH * far * w;
        b.up = RISES * high * w;
        // Its head goes up with each step, and comes down on the rest of it at the stamp.
        b.gap[HEAD] = JOLTS * high * w;
        b.squash(BELLY, 1 - 0.1f * bump(part(s, STAMPS, STAMPS + 0.25f)) * w);
    }

    /** It huffs, stamps, and then leans into the hand after all. */
    public static void pat(Body b, float t) {
        float swells = held(t, 0, 4, 4.5f, 7), lifts = held(t, 8, 11, 11.5f, 13), leans = held(t, 15, 20, 25, 30);
        b.squash(1 - 0.12f * swells);
        b.gap[HEAD] += 1.2f * bump(part(t, 4, 8));
        b.stubUp[0] += 2.6f * lifts;
        b.tip -= 5 * lifts;
        b.squash(1 - 0.08f * bump(part(t, 13, 16)));
        b.lean += 14 * leans;
        b.pitched[HEAD] += 8 * leans;
        b.shut = Math.max(b.shut, 0.7f * leans);
    }

    /** It has turned already. Back, back, and through. */
    static void answers(Body b, float t) {
        FamiliesTwoPoses.quiet(b);
        float back = held(t, 0, 5, 7, 9), on = held(t, 7, 9, 11, 18);
        b.lean += -17 * back + 28 * on;
        b.z[HEAD] += -2 * back + 5 * on;
        b.pitched[HEAD] += 15 * on;
        b.stubZ[0] += 2.5f * on;
        b.stubZ[1] -= 1.5f * (back + on);
        b.squash(1 - 0.1f * back);
        b.shut = Math.max(b.shut, held(t, 7, 8, 11, 14));
    }

    /** Low, and breathing hard, until it has cooled. */
    static void spent(Body b, float t) {
        FamiliesTwoPoses.quiet(b);
        float on = held(t, 0, 6, 50, 59), breath = 0.5f + 0.5f * wave(t / 14);
        b.squash(1 - 0.12f * on);
        b.squash(BELLY, 1 + 0.14f * breath * on);
        b.lean += (5 + 2 * breath) * on;
        b.pitched[HEAD] += 9 * on;
        b.shut = Math.max(b.shut, 0.45f * on);
        b.lookY = -0.6f * on;
    }

    /** Two small steps back, leaning away, with its mitts up between them. */
    static void stepsBack(Body b, float t) {
        FamiliesTwoPoses.quiet(b);
        float on = held(t, 0, 3, 9, 14);
        b.lean -= 9 * on;
        b.stubUp[0] += 1.8f * bump(part(t, 0, 4));
        b.stubUp[1] += 1.8f * bump(part(t, 4, 8));
        b.stubZ[0] -= 1.5f * bump(part(t, 0, 6));
        b.stubZ[1] -= 1.5f * bump(part(t, 3, 9));
        mitts(b, on, 3.2f, 3, 4.5f);
        b.shut = 0;
    }

    /** Down and down with its mitts crossed, and it goes off; then it taps a foot, waiting. A heavy one gets less high. */
    static void fume(Body b, float t, float light) {
        float sinks = smooth(part(t, 0, 20)) * (1 - part(t, 20, 22)), pops = held(t, 20, 22, 23, 31);
        b.squash(1 - (0.17f + 0.08f * light) * sinks);
        b.squash(1 + (0.12f + 0.08f * light) * pops);
        // It shakes with it.
        b.x[HEAD] += 0.6f * wave(t / 2.6f) * part(t, 8, 18) * (1 - part(t, 19, 21));
        b.up += 4 * light * pops;
        mitts(b, held(t, 1, 6, 38, 43), 0.8f + 4.5f * pops, 0.5f + 2 * pops, 4.5f - 3 * pops);
        b.stubUp[0] += 1.8f * (bump(part(t, 31, 35)) + bump(part(t, 36, 40)));
        b.lookY = Math.min(b.lookY, 0);
    }
}
