package darktorch.fight;

import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssMap.Island;
import darktorch.fight.Track.At;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The edge of one island, for something that runs round it: over its lip, along its underside, and from one to the other. A place on it is how
 * many blocks round the edge, and how many in from it, which is over the top if it's more than nothing and under the bottom if it's less.
 * It's worked out from the map, in the map's own coordinates, so no land has to be there.
 */
public final class Rim {
    /** How far in the run round the top is, and the one round the bottom. */
    public static final double LIP = 2.2, UNDER = -9;
    private static final int STEP = 2;

    public final Island island;
    /** The edge, a block apart, and the way in from each. */
    private final double[] x, z, ix, iz;

    private Rim(Island island, double[] x, double[] z) {
        this.island = island;
        this.x = x;
        this.z = z;
        int n = x.length;
        ix = new double[n];
        iz = new double[n];
        double area = 0;
        for (int k = 0; k < n; k++) area += x[k] * z[(k + 1) % n] - x[(k + 1) % n] * z[k];
        for (int k = 0; k < n; k++) {
            double dx = x[(k + 4) % n] - x[(k + n - 4) % n], dz = z[(k + 4) % n] - z[(k + n - 4) % n], l = Math.max(1e-6, Math.sqrt(dx * dx + dz * dz)), to = area > 0 ? 1 : -1;
            ix[k] = -dz / l * to;
            iz[k] = dx / l * to;
        }
    }

    /** How far it is round. */
    public int length() {
        return x.length;
    }

    /** The edge of an island, or null if it has none worth running round. */
    public static @Nullable Rim of(Island i) {
        int half = (int) Math.ceil(i.r() * 1.3 / STEP) + 2, wide = half * 2 + 1;
        boolean[] land = new boolean[wide * wide];
        for (int a = 0; a < wide; a++) for (int b = 0; b < wide; b++) land[a * wide + b] = AbyssMap.column(i, i.x() + (a - half) * STEP, i.z() + (b - half) * STEP) != null;
        // The biggest piece of it: a few are in several, and the cracks between those are narrow enough to run over.
        boolean[] near = new boolean[land.length];
        for (int a = 1; a < wide - 1; a++) for (int b = 1; b < wide - 1; b++) for (int k = 0; k < 9 && !near[a * wide + b]; k++) near[a * wide + b] = land[(a + k / 3 - 1) * wide + b + k % 3 - 1];
        int[] of = new int[land.length];
        int best = 0, most = 0, count = 0;
        int[] todo = new int[land.length];
        for (int s = 0; s < land.length; s++) {
            if (!near[s] || of[s] != 0) continue;
            int n = 0, size = 0;
            of[s] = ++count;
            todo[n++] = s;
            while (n > 0) {
                int at = todo[--n];
                size++;
                for (int d : new int[] {1, -1, wide, -wide}) if (at + d >= 0 && at + d < land.length && near[at + d] && of[at + d] == 0) {
                    of[at + d] = count;
                    todo[n++] = at + d;
                }
            }
            if (size > most) {
                most = size;
                best = count;
            }
        }
        if (most < 40) return null;
        // Once round the outside of it, with a hand on the wall.
        int start = 0;
        while (of[start] != best) start++;
        int[] da = {0, 1, 1, 1, 0, -1, -1, -1}, db = {1, 1, 0, -1, -1, -1, 0, 1};
        List<double[]> round = new ArrayList<>();
        int a = start / wide, b = start % wide, way = 0, a0 = a, b0 = b, first = -1;
        for (int go = 0; go < 4000; go++) {
            int k = 0;
            for (; k < 8; k++) {
                int d = (way + 6 + k) % 8, na = a + da[d], nb = b + db[d];
                if (na >= 0 && nb >= 0 && na < wide && nb < wide && of[na * wide + nb] == best) {
                    way = d;
                    break;
                }
            }
            if (k == 8) return null;
            if (a == a0 && b == b0) {
                if (first == way) break;
                if (first < 0) first = way;
            }
            round.add(new double[] {i.x() + (a - half) * STEP, i.z() + (b - half) * STEP});
            a += da[way];
            b += db[way];
        }
        if (round.size() < 20) return null;
        double[] px = new double[round.size()], pz = new double[round.size()];
        for (int k = 0; k < px.length; k++) {
            px[k] = round.get(k)[0];
            pz[k] = round.get(k)[1];
        }
        return new Rim(i, px, pz).evened();
    }

