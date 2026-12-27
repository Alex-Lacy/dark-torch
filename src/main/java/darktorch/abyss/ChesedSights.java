package darktorch.abyss;

import net.minecraft.core.Direction;

/** Those of Chesed's finds that are one thing by itself on an island: warm colours, on ground that is all blue and green. First drafts by Opus: they need Astra's review. */
final class ChesedSights {
    private ChesedSights() {}

    private static final String BRICK = "mercystone_bricks", MARBLE = "polished_palace_marble", LOG = "mercywood_log[axis=y]", WOOD = "mercywood_planks", SNOW = "snow_block", GOLD = "gold_block", IRON = "iron_block", RED = "red_wool", BLUE = "blue_wool", WHITE = "white_wool", BROWN = "brown_wool", OAK = "stripped_oak_wood",
            GLOW = "minecraft:light[level=12]";

    /** Put out for whoever comes by, with a ladle on a string. */
    static void rainBarrel(Kit k) {
        k.disc(0, 0, 4, 0, BRICK);
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        double[] r = {1.55, 1.85, 1.95, 1.85, 1.6};
        for (int y = 0; y < 5; y++) m.hoop(0, 0.4 + y * 0.8, 0, r[y], 0, 360, 12, 0.24, 0.8, "spruce_planks");
        for (int y : new int[] {0, 2, 4}) m.hoop(0, 0.6 + y * 0.7, 0, r[y] + 0.13, 0, 360, 12, 0.16, 0.26, "polished_blackstone");
        for (int j = 0; j < 4; j++) m.box(0, 3.5, 0, 3.2, 0.1 + j * 0.002, 1.3, j * 45, 0, 0, "light_blue_concrete");
        // The gutter that fills it, and the drops off the end.
        k.col(-4, -2, 1, 7, LOG).set(-4, 0, -2, BRICK);
        m.rod(-4, 7.4, -2.6, 0.2, 6.3, 0.2, 0.9, WOOD).rod(-4, 7.7, -2.6, 0.24, 6.6, 0.22, 0.6, "light_blue_concrete");
        for (int j = 0; j < 4; j++) m.box(0.4, 5.9 - j * 0.6, 0.3, 0.2, 0.36, 0.2, 45, 0, 0, "light_blue_concrete");
        Model ladle = m.part(1.2, 2.2, 2.2, 28, 0, 8, 1);
        ladle.hoop(0, 0, 0, 0.6, 0, 360, 10, 0.14, 0.5, IRON).box(0, -0.3, 0, 0.9, 0.2, 0.9, IRON).box(0, 0.1, 0, 0.8, 0.06, 0.8, "black_concrete").rod(0.5, 0.1, 0, 0.7, 2.7, 0, 0.2, IRON).rod(0.7, 2.6, 0, 0.45, 3, 0, 0.18, IRON);
        m.line(0.1, 0.1, "brown_wool", 1.75, 5.05, 1.9, 1.5, 4.1, 2.2, 0.8, 3.8, 2.1, 0.4, 3.6, 2);
        k.set(3, 1, 1, BRICK).set(3, 1, 2, "mercystone_brick_stairs[facing=north]");
    }

    /** Left open over an empty seat, in case. */
    static void umbrella(Kit k) {
        k.box(-2, 0, -1, 3, 0, 3, BRICK).box(-1, 1, 0, 2, 1, 0, "mercywood_stairs[facing=north]").set(-2, 1, 0, "mercywood_fence").set(3, 1, 0, "mercywood_fence");
        Model m = new Model(k, 0.5, 1.4, -0.1, 0, 0, 7, 1);
        m.rod(0, 0, 0, 0, 5.8, 0, 0.2, "dark_oak_wood").line(0.24, 0.24, "dark_oak_wood", 0, 0.1, 0, 0.1, -0.4, 0.1, 0.4, -0.5, 0.3, 0.6, -0.1, 0.4).rod(0, 5.8, 0, 0, 6.7, 0, 0.14, IRON);
        // Eight panels, in three rows that come down steeper.
        for (int j = 0; j < 8; j++) {
            Model p = m.part(0, 5.9, 0, j * 45, 0, 0, 1);
            String of = j % 2 == 0 ? RED : WHITE;
            p.box(0, -0.12, 0.65, 0.6, 0.1, 1.4, 0, 12, 0, of).box(0, -0.55, 1.8, 1.5, 0.1, 1.2, 0, 26, 0, of).box(0, -1.2, 2.7, 2.24, 0.1, 1.2, 0, 42, 0, of).rod(0, -0.2, 0.1, 0, -1.6, 3.1, 0.07, IRON);
        }
        k.loose(1.6, 1.7, 0.1, BLUE, 14, 0, 0, 0.9, 0.24, 0.7).set(2, 3, 2, GLOW);
    }

