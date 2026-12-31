package darktorch.abyss;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PastTest {
    private static AbyssMap map(long seed) {
        return new AbyssMap(AbyssMap.abyssSeed(seed));
    }

    /** What's known of an island before it's made is where it turns out to be. */
    @Test
    void sitesAreWhereTheIslandsAre() {
        AbyssMap map = map(3);
        int all = 0, same = 0;
        for (long a = -12; a < 12; a++) for (long b = -12; b < 12; b++) for (int row = 0; row < 120; row += 7) {
            Past.Site s = map.past.site(a, row, b);
            AbyssMap.Island i = map.island(AbyssMap.CHESED, a, row, b);
            all++;
            if (s == null ? i == null : i != null && s.x() == i.x() && s.y() == i.y() && s.z() == i.z() && s.hash() == i.hash()) same++;
        }
        assertTrue(same > all * 0.985, same + " of " + all);
    }

    /** How much there is of it, that every building has one island at most, and, if asked, its map. */
    @Test
    void theresAsMuchOfItAsThereShouldBe() throws Exception {
        int sites = 0, built = 0, tall = 0, lines = 0, bare = 0, houses = 0;
        Set<Long> seen = new HashSet<>();
        for (long seed = 1; seed <= 3; seed++) {
            Past past = map(seed).past;
            for (int sheet = 0; sheet < 25; sheet += 6) {
                java.util.Map<Past.Site, Integer> has = new java.util.HashMap<>();
                for (Past.Lot l : past.within(sheet, -1500, -1200, 1500, 1200)) {
                    assertTrue(seen.add(AbyssMap.mix(l.hash(), seed, sheet, 0)), "twice over: " + l);
                    Past.Site s = past.owner(sheet, l.x(), l.z());
                    if (s != null) has.merge(s, 1, Integer::sum);
                    boolean ice = l.build() == Past.Build.FOLD || l.build() == Past.Build.BARN;
                    for (int c = 0; c < 9 && ice; c++) ice = past.country(l.x() + (c % 3 - 1) * 60, l.z() + (c / 3 - 1) * 60) == Countries.CHESED_ICE;
                    assertTrue(!ice, "a farm on the ice: " + l);
                    houses++;
                }
                for (Past.Site s : past.around(sheet, 0, 0, 1000)) {
                    sites++;
                    boolean line = Math.abs(past.toRiver(sheet, s.x(), s.z())) < s.r() || Math.abs(past.toRoad(sheet, s.x(), s.z())) < s.r();
                    for (Past.Town t : past.townsNear(sheet, s.x(), s.z(), 900)) line |= Math.abs(past.toSide(t, s.x(), s.z())) < s.r();
                    for (int d = -40; d <= 40; d += 20) line |= Math.abs(past.toWay(sheet, s.x() + d, s.z())) < 12;
                    int fields = 0;
                    for (int dx = -30; dx <= 30; dx += 10) for (int dz = -30; dz <= 30; dz += 10) if (past.field(sheet, s.x() + dx, s.z() + dz) > 0) fields++;
                    if (has.containsKey(s)) built++;
                    else if (line || fields > 8) lines++;
                    else bare++;
                }
            }
        }
        System.out.printf(Locale.ROOT, "PAST %d sites: %.1f%% built on, %.1f%% with a line or a field, %.1f%% bare; %d buildings%n", sites, built * 100.0 / sites, lines * 100.0 / sites, bare * 100.0 / sites, houses);
        String to = System.getenv("PAST_MAP");
        if (to != null) for (int sheet : new int[] {3, 4, 12, 22}) Files.writeString(Path.of(to + sheet + ".json"), json(map(7).past, sheet, -600, -500, 1200, 1000));
        // About half in the meadow and the King's Land, and hardly any on the ice.
        assertTrue(built > sites * 0.25 && built < sites * 0.45, "too much or too little of it");
    }

    private static String json(Past p, int sheet, int x0, int z0, int w, int h) {
        StringBuilder b = new StringBuilder("{\"size\":[" + w + "," + h + "],\"rivers\":[");
        java.util.function.BiFunction<java.util.function.DoubleFunction<double[]>, double[], String> line = (f, of) -> {
            StringBuilder o = new StringBuilder();
            for (double t = of[0]; t <= of[1]; t += 8) {
                double[] at = f.apply(t);
                o.append(o.isEmpty() ? "" : ",").append(String.format(Locale.ROOT, "[%.1f,%.1f]", at[0] - x0, at[1] - z0));
            }
            return o.toString();
        };
        List<String> of = new java.util.ArrayList<>();
        for (long k = p.riverNear(sheet, x0) - 1; k <= p.riverNear(sheet, x0 + w) + 1; k++) {
            long n = k;
            of.add("{\"raw\":1,\"w\":14,\"pts\":[" + line.apply(z -> new double[] {p.river(n, sheet, z), z}, new double[] {z0, z0 + h}) + "]}");
        }
        b.append(String.join(",", of)).append("],\"roads\":[");
        of.clear();
        for (long j = p.roadNear(sheet, z0) - 1; j <= p.roadNear(sheet, z0 + h) + 1; j++) {
            long n = j;
            of.add("{\"raw\":1,\"w\":7,\"pts\":[" + line.apply(x -> new double[] {x, p.road(n, sheet, x)}, new double[] {x0, x0 + w}) + "]}");
        }
        for (long n = (long) Math.floor((x0 - Past.east(sheet)) / Past.WAYS) - 1; n <= (x0 + w - Past.east(sheet)) / Past.WAYS + 1; n++) {
            long q = n;
            StringBuilder run = new StringBuilder();
            for (int z = z0; z <= z0 + h + 4; z += 4) {
                boolean on = z <= z0 + h;
                if (on) {
                    double x = 0;
                    on = false;
                    for (long j = p.roadNear(sheet, z) - 1; j <= p.roadNear(sheet, z) + 1 && !on; j++) {
                        x = p.byway(q, j, sheet, z);
                        on = p.way(q, j, sheet) && p.band(sheet, x, z) == j && Math.abs(p.toWay(sheet, x, z)) < 1;
                    }
                    if (on) run.append(run.isEmpty() ? "" : ",").append(String.format(Locale.ROOT, "[%.1f,%d]", x - x0, z - z0));
                }
                if (!on && !run.isEmpty()) {
                    of.add("{\"raw\":1,\"w\":2,\"pts\":[" + run + "]}");
                    run.setLength(0);
                }
            }
        }
        for (Past.Town t : p.townsNear(sheet, x0 + w / 2.0, z0 + h / 2.0, w)) {
            double from = Double.NaN, last = 0;
            for (double z = t.z() - 1000; z < t.z() + 1000; z++) if (p.toSide(t, p.sideRoad(t, z), z) != 999) {
                if (Double.isNaN(from)) from = z;
                last = z;
            }
            of.add("{\"raw\":1,\"w\":5,\"pts\":[" + line.apply(z -> new double[] {p.sideRoad(t, z), z}, new double[] {from, last}) + "]}");
        }
        b.append(String.join(",", of)).append("],\"rings\":[");
        of.clear();
        for (Past.Town t : p.townsNear(sheet, x0 + w / 2.0, z0 + h / 2.0, w)) of.add(String.format(Locale.ROOT, "[%.1f,%.1f,%d]", t.x() - x0, t.z() - z0, t.stage()));
        b.append(String.join(",", of)).append("],\"walls\":[");
        of.clear();
        for (Past.Town t : p.townsNear(sheet, x0 + w / 2.0, z0 + h / 2.0, w)) if (t.stage() > 0) {
            StringBuilder o = new StringBuilder();
            for (double z = t.z() - t.deep() - 13; z < t.z() + t.deep() + 13; z += 4) o.append(o.isEmpty() ? "" : ",").append(String.format(Locale.ROOT, "[%.1f,%.1f]", p.river(t.k(), sheet, z) + t.side() * Past.BANK - x0, z - z0));
            of.add("[" + o + "]");
        }
        b.append(String.join(",", of)).append("],\"buildings\":[");
        of.clear();
        for (Past.Lot l : p.within(sheet, x0, z0, x0 + w, z0 + h)) of.add(String.format(Locale.ROOT, "{\"kind\":\"%s\",\"x\":%.1f,\"z\":%.1f,\"w\":%d,\"l\":%d,\"turn\":%d,\"end\":\"%s\",\"push\":%d,\"old\":%b}", l.build(), l.x() - x0, l.z() - z0, l.along(), l.across(), l.turn() * 90, l.end(), l.push(), l.old()));
        b.append(String.join(",", of)).append("],\"islands\":[");
        of.clear();
        for (Past.Site s : p.around(sheet, x0 + w / 2.0, z0 + h / 2.0, w / 2.0 + 40)) of.add(String.format(Locale.ROOT, "{\"x\":%.1f,\"z\":%.1f,\"r\":%.1f,\"row\":%d}", s.x() - x0, s.z() - z0, s.r(), Math.floorMod(s.row(), 5)));
        b.append(String.join(",", of)).append("],\"grid\":[");
        of.clear();
        for (int z = 0; z < h; z += 2) {
            StringBuilder row = new StringBuilder("\"");
            for (int x = 0; x < w; x += 2) row.append(p.field(sheet, x0 + x + 0.5, z0 + z + 0.5));
            of.add(row.append("\"").toString());
        }
        return b.append(String.join(",", of)).append("]}").toString();
    }
}
