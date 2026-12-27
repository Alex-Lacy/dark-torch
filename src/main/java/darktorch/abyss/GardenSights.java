package darktorch.abyss;

/** Those of Paradise's finds that are one thing by itself on the grass, no bigger than somebody could use. First drafts by Opus: they need Astra's review. */
final class GardenSights {
    private GardenSights() {}

    private static final String WOOD = "olive_planks", LOG = "olive_log[axis=y]", STONE = "palace_marble", CUT = "polished_palace_marble", PILLAR = "palace_marble_pillar", GOLD = "gold_block", IRON = "iron_block", OAK = "stripped_oak_wood", STRAW = "hay_block", RED = "red_concrete", WHITE = "white_wool", LEAF = "lime_terracotta";

    private static Model at(Kit k, double x, double y, double z, double yaw, double size) {
        return new Model(k, x, y, z, yaw, 0, 0, size);
    }

    private static void apple(Model m, String of) {
        m.globe(0, 0, 0, 0.62, of).rod(0, 0.28, 0, 0.06, 0.5, 0, 0.07, "brown_terracotta").box(0.2, 0.46, 0, 0.26, 0.05, 0.16, 0, 0, -20, LEAF);
    }

    /** A flower as wide as a measure, its face up. */
    private static void bloom(Model m, String petal, String heart) {
        for (int j = 0; j < 5; j++) m.box(Math.cos(j * 1.257) * 0.3, 0, Math.sin(j * 1.257) * 0.3, 0.42, 0.1, 0.34, -j * 72, 0, 0, petal);
        m.box(0, 0.06, 0, 0.26, 0.16, 0.26, heart);
    }

    static void halfBasket(Kit k) {
        Model m = at(k, 0, 1, 0, 0, 1);
        for (int j = 0; j < 5; j++) m.hoop(0, 0.18 + j * 0.3, 0, 1 + j * 0.09, j * 15, j * 15 + 360, 12, 0.24, 0.3, j % 2 == 0 ? STRAW : OAK);
        m.part(0, 1.5, 0, 24, 90, 0, 1).hoop(0, 0, 0, 1.34, 180, 360, 10, 0.18, 0.3, OAK);
        for (int j = 0; j < 9; j++) apple(m.part(Math.cos(j * 2.4) * (j == 8 ? 0 : 0.75), 1 + j / 8 * 0.3, Math.sin(j * 2.4) * (j == 8 ? 0 : 0.75), j * 50, 10, 0, 1), j % 4 == 3 ? "yellow_concrete" : RED);
        apple(at(k, 1.9, 1.3, 0.8, 30, 1), RED);
        apple(at(k, 1.4, 1.3, 1.7, 80, 1), RED);
    }

    static void pruningHook(Kit k) {
        k.col(0, 0, 1, 3, LOG).set(0, 4, 0, "oak_leaves[persistent=true]").set(1, 3, 0, "oak_leaves[persistent=true]");
        Model m = new Model(k, -0.5, 1, 1, 0, -8, 10, 1);
        m.rod(0, 0, 0, 0, 4, 0, 0.17, OAK).line(0.3, 0.12, IRON, 0, 3.9, 0, 0.1, 4.6, 0, 0.6, 5, 0, 1.2, 4.9, 0, 1.4, 4.4, 0).box(0, 3.9, 0, 0.26, 0.3, 0.26, GOLD);
        for (int j = 0; j < 3; j++) at(k, 1 + j * 0.5, 1.15, 1.6 - j * 0.3, j * 50, 1).rod(-0.5, 0, 0, 0.5, 0.1, 0, 0.12, "brown_terracotta").box(0.6, 0.12, 0, 0.44, 0.1, 0.34, "green_terracotta").box(0.2, 0.18, 0.2, 0.34, 0.1, 0.26, LEAF);
    }

