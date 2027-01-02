package darktorch.abyss;

import darktorch.abyss.AbyssGenerator.Builder;
import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.AbyssMap.Kind;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What tells one country from the next underfoot: its ground, and what stands about on it. Laid straight after an island's own land, so
 * that the Tree, the buildings and the small plants all go on top of it, and never where something is going to be built.
 */
final class CountryLand {
    private CountryLand() {}

    /** What a block near the top of an island is instead, as in a Kit, or null to leave it. {@code deep} is 0 for the top one. */
    private interface Ground {
        String at(Island i, long x, long z, int deep, double fine, double broad);
    }

    /** Something that stands about: one try to every {@code apart} blocks each way, and that share of them come up. */
    private record Growth(int apart, double share, int reach, Consumer<Kit> build) {}

    private static final Map<Countries, Ground> GROUND = new EnumMap<>(Countries.class);
    private static final Map<Countries, List<Growth>> GROWN = new EnumMap<>(Countries.class);
    /** Islands that are one thing from edge to edge and keep their own ground. */
    private static final EnumSet<Kind> APART = EnumSet.of(Kind.ARRIVAL, Kind.PALACE, Kind.GRAVEYARD, Kind.WHEEL, Kind.STACKS, Kind.WELL, Kind.MOUNT, Kind.STEPWELL, Kind.TRIAL, Kind.GROVE);

    /** How deep the ash lies where the usual is so many blocks: heaped in the Drifts, and only in the hollows elsewhere, with the ground showing between. */
    static double ash(Countries c, double usual) {
        return c == null ? usual : switch (c) {
            case KETER_DRIFTS -> usual * 1.4;
            case KETER_BRAKE -> usual * 0.7 - 1.2;
            case KETER_SHARDS -> usual * 0.8 - 1.4;
            case KETER_FEATHERS -> usual * 0.7 - 1;
            case KETER_COURT -> usual * 0.6 - 1.9;
            default -> usual;
        };
    }

    /** What's left of the paths between things that stand on one island. */
    private static void paths(Builder b, Island i) {
        if (Spots.of(i).size() < (i.find() < 0 ? 1 : 2) || !b.near(i, 0)) return;
        BlockState[] of = Kit.states(switch (i.slab()) {
            case AbyssMap.KETER -> "polished_crownstone|crownstone_bricks|crownstone_bricks";
            case AbyssMap.BINAH -> "polished_nightstone|nightstone_bricks|cracked_nightstone_bricks";
            // Trodden earth, where there's earth, and stone on the ice.
            case AbyssMap.CHESED -> i.country() == Countries.CHESED_MEADOW ? "dirt_path|dirt_path|coarse_dirt" : "polished_mercystone|mercystone_bricks|mossy_mercystone_bricks";
            case AbyssMap.GEVURAH -> "polished_wrathstone|wrathstone_bricks|wrathstone_bricks";
            case AbyssMap.TIFERET -> i.country() == Countries.TIFERET_OPEN ? "polished_travertine|travertine_bricks|travertine_bricks" : "dirt_path|dirt_path|coarse_dirt";
            case AbyssMap.NETZACH -> "coarse_dirt|coarse_dirt|rooted_dirt|gravel";
            case AbyssMap.YESOD -> "polished_violet_rock|violet_bricks|violet_bricks";
            default -> "polished_sagestone|sagestone_bricks|sagestone_bricks";
        });
        b.columns(i, (x, z, hi, lo, n) -> {
            if (Spots.path(i, x + 0.5, z + 0.5)) b.put(x, hi, z, of[(int) (b.hash(x, hi, z, 608) * of.length)]);
        });
    }

    static void dress(Builder b, Island i) {
        ground(b, i);
        if (Spots.on(i.slab())) paths(b, i);
        if (i.slab() == AbyssMap.KETER && b.near(i, 10) && KeterCourse.marked(b.map, i)) {
            double[] at = KeterCourse.shard(i);
            Kit k = new Kit(new AbyssSites.Site(b, i, (long) Math.floor(at[0]), (int) at[1], (long) Math.floor(at[2]), i.hash()));
            KeterGames.shard(k);
            k.placed();
        }
    }

