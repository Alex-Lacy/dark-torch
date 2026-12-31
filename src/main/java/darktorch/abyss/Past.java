package darktorch.abyss;

import static darktorch.abyss.AbyssMap.hypot;
import static darktorch.abyss.AbyssMap.mix;
import static darktorch.abyss.AbyssMap.noise;
import static darktorch.abyss.AbyssMap.unit;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * What Chesed was before it broke into islands: the drowned kingdom, whole, as a map nobody ever sees. Nothing in here knows about an island's ground
 * or a block. It's worked out from the seed and from {@link Site}s, which are where islands are and no more, so that an island may ask it anything while
 * the island itself is still being made. Five rows of islands, which between them have land nearly everywhere, share one sheet of it.
 * <p>The sheets are the same country at different times. The water rose, and they built again on top: so a town stands over itself when it was younger,
 * down to the sheet it was founded on. The design is in the specs: ruins/kingdom/spec-3.md. AL, 31 December: "ruins feel more like an embedded part of
 * the world".
 */
final class Past {
    /** Where an island is, before anything is known about what's on it. */
    record Site(long ix, int row, long iz, double x, double y, double z, double r, long hash) {}

    enum Build { TERRACE, COTTAGE, HALL, GATE, TANK, COLONNADE, MILL, BRIDGE_HOUSE, LANTERN, POST, WELL, SPRING, ARCHES, BARN, FOLD, HEARTH, PIER, COLUMNS, LENGTH, STEPS, MARKER, SHELTER }

    /** What came to it. The water came to everything. */
    enum End { WATER, FLOOD, ROBBED, KEPT }

    /** One building: its middle, which way it faces in quarter turns, its size along and across, how it ended and which way that pushed it, and whether it was already old and half in the silt when the water came. */
    record Lot(Build build, double x, double z, int turn, int along, int across, End end, int push, boolean old, long hash) {
        /** The one thing at a place that can be made out from the edge of its island. */
        Lot kept() {
            return new Lot(build, x, z, turn, along, across, End.KEPT, push, false, hash);
        }
    }

    /** A town at a crossing, on one sheet. How far on it was, 0 to 4; which bank it's on (1 east, -1 west); where its side road turns off; and which way that goes on past the town, or 0. */
    record Town(int sheet, long k, long j, int stage, int side, double x, double z, int through, int alms, long hash) {
        /** How far it goes along the road from the water. */
        double far() {
            return FAR[stage];
        }

        double deep() {
            return DEEP[stage];
        }
    }

    enum What { RIVER, ROAD, SIDE, WAY, WALL }

    /** One line over the land, and which it is. */
    record Line(What what, long k, long j, @org.jspecify.annotations.Nullable Town town) {}

    static final int ROWS = 5, SHEETS = 25, RIVERS = 760, ROADS = 560, WAYS = 230;
    /** Half of how wide things are: the king's road, a side road, a byway, the river's bed, the wall. */
    static final double ROAD = 3.5, STREET = 2.5, WAY = 1.6, BED = 7, WALL = 1.5;
    /** From the middle of the river to the wall that kept it out. */
    static final double BANK = 21;
    /** How much there is of everything but the river and the king's road, for tuning. Data. */
    static final double THICK = 1;
    private static final double[] FAR = {74, 108, 132, 156, 178}, DEEP = {20, 42, 62, 64, 82};

    private final long seed;
    private final AbyssMap map;

    Past(AbyssMap map, long seed) {
        this.map = map;
        this.seed = seed ^ 0x50415354L;
    }

    /** Keeps what was worked out lately, and forgets the older half when there's too much of it. */
    static final class Kept<K, V> {
        private final int most;
        private volatile Map<K, V> young = new ConcurrentHashMap<>(), old = Map.of();

        Kept(int most) {
            this.most = most;
        }

        V get(K k, Supplier<V> work) {
            V v = young.get(k);
            if (v != null) return v;
            v = old.get(k);
            if (v == null) v = work.get();
            if (young.size() > most) synchronized (this) {
                if (young.size() > most) {
                    old = young;
                    young = new ConcurrentHashMap<>();
                }
            }
            young.put(k, v);
            return v;
        }

        /** The same for what takes long: whoever else asks meanwhile waits for it. The work may not ask this for anything. */
        V once(K k, Supplier<V> work) {
            Map<K, V> now = young;
            V v = now.get(k);
            if (v != null) return v;
            V had = old.get(k);
            v = now.computeIfAbsent(k, q -> had != null ? had : work.get());
            if (now.size() > most) synchronized (this) {
                if (young == now) {
                    old = young;
                    young = new ConcurrentHashMap<>();
                }
            }
            return v;
        }
    }

    private record At(int what, int sheet, long a, long b) {}

    // ---- Lines ----

    /** How far a sheet has slid from the top one, east and south. When the land came apart each layer went a little further, so nothing lies straight under itself (AL, 31 December: "one road spawning seemingly right on top of another seems like it might be an issue"). */
    static double east(int sheet) {
        return sheet * 74.0;
    }

    static double south(int sheet) {
        return sheet * 97.0;
    }

    /** Nearly the same on every sheet, as if it wandered a little with the years. */
    private double drift(long line, int sheet, int way) {
        return (noise(mix(seed, line, way, 1), sheet / 12.0, 0.5) - 0.5) * 170;
    }

    private double phase(long line, int way, int n) {
        return unit(mix(seed, line, way, 2), n) * Math.PI * 2;
    }

    /** Where river k is, at a z. */
    double river(long k, int sheet, double z) {
        z -= south(sheet);
        return east(sheet) + (k + 0.5) * RIVERS + 100 * Math.sin(z / 270 + phase(k, 0, 0)) + 34 * Math.sin(z / 97 + phase(k, 0, 1)) + drift(k, sheet, 0);
    }

    /** Where king's road j is, at an x. */
    double road(long j, int sheet, double x) {
        x -= east(sheet);
        return south(sheet) + (j + 0.5) * ROADS + 62 * Math.sin(x / 430 + phase(j, 1, 0)) + 13 * Math.sin(x / 130 + phase(j, 1, 1)) + drift(j, sheet, 1);
    }