    /** Five of them, tied, as long as an arm for each of whoever's it is. */
    static void shepherdsPipe(Kit k) {
        k.ball(0, 0, 0, 3.4, 2.4, 2.6, "mercystone|mossy_cobblestone");
        Model m = new Model(k, 0, 3, 0.3, 0, -14, 6, 1);
        for (int j = 0; j < 7; j++) {
            double tall = 5.6 - j * 0.6, x = -2.1 + j * 0.7;
            for (int q = 0; q < 2; q++) m.box(x, 5.4 - tall / 2, 0, 0.6, tall, 0.6 - q * 0.004, q * 45, 0, 0, "bamboo_block[axis=y]");
            m.box(x, 5.42, 0, 0.4, 0.06, 0.4, "black_concrete");
        }
        m.box(0, 4.4, 0, 5.1, 0.36, 0.8, RED).box(0, 2.9, 0, 5.1, 0.3, 0.76, 0, 0, -6, RED).rod(2.4, 4.3, 0.4, 3.1, 2.4, 0.6, 0.16, RED).rod(2.4, 4.3, 0.4, 2.7, 2, 0.8, 0.16, RED);
        k.strew(7, 0.3, "short_grass|white_tulip");
    }

    /** Still walking, by the look of them. */
    static void icePilgrim(Kit k) {
        k.patch(0, 0, 5, 0, SNOW).box(-2, 0, -2, 2, 0, 2, "packed_ice");
        for (int y = 1; y <= 8; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            double r = AbyssMap.hypot(x, z) + (y > 5 ? (y - 5) * 0.55 : 0);
            // Broken open towards you, so that you can see who it is.
            if (r < 2.9 && (r > 1.6 || y > 7) && !(z > 0 && Math.abs(x) < 2 && y > 2 && y < 8)) k.set(x, y, z, "ice");
        }
        Model m = new Model(k, 0, 1, 0, 38, 6, 0, 5.6);
        Model.robed(m, "brown_terracotta", BROWN, "white_terracotta");
        // In the middle of a step: one foot out in front, and the other just leaving the ground.
        m.rod(-0.09, 0.3, 0.05, -0.11, 0.06, 0.4, 0.15, "brown_terracotta").box(-0.11, 0.03, 0.46, 0.13, 0.07, 0.22, "dark_oak_wood").rod(0.09, 0.3, -0.05, 0.11, 0.12, -0.36, 0.15, "brown_terracotta").box(0.11, 0.09, -0.42, 0.13, 0.07, 0.2, 0, 50, 0, "dark_oak_wood");
        m.rod(-0.18, 0.64, 0, -0.27, 0.44, -0.24, 0.11, "brown_terracotta").box(-0.28, 0.41, -0.28, 0.08, 0.08, 0.08, "white_terracotta").rod(0.18, 0.64, 0, 0.3, 0.5, 0.24, 0.11, "brown_terracotta").rod(0.32, 0, 0.26, 0.29, 0.95, 0.22, 0.045, "dark_oak_wood").box(-0.02, 0.56, -0.2, 0.28, 0.3, 0.16, "orange_terracotta").box(0, 0.74, -0.2, 0.36, 0.09, 0.14, RED);
        k.set(0, 5, 0, "minecraft:light[level=12]").set(3, 1, 1, "packed_ice").set(-3, 1, -1, "packed_ice").set(-3, 2, -1, "ice");
    }

    /** It froze while it was burning, all in a moment. */
    static void frozenFire(Kit k) {
        k.patch(0, 0, 6, 0, SNOW).ring(0, 0, 2.3, 3.3, 1, "cobblestone|mercystone").disc(0, 0, 2.2, 0, "blackstone");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        for (int j = 0; j < 5; j++) m.part(0, 0.5, 0, j * 72, 0, 0, 1).rod(0, 0, 2.1, 0, 1.3, -0.4, 0.62, "dark_oak_log[axis=y]");
        // Tongues, each of three pieces that lean and thin out.
        for (int j = 0; j < 9; j++) {
            double a = j * 2.4, r = j == 0 ? 0 : 0.5 + j % 3 * 0.35, tall = j == 0 ? 6.4 : 4.6 - j * 0.28, x = Math.cos(a) * r, z = Math.sin(a) * r, bend = j % 2 == 0 ? 0.3 : -0.3;
            m.rod(x, 0.8, z, x * 1.4 + bend, 0.8 + tall * 0.42, z * 1.4, 0.95, "blue_ice").rod(x * 1.4 + bend, 0.8 + tall * 0.38, z * 1.4, x * 1.3 - bend, 0.8 + tall * 0.75, z * 1.3, 0.62, "packed_ice").rod(x * 1.3 - bend, 0.8 + tall * 0.7, z * 1.3, x * 1.2 + bend * 0.4, 0.8 + tall, z * 1.2, 0.28, "white_concrete");
        }
        k.set(-5, 1, 0, "mercywood_log[axis=z]").set(-5, 1, 1, "mercywood_log[axis=z]").set(0, 1, 5, "mercywood_log[axis=x]").set(1, 1, 5, "mercywood_log[axis=x]").set(0, 4, 2, GLOW);
    }

