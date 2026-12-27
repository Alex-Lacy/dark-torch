package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import org.junit.jupiter.api.Test;

/** The quicker web search finds exactly the webs that pairing every two islands did (perf/netzach-slow-land.md). */
class WebsTest {
    @Test
    void theQuickerSearchFindsTheSameWebs() {
        int found = 0;
        for (long seed : new long[] {1, 1234567}) {
            AbyssMap map = new AbyssMap(AbyssMap.abyssSeed(seed));
            double y0 = Slabs.landMinY(AbyssMap.NETZACH) - 40, y1 = Slabs.LAND_MAX_Y + 40;
            for (int place = 0; place < 3; place++)
                for (int cx = 0; cx < 6; cx++) for (int cz = 0; cz < 6; cz++) {
                    double vx = place * 5000 - 7000 + cx * 16, vz = place * 3000 + 900 + cz * 16;
                    var quick = new HashSet<>(Webs.over(map, vx, vz, vx + 15, vz + 15, y0, y1));
                    var slow = new HashSet<>(Webs.overEveryPair(map, vx, vz, vx + 15, vz + 15, y0, y1));
                    assertEquals(slow, quick, "the webs over " + vx + ", " + vz);
                    found += quick.size();
                }
        }
        if (found < 100) throw new AssertionError("too few webs to show anything: " + found);
    }
}
