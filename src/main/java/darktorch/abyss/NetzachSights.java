package darktorch.abyss;

/** Those of Netzach's finds that are one thing by itself on an island: pale stone, wine and bronze, on ground that is all dry green. First drafts by Opus: they need Astra's review. */
final class NetzachSights {
    private NetzachSights() {}

    private static final String BRICK = "travertine_bricks", STONE = "polished_travertine", CHISELED = "chiseled_travertine", PILLAR = "travertine_pillar[axis=y]", MOSS = "dry_moss|withered_soil|dry_moss", LOG = "laurelwood_log[axis=y]", WOOD = "laurelwood_planks", LEAF = "bramble_hedge", GREEN = "dead_rose|briar|", BRONZE = "waxed_weathered_copper",
            WHITE = "calcite", COPPER = "waxed_copper_block", GOLD = "gold_block", IRON = "iron_block", OAK = "stripped_oak_wood", DARK = "dark_oak_planks", WINE = "purple_wool", RED = "red_wool", BONE = "bone_block[axis=y]", IVY = "green_terracotta", DRY = "tall_dry_grass|short_dry_grass", EARTH = "coarse_dirt|dry_moss";

    private static Model at(Kit k, double x, double y, double z, double yaw, double size) {
        return new Model(k, x, y, z, yaw, 0, 0, size);
    }

    /** A laurel wreath lying flat, a measure from its middle to its leaves, open towards you. */
    private static void laurel(Model m, String leaf, String tie) {
        m.hoop(0, 0, 0, 1, 110, 430, 12, 0.14, 0.14, OAK);
        for (int j = 0; j < 20; j++) {
            double at = 116 + j * 16.2, a = Math.toRadians(at), out = j % 2 == 0 ? 1.16 : 0.86;
            m.box(Math.cos(a) * out, j % 2 * 0.06, Math.sin(a) * out, 0.26, 0.1, 0.5, -at + (j < 10 ? 1 : -1) * (j % 2 == 0 ? 26 : -26), 0, 0, leaf);
        }
        if (tie != null) m.box(0, 0.06, -1, 0.4, 0.24, 0.3, tie).rod(-0.1, 0, -1, -0.5, 0, -1.7, 0.16, tie).rod(0.1, 0, -1, 0.4, 0, -1.7, 0.16, tie);
    }

    private static void ivy(Model m, double x, double y0, double y1, double z, int n) {
        for (int j = 0; j < n; j++) m.box(x + Math.sin(j * 2.4) * 0.3, y0 + (y1 - y0) * j / (n - 1.0), z + j % 2 * 0.06, 0.42, 0.4, 0.14, 0, 0, 45 + j * 31 % 40, j % 4 == 0 ? "lime_terracotta" : IVY);
    }

    /** Ivy has the dial, and it says it's no time at all. */
    static void ivySundial(Kit k) {
        k.disc(0, 0, 4, 0, STONE).ring(0, 0, 3, 4, 0, MOSS).col(0, 0, 1, 2, PILLAR);
        Model m = new Model(k, 0, 3.1, 0, 0, 24, 0, 1);
        for (int q = 0; q < 3; q++) m.box(0, 0.15, 0, 4, 0.3, 2.3, q * 60, 0, 0, STONE);
        m.hoop(0, 0.34, 0, 1.95, 0, 360, 16, 0.2, 0.16, BRONZE);
        for (int j = 0; j < 7; j++) m.box(Math.cos(j * 0.5236) * 1.5, 0.33, Math.sin(j * 0.5236) * 1.5, 0.5, 0.08, 0.14, -j * 30, 0, 0, "black_concrete");
        for (int j = 0; j < 6; j++) m.box(0, 0.35 + j * 0.25, -0.75 + j * 0.13, 0.16, 0.27, 1.6 - j * 0.26, GOLD);
        Model v = at(k, 0, 1, 0, 0, 1);
        ivy(v, 0, 0.1, 2.2, 0.62, 9);
        // One stem has gone up the pillar, over the edge and round the pointer.
        v.line(0.24, 0.1, OAK, -0.9, 0, 0.7, -0.6, 1, 0.6, -1.7, 1.7, 1, -1.8, 2.4, 0.4, -0.9, 2.65, 0.2, -0.25, 2.9, 0.5, 0.2, 3.1, 0, -0.2, 3.5, -0.3, 0.15, 3.8, -0.6);
        for (int j = 0; j < 3; j++) v.box(-1.5 + j * 0.65, 2.6 + j * 0.3, 0.6 - j * 0.3, 0.32, 0.32, 0.1, j * 50, 20, 45, IVY);
        for (int j = 0; j < 9; j++) m.box(-1.5 + j * 0.2, 0.4, 1 - j * 0.24, 0.5, 0.14, 0.5, j * 37, 0, 0, j % 3 == 0 ? "lime_terracotta" : IVY);
        k.strew(5, 0.3, GREEN);
    }

    /** She was holding a bowl. A bird has made better use of it. */
    static void nestHands(Kit k) {
        k.disc(0, 0, 3, 0, BRICK).set(0, 1, 0, CHISELED);
        Model m = at(k, 0, 2, 0, 0, 5);
        Model.robed(m, WHITE, "white_concrete", WHITE);
        for (int s = -1; s <= 1; s += 2) m.rod(s * 0.19, 0.68, 0, s * 0.2, 0.5, 0.14, 0.1, WHITE).rod(s * 0.2, 0.5, 0.14, s * 0.07, 0.52, 0.4, 0.085, WHITE);
        for (int j = 0; j < 3; j++) m.hoop(0, 0.57 + j * 0.05, 0.42, 0.14 + j * 0.03, j * 20, j * 20 + 360, 9, 0.07, 0.06, j == 1 ? OAK : "hay_block");
        for (int j = 0; j < 11; j++) {
            double a = j * 0.571, c = Math.cos(a), s = Math.sin(a);
            m.rod(c * 0.2 - s * 0.16, 0.66, 0.42 + s * 0.2 + c * 0.16, c * 0.21 + s * 0.16, 0.69 + j % 3 * 0.03, 0.42 + s * 0.21 - c * 0.16, 0.026, j % 2 == 0 ? OAK : "hay_block");
        }
        for (int j = 0; j < 3; j++) {
            Model e = m.part(Math.cos(j * 2.09 + 0.5) * 0.085, 0.69, 0.42 + Math.sin(j * 2.09 + 0.5) * 0.085, j * 70, 24, 0, 1);
            e.box(0, 0, 0, 0.09, 0.1, 0.09, "light_blue_terracotta").box(0, 0.01, 0, 0.065, 0.15, 0.065, "light_blue_concrete");
        }
        for (int j = 0; j < 4; j++) m.rod(-0.12 + j * 0.08, 0.6, 0.6, -0.14 + j * 0.09, 0.44 - j % 2 * 0.05, 0.62, 0.02, "hay_block");
        k.strew(5, 0.3, GREEN);
    }

