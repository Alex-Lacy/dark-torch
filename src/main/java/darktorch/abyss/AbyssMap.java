package darktorch.abyss;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Where everything in the Abyss is, worked out from the seed alone: islands, halo shards, stars, broken wheels and
 * the Tree. Nothing here touches a chunk, so the generator, the server's rules (burning stars), the light engine and
 * the client (stars far past the view distance) all ask the same questions and get the same answers.
 *
 * Positions are virtual x and z (see {@link Slabs}) and the y inside a slab. One floor fills one slab.
 */
public final class AbyssMap {
    public static final int KETER = 0, CHOKMAH = 1, BINAH = 2, DAAT = 3, CHESED = 4, GEVURAH = 5, TIFERET = 6, NETZACH = 7, HOD = 8, YESOD = 9;
    /** Malkuth's own slab, and the first of the two over it that have nothing in them but the last roots: about ninety seconds of falling. */
    public static final int FALL = 10, MALKUTH = 12;
    /** Not a slab: the garden behind the door, which has a world of its own, where its finds are listed as if it were the floor below. */
    public static final int PARADISE = 13;
    /** Floors built so far, counting the two empty slabs. */
    public static final int FLOORS = 13;

    public static boolean built(int slab) {
        return slab >= 0 && slab < FLOORS;
    }

    /** The next built floor down from one, or up. The last floor's next is {@link #FLOORS}. */
    public static int below(int slab) {
        return slab + 1;
    }

    public static int above(int slab) {
        return slab - 1;
    }

    private static final String[] FLOOR_KEYS = {"keter", "chokmah", "binah", "daat", "chesed", "gevurah", "tiferet", "netzach", "hod", "yesod", "malkuth", "malkuth", "malkuth", "paradise"};

    /** The floor's name key, as in "relic.darktorch.floor.<key>". */
    public static String floorKey(int slab) {
        return FLOOR_KEYS[Math.clamp(slab, 0, FLOOR_KEYS.length - 1)];
    }
    /** The surface of Binah's Great Sea, and the floor of it, which can't be broken. */
    public static final int SEA_Y = Slabs.landMinY(BINAH) + 64, SEABED_Y = Slabs.landMinY(BINAH);

    /** How big the King of the Wood's islands are. */
    static final double GROVE = 24.5;

    public enum Kind { ISLET, POOL, REMNANT, SHARD_ISLET, ARRIVAL, DUST, STARFIELD, WHEEL, STACKS, CAMP, NIGHT, TARN, GRAVEYARD, WEEPING, BARROW, LOAM, RAIN, THUNDER, ICE, MEADOW, SCAR, SHRINE, HOSPICE, DOUBT, DOUBT_CAMP, DOUBT_WOOD, DOUBT_GROVE, BORROWED, SCORCHED, CINDER, VENT, BLADES, SOUL, SLAG, MARBLE, STATUES, GROVE, GARDEN, HEDGES, FOUNTAIN, GLASSHOUSE, MONSTER, FALLEN, ROOST, TOWER, SERPENT, MIRE, ROOTFALL, MOONROCK, GRANARIES, STEPWELL, DREAMING, IVORY, OBSERVATORY, MILLS, MOUNT, WELL, TRIAL, PALACE, FIND }

    /** What shape an island is that nothing is built on. */
    public enum Form {
        PLAIN, BROKEN, RING, BOWL, STEPS, STACK, CLEFT, CRESCENT, TWIN, LONG, SHELF, DOME,
        // The odd ones, Keter's and then Chokmah's: see OddShapes.
        SPLIT, SAME, BARE, WAVE, EYE, RINGS, STAIR, WAFER, UNDERASH, DISH, THORN, TRAIL,
        RUT, MELTED, GLAZED, LINE, SLICE, TILT, LENS, NEEDLE, ARCH, BEADS, TERRACE, SHADE;

        public boolean odd() {
            return ordinal() >= SPLIT.ordinal();
        }
    }

    /**
     * An island: its middle (at ground level), its rough radius, how thick it is under the middle, a hash for its details, the country it's in
     * (null where a floor has none), its shape, which small thing is on it ({@link Finds}) or -1, and the world's seed if it's one of the world's own ({@link OldKingdom}).
     */
    public record Island(int slab, double x, double y, double z, double r, double thick, Kind kind, boolean scorched, long hash, Countries country, Form form, int find, long world) {
        public Island(int slab, double x, double y, double z, double r, double thick, Kind kind, boolean scorched, long hash, Countries country, Form form, int find) {
            this(slab, x, y, z, r, thick, kind, scorched, hash, country, form, find, 0);
        }

        public Island(int slab, double x, double y, double z, double r, double thick, Kind kind, boolean scorched, long hash) {
            this(slab, x, y, z, r, thick, kind, scorched, hash, null, Form.PLAIN, -1);
        }
    }

    /** A piece of a great ring: centre, the ring's plane (u and v, both unit), its radius, band thickness, and the arc kept (radians from u). */
    public record Arc(double x, double y, double z, double[] u, double[] v, double[] n, double r, double thick, double from, double to, long hash) {
        /** One shard in forty has the Hollow Crown lying on it (Balance, 25 December: was one in eight). */
        public boolean crowned() {
            return unit(hash, 40) < 0.025;
        }

        /** Just inside the higher of its two broken ends. */
        public double[] upperTip() {
            double in = 1.5 / r, a = from + in, b = to - in;
            double t = u[1] * Math.cos(a) + v[1] * Math.sin(a) > u[1] * Math.cos(b) + v[1] * Math.sin(b) ? a : b;
            double c = r * Math.cos(t), s = r * Math.sin(t);
            return new double[] {x + u[0] * c + v[0] * s, y + u[1] * c + v[1] * s, z + u[2] * c + v[2] * s};
        }

        public double reach() {
            return r + thick;
        }
    }

    public record Star(int slab, double x, double y, double z, double r, long hash) {
        /** Every star keeps its own time: one flare each 2 to 4 minutes. */
        public int cycle() {
            return 2400 + (int) Math.floorMod(hash >>> 7, 2400L);
        }

        /** 0 at rest; swells to 1 over 2 seconds, holds for 3, fades over 2. */
        public float flare(double gameTime) {
            double t = (gameTime + Math.floorMod(hash >>> 21, 100_000L)) % cycle();
            if (t < 40) return (float) (t / 40);
            if (t < 100) return 1f;
            return t < 140 ? (float) ((140 - t) / 40) : 0f;
        }
    }

    /**
     * A broken wheel: two interlocked rings round one hub. A nest is a wheel chosen for the Greater Ophan: ring A is laid
     * within 15 degrees of flat with a band 4 wide on top, and the hub is on it at the axle's far end (angle pi).
     */
    public record Wheel(int slab, double x, double y, double z, Arc a, Arc b, double[] axle, long hash, boolean nest) {}

    /** The share of wheels 60 or more across that are made nests (about 1 in 4, after AL's findability rule of 25 December). It is data. */
    public static final double NEST_SHARE = 0.25;
    /** How wide the fighting ring's band is on a nest. */
    public static final double NEST_BAND = 4;

    /** A length of the Tree: a tapering round beam between two points, by depth rather than y so it runs through the veils. */
    public record Wood(double x0, double d0, double z0, double r0, double x1, double d1, double z1, double r1, int tier) {}

    /** Blocks either side of a crossing where the trunks don't lean: all of the climbable bark, and a little over. */
    static final int STRAIGHT = Slabs.CORE_HALF + 40;
    public static final int TRUNK = 0, BOUGH = 1, SPIKE = 2;

    /** Land made within this of a star's middle is scorched. How far one burns now is {@link StarLife#heat}. */
    static final double BURN = 16;

    static final int TREE_CELL = 1024;
    private static final int STAR_CELL = 500, WHEEL_CELL = 400, SHARD_CELL = 260;

    /**
     * How a floor's islands are laid out. There is one in every cell of every row, and each row stands a fifth of a cell one way and two
     * fifths the other from the row above, so that five rows running cover the whole floor: whoever steps off meets land within about five
     * rows. The smallest radius is what makes that true. See {@code AbyssMapTest.noFallIsLong} before changing any of these.
     */
    private record Rows(int cell, int height, double least, double most) {}

    private static final Rows KETER_ROWS = new Rows(108, 22, 30, 46), GEVURAH_ROWS = new Rows(136, 25, 38, 60), ROWS = new Rows(144, 24, 40, 62), DAAT_ROWS = new Rows(190, 100, 13, 26), YESOD_ROWS = new Rows(144, 56, 44, 72);
    /** Yesod has only three rows, over the low islands. */
    private static final int YESOD_DEEP = 3;
    /** The share of Yesod's islands with a well on them, of rock and of the Moon's stone together. There are the low islands' as well. */
    static final double WELLS = 0.0155;
    /** Rows before the pattern comes round again, and how far an island may stand from the middle of its cell. */
    private static final int TURN = 5, STRAY = 6;

    /** How wide and how deep a region of like islands is. */
    private static final int REGION = 380, REGION_DEEP = 330;

    private final long seed;
    /** The time on this side, and how far on from it the stars have been set ({@link StarLife}). Nothing about the land depends on either. */
    public volatile long clock, starSet;
    /** The islands the races in Keter go to, by the square a race starts in ({@link KeterCourse}). */
    final ConcurrentHashMap<Long, java.util.Set<Long>> courses = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, List<Star>> stars = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, List<Wood>> trees = new ConcurrentHashMap<>();
    /** Tiferet's Hearts, and the limbs that go into them. */
    public final Hearts hearts = new Hearts(this);
    /** Malkuth's altars, rivers, land and ruins. */
    public final Kingdom kingdom = new Kingdom(this);
    /** Paradise, which is in a world of its own. */
    final Garden garden;
    /** Hod's rooms. */
    public final HodMap hod;

    /** The game's own is careful about numbers far bigger than any of these, and takes a sixth of the time it takes to make a chunk. */
    static double hypot(double x, double z) {
        return Math.sqrt(x * x + z * z);
    }

    public AbyssMap(long seed) {
        this.seed = seed;
        hod = new HodMap(seed, hearts);
        garden = new Garden(seed);
        past = new Past(this, seed);
    }

