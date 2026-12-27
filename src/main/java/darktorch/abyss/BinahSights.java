package darktorch.abyss;

import net.minecraft.core.Direction;

/**
 * Those of Binah's finds that are one thing by itself on an island. It's nearly dark here, so each has a light of its own or something pale in it,
 * and the light falls on what it is. First drafts by Opus: they need Astra's review.
 */
final class BinahSights {
    private BinahSights() {}

    private static final String BRICK = "nightstone_bricks", STONE = "nightstone", POLISHED = "polished_nightstone", MARAH = "marahstone_bricks", PALE = "marahstone", SOIL = "gravesoil", WOOD = "ebonwood_planks", LOG = "ebonwood_log[axis=y]", WHITE = "white_wool", BONE = "bone_block[axis=y]", SAND = "black_sand|black_sand|gravel",
            LAMP = "marah_lamp", GLOW = "minecraft:light[level=11]", ROPE = "hay_block[axis=y]";

    /** A grave with a kerb round it and a round-headed stone, as large as a bed. The stone's foot is at z -4. */
    private static void grave(Kit k, String cut) {
        k.box(-2, 0, -4, 2, 0, 3, STONE).box(-1, 0, -3, 1, 0, 2, SOIL).box(-2, 1, -3, -2, 1, 3, "nightstone_brick_slab").box(2, 1, -3, 2, 1, 3, "nightstone_brick_slab").box(-1, 1, 3, 1, 1, 3, "nightstone_brick_slab").box(-2, 1, -4, 2, 1, -4, POLISHED).box(-1, 2, -4, 1, 4, -4, POLISHED);
        Model m = new Model(k, 0, 5, -4, 0, 0, 0, 1);
        for (int j = 0; j < 4; j++) m.box(0, 0, 0, 2.1, 2.1, 0.9 - j * 0.004, 0, 0, j * 22.5, POLISHED);
        if (cut != null) m.box(0, -0.2, 0.5, 0.24, 1.7, 0.08, cut).box(0, 0.1, 0.5, 1.1, 0.24, 0.08, cut).box(0, -1.8, 0.52, 1.4, 0.14, 0.06, cut).box(0, -2.2, 0.52, 1.8, 0.14, 0.06, cut);
    }

    /** One flower as tall as it's told, with a head of petals. */
    private static void bloom(Model m, double tall, double lean, String petal) {
        double x = Math.sin(Math.toRadians(lean)) * tall, y = Math.cos(Math.toRadians(lean)) * tall;
        m.rod(0, 0, 0, x, y, 0, 0.12, "green_concrete").box(x * 0.5 + 0.2, y * 0.5, 0, 0.6, 0.06, 0.24, 0, 0, -30, "green_concrete");
        for (int j = 0; j < 5; j++) m.box(x + Math.cos(j * 1.257) * 0.26, y, Math.sin(j * 1.257) * 0.26, 0.44, 0.12, 0.34, -72 * j, 0, -24, petal);
        m.box(x, y + 0.08, 0, 0.24, 0.16, 0.24, "yellow_wool");
    }

    /** Somebody comes. */
    static void freshFlowers(Kit k) {
        grave(k, PALE);
        String[] of = {"red_wool", WHITE, "red_wool", "pink_wool", WHITE, "red_wool", WHITE, "pink_wool", "red_wool"};
        // Laid across it, cut and tied. The last ones are still there.
        Model b = new Model(k, 1.7, 2.1, 0.4, 0, 0, -82, 1);
        for (int j = 0; j < 9; j++) bloom(b.part(0, 0, 0, j * 40, 0, (j - 4) * 6, 1), 2.6 + j * 5 % 4 * 0.3, 12, of[j]);
        for (int j = 0; j < 5; j++) b.rod(0, 0.4, 0, (j - 2) * 0.16, -0.8 - j % 2 * 0.3, (j % 3 - 1) * 0.14, 0.12, "green_terracotta");
        b.box(0, 0.5, 0, 0.6, 0.5, 0.6, "purple_wool");
        Model old = new Model(k, 2.6, 1.2, -2.2, 40, 0, -86, 1);
        for (int j = 0; j < 5; j++) bloom(old.part(0, 0, 0, j * 60, 0, (j - 2) * 9, 1), 1.9 + j % 2 * 0.3, 12, j % 2 == 0 ? "brown_wool" : "brown_terracotta");
        k.set(-3, 1, -2, "black_candle[candles=3,lit=true]").set(3, 1, 0, "black_candle[candles=2,lit=true]").set(0, 3, 0, GLOW).set(0, 2, 3, GLOW);
    }

    /** Your size. */
    static void openGrave(Kit k) {
        k.box(-2, 0, -3, 2, 0, 3, STONE).box(-1, -2, -2, 1, 0, 2, "air").box(-1, -3, -2, 1, -3, 2, SOIL).box(-1, 0, -4, 1, 3, -4, POLISHED).set(0, 4, -4, "nightstone_brick_slab").set(-1, 3, -4, "air").set(1, 3, -4, "air").set(0, 3, -4, POLISHED);
        // What came out of it, and what it was dug with.
        k.ball(5, 0, 0, 2.6, 2.6, 3.4, SOIL + "|" + SOIL + "|coarse_dirt");
        Model m = new Model(k, 4.7, 2.2, 0.4, 30, 0, 16, 1);
        m.rod(0, 0, 0, 0, 4.4, 0, 0.26, "spruce_wood").box(0, 4.4, 0, 1, 0.24, 0.26, "spruce_wood").box(0, 0.1, 0, 1, 1.2, 0.16, "iron_block");
        k.set(-3, 1, -3, BRICK).set(-3, 2, -3, LAMP).set(3, 1, -3, "nightstone_brick_wall");
    }

    /** The print of a bare stone foot. */
    private static void sole(Model m) {
        m.box(0, 0, 0.35, 0.62, 0.05, 0.6, "black_concrete").box(0.05, 0, -0.1, 0.42, 0.05, 0.6, "black_concrete").box(0, 0, -0.5, 0.5, 0.05, 0.45, "black_concrete");
        for (int j = 0; j < 4; j++) m.box(-0.24 + j * 0.16, 0, 0.74 - j * 0.03, 0.12, 0.05, 0.14, "black_concrete");
    }

    /** Somebody has got down from it and gone away. */
    static void emptyPlinth(Kit k) {
        k.disc(0, 0, 4.4, 0, BRICK).box(-2, 1, -2, 2, 1, 2, POLISHED).box(-1, 2, -1, 1, 4, 1, MARAH).box(-2, 5, -2, 2, 5, 2, "marahstone_slab[type=bottom]");
        // Where they stood, and where they came down, and which way they went.
        for (int side = -1; side <= 1; side += 2) {
            sole(new Model(k, side * 0.75, 5.53, 0.2, side * 8, 0, 0, 1.2));
            sole(new Model(k, side * 0.85, 1.04, 4.2, side * 12, 0, 0, 1.45));
            k.loose(side * 0.85, 1.1, 5.9, SOIL, 0, 0, 0, 1.3, 0.3, 0.4).loose(side * 1.9, 1.08, 4.4, SOIL, 90, 0, 0, 1.7, 0.24, 0.3);
        }
        for (int j = 0; j < 6; j++) sole(new Model(k, (j % 2 == 0 ? -0.7 : 0.7) + j * j * 0.1, 1.04, 6.8 + j * 1.5, 8 + j * 4, 0, 0, 1.2));
        k.set(-3, 1, 3, LAMP).set(3, 1, 3, LAMP).set(0, 3, 3, GLOW).set(0, 7, 2, GLOW);
    }