    /** The tree wanted to be where it was. */
    static void splitBench(Kit k) {
        k.box(-4, 0, -1, 4, 0, 1, BRICK);
        for (int s = -1; s <= 1; s += 2) {
            Model m = new Model(k, s * 1.1, 1, 0, 0, 0, s * -13, 1);
            m.box(s * 1.7, 1.2, 0, 3.4, 0.4, 1.7, WHITE).box(s * 2.7, 0.5, 0, 0.5, 1.1, 1.5, STONE).box(s * 1.7, 2.7, -0.75, 3.4, 0.4, 0.34, WHITE);
            for (int j = 0; j < 4; j++) m.box(s * (0.4 + j * 0.85), 2, -0.75, 0.24, 1.2, 0.24, WHITE);
        }
        k.bar(0, 0, 0, 0, 7, 0, 0.7, LOG).bar(0, 0, 0, 1, 0, 3, 0, LOG).bar(0, 0, 0, -2, 0, -3, 0, LOG).bar(0, 5, 0, 2, 8, 1, 0, LOG).ball(0, 9, 0, 3, 1.7, 2.6, LEAF + "|" + LEAF + "|").strew(5, 0.3, GREEN);
    }

    /** Left for a minute, one spring. */
    static void grownBarrow(Kit k) {
        Model m = at(k, 0, 1, 0, 34, 1);
        m.box(0, 1.5, 0, 2.2, 0.24, 3, RED).box(0, 2.1, 1.6, 2.3, 1.2, 0.2, 0, 24, 0, RED).box(0, 2, -1.5, 2.1, 1, 0.2, 0, -10, 0, RED).box(0, 1.95, 0, 1.9, 0.6, 2.7, "podzol");
        for (int s = -1; s <= 1; s += 2) m.box(s * 1.15, 2, 0, 0.2, 1.1, 3.2, 0, 0, s * 14, RED).rod(s * 0.7, 1.3, 2.4, s * 1.2, 1.5, -3.6, 0.26, OAK).rod(s * 1, 0, -1.2, s * 0.9, 1.4, -1.2, 0.26, OAK);
        Model w = m.part(0, 0.95, 2.4, 0, 0, 90, 1);
        w.hoop(0, 0, 0, 0.8, 0, 360, 12, 0.24, 0.34, IRON);
        for (int j = 0; j < 3; j++) w.box(0, 0, 0, 1.5, 0.16, 0.16, j * 60, 0, 0, OAK);
        k.col(0, 0, 2, 6, LOG).ball(0, 7, 0, 2.6, 1.8, 2.6, LEAF + "|" + LEAF + "|").strew(5, 0.4, GREEN);
    }

    static void pottedHelmet(Kit k) {
        k.patch(0, 0, 3.4, 0, MOSS);
        // On its crown in the dirt, with its face still to you.
        Model m = new Model(k, 0, 3.35, 0, 200, 152, 7, 1.25);
        for (int q = 0; q < 2; q++) m.box(0, 1.95, 0, 1.75, 0.8, 1.9, q * 45, 0, 0, BRONZE).box(0, 2.35, 0, 1.2, 0.3, 1.35, q * 45, 0, 0, BRONZE);
        m.box(0, 0.95, -0.98, 1.9, 1.7, 0.2, BRONZE).box(0, 0.05, -1.2, 2, 0.2, 0.7, 0, 20, 0, BRONZE);
        for (int s = -1; s <= 1; s += 2) m.box(s * 0.98, 0.95, -0.25, 0.2, 1.7, 1.55, BRONZE).box(s * 0.98, 1.4, 0.7, 0.2, 0.8, 0.6, BRONZE).box(s * 0.74, 0.35, 0.92, 0.66, 1.45, 0.2, 0, 0, s * 5, BRONZE).box(s * 0.74, 1.6, 0.98, 0.8, 0.22, 0.22, GOLD).box(s * 0.46, 0.35, 1, 0.12, 1.4, 0.2, 0, 0, s * 5, GOLD);
        m.box(0, 1.75, 0.98, 1.9, 0.36, 0.24, GOLD).box(0, 0.95, 1.06, 0.3, 1.5, 0.26, BRONZE).box(0, 1.3, 0.4, 1.7, 0.5, 0.9, "black_concrete");
        // Its crest is as good as a foot to stand on.
        for (int j = 0; j < 9; j++) {
            double a = Math.toRadians(20 + j * 20);
            m.rod(0, 1.7 + Math.sin(a) * 0.75, Math.cos(a) * 0.95, 0, 1.75 + Math.sin(a) * 1.6, Math.cos(a) * 1.95, 0.42, j % 2 == 0 ? RED : "red_concrete");
        }
        m.box(0, 0.45, 0, 1.75, 0.3, 1.6, "podzol");
        for (int j = 0; j < 6; j++) {
            double a = j * 1.047 + 0.4, h = -1.1 - j * 3 % 4 * 0.4, x = Math.cos(a) * 0.85, z = Math.sin(a) * 0.7;
            m.rod(x * 0.4, 0.4, z * 0.4, x, h, z, 0.13, IVY).globe(x, h, z, 0.62, j % 2 == 0 ? "white_wool" : "yellow_wool").box(x * 0.8, h * 0.4, z * 0.8 + 0.2, 0.4, 0.1, 0.3, 30 * j, 20, 0, IVY);
        }
        k.strew(4, 0.3, GREEN);
    }

