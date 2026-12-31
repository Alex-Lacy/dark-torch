package darktorch.abyss;

import darktorch.abyss.AbyssSites.Site;
import net.minecraft.world.level.block.state.BlockState;

/** The shapes the two Trees have in Da'at. All of them bear their fruit in the same place, over the mound, from a bough that can be climbed to. */
final class EdenTrees {
    private EdenTrees() {}

    /** What one is built of: its wood, a second wood if it has two, and its leaves. */
    record Made(BlockState wood, BlockState other, BlockState leaf) {}

    /** Which way each bough goes, how high it starts, how far it goes, how much it climbs, and how wide the cloud at the end of it is. */
    private static final int[][] BOUGHS = {{1, 0, 7, 10, 1, 35}, {-1, 0, 8, 8, 2, 43}, {0, 1, 9, 8, 2, 40}, {0, -1, 7, 8, 2, 39}, {1, 1, 10, 5, 1, 30}, {-1, -1, 10, 5, 1, 32}, {1, -1, 9, 5, 1, 27}};

    /** Flat clouds of leaves one over another, like an old cedar's, on boughs that reach far out. */
    static void cedar(Site s, Made of) {
        boolean two = of.other != of.wood;
        plate(s, 0.5, 12, 0.5, 5.6, of.leaf);
        plate(s, 0.5, 13, 0.5, 4.4, of.leaf);
        plate(s, 0.5, 14, 0.5, 2.4, of.leaf);
        for (boolean leaves : new boolean[] {true, false}) for (int n = 0; n < BOUGHS.length; n++) {
            int[] b = BOUGHS[n];
            BlockState wood = n % 2 == 0 ? of.wood : of.other;
            int x = 0, z = 0, y = b[2];
            for (int k = 1; k <= b[3]; k++) {
                x = (b[0] > 0 ? 1 : 0) + b[0] * k;
                z = (b[1] > 0 ? 1 : 0) + b[1] * k;
                // It wanders a little on its way, but for the lowest, which has the fruit on it.
                if (b[2] > 7 && k > 3) {
                    if (b[0] == 0) x += s.roll(b[2], b[1], 423) < 0.5 ? 1 : -1;
                    if (b[1] == 0) z += s.roll(b[2], b[0], 423) < 0.5 ? 1 : -1;
                }
                y = b[2] + (b[4] * k + b[3] / 2) / b[3];
                if (leaves) continue;
                s.set(x, y, z, wood);
                if (k < 3) s.set(x, y - 1, z, wood);
                // Where it climbs, it's as thick as two.
                if ((b[4] * k + b[3] / 2) / b[3] > (b[4] * (k - 1) + b[3] / 2) / b[3]) s.set(x, y - 1, z, wood);
            }
            if (leaves) {
                plate(s, x, y + 1, z, b[5] / 10.0, of.leaf);
                plate(s, x - b[0] * 0.5, y + 2, z - b[1] * 0.5, b[5] / 10.0 - 1.5, of.leaf);
            }
        }
        if (two) wound(s, of);
        else s.fill(0, 0, 0, 1, 12, 1, of.wood);
        roots(s, of);
        limb(s, of.wood);
    }

    /** Two trunks out of one root, turning round each other all the way up. */
    private static void wound(Site s, Made of) {
        double turn = s.roll(2, 0, 425) * 6.28;
        for (int y = 0; y <= 12; y++) for (int k = 0; k < 2; k++) {
            double a = turn + y * 0.55 + k * Math.PI, r = 1.15 + 0.5 * Math.pow(Math.sin(y * Math.PI / 6), 2);
            int x = (int) Math.floor(0.5 + Math.cos(a) * r), z = (int) Math.floor(0.5 + Math.sin(a) * r);
            s.fill(x, y, z, x + 1, y, z + 1, k == 0 ? of.wood : of.other);
        }
    }

