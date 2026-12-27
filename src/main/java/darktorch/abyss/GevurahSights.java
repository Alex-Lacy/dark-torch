package darktorch.abyss;

/** Those of Gevurah's finds that are one thing by itself on an island: iron, bone and gold, on ground that is all red and black. First drafts by Opus: they need Astra's review. */
final class GevurahSights {
    private GevurahSights() {}

    private static final String BRICK = "wrathstone_bricks", STONE = "wrathstone", POLISHED = "polished_wrathstone", LOG = "stripped_emberwood_log[axis=y]", WOOD = "emberwood_planks", IRON = "iron_block", GOLD = "gold_block", BONE = "bone_block[axis=y]", DARK = "polished_blackstone", OAK = "stripped_oak_wood", WHITE = "white_wool", HOT = "shroomlight",
            ASHES = "pale_ash[layers=2]|pale_ash[layers=3]|cinders|", GLOW = "minecraft:light[level=12]";

    /** Somebody was meant to be tied to it. The ropes are cut. */
    static void stake(Kit k) {
        k.disc(0, 0, 5, 0, "blackstone").col(0, 0, 1, 9, LOG).set(0, 10, 0, "emberwood_fence");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        for (int j = 0; j < 14; j++) {
            double a = j * 0.449, r = 3 - j % 2 * 0.5;
            m.rod(Math.cos(a) * r, 0.1, Math.sin(a) * r, Math.cos(a + 0.3) * 0.7, 2.2 + j % 3 * 0.5, Math.sin(a + 0.3) * 0.7, 0.4, j % 3 == 0 ? "birch_log[axis=y]" : j % 3 == 1 ? "dark_oak_log[axis=y]" : OAK);
        }
        for (int j = 0; j < 4; j++) m.hoop(0, 5.6 + j * 0.3, 0, 0.75, j * 40, j * 40 + 320, 8, 0.2, 0.24, "white_terracotta");
        m.line(0.2, 0.2, "white_terracotta", 0.75, 5.7, 0.2, 1.3, 4.9, 0.5, 1.2, 3.8, 0.7, 1.5, 3, 0.6).line(0.2, 0.2, "white_terracotta", -0.7, 6.2, 0.3, -1.4, 5.4, 0.6, -1.3, 4.2, 0.8);
        for (int j = 0; j < 5; j++) m.box(Math.cos(j * 1.3) * 1.6, 0.6, Math.sin(j * 1.3) * 1.6, 0.6, 0.5, 0.6, j * 20, 0, 0, "magma_block");
        k.ring(0, 0, 3.4, 5, 1, ASHES).set(0, 4, 2, GLOW);
        // A torch that was brought, and dropped.
        k.loose(3.6, 1.3, 2.6, OAK, 50, 0, 80, 0.3, 2.4, 0.3).loose(4.4, 1.4, 3.5, "coal_block", 50, 0, 80, 0.5, 0.7, 0.5);
    }

    /** By its horns. There is nobody here with a knife, and nothing to lay it on. */
    static void caughtRam(Kit k) {
        k.patch(0, 0, 5, 0, "blackstone|wrath_grit");
        Model m = new Model(k, 0, 1, -2.6, 0, 0, 0, 1);
        // The thicket: arcs of thorn, taller than you.
        for (int j = 0; j < 11; j++) {
            double x = -4 + j * 0.8, bend = j % 2 == 0 ? 1.6 : -1.4, up = 4 + j * 5 % 4 * 0.8, z = j % 3 * 0.8 - 1;
            m.line(0.42, 0.2, j % 3 == 0 ? "crimson_hyphae" : "stripped_crimson_hyphae", x, 0, z, x + bend * 0.7, up * 0.55, z + 0.3, x + bend * 1.6, up * 0.9, z + 0.8, x + bend * 2.6, up * 0.7, z + 1.4);
            for (int q = 0; q < 3; q++) m.rod(x + bend * (0.4 + q * 0.5), up * (0.35 + q * 0.24), z + 0.3 * q, x + bend * (0.4 + q * 0.5) + (q % 2 * 2 - 1) * 0.6, up * (0.35 + q * 0.24) + 0.5, z + 0.3 * q + 0.2, 0.13, BONE);
        }
        k.mob(0, 1, 1, "darktorch:ash_ram").set(0, 4, 2, GLOW);
    }

