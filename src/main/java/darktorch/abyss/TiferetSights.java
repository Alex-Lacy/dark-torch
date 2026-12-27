package darktorch.abyss;

/** Those of Tiferet's finds that are one thing by itself on an island. First drafts by Opus: they need Astra's review. */
final class TiferetSights {
    private TiferetSights() {}

    private static final String STONE = "bethel_stone", BRICK = "bethel_bricks", POLISHED = "polished_bethel_stone", CHISELED = "chiseled_bethel_stone", LOG = "heartwood_log[axis=y]", BARE = "stripped_heartwood_log[axis=y]", WOOD = "heartwood_planks", LEAF = "heartwood_leaves", GOLD = "gold_block", IRON = "iron_block",
            DARK = "dark_oak_planks", BLACK = "black_concrete", BONE = "bone_block[axis=y]", BRONZE = "waxed_copper_block", MUD = "mud|packed_mud|mud", TURF = "sun_moss|grass_block|sun_moss";

    private static Model at(Kit k, double x, double y, double z, double yaw, double size) {
        return new Model(k, x, y, z, yaw, 0, 0, size);
    }

    /** Everything is finished but the face, which is still a block. */
    static void noFace(Kit k) {
        k.disc(0, 0, 3.6, 0, POLISHED).box(-1, 1, -1, 1, 1, 1, CHISELED);
        TiferetFinds.statue(k, 0, 2, 0, 0, 2.5, STONE, false, 10);
        k.loose(0, 7.3, 0.3, STONE, 4, 0, 0, 1.9, 1.9, 1.9);
        // The scaffold's still up, with the chisel left on it.
        k.col(3, 1, 1, 5, "scaffolding").col(3, 0, 1, 5, "scaffolding").strew(5, 0.2, "stone_button[face=floor]");
        at(k, 3, 6.12, 1, 0, 1).rod(-0.6, 0, -0.2, 0.3, 0, 0.1, 0.2, IRON).box(0.5, 0, 0.17, 0.5, 0.3, 0.3, 18, 0, 0, "red_wool").rod(-0.4, 0.05, 0.5, 0.5, 0.05, 0.7, 0.14, "stripped_oak_wood").box(-0.45, 0.15, 0.5, 0.34, 0.34, 0.6, IRON);
    }

    static void mallet(Kit k) {
        k.disc(0, 0, 4, 0, STONE).box(-2, 1, -2, 1, 2, 1, STONE).box(0, 2, 0, 1, 2, 1, "air");
        // A chisel standing in the cut, and the mallet let fall against the block.
        at(k, -0.4, 2.8, 0.2, 10, 1).box(0, 0.6, 0, 0.6, 1.4, 0.2, IRON).box(0, 1.7, 0, 0.36, 1, 0.36, IRON).box(0, 2.7, 0, 0.56, 1.2, 0.56, "red_terracotta").box(0, 3.4, 0, 0.7, 0.24, 0.7, GOLD);
        Model m = new Model(k, 2.7, 1.2, 2.2, -20, 0, -38, 1);
        m.rod(0, 0, 0, 0, 4.2, 0, 0.42, BARE);
        m.box(0, 4.9, 0, 3.6, 1.9, 1.9, 60, 0, 0, "spruce_planks");
        for (int s = -1; s <= 1; s += 2) m.part(0, 4.9, 0, 60, 0, 0, 1).box(s * 1.5, 0, 0, 0.36, 2.06, 2.06, IRON);
        k.strew(5, 0.2, "stone_button[face=floor]");
    }