    /** A big wax candle: how tall, and whether it's burning. */
    private static void candle(Model m, double tall, boolean lit) {
        m.box(0, tall / 2, 0, 1, tall, 1, "smooth_quartz").box(0, tall / 2, 0, 1.02, tall - 0.1, 1, 45, 0, 0, "smooth_quartz").box(0.5, tall - 0.7, 0.2, 0.3, 1.2, 0.3, "smooth_quartz").box(-0.3, tall - 0.4, 0.5, 0.26, 0.8, 0.26, "smooth_quartz").rod(0, tall, 0, 0.06, tall + 0.4, 0, 0.1, "black_concrete");
        if (lit) m.box(0.06, tall + 0.7, 0, 0.36, 0.7, 0.36, 45, 0, 0, "shroomlight").box(0.06, tall + 1.15, 0, 0.18, 0.4, 0.18, 45, 0, 0, "yellow_concrete");
    }

    /** One for each of them, and one has gone out. */
    static void twoCandles(Kit k) {
        k.disc(0, 0, 3.6, 0, BRICK);
        for (int side = -1; side <= 1; side += 2) {
            k.set(side * 2, 1, 0, POLISHED).set(side * 2, 2, 0, "nightstone_brick_wall").set(side * 2, 3, 0, "nightstone_brick_slab[type=top]");
            candle(new Model(k, side * 2, 4, 0, 0, 0, 0, 1), side < 0 ? 2.1 : 3.4, side > 0);
        }
        k.set(2, 9, 0, "minecraft:light[level=15]").set(0, 4, 1, GLOW).box(-1, 1, 3, 1, 1, 3, "ebonwood_stairs[facing=south]");
    }

    /** It would tell the time, if there were any sun. */
    static void leadSundial(Kit k) {
        k.disc(0, 0, 4.6, 0, "polished_tuff").disc(0, 0, 1.3, 1, "chiseled_tuff").set(0, 2, 0, "chiseled_tuff").set(0, 3, 0, "tuff_bricks");
        Model m = new Model(k, 0, 4.2, 0, 0, 0, 0, 1);
        for (int j = 0; j < 4; j++) m.box(0, 0, 0, 5, 0.34 - j * 0.004, 2.1, j * 45, 0, 0, "polished_tuff");
        m.hoop(0, 0.2, 0, 2.3, 0, 360, 16, 0.2, 0.16, "polished_deepslate");
        for (int j = 0; j < 12; j++) m.box(Math.cos(j * Math.PI / 6) * 1.8, 0.2, Math.sin(j * Math.PI / 6) * 1.8, j % 3 == 0 ? 0.7 : 0.4, 0.08, 0.14, -30 * j, 0, 0, "white_concrete");
        // The fin that would throw the shadow.
        for (int j = 0; j < 6; j++) m.box(0, 0.2 + (0.35 + j * 0.42) / 2, 0.9 - j * 0.36, 0.2, 0.35 + j * 0.42, 0.37, "polished_deepslate");
        k.set(3, 1, 3, LAMP).set(-3, 1, 3, LAMP).set(0, 6, 1, GLOW);
    }

    /** In order of height. */
    static void smallStones(Kit k) {
        k.box(-7, 0, -1, 7, 0, 0, STONE).box(-7, 0, 1, 7, 0, 3, SOIL);
        for (int j = 0; j < 6; j++) {
            double tall = 0.9 + j * 0.46, wide = 0.9 + j * 0.16;
            Model m = new Model(k, -6.2 + j * 2.45, 1, 0, 0, 0, j == 4 ? 8 : 0, 1);
            m.box(0, tall / 2, 0, wide, tall, 0.44, PALE);
            for (int q = 0; q < 3; q++) m.box(0, tall, 0, wide * 0.71, wide * 0.71, 0.436 - q * 0.004, 0, 0, q * 30 + 15, PALE);
            m.box(0, tall * 0.8, 0.24, 0.1, tall * 0.5, 0.04, "black_concrete").box(0, tall * 0.9, 0.24, wide * 0.45, 0.1, 0.04, "black_concrete");
            // A toy by the littlest, and something by all the rest.
            k.set((int) Math.round(-6.2 + j * 2.45), 1, 2, j == 0 ? "black_candle[candles=1,lit=true]" : j % 2 == 0 ? "asphodel" : "black_candle[candles=2]");
        }
        k.set(-7, 1, 2, "asphodel").set(-4, 3, 2, GLOW).set(1, 4, 2, GLOW).set(6, 4, 2, GLOW);
    }

    /** Shut, with a wreath on it, and nothing on either side to keep in or out. */
    static void wreathGate(Kit k) {
        for (int side = -1; side <= 1; side += 2) k.box(side * 3, 0, -1, side * 4, 0, 1, BRICK).box(side * 3, 1, 0, side * 4, 6, 0, BRICK).box(side * 3, 7, 0, side * 4, 7, 0, POLISHED).set(side * 3, 8, 0, LAMP).box(side * 5, 1, 0, side * 7, 3, 0, "mourning_iron_fence").set(side * 8, 1, 0, BRICK).set(side * 8, 2, 0, BRICK).set(side * 8, 3, 0, BRICK).set(side * 8, 4, 0, "nightstone_brick_slab");
        k.box(-2, 1, 0, 2, 5, 0, "mourning_iron_fence").box(-2, 6, 0, 2, 6, 0, "mourning_iron_fence");
        Model m = new Model(k, 0, 3.8, 0.5, 0, 90, 0, 1);
        for (int j = 0; j < 18; j++) {
            double a = j * Math.PI / 9;
            m.box(Math.cos(a) * 1.5, j % 3 * 0.1, Math.sin(a) * 1.5, 0.75, 0.5, 0.7, -20 * j + 25, 0, 0, j % 3 == 0 ? "spruce_leaves" : "dark_oak_leaves");
            if (j % 3 == 0) m.globe(Math.cos(a) * 1.5, 0.35, Math.sin(a) * 1.5, 0.42, WHITE);
        }
        k.loose(-0.4, 1.7, 0.8, "purple_wool", 0, 0, 12, 0.5, 1.5, 0.08).loose(0.4, 1.7, 0.8, "purple_wool", 0, 0, -12, 0.5, 1.5, 0.08).loose(0, 2.4, 0.85, "purple_wool", 0, 0, 45, 0.6, 0.6, 0.2).set(0, 4, 2, GLOW);
    }

    /** The string goes down into it. In case. */
    static void bellGrave(Kit k) {
        grave(k, null);
        k.col(3, -1, 1, 7, LOG).box(0, 8, -1, 3, 8, -1, "ebonwood_log[axis=x]").set(2, 7, -1, "ebonwood_stairs[facing=east,half=top]");
        Model m = new Model(k, 0, 5.4, -1, 0, 0, 9, 2.4);
        Model.bell(m, "heralds_brass", "chased_heralds_brass");
        k.loose(0, 7.95, -1, "iron_chain[axis=y]", 0, 0, 0, 1, 0.8, 1);
        new Model(k, 0, 1, -1, 0, 0, 0, 1).rod(0, -0.4, 0, -0.35, 4.6, 0, 0.12, WHITE);
        k.disc(0, -1, 0.5, 0, "air").set(4, 1, -1, LAMP).set(0, 4, 1, GLOW);
    }

