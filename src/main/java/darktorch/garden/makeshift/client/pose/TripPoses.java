package darktorch.garden.makeshift.client.pose;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.held;
import static darktorch.garden.makeshift.play.client.Hold.mitt;
import static darktorch.garden.makeshift.play.client.Hold.mitts;
import static darktorch.garden.makeshift.play.client.Hold.shake;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.client.Body;
import net.minecraft.util.Mth;

/** How each belly takes the fall at the end of its first run over to somebody. All begin and end as it stands, {@code LifeActs.TRIP_TICKS} apart. */
public final class TripPoses {
    private TripPoses() {}

    /** Flat out, in degrees. */
    private static final float FLAT = 84;
    /** When the slowest of them hits the ground. */
    public static final float TOPPLED = 11;

    /** False if that belly has no way of its own. */
    static boolean pose(Family belly, Body b, float t) {
        switch (belly) {
            case SLIME -> bounces(b, t);
            case GLASS -> teeters(b, t);
            case LOOSE -> slumps(b, t);
            case ASH -> settles(b, t);
            case STAR -> floats(b, t);
            case NIGHT -> topples(b, t);
            case MERCY -> splats(b, t);
            case WRATH -> stamps(b, t);
            case LAUREL -> recovers(b, t);
            case PAPER -> flutters(b, t);
            case DREAM -> nods(b, t);
            case KINGDOM -> pushesUp(b, t);
            default -> {
                return false;
            }
        }
        return true;
    }

    /** On its face, squashed flat, and straight back up off it, and then it can't stop wobbling. */
    private static void bounces(Body b, float t) {
        float down = part(t, 0, 6), up = out(part(t, 10, 14));
        b.lean += FLAT * down * down * (1 - up) - 18 * bump(part(t, 13, 19));
        b.squash(1 - 0.4f * bump(part(t, 5, 11)));
        b.squash(1 + 0.25f * bump(part(t, 10, 16)));
        b.up += 4 * bump(part(t, 11, 17));
        if (t > 16) b.squash(1 + 0.13f * shake(t - 16, 5, 14));
        mitts(b, held(t, 1, 4, 22, 29), 5.5f, 4, 2);
    }

    /** It tips, stops itself short of the ground with its dots wide, and rights itself a very little at a time. */
    private static void teeters(Body b, float t) {
        float tips = 40, back = (part(t, 15, 16) + part(t, 19, 20) + part(t, 23, 24) + part(t, 27, 28)) / 4;
        b.lean += tips * out(part(t, 0, 5)) * (1 - back);
        b.stubLean[1] -= 50 * held(t, 0, 5, 22, 28);
        mitts(b, held(t, 1, 4, 24, 30), 8, 2, 0);
        b.dotsWide = held(t, 3, 5, 14, 18);
        b.shut *= 1 - b.dotsWide;
    }

    /** All of it runs out into a heap, dots and all, and heaps itself up again a bit too high. */
    private static void slumps(Body b, float t) {
        float flat = out(part(t, 0, 6)) * (1 - smooth(part(t, 14, 21))), over = bump(part(t, 19, 28));
        for (int i = 0; i < 3; i++) {
            b.tall[i] *= Mth.lerp(flat, 1, 0.42f);
            b.wide[i] *= Mth.lerp(flat, 1, 1.35f);
        }
        b.squash(1 + 0.14f * over);
        b.pour += 0.5f * bump(part(t, 0, 6));
        b.stub *= 1 - flat;
        b.shut = Math.max(b.shut, bump(part(t, 9, 13)));
    }

    /** Down as a flake comes down, one way and the other, and up again with a shake. */
    private static void settles(Body b, float t) {
        float down = smooth(part(t, 0, 13)), up = smooth(part(t, 19, 26));
        b.lean += FLAT * down * (1 - up);
        b.up += 4 * bump(part(t, 0, 13));
        b.tip += 14 * wave(part(t, 0, 13)) * (1 - part(t, 9, 13));
        mitts(b, held(t, 1, 5, 20, 27), 6.5f, 3, 0.5f);
        if (t > 22) b.turn += 14 * shake(t - 22, 3, 8);
        b.shut = Math.max(b.shut, bump(part(t, 12, 18)));
    }

    /** It trips, and the ground never comes. */
    private static void floats(Body b, float t) {
        float on = held(t, 0, 7, 19, 30);
        b.lean += 58 * on;
        b.up += 5 * on + 0.8f * wave(t / 15) * on;
        b.gap[BELLY] += 1.5f * on;
        b.gap[HEAD] += 1.5f * on;
        b.stub *= 1 - on;
        mitts(b, on, 8, 2 + wave(t / 10), 0);
        b.pitched[HEAD] -= 30 * on;
        b.dotsWide = held(t, 6, 9, 15, 20);
    }

    /** As a pillar goes: slowly, all in one piece, and all at once at the end. */
    private static void topples(Body b, float t) {
        float down = part(t, 0, TOPPLED), up = smooth(part(t, 17, 29));
        b.lean += FLAT * down * down * down * (1 - up) - 3 * bump(part(t, TOPPLED, TOPPLED + 3));
        b.shut = Math.max(b.shut, bump(part(t, TOPPLED - 1, TOPPLED + 5)));
    }

