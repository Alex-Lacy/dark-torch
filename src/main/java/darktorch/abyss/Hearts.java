package darktorch.abyss;

import static darktorch.abyss.AbyssMap.mix;
import static darktorch.abyss.AbyssMap.range;
import static darktorch.abyss.AbyssMap.unit;

import darktorch.abyss.AbyssMap.Wood;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Where Tiferet's Hearts are, worked out from the seed like the rest of the {@link AbyssMap}. Every trunk of a region
 * leans together partway down the floor, comes into its Heart by one of six limbs, and leaves it as one hollow root.
 */
public final class Hearts {
    /** One Heart to a region, and a region is two of the Tree's cells across. */
    public static final int CELL = 2048;
    /** How far a Heart's light reaches, or a dead one's dark. */
    public static final double COUNTRY = 400;
    /** The root column: how thick it is, and how wide the way down inside it. */
    public static final double ROOT = 15, HOLLOW = 7.5;
    /** The curtain of woven cloud under the whole floor. */
    public static final int VEIL_Y = Slabs.landMinY(AbyssMap.TIFERET) - 13;

    /** Where the hollow root ends in Netzach, and the ground you step out on. */
    public static final int LANDING = Slabs.LAND_MAX_Y - 34;

    private static final String[] NAMES = {"bethel", "peniel", "mahanaim", "succoth", "shechem", "luz", "gilead", "mizpah", "beersheba", "haran"};

    /** A Heart: its middle, its size, whether it still beats, and which way its city faces (quarter turns). */
    public record Heart(long hx, long hz, double x, double y, double z, double r, boolean alive, int turn, long hash) {
        /** A small Heart's city has two tiers, and a large one's has three. */
        public int tiers() {
            return r < 92 ? 2 : 3;
        }

        /** How far out a tier of the city reaches. The lowest is 0. */
        public double ring(int tier) {
            return tier == 0 ? r * 0.92 : tiers() == 2 ? r * 0.52 : tier == 1 ? r * 0.64 : r * 0.36;
        }

        /** The ground of a tier. */
        public int ground(int tier) {
            return (int) Math.floor(y + r * 0.39) + tier * 13;
        }

        public String name() {
            return NAMES[(int) (unit(hash, 9) * NAMES.length)];
        }

        /** A place in the city's own coordinates, where the gate is towards +v, in the floor's: {x, z}. */
        public double[] out(double u, double v) {
            return switch (turn) {
                case 0 -> new double[] {x + u, z + v};
                case 1 -> new double[] {x - v, z + u};
                case 2 -> new double[] {x - u, z - v};
                default -> new double[] {x + v, z - u};
            };
        }

        /** The other way: {u, v}. */
        public double[] in(double px, double pz) {
            double dx = px - x, dz = pz - z;
            return switch (turn) {
                case 0 -> new double[] {dx, dz};
                case 1 -> new double[] {dz, -dx};
                case 2 -> new double[] {-dx, -dz};
                default -> new double[] {-dz, dx};
            };
        }

        public double distance(double px, double py, double pz) {
            return Math.sqrt((px - x) * (px - x) + (py - y) * (py - y) + (pz - z) * (pz - z));
        }

        /** Whether a point is in the city itself: over the Heart's upper half, or on its bridge. */
        public boolean city(double px, double py, double pz) {
            return py > y && py < y + r * 0.39 + 90 && AbyssMap.hypot(px - x, pz - z) < r * 1.05;
        }

        public long key() {
            return hx << 32 ^ (hz & 0xffffffffL);
        }
    }

    private final AbyssMap map;
    private final ConcurrentHashMap<Long, Heart> hearts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, List<Wood>> wood = new ConcurrentHashMap<>();

    Hearts(AbyssMap map) {
        this.map = map;
    }

    public Heart at(long hx, long hz) {
        long key = hx << 32 ^ (hz & 0xffffffffL);
        Heart known = hearts.get(key);
        if (known != null) return known;
        long h = mix(map.seed(), hx, 0x4865617274L, hz);
        double mid = (Slabs.LAND_MAX_Y + Slabs.landMinY(AbyssMap.TIFERET)) / 2.0;
        // The one under the way in is always alive: the floor's first city shows what the dead ones were.
        boolean alive = hx == 0 && hz == 0 || unit(h, 0) > 1 / 3.0;
        Heart made = new Heart(hx, hz, Math.floor((hx + range(h, 1, 0.32, 0.68)) * CELL), Math.floor(mid + range(h, 3, -200, 200)), Math.floor((hz + range(h, 2, 0.32, 0.68)) * CELL),
                range(h, 4, 76, 124), alive, (int) (unit(h, 5) * 4), h);
        if (hearts.size() > 1024) hearts.clear();
        hearts.put(key, made);
        return made;
    }

