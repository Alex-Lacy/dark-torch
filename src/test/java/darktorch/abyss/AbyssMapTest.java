package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AbyssMapTest {
    private static final AbyssMap MAP = new AbyssMap(AbyssMap.abyssSeed(1));

    private static List<AbyssMap.Island> all(AbyssMap map, int slab, int reach) {
        return map.islands(slab, -reach, -reach, reach, reach, Slabs.MIN_Y, Slabs.MAX_Y);
    }

    @Test
    void theSameSeedMakesTheSameLand() {
        AbyssMap again = new AbyssMap(AbyssMap.abyssSeed(1));
        assertEquals(new HashSet<>(all(MAP, 0, 300)), new HashSet<>(all(again, 0, 300)));
        assertEquals(new HashSet<>(all(MAP, 1, 300)), new HashSet<>(all(again, 1, 300)));
        assertFalse(new HashSet<>(all(MAP, 1, 300)).equals(new HashSet<>(all(new AbyssMap(AbyssMap.abyssSeed(2)), 1, 300))));
    }

    /** Each chunk asks only for the islands near it: none may be missing there that a wider look finds. */
    @Test
    void everyChunkSeesEveryIslandThatReachesIt() {
        for (int slab = 0; slab < AbyssMap.FLOORS; slab++)
            for (AbyssMap.Island i : all(MAP, slab, 200)) {
                double r = i.r();
                for (double[] at : new double[][] {{i.x() - r, i.z()}, {i.x() + r, i.z()}, {i.x(), i.z() - r}, {i.x(), i.z() + r}}) {
                    double x = Math.floor(at[0] / 16) * 16, z = Math.floor(at[1] / 16) * 16;
                    assertTrue(MAP.islands(slab, x, z, x + 15, z + 15, Slabs.MIN_Y, Slabs.MAX_Y).contains(i), "chunk " + x + ", " + z + " doesn't know of " + i);
                }
            }
    }

    @Test
    void landStaysClearOfTheVeils() {
        for (int slab = 0; slab < AbyssMap.FLOORS; slab++)
            for (AbyssMap.Island i : all(MAP, slab, 600)) {
                assertTrue(i.y() <= Slabs.LAND_MAX_Y, "too high: " + i);
                assertTrue(i.y() - i.thick() >= Slabs.landMinY(slab) - 40, "too low: " + i);
            }
    }

    @Test
    void everythingWorthFindingIsThereToBeFound() {
        Map<AbyssMap.Kind, Integer> found = new EnumMap<>(AbyssMap.Kind.class);
        for (int slab = 0; slab < AbyssMap.FLOORS; slab++) for (AbyssMap.Island i : all(MAP, slab, 700)) found.merge(i.kind(), 1, Integer::sum);
        assertEquals(1, found.get(AbyssMap.Kind.ARRIVAL));
        for (AbyssMap.Kind k : AbyssMap.Kind.values()) if (k != AbyssMap.Kind.ARRIVAL) assertTrue(found.getOrDefault(k, 0) >= 3, k + ": " + found.get(k));
    }

    @Test
    void noStarBurnsInsideAnIsland() {
        for (AbyssMap.Island i : all(MAP, AbyssMap.CHOKMAH, 300)) {
            AbyssMap.Star s = MAP.nearestStar(AbyssMap.CHOKMAH, i.x(), i.y() - i.thick() * 0.3, i.z(), i.r());
            assertTrue(s == null, "a star in " + i);
        }
    }

    @Test
    void aStarFlaresOncePerCycle() {
        for (AbyssMap.Star s : MAP.stars(AbyssMap.CHOKMAH, -400, 0, -400, 400, 1800, 400)) {
            int full = 0;
            boolean was = s.flare(0) >= 1;
            for (int t = 1; t <= s.cycle(); t++) {
                boolean now = s.flare(t) >= 1;
                if (now && !was) full++;
                was = now;
            }
            assertEquals(1, full, "flares of " + s);
        }
    }

    /** Someone climbing the bark can't see the next ledge, so there must not be one. */
    @Test
    void trunksRunStraightThroughTheVeil() {
        int seen = 0;
        double seam = Slabs.seamDepth(0);
        for (AbyssMap.Wood w : MAP.wood(-3000, -3000, 3000, 3000, seam - Slabs.CORE_HALF, seam + Slabs.CORE_HALF)) {
            if (w.tier() != AbyssMap.TRUNK || w.d1() <= seam - Slabs.CORE_HALF - 32 || w.d0() >= seam + Slabs.CORE_HALF + 32) continue;
            seen++;
            assertEquals(w.x0(), w.x1(), 1e-9);
            assertEquals(w.z0(), w.z1(), 1e-9);
            assertEquals(w.r0(), w.r1(), 1e-9);
        }
        assertTrue(seen > 0);
    }

    /** Every graveyard has graves to rob, one or more standing open, and no two on the same spot. */
    @Test
    void graveyardsAreLaidOut() {
        AbyssMap map = new AbyssMap(5);
        int yards = 0;
        for (AbyssMap.Island i : map.islands(AbyssMap.BINAH, -1500, -1500, 1500, 1500, Slabs.MIN_Y, Slabs.MAX_Y)) {
            if (i.kind() != AbyssMap.Kind.GRAVEYARD) continue;
            yards++;
            var plots = GravePlan.plots(i);
            assertTrue(plots.size() >= 20, "Only " + plots.size() + " graves");
            assertTrue(plots.stream().anyMatch(GravePlan.Plot::open), "No open grave");
            assertEquals(plots.size(), plots.stream().map(p -> p.dx() * 100 + p.dz()).distinct().count());
            assertTrue(plots.stream().allMatch(p -> Math.abs(p.dx()) < GravePlan.YARD - 1 && Math.abs(p.dz()) < GravePlan.YARD - 1), "A grave under the fence");
        }
        assertTrue(yards > 10, "Only " + yards + " graveyards");
    }
}
