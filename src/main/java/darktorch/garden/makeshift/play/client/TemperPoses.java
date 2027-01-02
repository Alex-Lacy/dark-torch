package darktorch.garden.makeshift.play.client;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.play.Ground;

/** How each belly answers a hand, softly, and a knock. */
public final class TemperPoses {
    private TemperPoses() {}

    /** A head this heavy goes first when it's hit from behind. */
    private static final int HEAVY = 5;

    public static void pat(Body b, float t, Makeshift m) {
        pat(b, t, m, m.family(BELLY));
        // It's pleased.
        b.lookY = Math.max(b.lookY, 0.8f * held(t, 0, 3, 20, 28));
    }

    private static void pat(Body b, float t, Makeshift m, Family belly) {
        switch (belly) {
            case WOOL -> {
                float flat = held(t, 0, 3, 6, 9), up = bump(part(t, 8, 16));
                b.squash(1 - 0.5f * flat);
                b.squash(1 + 0.15f * up);
                b.squash(1 - 0.12f * bump(part(t, 16, 21)));
                b.up += 3 * up;
            }
            case HAY -> sneeze(b, t, 1);
            case METAL -> {
                b.x[HEAD] += 0.7f * shake(t, 2.6f, 24);
                b.x[BELLY] -= 0.35f * shake(t, 2.6f, 14);
                b.gap[HEAD] += 0.7f * held(t, 0, 2, 16, 24);
            }
            case STONE -> {
                b.up += 1.2f * bump(part(t, 0, 5));
                b.gap[BELLY] += 1.4f * bump(part(t, 1, 8));
                b.gap[HEAD] += 1.8f * bump(part(t, 2, 11));
                b.turned[BELLY] += 8 * bump(part(t, 1, 8));
                b.turned[HEAD] -= 8 * bump(part(t, 2, 11));
            }
            case WOOD -> rocks(b, t, 16);
            case ICE -> {
                float round = smooth(part(t, 1, 20));
                b.turn += 360 * round;
                b.squash(1 - 0.1f * held(t, 0, 2, 3, 6));
                mitts(b, held(t, 2, 6, 14, 20), 6.5f, 0, 0);
            }
            case DARK -> puff(b, t, 0.75f);
            case GILT -> posed(b, held(t, 0, 3, 23, 29), 1);
            case SLIME -> darktorch.garden.makeshift.play.client.more.SlimePoses.pat(b, t);
            case GLASS -> darktorch.garden.makeshift.play.client.more.GlassPoses.pat(b, t);
            case LOOSE -> darktorch.garden.makeshift.play.client.more.LoosePoses.pat(b, t);
            case ASH -> darktorch.garden.makeshift.play.client.more.AshPoses.pat(b, t);
            case STAR -> darktorch.garden.makeshift.play.client.more.StarPoses.pat(b, t);
            case NIGHT -> darktorch.garden.makeshift.play.client.more.NightPoses.pat(b, t);
            // -
            // -
            case MERCY -> darktorch.garden.makeshift.play.client.more.MercyPoses.pat(b, t);
            case WRATH -> darktorch.garden.makeshift.play.client.more.WrathPoses.pat(b, t);
            case LAUREL -> darktorch.garden.makeshift.play.client.more.LaurelPoses.pat(b, t);
            case PAPER -> darktorch.garden.makeshift.play.client.more.PaperPoses.pat(b, t);
            case DREAM -> darktorch.garden.makeshift.play.client.more.DreamPoses.pat(b, t);
            case KINGDOM -> darktorch.garden.makeshift.play.client.more.KingdomPoses.pat(b, t);
        }
    }

    public static void knocked(Body b, float t, Makeshift m, boolean on) {
        knocked(b, t, m, on, m.family(BELLY));
    }