    /** The Abyss's own seed: safe to tell clients, since it's a one-way hash of the world's. */
    public static long abyssSeed(long worldSeed) {
        try {
            var sha = java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.ByteBuffer.allocate(16).putLong(0x4162797373L).putLong(worldSeed).array());
            return java.nio.ByteBuffer.wrap(sha).getLong();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public long seed() {
        return seed;
    }

    // ---- Hashing and noise ----

    static long mix(long seed, long a, long b, long c) {
        long h = seed ^ 0x9E3779B97F4A7C15L;
        h = (h ^ a * 0xBF58476D1CE4E5B9L) * 0x94D049BB133111EBL;
        h ^= h >>> 29;
        h = (h ^ b * 0xC2B2AE3D27D4EB4FL) * 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        h = (h ^ c * 0x165667B19E3779F9L) * 0x94D049BB133111EBL;
        return h ^ (h >>> 31);
    }

    /** The nth number in 0..1 out of a hash. */
    public static double unit(long h, int n) {
        return (mix(h, n, 0x5bd1e995L, 7) >>> 11) * 0x1.0p-53;
    }

    static double range(long h, int n, double lo, double hi) {
        return lo + (hi - lo) * unit(h, n);
    }

    /** Smooth value noise, 0..1. */
    static double noise(long h, double x, double z) {
        long ix = (long) Math.floor(x), iz = (long) Math.floor(z);
        double fx = x - ix, fz = z - iz;
        fx = fx * fx * (3 - 2 * fx);
        fz = fz * fz * (3 - 2 * fz);
        double a = point(h, ix, iz), b = point(h, ix + 1, iz), c = point(h, ix, iz + 1), d = point(h, ix + 1, iz + 1);
        return (a + (b - a) * fx) + ((c + (d - c) * fx) - (a + (b - a) * fx)) * fz;
    }

    private static double point(long h, long x, long z) {
        return (mix(h, x, 0x6E6F697365L, z) >>> 11) * 0x1.0p-53;
    }

    // ---- Islands ----

    private static Rows rows(int slab) {
        return slab == KETER ? KETER_ROWS : slab == DAAT ? DAAT_ROWS : slab == GEVURAH ? GEVURAH_ROWS : slab == YESOD ? YESOD_ROWS : ROWS;
    }

    static int cell(int slab) {
        return rows(slab).cell;
    }

    static int cellHeight(int slab) {
        return rows(slab).height;
    }

    static double shiftX(int slab, int row) {
        return slab == DAAT ? (row & 1) * 0.5 * cell(slab) : row * 2 % TURN / (double) TURN * cell(slab);
    }

    static double shiftZ(int slab, int row) {
        return slab == DAAT ? (row & 1) * 0.5 * cell(slab) : row * 4 % TURN / (double) TURN * cell(slab);
    }

    /** How far an island's land can lie from the middle of its cell, sideways. */
    static double maxReach(int slab) {
        return slab == DAAT ? cell(slab) * 0.5 + 6 : rows(slab).most * (slab == YESOD ? 1.55 : 1.24) + STRAY + 2;
    }

    /** Every island whose land could reach a box of virtual x and z, anywhere in the slab's height range. */
    public List<Island> islands(int slab, double x0, double z0, double x1, double z1, double y0, double y1) {
        List<Island> out = new ArrayList<>();
        if (!built(slab) || slab == HOD || slab >= FALL) return out;
        int c = cell(slab), v = cellHeight(slab);
        double reach = maxReach(slab);
        int rows = slab == YESOD ? YESOD_DEEP : Slabs.floorDepth(slab) / v;
        int top = Slabs.LAND_MAX_Y - 24;
        if (slab == NETZACH) for (Hearts.Heart h : hearts.touching(x0, z0, x1, z1)) if (y1 > Hearts.LANDING - 80) out.add(rootfall(h));
        if (slab == CHESED) for (Island p : palaces(x0, z0, x1, z1, y0, y1, 2)) if (p.y + v >= y0 && p.y - p.thick - v <= y1) out.add(p);
        for (int row = Math.max(0, (int) Math.floor((top - y1) / v) - 1); row < rows && top - row * v >= y0 - v; row++) {
            double off = shiftX(slab, row), offZ = shiftZ(slab, row);
            for (long ix = (long) Math.floor((x0 - reach - off) / c - 0.5); ix <= (long) Math.ceil((x1 + reach - off) / c - 0.5); ix++)
                for (long iz = (long) Math.floor((z0 - reach - offZ) / c - 0.5); iz <= (long) Math.ceil((z1 + reach - offZ) / c - 0.5); iz++) {
                    Island i = island(slab, ix, row, iz);
                    if (i != null) out.add(i);
                }
        }
        return out;
    }

    // ---- Palaces (Chesed) ----

    /** One palace at most to a cell, on an island of its own with nothing over it or close by. */
    private static final int PALACE_CELL = 920, PALACE_STRAY = 200, PALACE_ROW = 400, PALACE_OVER = 80, PALACE_UNDER = 38;
    static final double PALACE = 162;
    private final ConcurrentHashMap<Long, java.util.Optional<Island>> palaces = new ConcurrentHashMap<>();

    private Island palace(long ix, int row, long iz) {
        if (row < 0 || (row + 1) * PALACE_ROW > Slabs.floorDepth(CHESED)) return null;
        return palaces.computeIfAbsent(mix(seed, ix, row, iz), k -> java.util.Optional.ofNullable(findPalace(ix, row, iz))).orElse(null);
    }

    /** Somewhere in the cell where no limb of the Tree would go through the building. */
    private Island findPalace(long ix, int row, long iz) {
        for (int go = 0; go < 6; go++) {
            long h = mix(seed ^ 0x50414C414345L, ix * 31 + go, row, iz);
            double x = (ix + 0.5 + row % 2 * 0.5) * PALACE_CELL + range(h, 0, -PALACE_STRAY, PALACE_STRAY), z = (iz + 0.5 + row % 2 * 0.5) * PALACE_CELL + range(h, 1, -PALACE_STRAY, PALACE_STRAY);
            double y = Math.floor(Slabs.LAND_MAX_Y - 24 - (row + 0.5) * PALACE_ROW + range(h, 2, -70, 70)), wide = 88;
            if (wood(x - wide, z - wide, x + wide, z + wide, Slabs.exactDepth(CHESED, y + Palace.HIGH), Slabs.exactDepth(CHESED, y - 6)).isEmpty()) return new Island(CHESED, x, y, z, PALACE, 46, Kind.PALACE, false, h);
        }
        return null;
    }

    /** The palaces whose land, or the air kept clear round it, comes near a box. */
    private List<Island> palaces(double x0, double z0, double x1, double z1, double y0, double y1, double past) {
        List<Island> out = new ArrayList<>();
        double reach = PALACE * 1.12 + past;
        for (int row = 0; row < Slabs.floorDepth(CHESED) / PALACE_ROW; row++) {
            double y = Slabs.LAND_MAX_Y - 24 - (row + 0.5) * PALACE_ROW, off = row % 2 * 0.5;
            if (y + 70 + PALACE_OVER < y0 || y - 70 - 60 > y1) continue;
            for (long ix = (long) Math.floor((x0 - reach - PALACE_STRAY) / PALACE_CELL - 0.5 - off); ix <= (long) Math.ceil((x1 + reach + PALACE_STRAY) / PALACE_CELL - 0.5 - off); ix++)
                for (long iz = (long) Math.floor((z0 - reach - PALACE_STRAY) / PALACE_CELL - 0.5 - off); iz <= (long) Math.ceil((z1 + reach + PALACE_STRAY) / PALACE_CELL - 0.5 - off); iz++) {
                    Island p = palace(ix, row, iz);
                    if (p != null && p.x + reach >= x0 && p.x - reach <= x1 && p.z + reach >= z0 && p.z - reach <= z1) out.add(p);
                }
        }
        return out;
    }

    /** Which of the King's three plans a palace has: never the same as the next one along either way. */
    static int palacePlan(Island p) {
        long row = Math.round((Slabs.LAND_MAX_Y - 24 - p.y) / PALACE_ROW - 0.5);
        double off = 0.5 + Math.floorMod(row, 2L) * 0.5;
        return (int) Math.floorMod(Math.round(p.x / PALACE_CELL - off) + Math.round(p.z / PALACE_CELL - off) + row, 3L);
    }

    /** Which way the road runs out from a palace's gate: x, z, and the yaw of whoever walks in along it. */
    static double[] palaceRoad(Island p) {
        return switch ((int) (unit(p.hash, 61) * 4)) { case 0 -> new double[] {0, -1, 0}; case 1 -> new double[] {1, 0, 90}; case 2 -> new double[] {0, 1, 180}; default -> new double[] {-1, 0, -90}; };
    }

    /**
     * Whether an island would be in a palace's way. Others may run into the edge of its land, or hang over the brink, so that there's
     * somewhere to land all round it: but not over the building, nor over the road to its gate.
     */
    private static boolean crowds(Island p, double x, double y, double z, double r, double thick) {
        if (y <= p.y - PALACE_UNDER || y - thick >= p.y + PALACE_OVER) return false;
        double out = hypot(p.x - x, p.z - z);
        if (out < (y > p.y + 6 ? 116 : 100) + r) return true;
        if (y < p.y - 16 || y - thick > p.y + 36) return false;
        double[] way = palaceRoad(p);
        double along = (x - p.x) * way[0] + (z - p.z) * way[1], aside = Math.abs((x - p.x) * way[1] - (z - p.z) * way[0]);
        return along > 0 && out < PALACE * 1.12 + r && aside < r + 6;
    }

    /** The palaces that empty some of the land between two heights, near a box. */
    List<Island> palacesNear(double x0, double z0, double x1, double z1, double y0, double y1) {
        List<Island> near = palaces(x0, z0, x1, z1, y0 - PALACE_OVER - 26, y1 + PALACE_UNDER, 2);
        near.removeIf(p -> p.y + PALACE_OVER + 26 < y0 || p.y - PALACE_UNDER > y1);
        return near;
    }

    /** Where Chesed's island in a cell is, before anything is known about it. It says the same as {@link #work}, but for the few that are widened for what's built on them. */
    Past.Site site(long ix, int row, long iz) {
        int c = cell(CHESED), v = cellHeight(CHESED);
        if (row < 0 || row >= Slabs.floorDepth(CHESED) / v) return null;
        long h = mix(seed, ix * 31 + CHESED, row, iz);
        double r = ROWS.least + (ROWS.most - ROWS.least) * Math.pow(unit(h, 1), 1.3);
        double x = ix * (double) c + shiftX(CHESED, row) + c * 0.5 + range(h, 3, -STRAY, STRAY), z = iz * (double) c + shiftZ(CHESED, row) + c * 0.5 + range(h, 4, -STRAY, STRAY);
        double y = Math.floor(Slabs.LAND_MAX_Y - 24 - row * (double) v - v * 0.5 + range(h, 5, -v * 0.15, v * 0.15));
        for (Island p : palaces(x, z, x, z, y, y, r * 1.24 + 4)) if (crowds(p, x, y, z, r * 1.24 + 4, range(h, 6, 13, 26))) return null;
        return new Past.Site(ix, row, iz, x, y, z, r, h);
    }

    /** What Chesed was. */
    final Past past;

    /** Whether anybody camps within a cell or two of a place in Netzach. The Hydra isn't kept where people sleep. */
    private boolean camped(int slab, long ix, int row, long iz) {
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int dy = -5; dy <= 5; dy++) {
            double pick = unit(mix(seed, (ix + dx) * 31 + slab, row + dy, iz + dz), 2);
            if (pick >= 0.309 && pick < 0.314) return true;
        }
        return false;
    }

    /** Which tree is really there in a grove of Da'at's: 1 Knowledge, 2 Life, or 0 for one that's a Doubt like the rest. Three groves in ten have one. */
    static int tree(Island i) {
        double k = unit(mix(i.hash(), 1, 0, 420), 0);
        return i.kind() != Kind.DOUBT_GROVE || k >= 0.3 ? 0 : k < 0.15 ? 1 : 2;
    }

