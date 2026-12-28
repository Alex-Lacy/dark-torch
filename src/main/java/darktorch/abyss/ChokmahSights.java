package darktorch.abyss;


import net.minecraft.core.Direction;

/**
 * Those of Chokmah's finds that are one large thing by itself on an island. Each has to be known for what it is from the next island over, so
 * each is one shape against the sky, in a colour that the grey ground hasn't got.
 */
final class ChokmahSights {
    private ChokmahSights() {}

    /** A straight rod between any two places, in lengths short enough that nothing on it looks stretched. */
    private static void rod(Kit k, double x0, double y0, double z0, double x1, double y1, double z1, double thick, String of) {
        double dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double pitch = Math.toDegrees(Math.acos(dy / len)), yaw = Math.toDegrees(Math.atan2(-dx, dz));
        int n = Math.max(1, (int) Math.round(len / (of.startsWith("iron_chain") ? 1 : 2.2)));
        for (int j = 0; j < n; j++) {
            double t = (j + 0.5) / n;
            k.loose(x0 + dx * t, y0 + dy * t, z0 + dz * t, of, yaw, pitch, 0, thick, len / n, thick);
        }
    }

    private static final String BRICK = "sagestone_bricks", POLISHED = "polished_sagestone", CARVED = "chiseled_sagestone", SCORCHED = "scorched_sagestone", LOG = "starwood_log[axis=y]",
            BRASS = "heralds_brass", CHASED = "chased_heralds_brass", BLACK = "black_concrete";

    /** A crook as tall as a house, left standing in the first crack that would hold it. */
    static void staff(Kit k) {
        k.strew(7, 0.5, "stargrass").ball(-1.8, 0, 0, 1.9, 2.6, 2.2, SCORCHED + "|sagestone").ball(2, 0, 0.4, 1.7, 1.9, 2, SCORCHED + "|sagestone").box(0, 1, -2, 0, 3, 2, "air");
        Model m = new Model(k, 0.4, 0.4, 0, 0, -4, -13, 1);
        m.line(0.62, 0.5, "starwood_log[axis=y]", 0, 0, 0, 0.12, 3.6, 0, -0.06, 7.4, 0, 0, 11, 0);
        for (int j = 0; j < 7; j++) m.box(0.02, 5.1 + j * 0.34, 0, 0.78, 0.2, 0.78, 0, 0, j % 2 == 0 ? 9 : -9, "black_wool");
        // The hook comes right round, and its end turns out again.
        double x = 0, y = 11;
        for (int j = 1; j <= 12; j++) {
            double a = Math.PI - j * Math.toRadians(23), in = 1.9 - Math.max(0, j - 5) * 0.1, nx = 1.9 + Math.cos(a) * in, ny = 11 + Math.sin(a) * in * 1.2;
            m.rod(x, y, 0, nx, ny, 0, 0.6 - j * 0.018, "starwood_log[axis=y]");
            x = nx;
            y = ny;
        }
        m.rod(x, y, 0, x + 0.1, y - 0.5, 0.5, 0.34, "starwood_log[axis=y]").globe(x + 0.1, y - 0.6, 0.6, 0.5, CHASED);
        k.set(2, 3, 3, "minecraft:light[level=12]");
    }

    /** Whoever sat here meant to come straight back. */
    static void litDesk(Kit k) {
        k.disc(0, 0, 5.3, 0, POLISHED).ring(0, 0, 4.4, 5.3, 0, BRICK).box(-2, 1, 0, 2, 1, 3, "blue_carpet");
        k.box(-3, 1, -3, 3, 5, -3, "sage_shelf").box(-4, 1, -3, -4, 6, -3, LOG).box(4, 1, -3, 4, 6, -3, LOG).box(-3, 6, -3, 3, 6, -3, "starwood_slab[type=bottom]").box(-4, 1, -2, -4, 3, 0, "sage_shelf").box(-4, 4, -2, -4, 4, 0, "starwood_slab[type=bottom]");
        k.box(-2, 1, 0, 2, 1, 0, "air").set(-2, 1, 0, "sage_shelf").set(2, 1, 0, "sage_shelf").box(-2, 2, 0, 2, 2, 0, "starwood_slab[type=bottom]").box(-1, 1, 0, 1, 1, 0, "").set(0, 1, 2, "starwood_stairs[facing=south]");
        // A tall lamp over it.
        k.set(3, 1, 0, CHASED).col(3, 0, 2, 5, "armillary_ring[axis=y]");
        rod(k, 3, 6, 0, 2.4, 7, 0, 0.35, BRASS);
        rod(k, 2.4, 7, 0, 0.9, 7.1, 0, 0.35, BRASS);
        k.loose(0.8, 5.9, 0, "minecraft:lantern[hanging=true]", 0, 0, 0, 2, 2, 2).set(1, 5, 0, "minecraft:light[level=15]");
        // The page, what it was being written with, and what it was being copied from.
        k.loose(0, 2.54, 0.05, "white_wool", 6, 0, 0, 1.3, 0.05, 0.85).loose(-1.5, 2.72, 0, "red_wool", 12, 0, 0, 0.8, 0.4, 0.6).loose(-1.5, 3.05, 0, "white_wool", 12, 0, 0, 0.72, 0.22, 0.55).loose(-1.45, 3.3, 0, "blue_wool", 40, 0, 0, 0.75, 0.25, 0.55).loose(1.4, 2.72, 0.1, BLACK, 0, 0, 0, 0.36, 0.42, 0.36);
        for (int j = 0; j < 5; j++) k.loose(1.4 + j * 0.16, 3.1 + j * 0.42, 0.1, j == 0 ? "bone_block[axis=y]" : "white_wool", 0, 0, -20, j == 0 ? 0.1 : 0.2 + 0.34 * Math.sin(j * 0.75), 0.46, 0.05);
        k.set(-1, 1, 4, "loose_paper").set(2, 1, 3, "loose_paper").set(1, 1, 5, "loose_paper");
    }