    /** Flat, with a splash, and then it shakes itself like a dog. */
    private static void splats(Body b, float t) {
        float down = part(t, 0, 6), up = smooth(part(t, 13, 19));
        b.lean += FLAT * down * down * (1 - up);
        b.squash(1 - 0.45f * bump(part(t, 5, 13)));
        b.z[BELLY] += 3 * wave(part(t, 6, 18) * 1.5f) * (1 - part(t, 12, 18));
        mitts(b, held(t, 1, 4, 14, 19), 6, 4, 2);
        if (t > 19) b.turn += 25 * shake(t - 19, 3, 11);
        b.shut = Math.max(b.shut, held(t, 18, 20, 26, 29));
    }

    /** It won't fall. It gets a foot under itself, hard, swells down with rage, and lets it out. */
    private static void stamps(Body b, float t) {
        b.lean += 38 * out(part(t, 0, 3)) * (1 - out(part(t, 4, 7))) - 7 * bump(part(t, 6, 12));
        b.stubZ[0] += 3.5f * held(t, 1, 4, 9, 14);
        b.stubUp[0] += 2.5f * bump(part(t, 1, 5));
        b.squash(1 - 0.16f * bump(part(t, 4, 7)));
        b.squash(1 - 0.25f * smooth(part(t, 9, 20)) * (1 - part(t, 20, 22)));
        b.squash(1 + 0.2f * bump(part(t, 21, 28)));
        b.shut = Math.max(b.shut, 0.4f * held(t, 6, 9, 20, 23));
    }

    /** One foot, the other, one more, very nearly, and up it comes with its mitts in the air as if it had meant to. */
    private static void recovers(Body b, float t) {
        b.lean += 42 * bump(part(t, 0, 14));
        for (int k = 0; k < 3; k++) {
            float steps = bump(part(t, 2 + 4 * k, 6 + 4 * k));
            b.stubUp[k % 2] += 2 * steps;
            b.stubZ[k % 2] += 3 * steps;
        }
        float swings = held(t, 0, 3, 10, 14);
        mitt(b, 0, swings, 6, 3 + 5 * wave(t / 6), 0);
        mitt(b, 1, swings, 6, 3 - 5 * wave(t / 6), 0);
        if (t > 14) mitts(b, held(t, 14, 17, 25, 30), 5, 9.5f, 0);
        b.up += 4 * bump(part(t, 15, 21)) + 3 * bump(part(t, 21, 26));
        b.squash(1 - 0.12f * bump(part(t, 26, 30)));
    }

    /** Thin as a card, down it goes from side to side, its three coming apart in the air, and up it is blown again. */
    private static void flutters(Body b, float t) {
        float down = smooth(part(t, 0, 13)), up = smooth(part(t, 18, 27)), on = down * (1 - up), thin = held(t, 0, 3, 24, 30);
        b.lean += FLAT * on;
        b.tip += 20 * wave(part(t, 0, 13) * 1.5f) * (1 - part(t, 10, 13));
        b.up += 5 * bump(part(t, 0, 13)) + 3 * bump(part(t, 18, 27));
        for (int i = 0; i < 3; i++) {
            b.deep[i] = Mth.lerp(thin, b.through(i), 0.4f);
            b.turned[i] += (i - 1) * 35 * on;
            b.x[i] += (i - 1) * 2 * on;
        }
        b.shut = Math.max(b.shut, bump(part(t, 12, 17)));
    }

    /** It has dropped off on its feet. It gets most of the way down before it notices. */
    private static void nods(Body b, float t) {
        float over = smooth(part(t, 1, 14)), back = out(part(t, 14, 18));
        b.lean += 52 * over * (1 - back) - 9 * bump(part(t, 16, 23));
        b.pitched[HEAD] += 16 * over * (1 - back);
        b.shut = Math.max(b.shut, part(t, 0, 3) * (1 - part(t, 14, 15)));
        // Awake: one dot first, and then the other.
        float woke = part(t, 14, 15);
        b.shutEach[0] = woke * (1 - part(t, 17, 19));
        b.shutEach[1] = woke * (1 - part(t, 21, 23));
        b.lookX = Mth.lerp(held(t, 22, 24, 26, 30), b.lookX, 1);
        mitts(b, held(t, 14, 16, 20, 25), 7, 3, 1);
    }

    /** Down on both mitts, as a player's arms would go out, a moment to think about it, and it pushes itself up. */
    private static void pushesUp(Body b, float t) {
        float down = part(t, 0, 6), up = smooth(part(t, 14, 24));
        b.lean += 66 * down * down * (1 - up) + 5 * bump(part(t, 10, 14));
        b.pitched[HEAD] -= 30 * held(t, 4, 8, 16, 24);
        mitts(b, held(t, 0, 3, 21, 28), 4, 4.5f, 7);
        b.squash(1 - 0.08f * bump(part(t, 5, 9)));
    }
}
