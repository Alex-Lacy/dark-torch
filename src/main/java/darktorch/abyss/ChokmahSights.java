package darktorch.abyss;

import static darktorch.abyss.Instruments.band;
import static darktorch.abyss.Instruments.rod;

import net.minecraft.core.Direction;
import org.joml.Quaternionf;

/**
 * Those of Chokmah's finds that are one large thing by itself on an island. Each has to be known for what it is from the next island over, so
 * each is one shape against the sky, in a colour that the grey ground hasn't got.
 */
final class ChokmahSights {
    private ChokmahSights() {}

    private static final String BRICK = "sagestone_bricks", POLISHED = "polished_sagestone", CARVED = "chiseled_sagestone", STAR = "starry_sagestone", SCORCHED = "scorched_sagestone", WHEEL = "wheelwork", LOG = "starwood_log[axis=y]", WOOD = "starwood_planks",
            BRASS = "heralds_brass", CHASED = "chased_heralds_brass", BLACK = "black_concrete";
    private static final double ROUND = Math.PI * 2;

    /** An eyeball: its middle, how big, which way it looks (0 is south) and how far up. */
    private static void eye(Kit k, double cx, double cy, double cz, double r, double yaw, double up, String iris) {
        double fx = Math.sin(yaw) * Math.cos(up), fy = Math.sin(up), fz = Math.cos(yaw) * Math.cos(up);
        for (int x = (int) Math.floor(cx - r); x <= cx + r; x++) for (int y = (int) Math.floor(cy - r); y <= cy + r; y++) for (int z = (int) Math.floor(cz - r); z <= cz + r; z++) {
            double u = x - cx, v = y - cy, w = z - cz, d = Math.sqrt(u * u + v * v + w * w);
            if (d > r) continue;
            double off = d < 0.1 ? 0 : Math.toDegrees(Math.acos(Math.clamp((u * fx + v * fy + w * fz) / d, -1, 1)));
            // The shine is up and to one side of the middle.
            boolean shine = r > 3 && off > 14 && off < 33 && v - fy * d > 0.8 && u * fz - w * fx < -0.8;
            // Veins, running round from the back and giving out before they get to the front.
            double round = Math.atan2(v - fy * d, u * fz - w * fx), vein = Math.abs(Math.sin(round * 3.5 + Math.sin(off * 0.09) * 0.9));
            k.set(x, y, z, shine ? "snow_block" : off < 20 ? BLACK : off < (r > 3 ? 35 : 42) ? iris : r > 3 && off < 41 ? "blue_concrete" : r > 3 && off > 62 && vein < 0.1 + off / 1400 ? "red_terracotta" : "white_concrete|white_concrete|smooth_quartz");
        }
    }

    /** It came out of one of the wheels, and still looks. What it was held by is behind it. */
    static void fallenEye(Kit k) {
        k.patch(0, 1, 7, 0, "wheelwork|sagestone|star_dust");
        double x = 0, z = -4;
        for (int j = 0; j < 26; j++) {
            double t = j / 25.0, thick = 2 - 1.35 * t;
            x = Math.sin(t * 5) * 2.6 * t;
            z = -4 - t * 10;
            int g = k.ground((int) Math.round(x), (int) Math.round(z));
            if (g < -50) break;
            k.ball(x, g + 0.6 + (1 - t) * 2.6, z, thick, thick, thick, "pink_terracotta|red_terracotta|pink_terracotta");
        }
        eye(k, 0, 5.4, 0, 5.4, 0, Math.toRadians(14), "light_blue_concrete");
        // The socket's rim, in pieces.
        for (int j = 0; j < 5; j++) {
            double a = j * 1.3 + 0.6;
            rod(k, Math.cos(a) * 7, 1, Math.sin(a) * 6, Math.cos(a + 0.35) * 7.6, j % 2 == 0 ? 2.6 : 1.4, Math.sin(a + 0.35) * 6.6, 0.8, j % 2 == 0 ? WHEEL : "gilded_tiles");
        }
    }

    /** It still hangs from what's left of where it was let down from. */
    static void ropeLadder(Kit k) {
        k.ball(0, 23, 1, 5.2, 4, 4.6, "sagestone|sagestone|star_dust|starry_sagestone");
        k.box(-6, 24, -5, 6, 28, 7, "").disc(0, 1, 5, 24, "air").disc(0, 1, 4.2, 23, "star_dust").disc(0, 1, 3.4, 24, "stargrass|");
        for (int y = 24; y <= 27; y++) k.disc(0, 1, 5.4, y, y == 24 ? "|" : "air");
        // The windlass it was let down by, with nobody at it.
        k.set(0, 24, -1, LOG).set(0, 25, -1, LOG).set(0, 24, 3, LOG).set(0, 25, 3, LOG);
        rod(k, 0, 25.6, -1.6, 0, 25.6, 3.6, 0.5, WOOD);
        rod(k, 0, 25.6, 3.7, 0.9, 26.2, 3.7, 0.2, BRASS);
        for (int z = 0; z <= 2; z++) k.loose(0, 25.6, z, "brown_wool", 0, 0, 20 + z * 30, 0.95, 0.95, 0.8);
        for (int z = 0; z <= 2; z += 2) k.col(0, z, 2, 23, "well_rope[tail=false]").set(0, 1, z, CARVED);
        for (int y = 3; y < 20; y += 2) k.loose(0, y + 0.5, 1, WOOD, 0, 0, 0, 0.26, 0.26, 2.5);
        k.loose(1.6, 18.4, 3.4, "minecraft:lantern[hanging=true]", 20, 0, 0, 1.5, 1.5, 1.5).set(2, 18, 3, "minecraft:light[level=11]").disc(0, 1, 2.6, 0, POLISHED).strew(6, 0.3, "stargrass");
    }

