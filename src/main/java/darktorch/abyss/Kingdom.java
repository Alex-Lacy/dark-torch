package darktorch.abyss;

import static darktorch.abyss.AbyssMap.hypot;
import static darktorch.abyss.AbyssMap.mix;
import static darktorch.abyss.AbyssMap.noise;
import static darktorch.abyss.AbyssMap.range;
import static darktorch.abyss.AbyssMap.unit;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Where everything in Malkuth is, worked out from the seed alone. It's the one floor with ground from edge to edge: at each altar four
 * rivers of pitch rise and run outward, and the land between any two of them is one of Malkuth's four colours. Over it is a fall of about
 * ninety seconds with nothing in it but the Tree's last roots.
 *
 * Positions are virtual x and z (see {@link Slabs}) and the y inside Malkuth's own slab.
 */
public final class Kingdom {
    /** The level the rivers run at, and the lowest rock, which nobody digs through. */
    public static final int LEVEL = 1000, BED = LEVEL - 70;
    /** How far apart altars are, and how far a river runs before the ground takes it. */
    public static final int ALTARS = 3000;
    private static final double RIVER = 1500, SOURCE = 19;
    /** The great pit: how far it is from its middle to its sides, how many terraces go down into it, how deep each is and how far it stands out. */
    static final int GREAT = 62, TERRACES = 8, DROP = 14, LEDGE = 6;
    /** How deep the lesser ones are. */
    static final int DEEP = 46;
    /** How much round an altar is level: the pavement, and a little more. */
    static final double PAVED = 23, ARENA = 40;
    /** How far down each river burns from its altar. */
    static final double BURNS = 150;
    private static final int SITES = 520;

    public enum Quarter { BLACK, RUSSET, FEN, HIGHLAND }

    /** How far apart the small things are, and how wide the ground of a city is. */
    private static final int PIECES = 230;
    static final double CITY = 92;

    public enum Kind { TEMPLE, TOWN, WORK, PIECE, CITY }

    /** An altar, and which way the first of its rivers runs. The rivers leave by the corners, so the throne and the door can stand square to each other. */
    public record Altar(double x, double z, double turn, long hash, boolean great) {}

    /** A place that isn't an altar, and the level ground it stands on. Which building or small thing it is ({@link Finds}), or -1. */
    public record Site(Kind kind, int x, int y, int z, double r, long hash, int find) {}

    /** A square pit that a river ends in: its middle, how far it is from there to its sides, and which way the river comes in. */
    public record Pit(int x, int z, int half, boolean great, double inX, double inZ, long hash) {
        /** How far outside its edge a place is, or less than 0 inside it. */
        double out(double px, double pz) {
            return Math.max(Math.abs(px - x - 0.5), Math.abs(pz - z - 0.5)) - half - 0.5;
        }
    }

    /** Where each of an altar's rivers ends, and the pit it ends in, or null where the ground just takes it. */
    private record Rivers(double[] ends, Pit[] pits) {}

    /** What a place is like: which quarter it's in, how far to the nearest river and how far along that it is, whether it's in it, and which way it runs. */
    public record Ground(Altar altar, Quarter quarter, double toRiver, double along, boolean pitch, double flowX, double flowZ, double wide, double end) {}

    private final AbyssMap map;
    private final ConcurrentHashMap<Long, Altar> altars = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, java.util.Optional<Site>> sites = new ConcurrentHashMap<>(), pieces = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Altar, Rivers> rivers = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Altar, java.util.Optional<Site>> cities = new ConcurrentHashMap<>();

    Kingdom(AbyssMap map) {
        this.map = map;
    }

    // ---- Altars and rivers ----

    private Altar altar(long cx, long cz) {
        return altars.computeIfAbsent(cx << 32 ^ cz & 0xffffffffL, k -> {
            long h = mix(map.seed(), cx, 0x416C746172L, cz);
            return new Altar(Math.floor((cx + range(h, 0, 0.28, 0.72)) * ALTARS) + 0.5, Math.floor((cz + range(h, 1, 0.28, 0.72)) * ALTARS) + 0.5, Math.PI / 4 + range(h, 2, -0.2, 0.2), h, (cx & 1) == 0 && (cz & 1) == 0);
        });
    }

    /** The altar nearest a place, and how much nearer it is than the next one. */
    private record Near(Altar first, Altar second, double by) {}