    /** Taken off, to feel the grass. */
    static void sandals(Kit k) {
        k.box(-1, 1, -1, 1, 1, -1, CUT);
        for (int s = -1; s <= 1; s += 2) {
            Model m = at(k, s * 0.55, 1, 0.8 + s * 0.12, s * -8, 1.5);
            m.box(0, 0.07, 0.24, 0.5, 0.13, 0.56, OAK).box(0, 0.07, -0.26, 0.4, 0.13, 0.56, OAK).box(0, 0.15, 0, 0.36, 0.04, 0.9, "orange_terracotta");
            m.line(0.1, 0.1, "red_wool", 0, 0.15, 0.42, -0.14, 0.34, 0.2, -0.22, 0.14, 0).line(0.1, 0.1, "red_wool", 0, 0.15, 0.42, 0.14, 0.34, 0.2, 0.22, 0.14, 0);
            m.line(0.1, 0.1, "red_wool", -0.2, 0.14, -0.3, -0.17, 0.5, -0.4, 0.17, 0.5, -0.4, 0.2, 0.14, -0.3).box(0, 0.36, 0.22, 0.14, 0.12, 0.12, GOLD);
        }
        bloom(at(k, 0.8, 2.1, -0.4, 0, 0.8), "white_concrete", "yellow_concrete");
    }

    /** It's always full. */
    static void fullCup(Kit k) {
        k.set(0, 1, 0, PILLAR);
        Model m = at(k, 0, 2, 0, 0, 1);
        for (int q = 0; q < 2; q++) m.box(0, 0.08, 0, 1.1, 0.16, 1.1, q * 45, 0, 0, GOLD).box(0, 1.1, 0, 0.9, 0.24, 0.9, q * 45, 0, 0, GOLD).box(0, 1.6, 0, 1.5, 0.9, 1.5, q * 45, 0, 0, GOLD).box(0, 2.07, 0, 1.24, 0.08, 1.24, q * 45, 0, 0, "purple_concrete");
        m.rod(0, 0.1, 0, 0, 1, 0, 0.26, GOLD).globe(0, 0.6, 0, 0.44, GOLD);
        for (int s = -1; s <= 1; s += 2) m.line(0.15, 0.15, GOLD, s * 0.75, 1.9, 0, s * 1.2, 1.7, 0, s * 1.1, 1.3, 0, s * 0.6, 1.2, 0);
        // It has run over a little, and there's a vine where it did.
        m.box(0.35, 1.6, 0.77, 0.16, 0.9, 0.05, "purple_concrete");
        for (int j = 0; j < 5; j++) m.box(0.4 - j * 0.14, -0.1 - j * 0.2, 0.54, 0.3, 0.3, 0.08, 0, 0, 45 + j * 20, j % 2 == 0 ? LEAF : "green_terracotta");
    }

    /** There were always going to be two. */
    static void secondChair(Kit k) {
        k.set(0, 1, 0, LOG);
        Model m = at(k, 0, 1, 0, 0, 1);
        for (int q = 0; q < 2; q++) m.box(0, 1.35, 0, 2.6, 0.2, 2.6, q * 45, 0, 0, WOOD).box(0, 1.48, 0, 2.1, 0.08, 2.1, q * 45, 0, 0, WHITE);
        for (int s = -1; s <= 1; s += 2) {
            m.box(s * 0.7, 1.7, 0.2, 0.7, 0.36, 0.4, s * 30, 0, 0, "orange_terracotta");
            Model c = m.part(s * 2.3, 0, 0.2, s * -80, 0, 0, 1);
            c.box(0, 0.9, 0, 1.2, 0.2, 1.2, WOOD).box(0, 1.03, 0, 1, 0.1, 1, s < 0 ? "blue_wool" : "red_wool").box(0, 2.2, -0.5, 1.2, 0.5, 0.16, WOOD).box(0, 1.6, -0.5, 1.2, 0.24, 0.16, WOOD);
            for (int j = 0; j < 4; j++) c.rod(j % 2 - 0.5, 0, j / 2 - 0.5, j % 2 - 0.5, j / 2 == 0 ? 2.5 : 0.9, j / 2 - 0.5, 0.16, WOOD);
        }
        m.box(0, 1.75, -0.4, 0.34, 0.5, 0.34, STONE).rod(0, 2, -0.4, 0, 2.5, -0.4, 0.07, "green_terracotta");
        bloom(m.part(0, 2.55, -0.36, 0, 50, 0, 0.8), "white_concrete", "yellow_concrete");
    }

