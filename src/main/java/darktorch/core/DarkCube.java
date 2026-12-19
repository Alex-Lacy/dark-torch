package darktorch.core;

import java.util.Arrays;

/**
 * The darkness one inverse light source casts: the same flood fill vanilla uses for block light, run
 * backwards. The source cell holds its full strength, each step to a neighbour costs one level (or the
 * neighbour's light-blocking value, if higher), and fully opaque blocks stop it. So darkness pools around
 * the source, wraps round corners and is walled off exactly where its light twin's glow would be.
 *
 * Minecraft-free so it can be unit tested; the game hands it an {@link Opacity} lookup.
 */
public final class DarkCube {
    /** Strongest absorption, matching the brightest vanilla light (15). */
    public static final int MAX_STRENGTH = 15;
    /** Furthest a level-15 source reaches: 14 blocks, where it fades to 1. */
    public static final int RADIUS = MAX_STRENGTH - 1;
    static final int SIZE = 2 * RADIUS + 1;

    /** How much light a block at a world position stops: 0 for air, 15 or more for a solid block. */
    @FunctionalInterface
    public interface Opacity {
        int at(int x, int y, int z);
    }

    /**
     * How far below full strength the abyssal core ends: an abyssal source's core is where its darkness is
     * above this, so a level-15 source has a core 7 blocks deep, deepest (8) at the source.
     */
    public static final int ABYSS_OFFSET = MAX_STRENGTH - 8;

    public final int x, y, z, strength;
    /** An abyssal source also blacks out its core, whatever light reaches it (see {@link #abyssAt}). */
    public final boolean abyssal;
    /**
     * Abyssal range: every cell this source darkens at all reads light 0 (only a micro sun lifts it). Set
     * for every abyssal source except the few that keep only their blackout core (a held corrupted
     * singularity's hole) or only their range (your own abyssal armour, seen from inside).
     */
    public final boolean range;
    private final byte[] cells;

    private DarkCube(int x, int y, int z, int strength, boolean abyssal, boolean range, byte[] cells) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.strength = strength;
        this.abyssal = abyssal;
        this.range = range;
        this.cells = cells;
    }

    /** The same darkness with its blackout core and abyssal range set as given (sharing the cells). */
    public DarkCube withAbyss(boolean core, boolean range) {
        return core == abyssal && range == this.range ? this : new DarkCube(x, y, z, strength, core, range, cells);
    }

    /** True where this source puts a cell in abyssal range (light 0). */
    public boolean rangeAt(int wx, int wy, int wz) {
        return range && at(wx, wy, wz) > 0;
    }

    /**
     * Depth into the abyssal core at a world position (0 outside it, or for an ordinary dark source). The
     * core is the innermost 8 levels of the source's darkness, so a full-strength source has a core 7
     * blocks deep and a weak one (a single piece of abyssal armour) just its own block.
     */
    public int abyssAt(int wx, int wy, int wz) {
        return abyssal ? Math.max(0, at(wx, wy, wz) - Math.max(0, strength - 8)) : 0;
    }

    /** Reach of this source in blocks (0 for a source too weak to darken anything but itself). */
    public int reach() {
        return Math.max(0, strength - 1);
    }

    public int minX() { return x - reach(); }
    public int minY() { return y - reach(); }
    public int minZ() { return z - reach(); }
    public int maxX() { return x + reach(); }
    public int maxY() { return y + reach(); }
    public int maxZ() { return z + reach(); }

    /** True if the world position is inside this source's box. */
    public boolean covers(int wx, int wy, int wz) {
        int r = reach();
        return Math.abs(wx - x) <= r && Math.abs(wy - y) <= r && Math.abs(wz - z) <= r;
    }

    /** The darkness this source puts on a world position (0..strength). */
    public int at(int wx, int wy, int wz) {
        int dx = wx - x + RADIUS, dy = wy - y + RADIUS, dz = wz - z + RADIUS;
        if (dx < 0 || dy < 0 || dz < 0 || dx >= SIZE || dy >= SIZE || dz >= SIZE) return 0;
        return cells[index(dx, dy, dz)];
    }

    private static int index(int dx, int dy, int dz) {
        return (dy * SIZE + dz) * SIZE + dx;
    }

    private static final class Scratch {
        int[] queue = new int[SIZE * SIZE * SIZE];
        final byte[] seen = new byte[SIZE * SIZE * SIZE];
    }

    private static final ThreadLocal<Scratch> SCRATCH = ThreadLocal.withInitial(Scratch::new);

    private static final int[][] DIRS = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

    /** Floods darkness out from (x, y, z). The source block itself is never treated as opaque. */
    public static DarkCube compute(int x, int y, int z, int strength, Opacity opacity) {
        return compute(x, y, z, strength, false, opacity);
    }

    public static DarkCube compute(int x, int y, int z, int strength, boolean abyssal, Opacity opacity) {
        strength = Math.max(0, Math.min(MAX_STRENGTH, strength));
        byte[] cells = new byte[SIZE * SIZE * SIZE];
        if (strength == 0) return new DarkCube(x, y, z, 0, abyssal, abyssal, cells);
        // Breadth first by level: every cell is settled at its highest value before it spreads.
        // The queue and the opacity memo are scratch, reused per thread (a flood runs start to end on one thread).
        Scratch scratch = SCRATCH.get();
        int[] queue = scratch.queue;
        int head = 0, tail = 0;
        int c = index(RADIUS, RADIUS, RADIUS);
        cells[c] = (byte) strength;
        queue[tail++] = c;
        // Opacity lookups are the slow part (they go to the world), so each cell is asked at most once.
        byte[] seen = scratch.seen;
        Arrays.fill(seen, (byte) -1);
        seen[c] = 0;
        while (head < tail) {
            int cur = queue[head++];
            int level = cells[cur];
            if (level <= 1) continue;
            int cx = cur % SIZE, cz = (cur / SIZE) % SIZE, cy = cur / (SIZE * SIZE);
            for (int[] d : DIRS) {
                int nx = cx + d[0], ny = cy + d[1], nz = cz + d[2];
                if (nx < 0 || ny < 0 || nz < 0 || nx >= SIZE || ny >= SIZE || nz >= SIZE) continue;
                int n = index(nx, ny, nz);
                int op = seen[n];
                if (op < 0) {
                    op = Math.max(0, Math.min(15, opacity.at(x + nx - RADIUS, y + ny - RADIUS, z + nz - RADIUS)));
                    seen[n] = (byte) op;
                }
                if (op >= 15) continue;
                int next = level - Math.max(1, op);
                if (next > cells[n]) {
                    // A cell can be queued again if a later, stronger path reaches it; with uniform
                    // step costs that cannot happen, but partial blockers (leaves, water) make it possible.
                    cells[n] = (byte) next;
                    if (tail == queue.length) queue = scratch.queue = Arrays.copyOf(queue, queue.length * 2);
                    queue[tail++] = n;
                }
            }
        }
        return new DarkCube(x, y, z, strength, abyssal, abyssal, cells);
    }
}
