package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;
import static darktorch.garden.makeshift.play.client.more.FamiliesOnePoses.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.play.more.FamiliesOneSent;
import darktorch.garden.makeshift.walk.more.GlassTiptoe;

/** Glass: tall, straight and stiff. It never bends, leans or squashes, only stops and starts. */
public final class GlassPoses {
    private GlassPoses() {}

    /** Four steps, each this much of the cycle, and then it is frozen. */
    private static final int STEPS = 4;
    private static final float STEP = 0.15f, FROZEN = 0.6f;
    /** How tall it draws itself up, on how long legs, how far each foot reaches, and how high it lifts it. */
    private static final float TALL = 1.1f, LEGS = 5, REACHES = 2, LIFTS = 1.2f;
    /** How far to one side its head rests, in degrees, and how far it goes over in a tick. */
    private static final float ASIDE = 35, SNAPS = 14;

    public static final WalkPose WALK = GlassPoses::tiptoes;
    private static final float STRIDE = new GlassTiptoe().stride;

    private static void tiptoes(Body b, float p, WalkPose.Going g) {
        float w = g.walking();
        b.stub = STUB + (LEGS - STUB) * w;
        for (int i = 0; i < 3; i++) b.tall[i] = some(w, TALL);
        b.askew *= 1 - w;
        int k = Math.min(STEPS - 1, (int) (p / STEP));
        float u = p >= FROZEN ? 1 : smooth(part(p, k * STEP, k * STEP + STEP * 0.85f));
        b.forward = STRIDE / STEPS * (k + u);
        int goes = k % 2, stays = 1 - goes;
        // From behind it to before it, and the other the other way as the body goes over it. Frozen, they come together.
        float done = 1 - smooth(part(p, FROZEN, FROZEN + 0.12f)), first = k == 0 ? 0.5f + 0.5f * u : u;
        b.stubZ[goes] = REACHES * (2 * first - 1) * w * done;
        b.stubZ[stays] = -REACHES * (2 * first - 1) * w * done;
        b.stubUp[goes] = LIFTS * bump(part(p, k * STEP, k * STEP + STEP)) * w;
    }

    private static final class Aside {
        final Clock clock = new Clock();
        float now = Float.NaN;
    }

    /** The way its head rests, and the look it takes the other way whenever it freezes in its walk. */
    static void looksAside(Body b, Makeshift m, float partial) {
        Aside a = (Aside) m.notes.computeIfAbsent("head aside", k -> new Aside());
        float side = FamiliesOneSent.right(m) ? -1 : 1, rests = m.family(BELLY) == Family.GLASS ? side * ASIDE : 0, since = a.clock.since(m, partial);
        a.now = Float.isNaN(a.now) ? rests : after(a.now, rests, SNAPS * since);
        b.turned[HEAD] += a.now;
        if (m.family(FEET) != Family.GLASS || m.stilts()) return;
        float p = m.stride.phase(partial), glance = held(p, 0.62f, 0.70f, 0.84f, 0.96f) * m.stride.going(partial);
        b.turned[HEAD] -= (a.now + side * ASIDE) * glance;
    }

    /** It rings, and stands frozen with its dots wide until it has. */
    public static void pat(Body b, float t) {
        still(b);
        float on = held(t, 0, 1, 10, 13);
        b.dotsWide = Math.max(b.dotsWide, on);
        b.shut *= 1 - on;
        for (int i = 0; i < 3; i++) b.tall[i] *= 1 + 0.06f * on;
        b.x[HEAD] += 0.35f * shake(t, 1.7f, 14);
    }

    /** Off it goes to the side its head was on, as straight as it stood, with its mitts out. */
    public static void knocked(Body b, float t, Makeshift m, float way) {
        float side = FamiliesOneSent.right(m) ? -1 : 1, on = held(t, 0, 3, 30, 39);
        b.tip -= side * 7 * on;
        b.edge = -side * 3;
        b.stub *= 1 + 0.6f * on;
        b.dotsWide = Math.max(b.dotsWide, held(t, 0, 2, 20, 30));
        b.x[HEAD] += 0.5f * shake(t, 1.7f, 16);
        mitts(b, held(t, 1, 4, 28, 36), 6.5f, 0.5f, 0);
    }

    /** Up on its toes, three stiff turns of an eighth, and frozen. Then down, and back round. */
    static void tiptoe(Body b, float t, float light) {
        float up = held(t, 0, 5, 30, 35);
        b.stub += 2 * (0.5f + 0.5f * light) * up;
        for (int i = 0; i < 3; i++) b.tall[i] *= 1 + 0.08f * up;
        float round = 0;
        for (int k = 0; k < 3; k++) round += 45 * part(t, 6 + k * 8, 8 + k * 8);
        b.turn += round * (1 - smooth(part(t, 30, 36)));
        b.dotsWide = Math.max(b.dotsWide, 0.6f * held(t, 23, 25, 28, 31));
        mitts(b, up, 5.6f, -1.5f, 0);
        // A heavy one rocks as each turn stops it.
        for (int k = 0; k < 3; k++) b.tip += 5 * (1 - light) * shake(Math.max(0, t - 8 - k * 8), 4, 6) * (t < 14 + k * 8 ? 1 : 0);
    }
}