    /** Burned out and hollow, with its crust still parting along a few last seams. */
    static void deadStar(Kit k) {
        int n = 17;
        double[][] plate = new double[n][];
        for (int j = 0; j < n; j++) {
            double up = 1 - 2 * (j + 0.5) / n, a = j * 2.4 + k.roll(30 + j) * 0.7, r = Math.sqrt(1 - up * up);
            plate[j] = new double[] {Math.cos(a) * r, up, Math.sin(a) * r};
        }
        double cy = 5.5, big = 6.4;
        k.patch(0, 0, 8, 0, SCORCHED);
        for (int x = -7; x <= 7; x++) for (int y = -1; y <= 12; y++) for (int z = -7; z <= 7; z++) {
            double v = y - cy, d = Math.sqrt(x * x + v * v + z * z);
            if (d > big) continue;
            if (d < big - 1.6) {
                k.set(x, y, z, y <= 0 ? SCORCHED : "air");
                continue;
            }
            double first = -2, second = -2;
            int which = 0;
            for (int j = 0; j < n; j++) {
                double at = (x * plate[j][0] + v * plate[j][1] + z * plate[j][2]) / d;
                if (at > first) {
                    second = first;
                    first = at;
                    which = j;
                } else if (at > second) second = at;
            }
            double seam = Math.acos(Math.min(1, second)) - Math.acos(Math.min(1, first));
            // The way in: one plate has gone.
            boolean gone = AbyssMap.hypot(x, y - 2.6) < 2.6 && z > 0;
            k.set(x, y, z, y <= 0 ? SCORCHED : gone ? "air" : seam < 0.13 ? "magma_block" : which % 3 == 0 ? "blackstone" : which % 3 == 1 ? "smooth_basalt" : SCORCHED);
        }
        k.disc(0, 0, 1.4, 0, "magma_block").box(-1, 0, 5, 1, 0, 7, SCORCHED).chest(0, 1, -2, Direction.SOUTH);
        for (int j = 0; j < 4; j++) k.loose(j * 3.1 - 5, 1.35, 7.5 + j % 2, "blackstone", j * 50, 20 * j, 15, 1.1, 0.7, 0.9);
    }

    /** What a beetle was rolling, with something in it; and the beetle, which has been hollow for a long time. */
    static void greatBall(Kit k) {
        for (int z = 4; z > -14; z--) k.set(-2, 0, z, "sagestone").set(-1, 0, z, "gravel|sagestone").set(0, 0, z, "gravel|sagestone").set(1, 0, z, "gravel|sagestone").set(2, 0, z, "sagestone");
        double r = 5.3, cy = 5.4;
        for (int x = -6; x <= 6; x++) for (int y = 0; y <= 11; y++) for (int z = -6; z <= 6; z++) {
            double d = Math.sqrt(x * x + (y - cy) * (y - cy) + z * z);
            // Wound on in layers, as it was rolled.
            if (d <= r) k.set(x, y, z, d < 1.7 ? "air" : Math.floorMod(Math.round((y - cy + z * 0.35 + Math.sin(x * 0.5)) * 1.0), 3) == 0 ? "star_dust|starry_sagestone" : "packed_mud|packed_mud|coarse_dirt|packed_mud");
        }
        k.box(-1, 5, 1, 0, 6, 6, "air").set(0, 4, 0, "star_dust").chest(0, 5, 0, Direction.SOUTH);
        for (int j = 0; j < 7; j++) {
            double a = j * 0.9 + 0.3, u = j * 1.7 % 1.6 - 0.8, c = Math.cos(u);
            rod(k, Math.cos(a) * c * 4.8, cy + 0.5 + Math.sin(u) * 4.8, Math.sin(a) * c * 4.8, Math.cos(a) * c * 6.4, cy + 0.9 + Math.sin(u) * 6.4, Math.sin(a + 0.1) * c * 6.4, 0.35, j % 2 == 0 ? "bone_block[axis=y]" : "starwood_log[axis=y]");
        }
        // It lies on its back behind it, where it stopped.
        double bz = -10;
        for (int x = -4; x <= 4; x++) for (int y = 1; y <= 4; y++) for (int z = -16; z <= -5; z++) {
            double u = x / 3.5, v = (y - 1) / 2.9, w = (z - bz) / 4.4, d = u * u + v * v + w * w;
            if (d <= 1) k.set(x, y, z, y >= 3 && Math.abs(x) <= 1 && z > -13 && z < -8 ? "air" : y == 3 || Math.floorMod(z, 3) == 0 ? "obsidian" : "blue_concrete");
        }
        k.ball(0, 2, -5, 1.6, 1.5, 1.3, "blue_concrete");
        for (int side = -1; side <= 1; side += 2) {
            rod(k, side * 0.8, 2.6, -4, side * 1.7, 3.8, -3, 0.45, "blue_concrete");
            for (int j = 0; j < 3; j++) {
                double z = -7.5 - j * 2.4;
                rod(k, side * 2, 3.8, z, side * 3.6, 6.6 - j * 0.3, z - 0.5, 0.55, "blue_concrete");
                rod(k, side * 3.6, 6.6 - j * 0.3, z - 0.5, side * 1.7, 7.7 - j * 0.4, z + 0.3, 0.36, "blue_concrete");
            }
        }
    }

