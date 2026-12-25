package darktorch.client.fight;

import darktorch.fight.Prop;
import darktorch.fight.Smith;
import darktorch.fight.Smith.Act;
import darktorch.fight.Smith.Blade;
import net.minecraft.util.Mth;

/** The Smith, put together from blocks until he has a body of his own: a leather apron, one arm twice the other, and eyes like coals. */
final class SmithBody {
    private SmithBody() {}

    // bend, twist, hammer arm out/round, blade arm out/round, head turn, head nod, crouch
    private static final float[] STANDS = Pose.of(0, 0, -12, 8, -22, -8, 0, 0, 0);

    static void read(Smith e, FightState s) {
        s.more[0] = e.blade().ordinal();
        s.more[1] = e.cracks();
        s.more[2] = e.white() ? 1 : 0;
        int bands = 0, lit = 0;
        for (Blade b : Blade.values()) {
            if (e.band(b)) bands |= 1 << b.ordinal();
            if (e.lit(b)) lit = b.ordinal();
        }
        s.more[3] = bands;
        s.more[4] = lit;
    }

    static void draw(Rig r, FightState s) {
        Act a = (Act) s.act;
        float breath = Mth.sin(s.ageInTicks * 0.06f) * 1.5f, walks = Mth.sin(s.walkAnimationPos * 0.55f) * Math.min(1, s.walkAnimationSpeed * 3) * 30;
        // Bent double, then half straight, and then he stands up.
        float bent = new float[] {48, 26, 4}[Math.min(2, s.form)];
        float[] rest = Pose.mix(STANDS, STANDS, 0);
        rest[0] = bent + breath;
        rest[7] = -bent * 0.7f;
        rest[2] += walks * 0.6f;
        rest[4] -= walks * 0.5f;
        boolean master = s.more[0] == Blade.MASTER.ordinal();
        float[] p = switch (a) {
            case WORKS -> hammers(rest, s.age % 40 / 40 * Smith.BEAT, 0);
            case HAMMERS -> hammers(rest, (s.age + 0.01f) % Smith.BEAT, 0);
            case HEATS -> Pose.mix(rest, Pose.of(bent + 6, 0, -20, 0, -80, 0, 0, 10, 0), s.t(0, 10));
            case QUENCHES -> Pose.mix(rest, Pose.of(bent + 22, 0, -20, 0, -70, 0, 0, 0, 14), s.t(4, 20));
            case READS -> Pose.mix(rest, Pose.of(bent, -10, -8, 0, -70, 60, 20, 30, 0), s.t(0, 6));
            case TAKES -> Pose.mix(rest, Pose.of(bent * 0.6f, 0, -10, 8, -100, 0, 0, -30, 0), s.t(0, 25, 38, 48));
            // He looks over his shoulder at them, and then round it comes.
            case BACKHAND -> Pose.swing(s, rest, Pose.of(bent, -35, -20, -30, -20, 0, -80, 0, 0), Pose.of(bent * 0.7f, 150, -80, 60, -10, 0, 20, 0, 0), 7, Smith.BACK, Smith.BACK + 18);
            // Down on his haunches with it behind his back.
            case UPSETS, RINGS -> Pose.swing(s, rest, Pose.of(bent + 14, 14, 65, 10, -30, -25, 0, -20, 26), Pose.of(bent + 24, 0, -70, 0, 10, -25, 0, 0, 16), 12, Smith.UPSET, Smith.UPSET + 26);
            case STRAIGHT -> {
                int falls = master ? Smith.LONG : Smith.PROOF;
                yield Pose.swing(s, rest, Pose.of(bent * 0.2f, -8, -20, 10, -178, 0, 6, -10, 0), Pose.of(bent + 24, 0, 0, 10, -66, 0, 0, 0, 10), 12, falls, falls + 24);
            }
            case TAPS -> Pose.swing(s, rest, Pose.of(bent, 30, 25, 20, -20, 0, -20, 0, 6), Pose.of(bent, -35, -85, -10, -10, 0, 0, 0, 0), 6, Smith.TAP, Smith.TAP + 12);
            case CUTS -> Pose.swing(s, rest, Pose.of(bent, 65, -10, 0, -45, 62, -50, 0, 8), Pose.of(bent * 0.8f, -75, -10, 20, -85, -40, 30, 0, 0), 9, Smith.CUT, Smith.CUT + 22);
            case THRUSTS -> Pose.swing(s, rest, Pose.of(bent * 0.6f, 48, -20, 0, 30, 0, -40, 0, 12), Pose.of(bent * 0.8f, -30, 20, 0, -88, 0, 20, 0, 0), 10, Smith.THRUST, Smith.THRUST + 20);
            case BUTTS -> Pose.swing(s, rest, Pose.of(bent, -60, -10, 0, -40, -70, 40, 0, 6), Pose.of(bent, 250, -10, 0, -80, 30, 0, 0, 0), 8, Smith.BUTT, Smith.BUTT + 14);
            case SHOVES -> Pose.swing(s, rest, Pose.of(bent + 8, 50, 0, 0, -60, 40, -40, 10, 18), Pose.of(bent + 14, 40, 10, 0, -80, 45, -30, 0, 6), 9, Smith.SHOVE + 2, Smith.SHOVE + 26);
            case SLAMS -> Pose.swing(s, rest, Pose.of(bent * 0.1f, 0, -150, -20, -170, 10, 0, -10, 0), Pose.of(bent + 26, 0, -60, -20, -60, 10, 0, 0, 14), 11, Smith.SLAM, Smith.SLAM + 22);
            case THROWS -> Pose.swing(s, rest, Pose.of(bent * 0.4f, 40, -30, 0, 130 - 270, 25, -40, -8, 0), Pose.of(bent, -40, 0, 0, -50, 0, 20, 0, 0), 12, Smith.THROW, Smith.THROW + 16);
            // Turning the edge to the light.
            case CHECKS -> Pose.mix(rest, Pose.of(bent, 0, -5, 0, -75, 45, 25, 25, 0), s.t(2, 8));
            case GAP -> Pose.mix(rest, Pose.of(bent, 0, 0, 10, -85, 30, 15, 30, 0), s.t(0, 6));
            case DRAUGHT -> {
                float tread = Mth.sin(s.age * 0.52f);
                yield Pose.of(bent * 0.5f + tread * 5, 0, -40 + tread * 14, 10, -30, -10, 0, 0, 8 + tread * 8);
            }
            case ENDS -> {
                float[] looks = Pose.of(6, 0, -10, 6, -88, 28, 18, 14, 0), up = Pose.of(-8, 0, -10, 6, -176, 0, 0, -10, 0), down = Pose.of(44, 0, -30, 10, -40, 0, 0, 10, 8);
                float[] q = Pose.mix(rest, looks, s.t(30, 45));
                q = Pose.mix(q, up, s.t(74, 88));
                yield Pose.mix(q, down, s.t(95, 100));
            }
            default -> rest;
        };
        if (s.dying >= 0) p = Pose.of(52, 0, -30, 10, -40, 0, 0, 30, 10);
        body(r, s, p, walks);
    }

