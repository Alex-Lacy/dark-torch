package darktorch.client.fight;

import darktorch.fight.FaceOfTheDeep;
import darktorch.fight.FaceOfTheDeep.Lid;
import net.minecraft.util.Mth;

/** What moves on the Face of the Deep: its lids and their lashes, its pupils, its lips, and the gooseflesh on its cheeks. The rest of it is blocks. */
final class FaceBody {
    private FaceBody() {}

    private static final String SKIN = "darktorch:abyss/deep_fold", LASH = "darktorch:fight/old_bone", IRIS = "darktorch:abyss/deep_iris", BLACK = "darktorch:fight/lampblack", LIGHT = "darktorch:fight/light", BALL = "darktorch:abyss/deep_eye";
    private static final int AWAKE = 0x200;

    /** How far the lids are over it, from 0 to 1. */
    private static float cover(Lid lid, float t) {
        return switch (lid) {
            case SHUT, RIPPLES, SHIVERS, HAIR, SEAM -> 1;
            case OPENS -> 1 - Mth.clamp(t / FaceOfTheDeep.OPENING, 0, 1);
            case OPEN -> 0;
            case LASHES -> 0.07f + 0.03f * Mth.sin(t * 2.1f);
            case PATTERS -> 0.12f + 0.06f * Mth.sin(t * 1.3f);
            case FLUTTERS -> {
                float in = t % FaceOfTheDeep.CLAP / FaceOfTheDeep.CLAP;
                yield 0.72f * Mth.clamp(in < 0.7f ? in * in * 2.04f : (1 - in) / 0.3f, 0, 1);
            }
            case SQUEEZES -> Mth.clamp(t / FaceOfTheDeep.CREEP, 0, 1);
            case SHUTS -> Mth.clamp(t / FaceOfTheDeep.SHUTTING, 0, 1);
        };
    }

    /** How far its lashes stand up, from 0 to 1. */
    private static float stands(Lid lid, float t) {
        return switch (lid) {
            case LASHES -> Mth.clamp(t / 6, 0, 1);
            case PATTERS, FLUTTERS -> 0.5f;
            case SQUEEZES -> 0.25f;
            case SHUTS -> 1;
            case SHIVERS -> 0.3f * Mth.clamp((40 - t) / 10, 0, 1);
            default -> 0;
        };
    }

    private static void eye(Rig r, FightRenderers.PropState s) {
        Lid lid = Lid.values()[Math.min(s.state & 0xFF, Lid.values().length - 1)];
        boolean awake = (s.state & AWAKE) != 0, moves = lid.ordinal() >= Lid.OPENS.ordinal();
        if (lid == Lid.SHUT && !awake) return;
        float t = s.since, over = cover(lid, t), up = stands(lid, t), rattle = up > 0.2f ? 18 * up * Mth.sin(s.age * 2.6f) : 0;
        for (int x = -6; x <= 6; x++) {
            int k = -1;
            for (int z = 0; z <= 3; z++) if (Mth.square(x / 6.6f) + Mth.square(z / 3.6f) <= 1) k = z;
            if (k < 0) continue;
            // Shut and awake, its lids bulge over the ball behind them.
            float edge = k + 0.5f, at = edge * (1 - over), high = awake && k > 1 && Math.abs(x) < 6 ? 1 : 0;
            for (int side = -1; side <= 1; side += 2) {
                if (moves && over > 0.01f) for (int z = 0; z <= k; z++) {
                    double a = Math.max(z == 0 ? 0 : z - 0.5, at), b = z + 0.5;
                    if (a >= b) continue;
                    double top = 0.02 + (z < k ? high : 0) * over;
                    r.box(SKIN, x - 0.5, top - 0.45, side > 0 ? a : -b, x + 0.5, top, side > 0 ? b : -a);
                }
                if (moves && over > 0.01f && over < 0.99f) r.tint(0xFFB8B4B4).box(IRIS, x - 0.5, -0.42 + high * over, side * at - 0.05, x + 0.5, 0.05 + high * over, side * at + 0.05).plain();
                if (lid == Lid.SEAM || lid == Lid.HAIR) {
                    // Where it'll part, first a thread and then a finger wide.
                    double w = lid == Lid.HAIR ? 0.05 * Mth.clamp((40 - t) / 10, 0, 1) : 0.03 + 0.14 * Mth.clamp(t / FaceOfTheDeep.SEAM, 0, 1);
                    if (side > 0) r.bright(true).tint(0xFFB4B4B4).box(BALL, x - 0.5, high, -w, x + 0.5, high + 0.012, w).plain();
                }
                if (lid == Lid.RIPPLES && side > 0) for (int n = 0; n < 2; n++) {
                    float out = t * 0.22f - n * 0.9f, z = Mth.sqrt(Math.max(0, out * out - x * x * 0.3f));
                    if (out > 0 && z < edge) for (int o = -1; o <= 1; o += 2) r.box(SKIN, x - 0.5, 0, o * z - 0.18, x + 0.5, 0.16 * Mth.clamp((40 - t) / 20, 0, 1), o * z + 0.18);
                }
                if (!awake && lid != Lid.SHIVERS && lid != Lid.HAIR) continue;
                for (int n = 0; n < 2; n++) {
                    float off = x - 0.25f + n * 0.5f, own = Mth.sin(off * 12.9f + side) * 7;
                    // Lying out over the skin, or stood on end.
                    float lies = Mth.lerp(up, 78, lid == Lid.SHUTS || lid == Lid.FLUTTERS ? -22 : 4);
                    r.push().move(off, moves ? high * over : high, side * (moves ? at + 0.06f : 0.06f)).nod(side * (lies + own * 0.6f) + rattle * Mth.sin(off * 5)).lean(own).tint(0xFF9A9A9A);
                    r.stand(LASH, 0.13, 0.7, 0.13).move(0, 0.66, 0).nod(side * -16).stand(LASH, 0.09, 0.6, 0.09).move(0, 0.56, 0).nod(side * -18).stand(LASH, 0.05, 0.5, 0.05).plain().pop();
                }
            }
        }
    }