    private static void knocked(Body b, float t, Makeshift m, boolean on, Family belly) {
        float way = on ? 1 : -1;
        boolean splits = belly == Family.STONE
                || darktorch.garden.makeshift.play.client.more.FamiliesOnePoses.keepsItsFeet(belly)
                // -
                // -
                || belly == Family.WRATH
                || darktorch.garden.makeshift.play.client.more.FamiliesTwoPoses.upright(belly)
                ;
        boolean stands = belly == Family.METAL || belly == Family.DARK || belly == Family.GILT
                // -
                // -
                ;
        if (on && !splits && !stands && m.family(HEAD).weight >= HEAVY) {
            // Flat on its face, and up again.
            float over = part(t, 0, 7);
            falls(b, 86 * over * over * (1 - smooth(part(t, 22, 32))) - 5 * bump(part(t, 7, 11)));
            b.stub *= 1 - 0.5f * bump(part(t, 22, 32));
            b.shut = Math.max(b.shut, held(t, 6, 8, 14, 18));
            return;
        }
        switch (belly) {
            case WOOL -> {
                float flat = held(t, 0, 2, 3, 6);
                b.squash(1 - 0.55f * flat);
                float hop = bump(part(t, 5, 15));
                b.up += 8 * hop;
                b.squash(1 + 0.15f * hop);
                b.gap[BELLY] += 1.5f * hop;
                b.gap[HEAD] += 3 * hop;
                for (int i = 0; i < 3; i++) b.squash(i, 1 - 0.3f * bump(part(t, 14 + i * 1.3f, 20 + i * 1.3f)));
            }
            case HAY -> {
                b.lean += way * 16 * held(t, 0, 3, 5, 14);
                b.tip += 7 * shake(t, 9, 28);
                b.edge = b.tip > 0 ? 3 : -3;
                b.stubZ[0] += 2 * shake(t, 6, 24);
                b.stubZ[1] -= 2 * shake(t, 6, 24);
                sneeze(b, t - 10, 1.3f);
            }
            case METAL -> {
                b.x[HEAD] += 1.1f * shake(t, 2.2f, 26);
                b.x[BELLY] -= 0.5f * shake(t, 2.2f, 16);
                b.gap[HEAD] += bump(part(t, 0, 6));
            }
            case STONE -> splits(b, t, m, way);
            case WOOD -> {
                // Right over, and rolled back up by its own round weight.
                float over = held(t, 0, 6, 9, 17);
                falls(b, way * (74 * over + 16 * shake(Math.max(0, t - 17), 10, 20) * part(t, 17, 19)));
                b.turn += 20 * bump(part(t, 2, 16));
            }
            case ICE -> {
                b.lean += way * -9 * held(t, 0, 3, 30, 39);
                b.stub *= 1 - held(t, 0, 3, 32, 39);
                mitts(b, held(t, 1, 4, 28, 36), 6.5f, 1, 0);
                b.z[HEAD] -= way * 3 * bump(part(t, 0, 5));
                b.z[BELLY] -= way * 1.5f * bump(part(t, 0, 5));
            }
            case DARK -> puff(b, t, 1);
            case GILT -> posed(b, held(t, 0, 2, 30, 39), way);
            case SLIME -> darktorch.garden.makeshift.play.client.more.SlimePoses.knocked(b, t);
            case GLASS -> darktorch.garden.makeshift.play.client.more.GlassPoses.knocked(b, t, m, way);
            case LOOSE -> darktorch.garden.makeshift.play.client.more.LoosePoses.knocked(b, t);
            case ASH -> darktorch.garden.makeshift.play.client.more.AshPoses.knocked(b, t, way);
            case STAR -> darktorch.garden.makeshift.play.client.more.StarPoses.knocked(b, t, way);
            case NIGHT -> darktorch.garden.makeshift.play.client.more.NightPoses.knocked(b, t);
            // -
            // -
            case MERCY -> darktorch.garden.makeshift.play.client.more.MercyPoses.knocked(b, t);
            case WRATH -> splits(b, t, m, way);
            case LAUREL -> darktorch.garden.makeshift.play.client.more.LaurelPoses.knocked(b, t, way);
            case PAPER -> darktorch.garden.makeshift.play.client.more.PaperPoses.knocked(b, t);
            case DREAM -> darktorch.garden.makeshift.play.client.more.DreamPoses.knocked(b, t);
            case KINGDOM -> darktorch.garden.makeshift.play.client.more.KingdomPoses.knocked(b, t);
        }
    }

    /** Back, and out with it. */
    public static void sneeze(Body b, float t, float much) {
        if (t <= 0) return;
        float in = held(t, 0, 6, 7, 9), out = held(t, 7, 9, 10, 17);
        b.pitched[HEAD] += much * (-14 * in + 22 * out);
        b.lean += much * (-4 * in + 7 * out);
        b.squash(BELLY, 1 + 0.1f * in - 0.18f * out);
        b.shut = Math.max(b.shut, held(t, 3, 6, 12, 15));
    }

    private static void rocks(Body b, float t, float far) {
        b.tip += far * shake(t, 11, 29);
        b.edge = b.tip > 0 ? 3 : -3;
    }

    private static void puff(Body b, float t, float much) {
        float gone = held(t, 0, 2.5f, 8, 16) * much;
        for (int i = 0; i < 3; i++) {
            b.tall[i] *= 1 - 0.88f * gone;
            b.wide[i] *= 1 + 0.35f * bump(part(t, 0, 5)) * much - 0.25f * gone;
        }
        b.stub *= 1 - gone;
    }

    /** Bolt upright, its head turned to be admired and one mitt out. */
    public static void posed(Body b, float much, float side) {
        b.turned[HEAD] += 30 * side * much;
        mitt(b, side > 0 ? 0 : 1, much, 7, 2.5f, 1);
        b.pitched[HEAD] -= 6 * much;
    }

    /** Its three blocks go three ways along the ground, lie there, and hop home, feet first. */
    private static void splits(Body b, float t, Makeshift m, float way) {
        if (t >= 38) return;
        float far = Ground.skitters(m.level(), m.position());
        b.apart = true;
        b.stub = 0;
        float[] sides = {0, 50, -50};
        float under = 0;
        for (int i = 0; i < 3; i++) {
            float home = part(t, 20 + i * 5, 28 + i * 5), out = Body.out(part(t, 0, 9)) * (1 - smooth(home)), a = sides[i] * (float) Math.PI / 180;
            b.x[i] = far * out * (float) Math.sin(a);
            b.z[i] = way * far * out * (float) Math.cos(a);
            float falls = part(t, 0, 4);
            b.bottom[i] = under * Math.max(1 - falls * falls, Body.out(home)) + 4 * bump(home) + 1.5f * bump(part(t, 4, 8));
            b.turned[i] = (i == 1 ? 50 : -65) * out;
            b.pitched[i] = 10 * bump(home);
            under += SIZE[i];
        }
        // Up on its feet at the end of it.
        float up = part(t, 35, 38);
        b.stub = STUB * up;
        for (int i = 0; i < 3; i++) b.bottom[i] += b.stub;
    }
}