    /** It's always noon. */
    static void trueSundial(Kit k) {
        k.disc(0, 0, 2.6, 0, CUT).ring(0, 0, 2.7, 3.5, 0, STONE).set(0, 1, 0, PILLAR);
        Model m = new Model(k, 0, 2.05, 0, 0, 14, 0, 1);
        for (int q = 0; q < 3; q++) m.box(0, 0.14, 0, 3, 0.26, 1.73, q * 60, 0, 0, STONE);
        m.hoop(0, 0.3, 0, 1.42, 0, 360, 14, 0.14, 0.1, GOLD);
        for (int j = 0; j < 12; j++) m.box(Math.cos(j * 0.5236) * 1.15, 0.29, Math.sin(j * 0.5236) * 1.15, j % 3 == 0 ? 0.36 : 0.2, 0.06, 0.1, -j * 30, 0, 0, GOLD);
        // The shadow's straight up the middle.
        for (int j = 0; j < 6; j++) m.box(0, 0.36 + j * 0.2, 0.5 - j * 0.1, 0.12, 0.22, 1.2 - j * 0.2, GOLD);
        m.box(0, 0.29, -0.6, 0.14, 0.05, 0.9, "gray_concrete");
    }

    /** There's no need of it here. */
    static void unlitLamp(Kit k) {
        k.set(1, 1, 1, "lily_of_the_valley").set(-1, 1, 1, "lily_of_the_valley").set(0, 1, 0, CUT).col(0, 0, 2, 3, "olive_fence");
        Model m = at(k, 0, 4, 0, 0, 1);
        m.box(0, 0.1, 0, 1.3, 0.2, 1.3, GOLD).box(0, 0.95, 0, 0.95, 1.5, 0.95, "glass").box(0, 1.8, 0, 1.5, 0.2, 1.5, GOLD).box(0, 2, 0, 0.9, 0.3, 0.9, GOLD).globe(0, 2.3, 0, 0.36, GOLD).rod(0, 0.2, 0, 0, 0.8, 0, 0.26, WHITE).rod(0, 0.8, 0, 0, 1, 0, 0.06, "black_concrete");
        for (int j = 0; j < 4; j++) m.rod(j % 2 * 1.1 - 0.55, 0.2, j / 2 * 1.1 - 0.55, j % 2 * 1.1 - 0.55, 1.8, j / 2 * 1.1 - 0.55, 0.13, GOLD);
        // Something has climbed up to see.
        for (int j = 0; j < 9; j++) m.box(Math.cos(j * 1.1) * 0.3, -2.8 + j * 0.36, Math.sin(j * 1.1) * 0.3 + 0.1, 0.32, 0.3, 0.32, j * 40, 0, 30, j % 3 == 2 ? "white_concrete" : LEAF);
    }

    static void strungHarp(Kit k) {
        k.set(2, 1, 2, "olive_stairs[facing=south]");
        Model m = at(k, 0, 1, 0, -18, 1);
        m.box(0, 0.2, 0, 3.2, 0.4, 1.2, WOOD).blade(1.4, 0.4, 0, -1.1, 4.4, 0, 0.8, 0.8, 0, WOOD).rod(-1.6, 0.3, 0, -1.7, 5.6, 0, 0.36, GOLD).globe(-1.7, 5.9, 0, 0.66, GOLD).line(0.4, 0.4, GOLD, -1.7, 5.5, 0, -1.3, 5.1, 0, -0.9, 5.1, 0, -0.9, 4.5, 0);
        // Every string of it, this time.
        for (int j = 0; j < 9; j++) {
            double t = 0.1 + j * 0.095, x = 1.4 - t * 2.5, y = 0.4 + t * 4;
            m.rod(x, y, 0, x - 0.1, Math.min(5.2, y + 0.6 + (1 - Math.abs(t - 0.45)) * 0.4 + t), 0, 0.05, WHITE);
        }
        for (int j = 0; j < 9; j++) m.rod(1.15 - j * 0.29, 0.9 + j * 0.45, 0.02, -1.6, 1.4 + j * 0.45, 0.02, 0.05, j % 4 == 0 ? RED : "white_concrete");
    }

