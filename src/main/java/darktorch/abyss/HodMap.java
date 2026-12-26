package darktorch.abyss;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Hod's building, worked out from the seed alone. No Minecraft classes here.
 *
 * A hundred storeys, each six blocks: a floor and five clear. Every storey is cut into cells of 16 by 16, and cells into regions of 8 by 8.
 * Inside a region a spanning tree over its rooms decides the doors, neighbouring regions share two doors whose places come from the edge
 * between them, and every region has two stairs down from every storey. So the whole building joins up however much of it is loaded, and any
 * chunk can work out its own part alone.
 */
public final class HodMap {
    public static final int STOREYS = 100, STOREY = 6, CELL = 16, N = 8, BAND = 12;
    /** Where the walls lie within a chunk, so that they aren't on its edges. */
    public static final int OFF = 5;
    /** The top of the building's walls and the bottom of its lowest floor, in y. */
    public static final int TOP = Slabs.LAND_MAX_Y, BOTTOM = TOP - STOREYS * STOREY;
    /** How far up into the cloud the top storey's walls go on. */
    public static final int ATTIC = 64;
    /** The trunk's thickness. */
    public static final double TRUNK = 15;

    /** What a cell is: one room, or part of a great hall, of a room two storeys high, or of the room round a trunk. */
    public static final byte PLAIN = 0, HALL = 1, MIDDLE = 2, TRUNK_ROOM = 3;
    /** A wall with a door in it, and a wall that isn't there because the room goes on: for a cell's low-x wall. The next bit is the same for its low-z wall. */
    public static final int DOOR = 1, OPEN = 4;

    /** What the archive keeps here. Each is a few hundred blocks across and eighteen storeys tall. */
    public enum Section { STACKS, LETTERS, ACCOUNTS, SCROLLS, BURNT, SEALED }

    /** One region at one storey. */
    public static final class Floor {
        public final byte[] kind = new byte[N * N], doors = new byte[N * N];
        /** Cells of the same room have the same number. */
        final short[] group = new short[N * N];
        /** The cells with a stair down from here, and those a stair comes down into. */
        public final int[] down = {-1, -1}, up = {-1, -1};
        public Room hall;
        Room[] middles;
        public Section section;

        /** The room of several cells that a cell is part of, or null. */
        public Room room(int i) {
            return kind[i] == HALL ? hall : kind[i] == MIDDLE ? middles[group[i] - 1002] : null;
        }

        public boolean stair(int i) {
            return down[0] == i || down[1] == i || up[0] == i || up[1] == i;
        }
    }

    /** A room of several cells and storeys, in cells of its region, both ends counted. */
    public record Room(int x0, int z0, int x1, int z1, int top, int bottom, long hash) {
        boolean has(int cx, int cz) {
            return cx >= x0 && cx <= x1 && cz >= z0 && cz <= z1;
        }
    }

    public final long seed;
    private final Hearts hearts;
    private final ConcurrentHashMap<Long, Floor> floors = new ConcurrentHashMap<>();

    public HodMap(long seed, Hearts hearts) {
        this.seed = seed ^ 0x486F64L;
        this.hearts = hearts;
    }

    // ---- Places ----

    public static int cell(long v) {
        return (int) Math.floorDiv(v - OFF, (long) CELL);
    }

    /** Where in its cell a block is, 0 to 15. 0 is the wall. */
    public static int local(long v) {
        return (int) Math.floorMod(v - OFF, (long) CELL);
    }

    public static long start(long cell) {
        return cell * CELL + OFF;
    }

    public static int index(long cx, long cz) {
        return Math.floorMod(cz, N) * N + Math.floorMod(cx, N);
    }

    /** Counted down from the top, 0 to 99. */
    public static int storey(int y) {
        return Math.floorDiv(TOP - 1 - y, STOREY);
    }

    /** The y of a storey's floor. */
    public static int floorY(int storey) {
        return TOP - STOREY * (storey + 1);
    }

    static int pick(long h, int k, int n) {
        return (int) Long.remainderUnsigned(AbyssMap.mix(h, k, 77, 3), n);
    }

    public Hearts.Heart heart(double x, double z) {
        return hearts.at((long) Math.floor(x / Hearts.CELL), (long) Math.floor(z / Hearts.CELL));
    }

    public Floor at(long cx, int s, long cz) {
        return floor(Math.floorDiv((int) cx, N), s, Math.floorDiv((int) cz, N));
    }

