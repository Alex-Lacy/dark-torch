package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class KeterCourseTest {
    /** Each of the three is somewhere within a sensible flight, and nearly every start has a course that goes somewhere. */
    @Test
    void thereIsACourse() {
        AbyssMap map = new AbyssMap(7);
        Map<String, Integer> found = new TreeMap<>();
        int none = 0;
        double way = 0, down = 0;
        for (AbyssMap.Island i : map.islands(AbyssMap.KETER, -4000, -4000, 4000, 4000, Slabs.MIN_Y, Slabs.MAX_Y)) {
            if (i.find() < 0) continue;
            String name = Finds.ALL.get(i.find()).name();
            if (!List.of("keter_ring_made_whole", "keter_pool_remembers", "keter_run").contains(name)) continue;
            found.merge(name, 1, Integer::sum);
            if (!name.equals("keter_run")) continue;
            Spots.Spot s = Spots.of(i).getFirst();
            List<double[]> marks = KeterCourse.of(map, s);
            if (marks.size() < 3) none++;
            double[] at = {s.x(), s.y() + 1, s.z()};
            for (double[] m : marks) {
                way += AbyssMap.hypot(m[0] - at[0], m[2] - at[2]);
                down += at[1] - m[1];
                at = m;
            }
        }
        int runs = found.getOrDefault("keter_run", 0);
        System.out.println(found + ", starts with no course " + none + ", mean length " + way / runs + ", mean way down " + down / runs);
        assertTrue(found.size() == 3 && none * 10 <= runs, "a race with nowhere to run to");
    }

    /** Every place a course goes to has a shard standing on it, on land, and nothing else has. */
    @Test
    void shardsStandOnEveryCourse() {
        AbyssMap map = new AbyssMap(7);
        java.util.Set<Long> gone = new java.util.HashSet<>();
        for (AbyssMap.Island i : map.islands(AbyssMap.KETER, -2000, -2000, 2000, 2000, Slabs.MIN_Y, Slabs.MAX_Y)) {
            if (i.find() < 0 || !Finds.ALL.get(i.find()).name().equals("keter_run")) continue;
            List<double[]> marks = KeterCourse.of(map, Spots.of(i).getFirst());
            if (marks.size() >= 3) for (double[] m : marks) for (AbyssMap.Island o : map.islands(AbyssMap.KETER, m[0], m[2], m[0], m[2], m[1] - 3, m[1] + 3)) if (o.x() == m[0] && o.z() == m[2]) gone.add(o.hash());
        }
        int marked = 0, all = 0;
        for (AbyssMap.Island i : map.islands(AbyssMap.KETER, -900, -900, 900, 900, Slabs.MIN_Y, Slabs.MAX_Y)) {
            all++;
            boolean is = KeterCourse.marked(map, i);
            assertTrue(is == gone.contains(i.hash()), "a shard where there's no race, or a race with no shard");
            if (!is) continue;
            marked++;
            double[] at = KeterCourse.shard(i);
            int[] c = AbyssMap.column(i, at[0], at[2]);
            assertTrue(c != null && c[0] == (int) at[1] && AbyssMap.hypot(at[0] - i.x(), at[2] - i.z()) < 2.5, "it stands on nothing");
        }
        System.out.println("shards " + marked + " on " + all + " islands");
        assertTrue(marked > 0, "no shards at all");
    }
}
