package darktorch.abyss;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

/**
 * Not a check: a measurement for the relic loot model (abyss-relics.md 32.2). The two searchers of SearchTimes (the fast
 * island-review bot and the slowed player) move through a floor for an hour, many times over, and every place they pass is
 * counted once a run, by kind: the islands they walk across, those within 32 blocks of them (a short detour), and those
 * within sight (96 blocks). Chokmah's wheels and nests and Keter's crowned shards are counted the same way. The counts per
 * hour are printed; the relic containers in each kind of place come from the site code and are applied in the write-up.
 */
class RelicSources {
    static final double SIGHT = 96, NEAR = 32, FALL = 62, HOUR = 3600;
    static final int RUNS = Integer.getInteger("sources.runs", 40);

    static AbyssMap map;
    static int slab;

    /** What one run met: place key -> the closest it came (0 = walked across it). */
    static final class Met {
        final Map<String, Double> closest = new LinkedHashMap<>();
        final Map<String, String> kindOf = new LinkedHashMap<>();
        double t;

        void saw(String key, String kind, double d) {
            kindOf.put(key, kind);
            closest.merge(key, Math.max(0, d), Math::min);
        }
    }

    static double sq(double d) { return d * d; }

    static void look(Met m, double x, double y, double z, double walked) {
        List<AbyssMap.Island> near = map.islands(slab, x - 200, z - 200, x + 200, z + 200, y - 200, y + 200);
        for (AbyssMap.Island i : near) {
            double d = Math.sqrt(sq(i.x() - x) + sq(i.y() - y) + sq(i.z() - z)) - i.r();
            if (d <= SIGHT) m.saw("i" + i.hash(), i.kind().name() + kindDetail(i), d);
        }
        if (slab == AbyssMap.CHOKMAH) for (AbyssMap.Wheel w : map.wheels(slab, x - 200, z - 200, x + 200, z + 200, near)) {
            double d = Math.sqrt(sq(w.x() - x) + sq(w.y() - y) + sq(w.z() - z)) - w.a().r();
            if (d <= SIGHT) m.saw("w" + w.hash(), w.nest() ? "wheel: NEST (Greater Ophan)" : "wheel: plain", d);
        }
        if (slab == AbyssMap.KETER) for (AbyssMap.Arc a : map.shards(slab, x - 200, z - 200, x + 200, z + 200, near)) {
            if (!a.crowned()) continue;
            double[] tip = a.upperTip();
            double d = Math.sqrt(sq(tip[0] - x) + sq(tip[1] - y) + sq(tip[2] - z));
            if (d <= SIGHT) m.saw("a" + a.hash(), "shard: CROWNED (Hollow Crown)", d);
        }
    }

    static String kindDetail(AbyssMap.Island i) {
        if (i.kind() == AbyssMap.Kind.REMNANT) return ": " + List.of("throne", "doorway", "stair", "table", "colonnade", "casts").get(AbyssPlaces.remnant(i));
        if (AbyssMap.court(i)) return ": court (fountain)";
        return "";
    }

    static double[] below(double x, double y, double z, double floor) {
        double best = Double.NEGATIVE_INFINITY, r = 0;
        for (AbyssMap.Island i : map.islands(slab, x - 2, z - 2, x + 2, z + 2, floor, y)) {
            int[] c = AbyssMap.column(i, x, z);
            if (c != null && c[0] < y && c[0] > best) { best = c[0]; r = i.r(); }
        }
        return best == Double.NEGATIVE_INFINITY ? null : new double[] {best, r};
    }

    static AbyssMap.Island on(double x, double y, double z) {
        AbyssMap.Island best = null;
        double top = Double.NEGATIVE_INFINITY;
        for (AbyssMap.Island i : map.islands(slab, x - 2, z - 2, x + 2, z + 2, y - 8, y + 4)) {
            int[] c = AbyssMap.column(i, x, z);
            if (c != null && c[0] < y + 2 && c[0] > top) { top = c[0]; best = i; }
        }
        return best;
    }