    /** Half a name is cut. Whoever was cutting it is under the one next to it. */
    static void masonsStone(Kit k) {
        k.disc(0, 0, 4.4, 0, BRICK).box(-2, 1, -1, 2, 1, -1, POLISHED);
        Model m = new Model(k, 0, 1.9, -0.6, 0, -9, 0, 1);
        m.box(0, 2, 0, 3.6, 4, 0.7, PALE);
        for (int j = 0; j < 4; j++) m.box(0, 4, 0, 2.54, 2.54, 0.7 - j * 0.004, 0, 0, j * 22.5, PALE);
        // Letters, down to where they stop.
        for (int j = 0; j < 5; j++) m.box(-1.2 + j * 0.5, 3.8, 0.38, 0.12, 0.8, 0.06, 0, 0, j % 2 * 14, "black_concrete").box(-1.05 + j * 0.5, 3.55 + j % 3 * 0.25, 0.38, 0.32, 0.12, 0.06, "black_concrete");
        for (int j = 0; j < 2; j++) m.box(-1.2 + j * 0.5, 2.5, 0.38, 0.12, 0.8, 0.06, "black_concrete");
        m.box(-0.05, 2.5, 0.38, 0.12, 0.8, 0.04, "gray_concrete");
        // The mallet, and the chisel still against it.
        Model own = new Model(k, 4.6, 1, -0.4, 0, -4, 3, 0.8);
        own.box(0, 1.6, 0, 2.6, 3.2, 0.6, PALE).box(0, 3.2, 0, 1.84, 1.84, 0.59, 0, 0, 45, PALE);
        for (int j = 0; j < 4; j++) own.box(-0.75 + j * 0.5, 2.6, 0.33, 0.1, 0.6, 0.06, 0, 0, j % 2 * 14, "black_concrete").box(-0.6 + j * 0.5, 2.4 + j % 3 * 0.2, 0.33, 0.26, 0.1, 0.06, "black_concrete");
        for (int j = 0; j < 4; j++) k.loose(4.6, 1.1 + j * 0.14, 2.2, SOIL, 0, 0, 0, 2.6 - j * 0.5, 0.3, 3.4 - j * 0.6);
        Model t = new Model(k, 4.7, 1.5, 2.4, 70, 0, 0, 1);
        t.rod(-1.4, 0.4, 0, 0.6, 0.45, 0, 0.2, "spruce_wood").box(1, 0.55, 0, 0.9, 1.1, 0.9, "stripped_oak_wood");
        new Model(k, 0.1, 4.4, 0.45, 0, 0, 0, 1).rod(0, 0, 0, 0.7, -0.5, 1.2, 0.18, "iron_block").rod(0.55, -0.4, 0.95, 0.9, -0.62, 1.5, 0.26, "spruce_wood");
        k.set(-3, 1, 1, "black_candle[candles=4,lit=true]").set(-1, 3, 2, "minecraft:light[level=13]").sign(1, 1, 4, "dark_oak_sign[rotation=0]", "half_name", 2).barrel(-3, 1, -1);
    }

    /** Folded, on the end of a bench, under the lamp where they said they'd wait. */
    /** Over the back of a bench, under the lamp where they said they'd wait. */
    static void foldedCoat(Kit k) {
        k.box(-3, 0, -1, 4, 0, 3, BRICK).box(-2, 1, 0, 2, 1, 0, "ebonwood_slab[type=top]").col(4, -1, 0, 7, "mourning_iron_fence").set(4, 0, -1, BRICK);
        k.set(4, 8, -1, "nightstone_brick_slab").set(3, 8, -1, "nightstone_brick_slab").set(3, 7, -1, "iron_chain[axis=y]").set(3, 6, -1, LAMP).set(0, 4, 2, "minecraft:light[level=13]");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        for (int side = -1; side <= 1; side += 2) m.box(side * 2.6, 1.4, 0, 0.3, 2.8, 1.2, "spruce_wood").box(side * 2.6, 1.7, 0.2, 0.36, 0.24, 1.5, "spruce_wood");
        for (int j = 0; j < 3; j++) m.box(0, 1.5 + j * 0.55, -0.4 - j * 0.1, 5.2, 0.4, 0.16, 0, -10, 0, "spruce_planks");
        // The coat: its back towards you, its collar up, and its arms hanging down.
        Model c = m.part(-0.5, 2.9, -0.4, 0, -10, 0, 1);
        c.box(0, 0, 0.1, 2.5, 0.24, 0.7, "blue_wool").box(0, -1, 0.34, 2.3, 2, 0.18, "blue_wool").box(-0.6, -1.9, 0.55, 1.2, 0.8, 0.2, 0, 24, 0, "blue_wool").box(0.6, -1.9, 0.6, 1.2, 0.8, 0.2, 0, 32, 0, "blue_wool").box(0, 0.2, 0.2, 1.1, 0.4, 0.5, "black_wool").box(0, -1.2, 0.46, 1.4, 0.2, 0.06, "black_wool");
        for (int side = -1; side <= 1; side += 2) c.rod(side * 1.2, 0, 0.3, side * 1.55, -1.9, 0.75, 0.6, "blue_wool").rod(side * 1.5, -1.7, 0.7, side * 1.58, -2.1, 0.8, 0.68, "black_wool").globe(side * 0.4, -1.2, 0.5, 0.2, "chased_heralds_brass");
        // And the hat, next to it.
        m.box(1.6, 1.1, 0.1, 1.5, 0.14, 1.5, 10, 0, 0, "gray_wool").box(1.6, 1.45, 0.1, 0.9, 0.6, 0.9, 10, 0, 0, "gray_wool").box(1.6, 1.26, 0.1, 0.96, 0.2, 0.96, 10, 0, 0, "black_wool");
    }

    /** She's under a roof of her own, and hasn't looked up. */
    static void veiledOne(Kit k) {
        k.disc(0, 0, 5.2, 0, BRICK).ring(0, 0, 4.2, 5.2, 0, MARAH).box(-1, 1, -1, 1, 1, 1, "chiseled_nightstone");
        for (int x = -4; x <= 4; x += 8) for (int z = -3; z <= 3; z += 6) if (z < 0 || x < 0) k.set(x, 1, z, POLISHED).col(x, z, 2, 7, "nightstone_pillar[axis=y]").set(x, 8, z, POLISHED);
        // Half of the roof is down. She was never under the front of it.
        k.box(-4, 9, -4, 4, 9, -2, "nightstone_brick_slab").box(-4, 9, -1, -3, 9, 4, "nightstone_brick_slab").box(4, 1, 3, 4, 2, 3, "nightstone_pillar[axis=y]").bar(5, 1, 5, 7, 1, 2, 0, "nightstone_pillar[axis=z]");
        k.set(0, 2, 0, "polished_deepslate").set(0, 3, 0, "polished_deepslate");
        Model m = new Model(k, 0, 2, 0.1, 0, 0, 0, 1);
        String robe = "gray_wool", veil = WHITE, thin = "white_stained_glass";
        m.box(0, 0.25, 0, 2.7, 0.5, 2.2, robe).box(0, 1.6, 0, 2.2, 2.6, 1.7, robe).box(0, 3.5, -0.05, 1.9, 1.6, 1.3, robe).box(0, 4.3, -0.05, 2.3, 0.5, 1.25, robe);
        for (int side = -1; side <= 1; side += 2) m.rod(side * 1.15, 4.3, 0, side * 1.25, 2.9, 0.4, 0.62, robe).rod(side * 1.25, 3, 0.35, side * 0.2, 2.95, 1.25, 0.55, robe).box(side * 0.6, 0.9, 0.95, 0.5, 1.8, 0.2, "light_gray_wool");
        m.box(0, 3, 1.35, 0.5, 0.42, 0.42, "white_terracotta");
        // The head is right down, and the veil hangs clear of the face and past the hands.
        Model h = m.part(0, 4.5, 0.05, 0, 38, 0, 1);
        h.box(0, 0.75, 0.15, 0.95, 1.05, 0.95, "white_terracotta").box(0, 0.85, -0.12, 1.5, 1.5, 1.1, veil).box(0, 1.5, 0.3, 1.45, 0.22, 1.5, veil);
        for (int side = -1; side <= 1; side += 2) h.box(side * 0.7, 0.75, 0.4, 0.14, 1.4, 1, veil);
        for (int side = -1; side <= 1; side += 2) m.line(0.5, 0.42, veil, side * 0.72, 5.1, 1.1, side * 0.66, 3.4, 1.55, side * 0.8, 1.4, 1.35, side * 1.1, 0.12, 1.6);
        m.box(0, 4.55, 1.75, 1.2, 1.1, 0.06, 0, -8, 0, thin).box(0, 3.9, -0.85, 2, 3, 0.2, 0, 6, 0, veil).box(0, 1.5, -1.15, 2.5, 2.8, 0.2, 0, 8, 0, veil);
        k.set(2, 2, 1, "white_candle[candles=3,lit=true]").set(-2, 1, 3, LAMP).strew(7, 0.2, "asphodel");
    }