    /** The Heart nearest a point, if one is within the distance. */
    public Heart nearest(double x, double y, double z, double within) {
        Heart best = null;
        double least = within;
        for (long hx = (long) Math.floor((x - within) / CELL); hx <= (long) Math.floor((x + within) / CELL); hx++)
            for (long hz = (long) Math.floor((z - within) / CELL); hz <= (long) Math.floor((z + within) / CELL); hz++) {
                Heart h = at(hx, hz);
                double d = h.distance(x, y, z);
                if (d < least) {
                    least = d;
                    best = h;
                }
            }
        return best;
    }

    /** Every Heart that could have anything standing within a box of virtual x and z, with its city, bridge and root. */
    List<Heart> touching(double x0, double z0, double x1, double z1) {
        List<Heart> out = new ArrayList<>();
        for (long hx = (long) Math.floor((x0 - 300) / CELL); hx <= (long) Math.floor((x1 + 300) / CELL); hx++)
            for (long hz = (long) Math.floor((z0 - 300) / CELL); hz <= (long) Math.floor((z1 + 300) / CELL); hz++) {
                Heart h = at(hx, hz);
                double dx = Math.max(0, Math.max(x0 - h.x, h.x - x1)), dz = Math.max(0, Math.max(z0 - h.z, h.z - z1));
                if (dx * dx + dz * dz < Math.pow(h.r + 100, 2)) out.add(h);
            }
        return out;
    }

    // ---- The limbs ----

    /** The limbs and leaning trunks that could reach a box. */
    void wood(List<Wood> out, double x0, double z0, double x1, double z1) {
        for (long hx = (long) Math.floor((x0 - 60) / CELL); hx <= (long) Math.floor((x1 + 60) / CELL); hx++)
            for (long hz = (long) Math.floor((z0 - 60) / CELL); hz <= (long) Math.floor((z1 + 60) / CELL); hz++) {
                long key = hx << 32 ^ (hz & 0xffffffffL);
                List<Wood> all = wood.get(key);
                if (all == null) {
                    if (wood.size() > 256) wood.clear();
                    wood.put(key, all = List.copyOf(grow(at(hx, hz))));
                }
                for (Wood w : all) {
                    double r = Math.max(w.r0(), w.r1()) + 8;
                    if (Math.max(w.x0(), w.x1()) + r >= x0 && Math.min(w.x0(), w.x1()) - r <= x1 && Math.max(w.z0(), w.z1()) + r >= z0 && Math.min(w.z0(), w.z1()) - r <= z1) out.add(w);
                }
            }
    }

    private final ConcurrentHashMap<Long, List<Wood>> below = new ConcurrentHashMap<>();

    /** The roots that could reach a box, from where they stop being hollow in Netzach down through the rest of it. */
    void roots(List<Wood> out, double x0, double z0, double x1, double z1) {
        for (long hx = (long) Math.floor((x0 - 300) / CELL); hx <= (long) Math.floor((x1 + 300) / CELL); hx++)
            for (long hz = (long) Math.floor((z0 - 300) / CELL); hz <= (long) Math.floor((z1 + 300) / CELL); hz++) {
                Heart h = at(hx, hz);
                if (below.size() > 256) below.clear();
                for (Wood w : below.computeIfAbsent(h.key(), k -> List.copyOf(root(h)))) {
                    double r = Math.max(w.r0(), w.r1()) + 8;
                    if (Math.max(w.x0(), w.x1()) + r >= x0 && Math.min(w.x0(), w.x1()) - r <= x1 && Math.max(w.z0(), w.z1()) + r >= z0 && Math.min(w.z0(), w.z1()) - r <= z1) out.add(w);
                }
            }
    }

