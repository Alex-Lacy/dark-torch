package io.github.alexlacy.darktorch.abyss;

/**
 * The Abyss's stacked slabs (prototype). Minecraft can't make a dimension taller than 4,064 blocks, so the Abyss
 * is many 4,064-tall slabs laid side by side, 4,000,000 blocks apart, on a 15 x 15 grid. Every slab shares the
 * same virtual x and z; slab 0 is the top, at the real origin, and the rest spiral outwards. Falling out of the
 * bottom of slab k (through its veil) carries you into the top of slab k + 1 at the same virtual x and z, and
 * climbing out of the top carries you back up. Terrain is made from the global depth, so it lines up across
 * every crossing.
 *
 * No Minecraft classes here, so the round trips can be unit tested.
 */
public final class Slabs {
    private Slabs() {}

    public static final int MIN_Y = -2032, MAX_Y = 2031, HEIGHT = 4064;
    /** Real distance between slab centres, and how many slabs a side. */
    public static final int SPACING = 4_000_000, GRID = 15, HALF = GRID / 2, COUNT = GRID * GRID;
    /**
     * The veil: a cloud bank centred on each crossing, by depth. A 250-block whiteout core (125 each side of the
     * crossing) inside 100-block ramps, 450 blocks in all. Nothing but trunks is in it.
     */
    public static final int CORE_HALF = 125, RAMP = 100, VEIL_HALF = CORE_HALF + RAMP;
    /** Below this y you cross down into the next slab; above UP_AT (in any slab but the first) you cross back up. */
    public static final int DOWN_AT = MIN_Y + 64, UP_AT = MAX_Y - 48;
    /** Blocks of depth per slab: crossing down at DOWN_AT lands you at MAX_Y - 64 in the next. */
    public static final int PERIOD = (MAX_Y - 64) - DOWN_AT;
    /** Islands only grow between the veils (with a little room to spare). */
    public static final int LAND_MIN_Y = DOWN_AT + VEIL_HALF + 16, LAND_MAX_Y = MAX_Y - 64 - VEIL_HALF - 16;

    private static final int[] CELL_X = new int[COUNT], CELL_Z = new int[COUNT];
    private static final int[] INDEX = new int[COUNT];

    static {
        // Slab 0 at the centre, then ring by ring outwards, so the first slabs keep small coordinates.
        int k = 0;
        for (int ring = 0; ring <= HALF; ring++)
            for (int z = -ring; z <= ring; z++)
                for (int x = -ring; x <= ring; x++) {
                    if (Math.max(Math.abs(x), Math.abs(z)) != ring) continue;
                    CELL_X[k] = x;
                    CELL_Z[k] = z;
                    INDEX[(z + HALF) * GRID + (x + HALF)] = k;
                    k++;
                }
    }

    /** The grid cell of a slab, in units of SPACING. */
    public static int cellX(int slab) {
        return CELL_X[slab];
    }

    public static int cellZ(int slab) {
        return CELL_Z[slab];
    }

    private static int cellOf(long real) {
        return (int) Math.floorDiv(real + SPACING / 2, (long) SPACING);
    }

    /** The slab a real block position is in, or -1 off the grid. */
    public static int slabAt(long realX, long realZ) {
        int cx = cellOf(realX), cz = cellOf(realZ);
        if (Math.abs(cx) > HALF || Math.abs(cz) > HALF) return -1;
        return INDEX[(cz + HALF) * GRID + (cx + HALF)];
    }

    public static long virtualX(long realX) {
        return realX - (long) cellOf(realX) * SPACING;
    }

    public static long virtualZ(long realZ) {
        return realZ - (long) cellOf(realZ) * SPACING;
    }

    public static long realX(int slab, long virtualX) {
        return virtualX + (long) CELL_X[slab] * SPACING;
    }

    public static long realZ(int slab, long virtualZ) {
        return virtualZ + (long) CELL_Z[slab] * SPACING;
    }

    /** Global depth: grows downwards, continuous across crossings (slab k's bottom is slab k + 1's top). */
    public static long depth(int slab, double y) {
        return (long) slab * PERIOD - (long) Math.floor(y);
    }

    /** The y in a slab that a global depth falls at. */
    public static double yAt(int slab, long depth) {
        return (long) slab * PERIOD - depth;
    }

    /** The depth of the crossing between slab k and slab k + 1. */
    public static double seamDepth(int k) {
        return (double) k * PERIOD - DOWN_AT;
    }

    /** Blocks of depth from a point (any y, not just a block) to the nearest crossing, or a large number if none. */
    public static double fromSeam(int slab, double y) {
        double d = (double) slab * PERIOD - y, best = Double.MAX_VALUE;
        for (int k = slab - 1; k <= slab; k++) if (k >= 0 && k < COUNT - 1) best = Math.min(best, Math.abs(d - seamDepth(k)));
        return best;
    }

    /** How thick the cloud is here, 0 (clear) to 1 (whiteout core). Depends on depth alone, so it's the same either side of a crossing. */
    public static float cloud(int slab, double y) {
        double dist = fromSeam(slab, y);
        if (dist <= CORE_HALF) return 1f;
        if (dist >= VEIL_HALF) return 0f;
        return (float) ((VEIL_HALF - dist) / RAMP);
    }

    /** True inside the whiteout core, where nothing may be built or broken. */
    public static boolean inCore(int slab, double y) {
        return fromSeam(slab, y) <= CORE_HALF;
    }

    /** True if something at this y in this slab has fallen through the bottom veil. */
    public static boolean crossesDown(int slab, double y) {
        return slab >= 0 && slab < COUNT - 1 && y < DOWN_AT;
    }

    /** True if something at this y in this slab has climbed through the top veil. */
    public static boolean crossesUp(int slab, double y) {
        return slab > 0 && y > UP_AT;
    }
}