    /** What was traced is a cell outside the land, and goes by corners. This draws it in and rounds it, a block to a step. */
    private Rim evened() {
        int n = x.length, soft = 5;
        double[] sx = new double[n], sz = new double[n];
        for (int k = 0; k < n; k++) {
            double all = 0;
            for (int j = -soft; j <= soft; j++) {
                double w = soft + 1 - Math.abs(j);
                int at = Math.floorMod(k + j, n);
                sx[k] += x[at] * w;
                sz[k] += z[at] * w;
                all += w;
            }
            sx[k] = sx[k] / all + ix[k] * STEP;
            sz[k] = sz[k] / all + iz[k] * STEP;
        }
        double round = 0;
        for (int k = 0; k < n; k++) round += Math.hypot(sx[(k + 1) % n] - sx[k], sz[(k + 1) % n] - sz[k]);
        int m = Math.max(24, (int) Math.round(round));
        double[] ox = new double[m], oz = new double[m];
        double gone = 0, step = round / m;
        int out = 0;
        for (int k = 0; k < n && out < m; k++) {
            double l = Math.hypot(sx[(k + 1) % n] - sx[k], sz[(k + 1) % n] - sz[k]);
            while (out < m && out * step <= gone + l) {
                double f = l < 1e-9 ? 0 : (out * step - gone) / l;
                ox[out] = sx[k] + (sx[(k + 1) % n] - sx[k]) * f;
                oz[out++] = sz[k] + (sz[(k + 1) % n] - sz[k]) * f;
            }
            gone += l;
        }
        return new Rim(island, out == m ? ox : Arrays.copyOf(ox, out), out == m ? oz : Arrays.copyOf(oz, out));
    }

    /** Where it is from above, so far round and so far in. */
    public double[] in(double t, double in) {
        return new double[] {of(x, t) + of(ix, t) * in, of(z, t) + of(iz, t) * in};
    }

    private double of(double[] what, double t) {
        int n = what.length, k = (int) Math.floor(t);
        double f = t - k;
        return what[Math.floorMod(k, n)] * (1 - f) + what[Math.floorMod(k + 1, n)] * f;
    }

    /** The land under something two blocks wide there: {over the top of it, the bottom of it}, or null. */
    private double @Nullable [] land(double px, double pz) {
        double hi = -1e9, lo = 1e9;
        for (int k = 0; k < 9; k++) {
            int[] c = AbyssMap.column(island, Math.floor(px) + 0.5 + k / 3 - 1, Math.floor(pz) + 0.5 + k % 3 - 1);
            if (c == null) continue;
            hi = Math.max(hi, c[0] + 1);
            lo = Math.min(lo, c[1]);
        }
        return hi < -1e8 ? null : new double[] {hi, lo};
    }

    /** One place on it, in the map's coordinates. */
    public At at(double t, double in) {
        double ex = of(x, t), ez = of(z, t), nx = of(ix, t), nz = of(iz, t), deep = Math.abs(in);
        double[] c = null;
        // Where there's a bite out of it, the nearest land further in.
        for (int k = 0; k < 9 && c == null; k++) c = land(ex + nx * (deep + k), ez + nz * (deep + k));
        if (c == null) c = new double[] {island.y(), island.y() - 3};
        double px = ex + nx * deep, pz = ez + nz * deep;
        // Round the edge itself: half out of the rock, between the top of it and the bottom.
        double turn = Math.clamp(in / 2, -1, 1), y = (c[0] + c[1]) / 2 + (c[0] - c[1]) / 2 * turn, out = 1 - Math.abs(turn);
        Vec3 up;
        if (in >= 0) up = new Vec3(0, 1, 0);
        else {
            double[] w = land(px + 3, pz), e = land(px - 3, pz), s = land(px, pz + 3), n = land(px, pz - 3);
            up = new Vec3(w == null || e == null ? 0 : Math.clamp((w[1] - e[1]) / 6, -1.5, 1.5), -1, s == null || n == null ? 0 : Math.clamp((s[1] - n[1]) / 6, -1.5, 1.5)).normalize();
        }
        // On the lip it leans out over the edge a little.
        double lean = in > 0 ? Math.max(out, 0.3 * Math.clamp(1 - (in - LIP) / 4, 0, 1)) : out;
        up = up.scale(Math.abs(turn) + 0.05).add(-nx * lean, 0, -nz * lean).normalize();
        return new At(new Vec3(px, y, pz), up);
    }

    /** From one place round it to another, so far on (or back), ending so far in. */
    public List<At> run(double t, double in, double by, double to, double eases) {
        List<At> out = new ArrayList<>();
        int n = (int) Math.ceil(Math.abs(by));
        for (int k = 0; k <= n; k++) {
            double want = Math.min(Math.abs(to - in), k * eases) * Math.signum(to - in);
            out.add(at(t + by * k / Math.max(1, n), in + want));
        }
        return out;
    }

    /** Straight over the top of it, from the lip at one place to the lip at another. */
    public List<At> over(double from, double to) {
        Vec3 a = at(from, LIP).pos(), b = at(to, LIP).pos();
        int n = Math.max(2, (int) Math.ceil(Math.hypot(b.x - a.x, b.z - a.z)));
        double[] y = new double[n + 1];
        Arrays.fill(y, Double.NaN);
        for (int k = 0; k <= n; k++) {
            double[] c = land(a.x + (b.x - a.x) * k / n, a.z + (b.z - a.z) * k / n);
            if (c != null) y[k] = c[0];
        }
        y[0] = a.y;
        y[n] = b.y;
        List<At> out = new ArrayList<>();
        for (int k = 0; k <= n; k++) {
            int j = k, l = k;
            while (Double.isNaN(y[j])) j--;
            while (Double.isNaN(y[l])) l++;
            double h = j == l ? y[k] : y[j] + (y[l] - y[j]) * (k - j) / (l - j);
            out.add(new At(new Vec3(a.x + (b.x - a.x) * k / n, h, a.z + (b.z - a.z) * k / n), new Vec3(0, 1, 0)));
        }
        return out;
    }

