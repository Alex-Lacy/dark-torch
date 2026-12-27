package darktorch.abyss;

import darktorch.abyss.AbyssMap.Island;
import java.util.ArrayList;
import java.util.List;

/**
 * Where the webs of Netzach hang: sheets strung from the edge of one island to the edge of another near it, sagging in the middle. Worked out
 * from the islands alone, so any chunk finds the same ones. What they're made of is {@link StrungWebBlock}. No Minecraft classes here, so a
 * fall through them can be unit tested.
 */
final class Webs {
    private Webs() {}

    /** How wide a gap one can cross, and how much higher one of its islands can be than the other. */
    static final int REACH = 72, STEEP = 46;
    /** The share of the gaps that could hold one that do: enough that a straight fall through the floor meets three or four. */
    private static final double SHARE = 0.085;
    private static final double WIDEST = 24;
    private static final java.util.concurrent.ConcurrentHashMap<Long, java.util.Optional<Span>> KNOWN = new java.util.concurrent.ConcurrentHashMap<>();
    static final int NONE = Integer.MIN_VALUE;

    /** One sheet: its two ends, half how wide it is there, and how far it sags. */
    record Span(double ax, double ay, double az, double bx, double by, double bz, double half, double sag, long hash) {
        /** The height it hangs at over a column, or NONE. */
        int at(double x, double z) {
            double dx = bx - ax, dz = bz - az, long2 = dx * dx + dz * dz, t = ((x - ax) * dx + (z - az) * dz) / long2;
            if (t < 0 || t > 1) return NONE;
            double off = Math.abs((x - ax) * dz - (z - az) * dx) / Math.sqrt(long2), in = 4 * t * (1 - t);
            // Drawn in at the waist, and its edges scalloped between the threads that hold them.
            if (off > half * (1 - 0.34 * in) - 1.2 * Math.abs(Math.sin(t * Math.PI * 5 + hash % 7))) return NONE;
            if (AbyssMap.noise(hash, x / 6.0, z / 6.0) > 0.87) return NONE;
            return (int) Math.floor(ay + (by - ay) * t - sag * in);
        }
    }

    /**
     * Every web that could be over a box of virtual x and z, between two heights. The islands near a chunk run down the whole floor,
     * thousands of them, so they're sorted by height and each is paired only with those close enough above it, and the cheap tests
     * come first (perf/netzach-slow-land.md: the same webs, a fifteenth of the time).
     */
    static List<Span> over(AbyssMap map, double x0, double z0, double x1, double z1, double y0, double y1) {
        List<Span> out = new ArrayList<>();
        List<Island> near = map.islands(AbyssMap.NETZACH, x0 - REACH, z0 - REACH, x1 + REACH, z1 + REACH, y0 - STEEP * 2, y1 + STEEP * 2);
        near.removeIf(i -> i.r() < 7);
        near.sort(java.util.Comparator.comparingDouble(Island::y));
        for (int ia = 0, n = near.size(); ia < n; ia++) {
            Island p = near.get(ia);
            for (int ib = ia + 1; ib < n; ib++) {
                Island q = near.get(ib);
                if (q.y() - p.y() > STEEP) break;
                if (p.hash() == q.hash()) continue;
                // Nowhere near, whatever their edges are like.
                if (Math.max(p.x(), q.x()) + WIDEST < x0 || Math.min(p.x(), q.x()) - WIDEST > x1 || Math.max(p.z(), q.z()) + WIDEST < z0 || Math.min(p.z(), q.z()) - WIDEST > z1) continue;
                if (Math.max(p.y(), q.y()) < y0 || Math.min(p.y(), q.y()) - REACH > y1) continue;
                // Always the same way round, so that the two make the same web from any chunk.
                Island a = p.hash() < q.hash() ? p : q, b = a == p ? q : p;
                double far = AbyssMap.hypot(a.x() - b.x(), a.z() - b.z());
                if (far > REACH + a.r() * 1.3 + b.r() * 1.3) continue;
                long h = AbyssMap.mix(a.hash(), b.hash(), 0x576562L, 0);
                if (AbyssMap.unit(h, 0) >= SHARE) continue;
                // Finding out their edges is the slow part, so it's done once for each two islands.
                if (KNOWN.size() > 30000) KNOWN.clear();
                Span s = KNOWN.computeIfAbsent(h, k -> java.util.Optional.ofNullable(span(a, b, far, h))).orElse(null);
                if (s == null) continue;
                double wide = s.half + 1;
                if (Math.max(s.ax, s.bx) + wide < x0 || Math.min(s.ax, s.bx) - wide > x1 || Math.max(s.az, s.bz) + wide < z0 || Math.min(s.az, s.bz) - wide > z1) continue;
                if (Math.max(s.ay, s.by) < y0 || Math.min(s.ay, s.by) - s.sag > y1) continue;
                out.add(s);
            }
        }
        return out;
    }