    /** Left on too long, by about a hundred years. */
    static void meltedPot(Kit k) {
        k.patch(0, 0, 4.6, 0, "blackstone|magma_block|blackstone").disc(0, 0, 1.6, 0, "magma_block");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        for (int q = 0; q < 2; q++) m.box(0, 1.9, 0, 4.2, 1.7, 4.2, q * 45, 0, 0, DARK).box(0.1, 0.9, 0, 3.4, 0.7, 3.4, q * 45, 0, 0, DARK).box(0, 3, 0, 3.6 - q * 0.02, 0.7, 3.6 - q * 0.02, q * 45 + 6, 0, 3, DARK);
        m.hoop(0, 3.5, 0, 2, 0, 250, 11, 0.44, 0.44, IRON).box(0, 3.36, 0, 3, 0.2, 3, HOT);
        // One side of it has run down over itself on to the ground.
        m.line(1.3, 0.7, DARK, 1.5, 3.1, 1.3, 2.3, 2, 2, 2.6, 0.8, 2.4, 3.2, 0.25, 3.2, 4.2, 0.12, 3.8).line(0.6, 0.4, HOT, 1.5, 3.5, 1.3, 2.4, 2.4, 2.2, 2.9, 0.9, 2.8, 3.4, 0.45, 3.4, 4.6, 0.2, 4);
        for (int j = 0; j < 3; j++) m.rod(Math.cos(j * 2.09 + 2.6) * 1.5, 0.7, Math.sin(j * 2.09 + 2.6) * 1.5, Math.cos(j * 2.09 + 2.6) * 2.1, 0, Math.sin(j * 2.09 + 2.6) * 2.1, 0.5, DARK);
        for (int side = -1; side <= 1; side += 2) m.rod(side * 2.2, 2.2, -0.5, side * 2.9, 2.3, -0.5, 0.3, IRON).rod(side * 2.9, 2.3, -0.5, side * 2.7, 3.2, -0.5, 0.3, IRON);
        m.rod(-0.6, 3.2, -0.4, -2.2, 6.8, -1.2, 0.24, OAK).box(-2.3, 7, -1.25, 0.7, 0.5, 0.4, OAK);
        k.set(0, 5, 0, "minecraft:light[level=13]");
    }

    /** It went in while it was still running, and then it stopped running. */
    static void flowSword(Kit k) {
        k.bar(-8, 0, -4, 0, 1, 0, 2.3, "blackstone|basalt|magma_block").bar(0, 1, 0, 6, 0, 5, 1.8, "blackstone|basalt").ball(0, 1, 0, 2.6, 1.8, 2.6, "blackstone|blackstone|magma_block");
        Model.sword(new Model(k, 0.3, 0.8, 0, 14, 0, 14, 11), IRON, GOLD, "red_wool");
        k.set(0, 4, 2, GLOW);
    }

    /** It's as long as the island. Whatever it was got out by the mouth. */
    static void shedSkin(Kit k) {
        k.patch(0, 0, 6, 0, "blackstone|wrath_grit");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        int n = 30;
        double px = 0, py = 0, pz = 0;
        for (int j = 0; j <= n; j++) {
            // Three bends of it on the ground, and then up, with the head hanging over.
            double t = j / (double) n, up = Math.max(0, t - 0.76) / 0.24, x = -6.2 + t * 11, z = Math.sin(t * 9.4) * 3.2 * (1 - up * 0.6), r = 0.24 + 1.05 * Math.pow(Math.min(1, t / 0.5), 0.8), y = r * 0.6 + 4.2 * Math.sin(up * 1.57);
            if (j > 0) {
                m.blade(px, py, pz, x, y, z, r * 1.3, r * 1.1, 0, j % 4 < 2 ? "white_terracotta" : "orange_terracotta").blade(px, py + 0.06, pz, x, y + 0.06, z, r * 0.8, r * 1.3, 0, j % 2 == 0 ? BONE : "white_terracotta");
            }
            px = x;
            py = y;
            pz = z;
        }
        // The head, open as far as it goes, and dark inside.
        Model h = new Model(k, px, 1 + py, pz, 58, 14, 0, 1);
        h.box(0, 0.6, 0.9, 2, 0.6, 2.7, 0, -20, 0, "white_terracotta").box(0, 0.95, 0.4, 1.4, 0.4, 1.4, 0, -20, 0, "orange_terracotta").box(0, -0.6, 0.8, 1.8, 0.4, 2.5, 0, 24, 0, "white_terracotta").box(0, 0, 0.3, 1.5, 1, 1, "black_concrete");
        for (int s = -1; s <= 1; s += 2) h.rod(s * 0.65, 0.9, 1.9, s * 0.6, -0.1, 2.05, 0.2, BONE).box(s * 1.02, 0.85, 1, 0.08, 0.36, 0.5, "black_concrete");
    }

