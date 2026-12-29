package darktorch.abyss;

import net.minecraft.core.Direction;

/**
 * Binah's two kinds of drowned columns. On the shore they are a sunken court: steps go down into black water, columns stand in it with their beams still on
 * them in places, and at the far end somebody weeps in an arch. Out at sea they are what's left of halls whose floor is on the bottom.
 */
final class DrownedColonnade {
    private DrownedColonnade() {}

    private static final String BRICK = "nightstone_bricks", WORN = "nightstone_bricks|nightstone_bricks|cracked_nightstone_bricks", POLISHED = "polished_nightstone", CARVED = "chiseled_nightstone", STAIR = "nightstone_brick_stairs", SLAB = "nightstone_brick_slab",
            SHAFT = "nightstone_pillar[axis=y]", WATER = "heavy_water";
    private static final String[] SIDE = {"north", "east", "south", "west"};
    /** The columns: how far to each side, how far apart, and how high the whole ones' heads are. */
    private static final int ACROSS = 7, APART = 7, HEAD = 10;

    static void court(Kit k) {
        k.box(-11, 1, -18, 11, 15, 19, "air");
        // The basin and its kerb. What was the floor is two down, and the way between the columns a step above it.
        k.box(-11, -3, -18, 11, -3, 17, BRICK).box(-11, -2, -18, 11, 0, 17, BRICK).box(-10, -2, -17, 10, -1, 16, WATER).box(-10, 0, -17, 10, 0, 16, WATER);
        k.box(-10, -2, -17, 10, -2, 16, "polished_nightstone|nightstone_bricks|polished_nightstone|black_sand");
        k.box(-2, -1, -13, 2, -1, 13, "polished_nightstone|nightstone_bricks|polished_nightstone|polished_nightstone|");
        for (int z = -17; z <= 17; z++) for (int side = -1; side <= 1; side += 2) k.set(side * 11, 0, z, POLISHED + "|" + POLISHED + "|" + BRICK);
        for (int z = -12; z <= 12; z += 6) k.box(-10, 0, z, -10, 0, z, WATER);
        // Down into it, the whole width of the way.
        for (int s = 0; s < 3; s++) k.box(-4, -s, 17 - s, 4, -s, 17 - s, STAIR + "[facing=south]").box(-4, -3, 17 - s, 4, -s - 1, 17 - s, BRICK);
        k.box(-5, 0, 14, -5, 1, 17, BRICK).box(5, 0, 14, 5, 1, 17, BRICK).box(-5, 2, 14, -5, 2, 17, SLAB).box(5, 2, 14, 5, 2, 17, SLAB).set(-5, 2, 17, "black_candle[candles=3]").set(5, 2, 17, "black_candle[candles=1]");
        k.box(-4, 0, 18, 4, 0, 19, POLISHED + "|" + BRICK);
        for (int side = -1; side <= 1; side += 2) {
            int[] top = new int[4];
            for (int j = 0; j < 4; j++) {
                double r = k.s.roll(side, j, 620);
                // The first two of each side still hold up what they held, and never all the rest.
                top[j] = j < 2 || r > 0.62 ? HEAD : 1 + (int) (r / 0.62 * 7);
            }
            if (top[2] == HEAD && top[3] == HEAD) top[2 + (int) (k.s.roll(side, 9, 620) * 2)] = 3;
            for (int j = 0; j < 4; j++) column(k, side * ACROSS, -11 + j * APART, top[j]);
            for (int j = 0; j < 4; j++) {
                if (top[j] < HEAD) continue;
                int z = -11 + j * APART, x = side * ACROSS;
                boolean on = j < 3 && top[j + 1] == HEAD;
                int end = on ? z + APART - 2 : z + 2 + (int) (k.s.roll(side, j, 621) * 3), from = z - (j == 0 ? 2 : 1);
                k.box(x - 1, HEAD + 1, from, x + 1, HEAD + 1, end, WORN).box(x - 1, HEAD + 2, from, x + 1, HEAD + 2, on ? end : end - 1, WORN).box(x - 2, HEAD + 3, from, x + 2, HEAD + 3, on ? end : end - 2, SLAB + "|" + SLAB + "|" + SLAB + "|");
                for (int f = from; f <= (on ? end : end - 2); f += 2) k.set(x - side, HEAD + 2, f, CARVED);
            }
        }
        // The end of it: an arch as high as the columns, joined to them, with steps out of the water and the one who weeps.
        k.box(-8, 1, -18, 8, HEAD + 2, -17, WORN).box(-9, HEAD + 3, -18, 9, HEAD + 3, -16, SLAB).box(-8, 0, -18, 8, 0, -17, BRICK);
        for (int s = 0; s < 3; s++) k.box(-5 + s * 2, HEAD + 3 + s, -18, 5 - s * 2, HEAD + 3 + s, -17, BRICK).set(-6 + s * 2, HEAD + 3 + s, -17, STAIR + "[facing=east]").set(6 - s * 2, HEAD + 3 + s, -17, STAIR + "[facing=west]")
                .set(-6 + s * 2, HEAD + 3 + s, -18, STAIR + "[facing=east]").set(6 - s * 2, HEAD + 3 + s, -18, STAIR + "[facing=west]");
        for (int x = -3; x <= 3; x++) for (int y = 1; y <= 8; y++) if (y < 6 || Math.abs(x) + (y - 5) * 1.2 < 4) k.set(x, y, -17, "air").set(x, y, -18, y % 4 == 0 ? CARVED : POLISHED);
        for (int side = -1; side <= 1; side += 2) {
            k.col(side * 4, -16, 1, 6, SHAFT).set(side * 4, 0, -16, POLISHED).set(side * 4, 7, -16, CARVED).set(side * 4, 8, -16, STAIR + "[half=top,facing=north]");
            k.col(side * 6, -17, 2, 7, "cracked_nightstone_bricks|" + BRICK).set(side * 6, 4, -16, "nightstone_brick_stairs[half=top,facing=north]").set(side * 6, 5, -16, "black_candle[candles=" + (side < 0 ? 4 : 2) + (side < 0 ? ",lit=true]" : "]"));
        }
        k.box(-3, 0, -17, 3, 0, -15, POLISHED).box(-3, -2, -16, 3, -1, -15, BRICK).box(-3, 0, -14, 3, 0, -14, STAIR + "[facing=north]").box(-3, -1, -14, 3, -1, -14, BRICK).box(-3, -1, -13, 3, -1, -13, STAIR + "[facing=north]");
        k.box(-1, 1, -17, 1, 1, -17, BRICK).box(-1, 1, -16, 1, 1, -16, STAIR + "[facing=north]").set(0, 2, -17, "mourner").set(-2, 1, -16, "black_candle[candles=3,lit=true]").set(2, 1, -15, "asphodel");
        k.chest(3, 1, -16, Direction.SOUTH, "binah_find");
    }

