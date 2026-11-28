package io.github.alexlacy.darktorch.core;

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

    public final int x, y, z, strength;
    private final byte[] cells;

    private DarkCube(int x, int y, int z, int strength, byte[] cells) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.strength = strength;
        this.cells = cells;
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

    private static final int[][] DIRS = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

    /** Floods darkness out from (x, y, z). The source block itself is never treated as opaque. */
    public static DarkCube compute(int x, int y, int z, int strength, Opacity opacity) {
        strength = Math.max(0, Math.min(MAX_STRENGTH, strength));
        byte[] cells = new byte[SIZE * SIZE * SIZE];
        if (strength == 0) return new DarkCube(x, y, z, 0, cells);
        // Breadth first by level: every cell is settled at its highest value before it spreads.
        int[] queue = new int[SIZE * SIZE * SIZE];
        int head = 0, tail = 0;
        int c = index(RADIUS, RADIUS, RADIUS);
        cells[c] = (byte) strength;
        queue[tail++] = c;
        // Opacity lookups are the slow part (they go to the world), so each cell is asked at most once.
        byte[] seen = new byte[SIZE * SIZE * SIZE];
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
                    if (tail == queue.length) queue = Arrays.copyOf(queue, queue.length * 2);
                    queue[tail++] = n;
                }
            }
        }
        return new DarkCube(x, y, z, strength, cells);
    }
}
