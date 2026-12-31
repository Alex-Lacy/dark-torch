package darktorch.abyss;

import static darktorch.abyss.AbyssMap.noise;

import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.Past.Track;
import darktorch.abyss.Past.What;
import java.util.ArrayList;
import java.util.List;

/**
 * What an island has of the drowned kingdom ({@link Past}): its land is shaped by the roads, the river and the fields that went over it, and what's left
 * of the buildings stands there ({@link Ruins}, and for the rest {@link KingdomStones}). There are no blocks in here, so that the land can be worked out without the game.
 */
final class OldKingdom {
    private OldKingdom() {}

    record Piece(Past past, int sheet, List<Track> lines, List<Past.Lot> lots, List<Ruins.Ruin> ruins, List<Floor> floors, boolean fields, List<Past.Town> towns, List<Floor> squares, double keep) {
        boolean has(What w) {
            for (Track l : lines) if (l.line.what() == w) return true;
            return false;
        }
    }

    /** Ground that was made level: its middle, half its size, and how high. */
    record Floor(double x, double z, double u, double v, double y, long hash) {}

    static final Piece NOTHING = new Piece(null, 0, List.of(), List.of(), List.of(), List.of(), false, List.of(), List.of(), 0);

    private record Last(@org.jspecify.annotations.Nullable Island of, Piece is) {}

    private static volatile Last last = new Last(null, NOTHING);
    private static final Past.Kept<Island, Piece> KNOWN = new Past.Kept<>(1 << 12);
    private static final Past.Kept<Long, Past> PASTS = new Past.Kept<>(16);

    static Piece of(Island i) {
        if (i.slab() != AbyssMap.CHESED || i.world() == 0) return NOTHING;
        // It's asked for every column of an island in turn.
        Last just = last;
        if (just.of == i) return just.is;
        Piece had = KNOWN.get(i, () -> work(i));
        last = new Last(i, had);
        return had;
    }