    /** Whatever is on the other end is still pulling. */
    static void ventChain(Kit k) {
        k.ring(0, 0, 2.5, 4.4, 1, "blackstone|basalt").ring(0, 0, 2.5, 3.4, 2, "blackstone|basalt||");
        for (int y = 0; y > -6; y--) k.disc(0, 0, 2.45, y, y == -5 ? "lava" : "air");
        for (int side = -1; side <= 1; side += 2) k.box(side * 5, 0, -1, side * 5, 0, 1, BRICK).col(side * 5, 0, 1, 7, LOG).set(side * 5, 1, 1, "wrathstone_brick_stairs[facing=north]").set(side * 5, 1, -1, "wrathstone_brick_stairs[facing=south]");
        k.box(-5, 8, 0, 5, 8, 0, "stripped_emberwood_log[axis=x]");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        // It goes over the beam, and tight down the hole.
        for (int side = -1; side <= 1; side += 2) m.hoop(side * 0.7, 7.5, 0, 0.01, 0, 360, 3, 1.4, 0.4, IRON);
        Model.chain(m, 1.15, IRON, null, 0, 0, 7.2, 0, 0, -5, 0);
        Model.chain(m, 1.15, IRON, null, 0, 0, 7.8, 0.6, 1.4, 5.4, 1.6, 3.6, 1.4, 3.8, 6, 0.6, 5.4);
        k.set(0, 3, 0, "minecraft:light[level=13]");
    }

    /** Open. The lock is on the ground. */
    static void openPillory(Kit k) {
        k.box(-4, 0, -3, 4, 0, 3, BRICK).box(-4, 1, -2, 4, 1, 2, WOOD).box(-3, 1, 3, 3, 1, 3, "emberwood_stairs[facing=north]").set(0, 2, 0, "pillory");
        Model m = new Model(k, 0, 2, -0.9, 0, 0, 0, 1);
        for (int side = -1; side <= 1; side += 2) m.box(side * 2.9, 2.6, 0, 0.6, 5.2, 0.6, LOG).box(side * 2.9, 0.2, 0, 0.8, 0.4, 2, LOG);
        // The upper board has been thrown right up on its hinge.
        m.box(0, 2.7, 0, 5.4, 1.2, 0.4, OAK);
        Model up = m.part(-2.6, 3.4, 0, 0, 0, -38, 1);
        up.box(2.7, 0.6, 0, 5.4, 1.2, 0.4, OAK).box(0.2, 0.2, 0, 0.8, 0.7, 0.5, IRON).box(5, 0.5, 0, 0.6, 1.3, 0.48, IRON);
        double[][] hole = {{-1.6, 0.6}, {0, 1}, {1.6, 0.6}};
        for (double[] h : hole) {
            m.box(h[0], 3.3 - h[1] / 4, 0, h[1], h[1] / 2, 0.44, "black_concrete");
            up.box(h[0] + 2.7, h[1] / 4, 0, h[1], h[1] / 2, 0.44, "black_concrete");
        }
        k.loose(2.4, 2.3, 1.4, GOLD, 30, 0, 0, 0.9, 0.5, 0.8).loose(2.9, 2.2, 1.8, IRON, 30, 0, 0, 0.2, 0.2, 0.9).set(-4, 2, 2, "red_candle[candles=3,lit=true]").set(0, 5, 3, GLOW);
    }

    /** One of its bars is bent out, by about the width of a thin man. */
    static void ajarCage(Kit k) {
        k.disc(0, 0, 4, 0, STONE).box(-5, 0, -1, -4, 0, 1, BRICK).box(-5, 1, -1, -4, 1, 1, BRICK).box(-5, 2, 0, -5, 11, 0, LOG).box(-5, 12, 0, 0, 12, 0, "stripped_emberwood_log[axis=x]");
        new Model(k, -5, 9, 0, 0, 0, 0, 1).rod(0, 0, 0, 3, 3, 0, 0.5, LOG);
        Model m = new Model(k, 0, 3, 0, 0, 0, 4, 1);
        Model.chain(m, 0.7, IRON, null, 0, 0, 8.9, 0, 0, 6.7, 0);
        m.box(0, 0, 0, 3, 0.3, 3, DARK).box(0, 0, 0, 3, 0.296, 3, 45, 0, 0, DARK).hoop(0, 2.4, 0, 1.6, 0, 360, 12, 0.2, 0.24, IRON).hoop(0, 4.6, 0, 1.6, 0, 360, 12, 0.2, 0.3, IRON);
        for (int j = 0; j < 12; j++) {
            double a = j * Math.PI / 6, x = Math.cos(a) * 1.6, z = Math.sin(a) * 1.6;
            if (j == 2) m.rod(x, 0, z, x * 1.6, 1.4, z * 1.5, 0.17, IRON);
            else if (j == 3) m.rod(x, 4.6, z, x + 0.7, 3.4, z * 1.6, 0.17, IRON);
            else m.rod(x, 0, z, x, 4.6, z, 0.17, IRON);
            m.rod(x, 4.6, z, 0, 6.3, 0, 0.17, IRON);
        }
        m.box(0, 6.4, 0, 0.7, 0.6, 0.7, DARK).box(-0.5, 0.4, -0.4, 1.4, 0.5, 1.4, "hay_block");
        k.show(0.4, 3.6, 0.4, "skeleton_skull", 20, 0, 0, 1).loose(2, 1.15, 2, WHITE, 30, 0, 0, 1.3, 0.14, 0.7).set(0, 5, 2, GLOW);
    }

