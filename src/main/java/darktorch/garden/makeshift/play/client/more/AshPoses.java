package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;
import static darktorch.garden.makeshift.play.client.more.FamiliesOnePoses.*;

import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.walk.more.AshDrift;

/** Ash: the bottom of it is forever blowing away and coming back. */
public final class AshPoses {
    private AshPoses() {}

    /** In its cycle: its bottom block is gone from here to there, and whole again by the last. */
    private static final float GONE = 0.2f, BACK = 0.65f, WHOLE = 0.85f;
    /** The bottom block, in pixels, just before it goes, and how low the rest slides. */
    private static final float SMALL = 5, LOW = 1;

    public static final WalkPose WALK = AshPoses::drifts;
    private static final float STRIDE = new AshDrift().stride;

    private static void drifts(Body b, float p, WalkPose.Going g) {
        b.forward = STRIDE * smooth(part(p, GONE * 0.7f, BACK));
        if (g.walking() < 0.05f || p <= 0) return;
        boolean gone = p > GONE && p < BACK;
        b.hidden[FEET] = gone;
        if (p <= GONE) {
            float small = 1 - (1 - SMALL / SIZE[FEET]) * smooth(part(p, 0, GONE * 0.6f)), drops = 1 - smooth(part(p, GONE * 0.6f, GONE));
            b.wide[FEET] *= small;
            // Its last pixels go quickly, so that the rest comes down and doesn't jump.
            b.tall[FEET] *= Math.max(0.05f, small * drops);
        } else if (!gone) {
            float comes = smooth(part(p, BACK, WHOLE));
            b.wide[FEET] *= 0.6f + 0.4f * comes;
            b.tall[FEET] *= Math.max(0.05f, comes);
        }
        float slides = held(p, GONE * 0.7f, GONE + 0.1f, BACK - 0.05f, WHOLE);
        b.stub -= LOW * slides;
        b.lean -= 5 * slides;
        b.stubZ[0] += 1.5f * slides;
        b.stubZ[1] -= 1.5f * slides;
        b.gap[HEAD] += 0.8f * bump(part(p, BACK, WHOLE));
    }

    /** Its dots go up after the puff, and then it dusts itself off, one mitt and the other. */
    public static void pat(Body b, float t) {
        b.squash(1 - 0.16f * held(t, 0, 2, 3, 7));
        float up = held(t, 2, 6, 12, 16);
        b.lookY = Math.max(b.lookY, up);
        b.pitched[HEAD] -= 14 * up;
        float dusts = held(t, 14, 17, 26, 30), left = Math.max(0, wave(t / 6)), right = Math.max(0, -wave(t / 6));
        mitt(b, 0, dusts, 2.6f, 2 - 4 * left, 4.6f);
        mitt(b, 1, dusts, 2.6f, 2 - 4 * right, 4.6f);
        b.pitched[HEAD] += 12 * dusts;
    }

    /** It comes apart a little all over, and closes up again where it stands. */
    public static void knocked(Body b, float t, float way) {
        float loose = held(t, 0, 3, 8, 26);
        for (int i = 0; i < 3; i++) {
            b.size[i] *= 1 - 0.22f * loose;
            b.x[i] += (i % 2 == 0 ? 1.4f : -1.4f) * loose * wave(t / 13 + i * 0.3f);
        }
        b.lean += way * 6 * held(t, 0, 3, 5, 14);
        b.shut = Math.max(b.shut, held(t, 0, 2, 5, 9));
        // And looks at itself.
        b.pitched[HEAD] += 14 * held(t, 20, 25, 31, 38);
    }

    /** Shakes it all off, steps out of the cloud, and looks back at it. */
    static void dust(Body b, float t, float light) {
        float shakes = held(t, 0, 2, 13, 16), far = 0.6f + 0.6f * light;
        b.turned[FEET] += 12 * far * wave(t / 4) * shakes;
        b.turned[BELLY] -= 18 * far * wave(t / 4) * shakes;
        b.turned[HEAD] += 22 * far * wave(t / 4 - 0.2f) * shakes;
        b.squash(1 - 0.06f * shakes);
        b.shut = Math.max(b.shut, shakes);
        float out = held(t, 16, 21, 31, 36), looks = held(t, 21, 24, 29, 33);
        b.forward += 6 * out;
        b.up += (0.6f + 3 * light) * (bump(part(t, 16, 21)) + 0.6f * bump(part(t, 31, 36)));
        b.turned[HEAD] += 120 * looks;
        b.turned[BELLY] += 25 * looks;
    }
}