    private static void ground(Builder b, Island i) {
        if (i.country() == null || APART.contains(i.kind()) || !b.near(i, 10)) return;
        Ground ground = GROUND.get(i.country());
        if (ground != null) b.columns(i, (x, z, hi, lo, n) -> {
            double fine = AbyssMap.noise(i.hash() + 601, x / 4.0, z / 4.0), broad = AbyssMap.noise(i.hash() + 602, x / 11.0, z / 11.0);
            for (int deep = 0; deep < 2 && hi - deep > lo; deep++) {
                String of = ground.at(i, x, z, deep, fine, broad);
                if (of == null) continue;
                BlockState[] all = Kit.states(of);
                BlockState s = all[(int) (b.hash(x, hi - deep, z, 603) * all.length)];
                if (s != null) b.put(x, hi - deep, z, s);
            }
        });
        if (i.slab() == AbyssMap.GEVURAH && darktorch.fight.Rounds.walked(b.map, i)) groove(b, i);
        double level = i.find() >= 0 ? 0 : AbyssMap.flat(i);
        // Nothing stands between the throne and whoever is walking up to it.
        boolean throne = i.kind() == Kind.REMNANT && AbyssPlaces.remnant(i) == 0;
        if (i.country() == Countries.NETZACH_VINTAGE) vines(b, i, level);
        List<Growth> all = GROWN.getOrDefault(i.country(), List.of());
        for (int n = 0; n < all.size(); n++) {
            Growth g = all.get(n);
            for (long gx = Math.floorDiv(b.vx - g.reach, g.apart); gx * g.apart <= b.vx + 15 + g.reach; gx++) for (long gz = Math.floorDiv(b.vz - g.reach, g.apart); gz * g.apart <= b.vz + 15 + g.reach; gz++) {
                long h = AbyssMap.mix(i.hash(), gx, 604 + n, gz);
                if (AbyssMap.unit(h, 0) >= g.share) continue;
                long x = gx * g.apart + (long) (AbyssMap.unit(h, 1) * g.apart), z = gz * g.apart + (long) (AbyssMap.unit(h, 2) * g.apart);
                if (x + g.reach < b.vx || x - g.reach > b.vx + 15 || z + g.reach < b.vz || z - g.reach > b.vz + 15) continue;
                if (AbyssMap.hypot(x + 0.5 - i.x(), z + 0.5 - i.z()) < (level > 0 ? level + 1 + g.reach * 0.6 : 0)) continue;
                if (Spots.clear(i, x + 0.5, z + 0.5) < (Spots.on(i.slab()) ? g.reach * 0.6 - 0.5 : 1 + g.reach * 0.6)) continue;
                if (throne && Math.abs(x - i.x()) < 5 + g.reach && z - i.z() > 0 && z - i.z() < 27 + g.reach) continue;
                int[] c = AbyssMap.column(i, x + 0.5, z + 0.5);
                // It stands on ground, not on a brink.
                if (c == null || c[0] - c[1] < 3 || AbyssMap.column(i, x + 2.5, z + 0.5) == null || AbyssMap.column(i, x - 1.5, z + 0.5) == null || AbyssMap.column(i, x + 0.5, z + 2.5) == null || AbyssMap.column(i, x + 0.5, z - 1.5) == null) continue;
                Kit k = new Kit(new AbyssSites.Site(b, i, x, c[0], z, h));
                g.build.accept(k);
                k.placed();
            }
        }
    }

    /** A worn track just in from the edge, all the way round, where something very long has gone by every day for a very long time. */
    private static void groove(Builder b, Island i) {
        darktorch.fight.Rim r = darktorch.fight.Rounds.rim(i);
        if (r == null) return;
        BlockState[] worn = Kit.states("granite|granite|polished_granite|cracked_wrathstone");
        java.util.Set<Long> on = new java.util.HashSet<>();
        for (int t = 0; t < r.length(); t++) for (int k = 0; k < 3; k++) {
            double[] at = r.in(t, darktorch.fight.Rim.LIP - 0.9 + k);
            long x = (long) Math.floor(at[0]), z = (long) Math.floor(at[1]);
            if (x >= b.vx && x <= b.vx + 15 && z >= b.vz && z <= b.vz + 15) on.add(net.minecraft.world.level.ChunkPos.pack((int) (x - b.vx), (int) (z - b.vz)));
        }
        if (on.isEmpty()) return;
        b.columns(i, (x, z, hi, lo, n) -> {
            if (!on.contains(net.minecraft.world.level.ChunkPos.pack((int) (x - b.vx), (int) (z - b.vz)))) return;
            double u = b.hash(x, hi, z, 609);
            if (u < 0.86) b.put(x, hi, z, worn[(int) (u / 0.86 * worn.length)]);
        });
    }

    /** Rows of dead vines on their stakes, all one way over the whole of an island, whatever the slope, with gaps where some have been pulled up. */
    private static void vines(Builder b, Island i, double level) {
        boolean turned = AbyssMap.unit(i.hash(), 605) < 0.5;
        BlockState stake = AbyssSites.block("laurelwood_fence"), vine = AbyssSites.block("bramble_hedge");
        b.columns(i, (x, z, hi, lo, n) -> {
            long across = Math.floorMod(turned ? x : z, 5), along = turned ? z : x;
            if (across != 0 || hi - lo < 3 || AbyssMap.hypot(x + 0.5 - i.x(), z + 0.5 - i.z()) < level + 2 || Spots.clear(i, x + 0.5, z + 0.5) < 2) return;
            if (AbyssMap.noise(i.hash() + 602, x / 11.0, z / 11.0) > 0.66) return;
            if (Math.floorMod(along, 5) == 0) for (int y = 1; y <= 3; y++) b.put(x, hi + y, z, stake);
            else if (AbyssMap.noise(i.hash() + 606, x / 3.0, z / 3.0) > 0.42) b.put(x, hi + 2, z, vine);
            else if (b.hash(x, hi, z, 607) < 0.3) b.put(x, hi + 1, z, vine);
        });
    }

    /** What can't be made, for the test that everything a floor is dressed in exists. */
    static List<String> wrong(Island any) {
        List<String> all = new ArrayList<>();
        GROWN.forEach((c, grown) -> {
            for (Growth g : grown) for (int t = 0; t < 12; t++) try {
                g.build.accept(new Kit(new AbyssSites.Site(null, any, 0, 0, 0, AbyssMap.mix(9, t, 0, 0))));
            } catch (RuntimeException e) {
                all.add(c.key + ": " + e.getMessage());
            }
        });
        GROUND.forEach((c, ground) -> {
            for (int x = 0; x < 40; x++) for (int f = 0; f <= 20; f++) for (int d = 0; d <= 20; d++) for (int deep = 0; deep < 2; deep++) try {
                String of = ground.at(any, x, x * 7 % 40, deep, f / 20.0, d / 20.0);
                if (of != null) Kit.states(of);
            } catch (RuntimeException e) {
                all.add(c.key + ": " + e.getMessage());
            }
        });
        return all.stream().distinct().toList();
    }