    private static float[] hammers(float[] rest, float t, float side) {
        float up = t < 11 ? Mth.sin(t / 11 * Mth.HALF_PI) : 1 - (t - 11) / 4;
        return Pose.of(rest[0] - up * 14, up * 12, -60 - up * 95, 6, -58, -20, 0, rest[7] + 12, 0);
    }

    private static void body(Rig r, FightState s, float[] p, float walks) {
        // He cools to grey, and doesn't fall.
        float cold = Math.max(0, s.dying);
        int skin = shade(0xFFB8A496, 0xFF8A8A8C, cold), hide = shade(0xFF9A6A48, 0xFF77777A, cold), dark = shade(0xFFFFFFFF, 0xFF9C9C9E, cold);
        String flesh = "packed_mud";
        r.move(0, -p[8] / 30, 0);
        for (int k = -1; k <= 1; k += 2) {
            r.push().move(k * 0.42, 2.25, 0).nod(walks * k - p[8] * 1.2f).tint(dark).hang("polished_blackstone", 0.62, 1.2, 0.66).move(0, -1.15, 0).nod(p[8] * 1.6f + Math.max(0, walks * k * 0.6f)).hang("polished_blackstone", 0.56, 1.1 + p[8] * 0.01, 0.6);
            r.move(0, -1.0, 0.16).hang("blackstone", 0.68, 0.24, 1).pop();
        }
        r.move(0, 2.2, 0).turn(p[1] * 0.35f).nod(p[0] * 0.35f);
        r.tint(hide).box("mud", -0.8, -1.35, 0.32, 0.8, 0.2, 0.44).tint(dark).stand("polished_blackstone", 1.5, 0.5, 0.95);
        r.move(0, 0.4, 0).turn(p[1] * 0.65f).nod(p[0] * 0.65f);
        r.tint(skin).stand(flesh, 1.75, 1.75, 1.05).tint(hide).box("mud", -0.72, -0.1, 0.5, 0.72, 1.5, 0.64).box("mud", -0.6, 1.4, -0.5, -0.36, 1.82, 0.62).box("mud", 0.36, 1.4, -0.5, 0.6, 1.82, 0.62);
        // Shoulders, and more of one than of the other.
        r.tint(skin).box(flesh, -1.55, 1.1, -0.62, -0.5, 2.05, 0.62).box(flesh, 0.5, 1.2, -0.45, 1.2, 1.85, 0.45);
        r.push().move(-0.05, 1.8, 0.22).turn(p[6]).nod(p[7]);
        r.stand(flesh, 0.74, 0.8, 0.78).tint(shade(0xFF50474A, 0xFF8A8A8C, cold)).box("coarse_dirt", -0.4, -0.35, 0.2, 0.4, 0.22, 0.52).tint(dark).box("polished_blackstone", -0.42, 0.62, -0.42, 0.42, 0.86, 0.42);
        r.tint(cold > 0 ? shade(0xFFFF9A3C, 0xFF3A3A3C, Math.min(1, cold * 3)) : 0xFFFF9A3C).bright(cold < 0.4f).box("shroomlight", -0.27, 0.36, 0.385, -0.09, 0.48, 0.41).box("shroomlight", 0.09, 0.36, 0.385, 0.27, 0.48, 0.41).plain().pop();
        // The hammer's arm, which is on his right.
        r.push().move(-1.15, 1.62, 0).lean(-p[3]).nod(p[2]).tint(skin).hang(flesh, 0.86, 1.25, 0.86).move(0, -1.15, 0).nod(-14).hang(flesh, 0.78, 1.15, 0.78).tint(dark).move(0, -0.8, 0).hang("polished_blackstone", 0.86, 0.3, 0.86);
        r.move(0, -0.3, 0).nod(90).move(0, -0.7, 0).tint(shade(0xFFFFFFFF, 0xFF9C9C9E, cold)).stand("dark_oak_log", 0.2, 2.5, 0.2).move(0, 2.4, 0).round("netherite_block", 0.72, 0.72, 1.3).tint(dark).round("anvil", 0.8, 0.4, 0.9).pop();
        // And the blade's.
        r.push().move(0.95, 1.55, 0).lean(p[5]).nod(p[4]).tint(skin).hang(flesh, 0.5, 1.2, 0.54).move(0, -1.12, 0).nod(-10).hang(flesh, 0.44, 1.15, 0.48).move(0, -1.05, 0);
        // Held out from him his wrist is straight, and hanging down it's cocked.
        blade(r.plain().nod(80 + Math.clamp(-p[4] / 90, 0, 1) * 92), s);
        r.pop();
    }