    long riverNear(int sheet, double x) {
        return (long) Math.floor((x - east(sheet)) / RIVERS);
    }

    long roadNear(int sheet, double z) {
        return (long) Math.floor((z - south(sheet)) / ROADS);
    }

    private double off(double at, double next, double v) {
        double slope = next - at;
        return (v - at) / Math.sqrt(1 + slope * slope);
    }

    double toRiver(long k, int sheet, double x, double z) {
        return off(river(k, sheet, z), river(k, sheet, z + 1), x);
    }

    /** How far a place is from the nearest river: below nothing on its west side. */
    double toRiver(int sheet, double x, double z) {
        double best = Double.MAX_VALUE;
        for (long k = riverNear(sheet, x) - 1; k <= riverNear(sheet, x) + 1; k++) {
            double off = toRiver(k, sheet, x, z);
            if (Math.abs(off) < Math.abs(best)) best = off;
        }
        return best;
    }

    double toRoad(long j, int sheet, double x, double z) {
        return off(road(j, sheet, x), road(j, sheet, x + 1), z);
    }

    double toRoad(int sheet, double x, double z) {
        double best = Double.MAX_VALUE;
        for (long j = roadNear(sheet, z) - 1; j <= roadNear(sheet, z) + 1; j++) {
            double off = toRoad(j, sheet, x, z);
            if (Math.abs(off) < Math.abs(best)) best = off;
        }
        return best;
    }

    /** Where a river and a road meet. */
    double[] crossing(long k, long j, int sheet) {
        double x = east(sheet) + (k + 0.5) * RIVERS, z = road(j, sheet, x);
        for (int n = 0; n < 8; n++) {
            x = river(k, sheet, z);
            z = road(j, sheet, x);
        }
        return new double[] {x, z};
    }

    /** Where byway n is between king's road j and the next, at a z. */
    double byway(long n, long j, int sheet, double z) {
        z -= south(sheet);
        return east(sheet) + (n + 0.5) * WAYS + (unit(mix(seed, n, 9, j), 1) - 0.5) * 110 + 17 * Math.sin(z / 90 + phase(n, 2, 0)) + drift(n * 31 + j, sheet, 2) * 0.4;
    }

    /** Whether there was one: about half of them, and not quite the same ones in every age. */
    boolean way(long n, long j, int sheet) {
        return unit(mix(seed, n * 31 + sheet / ROWS, 10, j), 0) < 0.55 * THICK;
    }

    /** The king's road a place is south of. */
    long band(int sheet, double x, double z) {
        long j = roadNear(sheet, z);
        return z < road(j, sheet, x) ? j - 1 : z >= road(j + 1, sheet, x) ? j + 1 : j;
    }

    /** How far off byway n is, or a great way where it doesn't go. */
    double toWay(long n, long j, int sheet, double x, double z) {
        double off = off(byway(n, j, sheet, z), byway(n, j, sheet, z + 1), x);
        if (Math.abs(off) > 30) return off;
        return z < road(j, sheet, x) || z > road(j + 1, sheet, x) || inTown(sheet, x, z, 0) ? 999 : off;
    }

    double toWay(int sheet, double x, double z) {
        long j = band(sheet, x, z);
        double best = 999;
        for (long n = (long) Math.floor((x - east(sheet)) / WAYS) - 1; n <= (long) Math.floor((x - east(sheet)) / WAYS) + 1; n++) if (way(n, j, sheet)) {
            double off = toWay(n, j, sheet, x, z);
            if (Math.abs(off) < Math.abs(best)) best = off;
        }
        return best;
    }

    /** Where a town's side road is, at a z. */
    double sideRoad(Town t, double z) {
        return t.x + 16 * Math.sin((z - t.z) / 170) * (unit(t.hash, 5) < 0.5 ? 1 : -1);
    }

    double toSide(Town t, double x, double z) {
        double off = off(sideRoad(t, z), sideRoad(t, z + 1), x), d = z - t.z;
        if (Math.abs(off) > 60) return off;
        if (d * t.alms > 0 && Math.abs(d) < alms(t)) return off;
        if (t.through != 0 && d * t.through > 0 && (z - road(t.j + t.through, t.sheet, x)) * t.through < 0) return off;
        return Math.abs(d) < t.deep() ? off : 999;
    }

    /** The wall that kept the river out of a town: along the bank for as far as the town goes, and no further. The country was open to anybody. */
    double toWall(Town t, double x, double z) {
        if (t.stage == 0 || Math.abs(z - t.z) > t.deep() + 14) return 999;
        return toRiver(t.k, t.sheet, x, z) * t.side - BANK;
    }

    /** How far off a line is. */
    double off(Line l, int sheet, double x, double z) {
        return switch (l.what) {
            case RIVER -> toRiver(l.k, sheet, x, z);
            case ROAD -> toRoad(l.j, sheet, x, z);
            case WAY -> toWay(l.k, l.j, sheet, x, z);
            case SIDE -> toSide(l.town, x, z);
            case WALL -> toWall(l.town, x, z);
        };
    }

    /** Where a line is, at how far along it: an x at a z, or for a king's road a z at an x. */
    private double at(Line l, int sheet, double t) {
        return switch (l.what) {
            case RIVER -> river(l.k, sheet, t);
            case ROAD -> road(l.j, sheet, t);
            case WAY -> byway(l.k, l.j, sheet, t);
            case SIDE -> sideRoad(l.town, t);
            case WALL -> river(l.town.k, sheet, t) + BANK * l.town.side;
        };
    }

    /** One line where it passes a place, worked out a step at a time, because every column of an island asks. */
    static final class Track {
        final Line line;
        /** How far along it the first step is: the middle of a block. */
        final long from;
        private final double[] at, slope, one;
        private final boolean[] there;
        /** What {@link OldKingdom} found out about the ground along it. */
        final int[] ground;