    /** Tall and straight, with long leaves that hang from a round top nearly to the ground all about it. They part where the fruit is. */
    static void weeping(Site s, Made of) {
        for (int x = -8; x <= 9; x++) for (int z = -8; z <= 9; z++) {
            double d = AbyssMap.hypot(x - 0.5, z - 0.5) + s.roll(x, z, 426) * 0.9;
            if (d > 7.6) continue;
            int top = (int) Math.round(15.4 - d * d * 0.085);
            s.fill(x, top - (d < 6 ? 1 : 2), z, x, top, z, of.leaf);
            // In locks, with gaps between them.
            boolean parts = x > 1;
            double lock = s.roll(Math.floorDiv(x + 40, 2), Math.floorDiv(z + 40, 2), 427);
            if (d < 3.6 || lock < (d < 5.5 ? 0.72 : 0.42)) continue;
            int down = parts ? 9 + (int) (s.roll(x, z, 428) * 2) : (int) (3 + (1 - lock) * 5 + s.roll(x, z, 428) * 2.4);
            if (down < top) s.fill(x, down, z, x, top, z, of.leaf);
        }
        for (int n = 0; n < 7; n++) {
            double a = n * 0.898 + s.roll(n, 4, 429) * 0.4, y = 8.5 + n % 3;
            for (double d = 0; d < 5; d += 0.5) s.set((int) Math.round(0.5 + Math.cos(a) * d), (int) Math.round(Math.min(13.2 - d * d * 0.085, y + d * 0.9)), (int) Math.round(0.5 + Math.sin(a) * d), of.wood);
        }
        s.fill(0, 0, 0, 1, 14, 1, of.wood);
        for (int x = 2; x <= 6; x++) s.set(x, 7, 0, of.wood);
        s.fill(2, 6, 0, 3, 6, 0, of.wood);
        roots(s, of);
    }

    /** Great roots, down off the mound, each its own length and going its own way. They're also the way up. */
    private static void roots(Site s, Made of) {
        double[] roots = {0.75, 1.9, 2.75, 3.6, 4.5, 5.6};
        for (int n = 0; n < roots.length; n++) {
            double way = roots[n] + (s.roll(n, 0, 424) - 0.5) * 0.4, bend = (s.roll(n, 1, 424) - 0.5) * 0.14, x = 0.5, z = 0.5, far = 5.5 + s.roll(n, 2, 424) * 2.5, high = 4.6 + s.roll(n, 3, 424);
            for (double d = 0.5; d <= far; d += 0.5) {
                x += Math.cos(way) * 0.5;
                z += Math.sin(way) * 0.5;
                way += bend;
                int up = (int) Math.round(1 + high * Math.pow(1 - d / (far + 0.5), 1.6));
                s.fill((int) Math.round(x), 0, (int) Math.round(z), (int) Math.round(x), up, (int) Math.round(z), n % 2 == 0 ? of.wood : of.other);
            }
        }
    }

    /** What the serpent winds about: down from the end of the lowest bough to the ground. */
    private static void limb(Site s, BlockState wood) {
        s.fill(Eden.FOOT[0], Eden.FOOT[1], Eden.FOOT[2], Eden.FOOT[0], 8, Eden.FOOT[2], wood);
        // Thick where it leaves the bough, and thinner on its way down, as a root is that has let itself down out of the air.
        for (int side = -1; side <= 1; side += 2) s.fill(Eden.FOOT[0], 6, side, Eden.FOOT[0], 7, side, wood);
        s.fill(Eden.FOOT[0] - 1, 5, 0, Eden.FOOT[0] - 1, 7, 0, wood);
        s.fill(Eden.FOOT[0] + 1, 6, 0, Eden.FOOT[0] + 1, 7, 0, wood);
    }

    /** One flat layer of leaves, ragged at its edge. */
    private static void plate(Site s, double x, int y, double z, double r, BlockState leaf) {
        for (int bx = (int) Math.floor(x - r); bx <= x + r; bx++) for (int bz = (int) Math.floor(z - r); bz <= z + r; bz++)
            if (AbyssMap.hypot(bx - x, bz - z) + s.roll(bx * 31 + y, bz, 421) * 1.3 <= r) s.set(bx, y, bz, leaf);
    }
}
