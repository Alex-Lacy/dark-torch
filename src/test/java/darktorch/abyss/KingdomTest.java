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
            long temples = sites.stream().filter(s -> s.kind() == Kingdom.Kind.TEMPLE).count(), towns = sites.size() - temples;
            assertTrue(temples > 60 && temples < 220, temples + " temples");
            assertTrue(towns > 60 && towns < 280, towns + " towns");
        }
    }
}