    /**
     * By Da'at's three depths, 200 blocks each: how many of the places have an island, and where in 0..1 its kinds end: bare, camp, wood, grove, and the rest are
     * other floors'. AL, 31 December, on groves at 2, 5 and 11 in a hundred: "seems too low". They're 4, 10 and 22.
     */
    private static final double[] DAAT_ISLANDS = {0.86, 0.58, 0.76};
    private static final double[][] DAAT_KINDS = {{0.52, 0.88, 0.94, 0.98}, {0.3, 0.4, 0.61, 0.71}, {0.4, 0.57, 0.73, 0.95}};

    /** The floors that show through in Da'at, one country of each: only their ground and what grows on it, never anything built or left there. */
    private static final Countries[] SHOWN = {Countries.KETER_DRIFTS, Countries.CHOKMAH_STARFIELDS, Countries.BINAH_WEEPING, Countries.CHESED_MEADOW, Countries.GEVURAH_CINDER, Countries.TIFERET_BLACK, Countries.NETZACH_VINTAGE, Countries.YESOD_HIGH};

    /** The island of one cell, or null. */
    /** An island's cell, as a key: islands depend only on the seed, so each is worked out once (until there are too many to keep). */
    private record Cell(int slab, long ix, int row, long iz) {}
    private static final int KEEP_ISLANDS = 1 << 15;
    private final ConcurrentHashMap<Cell, java.util.Optional<Island>> known = new ConcurrentHashMap<>();

    Island island(int slab, long ix, int row, long iz) {
        Cell at = new Cell(slab, ix, row, iz);
        var had = known.get(at);
        if (had == null) {
            if (known.size() > KEEP_ISLANDS) known.clear();
            known.put(at, had = java.util.Optional.ofNullable(work(slab, ix, row, iz)));
        }
        return had.orElse(null);
    }

    private Island work(int slab, long ix, int row, long iz) {
        int c = cell(slab), v = cellHeight(slab);
        double off = shiftX(slab, row), offZ = shiftZ(slab, row);
        long h = mix(seed, ix * 31 + slab, row, iz);
        boolean arrival = slab == KETER && row == 0 && ix == 0 && iz == 0;
        // Da'at has three depths: hope at the top, almost nothing in the middle, and the groves mostly at the bottom.
        int depth = Math.clamp((int) ((24 + (row + 0.5) * v) / 200), 0, 2);
        if (slab == DAAT && unit(h, 0) > DAAT_ISLANDS[depth]) return null;
        Rows rows = rows(slab);
        double k = unit(h, 1), r = slab == DAAT ? 13 + 13 * k : rows.least + (rows.most - rows.least) * Math.pow(k, 1.3);
        Kind kind;
        double pick = unit(h, 2);
        // Whatever is counted by the distance between them (camps, libraries, shrines, hospices) has a chance to match how many islands there are.
        if (slab == KETER) {
            kind = pick < 0.04 ? Kind.SHARD_ISLET : pick < 0.07 ? Kind.REMNANT : pick < 0.085 ? Kind.POOL : Kind.ISLET;
        } else if (slab == BINAH) {
            kind = pick < GRAVEYARDS ? Kind.GRAVEYARD : pick < GRAVEYARDS + 0.067 ? Kind.WEEPING : pick < GRAVEYARDS + 0.067 + BARROWS ? Kind.BARROW : pick < GRAVEYARDS + 0.0695 + BARROWS ? Kind.CAMP : pick < 0.4 ? Kind.TARN : Kind.NIGHT;
        } else if (slab == DAAT) {
            double[] of = DAAT_KINDS[depth];
            kind = pick < of[0] ? Kind.DOUBT : pick < of[1] ? Kind.DOUBT_CAMP : pick < of[2] ? Kind.DOUBT_WOOD : pick < of[3] ? Kind.DOUBT_GROVE : Kind.BORROWED;
            if (kind == Kind.DOUBT_GROVE) r = Math.max(r, 21);
            if (kind == Kind.BORROWED) r = 13 + 5 * k;
        } else if (slab == CHESED) {
            kind = pick < 0.14 ? Kind.RAIN : pick < 0.168 ? Kind.THUNDER : pick < 0.25 ? Kind.ICE : pick < 0.285 ? Kind.MEADOW : pick < 0.345 ? Kind.SCAR : pick < 0.35 ? Kind.SHRINE
                    : pick < 0.357 ? Kind.HOSPICE : pick < 0.362 ? Kind.CAMP : Kind.LOAM;
        } else if (slab == GEVURAH) {
            kind = pick < 0.16 ? Kind.CINDER : pick < 0.2 ? Kind.VENT : pick < 0.3 ? Kind.BLADES : pick < 0.367 ? Kind.SOUL : pick < 0.407 ? Kind.SLAG : pick < 0.4095 ? Kind.CAMP : pick < 0.4135 ? Kind.TRIAL : Kind.SCORCHED;
        } else if (slab == TIFERET) {
            kind = pick < 0.02 ? Kind.STATUES : pick < 0.04 ? Kind.GROVE : pick < 0.0425 ? Kind.CAMP : Kind.MARBLE;
        } else if (slab == NETZACH) {
            kind = pick < 0.01 ? Kind.HEDGES : pick < 0.02 ? Kind.FOUNTAIN : pick < 0.03 ? Kind.GLASSHOUSE : pick < 0.04 ? Kind.MONSTER : pick < 0.05 ? Kind.FALLEN : pick < 0.06 ? Kind.ROOST
                    : pick < 0.069 ? Kind.TOWER : pick < 0.084 ? Kind.SERPENT : pick < 0.089 ? Kind.CAMP : pick < 0.094 && !camped(slab, ix, row, iz) ? Kind.MIRE : Kind.GARDEN;
        } else if (slab == YESOD) {
            // The tide comes up over the lowest row, and what the tide is for stands there.
            kind = pick < 0.02 ? Kind.CAMP : pick < 0.05 ? Kind.GRANARIES : pick < 0.08 ? Kind.DREAMING : pick < 0.12 ? Kind.IVORY : pick < 0.15 ? Kind.OBSERVATORY : pick < 0.18 ? Kind.MILLS : pick < 0.18 + WELLS ? Kind.WELL
                    : pick >= 0.4 && pick < 0.62 && row == YESOD_DEEP - 1 ? unit(h, 10) < 0.6 ? Kind.STEPWELL : Kind.MOUNT : Kind.MOONROCK;
        } else {
            kind = pick < 0.1 ? Kind.STARFIELD : pick < 0.125 ? Kind.WHEEL : pick < 0.128 ? Kind.STACKS : pick < 0.128 + CHOKMAH_CAMPS ? Kind.CAMP : Kind.DUST;
        }
        Countries country = slab == TIFERET ? null : Countries.at(this, slab, ix * (double) c + off + c * 0.5, 0, iz * (double) c + offZ + c * 0.5);
        if (slab == BINAH || slab == CHESED || slab == GEVURAH) kind = local(slab, ix, row, iz, h, kind, country);
        // The shares that make a country what it is. What is hard to find is as hard to find in all three.
        double own = unit(h, 302);
        if (kind == Kind.ISLET && country == Countries.KETER_SHARDS && own < 0.3) kind = Kind.SHARD_ISLET;
        if (kind == Kind.DUST && country == Countries.CHOKMAH_STARFIELDS && own < 0.42) kind = Kind.STARFIELD;
        if (kind == Kind.STARFIELD && country == Countries.CHOKMAH_WHEELYARD && own < 0.7) kind = Kind.DUST;
        if (kind == Kind.DUST && country == Countries.CHOKMAH_WHEELYARD && own < 0.05) kind = Kind.WHEEL;
        if (kind == Kind.GROVE) r = GROVE;
        // Room round the shelves for what else was left there.
        if (kind == Kind.STACKS) r = Math.max(r, 54);
        // A building has as much island as it needs.
        int work = country == null || arrival || !plain(kind) ? -1 : Finds.building(country, unit(h, 304));
        if (work >= 0) r = Math.max(r, Spots.on(slab) ? Math.min(Finds.ALL.get(work).level() * 1.4 + 10, Math.max(rows.most, Finds.ALL.get(work).level() * 1.4)) : Finds.ALL.get(work).level() * 1.4);
        if (arrival) {
            kind = Kind.ARRIVAL;
            r = 22;
        }
        double slack = slab == DAAT ? c * 0.5 - r - 3 : STRAY, slackY = v * (slab == DAAT ? 0.32 : 0.15);
        double x = arrival ? 0.5 : ix * (double) c + off + c * 0.5 + range(h, 3, -slack, slack);
        double z = arrival ? 0.5 : iz * (double) c + offZ + c * 0.5 + range(h, 4, -slack, slack);
        // The arrival island's own cell is centred on the origin's corner; keep its neighbours from burying it.
        if (slab == KETER && row <= 2 && !arrival && x * x + z * z < Math.pow(r + 26, 2)) return null;
        double y = Math.floor(Slabs.LAND_MAX_Y - 24 - row * (double) v - v * 0.5 + (arrival ? 0 : range(h, 5, -slackY, slackY)));
        if (slab == BINAH && y < SEA_Y + 44) {
            // The lowest islands stand in the sea like real ones, far enough apart that most of it is open water.
            if (y < SEA_Y - 40 || kind != Kind.GRAVEYARD && unit(h, 7) > 0.45) return null;
            y = SEA_Y + 3;
        }
        double thick = kind == Kind.STARFIELD ? 8 + 7 * unit(h, 6) : slab == DAAT ? r * 2 * range(h, 6, 0.4, 0.8) : range(h, 6, 13, 26);
        if (y - thick < Slabs.landMinY(slab)) thick = Math.max(4, y - Slabs.landMinY(slab));
        if (slab == TIFERET) {
            // The Hearts stand clear of everything, and so do their roots.
            Hearts.Heart h1 = hearts.at((long) Math.floor(x / Hearts.CELL), (long) Math.floor(z / Hearts.CELL));
            double out = hypot(h1.x() - x, h1.z() - z);
            if (out < h1.r() + r + 46 && y > h1.y() - h1.r() - 60 && y - thick < h1.y() + h1.r() + 150 || out < r * 1.3 + 40 && y < h1.y()) return null;
            // Nobody camps in sight of a Heart, living or dead.
            if (kind == Kind.CAMP && h1.distance(x, y, z) < Hearts.COUNTRY + 60) kind = Kind.MARBLE;
        }
        if (slab == CHESED) for (Island p : palaces(x, z, x, z, y, y, r * 1.24 + 4)) if (crowds(p, x, y, z, r * 1.24 + 4, thick)) return null;
        // The root comes down through the whole floor, and nothing grows into it.
        if (slab == NETZACH) {
            Hearts.Heart h1 = hearts.at((long) Math.floor(x / Hearts.CELL), (long) Math.floor(z / Hearts.CELL));
            double out = hypot(h1.x() - x, h1.z() - z);
            if (out < r * 1.3 + 34 || out < ROOTFALL * 1.3 + r * 1.3 && y > Hearts.LANDING - 90) return null;
        }
        if (slab == YESOD) {
            Hearts.Heart h1 = hearts.at((long) Math.floor(x / Hearts.CELL), (long) Math.floor(z / Hearts.CELL));
            if (hypot(h1.x() - x, h1.z() - z) < r * 1.3 + 30) return null;
        }
        boolean scorched = false;
        if (slab == CHOKMAH) {
            for (Star s : stars(slab, x - 90, y - 90, z - 90, x + 90, y + 90, z + 90)) {
                double d = Math.sqrt(sq(s.x - x) + sq(s.y - (y - thick * 0.3)) + sq(s.z - z));
                if (d < r + s.r + 7) r = d - s.r - 7;
                if (r < (country == Countries.CHOKMAH_BURNING ? 9 : 14)) return null;
                if (d < r + BURN + 2) scorched = true;
            }
            if (scorched && kind != Kind.WHEEL) kind = Kind.DUST;
        }
        if (slab == TIFERET) country = Countries.at(this, slab, x, y, z);
        // Tiferet's countries follow its Hearts, and are only known once the island's place is.
        if (slab == TIFERET && country != null && plain(kind)) {
            work = Finds.building(country, unit(h, 304));
            if (work >= 0 && r < Finds.ALL.get(work).level() * 1.3) work = -1;
        }
        int find = work >= 0 && !scorched && r >= Finds.ALL.get(work).level() * 1.25 ? work : country == null || scorched || r < 24 || !plain(kind) || unit(h, 303) >= Finds.share(slab) ? -1 : Finds.pick(country, ix, row, iz, r, unit(h, 306));
        if (slab == DAAT) find = kind == Kind.DOUBT && r > 15 && unit(h, 303) < 0.4 ? Finds.doubt(unit(h, 305)) : -1;
        if (kind == Kind.BORROWED) country = SHOWN[(int) (unit(h, 305) * SHOWN.length)];
        Kind bare = kind;
        if (find >= 0) kind = Kind.FIND;
        Form form = country == null || find >= 0 && (!Spots.on(slab) || Finds.ALL.get(find).share() > 0) || flat(kind) > 0 || !shaped(kind) ? Form.PLAIN : country.form(h);
        // A shape with a piece out of it is made of a bigger island, so there's as much to land on.
        if (!scorched && (form == Form.RING || form == Form.CLEFT || form == Form.CRESCENT || form == Form.TWIN || form == Form.LONG)) r = Math.min(rows.most, r * 1.2);
        if (country != null && find < 0 && !scorched && !arrival && r >= 22 && plain(kind) && OddShapes.at(slab, ix, row, iz) != null) {
            form = OddShapes.at(slab, ix, row, iz);
            Star s = OddShapes.faces(form) ? nearestStar(slab, x, y, z, 700) : null;
            if (s != null) h = OddShapes.turned(h, Math.atan2(s.z - z, s.x - x));
        }
        Island made = new Island(slab, x, y, z, r, thick, kind, scorched, h, country, form, find, seed == 0 ? 1 : seed);
        // If there's no room for it on ground of that shape, it's on ground of no shape in particular, or nowhere.
        if (find >= 0 && Spots.of(made).isEmpty()) made = new Island(slab, x, y, z, r, thick, kind, scorched, h, country, Form.PLAIN, find, seed == 0 ? 1 : seed);
        if (find >= 0 && Spots.of(made).isEmpty()) made = new Island(slab, x, y, z, r, thick, bare, scorched, h, country, Form.PLAIN, -1, seed == 0 ? 1 : seed);
        return made;
    }