        private Track(Line line, long from, double[] at, boolean[] there) {
            this.line = line;
            this.from = from;
            this.at = at;
            this.there = there;
            slope = new double[at.length];
            one = new double[at.length];
            for (int n = 0; n < at.length; n++) {
                slope[n] = n + 1 < at.length ? at[n + 1] - at[n] : slope[n - 1];
                one[n] = 1 / Math.sqrt(1 + slope[n] * slope[n]);
            }
            ground = new int[at.length];
            java.util.Arrays.fill(ground, Integer.MIN_VALUE);
        }

        /** Leaves out every stretch of it that somebody says isn't this island's. */
        void only(java.util.function.IntPredicate ground, java.util.function.IntPredicate mine) {
            for (int n = 0; n < at.length; ) {
                if (!there[n] || !ground.test(n)) {
                    n++;
                    continue;
                }
                int end = n, all = 0, own = 0, first = -1, last = -1;
                java.util.BitSet near = new java.util.BitSet();
                while (end < at.length && there[end] && ground.test(end)) {
                    if ((end - n) % 4 == 0) {
                        all++;
                        if (mine.test(end)) {
                            own++;
                            if (first < 0) first = end;
                            last = end;
                            near.set(Math.max(0, end - 10), end + 11);
                        }
                    }
                    end++;
                }
                // It goes on to the edge of the land if that isn't far, and out over it.
                if (own > 0 && first - n < 20) near.set(Math.max(0, n - 10), first + 1);
                if (own > 0 && end - last < 20) near.set(last, end + 11);
                // And of what it keeps, none that goes on far over or under the next island's.
                boolean none = own < all * 0.4;
                for (int k = Math.max(0, n - 14); k < Math.min(at.length, end + 14); k++) if (none || !near.get(k) && (k >= n && k < end || !ground.test(k))) there[k] = false;
                n = end + 1;
            }
        }

        boolean any() {
            for (boolean b : there) if (b) return true;
            return false;
        }

        int step(double x, double z) {
            return Math.clamp((long) Math.floor(line.what == What.ROAD ? x : z) - from, 0, at.length - 1);
        }

        double at(int n) {
            return at[n];
        }

        /** How far off it a place is, or 999 where it doesn't go. In town the wall is counted from the river's side. */
        double off(double x, double z) {
            int n = step(x, z);
            if (!there[n]) return 999;
            double t = line.what == What.ROAD ? x : z, off = ((line.what == What.ROAD ? z : x) - at[n] - slope[n] * (t - from - n - 0.5)) * one[n];
            return line.what == What.WALL ? off * line.town.side : off;
        }

        /** Which way it goes at one step: x and z. */
        double[] way(int n) {
            return line.what == What.ROAD ? new double[] {one[n], slope[n] * one[n]} : new double[] {slope[n] * one[n], one[n]};
        }

        /** The nearest place on it to a place that's so far off it, and which way it goes there. */
        double[] foot(double x, double z, double off) {
            int n = step(x, z);
            if (line.what == What.ROAD) return new double[] {x + off * slope[n] * one[n], z - off * one[n], one[n], slope[n] * one[n]};
            if (line.what == What.WALL) off *= line.town.side;
            return new double[] {x - off * one[n], z + off * slope[n] * one[n], slope[n] * one[n], one[n]};
        }
    }

    /** The lines that come within so far of a place's middle, so that nothing else need be asked about them again. */
    List<Track> lines(int sheet, double x, double z, double reach) {
        List<Line> some = new ArrayList<>();
        for (long k = riverNear(sheet, x) - 1; k <= riverNear(sheet, x) + 1; k++) some.add(new Line(What.RIVER, k, 0, null));
        for (long j = roadNear(sheet, z) - 1; j <= roadNear(sheet, z) + 1; j++) some.add(new Line(What.ROAD, 0, j, null));
        for (Town t : townsNear(sheet, x, z, ROADS * 1.6)) {
            some.add(new Line(What.SIDE, 0, 0, t));
            if (t.stage > 0) some.add(new Line(What.WALL, 0, 0, t));
        }
        for (long n = (long) Math.floor((x - reach - east(sheet)) / WAYS) - 1; n <= (long) Math.floor((x + reach - east(sheet)) / WAYS) + 1; n++) for (long j = roadNear(sheet, z - reach) - 1; j <= roadNear(sheet, z + reach) + 1; j++) if (way(n, j, sheet) && country(x, z) != Countries.CHESED_ICE) some.add(new Line(What.WAY, n, j, null));
        List<Track> all = new ArrayList<>();
        for (Line l : some) {
            boolean road = l.what == What.ROAD;
            double along = road ? x : z, across = road ? z : x, wide = reach + 12;
            boolean near = false;
            for (double t = along - reach; t <= along + reach + 8 && !near; t += 8) near = Math.abs(at(l, sheet, t) - across) < wide + 8;
            if (!near) continue;
            long from = (long) Math.floor(along - reach) - 14;
            int many = (int) Math.ceil(reach * 2) + 30;
            double[] at = new double[many];
            boolean[] there = new boolean[many];
            near = false;
            for (int n = 0; n < many; n++) {
                double t = from + n + 0.5;
                at[n] = at(l, sheet, t);
                if (Math.abs(at[n] - across) >= wide + 6) continue;
                there[n] = l.what == What.RIVER || road || Math.abs(off(l, sheet, at[n], t)) < 90;
                near |= there[n] && Math.abs(at[n] - across) < wide;
            }
            if (near) all.add(new Track(l, from, at, there));
        }
        return all;
    }

    // ---- Sites ----

    private final Kept<List<Long>, java.util.Optional<Site>> sites = new Kept<>(1 << 14);

    @org.jspecify.annotations.Nullable Site site(long ix, int row, long iz) {
        return sites.get(List.of(ix, (long) row, iz), () -> java.util.Optional.ofNullable(map.site(ix, row, iz))).orElse(null);
    }

    static int sheet(int row) {
        return Math.floorDiv(row, ROWS);
    }

    /** The one island a place on a sheet belongs to, or null where there's none. */
    @org.jspecify.annotations.Nullable Site owner(int sheet, double x, double z) {
        Site best = null;
        double least = 1.05;
        for (Site s : around(sheet, x, z, 0)) {
            double d = hypot(s.x - x, s.z - z) / s.r;
            if (d < least) {
                least = d;
                best = s;
            }
        }
        return best;
    }