    /** For the test that the quicker search finds just what this one did: every two islands, as first written. */
    static List<Span> overEveryPair(AbyssMap map, double x0, double z0, double x1, double z1, double y0, double y1) {
        List<Span> out = new ArrayList<>();
        List<Island> near = map.islands(AbyssMap.NETZACH, x0 - REACH, z0 - REACH, x1 + REACH, z1 + REACH, y0 - STEEP * 2, y1 + STEEP * 2);
        near.removeIf(i -> i.r() < 7);
        for (Island a : near) for (Island b : near) {
            if (a.hash() >= b.hash() || Math.abs(a.y() - b.y()) > STEEP) continue;
            double far = AbyssMap.hypot(a.x() - b.x(), a.z() - b.z());
            if (far > REACH + a.r() * 1.3 + b.r() * 1.3) continue;
            long h = AbyssMap.mix(a.hash(), b.hash(), 0x576562L, 0);
            if (AbyssMap.unit(h, 0) >= SHARE) continue;
            if (Math.max(a.x(), b.x()) + WIDEST < x0 || Math.min(a.x(), b.x()) - WIDEST > x1 || Math.max(a.z(), b.z()) + WIDEST < z0 || Math.min(a.z(), b.z()) - WIDEST > z1) continue;
            if (Math.max(a.y(), b.y()) < y0 || Math.min(a.y(), b.y()) - REACH > y1) continue;
            Span s = span(a, b, far, h);
            if (s == null) continue;
            double wide = s.half + 1;
            if (Math.max(s.ax, s.bx) + wide < x0 || Math.min(s.ax, s.bx) - wide > x1 || Math.max(s.az, s.bz) + wide < z0 || Math.min(s.az, s.bz) - wide > z1) continue;
            if (Math.max(s.ay, s.by) < y0 || Math.min(s.ay, s.by) - s.sag > y1) continue;
            out.add(s);
        }
        return out;
    }

    private static Span span(Island a, Island b, double far, long h) {
        double ux = (b.x() - a.x()) / far, uz = (b.z() - a.z()) / far, from = rim(a, ux, uz), to = far - rim(b, -ux, -uz), gap = to - from;
        if (gap < 5 || gap > REACH) return null;
        double half = Math.clamp(Math.min(a.r(), b.r()) * (0.75 + AbyssMap.unit(h, 1) * 0.35), 6, WIDEST - 2), sag = gap * (0.1 + AbyssMap.unit(h, 2) * 0.12);
        return new Span(a.x() + ux * from, a.y() - 2, a.z() + uz * from, b.x() - ux * (far - to), b.y() - 2, b.z() - uz * (far - to), half, sag, h);
    }

    /** How far out an island's land goes in one direction, less a little so that the web is made fast to it. */
    private static double rim(Island i, double ux, double uz) {
        double d = i.r() * 1.3 + 1;
        while (d > 1 && AbyssMap.column(i, i.x() + ux * d, i.z() + uz * d) == null) d--;
        return Math.max(0, d - 1);
    }
}
