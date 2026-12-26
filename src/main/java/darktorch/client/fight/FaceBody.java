package darktorch.client.fight;

import darktorch.fight.FaceOfTheDeep;
import darktorch.fight.FaceOfTheDeep.Lid;
import net.minecraft.util.Mth;

/** What moves on the Face of the Deep: its lids and their lashes, its pupils, its lips, and the gooseflesh on its cheeks. The rest of it is blocks. */
final class FaceBody {
    private FaceBody() {}

    private static final String SKIN = "darktorch:abyss/deep_fold", LASH = "darktorch:abyss/deep_lash", RIM = "darktorch:abyss/deep_rim", IRIS = "darktorch:abyss/deep_iris", BLACK = "darktorch:abyss/deep_pupil", LIGHT = "darktorch:abyss/deep_pupil_lit", BALL = "darktorch:abyss/deep_eye";
    private static final int AWAKE = 0x200;

    /** How far the lids are over it, from 0 to 1. */
    private static float cover(Lid lid, float t) {
        return switch (lid) {
            case SHUT, RIPPLES, SHIVERS, HAIR, SEAM -> 1;
            case OPENS -> 1 - Mth.clamp(t / FaceOfTheDeep.OPENING, 0, 1);
            case OPEN, FROZEN -> 0;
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
            case SHUTS, FROZEN -> 1;
            case SHIVERS -> 0.3f * Mth.clamp((40 - t) / 10, 0, 1);
            default -> 0;
        };
    }