    /** Ordinary ground, which one of the small finds may stand on. */
    private static boolean plain(Kind kind) {
        return switch (kind) {
            case ISLET, DUST, NIGHT, LOAM, RAIN, SCAR, SCORCHED, SOUL, MARBLE, GARDEN, MOONROCK -> true;
            default -> false;
        };
    }

    /** Whether an island of a kind comes in all of its country's shapes. */
    private static boolean shaped(Kind kind) {
        return plain(kind) || kind == Kind.FIND || kind == Kind.SHARD_ISLET || kind == Kind.THUNDER || kind == Kind.WEEPING || kind == Kind.STARFIELD || kind == Kind.MEADOW;
    }

    static final double ROOTFALL = 38;

    /** The ground round the foot of a hollow root, where whoever comes down from Tiferet steps out into Netzach. */
    static Island rootfall(Hearts.Heart h) {
        return new Island(NETZACH, h.x(), Hearts.LANDING, h.z(), ROOTFALL, 34, Kind.ROOTFALL, false, mix(h.hash(), 7, 0x526F6F74L, 1));
    }

    /**
     * Binah's share of graveyards and barrows, as data for tuning (abyss-findability-rule.md, Binah, 25 December). Graveyards were about 1 island in 5
     * once the graveyard region was counted; now about 1 in 20, most of them in that region (measured 5.1%). Barrows were found in 3 minutes by the slowed player; now
     * about six times rarer. Chokmah's camps are up by half.
     */
    static final double GRAVEYARDS = 0.005, BARROWS = 0.004, CHOKMAH_CAMPS = 0.0025;

    /** Turns about two thirds of a floor's plain islands into whatever its region of its country is made of. */
    private Kind local(int slab, long ix, int row, long iz, long h, Kind kind, Countries country) {
        if (kind != Kind.LOAM && kind != Kind.SCORCHED && kind != Kind.NIGHT && kind != Kind.TARN && kind != Kind.RAIN) return kind;
        if (Math.floorMod(ix + iz + row, 2) == 1 && unit(h, 8) >= 0.35) return kind;
        return country.mix(region(slab, ix * (double) cell(slab), -row * (double) cellHeight(slab), iz * (double) cell(slab)))[unit(h, 9) < 0.7 ? 0 : 1];
    }

    /** Which of four regions a place is in: that of the nearest of a scatter of points. */
    private int region(int slab, double x, double y, double z) {
        long a = (long) Math.floor(x / REGION), b = (long) Math.floor(y / REGION_DEEP), c = (long) Math.floor(z / REGION);
        double best = Double.MAX_VALUE;
        int found = 0;
        for (long i = a - 1; i <= a + 1; i++)
            for (long j = b - 1; j <= b + 1; j++)
                for (long k = c - 1; k <= c + 1; k++) {
                    long h = mix(seed ^ 0x524547L, i * 31 + slab, j, k);
                    double d = sq((i + unit(h, 0)) * REGION - x) + sq((j + unit(h, 1)) * REGION_DEEP - y) + sq((k + unit(h, 2)) * REGION - z);
                    if (d < best) {
                        best = d;
                        found = (int) (unit(h, 3) * 4);
                    }
                }
        return found;
    }

    private static double sq(double v) {
        return v * v;
    }

    /** How far out from the middle an island's ground is level, for whatever is built there. */
    /** Whether a fountain court stands alone on an island. Most are in palaces. */
    static boolean court(Island i) {
        return i.kind() == Kind.LOAM && i.r() >= 17 && unit(i.hash(), 98) < 0.03;
    }

    public static double flat(Island i) {
        return i.find >= 0 ? Finds.ALL.get(i.find).level() : vault(i) ? 11 : court(i) ? 12 : flat(i.kind);
    }

    static double flat(Kind kind) {
        return switch (kind) {
            case ARRIVAL -> 11;
            case REMNANT -> 9;
            case POOL -> 7;
            case CAMP -> 9;
            case TRIAL -> 11;
            case STACKS -> 24;
            case GRAVEYARD -> 25;
            case BARROW -> 17;
            case GROVE -> 24;
            case TARN, ICE, SHRINE, CINDER, VENT, STATUES -> 9;
            case SLAG -> 21;
            case HOSPICE, GLASSHOUSE, FOUNTAIN, MONSTER, FALLEN -> 15;
            case HEDGES -> 23;
            case ROOTFALL -> 22;
            case MIRE -> 20;
            case TOWER -> 14;
            case SERPENT -> 9;
            case ROOST -> 5;
            case GRANARIES -> 17;
            case STEPWELL -> 19;
            case DREAMING, IVORY -> 15;
            case OBSERVATORY -> 20;
            case MILLS -> 13;
            case MOUNT -> 21;
            case WELL -> 4;
            case DOUBT, DOUBT_CAMP, DOUBT_WOOD -> 6;
            case DOUBT_GROVE -> 10;
            case BORROWED -> 3;
            case PALACE -> Palace.LEVEL;
            default -> 0;
        };
    }

    /** Whether one of Yesod's plain islands has a vault on it, that opens at the half Moon. Never where the tide would be over it then. */
    static boolean vault(Island i) {
        double k = unit(i.hash, 270);
        return i.kind == Kind.MOONROCK && k >= 0.72 && k < 0.8 && i.y > (Moon.LOW_TIDE + Moon.HIGH_TIDE) / 2 + 6;
    }

    /** The last columns worked out. Making one chunk asks for the same ones many times over: for its ground, its growths, its vines. */
    private static final class Columns {
        static final int SIZE = 16384;
        final Island[] island = new Island[SIZE];
        final double[] x = new double[SIZE], z = new double[SIZE];
        final int[][] land = new int[SIZE][];
        /** The last island asked about, and how much of its middle is level. */
        Island last;
        double level;
        List<Spots.Spot> spots = List.of();

        void of(Island i) {
            if (i == last) return;
            // What an island was given stands where it found room, and only other things are in the middle.
            spots = Spots.of(i);
            level = i.find >= 0 ? 0 : flat(i);
            last = i;
        }
    }

    private static final ThreadLocal<Columns> COLUMNS = ThreadLocal.withInitial(Columns::new);

    /** The land of an island in one column: {top, bottom} (both inclusive, and not to be written to), or null where there's none. */
    public static int[] column(Island i, double x, double z) {
        double dx = x - i.x, dz = z - i.z, far = i.r * 1.3 + 1;
        if (dx * dx + dz * dz > far * far) return null;
        Columns had = COLUMNS.get();
        int at = (int) ((long) Math.floor(x) & 31 | ((long) Math.floor(z) & 31) << 5 | (i.hash & 15) << 10);
        if (had.island[at] == i && had.x[at] == x && had.z[at] == z) return had.land[at];
        had.of(i);
        int[] land = OldKingdom.shaped(i, x, z, workOut(i, x, z, had.level, had.spots), had.spots);
        had.island[at] = i;
        had.x[at] = x;
        had.z[at] = z;
        had.land[at] = land;
        return land;
    }

    /** The same before anything had its ground made level, but for what stands in the middle. */
    static int[] wild(Island i, double x, double z) {
        return OldKingdom.shaped(i, x, z, base(i, x, z), List.of());
    }

    /** The same before anybody lived there. */
    static int[] base(Island i, double x, double z) {
        return workOut(i, x, z, i.find >= 0 ? 0 : flat(i), List.of());
    }

