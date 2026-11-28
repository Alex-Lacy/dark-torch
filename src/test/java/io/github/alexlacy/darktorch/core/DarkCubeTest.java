package io.github.alexlacy.darktorch.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class DarkCubeTest {
    @Test
    void fadesOneLevelPerBlockInOpenAir() {
        DarkCube c = DarkCube.compute(0, 64, 0, 14, (x, y, z) -> 0);
        assertEquals(14, c.at(0, 64, 0));
        assertEquals(13, c.at(1, 64, 0));
        assertEquals(12, c.at(1, 65, 0));
        assertEquals(1, c.at(13, 64, 0));
        assertEquals(0, c.at(14, 64, 0));
        assertEquals(0, c.at(100, 64, 0));
    }

    @Test
    void wallsStopItAndItWrapsRoundCorners() {
        // A solid wall at x = 2 from z = -20..20 except a gap at z = 5.
        DarkCube c = DarkCube.compute(0, 64, 0, 15, (x, y, z) -> x == 2 && z != 5 ? 15 : 0);
        assertEquals(0, c.at(2, 64, 0));
        // Behind the wall: reached only through the gap, so dimmer than straight-line distance would give.
        int behind = c.at(3, 64, 0);
        assertEquals(15 - (2 + 5 + 1 + 5), behind);
        assertTrue(c.at(3, 64, 5) > behind);
    }

    @Test
    void partialBlockersCostMore() {
        DarkCube c = DarkCube.compute(0, 64, 0, 15, (x, y, z) -> x == 1 && y == 64 && z == 0 ? 3 : 0);
        assertEquals(12, c.at(1, 64, 0));
    }

    @Test
    void sectionMergeKeepsTheStrongest() {
        DarkCube a = DarkCube.compute(2, 2, 2, 10, (x, y, z) -> 0);
        DarkCube b = DarkCube.compute(4, 2, 2, 7, (x, y, z) -> 0);
        byte[] s = SectionDarkness.merge(0, 0, 0, List.of(a, b));
        assertEquals(10, s[SectionDarkness.index(2, 2, 2)]);
        assertEquals(8, s[SectionDarkness.index(4, 2, 2)]);
        assertNull(SectionDarkness.merge(5, 5, 5, List.of(a, b)));
        // Reaches across a section border.
        byte[] next = SectionDarkness.merge(-1, 0, 0, List.of(a));
        assertEquals(10 - 3, next[SectionDarkness.index(15, 2, 2)]);
    }

    @Test
    void absorbNeverGoesNegative() {
        assertEquals(0, SectionDarkness.absorb(5, 14));
        assertEquals(1, SectionDarkness.absorb(15, 14));
    }

    @Test
    void abyssalCorePacksAlongsideDarkness() {
        DarkCube abyssal = DarkCube.compute(8, 8, 8, 15, true, (x, y, z) -> 0);
        DarkCube plain = DarkCube.compute(8, 8, 8, 15, (x, y, z) -> 0);
        assertEquals(8, abyssal.abyssAt(8, 8, 8));
        assertEquals(1, abyssal.abyssAt(15, 8, 8));
        assertEquals(0, abyssal.abyssAt(8, 8, 0));
        assertEquals(0, plain.abyssAt(8, 8, 8));
        byte[] merged = SectionDarkness.merge(0, 0, 0, List.of(abyssal, DarkCube.compute(10, 8, 8, 15, (x, y, z) -> 0)));
        int i = SectionDarkness.index(10, 8, 8);
        assertEquals(15, SectionDarkness.dark(merged[i]));
        assertEquals(6, SectionDarkness.abyss(merged[i]));
        assertEquals(8, SectionDarkness.abyss(merged[SectionDarkness.index(8, 8, 8)]));
    }
}