    List<Site> around(int sheet, double x, double z, double more) {
        List<Site> all = new ArrayList<>();
        int c = AbyssMap.cell(AbyssMap.CHESED);
        double far = 70 + more;
        for (int row = sheet * ROWS; row < sheet * ROWS + ROWS; row++) {
            double off = AbyssMap.shiftX(AbyssMap.CHESED, row), offZ = AbyssMap.shiftZ(AbyssMap.CHESED, row);
            for (long a = (long) Math.floor((x - far - off) / c); a <= (long) Math.floor((x + far - off) / c); a++) for (long b = (long) Math.floor((z - far - offZ) / c); b <= (long) Math.floor((z + far - offZ) / c); b++) {
                Site s = site(a, row, b);
                if (s != null) all.add(s);
            }
        }
        return all;
    }

    // ---- Palaces ----

    private static double top(int sheet) {
        return Slabs.LAND_MAX_Y - 24 - sheet * (double) ROWS * AbyssMap.cellHeight(AbyssMap.CHESED);
    }

    /** Whether a palace has the land there, or empties it. */
    boolean palace(int sheet, double x, double z, double more) {
        double top = top(sheet);
        for (AbyssMap.Island p : map.palacesNear(x - more, z - more, x + more, z + more, top - ROWS * AbyssMap.cellHeight(AbyssMap.CHESED), top))
            if (hypot(p.x() - x, p.z() - z) < AbyssMap.PALACE * 0.9 + more) return true;
        return false;
    }

    // ---- Countries ----

    /** Which of Chesed's countries a place is in. They're the same from top to bottom, so each has a past of its own: farms in the meadow, a pilgrims' pass over the ice, and only in the King's Land what was the King's. */
    Countries country(double x, double z) {
        return Countries.at(map, AbyssMap.CHESED, x, 0, z);
    }

    // ---- Towns ----

    private final Kept<At, java.util.Optional<Town>> towns = new Kept<>(1 << 13);
    private final Kept<At, List<Lot>> lots = new Kept<>(1 << 14);

    /** How old a sheet is: 4 at the top, where they had built for longest, and 0 at the bottom. */
    static int age(int sheet) {
        return Math.clamp(4 - sheet / ROWS, 0, 4);
    }

    @org.jspecify.annotations.Nullable Town town(long k, long j, int sheet) {
        return towns.get(new At(0, sheet, k, j), () -> java.util.Optional.ofNullable(found(k, j, sheet))).orElse(null);
    }

    private Town found(long k, long j, int sheet) {
        long h = mix(seed, k, 3, j);
        int founded = unit(h, 1) < 0.45 ? 0 : unit(h, 1) < 0.75 ? 1 : unit(h, 1) < 0.92 ? 2 : 3, stage = age(sheet) - founded;
        if (unit(h, 0) > 0.72 * THICK || stage < 0) return null;
        double[] c = crossing(k, j, sheet);
        // On the outside of the bend, where the bank is steep. It's the same one all the way down.
        double at0 = c[1] - south(sheet) + south(12), bend = river(k, 12, at0 - 60) + river(k, 12, at0 + 60) - 2 * river(k, 12, at0);
        int side = bend > 0 ? -1 : 1;
        double x = c[0] + side * (BANK + 44 + 8 * unit(h, 2)), z = road(j, sheet, x);
        if (country(x, z) != Countries.CHESED_KINGS_LAND) return null;
        if (palace(sheet, c[0] + side * (BANK + FAR[stage] / 2), z, FAR[stage] / 2 + 12)) return null;
        int alms = unit(h, 4) < 0.5 ? 1 : -1, on = stage < 1 ? 0 : -alms;
        Town t = new Town(sheet, k, j, stage, side, x, z, on, alms, h);
        // The side road goes on to the next king's road only if it can do it without a bridge.
        if (on != 0) for (double at = z; (at - road(j + on, sheet, x)) * on < 0; at += on * 12) if (toRiver(k, sheet, sideRoad(t, at), at) * side < BED + 14 || Math.abs(toRiver(sheet, sideRoad(t, at), at)) < BED + 14 || palace(sheet, sideRoad(t, at), at, 0)) return new Town(sheet, k, j, stage, side, x, z, 0, alms, h);
        return t;
    }

    /** The towns that may come near a place, or their side roads. */
    List<Town> townsNear(int sheet, double x, double z, double far) {
        List<Town> all = new ArrayList<>();
        for (long k = (long) Math.floor((x - far - east(sheet)) / RIVERS - 0.5) - 1; k <= (long) Math.floor((x + far - east(sheet)) / RIVERS + 0.5) + 1; k++) for (long j = (long) Math.floor((z - far - south(sheet)) / ROADS - 0.5) - 1; j <= (long) Math.floor((z + far - south(sheet)) / ROADS + 0.5) + 1; j++) {
            Town t = town(k, j, sheet);
            if (t != null && Math.abs(t.x - x) < far + 100 && Math.abs(t.z - z) < far) all.add(t);
        }
        return all;
    }

    /** Whether a place is in a town, or within so much of one. */
    boolean inTown(int sheet, double x, double z, double more) {
        for (Town t : townsNear(sheet, x, z, 120 + more)) if (in(t, x, z, more)) return true;
        return false;
    }

    boolean in(Town t, double x, double z, double more) {
        double d = toRiver(t.k, t.sheet, x, z) * t.side;
        return d > 8 - more && d < BANK + t.far() + more && Math.abs(z - road(t.j, t.sheet, x)) < t.deep() + more;
    }

    /** How far out its almonry is, along the side road. */
    static double alms(Town t) {
        return t.deep() + 54 + 50 * unit(t.hash, 6);
    }

    // ---- What was built ----

