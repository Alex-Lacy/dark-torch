package darktorch.client.fight;

import darktorch.fight.Separator;
import darktorch.fight.Separator.Act;
import net.minecraft.util.Mth;

/** Whoever is met on the bridge: the fair one, the one who won't turn round, and the foul one with its brands. None of them has a face. */
final class SeparatorBody {
    private SeparatorBody() {}

    static void read(Separator e, FightState s) {
        s.more[0] = e.brands();
        s.more[1] = (float) Math.ceil(e.brands() * e.left() - 0.02);
    }

    private static final int FOUL = 2;

    static void draw(Rig r, FightState s) {
        if (s.is(Act.EMPTY) || s.is(Act.OPEN)) return;
        float gone = s.is(Act.FADES) ? s.t(0, Separator.FADE) : 0;
        if (gone >= 1) return;
        boolean foul = s.form == FOUL || s.is(Act.SINKS), fair = s.form == Separator.WIDE;
        int alpha = (int) (255 * (1 - gone)) << 24;
        String robe = foul ? "gray_wool" : fair ? "white_wool" : "gray_wool", skin = foul ? "basalt_side" : fair ? "smooth_quartz" : "tuff";
        int cloth = alpha | (foul ? 0xB8A09A : fair ? 0xFFF8EC : 0x8C8C92), flesh = alpha | (foul ? 0xD0BCB4 : fair ? 0xFFEEDC : 0x9A9AA0);
        float walk = s.is(Act.WALKS) ? Mth.sin(s.walkAnimationPos * 0.7f) * Math.min(1, s.walkAnimationSpeed * 2) : 0, breath = Mth.sin(s.ageInTicks * 0.06f);

        float lean = 3 + breath, down = 0, left = 6, right = 6, spread = 5, elbowL = 12, elbowR = 12, head = 0;
        if (foul) {
            lean = 9 + breath * 2;
            left = right = 4;
            head = 12;
        }
        if (s.is(Act.ARM)) {
            float back = s.t(0, 12), out = s.t(Separator.ARM - 4, Separator.ARM), home = s.t(30, Separator.ARM_ENDS);
            right = Mth.lerp(out, Mth.lerp(back, 4, -52), 88) * (1 - home) + 4 * home;
            elbowR = Mth.lerp(out, Mth.lerp(back, 12, 96), 0) * (1 - home) + 12 * home;
            lean = Mth.lerp(out, Mth.lerp(back, 9, -6), 26) * (1 - home) + 9 * home;
        } else if (s.is(Act.BOW)) {
            float up = s.t(0, 10) * (1 - s.t(38, Separator.BOW_ENDS)), pull = s.t(8, 20) * (1 - s.t(Separator.BOW - 1, Separator.BOW));
            left = 4 + 84 * up;
            right = 4 + 80 * up;
            elbowL = 12 * (1 - up);
            elbowR = 12 + 110 * pull * up;
            lean = 9 - 9 * up;
        } else if (s.is(Act.HUNCHES)) {
            float in = s.t(0, 14) * (1 - s.t(Separator.HUNCH - 2, Separator.HUNCH + 3)), shakes = in * Mth.sin(s.age * 2.4f) * 2.5f;
            lean = 9 + 38 * in + shakes;
            head = 12 + 24 * in;
            left = right = 4 + 40 * in;
            elbowL = elbowR = 12 + 90 * in;
            down = 0.35f * in;
        } else if (s.is(Act.KNEELS)) {
            float in = s.t(0, 14) * (1 - s.t(70, Separator.KNEEL_ENDS)), twist = s.t(Separator.KNEEL - 5, Separator.KNEEL);
            down = 0.75f * in;
            lean = 9 + 36 * in - 10 * twist * in;
            left = right = 4 + 44 * in;
            elbowL = elbowR = 12 * (1 - in);
            head = 12 - 40 * twist * in;
        } else if (s.is(Act.SINKS)) {
            down = 1.1f * s.t(0, 34);
            lean = 9 + 40 * s.t(0, 40);
            head = 30 * s.t(0, 20);
        } else if (fair) {
            left = 62;
            elbowL = 24;
        }

        // The robe, down to where its feet would be.
        r.push().move(0, -down * 0.9, 0).tint(cloth);
        r.push().move(0, 0, walk * 0.06).stand(robe, 0.62, 0.5, 0.5).move(0, 0.42, 0).stand(robe, 0.54, 0.55, 0.42).pop();
        r.move(0, 0.95, 0).nod(lean);
        r.stand(robe, 0.5, 0.42, 0.34).move(0, 0.4, 0).stand(robe, 0.66, 0.42, 0.36);
        if (foul) brands(r, s);
        r.tint(cloth);
        // The hood, and nothing in it.
        r.push().move(0, 0.42, 0.02).nod(head).tint(flesh).stand(skin, 0.16, 0.1, 0.16).move(0, 0.08, 0).tint(cloth).box(robe, -0.24, 0, -0.26, 0.24, 0.5, 0.12).box(robe, -0.24, 0.38, 0.12, 0.24, 0.5, 0.24).box(robe, -0.24, 0, 0.12, -0.17, 0.38, 0.24).box(robe, 0.17, 0, 0.12, 0.24, 0.38, 0.24);
        r.tint(foul ? alpha | 0x201010 : fair ? alpha | 0xFFFFFF : alpha | 0x303036).box(foul ? "black_concrete" : fair ? "smooth_quartz" : "black_concrete", -0.17, 0, 0.12, 0.17, 0.38, 0.13).pop();
        for (int side : new int[] {1, -1}) {
            r.push().move(side * 0.4, 0.34, 0).lean(side * spread).nod(-(side > 0 ? left : right));
            r.tint(cloth).hang(robe, 0.2, 0.44, 0.22).move(0, -0.42, 0).nod(-(side > 0 ? elbowL : elbowR)).hang(robe, 0.22, 0.32, 0.24).tint(flesh).move(0, -0.3, 0).hang(skin, 0.13, 0.2, 0.14);
            if (fair && side > 0) {
                r.move(0, -0.2, 0).nod(86 - lean).tint(alpha | 0xFFFFFF).hang("iron_chain", 0.12, 0.2, 0.12).move(0, -0.18, 0).bright(true).tint(alpha | 0xFFF0C8).hang("ochre_froglight_side", 0.26, 0.3, 0.26).bright(false);
            }
            if (s.is(Act.BOW) && side > 0) bow(r, s);
            r.pop();
        }
        r.pop().plain();
    }

