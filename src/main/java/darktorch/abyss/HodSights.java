package darktorch.abyss;

/** Those of Hod's small corners that couldn't be told from the door of a room. They fit under its ceiling, five high, and there are many of them, so each is only a few pieces. First drafts by Opus: they need Astra's review. */
final class HodSights {
    private HodSights() {}

    private static final String WOOD = "hallwood_planks", POST = "hallwood_post[axis=y]", PAPER = "loose_paper", WAINSCOT = "hall_wainscot", PLASTER = "hall_plaster", LAMP = "reading_lamp[lit=true]|reading_lamp[lit=false]", CREAM = "white_terracotta", WHITE = "white_concrete", BLACK = "black_concrete", GOLD = "gold_block", IRON = "iron_block", RED = "red_concrete", LEATHER = "brown_terracotta", OAK = "stripped_oak_wood";

    private static String stair(String facing) {
        return "hallwood_stairs[facing=" + facing + "]";
    }

    private static Model at(Kit k, double x, double y, double z, double yaw, double size) {
        return new Model(k, x, y, z, yaw, 0, 0, size);
    }

    /** Whoever it is can't be far off. */
    static void warmCup(Kit k) {
        HodFinds.desk(k, -2, 0).set(-1, 2, 0, LAMP).set(0, 1, 1, stair("south"));
        Model m = at(k, 0.5, 2, 0.1, -20, 1);
        for (int q = 0; q < 2; q++) m.box(0, 0.05, 0, 0.9, 0.1, 0.9, q * 45, 0, 0, CREAM).box(0, 0.42, 0, 0.6, 0.64, 0.6, q * 45, 0, 0, WHITE).box(0, 0.75, 0, 0.5, 0.04, 0.5, q * 45, 0, 0, LEATHER);
        m.line(0.1, 0.1, WHITE, 0.3, 0.62, 0, 0.56, 0.55, 0, 0.5, 0.25, 0, 0.3, 0.2, 0);
        for (int j = 0; j < 5; j++) m.box(Math.sin(j * 1.3) * 0.12, 0.95 + j * 0.2, 0, 0.2 - j * 0.02, 0.16, 0.05, j * 30, 0, j % 2 * 50 - 25, "white_stained_glass");
    }

    /** It's chained down, and it wants up. */
    static void rattlingBook(Kit k) {
        k.set(0, 1, 0, "lead_sheet");
        Model m = new Model(k, 0, 2.35, 0, 16, 10, 9, 1);
        m.box(0, 0, 0, 1.5, 0.12, 1.9, "red_terracotta").box(0, 0.25, 0, 1.36, 0.4, 1.74, CREAM).box(-0.72, 0.26, 0, 0.12, 0.62, 1.9, "red_terracotta");
        // The cover is up as far as the chain lets it, and the pages with it.
        for (int j = 0; j < 4; j++) m.part(-0.7, 0.46, 0, 0, 0, 6 + j * 7, 1).box(0.68, 0, 0, 1.34, 0.03, 1.7, CREAM);
        m.part(-0.72, 0.52, 0, 0, 0, 34, 1).box(0.75, 0, 0, 1.5, 0.12, 1.9, "red_terracotta").box(0.75, 0.08, 0, 0.5, 0.05, 0.5, 45, 0, 0, GOLD);
        for (int s = -1; s <= 1; s += 2) Model.chain(at(k, 0, 1, 0, 0, 1), 0.24, IRON, null, -1, s * 1.4, 0, 0.5, s * 0.9, 1.4, 0.3, s * 0.2, 2.1, 0.1, 0, 2.1, 0);
    }