    private static int shade(int a, int b, float t) {
        return net.minecraft.util.ARGB.srgbLerp(t, a, b);
    }

    /** What he's holding, along the way his fist points. */
    private static void blade(Rig r, FightState s) {
        Blade b = Blade.values()[(int) s.more[0]];
        if (s.dying >= 0 || b == Blade.NONE) return;
        boolean white = s.more[2] > 0;
        String of = white ? "ochre_froglight_side" : b == Blade.HOT ? "magma" : "iron_block";
        r.bright(white || b == Blade.HOT).tint(white ? 0xFFFFF4DC : b == Blade.HOT ? 0xFFFFB070 : b == Blade.MASTER ? 0xFF8E8A94 : 0xFFB9B4B8);
        double run;
        switch (b) {
            case REACH -> {
                run = 5.4;
                r.box(of, -0.1, -2.2, -0.1, 0.1, 5.4, 0.1).box(of, -0.26, 4.2, -0.05, 0.26, 5.6, 0.05);
            }
            case DOOR -> {
                run = 2.6;
                r.box(of, -1.1, -1.2, 0.05, 1.1, 2.6, 0.32);
            }
            case DARTS -> {
                run = 1.6;
                for (int k = -1; k <= 1; k++) r.push().move(k * 0.18, 0, 0).lean(k * 7).box(of, -0.05, -0.8, -0.05, 0.05, 1.6, 0.05).box(of, -0.12, 1.3, -0.04, 0.12, 1.9, 0.04).pop();
            }
            case HOT -> {
                run = 2.8;
                r.box(of, -0.3, 0, -0.2, 0.3, 2.8, 0.2);
            }
            case MASTER -> {
                run = 5.6;
                r.box(of, -0.42, 0.2, -0.1, 0.42, 5.2, 0.1).box(of, -0.25, 5.2, -0.08, 0.25, 5.8, 0.08).box("polished_blackstone", -0.7, 0, -0.16, 0.7, 0.24, 0.16);
                // Each thing it's made of is a band along it, and the one that's coming is alight.
                Blade[] of4 = {Blade.REACH, Blade.DOOR, Blade.DARTS, Blade.HOT};
                for (int k = 0; k < 4; k++) if (((int) s.more[3] >> of4[k].ordinal() & 1) != 0) {
                    boolean lit = (int) s.more[4] == of4[k].ordinal();
                    r.bright(true).tint(lit ? 0xFFFFE0A0 : 0xFF7A3418).box(lit ? "shroomlight" : "magma", -0.45, 0.8 + k * 1.1, -0.13, 0.45, 1.3 + k * 1.1, 0.13);
                }
            }
            default -> {
                run = 3.6;
                r.box(of, -0.24, 0.2, -0.07, 0.24, 3.3, 0.07).box(of, -0.14, 3.3, -0.06, 0.14, 3.7, 0.06).box("polished_blackstone", -0.5, 0, -0.14, 0.5, 0.2, 0.14);
            }
        }
        // Its cracks go right across, and show the heat inside.
        r.bright(true).tint(white ? 0xFF6A2A10 : 0xFFFF7A30);
        double wide = b == Blade.DOOR ? 1.12 : b == Blade.MASTER ? 0.44 : 0.32;
        for (int k = 0; k < (int) s.more[1] && b != Blade.DARTS; k++) r.push().move(0, run * (0.35 + 0.3 * k), b == Blade.DOOR ? 0.18 : 0).lean(k == 0 ? 24 : -31).round("magma", wide * 2, 0.09, b == Blade.DOOR ? 0.32 : b == Blade.HOT ? 0.44 : 0.26).pop();
        r.plain();
    }