    /** One is in the stone. The other's stone is empty. */
    static void twoSwords(Kit k) {
        k.disc(0, 0, 6, 0, "wrath_grit").ball(-3, 1, 0, 2.4, 1.9, 2.1, "blackstone|blackstone|basalt").ball(3, 1, 0, 2.4, 1.9, 2.1, "blackstone|blackstone|basalt");
        Model.sword(new Model(k, -3, 1.6, 0.2, 6, 0, -4, 8), IRON, GOLD, "blue_wool");
        // A slot, and a light a long way down it.
        k.loose(3, 3.03, 0, "black_concrete", 6, 0, 0, 1.3, 0.12, 0.5).loose(3, 3.05, 0, HOT, 6, 0, 0, 0.9, 0.12, 0.2).set(3, 4, 0, GLOW).set(0, 4, 2, GLOW);
        k.loose(5, 1.15, 2.4, "blue_wool", 40, 0, 0, 0.5, 0.16, 1.8);
    }

    /** A round shield two measures across, its face to you: paint, rim, boss, and a stroke through it. */
    private static void shield(Model m, String paint, String rim, String mark, boolean split) {
        for (int q = 0; q < 4; q++) m.box(0, 0, q * 0.003, 1.9, 0.8, 0.14, 0, 0, q * 45, paint);
        m.part(0, 0, 0.02, 0, 90, 0, 1).hoop(0, 0, 0, 0.97, 0, split ? 300 : 360, 14, 0.14, 0.22, rim);
        m.box(0, 0, 0.1, 1.7, 0.26, 0.08, mark).box(0, 0, 0.1, 0.26, 1.7, 0.08, mark).globe(0, 0, 0.12, 0.46, rim);
        if (split) m.box(0.42, 0.5, 0.12, 0.2, 1.3, 0.12, 0, 0, 38, "black_concrete");
    }

    /** Thrown down in a heap, from both sides. */
    static void splitShields(Kit k) {
        k.patch(0, 0, 4.6, 0, "blackstone|wrath_grit").ball(0, 0, 0, 2.6, 1.6, 2.4, "blackstone");
        String[][] c = {{"blue_wool", GOLD, WHITE}, {"red_wool", IRON, GOLD}, {WHITE, IRON, "red_wool"}, {"yellow_wool", IRON, "black_wool"}, {"blue_wool", IRON, "yellow_wool"}, {"red_wool", GOLD, WHITE}, {"green_wool", IRON, WHITE}};
        for (int j = 0; j < 7; j++) {
            double a = Math.toRadians(j * 51.4 + 14), r = j == 0 ? 0 : 2.4;
            shield(new Model(k, j == 0 ? 0 : Math.sin(a) * r, j == 0 ? 3.7 : 1.9 + j % 2 * 0.5, j == 0 ? 0.2 : Math.cos(a) * r, j == 0 ? 10 : Math.toDegrees(a), j == 0 ? -16 : -34, j * 23, j == 0 ? 1.7 : 1.45), c[j][0], c[j][1], c[j][2], j % 2 == 0);
        }
        Model.sword(new Model(k, 3.6, 0.7, 2.4, 40, 0, 20, 4.6), IRON, DARK, "brown_wool");
        k.set(0, 5, 2, GLOW);
    }

    /** One great helm, with its face to you. */
    private static void helm(Model m, String metal, String crest) {
        for (int q = 0; q < 2; q++) m.box(0, 0.5, 0, 1.2, 1.1, 1.2, q * 45, 0, 0, metal).box(0, 1.16, 0, 0.96, 0.3, 0.96, q * 45, 0, 0, metal);
        m.box(0, 0.62, 0.72, 0.5, 0.14, 0.14, "black_concrete").box(-0.42, 0.62, 0.6, 0.44, 0.14, 0.14, -40, 0, 0, "black_concrete").box(0.42, 0.62, 0.6, 0.44, 0.14, 0.14, 40, 0, 0, "black_concrete").box(0, 0.5, 0.72, 0.14, 1, 0.12, GOLD);
        if (crest != null) for (int j = 0; j < 4; j++) m.box(0, 1.5 + (j == 0 || j == 3 ? -0.1 : 0.1), 0.5 - j * 0.36, 0.2, 0.7, 0.4, crest);
    }

    /** Whose they were is under each. */
    static void helmetRow(Kit k) {
        k.box(-7, 0, -1, 7, 0, 3, "wrath_grit");
        String[] crest = {"red_wool", null, "blue_wool", null, "yellow_wool"}, metal = {IRON, GOLD, IRON, DARK, IRON};
        for (int j = 0; j < 5; j++) {
            double lean = j * 37 % 13 - 6, x = -6 + j * 3;
            Model m = new Model(k, x, 1, 0, 0, 0, lean, 1);
            m.rod(0, 0, 0, 0, 3.6, 0, 0.3, OAK).rod(-0.8, 2.7, 0, 0.8, 2.7, 0, 0.26, OAK);
            helm(m.part(0, 3, 0, j * 23 % 17 - 8, 0, 0, 1.3), metal[j], crest[j]);
            k.ball(x, 0.4, 2, 1, 0.8, 1.8, "blackstone|wrath_grit");
        }
        k.set(-3, 3, 2, GLOW).set(3, 3, 2, GLOW);
    }