    /** A flat round thing, or near enough. */
    private static void disc(Rig r, String of, double out, double y) {
        r.push();
        for (int k = 0; k < 4; k++) r.box(of, -out, y - 0.01 + k * 0.0005, -out * 0.414, out, y + k * 0.0005, out * 0.414).turn(45);
        r.pop();
    }

    /** What its lips do before anything comes out of them: 1 is parted, 2 is pursed and 4 is peeled back. The lips themselves are blocks. */
    private static void lips(Rig r, FightRenderers.PropState s) {
        if ((s.state & AWAKE) == 0) return;
        float t = Mth.clamp(s.since / 20, 0, 1), works = 0.5f + 0.5f * Mth.sin(s.age * 0.09f);
        boolean parted = (s.state & 1) != 0, pursed = (s.state & 2) != 0, peeled = (s.state & 4) != 0;
        for (int x = -12; x <= 12; x++) {
            float out = 1 - Mth.square(x / 13f);
            // Shut, they meet in a soft ridge that never quite lies still. Pursed, it stands up between them.
            if (!parted) r.push().move(x, 0, 0).stand(SKIN, 1, (0.18 + 0.1 * works * Mth.sin(x * 0.7f + s.age * 0.05f)) * out + (pursed ? 2.1 * t * Math.exp(-x * x / 14.0) : 0) + 0.02, pursed ? 3 - 1.4 * t : 2.6).pop();
            if (!parted && !peeled || Math.abs(x) > 10) continue;
            for (int side = -1; side <= 1; side += 2) r.push().move(x + 0.1 * Mth.sin(x * 9), (parted ? 0.15 : 0.25) + 1.2 * (peeled ? t : 0.4), side * 1.45).nod(side * 20).tint(0xFF8C8C8C).hang(BALL, 0.7, 0.95 + 0.25 * Mth.sin(x * 5.3f), 0.35).plain().pop();
        }
    }

    /** Nine blocks of its skin come up in points, shake, and jump. */
    private static void goose(Rig r, FightRenderers.PropState s) {
        float t = s.age, hum = FaceOfTheDeep.HUM, up = Mth.clamp(t / 15, 0, 1), jumps = t > hum ? 1.1f * Mth.sin(Mth.clamp((t - hum) / 8, 0, 1) * Mth.PI) : 0;
        if (jumps > 0) r.stand(SKIN, 3, jumps, 3);
        r.move(0, jumps, 0);
        for (int k = 0; k < 81; k++) {
            float x = (k % 9 - 4) / 3f, z = (k / 9 - 4) / 3f, own = 0.7f + 0.3f * Mth.sin(k * 7.7f);
            r.push().move(x + 0.03 * Mth.sin(t * 2.3f + k) * up, 0, z + 0.03 * Mth.cos(t * 2.7f + k) * up).tint(0xFFB0B0B4);
            r.stand(SKIN, 0.24, 0.13 * up * own, 0.24).stand(LASH, 0.07, 0.34 * up * own, 0.07).plain().pop();
        }
    }

    static void prop(Rig r, FightRenderers.PropState s) {
        s.lightCoords = DragonBody.lit(s.lightCoords, 5);
        switch (s.kind) {
            case "eye" -> eye(r, s);
            case "pupil" -> {
                boolean lit = s.state == 3;
                float breathes = 1 + 0.05f * Mth.sin(s.age * 0.07f);
                disc(r, IRIS, 2.7, 0.02);
                if (lit) r.bright(true);
                disc(r, lit ? LIGHT : BLACK, 1.5 * breathes, 0.035);
                r.plain();
            }
            case "lips" -> lips(r, s);
            case "goose" -> goose(r, s);
            default -> {}
        }
    }
}
