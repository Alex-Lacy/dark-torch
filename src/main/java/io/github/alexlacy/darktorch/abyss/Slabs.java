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
    /** The empty, fogged band at the top and bottom of every slab. */
    public static final int VEIL = 128;
    /** Below this y you cross down into the next slab; above UP_AT (in any slab but the first) you cross back up. */
    public static final int DOWN_AT = MIN_Y + 64, UP_AT = MAX_Y - 48;
    /** Blocks of depth per slab: crossing down at DOWN_AT lands you at MAX_Y - 64 in the next. */
    public static final int PERIOD = (MAX_Y - 64) - DOWN_AT;
    /** Islands only grow between the veils. */
    public static final int LAND_MIN_Y = MIN_Y + VEIL, LAND_MAX_Y = MAX_Y - VEIL;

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

    /** True if something at this y in this slab has fallen through the bottom veil. */
    public static boolean crossesDown(int slab, double y) {
        return slab >= 0 && slab < COUNT - 1 && y < DOWN_AT;
    }

    /** True if something at this y in this slab has climbed through the top veil. */
    public static boolean crossesUp(int slab, double y) {
        return slab > 0 && y > UP_AT;
    }
}
