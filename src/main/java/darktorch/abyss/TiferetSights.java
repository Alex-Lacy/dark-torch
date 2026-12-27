package darktorch.abyss;

/** Those of Tiferet's finds that are one thing by itself on an island. First drafts by Opus: they need Astra's review. */
final class TiferetSights {
    private TiferetSights() {}

    private static final String STONE = "bethel_stone", BRICK = "bethel_bricks", POLISHED = "polished_bethel_stone", CHISELED = "chiseled_bethel_stone", LOG = "heartwood_log[axis=y]", BARE = "stripped_heartwood_log[axis=y]", WOOD = "heartwood_planks", LEAF = "heartwood_leaves", GOLD = "gold_block", IRON = "iron_block",
            DARK = "dark_oak_planks", BLACK = "black_concrete", CLAY = "terracotta", BONE = "bone_block[axis=y]", MUD = "mud|packed_mud|mud", TURF = "sun_moss|grass_block|sun_moss";

    private static Model at(Kit k, double x, double y, double z, double yaw, double size) {
        return new Model(k, x, y, z, yaw, 0, 0, size);
    }

    /** Everything is finished but the face, which is still a block. */
    static void noFace(Kit k) {
        k.disc(0, 0, 3.6, 0, POLISHED).box(-1, 1, -1, 1, 1, 1, CHISELED);
        TiferetFinds.statue(k, 0, 2, 0, 0, 2.5, STONE, false, 10);
        k.loose(0, 7.3, 0.1, STONE, 9, 0, 0, 1.7, 1.7, 1.6);
        // The scaffold's still up, with the chisel left in the stone.
        k.col(3, 1, 1, 5, "scaffolding").col(3, 0, 1, 5, "scaffolding").strew(5, 0.2, "stone_button[face=floor]");
        at(k, 0.55, 7.6, 1.2, 0, 1).rod(0, 0, -0.4, 0.3, 0.3, 1, 0.2, IRON).box(0.33, 0.33, 1.1, 0.34, 0.34, 0.3, "red_wool");
    }

    static void mallet(Kit k) {
        k.disc(0, 0, 4, 0, STONE).box(-2, 1, -2, 1, 2, 1, STONE).box(0, 2, 0, 1, 2, 1, "air");
        // A chisel standing in the cut, and the mallet let fall against the block.
        at(k, -0.4, 2.8, 0.2, 10, 1).box(0, 0.6, 0, 0.6, 1.4, 0.2, IRON).box(0, 1.7, 0, 0.36, 1, 0.36, IRON).box(0, 2.7, 0, 0.56, 1.2, 0.56, "red_terracotta").box(0, 3.4, 0, 0.7, 0.24, 0.7, GOLD);
        Model m = new Model(k, 2.7, 1.2, 2.2, -20, 0, -38, 1);
        m.rod(0, 0, 0, 0, 4.2, 0, 0.42, BARE);
        for (int q = 0; q < 2; q++) m.box(0, 4.8, 0, 3.2, 1.7, 1.7, 0, q * 45, 0, DARK).box(-1.35, 4.8, 0, 0.3, 1.8, 1.8, 0, q * 45, 0, IRON).box(1.35, 4.8, 0, 0.3, 1.8, 1.8, 0, q * 45, 0, IRON);
        k.strew(5, 0.2, "stone_button[face=floor]");
    }

    /** The rest of it is gone, but for the hem of a robe. */
    static void feet(Kit k) {
        k.disc(0, 0, 4, 0, POLISHED).box(-2, 1, -2, 2, 1, 2, CHISELED);
        for (int side = -1; side <= 1; side += 2) {
            Model m = at(k, side * 1.15, 2, 0, side * -8, 2.2);
            m.box(0, 0.16, 0.12, 0.62, 0.32, 1.1, "smooth_sandstone").box(0, 0.36, -0.1, 0.54, 0.24, 0.7, "smooth_sandstone").box(0, 0.8 + (side < 0 ? 0.3 : 0), -0.3, 0.46, side < 0 ? 1.7 : 1.1, 0.48, "smooth_sandstone").box(0.06, side < 0 ? 1.95 : 1.35, -0.32, 0.36, 0.24, 0.36, 20, 14, 16, "smooth_sandstone");
            for (int t = 0; t < 5; t++) {
                double x = side * (-0.24 + t * 0.125), w = t == 0 ? 0.17 : 0.11;
                m.box(x, 0.13, 0.76 - t * 0.045, w, 0.24, 0.3, "smooth_sandstone").box(x, 0.22, 0.86 - t * 0.045, w * 0.7, 0.07, 0.1, "white_terracotta");
            }
            for (int j = 0; j < 2; j++) m.box(0, 0.5 - j * 0.16, 0.1 + j * 0.3, 0.68, 0.1, 0.14, 0, -20, 0, GOLD);
        }
        k.loose(0, 2.6, -1.6, STONE, 0, 0, 0, 4.2, 1.2, 0.7).loose(3.6, 1.5, 2, STONE, 30, 20, 40, 1.3, 1.1, 1).loose(-3.6, 1.4, 1.8, "smooth_sandstone", 70, 0, 12, 0.8, 0.8, 1.9);
    }

