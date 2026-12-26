package darktorch.abyss;

/** The finds that are one great instrument each: Keter's trumpet, and Chokmah's orrery, lens and scales. */
final class Instruments {
    private Instruments() {}

    private static final String BRICK = "sagestone_bricks", POLISHED = "polished_sagestone", CARVED = "chiseled_sagestone", PILLAR = "sagestone_pillar[axis=y]", STAR = "starry_sagestone", STAIR = "sagestone_brick_stairs", BRASS = "heralds_brass", CHASED = "chased_heralds_brass";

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

    // ---- Chokmah's ----

    /** Something round, of one block, made of three boxes. What's in the middle of it is the real thing. */
    private static void globe(Kit k, int x, int y, int z, double wide, String of) {
        k.set(x, y, z, of);
        for (int j = 0; j < 3; j++) k.loose(x, y + 0.5, z, of, 0, 0, 0, wide * (j == 0 ? 1 : 0.74), wide * (j == 1 ? 1 : 0.74), wide * (j == 2 ? 1 : 0.74));
    }

    /** A hoop of any lean, in so many straight pieces. */
    private static void band(Kit k, double x, double y, double z, double r, double tip, int parts, double thick, double tall, String of) {
        for (int j = 0; j < parts; j++) {
            double a = (j + 0.5) * Math.PI * 2 / parts, u = Math.cos(a) * r, v = Math.sin(a) * r, tx = -Math.sin(a), tz = Math.cos(a) * Math.cos(tip), ty = Math.cos(a) * Math.sin(tip);
            k.loose(x + u, y + v * Math.sin(tip), z + v * Math.cos(tip), of, Math.toDegrees(Math.atan2(-tx, tz)), -Math.toDegrees(Math.asin(ty)), 0, thick, tall, 2 * r * Math.tan(Math.PI / parts) + thick * 0.3);
        }
    }

    /** Wound up and never let go: a sun with rays, six planets on arms of their own, and a seventh arm with nothing on it. */
    static void orrery(Kit k) {
        k.disc(0, 0, 9.4, 0, POLISHED).ring(0, 0, 8.5, 9.4, 0, BRICK);
        for (double r : new double[] {3.6, 5.2, 6.8}) k.ring(0, 0, r - 0.45, r + 0.45, 0, STAR);
        // What it all turns on.
        k.disc(0, 0, 2.3, 1, BRICK).box(-1, 2, -1, 1, 2, 1, CARVED).set(0, 3, 0, CHASED).col(0, 0, 4, 9, "armillary_ring[axis=y]").set(0, 10, 0, CHASED);
        k.ball(0, 12, 0, 2.3, 2.3, 2.3, "orange_stained_glass").ball(0, 12, 0, 1.2, 1.2, 1.2, "shroomlight");
        for (int j = 0; j < 16; j++) {
            double a = j % 8 * Math.PI / 4 + (j < 8 ? 0 : Math.PI / 8), in = 2.1, out = j % 2 == 0 ? 4.4 : 3.5, c = Math.cos(a), s = Math.sin(a);
            if (j < 8) rod(k, c * in, 12.5, s * in, c * out, 12.5, s * out, 0.36, BRASS);
            else rod(k, c * in * 0.7, 12.5 + Math.abs(s) * in * (s < 0 ? -1 : 1), c * in * 0.7, c * out * 0.7, 12.5 + s * out, c * out * 0.7, 0.3, BRASS);
        }
        // Each planet: which way, how far out, how high, how big, and what of.
        double[][] at = {{0, 3.6, 7, 1.2}, {42, 5.6, 9, 1.6}, {98, 6.2, 8, 2.3}, {155, 4.6, 7, 1.8}, {204, 6.4, 8, 0}, {252, 5.4, 9, 1.9}, {308, 6.4, 7, 3}};
        String[] of = {"calcite", "redstone_block", "smooth_sandstone", "waxed_copper_block", "", "lapis_block", "white_terracotta"};
        for (int j = 0; j < 7; j++) {
            double a = Math.toRadians(at[j][0]), low = 4.6 + j * 0.55, big = at[j][3];
            int x = (int) Math.round(Math.cos(a) * at[j][1]), z = (int) Math.round(Math.sin(a) * at[j][1]), y = (int) at[j][2];
            // Its arm, with a weight on the far side that keeps it level, and its stalk.
            double back = 1.7 / AbyssMap.hypot(x, z);
            rod(k, -x * back, low, -z * back, x, low, z, 0.24, BRASS);
            k.loose(-x * back, low, -z * back, CHASED, at[j][0], 0, 0, 0.55, 0.55, 0.55);
            double foot = y + 0.5 - big / 2;
            if (Math.abs(foot - low) > 0.1) rod(k, x, low, z, x, foot, z, 0.2, BRASS);
            if (big == 0) {
                // The claw is open.
                for (int f = 0; f < 3; f++) rod(k, x, y + 0.5, z, x + Math.cos(f * 2.1) * 0.7, y + 1.4, z + Math.sin(f * 2.1) * 0.7, 0.14, BRASS);
            } else if (j == 6) {
                // Banded, and with a storm on it.
                k.set(x, y, z, "white_terracotta");
                for (int b = -3; b <= 3; b++) {
                    double wide = Math.sqrt(1 - b * b / 14.0) * big * 0.8;
                    for (int t = 0; t < 2; t++) k.loose(x, y + 0.5 + b * big / 7, z, Math.abs(b) == 1 || Math.abs(b) == 3 ? "orange_terracotta" : "white_terracotta", t * 45 + 20, 0, 0, wide + t * 0.01, big / 7 + t * 0.004, wide + t * 0.01);
                }
                k.loose(x, y + 0.5 - big / 7, z, "red_terracotta", 40, 0, 0, 0.8, 0.3, big * 0.97);
            } else globe(k, x, y, z, big, of[j]);
            if (j == 2) band(k, x, y + 0.5, z, 1.95, 0.35, 12, 0.75, 0.07, "sandstone");
            if (j == 5) k.loose(x + 1.4, y + 1.4, z + 0.8, "calcite", 20, 10, 0, 0.45, 0.45, 0.45);
        }
        // The hoop of the sky, tipped as the sky is, on four posts.
        double tip = Math.toRadians(23);
        band(k, 0, 9.5, 0, 9.1, tip, 28, 0.35, 0.95, "armillary_ring[axis=z]");
        for (int j = 0; j < 4; j++) {
            double a = Math.PI / 4 + j * Math.PI / 2;
            int x = (int) Math.round(Math.cos(a) * 9.1), z = (int) Math.round(Math.sin(a) * 9.1 * Math.cos(tip));
            double top = 9.5 + Math.sin(a) * 9.1 * Math.sin(tip) - 0.45;
            k.set(x, 0, z, BRICK).set(x, 1, z, CARVED).col(x, z, 2, (int) top - 1, PILLAR);
            rod(k, x, (int) top, z, Math.cos(a) * 9.1, top, Math.sin(a) * 9.1 * Math.cos(tip), 0.4, CHASED);
        }
    }