    static void skullRose(Kit k) {
        k.disc(0, 0, 3, 0, MOSS);
        Model m = new Model(k, 0, 1, 0, 22, 0, 5, 1);
        m.box(0, 1.9, -0.1, 2.5, 1.8, 2.3, BONE).box(0, 2.85, -0.1, 2, 0.3, 1.9, BONE).box(0, 0.75, 0.3, 1.7, 0.9, 1.5, BONE).box(0, 0.2, 0.3, 1.5, 0.4, 1.4, BONE);
        for (int s = -1; s <= 1; s += 2) m.box(s * 0.62, 1.75, 1.03, 0.72, 0.72, 0.1, "black_concrete");
        m.box(0, 1.15, 1.06, 0.3, 0.4, 0.1, "black_concrete");
        for (int j = 0; j < 5; j++) m.box(-0.6 + j * 0.3, 0.55, 1.08, 0.08, 0.7, 0.06, "black_concrete");
        // It has come up through the eye.
        m.line(0.24, 0.2, IVY, 0.6, 1.7, 0.9, 0.9, 2.4, 1.6, 0.8, 3.6, 1.6, 0.4, 4.6, 1.2).box(1.3, 2.8, 1.6, 0.9, 0.12, 0.5, 0, 0, -30, "lime_terracotta").box(0.2, 3.5, 1.6, 0.9, 0.12, 0.5, 0, 0, 30, "lime_terracotta");
        Model r = m.part(0.35, 4.9, 1.2, 0, 30, 0, 1);
        for (int j = 0; j < 7; j++) r.box(Math.cos(j * 0.898) * 0.62, 0, Math.sin(j * 0.898) * 0.62, 0.3, 0.9, 0.8, -j * 51.4, 0, -20, "red_concrete");
        for (int j = 0; j < 4; j++) r.box(Math.cos(j * 1.57 + 0.4) * 0.3, 0.16, Math.sin(j * 1.57 + 0.4) * 0.3, 0.22, 0.9, 0.5, -j * 90 - 23, 0, 0, RED);
        k.strew(4, 0.35, "dead_rose|short_grass");
    }

    static void birdbath(Kit k) {
        k.disc(0, 0, 2.6, 0, STONE).col(0, 0, 1, 2, PILLAR);
        Model m = at(k, 0, 3, 0, 0, 1);
        for (int q = 0; q < 2; q++) m.box(0, 0.12, 0, 2, 0.24, 2, q * 45, 0, 0, STONE).box(0, 0.36, 0, 3, 0.3, 3, q * 45, 0, 0, STONE).box(0, 0.53, 0, 2.9, 0.06, 2.9, q * 45, 0, 0, "light_blue_concrete");
        m.hoop(0, 0.6, 0, 1.75, 0, 360, 12, 0.3, 0.34, WHITE);
        // One bird of stone on the rim, looking to see if anybody has filled it.
        Model b = m.part(1.2, 0.75, 0.9, 210, 0, 0, 1.5);
        b.box(0, 0.42, 0, 0.44, 0.44, 0.8, 0, -20, 0, WHITE).box(0, 0.78, 0.36, 0.34, 0.34, 0.36, WHITE).rod(0, 0.76, 0.5, 0, 0.7, 0.76, 0.1, GOLD).box(0, 0.34, -0.6, 0.26, 0.1, 0.6, 0, 16, 0, WHITE).rod(-0.1, 0, 0, -0.1, 0.24, 0, 0.06, GOLD).rod(0.1, 0, 0, 0.1, 0.24, 0, 0.06, GOLD);
        for (int s = -1; s <= 1; s += 2) b.box(s * 0.24, 0.46, -0.1, 0.08, 0.32, 0.7, 0, -20, 0, "light_gray_concrete");
        ivy(at(k, 0, 1, 0, 0, 1), 0, 0, 1.9, 0.6, 7);
        k.strew(4, 0.4, GREEN);
    }

    /** In the order of the work. The basket's for what never came up. */
    static void laidTools(Kit k) {
        k.box(-4, 0, -1, 4, 0, 2, STONE).box(-4, 1, -1, 4, 1, -1, BRICK).box(-4, 2, -1, 4, 2, -1, BRICK);
        Model m = new Model(k, 0, 1, 0.9, 0, -13, 0, 1);
        m.rod(-3.4, 0, 0, -3.4, 4.6, 0, 0.24, OAK).box(-3.4, 0.2, 0.1, 1.1, 1.3, 0.16, IRON).box(-3.4, 4.7, 0, 0.7, 0.24, 0.24, OAK);
        m.rod(-1.7, 0, 0, -1.7, 4.4, 0, 0.24, OAK).box(-1.7, 4.5, 0, 1.9, 0.24, 0.24, OAK);
        for (int j = 0; j < 6; j++) m.rod(-2.5 + j * 0.32, 4.5, 0, -2.5 + j * 0.32, 5.1, 0.24, 0.13, IRON);
        m.rod(0.1, 0, 0, 0.1, 4.6, 0, 0.24, OAK).box(0.1, 4.5, 0.35, 0.8, 0.16, 0.9, IRON);
        m.line(0.2, 0.2, IRON, 1.7, 2, 0, 2.3, 4.2, 0).line(0.2, 0.2, IRON, 2.3, 2, 0, 1.7, 4.2, 0).rod(1.7, 2, 0, 1.3, 0.3, 0, 0.26, OAK).rod(2.3, 2, 0, 2.7, 0.3, 0, 0.26, OAK);
        Model b = new Model(k, 3.2, 1.6, 1.5, 0, 62, 0, 1);
        for (int j = 0; j < 4; j++) b.hoop(0, 0.15 + j * 0.28, 0, 0.7 + j * 0.06, j * 15, j * 15 + 360, 9, 0.2, 0.28, j % 2 == 0 ? "hay_block" : OAK);
        b.box(0, 0.6, 0, 1, 0.2, 1, "podzol");
        k.barrel(-4, 3, -1).strew(5, 0.3, GREEN);
    }