    static void turnedAway(Kit k) {
        k.disc(0, 0, 5, 0, POLISHED).box(-4, 1, -1, -2, 1, 1, CHISELED).box(2, 1, -1, 4, 1, 1, CHISELED);
        TiferetFinds.statue(k, -3, 2, 0, 90, 2.1, STONE, true, 4);
        TiferetFinds.statue(k, 3, 2, 0, -90, 2.1, STONE, true, 4);
        // What they quarrelled over: a gold ring, broken between them.
        Model m = new Model(k, 0, 1.2, 0, 0, 0, 0, 1);
        m.hoop(-0.5, 0, 0, 0.9, 90, 270, 8, 0.24, 0.24, GOLD).hoop(0.5, 0, 0.3, 0.9, -90, 90, 8, 0.24, 0.24, GOLD);
    }

    /** Lunch, on what was going to be a temple. */
    static void drumTable(Kit k) {
        k.disc(0, 0, 4.6, 0, POLISHED);
        Model m = at(k, 0, 1, 0, 8, 1);
        for (int q = 0; q < 3; q++) m.box(0, 0.75, 0, 3.4, 1.5, 3.4, q * 30, 0, 0, "bethel_pillar[axis=y]");
        for (int q = 0; q < 2; q++) m.box(0, 1.55 + q * 0.005, 0, 2.9, 0.1, 2.9, 45 * q + 10, 0, 0, "red_wool");
        // Bread, a cheese with a slice out of it, a jug and two cups.
        m.box(-0.7, 1.9, 0.6, 1.3, 0.55, 0.6, 24, 0, 0, "brown_terracotta").box(-0.7, 2.18, 0.6, 1.1, 0.12, 0.44, 24, 0, 0, "orange_terracotta").box(0.8, 1.85, 0.5, 0.9, 0.5, 0.9, "yellow_concrete").box(1, 1.86, 0.75, 0.55, 0.52, 0.5, "yellow_wool");
        m.box(0.2, 2.1, -0.7, 0.9, 0.9, 0.9, 20, 0, 0, "blue_terracotta").box(0.2, 2.7, -0.7, 0.45, 0.5, 0.45, 20, 0, 0, "blue_terracotta").box(0.2, 3, -0.7, 0.62, 0.14, 0.62, 20, 0, 0, "white_wool").line(0.14, 0.14, "blue_terracotta", 0.4, 2.8, -0.6, 0.95, 2.7, -0.5, 0.65, 2.1, -0.55);
        for (int s = -1; s <= 1; s += 2) m.box(s * 0.95, 1.8, -0.5 * s - 0.4, 0.3, 0.42, 0.3, GOLD);
        for (int j = 0; j < 4; j++) for (int q = 0; q < 2; q++) m.box(Math.cos(j * 1.57 + 0.6) * 3.2, 0.42, Math.sin(j * 1.57 + 0.6) * 3.2, 1.2, 0.84, 1.2, q * 45, 0, 0, "bethel_pillar[axis=y]");
        k.set(0, 1, 0, "bethel_pillar[axis=y]");
    }