    /** Below its landing the root is solid: one trunk again, a little crooked, with boughs that sag and are hung with dead vine. */
    private static List<Wood> root(Heart h) {
        List<Wood> out = new ArrayList<>();
        double d = Slabs.exactDepth(AbyssMap.NETZACH, LANDING - 4), end = Slabs.seamDepth(AbyssMap.NETZACH) + AbyssMap.STRAIGHT, seam = Slabs.seamDepth(AbyssMap.NETZACH) - AbyssMap.STRAIGHT, x = h.x, z = h.z;
        for (int k = 0; d < end; k++) {
            double len = Math.min(range(h.hash, 3000 + k, 34, 56), d < seam ? seam - d : end - d), swing = d >= seam ? 0 : Math.min(5, Math.min(d - Slabs.exactDepth(AbyssMap.NETZACH, LANDING), seam - d) / 40);
            // It never wanders further from where it started than the islands leave room for.
            double nx = Math.clamp(x + range(h.hash, 4000 + k, -swing, swing), h.x - 12, h.x + 12), nz = Math.clamp(z + range(h.hash, 5000 + k, -swing, swing), h.z - 12, h.z + 12);
            out.add(new Wood(x, d, z, ROOT, nx, d + len, nz, ROOT, AbyssMap.TRUNK));
            if (k > 2 && k % 3 == 0 && d < seam - 200) AbyssMap.bough(out, mix(h.hash, k, 76, 2), (x + nx) / 2, d + len / 2, (z + nz) / 2, ROOT, false, true);
            x = nx;
            z = nz;
            d += len;
        }
        return out;
    }

    private static double[] point(double[][] p, double t) {
        double s = 1 - t, a = s * s * s, b = 3 * s * s * t, c = 3 * s * t * t, d = t * t * t;
        return new double[] {a * p[0][0] + b * p[1][0] + c * p[2][0] + d * p[3][0], a * p[0][1] + b * p[1][1] + c * p[2][1] + d * p[3][1], a * p[0][2] + b * p[1][2] + c * p[2][2] + d * p[3][2]};
    }

    /** A length of wood along a curve, wandering a little as it goes. Points are x, y, z. */
    private static void run(List<Wood> out, long h, double[][] p, double r0, double r1, int steps, double wander, int tier) {
        double base = Slabs.exactDepth(AbyssMap.TIFERET, 0);
        double[] at = p[0];
        for (int k = 1; k <= steps; k++) {
            double t = k / (double) steps, loose = Math.sin(Math.PI * t) * wander;
            double[] to = point(p, t);
            to[0] += range(h, k, -loose, loose);
            to[2] += range(h, 500 + k, -loose, loose);
            out.add(new Wood(at[0], base - at[1], at[2], r0 + (r1 - r0) * (k - 1) / steps, to[0], base - to[1], to[2], r0 + (r1 - r0) * k / steps, tier));
            at = to;
        }
    }

    /** Where a limb leaves its Heart (k = 0 to 5), and where it stops being the Heart's and becomes a trunk's. */
    static double[] tip(Heart h, int k) {
        double a = k * Math.PI / 3, d = h.r * 1.75 + range(h.hash, 20 + k, 0, 40);
        double[] at = h.out(Math.cos(a) * d, Math.sin(a) * d);
        return new double[] {at[0], h.y + h.r * 0.39 + 190 + range(h.hash, 30 + k, -20, 40), at[1]};
    }

    static double girth(Heart h, int k) {
        return range(h.hash, 40 + k, 8.5, 11);
    }