    static void littleBell(Kit k) {
        k.col(-2, 0, 1, 4, LOG).col(2, 0, 1, 4, LOG).box(-2, 5, 0, 2, 5, 0, "olive_log[axis=x]").set(-2, 1, 1, "poppy").set(2, 1, 1, "oxeye_daisy");
        Model m = at(k, 0.5, 2.3, 0.5, 0, 1);
        Model.bell(m.part(-0.5, 0.2, -0.5, 0, 0, 0, 2.4), GOLD, "yellow_concrete");
        m.rod(-0.5, 0.2, -0.5, -0.4, -1, -0.4, 0.1, RED).box(-0.4, -1.1, -0.4, 0.26, 0.3, 0.26, "red_wool");
    }

    static void birdBath(Kit k) {
        k.disc(0, 0, 1.2, 0, CUT).col(0, 0, 1, 2, PILLAR);
        Model m = at(k, 0, 3, 0, 0, 1);
        for (int q = 0; q < 2; q++) m.box(0, 0.1, 0, 1.6, 0.2, 1.6, q * 45, 0, 0, CUT).box(0, 0.3, 0, 2.4, 0.26, 2.4, q * 45, 0, 0, STONE).box(0, 0.47, 0, 2.3, 0.05, 2.3, q * 45, 0, 0, "light_blue_concrete");
        m.hoop(0, 0.52, 0, 1.4, 0, 360, 12, 0.22, 0.3, STONE);
        bird(m.part(1, 0.7, 0.9, -130, 0, 0, 1), "blue_wool", "orange_wool");
        bird(m.part(-1.2, 0.7, 0.5, 100, 0, 0, 1), "yellow_wool", "white_wool");
        bird(m.part(0.1, 0.45, -0.2, 10, 0, 0, 1), RED, "white_wool");
    }

    private static void bird(Model m, String back, String breast) {
        m.box(0, 0.36, 0, 0.36, 0.36, 0.62, 0, -20, 0, back).box(0, 0.32, 0.12, 0.3, 0.3, 0.44, 0, -20, 0, breast).box(0, 0.66, 0.26, 0.3, 0.3, 0.3, back).rod(0, 0.64, 0.4, 0, 0.6, 0.6, 0.08, "orange_concrete").box(0, 0.3, -0.48, 0.2, 0.08, 0.46, 0, 14, 0, back).box(0, 0.7, 0.3, 0.32, 0.06, 0.08, "black_concrete");
    }

    /** The one from Keter, mended. */
    static void mendedWheel(Kit k) {
        k.disc(0, 0, 1.4, 0, CUT);
        Model m = new Model(k, 0, 2.75, 0, 14, 84, 0, 1);
        m.hoop(0, 0, 0, 1.6, 40, 360, 14, 0.24, 0.3, WOOD).hoop(0, 0, 0, 1.6, 0, 40, 2, 0.26, 0.32, GOLD);
        for (int j = 0; j < 4; j++) m.box(0, 0, 0, 3, 0.16, 0.18, j * 45, 0, 0, j == 1 ? GOLD : OAK);
        m.box(0, 0, 0, 0.56, 0.56, 0.56, WOOD).globe(0, 0.32, 0, 0.36, GOLD);
        k.loose(0.7, 1.9, -0.9, OAK, 0, 24, 16, 0.18, 2.3, 0.18).set(-1, 1, 1, "cornflower").set(2, 1, 0, "poppy");
    }

    static void openBook(Kit k) {
        k.set(0, 1, 0, PILLAR).box(-1, 1, 2, 1, 1, 2, "olive_stairs[facing=north]");
        Model m = new Model(k, 0, 2.3, 0.1, 0, 24, 0, 1);
        m.box(0, -0.1, 0, 2.6, 0.2, 1.9, WOOD);
        Model.openBook(m.part(0, 0, 0, 0, 0, 0, 2.3), "blue_terracotta", "white_concrete", "gray_concrete");
        // A flower to keep the place, and a ribbon.
        bloom(m.part(0.6, 0.45, -0.3, 0, 0, 0, 0.7), RED, "yellow_concrete");
        m.box(0, 0.32, 0.6, 0.14, 0.05, 1.2, RED).box(0, 0, 1.15, 0.14, 0.7, 0.05, RED);
    }