    private static int[] workOut(Island i, double x, double z, double level, List<Spots.Spot> spots) {
        double dx = x - i.x, dz = z - i.z;
        double d = Math.sqrt(dx * dx + dz * dz);
        if (d > i.r * 1.3 + 1 || i.find >= 0 && Finds.adrift(i.find)) return null;
        if (i.form.odd()) return OddShapes.column(i, x, z);
        // A ragged outline: the radius wanders with the direction, more on bigger islands.
        double edge = i.r * (0.74 + 0.5 * noise(i.hash, 40 + dx / i.r * 1.6, 40 + dz / i.r * 1.6)) + (noise(i.hash + 1, x / 5, z / 5) - 0.5) * 3;
        // A palace's island is a whole country, and nearly round.
        if (i.kind == Kind.PALACE) edge = i.r * (0.9 + 0.2 * noise(i.hash, 40 + dx / 45, 40 + dz / 45)) + (noise(i.hash + 1, x / 5, z / 5) - 0.5) * 3;
        double k = d / Math.max(2, edge), sunk = 0;
        if (k >= 1) return null;
        double lift = 0;
        Form form = i.form;
        if (form != Form.PLAIN && form != Form.BROKEN) {
            double a = unit(i.hash, 42) * Math.PI * 2, u = (dx * Math.cos(a) + dz * Math.sin(a)) / i.r, v = (dz * Math.cos(a) - dx * Math.sin(a)) / i.r, wander = noise(i.hash + 5, x / 9, z / 9) - 0.5;
            switch (form) {
                case RING -> {
                    // A hole through the middle, to one side of it.
                    double hole = hypot(u - 0.1, v) + wander * 0.12, wide = 0.26 + 0.1 * unit(i.hash, 43);
                    if (hole < wide) return null;
                    k = Math.max(k, 1 - (hole - wide) / 0.4);
                }
                case BOWL -> lift = k < 0.72 ? -(i.r * 0.2) * (1 - sq(k / 0.72)) + wander * 2 : 2.4 * Math.sin((k - 0.72) / 0.28 * Math.PI);
                case STEPS -> {
                    // Terraces, going down from one side to the other.
                    int high = 2 + (int) (unit(i.hash, 43) * 3);
                    lift = Math.floor((u + wander * 0.25) * 3.2) * high;
                }
                case STACK -> {
                    double crag = hypot(u + 0.12, v) + wander * 0.16, wide = 0.2 + 0.14 * unit(i.hash, 43);
                    if (crag < wide) lift = (10 + 17 * unit(i.hash, 44)) * Math.min(1, (wide - crag) / 0.09) + wander * 5;
                }
                case CLEFT -> {
                    double off = u + Math.sin(v * 3 + i.hash % 5) * 0.13 + wander * 0.1, wide = 0.05 + 0.05 * unit(i.hash, 43);
                    if (Math.abs(off) < wide) return null;
                    if (off > 0) lift = -range(i.hash, 44, 2, 8);
                    k = Math.max(k, 1 - (Math.abs(off) - wide) / 0.35);
                }
                case CRESCENT -> {
                    double bite = hypot(u - 0.52, v) + wander * 0.1;
                    if (bite < 0.5) return null;
                    k = Math.max(k, 1 - (bite - 0.5) / 0.35);
                }
                case TWIN -> {
                    // Two islands and a neck between them, thin enough to see under.
                    double each = Math.min(hypot(u - 0.52, v), hypot(u + 0.52, v)) + wander * 0.08, neck = Math.abs(v + wander * 0.12);
                    if (each > 0.46 && (neck > 0.09 || Math.abs(u) > 0.6)) return null;
                    double self = each > 0.46 ? 0.9 : each / 0.46;
                    k = Math.max(k, self);
                    if (each > 0.4) lift = -1.5;
                    if (u > 0) lift -= range(i.hash, 44, 0, 4) * Math.clamp((u - 0.1) / 0.2, 0, 1);
                }
                case LONG -> {
                    double across = Math.abs(v + Math.sin(u * 2.4 + i.hash % 7) * 0.12) / 0.42 + wander * 0.25;
                    if (across >= 1) return null;
                    k = Math.max(k, across);
                }
                case SHELF -> lift = u + wander * 0.3 > 0.02 ? range(i.hash, 44, 5, 11) : 0;
                case DOME -> lift = i.r * 0.24 * (1 - k * k);
                default -> {}
            }
        }
        if (form == Form.BROKEN) {
            // The nearest of the pieces is the one this belongs to. Halfway to the next is a crack, a jump wide.
            double near = Double.MAX_VALUE, next = Double.MAX_VALUE;
            int n = 3 + (int) (unit(i.hash, 41) * 3), piece = 0;
            for (int j = 0; j < n; j++) {
                double a = (j + 0.7 * unit(i.hash, 50 + j)) / n * Math.PI * 2, out = i.r * range(i.hash, 60 + j, 0.35, 0.7);
                double to = hypot(dx - Math.cos(a) * out, dz - Math.sin(a) * out);
                if (to < near) {
                    next = near;
                    near = to;
                    piece = j;
                } else if (to < next) next = to;
            }
            double rim = (next - near) * 0.5 - 0.8 - 1.4 * noise(i.hash + 4, x / 7, z / 7);
            if (rim <= 0) return null;
            k = Math.max(k, 1 - rim / (i.r * 0.4));
            sunk = range(i.hash, 70 + piece, 0, 7);
        }
        double roll = i.kind == Kind.STARFIELD || i.kind == Kind.STACKS || i.kind == Kind.ARRIVAL || i.kind == Kind.CAMP || i.kind == Kind.GRAVEYARD || i.kind == Kind.MEADOW || i.kind == Kind.BLADES || i.kind == Kind.SLAG ? 1.2 : i.slab == YESOD ? 2.6 : Math.min(5, i.r * 0.2);
        if (i.kind == Kind.PALACE) {
            // The road to its gate runs level.
            double[] way = palaceRoad(i);
            if (dx * way[0] + dz * way[1] > 0) roll *= Math.clamp((Math.abs(dx * way[1] - dz * way[0]) - 5) / 20, 0.05, 1);
        }
        double top = i.y - sunk + lift + (noise(i.hash + 2, x / 13, z / 13) - 0.5) * 2 * roll - Math.pow(k, 6) * 2;
        // Underneath, an inverted ragged cone: thin at the rim, with spurs hanging where the noise runs high.
        double cone = Math.pow(1 - k, i.slab == DAAT ? 0.75 : 1.2);
        double spur = noise(i.hash + 3, x / 6, z / 6);
        double under = 2 + i.thick * cone * (0.55 + 0.6 * spur * spur) + (spur > 0.72 ? (spur - 0.72) * i.thick * 0.9 : 0);
        if (d < level + 5 && level > 0) {
            double blend = Math.clamp((d - level) / 5, 0, 1);
            top = (i.y + 0.5) * (1 - blend) + top * blend;
        }
        // Each pulls the land to its own height, and only as far as the others let it, so that one's edge never tilts what another stands on.
        double wild = top;
        double[] rest = new double[spots.size()];
        for (int n = 0; n < rest.length; n++) {
            Spots.Spot s = spots.get(n);
            // Off the middle, the level ground has a ragged edge and runs out slowly, so that it isn't a plate.
            boolean loose = s.x() != i.x || s.z() != i.z;
            double off = s.to(x, z) + (loose ? (noise(i.hash + 8, x / 4, z / 4) - 0.3) * 2.5 : 0), wide = loose ? 8 : 5;
            double blend = Math.clamp((off - s.level()) / wide, 0, 1);
            rest[n] = loose ? blend * blend * (3 - 2 * blend) : blend;
        }
        for (int n = 0; n < rest.length; n++) {
            if (rest[n] >= 1) continue;
            double pull = 1 - rest[n];
            for (int o = 0; o < rest.length; o++) if (o != n) pull *= rest[o];
            top += (spots.get(n).y() + 0.5 - wild) * pull;
        }
        int hi = (int) Math.floor(top), lo = (int) Math.floor(top - Math.max((i.kind == Kind.POOL || i.kind == Kind.CINDER || i.kind == Kind.VENT) && d < 8 || i.kind == Kind.SLAG && d < 22 ? 6 : 1, under));
        return new int[] {hi, lo};
    }

    // ---- Halo shards (Keter) ----

    public List<Arc> shards(int slab, double x0, double z0, double x1, double z1, List<Island> near) {
        List<Arc> out = new ArrayList<>();
        if (slab != KETER) return out;
        for (Island i : near) if (i.kind == Kind.SHARD_ISLET) out.add(rib(i));
        int rows = Slabs.floorDepth(slab) / SHARD_CELL;
        for (long ix = (long) Math.floor((x0 - 110) / SHARD_CELL); ix <= (long) Math.floor((x1 + 110) / SHARD_CELL); ix++)
            for (long iz = (long) Math.floor((z0 - 110) / SHARD_CELL); iz <= (long) Math.floor((z1 + 110) / SHARD_CELL); iz++)
                for (int row = 0; row < rows; row++) {
                    long h = mix(seed, ix, row + 0x48616C6FL, iz);
                    if (unit(h, 0) > 0.55) continue;
                    double[] n = direction(h, 1), u = across(n, unit(h, 3) * Math.PI * 2), v = cross(n, u);
                    double r = range(h, 4, 30, 100), span = range(h, 5, 0.6, Math.PI / 2);
                    double mx = (ix + range(h, 6, 0.2, 0.8)) * SHARD_CELL, mz = (iz + range(h, 7, 0.2, 0.8)) * SHARD_CELL;
                    double my = Slabs.LAND_MAX_Y - 60 - (row + range(h, 8, 0.1, 0.9)) * SHARD_CELL;
                    // The arc's own middle is the point placed, so a shard stays near its cell however big the ring was.
                    double mid = span / 2;
                    double cx = mx - r * (u[0] * Math.cos(mid) + v[0] * Math.sin(mid)), cy = my - r * (u[1] * Math.cos(mid) + v[1] * Math.sin(mid)),
                            cz = mz - r * (u[2] * Math.cos(mid) + v[2] * Math.sin(mid));
                    out.add(new Arc(cx, cy, cz, u, v, n, r, range(h, 9, 3, 7), 0, span, h));
                }
        return out;
    }

    /** A shard fused into an islet: it rises out of the ash like a rib and curls over. */
    static Arc rib(Island i) {
        long h = i.hash + 99;
        double a = unit(h, 0) * Math.PI * 2, r = range(h, 1, 30, 62), lean = range(h, 2, -0.35, 0.35);
        double[] u = {Math.cos(a), 0, Math.sin(a)};
        double[] n0 = {-Math.sin(a), 0, Math.cos(a)};
        double[] v = {n0[0] * Math.sin(lean), Math.cos(lean), n0[2] * Math.sin(lean)};
        double[] n = cross(u, v);
        double px = i.x + u[0] * i.r * 0.35, pz = i.z + u[2] * i.r * 0.35;
        return new Arc(px - r * u[0], i.y - 2, pz - r * u[2], u, v, n, r, range(h, 3, 3.5, 6), -4 / r, range(h, 4, 0.9, 1.5), h);
    }

    // ---- Stars and wheels (Chokmah) ----

    public List<Star> stars(int slab, double x0, double y0, double z0, double x1, double y1, double z1) {
        List<Star> out = new ArrayList<>();
        if (slab != CHOKMAH) return out;
        for (long ix = (long) Math.floor(x0 / STAR_CELL); ix <= (long) Math.floor(x1 / STAR_CELL); ix++)
            for (long iz = (long) Math.floor(z0 / STAR_CELL); iz <= (long) Math.floor(z1 / STAR_CELL); iz++)
                for (Star s : starColumn(ix, iz))
                    if (s.x >= x0 && s.x <= x1 && s.y >= y0 && s.y <= y1 && s.z >= z0 && s.z <= z1) out.add(s);
        return out;
    }

