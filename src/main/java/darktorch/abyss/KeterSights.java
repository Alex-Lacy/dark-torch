package darktorch.abyss;

/**
 * Those of Keter's finds that are one thing by itself on an island. The ground here is nearly white, so each of them has something dark or something
 * coloured in it, and is big enough to be known from the next island over. First drafts by Opus: they need Astra's review.
 */
final class KeterSights {
    private KeterSights() {}

    private static final String BRICK = "crownstone_bricks", POLISHED = "polished_crownstone", HALO = "halo_stone", ASH = "pale_ash[layers=3]|pale_ash[layers=5]|pale_ash[layers=2]", GOLD = "gold_block", DARK = "dark_oak_wood", BONE = "bone_block[axis=y]", WHITE = "white_wool", GREY = "light_gray_wool";

    /** Whoever this was, they burned where they knelt. The halo has come down round them. */
    /** Whoever this was, they burned where they knelt, and the light behind their head has set hard. */
    static void kneeling(Kit k) {
        k.disc(0, 0, 4.4, 0, "packed_ash").ring(0, 0, 3.6, 5.2, 1, ASH + "|").disc(0, 0, 1, 1, "smooth_basalt");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 6.6);
        Model.kneeling(m, 13, "smooth_basalt", "light_gray_concrete", "polished_basalt[axis=y]");
        // Where it still glows.
        for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 4; j++) m.box(s * (0.2 + j % 2 * 0.07), 0.62 - j * 0.09, 0.06 + j * 0.03, 0.1, 0.03, 0.12, j * 40, 20, s * (20 + j * 12), "black_concrete_powder").box(s * (0.19 + j % 2 * 0.05), 0.59 - j * 0.09, 0.1 + j * 0.03, 0.09, 0.016, 0.1, j * 40, 20, s * (20 + j * 12), "magma_block");
        // What came off them, behind.
        for (int j = 0; j < 11; j++) m.box((j - 5) * 0.075, 0.012 + j % 3 * 0.006, -0.72 - Math.cos((j - 5) * 0.3) * 0.12, 0.09, 0.03, 0.3, (j - 5) * -14, 0, 0, j % 2 == 0 ? "black_concrete_powder" : "gray_concrete_powder");
        m.box(0.1, 0.42, 0.2, 0.03, 0.3, 0.02, 0, 13, 14, "magma_block").box(-0.16, 0.14, 0.215, 0.2, 0.03, 0.02, 0, 0, 12, "magma_block");
        Model h = m.part(0, 0.84, -0.02, 0, 104, 0, 1);
        h.hoop(0, 0, 0, 0.36, 0, 360, 16, 0.07, 0.05, GOLD);
        for (int j = 0; j < 12; j++) h.box(Math.cos(j * Math.PI / 6) * 0.49, 0, Math.sin(j * Math.PI / 6) * 0.49, j == 2 || j == 7 ? 0.08 : 0.17, 0.03, 0.03, -30 * j, 0, 0, GOLD);
    }

    /** A wind-toy on a stick, small enough for a child, on the biggest dune there is. */
    static void toy(Kit k) {
        for (int r = 6, y = 1; r > 1; r -= 2, y++) k.patch(0, 0, r, y, "packed_ash|pale_ash[layers=8]");
        Model m = new Model(k, 0, 3.4, 0, 14, 0, 9, 1);
        m.rod(0, 0, 0, 0, 6, 0, 0.26, "spruce_wood");
        String[] cloth = {"red_wool", "yellow_wool", "red_wool", "blue_wool", "red_wool", "yellow_wool", "red_wool"};
        // Eight sails were on it, each folded over to the middle. One is gone.
        for (int j = 0; j < 7; j++) {
            Model s = m.part(0, 6, 0.35, 0, 0, j * 45, 1);
            s.box(0.34, 1.25, 0, 0.72, 2, 0.06, 0, 0, 8, cloth[j]).box(-0.12, 1.5, 0.12, 0.5, 1.3, 0.06, 28, 0, 16, cloth[j]);
        }
        m.globe(0, 6, 0.5, 0.62, GOLD);
    }

    /** Open at the page it was being read at. Half of it burned, and it can be seen which half. */
    static void burnedBook(Kit k) {
        k.disc(0, 0, 3.4, 0, POLISHED).disc(0, 0, 1.5, 1, BRICK).set(0, 2, 0, "chiseled_crownstone").set(-1, 2, 0, "crownstone_brick_stairs[facing=east,half=top]").set(1, 2, 0, "crownstone_brick_stairs[facing=west,half=top]");
        Model m = new Model(k, 0, 3.7, 0.1, 0, 24, 0, 5.2);
        Model.openBook(m, "brown_terracotta", "white_wool", "black_concrete");
        // It has eaten in from the one side.
        for (int j = 0; j < 9; j++) {
            double wide = 0.06 + j * 0.052 + j * 5 % 3 * 0.03;
            m.box(0.54 - wide / 2, 0.14, -0.34 + j * 0.085, wide, 0.12, 0.1, "black_concrete_powder").box(0.53 - wide, 0.15, -0.34 + j * 0.085, 0.035, 0.12, 0.1, j * 20, 0, 0, "magma_block");
        }
        m.box(0.42, 0.3, 0.2, 0.26, 0.02, 0.3, 10, 0, -48, "black_wool").box(0.55, 0.42, 0.18, 0.12, 0.02, 0.26, 10, 0, 20, "black_wool");
        for (int j = 0; j < 4; j++) k.loose(2.2 + j * 0.5, 4.6 + j * 0.8, -0.4 + j * 0.3, j % 2 == 0 ? "black_wool" : "gray_wool", j * 40, 30 * j, 20, 0.6 - j * 0.1, 0.04, 0.4);
        k.strew(5, 0.12, "ash_lichen[down=true]").sign(1, 1, 3, "pale_oak_sign[rotation=0]", "burned_line", 2);
    }

    /** A pilgrim's, stuck in to stand by itself, with the bottle still on it. */
    static void staff(Kit k) {
        k.patch(0, 0, 3.4, 1, "pale_ash[layers=5]|pale_ash[layers=8]").patch(0, 0, 1.6, 2, "pale_ash[layers=5]|packed_ash");
        Model m = new Model(k, 0, 1, 0, 20, 0, 8, 1);
        m.line(0.5, 0.42, DARK, 0, 0, 0, 0.12, 3, 0, -0.06, 6, 0, 0.05, 8.6, 0);
        for (int j = 0; j < 6; j++) m.box(0.06, 4.5 + j * 0.3, 0, 0.62, 0.22, 0.62, j * 15, 0, 10, j % 2 == 0 ? "red_wool" : "red_terracotta");
        // The hook at its head, and what hangs from it.
        m.line(0.42, 0.3, DARK, 0.05, 8.5, 0, 0.25, 9.6, 0, 1, 10.2, 0, 1.9, 9.9, 0, 2.2, 9.1, 0, 1.9, 8.5, 0);
        Model b = m.part(1.5, 4.1, 0.3, 0, 0, 68, 1);
        b.globe(0, 0, 0, 1.9, "light_blue_stained_glass").globe(0, -0.1, 0, 1.4, "cyan_terracotta").rod(0, 0.8, 0, 0, 1.7, 0, 0.46, "light_blue_stained_glass").rod(0, 1.6, 0, 0, 2, 0, 0.6, "light_blue_stained_glass").rod(0, 1.8, 0, 0, 2.35, 0, 0.36, "stripped_spruce_wood");
        // Slung by the neck and by the belly.
        for (int j = 0; j < 2; j++) b.hoop(0, j == 0 ? -0.3 : 0.9, 0, j == 0 ? 0.98 : 0.36, 0, 360, 10, 0.12, 0.2, "brown_wool");
        m.rod(0.1, 6.4, 0, 1.2, 4.9, 0.3, 0.12, "brown_wool").rod(0.1, 6.4, 0, 2.4, 5, 0.3, 0.12, "brown_wool");
        k.loose(2.4, 1.2, 1.8, "brown_wool", 30, 0, 0, 1.5, 0.5, 1.1).loose(2.4, 1.55, 1.8, "red_wool", 30, 0, 0, 0.3, 0.26, 1.16);
    }

    /** One of a pair. */
    /** One of a pair. */
    static void sandal(Kit k) {
        k.disc(0, 0, 4.4, 1, "pale_ash[layers=2]").disc(0, 0, 2.6, 0, POLISHED);
        Model m = new Model(k, 0, 1.25, 0, 100, 0, 0, 5.6);
        for (int j = 0; j < 7; j++) {
            double z = -0.45 + j * 0.15, w = new double[] {0.25, 0.3, 0.27, 0.27, 0.34, 0.38, 0.29}[j];
            m.box(0.012 * j, 0.04, z, w, 0.08, 0.155, "stripped_dark_oak_wood").box(0.012 * j, 0.1, z, w - 0.05, 0.05, 0.156, "stripped_birch_wood");
        }
        // Its straps: two that cross over the toes, and one that went round the ankle and has come undone.
        for (int side = -1; side <= 1; side += 2) {
            m.line(0.065, 0.065, "red_terracotta", side * 0.19, 0.08, 0.34, side * 0.14, 0.22, 0.26, side * -0.02, 0.27, 0.14, side * -0.14, 0.2, 0.04, side * -0.16, 0.08, -0.03);
            m.rod(side * 0.14, 0.1, -0.36, side * 0.13, 0.3, -0.33, 0.06, "red_terracotta");
        }
        m.rod(0.04, 0.12, 0.42, 0.02, 0.27, 0.16, 0.05, "red_terracotta");
        m.line(0.055, 0.055, "red_terracotta", -0.13, 0.3, -0.33, -0.09, 0.33, -0.45, 0.09, 0.33, -0.45, 0.13, 0.3, -0.33, 0.26, 0.2, -0.2, 0.36, 0.05, -0.18, 0.5, 0.02, -0.06).box(-0.13, 0.3, -0.3, 0.05, 0.09, 0.09, GOLD);
    }

    /** It hangs on a thorn, and has one string left. */
    static void harp(Kit k) {
        k.bar(-5, 0, 0, -3, 7, 0, 1.2, "crownwood_log[axis=y]").bar(-3, 7, 0, -1, 12, 0, 0.9, "crownwood_log[axis=y]").bar(-1, 12, 0, 5, 13, 0, 0.5, "crownwood_log[axis=x]").set(4, 14, 0, "crownwood_thorn[facing=up]").set(6, 13, 0, "crownwood_thorn[facing=east]").set(-5, 5, 0, "crownwood_thorn[facing=west]").set(-3, 9, 1, "crownwood_thorn[facing=south]").set(1, 13, 0, "crownwood_thorn[facing=up]");
        Model m = new Model(k, 1.6, 3.1, 0.2, 0, 0, -20, 1);
        // The post, the belly and the neck, which runs from one to the other in a double curve.
        m.rod(-2, 0.4, 0, -2.1, 8.4, 0, 0.5, GOLD).globe(-2.1, 8.9, 0, 0.95, GOLD);
        m.line(1, 0.6, GOLD, -2, 0.4, 0, -0.6, 1.7, 0, 0.8, 3.5, 0, 2, 5.6, 0, 2.7, 7.3, 0);
        m.line(0.6, 0.6, GOLD, -2.1, 8.5, 0, -1.2, 8.7, 0, -0.3, 8, 0, 0.7, 7.1, 0, 1.7, 6.9, 0, 2.7, 7.4, 0);
        m.box(-1.9, 0.2, 0, 1.6, 0.5, 1.1, GOLD);
        m.rod(0, 7.7, 0, 0, 2.6, 0, 0.2, "yellow_terracotta");
        // The others have sprung.
        m.line(0.07, 0.07, "white_concrete", -1.2, 8.5, 0.1, -1.3, 7.4, 0.3, -0.9, 6.8, 0.5, -0.6, 7.2, 0.6).line(0.07, 0.07, "white_concrete", 1.2, 6.9, 0.1, 1.1, 6, 0.4, 1.5, 5.5, 0.6).line(0.07, 0.07, "white_concrete", -1.1, 1.2, 0.1, -1.2, 2.3, 0.4, -0.7, 2.9, 0.5);
        k.loose(2.2, 12.3, 0.2, "red_wool", 0, 0, -8, 0.24, 2, 1.3);
    }

    /** Somebody's cloak, that came off them as they went by, and that has pulled out straight in the wind ever since. */
    static void whiteCloth(Kit k) {
        k.bar(-3, 0, 0, -2, 7, 1, 1.1, "crownwood_log[axis=y]").bar(-2, 7, 1, -2, 12, 1, 0.8, "crownwood_log[axis=y]").set(-2, 13, 1, "crownwood_thorn[facing=up]").set(-4, 4, 0, "crownwood_thorn[facing=west]").set(-2, 9, 0, "crownwood_thorn[facing=north]").set(-1, 11, 1, "crownwood_thorn[facing=east]").set(-1, 7, 1, "crownwood_thorn[facing=east]");
        Model m = new Model(k, -1.4, 11.4, 1.2, 0, 0, 0, 1);
        int n = 20;
        for (int j = 0; j < n; j++) {
            // One sheet, held at a shoulder and opening all the way to its hem.
            double t = j / (n - 1.0), x = 0.5 + t * 7.6, wave = Math.sin(t * 9) * 0.75 * t, tilt = -Math.toDegrees(Math.atan(Math.cos(t * 9) * 0.9 * t)), tall = 0.9 + 5.4 * Math.pow(t, 0.75), mid = 0.1 - 1.5 * t * t;
            m.box(x, mid, wave, 0.56, tall, 0.1, tilt, 0, 0, WHITE);
            if (j == n - 1) m.box(x + 0.3, mid, wave, 0.46, tall + 0.1, 0.14, tilt, 0, 0, "blue_wool");
        }
        // Its hood, still round, and the thorn that has it by the shoulder.
        m.box(0.35, 1.05, 0.05, 1.3, 0.24, 1.3, 0, 0, -12, WHITE).box(-0.24, 0.5, 0.05, 0.22, 1.2, 1.3, 0, 0, -12, WHITE).box(0.4, 0.5, -0.56, 1.2, 1.2, 0.2, 0, 0, -12, WHITE).box(0.4, 0.5, 0.66, 1.2, 1.2, 0.2, 0, 0, -12, WHITE).box(0.45, 0.45, 0.05, 0.9, 0.9, 1, 0, 0, -12, "light_gray_wool");
        m.rod(-0.6, -0.5, 0.2, 1.1, 0, 0.75, 0.22, BONE).globe(0.7, -0.1, 0.75, 0.4, GOLD);
    }

    /** The thorn bleeds. It has been doing it for so long that there's a pool. */
    static void goldDrop(Kit k) {
        k.bar(0, 0, -4, 0, 8, -3, 1.3, "crownwood_log[axis=y]").bar(0, 8, -3, 0, 12, 0, 1, "crownwood_log[axis=z]").bar(0, 12, 0, 0, 11, 3, 0.5, "crownwood_log[axis=z]").set(0, 10, 3, "crownwood_thorn[facing=down]").set(-1, 5, -4, "crownwood_thorn[facing=west]").set(1, 8, -3, "crownwood_thorn[facing=east]").set(0, 13, -1, "crownwood_thorn[facing=up]");
        k.disc(0, 3, 3.6, 0, "crownstone").disc(0, 3, 2.6, 0, "crownstone_brick_slab");
        // About to fall: round below, and drawn out to a thread above.
        Model m = new Model(k, 0, 6.6, 3, 0, 0, 0, 1);
        m.globe(0, 0, 0, 2, GOLD).box(0, 0.95, 0, 1.2, 0.8, 1.2, 45, 0, 0, GOLD).box(0, 1.6, 0, 0.75, 0.9, 0.75, GOLD).box(0, 2.4, 0, 0.4, 1, 0.4, 45, 0, 0, GOLD).rod(0, 2.6, 0, 0, 3.8, 0, 0.18, GOLD).box(-0.52, 0.3, 0.86, 0.3, 0.5, 0.3, "white_concrete");
        // The pool, the rings on it, and a splash.
        for (int j = 0; j < 4; j++) k.loose(0, 0.82, 3, GOLD, j * 22.5, 0, 0, 5, 0.1 + j * 0.002, 2.1);
        Model p = new Model(k, 0, 0.92, 3, 0, 0, 0, 1);
        p.hoop(0, 0, 0, 1.2, 0, 360, 12, 0.14, 0.14, "yellow_concrete").hoop(0, 0, 0, 2.1, 0, 360, 16, 0.12, 0.1, "yellow_concrete");
        for (int j = 0; j < 6; j++) p.globe(Math.cos(j * 1.05) * 0.75, 0.6 + j % 3 * 0.35, Math.sin(j * 1.05) * 0.75, 0.24, GOLD);
    }

    /** Plaited out of what grows here, and put down on a cushion, for whoever was to have it. */
    static void smallCrown(Kit k) {
        k.disc(0, 0, 4, 0, POLISHED).disc(0, 0, 3.2, 1, BRICK).disc(0, 0, 2.4, 2, POLISHED);
        Model m = new Model(k, 0, 3, 0, 0, 0, 0, 1);
        m.box(0, 0.5, 0, 4, 0.7, 4, "red_wool").box(0, 0.5, 0, 3.3, 1.1, 3.3, "red_wool").box(0, 0.5, 0, 4.2, 0.16, 4.2, GOLD);
        for (int a = -1; a <= 1; a += 2) for (int b = -1; b <= 1; b += 2) m.globe(a * 2.1, 0.45, b * 2.1, 0.5, GOLD);
        Model c = m.part(0, 1.6, 0, 0, 8, 0, 1);
        // Two rings that go over and under each other, and the thorns between.
        for (int side = 0; side < 2; side++) for (int j = 0; j < 14; j++) {
            double a = j * Math.PI / 7, b = a + Math.PI / 7, h = Math.sin(a * 3.5 + side * Math.PI) * 0.3, g = Math.sin(b * 3.5 + side * Math.PI) * 0.3, r = 1.55 + (side == 0 ? 0.08 : -0.08);
            c.rod(Math.cos(a) * r, h, Math.sin(a) * r, Math.cos(b) * r, g, Math.sin(b) * r, 0.3, side == 0 ? DARK : "spruce_wood");
        }
        for (int j = 0; j < 11; j++) {
            double a = j * Math.PI * 2 / 11, out = 1.9 + j % 3 * 0.18, up = j % 2 == 0 ? 1.5 : 0.85;
            c.rod(Math.cos(a) * 1.5, 0.1, Math.sin(a) * 1.5, Math.cos(a) * out, up, Math.sin(a) * out, 0.17, DARK).rod(Math.cos(a) * out, up, Math.sin(a) * out, Math.cos(a) * (out + 0.1), up + 0.4, Math.sin(a) * (out + 0.1), 0.09, DARK);
        }
    }

    /** One wing, from the shoulder: {@code side} is which, {@code open} how far its feathers are fanned. Two rows of feathers, the long ones under. */
    private static void wing(Model m, int side, double open) {
        double[][] arm = {{0, 0}, {1.7, 2.6}, {3.6, 3.9}, {5.4, 3.5}, {6.6, 2.4}};
        for (int j = 0; j < 4; j++) m.rod(side * arm[j][0], arm[j][1], 0, side * arm[j + 1][0], arm[j + 1][1], 0, 1 - j * 0.16, WHITE);
        for (int row = 0; row < 2; row++) for (int j = 0; j < 11 - row; j++) {
            double t = (j + row * 0.5) / 10.0 * 3.999, u = t - (int) t;
            int n = (int) t;
            double x = arm[n][0] + (arm[n + 1][0] - arm[n][0]) * u, y = arm[n][1] + (arm[n + 1][1] - arm[n][1]) * u, a = Math.toRadians(-4 + open * Math.pow(j / 10.0, 1.4)), len = row == 0 ? 4 + 2.8 * Math.sin(Math.PI * (0.18 + j * 0.062)) : 2.3 + j * 0.08;
            double ex = x + Math.sin(a) * len, ey = y - Math.cos(a) * len, z = row * 0.22 + j * 0.02;
            m.blade(side * x, y, z, side * ex, ey, z, row == 0 ? 0.95 : 0.85, 0.1, 0, row == 0 ? j % 2 == 0 ? GREY : WHITE : j % 2 == 0 ? WHITE : "smooth_quartz");
            // Every long one is tipped with gold.
            m.blade(side * (x + Math.sin(a) * (len - (row == 0 ? 0.9 : 0.45))), y - Math.cos(a) * (len - (row == 0 ? 0.9 : 0.45)), z + 0.01, side * (ex + Math.sin(a) * 0.1), ey - Math.cos(a) * 0.1, z + 0.01, 0.6, 0.14, 0, row == 0 ? GOLD : GREY);
        }
    }

    /** Taken off, and stood up as if somebody meant to come back for them. */
    static void wings(Kit k) {
        k.disc(0, 0, 5, 0, POLISHED).ring(0, 0, 4.2, 5.2, 0, HALO).box(-1, 1, -1, 1, 1, 0, BRICK).box(-1, 2, -1, 1, 6, -1, BRICK).box(-1, 7, -1, 1, 7, -1, "halo_stone_slab");
        for (int side = -1; side <= 1; side += 2) wing(new Model(k, side * 0.7, 6.2, 0.1, side * 16, -6, 0, 1.12), side, 44);
        Model strap = new Model(k, 0, 6.2, 0.4, 0, 0, 0, 1);
        for (int side = -1; side <= 1; side += 2) strap.line(0.24, 0.24, "brown_wool", side * 0.35, 0, 0, side * 1.25, -0.5, 0.5, side * 1.4, -1.7, 0.6, side * 1.05, -2.7, 0.4, side * 0.35, -3, 0).box(side * 1.42, -1.5, 0.62, 0.34, 0.4, 0.14, GOLD);
        k.loose(0, 6.2, 0.05, GOLD, 0, 0, 0, 1.7, 0.5, 0.4).strew(7.5, 0.06, "pinion");
    }

    /** As tall as a tree, and still wet. */
    static void quill(Kit k) {
        k.disc(0, 0, 2.3, 1, "black_concrete").disc(0, 0, 2.3, 2, "gray_stained_glass").disc(0, 0, 1.5, 2, "black_concrete").disc(0, 0, 1.5, 3, "gray_stained_glass").ring(0, 0, 1, 2.3, 4, "polished_blackstone").disc(0, 0, 0.9, 3, "black_concrete").disc(0, 0, 0.9, 4, "air");
        k.patch(1, 3, 2.8, 0, "black_concrete").set(3, 0, 5, "black_concrete").set(4, 0, 6, "black_concrete").set(-3, 0, 4, "black_concrete");
        Model m = new Model(k, -0.5, 3.4, 0, 0, 0, 14, 13);
        Model.feather(m, 0.23, 15, "white_concrete", "light_blue_concrete", "smooth_quartz");
    }

    /** It has been standing on its point in there since before the bowl was full. */
    static void bowlFeather(Kit k) {
        k.disc(0, 0, 4, 0, POLISHED).disc(0, 0, 1.2, 1, BRICK).disc(0, 0, 2.4, 2, HALO).ring(0, 0, 2.5, 3.5, 3, HALO).ring(0, 0, 2.5, 3.5, 2, "crownstone_brick_slab[type=top]").disc(0, 0, 2.4, 3, "water");
        new Model(k, 0, 4.05, 0, 0, 0, 0, 1).hoop(0, 0, 0, 3, 0, 360, 16, 1.3, 0.12, GOLD).hoop(0, -0.14, 0, 0.8, 0, 360, 10, 0.1, 0.04, "light_blue_concrete").hoop(0, -0.14, 0, 1.6, 0, 360, 14, 0.08, 0.04, "light_blue_concrete");
        Model.feather(new Model(k, 0, 3.8, 0, 30, 0, -5, 8.5), 0.25, 12, "white_concrete", "white_concrete", GOLD);
    }

    /** All that's left of something that flew. */
    static void wingBone(Kit k) {
        k.ball(-7, 1, 0, 1.6, 1.6, 1.6, "bone_block[axis=y]");
        Model m = new Model(k, -7, 1.6, 0, 0, 0, 0, 1);
        double[][] at = {{0, 0}, {3.5, 7}, {9, 9}, {11.4, 8.2}};
        for (int j = 0; j < 3; j++) {
            m.rod(at[j][0], at[j][1], 0, at[j + 1][0], at[j + 1][1], 0, 1 - j * 0.2, BONE).globe(at[j + 1][0], at[j + 1][1], 0, 1.5 - j * 0.3, BONE);
        }
        m.rod(3.7, 6.4, 0.4, 8.9, 8.2, 0.3, 0.42, BONE);
        // Fingers that held the feathers, down to the ground, and some of them broken.
        double[][] tip = {{4.4, -0.4}, {6, -0.5}, {8, -0.5}, {10.4, 1.4}, {12.4, 0}, {14.4, 1.6}};
        for (int j = 0; j < tip.length; j++) {
            double x = 4 + j * 1.45, y = x < 9 ? 7.2 + (x - 3.5) * 0.33 : 8.8 - (x - 9) * 0.3, mx = (x + tip[j][0]) / 2 + 0.5, my = (y + tip[j][1]) / 2;
            m.rod(x, y, 0, mx, my, 0.25, 0.46, BONE).rod(mx, my, 0.25, tip[j][0], tip[j][1], 0, 0.3, BONE);
        }
        k.loose(3.6, 1.15, 2.6, BONE, 40, 90, 0, 0.3, 2.6, 0.3).loose(-3, 1.15, 3, BONE, -20, 90, 0, 0.36, 2, 0.36).strew(8, 0.05, "pinion");
    }

    /** Swept together, as if for burning. The broom is still there. */
    static void featherHeap(Kit k) {
        k.box(4, 0, -1, 13, 0, 2, POLISHED).ball(0, 0, 0, 4.2, 1.9, 3.6, "white_wool|white_wool|light_gray_wool|smooth_quartz");
        for (int j = 0; j < 12; j++) {
            // Three on top, and nine that stick out all round.
            double a = j * 2.4, r = j < 3 ? 0.8 : 1.6, y = j < 3 ? 2 : 1.2 + j % 3 * 0.35;
            Model.feather(new Model(k, Math.cos(a) * r, y, Math.sin(a) * r, 90 - Math.toDegrees(a), j < 3 ? 58 : 76, j * 37 % 30 - 15, 4.4 + j % 3 * 0.7), 0.24, 7, "white_concrete", j % 3 == 0 ? "light_gray_concrete" : j % 3 == 1 ? "yellow_terracotta" : "white_concrete", "smooth_quartz");
        }
        // Two that it missed, on the strip that it swept.
        for (int j = 0; j < 2; j++) Model.feather(new Model(k, 8 + j * 3.4, 1.1, j * 1.4 - 0.6, 70 - j * 50, 88, 0, 2.8), 0.24, 6, "white_concrete", "light_gray_concrete", "smooth_quartz");
        Model b = new Model(k, 5.2, 1, 0.8, -90, 0, 30, 1);
        b.rod(0, 1.6, 0, 0, 6.6, 0, 0.26, DARK).box(0, 1.6, 0, 0.9, 0.5, 0.6, "red_wool");
        for (int j = 0; j < 5; j++) b.rod((j - 2) * 0.18, 1.6, 0, (j - 2) * 0.42, 0, 0, 0.32, "hay_block[axis=y]");
        k.set(-5, 1, 3, "campfire[lit=false]").strew(8, 0.12, "pinion");
    }

    /** Seven thrones in a ring with their backs to each other. The eighth has been pulled down. */
    static void outwardThrones(Kit k) {
        k.disc(0, 0, 9.3, 0, POLISHED).ring(0, 0, 3.4, 4.2, 0, HALO).ring(0, 0, 8.5, 9.4, 0, HALO);
        for (int j = 0; j < 8; j++) {
            double a = j * Math.PI / 4, x = Math.cos(a) * 6.4, z = Math.sin(a) * 6.4;
            boolean down = j == 1;
            Model m = down ? new Model(k, x * 1.2, 1.3, z * 1.2, 90 - Math.toDegrees(a) + 24, 84, 0, 1) : new Model(k, x, 1, z, 90 - Math.toDegrees(a), 0, 0, 1);
            m.box(0, 0.2, 0.3, 3, 0.4, 3, HALO).box(0, 0.8, 0.2, 2.4, 0.9, 2.2, BRICK).box(0, 1.34, 0.35, 1.7, 0.24, 1.8, "red_wool");
            for (int side = -1; side <= 1; side += 2) m.box(side * 1.1, 1.7, 0.3, 0.4, 0.9, 1.9, BRICK).box(side * 1.1, 2.2, 0.35, 0.5, 0.2, 2.1, GOLD).box(side * 1.05, 3.4, -0.75, 0.42, 5, 0.5, BRICK).globe(side * 1.05, 6.1, -0.75, 0.55, GOLD);
            m.box(0, 3.4, -0.8, 1.8, 4, 0.34, HALO).box(0, 3.2, -0.58, 1.2, 2.6, 0.14, "red_wool").box(0, 5.9, -0.8, 1.3, 1.3, 0.34, 0, 0, 45, HALO).box(0, 5.9, -0.6, 0.6, 0.6, 0.1, 0, 0, 45, GOLD);
            // Something to sit on, for whoever wants to.
            if (!down) k.set((int) Math.round(x), 1, (int) Math.round(z), "halo_stone_slab[type=bottom]");
        }
    }

    /** Swung once more, and never put out. */
    static void censer(Kit k) {
        k.disc(0, 0, 3.6, 0, POLISHED).ring(0, 0, 2.7, 3.6, 0, BRICK).box(-4, 1, -1, -2, 1, 1, BRICK).col(-3, 0, 2, 9, "crownstone_pillar[axis=y]").set(-3, 10, 0, HALO).box(-2, 10, 0, 0, 10, 0, HALO).set(-2, 9, 0, "crownstone_brick_stairs[facing=west,half=top]");
        Model m = new Model(k, 0, 10, 0, 0, 0, 13, 1);
        for (int j = 0; j < 3; j++) {
            double a = j * Math.PI * 2 / 3 + 0.5;
            m.rod(0, 0, 0, Math.cos(a) * 1.2, -4.4, Math.sin(a) * 1.2, 0.5, "iron_chain[axis=y]");
        }
        m.rod(0, 0, 0, 0, -3, 0, 0.5, "iron_chain[axis=y]");
        // The lid, the fire that shows between, and the bowl on its foot.
        m.globe(0, -3, 0, 0.4, GOLD).box(0, -3.4, 0, 0.8, 0.5, 0.8, 45, 0, 0, GOLD).box(0, -3.85, 0, 1.6, 0.5, 1.6, GOLD).box(0, -3.85, 0, 1.6, 0.48, 1.6, 45, 0, 0, GOLD);
        m.box(0, -4.35, 0, 1.6, 0.55, 1.6, "shroomlight").box(0, -4.35, 0, 1.6, 0.53, 1.6, 45, 0, 0, "magma_block");
        m.hoop(0, -4.65, 0, 1.25, 0, 360, 10, 0.3, 0.3, GOLD).box(0, -5.1, 0, 2, 0.8, 2, GOLD).box(0, -5.1, 0, 2, 0.78, 2, 45, 0, 0, GOLD).box(0, -5.6, 0, 1.2, 0.4, 1.2, GOLD).box(0, -5.9, 0, 1.6, 0.2, 1.6, 45, 0, 0, GOLD);
        k.set(-1, 5, 0, "minecraft:light[level=13]").set(1, 1, 0, "campfire[lit=true,signal_fire=true]").set(-1, 1, 2, "candle[candles=3,lit=true]");
    }
}
