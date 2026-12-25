package darktorch.abyss;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * For the floors thread: how many small finds and buildings a player flying level meets, per floor, and how many warded
 * graveyards Binah shows in an hour. "Met" is an island with one whose middle passes within 96 blocks sideways and 48 up or
 * down of the line flown. Ten lines of 2000 blocks at a quarter, half and three quarters of the way down each floor. An hour
 * is 18,000 blocks, a sprint of 5 blocks a second. This prints counts; it asserts nothing.
 */
class LevelFlightTest {
    private static final AbyssMap MAP = new AbyssMap(AbyssMap.abyssSeed(1));
    private static final int LINES = 10, LONG = 2000, SIDE = 96, UP = 48;

    @Test
    void levelFlights() {
        StringBuilder out = new StringBuilder("Met per 1000 blocks of level flight (finds / buildings):");
        for (int slab = AbyssMap.KETER; slab <= AbyssMap.PARADISE; slab++) {
            if (slab == AbyssMap.FALL || slab == 11) continue;
            int top = Slabs.LAND_MAX_Y, depth = Slabs.floorDepth(slab);
            out.append("\n floor ").append(slab).append(':');
            for (double down : new double[] {0.25, 0.5, 0.75}) {
                int y = (int) (top - depth * down), finds = 0, buildings = 0, islands = 0;
                Set<Long> seen = new HashSet<>();
                for (int line = 0; line < LINES; line++) {
                    double z = 400 + line * 700.0;
                    for (AbyssMap.Island i : MAP.islands(slab, 0, z - SIDE, LONG, z + SIDE, y - UP, y + UP)) {
                        if (Math.abs(i.z() - z) > SIDE || Math.abs(i.y() - y) > UP || i.x() < 0 || i.x() > LONG || !seen.add(i.hash())) continue;
                        islands++;
                        if (i.find() < 0 || slab == AbyssMap.DAAT && i.kind() != AbyssMap.Kind.FIND) continue;
                        if (Finds.ALL.get(i.find()).share() > 0) buildings++;
                        else finds++;
                    }
                }
                double per = 1000.0 / (LINES * LONG);
                out.append(String.format(" %d%% down %.1f / %.1f (%.0f islands);", (int) (down * 100), finds * per, buildings * per, islands * per));
            }
        }
        System.out.println(out);
        // Binah's warded graveyards, by the same flight at every depth from top to bottom.
        int warded = 0, yards = 0, flown = 0;
        Set<Long> seen = new HashSet<>();
        for (int y = Slabs.LAND_MAX_Y - 100; y > Slabs.landMinY(AbyssMap.BINAH); y -= 2 * UP)
            for (int line = 0; line < LINES; line++) {
                double z = 400 + line * 700.0;
                flown += LONG;
                for (AbyssMap.Island i : MAP.islands(AbyssMap.BINAH, 0, z - SIDE, LONG, z + SIDE, y - UP, y + UP)) {
                    if (i.kind() != AbyssMap.Kind.GRAVEYARD || Math.abs(i.z() - z) > SIDE || Math.abs(i.y() - y) > UP || i.x() < 0 || i.x() > LONG || !seen.add(i.hash())) continue;
                    yards++;
                    if (AbyssMap.unit(i.hash(), 70) <= 0.5) warded++;
                }
            }
        System.out.printf("Binah graveyards per hour of level flight (18,000 blocks): %.1f, of which warded %.1f (over %d blocks flown)%n", yards * 18000.0 / flown, warded * 18000.0 / flown, flown);
    }
}
