package darktorch.abyss;

import net.minecraft.core.Direction;

/** The places in Keter where something was once done with ceremony: the throne, the long table and the colonnade, and the columns that go with them. */
final class KeterRemnants {
    private KeterRemnants() {}

    private static final String BRICK = "crownstone_bricks", POLISHED = "polished_crownstone", CARVED = "chiseled_crownstone", PILLAR = "crownstone_pillar[axis=y]", STAIR = "crownstone_brick_stairs", SLAB = "crownstone_brick_slab", HALO = "halo_stone",
            SCRIPT = "inscribed_halo_stone";
    /** Paving that has been there for a very long time. The empty ones are ash. */
    private static final String PAVED = "polished_crownstone|polished_crownstone|crownstone_bricks|crownstone_bricks|polished_crownstone|";

    /** A square of steps, or of steps upside down, one block round a middle, all rising toward it. */
    private static void collar(Kit k, int x, int y, int z, String half) {
        String[] side = {"north", "east", "south", "west"};
        int[][] at = {{0, 1}, {-1, 0}, {0, -1}, {1, 0}}, corner = {{1, 1}, {-1, 1}, {-1, -1}, {1, -1}};
        for (int j = 0; j < 4; j++) {
            k.set(x + at[j][0], y, z + at[j][1], STAIR + "[half=" + half + ",facing=" + side[j] + "]");
            k.set(x + corner[j][0], y, z + corner[j][1], STAIR + "[half=" + half + ",facing=" + side[j] + ",shape=outer_left]");
        }
    }

    /** A column with a foot and a spreading head, or as much of one as is left. {@code high} is how far up its head is, and below that it is broken off at {@code top}. */
    static void column(Kit k, int x, int z, int high, int top) {
        k.box(x - 1, 0, z - 1, x + 1, 0, z + 1, POLISHED).set(x, 1, z, HALO);
        collar(k, x, 1, z, "bottom");
        k.col(x, z, 2, Math.min(top, high - 1), PILLAR);
        if (top < high) {
            // A drum that came off it.
            int way = k.s.roll(x, z, 411) < 0.5 ? -1 : 1;
            k.set(x, top + 1, z, SLAB).set(x + 2 * way, 1, z + 1, "crownstone_pillar[axis=x]").set(x + 3 * way, 1, z + 1, "crownstone_pillar[axis=x]|" + SLAB);
            return;
        }
        k.set(x, high - 1, z, CARVED).set(x, high, z, POLISHED);
        collar(k, x, high, z, "top");
    }

    /** One seat, for something far bigger than you. The steps up to it are worn hollow by knees, and nobody has ever sat in it. */
    static void throne(Kit k) {
        k.box(-6, 2, -6, 6, 16, 7, "air");
        k.patch(0, 1, 8.5, 0, PAVED);
        for (int j = 0; j < 3; j++) {
            int side = 6 - j, front = 6 - j, y = 1 + j;
            k.box(-side + 1, y, -4, side - 1, y, front - 1, j == 2 ? POLISHED : BRICK).box(-side + 1, y, front, side - 1, y, front, STAIR + "[facing=north]");
            k.box(-side, y, -4, -side, y, front - 1, STAIR + "[facing=east]").box(side, y, -4, side, y, front - 1, STAIR + "[facing=west]");
            k.set(-side, y, front, STAIR + "[facing=east,shape=outer_left]").set(side, y, front, STAIR + "[facing=north,shape=outer_left]");
            k.set(-1, y, front, "crownstone_slab").set(1, y, front, "crownstone_slab");
        }
        k.box(-3, 3, 1, 3, 3, 3, SCRIPT + "|" + POLISHED + "|" + POLISHED);
        // The seat, its arms, and a back that is thick enough to stand by itself.
        k.box(-1, 4, -1, 1, 4, 0, POLISHED).box(-1, 4, 1, 1, 4, 1, STAIR + "[half=top,facing=north]").box(-1, 5, -1, 1, 5, 1, "pale_ash[layers=3]");
        for (int side = -1; side <= 1; side += 2) {
            k.box(side * 2, 4, -1, side * 2, 5, 1, BRICK).set(side * 2, 4, 2, PILLAR).set(side * 2, 5, 2, PILLAR).set(side * 2, 6, 2, HALO).box(side * 2, 6, -1, side * 2, 6, 1, "halo_stone_slab");
            k.col(side * 3, -2, 4, 8, PILLAR).set(side * 3, 9, -2, CARVED).set(side * 3, 10, -2, "halo_stone_stairs[facing=" + (side < 0 ? "east" : "west") + "]");
        }
        k.box(-2, 4, -3, 2, 10, -2, BRICK).box(-1, 6, -2, 1, 9, -2, SCRIPT).box(-2, 4, -4, 2, 7, -4, BRICK).box(-2, 8, -4, 2, 8, -4, STAIR + "[facing=south]");
        k.box(-2, 11, -3, 2, 11, -2, HALO);
        // It ends in a crown, and the middle point has come down.
        for (int side = -1; side <= 1; side += 2) k.col(side * 2, -2, 12, 13, HALO).set(side * 2, 14, -2, "halo_stone_slab").set(side, 12, -2, "halo_stone_slab");
        k.set(0, 12, -2, HALO).loose(4.2, 4.1, 2.4, HALO, 34, 0, 82, 0.9, 2.2, 0.9).loose(3.1, 3.75, 3.6, HALO, 12, 30, 20, 0.5, 0.5, 0.5);
        // The ash has come up against one side of it.
        drift(k, -6, -1, 5, 3);
        for (int z = -4; z <= 2; z++) k.set(-4, 4, z, "pale_ash[layers=" + Math.max(1, 6 - Math.abs(z + 2)) + "]").set(-3, 4, z, Math.abs(z + 2) == 0 ? "" : "pale_ash[layers=" + Math.max(1, 3 - Math.abs(z + 2)) + "]");
    }

