package darktorch.abyss;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

/**
 * Not a check: a measurement for the findability rule (abyss-findability-rule.md). A searcher moves through a floor until
 * each kind of place first comes within sight, many times over, and the typical times are printed. Two ways of moving:
 * the island-review bot's (land, cross the island, step off, fall to the next one; back to the top of the floor when it
 * falls out of the bottom), and a straight traveller at the design's assumed 3 blocks a second.
 */
class SearchTimes {
    /** The slowed player: a walk with stops, and this long on each island fighting and looting. */
    static final double PLAYER_WALK = 3, PLAYER_STAY = 45;
    static final double SIGHT = 96, WALK = 4.3, LOOK = 6, FALL = 62, TRAVEL = 3, LIMIT = 2 * 3600;
    static final int RUNS = Integer.getInteger("search.runs", 30);

    record Place(String name, Predicate<AbyssMap.Island> island, Predicate<AbyssMap.Wheel> wheel, double far) {
        static Place kind(String k) {
            AbyssMap.Kind want = Arrays.stream(AbyssMap.Kind.values()).filter(x -> x.name().equals(k)).findFirst().orElse(null);
            return new Place(k, i -> want != null && i.kind() == want, null, 0);
        }
        /** A camp seen by its far lamp (AbyssSky draws it at full strength out to 200 blocks from its middle). */
        static Place lamp(double far) {
            return new Place("CAMP by its lamp, " + (int) far, i -> i.kind() == AbyssMap.Kind.CAMP, null, far);
        }
        static Place wheels(String name, Predicate<AbyssMap.Wheel> w) {
            return new Place(name, null, w, 0);
        }
    }

    static AbyssMap map;
    static int slab;

    static double[] times(List<Place> places, double x, double y, double z) {
        double[] got = new double[places.size()];
        return got;
    }

    /** Marks the places in sight from here, at time t. */
    static void look(List<Place> places, double[] first, double t, double x, double y, double z) {
        boolean all = true;
        for (double f : first) if (f < 0) all = false;
        if (all) return;
        List<AbyssMap.Island> near = map.islands(slab, x - 330, z - 330, x + 330, z + 330, y - 330, y + 330);
        List<AbyssMap.Wheel> wheels = null;
        for (int k = 0; k < places.size(); k++) {
            if (first[k] >= 0) continue;
            Place p = places.get(k);
            if (p.island != null) {
                for (AbyssMap.Island i : near)
                    if (p.island.test(i) && (p.far > 0 ? Math.sqrt(sq(i.x() - x) + sq(i.y() - y) + sq(i.z() - z)) <= p.far : Math.sqrt(sq(i.x() - x) + sq(i.y() - y) + sq(i.z() - z)) - i.r() <= SIGHT)) { first[k] = t; break; }
            } else {
                if (wheels == null) wheels = map.wheels(slab, x - 200, z - 200, x + 200, z + 200, near);
                for (AbyssMap.Wheel w : wheels)
                    if (p.wheel.test(w) && Math.sqrt(sq(w.x() - x) + sq(w.y() - y) + sq(w.z() - z)) - w.a().r() <= SIGHT) { first[k] = t; break; }
            }
        }
    }

    static double sq(double d) { return d * d; }

    /** The top of the highest island under a point, and which. */
    static double[] below(double x, double y, double z) {
        return below(x, y, z, Slabs.landMinY(slab) - 40);
    }

    static double[] below(double x, double y, double z, double floor) {
        double best = Double.NEGATIVE_INFINITY, r = 0;
        for (AbyssMap.Island i : map.islands(slab, x - 2, z - 2, x + 2, z + 2, floor, y)) {
            int[] c = AbyssMap.column(i, x, z);
            if (c != null && c[0] < y && c[0] > best) { best = c[0]; r = i.r(); }
        }
        return best == Double.NEGATIVE_INFINITY ? null : new double[] {best, r};
    }

    static double[] bot(List<Place> places, Random rnd) {
        return bot(places, rnd, WALK, LOOK);
    }

    static double[] bot(List<Place> places, Random rnd, double WALK, double LOOK) {
        double[] first = new double[places.size()];
        Arrays.fill(first, -1);
        double t = 0, x = rnd.nextDouble() * 40000 - 20000, z = rnd.nextDouble() * 40000 - 20000, y = Slabs.LAND_MAX_Y + 20;
        int dives = 0;
        while (t < LIMIT) {
            double[] land = below(x, y, z);
            if (land == null) {
                // Out of the bottom: a new dive from the top, not far off.
                for (double d = y; d > Slabs.landMinY(slab); d -= 96) look(places, first, t + (y - d) / FALL, x, d, z);
                t += (y - Slabs.landMinY(slab)) / FALL + 20;
                x += rnd.nextGaussian() * 150;
                z += rnd.nextGaussian() * 150;
                y = Slabs.LAND_MAX_Y + 20;
                if (++dives > 60) break;
                continue;
            }
            for (double d = y; d > land[0]; d -= 96) look(places, first, t + (y - d) / FALL, x, d, z);
            t += (y - land[0]) / FALL + 0.5;
            y = land[0] + 1;
            // Across the island in a random direction, looking as it goes, and off the far edge.
            double a = rnd.nextDouble() * Math.PI * 2, dx = Math.cos(a), dz = Math.sin(a), walked = 0;
            while (walked < 400) {
                double[] under = below(x + dx * (walked + 1), y + 4, z + dz * (walked + 1), y - 8);
                if (under == null || under[0] < y - 6) break;
                walked += 1;
                y = under[0] + 1;
                if ((int) walked % 32 == 0) look(places, first, t + walked / WALK, x + dx * walked, y + 1.6, z + dz * walked);
            }
            t += walked / WALK + LOOK;
            x += dx * (walked + 1.5);
            z += dz * (walked + 1.5);
            look(places, first, t, x, y, z);
            boolean all = true;
            for (double f : first) if (f < 0) all = false;
            if (all) break;
        }
        return first;
    }

