package darktorch.abyss;

/** Those of Da'at's finds that couldn't be told at a glance. There's no colour on this floor, so they go by their outline. First drafts by Opus: they need Astra's review. */
final class DaatSights {
    private DaatSights() {}

    private static final String WOOD = "oak_planks", DARK = "dark_oak_planks", WHITE = "white_wool", IRON = "iron_block", BLACK = "black_concrete";

    /** For two. It's still hot. */
    static void laidTable(Kit k) {
        k.box(-1, 1, 0, 1, 1, 0, WOOD);
        Model m = new Model(k, 0, 1, 0.5, 0, 0, 0, 1);
        m.box(0, 1.6, 0, 4.4, 0.2, 2.4, WOOD).box(0, 1.73, 0, 4.5, 0.08, 2.5, WHITE);
        for (int s = -1; s <= 1; s += 2) {
            m.box(0, 1.25, s * 1.26, 4.5, 1, 0.08, WHITE).box(s * 2.26, 1.25, 0, 0.08, 1, 2.5, WHITE);
            for (int q = 0; q < 2; q++) m.box(s * 1.45, 1.84, 0, 0.9, 0.14, 0.9, q * 45, 0, 0, "light_gray_concrete").box(s * 1.45, 1.96, 0, 0.6, 0.14, 0.6, q * 45, 0, 0, "brown_terracotta");
            m.rod(s * 1.45, 1.8, s * 0.8, s * 1.45, 2.3, s * 0.8, 0.12, IRON).box(s * 1.45, 2.5, s * 0.8, 0.4, 0.5, 0.4, IRON);
            Model c = m.part(s * 3.2, 0, 0, s * -90, 0, 0, 1);
            c.box(0, 1.1, 0, 1.4, 0.2, 1.4, DARK).box(0, 2.6, -0.6, 1.4, 0.7, 0.2, DARK).box(0, 1.8, -0.6, 1.4, 0.3, 0.2, DARK);
            for (int j = 0; j < 4; j++) c.rod(j % 2 * 1.2 - 0.6, 0, j / 2 * 1.2 - 0.6, j % 2 * 1.2 - 0.6, j / 2 == 0 ? 3 : 1.1, j / 2 * 1.2 - 0.6, 0.2, DARK);
        }
        for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 2; j++) m.line(0.09, 0.05, WHITE, s * 1.45 + j * 0.3 - 0.15, 2.15, 0, s * 1.45 + j * 0.3 - 0.3, 2.5, 0.05, s * 1.45 + j * 0.3, 2.8, 0, s * 1.45 + j * 0.3 - 0.2, 3.1 - j * 0.2, -0.05);
        m.box(0, 1.84, 0, 0.6, 0.14, 0.6, IRON).rod(0, 1.8, 0, 0, 2.6, 0, 0.16, IRON).rod(-0.5, 2.6, 0, 0.5, 2.6, 0, 0.14, IRON);
        for (int j = -1; j <= 1; j++) m.rod(j * 0.5, 2.6, 0, j * 0.5, 3.3, 0, 0.2, WHITE).box(j * 0.5, 3.42, 0, 0.12, 0.24, 0.12, "shroomlight");
        k.set(0, 4, 0, "minecraft:light[level=10]");
    }

    static void coat(Kit k) {
        k.col(0, 0, 1, 5, "stripped_dark_oak_log[axis=y]").box(-1, 6, 0, 1, 6, 0, "stripped_dark_oak_log[axis=x]");
        Model.coat(new Model(k, 0, 5.8, 0.9, 0, 0, 0, 1), "gray_wool", BLACK, IRON);
        // The hat over it, and the boots under.
        Model m = new Model(k, 0, 7, 0.1, 0, 0, 0, 1);
        for (int q = 0; q < 2; q++) m.box(0, 0.1, 0, 2.2, 0.16, 2.2, q * 45, 0, 0, BLACK).box(0, 0.6, 0, 1.3, 1, 1.3, q * 45, 0, 0, BLACK).box(0, 0.3, 0, 1.36, 0.24, 1.36, q * 45, 0, 0, "light_gray_wool");
        for (int s = 0; s < 2; s++) Model.boot(new Model(k, 2 + s * 0.8, 1, 1.4 - s * 0.3, 10 + s * 12, 0, 0, 1.6), "gray_wool", BLACK, 0.9);
    }

    static void cradle(Kit k) {
        Model.cradle(new Model(k, 0, 1, 0, 32, 0, 5, 1), WOOD, "stripped_dark_oak_log[axis=y]", "light_gray_wool");
        // Somebody was sitting by it.
        k.set(-3, 1, 1, "oak_stairs[facing=west]").set(0, 1, 0, WOOD);
    }

    /** The name's yours. */
    static void ownGrave(Kit k) {
        k.box(-1, 0, 0, 0, 0, 3, "air").box(-1, -1, 0, 0, -1, 3, "air").box(-1, -2, 0, 0, -2, 3, "coarse_dirt").box(-1, 1, -2, 0, 3, -2, "polished_andesite");
        Model m = new Model(k, 0, 1, -1.5, 0, 0, 0, 1);
        for (int j = 0; j < 5; j++) m.box(Math.cos(j * 0.628 + 0.31) * 0.5, 3 + Math.sin(j * 0.628 + 0.31) * 0.5, 0, 1, 1, 0.98, 0, 0, 90 - Math.toDegrees(j * 0.628 + 0.31), "polished_andesite");
        m.box(0, 2.9, 0.52, 0.2, 1, 0.08, BLACK).box(0, 3.1, 0.52, 0.7, 0.2, 0.08, BLACK).box(0, 1.9, 0.52, 1.3, 0.16, 0.08, BLACK).box(0, 1.5, 0.52, 1, 0.14, 0.08, BLACK).box(0, 1.1, 0.52, 1.2, 0.14, 0.08, BLACK);
        k.ball(3, 0, 1, 1.7, 2.4, 2.6, "coarse_dirt");
        // The spade's still standing in it.
        Model s = new Model(k, 3, 2.8, 1, 60, 0, 12, 1);
        s.box(0, 0.3, 0, 0.9, 1.2, 0.14, IRON).rod(0, 0.8, 0, 0, 3.4, 0, 0.2, WOOD).rod(-0.4, 3.4, 0, 0.4, 3.4, 0, 0.2, WOOD);
        k.set(-3, 1, -2, "candle[candles=2]");
    }

    static void boat(Kit k) {
        Model.boat(new Model(k, 0, 1.1, 0, -38, 0, 12, 7.5), WOOD, DARK, true);
        k.col(-4, -2, 1, 2, "stripped_dark_oak_log[axis=y]");
        Model m = new Model(k, 0, 1, 0, 0, 0, 0, 1);
        m.line(0.14, 0.14, WHITE, -3.4, 1.6, -1.4, -3.1, 0.5, 0, -2.4, 1.2, 1.4, -2.2, 2.4, 1.8);
        for (int s = 0; s < 2; s++) new Model(k, 2.4 + s * 0.9, 1.2, 2.6, 60, 84, 0, 1).rod(0, -2, 0, 0, 1.6, 0, 0.18, WOOD).box(0, 2.1, 0, 0.6, 1.3, 0.12, WOOD);
    }
}
