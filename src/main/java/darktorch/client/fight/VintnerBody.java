package darktorch.client.fight;

import darktorch.fight.Reveller;
import darktorch.fight.Vintner;
import darktorch.fight.Vintner.Act;
import net.minecraft.util.Mth;

/** The Lord of the Vintage and his guests, put together out of blocks until they have bodies of their own. */
final class VintnerBody {
    private VintnerBody() {}

    private static final String ROBE = "purple_wool", DEEP = "purple_terracotta", SKIN = "stripped_mangrove_log", LINEN = "white_terracotta", GOLD = "gold_block", CLAY = "terracotta", WOOD = "darktorch:abyss/stripped_laurelwood_log", LEAF = "darktorch:abyss/vine_mat", GRAPE = "darktorch:abyss/grape_heap", WINE = "darktorch:abyss/wine", BRONZE = "cut_copper", FLESH = "mud", MASK = "quartz_block_bottom";

    static void read(Vintner e, FightState s) {
        s.more[0] = e.cup();
        s.more[1] = (float) Math.min(1, e.getDeltaMovement().horizontalDistance() * 12);
    }

    // ---- The Lord ----

    static void draw(Rig r, FightState s) {
        float t = s.ageInTicks, die = Math.max(0, s.dying), lies = s.is(Act.LIES) ? s.t(0, 14) : s.is(Act.BURNS) || die > 0 ? 1 : s.is(Act.GETS_UP) ? 1 - s.t(4, 30) : 0;
        boolean treads = s.form > 0;
        r.push();
        if (die > 0) r.size(1, 1 - 0.7f * die, 1);
        r.move(0, 0.55 * lies, 1.9 * lies).nod(-88 * lies);
        // Drunk as he is, he never quite stands still.
        float sway = Mth.sin(t * 0.05f) * 3, stoop = 0, twist = 0, lift = 0, right = 12, rightOut = 10, left = -62, leftOut = 14, legs = 0, tip = 0;
        if (s.is(Act.FEASTS)) {
            left = -70 - 14 * Mth.sin(t * 0.04f);
            sway = 0;
        } else if (s.is(Act.POURS)) {
            left = -62 - 96 * s.t(2, 14) + 120 * s.t(Vintner.POUR - 3, Vintner.POUR + 2) - 24 * s.t(30, 44);
            tip = 70 * s.t(Vintner.POUR - 3, Vintner.POUR, 28, 38);
        } else if (s.is(Act.DANCES)) {
            left = -160 * s.t(2, 14, 60, 80) - 62 * (1 - s.t(2, 14, 60, 80));
            twist = Mth.sin(t * 0.3f) * 14;
        } else if (s.is(Act.WAKES)) {
            left = -62 + 40 * s.t(6, Vintner.WAKE);
            tip = 150 * s.t(8, 16, 26, 36);
            stoop = 20 * s.t(4, 16, 26, 36);
        } else if (s.is(Act.LOW)) {
            // Back over his shoulder, and round along the ground.
            twist = -60 * s.t(0, 11) + 120 * s.t(Vintner.LOW - 4, Vintner.LOW + 1) - 60 * s.t(24, 34);
            right = -38;
            rightOut = 74;
            stoop = 22 * s.t(2, 12, 24, 34);
        } else if (s.is(Act.HIGH)) {
            right = -170 * s.t(0, 13) + 100 * s.t(Vintner.HIGH - 4, Vintner.HIGH + 1) + 60 * s.t(28, 38);
            rightOut = 4;
            stoop = -10 * s.t(0, 13) + 28 * s.t(Vintner.HIGH - 4, Vintner.HIGH + 1) - 18 * s.t(28, 38);
        } else if (s.is(Act.CALLS)) {
            left = 48;
            leftOut = 34;
            right = -150;
            rightOut = 24;
        } else if (s.is(Act.NODS)) {
            stoop = 26 * s.t(2, 10, 20, 32);
            left = -100;
        } else if (s.is(Act.CHANGES)) {
            left = -62 - 90 * s.t(2, 12, 24, 34);
            tip = -60 * s.t(6, 14, 24, 32);
            lift = 0.4f * Math.abs(Mth.sin(Math.max(0, s.age - 40) * 0.2f));
            legs = s.age > 40 ? Mth.sin(s.age * 0.4f) * 40 : 0;
        } else if (s.is(Act.STAMPS)) {
            legs = 80 * s.t(4, Vintner.STAMP - 5, Vintner.STAMP - 3, Vintner.STAMP);
            left = -120;
            stoop = -8 * s.t(4, 14, 20, 24);
        } else if (s.is(Act.ROWS)) {
            float n = s.age < Vintner.ROW - 12 ? s.age * 0.13f : (s.age - Vintner.ROW) / Vintner.EACH * Mth.PI;
            legs = 70 * Mth.sin(n);
            lift = s.age < Vintner.ROW - 12 ? 0 : 0.8f * Math.abs(Mth.sin(n));
            left = -110;
        } else if (s.is(Act.DIPS)) {
            float down = s.t(0, 10, Vintner.DIP - 8, Vintner.DIP);
            stoop = 66 * down;
            left = -62 + 34 * down;
        } else if (s.is(Act.BEAMS)) {
            left = -150 * s.t(0, 8, 14, 22) - 62 * (1 - s.t(0, 8, 14, 22));
            right = -90 - 24 * Mth.sin(t * 0.5f);
            stoop = 12 + 6 * Mth.sin(t * 0.5f);
        } else if (s.is(Act.DOWN)) {
            float down = s.t(0, 8) * (1 - s.t(Vintner.OPEN - 16, Vintner.OPEN));
            stoop = 48 * down;
            lift = -0.9f * down;
            left = -30;
            leftOut = 30;
            right = -40;
        }
        if (lies > 0) {
            left = -10;
            leftOut = 80;
            rightOut = 70;
            sway = 0;
        }
        float walks = s.more[1] * Mth.sin(t * (treads ? 0.32f : 0.22f)) * 24;
        r.move(0, lift, 0).lean(sway);
        for (int k = -1; k < 2; k += 2) {
            float swing = walks * k - (k > 0 ? Math.max(0, legs) : Math.max(0, -legs));
            r.push().move(0.38 * k, 1.35, 0).nod(swing);
            // The treader's robe is kilted up, and he's stained to the knee.
            r.hang(treads ? SKIN : DEEP, 0.52, 0.72, 0.56).move(0, -0.66, 0).nod(Math.abs(swing) * 0.8f).hang(treads ? WINE : DEEP, 0.46, 0.7, 0.5).move(0, -0.69, 0.12).stand(treads ? WINE : LINEN, 0.5, 0.14, 0.82).pop();
        }
        if (!treads) r.push().move(0, 0.12, -0.02).stand(ROBE, 1.55, 1.5, 1).pop();
        r.push().move(0, 1.25, 0).nod(stoop).turn(twist);
        // A great belly, a wreath of cloth over one shoulder, and hardly any neck.
        r.stand(ROBE, 1.55, 1.05, 1.15).push().move(0, 0.1, 0.14).stand(DEEP, 1.3, 0.8, 1.15).pop();
        r.push().move(0, 1, -0.04).stand(ROBE, 1.75, 0.75, 1).pop();
        r.push().move(0.1, 0.1, 0).lean(28).box(LINEN, -0.26, 0, -0.62, 0.14, 1.85, 0.68).pop();
        r.push().move(0, 0.22, 0).stand(GOLD, 1.6, 0.13, 1.32).pop();
        if (treads) r.push().move(0, -0.4, 0).stand(DEEP, 1.6, 0.5, 1.2).pop();
        head(r, s, t);
        arm(r, 1, left, leftOut);
        cup(r, s.more[0], -left - stoop + tip, t);
        r.pop();
        arm(r, -1, right, rightOut);
        hook(r, s);
        r.pop();
        r.pop();
        r.pop();
    }