    private static Piece work(Island i) {
        boolean plain = switch (i.kind()) { case LOAM, RAIN, SCAR, ICE, MEADOW, THUNDER, FIND -> true; default -> false; };
        // A hospice or a shrine has the middle of its island, and the road goes by.
        double keep = plain && i.kind() != AbyssMap.Kind.ICE ? 0 : AbyssMap.flat(i.kind()) + 2;
        if (i.kind() == AbyssMap.Kind.PALACE || !plain && keep <= 2 || i.scorched() || i.country() == null || i.form().odd() || AbyssMap.court(i)) return NOTHING;
        Past past = PASTS.get(i.world(), () -> new AbyssMap(i.world()).past);
        int row = (int) Math.floor((Slabs.LAND_MAX_Y - 24 - i.y()) / AbyssMap.cellHeight(i.slab())), sheet = Past.sheet(row);
        // Whatever was built here stands on its own ground. The road still goes by, but nothing else of theirs is here.
        boolean built = !plain || i.find() >= 0 && Finds.ALL.get(i.find()).share() > 0;
        double r = i.r() * 1.3;
        List<Track> lines = new ArrayList<>();
        for (Track t : past.lines(sheet, i.x(), i.z(), r)) {
            // Islands of one sheet lie over each other, and a road was only ever in one place.
            boolean road = t.line.what() == What.ROAD;
            t.only(n -> AbyssMap.base(i, road ? t.from + n + 0.5 : t.at(n), road ? t.at(n) : t.from + n + 0.5) != null, n -> {
                Past.Site s = past.owner(sheet, road ? t.from + n + 0.5 : t.at(n), road ? t.at(n) : t.from + n + 0.5);
                return s == null || s.row() == row && s.x() == i.x() && s.z() == i.z();
            });
            if (t.any()) lines.add(t);
        }
        List<Past.Lot> lots = new ArrayList<>();
        List<Ruins.Ruin> ruins = new ArrayList<>();
        if (!built) for (Past.Lot l : past.within(sheet, i.x() - r, i.z() - r, i.x() + r, i.z() + r)) {
            Past.Site s = past.owner(sheet, l.x(), l.z());
            if (s == null || s.x() != i.x() || s.z() != i.z() || s.row() != row) continue;
            // A frozen lake is older than any house.
            if (keep > 0 && AbyssMap.hypot(l.x() - i.x(), l.z() - i.z()) < keep + Math.max(l.along(), l.across()) / 2.0) continue;
            // Where it's snowed over there's as little as on the ice, whatever country it was.
            if (i.kind() == AbyssMap.Kind.ICE && i.country() != Countries.CHESED_ICE && AbyssMap.unit(l.hash(), 93) > 0.35) continue;
            lots.add(l);
            Ruins.Ruin ruin = Ruins.of(i, l, Past.age(sheet));
            if (ruin != null) ruins.add(ruin);
        }
        stands(i, lots, ruins, Past.age(sheet));
        boolean fields = false;
        for (long a = Math.floorDiv((long) (i.x() - r), (long) Past.FIELD_X); a <= Math.floorDiv((long) (i.x() + r), (long) Past.FIELD_X); a++) for (long b = Math.floorDiv((long) (i.z() - r), (long) Past.FIELD_Z); b <= Math.floorDiv((long) (i.z() + r), (long) Past.FIELD_Z); b++) fields |= past.field(sheet, a, b) != 0;
        if (lines.isEmpty() && lots.isEmpty() && !fields) return NOTHING;
        List<Floor> floors = new ArrayList<>(), squares = new ArrayList<>();
        for (Ruins.Ruin o : ruins) {
            // Half of them never had a floor.
            if (switch (o.plan()) { case FOLD, ARCHES, LENGTH, STEPS, MARKER -> true; default -> false; }) continue;
            boolean side = o.turn() % 2 != 0;
            // By the river they lived up on a mound.
            int mound = o.plan() == Ruins.Plan.COTTAGE && Math.abs(past.toRiver(sheet, o.x(), o.z())) < 130 ? 2 : 0;
            floors.add(new Floor(o.x() + 0.5, o.z() + 0.5, side ? 5 : o.along() / 2.0, side ? o.along() / 2.0 : 5, o.y() + mound, o.hash()));
        }
        List<Past.Town> towns = past.townsNear(sheet, i.x(), i.z(), r + 20);
        for (Past.Town t : towns) if (t.stage() > 0) {
            int[] c = AbyssMap.base(i, t.x(), t.z());
            if (c != null) squares.add(new Floor(t.x(), t.z(), 16, 14, c[0], 0));
        }
        return new Piece(past, sheet, lines, List.copyOf(lots), List.copyOf(ruins), floors, fields && !built && i.kind() != AbyssMap.Kind.ICE, towns, built ? List.of() : squares, keep);
    }

    /** What there is to see from the edge of an island where only odd pieces are left: the one with most land round it came down least. A town or a farm shows as it is, and out on the ice there may be nothing. */
    private static void stands(Island i, List<Past.Lot> lots, List<Ruins.Ruin> ruins, int age) {
        if (ruins.isEmpty() || i.country() == Countries.CHESED_ICE) return;
        Ruins.Ruin best = null;
        for (Ruins.Ruin o : ruins) {
            if (o.tall()) return;
            switch (o.plan()) {
                case NOOK, PORCH, WALK, STEPS, BARN, LENGTH, MARKER -> {
                    if (best == null || AbyssMap.hypot(o.x() - i.x(), o.z() - i.z()) < AbyssMap.hypot(best.x() - i.x(), best.z() - i.z())) best = o;
                }
                case FOLD, SHELTER, COTTAGE -> { }
                default -> { return; }
            }
        }
        if (best == null) return;
        for (Past.Lot l : lots) if (l.hash() == best.hash()) {
            Ruins.Ruin up = Ruins.of(i, l.kept(), age);
            if (up != null) ruins.set(ruins.indexOf(best), up);
        }
    }

    // ---- The land ----