    // ---- Shapes that several of them share ----

    private static double rand(Kit k, int n, double from, double to) {
        return from + (to - from) * k.roll(700 + n);
    }

    /** A spike or a stump of rock, thick at the foot, leaning a little. */
    private static void spike(Kit k, String of, String tip, double high, double foot, double lean) {
        double a = rand(k, 0, 0, 6.28), lx = Math.cos(a) * lean, lz = Math.sin(a) * lean;
        for (int y = -1; y <= high; y++) {
            double r = foot * Math.pow(1 - Math.max(0, y) / (high + 1), 0.8);
            k.disc(lx * y, lz * y, Math.max(0.5, r), y, y > high * 0.75 ? tip : of);
        }
    }

    /** A mound, flat enough to walk over. */
    private static void mound(Kit k, String of, double r, double high) {
        k.ball(0, 0, 0, r, high, r * rand(k, 1, 0.6, 1), of);
    }

    /** Part of a great ring standing up out of the ground. */
    private static void rim(Kit k, String of, String spoke, double r, double sunk, double from, double to) {
        for (double a = from; a <= to; a += 0.6 / r) for (int w = 0; w < 2; w++) k.set((int) Math.round(Math.cos(a) * r), (int) Math.round(Math.sin(a) * r - sunk), w, of);
        if (spoke != null) for (double a = from + 0.35; a < to; a += 0.7) k.bar(Math.cos(a) * r, Math.sin(a) * r - sunk, 0, Math.cos(a) * r * 0.35, Math.sin(a) * r * 0.35 - sunk, 0, 0, spoke);
    }

    /** A bare tree: a trunk that leans, and boughs that fork once. */
    private static void bare(Kit k, String log, String twig, int high, double spread) {
        double a0 = rand(k, 0, 0, 6.28), lean = rand(k, 1, 0, 0.2), tx = Math.cos(a0) * lean * high, tz = Math.sin(a0) * lean * high;
        k.bar(0, -1, 0, tx, high, tz, 0, log);
        int boughs = 3 + (int) rand(k, 2, 0, 2.99);
        for (int n = 0; n < boughs; n++) {
            double at = 0.5 + 0.5 * n / boughs, a = a0 + n * 2.4, r = spread * rand(k, 3 + n, 0.6, 1.1), x = tx * at, y = high * at, z = tz * at, ex = x + Math.cos(a) * r, ez = z + Math.sin(a) * r, ey = y + r * 0.6;
            k.bar(x, y, z, ex, ey, ez, 0, log);
            steps(k, ex, ey, ez, ex + Math.cos(a + 0.7) * r * 0.5, ey + r * 0.4, ez + Math.sin(a + 0.7) * r * 0.5, twig);
            steps(k, ex, ey, ez, ex + Math.cos(a - 0.8) * r * 0.5, ey + r * 0.15, ez + Math.sin(a - 0.8) * r * 0.5, twig);
        }
    }

    /** From one place to another a side at a time, so that fences join up along it. The first is the bough's own end, and is left. */
    private static void steps(Kit k, double x0, double y0, double z0, double x1, double y1, double z1, String of) {
        int x = (int) Math.round(x0), y = (int) Math.round(y0), z = (int) Math.round(z0), tx = (int) Math.round(x1), ty = (int) Math.round(y1), tz = (int) Math.round(z1);
        while (x != tx || y != ty || z != tz) {
            int ax = Math.abs(tx - x), ay = Math.abs(ty - y), az = Math.abs(tz - z);
            if (ax >= az && ax >= ay) x += Integer.signum(tx - x);
            else if (az >= ay) z += Integer.signum(tz - z);
            else y += Integer.signum(ty - y);
            k.set(x, y, z, of);
        }
    }

    /** A tree in leaf: a few round heads of leaves on the ends of its boughs. */
    private static void tree(Kit k, String log, String leaves, int high, double head) {
        double a0 = rand(k, 0, 0, 6.28);
        int heads = 3 + (int) rand(k, 2, 0, 1.99);
        for (int n = 0; n < heads; n++) {
            double a = a0 + n * 6.28 / heads, r = head * rand(k, 3 + n, 0.6, 1), x = Math.cos(a) * r, z = Math.sin(a) * r, y = high + rand(k, 9 + n, -1, 1);
            k.ball(x, y + 1, z, head, head * 0.62, head, leaves);
        }
        k.ball(0, high + 2, 0, head * 0.9, head * 0.75, head * 0.9, leaves);
        for (int n = 0; n < heads; n++) {
            double a = a0 + n * 6.28 / heads, r = head * rand(k, 3 + n, 0.6, 1);
            k.bar(0, high - 2, 0, Math.cos(a) * r, high + 0.5, Math.sin(a) * r, 0, log);
        }
        k.col(0, 0, -1, high + 1, log);
    }

    /** A feather as tall as it's told, standing and curling over at the tip. */
    private static void feather(Kit k, double length, double wide) {
        String vane = "white_wool|white_wool|calcite";
        double a = rand(k, 0, 0, 6.28), lean = rand(k, 1, 0.04, 0.24), lx = Math.cos(a) * lean, lz = Math.sin(a) * lean, ax = -Math.sin(a), az = Math.cos(a);
        for (double t = -1; t <= length; t += 0.5) {
            double q = Math.max(0, t / length), px = lx * t * (1 + q), py = t - q * q * length * 0.12, pz = lz * t * (1 + q);
            double w = q < 0.18 ? 0 : wide * Math.sin(Math.min(1, (q - 0.18) / 0.5) * Math.PI / 2) * Math.sqrt(Math.max(0, 1 - Math.pow(q, 5)));
            for (double e = -w; e <= w; e += 0.5) k.set((int) Math.round(px + ax * e), (int) Math.round(py - Math.abs(e) * 0.3), (int) Math.round(pz + az * e), Math.abs(e) < 0.4 ? "bone_block[axis=y]" : vane);
            if (w == 0) k.set((int) Math.round(px), (int) Math.round(py), (int) Math.round(pz), "bone_block[axis=y]");
        }
    }