    /** Ash heaped over the ground, deepest at its middle, wherever there's room for it. */
    private static void drift(Kit k, int cx, int cz, double r, int deep) {
        int out = (int) Math.ceil(r);
        for (int x = cx - out; x <= cx + out; x++) for (int z = cz - out; z <= cz + out; z++) {
            double d = AbyssMap.hypot(x - cx, z - cz) / r + (k.s.roll(x, z, 412) - 0.5) * 0.12;
            int left = (int) Math.round((1 - d) * deep * 8);
            for (int y = 1; left > 0; y++, left -= 8) if (!k.laidAt(x, y, z)) k.set(x, y, z, left >= 8 ? "pale_ash[layers=8]" : "pale_ash[layers=" + left + "]");
        }
    }

    /** It was laid for twelve, in a hall that has gone from round it. Ash has filled every plate but the one at the head. */
    static void table(Kit k) {
        k.box(-5, 2, -9, 5, 6, 9, "air").box(-4, 1, -8, 4, 1, 8, "air");
        k.box(-5, 0, -9, 5, 0, 9, PAVED).box(-2, 0, -7, 2, 0, 7, "crownstone_bricks|crownstone_bricks|polished_crownstone").box(0, 0, -8, 0, 0, 8, HALO + "|" + POLISHED);
        for (int z = -6; z <= 6; z++) for (int x = -1; x <= 1; x++) k.set(x, 1, z, Math.abs(z) == 6 || z == 0 ? BRICK : "crownstone_slab[type=top]");
        // A white cloth down the middle, hanging over at the end.
        for (int z = -6; z <= 6; z++) k.set(0, 2, z, z % 3 == 0 && z != 6 && z != -6 ? "candle[candles=3]|candle[candles=2]" : "white_carpet");
        k.loose(0, 1.55, 6.53, "white_wool", 0, 0, 0, 0.98, 0.95, 0.05).loose(0, 1.7, -6.53, "white_wool", 0, 0, 0, 0.98, 0.65, 0.05);
        for (int j = 0; j < 5; j++) {
            int z = -4 + j * 2;
            for (int side = -1; side <= 1; side += 2) {
                double r = k.s.roll(side, z, 413);
                boolean down = r < 0.2;
                if (!down) k.set(side * 2, 1, z, "crownwood_stairs[facing=" + (side < 0 ? "west" : "east") + "]");
                else k.loose(side * 3.2, 1.3, z + 0.3, "crownwood_stairs[facing=" + (side < 0 ? "west" : "east") + "]", 25 * side, 0, 90 * side, 0.94, 0.94, 0.94);
                if (r > 0.75) k.set(side, 2, z, "pale_ash[layers=1]");
                else k.loose(side, 2.05, z, HALO, 0, 0, 0, 0.56, 0.08, 0.56).loose(side, 2.09, z, "pale_ash[layers=8]", 0, 0, 0, 0.42, 0.05, 0.42);
            }
        }
        // The head of it: a high chair, and a plate somebody has wiped.
        k.set(0, 1, -8, "halo_stone_stairs[facing=north]").box(-1, 1, -9, 1, 2, -9, HALO).set(0, 3, -9, SCRIPT).set(-1, 3, -9, "halo_stone_slab").set(1, 3, -9, "halo_stone_slab").set(0, 2, -6, "air").loose(0, 2.05, -6, HALO, 0, 0, 0, 0.7, 0.08, 0.7);
        // What's left of the hall: a corner of it, and the feet of its columns.
        for (int x = -7; x <= -4; x++) k.col(x, -8, 1, 1 + (int) (3.4 - (x + 7) * 0.9 + k.s.roll(x, 0, 414)), BRICK);
        for (int z = -8; z <= -3; z++) k.col(-7, z, 1, (int) (4.4 - (z + 8) * 0.75 + k.s.roll(0, z, 414)), BRICK);
        column(k, 6, -5, 8, 3);
        column(k, 6, 4, 8, 1);
        column(k, -6, 3, 8, 2);
        drift(k, 1, 10, 4.5, 2);
        // One guest never left.
        if (k.s.roll(7, 7, 3) < 0.6) k.set(-1, 1, 8, "ash_cast[half=lower,facing=north]").set(-1, 2, 8, "ash_cast[half=upper,facing=north]");
    }

