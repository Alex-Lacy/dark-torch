package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SlabsTest {
    @Test
    void everySlabHasItsOwnCell() {
        Set<Long> cells = new HashSet<>();
        for (int k = 0; k < Slabs.COUNT; k++) {
            assertTrue(cells.add((long) Slabs.cellX(k) << 32 | (Slabs.cellZ(k) & 0xffffffffL)), "slab " + k + " shares a cell");
            assertEquals(k, Slabs.slabAt(Slabs.realX(k, 0), Slabs.realZ(k, 0)));
        }
        assertEquals(0, Slabs.cellX(0));
        assertEquals(0, Slabs.cellZ(0));
    }

    @Test
    void realAndVirtualRoundTrip() {
        Random r = new Random(20261219L);
        for (int i = 0; i < 100_000; i++) {
            int slab = r.nextInt(Slabs.COUNT);
            long vx = r.nextInt(Slabs.SPACING) - Slabs.SPACING / 2, vz = r.nextInt(Slabs.SPACING) - Slabs.SPACING / 2;
            long x = Slabs.realX(slab, vx), z = Slabs.realZ(slab, vz);
            assertEquals(slab, Slabs.slabAt(x, z));
            assertEquals(vx, Slabs.virtualX(x));
            assertEquals(vz, Slabs.virtualZ(z));
        }
    }

    @Test
    void depthIsContinuousAcrossCrossings() {
        for (int slab = 0; slab < Slabs.COUNT - 1; slab++) {
            double y = Slabs.downAt(slab) - 0.5;
            assertTrue(Slabs.crossesDown(slab, y));
            double landed = y + Slabs.period(slab);
            assertEquals(Slabs.depth(slab, y), Slabs.depth(slab + 1, landed));
            // Landing doesn't bounce straight back up, and the way up lands where it doesn't fall straight back.
            assertFalse(Slabs.crossesUp(slab + 1, landed));
            double up = Slabs.UP_AT + 0.5;
            assertTrue(Slabs.crossesUp(slab + 1, up));
            assertFalse(Slabs.crossesDown(slab, up - Slabs.period(slab)));
        }
        assertFalse(Slabs.crossesUp(0, Slabs.MAX_Y));
        assertFalse(Slabs.crossesDown(Slabs.COUNT - 1, Slabs.MIN_Y));
    }

    @Test
    void landStaysOutOfTheVeils() {
        // No depth that holds land in one slab is land in the next: nothing is drawn twice.
        for (int y = Slabs.landMinY(3); y <= Slabs.LAND_MAX_Y; y++) {
            long d = Slabs.depth(3, y);
            double inNext = Slabs.yAt(4, d), inPrev = Slabs.yAt(2, d);
            assertTrue(inNext > Slabs.LAND_MAX_Y || inNext < Slabs.landMinY(4));
            assertTrue(inPrev > Slabs.LAND_MAX_Y || inPrev < Slabs.landMinY(2));
        }
    }

    @Test
    void theCloudIsTheSameEitherSideOfACrossing() {
        for (int slab = 0; slab < 5; slab++) {
            for (double off = -0.9; off <= 200; off += 3.7) {
                double above = Slabs.downAt(slab) + off, below = above + Slabs.period(slab);
                assertEquals(Slabs.cloud(slab, above), Slabs.cloud(slab + 1, below), 1e-6);
            }
            assertTrue(Slabs.inCore(slab, Slabs.downAt(slab) + 0.5));
            assertTrue(Slabs.inCore(slab + 1, Slabs.UP_AT + 0.5), "hovering at the way back up is in the core too");
            assertEquals(0f, Slabs.cloud(slab, Slabs.landMinY(slab)), 1e-6);
            assertEquals(0f, Slabs.cloud(slab + 1, Slabs.LAND_MAX_Y), 1e-6);
        }
        assertEquals(0f, Slabs.cloud(0, Slabs.MAX_Y - 10), 1e-6);
    }
}
