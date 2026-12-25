package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Panel batch 4, A20: how often a faller who steers for open air is made to land on the way down Chokmah and Netzach.
 * The bot drops 4 blocks a step and may move sideways by its glide ratio times that: 0 falls straight, 1 is a careful
 * hop, 2.4 is slow falling while walking, 10 is wings. At each step it goes where the open drop below is longest; when
 * every reachable column has land within the step, it lands, walks to the best edge and goes on. Combat's bar: a winged
 * faller forced down at least three times in Chokmah and five in Netzach. This prints the counts; the build decision
 * (vine mats in Netzach) rests on them. Netzach's mats are modelled from AbyssGenerator.mats; a faller on one walks to the nearest gap.
 */
class SteeredFallTest {
    private static final AbyssMap MAP = new AbyssMap(AbyssMap.abyssSeed(1));
    private static final int STEP = 4, LOOK = 160;

    @Test
    void steeredFalls() {
        for (int slab : new int[] {AbyssMap.CHOKMAH, AbyssMap.NETZACH}) {
            List<AbyssMap.Island> tops = new ArrayList<>();
            for (AbyssMap.Island i : MAP.islands(slab, 0, 0, 3000, 3000, Slabs.LAND_MAX_Y - 120, Slabs.LAND_MAX_Y)) if (i.r() > 8) tops.add(i);
            assertTrue(tops.size() >= 10, slab + ": only " + tops.size() + " islands to start from");
            StringBuilder out = new StringBuilder("Steered falls, floor " + slab + " (" + Math.min(30, tops.size()) + " starts):");
            for (double glide : new double[] {0, 1, 2.4, 10}) {
                List<Integer> landings = new ArrayList<>();
                onMats = 0;
                for (int t = 0; t < Math.min(30, tops.size()); t++) landings.add(fall(slab, tops.get(t * tops.size() / Math.min(30, tops.size())), glide));
                landings.sort(null);
                out.append(String.format(" glide %.1f: least %d, median %d, most %d;", glide, landings.getFirst(), landings.get(landings.size() / 2), landings.getLast()) + (slab == AbyssMap.NETZACH ? String.format(" (%.1f a fall on mats)", onMats / (double) landings.size()) : ""));
            }
            System.out.println(out);
        }
    }

    /** How many times one faller is made to land between the top of the floor and the bottom. */
    private static int fall(int slab, AbyssMap.Island from, double glide) {
        double x = from.x(), z = from.z(), y = from.y();
        int bottom = Slabs.landMinY(slab), landed = 0;
        netzach = slab == AbyssMap.NETZACH;
        double[] at = walkOff(slab, from, y);
        x = at[0];
        z = at[1];
        for (int steps = 0; y > bottom && steps < 5000; steps++) {
            double reach = glide * STEP, bx = x, bz = z, best = -1;
            List<AbyssMap.Island> near = MAP.islands(slab, x - reach - 2, z - reach - 2, x + reach + 2, z + reach + 2, y - LOOK, y + 2);
            for (int k = 0; k <= (reach > 0 ? 48 : 0); k++) {
                double a = k * Math.PI / 8, d = k == 0 ? 0 : reach * (1 + (k - 1) / 16) / 3.0;
                double cx = x + Math.cos(a) * d, cz = z + Math.sin(a) * d, open = open(near, cx, cz, y);
                if (open > best) {
                    best = open;
                    bx = cx;
                    bz = cz;
                }
            }
            x = bx;
            z = bz;
            if (best >= STEP) {
                y -= STEP;
                continue;
            }
            // Land, then walk off the best edge of that island.
            AbyssMap.Island on = null;
            double top = Double.NEGATIVE_INFINITY;
            for (AbyssMap.Island i : near) {
                int[] c = AbyssMap.column(i, x, z);
                if (c != null && c[0] <= y + 1 && c[0] > top) {
                    top = c[0];
                    on = i;
                }
            }
            int mat = slab == AbyssMap.NETZACH ? matUnder(near, x, z, y) : Integer.MIN_VALUE;
            if (mat > top) {
                // Down on a mat of vine: walk to the nearest gap in it and drop through.
                landed++;
                onMats++;
                y = mat;
                double[] gap = gap(near, x, z, y);
                x = gap[0];
                z = gap[1];
                y -= MAT + 1;
                continue;
            }
            if (on == null) {
                y -= STEP;
                continue;
            }
            landed++;
            y = top;
            at = walkOff(slab, on, y);
            x = at[0];
            z = at[1];
        }
        return landed;
    }

