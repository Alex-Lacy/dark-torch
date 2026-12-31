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

    /** Islands and vents are remembered once worked out: what is remembered is what working them out afresh gives. */
    @Test
    void rememberedIslandsAreTheSameAsFreshOnes() {
        for (int slab = 0; slab < AbyssMap.FLOORS; slab++) {
            List<AbyssMap.Island> first = all(MAP, slab, 400), fresh = all(new AbyssMap(AbyssMap.abyssSeed(1)), slab, 400);
            assertEquals(fresh, first, "floor " + slab);
            assertEquals(first, all(MAP, slab, 400), "floor " + slab + ", asked again");
            for (AbyssMap.Island i : first) assertEquals(AbyssMap.fumaroles(i), AbyssMap.fumaroles(i));
        }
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
        // There's one landing for each Heart, and Hearts are a long way apart.
        found.put(AbyssMap.Kind.ROOTFALL, (int) all(MAP, AbyssMap.NETZACH, 2600).stream().filter(i -> i.kind() == AbyssMap.Kind.ROOTFALL).count());
        for (AbyssMap.Kind k : AbyssMap.Kind.values()) if (k != AbyssMap.Kind.ARRIVAL) assertTrue(found.getOrDefault(k, 0) >= 3, k + ": " + found.get(k));
    }

    /** AL, 28 December: Lift Ophanim "rarely in some of the widest gaps". One or two on a whole fall through the floor, not one in every gap. */
    @Test
    void wheelsHangInFewGaps() {
        int cells = 0, wheels = 0;
        for (int cx = -14; cx < 14; cx++) for (int cz = -14; cz < 14; cz++) for (int cy = Slabs.landMinY(AbyssMap.CHOKMAH) / 64; cy < Slabs.LAND_MAX_Y / 64; cy++) {
            cells++;
            if (WideGaps.in(MAP, cx, cy, cz) != null) wheels++;
        }
        System.out.println("Lift Ophanim: " + wheels + " in " + cells + " cubes");
        assertTrue(wheels > cells / 400 && wheels < cells / 40, wheels + " in " + cells);
    }

    /**
     * AL's rule: whoever steps off an island meets land within about 100 blocks, wherever they step off. Half of all falls are far shorter,
     * and what is over 150 is the clear air round a star or a Heart, or past the end of an island with an odd shape.
     */
    @Test
    void noFallIsLong() {
        for (int slab = 0; slab < AbyssMap.FLOORS; slab++) {
            if (slab == AbyssMap.DAAT || slab == AbyssMap.HOD || slab >= AbyssMap.YESOD) continue; // Whoever misses everything in Yesod comes round to the top of it again.
            List<Integer> falls = new java.util.ArrayList<>();
            int bottom = Slabs.landMinY(slab) + 150;
            // One place is all one country, so it takes a few worlds to see them all.
            for (int world = 1; world <= 3; world++) falls(new AbyssMap(AbyssMap.abyssSeed(world)), slab, bottom, falls);
            falls.sort(null);
            int n = falls.size();
            assertTrue(n > 1000, slab + ": only " + n + " falls");
            assertTrue(falls.get(n / 2) <= 60, slab + ": half the falls are over " + falls.get(n / 2));
            assertTrue(falls.get(n * 88 / 100) <= 105, slab + ": one fall in eight is over " + falls.get(n * 88 / 100));
            assertTrue(falls.get(n * 96 / 100) <= 150, slab + ": one fall in twenty-five is over " + falls.get(n * 96 / 100));
        }
    }

    private static void falls(AbyssMap map, int slab, int bottom, List<Integer> falls) {
        List<AbyssMap.Island> land = map.islands(slab, 900, 900, 1300, 1300, Slabs.MIN_Y, Slabs.MAX_Y);
        for (AbyssMap.Island from : land) {
            if (from.y() < bottom) continue;
            for (int turn = 0; turn < 12; turn++) {
                // Walk out from the middle until the ground ends.
                double dx = Math.cos(turn * Math.PI / 6), dz = Math.sin(turn * Math.PI / 6), x = from.x(), z = from.z();
                int y = (int) from.y();
                for (double d = 0; d < from.r() * 1.3 + 2; d++) {
                    int[] at = AbyssMap.column(from, from.x() + dx * d, from.z() + dz * d);
                    if (at == null) continue;
                    // Whoever steps off is a step past the last of the ground, not out where a round island would have ended.
                    y = at[0];
                    x = from.x() + dx * (d + 2.5);
                    z = from.z() + dz * (d + 2.5);
                }
                if (x < 900 || x > 1300 || z < 900 || z > 1300) continue;
                int next = slab == AbyssMap.BINAH ? AbyssMap.SEA_Y : Slabs.landMinY(slab);
                for (AbyssMap.Island i : land) {
                    int[] at = AbyssMap.column(i, x, z);
                    if (at != null && at[0] < y) next = Math.max(next, at[0]);
                }
                falls.add(y - next);
            }
        }
    }

    /** Regions of like islands leave less plain ground than there would be without them. */
    @Test
    void mostIslandsHaveSomethingOfTheirOwn() {
        for (int slab : new int[] {AbyssMap.CHESED, AbyssMap.GEVURAH}) assertTrue(plain(MAP, slab) < 0.62, slab + ": " + plain(MAP, slab));
        // Binah gave up most of its graveyards on 25 December (one island in 20, not one in 5), and the ground they stood on went back to night
        // until Binah's small finds come (abyss-findability-rule.md).
        assertTrue(plain(MAP, AbyssMap.BINAH) < 0.75, "Binah: " + plain(MAP, AbyssMap.BINAH));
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
            if (GravePlan.unmarked(i)) continue; // (Those have a plan of their own: someGraveyardsHaveNoStones.)
            yards++;
            var plots = GravePlan.plots(i);
            assertTrue(plots.size() >= 20, "Only " + plots.size() + " graves, layout " + GravePlan.layout(i) + " house " + GravePlan.mausoleum(i));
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
            // Just under it, before there's any other land in the way.
            int[] at = AbyssMap.column(i, i.x(), i.z());
            if (at == null || AbyssWeather.islands(MAP, i.x(), at[1] - 2, i.z(), 1).stream().anyMatch(o -> o != i && !o.equals(i) && AbyssWeather.oily(o) && AbyssMap.column(o, i.x(), i.z()) != null)) continue;
            double y = at[1] - 2;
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

    /** Da'at: about one island in nine a grove, three groves in ten with a tree that's there, both trees, and the middle the emptiest. */
    @Test
    void daatHasItsGrovesAndItsDepths() {
        int[] depth = new int[3];
        int n = 0, groves = 0, borrowed = 0;
        java.util.Map<Integer, Integer> real = new java.util.TreeMap<>();
        for (AbyssMap.Island i : all(MAP, AbyssMap.DAAT, 6000)) {
            n++;
            depth[Math.clamp((int) ((Slabs.LAND_MAX_Y - i.y()) / 200), 0, 2)]++;
            if (i.kind() == AbyssMap.Kind.BORROWED) {
                borrowed++;
                assertTrue(i.country() != null && i.find() < 0 && i.r() <= 18, "a borrowed island with a find or too big: " + i);
            }
            assertTrue(i.find() < 0 || Finds.ALL.get(i.find()).slab() == AbyssMap.DAAT, "another floor's find in Da'at: " + i);
            if (i.kind() == AbyssMap.Kind.DOUBT_GROVE) groves++;
            if (AbyssMap.tree(i) > 0) real.merge(AbyssMap.tree(i), 1, Integer::sum);
        }
        System.out.println("Da'at in 12,000 across: " + n + " islands, " + java.util.Arrays.toString(depth) + " by depth, " + groves + " groves, " + borrowed + " borrowed, " + real);
        assertTrue(groves > n * 0.09 && groves < n * 0.16, groves + " groves of " + n);
        assertTrue(real.size() == 2, "only " + real);
        assertTrue(depth[1] < depth[0] && depth[1] < depth[2], "the middle isn't the emptiest: " + java.util.Arrays.toString(depth));
    }

    /** Whatever drifts by, no storm is ever over the middle of a standing one, and there's always one all the way round it. */
    @Test
    void aStandingStormHasACalmEye() {
        AbyssMap map = new AbyssMap(20251225);
        int c = AbyssMap.CHESED, found = 0;
        List<AbyssMap.Island> eyes = map.islands(c, -5000, -5000, 5000, 5000, Slabs.MIN_Y, Slabs.MAX_Y).stream().filter(i -> i.find() == Finds.STORMS_EYE).toList();
        for (AbyssMap.Island i : eyes) {
            // Two that stand side by side reach into each other.
            if (Math.max(Math.abs(i.x()), Math.abs(i.z())) > 4700 || eyes.stream().anyMatch(o -> o != i && Math.hypot(o.x() - i.x(), o.z() - i.z()) < 300)) continue;
            found++;
            for (double t = 0; t < 400_000; t += 9_000) {
                double time = t;
                for (double q = 0; q <= i.r(); q += i.r() / 3) {
                    double x = i.x() + q, y = i.y() + 2, z = i.z();
                    assertTrue(map.storms(c, time, x, y, z, 1).stream().noneMatch(s -> s.over(x, y, z)), "a storm over the eye at " + time);
                }
                for (int k = 0; k < 8; k++) {
                    double a = k * Math.PI / 4, x = i.x() + Math.cos(a) * (i.r() + 40), y = i.y() + 2, z = i.z() + Math.sin(a) * (i.r() + 40);
                    assertTrue(map.storms(c, time, x, y, z, 1).stream().anyMatch(s -> s.over(x, y, z)), "a gap in the storm at " + time);
                }
            }
        }
        assertTrue(found > 0, "no storm's eye in ten thousand blocks");
    }

    /** A Warden's fall quiets its own graveyard and about seventeen round it, none further than 250 blocks off in any direction. */
    @Test
    void aFallenWardenQuietsTheCountryRoundIt() {
        int yards = 0, quiet = 0;
        for (AbyssMap.Island i : all(MAP, AbyssMap.BINAH, 600)) {
            if (i.kind() != AbyssMap.Kind.GRAVEYARD) continue;
            List<AbyssMap.Island> round = GravePlan.quieted(MAP, i);
            assertTrue(round.contains(i), "its own is left out");
            for (AbyssMap.Island q : round) {
                assertEquals(AbyssMap.Kind.GRAVEYARD, q.kind());
                assertTrue(Math.sqrt(Math.pow(q.x() - i.x(), 2) + Math.pow(q.y() - i.y(), 2) + Math.pow(q.z() - i.z(), 2)) <= GravePlan.QUIETS);
            }
            yards++;
            quiet += round.size() - 1;
        }
        double each = (double) quiet / yards;
        System.out.println("A Warden quiets " + each + " other graveyards");
        assertTrue(each > 8 && each < 28, "it quiets " + each);
    }

    /** About one graveyard in eight has no stones, twelve graves and nobody at them; and in one of the others in three somebody has covered a stone. */
    @Test
    void someGraveyardsHaveNoStones() {
        int yards = 0, bare = 0, covered = 0;
        for (AbyssMap.Island i : all(MAP, AbyssMap.BINAH, 1000)) {
            if (i.kind() != AbyssMap.Kind.GRAVEYARD) continue;
            yards++;
            if (GravePlan.covered(i) != null) covered++;
            if (!GravePlan.unmarked(i)) continue;
            bare++;
            List<GravePlan.Plot> plots = GravePlan.plots(i);
            assertEquals(12, plots.size());
            assertTrue(plots.stream().noneMatch(p -> p.open() || p.mourned()), "nobody is to know");
            assertTrue(!GravePlan.mausoleum(i) && GravePlan.covered(i) == null);
        }
        double b = (double) bare / yards, c = (double) covered / yards;
        System.out.println(yards + " graveyards, " + b + " with no stones, " + c + " with a covered one");
        assertTrue(b > 0.07 && b < 0.18 && c > 0.2 && c < 0.4, b + ", " + c);
    }
}
