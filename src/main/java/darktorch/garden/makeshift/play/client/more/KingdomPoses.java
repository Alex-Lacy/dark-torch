package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.play.more.KingdomStands;
import darktorch.garden.makeshift.walk.Walk;
import darktorch.garden.makeshift.walk.Walks;

/** Kingdomstone, which nothing moves: how it plods, so heavily that whoever is near bounces, answers a hand and a knock, and sits you down beside it. */
public final class KingdomPoses {
    private KingdomPoses() {}

    private static final Walk PLOD = Walks.of(Family.KINGDOM);
    /** Pixels: how far its feet go, how high, how far it bobs, and how far its mitts swing against them. */
    private static final float REACH = 4, LIFTS = 1.3f, BOBS = 0.5f, SWINGS = 4;
    /** Blocks from it that its steps are felt, how high they throw whoever is there, in pixels, and for how many ticks. */
    public static final double FELT = 2;
    private static final float THROWS = 1, FOR = 4;
    private static final String PHASE = "kingdom.phase", THROWN = "kingdom.thrown";

    /** One foot and then the other, with its mitts swinging against them, as a player's arms do. */
    public static final WalkPose WALK = KingdomPoses::plod;

    private static void plod(Body b, float p, WalkPose.Going g) {
        float u = part(p, 0, PLOD.hold), w = g.walking(), apart = 1 - Math.abs(2 * u - 1);
        b.forward = PLOD.stride * u;
        b.up = BOBS * Math.abs(wave(u)) * w;
        FamiliesTwoPoses.steps(b, u, REACH * w, LIFTS * w);
        mitt(b, 0, w, 4.6f, -1, 0.5f - SWINGS * apart * w);
        mitt(b, 1, w, 4.6f, -1, 0.5f + SWINGS * apart * w);
    }

    // ---- What its steps do to the others ----

    /** Whether a foot came down between these two moments of its walk. */
    public static boolean lands(float was, float now) {
        float half = PLOD.hold / 2;
        return was < half && now >= half || was > half && was < PLOD.hold && (now >= PLOD.hold || now < was - half);
    }

    static void treads(Makeshift m, float partial) {
        float now = m.stride.phase(partial), was = m.notes.get(PHASE) instanceof Float f ? f : now;
        m.notes.put(PHASE, now);
        if (!m.stilts() && m.onGround() && m.stride.going(partial) > 0.5f && lands(was, now)) throwsUp(m, m.level().getGameTime() + (double) partial);
    }

    /** A foot of its has just come down, and everyone near jumps a hair. */
    public static void throwsUp(Makeshift m, double at) {
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(FELT), o -> o != m && o.onGround() && o.distanceTo(m) <= FELT)) o.notes.put(THROWN, at);
    }

    static void shaken(Body b, Makeshift m, float partial) {
        if (m.notes.get(THROWN) instanceof Double at) b.up += thrown((float) (m.level().getGameTime() + (double) partial - at));
    }

    /** How high, this many ticks after. */
    public static float thrown(float t) {
        return THROWS * bump(part(t, 0, FOR));
    }

    // ---- Its belly's answers ----

    /** It looks up, and holds your gaze. */
    public static void pat(Body b, float t) {
        float on = held(t, 1, 8, 24, 30);
        b.pitched[HEAD] -= 15 * on;
        b.lookY = Math.max(b.lookY, on);
        b.lookX *= 1 - on;
        if (on > 0.5f) b.shut = 0;
    }

    /** A fall: it hardly notices. */
    public static void knocked(Body b, float t) {
        b.gap[HEAD] += bump(part(t, 1, 6));
        b.squash(1 - 0.06f * bump(part(t, 0, 4)));
    }

    /** On the chin: a step back, its head going a little further than the rest, and a step forward to where it was. */
    static void takesIt(Body b, float t) {
        FamiliesTwoPoses.quiet(b);
        float back = part(t, 0, KingdomStands.GOES), on = part(t, KingdomStands.GOES + 1, KingdomStands.GOES + KingdomStands.COMES);
        b.pitched[HEAD] -= 12 * held(t, 0, 2, 5, 11);
        b.stubUp[0] += LIFTS * bump(back);
        b.stubZ[0] -= REACH * bump(back);
        b.stubUp[1] += LIFTS * bump(part(t, 4, 9));
        b.stubUp[0] += LIFTS * bump(part(on, 0, 0.5f));
        b.stubUp[1] += LIFTS * bump(part(on, 0.5f, 1));
        b.gap[HEAD] += 0.7f * bump(part(t, 16, 20));
        b.shut = Math.max(b.shut, held(t, 0, 1, 3, 6));
    }

    /** Down it sits with a thud, pats the ground beside it twice, and looks at you. A light one bounces. */
    static void stand(Body b, float t, float light) {
        float on = held(t, 2, 8, 48, 55);
        b.stub *= 1 - on;
        b.squash(1 - 0.05f * on - (0.1f + 0.14f * light) * bump(part(t, 7, 13)));
        b.up += 4 * light * bump(part(t, 12, 19));
        b.stubZ[0] += 2.5f * on;
        b.stubZ[1] += 2.5f * on;
        float out = held(t, 15, 20, 34, 40), pats = bump(part(t, 19, 24)) + bump(part(t, 28, 33));
        // The ground is well below the middle of its belly.
        mitt(b, 0, out, 8, -3.5f - 3 * pats, 1.5f);
        b.tip += 7 * out;
        b.edge = 3;
        float down = held(t, 16, 20, 31, 35), you = held(t, 34, 39, 48, 53);
        b.turned[HEAD] += 25 * down;
        b.pitched[HEAD] += 10 * down - 10 * you;
        b.lookY = Math.max(-down, you);
        b.lookX *= 1 - you;
    }
}