    // ---- What's in his forge ----

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "iron_hand" -> {
                r.tint(0xFF8C8890).stand("iron_block", 0.36, 0.5, 0.26);
                for (int k = 0; k < 4; k++) r.push().move(-0.15 + k * 0.1, 0.5, 0).nod(-8).stand("iron_block", 0.07, 0.36 - Math.abs(k - 1.4) * 0.05, 0.07).move(0, 0.34, 0).stand("netherite_block", 0.03, 0.14, 0.03).pop();
                r.push().move(0.2, 0.3, 0).lean(-50).stand("iron_block", 0.08, 0.26, 0.08).pop().plain();
            }
            case "bellows" -> {
                float squash = 0.55f + 0.45f * Mth.sin((s.state * 6 + Math.min(6, s.since)) * 0.52f);
                r.push().move(0, 0.1, 0).tint(0xFF9A6A48).stand("dark_oak_planks", 1.7, 0.14, 1.5).move(0, 0.14, 0).stand("mud", 1.4, 0.2 + 0.7 * squash, 1.2).move(0, 0.2 + 0.7 * squash, 0).stand("dark_oak_planks", 1.7, 0.14, 1.5).move(0, 0.1, 0.9).round("dark_oak_log", 0.2, 0.2, 0.7).pop();
                r.push().move(-1, 0.6, -0.4).tint(0xFFFFFFFF).round("polished_blackstone", 0.8, 0.3, 0.3).pop();
            }
            case "bar" -> {
                Blade b = Blade.values()[s.state & 15];
                float beats = 0.85f + 0.15f * Mth.sin(s.ageInTicks * 0.5f);
                int c = (int) (255 * beats);
                r.bright(true).tint(0xFF000000 | 255 << 16 | c << 8 | (int) (170 * beats)).move(0, 0.12, 0);
                switch (b) {
                    case REACH -> r.round("magma", 2.8, 0.18, 0.18);
                    case DOOR -> r.round("magma", 1.8, 0.2, 1);
                    case DARTS -> {
                        for (int k = -1; k <= 1; k++) r.push().move(0, 0, k * 0.24).round("magma", 1.7, 0.12, 0.12).pop();
                    }
                    case HOT -> r.round("shroomlight", 1.9, 0.34, 0.4);
                    case MASTER -> r.round("shroomlight", 3, 0.2, 0.5).round("magma", 2.4, 0.24, 0.3);
                    default -> r.round("magma", 2, 0.18, 0.34);
                }
                if ((s.state & 16) != 0) r.tint(0xFF301008).bright(false).push().turn(30).round("blackstone", 0.08, 0.5, 1).pop();
                r.plain();
            }
            case "dart" -> r.push().move(0, 0, 0).nod(s.flying ? 95 : 14).tint(0xFFB9B4B8).stand("iron_block", 0.12, 2.3, 0.12).tint(0xFFFFFFFF).move(0, 2.1, 0).stand("netherite_block", 0.26, 0.4, 0.06).pop().plain();
            case "piece" -> {
                boolean magma = s.state == Blade.HOT.ordinal();
                r.tint(0xFFA8A2A6).push().move(0, 0.06, 0).turn(20).round(magma ? "magma" : "iron_block", s.state == Blade.DOOR.ordinal() ? 1.2 : 0.4, 0.1, 1.4).pop().push().move(0.7, 0.06, 0.5).turn(70).round(magma ? "magma" : "iron_block", 0.36, 0.1, 0.9).pop().plain();
            }
            default -> {}
        }
    }
}
