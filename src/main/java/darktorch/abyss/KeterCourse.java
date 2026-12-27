package darktorch.abyss;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Where Keter's Run goes. Only the map's own numbers, so that it can be asked of land that isn't there yet. */
final class KeterCourse {
    private KeterCourse() {}

    /** How many places a course touches, and how far apart they are. */
    private static final int MARKS = 5;
    private static final double LEAST = 50, MOST = 125;

    /** The places a course goes to from where it starts, x, y and z where the feet go: each on an islet, none far above the last, and always onward. The same every time. */
    static List<double[]> of(AbyssMap map, Spots.Spot s) {
        List<double[]> marks = of(map, s, LEAST, MOST, 0.2);
        // Where the land is thin it goes further, and may double back.
        return marks.size() >= 3 ? marks : of(map, s, 40, 170, -0.5);
    }

    /** No course goes further from its start than this. */
    private static final int REACH = MARKS * 170;

    /** Whether some course goes to an island. Starts are looked for once in every square of the floor, and kept with the map. */
    static boolean marked(AbyssMap map, AbyssMap.Island i) {
        if (i.slab() != AbyssMap.KETER || i.kind() != AbyssMap.Kind.ISLET || i.form().odd()) return false;
        long x = (long) Math.floor(i.x() / REACH), z = (long) Math.floor(i.z() / REACH);
        for (long cx = x - 1; cx <= x + 1; cx++) for (long cz = z - 1; cz <= z + 1; cz++) {
            long ax = cx, az = cz;
            if (map.courses.computeIfAbsent(AbyssMap.mix(map.seed(), cx, 341, cz), k -> from(map, ax, az)).contains(i.hash())) return true;
        }
        return false;
    }

    /** The islands that the courses starting in one square go to. */
    private static Set<Long> from(AbyssMap map, long cx, long cz) {
        Set<Long> all = new HashSet<>();
        for (AbyssMap.Island i : map.islands(AbyssMap.KETER, cx * REACH, cz * REACH, (cx + 1) * REACH, (cz + 1) * REACH, Slabs.MIN_Y, Slabs.MAX_Y)) {
            if (i.find() < 0 || !Finds.ALL.get(i.find()).name().equals("keter_run")) continue;
            List<double[]> marks = of(map, Spots.of(i).getFirst());
            // A start with less than three does nothing.
            if (marks.size() >= 3) for (double[] m : marks) for (AbyssMap.Island o : map.islands(AbyssMap.KETER, m[0] - 1, m[2] - 1, m[0] + 1, m[2] + 1, m[1] - 3, m[1] + 3)) if (o.x() == m[0] && o.z() == m[2]) all.add(o.hash());
        }
        return all;
    }

    /** Where on such an island its shard stands: a step off the middle, if there's level ground there. */
    static double[] shard(AbyssMap.Island i) {
        int y = AbyssMap.column(i, i.x(), i.z())[0], from = (int) (AbyssMap.unit(i.hash(), 342) * 4);
        for (int n = 0; n < 4; n++) {
            int way = from + n & 3;
            double x = i.x() + (way == 0 ? 2 : way == 1 ? -2 : 0), z = i.z() + (way == 2 ? 2 : way == 3 ? -2 : 0);
            int[] c = AbyssMap.column(i, x, z);
            if (c != null && Math.abs(c[0] - y) <= 1) return new double[] {x, c[0], z};
        }
        return new double[] {i.x(), y, i.z()};
    }

    private static List<double[]> of(AbyssMap map, Spots.Spot s, double nearest, double furthest, double onward) {
        List<double[]> marks = new ArrayList<>();
        double x = s.x(), y = s.y() + 1, z = s.z(), wayX = 0, wayZ = 0;
        for (int n = 0; n < MARKS; n++) {
            AbyssMap.Island best = null;
            double least = Double.MAX_VALUE;
            for (AbyssMap.Island i : map.islands(AbyssMap.KETER, x - furthest, z - furthest, x + furthest, z + furthest, y - 45, y + 8)) {
                double dx = i.x() - x, dz = i.z() - z, d = AbyssMap.hypot(dx, dz);
                if (i.kind() != AbyssMap.Kind.ISLET || i.form().odd() || d < nearest || d > furthest || AbyssMap.column(i, i.x(), i.z()) == null || AbyssMap.column(i, i.x(), i.z())[0] > y + 4) continue;
                if (n > 0 && (dx * wayX + dz * wayZ) / d < onward) continue;
                double score = AbyssMap.unit(AbyssMap.mix(s.hash(), n, 340, i.hash()), 0) * 60 + Math.abs(i.y() - y + 14);
                if (score >= least || !open(map, i)) continue;
                least = score;
                best = i;
            }
            if (best == null) break;
            double d = AbyssMap.hypot(best.x() - x, best.z() - z);
            wayX = (best.x() - x) / d;
            wayZ = (best.z() - z) / d;
            x = best.x();
            y = AbyssMap.column(best, x, best.z())[0] + 1;
            z = best.z();
            marks.add(new double[] {x, y, z});
        }
        return marks;
    }

    /** Whether there's nothing over the middle of an island, or grown into it: some of them touch. */
    private static boolean open(AbyssMap map, AbyssMap.Island i) {
        int y = AbyssMap.column(i, i.x(), i.z())[0];
        for (AbyssMap.Island o : map.islands(AbyssMap.KETER, i.x() - 4, i.z() - 4, i.x() + 4, i.z() + 4, y - 4, y + 40)) {
            if (o.hash() == i.hash()) continue;
            for (int k = 0; k < 5; k++) {
                int[] c = AbyssMap.column(o, i.x() + (k == 1 ? 4 : k == 2 ? -4 : 0), i.z() + (k == 3 ? 4 : k == 4 ? -4 : 0));
                if (c != null && c[0] > y && c[1] < y + 30) return false;
            }
        }
        return true;
    }
}