    static void staffAndShell(Kit k) {
        k.disc(0, 0, 3.4, 0, STONE).ball(0, 1, -1, 2.2, 1.6, 1.6, STONE);
        Model m = new Model(k, 1.4, 1, 0.8, 0, -10, -8, 1);
        m.rod(0, 0, 0, 0, 7, 0, 0.3, BARE).globe(0, 7.1, 0, 0.6, BARE).globe(0, 6.4, 0, 0.5, BARE).box(0, 0.15, 0, 0.36, 0.3, 0.36, IRON);
        // The gourd, on a red cord.
        m.rod(0, 5.9, 0.1, 0.5, 5.2, 0.3, 0.1, "red_wool").globe(0.55, 4.9, 0.35, 0.6, "orange_terracotta").globe(0.55, 4.2, 0.35, 0.95, "orange_terracotta");
        // And the scallop, as big as a door.
        Model s = new Model(k, -0.5, 1.3, 1.4, -6, -14, 0, 1);
        for (int j = -4; j <= 4; j++) {
            double a = Math.toRadians(j * 17), r = 3.2 - Math.abs(j) * 0.1;
            s.blade(Math.sin(a) * 0.3, 0.3, 0, Math.sin(a) * r, 0.3 + Math.cos(a) * r, 0.24 - Math.abs(j) * 0.05, 0.86, 0.26 + (j % 2 == 0 ? 0.12 : 0), 0, j % 2 == 0 ? "white_terracotta" : "orange_terracotta");
        }
        s.box(0, 0.3, 0.05, 1.7, 0.6, 0.36, "orange_terracotta");
    }

    static void foolsGold(Kit k) {
        k.patch(0, 0, 4.6, 0, STONE + "|gravel");
        Model m = at(k, -0.4, 1, 0, 0, 1);
        for (int j = 0; j < 44; j++) {
            double a = j * 2.4, t = j / 44.0, r = 2.6 * (1 - t);
            m.box(Math.cos(a) * r, 0.3 + t * 2.6, Math.sin(a) * r, 1.05, 0.9, 1, j * 47, j * 23, j * 31, j % 5 == 0 ? "raw_iron_block" : j % 3 == 0 ? GOLD : "raw_gold_block");
        }
        // The sack that it was carried here in, and the hammer that found it out.
        Model s = new Model(k, 3.1, 1.6, 1.4, 60, 82, 0, 1);
        s.box(0, 0.4, 0, 1.5, 1.6, 1.2, "brown_wool").box(0, 1.4, 0, 1, 0.5, 0.9, "brown_wool").box(0, 1.6, 0, 1.1, 0.16, 1, "red_wool").box(0, 1.9, 0, 1.4, 0.4, 1.2, "brown_wool");
        new Model(k, 1.2, 1.2, 3, 0, 0, 34, 1).rod(0, 0, 0, 0, 3, 0, 0.26, BARE).box(0, 3.1, 0, 1.5, 0.6, 0.6, IRON);
    }

    /** The lantern's a real one, gone out. */
    static void statuesLantern(Kit k) {
        k.disc(0, 0, 3.6, 0, POLISHED).box(-1, 1, -1, 1, 1, 1, CHISELED);
        TiferetFinds.statue(k, 0, 2, 0, 0, 2.5, STONE, true, 90);
        Model m = at(k, -1, 2, 2, 0, 1);
        m.rod(0, 4.4, 0, 0, 3.7, 0, 0.14, BLACK).box(0, 3.6, 0, 0.7, 0.24, 0.7, BLACK).box(0, 3.4, 0, 1.3, 0.24, 1.3, BLACK).box(0, 2.6, 0, 0.95, 1.4, 0.95, "tinted_glass").box(0, 1.9, 0, 1.3, 0.22, 1.3, BLACK);
        for (int j = 0; j < 4; j++) m.rod(j % 2 * 1.1 - 0.55, 1.9, j / 2 * 1.1 - 0.55, j % 2 * 1.1 - 0.55, 3.4, j / 2 * 1.1 - 0.55, 0.14, BLACK);
        m.box(0, 2.2, 0, 0.3, 0.5, 0.3, "white_wool");
    }

