package io.github.alexlacy.darktorch.core;

import java.util.Collection;

/** Combines every source touching one 16x16x16 section into a single lookup table. */
public final class SectionDarkness {
    private SectionDarkness() {}

    public static int index(int lx, int ly, int lz) {
        return (ly << 8) | (lz << 4) | lx;
    }

    /** Darkness (0..15) from a packed cell. */
    public static int dark(byte cell) {
        return cell & 15;
    }

    /** Abyssal depth (0..15) from a packed cell. */
    public static int abyss(byte cell) {
        return (cell >> 4) & 15;
    }

    /**
     * The strongest darkness from any of the sources at each cell of section (sx, sy, sz), packed with
     * the deepest abyssal core in the high four bits, or null if none of them reach into it.
     */
    public static byte[] merge(int sx, int sy, int sz, Collection<DarkCube> sources) {
        byte[] out = null;
        int bx = sx << 4, by = sy << 4, bz = sz << 4;
        for (DarkCube s : sources) {
            int x0 = Math.max(bx, s.minX()), x1 = Math.min(bx + 15, s.maxX());
            int y0 = Math.max(by, s.minY()), y1 = Math.min(by + 15, s.maxY());
            int z0 = Math.max(bz, s.minZ()), z1 = Math.min(bz + 15, s.maxZ());
            if (x0 > x1 || y0 > y1 || z0 > z1) continue;
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    for (int x = x0; x <= x1; x++) {
                        int d = s.at(x, y, z);
                        if (d == 0) continue;
                        if (out == null) out = new byte[4096];
                        int i = index(x - bx, y - by, z - bz);
                        int dark = Math.max(dark(out[i]), d);
                        int abyss = Math.max(abyss(out[i]), s.abyssAt(x, y, z));
                        out[i] = (byte) (dark | (abyss << 4));
                    }
                }
            }
        }
        return out;
    }

    /** Adds singularity zones to a merged section (creating it if needed); null if still empty. */
    public static byte[] addZones(byte[] out, int sx, int sy, int sz, Collection<Zone> zones) {
        int bx = sx << 4, by = sy << 4, bz = sz << 4;
        for (Zone zn : zones) {
            if (zn.sun || !zn.touchesSection(sx, sy, sz)) continue;
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        int d = zn.darkAt(bx + x, by + y, bz + z);
                        if (d == 0) continue;
                        if (out == null) out = new byte[4096];
                        int i = index(x, y, z);
                        int dark = Math.max(dark(out[i]), d);
                        int abyss = Math.max(abyss(out[i]), zn.abyssAt(bx + x, by + y, bz + z));
                        out[i] = (byte) (dark | (abyss << 4));
                    }
                }
            }
        }
        return out;
    }

    /**
     * Which cells of section (sx, sy, sz) are in abyssal range (light 0), as a 4096-bit set indexed like
     * {@link #index}, or null if none are: every cell an abyssal source darkens, and every cell of a
     * singularity zone's darkness.
     */
    public static long[] range(int sx, int sy, int sz, Collection<DarkCube> sources, Collection<Zone> zones) {
        long[] out = null;
        int bx = sx << 4, by = sy << 4, bz = sz << 4;
        for (DarkCube s : sources) {
            if (!s.range) continue;
            int x0 = Math.max(bx, s.minX()), x1 = Math.min(bx + 15, s.maxX());
            int y0 = Math.max(by, s.minY()), y1 = Math.min(by + 15, s.maxY());
            int z0 = Math.max(bz, s.minZ()), z1 = Math.min(bz + 15, s.maxZ());
            if (x0 > x1 || y0 > y1 || z0 > z1) continue;
            for (int y = y0; y <= y1; y++)
                for (int z = z0; z <= z1; z++)
                    for (int x = x0; x <= x1; x++) {
                        if (s.at(x, y, z) == 0) continue;
                        if (out == null) out = new long[64];
                        int i = index(x - bx, y - by, z - bz);
                        out[i >> 6] |= 1L << (i & 63);
                    }
        }
        for (Zone zn : zones) {
            if (zn.sun || !zn.touchesSection(sx, sy, sz)) continue;
            for (int y = 0; y < 16; y++)
                for (int z = 0; z < 16; z++)
                    for (int x = 0; x < 16; x++) {
                        if (zn.darkAt(bx + x, by + y, bz + z) == 0) continue;
                        if (out == null) out = new long[64];
                        int i = index(x, y, z);
                        out[i >> 6] |= 1L << (i & 63);
                    }
        }
        return out;
    }

    /** True if a cell is set in a range set from {@link #range}. */
    public static boolean inRange(long[] bits, int index) {
        return bits != null && (bits[index >> 6] & (1L << (index & 63))) != 0;
    }

    /** Light left after darkness takes its share. */
    public static int absorb(int light, int darkness) {
        return light > darkness ? light - darkness : 0;
    }
}