    /** A lump of violet rock let into the ground, flush with it. */
    private static Kit knob(Kit k, double r, String top) {
        k.ball(0, -1.5, 0, r, 2.6, r, "violet_rock");
        for (int x = -(int) r; x <= r; x++) for (int z = -(int) r; z <= r; z++) {
            int g = k.ground(x, z);
            if (AbyssMap.hypot(x, z) <= r && g > -50 && Math.abs(g) < 4) k.box(x, g - 1, z, x, g, z, "violet_rock").set(x, g, z, top);
        }
        return k;
    }

    private static void ground(Countries c, Ground g) {
        GROUND.put(c, g);
    }

    private static void grow(Countries c, int apart, double share, int reach, Consumer<Kit> build) {
        GROWN.computeIfAbsent(c, n -> new ArrayList<>()).add(new Growth(apart, share, reach, build));
    }

    /** A line that wanders over the ground, for roots and cracks and seams: near 0 on it. */
    private static double line(Island i, int salt, long x, long z, double wide) {
        return Math.abs(AbyssMap.noise(i.hash() + salt, x / wide, z / wide) - 0.5);
    }

    static {
        // ---- Keter: one white, five ways ----
        grow(Countries.KETER_DRIFTS, 16, 0.5, 9, k -> {
            // A dune, steep on the side the wind doesn't come from.
            double r = rand(k, 0, 4, 7), high = rand(k, 1, 2, 4.2);
            for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) {
                double u = x > 0 ? x / (r * 0.55) : x / r, d = u * u + z * z / (r * r * 1.3);
                double y = high * (1 - d);
                if (d >= 1 || y < 0.12) continue;
                int full = (int) y, over = (int) ((y - full) * 8);
                for (int n = 1; n <= full; n++) k.set(x, n, z, n < full ? "packed_ash" : "pale_ash[layers=8]");
                if (over > 0) k.set(x, full + 1, z, "pale_ash[layers=" + over + "]");
            }
        });
        ground(Countries.KETER_BRAKE, (i, x, z, deep, fine, broad) -> deep == 0 && line(i, 610, x, z, 8) < 0.045 ? "crownwood_log[axis=x]|crownwood_log[axis=z]" : null);
        grow(Countries.KETER_BRAKE, 12, 0.7, 10, k -> {
            // An arch of root, with thorns on its back.
            double r = rand(k, 0, 3, 8), up = rand(k, 1, 0.8, 1.6);
            for (double a = -0.2; a <= Math.PI + 0.2; a += 0.35 / r) {
                int x = (int) Math.round(Math.cos(a) * r), y = (int) Math.round(Math.sin(a) * r * up), z = (int) Math.round(Math.sin(a * 2) * 1.2);
                k.set(x, y, z, "crownwood_log[axis=" + (Math.abs(Math.cos(a)) > 0.7 ? "y" : "x") + "]");
                if ((int) (a * 5) % 2 == 0 && y > 0) k.set(x, y + 1, z, "crownwood_thorn[facing=up]|");
            }
        });
        grow(Countries.KETER_BRAKE, 7, 0.6, 5, k -> {
            double high = 3 + 14 * k.roll(720) * k.roll(721);
            spike(k, "crownwood_log", "crownwood_log", high, 0.7 + high * 0.1, 0.22);
            for (int n = 0; n < 4; n++) k.set(n == 0 ? 1 : n == 1 ? -1 : 0, 1 + n % 2, n == 2 ? 1 : n == 3 ? -1 : 0, "crownwood_thorn[facing=" + new String[] {"east", "west", "south", "north"}[n] + "]");
        });
        // The great ones, which stand over everything and now and then go through the island above: what the Brake is known by from a long way off.
        grow(Countries.KETER_BRAKE, 30, 0.75, 14, k -> {
            double high = rand(k, 3, 24, 46), wide = high * 0.09, a = rand(k, 4, 0, Math.PI * 2), hook = rand(k, 5, 5, 11);
            for (double y = -3; y <= high; y += 0.5) {
                double t = Math.max(0, y / high), out = hook * t * t, w = Math.max(0.55, wide * Math.pow(1 - t, 0.8));
                k.disc(Math.cos(a) * out, Math.sin(a) * out, w, (int) Math.floor(y), "crownwood_log[axis=y]");
            }
            // Thorns as long as a man up its back, each pointing on up.
            for (int n = 0; n < 6; n++) {
                double t = 0.18 + n * 0.12, out = hook * t * t, turn = a + (n % 2 == 0 ? 2.2 : -2.2) + rand(k, 10 + n, -0.4, 0.4), long2 = 6.5 * (1.1 - t);
                double x = Math.cos(a) * out, z = Math.sin(a) * out;
                k.bar(x, t * high, z, x + Math.cos(turn) * long2, t * high + long2 * 0.9, z + Math.sin(turn) * long2, 0.6, "crownwood_log[axis=y]");
            }
        });
        grow(Countries.KETER_BRAKE, 6, 0.35, 2, k -> k.set(0, 1, 0, "splintered_crownwood[facing=up]"));
        ground(Countries.KETER_SHARDS, (i, x, z, deep, fine, broad) -> deep == 0 && line(i, 611, x, z, 13) < 0.03 ? "halo_stone" : deep == 0 && broad > 0.66 ? fine > 0.5 ? "polished_crownstone" : null : null);
        grow(Countries.KETER_SHARDS, 16, 0.75, 14, k -> {
            // A rib of the broken halo, standing where it fell.
            double r = rand(k, 0, 8, 17), from = rand(k, 1, 0.1, 0.4);
            for (double a = from; a < from + rand(k, 2, 0.8, 1.7); a += 0.45 / r) for (int w = 0; w < 2; w++) for (int d = 0; d < 2; d++)
                k.set((int) Math.round(Math.cos(a) * (r - d) - r * 0.7), (int) Math.round(Math.sin(a) * (r - d)) - 2, w, d == 0 ? "halo_stone" : "halo_stone|inscribed_halo_stone");
        });
        grow(Countries.KETER_SHARDS, 7, 0.5, 3, k -> k.bar(-1, 0, 0, rand(k, 0, 0, 2), rand(k, 1, 0, 2), rand(k, 2, -1, 1), 0, "halo_stone").set(2, 1, 1, "halo_stone_slab|"));
        ground(Countries.KETER_FEATHERS, (i, x, z, deep, fine, broad) -> deep == 0 && broad > 0.52 ? "white_wool|white_wool|calcite|snow_block" : null);
        grow(Countries.KETER_FEATHERS, 8, 0.8, 9, k -> {
            double high = 5 + 10 * k.roll(720) * k.roll(720);
            feather(k, high, high * rand(k, 5, 0.14, 0.24));
        });
        grow(Countries.KETER_FEATHERS, 5, 0.4, 1, k -> k.set(0, 1, 0, "pinion[great=true]|pinion[great=false]").set(0, 0, 0, "white_wool"));
        ground(Countries.KETER_COURT, (i, x, z, deep, fine, broad) -> {
            // Paved, with the pattern running on from one islet to the next.
            if (deep > 0 || fine > 0.72) return null;
            long a = Math.floorMod(x, 9), c = Math.floorMod(z, 9);
            return a == 0 || c == 0 ? "polished_crownstone" : a == 4 && c == 4 ? "chiseled_crownstone" : (a + c) % 4 == 0 && broad > 0.5 ? "crownstone_bricks" : "crownstone_bricks|crownstone_bricks|crownstone_bricks|crownstone";
        });
        grow(Countries.KETER_COURT, 9, 0.5, 3, k -> {
            // What's left of a colonnade: whole, broken, or a stump.
            int high = k.roll(730) < 0.4 ? 8 : 1 + (int) rand(k, 1, 0, 6);
            KeterRemnants.column(k, 0, 0, 8, high);
        });
        // Gates with nothing on either side of them, high enough to see over the next islet but one.
        grow(Countries.KETER_COURT, 34, 0.7, 8, k -> {
            int high = 15 + (int) rand(k, 3, 0, 9), left = k.roll(733) < 0.3 ? high - 4 - (int) rand(k, 4, 0, 6) : high;
            for (int s = -1; s <= 1; s += 2) {
                int top = s < 0 ? left : high;
                k.box(s * 5 - 2, -2, -2, s * 5 + 2, 1, 2, "crownstone_bricks").box(s * 5 - 1, 2, -1, s * 5 + 1, top, 1, "crownstone_pillar[axis=y]");
                if (top == high) k.box(s * 5 - 2, high + 1, -2, s * 5 + 2, high + 1, 2, "polished_crownstone");
            }
            if (left == high) k.box(-7, high + 2, -1, 7, high + 3, 1, "crownstone_bricks").box(-8, high + 4, -2, 8, high + 4, 2, "polished_crownstone").box(-1, high + 2, -1, 1, high + 3, 1, "chiseled_crownstone");
            else k.box(1, high + 2, -1, 7, high + 3, 1, "crownstone_bricks");
        });
        grow(Countries.KETER_COURT, 13, 0.45, 2, k -> k.set(0, 1, 0, "ash_cast[half=lower,facing=south]").set(0, 2, 0, "ash_cast[half=upper,facing=south]"));
        grow(Countries.KETER_COURT, 17, 0.5, 6, k -> {
            int wide = 3 + (int) rand(k, 0, 0, 3);
            for (int x = -wide; x <= wide; x++) k.col(x, 0, 0, (int) (4 * AbyssMap.noise(k.hash(), x / 2.5, 0) + 0.6), "crownstone_bricks|crownstone_bricks|packed_ash_bricks");
        });