    /** One of the great ones, five across at its foot, standing in the basin. Broken off at {@code top}, what came off it lies by it in the water. */
    private static void column(Kit k, int x, int z, int top) {
        k.box(x - 2, -2, z - 2, x + 2, 0, z + 2, BRICK);
        for (int d = -2; d <= 2; d += 4) for (int e = -2; e <= 2; e += 4) k.set(x + d, 0, z + e, POLISHED);
        collar(k, x, 1, z, 2, "bottom").box(x - 1, 1, z - 1, x + 1, 1, z + 1, POLISHED);
        boolean whole = top >= HEAD;
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            boolean corner = dx != 0 && dz != 0;
            int up = whole ? HEAD - 1 : Math.max(1, top + (int) (k.s.roll(x + dx, z + dz, 622) * 4) - 2);
            // The corners are cut back, so it reads as round.
            if (corner) k.col(x + dx, z + dz, 2, Math.min(up, HEAD - 2), "nightstone_brick_wall");
            else k.col(x + dx, z + dz, 2, up, SHAFT);
        }
        if (whole) {
            k.box(x - 1, HEAD - 1, z - 1, x + 1, HEAD - 1, z + 1, CARVED).box(x - 1, HEAD, z - 1, x + 1, HEAD, z + 1, POLISHED);
            collar(k, x, HEAD, z, 2, "top");
            return;
        }
        // Its drums, in toward the middle.
        int way = x < 0 ? 1 : -1;
        for (int d = 0; d < 2; d++) {
            int dx = x + way * (4 + d * 3), dz = z + (k.s.roll(x, z + d, 623) < 0.5 ? 2 : 3);
            if (Math.abs(dx) < 1) continue;
            for (int l = 0; l < 2; l++) for (int a = -1; a <= 1; a++) for (int y = -1; y <= 1; y++) if (a == 0 || y == 0) k.set(dx + l * way, y, dz + a, "nightstone_pillar[axis=x]");
        }
    }

    /** A square of steps {@code out} from a middle, or of steps upside down, all rising toward it. */
    private static Kit collar(Kit k, int x, int y, int z, int out, String half) {
        int[][] at = {{0, 1}, {-1, 0}, {0, -1}, {1, 0}}, corner = {{1, 1}, {-1, 1}, {-1, -1}, {1, -1}};
        for (int j = 0; j < 4; j++) {
            for (int a = 1 - out; a < out; a++) k.set(x + at[j][0] * out + at[j][1] * a, y, z + at[j][1] * out + at[j][0] * a, STAIR + "[half=" + half + ",facing=" + SIDE[j] + "]");
            k.set(x + corner[j][0] * out, y, z + corner[j][1] * out, STAIR + "[half=" + half + ",facing=" + SIDE[j] + ",shape=outer_left]");
        }
        return k;
    }
}