    /** There's room for two on it. */
    static void seaBench(Kit k) {
        k.bar(-3, 0, -3, -1, 7, -2, 1.1, LOG).bar(-1, 7, -2, 1, 10, -1, 0.7, LOG);
        for (int j = 0; j < 11; j++) {
            double a = j * 0.571, r = 4 + j % 2, x = 0.5 + Math.cos(a) * r, z = -1.5 + Math.sin(a) * r;
            boolean front = z > 0.5 && Math.abs(x) < 3.4;
            for (int d = 0; d < (front ? 2 : 5 + j * 5 % 4); d++) k.set((int) Math.round(x), 10 - d - j % 2, (int) Math.round(z), "pale_oak_leaves[persistent=true]");
        }
        k.ball(0.5, 11, -1.5, 5, 1.9, 4.6, "pale_oak_leaves[persistent=true]|pale_oak_leaves[persistent=true]|");
        k.box(-2, 1, 2, 2, 1, 2, "ebonwood_stairs[facing=north]").set(-3, 1, 2, "ebonwood_fence").set(3, 1, 2, "ebonwood_fence").box(-3, 0, 1, 3, 0, 4, BRICK).set(-3, 2, 2, LAMP).set(0, 5, 1, GLOW).set(1, 2, 2, "").loose(1, 1.6, 2.2, "red_wool", 12, 0, 0, 0.9, 0.24, 0.7);
    }

    /** Somebody has lived under it. */
    static void upturnedBoat(Kit k) {
        k.patch(0, 0, 6, 0, SAND);
        Model m = new Model(k, 0, 5.3, 0, 0, 0, 193, 13);
        Model.boat(m, "spruce_planks", "stripped_ebonwood_log[axis=y]", true);
        m.box(0, -0.012, 0, 0.05, 0.05, 0.94, "stripped_ebonwood_log[axis=y]");
        // It's propped along one side, with a light on under it.
        k.set(3, 1, -2, "cobblestone").set(3, 1, 2, "cobblestone").set(3, 2, -2, "cobblestone_slab").set(3, 2, 2, "cobblestone_slab").set(0, 1, 1, LAMP).chest(0, 1, -1, Direction.EAST).set(3, 3, 0, GLOW).set(-3, 3, 0, GLOW);
        Model bed = new Model(k, 2.7, 1, 0.9, 78, 0, 0, 1);
        bed.box(0, 0.14, 0, 1.3, 0.26, 3.6, "gray_wool").box(0, 0.3, 0.5, 1.4, 0.12, 2.4, "red_wool").box(0, 0.42, -1.4, 1, 0.3, 0.6, WHITE).globe(0, 0.4, 1.9, 0.8, "gray_wool");
        Model pot = new Model(k, 5.4, 1, -1.8, 0, 0, 0, 1);
        pot.box(0, 0.03, 0, 2, 0.06, 2, 20, 0, 0, "light_gray_concrete_powder").box(0, 0.05, 0, 1.3, 0.06, 1.3, 50, 0, 0, "black_concrete_powder").globe(0, 0.75, 0, 1.15, "black_concrete").hoop(0, 1.2, 0, 0.5, 0, 360, 8, 0.14, 0.14, "gray_concrete");
        for (int j = 0; j < 6; j++) pot.globe(Math.cos(j * 1.05) * 1.15, 0.14, Math.sin(j * 1.05) * 1.15, 0.5, "cobblestone");
    }

    /** To be rung by whoever comes in. */
    static void landingBell(Kit k) {
        k.box(-2, 1, -4, 2, 1, 6, WOOD);
        for (int z = -4; z <= 6; z += 5) for (int side = -1; side <= 1; side += 2) k.col(side * 3, z, -3, 3, LOG).set(side * 3, 4, z, "ebonwood_slab").set(side * 2, 0, z, "ebonwood_log[axis=x]");
        k.col(-2, 4, 2, 8, LOG).col(2, 4, 2, 8, LOG).box(-3, 9, 4, 3, 9, 4, "ebonwood_log[axis=x]").set(-1, 8, 4, "ebonwood_stairs[facing=west,half=top]").set(1, 8, 4, "ebonwood_stairs[facing=east,half=top]");
        Model.bell(new Model(k, 0, 5.2, 4, 90, 0, 7, 3.6), "heralds_brass", "chased_heralds_brass");
        new Model(k, 0, 5, 4, 0, 0, 0, 1).line(0.12, 0.12, ROPE, 0, 0.1, 0, 0.4, -1.4, 0.2, 0.3, -2.4, 0.3);
        k.set(-3, 5, 6, LAMP).set(3, 5, 6, LAMP).set(0, 6, 6, GLOW);
    }

    /** A lantern as tall as you, so that it could be seen from out there. */
    static void leftLantern(Kit k) {
        k.ball(0, 0, 0, 4.4, 3, 3.6, STONE + "|" + STONE + "|nightstone_bricks").box(-1, 3, -1, 1, 3, 1, POLISHED);
        Model m = new Model(k, 0, 4, 0, 14, 0, 0, 1);
        m.box(0, 0.2, 0, 2.6, 0.4, 2.6, "polished_blackstone").box(0, 3.5, 0, 2.8, 0.36, 2.8, "polished_blackstone").box(0, 3.85, 0, 1.9, 0.4, 1.9, "polished_blackstone").box(0, 4.2, 0, 1, 0.4, 1, "polished_blackstone");
        for (int a = -1; a <= 1; a += 2) for (int b = -1; b <= 1; b += 2) m.rod(a * 1.1, 0.4, b * 1.1, a * 1.1, 3.4, b * 1.1, 0.24, "polished_blackstone");
        m.box(0, 1.85, 0, 1.9, 2.9, 1.9, "white_stained_glass").box(0, 1, 0, 0.6, 1.2, 0.6, "smooth_quartz").box(0, 2, 0, 0.36, 0.8, 0.36, 45, 0, 0, "shroomlight");
        Model h = m.part(0, 4.5, 0, 0, 90, 0, 1);
        h.hoop(0, 0, 0.1, 1, 180, 360, 8, 0.16, 0.16, "iron_block");
        k.set(0, 5, 0, "minecraft:light[level=15]").set(2, 2, 3, "ebonwood_stairs[facing=west]");
    }