    /** Broken open. It was never a ball to what was asleep in it. */
    static void brokenBall(Kit k) {
        double cy = 4, r = 4.7;
        for (int x = -5; x <= 5; x++) for (int y = 0; y <= 9; y++) for (int z = -5; z <= 5; z++) {
            double v = y - cy, d = Math.sqrt(x * x + v * v + z * z);
            if (d > r || (v * 0.75 + z * 0.66) > 0.4 + 0.9 * Math.sin(Math.atan2(x, z - v) * 5)) continue;
            if (d > 3.7) k.set(x, y, z, "star_dust|starry_sagestone|star_dust|gravel");
            else if (d > 2.8) k.set(x, y, z, "calcite");
            else k.set(x, y, z, "air");
        }
        // Curled up, and pale from never having been out.
        for (int j = 0; j < 11; j++) {
            double a = Math.toRadians(-75 + j * 29), t = Math.sin((j + 1.4) / 12.6 * Math.PI), big = 0.7 + 1.05 * t, x = Math.cos(a) * 1.9, y = 4.2 + Math.sin(a) * 1.7, z = 0.9 - Math.sin(a) * 0.9;
            boolean head = j == 10;
            k.loose(x, y, z, head ? "orange_terracotta" : j % 2 == 0 ? "smooth_quartz" : "white_terracotta", 0, 28, Math.toDegrees(a), head ? 1.15 : big, head ? 1.1 : j % 2 == 0 ? 1 : 0.7, head ? 1.15 : big - (j % 2) * 0.14);
            if (head) for (int side = -1; side <= 1; side += 2) k.loose(x + 0.3 + side * 0.3, y + 0.55, z + 0.55, BLACK, 0, 20, side * 25, 0.18, 0.62, 0.18);
        }
        for (int j = 0; j < 5; j++) k.loose(j * 2.3 - 4.6, 1.3, 5.2 + j * 7 % 3 * 0.7, j % 2 == 0 ? "calcite" : "starry_sagestone", j * 37, 15 * j, 10, 1.1, 0.6, 0.9);
        k.strew(6, 0.06, "gravel|star_dust");
    }

    /** A crook as tall as a house, with its lamp still lit. */
    static void staff(Kit k) {
        k.strew(7, 0.5, "stargrass").disc(0, 0, 2.3, 0, POLISHED).disc(0, 0, 1.2, 1, BRICK).set(0, 2, 0, CHASED).col(0, 0, 3, 10, LOG).set(0, 11, 0, CHASED);
        double cx = 2.4, cy = 12, r = 2.4, x = 0, y = 12;
        for (int j = 1; j <= 9; j++) {
            double a = Math.PI - j * Math.toRadians(25), in = j > 6 ? r - (j - 6) * 0.35 : r, nx = cx + Math.cos(a) * in, ny = cy + Math.sin(a) * in * 1.15;
            rod(k, x, y, 0, nx, ny, 0, 0.95 - j * 0.045, "starwood_log[axis=y]");
            x = nx;
            y = ny;
        }
        k.loose(x, y, 0, CHASED, 0, 0, 45, 0.7, 0.7, 0.7);
        rod(k, x, y, 0, x, y - 1.6, 0, 0.8, "iron_chain[axis=y]");
        k.loose(x, y - 2.6, 0, "minecraft:lantern[hanging=true]", 0, 0, 0, 2.4, 2.4, 2.4).set((int) Math.round(x), (int) Math.round(y - 3), 0, "minecraft:light[level=14]");
    }