    /** For the tests: these stars and no others over a stretch of (virtual) ground, until {@link #forgetStars}. */
    public void onlyStars(double x0, double z0, double x1, double z1, List<Star> these) {
        for (long ix = (long) Math.floor(x0 / STAR_CELL); ix <= (long) Math.floor(x1 / STAR_CELL); ix++)
            for (long iz = (long) Math.floor(z0 / STAR_CELL); iz <= (long) Math.floor(z1 / STAR_CELL); iz++) {
                long x = ix, z = iz;
                stars.put(ix << 32 ^ (iz & 0xffffffffL), these.stream().filter(s -> (long) Math.floor(s.x / STAR_CELL) == x && (long) Math.floor(s.z / STAR_CELL) == z).toList());
            }
    }

    public void forgetStars() {
        stars.clear();
    }

    private List<Star> starColumn(long ix, long iz) {
        long key = ix << 32 ^ (iz & 0xffffffffL);
        List<Star> known = stars.get(key);
        if (known != null) return known;
        if (stars.size() > 4096) stars.clear();
        List<Star> out = new ArrayList<>();
        int rows = Slabs.floorDepth(CHOKMAH) / STAR_CELL;
        for (int row = 0; row < rows; row++) {
            long h = mix(seed, ix, row + 0x53746172L, iz);
            // Half as many again in the Burning, and fewer anywhere else.
            boolean burning = Countries.at(this, CHOKMAH, (ix + 0.5) * STAR_CELL, 0, (iz + 0.5) * STAR_CELL) == Countries.CHOKMAH_BURNING;
            if (!burning && unit(h, 4) < 0.2) continue;
            for (int two = 0; two < (burning && unit(h, 4) < 0.6 ? 2 : 1); two++) {
                double least = burning ? 0.1 + two * 0.45 : 0.2, most = burning ? 0.45 + two * 0.45 : 0.8;
                out.add(new Star(CHOKMAH, (ix + range(h, two * 5, least, most)) * STAR_CELL, Slabs.LAND_MAX_Y - (row + range(h, 1 + two * 5, least, most)) * STAR_CELL,
                        (iz + range(h, 2 + two * 5, least, most)) * STAR_CELL, range(h, 3 + two * 5, 2.5, 4.5), h + two));
            }
        }
        stars.put(key, List.copyOf(out));
        return out;
    }

    /** The star whose middle is nearest a point, within a distance, or null. */
    public Star nearestStar(int slab, double x, double y, double z, double within) {
        Star best = null;
        double least = within * within;
        for (Star s : stars(slab, x - within, y - within, z - within, x + within, y + within, z + within)) {
            double d = sq(s.x - x) + sq(s.y - y) + sq(s.z - z);
            if (d <= least) {
                least = d;
                best = s;
            }
        }
        return best;
    }

    public List<Wheel> wheels(int slab, double x0, double z0, double x1, double z1, List<Island> near) {
        List<Wheel> out = new ArrayList<>();
        if (slab != CHOKMAH) return out;
        for (Island i : near) if (i.kind == Kind.WHEEL) out.add(wheel(slab, i.x, i.y + 6, i.z, i.hash + 5, false));
        int rows = Slabs.floorDepth(slab) / WHEEL_CELL;
        for (long ix = (long) Math.floor((x0 - 45) / WHEEL_CELL); ix <= (long) Math.floor((x1 + 45) / WHEEL_CELL); ix++)
            for (long iz = (long) Math.floor((z0 - 45) / WHEEL_CELL); iz <= (long) Math.floor((z1 + 45) / WHEEL_CELL); iz++)
                for (int row = 0; row < rows; row++) {
                    long h = mix(seed, ix, row + 0x5768656CL, iz);
                    double x = (ix + range(h, 0, 0.15, 0.85)) * WHEEL_CELL, y = Slabs.LAND_MAX_Y - (row + range(h, 1, 0.15, 0.85)) * WHEEL_CELL, z = (iz + range(h, 2, 0.15, 0.85)) * WHEEL_CELL;
                    if (nearestStar(slab, x, y, z, 70) != null) continue;
                    out.add(wheel(slab, x, y, z, h, true));
                }
        return out;
    }

    /** For tests: the wheel a hash makes, out in the open. */
    public static Wheel testWheel(long h) {
        return wheel(CHOKMAH, 0, 0, 0, h, true);
    }

    private static Wheel wheel(int slab, double x, double y, double z, long h, boolean mayNest) {
        double r = range(h, 10, 15, 38);
        // Nests are chosen, not waited for: about one wheel in eight of those 60 or more across.
        boolean nest = mayNest && r >= 30 && unit(h, 20) < NEST_SHARE;
        double[] axle = direction(h, 11);
        if (nest) {
            // Kept nearly level: its rise is set outright, since scaling it down and normalising again can leave it steep.
            double flat = Math.hypot(axle[0], axle[2]), a = flat < 1e-6 ? unit(h, 22) * Math.PI * 2 : Math.atan2(axle[2], axle[0]);
            axle = new double[] {Math.cos(a), range(h, 23, -0.1, 0.1), Math.sin(a)};
        } else axle[1] *= 0.35;
        normalise(axle);
        double turn = unit(h, 13) * Math.PI * 2, gap = range(h, 14, 0.9, 1.6);
        double[] n1, n2;
        if (nest) {
            // Ring A lies nearly flat: straight up, less the axle's own small rise, then tipped a little about the axle.
            double k = axle[1];
            double[] flat = {-axle[0] * k, 1 - k * k, -axle[2] * k};
            normalise(flat);
            n1 = turned(flat, axle, range(h, 21, -0.14, 0.14));
            n2 = turned(n1, axle, gap);
        } else {
            n1 = across(axle, turn);
            n2 = across(axle, turn + gap);
        }
        // Both planes hold the axle, so the rings cross at its two ends: a wheel within a wheel.
        double miss1 = range(h, 15, 0, 1.2), miss2 = range(h, 16, 0, 2.2);
        double t = range(h, 17, 2, 4);
        return new Wheel(slab, x, y, z, ring(x, y, z, n1, axle, r, t, miss1, h + 1), ring(x, y, z, n2, axle, r * 0.86, t, miss2, h + 2), axle, h, nest);
    }

    /** A unit vector at right angles to an axis, turned about it by an angle. */
    private static double[] turned(double[] v, double[] axis, double angle) {
        double[] w = cross(axis, v);
        double c = Math.cos(angle), s = Math.sin(angle);
        double[] out = {v[0] * c + w[0] * s, v[1] * c + w[1] * s, v[2] * c + w[2] * s};
        normalise(out);
        return out;
    }

    private static Arc ring(double x, double y, double z, double[] n, double[] axle, double r, double t, double miss, long h) {
        return new Arc(x, y, z, axle, cross(n, axle), n, r, t, 0.35 + miss * 0.5, 0.35 + Math.PI * 2 - miss * 0.5, h);
    }

    // ---- Storms (Chesed) ----

    /** A thunderhead: the middle of its cloud, how far out it reaches, its hash, and how wide a calm it has in the middle, or 0. It rains and strikes from the cloud down. */
    public record Storm(double x, double y, double z, double r, long hash, double eye) {
        public Storm(double x, double y, double z, double r, long hash) {
            this(x, y, z, r, hash, 0);
        }

        /** Whether a point is in its rain, or up in the cloud itself. */
        public boolean over(double px, double py, double pz) {
            return py < y + 24 && py > y - STORM_DEEP && sq(px - x) + sq(pz - z) < r * r && !shelters(px, py, pz, 0);
        }

        /** Whether a place is in the calm of its eye, and all of so far round it too. */
        public boolean shelters(double px, double py, double pz, double round) {
            return eye > round && sq(px - x) + sq(pz - z) < sq(eye - round) && py < y + 24 && py > y - STORM_DEEP;
        }
    }

    /** How far out the calm goes round an island that has a storm standing about it, how thick the storm is, and how high its cloud is over the ground. */
    private static final double EYE = 12, EYE_WALL = 62, EYE_UP = 44;
    private static final int EYE_CELL = 256;
    private final ConcurrentHashMap<Long, List<Storm>> eyes = new ConcurrentHashMap<>();

    /** The storms that never move, each round an island with the building for it, whose rain could reach within a distance of a point. */
    private List<Storm> standing(double x, double y, double z, double within) {
        List<Storm> out = new ArrayList<>();
        double reach = within + EYE + EYE_WALL + maxReach(CHESED);
        for (long cx = (long) Math.floor((x - reach) / EYE_CELL); cx <= (long) Math.floor((x + reach) / EYE_CELL); cx++)
            for (long cz = (long) Math.floor((z - reach) / EYE_CELL); cz <= (long) Math.floor((z + reach) / EYE_CELL); cz++)
                for (long cy = (long) Math.floor((y - within - EYE_UP - 24) / EYE_CELL); cy <= (long) Math.floor((y + within + STORM_DEEP - EYE_UP) / EYE_CELL); cy++) {
                    long ax = cx, ay = cy, az = cz;
                    for (Storm s : eyes.computeIfAbsent(mix(seed, cx, cy, cz), k -> eyesIn(ax, ay, az)))
                        if (sq(s.x - x) + sq(s.z - z) <= sq(s.r + within) && y < s.y + 24 + within && y > s.y - STORM_DEEP - within) out.add(s);
                }
        return out;
    }

    /** Whether a place is in the eye of a storm that never moves. */
    public boolean calm(double x, double y, double z) {
        return standing(x, y, z, 1).stream().anyMatch(s -> s.shelters(x, y, z, 0));
    }

    private List<Storm> eyesIn(long cx, long cy, long cz) {
        List<Storm> out = new ArrayList<>();
        double x0 = cx * EYE_CELL, y0 = cy * EYE_CELL, z0 = cz * EYE_CELL;
        for (Island i : islands(CHESED, x0, z0, x0 + EYE_CELL, z0 + EYE_CELL, y0, y0 + EYE_CELL))
            if (i.find == Finds.STORMS_EYE && Math.floor(i.x / EYE_CELL) == cx && Math.floor(i.y / EYE_CELL) == cy && Math.floor(i.z / EYE_CELL) == cz)
                out.add(new Storm(i.x, i.y + EYE_UP, i.z, i.r + EYE + EYE_WALL, i.hash, i.r + EYE));
        return List.copyOf(out);
    }

    /** Storms someone has called, and when each is over. They stay where they were called. */
    private final List<Called> called = new java.util.concurrent.CopyOnWriteArrayList<>();

    private record Called(Storm storm, long until) {}

    public static final double CALLED_R = 20;

    /** Calls a storm down over a circle's rod, at a virtual position, or sends one already there away by giving it a time that's past. */
    public void call(double x, double y, double z, long until) {
        called.removeIf(c -> c.storm.x == x && c.storm.z == z);
        called.add(new Called(new Storm(x, y + 34, z, CALLED_R, mix(seed, (long) x, (long) y, (long) z)), until));
    }

    /** Whether a storm called here is still going. */
    public boolean raging(double time, double x, double y, double z) {
        for (Called c : called) if (c.until > time && c.storm.over(x, y, z)) return true;
        return false;
    }

