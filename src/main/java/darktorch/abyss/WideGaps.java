package darktorch.abyss;

import org.jspecify.annotations.Nullable;

/** The widest gaps between Chokmah's islands, where a Lift Ophan hangs (LiftOphans). */
public final class WideGaps {
    private WideGaps() {}

    /** One place in each cube this size is looked at, and it's a wide gap with this much clear air to each side, above and below. For Balance. */
    public static final int CELL = 64;
    private static final double SIDE = 19, OVER = 14, UNDER = 52;

    /** The place in a cube of Chokmah, in the floor's own coordinates, or null as in nearly all of them. */
    public static double @Nullable [] in(AbyssMap map, int cx, int cy, int cz) {
        long h = AbyssMap.mix(0x4C4F, cx, cy, cz);
        double x = (cx + AbyssMap.unit(h, 1)) * CELL, y = (cy + AbyssMap.unit(h, 2)) * CELL, z = (cz + AbyssMap.unit(h, 3)) * CELL;
        // None near the top, where people arrive, nor so low that whoever misses it is through the floor anyway.
        if (y > Slabs.LAND_MAX_Y - Slabs.floorDepth(AbyssMap.CHOKMAH) / 4.0 || y < Slabs.landMinY(AbyssMap.CHOKMAH) + UNDER) return null;
        for (int k = 0; k <= 16; k++) {
            double out = k == 0 ? 0 : k <= 8 ? SIDE : SIDE / 2, a = k * Math.PI / 4;
            if (land(map, x + Math.cos(a) * out, y, z + Math.sin(a) * out)) return null;
        }
        return new double[] {x, y, z};
    }

    private static boolean land(AbyssMap map, double x, double y, double z) {
        for (AbyssMap.Island i : map.islands(AbyssMap.CHOKMAH, x, z, x, z, y - UNDER, y + OVER)) {
            int[] land = AbyssMap.column(i, x, z);
            if (land != null && land[1] <= y + OVER && land[0] >= y - UNDER) return true;
        }
        return false;
    }
}
