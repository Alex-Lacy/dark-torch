package darktorch.abyss;

import static darktorch.abyss.AbyssMap.mix;
import static darktorch.abyss.AbyssMap.unit;

import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.AbyssSites.Site;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Ruins that are worked out and not drawn. AL, 31 December: "just removing blocks doesn't give the ruins 'collapsed'/weathered and overgrown/buried/etc
 * feel. I'm looking for a system to make ruins feel more like an embedded part of the world, where almost no two are completely alike."
 * <p>So the land is half of each. First what stood there, put together from parts with measures of their own. Then how it came down, where what fell
 * heaps up under where it fell from. Then what the land has done since: earth banked against it and over it, edges worn, roots and moss and water. Every
 * chunk works out the same whole ruin and puts down its own part of it. Only Chesed has them so far.
 */
final class Ruins {
    private Ruins() {}

    enum Plan { HALL, ROAD, ARCHES, TOWER, COLONNADE, TERRACE, COTTAGE, BARN, FOLD, GATE, TANK, SPRING, MILL, BRIDGE_HOUSE, ARCADE, ROW, NOOK, PEN, PORCH, WALK, LENGTH, STEPS, MARKER, SHELTER }

    /** Into heaps where it stood; all to one side; down into the ground, one end first; or with ice up through the middle of it. */
    enum Fall { SLUMPED, TOPPLED, SUNK, SPLIT }

    /** One thing still standing and its crumbs, a good part of it, or most of it. */
    enum Size { TRACE, PART, WHOLE }


    /** The middle of what's left, which way it runs and how far it goes; and how much earth has come over it, and how much grows on it, each 0 to 1. If it's one of the old kingdom's, how long it was, which way it was pushed (or -1) and how old its town was; if not, 0 long. The one on an island that can be made out from its edge is tall. */
    record Ruin(Plan plan, Fall fall, Size size, long x, int y, long z, int turn, int reach, double earth, double green, boolean ice, long hash, long land, long event, int along, int push, int age, boolean tall) {
        double roll(int n) {
            return unit(mix(hash, n, 0, 700), 0);
        }

        double roll(int a, int b, int n) {
            return unit(mix(hash, a, b, 710 + n), 0);
        }

        int range(int n, int least, int most) {
            return least + (int) (roll(n) * (most - least + 1));
        }
    }

    private static final String BRICK = "mercystone_bricks|mercystone_bricks|mercystone_bricks|mossy_mercystone_bricks", BARE = "mercystone_bricks", MOSSY = "mossy_mercystone_bricks|mossy_mercystone_bricks|mercystone_bricks", CARVED = "chiseled_mercystone",
            SMOOTH = "polished_mercystone", SHAFT = "mercystone_pillar[axis=y]", PALE = "polished_palace_marble", CAP = "palace_marble_slab", FINE = "palace_marble_pillar[axis=y]", LIME = "palace_marble", SLAB = "mercystone_brick_slab", LOG = "mercywood_log", LEAF = "mercy_leaves",
            HEAP = "mercystone_bricks|mercystone|mossy_mercystone_bricks|mossy_mercystone_bricks|dark_loam";
    /** The land's own: whatever its top is made of just there, and what's under that. */
    private static final String TURF = "@turf", EARTH = "@earth";
    /** Further out than anything of a ruin goes. */
    private static final int R = 40;

    private static final Past.Kept<Ruin, Laid> LAID = new Past.Kept<>(1000);
    /** Those there to be looked at by themselves. */
    private static final Map<Island, List<Ruin>> SHOWN = new ConcurrentHashMap<>();

    /** An island with one ruin on it and no old kingdom, or null if there's no room for it. */
    static @org.jspecify.annotations.Nullable Island show(Island i, Size size) {
        for (int t = 0; t < 40; t++) {
            long h = mix(i.hash(), t, 0, 702);
            // A third of them half off the edge.
            boolean brink = unit(h, 7) < 0.35;
            double a = unit(h, 5) * Math.PI * 2, out = i.r() * (brink ? 0.6 + 0.35 * unit(h, 6) : 0.65 * Math.sqrt(unit(h, 6)));
            Ruin r = at(i, Plan.values()[(int) (unit(h, 1) * 5)], size, (long) Math.floor(i.x() + Math.cos(a) * out), (long) Math.floor(i.z() + Math.sin(a) * out), (int) (unit(h, 4) * 4), brink ? 0.5 : 0.9, 8, h, h);
            if (r == null) continue;
            SHOWN.put(i, List.of(r));
            return i;
        }
        return null;
    }

    static List<Ruin> of(Island i) {
        List<Ruin> shown = SHOWN.isEmpty() ? null : SHOWN.get(i);
        return shown != null ? shown : OldKingdom.of(i).ruins();
    }

    /** Which small finds had something round them once, and what: the end of a house, a sheepfold, a gate, a covered walk. The rest are out in the open because that's the point of them. */
    private static final Map<String, Plan> SUITS = Map.ofEntries(Map.entry("loaf_scale", Plan.NOOK), Map.entry("bread_shelter", Plan.NOOK), Map.entry("rain_barrel", Plan.NOOK), Map.entry("frozen_fire", Plan.NOOK), Map.entry("sled", Plan.NOOK),
            Map.entry("sleeping_deer", Plan.NOOK), Map.entry("lamb", Plan.PEN), Map.entry("shepherds_pipe", Plan.PEN), Map.entry("tithe_cairn", Plan.PORCH), Map.entry("tax_table", Plan.PORCH), Map.entry("proclamation", Plan.PORCH),
            Map.entry("debtors_stocks", Plan.PORCH), Map.entry("alms_bowls", Plan.WALK), Map.entry("worn_king", Plan.WALK), Map.entry("poor_box", Plan.WALK), Map.entry("hand_stone", Plan.WALK));
    private static final Past.Kept<Island, List<Ruin>> SCRAPS = new Past.Kept<>(1 << 12);

    /** What's left of a building round the small finds that were in one, two times in three. It isn't part of the old kingdom's plan, because a find looks for room after that's known. */
    static List<Ruin> scraps(Island i) {
        if (i.slab() != AbyssMap.CHESED || i.world() == 0) return List.of();
        return SCRAPS.get(i, () -> {
            List<Ruin> all = new ArrayList<>();
            for (Spots.Spot s : Spots.of(i)) {
                Plan plan = SUITS.get(Finds.ALL.get(s.find()).name().substring("chesed_".length()));
                long h = mix(s.hash(), 5, 0, 704);
                if (plan == null || unit(h, 0) > 2 / 3.0 || OldKingdom.clear(i, s.x(), s.z()) < 7) continue;
                int there = 0, turn = (int) (unit(s.hash(), 61) * 4);
                for (int k = 0; k < 16; k++) {
                    int[] c = AbyssMap.column(i, s.x() + Math.cos(k * Math.PI / 8) * 8, s.z() + Math.sin(k * Math.PI / 8) * 8);
                    if (c != null && Math.abs(c[0] - s.y()) < 6) there++;
                }
                if (there < 11) continue;
                // What stood round it went over away from it.
                boolean ice = i.country() == Countries.CHESED_ICE;
                all.add(new Ruin(plan, unit(h, 3) < 0.55 ? Fall.TOPPLED : Fall.SLUMPED, plan != Plan.WALK && unit(h, 4) < 0.3 ? Size.WHOLE : Size.PART, (long) Math.floor(s.x()), s.y(), (long) Math.floor(s.z()), turn, 10, 0.6 * unit(h, 8), unit(h, 9), ice, h, i.hash(), h, 13, turn + 3 & 3, 2, false));
            }
            return all;
        });
    }

    static int reach(Size size) {
        return switch (size) { case TRACE -> 11; case PART -> 17; case WHOLE -> 26; };
    }

    /** One at a place, or null where an island hasn't that share of the land it stood on, or has it at too many heights. */
    static @org.jspecify.annotations.Nullable Ruin at(Island i, Plan plan, Size size, long x, long z, int turn, double least, int steep, long h, long event) {
        int[] middle = AbyssMap.base(i, x + 0.5, z + 0.5);
        if (middle == null || middle[0] - middle[1] < 4) return null;
        int there = 0, all = 0, reach = reach(size);
        for (int dx = -reach; dx <= reach; dx += 4) for (int dz = -reach; dz <= reach; dz += 4) {
            if (dx * dx + dz * dz > reach * reach) continue;
            all++;
            int[] c = AbyssMap.base(i, x + dx + 0.5, z + dz + 0.5);
            if (c != null && Math.abs(c[0] - middle[0]) < steep) there++;
        }
        if (there < all * least) return null;
        boolean ice = i.country() == Countries.CHESED_ICE;
        double way = unit(event, 2) * 0.65 + unit(h, 2) * 0.35;
        Fall fall = way < (ice ? 0.45 : 0.2) ? Fall.SPLIT : Fall.values()[(int) (unit(unit(h, 12) < 0.6 ? event : h, 3) * 3)];
        return new Ruin(plan, fall, size, x, middle[0], z, turn, reach, unit(h, 8), unit(h, 9), ice, h, i.hash(), event, 0, -1, 0, false);
    }

    /** One of the old kingdom's on the land it stood on, or null where too little of that is left. */
    static @org.jspecify.annotations.Nullable Ruin of(Island i, Past.Lot l, int age) {
        Plan plan = switch (l.build()) {
            case TERRACE -> Plan.TERRACE; case COTTAGE -> Plan.COTTAGE; case HALL -> Plan.ROW; case GATE -> Plan.GATE; case TANK -> Plan.TANK; case COLONNADE -> Plan.ARCADE;
            case MILL -> Plan.MILL; case BRIDGE_HOUSE -> Plan.BRIDGE_HOUSE; case SPRING -> Plan.SPRING; case ARCHES -> Plan.ARCHES; case BARN -> Plan.BARN; case FOLD -> Plan.FOLD;
            case HEARTH -> Plan.NOOK; case PIER -> Plan.PORCH; case COLUMNS -> Plan.WALK; case LENGTH -> Plan.LENGTH; case STEPS -> Plan.STEPS; case MARKER -> Plan.MARKER; case SHELTER -> Plan.SHELTER;
            case WELL, LANTERN, POST -> null;
        };
        if (plan == null) return null;
        long x = (long) l.x(), z = (long) l.z(), h = l.hash();
        int along = l.along(), across = l.across(), there = 0, all = 0, sum = 0;
        for (int u = -along / 2; u <= along / 2; u += 3) for (int v = -across / 2 - 3; v <= across / 2; v += 3) {
            all++;
            boolean side = l.turn() % 2 == 1;
            int[] c = AbyssMap.base(i, x + 0.5 + (side ? -v * (l.turn() == 1 ? 1 : -1) : l.turn() == 2 ? -u : u), z + 0.5 + (side ? u * (l.turn() == 1 ? 1 : -1) : l.turn() == 2 ? -v : v));
            if (c == null || c[0] - c[1] < 3) continue;
            there++;
            sum += c[0];
        }
        // What the edge of the island goes through is open to be looked into.
        if (there < all * 0.5) return null;
        boolean ice = i.country() == Countries.CHESED_ICE;
        Fall fall = l.end() == Past.End.FLOOD ? Fall.TOPPLED : l.old() ? Fall.SUNK : ice && unit(h, 3) < 0.4 && along > 12 ? Fall.SPLIT : unit(h, 3) < 0.45 ? Fall.SLUMPED : unit(h, 3) < 0.8 ? Fall.TOPPLED : Fall.SUNK;
        boolean kept = l.end() == Past.End.KEPT;
        if (kept && fall == Fall.SUNK) fall = Fall.SLUMPED;
        Size size = kept ? unit(h, 4) < 0.55 ? Size.WHOLE : Size.PART : l.end() == Past.End.ROBBED ? Size.TRACE : unit(h, 4) < 0.07 ? Size.WHOLE : unit(h, 4) < 0.6 ? Size.PART : Size.TRACE;
        int reach = Math.max(along, across) / 2 + 5;
        return new Ruin(plan, fall, size, x, Math.round(sum / (float) there), z, l.turn(), reach, l.old() ? 0.75 + 0.25 * unit(h, 8) : l.end() == Past.End.ROBBED ? 0.15 : 0.7 * unit(h, 8), unit(h, 9), ice, h, i.hash(), h, along, l.end() == Past.End.WATER ? -1 : l.push(), age, kept);
    }