    /** The sea has had it open. */
    static void washedTrunk(Kit k) {
        k.patch(0, 0, 5, 0, SAND).set(0, 0, 0, "black_sand");
        Model m = new Model(k, 0, 0.8, -0.6, 10, 0, -7, 1);
        m.box(0, 0.14, 0, 5, 0.28, 3, "spruce_planks").box(0, 1.1, 1.4, 5, 2, 0.26, "spruce_planks").box(0, 1.1, -1.4, 5, 2, 0.26, "spruce_planks").box(-2.4, 1.1, 0, 0.26, 2, 2.8, "spruce_planks").box(2.4, 1.1, 0, 0.26, 2, 2.8, "spruce_planks");
        for (int side = -1; side <= 1; side += 2) m.box(side * 1.5, 1.1, 1.5, 0.4, 2.1, 0.2, "iron_block").box(side * 1.5, 3.2, -1.95, 0.4, 2.8, 0.2, 0, -14, 0, "iron_block").box(side * 2.4, 2.05, 1.4, 0.4, 0.3, 0.4, "iron_block");
        m.box(0, 3.3, -1.85, 5.1, 2.8, 0.3, 0, -14, 0, "spruce_planks").box(0, 1.8, 1.56, 0.6, 0.7, 0.2, "chased_heralds_brass");
        // Clothes, out over the edge of it and along the sand.
        m.box(-1.2, 2.1, 0.4, 1.8, 0.4, 2, 10, 10, 4, WHITE).box(-1.1, 1.5, 1.72, 1.6, 1.5, 0.2, "white_wool").box(0.8, 2.1, 0, 1.8, 0.5, 1.8, -12, 0, 8, "blue_wool").box(1, 1.2, 1.76, 1.1, 1.9, 0.2, 0, 0, 6, "blue_wool").box(0.1, 2.3, -0.5, 1.4, 0.4, 1, "red_wool");
        for (int j = 0; j < 7; j++) m.line(0.24, 0.14, j % 2 == 0 ? "dried_kelp_block" : "green_terracotta", -2 + j * 0.62, 2.1, 1.2, -2.05 + j * 0.62, 2.05, 1.72, -1.9 + j * 0.6, 1.4 - j % 3 * 0.4, 1.8, -2 + j * 0.64, 0.8 - j % 3 * 0.3, 1.75);
        // As far as the last few waves got.
        for (int j = 0; j < 15; j++) for (int row = 0; row < 3; row++) k.loose(-6 + j * 0.85, 1.03, 3.4 + row * 1.5 + Math.sin(j * 0.8 + row) * 0.5, row == 0 ? "white_concrete" : "light_gray_concrete", Math.cos(j * 0.8 + row) * 24, 0, 0, 0.95, 0.06, 0.3 - row * 0.06);
        k.loose(-1.6, 1.08, 3.4, "red_wool", 30, 0, 0, 1.7, 0.16, 1).loose(-2.5, 1.1, 3.9, "red_wool", 80, 0, 0, 1.3, 0.14, 0.4).loose(1.8, 1.08, 4.2, WHITE, -24, 0, 0, 1.4, 0.14, 1.2).chest(4, 1, 1, Direction.SOUTH).set(-4, 1, 1, LAMP).set(0, 4, 2, GLOW);
    }

    /** Side by side and pointing out. */
    static void shoes(Kit k) {
        k.patch(0, 0, 5, 0, SAND).disc(0, 0, 2, 0, "black_sand");
        for (int side = -1; side <= 1; side += 2) {
            Model m = new Model(k, side * 0.95, 1, 0.2, side * 5, 0, 0, 3.6);
            m.box(0, 0.05, 0.2, 0.4, 0.09, 0.62, "stripped_dark_oak_wood").box(0, 0.1, -0.34, 0.34, 0.2, 0.26, "stripped_dark_oak_wood").box(0, 0.19, 0.26, 0.37, 0.2, 0.46, "brown_terracotta").box(0, 0.24, -0.16, 0.34, 0.3, 0.5, "brown_terracotta").box(0, 0.29, -0.3, 0.35, 0.36, 0.22, "brown_terracotta").box(0, 0.4, -0.12, 0.2, 0.03, 0.34, "black_concrete");
            for (int j = 0; j < 3; j++) m.box(0, 0.32 - j * 0.015, 0.02 + j * 0.09, 0.26, 0.03, 0.04, WHITE);
            m.rod(0.02, 0.33, 0.06, 0.2, 0.27, 0.16, 0.035, WHITE).rod(-0.02, 0.33, 0.06, -0.18, 0.24, 0.18, 0.035, WHITE);
        }
        // Bare feet went on from here.
        for (int z = 3; z < 12; z++) k.set(z % 2 == 0 ? -1 : 1, 0, z, "soul_sand");
        k.set(-3, 1, -1, "black_candle[candles=2,lit=true]").set(0, 3, 1, GLOW);
    }

    /** For whoever had been rowing with it. */
    static void uprightOar(Kit k) {
        k.patch(0, 0, 5, 0, SAND).patch(0, 0, 2.6, 1, "black_sand|gravel|black_sand").disc(0, 0, 0.8, 2, "black_sand");
        for (int j = 0; j < 7; j++) k.loose(Math.cos(j * 0.9) * 2.4, 1.6, Math.sin(j * 0.9) * 2.4, "cobblestone", j * 40, 10, 0, 1, 0.8, 0.9);
        Model m = new Model(k, 0, 1.5, 0, 12, 0, 7, 1);
        m.rod(0, 0, 0, 0, 6.4, 0, 0.36, "birch_planks").box(0, 6.2, 0, 0.9, 0.5, 0.3, "birch_planks").box(0, 7.9, 0, 1.4, 3, 0.2, "birch_planks").box(0, 8.8, 0, 1.44, 0.6, 0.24, "red_wool").box(0, 8, 0, 1.44, 0.3, 0.24, "red_wool").box(0, 9.5, 0, 1, 0.4, 0.2, "birch_planks").rod(-0.5, 0.9, 0, 0.5, 0.9, 0, 0.3, "birch_planks");
        // Their hat's on it, and a cord with what they wore.
        m.box(0.5, 5, 0.4, 1.7, 0.16, 1.7, 0, 24, 18, "blue_wool").box(0.52, 5.35, 0.5, 1, 0.7, 1, 0, 24, 18, "blue_wool");
        k.show(1.5, 2.1, 1.3, "skeleton_skull", 30, 0, 0, 1.4).set(-2, 1, 2, LAMP).set(1, 5, 2, GLOW);
    }

    /** The boat it was meant for is under it. */
    static void coinNet(Kit k) {
        k.patch(0, 0, 6, 0, SAND);
        Model.boat(new Model(k, 0, 0.3, 0, 74, 3, 13, 14), "spruce_planks", "stripped_ebonwood_log[axis=y]", false);
        for (int j = 0; j < 34; j++) {
            double a = j * 2.4, r = 2.3 * Math.sqrt((j % 17 + 0.5) / 17), y = 2.6 + (j < 17 ? 0 : 0.7) - r * 0.35;
            k.loose(Math.cos(a) * r, y, Math.sin(a) * r * 0.75, j % 5 == 0 ? "raw_gold_block" : "gold_block", j * 47, j * 31 % 50 - 25, j * 17 % 40 - 20, 0.95, 0.2, 0.95);
        }
        // The net, drawn up to the hook it was lowered by.
        Model n = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        for (int j = 0; j < 10; j++) {
            double a = j * Math.PI / 5, b = a + Math.PI / 5;
            n.line(0.1, 0.1, ROPE, Math.cos(a) * 2.9, 0.6, Math.sin(a) * 2.3, Math.cos(b) * 2.6, 2.2, Math.sin(b) * 2, Math.cos(a) * 1.5, 3.7, Math.sin(a) * 1.2, 0, 5.4, 0).line(0.1, 0.1, ROPE, Math.cos(b) * 2.9, 0.6, Math.sin(b) * 2.3, Math.cos(a) * 2.6, 2.2, Math.sin(a) * 2, Math.cos(b) * 1.5, 3.7, Math.sin(b) * 1.2);
        }
        n.line(0.24, 0.24, ROPE, 0, 5.3, 0, 0.3, 7, 0, 1.6, 7.6, 0.4, 3.4, 5.2, 1.6, 4.4, 1.6, 3, 4.6, 0.2, 5);
        k.set(-4, 1, 2, LAMP).set(0, 5, 2, GLOW);
    }