    /** One of its eyes, so far across and so far down from the middle of it. */
    private static void eye(Rig r, FightRenderers.PropState s, int across, int down) {
        Lid lid = Lid.values()[Math.min(s.state & 0xFF, Lid.values().length - 1)];
        boolean awake = (s.state & AWAKE) != 0, great = across > 3, moves = lid.ordinal() >= Lid.OPENS.ordinal();
        if (lid == Lid.SHUT && !awake) return;
        float t = s.since, over = cover(lid, t), up = stands(lid, t), rattle = up > 0.2f && lid != Lid.FROZEN ? 18 * up * Mth.sin(s.age * 2.6f) : 0;
        for (int x = -across; x <= across; x++) {
            int k = -1;
            for (int z = 0; z <= down; z++) if (Mth.square(x / (across + 0.6f)) + Mth.square(z / (down + 0.6f)) <= 1) k = z;
            if (k < 0) continue;
            // Shut and awake, its lids bulge over the ball behind them.
            float edge = k + 0.5f, at = edge * (1 - over), high = great && awake && k > 1 && Math.abs(x) < 6 ? 1 : 0;
            for (int side = -1; side <= 1; side += 2) {
                if (moves && over > 0.01f) for (int z = 0; z <= k; z++) {
                    double a = Math.max(z == 0 ? 0 : z - 0.5, at), b = z + 0.5;
                    if (a >= b) continue;
                    double top = 0.02 + (z < k ? high : 0) * over;
                    r.box(SKIN, x - 0.5, top - 0.45, side > 0 ? a : -b, x + 0.5, top, side > 0 ? b : -a);
                }
                if (moves && over > 0.01f && over < 0.99f) r.box(RIM, x - 0.5, -0.42 + high * over, side * at - 0.05, x + 0.5, 0.05 + high * over, side * at + 0.05);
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
                    r.push().move(off, moves ? high * over : high, side * (moves ? at + 0.06f : 0.06f)).nod(side * (lies + own * 0.6f) + rattle * Mth.sin(off * 5)).lean(own);
                    r.stand(LASH, 0.13, 0.7, 0.13).move(0, 0.66, 0).nod(side * -16).stand(LASH, 0.09, 0.6, 0.09).move(0, 0.56, 0).nod(side * -18).stand(LASH, 0.05, 0.5, 0.05).pop();
                }
            }
        }
    }

    /** A round picture lying flat, so far across. */
    private static void flat(Rig r, String of, double wide, double y) {
        r.push().size((float) wide, 1, (float) wide).box(of, -0.5, y - 0.01, -0.5, 0.5, y, 0.5).pop();
    }

    /** Whether it's this screen's lamp that has been called: only its bearer has what's about to happen in their mirror, and whoever's only looking on. */
    private static boolean mine(FightRenderers.PropState s) {
        var me = net.minecraft.client.Minecraft.getInstance().player;
        FaceOfTheDeep face = me == null ? null : FaceOfTheDeep.under(me, 60);
        return face != null && (me.isSpectator() ? face.calling() : face.calls(me) >= 1);
    }

    private static final int GLASS = 0xFFA8B0B8;

    /** An eye that hasn't opened yet, in the mirror: flat, and the wrong way up. */
    private static void ahead(Rig r, FightRenderers.PropState s) {
        Lid lid = Lid.values()[s.state & 0xFF];
        float over = cover(lid, s.since);
        r.turn(180).bright(true);
        for (int x = -10; x < 10; x++) {
            float at = (x + 0.5f) / 4, edge = 2.5f * Mth.sqrt(1 - Mth.square(at / 2.5f)) * (1 - over) + 0.03f;
            r.tint(0xFF70767C).box(BALL, at - 0.125, 0.02, -edge, at + 0.125, 0.024, edge).tint(GLASS);
            for (int side = -1; side <= 1; side += 2) r.box(BALL, at - 0.125, 0.026, side * edge - 0.05, at + 0.125, 0.03, side * edge + 0.05);
            if (x % 4 == 0) for (int side = -1; side <= 1; side += 2) r.box(BALL, at - 0.03, 0.026, side > 0 ? edge : -edge - 0.7, at + 0.03, 0.03, side > 0 ? edge + 0.7 : -edge);
        }
        r.plain();
        if (over < 0.4f) flat(r.tint(0xFF000000), BLACK, 1.6, 0.034);
        r.plain().bright(false);
    }

    /** And skin that hasn't risen, and a mouth that hasn't opened. */
    private static void ahead(Rig r, float t) {
        r.bright(true).tint(GLASS);
        for (int k = 0; k < 9; k++) {
            float x = k % 3 - 1, z = k / 3 - 1, w = 0.16f + 0.08f * Mth.sin(t * 0.9f + k * 2);
            r.box(BALL, x - w, 0.02, z - 0.05, x + w, 0.026, z + 0.05).box(BALL, x - 0.05, 0.02, z - w, x + 0.05, 0.026, z + w);
        }
        for (int side = -1; side <= 1; side += 2) r.box(BALL, -1.5, 0.02, side * 1.47 - 0.03, 1.5, 0.026, side * 1.47 + 0.03).box(BALL, side * 1.47 - 0.03, 0.02, -1.5, side * 1.47 + 0.03, 0.026, 1.5);
        r.plain().bright(false);
    }

    private static void mouth(Rig r, FightRenderers.PropState s) {
        boolean wide = s.state == 2;
        float opens = Mth.clamp(s.age / 12, 0, 1), a = wide ? 1.5f : 0.5f, b = (wide ? 0.62f : 0.5f) * opens + 0.03f;
        r.bright(true).tint(GLASS);
        for (int k = 0; k < 28; k++) {
            float t = Mth.TWO_PI * k / 28, x = a * Mth.cos(t), z = b * Mth.sin(t);
            r.box(BALL, x - 0.07, 0.02, z - 0.04, x + 0.07, 0.026, z + 0.04);
            // Teeth for a gale, and creases round it for a word.
            if (wide && k % 2 == 1 && Math.abs(x) < 1.3f) r.box(BALL, x - 0.07, 0.02, Math.min(z, z * 0.45f), x + 0.07, 0.026, Math.max(z, z * 0.45f));
            if (!wide && k % 4 == 0) for (int n = 2; n < 5; n++) r.box(BALL, x * (1 + n * 0.16f) - 0.03, 0.02, z * (1 + n * 0.16f) - 0.03, x * (1 + n * 0.16f) + 0.03, 0.026, z * (1 + n * 0.16f) + 0.03);
        }
        r.plain().bright(false);
    }

    private static final String WATER = "minecraft:water_flow", PALE = "darktorch:fight/light";

    /** Water standing up out of it: narrow at the top, where somebody's carried, so that they can see past it. */
    private static void water(Rig r, FightRenderers.PropState s, float high, float top, float foot) {
        if (high < 0.05f) return;
        r.bright(true);
        int up = Math.max(2, Mth.ceil(high / 1.2f)), round = 9;
        float each = high / up;
        for (int y = 0; y < up; y++) {
            float t = (y + 0.5f) / up, w = top + (foot - top) * (1 - t) * (1 - t) * (1 - t), run = s.age * 0.55f - y;
            for (int k = 0; k < round; k++) {
                // Threads of it going up round one another, thick and thin, with gaps between them.
                float a = k * Mth.TWO_PI / round + y * 0.16f + s.age * 0.05f, beat = Mth.sin(run * 0.9f + k * 2.4f + s.seed), out = w * (0.72f + 0.2f * Mth.sin(k * 5.1f + y * 0.7f + s.age * 0.13f));
                int g = (int) (120 + 110 * beat * beat - 20 * t);
                double thick = (0.12 + 0.13 * (beat + 1)) * (0.5 + 0.35 * w);
                r.push().move(out * Mth.cos(a), y * each, out * Mth.sin(a)).turn(-a * Mth.RAD_TO_DEG).lean(-9 * (1 - t)).tint(0xFF000000 | g << 16 | g + 3 << 8 | g + 8).stand(WATER, thick * 0.4, each * 1.12, thick * 0.7).tint(-1).pop();
            }
        }
        for (int k = 0; k < 12; k++) {
            float t = (s.age * 0.06f + k * 0.29f) % 1, a = k * 2.399f;
            r.push().move(Mth.cos(a) * (top + t * 1.1), high + 0.7 * Math.sin(t * Math.PI) - t * 0.8, Mth.sin(a) * (top + t * 1.1)).tint(0xFF9CA2A8).round(PALE, 0.06, 0.06, 0.06).tint(-1).pop();
        }
        // It breaks at the foot of it.
        for (int k = 0; k < 16; k++) {
            float t = (s.age * 0.05f + k * 0.37f) % 1, a = k * 2.399f;
            r.push().move(Mth.cos(a) * foot * (0.8 + t), 0.9 * Math.sin(t * Math.PI), Mth.sin(a) * foot * (0.8 + t)).tint(0xFF8C9298).round(BALL, 0.14, 0.14, 0.14).tint(-1).pop();
        }
        r.bright(false);
    }

    private static float some(int k, float by) {
        float of = Mth.sin(k * by) * 437.58f;
        return of - Mth.floor(of);
    }

    /** Pale streaks of it low over the skin: in towards the mouth for as long as it's a warning, and out again in one go. */
    private static void breath(Rig r, FightRenderers.PropState s) {
        int what = s.state & 7, far = s.state >> 8, many = what < 3 ? 34 : 110;
        boolean in = (what & 1) != 0;
        r.bright(true);
        for (int k = 0; k < many; k++) {
            float own = some(k, 12.99f), p = in ? (s.age * 0.028f + own) % 1 : s.since / 9 - own * 0.35f, at = in ? far * (1 - p) : far * p;
            if (at < 1 || at > far) continue;
            float g = in ? 0.7f + 0.3f * p : 1 - 0.3f * p, x = (some(k, 78.23f) - 0.5f) * (what == 1 ? 4.4f : 3.6f), y = 0.12f + 1.5f * some(k, 39.4f) * (in ? 0.6f : 1);
            int c = (int) (255 * g), thick = in ? 1 : 2;
            r.push();
            if (what > 2) r.turn(some(k, 78.23f) * 360);
            r.move(what > 2 ? 0 : x, y, at).tint(0xFF000000 | c << 16 | c << 8 | c).stand(PALE, 0.07 * thick, 0.07 * thick, in ? 0.8 + p : 2.4).tint(-1).pop();
        }
        // The front of a puff is a ring of it, rolling.
        float t = s.since / 9;
        if (what == 2 && t < 1) for (int k = 0; k < 18; k++) {
            float a = k * Mth.TWO_PI / 18 + s.age * 0.3f;
            r.push().move(1.9 * Mth.cos(a), 1.3 + 1.2 * Mth.sin(a), t * far).tint(0xFFC8CCD0).round(PALE, 0.3, 0.3, 0.6).tint(-1).pop();
        }
        r.bright(false);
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
            case "eye" -> eye(r, s, 6, 3);
            case "lesser" -> {
                eye(r, s, 2, 2);
                if ((s.state & 0xFF) == Lid.SEAM.ordinal()) return;
                r.move(0, -1, 0);
                if ((s.state & 0xFF) >= Lid.LASHES.ordinal()) {
                    float to = 1 - 0.7f * ((s.state & 0xFF) == Lid.LASHES.ordinal() ? Mth.clamp(s.since / 6, 0, 1) : 1);
                    r.size(to, 1, to);
                }
                flat(r, IRIS, 3, 0.03);
                flat(r, BLACK, 1.5, 0.045);
            }
            case "ahead_eye" -> {
                if (mine(s)) ahead(r, s);
            }
            case "ahead_goose" -> {
                if (mine(s)) ahead(r, s.age);
            }
            case "ahead_mouth" -> {
                if (mine(s)) mouth(r, s);
            }
            case "column" -> water(r, s, (float) FaceOfTheDeep.column(s.age) - 1.8f, 0.5f, 3.2f);
            case "jet" -> water(r, s, (3 + s.seed % 3) * Mth.clamp(s.age / 15, 0, 1), 0.5f, 1.3f);
            case "pupil" -> {
                boolean lit = s.state == 3;
                if (s.state == 2) r.size(0.8f, 1, 0.8f);
                if (s.state == 4) {
                    float to = 1 - 0.76f * Mth.clamp(s.since / 9, 0, 1) + 0.03f * Mth.sin(s.age * 2.7f);
                    r.size(to, 1, to);
                }
                float breathes = 1 + 0.05f * Mth.sin(s.age * 0.07f);
                // All of the iris is one picture, six blocks across, with room round it.
                // At a blow all of it's bright for a moment, and what's in the middle starts smaller. It's the only sign there is of having hurt it.
                float blench = blench();
                r.push().size(6, 1, 6).bright(blench > 0.2f).box(IRIS, -0.5, 0.01, -0.5, 0.5, 0.02, 0.5).plain().pop();
                if (blench > 0.6f) for (int k = 0; k < 4; k++) r.push().turn(k * 22.5f).bright(true).box(LIGHT, -2, 0.02, -2, 2, 0.028 + k * 0.0015, 2).plain().pop();
                r.size(1 - 0.45f * blench, 1, 1 - 0.45f * blench);
                if (lit) r.bright(true);
                r.size(3 * breathes, 1, 3 * breathes).box(lit ? LIGHT : BLACK, -0.5, 0.02, -0.5, 0.5, 0.035, 0.5);
                r.plain();
            }
            case "lips" -> lips(r, s);
            case "goose" -> goose(r, s);
            case "breath" -> breath(r, s);
            default -> {}
        }
    }

    private static float blench() {
        var mc = net.minecraft.client.Minecraft.getInstance();
        FaceOfTheDeep whole = FaceOfTheDeep.under(mc.gameRenderer.mainCamera().entity(), 90);
        return whole == null ? 0 : whole.blench(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
    }
}
