package darktorch.client.fight;

import darktorch.fight.Kine;
import darktorch.fight.Kine.Act;
import net.minecraft.util.Mth;

/** One of the lean kine, put together from blocks until it has a body of its own: a rack of bones four blocks high, with wet hide hung on it. */
final class KineBody {
    private KineBody() {}

    private static final String HIDE = "packed_mud", BONE = "bone_block_side", DARK = "black_concrete";

    static void read(Kine e, FightState s) {
        s.more[0] = e.feeding() ? 1 : 0;
        s.more[1] = (float) e.getDeltaMovement().horizontalDistance();
        s.more[2] = s.ageInTicks;
    }

    static void draw(Rig r, FightState s) {
        float die = Math.max(0, s.dying), side = s.form == 1 ? 1 : -1, t = s.more[2];
        boolean eats = (s.is(Act.FEEDS) || s.is(Act.LICKS)) && s.more[0] > 0, falls = s.is(Act.LEANS) || s.is(Act.PRESSES);
        float when = s.is(Act.PRESSES) ? Kine.PRESS : Kine.LEAN;
        // Feeding, its neck's flat along the ground and its rump's up; attacking, its chin's tucked and its shoulders hunched.
        float neck = 20, head = 30, rump = 0, hunch = 0, tips = 0, sway = 0, jaw = 0, tongue = 0;
        if (eats) {
            neck = 72 + Mth.sin(t * 0.35f) * 3;
            head = 2;
            rump = 14;
        } else if (s.is(Act.TONGUE) || s.is(Act.LICK)) {
            float up = s.is(Act.LICK) ? s.t(0, 12) : 0;
            neck = 10 - up * 70;
            head = 60 - up * 30;
            hunch = 1;
            jaw = s.t(2, 10);
            int at = s.is(Act.LICK) ? Kine.LICK : Kine.TONGUE;
            tongue = s.t(at - 2, at, at + 4, at + 10);
            if (tongue > 0) head = s.is(Act.LICK) ? -10 : 40;
        } else if (s.is(Act.CROPS) || s.is(Act.AGAIN)) {
            int at = s.is(Act.CROPS) ? Kine.CROP : Kine.AGAIN;
            neck = 48;
            head = 20;
            sway = 55 * s.t(0, 8) - 110 * s.t(at - 3, at + 2) + 55 * s.t(at + 5, at + 14);
            hunch = 1;
        } else if (falls) {
            tips = 14 * s.t(0, 8) + 66 * s.t(when - 5, when);
            hunch = 0.6f;
        } else if (s.is(Act.HEAVES)) tips = 80 * (1 - s.t(28, Kine.HEAVE));
        else if (s.is(Act.LOWS)) {
            neck = 20 - 85 * s.t(0, 10);
            head = -10;
        } else if (s.is(Act.STANDS)) {
            neck = 20 - 50 * s.t(0, 12, 32, 44) + 40 * s.t(40, 52);
        } else if (s.is(Act.GRAZES)) {
            neck = 70;
            sway = Mth.sin(t * 0.3f) * 28;
        } else if (s.is(Act.WAITS)) {
            neck = 36;
            hunch = 0.5f;
        }
        float step = s.more[1] > 0.02 ? 1 : 0, down = 1 - 0.75f * die;
        r.push().size(1 + die * 0.3f, down, 1 + die * 0.2f);
        r.push().move(-side * 1.1 * Math.sin(Math.toRadians(tips)), 0, 0).lean(side * -tips);
        r.move(0, 2.45, 0).nod(rump);
        // Legs like sticks.
        for (int k = 0; k < 4; k++) {
            float swing = step * Mth.sin(t * 0.28f + (k == 0 || k == 3 ? 0 : Mth.PI)) * 22 - rump;
            r.push().move((k % 2 * 2 - 1) * 0.55, 0.1, k < 2 ? 1.05 : -1.15).nod(swing).tint(0xFFB0A898).hang(HIDE, 0.34, 1.35, 0.4).move(0, -1.25, 0).nod(Math.abs(swing) * 0.6f).hang(BONE, 0.24, 1.3, 0.26).move(0, -1.12, 0).tint(0xFF303030).hang(DARK, 0.34, 0.2, 0.4).pop();
        }
        // The rack: a spine, seven ribs a side, and hips that stand out like a coat hanger.
        r.tint(0xFFC8BEAC).box(HIDE, -0.42, 0.1, -1.35, 0.42, 1.25, 1.35);
        r.tint(0xFFE8E0D0).box(BONE, -0.13, 1.2, -1.55, 0.13, 1.44 + hunch * 0.1, 1.5);
        for (int k = 0; k < 7; k++) r.box(BONE, -0.55, 0.15 + Math.abs(k - 3) * 0.04, -0.95 + k * 0.31, 0.55, 1.2, -0.83 + k * 0.31);
        r.tint(0xFFB8AE9C).box(HIDE, -0.78, 0.85, -1.5, 0.78, 1.25, -1.12).box(HIDE, -0.62, 0.7, 0.9, 0.62, 1.35 + hunch * 0.35, 1.45);
        // Wet cloth between them.
        r.tint(0xFF8E8678).box(HIDE, -0.5, -0.25, -0.7, 0.5, 0.2, 0.7);
        r.push().move(0, 1.2, -1.5).nod(-18 + Mth.sin(t * 0.09f) * 5).hang(HIDE, 0.12, 1.5, 0.12).pop();
        r.push().move(0, 1 + hunch * 0.15, 1.35).turn(sway).nod(neck);
        r.tint(0xFFB8AE9C).reach(HIDE, 0.44, 0.52, 1.7).tint(0xFFE0D8C8).box(BONE, -0.08, 0.2, 0, 0.08, 0.34, 1.6);
        r.push().move(0, 0.06, 1.6).nod(head);
        r.tint(0xFFC8BEAC).box(HIDE, -0.34, -0.2, -0.1, 0.34, 0.36, 0.62).tint(0xFFE8E0D0).box(BONE, -0.23, -0.18, 0.6, 0.23, 0.2, 1.2);
        for (int k = -1; k <= 1; k += 2) {
            // Horns worn to stumps, and nothing in the eyes.
            r.tint(0xFF706858).box(BONE, k * 0.26 - 0.09, 0.32, 0.02, k * 0.26 + 0.09, 0.56, 0.2).tint(0xFF202020).box(DARK, k * 0.3 - 0.07, 0.04, 0.34, k * 0.3 + 0.07, 0.2, 0.52);
            r.push().move(k * 0.36, 0.2, 0.05).lean(k * -24).tint(0xFFA89E8C).box(HIDE, k > 0 ? 0 : -0.46, -0.08, -0.05, k > 0 ? 0.46 : 0, 0.08, 0.1).pop();
        }
        r.push().move(jaw * 0.26, -0.2, 0.1).nod(eats ? 6 + Mth.sin(t * 0.7f) * 6 : jaw * 14).tint(0xFFE0D8C8).box(BONE, -0.2, -0.14, 0, 0.2, 0, 1).pop();
        if (tongue > 0) r.tint(0xFF9C5868).box("pink_terracotta", -0.13, -0.2, 0.7, 0.13, -0.08, 0.7 + tongue * (s.is(Act.LICK) ? 8 : 5));
        r.pop().pop().pop().pop().plain();
    }

    /** The door of a bin: shut with a skin of dew, or open. */
    static void prop(Rig r, FightRenderers.PropState s) {
        if (!s.kind.equals("bin")) return;
        r.tint(0xFFFFFFFF).box("stripped_oak_log", -0.85, 0, -0.1, -0.65, 1.5, 0.12).box("stripped_oak_log", 0.65, 0, -0.1, 0.85, 1.5, 0.12).box("stripped_oak_log", -0.95, 1.4, -0.12, 0.95, 1.6, 0.14);
        if (s.state == 1) r.bright(true).tint(0x90D8F0FF).box("white_stained_glass", -0.65, 0, -0.02, 0.65, 1.4, 0.04);
        r.plain();
    }
}
