package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.assertTrue;

import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.AbyssMap.Kind;
import java.util.List;
import org.junit.jupiter.api.Test;

class SpotsTest {
    /** Small things stand off the middle on level land of their own, clear of each other, and enough of them have company. */
    @Test
    void thingsFindRoom() {
        for (int slab : new int[] {AbyssMap.KETER, AbyssMap.CHOKMAH, AbyssMap.BINAH, AbyssMap.CHESED, AbyssMap.GEVURAH, AbyssMap.TIFERET, AbyssMap.NETZACH, AbyssMap.YESOD}) {
            int islands = 0, finds = 0, inMiddle = 0, company = 0, shelves = 0, shelved = 0;
            for (Island i : new AbyssMap(7).islands(slab, -2500, -2500, 2500, 2500, Slabs.MIN_Y, Slabs.MAX_Y)) {
                islands++;
                List<Spots.Spot> all = Spots.of(i);
                if (i.kind() == Kind.STACKS) {
                    shelves++;
                    if (!all.isEmpty()) shelved++;
                }
                if (i.find() >= 0) {
                    assertTrue(!all.isEmpty() && all.getFirst().find() == i.find(), "an island with nothing on it that says it has something");
                    finds++;
                    if (all.size() > 1) company++;
                    if (!Finds.adrift(i.find()) && all.getFirst().to(i.x(), i.z()) < i.r() * 0.25) inMiddle++;
                }
                // Some float with no land at all, and by themselves.
                if (i.find() >= 0 && Finds.adrift(i.find())) {
                    assertTrue(all.size() == 1 && AbyssMap.column(i, i.x(), i.z()) == null, "a floating find with land under it");
                    continue;
                }
                for (int a = 0; a < all.size(); a++) {
                    Spots.Spot s = all.get(a);
                    int[] c = AbyssMap.column(i, s.x(), s.z());
                    assertTrue(c != null && c[0] == s.y(), "the land isn't where it stands");
                    for (int b = 0; b < a; b++) assertTrue(all.get(b).to(s.x(), s.z()) >= s.level() + all.get(b).level(), "two on top of each other");
                }
            }
            System.out.println(AbyssMap.floorKey(slab) + ": islands " + islands + ", with finds " + finds + ", in the middle " + inMiddle + ", with company " + company + ", shelves " + shelved + " of " + shelves);
            assertTrue(finds > islands * 0.04 && inMiddle < finds * 0.2 && company > finds * 0.4, "they don't stand as they should");
        }
    }
}