        // ---- Chokmah ----
        grow(Countries.CHOKMAH_STARFIELDS, 13, 0.45, 4, k -> spike(k, "sagestone|starry_sagestone", "starry_sagestone", rand(k, 5, 2, 6), rand(k, 6, 1.2, 2.4), 0.08));
        grow(Countries.CHOKMAH_STARFIELDS, 9, 0.35, 5, k -> mound(k, "star_dust", rand(k, 0, 2, 4.5), 1.7));
        grow(Countries.CHOKMAH_STARFIELDS, 9, 0.6, 5, k -> k.strew(4, 0.45, "stargrass"));
        ground(Countries.CHOKMAH_BURNING, (i, x, z, deep, fine, broad) -> deep == 0 && line(i, 612, x, z, 9) < 0.03 ? "star_glass" : broad > 0.4 ? "scorched_sagestone" : null);
        grow(Countries.CHOKMAH_BURNING, 10, 0.55, 4, k -> spike(k, "scorched_sagestone", "star_glass", rand(k, 5, 2, 8), rand(k, 6, 0.9, 1.9), 0.3));
        grow(Countries.CHOKMAH_BURNING, 13, 0.4, 5, k -> k.patch(0, 0, 3.2, 0, "star_glass|scorched_sagestone").patch(0, 0, 1.4, 0, "star_glass"));
        grow(Countries.CHOKMAH_BURNING, 6, 0.3, 1, k -> k.set(0, 0, 0, "scorched_sagestone").set(0, 1, 0, "cinder_bloom"));
        ground(Countries.CHOKMAH_WHEELYARD, (i, x, z, deep, fine, broad) -> broad > 0.36 ? fine > 0.6 ? "polished_sagestone|sagestone" : "sagestone" : null);
        grow(Countries.CHOKMAH_WHEELYARD, 16, 0.75, 13, k -> {
            double r = rand(k, 0, 4.5, 12), from = rand(k, 1, 0.05, 0.6);
            rim(k, "wheelwork", k.roll(731) < 0.6 ? "wheelwork" : null, r, r * rand(k, 2, 0, 0.35), from, from + rand(k, 3, 1.2, 2.5));
        });
        grow(Countries.CHOKMAH_WHEELYARD, 8, 0.4, 4, k -> k.bar(-2, 0, 0, rand(k, 0, 1, 3), rand(k, 1, 0, 4), rand(k, 2, -2, 2), 0, "wheelwork"));