    private Near near(double x, double z) {
        // The border between two altars' land wanders.
        double wx = x + (noise(map.seed() + 401, x / 170, z / 170) - 0.5) * 220, wz = z + (noise(map.seed() + 402, x / 170, z / 170) - 0.5) * 220;
        long cx = (long) Math.floor(x / ALTARS), cz = (long) Math.floor(z / ALTARS);
        Altar a = null, b = null;
        double da = Double.MAX_VALUE, db = Double.MAX_VALUE;
        for (long i = cx - 1; i <= cx + 1; i++) for (long j = cz - 1; j <= cz + 1; j++) {
            Altar at = altar(i, j);
            double d = hypot(at.x - wx, at.z - wz);
            if (d < da) {
                b = a;
                db = da;
                a = at;
                da = d;
            } else if (d < db) {
                b = at;
                db = d;
            }
        }
        return new Near(a, b, db - da);
    }

    public Altar altar(double x, double z) {
        return near(x, z).first;
    }

    /** How far to the side a river has wandered by the time it has run so far. */
    private static double wander(Altar a, int river, double along) {
        return along <= 0 ? 0 : (noise(a.hash + 11 + river, along / 130, 0.5) - 0.5) * 150 * Math.min(1, along / 260) + (noise(a.hash + 21 + river, along / 37, 0.5) - 0.5) * 22 * Math.min(1, along / 90);
    }

    /** How wide a river is on each side of its middle. It's a channel at the altar, broad further on, and a trickle where it ends, unless it ends in a pit. */
    private static double width(double along, double end, boolean pit) {
        return along < SOURCE || along > end ? 0 : along < 60 ? 1.6 + (along - SOURCE) / 41 * 2.4 : !pit && along > end - 300 ? 4 * (end - along) / 300 : 4;
    }

    /** Two of the four rivers, across from each other, end in pits. All of them end before they'd run into another altar's land. At one altar in four, one of the pits is the great one. */
    private Rivers rivers(Altar a) {
        Rivers known = rivers.get(a);
        if (known != null) return known;
        double[] ends = new double[4];
        Pit[] pits = new Pit[4];
        int with = (int) (unit(a.hash, 6) * 2);
        for (int k = 0; k < 4; k++) {
            boolean pit = (k & 1) == with, great = pit && a.great && k == with;
            int half = great ? GREAT : 15 + (int) (unit(a.hash, 40 + k) * 11);
            double clear = pit ? 170 + 2 * half : 170, end = 300;
            while (end < RIVER) {
                double[] at = river(a, k, end + 20);
                Near n = near(at[0], at[1]);
                if (n.first != a || n.by < clear) break;
                end += 20;
            }
            ends[k] = end;
            if (!pit) continue;
            double[] at = river(a, k, end), before = river(a, k, end - half - 6);
            double d = Math.max(1, hypot(at[0] - before[0], at[1] - before[1]));
            pits[k] = new Pit((int) Math.floor(at[0]), (int) Math.floor(at[1]), half, great, (at[0] - before[0]) / d, (at[1] - before[1]) / d, mix(a.hash, k, 0x506974, 0));
        }
        Rivers r = new Rivers(ends, pits);
        rivers.put(a, r);
        return r;
    }

    /** The two pits of an altar's rivers. */
    public List<Pit> pits(Altar a) {
        return java.util.Arrays.stream(rivers(a).pits).filter(java.util.Objects::nonNull).toList();
    }

    private Ground on(Altar a, double x, double z) {
        double dx = x - a.x, dz = z - a.z, best = Double.MAX_VALUE;
        double angle = Math.atan2(dz, dx) - a.turn;
        int river = Math.floorMod(Math.round(angle / (Math.PI / 2)), 4);
        double t = a.turn + river * Math.PI / 2, c = Math.cos(t), s = Math.sin(t), along = dx * c + dz * s, across = dz * c - dx * s - wander(a, river, along);
        int quarter = Math.floorMod(across > 0 ? river : river - 1, 4);
        // Which way it's running just here: the way the river goes, bent by its wandering.
        double bend = (wander(a, river, along + 2) - wander(a, river, along - 2)) / 4;
        // Which colour comes after which is different at every altar, but black is never across from russet's own shade.
        int first = (int) (unit(a.hash, 3) * 4);
        Rivers all = rivers(a);
        double end = all.ends[river], wide = width(along, end, all.pits[river] != null);
        return new Ground(a, Quarter.values()[(first + quarter) % 4], along > end ? Double.MAX_VALUE : Math.abs(across), along, Math.abs(across) < wide, c - s * bend, s + c * bend, wide, all.pits[river] != null ? Double.MAX_VALUE : end);
    }

