package darktorch.abyss;

/** Those of Yesod's finds that are one thing by itself on an island: moonlit on violet, so they're ivory, gold and red. First drafts by Opus: they need Astra's review. */
final class YesodSights {
    private YesodSights() {}

    private static final String BRICK = "violet_bricks", STONE = "polished_violet_rock", WOOD = "birch_planks", POLE = "stripped_birch_wood", WET = "gravel|violet_silt|gravel", IVORY = "ivory", GOLD = "gold_block", IRON = "iron_block", RED = "red_wool", WHITE = "white_wool", BLACK = "black_concrete", DARK = "dark_oak_planks", HAY = "hay_block",
            ROPE = "white_terracotta", BONE = "bone_block[axis=y]", COPPER = "waxed_oxidized_copper";

    private static Model at(Kit k, double x, double y, double z, double yaw, double size) {
        return new Model(k, x, y, z, yaw, 0, 0, size);
    }

    /** Straw, in half of somebody's armour. It guards the wheat, and it takes it very seriously. */
    static void scarecrowKnight(Kit k) {
        k.patch(0, 0, 4, 0, "coarse_dirt").strew(5.4, 0.4, "moon_wheat").box(-1, 1, -1, 1, 1, 1, "air");
        Model m = new Model(k, 0, 1, 0, 16, 0, 5, 1);
        m.rod(0, 0, 0, 0, 5.4, 0, 0.3, POLE).rod(-2.4, 3.8, 0, 2.4, 3.8, 0, 0.26, POLE);
        m.box(0, 3, 0, 1.7, 1.9, 1, IRON).box(0, 3.1, 0.5, 1.2, 1.5, 0.24, IRON).box(0, 1.9, 0, 1.4, 0.5, 0.9, HAY).box(0, 1.5, 0, 1.9, 0.6, 1.1, RED).box(0, 4.05, 0, 1.2, 0.3, 0.8, HAY);
        for (int s = -1; s <= 1; s += 2) {
            m.box(s * 1.15, 3.9, 0, 0.8, 0.8, 1, IRON).box(s * 1.8, 3.8, 0, 0.9, 0.5, 0.5, HAY);
            for (int j = 0; j < 4; j++) m.rod(s * 2.2, 3.8, 0, s * 2.9, 3.5 + j * 0.22, (j - 1.5) * 0.24, 0.1, HAY);
        }
        m.box(0, 4.9, 0, 1.2, 1.3, 1.2, IRON).box(0, 5.65, 0, 0.9, 0.3, 0.9, IRON).box(0, 5, 0.62, 1.24, 0.2, 0.06, BLACK).box(0, 4.6, 0.62, 0.16, 0.6, 0.08, GOLD).line(0.34, 0.24, RED, 0, 5.7, 0, 0, 6.5, -0.3, 0, 6.5, -1, 0, 5.8, -1.6);
        // The lance, and a shield with the moon on it.
        m.rod(2.4, 0, 0.5, 2.7, 8, 0.4, 0.26, POLE).box(2.71, 8.3, 0.4, 0.26, 0.8, 0.26, IRON).box(3.2, 7.2, 0.4, 1, 0.8, 0.08, RED);
        Model s = m.part(-2.3, 3, 0.6, 0, 0, 0, 1);
        s.box(0, 0.2, 0, 1.5, 1.4, 0.24, "blue_wool").box(0, -0.75, 0, 1.06, 1.06, 0.23, 0, 0, 45, "blue_wool").box(-0.2, 0, 0.14, 0.24, 1, 0.1, WHITE).box(0.02, 0.5, 0.14, 0.5, 0.24, 0.1, WHITE).box(0.02, -0.5, 0.14, 0.5, 0.24, 0.1, WHITE);
    }