        // ---- Binah: black on black, so it goes by outline ----
        ground(Countries.BINAH_YARDS, (i, x, z, deep, fine, broad) -> broad > 0.45 && i.kind() == Kind.NIGHT ? "gravesoil" : null);
        grow(Countries.BINAH_YARDS, 17, 0.55, 7, k -> bare(k, "ebonwood_log", "ebonwood_fence", 5 + (int) rand(k, 8, 0, 5), 3.4));
        grow(Countries.BINAH_YARDS, 9, 0.4, 3, k -> {
            // The end of a railing, with no yard behind it any more.
            for (int x = -2; x <= 2; x++) k.set(x, 1, 0, "mourning_iron_fence[east=" + (x < 2) + ",west=" + (x > -2) + "]|mourning_iron_fence[east=" + (x < 2) + ",west=" + (x > -2) + "]|");
        });
        ground(Countries.BINAH_SHORE, (i, x, z, deep, fine, broad) -> Math.abs(Math.sin(x * 0.35 + z * 0.22 + broad * 7)) < 0.16 && deep == 0 ? "seabed" : "black_sand");
        grow(Countries.BINAH_SHORE, 14, 0.5, 6, k -> k.bar(-3, 0.6, 0, rand(k, 0, 1, 4), rand(k, 1, 0.6, 2.5), rand(k, 2, -3, 3), 0, "tidewood[axis=x]").set(-2, 1, 1, "ebonwood_fence|"));
        grow(Countries.BINAH_SHORE, 21, 0.45, 7, k -> {
            // The ribs of something that was a boat or was not.
            for (int z = -6; z <= 6; z += 3) for (int side = -1; side <= 1; side += 2) {
                double high = 5 * Math.sqrt(1 - z * z / 60.0) * rand(k, 10 + z + side, 0.4, 1);
                for (double t = 0; t <= high; t += 0.5) k.set((int) Math.round(side * (1.2 + 2 * Math.sin(Math.min(1.5, t * 0.4)))), (int) Math.round(t), z, "barnacled_tidewood[axis=y]");
            }
            k.box(0, 0, -7, 0, 0, 7, "tidewood[axis=z]");
        });
        grow(Countries.BINAH_WEEPING, 9, 0.6, 5, k -> spike(k, "nightstone|nightstone|crying_obsidian", "crying_obsidian", 3 + 11 * k.roll(720) * k.roll(721), rand(k, 6, 0.9, 2.1), 0.12));
        grow(Countries.BINAH_WEEPING, 6, 0.4, 2, k -> k.strew(2.4, 0.5, "ash_lichen[down=true]"));

