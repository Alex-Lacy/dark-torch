package darktorch.abyss;

import static darktorch.abyss.AbyssMap.mix;
import static darktorch.abyss.AbyssMap.noise;
import static darktorch.abyss.AbyssMap.range;
import static darktorch.abyss.AbyssMap.unit;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Where everything is in the garden behind Malkuth's door. One great tree in the middle, a spring under it, and a river that runs north and
 * parts into four heads, one to each corner of the world. No Minecraft classes, so that it can be tested by itself.
 */
public final class Garden {
    /** The river's surface is the top of the block below this. */
    static final int LEVEL = 96, BED = 48;
    /** How far north of the tree the river parts, and how far the heads take to find their own ways. */
    static final double PARTS = 150, WANDERS = 620;
    /** The spring's pool, and where the door stands: north and south of the tree. */
    static final int SPRING = -20, DOOR = 44;
    /** Where the back of the little throne is, and the table laid for one. */
    static final int THRONE = 11, TABLE = 23;
    static final double POOL = 5.2;
    /** Round the door, the table and the throne nothing can be changed. */
    static final double KEPT = 16;
    private static final int PIECES = 58, PLACES = 300;

    enum Land {ORCHARD, RIVER, MARBLE}

    /** One of the small things or buildings: which of {@link Finds}, and where. */
    record Site(int x, int y, int z, double r, long hash, int find) {}

    private final long seed;
    private final Map<Long, java.util.Optional<Site>> pieces = new ConcurrentHashMap<>(), places = new ConcurrentHashMap<>();

    Garden(long seed) {
        this.seed = seed;
    }

    // ---- The river ----

    /** The way a head runs at a distance from the tree, in radians from north, eastwards. */
    private double way(int head, double r) {
        double t = Math.clamp((r - PARTS) / WANDERS, 0, 1), to = (head - 1.5) * Math.PI / 2 * (1 - 0.06 * unit(seed, 70 + head));
        return to * t * (2 - t) + Math.min(1, (r - PARTS) / 200) * 0.09 * Math.sin(r / 97 + head * 2.1) + Math.min(1, (r - PARTS) / 500) * 0.12 * Math.sin(r / 283 + head * 1.3);
    }

    /** How far it is to the middle of the nearest water that runs, about. */
    double toRiver(double x, double z) {
        double r = Math.hypot(x, z);
        double best = z < 0 && -z < PARTS + 6 && -z > -SPRING ? Math.abs(x - bend(-z)) : Math.min(Math.hypot(x, z - SPRING), Math.hypot(x, z + PARTS));
        if (r < PARTS) return best;
        double a = Math.atan2(x, -z);
        for (int head = 0; head < 4; head++) {
            double w = way(head, r), slope = (way(head, r + 1) - w) * r, off = a - w;
            off -= Math.PI * 2 * Math.round(off / (Math.PI * 2));
            best = Math.min(best, Math.abs(off) * r / Math.sqrt(1 + slope * slope));
        }
        return best;
    }

    /** The one river before it parts, which isn't quite straight. */
    private static double bend(double north) {
        return 7 * Math.sin((north + SPRING) / 31) * Math.min(1, (north + SPRING) / 30) * Math.clamp((PARTS - north) / 30, 0, 1);
    }

    /** The middle of a head at a distance from the tree, for things that stand in the river. */
    double[] river(int head, double r) {
        if (r < PARTS) return new double[] {bend(r), -r};
        double w = way(head, r);
        return new double[] {Math.sin(w) * r, -Math.cos(w) * r};
    }

    static double half(double r) {
        return r < PARTS ? 4.2 : 4.8 + Math.min(4, (r - PARTS) / 200);
    }

    // ---- The land ----

    Land land(double x, double z) {
        double r = Math.hypot(x, z);
        if (toRiver(x, z) < 34 + 34 * noise(seed + 601, x / 60, z / 60) && r > 40) return Land.RIVER;
        return r > 90 && noise(seed + 602, x / 330, z / 330) + 0.12 * noise(seed + 603, x / 40, z / 40) > 0.62 ? Land.MARBLE : Land.ORCHARD;
    }

    /** The top block of the ground, under the water where there is some. */
    int top(double x, double z) {
        double r = Math.hypot(x, z), river = toRiver(x, z), half = half(r);
        if (Math.hypot(x, z - SPRING) < POOL) return LEVEL - 4;
        if (river < half) return LEVEL - 2 - (river < half - 2.4 ? 1 : 0) - (river < half * 0.35 && r > PARTS ? 1 : 0);
        double off = Math.clamp((river - half) / 70, 0, 1), hills = noise(seed + 604, x / 120, z / 120) * 17 + noise(seed + 605, x / 37, z / 37) * 5;
        double y = 1.2 + off * off * (3 - 2 * off) * hills * Math.clamp((r - 50) / 130, 0, 1);
        // The marble lies in broad steps, as if somebody had meant to build on it.
        double flat = Math.clamp((noise(seed + 602, x / 330, z / 330) + 0.12 * noise(seed + 603, x / 40, z / 40) - 0.6) * 18, 0, 1) * off;
        if (r > 90) y += (Math.floor(y / 4) * 4 + 1 - y) * flat;
        return LEVEL - 1 + (int) Math.floor(y);
    }

    // ---- What stands on it ----

    List<Site> pieces(double x0, double z0, double x1, double z1) {
        return in(pieces, PIECES, this::piece, x0, z0, x1, z1);
    }

    List<Site> places(double x0, double z0, double x1, double z1) {
        return in(places, PLACES, this::place, x0, z0, x1, z1);
    }