    /** Where along a wall its door is: the first of its two blocks, 3 to 11. */
    public int doorAt(long cx, int s, long cz, int way) {
        return 3 + pick(AbyssMap.mix(seed ^ 0x57616C6CL + way, cx, s, cz), 1, 9);
    }

    // ---- Rooms ----

    /** The great hall of a region and band of storeys, if it has one. Every other region does, so that the next one down is always next door. */
    public Room hall(int rx, int rz, int band) {
        if (band < 0 || band * BAND >= STOREYS || (rx + rz + band & 1) != 0) return null;
        long h = AbyssMap.mix(seed ^ 0x48616C6CL, rx, band, rz);
        int w = 4 + pick(h, 1, 3), d = 4 + pick(h, 2, 3), tall = 8 + pick(h, 3, 4);
        int top = band * BAND + (band == 0 ? 0 : pick(h, 4, BAND - tall + 1)), bottom = Math.min(STOREYS - 1, top + tall - 1);
        for (int t = 0; t < 6; t++) {
            int x = 1 + pick(h, 10 + t, N - 1 - w), z = 1 + pick(h, 20 + t, N - 1 - d);
            Room r = new Room(x, z, x + w - 1, z + d - 1, top, bottom, h);
            if (!trunkIn(rx, rz, r)) return r;
        }
        return null;
    }

    /** Where whoever falls into Hod at a place comes down: in the nearest great hall that's open to the cloud, off to one side of it. Null for whoever is coming down a trunk. */
    public double @org.jspecify.annotations.Nullable [] landing(double x, double z) {
        Hearts.Heart t = heart(x, z);
        if (AbyssMap.hypot(t.x() - x, t.z() - z) < TRUNK + 6) return null;
        int rx = Math.floorDiv(cell((long) Math.floor(x)), N), rz = Math.floorDiv(cell((long) Math.floor(z)), N);
        double[] best = null;
        for (int i = rx - 2; i <= rx + 2; i++) for (int j = rz - 2; j <= rz + 2; j++) {
            Room r = hall(i, j, 0);
            if (r == null) continue;
            double[] at = {start((long) i * N + r.x0) + 14.5, start((long) j * N + r.z0) + 14.5};
            if (best == null || AbyssMap.hypot(at[0] - x, at[1] - z) < AbyssMap.hypot(best[0] - x, best[1] - z)) best = at;
        }
        return best;
    }

    /** A chute for returned books: a pipe down the corner where four cells meet, from a great hall's floor to the lowest storey. {@code alongX} is whether it stands on the hall's low-x wall, and not its low-z one. */
    public record Chute(int cx, int cz, int from, boolean alongX) {
        /** Just in front of its mouth, which is on the side of it that's in the hall. */
        public long mouthX() {
            return start(cx) + (alongX ? 4 : 0);
        }

        public long mouthZ() {
            return start(cz) + (alongX ? 0 : 4);
        }
    }

    /** Which halls have one: only those well down the building, or there'd be no going through the rest of it. */
    private static final int FIRST = 5, LAST = 7;
    /** The first storey that can have one. */
    public static final int CHUTES_FROM = FIRST * BAND;
    private final ConcurrentHashMap<Long, java.util.List<Chute>> chutes = new ConcurrentHashMap<>();

    /** The chutes whose pipes stand in a region. */
    public java.util.List<Chute> chutes(int rx, int rz) {
        long key = (long) rx << 32 | rz & 0xffffffffL;
        java.util.List<Chute> all = chutes.get(key);
        if (all != null) return all;
        all = new java.util.ArrayList<>();
        for (int band = FIRST; band <= LAST; band++) {
            Chute c = chute(rx, rz, band, all);
            if (c != null) all.add(c);
        }
        if (chutes.size() > 2000) chutes.clear();
        chutes.put(key, all);
        return all;
    }