    /** Loaded, and nobody in front of it. */
    static void sled(Kit k) {
        k.patch(0, 0, 6.4, 0, SNOW);
        Model m = new Model(k, 0, 1, -0.5, 64, 0, 0, 1);
        for (int side = -1; side <= 1; side += 2) {
            m.line(0.26, 0.26, IRON, side * 1.1, 0.13, -3.2, side * 1.1, 0.13, 2.4, side * 1.1, 0.5, 3.4, side * 1.1, 1.3, 4, side * 1.1, 2.1, 3.9, side * 1.1, 2.3, 3.3);
            for (int j = -1; j <= 1; j++) m.rod(side * 1.1, 0.2, j * 1.9 - 0.3, side * 1, 1.1, j * 1.9 - 0.3, 0.2, "dark_oak_wood");
        }
        for (int j = -2; j <= 2; j++) m.box(j * 0.55, 1.15, -0.2, 0.48, 0.16, 6, RED);
        m.rod(-1.1, 2.3, 3.4, 1.1, 2.3, 3.4, 0.24, "dark_oak_wood");
        // Presents, a sack, and a barrel on its side.
        m.box(-0.4, 2.1, 1.1, 1.6, 1.7, 1.6, 8, 0, 0, "green_wool").box(-0.4, 2.1, 1.1, 1.64, 1.74, 0.3, 8, 0, 0, GOLD).box(-0.4, 2.1, 1.1, 0.3, 1.74, 1.64, 8, 0, 0, GOLD).box(0.2, 2, -0.8, 2, 1.5, 1.6, -6, 0, 0, BLUE).box(0.2, 2, -0.8, 2.04, 1.54, 0.3, -6, 0, 0, WHITE).box(0, 2.1, -2.4, 1.8, 1.8, 1.2, 0, 0, 8, BROWN).box(0, 3.1, -2.4, 0.7, 0.5, 0.6, BROWN).box(0.3, 3.2, -0.8, 1.1, 0.9, 1, 20, 0, 0, RED);
        m.line(0.12, 0.12, BROWN, -0.9, 1.4, 4, -0.7, 0.4, 5, 0, 0.15, 6.2, 0.7, 0.4, 5, 0.9, 1.4, 4);
        k.barrel(3, 1, -4);
    }

    /** It has somebody's scarf. */
    static void snowFigure(Kit k) {
        k.patch(0, 0, 5.4, 0, SNOW).ball(0, 2, 0, 2.4, 2.1, 2.4, SNOW);
        Model m = new Model(k, 0, 1, 0, 10, 0, 0, 1);
        for (int j = 0; j < 3; j++) m.box(0, 4.7, 0, j == 0 ? 3.4 : 2.7, j == 1 ? 2.9 : 2.2, j == 2 ? 3.4 : 2.7, SNOW).box(0, 7.1, 0, j == 0 ? 2.5 : 2, j == 1 ? 2.5 : 1.9, j == 2 ? 2.5 : 2, SNOW);
        m.hoop(0, 6, 0, 1.35, 0, 360, 10, 0.5, 0.6, RED).box(0.8, 5, 1.6, 0.7, 2, 0.24, 0, -8, -6, RED).box(0.86, 4.1, 1.76, 0.72, 0.3, 0.26, 0, -8, -6, WHITE).box(0.82, 4.7, 1.68, 0.72, 0.24, 0.26, 0, -8, -6, WHITE);
        m.rod(0, 7.1, 1.2, 0.1, 7, 2.8, 0.36, "orange_concrete").globe(-0.5, 7.6, 1.22, 0.32, "black_concrete").globe(0.5, 7.6, 1.22, 0.32, "black_concrete");
        for (int j = 0; j < 5; j++) m.globe(-0.6 + j * 0.3, 6.6 + Math.abs(j - 2) * 0.1, 1.16, 0.18, "black_concrete");
        for (int j = 0; j < 3; j++) m.globe(0, 5.3 - j * 0.7, 1.72, 0.32, "black_concrete");
        for (int side = -1; side <= 1; side += 2) m.rod(side * 1.4, 5, 0, side * 3.6, 6.4, 0.3, 0.22, "dark_oak_wood").rod(side * 3, 6, 0.2, side * 3.3, 7, 0.4, 0.14, "dark_oak_wood").rod(side * 3.2, 6.1, 0.2, side * 4, 6, 0.5, 0.14, "dark_oak_wood");
        m.box(0, 8.3, 0, 2.7, 0.2, 2.7, "black_wool").box(0, 9.1, 0, 1.7, 1.6, 1.7, "black_wool").box(0, 8.65, 0, 1.76, 0.4, 1.76, RED);
    }