    /** Somebody caught one, and had only a bucket. */
    static void starBucket(Kit k) {
        k.disc(0, 0, 4.4, 0, POLISHED).disc(0, 0, 2.7, 1, WOOD);
        for (int y = 1; y <= 5; y++) k.ring(0, 0, y < 3 ? 2 : 2.7, y < 3 ? 2.8 : 3.6, y, y == 2 || y == 4 ? BRASS : WOOD);
        k.disc(0, 0, 1.9, 2, "sea_lantern").disc(0, 0, 2.6, 3, "sea_lantern").disc(0, 0, 2.6, 4, "water");
        // The handle has fallen to one side.
        for (int j = 0; j < 8; j++) {
            double a = j * Math.PI / 8, b = a + Math.PI / 8;
            rod(k, Math.cos(a) * 3.8, 5.2 - Math.sin(a) * 2.8, Math.sin(a) * 3.4 + 0.9 * Math.sin(a), Math.cos(b) * 3.8, 5.2 - Math.sin(b) * 2.8, Math.sin(b) * 3.4 + 0.9 * Math.sin(b), 0.3, CHASED);
        }
        // And it: eight long rays and eight short.
        double cy = 6.6;
        Quaternionf lean = new Quaternionf().rotationYXZ(0.3f, -0.35f, 0.2f);
        for (int j = 0; j < 4; j++) k.lit(0, cy, 0, "yellow_concrete", new Quaternionf(lean).rotateZ((float) (j * Math.PI / 4)), 0.42, j % 2 == 0 ? 6.4 : 4.2, 0.42);
        k.lit(0, cy, 0, "yellow_concrete", new Quaternionf(lean).rotateX((float) Math.PI / 2), 0.42, 4.6, 0.42);
        for (int j = 0; j < 3; j++) k.lit(0, cy, 0, "white_concrete", new Quaternionf(lean).rotateY(j * 0.55f).rotateX(j * 0.6f), 1.5 - j * 0.02, 1.5 - j * 0.02, 1.5 - j * 0.02);
        k.set(3, 1, 4, "starwood_stairs[facing=south]").strew(6, 0.35, "stargrass");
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

    /** The sand is in the top half, and more is going up. */
    static void hourglass(Kit k) {
        k.disc(0, 0, 5.4, 0, POLISHED).disc(0, 0, 4.4, 1, BRICK).disc(0, 0, 3.6, 2, CHASED).disc(0, 0, 3.6, 15, CHASED).disc(0, 0, 2.7, 16, BRASS).set(0, 17, 0, CHASED);
        for (int y = 3; y <= 14; y++) {
            double r = 0.75 + 2.35 * Math.pow(Math.abs(y - 8.5) / 5.5, 0.62);
            k.disc(0, 0, r, y, "glass").disc(0, 0, r - 1.05, y, "air");
            // Heaped against the ceiling, and hardly any left on the floor.
            double heap = y > 9 ? (y - 9.4) * 0.62 : y == 3 ? 1.5 : 0;
            if (heap > 0) k.disc(0, 0, Math.min(heap, r - 1), y, "smooth_sandstone|sandstone");
        }
        rod(k, 0, 4, 0, 0, 11, 0, 0.34, "smooth_sandstone");
        k.set(0, 8, 0, "glass").set(0, 9, 0, "glass");
        for (int j = 0; j < 4; j++) {
            double a = Math.PI / 4 + j * Math.PI / 2, x = Math.cos(a) * 3.4, z = Math.sin(a) * 3.4;
            rod(k, x, 3, z, x, 15, z, 0.45, BRASS);
            k.loose(x, 9, z, CHASED, 45, 0, 0, 0.75, 0.75, 0.75);
        }
    }

    /** Somebody has been counting them. */
    static void abacus(Kit k) {
        k.box(-6, 0, -1, 6, 0, 1, POLISHED).col(-6, 0, 1, 10, LOG).col(6, 0, 1, 10, LOG).box(-5, 1, 0, 5, 1, 0, "starwood_log[axis=x]").box(-5, 10, 0, 5, 10, 0, "starwood_log[axis=x]");
        for (int side = -1; side <= 1; side += 2) for (int z = -1; z <= 1; z += 2) k.set(side * 6, 1, z, "starwood_stairs[facing=" + (z > 0 ? "north" : "south") + "]");
        String[] of = {"red_concrete", "yellow_concrete", "light_blue_concrete", "white_concrete"};
        int[] left = {5, 2, 6, 3};
        for (int row = 0; row < 4; row++) {
            double y = 2.9 + row * 2;
            rod(k, -5.5, y, 0, 5.5, y, 0, 0.16, "iron_block");
            for (int b = 0; b < 7; b++) k.loose(b < left[row] ? -4.9 + b * 1.05 : 4.9 - (6 - b) * 1.05, y, 0, of[row], 45, 0, 0, 0.92, 1.3, 0.92);
        }
        // One has come off, and so it's all wrong.
        k.loose(2.5, 1.45, 3.4, "yellow_concrete", 20, 90, 0, 0.92, 1.3, 0.92);
    }

    /** Put down by somebody the size of the island. */
    static void spectacles(Kit k) {
        double lean = Math.toRadians(16), r = 3.1;
        k.patch(0, 0, 6, 0, "polished_sagestone|sagestone|star_dust");
        for (int side = -1; side <= 1; side += 2) {
            double cx = side * 4, cy = 1 + 0.3 + r;
            band(k, cx, cy, -0.4, r, Math.PI / 2 + lean, 14, 0.5, 0.5, BRASS);
            for (int j = -2; j <= 2; j++) {
                // One of them has been trodden on.
                if (side > 0 && j == 1) continue;
                double up = j * 1.15, wide = 2 * Math.sqrt(r * r - up * up) - 0.5;
                k.loose(cx - (side > 0 && j == 2 ? 0.6 : 0), cy + up * Math.cos(lean), -0.4 - up * Math.sin(lean), "light_blue_stained_glass", 0, -Math.toDegrees(lean), 0, side > 0 && j == 2 ? wide - 1.2 : wide, 1.15, 0.1);
            }
            // The arms, folded open to the ground behind.
            rod(k, side * 7.1, cy + 0.6, -0.6, side * 7.2, cy - 0.4, -6.5, 0.4, BRASS);
            rod(k, side * 7.2, cy - 0.4, -6.5, side * 6.9, 1.2, -9, 0.45, CHASED);
        }
        rod(k, -1.1, 4.9, -0.5, 0, 5.6, -0.6, 0.45, CHASED);
        rod(k, 0, 5.6, -0.6, 1.1, 4.9, -0.5, 0.45, CHASED);
    }

    /** Where the fire came down, the ground stood up after it. It's still hot at the root. */
    static void glassTree(Kit k) {
        k.patch(0, 0, 7, 0, "scorched_sagestone|scorched_sagestone|star_glass").disc(0, 0, 2.2, 0, "magma_block");
        double[][] limb = {{0, 0, 0, 0.6, 5, 0.3, 1.5}, {0.6, 5, 0.3, 0.2, 9, -0.4, 1.1}, {0.6, 5, 0, 5, 9, 2, 0.6}, {5, 9, 2, 5.6, 13, 1, 0.5}, {5, 9, 2, 8, 10.5, 3.5, 0.5}, {0.4, 6, 0, -4.5, 10, -1.5, 0.6}, {-4.5, 10, -1.5, -5, 14, -3, 0.5}, {-4.5, 10, -1.5, -7.5, 10.6, 0, 0.5}, {0.2, 9, -0.4, 1.5, 16, -1, 0.5},
            {0.2, 9, -0.4, -2.2, 14, 1.8, 0.5}, {0.2, 8, 0, 1.4, 11, -5, 0.5}, {0.3, 7, 0, -1, 10, 5, 0.5}};
        for (double[] l : limb) {
            double len = Math.max(Math.abs(l[3] - l[0]), Math.max(l[4] - l[1], Math.abs(l[5] - l[2])));
            for (double t = 0; t <= len; t += 0.5) {
                double u = t / len, x = l[0] + (l[3] - l[0]) * u, y = l[1] + (l[4] - l[1]) * u, z = l[2] + (l[5] - l[2]) * u, r = l[6];
                String of = y < 3 ? "orange_stained_glass" : y < 7 ? "yellow_stained_glass" : "white_stained_glass";
                if (r > 0.8) k.ball(x, y, z, r, r, r, of);
                else k.set((int) Math.round(x), (int) Math.round(y), (int) Math.round(z), of);
            }
        }
        k.col(0, 0, 1, 4, "shroomlight").set(0, 5, 0, "shroomlight");
    }

    /** It ran, on the side that was toward the fire. */
    static void meltedBell(Kit k) {
        k.disc(0, 0, 5.4, 0, SCORCHED);
        for (int side = -1; side <= 1; side += 2) k.box(side * 6, 0, -1, side * 6, 1, 1, BRICK).col(side * 6, 0, 2, 11, LOG).set(side * 5, 10, 0, "starwood_stairs[facing=" + (side > 0 ? "east" : "west") + ",half=top]");
        k.box(-7, 12, 0, 7, 12, 0, "starwood_log[axis=x]").box(-5, 11, 0, 5, 11, 0, "air").set(-5, 11, 0, "starwood_stairs[facing=west,half=top]").set(5, 11, 0, "starwood_stairs[facing=east,half=top]").set(0, 11, 0, CHASED);
        double[] wide = {3.9, 3.4, 3.1, 2.9, 2.6, 1.7};
        String hot = "waxed_copper_block";
        for (int y = 5; y <= 10; y++) {
            double r = wide[y - 5];
            for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                double d = AbyssMap.hypot(x, z);
                if (d > r || d < r - 1.2 && y < 10) continue;
                // How far up the heat got.
                k.set(x, y, z, x > 0.6 + (y - 5) * 0.55 ? hot : y == 6 ? CHASED : BRASS);
            }
        }
        for (int x = -4; x <= 5; x++) for (int z = -4; z <= 5; z++) {
            double d = AbyssMap.hypot(x, z), run = (x - 0.6) * 1.4 + k.s.roll(x, z, 431) * 2.5;
            if (d <= 3.9 && d >= 2.6 && x > 0) k.col(x, z, Math.max(1, 5 - (int) Math.round(run)), 4, hot);
        }
        k.patch(3, 0.6, 3.2, 1, hot).patch(3, 0.6, 1.6, 1, "magma_block|waxed_copper_block");
        rod(k, 0, 10, 0, -0.6, 4.8, 0, 0.3, "polished_blackstone");
        k.loose(-0.7, 4.4, 0, "polished_blackstone", 0, 0, 0, 1.2, 1.2, 1.2);
    }