    static void sheaf(Kit k) {
        k.strew(4, 0.3, "wheat[age=7]|wheat[age=6]|").box(-1, 1, -1, 1, 1, 1, "air").set(0, 1, 0, STRAW);
        Model m = at(k, 0, 1, 0, 0, 1);
        // Drawn in at the band, and spread over it.
        for (int j = 0; j < 22; j++) {
            double a = j * 2.4, r = 0.3 + j % 5 * 0.14;
            m.line(0.22, 0.2, j % 3 == 0 ? "yellow_terracotta" : STRAW, Math.cos(a) * r * 1.4, 0, Math.sin(a) * r * 1.4, Math.cos(a) * r * 0.7, 1.7, Math.sin(a) * r * 0.7, Math.cos(a) * r * 2, 3.2 - r * 0.4, Math.sin(a) * r * 2);
            m.box(Math.cos(a) * r * 2.15, 3.4 - r * 0.4, Math.sin(a) * r * 2.15, 0.26, 0.6, 0.26, j * 40, 0, 10, "yellow_concrete");
        }
        m.hoop(0, 1.7, 0, 0.68, 0, 360, 10, 0.2, 0.3, "red_wool").box(0, 1.7, 0.85, 0.5, 0.34, 0.24, "red_wool");
        // The sickle's hung on it.
        m.line(0.24, 0.1, IRON, 1.3, 0.8, 0.8, 1.9, 1.3, 0.8, 2, 2, 0.8, 1.5, 2.6, 0.8, 0.8, 2.6, 0.8).rod(1.3, 0.9, 0.8, 0.9, 0.2, 0.8, 0.24, OAK);
    }

    static void fishingRod(Kit k) {
        k.set(-1, 1, 0, "olive_stairs[facing=north]").patch(0, 3, 1.8, 0, "water").patch(0, 3, 1.2, -1, "sand");
        Model m = at(k, 0, 1, 0, 0, 1);
        m.rod(0.6, 0, 0.3, 0.6, 1.4, 0.3, 0.2, OAK).rod(0.6, 1.4, 0.3, 0.3, 1.8, 0.3, 0.16, OAK).rod(0.6, 1.4, 0.3, 0.9, 1.8, 0.3, 0.16, OAK);
        m.line(0.24, 0.1, WOOD, 0.6, 0.6, -1.4, 0.6, 1.7, 0.3, 0.6, 3.2, 1.8, 0.6, 3.9, 3).rod(0.6, 0.5, -1.5, 0.6, 1, -0.7, 0.32, "red_wool").rod(0.6, 3.9, 3, 0.6, 0.3, 3.4, 0.05, "white_concrete").globe(0.6, 0.2, 3.4, 0.44, RED).box(0.6, 0.36, 3.4, 0.32, 0.2, 0.32, "white_concrete");
        // It's biting.
        m.hoop(0.6, 0.02, 3.4, 0.7, 0, 360, 10, 0.08, 0.04, "white_concrete");
        for (int j = 0; j < 3; j++) m.hoop(1.9, 0.18 + j * 0.24, -0.4, 0.5 + j * 0.04, 0, 360, 8, 0.16, 0.24, j == 1 ? OAK : STRAW);
    }

    static void flowerCrown(Kit k) {
        k.set(0, 1, 0, PILLAR);
        Model m = new Model(k, 0, 2.2, 0.1, 0, 24, 0, 1);
        m.box(0, 0, -0.1, 1.4, 0.3, 1.3, "red_wool").hoop(0, 0.35, 0, 0.95, 0, 360, 12, 0.18, 0.2, "green_terracotta");
        String[] c = {RED, "yellow_concrete", "blue_concrete", "white_concrete", "magenta_concrete", "pink_concrete", "white_concrete", "light_blue_concrete", "orange_concrete"};
        for (int j = 0; j < 9; j++) {
            double a = j * 0.698;
            bloom(m.part(Math.cos(a) * 0.98, 0.5, Math.sin(a) * 0.98, 90 - Math.toDegrees(a), 40, 0, 0.85), c[j], c[j].startsWith("yellow") ? "orange_concrete" : "yellow_concrete");
            m.box(Math.cos(a + 0.35) * 1.05, 0.34, Math.sin(a + 0.35) * 1.05, 0.44, 0.08, 0.24, -Math.toDegrees(a), 0, 20, LEAF);
        }
    }
}