    /** It would only take somebody to thaw it. */
    static void icedBell(Kit k) {
        k.patch(0, 0, 5, 0, SNOW);
        for (int side = -1; side <= 1; side += 2) k.box(side * 4, 0, -1, side * 4, 0, 1, BRICK).col(side * 4, 0, 1, 9, LOG).set(side * 4, 1, 1, "mercystone_brick_stairs[facing=north]").set(side * 4, 1, -1, "mercystone_brick_stairs[facing=south]").set(side * 3, 9, 0, "mercywood_stairs[facing=" + (side < 0 ? "west" : "east") + ",half=top]");
        k.box(-5, 10, 0, 5, 10, 0, "mercywood_log[axis=x]").box(-4, 11, 0, 4, 11, 0, "snow[layers=4]");
        Model m = new Model(k, 0, 4.4, 0, 0, 0, 5, 5.2);
        Model.bell(m, "heralds_brass", "chased_heralds_brass");
        // Ice on it, and off its lip.
        for (int j = 0; j < 11; j++) {
            double a = j * 0.571, len = 0.2 + j * 7 % 5 * 0.09;
            m.rod(Math.cos(a) * 0.4, 0.05, Math.sin(a) * 0.4, Math.cos(a) * 0.4, 0.05 - len * 0.6, Math.sin(a) * 0.4, 0.1, "packed_ice").rod(Math.cos(a) * 0.4, 0.05 - len * 0.5, Math.sin(a) * 0.4, Math.cos(a) * 0.4, 0.05 - len, Math.sin(a) * 0.4, 0.05, "blue_ice");
        }
        m.box(0, 0.4, 0, 0.72, 0.94, 0.72, 20, 0, 0, "ice").box(0.06, 0.84, 0, 0.5, 0.1, 0.5, 30, 0, 0, SNOW);
        for (int j = 0; j < 6; j++) k.loose(-3 + j * 1.2, 9.6 - j % 3 * 0.2, 0.3, "packed_ice", 0, 0, 0, 0.24, 1 + j % 3 * 0.5, 0.24);
        k.set(0, 3, 2, GLOW);
    }

    /** What's in the bowl on the left is what's owed. */
    static void taxTable(Kit k) {
        k.box(-5, 0, -3, 5, 0, 4, MARBLE).box(-3, 1, 0, 3, 1, 1, WOOD).box(-3, 2, 0, 3, 2, 1, "mercywood_slab[type=bottom]");
        k.box(-3, 1, 2, 3, 1, 2, "").set(0, 1, -1, "mercywood_stairs[facing=north]");
        Model m = new Model(k, 0, 2.5, 0.5, 0, 0, 0, 1);
        m.box(0, 0.04, 0, 7.2, 0.08, 2.3, RED).box(0, -0.6, 1.1, 7.2, 1.2, 0.1, RED).box(0, -1.1, 1.13, 7.2, 0.2, 0.1, GOLD);
        // Money in piles, a great open book, a pen.
        for (int j = 0; j < 9; j++) {
            double x = -3 + j % 3 * 0.65, z = -0.6 + j / 3 * 0.6, tall = 0.4 + j * 5 % 7 * 0.22;
            for (double y = 0; y < tall; y += 0.22) m.box(x + (y * 31 % 0.1), 0.2 + y, z, 0.5, 0.18, 0.5, y * 90, 0, 0, GOLD);
        }
        Model.openBook(m.part(0.4, 0.1, 0.1, 0, 0, 0, 2.6), BROWN, "white_concrete", "black_concrete");
        m.box(2.7, 0.35, -0.2, 0.6, 0.6, 0.6, "black_concrete");
        Model.feather(m.part(2.7, 0.5, -0.2, 0, 0, 16, 2.6), 0.2, 6, "white_concrete", "white_concrete", "smooth_quartz");
        k.sign(4, 1, 3, "birch_sign[rotation=15]", "tax", 3).chest(-4, 1, -1, Direction.SOUTH).col(4, -2, 1, 5, LOG);
        k.loose(4, 5, -1.4, BLUE, 0, 0, 0, 1.6, 2.8, 0.1).loose(4, 5.2, -1.32, GOLD, 0, 0, 45, 0.7, 0.7, 0.08);
    }

    /** A palm, held up: whoever goes by puts theirs to it. */
    static void handStone(Kit k) {
        k.box(-3, 0, -1, 3, 0, 3, BRICK).box(-2, 1, -1, 2, 8, 0, "mercystone").box(-1, 9, -1, 1, 9, 0, "mercystone").set(-2, 9, 0, "mercystone_slab").set(2, 9, 0, "mercystone_slab").set(-2, 9, -1, "mercystone_slab").set(2, 9, -1, "mercystone_slab");
        Model m = new Model(k, 0.1, 1.4, 0.6, 0, 0, 0, 1);
        m.box(0, 2.6, 0, 2.3, 2.5, 0.36, GOLD).box(0, 1.1, 0, 1.5, 1, 0.34, GOLD);
        double[] tall = {1.9, 2.6, 2.9, 2.5};
        for (int j = 0; j < 4; j++) m.box(0.9 - j * 0.6 + (j - 1.5) * -0.12, 3.8 + tall[j] / 2, 0, 0.5, tall[j], 0.36, 0, 0, (1.5 - j) * 5, GOLD);
        m.box(-1.55, 3.1, 0, 0.55, 2, 0.34, 0, 0, -36, GOLD).box(0, 2.5, 0.2, 0.9, 0.9, 0.06, 0, 0, 45, "light_blue_concrete");
        k.set(-3, 1, 1, "light_blue_candle[candles=3,lit=true]").set(3, 1, 1, "light_blue_candle[candles=2,lit=true]").set(0, 4, 3, GLOW);
    }