    /** How high the ground is where a line passes a place, evened out a little along it; or -9999 where there's none. */
    private static int along(Island i, Track l, double x, double z, double off) {
        double[] f = l.foot(x, z, off);
        int step = l.step(f[0], f[1]);
        if (l.ground[step] != Integer.MIN_VALUE) return l.ground[step];
        boolean road = l.line.what() == What.ROAD;
        // Which way it goes at that step, whichever column asked first.
        double[] way = l.way(step);
        int sum = 0, n = 0;
        for (int d = -5; d <= 5; d += 5) {
            double t = l.from + step + 0.5, at = l.at(step);
            int[] c = AbyssMap.base(i, (road ? t : at) + way[0] * d, (road ? at : t) + way[1] * d);
            if (c == null) continue;
            sum += c[0];
            n++;
        }
        return l.ground[step] = n == 0 ? -9999 : Math.round(sum / (float) n);
    }

    /** Which of a river's pools a place is in. They're from six to sixteen long. */
    static long pool(Track l, long z) {
        long k = Math.floorDiv(z, 11L);
        return z < head(l, k) ? k - 1 : k;
    }

    /** Where a pool begins, with the lip that holds back the one before. */
    static long head(Track l, long pool) {
        return pool * 11 + (long) (AbyssMap.unit(AbyssMap.mix(l.line.k(), pool, 0, 97), 0) * 6);
    }

    /** How far down the river a place is: straight on, but for the lips of its pools, which go across it anyhow. */
    static long run(Track l, double x, double z) {
        return (long) Math.floor(z) + (long) Math.floor(noise(l.line.k() * 31 + 77, Math.floor(x) / 2.3, Math.floor(z) / 40) * 6);
    }

    /** The bottom of the river's bed in a pool: as low as the lowest ground along it. */
    static int bed(Island i, Track l, long step) {
        int of = (int) Math.clamp(step + 1 - Math.floorDiv(l.from, 11L), 0, l.ground.length - 1);
        if (l.ground[of] != Integer.MIN_VALUE) return l.ground[of];
        int low = 9999;
        long from = head(l, step), to = head(l, step + 1);
        for (int d = 0; d <= 2; d++) {
            double z = from + (to - 1 - from) * d / 2 + 0.5;
            int[] c = AbyssMap.base(i, l.at(l.step(0, z)), z);
            if (c != null) low = Math.min(low, c[0]);
        }
        return l.ground[of] = low == 9999 ? -9999 : low - 3;
    }

    static double half(What w) {
        return switch (w) { case ROAD -> Past.ROAD; case SIDE -> Past.STREET; case WAY -> Past.WAY; case RIVER -> Past.BED; case WALL -> Past.WALL; };
    }