    /** With a piece out of the rim for the neck. He was told that it was a helmet. */
    static void barbersBasin(Kit k) {
        k.disc(0, 0, 2.6, 0, STONE).col(0, 0, 1, 2, "birch_log[axis=y]");
        Model m = new Model(k, 0, 4.4, 0, 0, 58, 0, 1);
        for (int q = 0; q < 3; q++) m.box(0, -0.6, 0, 2, 0.24, 1.15, q * 60, 0, 0, GOLD);
        m.hoop(0, -0.3, 0, 1.2, 0, 360, 12, 0.24, 0.6, GOLD).hoop(0, 0.05, 0, 1.9, 120, 420, 14, 1, 0.2, GOLD);
        k.loose(0, 3.5, -0.1, POLE, 0, 0, 0, 0.4, 1, 0.4).loose(1.9, 1.5, 1.3, WHITE, 24, 0, 0, 1.4, 0.24, 0.8);
        // The razor, and the soap.
        at(k, -1.7, 1.1, 1.6, 30, 1).box(0, 0, 0, 1.5, 0.14, 0.4, IRON).box(-1.2, 0.05, 0.3, 1.2, 0.2, 0.26, 40, 0, 0, BLACK).box(0.4, 0.2, 1, 0.6, 0.4, 0.44, "pink_wool");
    }

    /** One sail of a mill, and what went into it. */
    static void lanceSail(Kit k) {
        k.disc(0, 0, 4, 0, "violet_rock|gravel");
        Model m = new Model(k, -4, 1.2, -0.6, 0, -8, 58, 1);
        m.rod(0, 0, 0, 0, 10, 0, 0.44, DARK).rod(1.8, 1.6, 0, 1.8, 9.8, 0, 0.2, DARK).rod(-0.9, 1.6, 0, -0.9, 9.8, 0, 0.2, DARK);
        for (int j = 0; j < 9; j++) m.rod(-0.9, 1.7 + j, 0, 1.8, 1.7 + j, 0, 0.2, DARK);
        for (int j = 0; j < 8; j++) if (j != 3 && j != 4) m.box(0.45, 2.2 + j, -0.14, 2.6, 0.96, 0.08, WHITE);
        m.box(1.3, 5.4, -0.14, 0.9, 0.8, 0.08, 0, 0, 20, WHITE).box(-0.5, 6.3, -0.14, 0.7, 0.9, 0.08, 0, 0, -20, WHITE);
        // The lance has gone clean through, and broken.
        Model l = new Model(k, 1.6, 1.3, 4.6, 0, -56, 6, 1);
        l.rod(0, 0, 0, 0, 7.4, 0, 0.34, RED).rod(0, 0, 0, 0, 1.4, 0, 0.44, WHITE).box(0, 1.6, 0, 1, 0.34, 1, GOLD).rod(0, 7.4, 0, 0.3, 8.2, 0, 0.18, RED);
        new Model(k, 3.6, 1.2, 2, 70, 90, 0, 1).rod(0, 0, 0, 0, 2.4, 0, 0.32, RED).box(0, 2.7, 0, 0.36, 0.8, 0.36, IRON);
    }

    static void stuckCrook(Kit k) {
        k.patch(0, 0, 3, 0, "grass_block").strew(5, 0.4, "short_grass|white_tulip");
        Model m = new Model(k, 0, 1, 0, 8, 0, 6, 1);
        m.rod(0, 0, 0, 0, 6, 0, 0.36, IVORY).line(0.36, 0.28, IVORY, 0, 6, 0, 0.1, 7, 0, 0.7, 7.8, 0, 1.6, 7.9, 0, 2.2, 7.2, 0, 2, 6.4, 0, 1.4, 6.3, 0);
        for (int j = 0; j < 3; j++) m.box(0, 4 + j * 0.34, 0, 0.5, 0.2, 0.5, j == 1 ? GOLD : RED);
        // A little bell on it, for the sheep to follow.
        Model.bell(m.part(1.7, 4.8, 0, 0, 0, -4, 1.2), GOLD, "yellow_terracotta");
        k.mob(3, 1, 2, "minecraft:sheep");
    }