    static void brokenCart(Kit k) {
        k.patch(0, 0, 4.6, 0, "coarse_dirt|podzol");
        Model m = new Model(k, 0, 2.6, 0, -58, 4, 16, 1);
        m.box(0, 0, 0, 2.6, 0.26, 5, WOOD).box(0, 0.7, -2.4, 2.6, 1.2, 0.2, WOOD);
        for (int s = -1; s <= 1; s += 2) {
            m.box(s * 1.3, 0.95, 0, 0.2, 0.24, 5, OAK).box(s * 1.3, 0.4, 0, 0.2, 0.34, 5, WOOD);
            for (int j = 0; j < 5; j++) m.rod(s * 1.3, 0, -2.2 + j * 1.1, s * 1.3, 1.1, -2.2 + j * 1.1, 0.18, OAK);
            m.rod(s * 0.9, 0, 2.5, s * 0.8, -1.1, 5, 0.24, OAK);
        }
        wheel(m.part(-1.75, -0.3, -0.4, 0, 0, 90, 1));
        // The other wheel's lying where it came off.
        wheel(new Model(k, 2.6, 1.3, 2.6, 20, 12, 0, 1));
        for (int j = 0; j < 14; j++) m.globe(-0.8 + j % 4 * 0.5, 0.5 + j / 8 * 0.45, -1.7 + j * 5 % 9 * 0.36, 0.72, j % 3 == 0 ? "magenta_wool" : WINE);
        for (int j = 0; j < 6; j++) k.loose(3 + j % 3 * 0.8, 1.25, -1 + j * 0.45, WINE, j * 30, 0, 0, 0.55, 0.5, 0.55);
        k.barrel(-4, 1, 1);
    }

    private static void wheel(Model w) {
        w.hoop(0, 0, 0, 1.45, 0, 360, 14, 0.26, 0.28, DARK).box(0, 0, 0, 0.5, 0.6, 0.5, IRON);
        for (int j = 0; j < 4; j++) w.box(0, 0, 0, 2.8, 0.18, 0.2, j * 45, 0, 0, OAK);
    }

    /** Set down in a row, by people who meant to come back for another. One's on its side. */
    static void cupWall(Kit k) {
        k.box(-4, 1, 0, 4, 1, 0, BRICK).box(-4, 2, 0, 4, 2, 0, BRICK).box(-4, 0, 0, 4, 0, 1, BRICK);
        for (int j = 0; j < 5; j++) {
            Model m = j == 3 ? new Model(k, 1.3, 3.55, 0, 20, 0, 90, 1) : at(k, -3.4 + j * 1.7, 3, 0, 0, 1);
            for (int q = 0; q < 2; q++) m.box(0, 0.08, 0, 0.8, 0.16, 0.8, q * 45, 0, 0, GOLD).box(0, 1.2, 0, 0.7, 0.24, 0.7, q * 45, 0, 0, GOLD).box(0, 1.6, 0, 1.05, 0.7, 1.05, q * 45, 0, 0, GOLD).box(0, 1.97, 0, 0.86, 0.06, 0.86, q * 45, 0, 0, j == 3 ? "yellow_terracotta" : WINE);
            m.rod(0, 0.1, 0, 0, 1.2, 0, 0.24, GOLD).globe(0, 0.65, 0, 0.4, GOLD);
        }
        // What was in it has run down the wall.
        Model s = at(k, 0, 1, 0.53, 0, 1);
        s.box(2.4, 1.2, 0, 0.4, 1.7, 0.06, WINE).box(2.75, 1.5, 0, 0.24, 1, 0.06, WINE).box(2.1, 1.6, 0, 0.2, 0.8, 0.06, WINE).box(2.4, 0.05, 0.4, 1.3, 0.06, 0.8, WINE);
        k.patch(0, 2, 3, 0, "podzol|coarse_dirt").strew(5, 0.25, GREEN);
    }

    static void crownedScarecrow(Kit k) {
        k.patch(0, 0, 5, 0, "coarse_dirt|podzol");
        Model m = new Model(k, 0, 1, 0, 14, 0, 5, 1);
        m.rod(0, 0, 0, 0, 5, 0, 0.3, OAK).rod(-3, 3.7, 0, 3, 3.9, 0, 0.26, OAK);
        // The king's own robe, and nothing in it but straw.
        m.box(0, 3.1, 0, 1.6, 1.9, 0.9, WINE).box(0, 1.7, 0, 2, 1.3, 1.1, WINE).box(0, 1.05, 0, 2.3, 0.3, 1.3, "white_wool").box(0, 2.6, 0.48, 0.4, 2.6, 0.08, "white_wool").box(0, 4.05, 0, 1.9, 0.34, 1.1, "white_wool");
        for (int s = -1; s <= 1; s += 2) {
            m.box(s * 1.6, 3.6, 0, 1.6, 0.8, 0.7, 0, 0, s * 8, WINE).box(s * 2.3, 3.3, 0, 0.5, 1.4, 0.76, WINE);
            for (int j = 0; j < 4; j++) m.rod(s * 2.6, 3.8, 0, s * 3.3, 3.5 + j * 0.2, (j - 1.5) * 0.24, 0.1, "hay_block");
        }
        m.box(0, 4.9, 0, 1.3, 1.3, 1.2, "hay_block").box(-0.3, 5, 0.62, 0.24, 0.24, 0.06, "black_concrete").box(0.3, 5, 0.62, 0.24, 0.24, 0.06, "black_concrete");
        for (int j = 0; j < 5; j++) m.box(-0.4 + j * 0.2, 4.6 + Math.abs(j - 2) * 0.07, 0.62, 0.14, 0.1, 0.06, "black_concrete");
        m.hoop(0, 5.6, 0, 0.78, 0, 360, 10, 0.2, 0.36, GOLD);
        for (int j = 0; j < 7; j++) m.box(Math.cos(j * 0.898) * 0.78, 5.95, Math.sin(j * 0.898) * 0.78, 0.26, 0.5, 0.26, GOLD);
        k.strew(5, 0.2, "dead_vine|");
    }

