package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GardenTest {
    /** Its river parts into four that never meet again, all three lands are near the door, and there's always something else to come to. */
    @Test
    void theGardenIsWhole() {
        for (long seed : new long[] {1, 7, 424242}) {
            Garden g = new AbyssMap(seed).garden;
            int[] lands = new int[3];
            for (int x = -800; x <= 800; x += 10) for (int z = -800; z <= 800; z += 10) {
                lands[g.land(x, z).ordinal()]++;
                int top = g.top(x + 0.5, z + 0.5);
                assertTrue(top >= Garden.LEVEL - 5 && top < Garden.LEVEL + 40, "ground at " + top);
            }
            for (int n : lands) assertTrue(n > 1200, java.util.Arrays.toString(lands));
            for (int a = 0; a < 4; a++) for (double r = 300; r < 3000; r += 40) {
                double[] at = g.river(a, r);
                assertTrue(g.top(at[0], at[1]) < Garden.LEVEL - 1, "a head runs dry at " + r);
                for (int b = 0; b < a; b++) assertTrue(Math.hypot(at[0] - g.river(b, r)[0], at[1] - g.river(b, r)[1]) > 40, "two heads meet at " + r);
            }
            var counts = new java.util.TreeMap<String, Integer>();
            for (Garden.Site s : g.pieces(-1000, -1000, 1000, 1000)) counts.merge(Finds.ALL.get(s.find()).name(), 1, Integer::sum);
            for (Garden.Site s : g.places(-1800, -1800, 1800, 1800)) counts.merge(Finds.ALL.get(s.find()).name(), 1, Integer::sum);
            System.out.println("PARADISE " + java.util.Arrays.toString(lands) + " " + counts);
            for (Finds.Find f : Finds.ALL) if (f.slab() == AbyssMap.PARADISE) assertTrue(counts.containsKey(f.name()), "no " + f.name());
        }
    }
}