    /** Each is a short bar of red, and goes black when it's spent. */
    private static void brands(Rig r, FightState s) {
        int all = (int) s.more[0], lit = (int) s.more[1];
        java.util.Random at = new java.util.Random(41);
        for (int k = 0; k < all; k++) {
            double x = at.nextDouble() * 0.5 - 0.25, y = at.nextDouble() * 1.1 - 0.72;
            float turn = at.nextInt(160) - 80;
            int face = k % 4;
            boolean is = k < lit;
            float beats = 0.75f + 0.25f * Mth.sin(s.ageInTicks * 0.15f + k);
            r.push().turn(face * 90).move(x * (face % 2 == 0 ? 1 : 0.6), y, face % 2 == 0 ? (y < 0 ? 0.2 : 0.185) : (y < 0 ? 0.27 : 0.335)).lean(turn).bright(is).tint(is ? 0xFF000000 | 255 << 16 | (int) (90 * beats) << 8 | 40 : 0xFF181414).round(is ? "shroomlight" : "black_concrete", 0.06, 0.24, 0.05);
            if (k % 3 == 0) r.round(is ? "shroomlight" : "black_concrete", 0.16, 0.06, 0.05);
            r.pop();
        }
        r.plain();
    }

    private static void bow(Rig r, FightState s) {
        float held = s.t(2, 8) * (1 - s.t(Separator.BOW + 14, Separator.BOW + 20)), pull = s.t(8, 20) * (1 - s.t(Separator.BOW - 1, Separator.BOW));
        if (held < 0.05) return;
        r.push().move(0, -0.2, 0).nod(90).size(held, held, held).bright(true).tint(0xFFFF6A30);
        for (int end : new int[] {1, -1}) r.push().nod(end * 24).move(0, end * 0.34, 0.03).round("magma", 0.06, 0.66, 0.06).pop();
        r.tint(0xFFFFC080).push().move(0, 0, -0.14 - pull * 0.42).round("shroomlight", 0.04, 0.04, 0.9).pop().pop().plain();
    }

    static void prop(Rig r, FightRenderers.PropState s) {
        if (!s.kind.equals("post")) return;
        // It stands in front of the stone, and is seen from the way they come.
        r.stand("polished_blackstone", 0.7, 2.6, 0.36).move(0, 2.6, 0).stand("chiseled_polished_blackstone", 0.86, 0.3, 0.46).move(0, -2.6, 0);
        for (int k = 0; k < 30; k++) {
            boolean is = k < s.state;
            r.push().move(-0.24 + k % 5 * 0.12, 0.5 + k / 5 * 0.34, 0.185).lean(k % 5 == 4 ? 55 : 0).bright(is).tint(is ? 0xFFFF5A28 : 0xFF141012).round(is ? "magma" : "black_concrete", 0.045, 0.24, 0.02).pop();
        }
        r.plain();
    }
}