    static void innSign(Kit k) {
        k.disc(0, 0, 2.6, 0, BRICK).col(-1, 0, 1, 7, "birch_log[axis=y]").box(0, 7, 0, 3, 7, 0, "birch_log[axis=x]").sign(-1, 2, 1, "birch_wall_sign[facing=south]", "inn", 3).set(0, 1, 1, "lantern").set(3, 1, 1, "barrel[facing=up]").box(-4, 1, 2, -2, 1, 2, "birch_slab");
        // The board swings from two chains: a bed, under the moon, on blue.
        Model m = new Model(k, 1.9, 4.6, 0.5, 0, 0, -5, 1);
        m.box(0, 0, 0, 3.6, 2.7, 0.24, "blue_concrete");
        for (int s = -1; s <= 1; s += 2) m.box(s * 1.8, 0, 0, 0.26, 3, 0.4, GOLD).box(0, s * 1.4, 0, 3.8, 0.26, 0.4, GOLD).rod(s * 1.3, 1.5, 0, s * 1.3, 2.6, 0, 0.14, IRON);
        for (int f = -1; f <= 1; f += 2) m.box(-0.1, -0.7, f * 0.15, 2.4, 0.4, 0.1, RED).box(-0.95, -0.4, f * 0.15, 0.7, 0.34, 0.1, WHITE).box(-1.35, -0.55, f * 0.15, 0.2, 1.1, 0.1, WOOD).box(1.2, -0.75, f * 0.15, 0.2, 0.7, 0.1, WOOD).box(0.7, 0.6, f * 0.15, 0.24, 0.8, 0.1, "yellow_concrete").box(0.9, 0.95, f * 0.15, 0.44, 0.22, 0.1, "yellow_concrete").box(0.9, 0.25, f * 0.15, 0.44, 0.22, 0.1, "yellow_concrete");
        k.set(3, 2, 1, "candle[candles=2,lit=true]");
    }

    /** How far it is depends on the night. */
    static void moonMilestone(Kit k) {
        k.disc(0, 0, 2.6, 0, BRICK).box(-1, 1, 0, 1, 3, 0, "whitewash");
        Model m = at(k, 0, 1, 0, 0, 1);
        for (int j = 0; j < 7; j++) m.box(Math.cos(j * 0.449 + 0.22) * 0.75, 3 + Math.sin(j * 0.449 + 0.22) * 0.75, 0, 1.5, 1.5, 0.98, 0, 0, 45 - Math.toDegrees(j * 0.449), "whitewash");
        // The moon going from full to nothing, and round again.
        moon(m.part(0, 3.05, 0.5, 0, 0, 0, 1), 0.72, 0);
        for (int j = 0; j < 3; j++) moon(m.part(-0.95 + j * 0.95, 1.6, 0.5, 0, 0, 0, 1), 0.4, j == 0 ? -1 : j == 1 ? 2 : 1);
        m.box(0, 0.65, 0.5, 2, 0.14, 0.1, BLACK).box(-0.5, 0.35, 0.5, 0.8, 0.12, 0.1, BLACK);
        k.set(-2, 1, 1, "candle[candles=3,lit=true]").strew(4, 0.2, "moon_wheat");
    }

    /** A round moon on a wall: lit all over for 0, its left or right half for -1 and 1, none of it for 2. */
    private static void moon(Model m, double r, int lit) {
        for (int q = 0; q < 4; q++) m.box(0, 0, 0, r * 2, r * 0.83, 0.1, 0, 0, q * 45, lit == 0 ? "yellow_concrete" : BLACK);
        if (lit == 1 || lit == -1) m.box(lit * r * 0.45, 0, 0.04, r * 0.8, r * 1.4, 0.1, "yellow_concrete").box(lit * r * 0.24, 0, 0.04, r * 0.4, r * 1.9, 0.1, "yellow_concrete");
    }