    /** What came to a place, and which way it pushed. */
    private Lot lot(int sheet, Build build, double x, double z, int turn, int along, int across, boolean old, long h) {
        End end = End.WATER;
        int push = (int) (unit(h, 90) * 4);
        double top = top(sheet);
        for (AbyssMap.Island p : map.palacesNear(x - 130, z - 130, x + 130, z + 130, top - ROWS * AbyssMap.cellHeight(AbyssMap.CHESED), top)) if (hypot(p.x() - x, p.z() - z) < AbyssMap.PALACE + 130) end = End.ROBBED;
        if (end == End.WATER) for (long k = riverNear(sheet, x) - 1; k <= riverNear(sheet, x) + 1; k++) {
            if (Math.abs(toRiver(k, sheet, x, z)) > 95) continue;
            // The land the river took when a dam went: below the mill, on both banks.
            for (long j = roadNear(sheet, z) - 1; j <= roadNear(sheet, z) + 1; j++) {
                Town t = town(k, j, sheet);
                if (t == null || t.stage < 1) continue;
                double m = mill(t)[1];
                if (z > m - 6 && z < m + 260) {
                    end = End.FLOOD;
                    push = 1;
                }
            }
        }
        return new Lot(build, Math.floor(x), Math.floor(z), turn, along, across, end, push, old, h);
    }

    double[] mill(Town t) {
        double z = t.z + t.deep() + 34 + 40 * unit(t.hash, 7);
        return new double[] {river(t.k, t.sheet, z) + t.side * (BED + 7), z};
    }

    /** Whether two lie on each other, or nearer than so much. */
    private static boolean meets(Lot a, Lot b, double gap) {
        double aw = (a.turn % 2 == 0 ? a.along : a.across) / 2.0, al = (a.turn % 2 == 0 ? a.across : a.along) / 2.0, bw = (b.turn % 2 == 0 ? b.along : b.across) / 2.0, bl = (b.turn % 2 == 0 ? b.across : b.along) / 2.0;
        return Math.abs(a.x - b.x) < aw + bw + gap && Math.abs(a.z - b.z) < al + bl + gap;
    }

    private static void add(List<Lot> all, Lot l, double gap) {
        for (Lot o : all) if (meets(o, l, gap)) return;
        all.add(l);
    }

    /** All of a town's buildings, and those that go with it. */
    List<Lot> of(Town t) {
        return lots.get(new At(1, t.sheet, t.k, t.j), () -> List.copyOf(lay(t)));
    }

    /** Where the tank is, from where the side road turns off: over the road from the one on the sheet above and the sheet below. */
    private double[] tank(Town t) {
        double x = t.x + 24 * t.side;
        return new double[] {Math.floor(x), Math.floor(road(t.j, t.sheet, x) + (t.sheet % 2 == 0 ? 17 : -17))};
    }

    private List<Lot> lay(Town t) {
        List<Lot> all = new ArrayList<>();
        int n = 0, s = t.sheet;
        long h = mix(t.hash, s, 0, 12), same = t.hash;
        double[] tank = tank(t), well = {t.x - 5 * t.side, t.z + 6};
        add(all, lot(s, Build.WELL, well[0], well[1], 0, 5, 5, false, mix(h, n++, 0, 10)), 0);
        if (t.stage > 0) add(all, lot(s, Build.TANK, tank[0], tank[1], 0, 11, 11, false, mix(h, n++, 0, 10)), 0);
        // Where the king's road comes in through the wall.
        double gx = river(t.k, s, t.z) + t.side * BANK;
        if (t.stage > 0) add(all, lot(s, Build.GATE, gx, road(t.j, s, gx), 0, 7, 17, false, mix(h, n++, 0, 10)), 0);
        // The hall is on the square, across from the side road's longer end.
        if (t.stage > 1) {
            double hx = t.x + t.side * (unit(same, 9) < 0.5 ? 1 : -1) * 3 + t.side * 44;
            add(all, lot(s, Build.HALL, hx, road(t.j, s, hx) + 12 * t.alms, t.alms > 0 ? 0 : 2, 19, 11, false, mix(h, n++, 0, 10)), 0);
        }
        // Rows of houses, joined, with an alley after every two or three. The oldest are by the water, and the lanes behind came later.
        for (int lane = 0; lane < 3; lane++) {
            if (lane == 1 && t.stage < 2 || lane == 2 && t.stage < 3) continue;
            double from = lane == 0 ? BANK + 15 : BANK + 14 + (t.stage > 2 ? 0 : 20), away = lane == 0 ? 0 : (lane == 1 ? t.alms : -t.alms) * 38;
            for (int e = -1; e <= 1; e += 2) {
                int run = 0;
                for (double d = from; d < BANK + t.far() - 8; ) {
                    long q = mix(same, (long) (d / 5), lane * 2 + (e > 0 ? 1 : 0), 11);
                    int wide = unit(q, 2) < 0.4 ? 14 : 20;
                    double x = river(t.k, s, t.z) + t.side * (d + wide / 2.0), z = road(t.j, s, x) + away + e * (lane == 0 ? 9.5 : 8);
                    house(all, t, lot(s, Build.TERRACE, x, z, e > 0 ? 0 : 2, wide, 9, lane == 0 && t.stage > 1 && d < BANK + 40, q));
                    d += wide;
                    if (++run >= 2 && unit(q, 3) < 0.6) {
                        d += 5;
                        run = 0;
                    }
                }
            }
        }
        if (t.stage > 0) for (int e = -1; e <= 1; e += 2) for (double d = -t.deep() + 8; d < t.deep() - 8; ) {
            long q = mix(same, (long) (d / 5) + 99, e, 13);
            int wide = unit(q, 2) < 0.4 ? 14 : 20;
            double z = t.z + d + wide / 2.0;
            house(all, t, lot(s, Build.TERRACE, sideRoad(t, z) + e * 8.5, z, e > 0 ? 3 : 1, wide, 9, false, q));
            d += wide + (unit(q, 3) < 0.4 ? 5 : 0);
        }
        // Clean water, from a spring to the tank.
        if (t.stage > 1) {
            double to = spring(t);
            add(all, lot(s, Build.SPRING, tank[0], to, 0, 9, 9, false, mix(h, n++, 0, 10)), 0);
            int way = to > t.z ? -1 : 1;
            for (double z = to + way * 26; (tank[1] - z) * way > t.deep() * 0.5; z += way * 36) add(all, lot(s, Build.ARCHES, tank[0], z, 1, 36, 5, false, mix(h, n++, 5, 11)), -1);
        }
        // The almonry: a hall, a cloister walk and a second hall round a court, where the side road ends.
        if (t.stage > 0) {
            double az = t.z + t.alms * alms(t), ax = sideRoad(t, az);
            if (Math.abs(toRiver(s, ax, az)) > 40 && !palace(s, ax, az, 24)) {
                add(all, lot(s, Build.HALL, ax, az + t.alms * 14, t.alms > 0 ? 0 : 2, 19, 11, false, mix(h, n++, 0, 10)), 0);
                add(all, lot(s, Build.COLONNADE, ax + 21, az - t.alms * 6, 1, 17, 9, false, mix(h, n++, 0, 10)), 0);
                if (t.stage > 2) add(all, lot(s, Build.HALL, ax - 21, az - t.alms * 6, 1, 17, 11, false, mix(h, n++, 0, 10)), 0);
            }
            double[] m = mill(t);
            add(all, lot(s, Build.MILL, m[0], m[1], t.side > 0 ? 3 : 1, 13, 9, false, mix(h, n++, 0, 10)), 0);
        }
        return all;
    }