    /** They were standing when the ground went over them. */
    static void fusedArmour(Kit k) {
        k.patch(0, 0, 5, 0, "scorched_sagestone|magma_block|scorched_sagestone");
        for (int x = -3; x <= 3; x++) for (int y = 0; y <= 7; y++) for (int z = -3; z <= 3; z++) {
            double r = y < 2 ? 3.6 - y * 0.6 : 2.6 - Math.max(0, y - 4) * 0.5, d = AbyssMap.hypot(x + Math.max(0, y - 4) * 0.4, z);
            if (d > r) continue;
            boolean room = d < r - 1 && y >= 1 && y <= 5;
            k.set(x, y, z, room ? "air" : y == 0 ? "magma_block" : "orange_stained_glass");
        }
        k.set(0, 0, 0, "shroomlight").stand(0, 1, 0, 0, true, "minecraft:netherite_helmet", "minecraft:iron_chestplate", "minecraft:netherite_leggings", "minecraft:iron_boots", "minecraft:iron_sword");
        k.loose(3.2, 1.6, 2, "orange_stained_glass", 20, 0, -25, 0.7, 1.9, 0.7).loose(-3, 1.4, 2.4, "orange_stained_glass", 50, 0, 20, 0.6, 1.4, 0.6);
    }

    /** Somebody walked out of the fire, over the edge, and on. */
    static void burningPrints(Kit k) {
        k.patch(-9, 0, 3.4, 0, SCORCHED);
        for (int j = 0; j < 14; j++) {
            int x0 = -9 + j * 4, side = j % 2 == 0 ? -2 : 1;
            // Heel, arch, and the ball of the foot, with its toes.
            int[][] foot = {{0, 0}, {0, 1}, {1, j % 2 == 0 ? 0 : 1}, {2, 0}, {2, 1}};
            boolean land = true;
            for (int[] f : foot) land &= k.ground(x0 + f[0], side + f[1]) > -50;
            if (!land) break;
            for (int[] f : foot) {
                int x = x0 + f[0], z = side + f[1], y = k.ground(x, z);
                k.set(x, y - 1, z, "shroomlight").set(x, y, z, "orange_stained_glass");
            }
            for (int t = 0; t < 4; t++) {
                double z = side - 0.35 + t * 0.55;
                int y = k.ground(x0 + 3, side + t / 2);
                if (y > -50) k.loose(x0 + 2.85, y + 0.97, z, "magma_block", 0, 0, 0, 0.36, 0.1, 0.34);
            }
        }
    }

