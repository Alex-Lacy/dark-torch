package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StackedStonesTest {
    /** Two stacked stones are on every floor from Binah to Malkuth, and about as rare beside any other one kind of small thing there as Balance has them. */
    @Test
    void theyAreRareAndThere() {
        for (int slab = AbyssMap.KETER; slab < AbyssMap.PARADISE; slab++) {
            if (slab < AbyssMap.BINAH) assertTrue(Finds.stacked(slab) < 0, "too high up");
            // The Fall has no small finds of any kind.
            else if (slab <= AbyssMap.YESOD || slab == AbyssMap.MALKUTH) assertTrue(Finds.stacked(slab) >= 0, "none on " + AbyssMap.floorKey(slab));
        }
        for (int slab : new int[] {AbyssMap.BINAH, AbyssMap.DAAT, AbyssMap.CHESED, AbyssMap.GEVURAH, AbyssMap.TIFERET, AbyssMap.NETZACH, AbyssMap.YESOD}) {
            int stones = 0, small = 0;
            java.util.Set<Integer> kinds = new java.util.HashSet<>();
            // Two floors have far less land than the rest.
            boolean bare = slab == AbyssMap.DAAT || slab == AbyssMap.YESOD;
            int far = bare ? 4500 : 2500;
            for (long seed = 1; seed <= (bare ? 4 : 1); seed++) for (AbyssMap.Island i : new AbyssMap(seed).islands(slab, -far, -far, far, far, Slabs.MIN_Y, Slabs.MAX_Y)) for (Spots.Spot s : Spots.of(i)) {
                if (s.find() == Finds.stacked(slab)) stones++;
                else if (Finds.ALL.get(s.find()).share() == 0 && Finds.ALL.get(s.find()).slab() == slab) {
                    small++;
                    kinds.add(s.find());
                }
            }
            double ordinary = (double) small / kinds.size();
            System.out.printf("%s: %d stacked stones, %d small finds of %d kinds, 1 to %.1f of a kind%n", AbyssMap.floorKey(slab), stones, small, kinds.size(), ordinary / stones);
            assertTrue(stones > 0 && ordinary > stones * Finds.seldom(slab) / 2.0 && ordinary < stones * Finds.seldom(slab) * 2, "not as rare as they should be");
        }
        int stones = 0, pieces = 0;
        for (long seed = 1; seed <= 4; seed++) for (Kingdom.Site s : new AbyssMap(seed).kingdom.pieces(-5000, -5000, 5000, 5000)) {
            pieces++;
            if (s.find() == Finds.stacked(AbyssMap.MALKUTH)) stones++;
        }
        System.out.println("malkuth: " + stones + " stacked stones of " + pieces);
        assertTrue(stones > pieces / 250.0 && stones < pieces / 55.0, "not as rare as they should be: " + stones + " of " + pieces);
        int rooms = 0;
        for (long h = 0; h < 400000; h++) if (HodFinds.in(HodMap.Section.STACKS, AbyssMap.mix(h, 1, 2, 3), h, 0, h / 7) == Finds.stacked(AbyssMap.HOD)) rooms++;
        System.out.println("hod: " + rooms + " of 400000 rooms");
        assertTrue(rooms > 110 && rooms < 220, rooms + " rooms");
    }
}
