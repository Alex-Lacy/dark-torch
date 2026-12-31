package darktorch.garden.makeshift.play.client;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.play.PlayActs;

/** The twelve born habits, by number. */
public final class HabitPoses {
    private HabitPoses() {}

    /** How far off, in blocks, the nearest one is whose head is being straightened. */
    private static float beside(Makeshift m) {
        float least = 1.1f;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(1.5), o -> o != m && o.act() == PlayActs.STRAIGHTENED)) least = Math.min(1.6f, o.distanceTo(m));
        return least;
    }

    /** Its head is knocked straight in two nudges, stays so for a while, and eases back to how it was. */
    public static void straightened(Body b, float t) {
        // Further out than it ever is by itself, so that there's something to see.
        float crooked = smooth(part(t, 0, 6)) * (1 - 0.5f * out(part(t, 7, 10)) - 0.5f * out(part(t, 12, 15))), square = part(t, 7, 15) * (1 - smooth(part(t, 52, 82)));
        b.turned[HEAD] += 16 * crooked;
        b.rolled[HEAD] -= 7 * crooked;
        b.askew *= 1 - square;
        b.gap[HEAD] += 0.5f * (bump(part(t, 7, 11)) + bump(part(t, 12, 16)));
        // It looks up at being seen to.
        b.lookY = Math.max(b.lookY, held(t, 2, 6, 24, 34));
        b.shut = Math.max(b.shut, held(t, 16, 18, 21, 24));
    }

    public static void straightensItsOwn(Body b, float t) {
        straightened(b, t);
        float on = held(t, 0, 5, 18, 24), nudge = bump(part(t, 7, 11)) + bump(part(t, 12, 16));
        mitts(b, on, 6.4f - nudge, 7, 0);
        b.lookY = 0;
    }

    public static void pose(int habit, Body b, float t, Makeshift m) {
        switch (habit) {
            // Looks back over its shoulder.
            case 0 -> {
                float on = held(t, 1, 6, 18, 24);
                b.turned[HEAD] += 115 * on;
                b.turned[BELLY] += 25 * on;
            }
            case 1 -> TemperPoses.sneeze(b, t, 1);
            // Pats the top of its own head, twice.
            case 2 -> {
                float on = held(t, 0, 5, 18, 23), down = bump(part(t, 6, 11)) + bump(part(t, 12, 17));
                mitt(b, 0, on, 1, 14.4f - 1.8f * down, 0);
                b.squash(HEAD, 1 - 0.13f * down);
                b.lookY = Math.max(b.lookY, on);
            }
            // Taps its mitts together, counting.
            case 3 -> {
                float on = held(t, 0, 4, 25, 30), taps = Math.abs(wave(t / 12));
                mitts(b, on, 1.6f + 2.2f * taps, 0.5f, 5);
                b.pitched[HEAD] += 9 * on;
                b.lookY = -on;
                b.lookX = 0.7f * wave(t / 24) * on;
            }
            // Spins once.
            case 4 -> {
                b.turn += 360 * smooth(part(t, 1, 14));
                b.up += 1.5f * bump(part(t, 1, 14));
                b.squash(1 - 0.22f * bump(part(t, 13, 20)));
            }
            // Hums two notes, its head going one way and the other.
            case 5 -> {
                b.rolled[HEAD] += 11 * (held(t, 0, 4, 9, 13) - held(t, 12, 16, 22, 28));
                b.squash(HEAD, 1 + 0.07f * (bump(part(t, 0, 8)) + bump(part(t, 12, 20))));
            }
            // Waves.
            case 6 -> {
                float on = held(t, 0, 4, 20, 25);
                mitt(b, 1, on, 7 + 1.8f * wave(t / 7), 9, 1);
                b.tip -= 4 * on;
                b.edge = -3;
            }
            // Trips flat on its face, gets up, and bows as if it meant to.
            case 7 -> {
                float over = part(t, 0, 5);
                falls(b, 84 * over * over * (1 - smooth(part(t, 11, 18))));
                b.pitched[HEAD] += 24 * held(t, 22, 27, 32, 38);
                b.lean += 13 * held(t, 22, 27, 32, 38);
                mitt(b, 0, held(t, 21, 26, 33, 38), 2, 0, 4.5f);
                mitt(b, 1, held(t, 21, 26, 33, 38), 7, 2, -1);
            }
            // Stands on one foot.
            case 8 -> {
                float on = held(t, 0, 6, 31, 38);
                b.tip += (9 + 2.5f * wave(t / 9)) * on;
                b.edge = 1.6f;
                b.stubUp[1] += 2 * on;
                b.stubZ[1] -= 1.5f * on;
                mitts(b, on, 7, 1.5f + wave(t / 9), 0);
            }
            // Covers its dots, and peeks.
            case 9 -> {
                float on = held(t, 0, 4, 29, 35), peek = held(t, 13, 15, 20, 23);
                b.squash(1 - 0.1f * on);
                covers(b, on);
                b.mittX[0] += 2.6f * peek;
                b.mittY[0] -= 2 * peek;
                b.pitched[HEAD] += 8 * on * (1 - peek);
            }
            // Stops to look at something.
            case 10 -> {
                float on = held(t, 0, 5, 26, 31);
                b.turned[HEAD] -= 48 * on;
                b.pitched[HEAD] += 15 * on;
                b.lean += 7 * on;
                b.lookY = -on;
            }
            // Reaches out and sets a head straight.
            case 11 -> {
                float on = held(t, 0, 5, 17, 23), nudge = bump(part(t, 7, 11)) + bump(part(t, 12, 16));
                // As far as its friend's head, wherever that is.
                b.forward += Math.clamp(beside(m) * 16 - 13, 0, 7) * on;
                mitts(b, on, 4.6f - 0.8f * nudge, 6.5f, 8);
                b.lean += 5 * on;
                b.stub += on;
                b.lookY = Math.max(b.lookY, 0.5f * on);
            }
            default -> {}
        }
    }
}