    /** It takes two to lift, and one to blow. */
    static void ramHorn(Kit k) {
        k.disc(0, 0, 3.6, 0, POLISHED).box(-1, 1, -1, 1, 1, 1, BRICK).set(0, 2, 0, "chiseled_wrathstone");
        Model m = new Model(k, 0, 5.6, 0, 0, 0, 0, 1);
        // A turn and a half, that opens as it goes out.
        double px = 0, py = 0, pz = 0;
        for (int j = 0; j <= 20; j++) {
            double a = Math.toRadians(200 - j * 24), r = 0.7 + j * 0.115, x = Math.cos(a) * r, y = Math.sin(a) * r, z = -0.8 + j * 0.08, thick = 0.3 + j * 0.062;
            if (j > 0) m.rod(px, py, pz, x, y, z, thick, j == 1 || j == 14 || j == 20 ? GOLD : j % 2 == 0 ? BONE : "white_terracotta");
            px = x;
            py = y;
            pz = z;
        }
        m.rod(-1.2, -0.4, -0.4, 1.8, -0.4, 0.4, 0.1, "red_wool").rod(-0.7, -2.4, 0, 0, -1.2, 0, 0.4, IRON).rod(0.7, -2.4, 0, 0, -1.2, 0, 0.4, IRON);
        k.set(-2, 1, 2, "red_candle[candles=3,lit=true]").set(0, 5, 3, GLOW);
    }

    /** Too high to climb up to, and nobody in it. */
    static void judgesSeat(Kit k) {
        k.box(-4, 0, -3, 4, 0, 5, POLISHED).box(-4, 1, -3, 4, 1, 1, BRICK).box(-3, 2, -3, 3, 2, 0, BRICK).box(-2, 3, -3, 2, 3, -1, BRICK).box(-4, 1, 2, 4, 1, 2, "wrathstone_brick_stairs[facing=north]").box(-3, 2, 1, 3, 2, 1, "wrathstone_brick_stairs[facing=north]").box(-2, 3, 0, 2, 3, 0, "wrathstone_brick_stairs[facing=north]");
        k.box(-2, 4, -3, 2, 9, -3, "blackstone").box(-1, 10, -3, 1, 10, -3, "blackstone").set(0, 11, -3, "chiseled_wrathstone").set(0, 4, -2, "wrathstone_brick_stairs[facing=north]");
        Model m = new Model(k, 0, 4, -2, 0, 0, 0, 1);
        m.box(0, 3, -0.42, 2.2, 3.6, 0.14, "red_wool").box(0, 1.1, 0, 1.5, 0.16, 0.9, "red_wool");
        for (int side = -1; side <= 1; side += 2) m.box(side * 1.35, 1, 0.2, 0.6, 2, 1.7, "blackstone").box(side * 1.35, 2.1, 0.2, 0.7, 0.24, 1.9, GOLD).globe(side * 2.1, 6.4, -1, 0.9, GOLD);
        // Over his head, the scales; to his hand, the hammer.
        Model.scales(m.part(0, 4.1, 0.05, 0, 0, 0, 0.36), 4, 0, GOLD, GOLD);
        Model g = new Model(k, 3.2, 3, 0.4, 24, 0, 0, 1);
        g.box(0, 0.24, 0, 1.6, 0.48, 1.6, OAK).rod(-0.9, 1, 0, 0.9, 1, 0, 0.8, "dark_oak_wood").box(-0.6, 1, 0, 0.14, 0.9, 0.9, GOLD).box(0.6, 1, 0, 0.14, 0.9, 0.9, GOLD).rod(0, 1, 0, 0.2, 1.3, 2.4, 0.24, "dark_oak_wood");
        k.set(3, 2, 0, BRICK).set(0, 6, 1, GLOW);
    }

    /** They both let go. */
    static void duelGround(Kit k) {
        k.disc(0, 0, 7, 0, "wrath_grit").ring(0, 0, 6.3, 7.3, 1, "wrathstone_slab").disc(0, 0, 3, 0, "blackstone");
        Model.sword(new Model(k, 2.1, 0.6, 0, 0, 0, -33, 7.6), IRON, GOLD, "red_wool");
        Model.sword(new Model(k, -2.1, 0.6, 0.4, 0, 0, 33, 7.6), IRON, DARK, "blue_wool");
        for (int side = -1; side <= 1; side += 2) {
            // A glove by each side of the ring, taken off and thrown down.
            Model g = new Model(k, side * 4.6, 1.2, 1.6, side * 60, 84, 0, 1);
            g.box(0, 0.2, 0, 0.9, 1.2, 0.4, side < 0 ? "red_wool" : "blue_wool").box(0, -0.7, 0, 1.2, 0.7, 0.5, WHITE);
            for (int j = 0; j < 4; j++) g.box(-0.33 + j * 0.22, 1.1, 0, 0.18, 0.8, 0.3, side < 0 ? "red_wool" : "blue_wool");
        }
        k.set(0, 5, 2, GLOW).patch(4, -2, 1.3, 0, "red_concrete_powder");
    }