    /** With something in it, that got here and wasn't read. */
    static void bottle(Kit k) {
        k.patch(0, 0, 5.4, 0, SAND).patch(0, -1, 2.4, 1, "|black_sand||gravel");
        Model m = new Model(k, -2.6, 2.1, 0, 0, 0, 82, 1);
        for (int q = 0; q < 2; q++) m.box(0, 1.8, 0, 2.2, 3.6, 2.2, q * 45, 0, 0, "lime_stained_glass").box(0, 3.9, 0, 1.6, 0.7, 1.6, q * 45, 0, 0, "lime_stained_glass").box(0, 5, 0, 0.9, 1.6, 0.9, q * 45, 0, 0, "lime_stained_glass");
        m.hoop(0, 5.7, 0, 0.55, 0, 360, 8, 0.2, 0.26, "green_concrete").box(0, 6.1, 0, 0.66, 0.9, 0.66, "stripped_oak_wood");
        m.rod(0.1, 0.4, 0, 0, 3.4, 0, 0.8, WHITE).rod(0.1, 0.4, 0, 0, 3.4, 0, 0.62, "smooth_quartz").box(0.05, 1.9, 0, 0.9, 0.34, 0.9, "red_wool");
        k.set(-1, 2, 0, GLOW).sign(2, 1, 3, "dark_oak_sign[rotation=15]", "bottle", 3).set(-4, 1, 3, LAMP);
    }

    /** All of them, side by side, with only the prows showing. */
    static void sunkBoats(Kit k) {
        k.patch(0, 0, 8.4, 0, SAND).disc(0, -1, 6.4, -1, "black_concrete").disc(0, -1, 6.4, 0, "water").set(-4, 0, 3, SAND).set(4, 0, 4, SAND).set(0, 0, 5, SAND);
        for (int j = 0; j < 4; j++) for (int q = 0; q < 2; q++) k.loose(-6 + j * 4, 0.98, -0.6 + j % 2 * 1.6, "light_gray_concrete", j * 7 - 10, 0, 0, 2.6 + q * 1.4, 0.03, 0.1).loose(-6 + j * 4, 0.97, 0.4 + q * 0.8 + j % 2 * 1.6, "light_gray_concrete", j * 7 - 10, 0, 0, 2 - q * 0.7, 0.03, 0.09);
        for (int j = 0; j < 4; j++) Model.boat(new Model(k, -6 + j * 4, 0.2 - j % 2 * 0.3, -2.2 + j % 2 * 1.6, j * 7 - 10, -52, j * 5 - 8, 8.6), "spruce_planks", "stripped_ebonwood_log[axis=y]", true);
        k.set(-4, 1, 3, LAMP).set(4, 1, 4, LAMP).set(0, 3, 3, GLOW).set(0, 1, 5, "black_candle[candles=4,lit=true]");
    }

    /** It wasn't untied. */
    static void cutMooring(Kit k) {
        k.patch(0, 0, 5, 0, SAND).box(-1, 0, -1, 1, 4, 1, LOG).box(-1, 5, -1, 1, 5, 1, "ebonwood_slab");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        for (int j = 0; j < 3; j++) for (int side = 0; side < 4; side++) m.part(0, 2 + j * 0.5, 0, side * 90, 0, j == 1 ? 5 : -3, 1).rod(-1.8, 0, 1.75, 1.8, 0, 1.75, 0.5, ROPE);
        // It comes off the post, down, and stops, with its end all undone.
        m.line(0.5, 0.5, ROPE, 1.7, 2.4, 1.7, 2.3, 1.2, 2.3, 3, 0.3, 2.7, 4.2, 0.25, 2.2, 5, 0.25, 3, 4.8, 0.25, 4.2);
        for (int j = 0; j < 4; j++) m.rod(4.8, 0.25, 4.2, 4.2 + j * 0.45, 0.2, 5.3 - j % 2 * 0.2, 0.18, ROPE);
        Model a = new Model(k, 2.4, 1.2, 4.4, 50, 0, 0, 1);
        a.rod(0, 0, 0, 0, 0, 1.6, 0.24, "spruce_wood").box(0.3, 0.05, 1.5, 0.9, 0.2, 0.7, "iron_block");
        k.set(0, 6, 0, LAMP).set(2, 3, 3, GLOW);
    }

    /** Worn by the one drop, that's still falling. */
    static void wornCup(Kit k) {
        k.disc(2, 0, 3.4, 0, POLISHED);
        for (int y = 0; y < 15; y++) k.disc(-4 + y * 0.13, 0, 2.9 - y * 0.13, y, y % 4 == 3 ? "crying_obsidian|nightstone" : "nightstone|nightstone|obsidian");
        k.bar(-2, 14, 0, 2, 15, 0, 1, STONE).set(2, 14, 0, STONE).set(2, 13, 0, "pointed_dripstone[vertical_direction=down,thickness=frustum]").set(2, 12, 0, "pointed_dripstone[vertical_direction=down,thickness=tip]");
        // A cup on a foot, as wide as your arms.
        k.set(2, 1, 0, POLISHED).set(2, 2, 0, "nightstone_brick_wall").disc(2, 0, 1.5, 3, MARAH).ring(2, 0, 1.6, 2.6, 4, PALE).disc(2, 0, 1.5, 4, "water").ring(2, 0, 1.6, 2.6, 3, "marahstone_slab[type=top]");
        // Straight down through the bottom of it, and out over the lip at the front.
        k.set(2, 4, 2, "air").set(2, 3, 2, "marahstone_slab[type=bottom]");
        for (int j = 0; j < 2; j++) k.loose(2, 4.93, 0, "white_concrete", j * 45, 0, 0, 1.3, 0.06, 1.3).loose(2, 4.96, 0, "black_concrete", j * 45, 0, 0, 0.9, 0.06, 0.9);
        k.loose(2, 4.4, 2.1, "light_blue_stained_glass", 0, 20, 0, 0.5, 0.1, 1.4).loose(2, 2.6, 2.75, "light_blue_stained_glass", 0, 0, 0, 0.4, 3.2, 0.14).loose(2, 1.05, 3.1, "light_blue_stained_glass", 0, 0, 0, 1.6, 0.08, 1.2);
        k.set(3, 5, 1, "minecraft:light[level=12]").loose(2, 9, 0, "light_blue_concrete", 45, 0, 0, 0.3, 0.6, 0.3).set(5, 1, 2, LAMP);
    }