    static void spilledAmphora(Kit k) {
        k.patch(0, 0, 4, 0, MOSS);
        Model m = new Model(k, -3, 2.2, 1.6, 26, 0, 82, 1);
        double[] r = {0.4, 0.8, 1.1, 1.25, 1.25, 1.05, 0.7, 0.42, 0.42, 0.62};
        for (int j = 0; j < r.length; j++) for (int q = 0; q < 2; q++) m.box(0, j * 0.56, 0, r[j] * 1.84, 0.58 - q * 0.01, r[j] * 1.84, q * 45, 0, 0, j == 3 || j == 5 ? "black_terracotta" : "orange_terracotta");
        for (int s = -1; s <= 1; s += 2) m.line(0.28, 0.28, "orange_terracotta", s * 0.5, 4.7, 0, s * 1.4, 4.4, 0, s * 1.3, 3.2, 0);
        // Runners on the black band, going round.
        for (int j = 0; j < 4; j++) m.box(-0.75 + j * 0.5, 1.7, 1.17, 0.2, 0.4, 0.06, 0, 0, 20, "orange_terracotta");
        k.patch(4, 1, 2.6, 0, "purple_terracotta|podzol|purple_terracotta").loose(2.9, 1.3, 0.3, WINE, 10, 0, 0, 1.8, 0.4, 1).loose(4, 1.12, 0.8, WINE, 30, 0, 0, 2.4, 0.2, 1.9).set(5, 1, 0, "poppy").strew(5, 0.2, GREEN);
    }

    /** Laid for a hundred, and somebody came. */
    static void onePlace(Kit k) {
        for (int x = -4; x <= 4; x += 4) k.set(x, 1, 0, LOG);
        k.box(-5, 2, 0, 5, 2, 1, "laurelwood_slab[type=bottom]");
        Model m = at(k, 0, 2.5, 0.5, 0, 1);
        m.box(0, 0.05, 0, 2.6, 0.1, 2.1, "white_wool").box(0, -0.5, 1.05, 2.6, 1.1, 0.08, "white_wool");
        for (int q = 0; q < 2; q++) m.box(0, 0.15, 0.2, 1.1, 0.12, 1.1, q * 45, 0, 0, GOLD);
        m.box(0, 0.4, 0.2, 0.8, 0.4, 0.5, 30, 0, 0, "brown_terracotta");
        m.box(0.95, 0.2, -0.3, 0.44, 0.14, 0.44, GOLD).rod(0.95, 0.2, -0.3, 0.95, 0.8, -0.3, 0.15, GOLD).box(0.95, 1.05, -0.3, 0.6, 0.6, 0.6, GOLD).box(0.95, 1.36, -0.3, 0.46, 0.05, 0.46, WINE);
        m.box(-1, 0.6, -0.3, 0.2, 1, 0.2, "white_concrete").box(-1, 1.25, -0.3, 0.14, 0.3, 0.14, "shroomlight").box(-1, 0.15, -0.3, 0.5, 0.14, 0.5, GOLD);
        // One chair, pushed back.
        Model c = at(k, 0.6, 1, 3.4, 196, 1);
        // The other places have only a stool each.
        for (int j = 0; j < 4; j++) {
            Model s = at(k, j < 2 ? -4.4 + j * 1.9 : -1.1 + j * 1.75, 1, 2.1, j * 7, 1);
            s.box(0, 0.9, 0, 1, 0.2, 0.9, OAK);
            for (int q = 0; q < 4; q++) s.rod(q % 2 * 0.7 - 0.35, 0, q / 2 * 0.6 - 0.3, q % 2 * 0.5 - 0.25, 0.85, q / 2 * 0.4 - 0.2, 0.16, OAK);
        }
        c.box(0, 1.1, 0, 1.5, 0.26, 1.5, RED).box(0, 2.4, -0.66, 1.5, 2.4, 0.2, WOOD).box(0, 3.7, -0.66, 1.7, 0.3, 0.3, GOLD);
        for (int j = 0; j < 4; j++) c.rod(j % 2 * 1.2 - 0.6, 0, j / 2 * 1.2 - 0.6, j % 2 * 1.2 - 0.6, 1.1, j / 2 * 1.2 - 0.6, 0.24, WOOD);
        k.strew(6, 0.25, GREEN);
    }

    static void treadersBoots(Kit k) {
        k.disc(-1, -1, 3, 0, STONE).ring(-1, -1, 1.8, 3, 1, BRICK).disc(-1, -1, 1.7, 0, "purple_terracotta").disc(-1, -1, 1.7, 1, "purple_stained_glass");
        for (int s = 0; s < 2; s++) Model.boot(new Model(k, 2.2 + s * 1.2, 1, 2.4 - s * 0.5, 16 + s * 14, 0, 0, 2.2), WINE, DARK, 0.9);
        // Which way they went, after that.
        for (int j = 0; j < 5; j++) k.loose(0.4 + j * 0.42, 1.03, 4.2 + j % 2 * 0.5, WINE, 80, 0, 0, 0.34, 0.05, 0.8);
        k.strew(5, 0.2, GREEN);
    }

    static void panPipes(Kit k) {
        k.ball(0, 0, -0.6, 3, 2.2, 2, "travertine|moss_block");
        Model m = new Model(k, 0, 1.6, 1.6, 0, -16, -6, 1);
        for (int j = 0; j < 8; j++) {
            double x = -1.9 + j * 0.54, h = 4.8 - j * 0.42;
            for (int q = 0; q < 2; q++) m.box(x, 4.8 - h / 2, 0, 0.44, h, 0.44, q * 45, 0, 0, j % 2 == 0 ? "stripped_bamboo_block" : "bamboo_planks");
            m.box(x, 4.82, 0, 0.26, 0.06, 0.26, "black_concrete");
        }
        m.box(0, 4, 0.1, 4.5, 0.34, 0.7, RED).box(0, 2.9, 0.1, 4.5, 0.3, 0.7, 0, 0, 4, RED).rod(2.1, 4, 0.4, 2.8, 2.6, 0.6, 0.24, RED);
        k.strew(5, 0.3, GREEN);
    }