    public Ground ground(double x, double z) {
        return on(altar(x, z), x, z);
    }

    /** The middle of a river so far along it. */
    public static double[] river(Altar a, int river, double along) {
        double t = a.turn + river * Math.PI / 2, w = wander(a, river, along);
        return new double[] {a.x + Math.cos(t) * along - Math.sin(t) * w, a.z + Math.sin(t) * along + Math.cos(t) * w};
    }

    // ---- The lie of the land ----

    private double lie(Quarter q, double x, double z) {
        long h = map.seed();
        double fine = noise(h + 411, x / 11, z / 11) - 0.5;
        return switch (q) {
            // Broad rolling plains.
            case BLACK -> 3 + noise(h + 412, x / 74, z / 74) * 15 + fine * 2;
            // Dunes, and tables of banded rock standing up out of them.
            case RUSSET -> {
                double dune = 1 - Math.abs(noise(h + 413, x / 44 + z / 90, z / 26) * 2 - 1), table = noise(h + 414, x / 62, z / 62) + fine * 0.05;
                yield 3 + dune * dune * 7 + (table > 0.63 ? 12 + (table > 0.72 ? 9 : 0) + (table > 0.8 ? 7 : 0) : table > 0.6 ? (table - 0.6) / 0.03 * 12 : 0);
            }
            // Low, and as flat as anything is, with pools.
            case FEN -> 0.6 + (noise(h + 415, x / 21, z / 21) - 0.42) * 6 + fine;
            // Up in steps, with a scarp between each and the next.
            case HIGHLAND -> {
                double up = noise(h + 416, x / 105, z / 105) * 5.4 + fine * 0.12, step = Math.floor(up);
                yield 17 + step * 9 + Math.clamp((up - step - 0.72) / 0.28, 0, 1) * 9 + fine * 1.5;
            }
        };
    }

    private double from(Altar a, double x, double z) {
        Ground g = on(a, x, z);
        double out = hypot(x - a.x, z - a.z), k = Math.clamp((g.toRiver - g.wide - 2) / (g.quarter == Quarter.HIGHLAND ? 44 : 58), 0, 1);
        k = k * k * (3 - 2 * k);
        // By where a river ends, the land has closed up again.
        if (g.along > g.end - 260) k = Math.max(k, Math.min(1, (g.along - g.end + 260) / 260));
        // Round a pit it lies flat.
        for (Pit p : rivers(a).pits) if (p != null) {
            double near = Math.clamp((p.out(x, z) - 6) / 50, 0, 1);
            k *= near * near * (3 - 2 * near);
        }
        double open = Math.clamp((out - ARENA) / 50, 0, 1);
        return lie(g.quarter, x, z) * k * open * open;
    }

    /** The land before anything was built on it, over the level the rivers run at. */
    private double wild(double x, double z) {
        Near n = near(x, z);
        double own = from(n.first, x, z);
        if (n.by >= 140) return own;
        double k = 0.5 + 0.5 * n.by / 140;
        return own * k + from(n.second, x, z) * (1 - k);
    }

    /** The y of the top block of the ground at a place. A river's own top is one lower than its banks. */
    public int top(double x, double z) {
        double y = wild(x, z);
        for (Site s : about(x, z)) {
            double d = hypot(s.x + 0.5 - x, s.z + 0.5 - z), slope = s.kind == Kind.PIECE ? 8 : 16;
            if (d < s.r + slope) {
                double k = Math.clamp((d - s.r) / slope, 0, 1);
                k = k * k * (3 - 2 * k);
                y = (s.y - LEVEL) * (1 - k) + y * k;
            }
        }
        return LEVEL + (int) Math.floor(y);
    }

    // ---- What was built ----

    /** Whatever's ground might reach a place. */
    private List<Site> about(double x, double z) {
        List<Site> out = sites(x - 60, z - 60, x + 60, z + 60);
        out.addAll(pieces(x - 18, z - 18, x + 18, z + 18));
        Site city = city(altar(x, z));
        if (city != null) out.add(city);
        return out;
    }

    /** The one dead city in an altar's land, in the middle of a quarter that isn't the fen, or null if there's no room for one. */
    public Site city(Altar a) {
        java.util.Optional<Site> known = cities.get(a);
        if (known == null) cities.put(a, known = java.util.Optional.ofNullable(findCity(a)));
        return known.orElse(null);
    }