    private static void arm(Rig r, int k, float nod, float out) {
        r.push().move(0.92 * k, 1.58, 0).nod(nod).lean(out * k);
        r.push().move(0, 0.12, 0).hang(ROBE, 0.56, 0.75, 0.62).pop().push().move(0, -0.6, 0).hang(SKIN, 0.38, 0.72, 0.4).pop();
        r.push().move(0, -1.08, 0).hang(GOLD, 0.44, 0.12, 0.46).pop();
        r.move(0, -1.35, 0);
    }

    private static void head(Rig r, FightState s, float t) {
        r.push().move(0, 1.72, 0.08).nod(s.is(Act.DOWN) ? 30 : s.is(Act.NODS) ? 24 * s.t(2, 10, 20, 32) : 4);
        r.stand(SKIN, 0.82, 0.86, 0.8);
        // A broad beard in rows, a broad nose, and lids that hardly lift.
        r.box("purple_concrete_powder", -0.46, -0.34, 0.12, 0.46, 0.34, 0.52).box("purple_concrete_powder", -0.3, -0.56, 0.2, 0.3, -0.3, 0.5).box(SKIN, -0.11, 0.32, 0.38, 0.11, 0.56, 0.54);
        r.bright(true).tint(0xFFFFD890).box(GOLD, -0.3, 0.53, 0.36, -0.13, 0.6, 0.415).box(GOLD, 0.13, 0.53, 0.36, 0.3, 0.6, 0.415).plain();
        r.box(SKIN, -0.34, 0.6, 0.3, 0.34, 0.72, 0.47);
        // Dead vine and dead grapes.
        for (int k = 0; k < 8; k++) r.push().move(0, 0.72, 0).turn(k * 45 + 10).lean(k % 2 * 12 - 6).box(LEAF, -0.24, 0, 0.38, 0.24, 0.28 + k % 3 * 0.07, 0.56).pop();
        for (int k = -1; k < 2; k += 2) r.push().move(0.5 * k, 0.72, 0.12).lean(Mth.sin(t * 0.06f) * 4).hang(GRAPE, 0.24, 0.5, 0.26).move(0, -0.45, 0).hang(GRAPE, 0.14, 0.2, 0.15).pop();
        r.pop();
    }