    /** He fell down laughing, about a thousand years ago. */
    static void stoneReveller(Kit k) {
        k.disc(0, 0, 4, 0, MOSS);
        Model m = at(k, -0.6, 1, 0, -14, 1);
        // On his back, propped on an elbow, with the cup up.
        m.box(0, 0.7, 0, 2, 1.2, 1.5, WHITE).box(-1.4, 1.2, 0, 1.5, 1.3, 1.6, 0, 0, 24, WHITE).box(-2.3, 2.2, 0, 1.1, 1.1, 1.1, 0, 0, 14, WHITE).box(0.2, 1.3, 0, 1.3, 0.5, 1.2, WHITE);
        m.line(0.6, 0.5, WHITE, 0.8, 0.6, 0.4, 2, 1.9, 0.6, 2.9, 0.3, 0.7).line(0.6, 0.5, WHITE, 0.8, 0.5, -0.4, 2.2, 0.4, -0.7, 3.5, 0.3, -0.9).box(3, 0.24, 0.9, 0.4, 0.4, 0.8, WHITE).box(3.7, 0.3, -0.9, 0.36, 0.7, 0.5, WHITE);
        m.line(0.44, 0.4, WHITE, -1.7, 1.6, -0.8, -2.4, 0.5, -1.2, -1.6, 0.2, -1.5).line(0.44, 0.4, WHITE, -1.4, 1.8, 0.8, -0.8, 2.7, 1.2, -0.6, 3.8, 1);
        m.box(-0.6, 4.2, 1, 0.9, 0.7, 0.9, 0, 0, 10, GOLD).box(-0.55, 4.6, 1, 0.7, 0.1, 0.7, 0, 0, 10, WINE);
        m.box(-2.55, 2.15, 0.56, 0.12, 0.16, 0.06, "black_concrete").box(-2.2, 2.3, 0.56, 0.12, 0.16, 0.06, "black_concrete").box(-2.2, 1.95, 0.56, 0.6, 0.34, 0.06, 0, 0, 20, "black_concrete");
        for (int j = 0; j < 9; j++) m.box(-2.5 + Math.cos(j * 0.698) * 0.66, 2.75, Math.sin(j * 0.698) * 0.66, 0.4, 0.36, 0.4, j * 40, 0, 0, j % 3 == 0 ? WINE : IVY);
        m.box(0.4, 1.4, 0.3, 1.9, 0.44, 1.7, 0, 0, -12, WINE);
        k.strew(5, 0.3, GREEN);
    }

    /** Nobody picked it. It isn't for want of looking. */
    static void lastBunch(Kit k) {
        k.patch(0, 0, 4, 0, "coarse_dirt|podzol").col(-3, 0, 1, 6, LOG).col(3, 0, 1, 6, LOG).box(-3, 7, 0, 3, 7, 0, "laurelwood_log[axis=x]");
        Model m = at(k, 0, 1, 0, 0, 1);
        m.line(0.4, 0.24, OAK, -2.6, 0, 0.7, -2.2, 2, 0.6, -2.7, 4, 0.7, -2, 5.8, 0.6, -0.4, 6, 0.4, 1.8, 6.1, 0.5).rod(0, 6, 0.3, 0, 5.1, 0.3, 0.2, OAK);
        // The rest were cut.
        for (int j = 0; j < 4; j++) m.rod(j < 2 ? -2 + j * 0.8 : j * 0.8 - 0.4, 6, 0.45, j < 2 ? -2 + j * 0.8 : j * 0.8 - 0.4, 5.3, 0.55, 0.15, OAK).box(j < 2 ? -2 + j * 0.8 : j * 0.8 - 0.4, 5.27, 0.55, 0.13, 0.06, 0.13, "stripped_oak_wood");
        // Grapes, as big as heads, coming to a point.
        int[] row = {5, 6, 5, 3, 1};
        for (int y = 0; y < 5; y++) for (int j = 0; j < row[y]; j++) {
            double a = j * 6.283 / row[y] + y, r = row[y] == 1 ? 0 : 0.26 + row[y] * 0.1;
            m.globe(Math.cos(a) * r, 4.8 - y * 0.72, 0.3 + Math.sin(a) * r, 0.86, (j + y) % 3 == 0 ? "magenta_wool" : WINE);
        }
        for (int j = 0; j < 6; j++) m.box(-1.8 + j * 0.75, 6 + j % 2 * 0.3, 0.8, 0.9, 0.8, 0.12, 0, -20, 45 + j * 13, j % 2 == 0 ? "lime_terracotta" : IVY);
        k.strew(5, 0.2, "dead_vine|");
    }

    static void spearHelmet(Kit k) {
        k.disc(0, 0, 3, 0, EARTH);
        Model m = new Model(k, 0, 1, 0, 0, 0, 5, 1);
        m.rod(0, 0, 0, 0, 5.6, 0, 0.3, OAK);
        Model h = m.part(0, 4.7, 0, 26, 0, 0, 1.5);
        for (int q = 0; q < 2; q++) h.box(0, 1.1, 0, 1.3, 0.9, 1.4, q * 45, 0, 0, COPPER).box(0, 1.6, 0, 0.9, 0.3, 0.95, q * 45, 0, 0, COPPER);
        h.box(0, 0.5, -0.4, 1.3, 0.8, 0.7, COPPER).box(0, 0.75, 0.74, 0.18, 0.7, 0.12, GOLD).box(0, 1.1, 0.72, 1.24, 0.14, 0.14, GOLD).box(0, 0.6, 0.55, 0.9, 0.7, 0.24, "black_concrete");
        for (int s = -1; s <= 1; s += 2) h.box(s * 0.52, 0.35, 0.45, 0.3, 1, 0.5, COPPER);
        for (int j = 0; j < 8; j++) {
            double a = Math.toRadians(20 + j * 24);
            h.box(0, 1.1 + Math.sin(a) * 1.1, Math.cos(a) * 1.05, 0.26, 0.7, 0.5, 0, 90 - Math.toDegrees(a), 0, RED);
        }
        // The cloak of whoever it was.
        m.box(0.7, 3, 0.1, 1.5, 2.6, 0.16, 0, 0, -4, RED).box(0.9, 1.6, 0.14, 1, 0.8, 0.14, 0, 0, 10, RED);
        k.strew(5, 0.3, DRY);
    }