    /** SearchTimes' bot, an hour long, remembering everything it passes. */
    static Met bot(Random rnd, double walkSpeed, double stay) {
        Met m = new Met();
        double t = 0, x = rnd.nextDouble() * 40000 - 20000, z = rnd.nextDouble() * 40000 - 20000, y = Slabs.LAND_MAX_Y + 20;
        double bottom = Slabs.landMinY(slab) - 40;
        int dives = 0;
        while (t < HOUR) {
            double[] land = below(x, y, z, bottom);
            if (land == null) {
                for (double d = y; d > Slabs.landMinY(slab); d -= 96) look(m, x, d, z, 0);
                t += (y - Slabs.landMinY(slab)) / FALL + 20;
                x += rnd.nextGaussian() * 150;
                z += rnd.nextGaussian() * 150;
                y = Slabs.LAND_MAX_Y + 20;
                if (++dives > 200) break;
                continue;
            }
            for (double d = y; d > land[0]; d -= 96) look(m, x, d, z, 0);
            t += (y - land[0]) / FALL + 0.5;
            y = land[0] + 1;
            AbyssMap.Island here = on(x, y, z);
            if (here != null) m.saw("i" + here.hash(), here.kind().name() + kindDetail(here), 0);
            double a = rnd.nextDouble() * Math.PI * 2, dx = Math.cos(a), dz = Math.sin(a), walked = 0;
            while (walked < 400) {
                double[] under = below(x + dx * (walked + 1), y + 4, z + dz * (walked + 1), y - 8);
                if (under == null || under[0] < y - 6) break;
                walked += 1;
                y = under[0] + 1;
                if ((int) walked % 32 == 0) look(m, x + dx * walked, y + 1.6, z + dz * walked, walked);
            }
            t += walked / walkSpeed + stay;
            x += dx * (walked + 1.5);
            z += dz * (walked + 1.5);
            look(m, x, y, z, 0);
        }
        m.t = Math.min(t, HOUR);
        return m;
    }

    static String report(String who, List<Met> runs) {
        // kind -> per-run counts at each reach
        Map<String, double[]> sum = new TreeMap<>();
        double hours = 0;
        for (Met m : runs) {
            hours += m.t / HOUR;
            Set<String> seenKinds = new HashSet<>();
            for (var e : m.closest.entrySet()) {
                String k = m.kindOf.get(e.getKey());
                double[] s = sum.computeIfAbsent(k, q -> new double[4]);
                double d = e.getValue();
                if (d <= 0) s[0]++;
                if (d <= NEAR) s[1]++;
                s[2]++;
                if (seenKinds.add(k)) s[3]++;
            }
        }
        StringBuilder out = new StringBuilder();
        for (var e : sum.entrySet()) {
            double[] s = e.getValue();
            out.append(String.format(java.util.Locale.ROOT, "SOURCES %s %-36s per hour: walked on %6.2f  within 32 %6.2f  in sight %6.2f   runs meeting one %3.0f%%%n",
                    who, e.getKey(), s[0] / hours, s[1] / hours, s[2] / hours, 100 * s[3] / runs.size()));
        }
        return out.toString();
    }

    @Test
    void measure() {
        int[] floors = {AbyssMap.KETER, AbyssMap.CHOKMAH, AbyssMap.BINAH, AbyssMap.DAAT, AbyssMap.CHESED, AbyssMap.GEVURAH};
        for (int f : floors) {
            slab = f;
            Random rnd = new Random(91 + slab);
            List<Met> bots = new ArrayList<>(), players = new ArrayList<>();
            long from = System.currentTimeMillis();
            for (int run = 0; run < RUNS; run++) {
                if (run % 10 == 0) map = new AbyssMap(AbyssMap.abyssSeed(4321 + slab * 100 + run));
                bots.add(bot(rnd, 4.3, 6));
                players.add(bot(rnd, 3, 45));
            }
            String name = AbyssMap.floorKey(slab);
            StringBuilder all = new StringBuilder();
            all.append("SOURCES ==== ").append(name).append(String.format(" (%.0f s, %d one-hour runs each)%n", (System.currentTimeMillis() - from) / 1000.0, RUNS));
            all.append(report(name + " bot   ", bots));
            all.append(report(name + " player", players));
            System.out.print(all);
            System.out.flush();
        }
    }
}