    /** It was worth a birthright while it was hot. */
    static void redStew(Kit k) {
        k.patch(0, 0, 4.4, 0, TURF).set(0, 1, 0, "campfire[lit=false]").ring(0, 0, 1.2, 2, 0, "coal_block|coarse_dirt");
        Model m = at(k, 0, 1, 0, 0, 1);
        for (int j = 0; j < 3; j++) m.rod(Math.cos(j * 2.094 + 0.52) * 2.5, 0, Math.sin(j * 2.094 + 0.52) * 2.5, Math.cos(j * 2.094 + 3.66) * 0.3, 6.4, Math.sin(j * 2.094 + 3.66) * 0.3, 0.3, BARE);
        m.rod(0, 5.6, 0, 0, 4.2, 0, 0.12, IRON).line(0.14, 0.14, IRON, -1.4, 2.7, 0, -1, 3.8, 0, 0, 4.3, 0, 1, 3.8, 0, 1.4, 2.7, 0);
        for (int q = 0; q < 2; q++) m.box(0, 1.9, 0, 2.7, 1.3, 2.7, q * 45, 0, 0, BLACK).box(0, 1.1, 0, 2, 0.5, 2, q * 45, 0, 0, BLACK).box(0, 2.62, 0, 2.9, 0.24, 2.9, q * 45, 0, 0, "gray_concrete").box(0, 2.76, 0, 2.3, 0.1, 2.3, q * 45, 0, 0, "red_concrete");
        for (int j = 0; j < 5; j++) m.box(Math.cos(j * 2.4) * 0.7, 2.86, Math.sin(j * 2.4) * 0.7, 0.4, 0.2, 0.4, j * 30, 0, 0, j % 2 == 0 ? "orange_concrete" : "red_wool");
        // One bowl, scraped clean, and the bow of whoever was hungry.
        m.box(3, 0.25, 1.4, 1, 0.5, 1, DARK).box(3, 0.6, 1.4, 1.5, 0.3, 1.5, DARK).box(3, 0.77, 1.4, 1.1, 0.04, 1.1, "red_concrete");
        Model b = new Model(k, -3.2, 1.2, 1, 30, -12, 10, 1);
        b.line(0.24, 0.24, DARK, 0, 0, 0, 0.8, 1, 0, 1, 2, 0, 0.8, 3, 0, 0, 4, 0).rod(0, 0, 0, 0, 4, 0, 0.06, "white_wool");
    }

    /** Skin of a goat, to feel like a brother's hand. */
    static void goatGlove(Kit k) {
        k.patch(0, 0, 3.6, 0, TURF).set(0, 1, 0, "stripped_heartwood_log[axis=y]");
        Model m = new Model(k, 0, 2, 0, 12, 0, 6, 1);
        m.box(0, 0.4, 0, 1.5, 1, 0.8, "white_wool").box(0, 0.95, 0, 1.7, 0.3, 0.95, "red_wool").box(0, 2, 0, 1.9, 1.9, 0.75, "brown_wool");
        double[] tall = {1.35, 1.75, 1.6, 1.2};
        for (int j = 0; j < 4; j++) m.rod(-0.7 + j * 0.47, 2.8, 0, -0.95 + j * 0.63, 2.9 + tall[j], 0, 0.44, "brown_wool");
        m.line(0.5, 0.46, "brown_wool", 0.8, 1.7, 0.05, 1.5, 2.2, 0.15, 1.8, 3, 0.15);
        // Tufts, longer than anybody's.
        for (int j = 0; j < 16; j++) m.rod(-0.8 + j * 7 % 16 * 0.105, 1.4 + j % 5 * 0.4, 0.36, -0.9 + j * 7 % 16 * 0.115, 1 + j % 5 * 0.4, 0.62, 0.13, j % 3 == 0 ? "white_wool" : "brown_terracotta");
        k.mob(3, 1, 1, "minecraft:goat").strew(4.6, 0.2, "short_grass");
    }

    static void antlers(Kit k) {
        k.patch(0, 0, 3, 0, TURF).col(0, 0, 1, 3, BARE);
        Model m = new Model(k, 0, 3.4, 0.8, 0, 0, 0, 1);
        m.box(0, 0.9, 0.1, 1.1, 1, 0.8, BONE).box(0, 0, 0.35, 0.74, 1.4, 0.6, BONE).box(0, -0.75, 0.4, 0.6, 0.3, 0.5, "white_terracotta");
        for (int s = -1; s <= 1; s += 2) {
            m.box(s * 0.36, 0.8, 0.46, 0.34, 0.4, 0.14, BLACK).box(s * 0.14, -0.6, 0.68, 0.14, 0.3, 0.06, BLACK);
            m.line(0.34, 0.2, BONE, s * 0.4, 1.3, 0, s * 1.5, 2, -0.2, s * 2.5, 3, -0.1, s * 2.9, 4.4, 0.2, s * 2.5, 5.6, 0.4);
            m.rod(s * 0.9, 1.7, -0.1, s * 1, 3, 0.5, 0.2, BONE).rod(s * 1.8, 2.3, -0.1, s * 1.6, 4, 0.3, 0.2, BONE).rod(s * 2.6, 3.3, 0, s * 3.7, 4.2, 0.2, 0.18, BONE).rod(s * 2.8, 4.2, 0.2, s * 2, 5, 0.4, 0.17, BONE);
        }
    }