    static void wastepaper(Kit k) {
        HodFinds.desk(k, -2, -1).strew(4, 0.3, PAPER);
        Model m = at(k, 1.2, 1, 1.4, 0, 1);
        for (int j = 0; j < 4; j++) m.hoop(0, 0.2 + j * 0.36, 0, 0.62 + j * 0.06, 0, 360, 8, 0.12, 0.36, j == 3 ? GOLD : WOOD);
        for (int j = 0; j < 7; j++) m.box(Math.cos(j * 2.4) * 0.35 * (j < 5 ? 1 : 0.4), 1.4 + j / 5 * 0.35, Math.sin(j * 2.4) * 0.35 * (j < 5 ? 1 : 0.4), 0.46, 0.42, 0.44, j * 50, j * 31, j * 17, j % 3 == 0 ? CREAM : WHITE);
        for (int j = 0; j < 4; j++) m.box(-1.6 + j * 0.8, 0.2, 1.1 + j % 2 * 0.5, 0.4, 0.36, 0.4, j * 50, j * 31, 20, WHITE);
    }

    /** Folded, on the last page he'd got to. */
    static void spectacles(Kit k) {
        HodFinds.desk(k, -2, 0);
        Model.openBook(at(k, -0.5, 2, 0.05, 8, 1.7), "blue_terracotta", WHITE, "gray_concrete");
        Model m = new Model(k, -0.45, 2.36, 0.3, 8, -76, 0, 1);
        for (int s = -1; s <= 1; s += 2) m.part(s * 0.42, 0.36, 0, 0, 90, 0, 1).hoop(0, 0, 0, 0.33, 0, 360, 10, 0.08, 0.08, GOLD);
        for (int s = -1; s <= 1; s += 2) m.box(s * 0.42, 0.36, 0, 0.5, 0.5, 0.02, "light_blue_stained_glass").rod(s * 0.78, 0.42, 0.05, s * -0.5, 0.36 + s * 0.12, 0.1, 0.07, GOLD);
        m.rod(-0.12, 0.42, 0, 0.12, 0.42, 0, 0.08, GOLD);
    }

    static void spilledInk(Kit k) {
        HodFinds.desk(k, -2, 0);
        Model m = new Model(k, -0.2, 2.34, 0, 10, 0, 84, 1);
        for (int q = 0; q < 2; q++) m.box(0, 0, 0, 0.64, 0.7, 0.64, q * 45, 0, 0, "blue_stained_glass").box(0, 0.42, 0, 0.36, 0.2, 0.36, q * 45, 0, 0, GOLD);
        k.loose(0.8, 2.02, 0.15, BLACK, 20, 0, 0, 1.2, 0.04, 0.6).loose(1, 1.6, 0.52, BLACK, 0, 0, 0, 0.5, 0.86, 0.05).loose(1.3, 1.75, 0.52, BLACK, 0, 0, 0, 0.2, 0.5, 0.05);
        for (int q = 0; q < 3; q++) k.loose(1.1, 1.02, 1.3, BLACK, q * 60, 0, 0, 1.5 - q * 0.2, 0.03, 0.9);
        k.loose(2, 1.02, 2, BLACK, 20, 0, 0, 0.4, 0.03, 0.4).loose(0.2, 1.02, 2.1, BLACK, 50, 0, 0, 0.3, 0.03, 0.3);
        Model q = new Model(k, -1.3, 2.05, 0.1, 40, 74, 0, 1.4);
        Model.feather(q, 0.26, 7, WHITE, "light_gray_concrete", CREAM);
    }

    /** It arrived. Nobody was there to open it. */
    static void tubeCapsule(Kit k) {
        k.col(0, -1, 2, 5, "hall_brass[axis=y]").set(0, 1, -1, WOOD).set(0, 2, -1, "hall_brass[axis=z]");
        Model m = new Model(k, -0.7, 1.4, 0.9, 0, 0, 86, 1);
        for (int q = 0; q < 2; q++) m.box(0, 0.7, 0, 0.6, 1.2, 0.6, q * 45, 0, 0, "glass").box(0, 0.05, 0, 0.74, 0.24, 0.74, q * 45, 0, 0, GOLD).box(0, 1.4, 0, 0.74, 0.24, 0.74, q * 45, 0, 0, GOLD);
        m.box(0, 0.7, 0, 0.36, 1.1, 0.36, CREAM).box(0, 0.7, 0, 0.4, 0.16, 0.4, RED);
        k.strew(2, 0.15, PAPER);
    }