    /** All of them empty. Yours would be the last. */
    static void almsBowls(Kit k) {
        k.box(-6, 0, -1, 6, 0, 3, MARBLE).box(-6, 1, -1, 6, 1, 0, "palace_marble_slab[type=top]");
        for (int j = 0; j < 5; j++) {
            Model m = new Model(k, -5 + j * 2.5, 2.15, j == 4 ? 0.3 : -0.5, 0, 24, 0, 1.1);
            m.hoop(0, 0.7, 0, 0.88, 0, 360, 10, 0.18, 0.5, OAK).hoop(0, 0.32, 0, 0.62, 0, 360, 8, 0.4, 0.34, OAK).box(0, 0.12, 0, 0.9, 0.2, 0.9, OAK);
            for (int q = 0; q < 2; q++) m.box(0, 0.24, 0, 0.9, 0.06, 0.9, q * 45, 0, 0, "brown_concrete");
        }
        // Whose they were.
        Model.kneeling(new Model(k, 0, 1, 2.3, 180, 0, 0, 3.4), 24, "brown_wool", "white_terracotta", "light_gray_wool");
        k.set(3, 1, 3, "light_blue_candle[candles=2,lit=true]");
    }

    /** The rain has had his face, and left him the crown. */
    static void wornKing(Kit k) {
        k.box(-3, 0, -3, 3, 0, 3, BRICK).box(-2, 1, -2, 2, 2, 2, BRICK).box(-2, 3, -2, 2, 3, 2, MARBLE);
        Model m = new Model(k, 0, 4, 0, 0, 0, 0, 1);
        String s = "palace_marble", p = "polished_palace_marble";
        m.box(0, 1.6, 0, 3, 3.2, 2.2, s).box(0, 0.4, 0.1, 3.6, 0.8, 2.8, s).box(0, 4.6, 0, 2.8, 3, 1.9, p).box(0, 5.9, 0, 3.8, 0.8, 2, p);
        // A cloak, one arm across him, and one that held something out and isn't there from the elbow.
        m.box(0, 3.4, -1.1, 3.8, 6, 0.4, s).rod(1.7, 5.9, 0, 2, 4, 0.7, 0.9, p).rod(2, 4.1, 0.7, 0.4, 4.1, 1.4, 0.8, p).rod(-1.7, 5.9, 0, -2.3, 4.6, 1, 0.9, p);
        m.box(0, 7.3, 0, 1.8, 2, 1.8, p).box(0, 6.6, 0.75, 1.3, 1.5, 0.6, s).box(0, 8.4, 0, 2, 0.5, 2, GOLD);
        for (int j = 0; j < 8; j++) m.box(Math.cos(j * Math.PI / 4) * 1.05, 9, Math.sin(j * Math.PI / 4) * 1.05, 0.4, j % 2 == 0 ? 1.3 : 0.8, 0.4, -45 * j, 0, 0, GOLD);
        // Sword, with its point down in front of him.
        Model.sword(m.part(0.4, -0.2, 1.75, 0, 0, 0, 6), p, GOLD, s);
        for (int j = 0; j < 5; j++) m.box(-0.8 + j * 0.4, 7.2 - j % 2 * 0.4, 0.93, 0.12, 1, 0.06, 0, 0, 0, "light_blue_terracotta").box(-0.9 + j * 0.45, 4.9 - j % 2 * 0.5, 1.02, 0.14, 2.4 + j % 2, 0.08, "light_blue_terracotta");
        // One cheek of it is nearly gone.
        m.box(0.7, 7.1, 0.7, 0.6, 1.2, 0.6, 45, 0, 0, s).box(-0.45, 7.45, 0.92, 0.36, 0.16, 0.06, s).box(0.35, 7.4, 0.92, 0.3, 0.12, 0.06, s);
    }

    /** A loaf on one side. On the other, nothing, and it's the lower. */
    static void loafScale(Kit k) {
        k.disc(0, 0, 4, 0, MARBLE).disc(0, 0, 1.4, 1, BRICK);
        Model m = new Model(k, 0, 2, 0, 0, 0, 0, 1.35);
        double[] at = Model.scales(m, 4.6, -21, OAK, GOLD);
        for (int j = 0; j < 3; j++) m.box(at[2] - 0.02 * j, at[3] + 0.4 - j * 0.06, 0, 1.5 - j * 0.14, 0.62 + j * 0.05, 0.9 - j * 0.2, 0, 0, 0, "orange_terracotta");
        for (int j = -1; j <= 1; j++) m.box(at[2] + j * 0.4, at[3] + 0.74, 0, 0.1, 0.06, 0.66, 24, 0, 0, "white_terracotta");
        k.set(-3, 1, 2, "light_blue_candle[candles=2,lit=true]").set(0, 3, 3, GLOW);
    }