        // ---- Chesed ----
        grow(Countries.CHESED_MEADOW, 24, 0.55, 9, k -> {
            int high = 5 + (int) rand(k, 8, 0, 4);
            tree(k, "mercywood_log", "mercy_leaves", high, rand(k, 7, 2.6, 3.8));
            // The dew bees' own.
            if (rand(k, 20, 0, 1) < 0.2) k.set(0, high - 2, 1, "bee_nest[facing=south]");
        });
        grow(Countries.CHESED_MEADOW, 6, 0.4, 3, k -> k.strew(2.8, 0.4, "rain_reeds|short_grass|short_grass|mercy_blossom"));
        ground(Countries.CHESED_ICE, (i, x, z, deep, fine, broad) -> deep == 0 && i.kind() != Kind.ICE && broad + fine * 0.2 > 0.42 ? "snow_block" : deep > 0 && i.kind() != Kind.ICE ? null : line(i, 613, x, z, 9) < 0.03 ? "blue_ice" : null);
        grow(Countries.CHESED_ICE, 12, 0.5, 5, k -> spike(k, "packed_ice", "packed_ice|blue_ice", rand(k, 5, 2, 11), rand(k, 6, 0.9, 2.3), 0.2));
        grow(Countries.CHESED_ICE, 21, 0.5, 7, k -> bare(k, "mercywood_log", "mercywood_fence", 5 + (int) rand(k, 8, 0, 4), 3));
        ground(Countries.CHESED_KINGS_LAND, (i, x, z, deep, fine, broad) -> {
            // Its roads are the old kingdom's, and go on from one island to the next.
            return null;
        });
        grow(Countries.CHESED_KINGS_LAND, 19, 0.5, 8, k -> {
            // A length of hedge that was clipped, and has got away since.
            int wide = 3 + (int) rand(k, 0, 0, 3);
            for (int x = -wide; x <= wide; x++) k.col(x, 0, 1, 2 + (int) (AbyssMap.noise(k.hash(), x / 2.0, 0) * 2.6), "mercy_leaves");
            k.ball(-wide, 3, 0, 1.6, 1.6, 1.6, "mercy_leaves");
        });
        grow(Countries.CHESED_KINGS_LAND, 15, 0.2, 2, k -> {
            // The posts of its gardens: one in four is whole.
            double how = rand(k, 3, 0, 4);
            int high = 2 + (int) rand(k, 4, 0, 3);
            if (how < 1) k.col(0, 0, 0, high, "mercystone_pillar[axis=y]").set(0, high + 1, 0, "chiseled_mercystone").set(0, high + 2, 0, "mercystone_brick_slab");
            else if (how < 2) k.col(0, 0, 0, high, "mercystone_pillar[axis=y]");
            else if (how < 3) k.col(0, 0, 0, 1, "mercystone_pillar[axis=y]");
            else for (int x = -1; x <= 1; x++) if (Math.abs(k.ground(x, 0) - k.ground(0, 0)) < 2) k.set(x, k.ground(x, 0) + 1, 0, "mercystone_pillar[axis=x]");
        });
        grow(Countries.CHESED_KINGS_LAND, 28, 0.6, 9, k -> {
            for (int x = -6; x <= 6; x += 6) if (k.ground(x, 0) > -3) {
                int g = k.ground(x, 0);
                k.ball(x, g + 5, 0, 2.2, 1.8, 2.2, "mercy_leaves").col(x, 0, g, g + 5, "mercywood_log");
            }
        });

        // ---- Gevurah ----
        ground(Countries.GEVURAH_CINDER, (i, x, z, deep, fine, broad) -> deep == 0 && line(i, 615, x, z, 8) < 0.02 ? "magma_block" : broad > 0.6 ? "cinders|cinders|brimstone" : null);
        grow(Countries.GEVURAH_CINDER, 11, 0.55, 5, k -> {
            // A chimney of cinders, with a red throat.
            double high = rand(k, 5, 2, 8), foot = rand(k, 6, 1.6, 2.8);
            spike(k, "cinders|netherrack", "cinders", high, foot, 0.1);
            k.set(0, 0, 0, "magma_block");
        });
        grow(Countries.GEVURAH_CINDER, 7, 0.3, 3, k -> k.patch(0, 0, 2, 0, "brimstone").strew(2, 0.4, "crimson_roots"));
        ground(Countries.GEVURAH_SWORDS, (i, x, z, deep, fine, broad) -> {
            // Trodden flat in long lanes, the way two lines of men tread it.
            double a = AbyssMap.unit(i.hash(), 616) * Math.PI, lane = Math.sin((x * Math.cos(a) + z * Math.sin(a)) * 0.3 + broad * 8 + fine * 1.5);
            return i.kind() == Kind.SOUL ? null : lane > 0.35 ? "wrath_grit" : lane < -0.75 && deep == 0 && fine > 0.5 ? "cracked_wrathstone" : null;
        });
        grow(Countries.GEVURAH_SWORDS, 9, 0.5, 3, k -> k.strew(2.6, 0.35, "swordgrass[size=1]|swordgrass[size=2]|swordgrass[size=3]|swordgrass[size=4]"));
        grow(Countries.GEVURAH_SWORDS, 31, 0.5, 1, k -> k.set(0, 0, 0, "wrath_grit").set(0, 1, 0, "poppy"));
        ground(Countries.GEVURAH_WORKS, (i, x, z, deep, fine, broad) -> {
            if (i.kind() == Kind.SOUL || deep > 0) return null;
            return broad > 0.58 ? "slag" : broad < 0.4 && fine < 0.7 ? Math.floorMod(x, 5) == 0 || Math.floorMod(z, 5) == 0 ? "wrathstone_bricks" : "polished_wrathstone|polished_wrathstone|cracked_wrathstone" : null;
        });
        grow(Countries.GEVURAH_WORKS, 13, 0.5, 6, k -> mound(k, "slag|slag|cinders", rand(k, 0, 2, 4.5), rand(k, 2, 1.5, 4)));
        grow(Countries.GEVURAH_WORKS, 19, 0.5, 3, k -> {
            // A stack with nothing under it to burn.
            int high = 4 + (int) rand(k, 0, 0, 8);
            for (int y = 0; y <= high; y++) k.ring(0, 0, 0.9, y < 2 ? 2 : 1.5, y, y > high - 2 ? "wrathstone_bricks|wrathstone_bricks|" : "wrathstone_bricks|wrathstone_bricks|wrathstone_bricks|cracked_wrathstone");
        });
        grow(Countries.GEVURAH_WORKS, 9, 0.35, 2, k -> k.bar(0, 0, 0, rand(k, 0, 0, 2), rand(k, 1, 1, 3), 0, 0, "iron_bars|crucible_plate"));