    static void wreath(Kit k) {
        k.disc(0, 0, 2.8, 0, POLISHED).box(-1, 1, 0, 1, 1, 0, CHISELED);
        Model m = new Model(k, 0, 4.1, 0.4, 0, 82, 0, 1);
        m.hoop(0, 0, 0, 1.9, 0, 360, 14, 0.34, 0.34, DARK);
        for (int j = 0; j < 28; j++) {
            double a = j * 0.2244;
            m.box(Math.cos(a) * 1.9, j % 2 * 0.2 - 0.05, Math.sin(a) * 1.9, 0.5, 0.2, 1, -Math.toDegrees(a) + (j % 2 == 0 ? 34 : -34), 0, 0, j % 3 == 0 ? "lime_terracotta" : "green_terracotta");
        }
        for (int j = 0; j < 9; j++) m.globe(Math.cos(j * 0.698 + 0.2) * 1.9, 0.34, Math.sin(j * 0.698 + 0.2) * 1.9, 0.62, j % 3 == 0 ? "white_wool" : j % 3 == 1 ? "red_wool" : "yellow_wool");
        // Its ribbon.
        m.box(0, 0.4, 2, 0.6, 0.3, 0.5, "red_wool").rod(-0.1, 0.4, 2.1, -0.8, 0.5, 3.1, 0.3, "red_wool").rod(0.1, 0.4, 2.1, 0.7, 0.5, 3, 0.3, "red_wool");
    }

    /** Striped, spotted and plain, set where the flocks come to drink. */
    static void peeledRods(Kit k) {
        k.patch(0, 0, 5, 0, TURF).box(-3, 1, -1, 3, 1, 1, POLISHED).box(-2, 1, 0, 2, 1, 0, "water");
        for (int j = 0; j < 3; j++) {
            Model m = new Model(k, -2 + j * 2, 1.4, 0, 0, -6, -8 + j * 8, 1);
            for (int q = 0; q < 8; q++) m.box(0, 0.35 + q * 0.7, 0, 0.5, 0.7, 0.5, j == 0 ? q % 2 == 0 ? "white_wool" : DARK : j == 1 ? "white_wool" : DARK);
            if (j == 1) for (int q = 0; q < 12; q++) m.box(q % 2 * 0.34 - 0.17, 0.5 + q * 0.44, 0.2, 0.22, 0.22, 0.14, DARK);
            m.rod(0, 4.6, 0, 0.7, 5.5, 0.1, 0.2, DARK).box(0.8, 5.7, 0.1, 0.5, 0.3, 0.5, 20, 0, 30, LEAF);
        }
        k.mob(-2, 1, 3, "minecraft:sheep").mob(3, 1, 3, "minecraft:sheep").strew(5.6, 0.15, "short_grass");
    }

    /** Somebody slept here, and in the morning set the pillow up on end and poured oil on it. */
    static void stonePillow(Kit k) {
        k.patch(0, 0, 4.4, 0, TURF).col(0, -2, 1, 4, "bethel_pillar[axis=y]");
        Model m = at(k, 0, 1, -1.5, 0, 1);
        m.box(0, 4.6, 0, 1.6, 1.2, 1.3, 14, 0, 4, STONE).box(0.02, 5.2, 0, 1.3, 0.12, 1.1, 14, 0, 4, "honey_block");
        for (int j = 0; j < 4; j++) m.box(-0.36 + j * 0.24, 4.3 - (j * 3 % 4) * 0.5, 0.58, 0.18, 1.5 + (j * 3 % 4) * 0.9, 0.14, "honeycomb_block");
        // The blanket, with the dent of a head at the end of it.
        Model b = at(k, 0, 1, 1.9, 6, 1);
        for (int j = 0; j < 7; j++) b.box(0, 0.12, -1.5 + j * 0.5, 2.4, 0.24, 0.52, j % 2 == 0 ? "red_wool" : "blue_wool");
        b.box(0.3, 0.36, 1, 2, 0.3, 1.2, 14, 0, 6, "red_wool");
        k.loose(2, 1.9, 0, BARE, 0, -12, 14, 0.2, 5, 0.2).strew(5, 0.15, "short_grass|poppy");
    }