    /** For whoever has none. There's a lock on it now. */
    static void poorBox(Kit k) {
        k.disc(0, 0, 3.6, 0, MARBLE).box(-1, 1, -1, 1, 1, 1, BRICK).col(0, 0, 2, 2, BRICK);
        Model m = new Model(k, 0, 3, 0, 0, 0, 0, 1);
        m.box(0, 1.3, 0, 3.4, 2.4, 2.4, OAK);
        for (int side = -1; side <= 1; side += 2) m.box(side * 1.3, 1.35, 0, 0.36, 2.6, 2.56, IRON).box(side * 1.55, 0.2, 0, 0.5, 0.4, 2.6, IRON);
        m.box(0, 2.65, 0, 3.6, 0.3, 2.6, "dark_oak_wood").box(0, 2.82, 0, 1.4, 0.06, 0.34, "black_concrete").box(0.1, 3.3, 0, 0.9, 0.9, 0.12, 0, 0, 20, GOLD).box(0.1, 3.3, 0, 0.9, 0.9, 0.116, 0, 0, 65, GOLD);
        m.box(0, 1.2, 1.35, 1.1, 1, 0.34, GOLD).box(0, 1.15, 1.54, 0.2, 0.46, 0.06, "black_concrete").rod(-0.36, 1.6, 1.35, -0.36, 2.2, 1.35, 0.18, IRON).rod(0.36, 1.6, 1.35, 0.36, 2.2, 1.35, 0.18, IRON).rod(-0.44, 2.2, 1.35, 0.44, 2.2, 1.35, 0.18, IRON);
        k.sign(2, 1, 2, "birch_sign[rotation=0]", "poor_box", 2).set(-2, 1, 2, "light_blue_candle[candles=1,lit=true]");
    }

    /** Somebody is still paying, or was. */
    static void debtorsStocks(Kit k) {
        k.box(-4, 0, -3, 4, 0, 3, MARBLE).box(-3, 1, -2, 3, 1, -2, "mercywood_slab");
        for (int side = -1; side <= 1; side += 2) k.col(side * 4, 0, 1, 4, LOG).set(side * 4, 5, 0, "mercywood_slab");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        m.box(0, 0.9, 0, 7.2, 1.3, 0.5, OAK).box(0, 2.24, 0, 7.2, 1.3, 0.5, OAK).box(0, 1.56, 0, 7.3, 0.08, 0.56, "black_concrete").box(3, 3.1, 0, 0.8, 0.5, 0.7, IRON);
        // Four holes, and one pair with boots in it.
        for (int j = 0; j < 4; j++) m.box(-2.4 + j * 1.6, 1.56, 0, 0.9, 0.9, 0.54, "black_concrete").box(-2.4 + j * 1.6, 1.56, 0, 0.9, 0.9, 0.536, 0, 0, 45, "black_concrete");
        for (int j = 0; j < 2; j++) Model.boot(m.part(0.8 + j * 1.6, 1.55, 1.3, 0, -90, 0, 1.7), "brown_terracotta", "stripped_dark_oak_wood", 0.62);
        k.set(-3, 1, 2, "light_blue_candle[candles=1]").loose(-2, 1.2, 2, "gray_wool", 30, 0, 0, 1.2, 0.3, 0.9);
    }

    /** Nobody has torn it down. Somebody has written on it. */
    static void proclamation(Kit k) {
        k.box(-4, 0, -1, 4, 0, 2, MARBLE);
        for (int side = -1; side <= 1; side += 2) k.col(side * 4, 0, 1, 8, LOG).set(side * 4, 9, 0, "mercystone_brick_wall");
        k.box(-3, 2, 0, 3, 7, 0, WOOD).box(-5, 8, 0, -5, 8, 0, "mercywood_slab").box(-3, 8, 0, 3, 8, 0, "mercywood_log[axis=x]").set(5, 8, 0, "mercywood_slab");
        Model m = new Model(k, 0, 5, 0.6, 0, 0, 0, 1);
        m.box(-0.2, 0, 0, 3.6, 4.6, 0.06, 0, 0, -2, "white_concrete").rod(-2.1, 2.4, 0.06, 1.8, 2.5, 0.06, 0.4, WHITE).rod(-2.05, -2.3, 0.06, 1.8, -2.2, 0.06, 0.4, WHITE);
        m.box(-0.2, 1.6, 0.05, 1, 0.7, 0.04, 0, 0, 0, GOLD);
        for (int j = 0; j < 5; j++) m.box(-0.2 - j % 2 * 0.2, 0.9 - j * 0.42, 0.05, 2.8 - j % 2 * 0.4, 0.16, 0.04, "black_concrete");
        m.box(1.1, -1.6, 0.12, 0.9, 0.9, 0.16, 0, 0, 15, "red_concrete").box(1.1, -1.6, 0.12, 0.9, 0.9, 0.156, 0, 0, 60, "red_concrete").box(1.3, -2.4, 0.08, 0.3, 1.1, 0.04, 0, 0, 10, RED);
        m.box(-0.2, 0.1, 0.09, 4, 0.24, 0.05, 0, 0, 38, "red_concrete").box(-2.9, 1.4, 0, 0.9, 1.4, 0.05, 0, 0, 7, "white_terracotta").box(2.7, 0.8, 0, 0.9, 1.3, 0.05, 0, 0, -8, "yellow_terracotta");
        k.sign(2, 1, 2, "birch_sign[rotation=15]", "proclaimed", 4).set(-3, 1, 1, "light_blue_candle[candles=2,lit=true]").set(0, 5, 3, GLOW);
    }