    /** Out from the tank, over the road from the almonry, and not in the river. */
    double spring(Town t) {
        double x = tank(t)[0], z = t.z - t.alms * (t.deep() + 100 + 50 * unit(t.hash, 8));
        for (int n = 0; n < 16 && Math.abs(toRiver(t.sheet, x, z)) < 30; n++) z += t.alms * 6;
        return z;
    }

    private void house(List<Lot> all, Town t, Lot l) {
        double wide = (l.turn % 2 == 0 ? l.along : l.across) / 2.0, deep = (l.turn % 2 == 0 ? l.across : l.along) / 2.0;
        // Behind the wall, and off the streets and the square.
        if (toRiver(t.k, t.sheet, l.x, l.z) * t.side < BANK + 3 + wide || Math.abs(toRoad(t.j, t.sheet, l.x, l.z)) < ROAD + deep + 0.4 || Math.abs(l.x - sideRoad(t, l.z)) < STREET + wide + 0.4 && Math.abs(toSide(t, l.x, l.z)) < 99 || square(t, l.x, l.z, 5)) return;
        // Most of a town is gone altogether. What's left is a piece here and a piece there.
        if (unit(l.hash, 91) < LEFT * THICK) add(all, l, -0.6);
    }

    /** Of a street's houses, how many have anything left of them at all. Data. AL, 31 December: "more like a village missing a few ceilings and walls as opposed to a few scattered parts of buildings across most islands". */
    static final double LEFT = 0.3;

    static boolean square(Town t, double x, double z, double more) {
        return t.stage > 0 && Math.abs(x - t.x) < 13 + more && Math.abs(z - t.z) < 11 + more;
    }

    /** At a turning, where a byway meets the king's road: a lantern, so that a light on the road means there's another road there, and as often as not a few houses. */
    private List<Lot> turning(int sheet, long n, long j) {
        return lots.get(new At(2, sheet, n, j), () -> {
            boolean south = way(n, j, sheet), north = way(n, j - 1, sheet);
            if (!south && !north) return List.of();
            List<Lot> all = new ArrayList<>();
            double z = south(sheet) + (j + 0.5) * ROADS, x = 0;
            for (int go = 0; go < 4; go++) {
                x = byway(n, south ? j : j - 1, sheet, z);
                z = road(j, sheet, x);
            }
            Countries in = country(x, z);
            if (in == Countries.CHESED_ICE || !free(sheet, x, z, 26, 40)) return List.of();
            long h = mix(seed, n * 31 + sheet / ROWS, 6, j);
            int side = south ? 1 : -1, over = unit(h, 4) < 0.5 ? 1 : -1;
            if (in == Countries.CHESED_KINGS_LAND) add(all, lot(sheet, Build.LANTERN, x + 6 * over, road(j, sheet, x + 6 * over) - side * 7, 0, 3, 3, false, mix(h, 9, 0, 10)), 0);
            if (unit(h, 1) > 0.62 * THICK) return all;
            add(all, lot(sheet, Build.WELL, x - 8 * over, road(j, sheet, x - 8 * over) - side * 9, 0, 5, 5, false, mix(h, 0, 0, 10)), 0);
            int many = 1 + (int) (unit(h, 2) * 1.5);
            for (int m = 0; m < many; m++) {
                long q = mix(h, m, 1, 11);
                int wide = unit(q, 1) < 0.6 ? 20 : 14;
                double hx = x + (m == 0 ? over : m == 1 ? -over : over * 2.3) * (STREET + 3 + wide / 2.0);
                // Only the King had streets. Elsewhere it's a house by itself.
                Countries there = country(hx, z);
                if (there == Countries.CHESED_ICE) continue;
                boolean row = there == Countries.CHESED_KINGS_LAND;
                add(all, lot(sheet, row ? Build.TERRACE : Build.COTTAGE, hx, road(j, sheet, hx) + side * 9.5, side > 0 ? 0 : 2, row ? wide : 11, 9, false, q), -0.6);
            }
            return all;
        });
    }

    /** Whether nothing of a town, a bridge or a palace is near. */
    private boolean free(int sheet, double x, double z, double town, double water) {
        if (Math.abs(toRiver(sheet, x, z)) < water || palace(sheet, x, z, 12)) return false;
        for (Town t : townsNear(sheet, x, z, 360)) {
            if (in(t, x, z, town)) return false;
            double az = t.z + t.alms * alms(t);
            if (hypot(sideRoad(t, az) - x, az - z) < 44 || hypot(tank(t)[0] - x, spring(t) - z) < 22 || Math.abs(toSide(t, x, z)) < 14 || Math.abs(tank(t)[0] - x) < 12 && (z - t.z) * -t.alms > 0 && Math.abs(z - t.z) < Math.abs(spring(t) - t.z)) return false;
        }
        return true;
    }