    private Site findCity(Altar a) {
        int from = (int) (unit(a.hash, 7) * 4);
        for (double out = 980; out >= 560; out -= 70) for (int k = 0; k < 4; k++) {
            double t = a.turn + Math.PI / 4 + (from + k) * Math.PI / 2, x = a.x + Math.cos(t) * out, z = a.z + Math.sin(t) * out;
            Near n = near(x, z);
            if (n.first != a || n.by < 2 * CITY + 160) continue;
            Ground g = on(a, x, z);
            if (g.quarter == Quarter.FEN || g.toRiver < CITY + 50 || pits(a).stream().anyMatch(p -> p.out(x, z) < CITY + 40) || root(x, z) < CITY + 60) continue;
            return new Site(Kind.CITY, (int) Math.floor(x), LEVEL + Math.max(2, (int) Math.floor(wild(x, z))), (int) Math.floor(z), CITY, mix(a.hash, 0x43697479, 0, 0), -1);
        }
        return null;
    }

    /** How far it is to the Tree's nearest root. */
    private double root(double x, double z) {
        Hearts.Heart h = map.hearts.at((long) Math.floor(x / Hearts.CELL), (long) Math.floor(z / Hearts.CELL));
        return hypot(h.x() - x, h.z() - z);
    }

    /** Whether a place of a size is clear of the rivers, the altar, the pits, the roots and the city. */
    private boolean clear(Ground g, double x, double z, double r) {
        if (g.toRiver < r + 22 || hypot(g.altar.x - x, g.altar.z - z) < (r < 12 ? 70 : 160) || root(x, z) < r + (r < 12 ? 40 : 130)) return false;
        for (Pit p : pits(g.altar)) if (p.out(x, z) < r + 24) return false;
        Site city = city(g.altar);
        return city == null || hypot(city.x - x, city.z - z) > CITY + r + 30;
    }

    private Site findPiece(long cx, long cz) {
        long h = mix(map.seed(), cx, 0x5069656365L, cz);
        Site best = null;
        double least = 5;
        for (int go = 0; go < 7; go++) {
            int x = (int) Math.floor((cx + range(h, 1 + go * 2, 0.08, 0.92)) * PIECES), z = (int) Math.floor((cz + range(h, 2 + go * 2, 0.08, 0.92)) * PIECES);
            Ground g = ground(x, z);
            Countries c = Countries.of(AbyssMap.MALKUTH)[g.quarter.ordinal()];
            int find = Finds.next(c, cx, cz, unit(h, 40));
            if (find < 0) continue;
            double r = Finds.ALL.get(find).level() + 1;
            if (!clear(g, x, z, r) || !sites(x - 60, z - 60, x + 60, z + 60).isEmpty()) continue;
            // The most level of a few places.
            double y = wild(x, z), rough = 0;
            for (int k = 0; k < 6; k++) rough = Math.max(rough, Math.abs(wild(x + Math.cos(k * Math.PI / 3) * r, z + Math.sin(k * Math.PI / 3) * r) - y));
            if (y < 1 || rough >= least) continue;
            least = rough;
            best = new Site(Kind.PIECE, x, LEVEL + (int) Math.floor(y), z, r, h, find);
        }
        return best;
    }

    /** The small things whose middle is in a box. */
    public List<Site> pieces(double x0, double z0, double x1, double z1) {
        return in(pieces, PIECES, this::findPiece, x0, z0, x1, z1);
    }

    private Site findSite(long cx, long cz) {
        long h = mix(map.seed(), cx, 0x53697465L, cz);
        double pick = unit(h, 0);
        // About one place in four has a temple, which makes them a thousand blocks apart, and one in three a town.
        Kind kind = pick < 0.27 ? Kind.TEMPLE : pick < 0.56 ? Kind.TOWN : pick < 0.86 ? Kind.WORK : null;
        if (kind == null) return null;
        for (int go = 0; go < 5; go++) {
            int x = (int) Math.floor((cx + range(h, 1 + go * 2, 0.16, 0.84)) * SITES), z = (int) Math.floor((cz + range(h, 2 + go * 2, 0.16, 0.84)) * SITES);
            Ground g = ground(x, z);
            int find = kind == Kind.WORK ? Finds.work(Countries.of(AbyssMap.MALKUTH)[g.quarter.ordinal()], unit(h, 20)) : -1;
            double r = kind == Kind.TEMPLE ? 13 : kind == Kind.TOWN ? 34 : Finds.ALL.get(find).level() + 1;
            if (g.quarter == Quarter.FEN && kind == Kind.TOWN || !clear(g, x, z, r)) continue;
            return new Site(kind, x, LEVEL + Math.max(1, (int) Math.floor(wild(x, z))), z, r, h, find);
        }
        return null;
    }