    static void build(AbyssGenerator.Builder b, Island i) {
        List<Ruin> scraps = scraps(i), all = scraps.isEmpty() ? of(i) : new ArrayList<>(of(i));
        if (!scraps.isEmpty()) all.addAll(scraps);
        for (Ruin r : all) {
            int far = r.along > 0 ? Math.min(R, r.reach + 9) + 1 : R + 1;
            if (r.x > b.vx - far && r.x < b.vx + 15 + far && r.z > b.vz - far && r.z < b.vz + 15 + far) build(b, i, r);
        }
    }

    /** A ruin worked out, kept small: a place in each number, and what's there. */
    private static final class Laid {
        final int[] at;
        final String[] of;

        Laid(Map<BlockPos, String> all) {
            at = new int[all.size()];
            of = new String[at.length];
            int n = 0;
            for (var e : all.entrySet()) {
                BlockPos p = e.getKey();
                at[n] = p.getX() + 128 << 24 | p.getZ() + 128 << 16 | p.getY() + 32768;
                of[n++] = e.getValue().intern();
            }
        }

        int x(int n) {
            return (at[n] >>> 24) - 128;
        }

        int z(int n) {
            return (at[n] >>> 16 & 255) - 128;
        }

        int y(int n) {
            return (at[n] & 65535) - 32768;
        }
    }

    private static void build(AbyssGenerator.Builder b, Island i, Ruin r) {
        Kit k = new Kit(new Site(b, i, r.x, r.y, r.z, r.hash, r.turn));
        Laid laid = LAID.once(r, () -> new Laid(new Work(r, k).kept(b, i)));
        Map<Long, BlockState[]> land = new HashMap<>();
        for (int n = 0; n < laid.at.length; n++) {
            long wx = k.s.wx(laid.x(n), laid.z(n)), wz = k.s.wz(laid.x(n), laid.z(n));
            if (!b.inside(wx, wz)) continue;
            BlockPos p = new BlockPos(laid.x(n), laid.y(n), laid.z(n));
            String of = laid.of[n];
            // Nor does it bury anything that has something in it.
            if (b.get(wx, r.y + p.getY(), wz).hasBlockEntity()) continue;
            if (of.charAt(0) != '@') {
                k.set(p.getX(), p.getY(), p.getZ(), of);
                continue;
            }
            BlockState[] own = land.computeIfAbsent(BlockPos.asLong(p.getX(), 0, p.getZ()), q -> {
                int g = r.y + k.ground(p.getX(), p.getZ());
                return new BlockState[] {b.get(wx, g, wz), b.get(wx, g - 1, wz)};
            });
            BlockState s = own[of.equals(TURF) ? 0 : 1];
            if (!s.isAir() && s.getFluidState().isEmpty()) k.lay(p, s);
        }
        k.placed();
    }

    /** One ruin being worked out: x along it, z across, and y from the ground at its middle. */
    private static final class Work {
        final Ruin r;
        final Kit k;
        final boolean rough;
        /** The building, whole, and the height each of its stones was at over its own floor. */
        final Map<BlockPos, String> whole = new LinkedHashMap<>();
        final Map<BlockPos, Integer> over = new HashMap<>();
        /** Its uprights: where each is, its foot, its top, and whether it's a pillar. */
        final List<int[]> posts = new ArrayList<>();
        /** Its floors, by column: how high. */
        final Map<Long, Integer> floors = new HashMap<>();
        final Map<BlockPos, String> left = new LinkedHashMap<>();
        /** Columns of a walk that broke, by where they are along it, and how high they still are. */
        final Map<Integer, Integer> broken = new HashMap<>();
        /** The land as it was, as it is now, and how much of what's on top of it is rubble. */
        final int[][] was, now, heap;
        /** Where it's stones that show and not what has grown over them. */
        final Set<Long> stony = new HashSet<>();
        /** How far out from the middle anything of it can be. */
        final int m;
        /** What still stands tall: where, and how far round. */
        final List<double[]> strong = new ArrayList<>();
        final int tx, tz;
        /** Where the part being built has its corner, how deep it has gone and which way it tips. */
        int ox, oz, floor;
        double tipX, tipZ;
        boolean onLand;

        Work(Ruin r, Kit k) {
            this.r = r;
            this.k = k;
            rough = k.s.i.country() == Countries.CHESED_MEADOW;
            // All of a town went over the same way, however each part of it was turned.
            int way = Math.floorMod((r.push >= 0 ? r.push : (int) (unit(r.event, 4) * 4)) - r.turn, 4);
            tx = way == 0 ? 1 : way == 2 ? -1 : 0;
            tz = way == 1 ? 1 : way == 3 ? -1 : 0;
            m = r.along > 0 ? Math.min(R, r.reach + 9) : R;
            was = new int[m * 2 + 1][m * 2 + 1];
            now = new int[m * 2 + 1][m * 2 + 1];
            heap = new int[m * 2 + 1][m * 2 + 1];
            for (int x = -m; x <= m; x++) for (int z = -m; z <= m; z++) was[x + m][z + m] = now[x + m][z + m] = k.ground(x, z);
        }

        boolean in(int x, int z) {
            return x > -m && x < m && z > -m && z < m;
        }

        int was(int x, int z) {
            return in(x, z) ? was[x + m][z + m] : -99;
        }

        boolean land(int x, int z) {
            return was(x, z) > -50;
        }

        int now(int x, int z) {
            return in(x, z) ? now[x + m][z + m] : -99;
        }

        // ---- What stood there ----

        void put(int x, int y, int z, String of) {
            int ax = x + ox, az = z + oz;
            if (!in(ax, az)) return;
            int base = onLand && land(ax, az) ? was(ax, az) : floor + (int) Math.round(ax * tipX + az * tipZ);
            BlockPos p = new BlockPos(ax, base + y, az);
            if (rough) of = rough(of);
            else if (r.tall && !r.ice && of.equals(SHAFT)) of = FINE;
            whole.remove(p);
            whole.put(p, of);
            over.put(p, y);
        }

        /** What they built with in the meadow: field stone, and timber where the King had marble. */
        private static String rough(String of) {
            return switch (of) {
                case BRICK -> "mercystone|mercystone|mossy_mercystone_bricks|mercystone_bricks";
                case SMOOTH, PALE, BARE -> "mercystone_bricks|mercystone";
                case CARVED -> "mossy_mercystone_bricks";
                case CAP -> SLAB;
                case SHAFT -> LOG + "[axis=y]";
                default -> of;
            };
        }

        void box(int x0, int y0, int z0, int x1, int y1, int z1, String of) {
            for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) put(x, y, z, of);
        }