    private Chute chute(int rx, int rz, int band, java.util.List<Chute> others) {
        Room r = hall(rx, rz, band);
        if (r == null || section(rx, r.bottom, rz) == Section.BURNT || section(rx, r.bottom, rz) == Section.SEALED) return null;
        Chute best = null;
        int least = Integer.MAX_VALUE;
        for (int k = 0; k < 2 * N; k++) {
            boolean alongX = k < N;
            int x = alongX ? r.x0 : k - N, z = alongX ? k : r.z0;
            if (alongX ? z <= r.z0 || z > r.z1 : x <= r.x0 || x > r.x1) continue;
            long cx = (long) rx * N + x, cz = (long) rz * N + z;
            if (trunkCell(cx, cz) || trunkCell(cx - 1, cz) || trunkCell(cx, cz - 1) || trunkCell(cx - 1, cz - 1)) continue;
            int bad = pick(r.hash, 90 + k, 4);
            for (Chute o : others) if (o.cx == cx && o.cz == cz) bad = Integer.MAX_VALUE;
            if (bad == Integer.MAX_VALUE) continue;
            // Not through the middle of what stands in the rooms below, if it can be helped.
            for (int s = r.bottom + 1; s < STOREYS; s++) {
                Floor f = floor(rx, s, rz);
                for (Room m : f.middles) if (s == m.bottom && m.x0 + 1 == x && m.z0 + 1 == z) bad += 10;
                if (f.hall != null && s == f.hall.bottom && Math.abs((f.hall.x0 + f.hall.x1 + 1) * CELL / 2 - x * CELL) < 30 && Math.abs((f.hall.z0 + f.hall.z1 + 1) * CELL / 2 - z * CELL) < 30) bad += 60;
            }
            if (bad >= least) continue;
            least = bad;
            best = new Chute((int) cx, (int) cz, r.bottom, alongX);
        }
        return best;
    }

    /** The chute whose pipe a place is in, or under the end of, or null. */
    public Chute chuteAt(long x, long z) {
        for (Chute c : chutes(Math.floorDiv(cell(x + 3), N), Math.floorDiv(cell(z + 3), N))) if (Math.abs(x - start(c.cx)) <= 3 && Math.abs(z - start(c.cz)) <= 3) return c;
        return null;
    }

    /** The chute whose mouth is the least trouble to get to from a storey, or null if there's none about. */
    public Chute nearestChute(long x, int storey, long z) {
        int rx = Math.floorDiv(cell(x), N), rz = Math.floorDiv(cell(z), N);
        Chute best = null;
        double least = Double.MAX_VALUE;
        for (int i = -3; i <= 3; i++) for (int j = -3; j <= 3; j++) for (Chute c : chutes(rx + i, rz + j)) {
            int down = c.from - storey;
            double far = Math.hypot(c.mouthX() - x, c.mouthZ() - z) + (down < 0 ? -40 : 20) * down;
            if (far < least) {
                least = far;
                best = c;
            }
        }
        return best;
    }

    private boolean trunkIn(int rx, int rz, Room r) {
        for (int x = r.x0; x <= r.x1; x++) for (int z = r.z0; z <= r.z1; z++) if (trunkCell((long) rx * N + x, (long) rz * N + z)) return true;
        return false;
    }

    public boolean trunkCell(long cx, long cz) {
        double x0 = start(cx), z0 = start(cz);
        Hearts.Heart t = heart(x0 + 8, z0 + 8);
        double dx = Math.max(0, Math.max(x0 - t.x(), t.x() - x0 - CELL)), dz = Math.max(0, Math.max(z0 - t.z(), t.z() - z0 - CELL));
        return dx * dx + dz * dz < (TRUNK + 3) * (TRUNK + 3);
    }

    /** Rooms two storeys high and two cells each way. A region's first column is left out of them, so that stairs always have somewhere to go. */
    private Room[] middles(int rx, int s, int rz) {
        int pair = s / 2, n = 0;
        if (pair * 2 + 1 >= STOREYS) return new Room[0];
        Room[] out = new Room[4], halls = {hall(rx, rz, pair * 2 / BAND), hall(rx, rz, (pair * 2 + 1) / BAND)};
        for (int k = 0; k < out.length; k++) {
            long h = AbyssMap.mix(seed ^ 0x4D6964L, rx * 31L + k, pair, rz);
            int x = 1 + pick(h, 1, N - 3), z = 1 + pick(h, 2, N - 3);
            Room r = new Room(x, z, x + 1, z + 1, pair * 2, pair * 2 + 1, h);
            boolean ok = !trunkIn(rx, rz, r);
            for (int q = 0; q < n && ok; q++) ok = apart(out[q], r);
            for (Room g : halls) if (ok && g != null && g.top <= r.bottom && g.bottom >= r.top) ok = apart(g, r);
            if (ok) out[n++] = r;
        }
        return Arrays.copyOf(out, n);
    }