        // ---- Tiferet ----
        ground(Countries.TIFERET_LIT, (i, x, z, deep, fine, broad) -> deep == 0 && broad > 0.34 ? "sun_moss" : null);
        grow(Countries.TIFERET_LIT, 19, 0.6, 8, k -> tree(k, "heartwood_log", "heartwood_leaves", 5 + (int) rand(k, 8, 0, 4), rand(k, 7, 2.2, 3.3)));
        grow(Countries.TIFERET_LIT, 7, 0.45, 4, k -> k.strew(3, 0.35, "dandelion|oxeye_daisy|short_dry_grass|short_dry_grass|tall_dry_grass"));
        ground(Countries.TIFERET_BLACK, (i, x, z, deep, fine, broad) -> deep > 0 ? null : line(i, 617, x, z, 7) < 0.035 ? "dead_heartwood_log[axis=x]|dead_heartwood_log[axis=z]" : broad > 0.5 ? fine > 0.56 ? "cinders" : "gravel" : "gilt_marble");
        grow(Countries.TIFERET_BLACK, 15, 0.55, 7, k -> bare(k, "dead_heartwood_log", "dead_heartwood_log", 4 + (int) rand(k, 8, 0, 5), 3));
        grow(Countries.TIFERET_BLACK, 10, 0.35, 3, k -> spike(k, "dead_heartwood_log", "dead_heartwood_log", rand(k, 5, 1, 3), 1.4, 0.05));
        grow(Countries.TIFERET_OPEN, 14, 0.45, 5, k -> {
            // A drum or two of a column, lying where they rolled.
            int n = 1 + (int) rand(k, 0, 0, 3);
            for (int c = 0; c < n; c++) k.box(c * 3 - 3, 1, c % 2, c * 3 - 2, 1, c % 2, "quartz_pillar[axis=x]");
            if (n > 2) k.col(3, -2, 0, 2 + (int) rand(k, 1, 0, 3), "quartz_pillar[axis=y]");
        });
        grow(Countries.TIFERET_OPEN, 17, 0.4, 4, k -> spike(k, "gilt_marble", "gilt_marble", rand(k, 5, 2, 6), rand(k, 6, 1.4, 2.4), 0.1));

        // ---- Netzach: dead, and none of it rotten ----
        grow(Countries.NETZACH_GARDEN, 17, 0.6, 8, k -> {
            // A corner of clipped hedge, square still.
            int a = 3 + (int) rand(k, 0, 0, 4), c = 3 + (int) rand(k, 1, 0, 4), high = 2 + (int) rand(k, 2, 0, 1.99);
            k.box(0, 0, 0, a, high, 0, "bramble_hedge").box(0, 0, 0, 0, high, c, "bramble_hedge").ball(0, high + 1.6, 0, 1.4, 1.4, 1.4, "bramble_hedge");
        });
        grow(Countries.NETZACH_GARDEN, 10, 0.45, 4, k -> k.disc(0, 0, 2.3, 0, "withered_soil").ring(0, 0, 2.4, 3.1, 0, "polished_travertine").strew(2.2, 0.75, "dead_rose|dead_rose|briar"));
        ground(Countries.NETZACH_VINTAGE, (i, x, z, deep, fine, broad) -> broad > 0.68 ? null : "withered_soil");
        ground(Countries.NETZACH_VICTORY, (i, x, z, deep, fine, broad) -> deep == 0 ? broad > 0.3 ? "dry_moss" : "travertine" : null);
        grow(Countries.NETZACH_VICTORY, 5, 0.6, 3, k -> k.strew(2.8, 0.6, "tall_dry_grass|short_dry_grass|short_dry_grass|briar"));
        grow(Countries.NETZACH_VICTORY, 15, 0.45, 3, k -> {
            // A trophy: a dead man's armour on a post, and the copper gone green.
            k.col(0, 0, 0, 4, "laurelwood_fence").set(-1, 3, 0, "laurelwood_slab[type=top]").set(1, 3, 0, "laurelwood_slab[type=top]").set(0, 3, 0, "oxidized_cut_copper").set(0, 4, 0, "oxidized_cut_copper_slab");
        });
        grow(Countries.NETZACH_VICTORY, 12, 0.45, 3, k -> k.bar(0, 0, 0, rand(k, 0, -1, 1), rand(k, 1, 3, 6), rand(k, 2, -1, 1), 0, "oxidized_lightning_rod[facing=up]"));

        // ---- Yesod: each on a knob of the violet rock that stays, since the moonstone round it goes ----
        grow(Countries.YESOD_HIGH, 14, 0.6, 4, k -> knob(k, 2, "violet_silt").strew(2, 0.8, "moon_wheat|moon_wheat|azure_bluet|white_tulip"));
        grow(Countries.YESOD_HIGH, 21, 0.5, 5, k -> {
            knob(k, 1.5, "violet_rock");
            spike(k, "violet_rock", "crescent_violet_rock", rand(k, 5, 3, 9), 1.5, 0.2);
        });
        // Bare trees like corals, that the tide has been through, and salt where it stood.
        grow(Countries.YESOD_LOW, 15, 0.65, 6, k -> bare(knob(k, 1.6, "violet_silt|moon_salt"), "tidewood", "coral_twig[facing=up]", 3 + (int) rand(k, 8, 0, 3), 2));
        grow(Countries.YESOD_LOW, 19, 0.5, 5, k -> knob(k, 2, "moon_salt|moon_salt|violet_silt").box(0, 1, 0, 1, 1, 0, "violet_silt"));
        // The same plants as anywhere, carved.
        grow(Countries.YESOD_IVORY, 15, 0.7, 7, k -> {
            knob(k, 1.8, "ivory");
            if (k.roll(740) < 0.55) bare(k, "ivory", "ivory", 4 + (int) rand(k, 8, 0, 4), 2.6);
            else for (int n = 0; n < 5; n++) k.col((int) rand(k, 20 + n, -2, 3), (int) rand(k, 30 + n, -2, 3), 0, 1 + (int) rand(k, 40 + n, 0, 3), "ivory[axis=y]");
        });
    }
}