    /** At every bridge, a house with a door in every side of it and nothing to shut any of them with; and a post the water was marked on. */
    private List<Lot> bridge(int sheet, long k, long j) {
        return lots.get(new At(3, sheet, k, j), () -> {
            long h = mix(seed, k, 7, j);
            double[] c = crossing(k, j, sheet);
            Town t = town(k, j, sheet);
            int side = t != null ? -t.side : unit(h, 0) < 0.5 ? 1 : -1, over = unit(h, 1) < 0.5 ? 1 : -1;
            double x = c[0] + side * 21, z = road(j, sheet, x) + over * 10, px = c[0] + side * 12;
            if (palace(sheet, x, z, 12)) return List.of();
            Lot post = lot(sheet, Build.POST, px, road(j, sheet, px) - over * 6, 0, 3, 3, false, mix(h, 1, 0, 10));
            return age(sheet) == 0 ? List.of(post) : List.of(lot(sheet, Build.BRIDGE_HOUSE, x, z, over > 0 ? 0 : 2, 11, 9, false, h), post);
        });
    }

    /** What stood along the byways. By the river a house up on a mound; near a town a house and its barn; and a long way from either, a fold and nobody. */
    private List<Lot> farms(int sheet, long n, long j) {
        return lots.get(new At(4, sheet, n, j), () -> {
            if (!way(n, j, sheet)) return List.of();
            List<Lot> all = new ArrayList<>();
            for (int k = 0; k < 6; k++) {
                long h = mix(seed, n * 31 + sheet / ROWS, 11 + k, j);
                double z = road(j, sheet, east(sheet) + (n + 0.5) * WAYS) + 58 + k * 84 + 30 * unit(h, 0), x = byway(n, j, sheet, z);
                if (z > road(j + 1, sheet, x) - 44 || unit(h, 1) > (country(x, z) == Countries.CHESED_MEADOW ? 0.75 : country(x, z) == Countries.CHESED_ICE ? 0 : 0.25) * THICK || !free(sheet, x, z, 34, 34)) continue;
                int side = unit(h, 2) < 0.5 ? 1 : -1;
                if (country(x + side * 24, z) == Countries.CHESED_ICE) continue;
                double wet = Math.abs(toRiver(sheet, x + side * 12, z));
                boolean town = inTown(sheet, x, z, 210);
                if (wet < 130) add(all, lot(sheet, Build.COTTAGE, x + side * 12, z, side > 0 ? 3 : 1, 11, 9, false, mix(h, 1, 0, 10)), 0);
                else if (town) {
                    add(all, lot(sheet, Build.COTTAGE, x + side * 8, z, side > 0 ? 3 : 1, 11, 9, false, mix(h, 1, 0, 10)), 0);
                    add(all, lot(sheet, Build.BARN, x + side * (20 + 4 * unit(h, 4)), z + (unit(h, 3) < 0.5 ? 8 : -8), unit(h, 5) < 0.5 ? 0 : 1, 15, 9, false, mix(h, 2, 0, 10)), 0);
                } else if (country(x + side * 24, z) == Countries.CHESED_MEADOW) add(all, lot(sheet, Build.FOLD, x + side * (12 + 14 * unit(h, 4)), z, 0, 13, 13, false, mix(h, 3, 0, 10)), 0);
            }
            return all;
        });
    }

    /**
     * What's left of whatever else there was: here and there a place where a few pieces still stand near each other, never a whole building, and in each country of its
     * own kind. About half of the islands have some stonework to them. AL, 31 December: "I like your idea of half".
     */
    static final int BIT = 78;

    /**
     * What a country's own map has on it, besides the lines: how many of its places have anything left, the most pieces there are at one, and of what. Data; another floor's
     * countries get their own. AL, 31 December: "Biome can determine both style and density, per map drawn for it", and of the ice, "could be more barren frankly".
     */
    record Style(double some, int most, Build[] tall, Build... of) {
        static final Style
            MEADOW = new Style(0.7, 3, new Build[] {Build.HEARTH, Build.HEARTH, Build.HEARTH, Build.BARN, Build.BARN, Build.LENGTH}, Build.LENGTH, Build.LENGTH, Build.LENGTH, Build.LENGTH, Build.HEARTH, Build.HEARTH, Build.FOLD, Build.FOLD, Build.BARN, Build.MARKER),
            ICE = new Style(0.16, 1, new Build[] {Build.MARKER, Build.MARKER, Build.MARKER, Build.SHELTER, Build.STEPS}, Build.MARKER, Build.MARKER, Build.MARKER, Build.SHELTER, Build.STEPS),
            KINGS = new Style(0.85, 3, new Build[] {Build.COLUMNS, Build.COLUMNS, Build.PIER, Build.PIER, Build.STEPS, Build.HEARTH}, Build.COLUMNS, Build.COLUMNS, Build.PIER, Build.PIER, Build.HEARTH, Build.STEPS, Build.STEPS);

        static Style of(Countries in) {
            return in == Countries.CHESED_MEADOW ? MEADOW : in == Countries.CHESED_ICE ? ICE : KINGS;
        }
    }