    static void snare(Kit k) {
        k.patch(0, 0, 4.4, 0, TURF);
        Model m = at(k, 0, 1, 0, -8, 1);
        // A young tree bent right over, with the noose under it.
        m.line(0.42, 0.14, BARE, -3, 0, 0, -2.9, 2, 0, -2.4, 3.8, 0, -1.4, 5, 0, 0, 5.4, 0, 1.1, 4.9, 0).rod(-2.5, 3.6, 0, -3.5, 4.8, 0.3, 0.16, BARE).box(-3.7, 5.1, 0.3, 1, 0.6, 0.8, LEAF).rod(-1.2, 5, 0, -1.5, 6.2, -0.3, 0.14, BARE).box(-1.5, 6.5, -0.3, 0.9, 0.6, 0.8, LEAF);
        m.rod(1.1, 4.9, 0, 1.1, 3.3, 0, 0.12, "white_wool").globe(1.1, 3.2, 0, 0.3, "white_wool");
        m.part(1.1, 2.1, 0, 0, 90, 0, 1).hoop(0, 0, 0, 1, 0, 360, 14, 0.13, 0.13, "white_wool");
        // The bait, still there.
        Model c = m.part(1.1, 0.1, 0.1, 0, 0, 14, 1);
        c.box(0, 0.5, 0, 0.6, 1, 0.6, "orange_concrete").box(0, -0.02, 0, 0.36, 0.3, 0.36, "orange_concrete");
        for (int j = -1; j <= 1; j++) c.rod(0, 1, 0, j * 0.4, 1.8, 0, 0.14, "lime_concrete");
        k.strew(5, 0.25, "short_grass|fern");
    }

    /** Whatever it was round had a neck like a horse's. */
    static void houndsCollar(Kit k) {
        k.patch(0, 0, 4, 0, TURF);
        Model m = new Model(k, 0.9, 2.7, 0.8, -14, 62, 0, 1);
        m.hoop(0, 0, 0, 1.9, -70, 250, 14, 0.24, 1, "red_terracotta").hoop(0, 0.5, 0, 1.92, -70, 250, 14, 0.3, 0.14, GOLD).hoop(0, -0.5, 0, 1.92, -70, 250, 14, 0.3, 0.14, GOLD);
        for (int j = 0; j < 9; j++) {
            double a = Math.toRadians(-55 + j * 36);
            m.rod(Math.cos(a) * 1.95, 0, Math.sin(a) * 1.95, Math.cos(a) * 2.8, 0, Math.sin(a) * 2.8, 0.3, IRON);
        }
        k.col(-3, -1, 1, 2, BARE).loose(-2.5, 3.2, -0.5, BARE, 20, 0, 12, 0.7, 0.8, 0.7);
        Model.chain(at(k, 0, 1, 0, 0, 1), 0.5, IRON, null, -1, -2.4, 1.4, -0.4, -1.8, 0.4, 0.6, -1, 0.3, 1.6, -0.7, 0.9, 1.4);
    }

    /** One for each of them, carried up out of the river bed. */
    static void twelveStones(Kit k) {
        k.patch(0, 0, 4.6, 0, MUD);
        double[][] p = {{-1.7, 0, 0.8}, {0, 0, 1.4}, {1.7, 0, 0.8}, {-1.2, 0, -1.1}, {1.2, 0, -1.1}, {-0.9, 1.35, 0.5}, {0.9, 1.35, 0.5}, {0, 1.35, -0.7}, {-0.45, 2.6, 0.1}, {0.6, 2.6, 0}, {0, 3.7, 0}, {0.1, 4.6, 0}};
        String[] of = {STONE, "cobblestone", "red_terracotta", "andesite", STONE, "blue_terracotta", STONE, "granite", "yellow_terracotta", STONE, "cobblestone", "white_concrete"};
        Model m = at(k, 0, 1, 0, 0, 1);
        for (int j = 0; j < 12; j++) {
            double s = 1 - p[j][1] * 0.1;
            for (int q = 0; q < 2; q++) m.box(p[j][0], 0.66 + p[j][1], p[j][2], (1.75 - q * 0.3) * s, (1 + q * 0.24) * s, (1.5 - q * 0.26) * s, j * 41, j * 3 % 8, j * 5 % 9, of[j]);
        }
    }