    /** Hands over the eyes. */
    static void stoneChild(Kit k) {
        k.disc(0, 0, 3.6, 0, MARAH).disc(0, 0, 1.9, 1, MARAH);
        Model m = new Model(k, 0, 2, 0, 0, 0, 0, 1);
        m.box(0, 1, 0, 1.7, 2, 1.2, PALE).box(0, 0.3, 0, 2, 0.6, 1.5, PALE).box(0, 2.5, 0, 1.6, 1.4, 1, PALE);
        Model h = m.part(0, 2.9, 0.1, 0, 20, 0, 1.4);
        h.box(0, 0.75, 0, 1.4, 1.4, 1.4, PALE).box(0, 1.3, -0.15, 1.56, 0.6, 1.5, "marahstone_bricks").box(0, 0.8, -0.6, 1.56, 1.2, 0.5, "marahstone_bricks");
        for (int side = -1; side <= 1; side += 2) {
            m.rod(side * 0.85, 2.9, 0, side * 1.25, 2, 0.9, 0.46, PALE).rod(side * 1.25, 2, 0.9, side * 0.55, 3.7, 1.6, 0.42, PALE).box(side * 0.46, 4, 1.62, 0.8, 0.8, 0.26, 0, 20, side * -14, PALE);
            // They don't reach the ground.
            m.rod(side * 0.45, 0.3, 0.5, side * 0.5, 0.3, 2.1, 0.62, PALE).rod(side * 0.5, 0.35, 2.05, side * 0.5, -0.6, 2.2, 0.5, PALE).box(side * 0.52, -0.7, 2.4, 0.56, 0.36, 0.9, PALE);
        }
        k.set(-3, 1, 2, "black_candle[candles=3,lit=true]").set(3, 1, 2, LAMP).set(0, 4, 3, GLOW).strew(6, 0.12, "asphodel");
    }

    /** It has been up there since the wedding, or the other thing. */
    static void caughtVeil(Kit k) {
        k.bar(-3, 0, 0, -2, 9, 0, 1.1, LOG).bar(-2, 8, 0, 2, 11, 1, 0.5, "ebonwood_log[axis=x]").bar(-2, 9, 0, -6, 13, -2, 0, "ebonwood_log[axis=x]").bar(-2, 6, 0, -1, 9, -4, 0, "ebonwood_log[axis=z]").set(2, 12, 1, "ebonwood_log[axis=y]");
        // Caught by the wreath of it, and all of it hanging from there.
        Model m = new Model(k, 2.6, 11.2, 2, 0, 0, 0, 1);
        m.hoop(0, 0, 0, 0.62, 0, 360, 9, 0.24, 0.3, WHITE);
        for (int j = 0; j < 7; j++) m.globe(Math.cos(j * 0.9) * 0.68, 0.08, Math.sin(j * 0.9) * 0.68, 0.42, j % 2 == 0 ? "pink_wool" : WHITE);
        int n = 18;
        for (int j = 0; j < n; j++) {
            // It widens all the way down, and trails off to one side over the ground.
            double a = Math.PI * 2 * j / n, c = Math.cos(a), s = Math.sin(a), fold = j % 2 == 0 ? 1.12 : 0.9, about = 90 - Math.toDegrees(a), train = Math.max(0, c * 0.8 + s * 0.6);
            String lace = j % 3 == 0 ? WHITE : "white_stained_glass";
            double x1 = c * 0.95 * fold, z1 = s * 0.95 * fold, x2 = c * 1.8 * fold + train * 0.7, z2 = s * 1.8 * fold + train * 0.5, x3 = c * 2.9 * fold + train * 2, z3 = s * 2.9 * fold + train * 1.4;
            m.blade(c * 0.55, -0.1, s * 0.55, x1, -4, z1, 0.4, 0.05, about, lace).blade(x1, -4, z1, x2, -7.4, z2, 0.66, 0.05, about, lace).blade(x2, -7.4, z2, x3, -10.1, z3, 1.1, 0.05, about, lace);
            if (train > 0.2) m.blade(x3, -10.1, z3, x3 + c * train * 2.6 + train, -10.15, z3 + s * train * 2.6 + train * 0.7, 1.5, 0.05, 0, lace);
            double ex = x3 + (train > 0.2 ? c * train * 2.6 + train : 0), ez = z3 + (train > 0.2 ? s * train * 2.6 + train * 0.7 : 0);
            m.box(ex, -10.12, ez, 0.8, 0.09, 0.8, 45 + j * 20, 0, 0, WHITE);
        }
        k.set(2, 7, 4, GLOW).set(-2, 1, 3, LAMP);
    }

    /** They're all turned in, and none of them has a face. */
    static void hoodedRing(Kit k) {
        k.disc(0, 0, 7.6, 0, BRICK).disc(0, 0, 4, 0, STONE).disc(0, 0, 1.6, 0, "crying_obsidian|obsidian");
        for (int j = 0; j < 9; j++) {
            double a = j * Math.PI * 2 / 9, x = Math.cos(a) * 6.2, z = Math.sin(a) * 6.2;
            Model m = new Model(k, x, 1, z, -90 - Math.toDegrees(a), 7, 0, 5.4 + j * 7 % 3 * 0.5);
            m.box(0, 0.05, 0, 0.44, 0.1, 0.4, POLISHED).box(0, 0.28, 0, 0.34, 0.5, 0.28, POLISHED).box(0, 0.6, 0, 0.32, 0.34, 0.24, POLISHED).box(-0.17, 0.52, 0.06, 0.1, 0.44, 0.2, 0, 14, 0, POLISHED).box(0.17, 0.52, 0.06, 0.1, 0.44, 0.2, 0, 14, 0, POLISHED).box(0, 0.42, 0.18, 0.3, 0.1, 0.12, POLISHED);
            m.box(0, 0.88, -0.03, 0.27, 0.27, 0.2, 0, 10, 0, POLISHED).box(0, 1, 0.03, 0.27, 0.06, 0.3, 0, 14, 0, POLISHED).box(-0.12, 0.87, 0.08, 0.04, 0.24, 0.16, POLISHED).box(0.12, 0.87, 0.08, 0.04, 0.24, 0.16, POLISHED).box(0, 0.86, 0.075, 0.2, 0.2, 0.02, "black_concrete");
            if (j % 3 == 0) k.set((int) Math.round(Math.cos(a) * 4.4), 1, (int) Math.round(Math.sin(a) * 4.4), "black_candle[candles=4,lit=true]");
        }
        k.set(0, 1, 0, LAMP);
    }

    /** It rocks, if you're not looking. */
    static void cradle(Kit k) {
        k.disc(0, 0, 3.6, 0, BRICK).box(-2, 1, -1, 1, 1, 2, "purple_carpet");
        Model m = new Model(k, 0, 1.2, 0, 28, 0, 9, 1);
        Model.cradle(m, WOOD, LOG, "purple_wool");
        k.set(3, 1, 0, "ebonwood_stairs[facing=east]").set(-3, 1, 1, LAMP).set(0, 4, 2, GLOW);
    }