    static void loneAnchor(Kit k) {
        k.patch(0, 0, 4.6, 0, WET);
        Model m = new Model(k, 0.8, 0.7, 0, 14, 0, -24, 1);
        m.rod(0, 0.4, 0, 0, 7, 0, 0.6, IRON).rod(-1.9, 6, 0, 1.9, 6, 0, 0.44, DARK).globe(-1.9, 6, 0, 0.7, DARK).globe(1.9, 6, 0, 0.7, DARK).line(0.66, 0.5, IRON, -2.9, 2.7, 0, -2.2, 1.2, 0, -1, 0.4, 0, 0, 0.2, 0, 1, 0.4, 0, 2.2, 1.2, 0, 2.9, 2.7, 0);
        for (int s = -1; s <= 1; s += 2) m.box(s * 2.6, 2.6, 0, 1.5, 0.4, 0.6, 0, 0, s * -30, IRON).box(s * 2.9, 3, 0, 0.7, 0.7, 0.4, 0, 0, 45, IRON);
        m.part(0, 7.6, 0, 0, 90, 0, 1).hoop(0, 0, 0, 0.66, 0, 360, 10, 0.26, 0.26, IRON);
        // Its chain goes off over the edge, and there's no ship on the end.
        Model.chain(at(k, 0, 1, 0, 0, 1), 0.6, IRON, null, -1, -1.9, 6.5, -0.4, -3, 3, 0.8, -3.2, 0.4, 2, -1.4, 0.3, 3.4, 1.4, 0.3, 3, 4.6, 0.3, 4);
        k.strew(5, 0.15, "dead_tube_coral_fan[waterlogged=false]");
    }

    static void dryingNet(Kit k) {
        k.patch(0, 0, 5, 0, WET).col(-5, 0, 1, 6, "birch_log[axis=y]").col(5, 0, 1, 6, "birch_log[axis=y]");
        Model m = at(k, 0, 1, 0.3, 0, 1);
        m.line(0.24, 0.24, ROPE, -4.6, 5.6, 0, -2.4, 5, 0, 0, 4.8, 0, 2.4, 5, 0, 4.6, 5.6, 0);
        for (int j = -5; j <= 5; j++) for (int s = -1; s <= 1; s += 2) m.rod(j * 0.8, 5 + Math.abs(j) * 0.05, 0.04 * s, Math.max(-4.4, Math.min(4.4, j * 0.8 + s * 2.2)), 1.4, 0.04 * s, 0.09, ROPE);
        // Floats along the top of it, and what it brought up.
        for (int j = 0; j < 7; j++) m.globe(-4 + j * 1.33, 5 + Math.abs(j - 3) * 0.17, 0.1, 0.6, j % 2 == 0 ? RED : "orange_wool");
        fish(m.part(-1.8, 2.6, 0.3, 0, 0, 30, 1), "light_blue_concrete");
        fish(m.part(1.4, 3.3, 0.3, 0, 0, -24, 1.2), IRON);
        m.box(3, 2.3, 0.3, 0.9, 1, 0.2, 0, 0, 15, "green_wool");
    }

    private static void fish(Model m, String of) {
        m.box(0, 0, 0, 1.4, 0.6, 0.3, of).box(0, -0.16, 0, 1.2, 0.3, 0.34, "white_concrete").box(0.8, 0, 0, 0.44, 0.44, 0.24, 0, 0, 45, of).box(-0.95, 0, 0, 0.55, 0.55, 0.16, 0, 0, 45, of).box(0.65, 0.1, 0.13, 0.15, 0.15, 0.1, BLACK);
    }

    /** Smallest to largest. The tide doesn't do that. */
    static void shellsInOrder(Kit k) {
        k.box(-5, 0, -1, 5, 0, 2, WET);
        double x = -5;
        for (int j = 0; j < 5; j++) {
            double s = 0.75 + j * 0.42;
            x += s * 0.75;
            Model m = new Model(k, x, 0.95, 0.4, 0, -10, 0, s);
            // A spiral, drawn in as it goes round.
            for (int q = 0; q < 15; q++) {
                double a = q * 0.62, r = 0.95 * Math.exp(-q * 0.13), b = a + 0.62, u = 0.95 * Math.exp(-(q + 1) * 0.13);
                m.rod(-Math.cos(a) * r, 1 + Math.sin(a) * r, 0.12 * q / 6, -Math.cos(b) * u, 1 + Math.sin(b) * u, 0.12 * (q + 1) / 6, 0.42 * Math.exp(-q * 0.13) + 0.03, q % 3 == 2 ? "orange_terracotta" : IVORY);
            }
            m.box(-1.02, 0.86, 0, 0.7, 0.5, 0.66, 0, 0, -10, "pink_terracotta");
            x += s * 0.8;
        }
    }

