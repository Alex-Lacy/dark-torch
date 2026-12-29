package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Malkuth's map: whatever the seed, the rivers must lead to the altars, and the land must be the same worked out from anywhere. */
class KingdomTest {
    private static final long[] SEEDS = {1, 42, -7, 0x5EEDL};

    /** Followed upstream, every river ends at its altar's edge, and none of it runs uphill. */
    @Test
    void riversLeadToAltars() {
        for (long seed : SEEDS) {
            Kingdom k = new AbyssMap(seed).kingdom;
            Kingdom.Altar a = k.altar(100, 100);
            for (int river = 0; river < 4; river++) {
                double last = 0;
                for (double along = 20; along < 1400; along += 10) {
                    double[] at = Kingdom.river(a, river, along);
                    double d = Math.hypot(at[0] - a.x(), at[1] - a.z());
                    assertTrue(d > last - 12, "river " + river + " turns back at " + along);
                    last = d;
                }
                double[] from = Kingdom.river(a, river, 20);
                assertTrue(Math.hypot(from[0] - a.x(), from[1] - a.z()) < 40);
            }
        }
    }

    /** Nothing sticks up into the last of the fall, or goes down through the bottom of the slab. */
    @Test
    void landKeepsToItsSlab() {
        for (long seed : SEEDS) {
            Kingdom k = new AbyssMap(seed).kingdom;
            for (int x = -3000; x < 3000; x += 37) for (int z = -3000; z < 3000; z += 41) {
                double top = k.top(x, z);
                assertTrue(top > Kingdom.BED + 20 && top < Slabs.LAND_MAX_Y - 200, "ground at " + top);
            }
        }
    }

    /** All four quarters lie round every altar. */
    @Test
    void fourQuartersRoundAnAltar() {
        for (long seed : SEEDS) {
            Kingdom k = new AbyssMap(seed).kingdom;
            Kingdom.Altar a = k.altar(100, 100);
            var found = java.util.EnumSet.noneOf(Kingdom.Quarter.class);
            for (int n = 0; n < 72; n++) found.add(k.ground(a.x() + 500 * Math.cos(n * Math.PI / 36), a.z() + 500 * Math.sin(n * Math.PI / 36)).quarter());
            assertEquals(Kingdom.Quarter.values().length, found.size());
        }
    }

    /** A place to be safe is never much more than a few minutes' walk off, on average. */
    @Test
    void templesAreNeitherRareNorCrowded() {
        for (long seed : SEEDS) {
            var sites = new AbyssMap(seed).kingdom.sites(-6000, -6000, 6000, 6000);
            long temples = sites.stream().filter(s -> s.kind() == Kingdom.Kind.TEMPLE).count(), towns = sites.stream().filter(s -> s.kind() == Kingdom.Kind.TOWN).count();
            assertTrue(temples > 60 && temples < 220, temples + " temples");
            assertTrue(towns > 60 && towns < 280, towns + " towns");
        }
    }

    /** Every quarter has its own pieces and buildings, and nothing stands in a pit, a river or the dead city. */
    @Test
    void theLandIsFull() {
        Kingdom k = new AbyssMap(7).kingdom;
        var counts = new java.util.TreeMap<String, Integer>();
        var all = new java.util.ArrayList<Kingdom.Site>(k.pieces(-9000, -9000, 9000, 9000));
        int pieces = all.size();
        all.addAll(k.sites(-9000, -9000, 9000, 9000));
        for (Kingdom.Site s : all) counts.merge(s.find() >= 0 ? Finds.ALL.get(s.find()).name() : s.kind().name(), 1, Integer::sum);
        int lesser = 0, great = 0, cities = 0;
        for (int ax = -2; ax <= 2; ax++) for (int az = -2; az <= 2; az++) {
            Kingdom.Altar a = k.altar(ax * Kingdom.ALTARS, az * Kingdom.ALTARS);
            Kingdom.Site city = k.city(a);
            if (city != null) cities++;
            for (Kingdom.Pit p : k.pits(a)) {
                if (p.great()) great++;
                else lesser++;
                for (Kingdom.Site s : all) assertTrue(Math.max(Math.abs(s.x() - p.x()), Math.abs(s.z() - p.z())) > p.half(), s + " is in " + p);
                if (city != null) assertTrue(Math.hypot(city.x() - p.x(), city.z() - p.z()) > p.half() + 60, city + " is on " + p);
            }
        }
        System.out.println("MALKUTH " + pieces + " pieces, " + (all.size() - pieces) + " places, pits " + lesser + " and " + great + ", cities " + cities + " " + counts);
        for (Finds.Find f : Finds.ALL) if (f.slab() == AbyssMap.MALKUTH && !f.name().endsWith("_stacked_stones")) assertTrue(counts.containsKey(f.name()), "no " + f.name());
        assertTrue(great >= 2 && lesser > great && cities >= 2, lesser + " pits, " + great + " great, " + cities + " cities");
    }
}