    private boolean clear(double x, double z, double r) {
        if (Math.hypot(x, z) < 70 + r || toRiver(x, z) < half(Math.hypot(x, z)) + r + 2) return false;
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int k = 0; k < 8; k++) {
            int y = top(x + Math.cos(k * Math.PI / 4) * r * 0.8, z + Math.sin(k * Math.PI / 4) * r * 0.8);
            low = Math.min(low, y);
            high = Math.max(high, y);
        }
        return high - low <= 1 + r / 5;
    }

    private Site place(long cx, long cz) {
        return find(cx, cz, PLACES, 0x506C616365L, true, 0.92);
    }

    private Site piece(long cx, long cz) {
        Site s = find(cx, cz, PIECES, 0x506965636573L, false, 0.7);
        if (s == null) return null;
        for (Site p : places(s.x - 40, s.z - 40, s.x + 40, s.z + 40)) if (Math.hypot(p.x - s.x, p.z - s.z) < p.r + s.r + 5) return null;
        return s;
    }

    private Site find(long cx, long cz, int cell, long salt, boolean built, double share) {
        long h = mix(seed, cx, salt, cz);
        if (unit(h, 0) > share) return null;
        int[] all = built ? Finds.GARDEN_WORKS : Finds.GARDEN;
        for (int go = 0; go < 6; go++) {
            int x = (int) Math.floor((cx + range(h, 1 + go * 2, 0.15, 0.85)) * cell), z = (int) Math.floor((cz + range(h, 2 + go * 2, 0.15, 0.85)) * cell);
            // In turn, so that no two alike are near each other.
            int find = all[(int) Math.floorMod(cx * 7 + cz * 3 + (go > 2 ? 1 : 0), (long) all.length)];
            double r = Finds.ALL.get(find).level() + 1;
            if (clear(x, z, r)) return new Site(x, top(x + 0.5, z + 0.5), z, r, h, find);
        }
        return null;
    }

    private interface Finder {
        Site find(long cx, long cz);
    }

    private static List<Site> in(Map<Long, java.util.Optional<Site>> known, int cell, Finder finder, double x0, double z0, double x1, double z1) {
        List<Site> all = new ArrayList<>();
        for (long cx = (long) Math.floor(x0 / cell); cx <= Math.floor(x1 / cell); cx++) for (long cz = (long) Math.floor(z0 / cell); cz <= Math.floor(z1 / cell); cz++) {
            long key = cx << 32 ^ cz & 0xFFFFFFFFL;
            java.util.Optional<Site> at = known.get(key);
            if (at == null) known.put(key, at = java.util.Optional.ofNullable(finder.find(cx, cz)));
            at.filter(s -> s.x >= x0 && s.x < x1 && s.z >= z0 && s.z < z1).ifPresent(all::add);
        }
        return all;
    }

    // ---- The Tree ----

    /** Part of the great tree, from one place to another. y is over the river. */
    record Limb(double x0, double y0, double z0, double x1, double y1, double z1, double r0, double r1) {}

    /** A cloud of its leaves. */
    record Head(double x, double y, double z, double r, double high) {}

    static final List<Limb> LIMBS = new ArrayList<>();
    static final List<Head> HEADS = new ArrayList<>();

    static {
        // It's the same tree in every world.
        long h = 0x4564656EL;
        LIMBS.add(new Limb(0, -4, 0, 1.5, 22, 1, 6.6, 5));
        LIMBS.add(new Limb(1.5, 22, 1, 0, 44, -1, 5, 3.2));
        for (int k = 0; k < 8; k++) {
            // Roots, with room left at the front for the throne and at the back for the spring.
            double a = (k + 0.5) * Math.PI / 4 + range(h, k, -0.12, 0.12), c = Math.cos(a), s = Math.sin(a);
            LIMBS.add(new Limb(c * 4, 7, s * 4, c * 10, 1.5, s * 10, 2.4, 1.7));
            LIMBS.add(new Limb(c * 10, 1.5, s * 10, c * 17, -3, s * 17, 1.7, 1.1));
        }
        for (int k = 0; k < 11; k++) {
            double a = k * 2.399963, up = 19 + k * 2.3, far = 27 - k * 1.25 + range(h, 20 + k, -2, 3), c = Math.cos(a), s = Math.sin(a), rise = 9 + range(h, 40 + k, 0, 6);
            double mx = c * far * 0.55, my = up + rise * 0.35, mz = s * far * 0.55, ex = c * far, ey = up + rise, ez = s * far;
            LIMBS.add(new Limb(c * 2, up, s * 2, mx, my, mz, 2.3, 1.6));
            LIMBS.add(new Limb(mx, my, mz, ex, ey, ez, 1.6, 0.8));
            HEADS.add(new Head(ex, ey + 2, ez, 10.5 + range(h, 60 + k, 0, 3), 6.4));
            double t = a + (k % 2 == 0 ? 0.7 : -0.7);
            LIMBS.add(new Limb(mx, my, mz, mx + Math.cos(t) * 10, my + 6, mz + Math.sin(t) * 10, 1.2, 0.6));
            HEADS.add(new Head(mx + Math.cos(t) * 10, my + 8, mz + Math.sin(t) * 10, 8, 5));
        }
        HEADS.add(new Head(0, 50, -1, 13, 9));
        HEADS.add(new Head(5, 44, 6, 11, 7));
        HEADS.add(new Head(-6, 45, -5, 11, 7));
    }

    /** How far the tree's leaves come from its middle. */
    static final int SHADE = 44;
}