    /** The places whose middle is in a box. */
    public List<Site> sites(double x0, double z0, double x1, double z1) {
        return in(sites, SITES, this::findSite, x0, z0, x1, z1);
    }

    private interface Finder {
        Site find(long cx, long cz);
    }

    private static List<Site> in(ConcurrentHashMap<Long, java.util.Optional<Site>> known, int cell, Finder finder, double x0, double z0, double x1, double z1) {
        List<Site> out = new ArrayList<>();
        for (long cx = (long) Math.floor(x0 / cell); cx <= (long) Math.floor(x1 / cell); cx++) for (long cz = (long) Math.floor(z0 / cell); cz <= (long) Math.floor(z1 / cell); cz++) {
            long key = cx << 32 ^ cz & 0xffffffffL;
            java.util.Optional<Site> at = known.get(key);
            if (at == null) known.put(key, at = java.util.Optional.ofNullable(finder.find(cx, cz)));
            Site s = at.orElse(null);
            if (s != null && s.x >= x0 && s.x <= x1 && s.z >= z0 && s.z <= z1) out.add(s);
        }
        return out;
    }

    /** The nearest temple or town to a place, looked for a long way out, or null. */
    public Site nearest(Kind kind, double x, double z) {
        Site best = null;
        for (int reach = 600; reach <= 4800 && best == null; reach *= 2)
            for (Site s : sites(x - reach, z - reach, x + reach, z + reach)) if (s.kind == kind && (best == null || hypot(s.x - x, s.z - z) < hypot(best.x - x, best.z - z))) best = s;
        return best;
    }

    // ---- The last roots ----

    /** Where the last root goes up into the dark. Its fungus ends a little below, and whoever climbs on is carried the rest of the way: about three minutes up at a ladder's pace, and not fifty. */
    public static final int DARK = LEVEL + 440;
    private final ConcurrentHashMap<Long, int[]> hearths = new ConcurrentHashMap<>();

    /** The fire at a root's foot: its ground, on the side towards the altar unless there's something better round it. */
    public int[] hearth(Hearts.Heart h) {
        return hearths.computeIfAbsent(h.key(), k -> {
            double[] c = root(h, Slabs.exactDepth(AbyssMap.MALKUTH, LEVEL + 2));
            Altar a = altar(c[0], c[1]);
            double to = Math.atan2(a.z - c[1], a.x - c[0]), least = Double.MAX_VALUE;
            int[] best = null;
            for (int n = 0; n < 16; n++) {
                double at = to + (n + 1) / 2 * (n % 2 == 0 ? 1 : -1) * Math.PI / 8, x = c[0] + Math.cos(at) * (c[2] + 16), z = c[1] + Math.sin(at) * (c[2] + 16);
                int y = top(x, z), rough = 0;
                for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) rough = Math.max(rough, Math.abs(top(x + i * 4, z + j * 4) - y));
                double bad = rough + n * 0.4 + (ground(x, z).toRiver < 8 ? 40 : 0);
                if (bad >= least) continue;
                least = bad;
                best = new int[] {(int) Math.floor(x), y, (int) Math.floor(z)};
            }
            return best;
        });
    }

    /** How the root at a Heart's foot stands at a depth: its middle and how thick it is. It starts as a strand in the shaft of the Well, where it can be reached from the steps. */
    public static double[] root(Hearts.Heart h, double depth) {
        double from = Slabs.exactDepth(AbyssMap.YESOD, YesodMap.LOW), down = Math.max(0, depth - from), r = Math.min(9, 1.5 + Math.max(0, down - 200) * 0.006);
        double a = Math.PI / 4, lean = Math.max(0, down - 200) * 0.012, sway = Math.min(1, Math.max(0, down - 200) / 400);
        double out = 6.2 + r - 1.5 + lean;
        return new double[] {Math.floor(h.x()) + 0.5 + Math.cos(a) * out + (noise(h.hash() + 61, down / 210, 0) - 0.5) * 34 * sway, Math.floor(h.z()) + 0.5 + Math.sin(a) * out + (noise(h.hash() + 62, down / 210, 0) - 0.5) * 34 * sway, r};
    }
}