    static void drownedBell(Kit k) {
        k.patch(0, 0, 5, 0, WET).ball(1, 1, 0, 1.4, 1.4, 1.4, "violet_silt");
        Model.bell(new Model(k, 1.7, 0.6, 0, -12, 0, -34, 7.4), COPPER, "waxed_weathered_copper");
        // It has been down there long enough to be lived on.
        Model m = new Model(k, 1.7, 0.6, 0, -12, 0, -34, 1);
        for (int j = 0; j < 8; j++) m.globe(Math.cos(j * 2.4) * 2.2, 1 + j * 0.5, 2.1 - j * 0.12, 0.44 + j % 3 * 0.16, j % 2 == 0 ? "white_concrete" : "pink_terracotta");
        k.set(3, 1, 3, "sea_pickle[pickles=4,waterlogged=false]").strew(5, 0.2, "sea_pickle[pickles=2,waterlogged=false]|dead_tube_coral_fan[waterlogged=false]");
    }

    /** She's looking out to where the sea was. */
    static void figurehead(Kit k) {
        k.patch(0, 0, 5, 0, WET);
        Model h = at(k, 0, 1, 0, 0, 1);
        // The bow of the ship, and that's all there is of it.
        for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 6; j++) h.blade(-5, 0.4 + j * 0.7, s * (1.3 + j * 0.22), 1.2 + j * 0.42, 0.7 + j * 0.8, s * 0.16, 0.2, 0.86, 90, j % 2 == 0 ? DARK : "spruce_planks");
        h.rod(0.6, 0, 0, 3.4, 5.4, 0, 0.6, DARK).rod(2.6, 5, 0, 6.6, 7.4, 0, 0.44, DARK).box(-1.2, 4.3, 0, 4.4, 0.24, 2.2, "spruce_planks");
        Model m = new Model(k, 3.1, 2.6, 0, 90, 24, 0, 1);
        m.box(0, 0.6, 0, 1.2, 1.6, 0.9, WHITE).box(0, -0.5, -0.1, 0.9, 1, 0.7, "light_blue_wool").box(0, 1.8, 0, 1, 1, 0.76, WHITE).box(0, 2.4, 0, 1.4, 0.4, 0.7, ROPE).box(0, 3.1, 0.06, 0.8, 0.9, 0.8, ROPE).box(0, 1.2, 0, 1.24, 0.24, 0.94, GOLD);
        m.box(0, 3.3, -0.2, 1.1, 1, 0.8, "yellow_wool").box(0, 2.3, -0.6, 1.1, 2, 0.5, 0, 14, 0, "yellow_wool").box(-0.18, 3.2, 0.48, 0.12, 0.14, 0.05, BLACK).box(0.18, 3.2, 0.48, 0.12, 0.14, 0.05, BLACK).box(0, 2.9, 0.48, 0.24, 0.1, 0.05, RED).box(0, 3.75, 0, 1.14, 0.2, 1.1, GOLD);
        for (int s = -1; s <= 1; s += 2) m.rod(s * 0.65, 2.4, 0, s * 0.8, 1.5, 0.5, 0.36, ROPE).rod(s * 0.8, 1.5, 0.5, s * 0.1, 1.9, 0.9, 0.32, ROPE);
        m.globe(0, 2, 1, 0.6, "sea_lantern");
    }

    static void mistLantern(Kit k) {
        k.patch(0, 0, 3, 0, WET).ball(0, 0, 0, 1.6, 1.4, 1.6, "cobblestone|andesite").col(0, 0, 1, 6, "birch_log[axis=y]");
        Model m = at(k, 0, 1, 0, 0, 1);
        m.line(0.4, 0.3, DARK, 0, 5.6, 0, 0.8, 6.5, 0, 2, 6.6, 0, 2.3, 6, 0).rod(2.3, 6, 0, 2.3, 5.4, 0, 0.14, IRON);
        Model l = m.part(2.3, 2.7, 0, 0, 0, 3, 1);
        l.box(0, 2.5, 0, 1, 0.4, 1, BLACK).box(0, 2.2, 0, 1.8, 0.26, 1.8, BLACK).box(0, 0.1, 0, 1.8, 0.24, 1.8, BLACK).box(0, 1.15, 0, 1.35, 1.9, 1.35, "light_blue_stained_glass").box(0, 0.8, 0, 0.6, 1, 0.6, "sea_lantern");
        for (int j = 0; j < 4; j++) l.rod(j % 2 * 1.5 - 0.75, 0.1, j / 2 * 1.5 - 0.75, j % 2 * 1.5 - 0.75, 2.2, j / 2 * 1.5 - 0.75, 0.18, BLACK);
        k.set(2, 5, 0, "minecraft:light[level=13]").strew(4, 0.1, "sea_pickle[pickles=1,waterlogged=false]");
    }

    /** One. Whatever it's out of would have reached from here to the next island. */
    static void vertebra(Kit k) {
        k.patch(0, 0, 4.6, 0, WET).box(0, 1, 0, 0, 2, 0, BONE);
        Model m = new Model(k, 0, 2.9, 0.2, 10, 78, 0, 1);
        for (int q = 0; q < 3; q++) m.box(0, 0, 0, 3.2, 1.7, 1.85, q * 60, 0, 0, BONE).box(0, 0.9, 0, 2.7, 0.14, 1.56, q * 60, 0, 0, "white_concrete").box(0, 1, 0, 1, 0.1, 0.58, q * 60, 0, 0, "gray_concrete");
        // The spine is up, and the two wings are out to the sides.
        m.blade(0, 0, -1.4, 0, -0.6, -4.8, 1, 0.5, 90, BONE).box(0, 0, -2.2, 1.5, 0.9, 0.9, BONE);
        for (int s = -1; s <= 1; s += 2) m.blade(s * 1.4, 0, -0.4, s * 4.6, -0.6, -1.4, 0.6, 1, 0, BONE).box(s * 0.95, 0.2, -1.8, 0.5, 1.6, 0.9, 0, 20, s * 20, BONE);
        k.strew(5, 0.15, "dead_tube_coral_fan[waterlogged=false]");
    }

    static void singleBoot(Kit k) {
        k.patch(0, 0, 4, 0, WET);
        Model.boot(new Model(k, 0, 1, -0.6, -42, 0, 5, 3.4), "brown_wool", DARK, 1.15);
        Model m = new Model(k, 0, 1, -0.6, -42, 0, 5, 1);
        m.box(0, 4.3, -0.9, 1.5, 0.3, 1.8, ROPE).box(0, 1.4, 1.3, 1.36, 0.24, 0.5, GOLD);
        // Something has grown in it, and something has moved in.
        for (int j = 0; j < 5; j++) m.rod(-0.3 + j * 0.15, 4.3, -0.9, -1.2 + j * 0.6, 5.6 + j * 2 % 3 * 0.5, -0.8 + j % 2 * 0.4, 0.18, "lime_terracotta");
        m.box(1.2, 0.2, 2, 0.9, 0.4, 0.7, "orange_concrete").rod(1.6, 0.3, 2.2, 2, 0.6, 2.7, 0.2, "orange_concrete").rod(0.9, 0.3, 2.3, 0.8, 0.6, 2.9, 0.2, "orange_concrete");
        k.strew(4.6, 0.15, "sea_pickle[pickles=2,waterlogged=false]");
    }

    static void ivoryHare(Kit k) {
        k.disc(0, 0, 3, 0, IVORY).box(-1, 1, -1, 1, 1, 1, IVORY);
        Model m = at(k, 0, 2, 0, 24, 1);
        // Sat up, with its ears up. It's blindfolded.
        m.box(0, 0.8, -0.6, 1.7, 1.6, 1.7, "white_concrete").box(0, 1.8, -0.1, 1.3, 1.7, 1.2, 0, -12, 0, "white_concrete").box(0, 3, 0.3, 1.1, 1.1, 1.3, "white_concrete").box(0, 2.8, 0.95, 0.7, 0.6, 0.4, "white_concrete").box(0, 2.95, 1.18, 0.24, 0.16, 0.08, "pink_terracotta");
        for (int s = -1; s <= 1; s += 2) m.blade(s * 0.3, 3.4, 0, s * 0.6, 5.9, -0.4, 0.5, 0.24, 0, "white_concrete").blade(s * 0.3, 3.7, 0.12, s * 0.55, 5.6, -0.24, 0.26, 0.1, 0, "pink_terracotta").rod(s * 0.4, 1.7, 0.4, s * 0.4, 0.1, 0.8, 0.36, "white_concrete").box(s * 0.75, 0.22, 0.5, 0.5, 0.44, 1.5, "white_concrete");
        m.globe(0, 0.7, -1.6, 0.7, WHITE).box(0, 3.15, 0.3, 1.2, 0.34, 1.4, BLACK).rod(0.2, 3.15, -0.4, 0.7, 2.4, -1.1, 0.24, BLACK).rod(-0.1, 3.15, -0.4, -0.3, 2.3, -1.2, 0.24, BLACK);
    }

    /** True dreams come by the gate of horn, and false ones by the gate of ivory. This one has a post of each. */
    static void ivoryDoor(Kit k) {
        k.box(-2, 0, -2, 2, 0, 2, IVORY).col(-2, 0, 1, 5, "horn").col(2, 0, 1, 5, IVORY).box(-2, 6, 0, 0, 6, 0, "horn").box(1, 6, 0, 2, 6, 0, IVORY);
        // Half open, on nothing.
        Model m = new Model(k, -1.4, 1, 0.3, -52, 0, 0, 1);
        m.box(1.4, 2.4, 0, 2.7, 4.7, 0.3, IVORY);
        for (int f = -1; f <= 1; f += 2) for (int j = 0; j < 4; j++) m.box(0.8 + j % 2 * 1.2, 1.4 + j / 2 * 2.1, f * 0.12, 0.85, 1.6, 0.16, "blue_concrete");
        m.globe(2.5, 2.3, 0.3, 0.4, GOLD).globe(2.5, 2.3, -0.3, 0.4, GOLD).box(0.05, 1, 0, 0.2, 0.5, 0.44, GOLD).box(0.05, 4, 0, 0.2, 0.5, 0.44, GOLD);
        k.set(0, 3, 0, "minecraft:light[level=10]");
    }

    /** It's warm. */
    static void openBed(Kit k) {
        k.box(-3, 0, -3, 3, 0, 3, "white_concrete|ivory|ivory");
        Model m = at(k, 0, 1, 0, -10, 1);
        m.box(0, 0.7, 0, 3.4, 0.6, 5, IVORY).box(0, 1.8, -2.6, 3.8, 3.4, 0.4, IVORY).box(0, 1.1, 2.6, 3.8, 1.8, 0.4, IVORY).box(0, 1.25, 0, 3.2, 0.6, 4.8, "white_concrete");
        for (int j = 0; j < 4; j++) m.box(j % 2 * 3.8 - 1.9, 1.7, j / 2 * 5.2 - 2.6, 0.5, 3.6 - j / 2 * 1.2, 0.5, IVORY).globe(j % 2 * 3.8 - 1.9, 3.8 - j / 2 * 1.2, j / 2 * 5.2 - 2.6, 0.6, GOLD);
        m.box(0, 1.75, -1.7, 2.2, 0.5, 1, 0, -14, 0, WHITE).box(0, 1.65, 1.2, 3.5, 0.3, 2.5, "blue_wool").box(-0.9, 1.75, -0.3, 1.7, 0.3, 1, 0, 0, 0, "blue_wool");
        // The covers thrown back on one side, down to the floor.
        m.box(1.2, 1.95, 0.1, 1.5, 0.24, 1.6, 24, 0, 20, "light_blue_wool").box(1.95, 1.1, 0.7, 0.24, 1.6, 2, 10, 0, 8, "blue_wool").box(2.5, 0.2, 0.9, 1.1, 0.24, 1.7, "blue_wool");
        k.set(-3, 1, -2, "birch_log[axis=y]").set(-3, 2, -2, "candle[candles=1,lit=true]");
    }

    static void ivoryTable(Kit k) {
        k.disc(0, 0, 4, 0, IVORY).set(0, 1, 0, IVORY);
        Model m = at(k, 0, 1, 0, 0, 1);
        for (int q = 0; q < 3; q++) m.box(0, 1.75, 0, 3.8, 0.3, 2.2, q * 60, 0, 0, IVORY).box(0, 1.93, 0, 3.2, 0.08, 1.85, q * 60, 0, 0, RED);
        m.box(0, 0.9, 0, 0.8, 1.6, 0.8, IVORY);
        // Everything on it is carved. The bread too.
        m.box(-0.7, 2.25, 0.5, 1.3, 0.55, 0.65, 24, 0, 0, IVORY).box(-0.7, 2.55, 0.5, 1, 0.14, 0.44, 24, 0, 0, "white_concrete").box(0.8, 2.1, 0.7, 0.4, 0.14, 0.4, GOLD).rod(0.8, 2.1, 0.7, 0.8, 2.7, 0.7, 0.16, GOLD).box(0.8, 2.95, 0.7, 0.6, 0.6, 0.6, GOLD);
        m.box(0.1, 2.5, -0.7, 0.9, 1, 0.9, IVORY).box(0.1, 3.2, -0.7, 0.44, 0.6, 0.44, IVORY).box(0.1, 3.5, -0.7, 0.6, 0.14, 0.6, GOLD);
        for (int s = -1; s <= 1; s += 2) {
            Model c = m.part(s * 3.1, 0, 0.5, s * -80, 0, 0, 1);
            c.box(0, 1, 0, 1.3, 0.24, 1.3, IVORY).box(0, 2.1, -0.56, 1.3, 2.2, 0.2, IVORY).box(0, 2.3, -0.44, 0.8, 1.2, 0.1, RED);
            for (int j = 0; j < 4; j++) c.rod(j % 2 - 0.5, 0, j / 2 - 0.5, j % 2 - 0.5, 1, j / 2 - 0.5, 0.2, IVORY);
        }
    }

    /** One of them came home. */
    static void blackSheep(Kit k) {
        k.ring(0, 0, 5, 6, 1, "cobblestone_wall").box(0, 1, 5, 0, 1, 6, "air").set(0, 1, 5, "birch_fence_gate[facing=south,open=true]").disc(0, 0, 5, 0, "grass_block").set(-3, 1, -2, "hay_block").set(-3, 1, -3, "hay_block").set(-3, 2, -2, "hay_block").set(3, 1, 2, "water_cauldron[level=2]").mob(3, 1, -1, "minecraft:sheep");
        // The one it's all about, on the wall and looking out.
        Model m = at(k, 0, 1, -0.4, 30, 1.25);
        m.box(0, 1.6, 0, 1.6, 1.4, 2.2, "black_wool").box(0, 2.2, 0, 1.2, 0.5, 1.8, "black_wool").box(0, 2.3, 1.4, 0.8, 0.9, 0.9, 0, 10, 0, "gray_concrete").box(0, 2.75, 1.2, 0.9, 0.4, 0.8, "black_wool");
        for (int s = -1; s <= 1; s += 2) m.box(s * 0.62, 2.45, 1.2, 0.5, 0.2, 0.3, 0, 0, s * 24, "gray_concrete").box(s * 0.41, 2.4, 1.6, 0.05, 0.2, 0.2, "yellow_concrete").rod(s * 0.5, 1, 0.7, s * 0.5, 0, 0.7, 0.32, "gray_concrete").rod(s * 0.5, 1, -0.7, s * 0.5, 0, -0.7, 0.32, "gray_concrete");
        m.box(0, 1.75, 1.2, 0.9, 0.2, 0.7, RED).globe(0, 1.55, 1.6, 0.34, GOLD);
    }
}