    /** A piece of a wheel, and it's crying. */
    static void weepingRim(Kit k) {
        double yaw = 0.2, cy = -3, r = 12.4, cos = Math.cos(yaw), sin = Math.sin(yaw);
        for (double a = 0.3; a < 2.8; a += 0.03) for (double d = -1; d <= 1; d += 0.5) for (int z = 0; z <= 1; z++) {
            double u = Math.cos(a) * (r + d);
            k.set((int) Math.round(u * cos - z * sin), (int) Math.round(cy + Math.sin(a) * (r + d)), (int) Math.round(u * sin + z * cos - 1), Math.abs(d) == 1 ? WHEEL : "gilded_tiles");
        }
        double[] at = {0.8, 1.57, 2.34};
        for (int j = 0; j < 3; j++) {
            double u = Math.cos(at[j]) * r, x = u * cos, y = cy + Math.sin(at[j]) * r, z = u * sin;
            eye(k, x, y, z + 0.3, 2.1, -yaw, Math.toRadians(-20), "light_blue_concrete");
            int px = (int) Math.round(x), pz = (int) Math.round(z + 3);
            int g = k.ground(px, pz);
            if (g < -50) continue;
            for (int side = -1; side <= 1; side += 2) rod(k, x + side * 0.7, y - 1, z + 2.2, x + side * 0.5, g + 1, z + 2.9, 0.34, "light_blue_stained_glass");
            k.disc(px, pz, 1.7, g, "light_blue_stained_glass").disc(px, pz, 1.7, g - 1, "sea_lantern");
        }
    }