    /** Worn to a waist, at about the height of somebody's wrists. */
    static void whippingPost(Kit k) {
        k.disc(0, 0, 4.6, 0, STONE).disc(0, 0, 1.6, 1, BRICK).box(0, 2, 0, 0, 3, 0, LOG).set(0, 8, 0, LOG).set(0, 9, 0, "emberwood_slab");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        double[] w = {1.7, 1.4, 1.05, 0.8, 0.9, 1.2, 1.6};
        for (int j = 0; j < 7; j++) m.box(0, 1.6 + j * 0.86, 0, w[j], 0.88, w[j], LOG);
        for (int side = -1; side <= 1; side += 2) {
            m.box(side * 0.9, 6.6, 0, 0.4, 0.6, 0.6, IRON);
            Model.chain(m, 0.46, IRON, null, 0, side * 1.1, 6.6, 0.1, side * 1.6, 5.2, 0.5, side * 1.5, 3.6, 0.7);
            m.part(side * 1.5, 3, 0.7, 0, 90, side * 12, 1).hoop(0, 0, 0, 0.5, side < 0 ? 0 : 40, 330, 9, 0.2, 0.36, IRON);
        }
        // The whip, put down where he finished.
        m.rod(2.2, 0.2, 2.4, 3.6, 0.3, 2.9, 0.4, "brown_terracotta").line(0.24, 0.1, "brown_wool", 2.2, 0.2, 2.4, 1, 0.12, 2.2, 0.2, 0.12, 3, 0.8, 0.12, 3.8, -0.4, 0.12, 4.1, -1.6, 0.12, 3.3, -2.6, 0.12, 3.8);
        k.patch(0, 2, 1.8, 0, "red_concrete_powder|wrath_grit").set(0, 5, 2, GLOW);
    }

    /** An anvil as big as a cart. */
    private static void anvil(Model m) {
        m.box(0, 0.3, 0, 3.4, 0.6, 2.4, DARK).box(0, 0.9, 0, 2.4, 0.8, 1.6, DARK).box(0, 1.7, 0, 1.7, 1, 1.3, DARK).box(0, 2.8, 0, 3.8, 1.2, 2, DARK).box(0, 3.42, 0, 3.7, 0.06, 1.9, IRON);
        for (int j = 0; j < 4; j++) m.box(-2.2 - j * 0.5, 3 - j * 0.02, 0, 0.6, 0.8 - j * 0.17, 1.6 - j * 0.36, DARK);
        m.box(2.2, 3, 0, 0.8, 0.8, 1.7, DARK);
    }

    /** The other half is still iron. */
    static void halfSword(Kit k) {
        k.disc(0, 0, 4.6, 0, BRICK).disc(0, 0, 1.6, 1, BRICK);
        anvil(new Model(k, 0, 2, 0, 0, 0, 0, 1));
        Model m = new Model(k, -0.2, 5.55, 0, 0, 0, 0, 1);
        m.box(1.2, 0.05, 0.2, 2.6, 0.16, 0.7, 8, 0, 0, IRON).box(-1.3, 0.05, 0.55, 2.8, 0.18, 0.7, 8, 0, 0, HOT).box(-2.9, 0.05, 0.78, 0.7, 0.17, 0.5, 8, 0, 0, HOT).box(2.8, 0.05, 0, 0.8, 0.2, 0.26, 8, 0, 0, IRON);
        // The hammer, stood on its head.
        Model h = new Model(k, 3.6, 1, 2.4, 30, 0, 10, 1);
        h.box(0, 0.6, 0, 2, 1.2, 1.2, IRON).box(0.5, 0.6, 0, 0.3, 1.24, 1.24, DARK).rod(0, 1.1, 0, 0, 4.4, 0, 0.32, OAK);
        k.set(-4, 1, 0, "blast_furnace[facing=east,lit=true]").set(-4, 2, 0, BRICK).set(-4, 3, 0, "wrathstone_brick_wall").set(-3, 1, 3, "water_cauldron[level=3]").barrel(-4, 1, 1).set(0, 7, 1, "minecraft:light[level=13]");
    }