    /** Strung with hair, every colour of it. */
    static void hairHarp(Kit k) {
        k.disc(0, 0, 3.4, 0, BRICK).disc(0, 0, 1.7, 1, POLISHED);
        Model m = new Model(k, -0.3, 2, 0, 0, 0, 0, 1);
        m.rod(-1.7, 0.3, 0, -1.7, 6.6, 0, 0.42, BONE).globe(-1.7, 7, 0, 0.8, BONE).line(0.75, 0.5, BONE, -1.7, 0.3, 0, -0.4, 1.4, 0, 0.8, 2.8, 0, 1.7, 4.3, 0, 2.3, 5.8, 0).line(0.5, 0.5, BONE, -1.7, 6.7, 0, -0.9, 6.9, 0, 0, 6.3, 0, 1, 5.6, 0, 2.3, 5.8, 0).box(-1.4, 0.2, 0, 1.7, 0.44, 1, BONE);
        String[] hair = {"orange_terracotta", "black_wool", "yellow_wool", "brown_wool", "orange_wool", WHITE, "red_terracotta"};
        for (int j = 0; j < 7; j++) {
            double x = -1.15 + j * 0.45;
            double top = 6.7 - Math.max(0, j - 1) * 0.24, low = 0.8 + j * 0.56;
            // Tied round the neck in a braid, and the ends left hanging.
            for (int q = 0; q < 3; q++) m.box(x + (q % 2 * 2 - 1) * 0.05, top + 0.1 - q * 0.22, 0.3 - q * 0.02, 0.24, 0.2, 0.16, 0, 0, q % 2 * 60 - 30, hair[j]);
            if (j == 4) continue;
            for (int q = -1; q <= 1; q++) m.line(0.06, 0.05, hair[(j + (q == 0 ? 1 : 0)) % 7], x + q * 0.03, top, q * 0.05, x + q * 0.11, (top * 2 + low) / 3, q * 0.08, x - q * 0.07, (top + low * 2) / 3, q * 0.06, x + q * 0.05, low, 0);
            m.line(0.06, 0.04, hair[j], x, low + 0.1, 0.2, x + 0.2, low - 0.3, 0.45, x + 0.05, low - 0.7, 0.5, x + 0.3, low - 1, 0.6);
        }
        m.line(0.09, 0.09, hair[4], 0.65, 5.8, 0.1, 0.7, 5, 0.4, 0.4, 4.4, 0.6, 0.6, 3.7, 0.7);
        k.set(2, 2, 1, "").set(3, 1, 1, "ebonwood_stairs[facing=east]").set(-3, 1, 1, LAMP).set(0, 5, 2, GLOW);
    }

    /** Its face is to the wall. */
    static void turnedMirror(Kit k) {
        k.box(-4, 0, -3, 4, 0, 3, BRICK).box(-4, 1, -3, 4, 6, -3, BRICK).box(-4, 7, -3, 4, 7, -3, "nightstone_brick_slab").set(4, 6, -3, "air").set(4, 7, -3, "air").set(3, 7, -3, "air");
        // A cheval glass, tall and oval, swung round until its top leans on the wall. One edge of the silver still shows.
        Model stand = new Model(k, -0.4, 1, -0.4, 24, 0, 0, 1), m = stand.part(0, 3.5, 0, 0, -9, 0, 1);
        double[] oval = new double[17 * 3];
        for (int j = 0; j <= 16; j++) {
            double a = j * Math.PI / 8;
            oval[j * 3] = Math.cos(a) * 1.65;
            oval[j * 3 + 1] = Math.sin(a) * 2.9;
        }
        m.line(0.36, 0.36, "chased_heralds_brass", oval);
        for (int j = 0; j < 7; j++) {
            double x = -1.29 + j * 0.43, tall = 2 * 2.8 * Math.sqrt(Math.max(0.05, 1 - x * x / 2.7));
            m.box(x, 0, 0, 0.41, tall, 0.14, j % 2 == 0 ? "spruce_planks" : "stripped_spruce_wood").box(x * 1.16, 0, -0.26, 0.52, tall * 1.09, 0.16, "iron_block");
        }
        m.box(0, 1.1, 0.12, 2.6, 0.3, 0.14, "dark_oak_planks").box(0, -1.1, 0.12, 2.6, 0.3, 0.14, "dark_oak_planks").box(0, 3.1, 0, 0.8, 0.8, 0.3, 0, 0, 45, "heralds_brass");
        for (int side = -1; side <= 1; side += 2) stand.rod(side * 2.15, 0.2, 0, side * 2.15, 4.4, 0, 0.3, "chased_heralds_brass").globe(side * 2.15, 4.6, 0, 0.55, "heralds_brass").globe(side * 1.9, 3.5, 0, 0.5, "heralds_brass").rod(side * 2.15, 0.5, 0, side * 2.25, 0.05, 1.2, 0.3, "chased_heralds_brass").rod(side * 2.15, 0.5, 0, side * 2.25, 0.05, -1.2, 0.3, "chased_heralds_brass");
        stand.rod(-2.15, 0.5, 0, 2.15, 0.5, 0, 0.2, "chased_heralds_brass");
        // The small one on the stool, the same.
        k.set(3, 1, 1, "ebonwood_slab[type=top]");
        new Model(k, 3.5, 2.06, 1.6, 40, 0, 0, 1).box(0, 0, 0, 0.6, 0.1, 0.5, "heralds_brass").box(0, 0.01, 0, 0.5, 0.1, 0.62, "heralds_brass").rod(0, 0, 0.2, 0, 0, 0.8, 0.12, "heralds_brass").box(0, -0.04, 0, 0.66, 0.05, 0.66, "iron_block");
        k.set(-3, 1, 1, LAMP).set(1, 4, 2, GLOW);
    }

    /** She undoes it every night. */
    static void shroudLoom(Kit k) {
        k.disc(0, 0, 4.4, 0, BRICK);
        for (int side = -1; side <= 1; side += 2) k.col(side * 3, 0, 1, 7, "stripped_ebonwood_log[axis=y]").set(side * 3, 1, 1, "ebonwood_stairs[facing=north]").set(side * 3, 1, -1, "ebonwood_stairs[facing=south]");
        k.box(-3, 8, 0, 3, 8, 0, "stripped_ebonwood_log[axis=x]").box(-2, 1, 0, 2, 1, 0, "stripped_ebonwood_log[axis=x]");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        // Cloth down to where she's got to, and bare threads under it.
        double[] foot = {2.7, 2.7, 3.1, 3.1, 3.6, 4.2, 4.2, 5, 5.5, 5.5, 5.1, 5.1};
        for (int j = 0; j < 12; j++) m.box(-2.05 + j * 0.37, (foot[j] + 7) / 2, 0.1, 0.38, 7 - foot[j], 0.12, WHITE);
        m.box(0, 6.4, 0.12, 4.42, 0.24, 0.14, "purple_wool");
        // What's been pulled out of it, all one thread.
        m.line(0.13, 0.13, "purple_wool", 0.9, 5.3, 0.2, 1.3, 4.4, 0.9, 0.9, 2.6, 1.7, 1.5, 1, 2.3, 1.7, 0.2, 2.6);
        for (int j = 0; j < 4; j++) m.hoop(1.8, 0.1 + j * 0.13, 3, 0.8 - j * 0.13, 0, 360, 10, 0.17, 0.15, "purple_wool");
        for (int j = 0; j < 12; j++) m.rod(-2.1 + j * 0.38, 1, 0.1, -2.1 + j * 0.38, 3.8, 0.1, 0.06, WHITE).box(-2.1 + j * 0.38, 1.1, 0.4, 0.24, 0.4, 0.24, PALE);
        m.rod(-3.2, 3.2, 0.4, 3.2, 3.2, 0.4, 0.2, "spruce_wood").box(1.1, 3.6, 0.3, 1.1, 0.24, 0.3, 0, 0, 0, "spruce_wood");
        k.set(0, 1, 3, "ebonwood_stairs[facing=south]").loose(-2, 1.4, 2.6, WHITE, 20, 0, 30, 0.85, 0.85, 0.85).loose(-2.9, 1.3, 3, "purple_wool", 60, 20, 0, 0.7, 0.7, 0.7).set(3, 1, 3, LAMP).set(0, 5, 2, GLOW);
    }
}