    /** The open drop below a column, up to LOOK; 0 if the faller would be inside land there. */
    private static double open(List<AbyssMap.Island> near, double x, double z, double y) {
        double drop = LOOK;
        for (AbyssMap.Island i : near) {
            int[] c = AbyssMap.column(i, x, z);
            if (c == null) continue;
            if (c[1] <= y && c[0] >= y - 1) return 0;
            if (c[0] < y) drop = Math.min(drop, y - c[0]);
        }
        if (netzach) for (int n = 1; n <= MATS; n++) {
            int m = matY(near, n, x, z);
            if (m == Integer.MIN_VALUE) continue;
            if (m <= y && m >= y - MAT) return 0;
            if (m < y) drop = Math.min(drop, y - m);
        }
        return drop;
    }

    // A copy of AbyssGenerator.mats: six mats of vine through Netzach, four thick, with gaps where the noise is high, and none just over an island.
    private static final int MATS = 6, MAT = 4;
    private static boolean netzach;
    private static int onMats;

    /** The top of mat n over this column, or MIN_VALUE where it has a gap. */
    private static int matY(List<AbyssMap.Island> near, int n, double fx, double fz) {
        long x = (long) Math.floor(fx), z = (long) Math.floor(fz);
        if (AbyssMap.noise(MAP.seed() + 700 + n, x / 34.0, z / 34.0) > 0.74) return Integer.MIN_VALUE;
        double apart = Slabs.floorDepth(AbyssMap.NETZACH) / (MATS + 1.0);
        int y = Slabs.LAND_MAX_Y - (int) (apart * n - 26 * AbyssMap.noise(MAP.seed() + 710 + n, x / 60.0, z / 60.0) - 5 * AbyssMap.noise(MAP.seed() + 720 + n, x / 11.0, z / 11.0));
        for (AbyssMap.Island i : near) {
            if (Math.abs(i.y() - y) > 70) continue;
            int[] c = AbyssMap.column(i, x + 0.5, z + 0.5);
            if (c != null && y > c[1] - 2 && y < c[0] + 34) return Integer.MIN_VALUE;
        }
        return y;
    }

    /** The highest mat top at or just under the faller, or MIN_VALUE. */
    private static int matUnder(List<AbyssMap.Island> near, double x, double z, double y) {
        int best = Integer.MIN_VALUE;
        for (int n = 1; n <= MATS; n++) {
            int m = matY(near, n, x, z);
            if (m != Integer.MIN_VALUE && m <= y + 1 && m > y - STEP - MAT) best = Math.max(best, m);
        }
        return best;
    }

    /** The nearest column, walking outwards, where nothing of the mat at height y lies under the faller. */
    private static double[] gap(List<AbyssMap.Island> near, double x, double z, double y) {
        for (int r = 1; r < 400; r++)
            for (int k = 0; k < 8 * r; k++) {
                double a = k * Math.PI / (4 * r), cx = x + Math.cos(a) * r, cz = z + Math.sin(a) * r;
                if (matUnder(MAP.islands(AbyssMap.NETZACH, cx - 2, cz - 2, cx + 2, cz + 2, y - 80, y + 80), cx, cz, y) == Integer.MIN_VALUE) return new double[] {cx, cz};
            }
        return new double[] {x, z};
    }

    /** Walks from an island's middle to the point just past its rim with the longest open drop. */
    private static double[] walkOff(int slab, AbyssMap.Island i, double y) {
        double reach = i.r() * 1.3 + 3, bx = i.x(), bz = i.z(), best = -1;
        List<AbyssMap.Island> near = MAP.islands(slab, i.x() - reach - 2, i.z() - reach - 2, i.x() + reach + 2, i.z() + reach + 2, y - LOOK, y + 2);
        for (int k = 0; k < 24; k++) {
            double a = k * Math.PI / 12, dx = Math.cos(a), dz = Math.sin(a);
            // Out along this line to the first column with no land of this island.
            double d = 0;
            while (d < reach && AbyssMap.column(i, i.x() + dx * d, i.z() + dz * d) != null) d++;
            double cx = i.x() + dx * (d + 1), cz = i.z() + dz * (d + 1), open = open(near, cx, cz, y);
            if (open > best) {
                best = open;
                bx = cx;
                bz = cz;
            }
        }
        return new double[] {bx, bz};
    }
}