    private static boolean apart(Room a, Room b) {
        return a.x1 < b.x0 || b.x1 < a.x0 || a.z1 < b.z0 || b.z1 < a.z0;
    }

    private Floor rooms(int rx, int s, int rz) {
        Floor f = new Floor();
        Room h = hall(rx, rz, s / BAND);
        f.hall = h != null && s >= h.top && s <= h.bottom ? h : null;
        f.middles = middles(rx, s, rz);
        for (int z = 0; z < N; z++) for (int x = 0; x < N; x++) {
            int i = z * N + x;
            f.group[i] = (short) i;
            if (trunkCell((long) rx * N + x, (long) rz * N + z)) {
                f.kind[i] = TRUNK_ROOM;
                f.group[i] = 1000;
            } else if (f.hall != null && f.hall.has(x, z)) {
                f.kind[i] = HALL;
                f.group[i] = 1001;
            } else for (int k = 0; k < f.middles.length; k++) if (f.middles[k].has(x, z)) {
                f.kind[i] = MIDDLE;
                f.group[i] = (short) (1002 + k);
            }
        }
        return f;
    }

    /** The cells of the two stairs from a storey to the next. Storeys take turns on a chessboard, so no cell has one above it and one below. */
    private int[] stairs(int rx, int s, int rz) {
        int[] out = {-1, -1};
        if (s < 0 || s >= STOREYS - 1) return out;
        Floor a = rooms(rx, s, rz), b = rooms(rx, s + 1, rz);
        long h = AbyssMap.mix(seed ^ 0x537461L, rx, s, rz);
        for (int k = 0; k < 2; k++) {
            long least = Long.MAX_VALUE;
            for (int i = 0; i < N * N; i++) {
                if ((i % N + i / N + s & 1) != 0 || a.kind[i] != PLAIN || b.kind[i] != PLAIN || k == 1 && i == out[0]) continue;
                long w = AbyssMap.mix(h, i, k, 5) >>> 1;
                if (w < least) {
                    least = w;
                    out[k] = i;
                }
            }
        }
        return out;
    }

    public Floor floor(int rx, int s, int rz) {
        long key = (long) (rx & 0x3ffffff) << 34 | (long) (rz & 0x3ffffff) << 8 | s;
        Floor f = floors.get(key);
        if (f != null) return f;
        if (floors.size() > 20_000) floors.clear();
        floors.put(key, f = plan(rx, s, rz));
        return f;
    }

    public Section section(int rx, int s, int rz) {
        // The attics and the lowest rooms are never the hard ones, whatever's between.
        int n = pick(AbyssMap.mix(seed ^ 0x53656374L, Math.floorDiv(rx, 2), s / 18, Math.floorDiv(rz, 2)), 1, 100);
        return n < 27 ? Section.STACKS : n < 48 ? Section.LETTERS : n < 66 ? Section.ACCOUNTS : n < 82 ? Section.SCROLLS : n < 92 && s >= 18 ? Section.BURNT : s >= 36 ? Section.SEALED : Section.STACKS;
    }

    private Floor plan(int rx, int s, int rz) {
        Floor f = rooms(rx, s, rz);
        System.arraycopy(stairs(rx, s, rz), 0, f.down, 0, 2);
        System.arraycopy(stairs(rx, s - 1, rz), 0, f.up, 0, 2);
        f.section = section(rx, s, rz);
        // Doors inside: a spanning tree, lightest edge first, and one other wall in eight.
        int[] root = new int[1100];
        for (int i = 0; i < root.length; i++) root[i] = i;
        long h = AbyssMap.mix(seed ^ 0x446F6F72L, rx, s, rz);
        long[] edges = new long[2 * N * (N - 1)];
        int n = 0;
        for (int i = 0; i < N * N; i++) for (int way = 0; way < 2; way++) {
            if (way == 0 ? i % N == 0 : i < N) continue;
            int j = way == 0 ? i - 1 : i - N;
            if (f.group[i] == f.group[j]) f.doors[i] |= OPEN << way;
            else edges[n++] = AbyssMap.mix(h, i, way, 9) >>> 1 & ~0xffL | i << 1 | way;
        }
        Arrays.sort(edges, 0, n);
        for (int e = 0; e < n; e++) {
            int i = (int) (edges[e] & 0xff) >> 1, way = (int) (edges[e] & 1), j = way == 0 ? i - 1 : i - N;
            int a = find(root, f.group[i]), b = find(root, f.group[j]);
            if (a != b) root[a] = b;
            else if ((edges[e] >>> 20 & 7) != 0) continue;
            f.doors[i] |= DOOR << way;
        }
        // And two to each of the regions before this one.
        for (int way = 0; way < 2; way++) {
            long g = AbyssMap.mix(seed ^ 0x45646765L + way, rx, s, rz);
            int p = pick(g, 1, N), q = (p + 1 + pick(g, 2, N - 1)) % N;
            for (int k = 0; k < N; k++) {
                int i = way == 0 ? k * N : k;
                if (f.kind[i] == TRUNK_ROOM && trunkCell((long) rx * N + (way == 0 ? -1 : k), (long) rz * N + (way == 0 ? k : -1))) f.doors[i] |= OPEN << way;
                else if (k == p || k == q) f.doors[i] |= DOOR << way;
            }
        }
        return f;
    }

