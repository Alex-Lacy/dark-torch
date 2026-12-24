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
    private static final AbyssMap MAP = new AbyssMap(AbyssMap.abyssSeed(1)), CLOSE = new AbyssMap(AbyssMap.abyssSeed(1), true);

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
        for (AbyssMap map : new AbyssMap[] {MAP, CLOSE}) for (int slab = 0; slab < AbyssMap.FLOORS; slab++)
            for (AbyssMap.Island i : all(map, slab, 200)) {
                double r = i.r();
                for (double[] at : new double[][] {{i.x() - r, i.z()}, {i.x() + r, i.z()}, {i.x(), i.z() - r}, {i.x(), i.z() + r}}) {
                    double x = Math.floor(at[0] / 16) * 16, z = Math.floor(at[1] / 16) * 16;
                    assertTrue(map.islands(slab, x, z, x + 15, z + 15, Slabs.MIN_Y, Slabs.MAX_Y).contains(i), "chunk " + x + ", " + z + " doesn't know of " + i);
                }
            }
    }

    @Test
    void landStaysClearOfTheVeils() {
        for (AbyssMap map : new AbyssMap[] {MAP, CLOSE}) for (int slab = 0; slab < AbyssMap.FLOORS; slab++)
            for (AbyssMap.Island i : all(map, slab, 600)) {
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

    /** The closer rows: more to land on, and less of it plain. */
    @Test
    void closeIslandsAreMoreAndLessPlain() {
        for (int slab : new int[] {AbyssMap.KETER, AbyssMap.CHOKMAH, AbyssMap.BINAH, AbyssMap.CHESED, AbyssMap.GEVURAH, AbyssMap.TIFERET}) {
            double more = (double) all(CLOSE, slab, 700).size() / all(MAP, slab, 700).size();
            assertTrue(more > 1.35 && more < 1.9, slab + ": " + more);
        }
        for (int slab : new int[] {AbyssMap.BINAH, AbyssMap.CHESED, AbyssMap.GEVURAH}) assertTrue(plain(CLOSE, slab) < plain(MAP, slab) * 0.75, slab + ": " + plain(CLOSE, slab) + " and was " + plain(MAP, slab));
    }

    private static double plain(AbyssMap map, int slab) {
        return all(map, slab, 700).stream().filter(i -> switch (i.kind()) { case NIGHT, TARN, LOAM, RAIN, SCORCHED -> true; default -> false; }).count() / (double) all(map, slab, 700).size();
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

    /** The Ferryman's two piers stand at one trunk, and the same trunk goes on down into Chesed. */
    @Test
    void theFerryAndTheHollowsFollowOneTrunk() {
        int seen = 0;
        for (long seed : new long[] {1, 2, 3})
            for (int x = -2000; x <= 2000; x += 1000)
                for (int z = -2000; z <= 2000; z += 1000) {
                    AbyssMap map = new AbyssMap(AbyssMap.abyssSeed(seed));
                    AbyssMap.Trunk sea = map.trunk(AbyssMap.BINAH, AbyssMap.SEA_Y, x, z, 6000);
                    if (sea == null) continue;
                    seen++;
                    AbyssMap.Trunk rock = map.trunk(AbyssMap.DAAT, Slabs.LAND_MAX_Y - 14, sea.x(), sea.z(), 6000);
                    assertEquals(sea.hash(), rock.hash());
                    AbyssMap.Trunk foot = map.trunk(AbyssMap.DAAT, Slabs.landMinY(AbyssMap.DAAT) + 2, rock.x(), rock.z(), 6000);
                    AbyssMap.Trunk below = map.trunk(AbyssMap.CHESED, Slabs.ARRIVE_Y, foot.x(), foot.z(), 200);
                    assertEquals(foot.hash(), below.hash());
                }
        assertTrue(seen > 60, "Only " + seen + " landings within reach of 75 starts");
    }

    /** Hot ground always bubbles before it goes off, and goes off no oftener than it should. */
    @Test
    void nothingGoesOffWithoutWarning() {
        int vents = 0, spits = 0;
        for (AbyssMap.Island i : all(MAP, AbyssMap.GEVURAH, 700)) {
            for (AbyssMap.Thermal t : MAP.thermals(AbyssMap.GEVURAH, i.x(), i.y(), i.z(), 40)) {
                if (!t.vent()) continue;
                vents++;
                warned(t::heat, 60, 80, 800, 1800 + 140);
            }
            for (AbyssMap.Fumarole f : AbyssMap.fumaroles(i)) {
                spits++;
                warned(f::heat, 30, 40, 160, 400 + 70);
            }
        }
        assertTrue(vents > 3, "Only " + vents + " vents");
        assertTrue(spits > 30, "Only " + spits + " fumaroles");
    }

    private static void warned(java.util.function.DoubleFunction<AbyssMap.Heat> heat, int warning, int jet, int least, int most) {
        AbyssMap.Heat was = heat.apply(0);
        int since = 0, last = -1, fired = 0;
        for (int time = 1; time < 12000; time++) {
            AbyssMap.Heat is = heat.apply(time);
            since++;
            if (is == was) continue;
            if (last >= 0) {
                if (is == AbyssMap.Heat.JET) {
                    assertEquals(AbyssMap.Heat.WARN, was);
                    assertEquals(warning, since, 1);
                    fired++;
                } else if (was == AbyssMap.Heat.JET) assertEquals(jet, since, 1);
                else assertTrue(since >= least - warning - jet - 2 && since <= most, "Rested " + since);
            }
            last = time;
            since = 0;
            was = is;
        }
        assertTrue(fired > 3, "Went off " + fired + " times in ten minutes");
    }

    /** About one weeping island in four weeps oil, all of it at once, and none of it while a storm's over the island. */
    @Test
    void oilStopsForStorms() {
        int oily = 0, weeping = 0, fell = 0, stopped = 0;
        for (AbyssMap.Island i : all(MAP, AbyssMap.CHESED, 1500)) {
            if (i.kind() != AbyssMap.Kind.RAIN && i.kind() != AbyssMap.Kind.THUNDER) continue;
            weeping++;
            if (!AbyssWeather.oily(i)) continue;
            oily++;
            double y = i.y() - 60;
            for (double time = 0; time < 40000; time += 4000) {
                boolean storm = AbyssWeather.dry(i, MAP.storms(AbyssMap.CHESED, time, i.x(), y, i.z(), 90));
                AbyssWeather.Rain rain = AbyssWeather.on(MAP, time, i.x(), y, i.z());
                if (storm) assertTrue(rain != AbyssWeather.Rain.OIL, "Oil under a storm");
                if (storm) stopped++;
                else if (rain == AbyssWeather.Rain.OIL) fell++;
            }
        }
        double share = oily / (double) weeping;
        assertTrue(share > 0.17 && share < 0.33, "Oil on " + share + " of " + weeping + " weeping islands");
        assertTrue(fell > 20 && stopped > 0, "Oil fell " + fell + " times and stopped " + stopped);
    }
}