    /** They're warm. */
    static void wheelEggs(Kit k) {
        k.disc(0, 0, 5.8, 0, WHEEL).ring(0, 0, 4.4, 6, 1, "wheelwork|wheelwork|gilded_tiles").ring(0, 0, 4.9, 6.3, 2, "wheelwork|wheelwork_slab|");
        for (int j = 0; j < 14; j++) {
            double a = j * ROUND / 14, b = a + 0.75;
            rod(k, Math.cos(a) * 6.2, 1.2 + j % 3 * 0.5, Math.sin(a) * 6.2, Math.cos(b) * 5.6, 2.6 + j % 2 * 0.7, Math.sin(b) * 5.6, 0.4, j % 3 == 0 ? BRASS : WHEEL);
        }
        double[][] egg = {{-2.4, 1.6}, {2.4, 2.4}, {-1.6, -3}};
        for (double[] e : egg) {
            int x = (int) Math.round(e[0]), z = (int) Math.round(e[1]);
            for (int y = 1; y <= 5; y++) k.disc(x, z, new double[] {1, 1.5, 1.5, 1, 0}[y - 1], y, "smooth_quartz|calcite|smooth_quartz");
            // An eye, shut.
            for (int j = -2; j <= 2; j++) k.loose(x + j * 0.42, 3.1 + j * j * 0.07, z + 1.56, BLACK, 0, 0, j * 14, 0.46, 0.13, 0.08).loose(x + j * 0.42, 2.85 + j * j * 0.05, z + 1.56, BLACK, 0, 0, j * 16, 0.09, 0.36, 0.08);
        }
        // This one is out.
        k.disc(3, -2, 1.5, 1, "smooth_quartz|calcite").ring(3, -2, 1, 1.5, 2, "smooth_quartz||calcite");
        band(k, 3, 3.6, -2, 1.5, Math.PI / 2 - 0.3, 10, 0.4, 0.4, CHASED);
        band(k, 3, 3.6, -2, 1, 0.4, 8, 0.3, 0.3, BRASS);
        k.loose(3, 3.6, -2, "white_concrete", 0, 0, 0, 0.8, 0.8, 0.8).loose(3, 3.6, -1.62, BLACK, 0, 0, 0, 0.36, 0.36, 0.1);
    }

    /** What the biggest of them turned on, driven into the ground like a nail. */
    static void axle(Kit k) {
        k.bar(-3, -10, -2, 4, 15, 3, 1.7, WHEEL).patch(0, 0, 6, 1, "|sagestone|sagestone_slab|").patch(0, 0, 3.4, 1, "sagestone|starry_sagestone");
        for (int y = 5; y <= 11; y += 6) {
            double t = (y + 10) / 25.0;
            k.disc(-3 + 7 * t, -2 + 5 * t, 2.1, y, "gilded_tiles");
        }
        k.ball(4.2, 16, 3.1, 3.1, 2.4, 3.1, "gilded_tiles").ball(4.6, 18.6, 3.4, 1.6, 1.4, 1.6, CHASED);
        // The spokes went with the rim, most of them.
        double[] reach = {9, 9, 9, 5, 3.2, 7.2, 4.4, 6};
        for (int j = 0; j < 8; j++) {
            double a = j * Math.PI / 4 + 0.2, c = Math.cos(a), s = Math.sin(a);
            rod(k, 4.2 + c * 2, 16.5, 3.1 + s * 2, 4.2 + c * reach[j], 16.5 - (c * 7 + s * 5) / 26 * reach[j], 3.1 + s * reach[j], 0.85, WHEEL);
        }
        // And a piece of the rim that three of them still have hold of.
        double lx = 0, ly = 0, lz = 0;
        for (int j = 0; j <= 7; j++) {
            double a = 0.02 + j * 0.27, c = Math.cos(a), t = Math.sin(a), x = 4.2 + c * 9.3, y = 16.5 - (c * 7 + t * 5) / 26 * 9.3, z = 3.1 + t * 9.3;
            if (j > 0) rod(k, lx, ly, lz, x, y, z, 1.5, WHEEL);
            lx = x;
            ly = y;
            lz = z;
        }
    }

    /** It has been going round for so long that it's worn itself a way. It has stopped to look at you. */
    static void groove(Kit k) {
        double r = 7.4;
        for (int x = -9; x <= 9; x++) for (int z = -9; z <= 9; z++) {
            double d = AbyssMap.hypot(x, z);
            if (Math.abs(d - r) <= 0.75) k.set(x, 0, z, "air").set(x, -1, z, "polished_sagestone|wheelwork|polished_sagestone");
        }
        k.disc(0, 0, 2.3, 0, POLISHED).disc(0, 0, 1.2, 1, BRICK).col(0, 0, 2, 4, "wheelwork").set(0, 5, 0, CHASED);
        // A wheel, standing in it, and the chain it's on.
        for (int j = 0; j < 2; j++) band(k, 0, 3.7, r, 3.3 - j * 0.45, Math.PI / 2, 16, 0.9 - j * 0.3, 0.6, j == 0 ? WHEEL : BRASS);
        for (int j = 0; j < 4; j++) {
            double a = j * Math.PI / 4;
            rod(k, Math.cos(a) * 3, 3.7 + Math.sin(a) * 3, r, -Math.cos(a) * 3, 3.7 - Math.sin(a) * 3, r, 0.34, BRASS);
        }
        k.loose(0, 3.7, r, "white_concrete", 0, 0, 0, 1.5, 1.5, 1.3).loose(0, 3.7, r + 0.68, "light_blue_concrete", 0, 0, 0, 0.95, 0.95, 0.1).loose(0, 3.7, r + 0.72, BLACK, 0, 0, 0, 0.5, 0.5, 0.1);
        rod(k, 0, 4.6, 0.4, 0, 3.7, r - 0.6, 1.1, "iron_chain[axis=y]");
    }