    /** It takes what light there is and puts it all in one place, where somebody's chair used to be. */
    static void lens(Kit k) {
        k.disc(0, 0, 6.4, 0, POLISHED).ring(0, 0, 5.5, 6.4, 0, BRICK);
        double half = Math.sqrt(0.5);
        for (int x = -6; x <= 6; x++) for (int y = 1; y <= 13; y++) for (int z = -7; z <= 5; z++) {
            double dy = y - 8, dz = z + 2, through = (dz - dy) * half, r = AbyssMap.hypot(x, (dy + dz) * half);
            if (r > 3.9 && r <= 5.1 && Math.abs(through) < 0.75) k.set(x, y, z, r > 4.4 && Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2((dy + dz) * half, x))), 45) < 9 ? CHASED : BRASS);
            else if (r <= 3.9 && Math.abs(through) < 0.4 + 1.1 * (1 - r * r / 15.2)) k.set(x, y, z, r > 1.9 ? "light_blue_stained_glass" : STAR_GLASS);
        }
        // It hangs in a fork by two pins.
        for (int side = -1; side <= 1; side += 2) {
            k.box(side * 6, 0, -3, side * 6, 1, -1, BRICK).set(side * 6, 2, -2, CARVED).col(side * 6, -2, 3, 7, PILLAR).set(side * 6, 8, -2, CHASED).set(side * 6, 9, -2, "sagestone_brick_slab");
            k.set(side * 6, 2, -3, STAIR + "[facing=south]").set(side * 6, 2, -1, STAIR + "[facing=north]");
            rod(k, side * 5, 8.5, -2, side * 6, 8.5, -2, 0.5, BRASS);
        }
        // The wheel it's turned by.
        for (int j = 0; j < 8; j++) {
            double a = j * Math.PI / 4, b = a + Math.PI / 4;
            rod(k, 6.75, 4.5 + Math.sin(a), -2 + Math.cos(a), 6.75, 4.5 + Math.sin(b), -2 + Math.cos(b), 0.16, BRASS);
            if (j < 4) rod(k, 6.75, 4.5 - Math.sin(a), -2 - Math.cos(a), 6.75, 4.5 + Math.sin(a), -2 + Math.cos(a), 0.1, BRASS);
        }
        // Where the light comes down.
        k.disc(0, 5, 2.3, 0, "scorched_sagestone").disc(0, 5, 1.1, 0, "magma_block").set(0, 0, 5, "shroomlight").loose(0.5, 1.2, 4.9, "charred_hallwood", 30, 0, 74, 0.14, 1.1, 0.14).loose(-0.7, 1.08, 5.4, "charred_hallwood", 70, 90, 0, 0.14, 0.9, 0.14).loose(-0.3, 1.1, 4.3, "charred_hallwood", 15, 0, 6, 0.8, 0.1, 0.8);
        rod(k, 0, 7.2, -0.7, 0, 1, 5, 0.22, "yellow_stained_glass");
    }

    private static final String STAR_GLASS = "star_glass";

    /** One feather against everything they could find to put on the other side. It hasn't moved. */
    static void scale(Kit k) {
        k.disc(0, 0, 5.4, 0, POLISHED).ring(0, 0, 4.5, 5.4, 0, BRICK).disc(-4, 0, 1.9, 0, "sagestone|cracked_deepslate_tiles|sagestone").disc(0, 0, 1.5, 1, BRICK);
        k.set(0, 2, 0, CARVED).col(0, 0, 3, 8, PILLAR).set(0, 9, 0, CHASED).loose(0, 10.6, 0, BRASS, 45, 0, 0, 0.5, 1.2, 0.5).loose(0, 11.35, 0, CHASED, 45, 45, 0, 0.6, 0.6, 0.6);
        for (int[] c : new int[][] {{0, -1}, {1, 0}, {0, 1}, {-1, 0}}) k.set(c[0], 2, c[1], STAIR + "[facing=" + (c[0] > 0 ? "west" : c[0] < 0 ? "east" : c[1] > 0 ? "north" : "south") + "]");
        double tip = Math.toRadians(15), reach = 4.3, ex = Math.cos(tip) * reach, ey = Math.sin(tip) * reach;
        rod(k, -ex, 9.5 - ey, 0.62, ex, 9.5 + ey, 0.62, 0.36, BRASS);
        rod(k, 0, 9.5, -0.2, 0, 9.5, 0.95, 0.5, CHASED);
        for (int side = -1; side <= 1; side += 2) {
            double x = side * ex, top = 9.5 + side * ey, pan = side < 0 ? 1.35 : 4.6, z = 0.62;
            k.loose(x, top, z, CHASED, 0, 0, 45, 0.55, 0.55, 0.55);
            for (int c = 0; c < 3; c++) {
                double a = c * Math.PI * 2 / 3 + Math.PI / 2;
                rod(k, x + Math.cos(a) * 1.5, pan, z - Math.sin(a) * 1.5, x, top - 0.2, z, 0.8, "iron_chain[axis=y]");
            }
            for (int c = 0; c < 3; c++) k.loose(x, pan - 0.08 + c * 0.01, z, BRASS, c * 30, 0, 0, 2.7, 0.14, 2.7);
            for (int c = 0; c < 12; c++) k.loose(x + Math.cos(c * Math.PI / 6) * 1.72, pan + 0.12, z + Math.sin(c * Math.PI / 6) * 1.72, CHASED, 90 + c * 30, 0, 0, 0.94, 0.34, 0.14);
        }
        // The feather.
        double fx = -ex, fz = 0.62;
        for (int j = 0; j < 9; j++) {
            double t = j / 8.0, bend = Math.toRadians(8 + 26 * t), px = fx - 0.5 - Math.sin(bend) * j * 0.36, py = 1.6 + j * 0.58, wide = j == 0 ? 0 : 1.5 * Math.sin(Math.min(1, 0.35 + t) * Math.PI * 0.5) * Math.sqrt(1 - Math.pow(t, 6) * 0.92);
            double roll = Math.toDegrees(bend);
            k.loose(px, py, fz, "bone_block[axis=y]", 0, 0, roll, 0.13, 0.68, 0.13);
            if (wide > 0) k.loose(px, py, fz, j % 3 == 2 ? "calcite" : "white_wool", 0, 0, roll, wide, 0.62, 0.06);
        }
        // And what's against it: on the pan, and all round under it.
        k.loose(ex - 0.5, 5.05, 0.3, "iron_block", 20, 0, 0, 0.9, 0.9, 0.9).loose(ex + 0.6, 4.95, 0.9, BRASS, 50, 0, 0, 0.7, 0.7, 0.7).loose(ex, 4.9, 1.4, "chiseled_sagestone", 10, 0, 0, 0.6, 0.6, 0.6).loose(ex - 0.2, 5.75, 0.6, CHASED, 35, 0, 0, 0.6, 0.55, 0.6).loose(ex + 0.4, 4.85, -0.3, "gold_block", 5, 0, 0, 0.45, 0.45, 0.45);
        k.set(3, 1, 3, CARVED).set(4, 1, 2, BRASS).set(2, 1, -3, BRICK).loose(5, 1.3, -1, CHASED, 25, 0, 0, 0.6, 0.6, 0.6).loose(4.2, 1.25, -1.6, "iron_block", 60, 0, 0, 0.5, 0.5, 0.5).loose(3, 2.3, 3, BRASS, 15, 0, 0, 0.55, 0.6, 0.55);
    }
}