    /** Whose they were, the tree doesn't say. */
    static void shieldTree(Kit k) {
        k.bar(0, 0, 0, 0, 7, 0, 0.7, "olive_log[axis=y]").bar(0, 6, 0, 3, 9, 1, 0, "olive_log[axis=y]").bar(0, 7, 0, -3, 10, -1, 0, "olive_log[axis=y]").bar(0, 3, 0, -3, 5, 0, 0, "olive_log[axis=y]").bar(0, 4, 0, 3, 6, 0, 0, "olive_log[axis=y]");
        String[] c = {RED, BRONZE, "blue_wool", GOLD, "white_wool"};
        double[][] p = {{0.1, 3.4, 1.3, 1.15}, {-2.6, 4.2, 0.9, 0.95}, {2.7, 4.9, 0.9, 0.95}, {-2.7, 9, 0.2, 0.8}, {2.9, 8.2, 1.7, 0.8}};
        for (int j = 0; j < 5; j++) {
            Model m = new Model(k, p[j][0], p[j][1], p[j][2], (j % 3 - 1) * 14, 90, 0, p[j][3]);
            for (int q = 0; q < 3; q++) m.box(0, 0, 0, 2.6, 0.2, 1.5, q * 60, 0, 0, c[j]);
            m.hoop(0, 0.06, 0, 1.34, 0, 360, 14, 0.24, 0.3, j == 3 ? BRONZE : COPPER).globe(0, 0.15, 0, 0.62, j == 3 ? RED : GOLD);
        }
        k.strew(6, 0.3, DRY);
    }

    static void chariotWheel(Kit k) {
        k.disc(0, 0, 3.4, 0, EARTH);
        Model m = new Model(k, 0, 3.6, 0, 16, 78, 0, 1);
        m.hoop(0, 0, 0, 2.6, 0, 360, 18, 0.44, 0.44, BRONZE).hoop(0, 0, 0, 2.3, 0, 360, 18, 0.24, 0.3, GOLD);
        for (int j = 0; j < 3; j++) m.box(0, 0, 0, 4.8, 0.24, 0.28, j * 60 + 10, 0, 0, OAK);
        for (int q = 0; q < 2; q++) m.box(0, 0, 0, 1, 0.8, 1, q * 45, 0, 0, BRONZE);
        m.globe(0, 0.5, 0, 0.7, GOLD);
        // What it leaned on, and a scythe off the axle.
        k.ball(0, 0, -2, 2, 2, 1, "travertine|dry_moss").loose(2.9, 1.3, 2, IRON, 40, 80, 0, 0.4, 3, 0.1).strew(5, 0.3, DRY);
    }

    /** All in step, and one short. */
    static void bootRow(Kit k) {
        k.box(-6, 0, -1, 6, 0, 1, STONE);
        for (int j = 0; j < 6; j++) for (int s = 0; s < 2; s++) {
            double x = -5.2 + j * 2 + s * 0.72;
            if (j == 3 && s == 1) {
                at(k, x, 1.02, -0.2, 0, 1).box(0, 0, 0.3, 0.6, 0.04, 1, "mud").box(0, 0, -0.5, 0.5, 0.04, 0.44, "mud");
                continue;
            }
            Model.boot(j == 4 && s == 0 ? new Model(k, x, 1.3, 0.2, 10, 0, -84, 1.7) : at(k, x, 1, s == 0 ? 0.35 : -0.25, 0, 1.7), j == 1 ? RED : "brown_wool", DARK, 0.95);
        }
        k.strew(6, 0.2, "short_dry_grass");
    }

