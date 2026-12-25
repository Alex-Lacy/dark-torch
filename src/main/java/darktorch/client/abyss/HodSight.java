package darktorch.client.abyss;

import static darktorch.abyss.HodMap.*;

import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.HodMap;
import darktorch.abyss.Slabs;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher.RenderSection;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Which 16-block pieces of Hod to draw. A storey is six blocks, so every piece holds bits of three storeys, all joined up by doors and stairs, and
 * the game takes nearly the whole building to be in sight. Here the map says what is: the eye's own room, whatever shows through each way out of it, and so on.
 */
public final class HodSight {
    private HodSight() {}

    /** How many rooms deep to look, how far off, which is where the haze ends, and how many times in all to step through a doorway before calling it enough. */
    private static final int DEEP = 24, FAR = 116, MOST = 6000;
    private static int steps;
    /** How long a wall's holes are believed before it's looked at again, in milliseconds, and how much longer some are than others. */
    private static final long BELIEVED = 400, SPREAD = 400;

    private static HodMap map;
    private static Level level;
    private static Vec3 eye;
    private static LongOpenHashSet show = new LongOpenHashSet();
    private static long lastAt;
    private static Vec3 last;

    public static ObjectArrayList<RenderSection> filter(ObjectArrayList<RenderSection> all) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return all;
        Vec3 camera = mc.gameRenderer.mainCamera().position();
        if (mc.level.dimension() != darktorch.abyss.Abyss.LEVEL || Slabs.slabAt((long) Math.floor(camera.x), (long) Math.floor(camera.z)) != AbyssMap.HOD || camera.y >= TOP || camera.y < BOTTOM) return all;
        AbyssMap abyss = AbyssLight.map(mc.level);
        if (abyss == null) return all;
        long now = System.currentTimeMillis();
        if (map != abyss.hod || level != mc.level) {
            HOLES.clear();
            last = null;
        }
        map = abyss.hod;
        level = mc.level;
        if (!camera.equals(last) || now - lastAt > 200) {
            last = camera;
            lastAt = now;
            eye = Slabs.virtual(camera);
            show = new LongOpenHashSet();
            steps = 0;
            if (HOLES.size() > 20_000) HOLES.clear();
            enter(cell((long) Math.floor(eye.x)), storey((int) Math.floor(eye.y)), cell((long) Math.floor(eye.z)), List.of(), 0);
        }
        long rx = Slabs.realX(AbyssMap.HOD, 0), rz = Slabs.realZ(AbyssMap.HOD, 0);
        ObjectArrayList<RenderSection> out = new ObjectArrayList<>(all.size());
        for (RenderSection r : all) {
            BlockPos o = r.getRenderOrigin();
            if (show.contains(BlockPos.asLong((int) (o.getX() - rx) >> 4, o.getY() >> 4, (int) (o.getZ() - rz) >> 4))) out.add(r);
        }
        return out;
    }

    /** Into a room, through what can still be seen of the last way in: planes that face inwards. */
    private static void enter(long cx, int s, long cz, List<double[]> planes, int deep) {
        if (s < 0 || s >= STOREYS || steps++ > MOST) return;
        HodMap.Floor f = map.at(cx, s, cz);
        int i = index(cx, cz);
        byte kind = f.kind[i];
        HodMap.Room r = f.room(i);
        long x0 = cx, x1 = cx, z0 = cz, z1 = cz;
        int top = s, bottom = s;
        if (r != null) {
            long bx = Math.floorDiv(cx, (long) N) * N, bz = Math.floorDiv(cz, (long) N) * N;
            x0 = bx + r.x0();
            x1 = bx + r.x1();
            z0 = bz + r.z0();
            z1 = bz + r.z1();
            top = r.top();
            bottom = r.bottom();
        } else if (kind == TRUNK_ROOM) {
            x0 = cx - 4;
            x1 = cx + 4;
            z0 = cz - 4;
            z1 = cz + 4;
        }
        boolean trunk = kind == TRUNK_ROOM;
        for (long x = x0; x <= x1; x++) for (long z = z0; z <= z1; z++) if (!trunk || map.trunkCell(x, z)) box(start(x), start(x + 1), floorY(bottom), top == 0 ? TOP + ATTIC : floorY(top) + STOREY, start(z), start(z + 1));
        if (deep >= DEEP) return;
        for (int q = top; q <= bottom; q++) for (long x = x0; x <= x1; x++) for (long z = z0; z <= z1; z++) {
            boolean edge = x == x0 || x == x1 || z == z0 || z == z1 || trunk;
            if (!edge && q != bottom && q != top || trunk && !map.trunkCell(x, z)) continue;
            HodMap.Floor g = map.at(x, q, z);
            int k = index(x, z), y = floorY(q);
            wall(g.doors[k], x, q, z, true, -1, planes, deep);
            wall(g.doors[k] >> 1, x, q, z, false, -1, planes, deep);
            wall(map.at(x + 1, q, z).doors[index(x + 1, z)], x + 1, q, z, true, 1, planes, deep);
            wall(map.at(x, q, z + 1).doors[index(x, z + 1)] >> 1, x, q, z + 1, false, 1, planes, deep);
            if (q == bottom) {
                if (g.down[0] == k || g.down[1] == k) level(x, y, z, 5, 7, 9, 9, q + 1, planes, deep, -1);
                else hole(x, q, z, 2, y, q + 1, planes, deep, -1);
            }
            if (q == top) {
                if (g.up[0] == k || g.up[1] == k) level(x, y + STOREY, z, 5, 7, 9, 9, q - 1, planes, deep, 1);
                else if (q > 0) hole(x, q - 1, z, 2, y + STOREY, q - 1, planes, deep, 1);
            }
        }
    }

    /** A wall with a door in it, two wide and three tall, or whatever holes there are. The cell is the one the wall belongs to. */
    private static void wall(int doors, long x, int s, long z, boolean alongX, int dir, List<double[]> planes, int deep) {
        if ((doors & OPEN) != 0) return;
        long tx = alongX && dir < 0 ? x - 1 : x, tz = !alongX && dir < 0 ? z - 1 : z;
        int y = floorY(s);
        double face = alongX ? start(x) : start(z), from = alongX ? start(z) : start(x);
        if ((doors & DOOR) != 0) {
            int d = map.doorAt(x, s, z, alongX ? 0 : 1);
            upright(alongX, face, from + d, from + d + 2, y + 1, y + 4, tx, s, tz, planes, deep, dir);
        }
        byte[] h = holes(x, s, z, alongX ? 0 : 1);
        if (h != null) upright(alongX, face, from + h[0], from + h[2], y + h[1], y + h[3], tx, s, tz, planes, deep, dir);
    }

    private static void upright(boolean alongX, double face, double a0, double a1, double y0, double y1, long cx, int s, long cz, List<double[]> planes, int deep, int dir) {
        // The hole on the near side of the wall is what's looked through.
        double p = dir < 0 ? face + 1 : face, e = alongX ? eye.x : eye.z;
        if ((e - p) * dir > 1) return;
        through(alongX ? new double[][] {{p, y0, a0}, {p, y1, a0}, {p, y1, a1}, {p, y0, a1}} : new double[][] {{a0, y0, p}, {a0, y1, p}, {a1, y1, p}, {a1, y0, p}}, Math.abs(e - p) < 1.2, cx, s, cz, planes, deep);
    }

    private static void hole(long x, int s, long z, int which, double y, int to, List<double[]> planes, int deep, int dir) {
        byte[] h = holes(x, s, z, which);
        if (h != null) level(x, y, z, h[0], h[1], h[2], h[3], to, planes, deep, dir);
    }

    private static void level(long x, double y, long z, int x0, int z0, int x1, int z1, int to, List<double[]> planes, int deep, int dir) {
        double p = dir < 0 ? y + 1 : y, bx = start(x), bz = start(z);
        if ((eye.y - p) * dir > 1) return;
        through(new double[][] {{bx + x0, p, bz + z0}, {bx + x1, p, bz + z0}, {bx + x1, p, bz + z1}, {bx + x0, p, bz + z1}}, Math.abs(eye.y - p) < 1.2, x, to, z, planes, deep);
    }

    // ---- Holes nobody planned ----

    private record Holes(byte[] at, long until) {}

    private static final Long2ObjectOpenHashMap<Holes> HOLES = new Long2ObjectOpenHashMap<>();

    /** The box round everything that can be seen through in a wall (0 low x, 1 low z) or a floor (2), past its door or stair: air shafts, burnt walls, and whatever somebody has dug. */
    private static byte[] holes(long x, int s, long z, int which) {
        long key = ((x & 0xffffff) << 34 | (z & 0xffffff) << 10 | s) << 2 | which, now = System.currentTimeMillis();
        Holes h = HOLES.get(key);
        if (h == null || h.until < now) HOLES.put(key, h = new Holes(look(x, s, z, which), now + BELIEVED + (key * 31 & 0xffff) % SPREAD));
        return h.at;
    }

    private static byte[] look(long x, int s, long z, int which) {
        long rx = Slabs.realX(AbyssMap.HOD, start(x)), rz = Slabs.realZ(AbyssMap.HOD, start(z));
        int y = floorY(s), a0 = 99, b0 = 99, a1 = -1, b1 = -1;
        if (!level.hasChunk((int) (rx >> 4), (int) (rz >> 4)) || !level.hasChunk((int) (rx + 15 >> 4), (int) (rz + 15 >> 4))) return null;
        int door = which < 2 && (map.at(x, s, z).doors[index(x, z)] >> which & DOOR) != 0 ? map.doorAt(x, s, z, which) : -9;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int a = 1; a < CELL; a++) for (int b = 1; b < (which == 2 ? CELL : STOREY); b++) {
            if (which < 2 && b <= 3 && (a == door || a == door + 1)) continue;
            BlockState state = level.getBlockState(which == 0 ? pos.set(rx, y + b, rz + a) : which == 1 ? pos.set(rx + a, y + b, rz) : pos.set(rx + a, y, rz + b));
            if (state.isSolidRender()) continue;
            a0 = Math.min(a0, a);
            b0 = Math.min(b0, b);
            a1 = Math.max(a1, a + 1);
            b1 = Math.max(b1, b + 1);
        }
        return a1 < 0 ? null : new byte[] {(byte) a0, (byte) b0, (byte) a1, (byte) b1};
    }

    // ---- Geometry ----

    private static void through(double[][] q, boolean near, long cx, int s, long cz, List<double[]> planes, int deep) {
        for (double[] p : planes) if ((q = clip(q, p)) == null) return;
        if (near) {
            if (deep < 3) enter(cx, s, cz, planes, deep + 1);
            return;
        }
        double mx = 0, my = 0, mz = 0;
        for (double[] a : q) {
            mx += a[0] - eye.x;
            my += a[1] - eye.y;
            mz += a[2] - eye.z;
        }
        if (mx * mx + my * my + mz * mz > (double) FAR * FAR * q.length * q.length) return;
        List<double[]> next = new ArrayList<>(q.length);
        for (int i = 0; i < q.length; i++) {
            double[] a = q[i], b = q[(i + 1) % q.length];
            double ax = a[0] - eye.x, ay = a[1] - eye.y, az = a[2] - eye.z, bx = b[0] - eye.x, by = b[1] - eye.y, bz = b[2] - eye.z;
            double nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, n = Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (n < 1e-6) continue;
            if (nx * mx + ny * my + nz * mz < 0) n = -n;
            next.add(new double[] {nx / n, ny / n, nz / n});
        }
        enter(cx, s, cz, next, deep + 1);
    }

    private static double side(double[] a, double[] p) {
        return (a[0] - eye.x) * p[0] + (a[1] - eye.y) * p[1] + (a[2] - eye.z) * p[2];
    }

    /** What's left of a shape on the inner side of a plane, or null. */
    private static double[][] clip(double[][] q, double[] p) {
        List<double[]> out = new ArrayList<>(q.length + 1);
        for (int i = 0; i < q.length; i++) {
            double[] a = q[i], b = q[(i + 1) % q.length];
            double da = side(a, p), db = side(b, p);
            if (da >= 0) out.add(a);
            if (da >= 0 != db >= 0) {
                double t = da / (da - db);
                out.add(new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t});
            }
        }
        return out.size() < 3 ? null : out.toArray(double[][]::new);
    }

    private static void box(long x0, long x1, int y0, int y1, long z0, long z1) {
        for (long x = x0 >> 4; x <= x1 >> 4; x++) for (int y = y0 - 1 >> 4; y <= y1 >> 4; y++) for (long z = z0 >> 4; z <= z1 >> 4; z++) show.add(BlockPos.asLong((int) x, y, (int) z));
    }
}