    /** Wide enough to see into from across the hall: it's how much of him there is to hurt. */
    private static void cup(Rig r, float full, float level, float t) {
        r.nod(level).move(0, 0.05, 0.18);
        r.stand(GOLD, 0.44, 0.07, 0.44).push().move(0, 0.05, 0).stand(GOLD, 0.13, 0.32, 0.13).pop();
        r.move(0, 0.34, 0).stand(GOLD, 0.62, 0.08, 0.62);
        for (int k = 0; k < 4; k++) r.push().turn(k * 90).box(GOLD, -0.4, 0.06, 0.32, 0.4, 0.62, 0.4).pop();
        // Four bands go round it, one to a measure, and those that are full shine.
        for (int k = 0; k < 4; k++) {
            boolean on = full > k + 0.5f;
            r.bright(on).tint(on ? 0xFFFF70B0 : 0xFF4A3038);
            for (int q = 0; q < 4; q++) r.push().turn(q * 90).box(on ? "pink_concrete" : "brown_concrete", -0.34, 0.1 + k * 0.125, 0.4, 0.34, 0.19 + k * 0.125, 0.43).pop();
        }
        r.plain();
        if (full > 0.1f) r.bright(true).box(WINE, -0.33, 0.08, -0.33, 0.33, 0.1 + full * 0.12, 0.33).bright(false);
    }

    /** A vinedresser's pole, and the hook at the end of it. */
    private static void hook(Rig r, FightState s) {
        r.nod(s.is(Act.LOW) || s.is(Act.HIGH) ? 90 : -78).nod(s.is(Act.LOW) || s.is(Act.HIGH) ? 0 : 74);
        r.box(WOOD, -0.06, -1.4, -0.06, 0.06, 3, 0.06);
        r.push().move(0, 2.9, 0).box(BRONZE, -0.09, -0.1, -0.09, 0.09, 0.3, 0.09).box("iron_block", -0.05, 0.25, -0.1, 0.05, 0.42, 0.7).box("iron_block", -0.05, -0.05, 0.6, 0.05, 0.34, 0.76).box("iron_block", -0.05, -0.12, 0.42, 0.05, 0, 0.7).pop();
    }