    /** An army stood round this. */
    static void bareStandard(Kit k) {
        k.disc(0, 0, 2.6, 0, STONE).ball(0, 1, 0, 1.4, 0.8, 1.4, BRICK);
        Model m = new Model(k, 0, 1, 0, 10, 0, 4, 1);
        m.rod(0, 0, 0, 0, 9, 0, 0.34, OAK).rod(-2, 7.4, 0, 2, 7.4, 0, 0.26, BRONZE).globe(-2, 7.4, 0, 0.44, GOLD).globe(2, 7.4, 0, 0.44, GOLD);
        // An eagle, with its wings up, over a wreath.
        m.part(0, 8.4, 0.24, 0, 90, 0, 1).hoop(0, 0, 0, 0.62, 0, 360, 10, 0.24, 0.24, IVY);
        m.box(0, 9.9, 0, 0.7, 1.3, 0.6, GOLD).box(0, 10.8, 0.14, 0.46, 0.5, 0.5, GOLD).rod(0, 10.75, 0.35, 0, 10.6, 0.7, 0.16, "orange_concrete");
        for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 5; j++) m.blade(s * 0.3, 10.2 - j * 0.15, -0.1, s * (1.3 + j * 0.24), 12 - j * 0.6, -0.2, 0.36, 0.12, 0, GOLD);
        // The rags that are left of the flag.
        double[] rag = {2.6, 1.2, 3.4, 0.6, 1.9};
        for (int j = 0; j < 5; j++) m.box(-1.5 + j * 0.62, 7.3 - rag[j] / 2, 0, 0.6, rag[j], 0.09, RED);
        k.strew(5, 0.3, DRY);
    }

    static void wreathPile(Kit k) {
        k.disc(0, 0, 4, 0, STONE);
        for (int j = 0; j < 6; j++) laurel(new Model(k, Math.cos(j * 2.4) * (1.5 - j * 0.2), 1.2 + j * 0.36, Math.sin(j * 2.4) * (1.3 - j * 0.2), j * 70, 6 - j * 5 % 13, j * 7 % 15 - 7, 1.35), j % 3 == 1 ? "brown_terracotta" : j % 3 == 2 ? "lime_terracotta" : IVY, j % 2 == 0 ? RED : null);
        // One has been leaned up against the rest, and it's a gold one.
        laurel(new Model(k, 0.4, 2.8, 2.1, 8, 68, 0, 1.55), GOLD, "white_wool");
        k.strew(5, 0.2, "short_dry_grass");
    }

    static void swordCross(Kit k) {
        k.ball(0, 0, 0, 3, 1.7, 2.2, "travertine|dry_moss|coarse_dirt");
        Model m = new Model(k, 0, 1.4, 0, 8, 0, 4, 1);
        Model.sword(m.part(0, 0, 0, 0, 0, 0, 7.5), IRON, GOLD, RED);
        laurel(m.part(0, 5.1, 0.4, 0, 90, 0, 1.2), IVY, "white_wool");
        for (int j = 0; j < 7; j++) k.loose(-2.4 + j * 0.8, 1.4, 2.2 + j % 2 * 0.4, "travertine", j * 40, j * 9, 0, 0.7, 0.6, 0.6);
        k.strew(4, 0.3, "short_dry_grass|dead_rose");
    }

    /** It's still got its harness on. */
    static void boneHorse(Kit k) {
        k.disc(0, 0, 4, 0, EARTH);
        Model m = at(k, 0.6, 1, 0, -62, 1);
        m.line(0.44, 0.44, BONE, 0, 4, -2.2, 0, 3.8, -0.8, 0, 3.9, 0.8, 0, 4.2, 1.9).line(0.4, 0.36, BONE, 0, 4.2, 1.9, 0, 5.2, 2.8, 0, 6.2, 3.3).line(0.24, 0.14, BONE, 0, 4, -2.2, 0, 3.6, -3, 0, 2.4, -3.3);
        for (int j = 0; j < 6; j++) for (int s = -1; s <= 1; s += 2) m.line(0.2, 0.16, BONE, 0, 3.8, -0.9 + j * 0.5, s * 0.9, 3.4, -0.9 + j * 0.5, s * 0.85, 2.4, -0.8 + j * 0.5, s * 0.25, 2, -0.7 + j * 0.5);
        for (int s = -1; s <= 1; s += 2) {
            m.box(s * 0.4, 3.9, 1.8, 0.5, 0.9, 0.7, BONE).box(s * 0.4, 3.9, -2, 0.5, 0.8, 0.8, BONE);
            m.line(0.34, 0.24, BONE, s * 0.55, 3.6, 1.8, s * 0.55, 2, 2, s * 0.55, 1.2, 1.7, s * 0.55, 0.2, 1.9).line(0.34, 0.24, BONE, s * 0.55, 3.6, -2, s * 0.55, 2.2, -1.6, s * 0.55, 1.3, -2.3, s * 0.55, 0.2, -2.1);
            m.box(s * 0.55, 0.16, 2, 0.4, 0.32, 0.5, DARK).box(s * 0.55, 0.16, -2, 0.4, 0.32, 0.5, DARK);
        }
        m.box(0, 6.4, 3.7, 0.8, 0.9, 1, 0, 34, 0, BONE).box(0, 5.8, 4.6, 0.56, 0.56, 1.4, 0, 34, 0, BONE).box(0, 5.4, 4.4, 0.44, 0.2, 1.4, 0, 40, 0, BONE);
        for (int s = -1; s <= 1; s += 2) m.box(s * 0.42, 6.4, 3.8, 0.06, 0.3, 0.3, "black_concrete").rod(s * 0.36, 5.7, 4.8, s * 0.3, 4.4, 2.2, 0.12, RED);
        m.box(0, 5.8, 4.65, 0.66, 0.66, 0.2, 0, 34, 0, RED).box(0, 3.9, 0.5, 1.9, 0.24, 0.5, RED).box(0, 4.1, 0, 1, 0.2, 1.4, RED).rod(0, 6.9, 3.4, 0, 8.1, 3.1, 0.34, RED);
        k.strew(5, 0.3, DRY);
    }

    static void drum(Kit k) {
        k.disc(0, 0, 3, 0, STONE).set(0, 1, 0, "stripped_oak_wood");
        Model m = at(k, 0, 1, 0, 12, 1);
        for (int q = 0; q < 3; q++) m.box(0, 1.4, 0, 3.1, 2.6, 1.8, q * 60, 0, 0, RED).box(0, 0.2, 0, 3.3, 0.36, 1.9, q * 60, 0, 0, GOLD).box(0, 2.7, 0, 3.3, 0.36, 1.9, q * 60, 0, 0, GOLD).box(0, 2.92, 0, 3, 0.1, 1.73, q * 60, 0, 0, "white_wool");
        for (int j = 0; j < 12; j++) m.rod(Math.cos(j * 0.5236) * 1.66, j % 2 == 0 ? 0.4 : 2.5, Math.sin(j * 0.5236) * 1.66, Math.cos(j * 0.5236 + 0.5236) * 1.66, j % 2 == 0 ? 2.5 : 0.4, Math.sin(j * 0.5236 + 0.5236) * 1.66, 0.13, "white_wool");
        // The sticks: one on it, and one put through it.
        m.rod(-1.2, 3.1, 0.7, 0.6, 3.15, 1, 0.2, OAK).globe(-1.3, 3.15, 0.7, 0.5, "white_wool").box(0.5, 2.98, -0.4, 0.8, 0.04, 0.6, 20, 0, 0, "black_concrete").rod(0.5, 2.6, -0.4, 1, 4.9, -0.7, 0.2, OAK).globe(1, 5, -0.7, 0.5, "white_wool");
        k.strew(4, 0.3, "short_dry_grass");
    }
}
