package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.*;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The islands that are a little wrong: as many as they should be, every sort of them, no two alike in one view, and all of them land. */
class OddShapesTest {
    private static List<AbyssMap.Island> islands(long seed, int slab) {
        return new AbyssMap(seed).islands(slab, -600, -600, 600, 600, Slabs.MIN_Y, Slabs.MAX_Y);
    }

    @Test
    void asManyAsMeant() {
        for (int slab : new int[] {AbyssMap.KETER, AbyssMap.CHOKMAH}) {
            int all = 0, odd = 0;
            Map<AbyssMap.Form, Integer> each = new EnumMap<>(AbyssMap.Form.class);
            for (long seed : new long[] {1, 42, -7}) for (AbyssMap.Island i : islands(seed, slab)) {
                all++;
                if (!i.form().odd()) continue;
                odd++;
                each.merge(i.form(), 1, Integer::sum);
            }
            double share = odd / (double) all, meant = slab == AbyssMap.KETER ? 1 / 6.0 : 1 / 8.0;
            System.out.println("odd islands on slab " + slab + ": " + odd + " of " + all + " (" + share + ") " + each);
            assertEquals(meant, share, 0.025);
            assertEquals(12, each.size(), "every sort of them turns up: " + each);
        }
        for (AbyssMap.Island i : islands(1, AbyssMap.BINAH)) assertFalse(i.form().odd());
    }

    @Test
    void noTwoAlikeInOneView() {
        for (int slab : new int[] {AbyssMap.KETER, AbyssMap.CHOKMAH}) {
            List<AbyssMap.Island> odd = islands(42, slab).stream().filter(i -> i.form().odd()).toList();
            int close = 0;
            for (AbyssMap.Island a : odd) for (AbyssMap.Island b : odd) if (a != b && a.form() == b.form() && Math.sqrt(Math.pow(a.x() - b.x(), 2) + Math.pow(a.y() - b.y(), 2) + Math.pow(a.z() - b.z(), 2)) < 215) close++;
            assertEquals(0, close);
        }
    }

    @Test
    void allOfThemAreLand() {
        for (int slab : new int[] {AbyssMap.KETER, AbyssMap.CHOKMAH}) for (AbyssMap.Island i : islands(1, slab)) {
            if (!i.form().odd()) continue;
            int land = 0;
            double reach = i.r() * 1.3;
            for (double x = -reach; x < reach; x++) for (double z = -reach; z < reach; z++) {
                int[] c = AbyssMap.column(i, Math.floor(i.x() + x) + 0.5, Math.floor(i.z() + z) + 0.5);
                if (c == null) continue;
                land++;
                assertTrue(c[0] >= c[1], i.form() + " is upside down");
                assertTrue(c[0] < i.y() + 60 && c[1] > i.y() - 90, i.form() + " is out of reach: " + c[0] + " " + c[1] + " round " + i.y());
            }
            assertTrue(land > 60, i.form() + " has " + land + " columns of land");
        }
    }
}