    /** It hasn't been turned for a long time, and it's still wet. */
    static void whetstone(Kit k) {
        k.box(-3, 0, -4, 3, 0, 4, BRICK).box(-1, 1, -2, 1, 1, 2, BRICK).box(0, 1, -1, 0, 1, 1, "water_cauldron[level=3]");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        for (int side = -1; side <= 1; side += 2) for (int e = -1; e <= 1; e += 2) m.rod(side * 1.2, 0, e * 2.2, side * 1, 4, e * 0.3, 0.44, OAK);
        for (int j = 0; j < 4; j++) m.box(0, 4, 0, 1.1 - j * 0.004, 4.6, 1.92, 0, j * 45, 0, "smooth_stone");
        for (int j = 0; j < 4; j++) m.box(0, 4, 0, 1.14 - j * 0.004, 1.6, 0.66, 0, j * 45, 0, DARK);
        m.rod(-1.9, 4, 0, 1.6, 4, 0, 0.34, IRON).rod(1.6, 4, 0, 1.6, 5.4, 0.3, 0.26, IRON).rod(1.6, 5.4, 0.3, 2.6, 5.4, 0.3, 0.3, OAK);
        // What was being sharpened, laid to it.
        Model.sword(m.part(-0.2, 3.2, 1.4, 90, 0, 66, 5.4), IRON, GOLD, "red_wool");
        k.set(-3, 1, 3, "red_candle[candles=2,lit=true]").set(3, 4, 3, GLOW);
    }

    /** Level. It could go either way. */
    static void heartScale(Kit k) {
        k.disc(0, 0, 4.4, 0, POLISHED).disc(0, 0, 1.6, 1, BRICK);
        Model m = new Model(k, 0, 2, 0, 0, 0, 0, 1.4);
        double[] at = Model.scales(m, 4.8, 0, DARK, GOLD);
        // A heart, and a feather.
        Model h = m.part(at[2], at[3] + 0.95, 0, 0, 0, 0, 1);
        h.box(0, 0, 0, 0.84, 0.84, 0.6, 0, 0, 45, "red_concrete").box(-0.3, 0.3, 0, 0.84, 0.84, 0.598, 0, 0, 45, "red_concrete").box(0.3, 0.3, 0, 0.84, 0.84, 0.596, 0, 0, 45, "red_concrete").rod(0.1, 0.7, 0, 0.2, 1.2, 0, 0.26, "red_terracotta").rod(-0.2, 0.7, 0, -0.36, 1.05, 0, 0.2, "blue_terracotta");
        Model.feather(m.part(at[0] - 0.7, at[1] + 0.08, 0, 0, 0, 52, 2.1), 0.22, 8, "white_concrete", "white_concrete", GOLD);
        k.set(-3, 1, 2, "red_candle[candles=2,lit=true]").set(0, 4, 3, "minecraft:light[level=13]");
    }

    /** They get worse along the row, or whoever made them got tired. */
    static void bladeRack(Kit k) {
        k.box(-7, 0, -1, 7, 0, 2, BRICK).box(-7, 1, 0, 7, 1, 0, "stripped_emberwood_log[axis=x]");
        for (int side = -1; side <= 1; side += 2) k.col(side * 7, 0, 1, 6, LOG);
        k.box(-6, 5, 0, 6, 5, 0, "stripped_emberwood_log[axis=x]");
        String[] metal = {IRON, IRON, "light_gray_concrete", "waxed_exposed_copper", "waxed_weathered_copper"};
        for (int j = 0; j < 5; j++) Model.sword(new Model(k, -5 + j * 2.5, 1.6, 0.8, 0, -7, j == 4 ? 9 : 0, 5.8 - j * 0.35), metal[j], j < 2 ? GOLD : DARK, j < 3 ? "red_wool" : "brown_wool");
        k.set(-3, 3, 3, GLOW).set(3, 3, 3, GLOW);
    }

    /** Something is still going in. */
    static void quenchTrough(Kit k) {
        k.box(-4, 0, -2, 4, 0, 2, BRICK).box(-4, 1, -2, 4, 2, 2, BRICK).box(-3, 1, -1, 3, 1, 1, POLISHED).box(-3, 2, -1, 3, 2, 1, "water").box(-4, 3, -2, 4, 3, -2, "wrathstone_brick_slab");
        // Red above the water, dark below, and steam where it's both.
        Model m = new Model(k, 0.4, 2.2, 0, 0, 0, 24, 8);
        m.box(0, 0.3, 0, 0.1, 0.44, 0.03, HOT).box(0, 0.06, 0, 0.1, 0.12, 0.032, DARK).box(0, 0.58, 0, 0.1, 0.16, 0.031, IRON).box(0, 0.66, 0, 0.34, 0.05, 0.08, DARK).box(0, 0.78, 0, 0.055, 0.2, 0.055, "brown_wool").globe(0, 0.9, 0, 0.09, DARK);
        for (int j = 0; j < 7; j++) k.loose(0.4 + Math.sin(j * 1.9) * 1.3, 3.4 + j * 0.55, Math.cos(j * 2.3) * 1.1, "white_stained_glass", j * 33, j * 20, 0, 1 - j * 0.08, 0.8 - j * 0.06, 1 - j * 0.08);
        k.set(3, 1, 1, "campfire[lit=true]").set(3, 2, 1, "air").set(-5, 1, 1, "blast_furnace[facing=south,lit=true]").set(-5, 2, 1, BRICK).set(0, 5, 2, "minecraft:light[level=13]");
    }