    /** Along the underside from a place on it to under a place in the middle. */
    public List<At> beneath(double t, double in, double px, double pz) {
        Vec3 a = at(t, in).pos();
        int n = Math.max(2, (int) Math.ceil(Math.hypot(px - a.x, pz - a.z)));
        List<At> out = new ArrayList<>();
        double y = a.y;
        for (int k = 0; k <= n; k++) {
            double x = a.x + (px - a.x) * k / n, z = a.z + (pz - a.z) * k / n;
            double[] c = land(x, z);
            if (c != null) y = c[1];
            out.add(new At(new Vec3(x, y, z), new Vec3(0, -1, 0)));
        }
        return out;
    }

    /** The place round the edge that's nearest something. */
    public double nearest(double px, double pz) {
        int best = 0;
        double d = Double.MAX_VALUE;
        for (int k = 0; k < x.length; k++) {
            double to = (x[k] - px) * (x[k] - px) + (z[k] - pz) * (z[k] - pz);
            if (to < d) {
                d = to;
                best = k;
            }
        }
        return best;
    }

    // ---- From one to the next ----

    /** A way over from a place on one to a place on another. */
    public record Crossing(Rim from, double t, double in, Rim to, double toT, double toIn, double far) {
        /** Through the air, from running {@code way} round the one to running {@code toWay} round the other. */
        public List<At> line(int way, int toWay) {
            At a = from.at(t, in), b = to.at(toT, toIn);
            Vec3 go = b.pos().subtract(a.pos());
            double d = go.length();
            Vec3 a1 = from.at(t + way * 2, in).pos().subtract(from.at(t - way * 2, in).pos()).normalize(), b1 = to.at(toT + toWay * 2, toIn).pos().subtract(to.at(toT - toWay * 2, toIn).pos()).normalize();
            Vec3 towards = go.normalize(), p1 = a.pos().add(a1.scale(0.6).add(towards.scale(0.6)).add(a.up().scale(0.35)).scale(d * 0.38)), p2 = b.pos().subtract(b1.scale(0.6).add(towards.scale(0.6)).subtract(b.up().scale(0.35)).scale(d * 0.38));
            List<At> out = new ArrayList<>();
            int n = Math.max(6, (int) Math.ceil(d));
            for (int k = 0; k <= n; k++) {
                double f = k / (double) n, g = 1 - f;
                Vec3 p = a.pos().scale(g * g * g).add(p1.scale(3 * g * g * f)).add(p2.scale(3 * g * f * f)).add(b.pos().scale(f * f * f)), u = a.up().lerp(b.up(), f);
                if (u.lengthSqr() < 0.05) u = towards.cross(a.up()).cross(towards).add(0, 0.1, 0);
                out.add(new At(p, u.normalize()));
            }
            return out;
        }
    }

    /** The shortest way over to another that goes through nobody's land, or null if that's further than it can reach. */
    public @Nullable Crossing to(Rim other, List<Island> about, double reach) {
        return to(other, about, reach, c -> true);
    }

    /** The same, of those that will do. */
    public @Nullable Crossing to(Rim other, List<Island> about, double reach, java.util.function.Predicate<Crossing> will) {
        List<Crossing> all = new ArrayList<>();
        double[] ins = {LIP, UNDER};
        At[][] theirs = new At[2][other.length() / 5 + 1];
        for (int w = 0; w < 2; w++) for (int k = 0; k * 5 < other.length(); k++) theirs[w][k] = other.at(k * 5, ins[w]);
        for (int v = 0; v < 2; v++) for (int j = 0; j < length(); j += 5) {
            At a = at(j, ins[v]);
            Crossing best = null;
            for (int w = 0; w < 2; w++) for (int k = 0; k * 5 < other.length(); k++) {
                double d = a.pos().distanceTo(theirs[w][k].pos()) + w * 6 + v * 2;
                if (d <= reach && d > 4 && (best == null || d < best.far)) best = new Crossing(this, j, ins[v], other, k * 5, ins[w], d);
            }
            if (best != null) all.add(best);
        }
        all.sort(java.util.Comparator.comparingDouble(Crossing::far));
        for (Crossing c : all.subList(0, Math.min(24, all.size()))) if (clear(c, about) && will.test(c)) return c;
        return null;
    }

    private static boolean clear(Crossing c, List<Island> about) {
        List<At> line = c.line(1, 1);
        for (int k = 4; k < line.size() - 4; k++) {
            At a = line.get(k);
            Vec3 p = a.pos().add(a.up().scale(1.2));
            for (Island i : about) {
                if (Math.abs(i.x() - p.x) > i.r() * 1.3 + 2 || Math.abs(i.z() - p.z) > i.r() * 1.3 + 2) continue;
                int[] col = AbyssMap.column(i, p.x, p.z);
                if (col != null && p.y < col[0] + 1 && p.y > col[1] - 1) return false;
            }
        }
        return true;
    }
}