    static double[] traveller(List<Place> places, Random rnd) {
        double[] first = new double[places.size()];
        Arrays.fill(first, -1);
        double x = rnd.nextDouble() * 40000 - 20000, z = rnd.nextDouble() * 40000 - 20000;
        double y = Slabs.landMinY(slab) + rnd.nextDouble() * (Slabs.LAND_MAX_Y - Slabs.landMinY(slab)), a = rnd.nextDouble() * Math.PI * 2;
        for (double t = 0; t < LIMIT; t += 32 / TRAVEL) {
            look(places, first, t, x, y, z);
            boolean all = true;
            for (double f : first) if (f < 0) all = false;
            if (all) break;
            x += Math.cos(a) * 32;
            z += Math.sin(a) * 32;
            if (rnd.nextDouble() < 32.0 / 300) a += rnd.nextGaussian() * 1.2;
            y = Math.max(Slabs.landMinY(slab) + 20, Math.min(Slabs.LAND_MAX_Y, y + rnd.nextGaussian() * 6));
        }
        return first;
    }

    static String report(String what, List<Place> places, List<double[]> runs) {
        StringBuilder out = new StringBuilder();
        for (int k = 0; k < places.size(); k++) {
            List<Double> found = new ArrayList<>();
            for (double[] r : runs) if (r[k] >= 0) found.add(r[k] / 60);
            found.sort(null);
            double share = found.size() / (double) runs.size();
            // The median over every run, counting a run that never found it as longer than the limit.
            List<Double> all = new ArrayList<>(found);
            while (all.size() < runs.size()) all.add(Double.POSITIVE_INFINITY);
            all.sort(null);
            out.append(String.format(java.util.Locale.ROOT, "SEARCH %s %-28s found %3.0f%%  p25 %s  median %s  p75 %s  p90 %s  (minutes, %d runs, limit %.0f min)%n", what, places.get(k).name,
                    share * 100, m(all, 0.25), m(all, 0.5), m(all, 0.75), m(all, 0.9), runs.size(), LIMIT / 60));
        }
        return out.toString();
    }

    static String m(List<Double> l, double q) {
        double v = l.get(Math.min(l.size() - 1, (int) Math.floor(q * l.size())));
        return Double.isInfinite(v) ? "never" : String.format(java.util.Locale.ROOT, "%.1f", v);
    }

    @Test
    void measure() {
        Map<Integer, List<Place>> floors = new LinkedHashMap<>();
        floors.put(AbyssMap.CHOKMAH, List.of(Place.kind("CAMP"), Place.lamp(200), Place.kind("STACKS"), Place.kind("OBSERVATORY"),
                Place.wheels("any wheel", w -> true),
                Place.wheels("wheel 60+ across", w -> w.a().r() >= 30),
                Place.wheels("nest, 1 in 8 of 60+", w -> w.a().r() >= 30 && AbyssMap.unit(w.hash(), 20) < 0.125),
                Place.wheels("nest, 1 in 4 of 60+", w -> w.a().r() >= 30 && AbyssMap.unit(w.hash(), 20) < 0.25),
                Place.wheels("nest, 1 in 2 of 60+", w -> w.a().r() >= 30 && AbyssMap.unit(w.hash(), 20) < 0.5),
                Place.wheels("nest, 1 in 4 of all", w -> AbyssMap.unit(w.hash(), 20) < 0.25)));
        floors.put(AbyssMap.BINAH, List.of(Place.kind("CAMP"), Place.lamp(200), Place.kind("GRAVEYARD"), Place.kind("BARROW")));
        floors.put(AbyssMap.CHESED, List.of(Place.kind("PALACE"), Place.kind("CAMP"), Place.lamp(200), Place.kind("HOSPICE"), Place.kind("SHRINE")));
        floors.put(AbyssMap.GEVURAH, List.of(Place.kind("TRIAL"), Place.kind("CAMP"), Place.lamp(200), Place.kind("BLADES")));
        StringBuilder all = new StringBuilder();
        for (var e : floors.entrySet()) {
            slab = e.getKey();
            map = new AbyssMap(AbyssMap.abyssSeed(1234 + slab));
            Random rnd = new Random(77 + slab);
            List<double[]> bots = new ArrayList<>(), travellers = new ArrayList<>(), players = new ArrayList<>();
            long from = System.currentTimeMillis();
            for (int run = 0; run < RUNS; run++) {
                if (run % 20 == 0) map = new AbyssMap(AbyssMap.abyssSeed(1234 + slab * 100 + run));
                bots.add(bot(e.getValue(), rnd));
                travellers.add(traveller(e.getValue(), rnd));
                players.add(bot(e.getValue(), rnd, PLAYER_WALK, PLAYER_STAY));
            }
            String name = AbyssMap.floorKey(slab);
            all.append("SEARCH ==== ").append(name).append(String.format(" (%.0f s)%n", (System.currentTimeMillis() - from) / 1000.0));
            all.append(report(name + " bot      ", e.getValue(), bots));
            all.append(report(name + " traveller", e.getValue(), travellers));
            all.append(report(name + " player   ", e.getValue(), players));
            System.out.print(all);
            System.out.flush();
            all.setLength(0);
        }
    }
}