    static void pressedFlower(Kit k) {
        HodFinds.desk(k, -2, 0);
        Model.openBook(at(k, -0.3, 2, 0.05, 6, 1.9), LEATHER, WHITE, null);
        Model m = new Model(k, -0.75, 2.34, 0.4, 20, -86, 0, 1);
        m.rod(0, -0.1, 0, 0, 0.55, 0, 0.06, "green_terracotta").box(0.14, 0.15, 0, 0.26, 0.12, 0.03, 0, 0, -30, "green_terracotta");
        for (int j = 0; j < 5; j++) m.box(Math.cos(j * 1.257) * 0.2, 0.75 + Math.sin(j * 1.257) * 0.2, 0, 0.28, 0.24, 0.04, 0, 0, -j * 72, RED);
        m.box(0, 0.75, 0.02, 0.16, 0.16, 0.05, "yellow_concrete");
    }

    static void citySeal(Kit k) {
        HodFinds.desk(k, -2, 0).set(-2, 2, 0, "red_candle[candles=1]");
        Model m = at(k, -0.2, 2, 0.05, -8, 1);
        m.box(0, 0.03, 0, 1.3, 0.05, 0.96, CREAM);
        for (int j = 0; j < 4; j++) m.box(-0.2, 0.07, -0.3 + j * 0.14, 0.7, 0.02, 0.05, "gray_concrete");
        for (int q = 0; q < 2; q++) m.box(0.35, 0.1, 0.24, 0.46, 0.1, 0.46, q * 45, 0, 0, RED);
        // The stamp for it, with the city's own wheel on top.
        for (int q = 0; q < 2; q++) m.box(1.2, 0.14, 0, 0.6, 0.28, 0.6, q * 45, 0, 0, GOLD);
        m.rod(1.2, 0.2, 0, 1.2, 0.85, 0, 0.2, WOOD).part(1.2, 1.15, 0, 0, 90, 0, 1).hoop(0, 0, 0, 0.3, 0, 360, 8, 0.12, 0.14, GOLD);
    }

