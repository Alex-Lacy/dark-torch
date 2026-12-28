package darktorch.abyss;

/** Keter's trumpet, which is one great instrument. */
final class Instruments {
    private Instruments() {}

    private static final String BRASS = "heralds_brass", CHASED = "chased_heralds_brass";

    /** A straight rod between any two places, in lengths short enough that nothing on it looks stretched. */
    static void rod(Kit k, double x0, double y0, double z0, double x1, double y1, double z1, double thick, String of) {
        double dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double pitch = Math.toDegrees(Math.acos(dy / len)), yaw = Math.toDegrees(Math.atan2(-dx, dz));
        int n = Math.max(1, (int) Math.round(len / (of.startsWith("iron_chain") ? 1 : 2.2)));
        for (int j = 0; j < n; j++) {
            double t = (j + 0.5) / n;
            k.loose(x0 + dx * t, y0 + dy * t, z0 + dz * t, of, yaw, pitch, 0, thick, len / n, thick);
        }
    }

    // ---- Keter's trumpet ----

    /** How wide the bell's yard is that far along. */
    private static double bell(double x) {
        double t = Math.clamp((x - 6) / 8, 0, 1);
        return 1.2 + 0.9 * t + 4.6 * t * t * t;
    }

    /**
     * It lies as it was put down, up on its edge with its loop in the ash: mouthpiece, loop, three valves and bell, all square to the island so that it
     * is a trumpet from as far off as it can be seen.
     */
    static void trumpet(Kit k) {
        int low = 3, high = 11, mid = 7, half = 4, front = 4, back = -5;
        for (int x = -16; x <= 14; x++) for (int y = 1; y <= 18; y++) for (int z = -7; z <= 7; z++) {
            String of = null;
            // The bell's yard is a little to one side of the one it's blown by, and the loop crosses from one to the other.
            double r = AbyssMap.hypot(y - high, z + 1), wide = bell(x);
            if (x >= back && r <= wide) of = x > 8 && r < wide - (x > 12 ? 1.7 : 1.2) ? x == 9 ? "bellmetal" : "air" : x == 14 || x == 6 ? CHASED : BRASS;
            wide = x == -16 ? 2.3 : x == -15 ? 1.5 : 1.2;
            if (of == null && x <= front && AbyssMap.hypot(y - high, z - 1) <= wide && !(x == -16 && y == high && z == 1)) of = x == -16 || x == -8 ? CHASED : BRASS;
            if (of == null && x >= back && x <= front && AbyssMap.hypot(y - low, z) <= 1.2) of = BRASS;
            if (of == null && (x > front || x < back)) {
                double round = AbyssMap.hypot(x - (x > front ? front : back), y - mid), side = Math.clamp((y - mid) / (double) half, 0, 1) * (x > front ? 1 : -1);
                if (round < half + 2 && AbyssMap.hypot(round - half, z - side) <= 1.25) of = x == 8 || x == -9 ? CHASED : BRASS;
            }
            if (of != null) k.set(x, y, z, of);
        }
        // Its valves, with their caps on.
        for (int x = -4; x <= 2; x += 3) {
            for (int y = low; y <= high + 1; y++) for (int[] c : new int[][] {{0, 0}, {1, 0}, {0, 1}, {1, 1}}) k.set(x + c[0], y, c[1] - 1, y == low + 2 || y == high - 2 ? CHASED : BRASS);
            int up = x == -1 ? 13 : 14;
            for (int[] c : new int[][] {{0, 0}, {1, 0}, {0, 1}, {1, 1}}) k.set(x + c[0], up, c[1] - 1, "halo_stone_slab[type=bottom]");
            for (int y = high + 2; y < up; y++) k.loose(x + 0.5, y + 0.5, -0.5, "halo_stone", 0, 0, 0, 0.7, 1, 0.7);
        }
        // A herald's, so it has a cloth on it, which has torn.
        for (int x = -14; x <= -11; x++) for (int y = high - 2; y >= new int[] {4, 2, 3, 5}[x + 14]; y--) k.set(x, y, 1, y == high - 2 || (x == -13 || x == -12) && (y == 6 || y == 7) ? "yellow_wool" : "white_wool");
        // What holds it up, and the ash that has come over the bottom of it.
        for (int x : new int[] {-4, 3}) k.box(x, 1, -1, x, 1, 1, "crownstone_bricks").set(x, 2, -2, "crownstone_brick_stairs[facing=south]").set(x, 2, 2, "crownstone_brick_stairs[facing=north]").set(x, 1, -2, "crownstone_bricks").set(x, 1, 2, "crownstone_bricks");
        for (int x = -11; x <= 9; x++) for (int z = -5; z <= 5; z++) {
            double d = AbyssMap.hypot((x + 1) / 10.0, (z - 0.6) / 4.6) + (k.s.roll(x, z, 420) - 0.5) * 0.16;
            int left = (int) Math.round((1 - d) * 22);
            for (int y = 1; left > 0; y++, left -= 8) if (!k.laidAt(x, y, z)) k.set(x, y, z, "pale_ash[layers=" + Math.min(8, left) + "]");
        }
    }
}
