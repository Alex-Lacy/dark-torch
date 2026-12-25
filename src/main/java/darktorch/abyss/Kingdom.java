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
    /** How much round an altar is level: the pavement, and a little more. */
    static final double PAVED = 23, ARENA = 40;
    /** How far down each river burns from its altar. */
    static final double BURNS = 150;
    private static final int SITES = 520;

    public enum Quarter { BLACK, RUSSET, FEN, HIGHLAND }

    public enum Kind { TEMPLE, TOWN }

    /** An altar, and which way the first of its rivers runs. The rivers leave by the corners, so the throne and the door can stand square to each other. */
    public record Altar(double x, double z, double turn, long hash) {}

    /** A place that isn't an altar: a fire temple or a ruined town, and the level ground it stands on. */
    public record Site(Kind kind, int x, int y, int z, double r, long hash) {}

    /** What a place is like: which quarter it's in, how far to the nearest river and how far along that it is, whether it's in it, and which way it runs. */
    public record Ground(Altar altar, Quarter quarter, double toRiver, double along, boolean pitch, double flowX, double flowZ) {}

    private final AbyssMap map;
    private final ConcurrentHashMap<Long, Altar> altars = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, java.util.Optional<Site>> sites = new ConcurrentHashMap<>();

    Kingdom(AbyssMap map) {
        this.map = map;
    }

    // ---- Altars and rivers ----

    private Altar altar(long cx, long cz) {
        return altars.computeIfAbsent(cx << 32 ^ cz & 0xffffffffL, k -> {
            long h = mix(map.seed(), cx, 0x416C746172L, cz);
            return new Altar(Math.floor((cx + range(h, 0, 0.28, 0.72)) * ALTARS) + 0.5, Math.floor((cz + range(h, 1, 0.28, 0.72)) * ALTARS) + 0.5, Math.PI / 4 + range(h, 2, -0.2, 0.2), h);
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

    /** How wide a river is on each side of its middle. It's a channel at the altar, broad further on, and a trickle where it ends. */
    static double width(double along) {
        return along < SOURCE || along > RIVER ? 0 : along < 60 ? 1.6 + (along - SOURCE) / 41 * 2.4 : along > RIVER - 300 ? 4 * (RIVER - along) / 300 : 4;
    }

    private static Ground on(Altar a, double x, double z) {
        double dx = x - a.x, dz = z - a.z, best = Double.MAX_VALUE;
        double angle = Math.atan2(dz, dx) - a.turn;
        int river = Math.floorMod(Math.round(angle / (Math.PI / 2)), 4);
        double t = a.turn + river * Math.PI / 2, c = Math.cos(t), s = Math.sin(t), along = dx * c + dz * s, across = dz * c - dx * s - wander(a, river, along);
        int quarter = Math.floorMod(across > 0 ? river : river - 1, 4);
        // Which way it's running just here: the way the river goes, bent by its wandering.
        double bend = (wander(a, river, along + 2) - wander(a, river, along - 2)) / 4;
        // Which colour comes after which is different at every altar, but black is never across from russet's own shade.
        int first = (int) (unit(a.hash, 3) * 4);
        return new Ground(a, Quarter.values()[(first + quarter) % 4], along > RIVER ? Double.MAX_VALUE : Math.abs(across), along, Math.abs(across) < width(along), c - s * bend, s + c * bend);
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
        double out = hypot(x - a.x, z - a.z), k = Math.clamp((g.toRiver - width(g.along) - 2) / (g.quarter == Quarter.HIGHLAND ? 44 : 58), 0, 1);
        k = k * k * (3 - 2 * k);
        // By where a river ends, the land has closed up again.
        if (g.along > RIVER - 260) k = Math.max(k, Math.min(1, (g.along - RIVER + 260) / 260));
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
        for (Site s : sites(x - 60, z - 60, x + 60, z + 60)) {
            double d = hypot(s.x + 0.5 - x, s.z + 0.5 - z);
            if (d < s.r + 16) {
                double k = Math.clamp((d - s.r) / 16, 0, 1);
                k = k * k * (3 - 2 * k);
                y = (s.y - LEVEL) * (1 - k) + y * k;
            }
        }
        return LEVEL + (int) Math.floor(y);
    }

    // ---- What was built ----

    private Site findSite(long cx, long cz) {
        long h = mix(map.seed(), cx, 0x53697465L, cz);
        double pick = unit(h, 0);
        // About one place in four has a temple, which makes them a thousand blocks apart, and one in three a town.
        Kind kind = pick < 0.27 ? Kind.TEMPLE : pick < 0.62 ? Kind.TOWN : null;
        if (kind == null) return null;
        double r = kind == Kind.TEMPLE ? 13 : 34;
        for (int go = 0; go < 5; go++) {
            int x = (int) Math.floor((cx + range(h, 1 + go * 2, 0.16, 0.84)) * SITES), z = (int) Math.floor((cz + range(h, 2 + go * 2, 0.16, 0.84)) * SITES);
            Ground g = ground(x, z);
            if (g.toRiver < r + 22 || hypot(g.altar.x - x, g.altar.z - z) < 160 || g.quarter == Quarter.FEN && kind == Kind.TOWN) continue;
            Hearts.Heart root = map.hearts.at((long) Math.floor(x / (double) Hearts.CELL), (long) Math.floor(z / (double) Hearts.CELL));
            if (hypot(root.x() - x, root.z() - z) < r + 130) continue;
            return new Site(kind, x, LEVEL + Math.max(1, (int) Math.floor(wild(x, z))), z, r, h);
        }
        return null;
    }

    /** The places whose middle is in a box. */
    public List<Site> sites(double x0, double z0, double x1, double z1) {
        List<Site> out = new ArrayList<>();
        for (long cx = (long) Math.floor(x0 / SITES); cx <= (long) Math.floor(x1 / SITES); cx++) for (long cz = (long) Math.floor(z0 / SITES); cz <= (long) Math.floor(z1 / SITES); cz++) {
            long ix = cx, iz = cz;
            Site s = sites.computeIfAbsent(cx << 32 ^ cz & 0xffffffffL, k -> java.util.Optional.ofNullable(findSite(ix, iz))).orElse(null);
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

    /** How the root at a Heart's foot stands at a depth: its middle and how thick it is. It starts as a strand in the shaft of the Well, where it can be reached from the steps. */
    public static double[] root(Hearts.Heart h, double depth) {
        double from = Slabs.exactDepth(AbyssMap.YESOD, YesodLand.LOW), down = Math.max(0, depth - from), r = Math.min(9, 1.5 + Math.max(0, down - 200) * 0.006);
        double a = Math.PI / 4, lean = Math.max(0, down - 200) * 0.012, sway = Math.min(1, Math.max(0, down - 200) / 400);
        double out = 6.2 + r - 1.5 + lean;
        return new double[] {Math.floor(h.x()) + 0.5 + Math.cos(a) * out + (noise(h.hash() + 61, down / 210, 0) - 0.5) * 34 * sway, Math.floor(h.z()) + 0.5 + Math.sin(a) * out + (noise(h.hash() + 62, down / 210, 0) - 0.5) * 34 * sway, r};
    }
}