    static void judgesWig(Kit k) {
        k.set(0, 1, 0, POST);
        Model m = at(k, 0, 2, 0, 0, 1);
        m.rod(0, 0, 0, 0, 0.6, 0, 0.26, WOOD).box(0, 1.1, 0, 0.8, 1, 0.8, WOOD).box(0, 1.72, -0.05, 1.1, 0.34, 1.1, "white_wool").box(0, 1.2, -0.5, 1.1, 1.1, 0.26, "white_wool");
        // Rolls of curls, three to a side.
        for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 4; j++) for (int q = 0; q < 2; q++) m.box(s * 0.62, 1.5 - j * 0.36, 0, 0.32, 0.32, 0.9, 0, 0, q * 45, j % 2 == 0 ? "white_wool" : WHITE);
        m.rod(0, 0.7, -0.62, 0, 0.1, -0.7, 0.2, "white_wool").box(0, 0.75, -0.64, 0.44, 0.18, 0.14, BLACK);
    }

    /** The other half's in the next section, and they've written about it. */
    static void halfGlobe(Kit k) {
        k.set(0, 1, 0, POST);
        Model m = at(k, 0, 2, 0, -24, 1.15);
        m.box(0, 0.06, 0, 1, 0.12, 1, GOLD).rod(0, 0, 0, 0, 0.5, 0, 0.2, GOLD);
        // The ring and the pin are for a whole one.
        Model g = m.part(0, 1.6, 0, 0, 0, 23, 1);
        g.part(0, 0, 0, 0, 0, 90, 1).hoop(0, 0, 0, 1.28, 0, 360, 18, 0.13, 0.2, GOLD);
        g.rod(0, -1.5, 0, 0, 1.5, 0, 0.12, GOLD).globe(0, 1.5, 0, 0.24, GOLD).globe(0, -1.5, 0, 0.24, GOLD);
        double[] r = {1.08, 1.02, 0.88, 0.6};
        for (int j = 0; j < 4; j++) for (int q = 0; q < 4; q++) g.box(0, 0, -0.16 - j * 0.24, r[j] * 1.96, r[j] * 0.82, 0.25, 0, 0, q * 45, "blue_concrete");
        // Hollow, and nothing in it.
        for (int q = 0; q < 4; q++) g.box(0, 0, -0.03, 1.7, 0.7, 0.03, 0, 0, q * 45, WOOD).box(0, 0, -0.01, 1.3, 0.54, 0.02, 0, 0, q * 45, BLACK);
        double[][] land = {{0.95, 0.35, -0.2, 0.5, 0.6}, {0.88, -0.25, -0.4, 0.4, 0.5}, {0.55, 0.72, -0.4, 0.6, 0.35}, {0.6, 0.1, -0.75, 0.5, 0.7}, {-0.6, 0.5, -0.6, 0.6, 0.5}, {-0.9, -0.3, -0.3, 0.3, 0.7}, {0.2, -0.7, -0.6, 0.7, 0.3}};
        for (double[] l : land) {
            org.joml.Vector3f d = new org.joml.Vector3f((float) l[0], (float) l[1], (float) l[2]).normalize().mul(1.03f);
            g.blade(d.x * 0.86, d.y * 0.86, d.z * 0.86, d.x * 1.04, d.y * 1.04, d.z * 1.04, l[3], l[4], 0, l[3] > 0.45 ? "lime_concrete" : "green_concrete");
        }
    }

    static void backwardType(Kit k) {
        HodFinds.table(k, -2, 2, 0).set(-2, 1, -1, "card_drawers").set(2, 1, -1, "card_drawers");
        Model m = new Model(k, 0, 2.05, 0.1, 0, 16, 0, 1);
        m.box(0, 0, 0, 4, 0.12, 1.5, WOOD).box(0, 0.1, 0.72, 4, 0.2, 0.12, IRON);
        // Six blocks of type, each with half a letter on it, and one that has fallen out.
        for (int j = 0; j < 6; j++) if (j != 4) {
            double x = -1.6 + j * 0.64;
            m.box(x, 0.4, 0, 0.6, 0.7, 1, IRON).box(x + (j % 2 == 0 ? 0.12 : -0.12), 0.8, 0, 0.12, 0.12, 0.76, BLACK).box(x, 0.8, j % 3 * 0.26 - 0.26, 0.36, 0.12, 0.12, BLACK);
        }
        at(k, 1.2, 1.3, 1.6, 30, 1).box(0, 0, 0, 0.56, 0.6, 1, 0, 90, 0, IRON).box(0.12, 0.02, 0.33, 0.1, 0.4, 0.06, BLACK).box(-0.1, -0.29, 0.75, 1, 0.02, 0.7, 15, 0, 0, BLACK);
    }

    /** White to move. White has been to move for some time. */
    static void chessGame(Kit k) {
        k.set(0, 1, 0, POST).set(0, 1, 2, stair("south")).set(0, 1, -2, stair("north"));
        Model m = at(k, 0, 2, 0, 0, 1);
        m.box(0, 0.08, 0, 2.3, 0.16, 2.3, WOOD);
        for (int x = 0; x < 4; x++) for (int z = 0; z < 4; z++) m.box(-0.78 + x * 0.52, 0.18, -0.78 + z * 0.52, 0.52, 0.05, 0.52, (x + z) % 2 == 0 ? CREAM : "brown_concrete");
        piece(m, -0.26, 0.78, WHITE, 1.05, true);
        piece(m, 0.78, 0.26, WHITE, 0.6, false);
        piece(m, 0.26, -0.78, BLACK, 1.05, true);
        piece(m, -0.78, -0.26, BLACK, 0.6, false);
        piece(m, 0.26, -0.26, BLACK, 0.75, false);
        m.box(1.5, -0.86, 0.8, 0.26, 0.26, 0.7, 30, 0, 0, WHITE);
    }

    private static void piece(Model m, double x, double z, String of, double tall, boolean king) {
        m.box(x, 0.28, z, 0.4, 0.16, 0.4, of).box(x, 0.2 + tall / 2, z, 0.22, tall, 0.22, of).globe(x, 0.24 + tall, z, 0.32, of);
        if (king) m.box(x, 0.56 + tall, z, 0.08, 0.36, 0.08, GOLD).box(x, 0.6 + tall, z, 0.26, 0.08, 0.08, GOLD);
    }

    static void mouseHole(Kit k) {
        k.box(-2, 1, 0, 2, 3, 0, WAINSCOT);
        Model m = at(k, 0, 1, 0.52, 0, 1);
        m.box(0, 0.35, 0, 0.8, 0.7, 0.06, BLACK).box(0, 0.72, 0, 0.56, 0.24, 0.06, BLACK);
        // In it, and out of it.
        m.box(-0.14, 0.4, 0.04, 0.08, 0.08, 0.04, "yellow_concrete").box(0.14, 0.4, 0.04, 0.08, 0.08, 0.04, "yellow_concrete");
        Model a = m.part(1.2, 0, 0.8, 250, 0, 0, 1);
        a.box(0, 0.22, 0, 0.4, 0.38, 0.66, "light_gray_wool").box(0, 0.24, 0.42, 0.28, 0.28, 0.3, "light_gray_wool").box(-0.15, 0.46, 0.34, 0.2, 0.2, 0.05, "pink_wool").box(0.15, 0.46, 0.34, 0.2, 0.2, 0.05, "pink_wool").line(0.06, 0.05, "pink_wool", 0, 0.1, -0.3, 0.1, 0.1, -0.7, -0.1, 0.16, -1.1);
        m.box(0.35, 0.18, 0.95, 0.5, 0.34, 0.4, 20, 0, 0, "yellow_concrete").box(0.42, 0.3, 1.1, 0.14, 0.12, 0.14, "orange_concrete");
    }

    static void stoppedBroom(Kit k) {
        for (int x = -4; x <= 0; x++) for (int z = -3; z <= 3; z++) k.set(x, 1, z, x == 0 ? PAPER : "");
        k.box(1, 1, -1, 1, 2, -1, POST);
        Model m = new Model(k, 0.8, 1, 0.6, 90, 0, 14, 1);
        m.rod(0, 0.9, 0, 0, 3.9, 0, 0.16, OAK).box(0, 0.95, 0, 0.7, 0.24, 0.3, "red_wool");
        for (int j = 0; j < 7; j++) m.rod(-0.24 + j * 0.08, 1, 0, -0.6 + j * 0.2, 0, 0, 0.17, "hay_block");
        for (int j = 0; j < 9; j++) k.loose(0.2 + j % 3 * 0.24, 1.12 + j / 3 * 0.1, -0.8 + j * 0.26, j % 2 == 0 ? WHITE : CREAM, j * 47, 6, j * 7, 0.6, 0.06, 0.44);
    }

    static void umbrellaStand(Kit k) {
        Model m = at(k, 0, 1, 0, 0, 1);
        for (int j = 0; j < 2; j++) m.hoop(0, 0.35 + j * 0.7, 0, 0.62, 0, 360, 8, 0.12, 0.7, j == 0 ? "hall_brass[axis=y]" : "gold_block");
        umbrella(m.part(0.1, 0.2, 0, 0, 6, 12, 1), "blue_wool");
        umbrella(m.part(-0.2, 0.2, 0.1, 40, -4, -14, 1), "red_wool");
        // One got left up to dry.
        Model u = new Model(k, 1.8, 1.9, 0.6, 20, 62, 20, 1);
        for (int j = 0; j < 8; j++) u.blade(Math.cos(j * 0.785) * 0.1, 0.7, Math.sin(j * 0.785) * 0.1, Math.cos(j * 0.785) * 1.2, 0.2, Math.sin(j * 0.785) * 1.2, 0.8, 0.06, 90 - j * 45, j % 2 == 0 ? BLACK : "gray_concrete");
        u.rod(0, 0.8, 0, 0, -1, 0, 0.08, OAK).box(0.12, -1, 0, 0.32, 0.1, 0.1, OAK);
    }

    private static void umbrella(Model m, String cloth) {
        m.rod(0, 0, 0, 0, 1.7, 0, 0.3, cloth).rod(0, 0.8, 0, 0, 1.7, 0, 0.38, cloth).rod(0, 1.7, 0, 0, 2.3, 0, 0.1, OAK).line(0.12, 0.12, OAK, 0, 2.3, 0, 0.08, 2.5, 0, 0.3, 2.5, 0, 0.36, 2.3, 0);
    }

    static void leftHat(Kit k) {
        k.col(0, 0, 1, 3, "hallwood_fence");
        Model m = at(k, 0, 1, 0, 0, 1);
        for (int j = 0; j < 4; j++) m.rod(0, 2.9, 0, Math.cos(j * 1.57 + 0.78) * 0.7, 3.3, Math.sin(j * 1.57 + 0.78) * 0.7, 0.12, WOOD);
        for (int q = 0; q < 2; q++) m.box(0, 3.4, 0, 1.2, 0.1, 1.2, q * 45, 0, 5, BLACK).box(0, 3.75, 0, 0.72, 0.66, 0.72, q * 45, 0, 5, BLACK).box(0, 3.52, 0, 0.76, 0.14, 0.76, q * 45, 0, 5, RED);
        // And the coat he'd go home in, and a scarf.
        m.box(0.5, 2.1, 0.5, 0.9, 1.9, 0.4, 45, 0, 0, LEATHER).box(0.5, 0.95, 0.5, 1.1, 0.6, 0.46, 45, 0, 0, LEATHER).box(-0.5, 2.2, 0.5, 0.3, 1.9, 0.14, -45, 0, 0, RED).box(-0.5, 1.3, 0.52, 0.3, 0.2, 0.15, -45, 0, 0, WHITE);
    }

    static void teaForTwo(Kit k) {
        HodFinds.table(k, -1, 1, 0).set(-2, 1, 0, stair("west")).set(2, 1, 0, stair("east")).set(0, 2, 0, "white_carpet");
        Model m = at(k, 0, 2.06, 0, 0, 1);
        for (int q = 0; q < 2; q++) m.box(0, 0.4, 0, 0.72, 0.62, 0.72, q * 45, 0, 0, "light_blue_concrete").box(0, 0.76, 0, 0.42, 0.12, 0.42, q * 45, 0, 0, WHITE);
        m.globe(0, 0.9, 0, 0.18, GOLD).line(0.17, 0.12, "light_blue_concrete", 0.3, 0.3, 0, 0.62, 0.5, 0, 0.7, 0.8, 0).line(0.1, 0.1, "light_blue_concrete", -0.3, 0.62, 0, -0.66, 0.6, 0, -0.6, 0.25, 0, -0.3, 0.2, 0);
        for (int s = -1; s <= 1; s += 2) for (int q = 0; q < 2; q++) m.box(s * 1.1, 0, 0.1, 0.6, 0.08, 0.6, q * 45, 0, 0, WHITE).box(s * 1.1, 0.24, 0.1, 0.36, 0.38, 0.36, q * 45, 0, 0, WHITE).box(s * 1.1, 0.44, 0.1, 0.28, 0.03, 0.28, q * 45, 0, 0, LEATHER);
    }

    static void pinnedMoth(Kit k) {
        k.box(-2, 1, 0, 2, 4, 0, WAINSCOT);
        Model m = at(k, 0, 2.9, 0.54, 0, 1);
        m.box(0, 0, 0, 3.2, 2.2, 0.08, CREAM);
        for (int s = -1; s <= 1; s += 2) {
            m.box(s * 1.6, 0, 0.05, 0.16, 2.4, 0.2, GOLD).box(0, s * 1.12, 0.05, 3.36, 0.16, 0.2, GOLD);
            m.box(s * 0.62, 0.26, 0.12, 1.1, 0.7, 0.05, 0, 0, s * -20, "orange_wool").box(s * 0.5, -0.34, 0.11, 0.8, 0.6, 0.05, 0, 0, s * 28, "orange_wool").box(s * 0.72, 0.3, 0.16, 0.34, 0.34, 0.04, 0, 0, 45, BLACK).box(s * 0.72, 0.3, 0.18, 0.16, 0.16, 0.04, 0, 0, 45, WHITE);
            m.rod(s * 0.05, 0.5, 0.15, s * 0.36, 0.85, 0.15, 0.06, LEATHER);
        }
        m.box(0, 0, 0.16, 0.22, 1, 0.14, LEATHER).rod(0, 0.1, 0.2, 0, 0.1, 0.6, 0.05, IRON).globe(0, 0.1, 0.6, 0.12, RED);
        k.loose(0, 1.5, 0.54, WHITE, 0, 0, 0, 1.2, 0.3, 0.05);
    }

    /** For a door that isn't in this section. */
    static void keyOnNail(Kit k) {
        k.box(-2, 1, 0, 2, 1, 0, WAINSCOT).box(-2, 2, 0, 2, 4, 0, PLASTER);
        Model m = new Model(k, 0, 3.5, 0.62, 0, 0, 5, 1);
        m.box(0, 0.5, -0.02, 0.12, 0.12, 0.3, IRON).part(0, 0.2, 0, 0, 90, 0, 1).hoop(0, 0, 0, 0.34, 0, 360, 10, 0.14, 0.14, GOLD);
        m.box(0, -0.75, 0, 0.16, 1.4, 0.14, GOLD).box(0, -0.2, 0, 0.34, 0.12, 0.2, GOLD).box(0.24, -1.25, 0, 0.36, 0.14, 0.12, GOLD).box(0.2, -1.0, 0, 0.28, 0.12, 0.12, GOLD);
        m.rod(0, 0.5, 0.05, -0.36, -0.4, 0.05, 0.05, "red_wool").box(-0.42, -0.65, 0.05, 0.36, 0.5, 0.05, CREAM);
    }

    static void halfLetter(Kit k) {
        HodFinds.desk(k, -2, 0).set(-2, 2, 0, LAMP).strew(3, 0.12, PAPER);
        Model m = at(k, -0.1, 2.03, 0.05, -12, 1);
        m.box(0, 0, 0, 1.3, 0.05, 1, WHITE);
        for (int j = 0; j < 4; j++) m.box(j == 3 ? -0.34 : -0.05, 0.04, -0.34 + j * 0.16, j == 3 ? 0.4 : 1, 0.02, 0.06, "gray_concrete");
        m.line(0.05, 0.03, "blue_concrete", -0.14, 0.05, 0.14, 0.05, 0.05, 0.2, -0.1, 0.05, 0.32, -0.28, 0.05, 0.34);
        // The pen's where the words stop.
        Model.feather(new Model(k, -0.35, 2.1, 0.2, 20, -10, 30, 1.7), 0.24, 8, WHITE, "blue_concrete", CREAM);
        for (int q = 0; q < 2; q++) m.box(1.15, 0.25, -0.1, 0.5, 0.46, 0.5, q * 45, 0, 0, "blue_stained_glass").box(1.15, 0.52, -0.1, 0.34, 0.12, 0.34, q * 45, 0, 0, BLACK);
    }

    /** It goes out of the door, and it's still taut. */
    static void measuringTape(Kit k) {
        Model m = at(k, 0, 1, 0, 0, 1);
        for (int q = 0; q < 4; q++) m.box(0, 0.75, 0, 0.6, 1.4, 0.58, 0, q * 45, 0, "red_terracotta");
        for (int s = -1; s <= 1; s += 2) m.box(s * 0.32, 0.75, 0, 0.06, 0.5, 0.5, 0, 45, 0, GOLD);
        m.box(0, 0.12, 3.2, 0.42, 0.04, 6, "yellow_concrete");
        for (int j = 0; j < 11; j++) m.box(j % 2 == 0 ? 0 : -0.1, 0.15, 0.8 + j * 0.5, j % 2 == 0 ? 0.4 : 0.2, 0.02, 0.06, BLACK);
    }
}
