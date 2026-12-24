package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MoonTest {
    /** How much of a block of moonstone is there in the quiet middle of a phase. */
    private static double share(int phase, int lies, int cycle) {
        long time = (long) cycle * Moon.CYCLE + phase * Moon.PHASE + 1500;
        int n = 0, all = 0;
        for (int x = 0; x < 160; x += 3) for (int z = 0; z < 160; z += 3) for (int y = 1600; y < 1624; y += 2) {
            all++;
            if (Moon.moonstone(x, y, z, lies, time).solid()) n++;
        }
        return n / (double) all;
    }

    @Test
    void theGroundGoesByDegreesAndComesBack() {
        double[] most = {1, 0.93, 0.68, 0.38, 0.15}, least = {1, 0.75, 0.42, 0.14, 0.02};
        for (int phase = 0; phase < 8; phase++) {
            int k = phase <= 4 ? phase : 8 - phase;
            double s = share(phase, Moon.BODY, 3);
            System.out.println("phase " + phase + ": rim " + share(phase, Moon.RIM, 3) + " body " + s + " knot " + share(phase, Moon.KNOT, 3));
            assertTrue(s <= most[k] && s >= least[k], "phase " + phase + ": " + s);
        }
        assertTrue(share(3, Moon.KNOT, 3) > 0.6 && share(4, Moon.KNOT, 3) > 0.25);
    }

    @Test
    void oneStoneOrTheOtherIsAlwaysThere() {
        for (long time = 0; time < Moon.CYCLE; time += 97)
            for (int k = 0; k < 40; k++) {
                int x = k * 13 - 200, y = 1500 + k * 3, z = k * 29 - 400;
                assertTrue(Moon.moonstone(x, y, z, Moon.BODY, time).solid() != Moon.shadowstone(x, y, z, Moon.BODY, time).solid());
            }
    }


    /** Nothing goes without having been about to for twenty seconds, and nothing changes outside the moments the client is told to look again. */
    @Test
    void nothingGoesWithoutWarning() {
        for (int k = 0; k < 60; k++) {
            int x = k * 17 - 500, y = 1580 + k % 40, z = k * 31 - 900, warned = 0;
            Moon.State was = Moon.moonstone(x, y, z, Moon.BODY, 0);
            for (long time = 1; time < Moon.CYCLE * 2L; time++) {
                Moon.State is = Moon.moonstone(x, y, z, Moon.BODY, time);
                if (is != was) {
                    if (was == Moon.State.SOLID) assertEquals(Moon.State.GOING, is);
                    if (was == Moon.State.GOING) {
                        assertEquals(Moon.State.GONE, is);
                        assertEquals(Moon.TURNING, warned);
                    }
                    assertTrue(Moon.moments(time, Math.floorDiv(x, Moon.COUNTRY), Math.floorDiv(z, Moon.COUNTRY)).contains((int) (time % Moon.PHASE)), "changed at " + time % Moon.PHASE);
                    warned = 0;
                }
                warned++;
                was = is;
            }
        }
    }

    @Test
    void theCracksAreNeverTheSameTwice() {
        int same = 0, all = 0;
        for (int x = 0; x < 100; x += 2) for (int z = 0; z < 100; z += 2) {
            all++;
            if (Moon.moonstone(x, 1600, z, Moon.BODY, 2L * Moon.PHASE + 1500).solid() == Moon.moonstone(x, 1600, z, Moon.BODY, Moon.CYCLE + 2L * Moon.PHASE + 1500).solid()) same++;
        }
        assertTrue(same < all * 0.75, same + " of " + all);
    }

    @Test
    void aSectionIsDrawnQuickly() {
        long was = System.nanoTime();
        for (int k = 0; k < 400; k++) Moon.moonstone(k * 16, 1600, 77, Moon.BODY, 9L * Moon.CYCLE + 3L * Moon.PHASE);
        System.out.println("a section takes " + (System.nanoTime() - was) / 400 / 1000 + " microseconds");
    }

    /** A vault's two doors are open together at the halves and at no other time, and never both shut on whoever's between them for long. */
    @Test
    void vaultsOpenAtTheHalf() {
        for (int phase = 0; phase < 8; phase++) {
            long now = (long) phase * Moon.PHASE + 100;
            boolean open = !Moon.door(40, -70, now).solid() && !Moon.pit(40, -70, now).solid();
            assertEquals(phase == 2 || phase == 6, open, "phase " + phase);
        }
    }
}