    /** The river kept one. */
    static void oneSandal(Kit k) {
        k.patch(0, 0, 5, 0, MUD).patch(0, 1, 3, 0, "water").patch(0, 1, 2.4, -1, "gravel").ball(0, 0, -2, 2.4, 1.8, 1.4, "cobblestone|" + STONE);
        // Stood up to dry against a stone: the sole's to the rock, and the straps are to you.
        Model m = new Model(k, 0.2, 1, -0.2, 10, -22, 0, 1);
        m.box(0, 0.7, 0, 1.4, 1.4, 0.26, "brown_terracotta").box(0.08, 2.1, 0, 1.15, 1.6, 0.26, "brown_terracotta").box(0, 3.4, 0, 1.6, 1.3, 0.26, "brown_terracotta").box(-0.05, 4.1, 0, 1.2, 0.5, 0.26, "brown_terracotta").box(0, 2, 0.16, 0.9, 3.4, 0.1, "orange_terracotta");
        for (int s = -1; s <= 1; s += 2) m.line(0.26, 0.26, "red_wool", 0, 3.7, 0.2, s * 0.5, 3.1, 0.75, s * 0.75, 2.3, 0.2).rod(s * 0.7, 1.3, 0.1, s * 0.5, 1.2, 0.95, 0.24, "red_wool");
        m.rod(-0.55, 1.2, 0.95, 0.55, 1.2, 0.95, 0.24, "red_wool").box(0, 1.2, 1.1, 0.34, 0.34, 0.1, GOLD).line(0.14, 0.14, "red_wool", 0.6, 1.2, 0.95, 1.2, 0.8, 1, 1.4, 0.2, 1.2);
        k.strew(5.4, 0.2, "dead_bush");
    }