    private List<Lot> bits(int sheet, long a, long b) {
        return lots.get(new At(6, sheet, a, b), () -> {
            long h = mix(seed, a * 31 + sheet, 14, b);
            double x = (a + 0.2 + 0.6 * unit(h, 1)) * BIT, z = (b + 0.2 + 0.6 * unit(h, 2)) * BIT, turn = unit(h, 6) * Math.PI * 2;
            Style in = Style.of(country(x, z));
            if (unit(h, 0) > in.some * THICK) return List.of();
            int many = 1 + (int) (unit(h, 7) * (in.most - 0.01)), quarter = (int) (unit(h, 4) * 4);
            List<Lot> all = new ArrayList<>();
            for (int n = 0; n < many; n++) {
                long own = mix(h, n, 0, 15);
                double off = n == 0 ? 0 : 17 + 9 * unit(own, 1), at = turn + n * (2 + unit(own, 2)), px = x + off * Math.cos(at), pz = z + off * Math.sin(at), roll = unit(own, 3);
                if (Math.abs(toRiver(sheet, px, pz)) < BED + 12 || Math.abs(toRoad(sheet, px, pz)) < ROAD + 8 || Math.abs(toWay(sheet, px, pz)) < 9 || inTown(sheet, px, pz, 8) || palace(sheet, px, pz, 12)) continue;
                // Nothing of one country's is over the border in the next.
                if (Style.of(country(px, pz)) != in) continue;
                Build[] from = n == 0 ? in.tall : in.of;
                Build of = from[(int) (roll * from.length)];
                int along = switch (of) { case LENGTH -> 17; case BARN -> 15; case MARKER -> 7; case STEPS, SHELTER -> 11; default -> 13; };
                // They were one place once, so they lie the one way, or across it.
                Lot l = lot(sheet, of, px, pz, quarter + (unit(own, 4) < 0.35 ? 1 : 0) & 3, along, of == Build.LENGTH ? 5 : of == Build.BARN ? 9 : along, false, mix(own, 5, 0, 10));
                add(all, n == 0 ? l.kept() : l, 2);
            }
            return all;
        });
    }

    /** Everything built whose middle is in a box. */
    List<Lot> within(int sheet, double x0, double z0, double x1, double z1) {
        List<Lot> all = new ArrayList<>();
        for (long k = (long) Math.floor((x0 - 400 - east(sheet)) / RIVERS - 0.5) - 1; k <= (long) Math.floor((x1 + 400 - east(sheet)) / RIVERS + 0.5); k++) for (long j = (long) Math.floor((z0 - 440 - south(sheet)) / ROADS - 0.5) - 1; j <= (long) Math.floor((z1 + 440 - south(sheet)) / ROADS + 0.5); j++) {
            Town t = town(k, j, sheet);
            if (t != null) all.addAll(of(t));
            all.addAll(bridge(sheet, k, j));
        }
        for (long n = (long) Math.floor((x0 - 150 - east(sheet)) / WAYS) - 1; n <= (long) Math.floor((x1 + 150 - east(sheet)) / WAYS) + 1; n++) for (long j = (long) Math.floor((z0 - south(sheet)) / ROADS) - 2; j <= (long) Math.floor((z1 - south(sheet)) / ROADS) + 1; j++) {
            all.addAll(turning(sheet, n, j));
            all.addAll(farms(sheet, n, j));
        }
        for (long a = (long) Math.floor((x0 - 26) / BIT); a <= (long) Math.floor((x1 + 26) / BIT); a++) for (long b = (long) Math.floor((z0 - 26) / BIT); b <= (long) Math.floor((z1 + 26) / BIT); b++) for (Lot l : bits(sheet, a, b)) add(all, l, 3);
        all.removeIf(l -> l.x < x0 || l.x > x1 || l.z < z0 || l.z > z1);
        return all;
    }

    // ---- Fields ----

    static final int FIELD_X = 62, FIELD_Z = 50;
    private final Kept<At, Integer> fields = new Kept<>(1 << 14);

    /** Whether a field's cell was ploughed: 0 no; or 1 to 4 for which corner was left, and 4 more if the furrows run north to south. */
    int field(int sheet, long a, long b) {
        return fields.get(new At(5, sheet, a, b), () -> {
            long h = mix(seed, a * 31 + sheet, 8, b);
            double mx = (a + 0.5) * FIELD_X, mz = (b + 0.5) * FIELD_Z, p = 0;
            for (Town t : townsNear(sheet, mx, mz, 300)) if (!in(t, mx, mz, 28)) p = Math.max(p, 0.5 + 0.06 * t.stage - hypot(t.x - mx, t.z - mz) / 620);
            List<Lot> by = within(sheet, mx - 60, mz - 54, mx + 60, mz + 54);
            for (Lot l : by) {
                if (l.build == Build.COTTAGE || l.build == Build.BARN) p = Math.max(p, 0.8);
                if (Math.abs(l.x - mx) < 31 + l.along / 2.0 && Math.abs(l.z - mz) < 25 + l.along / 2.0) return 0;
            }
            Countries in = country(mx, mz);
            if (in == Countries.CHESED_ICE) return 0;
            if (in == Countries.CHESED_MEADOW) p = Math.max(p, 0.34);
            if (unit(h, 0) > p * THICK || Math.abs(toRiver(sheet, mx, mz)) < 48 || palace(sheet, mx, mz, 30)) return 0;
            double least = 999;
            int corner = 0;
            for (int c = 0; c < 9; c++) {
                double x = mx + (c % 3 - 1) * 28, z = mz + (c / 3 - 1) * 22, off = Math.min(Math.abs(toRoad(sheet, x, z)), Math.abs(toWay(sheet, x, z)));
                for (Town t : townsNear(sheet, x, z, ROADS)) off = Math.min(off, Math.abs(toSide(t, x, z)));
                if (off < 7) return 0;
                if (c % 3 != 1 && c / 3 != 1 && off < least) {
                    least = off;
                    corner = 1 + c / 3 + (c % 3) / 2;
                }
            }
            return Math.max(1, corner) + (unit(h, 2) < 0.6 ? 0 : 4);
        });
    }

    /** 0 where nothing was ploughed, 1 in a furrow, 2 on a ridge. The corner that was left is for whoever passes. */
    int field(int sheet, double x, double z) {
        long a = Math.floorDiv((long) Math.floor(x), (long) FIELD_X), b = Math.floorDiv((long) Math.floor(z), (long) FIELD_Z);
        double u = x - a * FIELD_X, v = z - b * FIELD_Z;
        if (u < 3 || v < 3 || u > FIELD_X - 3 || v > FIELD_Z - 3) return 0;
        int of = field(sheet, a, b);
        if (of == 0) return 0;
        int corner = (of - 1) % 4;
        if ((corner % 2 == 0 ? u - 3 : FIELD_X - 3 - u) + (corner / 2 == 0 ? v - 3 : FIELD_Z - 3 - v) < 15) return 0;
        return Math.floorMod((int) (of > 4 ? u : v) - 3, 10) < 5 ? 2 : 1;
    }
}