    private static int find(int[] r, int i) {
        while (r[i] != i) i = r[i] = r[r[i]];
        return i;
    }

    // ---- What's in one room ----

    /** How many storeys an air shaft can go down through, and how wide its hole is: from this to that, in the cell. */
    static final int SHAFT = 7, SHAFT_FROM = 6, SHAFT_TO = 10;

    /** Whether a cell's floor is open in the middle, looking down into the same room on the storey below. */
    public boolean shaft(long cx, int s, long cz) {
        if (s >= STOREYS - 1 || s % SHAFT == SHAFT - 1 || Long.remainderUnsigned(AbyssMap.mix(seed ^ 0x536861L, cx, s / SHAFT, cz), 11) != 0) return false;
        int i = index(cx, cz);
        Floor a = at(cx, s, cz), b = at(cx, s + 1, cz);
        return a.kind[i] == PLAIN && b.kind[i] == PLAIN && !a.stair(i) && !b.stair(i) && !lodge(cx, s, cz) && !lodge(cx, s + 1, cz);
    }

    static final int LODGE_ACROSS = 56, LODGE_DOWN = 15;

    /** A porter's lodge, which is Hod's camp: about one in nine hundred blocks, on one storey in fifteen. */
    public boolean lodge(long cx, int s, long cz) {
        long gx = Math.floorDiv(cx, (long) LODGE_ACROSS), gz = Math.floorDiv(cz, (long) LODGE_ACROSS);
        int band = s / LODGE_DOWN;
        long[] at = lodgeAt(gx, band, gz);
        return at != null && at[0] == cx && at[1] == s && at[2] == cz;
    }

    /** The cell, storey and cell of one, or null if there was no room for it. */
    public long[] lodgeAt(long gx, int band, long gz) {
        long h = AbyssMap.mix(seed ^ 0x4C6F64L, gx, band, gz);
        for (int t = 0; t < 8; t++) {
            long cx = gx * LODGE_ACROSS + pick(h, t * 3, LODGE_ACROSS), cz = gz * LODGE_ACROSS + pick(h, t * 3 + 1, LODGE_ACROSS);
            int s = band * LODGE_DOWN + pick(h, t * 3 + 2, LODGE_DOWN);
            if (s >= STOREYS) continue;
            Floor f = at(cx, s, cz);
            int i = index(cx, cz);
            if (f.kind[i] == PLAIN && !f.stair(i) && f.section != Section.BURNT && f.section != Section.SEALED) return new long[] {cx, s, cz};
        }
        return null;
    }

    /** The room's own light, 0 to 13. Three rooms in ten have no lamp lit. */
    public int light(long cx, int s, long cz) {
        Floor f = at(cx, s, cz);
        int i = index(cx, cz);
        if (f.section == Section.BURNT) return 0;
        Room r = f.room(i);
        if (f.kind[i] == HALL) return 9 + pick(r.hash, 40, 4);
        int n = pick(r != null ? r.hash : f.kind[i] == TRUNK_ROOM ? 5 : AbyssMap.mix(seed ^ 0x4C696768L, cx, s, cz), 40, 10);
        return f.section == Section.SEALED ? n < 6 ? 0 : 5 : n < 3 ? 0 : n < 6 ? 7 : 12;
    }
}
