package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;
import static darktorch.garden.makeshift.play.client.more.FamiliesOnePoses.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.play.more.FamiliesOneSent;
import darktorch.garden.makeshift.play.more.NightStore;
import darktorch.garden.makeshift.walk.more.NightTread;

/** Night: slow, heavy and upright. */
public final class NightPoses {
    private NightPoses() {}

    /** In its cycle: back as far as it goes, over its foot, and still. In degrees: how far it rocks. */
    private static final float BACK = 0.3f, REACHED = 0.45f, OVER = 0.6f, STILL = 0.7f, ROCKS = 10;
    /** How far on a foot reaches, and how high it lifts. */
    private static final float REACHES = 5, LIFTS = 2;

    public static final WalkPose WALK = NightPoses::rocks;
    private static final float STRIDE = new NightTread().stride;

    private static void rocks(Body b, float p, WalkPose.Going g) {
        b.forward = STRIDE * (0.2f * smooth(part(p, BACK, REACHED)) + 0.8f * smooth(part(p, REACHED, STILL)));
        b.lean += keys(p, 0, 0, BACK, -ROCKS, REACHED, -ROCKS, OVER, ROCKS, STILL, 0) * g.walking();
        b.gap[HEAD] += 0.6f * bump(part(p, OVER, STILL)) * g.walking();
    }

    private static final class Foot {
        float phase;
        int goes;
    }

    /** One foot in each cycle, and the other in the next. */
    static void treads(Body b, Makeshift m, float partial) {
        Foot f = (Foot) m.notes.computeIfAbsent("treads", k -> new Foot());
        float p = m.stride.phase(partial), w = m.stride.going(partial);
        if (p < f.phase - 0.3f) f.goes = 1 - f.goes;
        f.phase = p;
        // It reaches out, and the body comes up to it.
        float on = smooth(part(p, 0.05f, REACHED)) * (1 - smooth(part(p, REACHED, STILL)));
        b.stubZ[f.goes] += REACHES * on * w;
        b.stubZ[1 - f.goes] -= REACHES * 0.5f * bump(part(p, REACHED, STILL)) * w;
        b.stubUp[f.goes] += LIFTS * bump(part(p, 0.05f, REACHED)) * w;
    }

    private static final class Risen {
        final Clock clock = new Clock();
        float now;
    }

    /** Its head stands up off it, a pixel for each knock it has saved. */
    static void rises(Body b, Makeshift m, float partial) {
        Risen r = (Risen) m.notes.computeIfAbsent("head risen", k -> new Risen());
        r.now = after(r.now, FamiliesOneSent.risen(m), 0.35f * r.clock.since(m, partial));
        if (r.now <= 0) return;
        b.gap[HEAD] += r.now;
        // What is in there hums.
        b.x[HEAD] += 0.08f * r.now * wave((m.tickCount + partial) / 2.3f);
    }

    public static void pat(Body b, float t) {
        float nods = bump(part(t, 4, 26));
        b.pitched[HEAD] += 18 * nods;
        b.lean += 3 * nods;
    }

    /** It takes it standing. Only its head jumps, and stays a little higher than it was. */
    public static void knocked(Body b, float t) {
        b.gap[HEAD] += 1.6f * bump(part(t, 0, 7));
        b.squash(BELLY, 1 + 0.12f * held(t, 0, 3, 8, 18));
        b.squash(FEET, 1 - 0.06f * held(t, 0, 3, 8, 18));
        b.shut = Math.max(b.shut, held(t, 2, 6, 14, 20));
    }

    /** Back, a nod with all of it behind, and out it goes. */
    static void letsGo(Body b, float t) {
        float back = held(t, 0, 5, NightStore.NODS - 2, NightStore.NODS), on = held(t, NightStore.NODS - 2, NightStore.NODS + 1, NightStore.NODS + 3, 25);
        b.lean += -9 * back + 13 * on;
        b.pitched[HEAD] += -10 * back + 20 * on;
        b.squash(BELLY, 1 + 0.12f * back - 0.16f * on);
        mitts(b, held(t, 1, 5, 18, 25), 5.5f, 1, 1);
    }

    static void inRain(Body b, float t) {
        still(b);
        float on = smooth(part(t, 0, 14));
        b.askew *= 1 - on;
        b.pitched[HEAD] -= 14 * on;
        b.lookX *= 1 - on;
        b.lookY = Math.max(b.lookY, on);
        b.shut = 0;
    }

    /** Leaning right back with its face to the sky and its mitts together, for a long time. */
    static void vigil(Body b, float t, float light) {
        // A heavy one takes longer to get there.
        float on = held(t, 0, 9 + 3 * (1 - light), 49, 59);
        b.lean -= 20 * on;
        b.pitched[HEAD] -= 14 * on;
        b.lookY = Math.max(b.lookY, on);
        b.lookX *= 1 - on;
        b.shut *= 1 - on;
        b.squash(1 + 0.04f * on);
        b.up += 2.5f * light * on;
        clasped(b, on, 0.5f);
    }
}