    // ---- His guests ----

    static void guest(Reveller e, FightState s) {
        s.more[0] = (float) Math.min(1, e.getDeltaMovement().horizontalDistance() * 9);
        s.more[1] = e.getId() % 5;
    }

    static void guest(Rig r, FightState s) {
        float t = s.ageInTicks + s.more[1] * 13, lies = s.is(Reveller.Act.LIES) ? s.t(0, 8) : s.is(Reveller.Act.RISES) ? 1 - s.t(2, Reveller.RISE) : 0;
        int k = (int) s.more[1];
        boolean dances = s.is(Reveller.Act.DANCES) || s.is(Reveller.Act.RINGS), carries = s.is(Reveller.Act.CARRIES);
        String cloth = switch (k) {
            case 0 -> "white_wool";
            case 1 -> "red_terracotta";
            case 2 -> "green_terracotta";
            case 3 -> "yellow_terracotta";
            default -> "purple_terracotta";
        };
        r.push().move(0, 0.18 * lies, 0.9 * lies).nod(-88 * lies);
        if (dances) r.move(0, 0.16 * Math.abs(Mth.sin(t * 0.25f)), 0).lean(Mth.sin(t * 0.25f) * 9).turn(Mth.sin(t * 0.12f) * 24);
        float walk = Mth.sin(t * 0.4f) * 30 * s.more[0];
        for (int q = -1; q < 2; q += 2) r.push().move(0.13 * q, 0.75, 0).nod(walk * q).hang(FLESH, 0.18, 0.75, 0.2).pop();
        r.push().move(0, 0.4, 0).stand(cloth, 0.52, 0.95, 0.34).pop();
        r.push().move(0, 1.3, 0).lean(30).box("white_terracotta", -0.09, -0.5, -0.19, 0.06, 0.14, 0.2).pop();
        float swing = s.is(Reveller.Act.SWINGS) ? -150 * s.t(0, 9) + 110 * s.t(Reveller.SWING - 3, Reveller.SWING + 1) + 40 * s.t(18, 26) : 0;
        for (int q = -1; q < 2; q += 2) {
            float up = lies > 0 ? 0 : carries ? -165 : dances ? -130 + Mth.sin(t * 0.25f + q) * 30 : q < 0 ? swing - 14 : -14 + walk * 0.5f;
            r.push().move(0.34 * q, 1.32, 0).nod(up).lean((dances ? 26 : 5) * q).hang(FLESH, 0.17, 0.72, 0.18);
            // A staff wound with ivy, with a pine cone on the end.
            if (q < 0 && !carries) r.move(0, -0.68, 0).nod(80).box(WOOD, -0.035, -0.5, -0.035, 0.035, 0.9, 0.035).move(0, 0.86, 0).stand(LEAF, 0.17, 0.26, 0.17);
            r.pop();
        }
        if (carries) r.push().move(0, 1.95, 0).stand(CLAY, 0.5, 0.55, 0.5).move(0, 0.5, 0).stand(CLAY, 0.26, 0.24, 0.26).move(0, 0.24, 0).stand(WINE, 0.2, 0.02, 0.2).pop();
        // What's behind the mask is no business of a guest's.
        r.push().move(0, 1.38, 0).lean(s.is(Reveller.Act.HUNTS) ? Mth.sin(t * 0.07f) * 8 : 0).stand(FLESH, 0.36, 0.38, 0.36);
        r.box(MASK, -0.23, -0.04, 0.17, 0.23, 0.46, 0.25).box("black_concrete", -0.15, 0.24, 0.245, -0.05, 0.31, 0.26).box("black_concrete", 0.05, 0.24, 0.245, 0.15, 0.31, 0.26);
        boolean laughs = k % 2 == 0;
        r.box("black_concrete", -0.11, 0.06, 0.245, 0.11, 0.13, 0.26).box("black_concrete", -0.15, laughs ? 0.1 : 0.02, 0.245, -0.1, laughs ? 0.17 : 0.09, 0.26).box("black_concrete", 0.1, laughs ? 0.1 : 0.02, 0.245, 0.15, laughs ? 0.17 : 0.09, 0.26);
        for (int q = 0; q < 6; q++) r.push().move(0, 0.36, 0).turn(q * 60).box(LEAF, -0.12, 0, 0.16, 0.12, 0.13, 0.24).pop();
        r.pop().pop();
    }

