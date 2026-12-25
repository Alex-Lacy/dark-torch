package darktorch.abyss;

/**
 * The Abyss's stacked slabs, one floor of the Abyss to each. Minecraft can't make a dimension taller than 4,064 blocks, so the Abyss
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
    /** Where you come out at the top of a slab, and (16 blocks higher) where you cross back up out of it. */
    public static final int ARRIVE_Y = MAX_Y - 64, UP_AT = MAX_Y - 48;
    /** The highest land in every slab, clear of the veil above it. */
    public static final int LAND_MAX_Y = ARRIVE_Y - VEIL_HALF - 16;
    /** How deep the land is in each slab: one floor of the Abyss to a slab. Floors not designed yet share the last figure. */
    private static final int[] FLOOR_DEPTH = {1200, 3000, 3000, 600, 3000, 3000, 3400, 3490, 600, 290, 2434, 2434, 800};

    public static int floorDepth(int slab) {
        return FLOOR_DEPTH[Math.min(slab, FLOOR_DEPTH.length - 1)];
    }

    /** The lowest land in a slab. */
    public static int landMinY(int slab) {
        return LAND_MAX_Y - floorDepth(slab);
    }

    /** Below this y you cross down into the next slab. */
    public static int downAt(int slab) {
        return landMinY(slab) - VEIL_HALF - 16;
    }

    /** Blocks of depth in a slab: crossing down at downAt lands you at ARRIVE_Y in the next. */
    public static int period(int slab) {
        return ARRIVE_Y - downAt(slab);
    }

    private static final int[] CELL_X = new int[COUNT], CELL_Z = new int[COUNT];
    private static final int[] INDEX = new int[COUNT];
    /** The depth of y 0 in each slab. */
    private static final long[] BASE = new long[COUNT];

    static {
        for (int i = 1; i < COUNT; i++) BASE[i] = BASE[i - 1] + period(i - 1);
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

    /** A real position moved to the shared coordinates. */
    public static net.minecraft.world.phys.Vec3 virtual(net.minecraft.world.phys.Vec3 real) {
        double fx = Math.floor(real.x), fz = Math.floor(real.z);
        return new net.minecraft.world.phys.Vec3(virtualX((long) fx) + real.x - fx, real.y, virtualZ((long) fz) + real.z - fz);
    }

    public static long realX(int slab, long virtualX) {
        return virtualX + (long) CELL_X[slab] * SPACING;
    }

    public static long realZ(int slab, long virtualZ) {
        return virtualZ + (long) CELL_Z[slab] * SPACING;
    }

    /** Global depth: grows downwards, continuous across crossings (slab k's bottom is slab k + 1's top). */
    public static long depth(int slab, double y) {
        return BASE[slab] - (long) Math.floor(y);
    }

    /** The same, not rounded to a block. */
    public static double exactDepth(int slab, double y) {
        return BASE[slab] - y;
    }

    /** The y in a slab that a global depth falls at. */
    public static double yAt(int slab, long depth) {
        return BASE[slab] - depth;
    }

    /** The depth of the crossing between slab k and slab k + 1. */
    public static double seamDepth(int k) {
        return (double) BASE[k] - downAt(k);
    }

    /** The crossings in the long fall to Malkuth, which have no cloud: there's nothing there at all, and nobody sees them go by. */
    private static boolean bare(int seam) {
        return seam == 10 || seam == 11;
    }

    /** Blocks of depth from a point (any y, not just a block) to the nearest crossing that has cloud, or a large number if none. */
    public static double fromSeam(int slab, double y) {
        double d = exactDepth(slab, y), best = Double.MAX_VALUE;
        for (int k = slab - 1; k <= slab; k++) if (k >= 0 && k < COUNT - 1 && !bare(k)) best = Math.min(best, Math.abs(d - seamDepth(k)));
        return best;
    }

    /** How far under the crossing the cloud over Hod is still whole. */
    private static final int HOD_CORE = 45;

    /** How thick the cloud is here, 0 (clear) to 1 (whiteout core). Depends on depth alone, so it's the same either side of a crossing. */
    public static float cloud(int slab, double y) {
        double dist = fromSeam(slab, y);
        // Whoever falls into Hod is let down slowly from here on, so the cloud over it thins early: it's worn through long before there's a floor.
        if (slab == AbyssMap.HOD && exactDepth(slab, y) < seamDepth(AbyssMap.HOD - 1) + VEIL_HALF && dist > HOD_CORE) return (float) Math.max(0, (VEIL_HALF - dist) / (VEIL_HALF - HOD_CORE));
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
        return slab >= 0 && slab < COUNT - 1 && y < downAt(slab);
    }

    /** True if something at this y in this slab has climbed through the top veil. */
    public static boolean crossesUp(int slab, double y) {
        return slab > 0 && y > UP_AT;
    }
}