    /** The King's, by the collar. It got out, and lay down here. */
    static void sleepingDeer(Kit k) {
        k.patch(0, 0, 5, 0, "moss_block").patch(0, 0, 4.4, 1, "|moss_carpet|short_grass");
        Model m = new Model(k, 0, 1, 0, 58, 0, 0, 1.5);
        String fur = "orange_terracotta", pale = "white_terracotta";
        for (int j = 0; j < 2; j++) m.box(0, 0.95, -0.4, j == 0 ? 1.8 : 1.4, j == 0 ? 1.3 : 1.7, 3, fur);
        m.box(0, 0.4, -0.4, 1.7, 0.5, 2.8, pale).box(0, 1.1, -1.9, 1.2, 1.2, 0.5, fur).box(0, 1.4, -2.2, 0.4, 0.6, 0.4, pale).box(0, 1, 1.1, 1.3, 1.4, 0.8, fur);
        // Its neck is up and round, and its nose along its side.
        m.rod(0, 1.3, 1.2, 0.5, 2.6, 1.9, 0.85, fur).rod(0.45, 2.3, 1.7, 0.6, 2.8, 2, 0.95, GOLD);
        Model h = m.part(0.6, 2.9, 1.9, 62, 26, 0, 1);
        h.box(0, 0.1, 0.1, 0.8, 0.8, 0.9, fur).box(0, -0.05, 0.8, 0.5, 0.5, 0.8, fur).box(0, 0, 1.22, 0.36, 0.3, 0.14, "black_concrete").box(-0.42, 0.14, 0.3, 0.04, 0.08, 0.3, "black_concrete").box(0.42, 0.14, 0.3, 0.04, 0.08, 0.3, "black_concrete").box(-0.7, 0.35, -0.15, 0.7, 0.36, 0.16, 0, 0, -20, fur).box(0.7, 0.35, -0.15, 0.7, 0.36, 0.16, 0, 0, 20, fur);
        for (int side = -1; side <= 1; side += 2) {
            h.line(0.2, 0.12, "stripped_birch_wood", side * 0.25, 0.4, -0.1, side * 0.8, 1.3, -0.5, side * 1.3, 2, -0.3, side * 1.2, 2.9, 0.1).rod(side * 0.8, 1.3, -0.5, side * 0.6, 2.1, 0.1, 0.13, "stripped_birch_wood").rod(side * 1.3, 2, -0.3, side * 1.9, 2.5, -0.1, 0.12, "stripped_birch_wood").rod(side * 1.1, 1.7, -0.4, side * 0.9, 2.6, -0.8, 0.12, "stripped_birch_wood");
            m.rod(side * 0.8, 0.3, 1, side * 0.9, 0.25, 2.2, 0.36, fur).rod(side * 0.9, 0.25, 2.2, side * 0.4, 0.2, 1.7, 0.28, "dark_oak_wood").rod(side * 1, 0.35, -1.4, side * 1.2, 0.25, 0.1, 0.44, fur);
        }
        for (int j = 0; j < 6; j++) m.box((j % 2 * 2 - 1) * 0.45, 1.81, -1.5 + j * 0.42, 0.2, 0.04, 0.2, 30, 0, 0, pale);
        k.set(2, 1, -2, "blue_orchid").set(-2, 1, 2, "white_tulip").set(0, 4, 3, GLOW);
    }