    /** It came down point first. */
    static void greatFeather(Kit k) {
        k.patch(0, 0, 4, 0, "star_dust|polished_sagestone");
        for (int x = -6; x <= 12; x++) for (int y = 5; y <= 26; y++) {
            // Which barb it's on: they run up as they run out.
            double t = (y - 1) / 23.0, e = 0;
            for (int n = 0; n < 6; n++) {
                e = x - 5 * t * t;
                t = (y - 1 - Math.abs(e) * 0.8) / 23;
            }
            if (t < 0.17 || t > 1) continue;
            double wide = 5.6 * Math.sin(Math.min(1, (t - 0.12) / 0.4) * Math.PI / 2) * Math.sqrt(1 - Math.pow(t, 2.6)), seen = AbyssMap.hypot(x - 2.6, (y - 17.3) * 0.86);
            int barb = (int) Math.floor(t * 23);
            // Some have parted.
            boolean parted = Math.abs(e) > 1.4 && (e > 0 ? barb == 6 || barb == 11 || barb == 19 : barb == 4 || barb == 9 || barb == 18);
            if (Math.abs(e) > wide || parted) continue;
            k.set(x, y, 0, seen < 1.2 ? BLACK : seen < 2.1 ? "light_blue_concrete" : seen < 3 ? BRASS : Math.abs(e) > wide - 1 ? "light_gray_wool" : "white_wool");
        }
        double px = 0, py = 0.6;
        for (int j = 1; j <= 11; j++) {
            double t = j / 11.0 * 0.58, x = 5 * t * t, y = 1 + 23 * t;
            rod(k, px, py, 0, x, y, 0, 1.25 - 0.06 * j, "bone_block[axis=y]");
            px = x;
            py = y;
        }
        for (int j = 0; j < 5; j++) k.loose(j * 2.6 - 6, 1.08, 3 + j * 5 % 4, "white_wool", j * 40, 0, 0, 0.5, 0.08, 1.9);
    }

    /** Somebody has set it, and bound it up, as if it were an arm. */
    static void mendedWheel(Kit k) {
        double cy = 8.2, r = 7;
        for (int x = -9; x <= 9; x++) for (int y = 0; y <= 17; y++) {
            double d = AbyssMap.hypot(x, y - cy), a = Math.toDegrees(Math.atan2(y - cy, x));
            boolean bound = a > 100 && a < 152 || a > -20 && a < 6;
            if (d > r + (bound ? 1.5 : 0.7) || d < r - (bound ? 1.6 : 0.9)) continue;
            // It isn't quite true where it was broken.
            for (int z = bound ? -1 : 0; z <= (bound ? 1 : 0); z++) k.set(x, y, z, bound ? a > 118 && a < 134 && z == 1 && d < r + 0.6 ? "red_wool" : Math.floorMod((int) (a / 9), 3) == 0 ? "light_gray_wool" : "white_wool" : WHEEL);
        }
        k.ball(0, cy, 0, 1.9, 1.9, 1.2, "gilded_tiles");
        for (int j = 0; j < 8; j++) {
            double a = j * Math.PI / 4 + 0.12;
            if (j == 3) continue;
            rod(k, Math.cos(a) * 1.6, cy + 0.5 + Math.sin(a) * 1.6, 0, Math.cos(a) * 6.4, cy + 0.5 + Math.sin(a) * 6.4, 0, 0.6, BRASS);
        }
        // Splints, a sling, and something to lean on.
        double b = Math.toRadians(126);
        for (int z = -1; z <= 1; z += 2) rod(k, Math.cos(b) * r + 3.6, cy + Math.sin(b) * r + 3.2, z * 1.7, Math.cos(b) * r - 3.6, cy + Math.sin(b) * r - 2.6, z * 1.7, 0.6, LOG);
        for (int side = -1; side <= 1; side += 2) rod(k, side * 4.4, 1, side * 5, side * 4.8, 10, side * 0.6, 0.6, LOG);
        k.barrel(-3, 1, 4).show(1, 1.06, 4, "string", 40, 90, 0, 0.9).loose(3, 1.4, 4.4, "white_wool", 30, 0, 90, 0.8, 1.2, 0.8);
    }
}