    /** The rest of it is gone, but for the hem of a robe. */
    static void feet(Kit k) {
        k.disc(0, 0, 4, 0, POLISHED).box(-2, 1, -2, 2, 1, 2, CHISELED);
        for (int side = -1; side <= 1; side += 2) {
            Model m = at(k, side * 1.15, 2, 0, side * -8, 2.2);
            m.box(0, 0.16, 0.12, 0.62, 0.32, 1.1, BRONZE).box(0, 0.36, -0.1, 0.54, 0.24, 0.7, BRONZE).box(0, 0.8 + (side < 0 ? 0.3 : 0), -0.3, 0.46, side < 0 ? 1.7 : 1.1, 0.48, BRONZE).box(0.06, side < 0 ? 1.95 : 1.35, -0.32, 0.36, 0.24, 0.36, 20, 14, 16, BRONZE);
            for (int t = 0; t < 5; t++) {
                double x = side * (-0.24 + t * 0.125), w = t == 0 ? 0.17 : 0.11;
                m.box(x, 0.13, 0.76 - t * 0.045, w, 0.24, 0.3, BRONZE).box(x, 0.22, 0.86 - t * 0.045, w * 0.7, 0.07, 0.1, "waxed_oxidized_copper");
            }
        }
        k.loose(0, 2.6, -1.6, STONE, 0, 0, 0, 4.2, 1.2, 0.7).loose(3.6, 1.5, 2, STONE, 30, 20, 40, 1.3, 1.1, 1).loose(-3.6, 1.4, 1.8, BRONZE, 70, 0, 12, 0.8, 0.8, 1.9);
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
        // It was fluted, and it still has the lugs it was lifted by. The next one is only roughed out.
        for (int j = 0; j < 18; j++) m.box(Math.cos(j * 0.349) * 1.82, 0.75, Math.sin(j * 0.349) * 1.82, 0.26, 1.4, 0.3, -j * 20, 0, 0, STONE);
        for (int s = -1; s <= 1; s += 2) m.box(s * 2, 0.75, 0, 0.7, 0.5, 0.6, STONE);
        Model o = at(k, -0.6, 1, -4.6, 20, 1);
        for (int q = 0; q < 4; q++) o.box(0, 0.55, 0, 2.5, 1.1, 1.1, q * 45, 0, 0, STONE);
        o.box(0, 1.1, 0, 0.5, 0.03, 0.5, BLACK);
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

    /** It was going to be a temple, until somebody hit it with a hammer. */
    static void foolsGold(Kit k) {
        k.patch(0, 0, 4.6, 0, STONE + "|gravel").box(-1, 1, -1, 0, 1, 0, "andesite");
        Model m = at(k, -0.4, 1, 0, 0, 1);
        String[] dull = {"andesite", "cobblestone", "tuff"};
        for (int j = 0; j < 44; j++) {
            double a = j * 2.4, t = j / 44.0, r = 2.7 * (1 - t), deg = Math.toDegrees(a) % 360;
            // The side that you come up to has been broken open.
            boolean split = deg > 15 && deg < 105 && t < 0.8;
            Model b = m.part(Math.cos(a) * r * (split ? 0.72 : 1), 0.3 + t * 2.7, Math.sin(a) * r * (split ? 0.72 : 1), -deg, 0, -18 + j * 23 % 30, 1);
            b.box(0, 0, 0, 0.98, 0.86, 1.05, dull[j % 3]);
            if (!split) b.box(0.5, 0, 0, 0.09, 0.8, 0.98, GOLD).box(0, 0.44, 0, 0.92, 0.09, 0.98, j % 2 == 0 ? GOLD : "yellow_terracotta");
        }
        // What came off it: a skin of gold, and stone the whole way under.
        for (int j = 0; j < 6; j++) {
            double a = 0.35 + j * 0.27;
            Model b = m.part(Math.cos(a) * (3.1 + j % 2 * 0.8), 0.25, Math.sin(a) * (3.1 + j % 2 * 0.8), j * 50, 0, j % 2 == 0 ? 74 : 24, 1);
            b.box(0, 0, 0, 0.7, 0.4, 0.8, dull[j % 3]).box(0, 0.24, 0, 0.74, 0.08, 0.84, GOLD);
        }
        Model s = new Model(k, -3.4, 1.6, 1.4, -60, 82, 0, 1);
        s.box(0, 0.4, 0, 1.5, 1.6, 1.2, "brown_wool").box(0, 1.4, 0, 1, 0.5, 0.9, "brown_wool").box(0, 1.6, 0, 1.1, 0.16, 1, "red_wool").box(0, 1.9, 0, 1.4, 0.4, 1.2, "brown_wool");
        new Model(k, 1.5, 1.9, 1.7, 0, 0, -28, 1).rod(0, -0.4, 0, 0, 2.8, 0, 0.26, BARE).box(0, -0.4, 0, 1.6, 0.7, 0.7, IRON);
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
        k.patch(0, 0, 3.6, 0, TURF).set(0, 1, 0, STONE).set(-1, 1, -1, STONE);
        // Lying where it was dropped, palm down, with nobody in it.
        Model m = new Model(k, 0, 1.75, 0.2, 14, 14, 0, 1.45);
        String hide = "brown_wool", shag = "brown_terracotta";
        m.box(0, 0.4, -0.2, 1.75, 0.55, 1.9, hide).box(0, 0.66, -0.2, 1.4, 0.2, 1.6, hide);
        for (int j = 0; j < 4; j++) {
            double x = -0.66 + j * 0.44, len = 1 - Math.abs(j - 1.3) * 0.13;
            m.line(0.42, 0.36, hide, x, 0.45, -1, x * 1.2, 0.72, -1 - len * 0.7, x * 1.35, 0.5, -1 - len * 1.4, x * 1.35, 0, -1 - len * 1.6);
        }
        m.line(0.46, 0.38, hide, 0.7, 0.4, 0.3, 1.35, 0.6, -0.1, 1.65, 0.35, -0.6, 1.6, 0, -0.9);
        // The cuff stands open, and it's pale inside.
        int n = 14;
        for (int j = 0; j < n; j++) {
            double a = Math.PI * 2 * j / n, c = Math.cos(a), s = Math.sin(a);
            m.blade(c * 0.8, 0.45 + s * 0.35, 0.7, c * 1.25, 0.72 + s * 0.8, 2.1, 0.5, 0.14, -Math.toDegrees(a), hide).blade(c * 0.72, 0.45 + s * 0.29, 0.75, c * 1.14, 0.72 + s * 0.7, 2.14, 0.44, 0.1, -Math.toDegrees(a), "white_wool");
        }
        m.box(0, 0.45, 0.72, 1.3, 0.55, 0.1, "black_concrete");
        for (int j = 0; j < 18; j++) {
            double x = -0.8 + j * 7 % 18 * 0.095, z = -1 + j % 6 * 0.5;
            m.rod(x, 0.72, z, x * 1.1, 0.6 + j % 3 * 0.12, z + 0.5, 0.12, j % 3 == 0 ? "white_wool" : shag);
        }
        for (int j = 0; j < 6; j++) m.rod(-1.1 + j * 0.12, 0.95 - j * 0.02, 1.4 + j % 2 * 0.2, -1.5 + j * 0.1, 0.1, 1.5 + j % 3 * 0.2, 0.14, shag);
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
            m.box(Math.cos(a) * 1.9, j % 2 * 0.2 - 0.05, Math.sin(a) * 1.9, 0.62, 0.34, 1.2, -Math.toDegrees(a) + (j % 2 == 0 ? 34 : -34), 0, 0, j % 3 == 0 ? "lime_terracotta" : "green_terracotta");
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
        k.patch(0, 0, 4.4, 0, TURF);
        Model m = at(k, 0, 1, -0.9, 0, 1);
        m.box(0, 1.3, 0, 2, 2.7, 1.1, 0, 0, 3, STONE).box(-0.05, 2.6, 0, 1.6, 0.6, 0.95, 0, 0, 3, STONE).box(-0.08, 1.35, 0, 1.8, 2.4, 1.3, 0, 0, 3, STONE).box(-0.1, 2.93, 0, 1.2, 0.12, 0.8, 0, 0, 3, "honey_block");
        for (int j = 0; j < 4; j++) {
            double len = 1 + j * 3 % 4 * 0.6;
            m.box(-0.5 + j * 0.3, 2.95 - len / 2, 0.66, 0.2, len, 0.12, "honeycomb_block");
        }
        m.box(0.1, 0.03, 0.95, 0.9, 0.05, 0.7, "honeycomb_block");
        // The blanket, with the dent of a head at the end of it.
        Model b = at(k, 0, 1, 1.9, 6, 1);
        for (int j = 0; j < 7; j++) b.box(0, 0.12, -1.5 + j * 0.5, 2.4, 0.24, 0.52, j % 2 == 0 ? "red_wool" : "blue_wool");
        b.box(0.3, 0.36, 1, 2, 0.3, 1.2, 14, 0, 6, "red_wool");
        for (int q = 0; q < 2; q++) b.box(0, 0.23, -1.1, 1.2, 0.04, 0.7, q * 40, 0, 0, "brown_wool");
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
        k.patch(0, 0, 4.6, 0, MUD).set(0, 1, 0, "cobblestone");
        String[] of = {"andesite", "light_gray_concrete_powder", "tuff", "smooth_stone", "gray_concrete_powder", "diorite", "stone", "tuff", "andesite", "light_gray_concrete_powder", "smooth_stone", "diorite"};
        Model m = at(k, 0, 1, 0, 0, 1.2);
        for (int j = 0; j < 12; j++) {
            boolean low = j < 6, mid = j < 11;
            double a = low ? j * 1.047 + 0.3 : (j - 6) * 1.257, r = low ? 2.05 : mid ? 1.22 : 0, y = low ? 0.6 : mid ? 1.75 : 2.85, s = low ? 1 : mid ? 0.88 : 1.05;
            Model b = m.part(Math.cos(a) * r, y, Math.sin(a) * r, j * 41, j * 3 % 8 - 3, j * 5 % 9 - 4, s);
            // Rounded, as a river leaves them, and with the line that it left on each.
            b.box(0, 0, 0, 1.6, 0.82, 1.2, of[j]).box(0, 0, 0, 1.25, 1.12, 0.95, of[j]).box(0, 0, 0, 1.3, 0.8, 1.45, of[j]).box(0, 0.16, 0, 1.64, 0.1, 1.24, "white_concrete").box(0, 0.16, 0, 1.34, 0.1, 1.49, "white_concrete");
        }
    }

    /** The river kept one. */
    static void oneSandal(Kit k) {
        k.patch(0, 0, 6, 0, MUD).ball(4, 0, -4, 1.8, 1.6, 1.4, "cobblestone|" + STONE);
        for (int x = -7; x <= 7; x++) for (int z = -4; z <= 0; z++) if (Math.abs(z + 2 - Math.sin(x * 0.5)) < 1.9) k.set(x, 0, z, "water").set(x, -1, z, "gravel");
        // Pulled half out of the water, and set down pointing the way that the river went.
        Model m = new Model(k, -0.6, 1.1, 1.3, -72, 0, 5, 1.35);
        String sole = "stripped_birch_wood", strap = "red_wool";
        m.box(0, 0.12, 1.05, 1.36, 0.24, 1.2, sole).box(0, 0.12, 1.7, 1, 0.24, 0.4, sole).box(0.06, 0.12, 0.1, 1.05, 0.24, 1.2, sole).box(0, 0.12, -0.9, 1.15, 0.24, 1.2, sole).box(0, 0.12, -1.55, 0.85, 0.24, 0.3, sole);
        m.box(0, -0.04, 1.05, 1.46, 0.12, 1.3, "brown_terracotta").box(0.06, -0.04, 0.1, 1.15, 0.12, 1.2, "brown_terracotta").box(0, -0.04, -0.9, 1.25, 0.12, 1.4, "brown_terracotta").box(0, 0.25, -0.9, 0.7, 0.03, 0.8, "orange_terracotta").box(0, 0.25, 1.05, 0.9, 0.03, 0.9, "orange_terracotta");
        m.line(0.2, 0.2, strap, -0.64, 0.2, 0.75, -0.5, 0.75, 0.75, 0, 1, 0.75, 0.5, 0.75, 0.75, 0.64, 0.2, 0.75).line(0.2, 0.2, strap, 0, 1, 0.75, 0, 0.75, 1.3, 0, 0.2, 1.5);
        m.line(0.2, 0.2, strap, -0.52, 0.2, -0.6, -0.5, 1, -0.7, -0.4, 1.35, -1.1, 0, 1.4, -1.45, 0.4, 1.35, -1.1, 0.5, 1, -0.7, 0.52, 0.2, -0.6).line(0.16, 0.16, strap, 0, 1, 0.75, 0, 1.25, 0.1, -0.45, 1.15, -0.6).box(0, 1.06, 0.75, 0.34, 0.2, 0.34, GOLD);
        // Two feet came down to the edge.
        for (int j = 0; j < 7; j++) {
            Model p = new Model(k, 1.9 + j * 0.32 + (j % 2) * 0.9, 1.03, 1.6 + j * 0.72, 158, 0, 0, 0.8);
            p.box(0, 0, 0.3, 0.5, 0.05, 0.6, "brown_concrete_powder").box(0, 0, -0.4, 0.4, 0.05, 0.4, "brown_concrete_powder");
        }
        k.strew(6.4, 0.12, "dead_bush");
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
