package darktorch.abyss;

import static darktorch.abyss.HodMap.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayDeque;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

/** Hod is one building: whatever the seed, every room of it must be somewhere you can walk to, and no chunk may disagree with the next. */
class HodMapTest {
    private static final long[] SEEDS = {1, 42, -7};
    /** How many regions each way, and how many storeys, are walked. */
    private static final int WIDE = 3, W = WIDE * N;

    private static HodMap map(long seed) {
        return new AbyssMap(seed).hod;
    }

    /** Every room of nine regions, top to bottom, is reached from the first by doors and stairs alone, without leaving them. */
    @Test
    void everyRoomIsReached() {
        for (long seed : SEEDS) {
            HodMap m = map(seed);
            boolean[] seen = new boolean[W * W * STOREYS];
            ArrayDeque<int[]> next = new ArrayDeque<>();
            next.add(new int[] {0, 0, 0});
            seen[0] = true;
            while (!next.isEmpty()) {
                int[] a = next.poll();
                int x = a[0], s = a[1], z = a[2];
                Floor f = m.at(x, s, z);
                int i = index(x, z);
                if (f.doors[i] % 16 != 0) {
                    if ((f.doors[i] & (DOOR | OPEN)) != 0) go(seen, next, x - 1, s, z);
                    if ((f.doors[i] & (DOOR | OPEN) << 1) != 0) go(seen, next, x, s, z - 1);
                }
                if ((m.at(x + 1, s, z).doors[index(x + 1, z)] & (DOOR | OPEN)) != 0) go(seen, next, x + 1, s, z);
                if ((m.at(x, s, z + 1).doors[index(x, z + 1)] & (DOOR | OPEN) << 1) != 0) go(seen, next, x, s, z + 1);
                if (f.down[0] == i || f.down[1] == i) go(seen, next, x, s + 1, z);
                if (f.up[0] == i || f.up[1] == i) go(seen, next, x, s - 1, z);
            }
            int missed = 0;
            for (boolean b : seen) if (!b) missed++;
            assertEquals(0, missed, "rooms nobody can walk to, seed " + seed);
        }
    }

    private static void go(boolean[] seen, ArrayDeque<int[]> next, int x, int s, int z) {
        if (x < 0 || z < 0 || x >= W || z >= W || s < 0 || s >= STOREYS || seen[(s * W + z) * W + x]) return;
        seen[(s * W + z) * W + x] = true;
        next.add(new int[] {x, s, z});
    }

    /** The plates always have a chute to point to, not much more than a hall or two away. */
    @Test
    void aChuteIsNeverFar() {
        for (long seed : SEEDS) for (int k = 0; k < 400; k++) {
            HodMap m = map(seed);
            long x = k * 7919L % 9000 - 4500, z = k * 104729L % 9000 - 4500;
            int s = HodMap.CHUTES_FROM + k % (STOREYS - HodMap.CHUTES_FROM);
            HodMap.Chute c = m.nearestChute(x, s, z);
            double far = c == null ? 1e9 : Math.hypot(start(c.cx()) - x, start(c.cz()) - z);
            org.junit.jupiter.api.Assertions.assertTrue(far < 420, "the nearest is " + far + " off, from storey " + s);
        }
    }

    /** About every region has a chute for returned books, none into a trunk, none in the way of another, and every one from a hall's wall. */
    @Test
    void chutesFit() {
        for (long seed : SEEDS) {
            HodMap m = map(seed);
            int some = 0;
            for (int rx = -6; rx < 6; rx++) for (int rz = -6; rz < 6; rz++) {
                var all = m.chutes(rx, rz);
                if (!all.isEmpty()) some++;
                for (HodMap.Chute c : all) {
                    assertTrue(c.from() >= 60 && c.from() < STOREYS - 1);
                    for (int a = -1; a <= 0; a++) for (int b = -1; b <= 0; b++) assertFalse(m.trunkCell(c.cx() + a, c.cz() + b));
                    assertEquals(c, m.chuteAt(start(c.cx()) - 2, start(c.cz()) - 2));
                    assertEquals(c, m.chuteAt(start(c.cx()) + 2, start(c.cz()) + 2));
                    Floor f = m.at(c.cx(), c.from(), c.cz());
                    assertEquals(HALL, f.kind[index(c.cx(), c.cz())]);
                    assertEquals(c.from(), f.hall.bottom());
                }
            }
            assertTrue(some > 144 * 0.7, some + " of 144 regions have one, seed " + seed);
        }
    }

    /** Two stairs down from every storey but the last, in plain rooms, and never one over another. */
    @Test
    void stairsAlwaysFit() {
        for (long seed : SEEDS) {
            HodMap m = map(seed);
            for (int r = -2; r < 2; r++) for (int s = 0; s < STOREYS; s++) {
                Floor f = m.floor(r, s, 1);
                for (int k = 0; k < 2; k++) {
                    if (s < STOREYS - 1) assertTrue(f.down[k] >= 0 && f.kind[f.down[k]] == PLAIN, "no stair down from " + s);
                    if (s > 0) assertTrue(f.up[k] >= 0 && f.kind[f.up[k]] == PLAIN && f.up[k] != f.down[0] && f.up[k] != f.down[1], "a stair up out of " + s + " in the wrong place");
                }
            }
        }
    }

    /** A great hall is eight storeys or more, and the same hall on every one of them. */
    @Test
    void hallsAreWhole() {
        for (long seed : SEEDS) {
            HodMap m = map(seed);
            int halls = 0;
            for (int x = -3; x < 3; x++) for (int z = -3; z < 3; z++) for (int band = 0; band < 8; band++) {
                Room r = m.hall(x, z, band);
                if (r == null) continue;
                halls++;
                assertTrue(r.bottom() - r.top() >= 7);
                for (int s = r.top(); s <= r.bottom(); s++) assertEquals(r, m.floor(x, s, z).hall);
            }
            assertTrue(halls > 120, halls + " halls");
        }
    }

    /** An air shaft never opens onto a stair or a great hall, and always has a bottom. */
    @Test
    void shaftsLandInRooms() {
        HodMap m = map(42);
        int found = 0;
        for (int x = 0; x < 60; x++) for (int z = 0; z < 60; z++) for (int s = 0; s < STOREYS; s++) if (m.shaft(x, s, z)) {
            found++;
            Floor under = m.at(x, s + 1, z);
            assertTrue(under.kind[index(x, z)] == PLAIN && !under.stair(index(x, z)));
            boolean ends = false;
            for (int q = s; q <= s + SHAFT && !ends; q++) ends = !m.shaft(x, q, z);
            assertTrue(ends);
        }
        assertTrue(found > 500, found + " open floors");
    }

    /** Somewhere safe in nearly every nine hundred blocks, on one storey in fifteen. */
    @Test
    void lodgesAreFound() {
        HodMap m = map(1);
        int found = 0, all = 0;
        for (int x = -4; x < 4; x++) for (int z = -4; z < 4; z++) for (int band = 0; band < 6; band++) {
            all++;
            long[] at = m.lodgeAt(x, band, z);
            if (at == null) continue;
            found++;
            assertTrue(m.lodge(at[0], (int) at[1], at[2]), Arrays.toString(at));
        }
        assertTrue(found > all * 0.95, found + " of " + all);
    }
}