    /** They found something, and couldn't look away. */
    static void telescope(Kit k) {
        k.disc(0, 0, 5.4, 0, POLISHED).ring(0, 0, 4.5, 5.4, 0, BRICK).disc(0, -1, 1.9, 1, BRICK).box(-1, 2, -2, 1, 3, 0, CARVED).col(0, -1, 4, 5, "armillary_ring[axis=y]");
        // From the eye to the sky: three tubes, each inside the next.
        double y0 = 3, z0 = 4.4, y1 = 12, z1 = -7;
        double[] at = {0, 0.1, 0.38, 0.7, 1}, thick = {0.6, 1, 1.5, 2.1};
        for (int j = 0; j < 4; j++) {
            double a = at[j], b = at[j + 1];
            rod(k, 0, y0 + (y1 - y0) * a, z0 + (z1 - z0) * a, 0, y0 + (y1 - y0) * b, z0 + (z1 - z0) * b, thick[j], j == 0 ? "polished_blackstone" : j == 2 ? "waxed_cut_copper" : BRASS);
            double e = b - 0.02, f = b + 0.025;
            rod(k, 0, y0 + (y1 - y0) * e, z0 + (z1 - z0) * e, 0, y0 + (y1 - y0) * f, z0 + (z1 - z0) * f, thick[j] + 0.35, CHASED);
        }
        rod(k, 0, y0 + (y1 - y0) * 1.02, z0 + (z1 - z0) * 1.02, 0, y0 + (y1 - y0) * 1.035, z0 + (z1 - z0) * 1.035, 1.9, "light_blue_concrete");
        for (int side = -1; side <= 1; side += 2) rod(k, side * 1, 5.4, -1, side * 1, 8, -1.6, 0.4, BRASS);
        rod(k, -1.3, 7.7, -1.5, 1.3, 7.7, -1.5, 0.5, CHASED);
        k.chest(3, 1, 5, Direction.WEST);
        // Its keeper, on the stool still.
        k.set(0, 1, 6, "starwood_stairs[facing=south]");
        k.show(0, 3.05, 5.25, "minecraft:skeleton_skull", 180, 0, 0, 1.1);
        rod(k, 0, 1.65, 6.1, 0, 2.75, 5.5, 0.16, "bone_block[axis=y]");
        for (int j = 0; j < 3; j++) k.loose(0, 2 + j * 0.24, 5.85 - j * 0.13, "bone_block[axis=y]", 0, 28, 0, 0.62 + j * 0.05, 0.1, 0.36);
        for (int side = -1; side <= 1; side += 2) {
            rod(k, side * 0.36, 2.6, 5.55, side * 0.55, 2.2, 5, 0.12, "bone_block[axis=y]");
            rod(k, side * 0.55, 2.2, 5, side * 0.35, 3, 4.6, 0.11, "bone_block[axis=y]");
            rod(k, side * 0.2, 1.65, 6, side * 0.3, 1.6, 5.2, 0.13, "bone_block[axis=y]");
            rod(k, side * 0.3, 1.6, 5.2, side * 0.3, 1, 5.1, 0.12, "bone_block[axis=y]");
        }
        k.show(1.8, 1.06, 5, "writable_book", 120, 90, 0, 0.9);
    }
}
