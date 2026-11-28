package io.github.alexlacy.darktorch.core;

import java.util.Collection;

/** Combines every source touching one 16x16x16 section into a single lookup table. */
public final class SectionDarkness {
    private SectionDarkness() {}

    public static int index(int lx, int ly, int lz) {
        return (ly << 8) | (lz << 4) | lx;
    }

    /**
     * The strongest darkness from any of the sources at each cell of section (sx, sy, sz),
     * or null if none of them reach into it.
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
                        if (d > out[i]) out[i] = (byte) d;
                    }
                }
            }
        }
        return out;
    }

    /** Light left after darkness takes its share. */
    public static int absorb(int light, int darkness) {
        return light > darkness ? light - darkness : 0;
    }
}