    /** Two rows of columns with their beams still on them in places, and a paved way between, up to a statue of which only the feet are left. */
    static void colonnade(Kit k) {
        k.box(-5, 2, -9, 5, 13, 9, "air").box(-2, 1, -8, 2, 1, 9, "air|air|pale_ash[layers=1]");
        k.box(-3, 0, -9, 3, 0, 9, PAVED).box(-1, 0, -5, 1, 0, 9, "crownstone_bricks").box(0, 0, -5, 0, 0, 9, SCRIPT + "|" + HALO + "|" + POLISHED);
        for (int side = -1; side <= 1; side += 2) {
            int[] top = new int[5];
            for (int j = 0; j < 5; j++) {
                int z = -8 + j * 4;
                double r = k.s.roll(side, z, 415);
                top[j] = r < 0.34 ? 1 + (int) (r / 0.34 * 5) : 9;
                // Never fewer than two whole ones to a side.
                if (j < 2) top[j] = 9;
                if (Math.abs(z) > 7 && k.ground(side * 5, z) < -50) continue;
                column(k, side * 4, z, 9, top[j]);
            }
            for (int j = 0; j < 5; j++) {
                if (top[j] < 9) continue;
                int z = -8 + j * 4;
                boolean on = j < 4 && top[j + 1] == 9;
                // The beam, with a stub of it left where the next column has gone.
                k.box(side * 4, 10, z - 1, side * 4, 10, on ? z + 3 : z + 1, BRICK).box(side * 4 - 1, 11, z - 1, side * 4 + 1, 11, on ? z + 3 : z + 1, j % 2 == 0 ? SLAB : SLAB + "|" + SLAB + "|").set(side * 4, 11, z, HALO);
                if (!on && j < 4) k.bar(side * 4, 1, z + 2, side * 4 - side, 1, z + 4, 0, BRICK).set(side * 3, 2, z + 4, SLAB);
            }
        }
        // The plinth, and what stands on it.
        k.box(-2, 1, -9, 2, 1, -6, BRICK).box(-2, 1, -5, 2, 1, -5, STAIR + "[facing=north]").box(-1, 2, -8, 1, 2, -7, HALO).box(-1, 3, -8, 1, 3, -7, "halo_stone_slab");
        for (int side = -1; side <= 1; side += 2) {
            double x = side * 0.62, z = side < 0 ? -7.1 : -7.6;
            k.loose(x, 3.72, z + 0.25, POLISHED, side * 8, 0, 0, 0.62, 0.42, 1.3).loose(x, 4.15, z - 0.1, POLISHED, side * 8, -8, 0, 0.56, 0.6, 0.6).loose(x, 4.62, z - 0.16, "crownstone", side * 20, 14 * side, 9, 0.46, 0.5, 0.46);
            for (int t = 0; t < 4; t++) k.loose(x + (t - 1.5) * 0.16, 3.62, z + 0.98 - Math.abs(t - 1) * 0.05, POLISHED, side * 8, 0, 0, 0.14, 0.2, 0.26);
        }
        // Its hand is on the way, palm up.
        double hx = 1.3, hz = 3.4;
        k.loose(hx, 1.2, hz, POLISHED, 28, 6, 0, 0.95, 0.4, 1.05).loose(hx - 0.32, 1.18, hz - 0.85, "crownstone", 28, 0, 10, 0.6, 0.42, 0.7);
        for (int f = 0; f < 4; f++) {
            double a = Math.toRadians(28), u = (f - 1.5) * 0.25, v = 0.72;
            k.loose(hx + u * Math.cos(a) + v * Math.sin(a), 1.36, hz - u * Math.sin(a) + v * Math.cos(a), POLISHED, 28, -28, 0, 0.2, 0.22, 0.55).loose(hx + u * Math.cos(a) + (v + 0.36) * Math.sin(a), 1.62, hz - u * Math.sin(a) + (v + 0.36) * Math.cos(a), POLISHED, 28, -70, 0, 0.18, 0.2, 0.42);
        }
        k.loose(hx + 0.62, 1.4, hz - 0.1, POLISHED, 75, -30, 0, 0.22, 0.24, 0.6);
        drift(k, -5, 9, 4, 1);
        drift(k, 6, -2, 3, 1);
    }

    static void build(AbyssSites.Site s, int which) {
        Kit k = new Kit(s);
        switch (which) {
            case 0 -> throne(k);
            case 3 -> table(k);
            default -> colonnade(k);
        }
        k.placed();
        if (which == 3) s.table(1, 2, 5, Tables.RARE_TABLE);
    }
}