    private List<Wood> grow(Heart h) {
        List<Wood> out = new ArrayList<>();
        boolean[] fed = new boolean[6];
        double top = Slabs.yAt(AbyssMap.TIFERET, 0) - Slabs.seamDepth(AbyssMap.GEVURAH) - AbyssMap.STRAIGHT;
        for (long tx = h.hx * 2; tx <= h.hx * 2 + 1; tx++)
            for (long tz = h.hz * 2; tz <= h.hz * 2 + 1; tz++) {
                Wood last = map.foot(tx, tz);
                if (last == null) continue;
                // It takes the free limb that points most nearly its way.
                double[] way = h.in(last.x1(), last.z1());
                int limb = -1;
                double best = -9;
                for (int k = 0; k < 6; k++) {
                    double c = Math.cos(Math.atan2(way[1], way[0]) - k * Math.PI / 3) - (fed[k] ? 1.2 : 0);
                    if (c > best) {
                        best = c;
                        limb = k;
                    }
                }
                fed[limb] = true;
                double[] tip = tip(h, limb), lean = h.out(Math.cos(limb * Math.PI / 3) * h.r * 3.2, Math.sin(limb * Math.PI / 3) * h.r * 3.2);
                run(out, mix(h.hash, tx, 71, tz), new double[][] {{last.x1(), top, last.z1()}, {last.x1(), top - 330, last.z1()}, {lean[0], tip[1] + 280, lean[1]}, tip}, last.r1(), girth(h, limb), 34, 7, AbyssMap.TRUNK);
            }
        for (int k = 0; k < 6; k++) {
            double a = k * Math.PI / 3, r = girth(h, k), deck = h.y + h.r * 0.39;
            double[] tip = tip(h, k), in = h.out(Math.cos(a) * h.r * 0.93, Math.sin(a) * h.r * 0.93), knee = h.out(Math.cos(a) * h.r * 1.08, Math.sin(a) * h.r * 1.08), high = h.out(Math.cos(a) * h.r * 1.2, Math.sin(a) * h.r * 1.2);
            long own = mix(h.hash, k, 72, 3);
            run(out, own, new double[][] {tip, {high[0], deck + 120, high[1]}, {knee[0], deck + 40, knee[1]}, {in[0], h.y - h.r * 0.1, in[1]}}, r, r * 1.35, 14, 2.5, AbyssMap.BOUGH);
            // A limb no trunk came down to breaks up into boughs of its own.
            if (!fed[k]) for (int s = 0; s < 4; s++) {
                double b = a + (s - 1.5) * 0.55 + range(own, 60 + s, -0.2, 0.2), len = range(own, 70 + s, 60, 110);
                double[] d = h.out(Math.cos(b), Math.sin(b));
                double ox = d[0] - h.x, oz = d[1] - h.z;
                run(out, mix(own, s, 73, 1), new double[][] {tip, {tip[0] + ox * len * 0.2, tip[1] + len * 0.4, tip[2] + oz * len * 0.2}, {tip[0] + ox * len * 0.6, tip[1] + len * 0.7, tip[2] + oz * len * 0.6}, {tip[0] + ox * len, tip[1] + len * 0.75, tip[2] + oz * len}},
                        r * 0.72, 1.5, 7, 4, AbyssMap.BOUGH);
            }
            // Boughs that lean in over the city.
            for (Bough b : boughs(h, k)) run(out, b.hash, b.path, r * 0.42, 1, 8, 3, AbyssMap.BOUGH);
        }
        return out;
    }

    /** A bough over the city. Its leaves are the generator's business. */
    record Bough(double[][] path, long hash) {
        double[] at(double t) {
            return point(path, t);
        }
    }

    static List<Bough> boughs(Heart h, int k) {
        List<Bough> out = new ArrayList<>();
        double deck = h.y + h.r * 0.39;
        double[][] limb = {tip(h, k), null, null, null};
        double a = k * Math.PI / 3;
        double[] in = h.out(Math.cos(a) * h.r * 0.93, Math.sin(a) * h.r * 0.93), knee = h.out(Math.cos(a) * h.r * 1.08, Math.sin(a) * h.r * 1.08), high = h.out(Math.cos(a) * h.r * 1.2, Math.sin(a) * h.r * 1.2);
        limb[1] = new double[] {high[0], deck + 120, high[1]};
        limb[2] = new double[] {knee[0], deck + 40, knee[1]};
        limb[3] = new double[] {in[0], h.y - h.r * 0.1, in[1]};
        for (int s = 0; s < 3; s++) {
            long own = mix(h.hash, k, 74 + s, 5);
            double[] from = point(limb, 0.28 + s * 0.13);
            double turn = a + Math.PI + range(own, 1, -0.9, 0.9), len = h.r * range(own, 2, 0.42, 0.72);
            double[] d = h.out(Math.cos(turn), Math.sin(turn));
            double ox = d[0] - h.x, oz = d[1] - h.z, up = range(own, 3, 8, 26);
            out.add(new Bough(new double[][] {from, {from[0] + ox * len * 0.3, from[1] + up, from[2] + oz * len * 0.3}, {from[0] + ox * len * 0.7, from[1] + up, from[2] + oz * len * 0.7}, {from[0] + ox * len, from[1] + up * 0.3, from[2] + oz * len}}, own));
        }
        return out;
    }

    /** How far the wound wood of a Heart stands out in a direction: cords going round it one way and back the other. {radius, how near a seam} */
    static double[] skin(Heart h, double dx, double dy, double dz) {
        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (d < 1) return new double[] {h.r, 1};
        double round = Math.atan2(dz, dx), down = Math.acos(Math.clamp(dy / d, -1, 1));
        double p = h.hash % 7, one = Math.sin(round * 9 + down * 11 + p + Math.sin(down * 5 + p) * 0.8), two = Math.sin(round * 7 - down * 8 + p * 2 + Math.sin(round * 3) * 0.7);
        double cord = Math.max(Math.abs(one), Math.abs(two) * 0.86);
        // The lower half gathers into the root.
        double drip = down > Math.PI * 0.72 ? Math.pow((down - Math.PI * 0.72) / (Math.PI * 0.28), 2) * h.r * 0.34 : 0;
        return new double[] {h.r - 6 + cord * 6 + drip, cord};
    }
}