    /** It was rung once. The crack goes all the way up. */
    static void crackedBell(Kit k) {
        k.disc(0, 0, 6, 0, BRICK).disc(0, 0, 4.2, 0, "blackstone");
        for (int y = 1; y <= 10; y++) for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
            double t = 10 - y, r = AbyssMap.hypot(x, z), wide = (t < 2 ? 1.8 + 1.7 * Math.sqrt(1 - Math.pow(1 - t / 2, 2)) : 3.5) + (t > 6 ? Math.pow((t - 6) / 3, 1.6) * 1.8 : 0);
            if (r > wide || r < wide - 1.3 && y < 9) continue;
            // Wide enough at the foot to get in by.
            double off = x - Math.sin(y * 1.7) * 0.8;
            if (z > 0 && Math.abs(off) < 1.5 - y * 0.11) continue;
            k.set(x, y, z, y == 2 || y == 7 ? "chased_heralds_brass" : "heralds_brass");
        }
        k.box(-1, 11, 0, 1, 11, 0, "heralds_brass").set(-1, 12, 0, "heralds_brass").set(1, 12, 0, "heralds_brass").box(-1, 13, 0, 1, 13, 0, "heralds_brass").col(0, 0, 4, 8, "iron_chain[axis=y]").set(0, 3, 0, "chased_heralds_brass").set(0, 1, 0, "minecraft:light[level=12]");
        k.loose(2, 1.4, 6, "heralds_brass", 30, 20, 10, 1.4, 0.6, 1).loose(-1.6, 1.3, 6.6, "heralds_brass", -20, 0, 14, 0.9, 0.5, 1.1);
    }

    /** All the rest of it is iron. */
    static void oneGoldLink(Kit k) {
        k.disc(0, 0, 5.4, 0, POLISHED);
        for (int side = -1; side <= 1; side += 2) k.box(side * 6, 0, -1, side * 5, 1, 1, BRICK).box(side * 6, 2, 0, side * 6, 7, 0, "wrathstone_pillar[axis=y]").set(side * 6, 8, 0, "chiseled_wrathstone").box(side * 5, 7, 0, side * 5, 7, 0, IRON);
        double[] p = new double[27];
        for (int j = 0; j < 9; j++) {
            double x = -4.4 + j * 1.1;
            p[j * 3] = x;
            p[j * 3 + 1] = 2.4 + x * x * 0.205;
        }
        Model.chain(new Model(k, 0, 1, 0, 0, 0, 0, 1), 1.05, IRON, GOLD, 5, p);
        k.set(0, 6, 1, GLOW);
    }

    /** On its peg, with the tongs in the pocket. */
    static void smithsApron(Kit k) {
        k.disc(0, 0, 4, 0, BRICK).box(-3, 1, -2, 3, 7, -2, WOOD).box(-3, 8, -2, 3, 8, -2, "emberwood_slab").col(-3, -2, 1, 7, LOG).col(3, -2, 1, 7, LOG);
        Model m = new Model(k, 0, 6.6, -1.2, 0, 0, 2, 1);
        String hide = "brown_terracotta", stitch = "orange_terracotta";
        m.rod(0, 0.4, -0.4, 0, 0.6, 0.3, 0.3, IRON).rod(0, 0.4, 0.1, -0.8, -0.7, 0, 0.18, stitch).rod(0, 0.4, 0.1, 0.8, -0.7, 0, 0.18, stitch).box(0, -1.4, 0, 2, 1.6, 0.18, hide).box(0, -3.3, 0, 3, 2.6, 0.18, hide).box(0, -4.7, 0.08, 2.9, 0.3, 0.2, stitch).box(0, -2.2, 0.06, 3.1, 0.2, 0.2, stitch).box(0, -3.3, 0.14, 1.7, 1.3, 0.16, stitch);
        m.rod(-1.5, -2.2, 0, -2.2, -4, 0.2, 0.16, stitch).rod(1.5, -2.2, 0, 2.2, -3.8, 0.2, 0.16, stitch);
        // Tongs, a hammer.
        m.rod(-0.4, -3.5, 0.3, -0.1, -1.6, 0.34, 0.14, IRON).rod(0, -3.5, 0.3, -0.4, -1.6, 0.36, 0.14, IRON).rod(0.6, -3.4, 0.3, 0.6, -2, 0.36, 0.18, OAK).box(0.6, -1.9, 0.36, 0.8, 0.4, 0.4, IRON);
        k.set(3, 1, 0, "barrel[facing=up]").show(3, 2.06, 0, "iron_ingot", 30, 90, 0, 0.9).set(-3, 1, 1, "red_candle[candles=3,lit=true]").set(0, 5, 2, GLOW);
    }
}