    /** How far below its cloud a storm still rains and strikes. */
    public static final double STORM_DEEP = 100;
    /** How fast storms drift, in blocks a tick, and how far apart they are. */
    private static final double DRIFT = 0.025;
    private static final int STORM_CELL = 170, STORM_ROW = 160;

    /**
     * Every storm whose rain could reach within a distance of a point, at a moment. Each layer of the floor has its own
     * slow wind, and its storms are fixed in the air that moves with it, so they come on, cross over and go.
     */
    public List<Storm> storms(int slab, double time, double x, double y, double z, double within) {
        List<Storm> out = new ArrayList<>();
        if (slab != CHESED) return out;
        called.removeIf(c -> c.until <= time - 1200);
        for (Called c : called) if (c.until > time && sq(c.storm.x - x) + sq(c.storm.z - z) <= sq(c.storm.r + within) && y < c.storm.y + 24 + within && y > c.storm.y - STORM_DEEP - within) out.add(c.storm);
        List<Storm> standing = standing(x, y, z, within + 120);
        // Two of them can stand side by side, and neither rains in the other's eye.
        if (standing.stream().anyMatch(s -> s.shelters(x, y, z, within))) return out;
        for (Storm s : standing) if (sq(s.x - x) + sq(s.z - z) <= sq(s.r + within) && y < s.y + 24 + within && y > s.y - STORM_DEEP - within) out.add(s);
        double reach = within + 84;
        for (int row = 0; row < Slabs.floorDepth(slab) / STORM_ROW; row++) {
            long wind = mix(seed, row, 0x77696E64L, 1);
            double a = unit(wind, 0) * Math.PI * 2, go = time * DRIFT;
            double ox = Math.cos(a) * go, oz = Math.sin(a) * go;
            double base = Slabs.LAND_MAX_Y - (row + 0.5) * STORM_ROW;
            if (y > base + 100 + within + 24 || y < base - 100 - within - STORM_DEEP) continue;
            for (long ix = (long) Math.floor((x - ox - reach) / STORM_CELL); ix <= (long) Math.floor((x - ox + reach) / STORM_CELL); ix++)
                for (long iz = (long) Math.floor((z - oz - reach) / STORM_CELL); iz <= (long) Math.floor((z - oz + reach) / STORM_CELL); iz++) {
                    long h = mix(seed, ix, row + 0x53746F72L, iz);
                    if (unit(h, 0) > 0.55) continue;
                    double r = range(h, 1, 32, 58);
                    double sx = (ix + range(h, 2, 0.2, 0.8)) * STORM_CELL + ox + Math.sin(time * 0.0011 + h % 100) * 24, sz = (iz + range(h, 3, 0.2, 0.8)) * STORM_CELL + oz + Math.cos(time * 0.0009 + h % 77) * 24;
                    double sy = base + range(h, 4, -70, 70);
                    if (sq(sx - x) + sq(sz - z) > sq(r + within) || y > sy + 24 + within || y < sy - STORM_DEEP - within) continue;
                    // One that drifts into a standing storm is lost in it, and never crosses its eye.
                    if (standing.stream().anyMatch(s -> sq(s.x - sx) + sq(s.z - sz) < sq(s.r) && Math.abs(s.y - sy) < STORM_DEEP + 24)) continue;
                    out.add(new Storm(sx, sy, sz, r, h));
                }
        }
        return out;
    }

    // ---- Hot air (Gevurah) ----

    /** How high the air over a lava pool carries you, how high a vent's jet and a fumarole's reach, and how wide a vent's jet is. */
    public static final double LIFT = 48, JET = 30, SPIT = 4, JET_R = 1.5;

    /** Which part of its round something that erupts is in. */
    public enum Heat { REST, WARN, JET }

    private static Heat heat(long hash, double time, int least, int spread, int warn, int jet) {
        double t = (time + Math.floorMod(hash >>> 21, 100_000L)) % (least + Math.floorMod(hash >>> 7, (long) spread));
        return t < warn ? Heat.WARN : t < warn + jet ? Heat.JET : Heat.REST;
    }

    /** The column of hot air over a lava pool: the middle of the pool's surface, and how wide the column is. */
    public record Thermal(double x, double y, double z, double r, boolean vent, long hash) {
        public boolean lifts(double px, double py, double pz) {
            return py > y - 0.5 && py < y + LIFT && sq(px - x) + sq(pz - z) < r * r;
        }

        /** A vent bubbles hard for 3 seconds, then throws a jet for 4, once every 40 to 90 seconds. */
        public Heat heat(double time) {
            return vent ? AbyssMap.heat(hash, time, 800, 1000, 60, 80) : Heat.REST;
        }
    }

    /** One block of dark lava set flush in the ground, which spits. */
    public record Fumarole(int x, int y, int z, long hash) {
        /** It bubbles for a second and a half and spits for two, once every 8 to 20 seconds. */
        public Heat heat(double time) {
            return AbyssMap.heat(hash, time, 160, 240, 30, 40);
        }
    }

    /** How wide the lava is in the middle of an island that has some, or 0. */
    public static double lava(Island i) {
        return i.kind == Kind.CINDER || i.kind == Kind.VENT ? range(i.hash, 70, 3.5, 6) : i.kind == Kind.SLAG ? 17 : 0;
    }

    /** How many slag lakes have the Smith's floor over them, which no air comes up through (see {@link darktorch.fight.Lairs}). */
    public static final double SMITHIES = 0.135;

    /** The thermals whose columns come within a distance of a point. */
    public List<Thermal> thermals(int slab, double x, double y, double z, double within) {
        List<Thermal> out = new ArrayList<>();
        if (slab != GEVURAH) return out;
        for (Island i : islands(slab, x - within, z - within, x + within, z + within, y - LIFT - within, y + within + 4)) {
            double r = lava(i);
            // A lake's thermal is broad, but it leaves the shore alone.
            if (r > 0 && !(i.kind == Kind.SLAG && unit(i.hash, 77) < SMITHIES)) out.add(new Thermal(Math.floor(i.x) + 0.5, Math.floor(i.y) + 1, Math.floor(i.z) + 0.5, Math.min(r, 12), i.kind == Kind.VENT, i.hash));
        }
        return out;
    }

    /** An island's fumaroles, in loose clusters. */
    private static final int KEEP_VENTS = 1 << 13;
    private static final ConcurrentHashMap<Island, List<Fumarole>> VENTS = new ConcurrentHashMap<>();

    /** An island's vents, worked out once for each island (they follow from it alone). */
    public static List<Fumarole> fumaroles(Island i) {
        var had = VENTS.get(i);
        if (had == null) {
            if (VENTS.size() > KEEP_VENTS) VENTS.clear();
            VENTS.put(i, had = List.copyOf(vents(i)));
        }
        return had;
    }

    private static List<Fumarole> vents(Island i) {
        List<Fumarole> out = new ArrayList<>();
        if (i.kind != Kind.SCORCHED && i.kind != Kind.CINDER && i.kind != Kind.BLADES && i.kind != Kind.SLAG) return out;
        int clusters = i.kind == Kind.SCORCHED ? unit(i.hash, 71) < 0.45 ? 1 : 0 : i.kind == Kind.BLADES ? 2 : 1;
        for (int c = 0; c < clusters; c++) {
            double a = unit(i.hash, 80 + c) * Math.PI * 2, d = i.kind == Kind.SLAG ? 23 : i.kind == Kind.CINDER ? 12 : i.r * range(i.hash, 90 + c, 0.1, 0.6);
            int n = 2 + (int) (unit(i.hash, 100 + c) * 4);
            for (int k = 0; k < n; k++) {
                long h = mix(i.hash, c, k, 0x66756DL);
                int x = (int) Math.floor(i.x + Math.cos(a) * d + range(h, 0, -4.5, 4.5)), z = (int) Math.floor(i.z + Math.sin(a) * d + range(h, 1, -4.5, 4.5));
                int low = Integer.MAX_VALUE;
                // Set level with the lowest ground beside it, so that it never runs.
                for (int dx = -1; dx <= 1 && low != Integer.MIN_VALUE; dx++)
                    for (int dz = -1; dz <= 1; dz++) {
                        int[] at = column(i, x + dx + 0.5, z + dz + 0.5);
                        if (at == null || at[1] > at[0] - 3) {
                            low = Integer.MIN_VALUE;
                            break;
                        }
                        low = Math.min(low, at[0]);
                    }
                double level = flat(i);
                if (low == Integer.MIN_VALUE || level > 0 && hypot(x + 0.5 - i.x, z + 0.5 - i.z) < level + 1.5) continue;
                if (out.stream().anyMatch(f -> Math.abs(f.x - x) < 2 && Math.abs(f.z - z) < 2)) continue;
                out.add(new Fumarole(x, low, z, h));
            }
        }
        return out;
    }

    // ---- The Tree ----

    /** The Tree's wood that could reach a box of virtual x and z. */
    public List<Wood> wood(double x0, double z0, double x1, double z1, double depth0, double depth1) {
        List<Wood> out = new ArrayList<>();
        double reach = 260;
        for (long tx = (long) Math.floor((x0 - reach) / TREE_CELL); tx <= (long) Math.floor((x1 + reach) / TREE_CELL); tx++)
            for (long tz = (long) Math.floor((z0 - reach) / TREE_CELL); tz <= (long) Math.floor((z1 + reach) / TREE_CELL); tz++)
                for (Wood w : tree(tx, tz)) {
                    double r = Math.max(w.r0, w.r1) + 2;
                    if (Math.max(w.x0, w.x1) + r < x0 || Math.min(w.x0, w.x1) - r > x1 || Math.max(w.z0, w.z1) + r < z0 || Math.min(w.z0, w.z1) - r > z1
                            || Math.max(w.d0, w.d1) + r < depth0 || Math.min(w.d0, w.d1) - r > depth1) continue;
                    out.add(w);
                }
        if (depth1 > Slabs.seamDepth(GEVURAH) + STRAIGHT && depth0 < Slabs.seamDepth(TIFERET)) hearts.wood(out, x0, z0, x1, z1);
        if (depth1 > Slabs.seamDepth(TIFERET)) hearts.roots(out, x0, z0, x1, z1);
        return out;
    }

    /** The last length of a cell's trunk, just under Gevurah's veil, or null if the cell has none. */
    Wood foot(long tx, long tz) {
        Wood last = null;
        for (Wood w : tree(tx, tz)) if (w.tier == TRUNK) last = w;
        return last;
    }

    private List<Wood> tree(long tx, long tz) {
        long key = tx << 32 ^ (tz & 0xffffffffL);
        List<Wood> known = trees.get(key);
        if (known != null) return known;
        if (trees.size() > 512) trees.clear();
        List<Wood> built = List.copyOf(grow(tx, tz));
        trees.put(key, built);
        return built;
    }

    /** Where the first trunk near a cell stands and how deep its crown is: {x, depth, z}, or null if the cell has none. */
    public double[] crown(long tx, long tz) {
        for (Wood w : tree(tx, tz)) if (w.tier == TRUNK) return new double[] {w.x0, w.d0, w.z0};
        return null;
    }