    /** Every colour there is, and torn, and brought home to be recognised. */
    static void tornCoat(Kit k) {
        k.patch(0, 0, 4, 0, MUD).col(0, -1, 1, 5, "heartwood_fence");
        String[] c = {"red_wool", "orange_wool", "yellow_wool", "lime_wool", "light_blue_wool", "blue_wool", "purple_wool", "white_wool"};
        double[] tall = {3.6, 3.2, 3.8, 2.3, 3.5, 3.9, 1.9, 3.3};
        Model m = new Model(k, 0, 6.1, -0.2, 6, 0, 3, 1);
        m.rod(-2.6, 0, 0, 2.6, 0, 0, 0.22, BARE);
        for (int j = 0; j < 8; j++) {
            double x = -1.05 + j * 0.3;
            m.box(x * (1 + tall[j] * 0.05), -tall[j] / 2 + 0.1, 0.1, 0.33, tall[j], 0.5, 0, 0, -x * 3, c[j]);
            if (tall[j] < 3) m.box(x + 0.1, -tall[j] - 0.1, 0.3, 0.2, 0.6, 0.12, 0, -20, 20, c[j]);
        }
        for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 4; j++) m.box(s * (1.35 + j * 0.34), -0.35, 0.1, 0.36, s > 0 && j == 3 ? 0.5 : 1.05, 0.55, 0, 0, 0, c[(j * 3 + (s > 0 ? 1 : 4)) % 8]);
        m.box(0, 0.12, 0.12, 0.9, 0.24, 0.6, GOLD).box(0.3, -2.5, 0.38, 0.9, 0.9, 0.04, 20, 0, 12, "red_concrete").box(-0.5, -3, 0.38, 0.5, 0.4, 0.04, "red_concrete");
        k.loose(2.4, 1.1, 1.6, "purple_wool", 30, 0, 4, 1.3, 0.16, 0.7).loose(-1.9, 1.1, 2, "lime_wool", -20, 0, 0, 0.9, 0.16, 0.5);
    }

    /** It had somewhere to go up to. Now one end's on a stone, and the other's on the ground. */
    static void laidLadder(Kit k) {
        k.patch(0, 0, 5.4, 0, STONE + "|" + POLISHED + "|gravel").ball(-4, 1, -1, 1.8, 2.4, 1.8, STONE);
        Model m = new Model(k, 4.8, 1.2, 0.8, 10, 0, -70, 1);
        for (int s = -1; s <= 1; s += 2) m.rod(0, 0, s * 1.05, 0, 10.6, s * 1.05, 0.34, GOLD);
        for (int j = 0; j < 11; j++) if (j != 7) m.rod(0, 0.6 + j * 0.95, -1, 0, 0.6 + j * 0.95, 1, 0.26, "yellow_concrete");
        m.rod(0, 7.25, -1, -0.5, 7.1, -0.2, 0.26, "yellow_concrete");
        k.set(0, 4, 0, "minecraft:light[level=9]");
    }

    static void stoppedWell(Kit k) {
        k.patch(0, 0, 4.6, 0, STONE + "|gravel|" + MUD).ring(0, 0, 1.1, 2.3, 1, BRICK).disc(0, 0, 1.05, 0, "water").disc(0, 0, 1.05, -1, "water").col(-3, 0, 1, 5, LOG).col(3, 0, 1, 5, LOG).box(-3, 6, 0, 3, 6, 0, "stripped_heartwood_log[axis=x]");
        // The stone's as wide as the well, and it takes all the shepherds to roll it off.
        Model m = new Model(k, 0.3, 2, 0.2, 0, 0, -4, 1);
        for (int q = 0; q < 4; q++) m.box(0, 0.55, 0, 4.4, 1, 1.86, q * 45, 0, 0, "cobblestone");
        for (int q = 0; q < 2; q++) m.box(0, 1.1, 0, 1.5, 0.16, 1.5, q * 45, 0, 0, POLISHED);
        // The rope goes under it.
        Model r = at(k, 0, 1, 0, 0, 1);
        r.hoop(0, 5.5, 0, 0.62, 0, 360, 8, 0.2, 1.1, "white_terracotta").line(0.16, 0.16, "white_terracotta", 0.5, 5.3, 0.6, 1, 3.6, 1.6, 1.7, 1.9, 2.2, 1.8, 1, 1.9);
        for (int q = 0; q < 2; q++) r.box(3.6, 0.5, 2, 1.1, 1, 1.1, q * 45, 0, 0, WOOD).box(3.6, 0.7, 2, 1.18, 0.16, 1.18, q * 45, 0, 0, IRON);
    }

    static void fishTrap(Kit k) {
        k.patch(0, 0, 4.6, 0, "water").patch(0, 0, 4, -1, "gravel");
        Model m = new Model(k, -2.8, 2.6, 0.4, -14, 0, 0, 1);
        // Hoops, and willow between them, open at one end and drawn together at the other.
        double[] r = {1.75, 1.6, 1.6, 1.5, 1.2, 0.6};
        for (int j = 0; j < 6; j++) m.part(j * 1.1, 0, 0, 90, 90, 0, 1).hoop(0, 0, 0, r[j], 0, 360, 10, 0.2, 0.2, DARK);
        for (int j = 0; j < 10; j++) for (int q = 0; q < 5; q++) {
            double c = Math.cos(j * 0.628), s = Math.sin(j * 0.628);
            m.rod(q * 1.1, c * r[q], s * r[q], (q + 1) * 1.1, c * r[q + 1], s * r[q + 1], 0.13, "hay_block");
        }
        // Something's in it.
        m.box(2.1, -0.4, 0, 2, 0.9, 0.4, 0, 0, 12, "light_blue_concrete").box(2.1, -0.65, 0, 1.6, 0.36, 0.44, 0, 0, 12, "white_concrete").box(0.75, -0.1, 0, 0.6, 0.6, 0.2, 0, 0, 45, "light_blue_concrete").box(2.8, -0.4, 0.22, 0.18, 0.18, 0.08, BLACK);
        k.col(4, 1, 0, 3, "heartwood_fence").loose(3.4, 3.1, 0.9, "white_wool", 30, 0, 74, 0.1, 1.7, 0.1);
    }

    /** Under the oak at Shechem: every foreign god they had, and the rings out of their ears. */
    static void buriedGods(Kit k) {
        k.patch(0, 0, 5, 0, "coarse_dirt|dirt|" + MUD).ball(0, 0, 2, 3, 1.4, 1.8, "air").disc(0, 2, 2.8, -2, "dirt").col(0, -2, 0, 6, "dead_heartwood_log[axis=y]").bar(0, 6, -2, 4, 9, -3, 0, "dead_heartwood_log").bar(0, 5, -2, -3, 8, -1, 0, "dead_heartwood_log").bar(0, 6, -2, 0, 10, -4, 0, "dead_heartwood_log");
        // They're up to the waist in it.
        TiferetFinds.statue(k, -1.8, -0.4, 2, 20, 1.1, GOLD, true, 60);
        TiferetFinds.statue(k, 0.2, -0.7, 2.6, -8, 0.95, "red_terracotta", true, 10);
        TiferetFinds.statue(k, 1.9, -0.6, 1.8, -30, 1.05, "waxed_oxidized_copper", false, 100);
        Model m = at(k, 0, 1, 0, 0, 1);
        for (int j = 0; j < 7; j++) m.part(-2.2 + j * 0.75, 0.12, 4 + j % 2 * 0.5, j * 40, 0, 0, 1).hoop(0, 0, 0, 0.28, 0, 360, 6, 0.12, 0.12, GOLD);
        new Model(k, 3.4, 1, 3, -20, -10, 14, 1).rod(0, 0.4, 0, 0, 3.6, 0, 0.2, BARE).box(0, 0.3, 0, 0.8, 1, 0.16, IRON).box(0, 3.6, 0, 0.7, 0.2, 0.2, BARE);
        k.set(0, 2, 2, "minecraft:light[level=9]");
    }
}