    /** An island's land in one column with the old kingdom's in it: made level where they built, cut and banked for the roads, dug out by the river and ploughed. */
    static int @org.jspecify.annotations.Nullable [] shaped(Island i, double x, double z, int @org.jspecify.annotations.Nullable [] land, List<Spots.Spot> spots) {
        if (land == null || i.slab() != AbyssMap.CHESED || i.world() == 0) return land;
        Piece p = of(i);
        if (p == NOTHING) return land;
        double y = land[0];
        if (p.fields) {
            int f = p.past.field(p.sheet, x, z);
            if (f == 2) y += 1;
        }
        for (Floor f : p.squares) if (Math.abs(x - f.x) < f.u && Math.abs(z - f.z) < f.v) y = f.y;
        for (Floor f : p.floors) {
            // The floor it had, and a little round that.
            double d = Math.max(0, Math.max(Math.abs(x - f.x) - f.u, Math.abs(z - f.z) - f.v));
            if (d >= 5) continue;
            double w = 1 - d / 5;
            y += (f.y + (noise(f.hash + 30, x / 9, z / 9) - 0.5) * 1.4 - y) * w * w * (3 - 2 * w);
        }
        double river = 999;
        int bottom = land[1];
        for (Track l : p.lines) if (l.line.what() == What.RIVER) {
            double a = Math.abs(l.off(x, z));
            if (a >= 15) continue;
            river = Math.min(river, a);
            long at = run(l, x, z), step = pool(l, at);
            int here = bed(i, l, step);
            if (here == -9999) continue;
            double low = a < 3.2 ? here : a < Past.BED ? here + 1 + (noise(i.hash() + 90, x / 2.5, z / 2.5) > 0.6 ? 1 : 0) : 0;
            // A lip between one pool and the next.
            if (a < 3.2 && at == head(l, step)) low = Math.max(here, bed(i, l, step - 1)) + 1;
            if (a < Past.BED) {
                y = Math.min(y, low);
                bottom = Math.min(bottom, (int) low - 4);
            } else {
                double was = y;
                y += (Math.min(y, here + 2) - y) * (1 - (a - Past.BED) / (15 - Past.BED));
                // Its banks have as much under them as they had, or they'd come apart where the land is thin.
                if (y < was - 0.5) bottom = Math.min(bottom, (int) Math.floor(y) - 4);
            }
        }
        for (Track l : p.lines) {
            What what = l.line.what();
            if (what == What.RIVER || what == What.WALL || river < Past.BED + 0.5) continue;
            double off = l.off(x, z), a = Math.abs(off), half = half(what), bank = what == What.WAY ? 2.5 : 6;
            if (a >= half + bank) continue;
            int mid = along(i, l, x, z, off);
            if (mid == -9999) continue;
            double w = a <= half ? 1 : 1 - (a - half) / bank;
            y += (mid - y) * w * w * (3 - 2 * w);
        }
        // What stands on ground of its own keeps it.
        for (Spots.Spot s : spots) y = land[0] + (y - land[0]) * Math.clamp((s.to(x, z) - s.level() - 1) / 5, 0, 1);
        if (p.keep > 0) y = land[0] + (y - land[0]) * Math.clamp((AbyssMap.hypot(x - i.x(), z - i.z()) - p.keep) / 6, 0, 1);
        int hi = Math.max(bottom + 1, (int) Math.round(y));
        return hi == land[0] && bottom == land[1] ? land : new int[] {hi, bottom};
    }

    /** How far a place is from anything of it that a tree or a find shouldn't stand on. */
    static double clear(Island i, double x, double z) {
        Piece p = of(i);
        double least = Double.MAX_VALUE;
        for (Ruins.Ruin r : Ruins.of(i)) least = Math.min(least, AbyssMap.hypot(x - r.x() - 0.5, z - r.z() - 0.5) - r.reach() * 0.8);
        if (p == NOTHING) return least;
        for (Track l : p.lines) least = Math.min(least, Math.abs(l.off(x, z)) - half(l.line.what()));
        for (Past.Lot l : p.lots) if (l.build() == Past.Build.WELL || l.build() == Past.Build.LANTERN || l.build() == Past.Build.POST) least = Math.min(least, AbyssMap.hypot(x - l.x(), z - l.z()) - 3);
        return least;
    }

    /** Where the king's road goes over the river on an island, or null. */
    static double @org.jspecify.annotations.Nullable [] bridge(Island i) {
        Piece p = of(i);
        for (Track l : p.lines) if (l.line.what() == What.ROAD) for (Track w : p.lines) if (w.line.what() == What.RIVER) {
            double[] c = p.past.crossing(w.line.k(), l.line.j(), p.sheet);
            if (AbyssMap.hypot(c[0] - i.x(), c[1] - i.z()) < i.r() * 0.5) return new double[] {c[0], i.y(), c[1]};
        }
        return null;
    }

    /** Where the king's road stops in the air to the east of an island, or null. */
    static double @org.jspecify.annotations.Nullable [] end(Island i) {
        Piece p = of(i);
        for (Track l : p.lines) if (l.line.what() == What.ROAD) for (double x = i.x(); x < i.x() + i.r() * 1.3; x++) {
            double z = p.past.road(l.line.j(), p.sheet, x);
            if (AbyssMap.column(i, x, z) != null && AbyssMap.column(i, x + 2, z) == null && AbyssMap.column(i, x + 6, z) == null) return new double[] {x, AbyssMap.column(i, x, z)[0], z};
        }
        return null;
    }
}