    // ---- What's in the hall ----

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "cup" -> {
                if (s.state == 1) r.move(0, 0.4, 0).lean(180);
                r.stand(CLAY, 0.24, 0.05, 0.24).push().move(0, 0.04, 0).stand(CLAY, 0.09, 0.14, 0.09).pop().push().move(0, 0.16, 0).stand(CLAY, 0.34, 0.24, 0.34);
                if (s.state == 0) r.move(0, 0.24, 0).stand(WINE, 0.27, 0.012, 0.27);
                r.pop();
            }
            case "pool" -> {
                float w = Math.min(1, s.since / 8);
                double wide = s.wide * w;
                r.tint(0xE0FFFFFF);
                for (int k = 0; k < 4; k++) r.push().turn(k * 45).box(WINE, -wide / 2, 0, -wide * 0.28, wide / 2, 0.03 + k * 0.004, wide * 0.28).pop();
                r.plain();
            }
            case "wine" -> r.turn(s.since * 20).round(WINE, 0.5, 0.5, 0.5).nod(45).round(WINE, 0.4, 0.4, 0.4);
            case "rope" -> {
                if (s.state != 0) r.push().move(0, 0.4, 0).lean(34).stand("hay_block_side", 0.16, 1.6, 0.16).pop();
                else r.stand("hay_block_side", 0.16, 7, 0.16).push().move(0, 1.1, 0).stand("red_wool", 0.24, 0.3, 0.24).pop();
                r.stand(BRONZE, 0.5, 0.12, 0.5).push().move(0, 0.1, 0).lean(90).round("iron_block", 0.12, 0.44, 0.12).pop();
            }
            case "beam" -> {
                // The press, hung over half of his hall, and its stone.
                float down = s.state == 0 ? 1 - Mth.clamp(s.since / 40, 0, 1) : Mth.clamp(s.since / 3, 0, 1);
                // It starts up there: nothing has let it go yet.
                if (s.state == 0 && s.since > s.age - 1) down = 0;
                r.push().move(0, 5.6 - 5.5 * down, 0);
                r.box(WOOD, -6.8, 0, -0.9, 6.8, 1.5, 0.9).box(WOOD, -6.4, 0.1, -2.2, 6.4, 0.9, -1.1).box(WOOD, -6.4, 0.1, 1.1, 6.4, 0.9, 2.2);
                for (int k = -2; k < 3; k++) r.push().move(k * 2.8, -0.02, 0).box(BRONZE, -0.2, 0, -2.3, 0.2, 1.6, 2.3).pop();
                r.push().move(0, -0.5, 0).box("darktorch:abyss/polished_travertine", -6.2, 0, -2.4, 6.2, 0.55, 2.4).pop();
                r.pop();
            }
            case "flame" -> {
                if (s.state != 0) for (int k = 0; k < 3; k++) r.push().move(k * 0.35 - 0.35, 0.1, 0).turn(k * 60).bright(true).sheet("fire_0", 0.9, s.state == 2 ? 1.5 : 0.8).pop();
                else r.push().move(0, 0.5, 0).turn(s.age * 3).tint(0xA0FFD070).bright(true).round(GOLD, 0.16, 0.16, 0.16).pop();
            }
        }
    }
}