    /** The head of a trunk in Keter where something has been left among the thorns: {x, y, z} on Keter's floor, or null. Not the first one, which everybody finds. */
    public int[] thornChest(long tx, long tz) {
        if (tx == 0 && tz == 0 || unit(mix(seed, tx, 0x43686573L, tz), 0) > THORN_CHESTS) return null;
        double[] c = crown(tx, tz);
        return c == null ? null : new int[] {(int) Math.floor(c[0]), (int) Math.floor(Slabs.exactDepth(0, 0) - c[1]) + 1, (int) Math.floor(c[2])};
    }

    /** The share of Keter's trunks with a chest on their heads. */
    private static final double THORN_CHESTS = 0.4;

    /** A trunk where it passes a height: its middle, how thick it is there, and its tree's own hash. */
    public record Trunk(double x, double z, double r, long hash) {}

    private Trunk pass(long tx, long tz, double depth) {
        for (Wood w : tree(tx, tz)) {
            if (w.tier != TRUNK || depth < w.d0 || depth >= w.d1) continue;
            double t = (depth - w.d0) / (w.d1 - w.d0);
            return new Trunk(w.x0 + (w.x1 - w.x0) * t, w.z0 + (w.z1 - w.z0) * t, w.r0 + (w.r1 - w.r0) * t, mix(seed, tx, 0x5472756EL, tz));
        }
        return null;
    }

    /** The nearest trunk to a virtual position at a height in a slab, or null if none's within the distance. */
    public Trunk trunk(int slab, double y, double x, double z, double within) {
        Trunk best = null;
        double least = within * within, depth = Slabs.exactDepth(slab, y);
        for (long tx = (long) Math.floor((x - within - 200) / TREE_CELL); tx <= (long) Math.floor((x + within + 200) / TREE_CELL); tx++)
            for (long tz = (long) Math.floor((z - within - 200) / TREE_CELL); tz <= (long) Math.floor((z + within + 200) / TREE_CELL); tz++) {
                Trunk t = pass(tx, tz, depth);
                if (t == null || sq(t.x - x) + sq(t.z - z) > least) continue;
                least = sq(t.x - x) + sq(t.z - z);
                best = t;
            }
        return best;
    }

    /** The nearest crown to look towards, or somewhere due south where there's none about. */
    double[] nearestCrown(double x, double z) {
        double[] best = null;
        long cx = (long) Math.floor(x / TREE_CELL), cz = (long) Math.floor(z / TREE_CELL);
        for (long tx = cx - 3; tx <= cx + 3; tx++)
            for (long tz = cz - 3; tz <= cz + 3; tz++) {
                double[] c = crown(tx, tz);
                if (c != null && hypot(c[0] - x, c[2] - z) > 30 && (best == null || hypot(c[0] - x, c[2] - z) < hypot(best[0] - x, best[2] - z))) best = c;
            }
        return best != null ? best : new double[] {x, 0, z + 100};
    }

    private List<Wood> grow(long tx, long tz) {
        List<Wood> out = new ArrayList<>();
        long h = mix(seed, tx, 0x54726565L, tz);
        boolean first = tx == 0 && tz == 0;
        if (!first && unit(h, 0) > 0.34) return out;
        // The cell nearest the arrival island always has its trunk, a walk (and a few leaps) away.
        double x = first ? 118 : (tx + range(h, 1, 0.15, 0.85)) * TREE_CELL, z = first ? 74 : (tz + range(h, 2, 0.15, 0.85)) * TREE_CELL;
        double girth = first ? 13 : range(h, 3, 10, 22);
        double keterTop = Slabs.depth(0, Slabs.LAND_MAX_Y), keterEnd = keterTop + Slabs.floorDepth(0);
        double top = keterTop + (first ? 90 : range(h, 4, 40, 800));
        double chokmahTop = Slabs.depth(1, Slabs.LAND_MAX_Y), end = Slabs.seamDepth(GEVURAH) + STRAIGHT;
        // The trunk: smooth in Keter, long straight runs with sharp corners in Chokmah.
        double d = top, r = girth * 0.8;
        int step = 0;
        while (d < end) {
            boolean angular = d > keterEnd + 150;
            // It's straight and square-cornered through Chokmah and Binah, and gnarled again below them.
            boolean below = d > Slabs.seamDepth(BINAH);
            boolean gulf = below && d < Slabs.seamDepth(DAAT);
            if (below) angular = false;
            double len = angular ? range(h, 1000 + step, 90, 200) : below ? range(h, 1000 + step, 36, 58) : 34;
            double swing = angular ? 26 : 7;
            double nx = x + range(h, 2000 + step, -swing, swing), nz = z + range(h, 3000 + step, -swing, swing);
            double nr = Math.min(girth, r + girth * 0.05);
            // Through a veil it runs dead straight, so whoever climbs its bark blind never meets a ledge.
            for (int k = 0; k <= 5; k++) {
                double in = Slabs.seamDepth(k) - STRAIGHT, past = Slabs.seamDepth(k) + STRAIGHT;
                if (d >= in && d < past) {
                    nx = x;
                    nz = z;
                    nr = r;
                    len = past - d;
                } else if (d < in && d + len > in) len = in - d;
            }
            out.add(new Wood(x, d, z, r, nx, d + len, nz, nr, TRUNK));
            boolean inVeil = Slabs.cloud(0, Slabs.yAt(0, (long) d)) > 0 && d < chokmahTop + 40;
            for (int k = 1; k <= 5; k++) inVeil |= Math.abs(d + len / 2 - Slabs.seamDepth(k)) < Slabs.VEIL_HALF + 40;
            boolean weeps = d > Slabs.seamDepth(1) && !below, drowned = !below && d + len > Slabs.depth(BINAH, SEA_Y) - 60 || gulf && d + len > Slabs.depth(DAAT, Slabs.landMinY(DAAT)) - 30;
            if (step > 1 && !inVeil && !drowned && (angular || gulf || below && step % 4 == 0 || !below && step % 3 == 0)) bough(out, mix(h, step, 1, 2), (x + nx) / 2, d + len / 2, (z + nz) / 2, girth, angular, weeps);
            x = nx;
            z = nz;
            r = nr;
            d += len;
            step++;
        }
        // The crown of thorns: the trunk's top breaks into a jagged splay of bare spikes.
        Wood head = out.get(0);
        int spikes = 9 + (int) (unit(h, 5) * 6);
        for (int s = 0; s < spikes; s++) {
            double a = (s + range(h, 100 + s, -0.3, 0.3)) / spikes * Math.PI * 2, out1 = range(h, 200 + s, 0.25, 1.1), len = girth * range(h, 300 + s, 1.6, 3.8);
            double sx = head.x0 + Math.cos(a) * r * 0.45, sz = head.z0 + Math.sin(a) * r * 0.45, sd = head.d0 + 4;
            double tipR = girth * 0.26;
            for (int p = 0; p < 4; p++) {
                double lean = out1 * (1 - p * 0.28);
                double ex = sx + Math.cos(a) * len / 4 * lean, ez = sz + Math.sin(a) * len / 4 * lean, ed = sd - len / 4;
                double er = girth * 0.26 * (1 - (p + 1) / 4.0) + 0.35;
                out.add(new Wood(sx, sd, sz, tipR, ex, ed, ez, er, SPIKE));
                sx = ex;
                sz = ez;
                sd = ed;
                tipR = er;
            }
        }
        return out;
    }

    static void bough(List<Wood> out, long h, double x, double d, double z, double girth, boolean angular, boolean weeps) {
        double a = unit(h, 0) * Math.PI * 2, rise = range(h, 1, -0.45, 0.15), r = girth * range(h, 2, 0.2, 0.35);
        int runs = 3 + (int) (unit(h, 3) * 4);
        // Binah's boughs go out a little way and then sag, further with every length.
        if (weeps) rise = -0.15;
        for (int s = 0; s < runs; s++) {
            double len = angular ? range(h, 10 + s, 20, 42) : range(h, 10 + s, 12, 22);
            double nx = x + Math.cos(a) * len, nz = z + Math.sin(a) * len, nd = d + rise * len;
            double nr = Math.max(0.5, r * (1 - 1.0 / (runs - s + 0.6)));
            out.add(new Wood(x, d, z, r, nx, nd, nz, nr, BOUGH));
            if (s > 0) {
                double b = a + (unit(h, 20 + s) < 0.5 ? 1 : -1) * range(h, 30 + s, 0.7, 1.3), bl = range(h, 40 + s, 8, 22);
                out.add(new Wood(x, d, z, r * 0.55, x + Math.cos(b) * bl, d - range(h, 50 + s, -4, 12), z + Math.sin(b) * bl, 0.4, SPIKE));
            }
            x = nx;
            z = nz;
            d = nd;
            r = nr;
            if (weeps) {
                a += range(h, 70 + s, -0.4, 0.4);
                rise += range(h, 80 + s, 0.2, 0.5);
                continue;
            }
            // Chokmah's boughs turn at sharp corners, like lines drawn between stars; Keter's only waver.
            a += angular ? (unit(h, 60 + s) < 0.5 ? 1 : -1) * range(h, 70 + s, 0.6, 1.4) : range(h, 70 + s, -0.5, 0.5);
            rise = angular ? range(h, 80 + s, -0.8, 0.5) : rise - 0.12;
        }
    }

    // ---- What stands in the Great Sea ----

    /** A row of drowned columns: its middle, which way it runs (east, or south, so its beams are straight), and how many are left. */
    public record Colonnade(double x, double z, double angle, int columns, long hash) {}

    private static final int COLONNADE_CELL = 210;

    public List<Colonnade> colonnades(double x0, double z0, double x1, double z1) {
        List<Colonnade> out = new ArrayList<>();
        for (long ix = (long) Math.floor((x0 - 60) / COLONNADE_CELL); ix <= (long) Math.floor((x1 + 60) / COLONNADE_CELL); ix++)
            for (long iz = (long) Math.floor((z0 - 60) / COLONNADE_CELL); iz <= (long) Math.floor((z1 + 60) / COLONNADE_CELL); iz++) {
                long h = mix(seed, ix, 0x436F6C6FL, iz);
                if (unit(h, 0) < 0.6) out.add(new Colonnade((ix + range(h, 1, 0.3, 0.7)) * COLONNADE_CELL, (iz + range(h, 2, 0.3, 0.7)) * COLONNADE_CELL, unit(h, 3) < 0.5 ? 0 : Math.PI / 2, 4 + (int) (unit(h, 4) * 5), h));
            }
        return out;
    }

    // ---- Vectors ----

    private static double[] direction(long h, int n) {
        double y = range(h, n, -1, 1), a = unit(h, n + 1) * Math.PI * 2, s = Math.sqrt(1 - y * y);
        return new double[] {s * Math.cos(a), y, s * Math.sin(a)};
    }

    /** A unit vector at right angles to n, turned by an angle about it. */
    private static double[] across(double[] n, double turn) {
        double[] u = Math.abs(n[1]) < 0.9 ? cross(n, new double[] {0, 1, 0}) : cross(n, new double[] {1, 0, 0});
        normalise(u);
        double[] v = cross(n, u);
        double c = Math.cos(turn), s = Math.sin(turn);
        return new double[] {u[0] * c + v[0] * s, u[1] * c + v[1] * s, u[2] * c + v[2] * s};
    }

    private static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static void normalise(double[] v) {
        double l = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        for (int i = 0; i < 3; i++) v[i] /= l;
    }
}