    /** It was a swan. It has been let go. */
    static void brokenTopiary(Kit k) {
        k.disc(0, 0, 4.6, 0, MARBLE).disc(0, 0, 3.2, 1, "mercystone_bricks").disc(0, 0, 2.2, 1, "moss_block");
        String leaf = "azalea_leaves[persistent=true]";
        // Body, tail, and a neck that goes up, back and over. Its other wing is on the ground.
        k.ball(0, 4, 0, 2.6, 1.9, 4, leaf).ball(0, 5, -4, 1.2, 1.4, 1.6, leaf).ball(2, 5, -1, 1, 1.9, 3, leaf);
        k.bar(0, 5, 3, 0, 8, 4, 0.9, leaf).bar(0, 8, 4, 0, 10, 3, 0.8, leaf).bar(0, 10, 3, 0, 11, 5, 0.8, leaf);
        k.loose(0, 11.4, 6.2, "orange_concrete", 0, 18, 0, 0.7, 0.5, 1.6).loose(0, 12, 5.4, "black_concrete", 0, 0, 0, 1.8, 0.3, 0.3).loose(-0.9, 11.7, 4.9, "black_concrete", 0, 0, 0, 0.24, 0.4, 0.4).loose(0.9, 11.7, 4.9, "black_concrete", 0, 0, 0, 0.24, 0.4, 0.4);
        k.ball(-5, 1, 0, 1, 0.9, 2.6, leaf + "|" + leaf + "|").col(0, 0, 1, 3, LOG).strew(6.5, 0.12, "leaf_litter");
        // Everything that nobody has cut since.
        double[][] shoot = {{-1.6, 5, 1, -4, 8.4, 2}, {-0.8, 5.6, -1, -1.6, 9.4, -2}, {0.6, 5.6, -3, 1.6, 9, -4.6}, {-2, 4.4, -2, -4.6, 6.6, -3.6}, {1.6, 6, 1.4, 3.6, 9, 2.6}, {0.6, 9, 4, 2.6, 10.6, 3.4}, {-0.6, 8, 4, -2.8, 9, 4.4}, {2.4, 5, -2, 5, 7.4, -3}};
        for (double[] v : shoot) {
            for (int j = 0; j < 5; j++) k.loose(v[0] + (v[3] - v[0]) * j / 4, v[1] + (v[4] - v[1]) * j / 4, v[2] + (v[5] - v[2]) * j / 4, leaf, j * 30, j * 20, 15, 1.1 - j * 0.15, 1.1 - j * 0.1, 1.1 - j * 0.15);
        }
        // The wire that the wing came off.
        Model wire = new Model(k, -2.4, 4, 0, 0, 0, 0, 1);
        for (int j = 0; j < 3; j++) wire.line(0.13, 0.13, IRON, 0, 0.4, j * 1.1 - 1.4, -1.1, 0.9, j * 1.3 - 1.6, -2, 0.1, j * 1.5 - 1.8, -2.2, -0.9, j * 1.5 - 1.8);
        Model s = new Model(k, -3.4, 1.1, 4, 60, 84, 0, 1.2);
        for (int side = -1; side <= 1; side += 2) s.rod(side * 0.5, 0, 0, side * -0.4, 2.6, 0, 0.26, IRON).rod(side * 0.4, -0.2, 0, side * 0.8, -1.2, 0, 0.22, "red_concrete").rod(side * 0.8, -1.2, 0, side * 0.3, -1.5, 0, 0.22, "red_concrete");
    }

    /** Somebody has been along the row. */
    static void filledBoots(Kit k) {
        k.box(-5, 0, -1, 5, 0, 3, BRICK).box(-5, 1, -1, 5, 1, -1, "mercywood_slab");
        String[] leather = {"brown_terracotta", RED, "black_wool", BLUE};
        String[] in = {"apple", "cookie", "sweet_berries", "bread"};
        for (int j = 0; j < 4; j++) {
            double size = new double[] {2.5, 2.1, 2.7, 1.6}[j], x = -4 + j * 2.6;
            for (int side = 0; side < 2; side++) Model.boot(new Model(k, x + side * size * 0.45, 1, 0.8, side * 8 - 4, 0, 0, size), leather[j], "stripped_dark_oak_wood", 0.75);
            k.show(x + 0.05, 1 + size * 0.98, 0.8 - size * 0.24, in[j], 20, 0, 0, size * 0.42).loose(x + size * 0.45, 1 + size * 0.9, 0.8 - size * 0.24, j % 2 == 0 ? GOLD : "green_wool", 30, 0, 20, size * 0.26, size * 0.26, size * 0.26);
        }
        k.set(5, 1, 2, "light_blue_candle[candles=3,lit=true]").set(0, 3, 3, GLOW);
    }

    /** It isn't theirs any more. It's for whoever is coldest. */
    static void coatCairn(Kit k) {
        k.patch(0, 0, 5.4, 0, SNOW).ball(0, 0, 0, 3.4, 8, 3, "cobblestone|mercystone|stone").ball(0, 0, 0, 4, 2.4, 3.6, "cobblestone|stone|andesite");
        Model c = new Model(k, 0, 7.4, 1.9, 0, -14, 0, 1.2);
        Model.coat(c, BLUE, WHITE, GOLD);
        k.loose(0.1, 8.4, 0.1, "stone", 20, 0, 4, 2.3, 0.9, 1.9).loose(-0.1, 9.1, 0, "cobblestone", 50, 0, -6, 1.5, 0.7, 1.3).loose(0.1, 9.7, 0, "andesite", 10, 0, 5, 0.9, 0.5, 0.8).set(-2, 1, 4, "light_blue_candle[candles=2,lit=true]").set(0, 5, 3, GLOW);
    }
}
