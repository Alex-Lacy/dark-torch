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
 * (vine mats in Netzach) rests on them.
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
                for (int t = 0; t < Math.min(30, tops.size()); t++) landings.add(fall(slab, tops.get(t * tops.size() / Math.min(30, tops.size())), glide));
                landings.sort(null);
                out.append(String.format(" glide %.1f: least %d, median %d, most %d;", glide, landings.getFirst(), landings.get(landings.size() / 2), landings.getLast()));
            }
            System.out.println(out);
        }
    }

    /** How many times one faller is made to land between the top of the floor and the bottom. */
    private static int fall(int slab, AbyssMap.Island from, double glide) {
        double x = from.x(), z = from.z(), y = from.y();
        int bottom = Slabs.landMinY(slab), landed = 0;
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
        return drop;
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