        void take(int x0, int y0, int z0, int x1, int y1, int z1) {
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = y0; y <= y1; y++) whole.remove(new BlockPos(x + ox, floor + (int) Math.round((x + ox) * tipX + (z + oz) * tipZ) + y, z + oz));
        }

        void post(int x, int z, int high, boolean pillar) {
            posts.add(new int[] {x + ox, z + oz, high, pillar ? 1 : 0});
        }

        void room(int x0, int z0, int x1, int z1) {
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) if (in(x + ox, z + oz)) floors.put(BlockPos.asLong(x + ox, 0, z + oz), floor + (int) Math.round((x + ox) * tipX + (z + oz) * tipZ));
        }

        private void raise(int atX, int atZ) {
            ox = atX;
            oz = atZ;
            whole.clear();
            over.clear();
            posts.clear();
            floors.clear();
            onLand = false;
            switch (r.plan) {
                case HALL -> {
                    int half = r.range(10, 3, 6) * 2 + 1, b = r.range(11, 3, 6), high = r.range(13, 5, 8);
                    hall(half, b, high, 0);
                    // Something was built on to most of them, and not always at the same time or to the same height.
                    double more = r.roll(15);
                    int ax = ox, az = oz, side = r.roll(16) < 0.5 ? -1 : 1, end = r.roll(17) < 0.5 ? -1 : 1;
                    if (more < 0.3) {
                        ox = ax + end * (half - 2);
                        oz = az + side * (b + 4);
                        tower(r.range(18, 3, 4), high + r.range(19, 2, 5));
                    } else if (more < 0.6) {
                        int wing = r.range(18, 1, 2) * 2 + 1;
                        ox = ax + end * (half - wing);
                        oz = az + side * (b + r.range(19, 4, 5));
                        hall(wing, r.range(19, 4, 5), high - 2, 1);
                    } else if (more < 0.8) {
                        oz = az + side * (b + 5);
                        row(half, r.range(18, 4, 5), high - 1, false);
                    }
                }
                case ROAD -> road();
                case ARCHES -> {
                    int far = arches();
                    if (r.along == 0 && r.roll(15) < 0.5) {
                        ox += far + 5;
                        cistern(r.range(18, 3, 4), r.range(19, 3, 5));
                    }
                }
                case TOWER -> {
                    int wide = r.range(10, 4, 6);
                    tower(wide, r.range(13, 9, 15));
                    if (r.roll(15) < 0.6) {
                        int long_ = r.range(18, 8, 16), dir = r.roll(16) < 0.5 ? -1 : 1, high = r.range(19, 3, 5);
                        for (int x = wide; x <= wide + long_; x++) {
                            box(dir * x, 0, 0, dir * x, high - (x % 3 == 0 ? 0 : 1), 1, BRICK);
                            if (x % 5 == 0) post(dir * x, 0, high, false);
                        }
                    }
                }
                case TERRACE -> terrace();
                case COTTAGE -> house(-5, 5, 5, r.age > 1 && r.roll(26) < 0.6, 0);
                case ROW -> hall(r.along / 2, 5, r.range(13, 7, 9), 0);
                case ARCADE -> {
                    box(-8, 0, -4, 8, 0, 4, SMOOTH);
                    room(-7, -3, 7, 3);
                    int az = oz;
                    for (int side = -1; side <= 1; side += 2) {
                        oz = az + side * 3;
                        row(8, 4, r.range(13, 7, 8), false);
                    }
                    oz = az;
                }
                case BARN -> barn();
                case FOLD -> fold();
                case GATE -> gate();
                case NOOK -> nook();
                case PEN -> fold();
                case PORCH -> porch();
                case LENGTH -> length();
                case STEPS -> steps();
                case MARKER -> marker();
                case SHELTER -> shelter();
                case WALK -> walk();
                case TANK -> {
                    cistern(5, 8);
                    for (int c = -1; c <= 1; c += 2) for (int d = -1; d <= 1; d += 2) post(c * 5, d * 5, 8, false);
                }
                case SPRING -> cistern(4, 1);
                case MILL -> mill();
                case BRIDGE_HOUSE -> bridgeHouse();
                case COLONNADE -> {
                    int half = r.range(10, 2, 4) * 5, b = r.range(11, 4, 7), high = r.range(13, 6, 9);
                    box(-half - 2, 0, -b - 2, half + 2, 0, b + 2, SMOOTH);
                    for (int x = -half - 1; x <= half + 1; x++) for (int z = -b - 1; z <= b + 1; z++) put(x, 0, z, Math.floorMod(x, 5) == 0 || Math.floorMod(z, 5) == 0 ? PALE : BARE);
                    room(-half, -b + 2, half, b - 2);
                    int az = oz;
                    for (int side = -1; side <= 1; side += 2) {
                        oz = az + side * b;
                        row(half, 5, high, true);
                    }
                    oz = az;
                }
            }
        }

        /** Four walls, a gable at each end, a door, tall windows between buttresses, and now and then a hatch to give bread out of. */
        private void hall(int half, int b, int high, int nth) {
            int apart = r.range(20 + nth, 3, 5), hatch = nth == 0 && r.roll(22) < 0.6 ? r.range(23, -half + 2, half - 5) : 99;
            box(-half, 0, -b, half, 0, b, BARE);
            for (int x = -half; x <= half; x++) for (int z = -b; z <= b; z++) if (Math.floorMod(x + z, 2) == 0) put(x, 0, z, SMOOTH);
            room(-half + 1, -b + 1, half - 1, b - 1);
            for (int side = -1; side <= 1; side += 2) {
                box(-half, 1, side * b, half, high, side * b, BRICK);
                box(-half, 1, side * b, half, 1, side * b, SMOOTH);
                box(side * half, 1, -b, side * half, high, b, BRICK);
                for (int up = 1; up <= b; up++) box(side * half, high + up, -b + up, side * half, high + up, b - up, up == b ? CARVED : BRICK);
                for (int c = -1; c <= 1; c += 2) {
                    for (int y = 2; y <= high; y += 2) put(c * half, y, side * b, PALE);
                    post(c * half, side * b, high + 2, false);
                }
                post(side * half, 0, high + b, false);
                for (int x = -half + apart; x < half; x += apart) {
                    box(x, 0, side * (b + 1), x, high - 2, side * (b + 1), BRICK);
                    put(x, high - 1, side * (b + 1), "mercystone_brick_stairs[facing=" + (side > 0 ? "north" : "south") + "]");
                    post(x, side * b, high, false);
                    if (x + apart / 2 < half - 1 && !(side > 0 && Math.abs(x + apart / 2 - hatch - 2) < 4)) take(x + apart / 2, 3, side * b, x + apart / 2, high - 1, side * b);
                }
                take(side * half, high, 0, side * half, high + 1, 0);
            }
            if (hatch < 99) {
                take(hatch + 1, 2, b, hatch + 3, 4, b);
                box(hatch + 1, 1, b, hatch + 3, 1, b, PALE);
                box(hatch + 1, 1, b + 1, hatch + 3, 1, b + 1, "mercystone_brick_stairs[facing=north,half=top]");
                box(hatch, 5, b + 1, hatch + 4, 5, b + 1, SLAB);
            }
            int door = r.roll(24 + nth) < 0.5 ? half : -half;
            take(door, 1, -1, door, 3, 1);
            take(door, 4, 0, door, 4, 0);
            box(door, 0, -1, door, 0, 1, PALE);
        }

        /** Houses in a row, wall against wall, with their doors to the street. */
        private void terrace() {
            int n = r.along >= 20 ? 3 : 2, kept = 1 + (int) (r.roll(30) * n), x0 = -r.along / 2, last = x0;
            for (int h = 1; h <= n; h++) {
                int x1 = x0 + (int) Math.round((r.along - 1) * h / (double) n);
                house(last, x1, r.range(60 + h, 4, 6), r.age > 1 && (r.roll(h, 0, 23) < 0.55 || h == kept), h == kept ? -h : h);
                last = x1;
            }
        }

        /** One house, front to the north. Its chimney was the best built part of it. Where the water had come up, the old door was walled up in other stone and a new one cut over it, with steps to that. */
        private void house(int x0, int x1, int high, boolean raised, int which) {
            int nth = Math.abs(which);
            int b = 4, door = (x0 + x1) / 2 - (nth % 2), side = r.roll(nth, 1, 23) < 0.5 ? -1 : 1;
            box(x0, 0, -b, x1, 0, b, BARE);
            for (int x = x0 + 1; x < x1; x++) for (int z = -b + 1; z < b; z++) put(x, 0, z, (x * 5 + z * 3 & 7) < 3 ? SMOOTH : BARE);
            room(x0 + 1, -b + 1, x1 - 1, b - 1);
            for (int s = -1; s <= 1; s += 2) {
                box(x0, 1, s * b, x1, high, s * b, BRICK);
                box(s < 0 ? x0 : x1, 1, -b, s < 0 ? x0 : x1, high, b, BRICK);
                // Some went up to a point, some by steps, and some were flat, with a coping.
                double end = r.roll(nth, 2, 23);
                if (end < 0.45) for (int up = 1; up <= b; up++) box(s < 0 ? x0 : x1, high + up, -b + up, s < 0 ? x0 : x1, high + up, b - up, BRICK);
                else if (end < 0.7) for (int up = 1; up <= b + 1; up++) box(s < 0 ? x0 : x1, high + up, -b + (up - 1) / 2 * 2, s < 0 ? x0 : x1, high + up, b - (up - 1) / 2 * 2, BRICK);
                else box(s < 0 ? x0 : x1, high + 1, -b, s < 0 ? x0 : x1, high + 1, b, SMOOTH);
                post(s < 0 ? x0 : x1, -b, high, false);
            }
            if (raised) {
                box(door, 1, -b, door + 1, 2, -b, "chiseled_mercystone|polished_mercystone");
                take(door, 4, -b, door + 1, 5, -b);
                box(door, 3, -b, door + 1, 3, -b, PALE);
                for (int up = 0; up < 3; up++) box(door - 2 + up, 1, -b - 1, door - 2 + up, 1 + up, -b - 1, SMOOTH);
                box(door + 1, 1, -b - 1, door + 1, 3, -b - 1, SMOOTH);
            } else {
                take(door, 1, -b, door, 2, -b);
                put(door, 3, -b, PALE);
            }
            if (x1 - door > 3) take(x1 - 2, 2, -b, x1 - 2, 3, -b);
            take(door, 2, b, door, 3, b);
            // The hearth is against one side wall, and the stack goes up over it.
            int cx = side < 0 ? x0 + 1 : x1 - 2, top = high + r.range(64 + nth, 4, 6);
            box(cx, 1, 1, cx + 1, top, 2, BRICK);
            if (r.roll(nth, 3, 23) < 0.35) box(cx, top, 1, cx + 1, top, 2, PALE);
            box(cx, 1, 0, cx + 1, 1, 0, SMOOTH);
            take(side < 0 ? cx + 1 : cx, 1, 1, side < 0 ? cx + 1 : cx, 2, 2);
            for (int c = 0; c < 4; c++) posts.add(new int[] {cx + c % 2 + ox, 1 + c / 2 + oz, 3, 2});
            if (which <= 0) {
                posts.add(new int[] {door + ox, -b + oz, 3, 3});
                posts.add(new int[] {(side < 0 ? x0 : x1) + ox, 1 + oz, 3, 3});
            }
        }

        private void barn() {
            int half = r.along / 2, high = r.range(13, 4, 5) + (r.tall ? 1 : 0);
            room(-half + 1, -3, half - 1, 3);
            for (int s = -1; s <= 1; s += 2) {
                box(-half, 0, s * 4, half, 1, s * 4, BRICK);
                box(s * half, 0, -4, s * half, high, 4, BRICK);
                // One end of it has lost its point.
                boolean whole_ = s > 0 == r.roll(93) < 0.5;
                for (int up = 1; up <= (whole_ ? 4 : r.range(94, 0, 2)); up++) box(s * half, high + up, -4 + up, s * half, high + up, 4 - up, BRICK);
                post(s * half, 0, high + (whole_ ? 4 : 0), false);
                for (int x = -half + 3; x < half; x += 3) {
                    if (r.roll(95, x, s) < 0.3) continue;
                    int up = 1 + (int) (r.roll(96, x, s) * high);
                    box(x, 0, s * 4, x, up, s * 4, "mercywood_log[axis=y]");
                    post(x, s * 4, up, false);
                }
            }
            take(-half, 1, -1, -half, 3, 1);
        }

        /** For sheep: a low ring of stones, a gap, and a corner with a roof once. */
        private void fold() {
            onLand = true;
            double wide = r.plan == Plan.PEN ? 6 + 0.6 * r.roll(27) : 4.5 + 1.6 * r.roll(27), gap = r.roll(28) * Math.PI * 2;
            for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
                double d = Math.hypot(x, z) + (AbyssMap.noise(r.hash + 20, x / 3.0, z / 3.0) - 0.5) * 1.6;
                if (Math.abs(d - wide) > 0.6 || Math.cos(Math.atan2(z, x) - gap) > 0.93) continue;
                box(x, 0, z, x, 2, z, "mossy_mercystone_bricks|mossy_mercystone_bricks|mercystone|mercystone_bricks");
                put(x, 3, z, SLAB);
            }
            for (int s = -1; s <= 1; s += 2) {
                int x = (int) Math.round(Math.cos(gap + s * 0.42) * wide), z = (int) Math.round(Math.sin(gap + s * 0.42) * wide);
                box(x, 0, z, x, 4, z, BARE);
                post(x, z, 4, false);
            }
        }

        /** The end of a house: its hearth, the wall behind, and the side of it with a window. */
        private void nook() {
            int side = r.roll(29) < 0.5 ? -1 : 1, high = r.range(13, 4, 6) + (r.tall ? 1 : 0), back = -r.range(14, 5, 6), wide = r.range(15, 6, 7);
            box(-wide, 0, back, wide, 0, back + 2, BARE);
            box(-wide, 1, back, wide, high, back, BRICK);
            box(side * wide, 0, back, side * wide, high, 4, BRICK);
            for (int up = 1; up <= 5; up++) box(side * wide, high + up, back + up, side * wide, high + up, 4 - up, BRICK);
            if (r.roll(92) < 0.55 && high > 4) {
                // The water came up, so they walled up the door and made another over it.
                box(side * wide, 1, 0, side * wide, 3, 1, rough ? "mercywood_planks" : "polished_mercystone|polished_mercystone|chiseled_mercystone");
                box(side * wide, 3, -1, side * wide, 3, 2, rough ? LOG + "[axis=z]" : PALE);
                take(side * wide, 4, 0, side * wide, 5, 1);
            } else take(side * wide, 2, 0, side * wide, 3, 1);
            take(-side * 3, 2, back, -side * 3 + 1, 3, back);
            int cx = side < 0 ? -wide + 1 : wide - 2, top = high + r.range(64, 3, 5) + (r.tall ? 2 : 0);
            box(cx, 1, back + 1, cx + 1, top, back + 2, BRICK);
            // Some had a course near the top limed, so that the house could be found, and in the meadow it was a board.
            if (r.tall && r.roll(108) < (rough ? 0.6 : 0.3)) {
                int band = top - r.range(109, 1, 3), lost = (int) (r.roll(110) * 5);
                for (int c = 0; c < 4; c++) if (c != lost) put(cx + c % 2, band, back + 1 + c / 2, rough ? "mercywood_planks" : LIME);
            }
            for (int c = 0; c < 4; c++) posts.add(new int[] {cx + c % 2 + ox, back + 1 + c / 2 + oz, 3, 2});
            post(-side * wide, back, high, false);
            post(side * wide, 3, high, false);
            post(side * wide, back, high, false);
        }

        /** Columns in a line and what they carried, before a wall or before nothing. */
        private void walk() {
            broken.clear();
            int apart = r.range(65, 3, 5), n = Math.min(r.range(66, 3, 6), 16 / apart + 1), from = -(n - 1) * apart / 2, high = r.range(13, 5, 8) + (r.tall ? 2 : 0), broke = r.range(67, 0, 2);
            boolean wall = r.roll(68) < 0.5, beam = r.roll(69) < 0.67;
            box(from - 2, 0, -8, from + (n - 1) * apart + 2, 0, -5, SMOOTH);
            if (wall) {
                box(from - 2, 1, -9, from + (n - 1) * apart + 2, high - 1, -9, BRICK);
                for (int j = 0; j < n - 1; j++) if (r.roll(70, j, 0) < 0.6) take(from + j * apart + 1, 2, -9, from + j * apart + apart / 2, 4, -9);
                post(r.roll(29) < 0.5 ? from - 2 : from + (n - 1) * apart + 2, -9, high, false);
            }
            for (int j = 0; j < n; j++) {
                int x = from + j * apart;
                box(x - 1, 0, -7, x + 1, 1, -5, SMOOTH);
                box(x, 2, -6, x, high - 1, -6, SHAFT);
                box(x - 1, high, -6, x + 1, high, -6, PALE);
                put(x, high, -7, PALE);
                put(x, high, -5, PALE);
                post(x, -6, high + 1, true);
                // Nor is any row of them whole: one at least has gone near the foot, or half way.
                if (n > 2 && (j == (int) (r.roll(101) * n) || j == (int) (r.roll(102) * n * 2.5))) broken.put(x, 1 + (int) (r.roll(103, j, 0) * (high - 2)));
                // It never went on whole for more than two of them.
                if (beam && j < n - 1) for (int d = 0; d <= apart; d++) if (j % 3 != broke || d < 1 + (int) (r.roll(71, j, 0) * 2) || d > apart - 1) {
                    put(x + d, high + 1, -6, BRICK);
                    if (r.roll(72, x + d, 0) < 0.7) put(x + d, high + 2, -6, SLAB);
                }
            }
        }

        /** A length of a field's wall, and the post its gate hung on. */
        private void length() {
            onLand = true;
            int end = r.roll(29) < 0.5 ? -1 : 1, half = r.range(73, 5, 10), high = r.range(74, 2, 3) + (r.tall ? 1 : 0);
            double gate = r.roll(75), bend = r.range(76, 3, 7);
            for (int x = -half; x <= half; x++) {
                int z = (int) Math.round((AbyssMap.noise(r.hash + 21, x / 7.0, 0.5) - 0.5) * bend);
                box(x, 0, z, x, high, z, "mercystone|mossy_mercystone_bricks|mercystone");
                put(x, high + 1, z, SLAB);
                if (x % 5 == 0 && Math.abs(x) < half - 2) post(x, z, high + 1, false);
                if (x == end * half && gate < 0.6) for (int far = 0; far <= (gate < 0.25 ? 4 : 0); far += 4) {
                    box(x + end * far, 0, z, x + end * far, high + (r.tall ? 4 : 2), z, BARE);
                    if (r.tall) put(x + end * far, high + 3, z, LIME);
                    post(x + end * far, z, high + (r.tall ? 4 : 2), false);
                }
            }
            if (posts.isEmpty()) post(0, 0, high, false);
        }

        /** Steps up to something that isn't there. */
        private void steps() {
            int wide = r.range(13, 2, 5), rise = r.range(14, 3, 6), deep = r.range(77, 3, 6), back = 4 - rise - deep, pillars = r.tall ? 2 : (int) (r.roll(78) * 3), one = r.roll(79) < 0.5 ? -1 : 1;
            for (int s = 0; s <= rise; s++) box(-wide, 0, 4 - s, wide, s, 4 - s, s % 3 == 2 ? SMOOTH : BRICK);
            box(-wide, 0, back, wide, rise, 4 - rise - 1, BRICK);
            box(-wide, rise, back, wide, rise, 4 - rise - 1, SMOOTH);
            // One of its back corners went, and is lying under where it was.
            for (int y = 1; y <= rise; y++) for (int x = 0; x < 4; x++) for (int z = 0; z < 4; z++) if (x + z < 1 + 3 * y / rise) take(one * (wide - x), y, back + z, one * (wide - x), y, back + z);
            for (int e = 0; e < pillars; e++) {
                int x = (e == 0 ? -one : one) * wide, z = 4 - rise - 2, high = r.tall && e == 0 ? r.range(80, 5, 7) : r.range(80 + e, 1, 5);
                box(x, rise + 1, z, x, rise + high, z, SHAFT);
                if (high > 3) put(x, rise + high + 1, z, PALE);
                post(x, z, rise + high + 1, true);
            }
            if (r.roll(82) < 0.4) {
                // It was the way in to something.
                box(-one * wide, rise + 1, back, -one * (wide - 1), rise + r.range(83, 3, 5), back, BRICK);
                post(-one * wide, back, rise + 4, false);
            }
            post(0, 4 - rise, rise, false);
        }

        /** To show the way when the ground didn't. */
        private void marker() {
            int high = r.range(13, 5, 10), wide = r.range(84, 2, 3);
            boolean lying = !r.tall && r.roll(85) < 0.3;
            for (int x = -wide; x <= wide; x++) for (int z = -wide; z <= wide; z++) {
                double d = Math.hypot(x, z);
                if (d < wide + 0.4) box(x, 0, z, x, d < 1.2 ? 3 : d < 2.3 ? 2 : 1, z, HEAP);
            }
            double kind = r.roll(100);
            if (!lying && kind < 0.3) {
                // Stones on stones, and the longest on top.
                for (int y = 3; y <= high - 1; y++) for (int x = 0; x <= (y < high * 0.6 ? 1 : 0); x++) for (int z = 0; z <= (y < high * 0.6 ? 1 : 0); z++) put(x, y, z, HEAP);
                box(-1, high, 0, 1, high, 0, BRICK);
            } else if (!lying && kind < 0.55) {
                // Two, and one of them the taller.
                box(-1, 1, 0, -1, high, 0, BRICK);
                box(1, 1, 0, 1, Math.max(3, high - r.range(106, 2, 5)), 0, BRICK);
                if (r.roll(107) < 0.5) box(0, 4, 0, 0, 4, 0, SMOOTH);
                post(-1, 0, high + 1, true);
            } else {
                box(0, 1, 0, 0, lying ? 4 : high, 0, r.roll(29) < 0.5 ? SHAFT : BRICK);
                if (!lying && kind < 0.75) put(0, high + 1, 0, PALE);
                // Or its arm is still on it, on one side.
                else if (!lying) box(0, high - 1, 0, r.roll(29) < 0.5 ? 1 : -1, high - 1, 0, SMOOTH);
                if (lying) for (int d = 2; d < high; d++) if (d != 5) put(tx * d, 1, tz * d, "mercystone_pillar[axis=" + (tx != 0 ? "x" : "z") + "]");
            }
            post(0, 0, lying ? 5 : high + 1, true);
        }

        /** Three walls against the wind, a bench, and what's left of a stone roof. */
        private void shelter() {
            int high = r.range(13, 3, 4), one = r.roll(29) < 0.5 ? -1 : 1;
            boolean bare = r.roll(86) < 0.35;
            box(-5, 0, -3, 5, 0, 3, BARE);
            box(-5, 1, -3, 5, high, -3, BRICK);
            for (int e = -1; e <= 1; e += 2) {
                post(e * 5, -3, high + 3, false);
                if (bare) continue;
                box(e * 5, 1, -3, e * 5, high, 3, BRICK);
                for (int up = 1; up <= (e == one ? 3 : r.range(105, 0, 1)); up++) box(e * 5, high + up, -3 + up, e * 5, high + up, 3 - up, BRICK);
            }
            // The back half of the roof, each course of it on the one below.
            // With holes in it, and more gone the higher it was.
            if (!bare) for (int up = 0; up <= 3; up++) for (int x = -5; x <= 5; x++) {
                if (AbyssMap.noise(r.hash + 31, x / 2.6, up / 2.0) < 0.36 + up * 0.09) continue;
                put(x, high + 1 + up, -3 + up, "mercystone_brick_stairs[facing=south]");
                if (up > 0) put(x, high + up, -3 + up, BARE);
            }
            box(-4, 1, -2, 4, 1, -2, SMOOTH);
            take(-1, 2, -3, 0, 2, -3);
            post(one * 5, bare ? -3 : 0, high + 3, false);
        }

        /** A gate into somewhere, with the wall going off from it. */
        private void porch() {
            int high = r.range(13, 5, 9) + (r.tall ? 2 : 0), side = r.roll(29) < 0.5 ? -1 : 1, half = r.tall ? 1 : r.range(87, 1, 2) - 1, gap = r.range(88, 2, 4), wall = r.range(89, 0, 7), at = gap + 1 + half;
            for (int s = -1; s <= 1; s += 2) {
                box(s * at - half, 0, -6 - half, s * at + half, high, -6 + half, BRICK);
                if (half > 0) box(s * at - half, 1, -7, s * at + half, 1, -5, SMOOTH);
                box(s * at - half, high + 1, -6 - half, s * at + half, high + 1, -6 + half, PALE);
                // Both sides of it are most often there, or it wouldn't be known for a way in.
                if (s == side || r.roll(90) < 0.65) posts.add(new int[] {s * at + ox, -6 + oz, high + 1, 3});
                else post(s * at, -6, high + 1, false);
            }
            for (int x = -gap; x <= gap; x++) for (int y = high - gap + 1; y <= high + 1; y++) if (Math.hypot(x, y - high + gap - 1) > gap - 0.4) box(x, y, -6, x, y, -6, SMOOTH);
            for (int x = at + half + 1; x <= at + half + wall; x++) box(side * x, 0, -6, side * x, high / 2 + (x < at + half + 3 ? 1 : 0), -6, BRICK);
            if (wall > 2) post(side * (at + half + wall - 1), -6, high / 2, false);
            if (r.roll(91) < 0.4) box(-side * (at + half + 1), 0, -6, -side * (at + half + 3), high / 2, -6, BRICK);
        }

        /** Where the king's road came in through the wall: two towers and an arch between them. The road runs along x. */
        private void gate() {
            int high = r.range(13, 9, 11);
            for (int s = -1; s <= 1; s += 2) {
                box(-3, 0, s * 6 - 2, 3, high, s * 6 + 2, BRICK);
                take(-2, 1, s * 6 - 1, 2, high - 1, s * 6 + 1);
                for (int y = 1; y <= high; y += 4) box(-3, y, s * 6 - 2, 3, y, s * 6 + 2, SMOOTH);
                for (int x = -3; x <= 3; x += 2) for (int e = -1; e <= 1; e += 2) put(x, high + 1, s * 6 + e * 2, BRICK);
                for (int c = -1; c <= 1; c += 2) for (int e = -1; e <= 1; e += 2) post(c * 3, s * 6 + e * 2, high + 1, false);
            }
            for (int z = -3; z <= 3; z++) for (int y = 5; y <= 9; y++) if (Math.hypot(z, y - 5) > 3.4) box(-1, y, z, 1, y, z, y > 8 ? PALE : SMOOTH);
        }

        private void mill() {
            house(-6, 6, 7, false, 0);
            // Its wheel hung on the side to the water.
            for (int x = -4; x <= 4; x++) for (int y = -3; y <= 5; y++) {
                double d = Math.hypot(x, y - 1);
                if (Math.abs(d - 4) < 0.6 || d < 4 && (x == 0 || y == 1)) put(x + 1, y + 1, -6, d < 0.5 ? "mercywood_log[axis=z]" : "mercywood_planks");
            }
        }

        /** A roof for whoever came, a fire in the middle, and a doorway in every side with nothing to shut it. */
        private void bridgeHouse() {
            int high = r.range(13, 5, 6);
            box(-5, 0, -4, 5, 0, 4, SMOOTH);
            room(-4, -3, 4, 3);
            for (int s = -1; s <= 1; s += 2) {
                box(-5, 1, s * 4, 5, high, s * 4, BRICK);
                box(s * 5, 1, -4, s * 5, high, 4, BRICK);
                for (int up = 1; up <= 4; up++) box(s * 5, high + up, -4 + up, s * 5, high + up, 4 - up, up == 4 ? CARVED : BRICK);
                take(-1, 1, s * 4, 1, 3, s * 4);
                take(s * 5, 1, -1, s * 5, 3, 1);
                box(-1, 4, s * 4, 1, 4, s * 4, PALE);
                box(s * 5, 4, -1, s * 5, 4, 1, PALE);
                for (int c = -1; c <= 1; c += 2) {
                    post(s * 5, c * 4, high + 3, false);
                    box(c * 3, 1, s * 3, c * 4, 1, s * 3, "mercystone_brick_stairs[facing=" + (s > 0 ? "south" : "north") + "]");
                }
            }
            box(-1, 1, 0, 1, 1, 0, SMOOTH);
        }

        /** Round, with a stair going up the inside of it and slits to look out of. */
        private void tower(int wide, int high) {
            for (int x = -wide; x <= wide; x++) for (int z = -wide; z <= wide; z++) {
                double d = Math.hypot(x, z);
                if (d > wide + 0.4) continue;
                put(x, 0, z, d < wide - 1 ? SMOOTH : BARE);
                if (d <= wide - 0.7) {
                    room(x, z, x, z);
                    continue;
                }
                for (int y = 1; y <= high; y++) put(x, y, z, y == 1 || y % 6 == 0 ? SMOOTH : BRICK);
                if ((x + z & 1) == 0) box(x, high + 1, z, x, high + 1, z, BRICK);
            }
            for (int y = 1; y <= high - 2; y++) {
                double a = y * 0.55;
                for (double in = wide - 2.2; in <= wide - 0.6; in += 0.5) put((int) Math.round(Math.cos(a) * in), y, (int) Math.round(Math.sin(a) * in), y % 2 == 0 ? SLAB + "[type=top]" : BARE);
            }
            for (int[] d : new int[][] {{1, 0}, {0, 1}, {-1, 0}, {0, -1}}) {
                post(d[0] * wide, d[1] * wide, high, false);
                if (r.roll(d[0] * 3 + d[1], wide, 6) < 0.7) take(d[0] * wide, 5, d[1] * wide, d[0] * wide, 7, d[1] * wide);
            }
            take(-1, 1, wide, 1, 3, wide);
        }

        /** Pillars in a line, with their beam over them. */
        private void row(int half, int apart, int high, boolean fat) {
            for (int x = -half; x <= half; x += apart) {
                box(x - 1, 0, -1, x + 1, 1, 1, SMOOTH);
                for (int y = 2; y < high; y++) {
                    put(x, y, 0, SHAFT);
                    if (fat) for (int d = -1; d <= 1; d += 2) {
                        put(x + d, y, 0, SHAFT);
                        put(x, y, d, SHAFT);
                    }
                }
                box(x - 1, high, -1, x + 1, high, 1, PALE);
                post(x, 0, high + 2, true);
            }
            box(-half - 1, high + 1, fat ? -1 : 0, half + 1, high + 1, fat ? 1 : 0, BRICK);
            box(-half - 1, high + 2, fat ? -1 : 0, half + 1, high + 2, fat ? 1 : 0, SLAB);
        }

        /** The King's road: paved, with gate piers in pairs, and over one pair of them a gate. */
        private void road() {
            int apart = r.range(11, 6, 9), n = r.range(10, 2, 3), half = n * apart + 2, high = r.range(13, 6, 8), gate = r.range(14, -1, 1), b = r.range(12, 4, 5);
            onLand = true;
            for (int x = -half; x <= half; x++) for (int z = 2 - b; z <= b - 2; z++) put(x, 0, z, Math.abs(z) == b - 2 ? SMOOTH : z == 0 ? PALE : BRICK);
            for (int j = -n; j <= n; j++) {
                int x = j * apart;
                if (j == gate) continue;
                for (int side = -1; side <= 1; side += 2) {
                    int z = side * b;
                    box(x - 1, 0, z - 1, x + 1, 1, z + 1, BRICK);
                    box(x - 1, 2, z - 1, x + 1, 2, z + 1, SMOOTH);
                    for (int y = 3; y <= high; y++) {
                        put(x, y, z, SHAFT);
                        for (int d = -1; d <= 1; d += 2) {
                            put(x + d, y, z, SHAFT);
                            put(x, y, z + d, SHAFT);
                        }
                    }
                    box(x - 1, high + 1, z - 1, x + 1, high + 1, z + 1, PALE);
                    put(x, high + 2, z, CARVED);
                    put(x, high + 3, z, CAP);
                    post(x, z, high + 1, true);
                }
            }
            // The gate stands on one level.
            onLand = false;
            int x = gate * apart, keep = floor;
            floor = Math.max(was(x + ox, oz - b), was(x + ox, oz + b));
            if (floor < -50) floor = keep;
            tipX = tipZ = 0;
            int top = high + 2;
            for (int side = -1; side <= 1; side += 2) {
                box(x - 1, 0, side * b - 1, x + 1, top, side * b + 1, BRICK);
                box(x - 1, 2, side * b - 1, x + 1, 2, side * b + 1, SMOOTH);
                post(x, side * b, top + 3, false);
            }
            double round = b - 1.4;
            for (int z = 2 - b; z <= b - 2; z++) for (int dx = -1; dx <= 1; dx++) for (int y = top - 3; y <= top + 1; y++) if (Math.hypot(z, y - (top - 3)) > round) put(x + dx, y, z, Math.hypot(z, y - (top - 3)) < round + 1.2 ? SMOOTH : BRICK);
            box(x - 1, top + 1, -b - 1, x + 1, top + 2, b + 1, BRICK);
            box(x - 1, top + 3, -b - 1, x + 1, top + 3, b + 1, CAP);
            for (int dx = -1; dx <= 1; dx += 2) put(x + dx, top + 1, 0, CARVED);
        }

        /** Water for the King's gardens, on arches, in a channel along the top. */
        private int arches() {
            int n = r.along > 0 ? 4 : r.range(10, 4, 7), apart = r.along > 0 ? 9 : r.range(11, 6, 8), spring = r.range(13, r.along > 0 ? 5 : 4, r.along > 0 ? 6 : 8), start = -n * apart / 2, far = start + n * apart;
            for (int j = 0; j <= n; j++) {
                int x = start + j * apart;
                box(x - 1, -6, -1, x + 1, spring, 1, BRICK);
                box(x - 1, spring, -1, x + 1, spring, 1, PALE);
                for (int side = -1; side <= 1; side += 2) box(x - 1, 0, side * 2, x + 1, 1, side * 2, SMOOTH);
                post(x, 0, spring + 5, false);
                box(x - 1, spring + 1, -1, x + 1, spring + 4, 1, BRICK);
                double wide = (apart - 3) / 2.0;
                if (j < n) for (int dx = 2; dx <= apart - 2; dx++) for (int up = 1; up <= 4; up++) {
                    double d = Math.hypot(dx - apart / 2.0, up - 0.5);
                    if (d > wide) box(x + dx, spring + up, -1, x + dx, spring + up, 1, d < wide + 1 ? SMOOTH : BRICK);
                }
            }
            box(start - 1, spring + 4, -1, far + 1, spring + 4, 1, SMOOTH);
            for (int side = -1; side <= 1; side += 2) box(start - 1, spring + 5, side, far + 1, spring + 5, side, BRICK);
            return far;
        }

        /** The tank the water ran to: thick walls and a step down inside. */
        private void cistern(int wide, int high) {
            box(-wide, 0, -wide, wide, 0, wide, SMOOTH);
            for (int in = 0; in < 2; in++) for (int side = -1; side <= 1; side += 2) {
                int w = wide - in;
                box(-w, 1, side * w, w, in == 0 ? high : 1, side * w, in == 0 ? BRICK : SMOOTH);
                box(side * w, 1, -w, side * w, in == 0 ? high : 1, w, in == 0 ? BRICK : SMOOTH);
                if (in == 0) for (int c = -1; c <= 1; c += 2) post(c * w, side * w, high, false);
            }
            room(-wide + 2, -wide + 2, wide - 2, wide - 2);
        }

        // ---- What became of it ----

        Map<BlockPos, String> all() {
            // Raised once anyhow, to see where its uprights are, and then with one of them in the middle: that's the one still standing.
            raise(0, 0);
            int[] first = r.along > 0 ? new int[2] : posts.get((int) (r.roll(40) * posts.size()));
            int sunk = switch (r.fall) { case SUNK -> r.range(41, 2, 5); case SLUMPED -> r.range(41, 0, 2); default -> r.range(41, -1, 1); };
            if (low()) sunk = Math.min(sunk, 1);
            if (r.plan == Plan.WALK || r.plan == Plan.PORCH) sunk = Math.min(sunk, 2);
            // On a slope its floor was cut into the high side and built up on the low one.
            List<Integer> under = new ArrayList<>();
            for (int x = -r.reach; x <= r.reach; x += 3) for (int z = -r.reach; z <= r.reach; z += 3) if (land(x, z)) under.add(was(x, z));
            under.sort(null);
            floor = under.get(under.size() / 2) - sunk;
            double tip = r.fall == Fall.SUNK ? 0.07 + 0.13 * r.roll(42) : r.roll(42) * 0.04, way = r.roll(43) * Math.PI * 2;
            // A thing that high can't tip as far without coming down.
            if (r.plan == Plan.ARCHES || r.plan == Plan.TOWER) tip *= 0.6;
            else if (r.along > 0) tip *= 0.4;
            tipX = Math.cos(way) * tip;
            tipZ = Math.sin(way) * tip;
            if (r.plan == Plan.ROAD) floor = 0;
            raise(-first[0], -first[1]);
            if (r.along > 0) held();
            else strong.add(new double[] {0, 0, switch (r.size) { case TRACE -> 1.5 + 1.5 * r.roll(44); case PART -> 2.5 + 2.5 * r.roll(44); case WHOLE -> 4 + 3 * r.roll(44); }});
            for (int n = 0, more = r.along > 0 ? 0 : switch (r.size) { case TRACE -> r.range(45, 0, 1); case PART -> r.range(45, 1, 2); case WHOLE -> r.range(45, 3, 5); }; n < more * 4 && strong.size() <= more; n++) {
                int[] p = posts.get((int) (r.roll(n, 0, 7) * posts.size()));
                if (Math.hypot(p[0], p[1]) < r.reach * 0.95 && land(p[0], p[1])) strong.add(new double[] {p[0], p[1], (r.size == Size.WHOLE ? 2.5 : 1) + 2.5 * r.roll(n, 1, 7)});
            }
            stands();
            thin();
            holds();
            rubble();
            earth();
            fallen();
            dug();
            strays();
            Map<BlockPos, String> out = lands();
            worn(out);
            if (r.ice) frozen(out); else grown(out);
            return out;
        }

        private boolean low() {
            return switch (r.plan) { case LENGTH, FOLD, STEPS, SHELTER -> r.along > 0; default -> false; };
        }

        /** All of it but what's on the ground of whatever has been put there since, and what would hang in the air without that. */
        Map<BlockPos, String> kept(AbyssGenerator.Builder b, Island i) {
            Map<BlockPos, String> out = all();
            List<Spots.Spot> spots = SHOWN.isEmpty() || !SHOWN.containsKey(i) ? Spots.of(i) : List.of();
            List<int[]> nodes = switch (i.kind()) { case LOAM, RAIN, THUNDER, SCAR -> AbyssSites.nodes(i); default -> List.of(); };
            long mx = (long) Math.floor(i.x()), mz = (long) Math.floor(i.z());
            out.keySet().removeIf(p -> {
                long wx = k.s.wx(p.getX(), p.getZ()), wz = k.s.wz(p.getX(), p.getZ());
                for (Spots.Spot s : spots) if (s.to(wx + 0.5, wz + 0.5) < s.level() + 0.3) return true;
                if (AbyssSites.pooled(i, wx, wz)) return true;
                for (int[] node : nodes) if (Math.abs(node[0] + mx - wx) < 2 && Math.abs(node[1] + mz - wz) < 2) return true;
                return false;
            });
            Set<BlockPos> held = new HashSet<>();
            ArrayDeque<BlockPos> next = new ArrayDeque<>();
            for (var e : out.entrySet()) {
                BlockPos p = e.getKey();
                if (e.getValue().equals("air") || !land(p.getX(), p.getZ()) || p.getY() > was(p.getX(), p.getZ()) + 1) continue;
                // On the land itself, or on what was there and hasn't been dug away.
                BlockPos under = p.below();
                boolean beside = false;
                for (Direction d : Direction.Plane.HORIZONTAL) beside |= !out.containsKey(p.relative(d)) && land(p.getX() + d.getStepX(), p.getZ() + d.getStepZ()) && p.getY() <= was(p.getX() + d.getStepX(), p.getZ() + d.getStepZ());
                if (!"air".equals(out.get(under)) || beside) {
                    held.add(p);
                    next.add(p);
                }
            }
            while (!next.isEmpty()) {
                BlockPos p = next.poll();
                for (Direction d : Direction.values()) {
                    BlockPos q = p.relative(d);
                    String of = out.get(q);
                    if (of != null && !of.equals("air") && held.add(q)) next.add(q);
                }
            }
            out.entrySet().removeIf(e -> !e.getValue().equals("air") && !held.contains(e.getKey()));
            return out;
        }

        /** What of the old kingdom's is still up: the chimneys, whatever became of the house; and of the rest, a corner or a side, and the whole of a few. */
        private void held() {
            int forced = (int) (r.roll(97) * posts.size());
            int least = switch (r.plan) { case FOLD, SPRING -> 0; default -> r.size == Size.TRACE ? 0 : 1; };
            for (int n = 0; n < posts.size(); n++) {
                int[] p = posts.get(n);
                boolean chimney = p[3] == 2;
                // One house in every row has kept its front, or the end of it that the hearth was on.
                if (p[3] == 3) {
                    if (land(p[0], p[1]) && r.roll(n, 5, 22) < (r.size == Size.TRACE ? 0.4 : 0.85)) strong.add(new double[] {p[0], p[1], 2.2 + 1.2 * r.roll(n, 6, 22), top(n, p)});
                    continue;
                }
                double keep = low() ? r.size == Size.TRACE ? 0.4 : 0.75 : chimney ? r.size == Size.TRACE ? 0.45 : 0.88 : r.size == Size.WHOLE ? 0.62 : r.size == Size.PART ? r.plan == Plan.WALK ? 0.55 : 0.28 : 0.08;
                if (land(p[0], p[1]) && (r.roll(n, 3, 22) < keep || n == forced && least > 0)) strong.add(new double[] {p[0], p[1], chimney ? 0.9 : r.size == Size.WHOLE ? 1.6 + 2.4 * r.roll(n, 4, 22) : 0.8 + 1.4 * r.roll(n, 4, 22), top(n, p)});
            }
        }

        /** How high an upright still goes. Two in three have lost their heads. */
        private double top(int n, int[] p) {
            if (r.tall && n == (int) (r.roll(97) * posts.size())) return 99;
            return p[3] == 2 || p[2] < 5 || r.roll(n, 7, 22) > (r.plan == Plan.WALK ? 0.45 : 0.67) ? 99 : p[2] - 1 - (int) (r.roll(n, 8, 22) * 3);
        }

        /** How far from the split a place is. */
        private double split(int x, int z) {
            double a = r.roll(46) * Math.PI, off = 2.5 + 4 * r.roll(47);
            return Math.abs(x * Math.cos(a) + z * Math.sin(a) - off + (AbyssMap.noise(r.hash + 5, x / 4.0, z / 4.0) - 0.5) * 4);
        }

        /** What's still up: high round the strong places, falling away from them on a rough slope, and between them only the feet of the walls. */
        private void stands() {
            for (var e : whole.entrySet()) {
                BlockPos p = e.getKey();
                int x = p.getX(), z = p.getZ(), up = over.get(p);
                double rough = AbyssMap.noise(r.hash + 6, x / 2.1, z / 2.1) - 0.5, wide = AbyssMap.noise(r.hash + 7, x / 6.0, z / 6.0), high = -9, out = Math.hypot(x, z);
                if (r.along > 0) {
                    // Laid in courses, so it comes apart by whole stones, two wide and set over each other's joints: long steps, and level between them.
                    double bx = Math.floorDiv(x + (up / 2 & 1), 2) * 2 + 0.5 - (up / 2 & 1), bz = Math.floorDiv(z + (up / 2 & 1), 2) * 2 + 0.5 - (up / 2 & 1), grain = (AbyssMap.noise(r.hash + 6, bx / 3.7, bz / 3.7) - 0.5) * 3;
                    for (double[] s : strong) high = Math.max(high, Math.min(s[3] + grain * 0.6, 19 - Math.max(0, Math.hypot(bx - s[0], bz - s[1]) - s[2]) * (1.7 + 1.6 * r.roll(48)) + grain));
                } else for (double[] s : strong) high = Math.max(high, 17 - Math.max(0, Math.hypot(x - s[0], z - s[1]) - s[2]) * (2.4 + 2 * r.roll(48)) + rough * 5);
                if (out < r.reach) high = Math.max(high, r.along > 0 ? Math.min(1.4, wide * 3.4 - 0.9 + rough * 2) : wide * 5 - 1.4 + rough * 2.5 - out / r.reach * 1.5);
                // A thing that was never high hasn't far to come down: it goes in gaps, and what's between them is much as it was.
                if (low()) high = Math.max(high, wide * 9 - (r.size == Size.TRACE ? 3.2 : r.plan == Plan.LENGTH ? 2.6 : 1.8) + rough * (r.plan == Plan.LENGTH ? 3.4 : 1.6));
                // A fold is still a ring, but for one side of it. And what was a stair can still be gone up.
                if (r.plan == Plan.FOLD) {
                    double turn = Math.atan2(z, x), lost = r.roll(98) * Math.PI * 2;
                    if (Math.cos(turn - lost) < 0.55) high = Math.max(high, Math.cos(turn - lost) < -0.6 ? 3 : 2);
                }
                if (r.plan == Plan.STEPS && r.size != Size.TRACE && Math.abs(x) <= 1) high = Math.max(high, up > 0 && z > -3 ? Math.min(up, 6) : 0);
                if (z > -8) for (int d = -1; d <= 1; d++) if (broken.containsKey(x + d)) high = Math.min(high, broken.get(x + d));
                // A field wall has gone down by stages, and most of all at its ends.
                if (r.plan == Plan.LENGTH) high = Math.min(high, 0.6 + (r.range(73, 5, 10) + 0.5 - Math.abs(x)) * (0.5 + r.roll(104, x < 0 ? 0 : 1, 0)) + rough * 2);
                if (r.fall == Fall.SPLIT) {
                    double d = split(x, z);
                    if (d < 1.3) continue;
                    high = Math.min(high, d * 2.6 + rough * 3);
                }
                // What the ground has hold of is still there.
                boolean held = land(x, z) && p.getY() <= was(x, z) && out < r.reach + 3;
                if (up <= 0 ? held && p.getY() < was(x, z) || out < r.reach && wide + rough * 0.6 > 0.34 : held || up <= high) left.put(p, e.getValue());
            }
        }

        /** Stone doesn't break into poles. */
        private void thin() {
            for (boolean again = true; again; ) {
                List<BlockPos> alone = new ArrayList<>();
                for (BlockPos p : left.keySet()) {
                    if (over.get(p) < 3 || p.getY() <= was(p.getX(), p.getZ())) continue;
                    int were = 0, are = 0;
                    for (Direction d : Direction.Plane.HORIZONTAL) {
                        if (whole.containsKey(p.relative(d))) were++;
                        if (left.containsKey(p.relative(d))) are++;
                    }
                    if (were > 0 && are == 0 || were > 2 && are < 2) alone.add(p);
                }
                alone.forEach(left::remove);
                again = !alone.isEmpty();
            }
        }

        /** Takes away whatever nothing holds up: everything goes down to the ground, never more than three to the side of what does. */
        private void holds() {
            Map<BlockPos, Integer> held = new HashMap<>();
            ArrayDeque<BlockPos> next = new ArrayDeque<>();
            // It was built on footings, wherever there's ground for them.
            Map<Long, Integer> lowest = new HashMap<>();
            for (BlockPos p : left.keySet()) lowest.merge(BlockPos.asLong(p.getX(), 0, p.getZ()), p.getY(), Math::min);
            lowest.forEach((at, y) -> {
                int x = BlockPos.getX(at), z = BlockPos.getZ(at), g = was(x, z);
                if (g < -50 || over.getOrDefault(new BlockPos(x, y, z), 9) > 0 || y - g > 9) return;
                for (int d = y - 1; d >= g; d--) {
                    BlockPos p = new BlockPos(x, d, z);
                    left.put(p, BARE);
                    over.put(p, 0);
                }
            });
            for (BlockPos p : left.keySet()) if (land(p.getX(), p.getZ()) && p.getY() <= was(p.getX(), p.getZ()) + 1) {
                held.put(p, 0);
                next.add(p);
            }
            while (!next.isEmpty()) {
                BlockPos p = next.poll();
                int cost = held.get(p);
                for (Direction d : Direction.values()) {
                    BlockPos q = p.relative(d);
                    int c = cost + (d == Direction.UP ? 0 : 1);
                    if (c > 3 || !left.containsKey(q) || held.getOrDefault(q, 99) <= c) continue;
                    held.put(q, c);
                    if (d == Direction.UP) next.addFirst(q); else next.add(q);
                }
            }
            left.keySet().retainAll(held.keySet());
        }

        /** Whether a wall stands higher than that at a place, so that nothing slides through it. */
        private boolean walled(int x, int z, int y) {
            return left.containsKey(new BlockPos(x, y + 1, z));
        }

        /** What came down lies in heaps under where it was, sloping as loose stone does. */
        private void rubble() {
            double share = switch (r.fall) { case SLUMPED -> 0.62; case TOPPLED -> 0.4; case SUNK -> 0.22; case SPLIT -> 0.4; };
            for (var e : whole.entrySet()) {
                BlockPos p = e.getKey();
                int up = over.get(p), x = p.getX(), z = p.getZ(), id = x * 97 + p.getY();
                if (up < 1 || left.containsKey(p) || Math.hypot(x, z) > r.reach + 4 || r.roll(id, z, 1) > share) continue;
                double far = up * (r.fall == Fall.TOPPLED ? 0.8 : 0.25) * r.roll(id, z, 2), loose = 1.2 + up * 0.22;
                int ax = (int) Math.round(x + (r.fall == Fall.TOPPLED ? tx * far : 0) + (r.roll(id, z, 3) - 0.5) * 2 * loose), az = (int) Math.round(z + (r.fall == Fall.TOPPLED ? tz * far : 0) + (r.roll(id, z, 4) - 0.5) * 2 * loose);
                if (in(ax, az) && land(ax, az) && !(r.fall == Fall.SPLIT && split(ax, az) < 1.2)) heap[ax + m][az + m]++;
            }
            for (int n = 0; n < 30; n++) {
                boolean moved = false;
                for (int x = -m + 1; x < m; x++) for (int z = -m + 1; z < m; z++) {
                    int h = heap[x + m][z + m];
                    if (h == 0) continue;
                    int y = was(x, z) + h, best = y - 1;
                    int[] to = null;
                    for (Direction d : Direction.Plane.HORIZONTAL) {
                        int bx = x + d.getStepX(), bz = z + d.getStepZ();
                        if (!land(bx, bz)) {
                            if (was(bx, bz) < -50) {
                                // Over the edge.
                                to = new int[] {m * 2, 0};
                                best = -99;
                            }
                            continue;
                        }
                        int there = was(bx, bz) + heap[bx + m][bz + m];
                        if (there < best && !walled(bx, bz, there)) {
                            best = there;
                            to = new int[] {bx, bz};
                        }
                    }
                    if (to == null) continue;
                    heap[x + m][z + m]--;
                    if (to[0] < m) heap[to[0] + m][to[1] + m]++;
                    moved = true;
                }
                if (!moved) break;
            }
            // What came down off a wall is still at the foot of it, on the side it went to, and too much of it for the grass.
            Map<Long, Integer> tall = new HashMap<>();
            for (BlockPos p : left.keySet()) if (land(p.getX(), p.getZ())) tall.merge(BlockPos.asLong(p.getX(), 0, p.getZ()), p.getY() - was(p.getX(), p.getZ()), Math::max);
            if (r.along > 0 && r.plan != Plan.FOLD) tall.forEach((at, high) -> {
                boolean wall = r.plan == Plan.LENGTH;
                if (high < (wall ? 1 : 3)) return;
                // From a field wall it fell to either side.
                int fx = wall ? 0 : tx, fz = wall ? AbyssMap.noise(r.hash + 15, BlockPos.getX(at) / 4.0, 0.5) < 0.5 ? 1 : -1 : tz;
                for (int d = 1; d <= (wall ? 1 : 2); d++) {
                    int x = BlockPos.getX(at) + fx * d, z = BlockPos.getZ(at) + fz * d;
                    if (!in(x, z) || !land(x, z) || tall.getOrDefault(BlockPos.asLong(x, 0, z), 0) > 1 || r.roll(x, z, 23) > 0.8) return;
                    if (AbyssMap.noise(r.hash + 14, x / 3.0, z / 3.0) < 0.36) return;
                    heap[x + m][z + m] = Math.max(heap[x + m][z + m], wall ? 1 : 3 - d);
                    if (r.roll(x, z, 24) < 0.6) stony.add(BlockPos.asLong(x, 0, z));
                }
            });
            for (int x = -m; x <= m; x++) for (int z = -m; z <= m; z++) if (land(x, z)) now[x + m][z + m] += heap[x + m][z + m];
        }

        /** Earth comes down the slope and lies against whatever is in its way, and fills what's hollow. */
        private void earth() {
            double[][] near = new double[m * 2 + 1][m * 2 + 1];
            for (double[] row : near) java.util.Arrays.fill(row, 99);
            for (BlockPos p : left.keySet()) if (p.getY() > was(p.getX(), p.getZ())) near[p.getX() + m][p.getZ() + m] = 0;
            for (int n = 0; n < 9; n++) for (int x = 1; x < m * 2; x++) for (int z = 1; z < m * 2; z++) near[x][z] = Math.min(near[x][z], 1 + Math.min(Math.min(near[x - 1][z], near[x + 1][z]), Math.min(near[x][z - 1], near[x][z + 1])));
            // Which way is uphill. On the flat it's the way the wind comes from.
            double gx = 0, gz = 0;
            for (int d = 4; d <= 12; d += 4) {
                if (land(d, 0) && land(-d, 0)) gx += (was(d, 0) - was(-d, 0)) / (double) d;
                if (land(0, d) && land(0, -d)) gz += (was(0, d) - was(0, -d)) / (double) d;
            }
            double steep = Math.hypot(gx, gz), wind = r.roll(49) * Math.PI * 2;
            if (steep < 0.4) {
                gx = Math.cos(wind);
                gz = Math.sin(wind);
            } else {
                gx /= steep;
                gz /= steep;
            }
            double deep = r.plan == Plan.FOLD || r.plan == Plan.LENGTH ? 0.4 + r.earth : 0.6 + r.earth * 3.6;
            int[][] add = new int[m * 2 + 1][m * 2 + 1];
            for (int x = -m + 1; x < m; x++) for (int z = -m + 1; z < m; z++) {
                double n = near[x + m][z + m], out = Math.hypot(x, z);
                if (n > 9 || !land(x, z) || out > r.reach + 6 || r.fall == Fall.SPLIT && split(x, z) < 1.8) continue;
                double side = 0.75 + 0.55 * (x * gx + z * gz) / Math.max(4, out), wave = 0.25 + 1.3 * AbyssMap.noise(r.hash + 10, x / 5.0, z / 5.0);
                add[x + m][z + m] = (int) Math.round(deep * side * wave * Math.exp(-n / 3.2) * Math.min(1, (r.reach + 6 - out) / 5));
            }
            // It lies no steeper than earth does, unless a wall holds it.
            for (int n = 0; n < 6; n++) for (int x = 1; x < m * 2; x++) for (int z = 1; z < m * 2; z++) if (add[x][z] > 0) for (Direction d : Direction.Plane.HORIZONTAL) {
                int bx = x + d.getStepX(), bz = z + d.getStepZ();
                if (!land(bx - m, bz - m) || !walled(bx - m, bz - m, now[bx][bz] + add[bx][bz])) add[x][z] = Math.max(0, Math.min(add[x][z], (land(bx - m, bz - m) ? now[bx][bz] + add[bx][bz] : now[x][z]) + 1 - now[x][z]));
            }
            for (int x = 0; x <= m * 2; x++) for (int z = 0; z <= m * 2; z++) now[x][z] += add[x][z];
        }

        /** Pillars that went over whole, in the lengths they were made in, and walls that did, flat on their faces. Partly in the ground by now. */
        private void fallen() {
            for (int[] post : posts) {
                int x = post[0], z = post[1];
                if (Math.hypot(x, z) > r.reach || !land(x, z) || r.roll(x, z, 8) > (r.fall == Fall.TOPPLED ? 0.95 : r.fall == Fall.SUNK ? 0.25 : 0.5)) continue;
                int stump = 0, foot = now(x, z);
                while (left.containsKey(new BlockPos(x, foot + 1 + stump, z))) stump++;
                int gone = Math.min(post[2] - stump, 9);
                if (gone < 4) continue;
                int dx = tx, dz = tz;
                if (r.fall != Fall.TOPPLED) {
                    Direction d = Direction.from2DDataValue((int) (r.roll(x, z, 9) * 4));
                    dx = d.getStepX();
                    dz = d.getStepZ();
                }
                int start = 2 + (int) (r.roll(x, z, 10) * 2), last = now(x + dx * start, z + dz * start), sink = r.roll(x, z, 11) < r.earth ? 0 : 1;
                for (int n = 0; n < gone; n++) {
                    int ax = x + dx * (start + n), az = z + dz * (start + n), y = now(ax, az);
                    if (y < -50) break;
                    // It lies along the ground, and bridges what's low.
                    if (Math.abs(y - last) > 2) break;
                    last = y;
                    if (post[3] == 1 && n % 4 == 3) continue;
                    // Only the road's own were thicker than a man. The rest lie in thin lengths, not quite in a line.
                    boolean thin = post[3] == 1 && r.plan != Plan.ROAD || r.plan == Plan.LENGTH || r.plan == Plan.FOLD;
                    int by = thin && r.roll(x, n / 4, 25) < 0.35 ? 1 : 0;
                    for (int w = thin ? 0 : -1; w <= (thin ? 0 : 1); w++) for (int up = 0; up < (post[3] == 1 && !thin ? 2 : 1); up++) {
                        int bx = ax + dz * (w + by), bz = az + dx * (w + by);
                        if (up == 1 && w != 0 || !land(bx, bz) || post[3] == 0 && (n == 0 || n == gone - 1) && r.roll(bx, bz, 12) < 0.45 || post[3] != 1 && w != 0 && r.roll(bx, bz, 26) < 0.25) continue;
                        BlockPos p = new BlockPos(bx, y + (post[3] != 1 && n > gone / 2 ? 0 : sink) + up, bz);
                        if (left.containsKey(p)) continue;
                        left.put(p, post[3] != 1 ? BRICK : rough ? LOG + "[axis=" + (dx != 0 ? "x" : "z") + "]" : n == gone - 1 ? PALE : (r.tall && !r.ice ? "palace_marble_pillar" : "mercystone_pillar") + "[axis=" + (dx != 0 ? "x" : "z") + "]");
                        over.put(p, 1);
                        for (int d = p.getY() - 1; d > now(bx, bz) && d > p.getY() - 4; d--) left.putIfAbsent(new BlockPos(bx, d, bz), HEAP);
                    }
                }
            }
        }

        /** Some of those that went down are still hollow: a room below the ground, open where its roof was, and often with water in it. */
        private void dug() {
            if (r.plan == Plan.ROAD || r.roll(50) > (r.fall == Fall.SUNK ? 0.75 : 0.3)) return;
            List<int[]> open = new ArrayList<>();
            for (var e : floors.entrySet()) {
                int x = BlockPos.getX(e.getKey()), z = BlockPos.getZ(e.getKey()), f = e.getValue();
                if (!land(x, z) || f >= was(x, z) || was(x, z) - f > 7 || Math.hypot(x, z) > r.reach * 0.9) continue;
                open.add(new int[] {x, z, f + Math.min(heap[x + m][z + m], 2)});
            }
            for (int[] c : open) now[c[0] + m][c[1] + m] = Math.max(-40, c[2]);
            // Earth has come down into it wherever no wall keeps it out.
            for (int n = 0; n < 8; n++) for (int[] c : open) {
                int x = c[0], z = c[1], y = now(x, z);
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    int bx = x + d.getStepX(), bz = z + d.getStepZ();
                    if (land(bx, bz) && now(bx, bz) - 1 > y && !walled(bx, bz, now(bx, bz) - 1) && !left.containsKey(new BlockPos(bx, now(bx, bz) - 1, bz))) y = now(bx, bz) - 1;
                }
                now[x + m][z + m] = y;
            }
            if (open.size() < 6 || r.roll(51) > 0.55) return;
            // Only as high as every side of it is.
            int brim = 99, low = 99;
            java.util.Set<Long> cells = new java.util.HashSet<>();
            for (int[] c : open) cells.add(BlockPos.asLong(c[0], 0, c[1]));
            for (int[] c : open) {
                low = Math.min(low, now(c[0], c[1]));
                for (Direction d : Direction.Plane.HORIZONTAL) if (!cells.contains(BlockPos.asLong(c[0] + d.getStepX(), 0, c[1] + d.getStepZ()))) brim = Math.min(brim, now(c[0] + d.getStepX(), c[1] + d.getStepZ()));
            }
            int level = Math.min(brim - 1, low + 1 + (int) (r.roll(52) * 2));
            for (int[] c : open) for (int y = now(c[0], c[1]) + 1; y <= level; y++) left.putIfAbsent(new BlockPos(c[0], y, c[1]), r.ice ? y == level ? "ice" : "water" : "water");
        }

        /** Odd stones a good way off from it, fewer the further you go, and mostly in the ground. */
        private void strays() {
            for (int n = 0, all = 4 + (int) (r.roll(53) * 9); n < all; n++) {
                double a = r.roll(n, 2, 7) * Math.PI * 2, out = r.reach * (0.5 + 1.1 * r.roll(n, 3, 7));
                int x = (int) Math.round(Math.cos(a) * out + tx * 3), z = (int) Math.round(Math.sin(a) * out + tz * 3), y = now(x, z), what = (int) (r.roll(n, 4, 7) * 4);
                if (y < -50 || left.containsKey(new BlockPos(x, y + 1, z)) || !in(x + 2, z + 2) || !in(x - 2, z - 2)) continue;
                boolean field = rough || r.plan == Plan.LENGTH || r.plan == Plan.FOLD || r.plan == Plan.BARN || r.plan == Plan.PEN, fine = !field && switch (r.plan) { case WALK, STEPS, PORCH, ARCADE, GATE, HALL, ROAD, COLONNADE -> true; default -> false; };
                String of = field ? what < 2 ? "mercystone" : what == 2 ? SLAB : "mossy_mercystone_bricks" : what == 0 && fine ? r.tall && !r.ice ? "palace_marble_pillar[axis=x]" : "mercystone_pillar[axis=x]" : what == 3 && fine && n < 4 ? CARVED : what == 2 ? SLAB : BRICK;
                int up = !of.equals(CARVED) && r.roll(n, 5, 7) < 0.45 ? 1 : 0;
                for (int d = 0; d <= (what == 3 ? 0 : 1 + (int) (r.roll(n, 6, 7) * 2)); d++) if (land(x + d, z) && Math.abs(now(x + d, z) - y) < 2) {
                    BlockPos p = new BlockPos(x + d, now(x + d, z) + up, z);
                    left.putIfAbsent(p, of);
                    over.putIfAbsent(p, 1);
                }
            }
        }

        /** The land as it now is, with what's left of the building in it. */
        private Map<BlockPos, String> lands() {
            Map<BlockPos, String> out = new LinkedHashMap<>();
            for (int x = -m; x <= m; x++) for (int z = -m; z <= m; z++) {
                int from = was(x, z), to = now(x, z);
                if (from < -50) continue;
                if (to < from) {
                    for (int y = to + 1; y <= from + 1; y++) out.put(new BlockPos(x, y, z), "air");
                    if (!left.containsKey(new BlockPos(x, to, z))) out.put(new BlockPos(x, to, z), AbyssMap.noise(r.hash + 11, x / 2.5, z / 2.5) < 0.5 ? TURF : HEAP);
                    continue;
                }
                int stones = heap[x + m][z + m];
                // Earth over stones, or the other way about where there's little of it.
                boolean covered = !stony.contains(BlockPos.asLong(x, 0, z)) && (to - from > stones || AbyssMap.noise(r.hash + 12, x / 3.0, z / 3.0) < 0.25 + r.earth * 0.45);
                for (int y = from + 1; y <= to; y++) out.put(new BlockPos(x, y, z), y == to ? covered ? TURF : HEAP : y - from <= stones ? HEAP : EARTH);
                if (to > from && covered) out.put(new BlockPos(x, from, z), EARTH);
            }
            if (r.fall == Fall.SPLIT) for (int x = -m; x <= m; x++) for (int z = -m; z <= m; z++) {
                double d = split(x, z), out_ = Math.hypot(x, z) - r.reach;
                if (d > 1.1 - Math.max(0, out_) * 0.3 || !land(x, z)) continue;
                int y = now(x, z), tall = (int) (Math.max(0, 1 - Math.abs(out_ + r.reach) / r.reach) * 5 * AbyssMap.noise(r.hash + 13, x / 2.2, z / 2.2) * (1.2 - d));
                for (int up = 0; up <= tall; up++) out.put(new BlockPos(x, y + up, z), d < 0.4 ? "blue_ice" : "packed_ice|packed_ice|ice");
            }
            left.forEach((p, of) -> {
                // Whatever is under the ground is only there to be dug up, and not all of it.
                if (land(p.getX(), p.getZ()) || p.getY() > -20) out.put(p, of);
            });
            return out;
        }

        /** The rain has had its broken edges: they're rounded down to steps and halves, and what's low and damp is mossy. */
        private void worn(Map<BlockPos, String> out) {
            Map<BlockPos, String> after = new HashMap<>();
            for (BlockPos p : left.keySet()) {
                String of = left.get(p);
                int x = p.getX(), y = p.getY(), z = p.getZ(), id = x * 97 + y;
                if (y <= now(x, z) || of.equals("water") || of.equals("ice") || of.contains("slab") || of.contains("stairs")) continue;
                double roll = r.roll(id, z, 13);
                boolean broken = !solid(out, p.above()) && (whole.containsKey(p.above()) || over.getOrDefault(p, 0) > 1);
                boolean pillar = of.contains("pillar") || of.contains("log");
                if (broken && !pillar && !of.equals(PALE)) {
                    Direction open = null;
                    for (Direction d : Direction.Plane.HORIZONTAL) if (!solid(out, p.relative(d)) && (open == null || r.roll(id, d.ordinal(), 14) < 0.5)) open = d;
                    if (roll < 0.28 && open != null) after.put(p, "mercystone_brick_stairs[facing=" + open.getOpposite().getName() + "]");
                    else if (roll < 0.5) after.put(p, SLAB);
                    else if (roll < 0.58 && over.getOrDefault(p, 0) > 1) after.put(p, "mercystone_brick_wall");
                } else if (of.equals(BRICK) || of.equals(BARE)) {
                    double damp = AbyssMap.noise(r.hash + 14, (x + z) / 3.0, y / 2.5) + Math.max(0, 0.35 - (y - now(x, z)) * 0.08);
                    if (damp > 0.72) after.put(p, MOSSY); else if (damp < 0.24 && !r.ice) after.put(p, "mercystone");
                }
            }
            out.putAll(after);
            // On top of a heap lie the halves of things.
            for (int x = -m + 1; x < m; x++) for (int z = -m + 1; z < m; z++) {
                BlockPos p = new BlockPos(x, now(x, z), z);
                if (!HEAP.equals(out.get(p)) || out.containsKey(p.above()) && !"air".equals(out.get(p.above()))) continue;
                double roll = r.roll(x, z, 15);
                if (roll < 0.3) out.put(p.above(), SLAB); else if (roll < 0.42) out.put(p.above(), "mercystone_brick_stairs[facing=" + Direction.from2DDataValue((int) (r.roll(x, z, 16) * 4)).getName() + "]");
            }
        }

        private static boolean solid(Map<BlockPos, String> out, BlockPos p) {
            String of = out.get(p);
            return of != null && !of.equals("air") && !of.equals("water") && !of.contains("carpet") && !of.contains("vine");
        }

        /** The top of whatever is there, land or wall. */
        private int top(Map<BlockPos, String> out, int x, int z) {
            int y = now(x, z);
            for (int up = 22; up > 0; up--) if (solid(out, new BlockPos(x, y + up, z))) return y + up;
            return y;
        }

        /** Moss, ivy down the walls, bushes in the joints, and in some a tree that has it by the roots. */
        private void grown(Map<BlockPos, String> out) {
            boolean tree = r.green > 0.35 && r.size != Size.TRACE || r.green > 0.7;
            if (tree) for (int n = 0, had = 0, most = r.size == Size.WHOLE && r.green > 0.6 ? 2 : 1; n < 24 && had < most; n++) {
                double a = r.roll(n, 7, 7) * Math.PI * 2, far = 2.5 + r.reach * 0.6 * r.roll(n, 8, 7);
                int x = (int) Math.round(Math.cos(a) * far), z = (int) Math.round(Math.sin(a) * far), y = top(out, x, z);
                if (y < -50 || y - now(x, z) > 6 || "water".equals(out.get(new BlockPos(x, now(x, z) + 1, z))) || !in(x + 6, z + 6) || !in(x - 6, z - 6) || n < 12 && y == now(x, z) && r.roll(n, 9, 7) < 0.6) continue;
                tree(out, x, y, z, n);
                had++;
            }
            Map<BlockPos, String> on = new LinkedHashMap<>();
            for (BlockPos p : List.copyOf(out.keySet())) {
                if (!solid(out, p) || p.getY() < now(p.getX(), p.getZ())) continue;
                String of = out.get(p);
                int id = p.getX() * 97 + p.getY();
                boolean full = !of.contains("slab") && !of.contains("stairs") && !of.contains("wall") && !of.contains("leaves") && !of.contains("ice");
                if (!solid(out, p.above()) && !"water".equals(out.get(p.above())) && full) {
                    double damp = AbyssMap.noise(r.hash + 15, p.getX() / 2.6, p.getZ() / 2.6) + r.green * 0.3;
                    boolean soil = of.equals(TURF);
                    if (soil ? r.roll(id, p.getZ(), 17) < 0.1 + r.green * 0.2 : damp > 0.72) on.put(p.above(), soil ? "short_grass|rain_reeds|short_grass|mercy_blossom" : "dew_moss_carpet");
                }
                if (!full || of.equals(TURF) || of.equals(EARTH) || of.contains("log") || p.getY() <= now(p.getX(), p.getZ()) + 1) continue;
                // Ivy comes down from the top in runs.
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    if (solid(out, p.above()) || AbyssMap.noise(r.hash + 16 + d.ordinal(), (p.getX() + p.getZ()) / 2.4, 3) + r.green * 0.35 < 0.72) continue;
                    for (int down = 0, long_ = 1 + (int) (r.roll(id, p.getZ() * 4 + d.ordinal(), 18) * (2 + r.green * 6)); down < long_; down++) {
                        BlockPos wall = p.below(down), at = wall.relative(d);
                        String what = out.get(wall);
                        if (what == null || !solid(out, wall) || what.contains("slab") || what.contains("stairs") || what.contains("wall") || out.containsKey(at) || at.getY() <= now(at.getX(), at.getZ())) break;
                        on.putIfAbsent(at, "vine[" + d.getOpposite().getName() + "=true]");
                    }
                }
                if (!solid(out, p.above()) && r.roll(id, p.getZ(), 19) < (r.green - 0.45) * 0.16) on.put(p.above(), LEAF);
            }
            on.forEach(out::putIfAbsent);
        }

        private void tree(Map<BlockPos, String> out, int x, int y, int z, int n) {
            int high = 5 + (int) (r.roll(n, 10, 7) * 5);
            double leanX = (r.roll(n, 11, 7) - 0.5) * 0.5, leanZ = (r.roll(n, 12, 7) - 0.5) * 0.5, wide = 2.4 + 1.8 * r.roll(n, 13, 7);
            // Roots first, over stones and down the faces of walls to the ground.
            for (int root = 0, all = 4 + (int) (r.roll(n, 14, 7) * 3); root < all; root++) {
                double a = (root + r.roll(n, 20 + root, 7) * 0.8) / all * Math.PI * 2, px = x + 0.5, pz = z + 0.5;
                int last = y + 1, long_ = 2 + (int) (r.roll(n, 30 + root, 7) * 4);
                int bx = x, bz = z;
                for (int step = 0; step < long_; step++) {
                    a += (r.roll(n * 40 + root, step, 20) - 0.5) * 0.9;
                    px += Math.cos(a);
                    pz += Math.sin(a);
                    int cx = (int) Math.floor(px), cz = (int) Math.floor(pz), t = top(out, cx, cz);
                    if (cx == bx && cz == bz || t < -50) continue;
                    if (cx != bx && cz != bz) {
                        // Round a corner by way of the one between, or it's only so many ends of logs.
                        int mid = top(out, cx, bz);
                        if (mid < -50 || mid > last || last - mid > 2) break;
                        out.put(new BlockPos(cx, mid + 1 < last ? last - 1 : mid + 1, bz), LOG + "[axis=x]");
                    }
                    bx = cx;
                    bz = cz;
                    // It lies along what's there or goes down over it, and never up again.
                    if (t + 1 > last) break;
                    // Lower down the further it goes, and at last under the ground.
                    int at = step < long_ - 1 ? t + 1 : t;
                    if (last - at > 1 || y + 1 - at > 2) break;
                    // Down a step it's bark that shows, and not the end of a log.
                    if (at < last && at > t) out.put(new BlockPos(cx, last, cz), LOG + "[axis=y]");
                    out.put(new BlockPos(cx, at, cz), at < last && at > t ? LOG + "[axis=y]" : LOG + (Math.abs(Math.cos(a)) > 0.7 ? "[axis=x]" : "[axis=z]"));
                    last = at;
                }
            }
            for (int up = 0; up <= high; up++) {
                int cx = x + (int) Math.round(leanX * up), cz = z + (int) Math.round(leanZ * up);
                out.put(new BlockPos(cx, y + 1 + up, cz), LOG + "[axis=y]");
                // Where it leans it goes over one way and then the other, and stays in one piece.
                if (up > 0) {
                    int wasX = x + (int) Math.round(leanX * (up - 1)), wasZ = z + (int) Math.round(leanZ * (up - 1));
                    if (wasX != cx && wasZ != cz) out.put(new BlockPos(cx, y + up, wasZ), LOG + "[axis=y]");
                    if (wasX != cx || wasZ != cz) out.put(new BlockPos(cx, y + up, cz), LOG + "[axis=y]");
                }
                if (up < 2 && high > 7) out.put(new BlockPos(cx + 1, y + 1 + up, cz), LOG + "[axis=y]");
            }
            int cx = x + (int) Math.round(leanX * high), cz = z + (int) Math.round(leanZ * high);
            for (int ball = 0; ball < 3; ball++) {
                double w = ball == 0 ? wide : wide * 0.65, mx = ball == 0 ? 0 : (r.roll(n, 40 + ball, 7) - 0.5) * wide * 2, mz = ball == 0 ? 0 : (r.roll(n, 44 + ball, 7) - 0.5) * wide * 2;
                int my = y + 2 + high - ball;
                for (int dx = -6; dx <= 6; dx++) for (int dy = -4; dy <= 4; dy++) for (int dz = -6; dz <= 6; dz++) {
                    double d = Math.sqrt((dx - mx) * (dx - mx) + dy * dy * 2.2 + (dz - mz) * (dz - mz)) + (r.roll(dx * 13 + dy, dz, 21) - 0.5) * 0.9;
                    BlockPos p = new BlockPos(cx + dx, my + dy, cz + dz);
                    if (d < w && !solid(out, p)) out.put(p, LEAF);
                }
            }
        }

        /** Snow on everything flat, and ice run down one side of the walls and stood there. */
        private void frozen(Map<BlockPos, String> out) {
            Map<BlockPos, String> on = new LinkedHashMap<>();
            Direction wind = Direction.from2DDataValue((int) (r.roll(54) * 4));
            for (BlockPos p : List.copyOf(out.keySet())) {
                if (!solid(out, p) || p.getY() < now(p.getX(), p.getZ())) continue;
                String of = out.get(p);
                boolean full = !of.contains("slab") && !of.contains("stairs") && !of.contains("wall") && !of.contains("ice");
                if (!full) continue;
                double deep = AbyssMap.noise(r.hash + 15, p.getX() / 3.0, p.getZ() / 3.0);
                if (!solid(out, p.above()) && !out.containsKey(p.above()) && !of.equals(TURF) && deep > 0.35) on.put(p.above(), "snow[layers=" + (1 + (int) ((deep - 0.35) * 5)) + "]");
                BlockPos at = p.relative(wind);
                if (of.startsWith("@") || solid(out, at) || at.getY() <= now(at.getX(), at.getZ()) || !land(at.getX(), at.getZ())) continue;
                double run = AbyssMap.noise(r.hash + 17, (p.getX() + p.getZ()) / 1.8, 5) * (0.5 + r.green) * 7;
                if (p.getY() - now(at.getX(), at.getZ()) < run) on.put(at, "packed_ice|ice|packed_ice");
            }
            on.forEach(out::putIfAbsent);
        }
    }
}
