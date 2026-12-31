package darktorch.abyss;

import static darktorch.abyss.AbyssMap.noise;

import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.OldKingdom.Piece;
import darktorch.abyss.Past.Track;
import darktorch.abyss.Past.What;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The drowned kingdom's roads, bridges, river and walls, and the few things of its that never fell in on themselves: wells, lanterns, and the posts the water was marked on. */
final class KingdomStones {
    private KingdomStones() {}

    private static final class Stone {
        static final BlockState[] WORN = Kit.states("mercystone_bricks|polished_mercystone|mossy_mercystone_bricks|mercystone_bricks|mercystone"), CROWN = Kit.states("polished_palace_marble|palace_marble|polished_palace_marble|polished_mercystone"), KERB = Kit.states("palace_marble|polished_mercystone|mossy_mercystone_bricks"),
                BRICK = Kit.states("mercystone_bricks|mercystone_bricks|mossy_mercystone_bricks"), PEBBLE = Kit.states("mercystone|polished_mercystone|dark_loam|mercystone|mossy_mercystone_bricks"), SOIL = Kit.states("dark_loam"),
                POST = Kit.states("palace_marble_pillar"), CUT = Kit.states("chiseled_palace_marble"), BLANK = Kit.states("polished_palace_marble"), SLAB = Kit.states("palace_marble_slab"), LAMP = Kit.states("dew_lantern"), HEAP = Kit.states("mercystone_bricks|mercystone|mossy_mercystone_bricks|mercystone_brick_slab");
        static final BlockState WATER = Blocks.WATER.defaultBlockState(), FALLS = WATER.setValue(LiquidBlock.LEVEL, 8), AIR = Blocks.AIR.defaultBlockState(), ICE = Blocks.ICE.defaultBlockState();
    }

    static void pave(AbyssGenerator.Builder b, Island i) {
        Piece p = OldKingdom.of(i);
        if (p == OldKingdom.NOTHING || !b.near(i, 9)) return;
        boolean ice = i.country() == Countries.CHESED_ICE;
        java.util.List<Spots.Spot> spots = Spots.of(i);
        for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
            double cx = x + 0.5, cz = z + 0.5;
            double far = i.r() * 1.3 + 10;
            if ((cx - i.x()) * (cx - i.x()) + (cz - i.z()) * (cz - i.z()) > far * far) continue;
            boolean taken = p.keep() > 0 && AbyssMap.hypot(cx - i.x(), cz - i.z()) < p.keep();
            for (Spots.Spot s : spots) taken |= s.to(cx, cz) < s.level();
            taken |= AbyssSites.pooled(i, x, z);
            if (taken) continue;
            double river = 999, road = 999;
            Track water = null, way = null;
            for (Track l : p.lines()) {
                double a = Math.abs(l.off(cx, cz));
                if (l.line.what() == What.RIVER && a < river) {
                    river = a;
                    water = l;
                } else if (l.line.what() != What.WALL && l.line.what() != What.RIVER && a - OldKingdom.half(l.line.what()) < road) {
                    road = a - OldKingdom.half(l.line.what());
                    way = l;
                }
            }
            boolean square = false, wall = false;
            for (Past.Town t : p.towns()) square |= Past.square(t, cx, cz, 0);
            for (Track l : p.lines()) wall |= l.line.what() == What.WALL && Math.abs(l.off(cx, cz)) <= 5;
            boolean ploughed = p.fields() && i.kind() != AbyssMap.Kind.ICE && road > 1 && river > 15 && p.past().field(p.sheet(), cx, cz) == 1 && noise(i.hash() + 91, x / 5.0, z / 5.0) > 0.3;
            if (!ploughed && !square && !wall && river >= Past.BED && road >= 1) continue;
            int[] c = AbyssMap.column(i, cx, cz);
            double roll = b.hash(x, 0, z, 620);
            if (c != null && ploughed) b.put(x, c[0], z, Stone.SOIL[0]);
            if (water != null && river < Past.BED) river(b, i, p, water, c, x, z, river, ice, roll, spots);
            if (way != null && road < 0) way(b, i, p, way, c, x, z, road + OldKingdom.half(way.line.what()), river, roll);
            if (c == null) continue;
            for (Past.Town t : p.towns()) if (road >= 0 && Past.square(t, cx, cz, 0) && noise(t.hash() + 7, x / 5.0, z / 5.0) > 0.36) b.put(x, c[0], z, pick((x + z) % 4 == 0 ? Stone.CROWN : Stone.WORN, roll));
            for (Track l : p.lines()) if (l.line.what() == What.WALL && road > 4) wall(b, p, l, c, x, z, l.off(cx, cz), roll);
        }
        for (Past.Lot l : p.lots()) switch (l.build()) {
            case WELL -> well(b, i, l);
            case LANTERN -> lantern(b, i, l);
            case POST -> post(b, i, p, l);
            case TANK -> under(b, i, l, 5, 5);
            case HALL -> under(b, i, l, l.turn() % 2 == 0 ? 8 : 4, l.turn() % 2 == 0 ? 4 : 8);
            default -> {}
        }
    }

    /** How far below a place the same river goes on, on another island, or 0. */
    private static int fall(AbyssMap map, Island i, long x, int y, long z) {
        int top = -9999;
        boolean lands = false;
        for (Island o : map.islands(i.slab(), x, z, x, z, y - 70, y)) {
            int[] c = o == i ? null : AbyssMap.column(o, x + 0.5, z + 0.5);
            if (c == null || c[0] >= y || c[0] <= top) continue;
            top = c[0];
            lands = false;
            for (Track t : OldKingdom.of(o).lines()) lands |= t.line.what() == What.RIVER && Math.abs(t.off(x + 0.5, z + 0.5)) < Past.BED;
        }
        return lands && y - top < 70 ? y - top : 0;
    }

    private static void river(AbyssGenerator.Builder b, Island i, Piece p, Track l, int[] c, long x, long z, double a, boolean ice, double roll, java.util.List<Spots.Spot> spots) {
        if (c == null) {
            // Over the edge it goes, as far as the next land under it.
            if (a > 1.6) return;
            int[] from = null;
            int out = 1;
            for (; out <= 4 && from == null; out++) from = AbyssMap.column(i, x + 0.5, z + 0.5 - out);
            if (from == null) return;
            if (ice) {
                for (int y = from[0], n = 0; n < 5 + roll * 12; y--, n++) if (b.get(x, y, z).isAir()) b.put(x, y, z, Blocks.PACKED_ICE.defaultBlockState());
                return;
            }
            // Only down into more of the same river, and only with water all the way out from the edge it comes over.
            int y = from[0], n = 0;
            for (int d = out - 2; d >= 0; d--) {
                n = fall(b.map, i, x, y, z - d);
                if (n < 3) return;
            }
            for (int d = 0; d < n && b.get(x, y - d, z).isAir(); d++) b.put(x, y - d, z, d == 0 ? Stone.WATER : Stone.FALLS);
            return;
        }
        b.put(x, c[0], z, pick(Stone.PEBBLE, roll));
        if (a >= 3.2) return;
        // Still pools, held in on every side.
        long at = OldKingdom.run(l, x, z), step = OldKingdom.pool(l, at);
        int level = OldKingdom.bed(i, l, step) + 1;
        if (at == OldKingdom.head(l, step) || c[0] != level - 1) return;
        for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int[] n = AbyssMap.column(i, x + d[0] + 0.5, z + d[1] + 0.5);
            // Where the next column is neither bank nor more of the pool there's a stone, so that it stays when somebody digs beside it.
            long next = OldKingdom.run(l, x + d[0], z + d[1]);
            boolean more = n != null && n[0] == level - 1 && next > OldKingdom.head(l, step) && next < OldKingdom.head(l, step + 1) && Math.abs(l.off(x + d[0] + 0.5, z + d[1] + 0.5)) < 3.2;
            for (Spots.Spot s : spots) more &= s.to(x + d[0] + 0.5, z + d[1] + 0.5) >= s.level();
            if (n == null || n[0] < level && !more || n[1] >= level || AbyssSites.pooled(i, x + d[0], z + d[1])) {
                b.put(x, level, z, pick(Stone.KERB, roll));
                return;
            }
        }
        b.put(x, level, z, ice ? Stone.ICE : Stone.WATER);
    }

    /** Paving, a bridge where the river is, and where the land stops the road goes on a little without it. */
    private static void way(AbyssGenerator.Builder b, Island i, Piece p, Track l, int[] c, long x, long z, double a, double river, double roll) {
        What w = l.line.what();
        long of = l.line.k() * 31 + l.line.j() * 7 + (l.line.town() == null ? 0 : l.line.town().hash());
        double kept = noise(of + 2, x / 11.0, z / 11.0) * 0.7 + noise(of + 3, x / 3.0, z / 3.0) * 0.3;
        double half = OldKingdom.half(w);
        if (river < Past.BED + 1.5) {
            crossing(b, i, p, l, c, x, z, a, river, roll);
            return;
        }
        BlockState[] stone = a < 0.8 && w == What.ROAD ? Stone.CROWN : a > half - 1 && w != What.WAY ? Stone.KERB : Stone.WORN;
        if (c == null) {
            if (w == What.WAY || i.country() == Countries.CHESED_MEADOW) return;
            // Out over the edge as far as it would hold: furthest in the middle.
            double[] f = l.foot(x + 0.5, z + 0.5, l.off(x + 0.5, z + 0.5));
            int most = w == What.ROAD ? 9 : 5, far = 99, y = 0, way = 0;
            for (int d = 1; d <= most && far == 99; d++) for (int e = -1; e <= 1; e += 2) {
                int[] n = AbyssMap.column(i, x + 0.5 + f[2] * d * e, z + 0.5 + f[3] * d * e);
                if (n != null) {
                    far = d;
                    y = n[0];
                    way = e;
                }
            }
            if (far > most - a * 1.3 - noise(of + 4, Math.round(l.off(x + 0.5, z + 0.5)) / 1.7, way * 3.5) * 4 || !b.get(x, y, z).isAir()) return;
            b.put(x, y, z, pick(stone, roll));
            if (far < most * 0.6) b.put(x, y - 1, z, pick(Stone.BRICK, roll));
            if (far < 3) b.put(x, y - 2, z, pick(Stone.BRICK, roll * 3 % 1));
            return;
        }
        if (w == What.WAY) {
            // Ruts, and grass between them.
            if (i.kind() == AbyssMap.Kind.ICE) {
                if (a > 0.7 && kept > 0.5 && roll < 0.4) b.put(x, c[0], z, pick(Stone.PEBBLE, roll * 2.5));
                return;
            }
            if (a > 0.7 && kept > 0.4) b.put(x, c[0], z, roll < 0.75 ? Stone.SOIL[0] : pick(Stone.PEBBLE, roll));
            return;
        }
        // In the meadow it was only ever a cart road, with a stone put down where it was softest.
        if (i.country() == Countries.CHESED_MEADOW && w == What.ROAD) {
            if (a > 0.9 && a < 2.7 && kept > 0.36 && (i.kind() != AbyssMap.Kind.ICE || roll > 0.7)) b.put(x, c[0], z, roll < 0.8 ? Stone.SOIL[0] : pick(Stone.PEBBLE, roll));
            return;
        }
        // Over the ice there's only a stone of it showing here and there.
        if (i.country() == Countries.CHESED_ICE) kept -= 0.3;
        boolean kerb = stone == Stone.KERB;
        // What was cut off clean at the edge of the land was sound paving when it went.
        double[] f = l.foot(x + 0.5, z + 0.5, l.off(x + 0.5, z + 0.5));
        if (w == What.ROAD && i.country() == Countries.CHESED_KINGS_LAND) for (int e = -5; e <= 5; e += 10) if (AbyssMap.column(i, x + 0.5 + f[2] * e, z + 0.5 + f[3] * e) == null) kept += 0.2;
        if (kept > 0.44 || kept > 0.34 && roll < 0.55 || kerb && kept > 0.26 && roll < 0.7) b.put(x, c[0], z, pick(stone, b.hash(x, 1, z, 621)));
    }

    /** At the bottom of the country stones to step on; higher up a bridge, wider the later it was. All of them have a piece out by now. */
    private static void crossing(AbyssGenerator.Builder b, Island i, Piece p, Track l, int[] c, long x, long z, double a, double river, double roll) {
        int age = Past.age(p.sheet());
        if (l.line.what() != What.ROAD || age == 0) {
            if (c != null && river < 6 && a < 1.2 && Math.floorMod(l.line.what() == What.ROAD ? x : z, 3L) != 0) for (int up = 1; up <= 2; up++) if (up == 1 || river < 3.2) b.put(x, c[0] + up, z, pick(Stone.KERB, roll));
            return;
        }
        double wide = age < 3 ? 2.2 : Past.ROAD;
        if (a > wide) return;
        // Level from bank to bank, a step up over the middle.
        double side = p.past().toRiver(p.sheet(), x + 0.5, z + 0.5);
        int y = -9999;
        long h = AbyssMap.mix(i.world(), l.line.j(), p.past().riverNear(p.sheet(), x), p.sheet());
        // Ragged from side to side of it, and never along it, or stones would be left hanging in the gap.
        double out = (AbyssMap.unit(h, 3) - 0.5) * 8, gap = 1.2 + 2.4 * AbyssMap.unit(h, 4) + (noise(h, z / 1.7, 0.5) - 0.5) * 2.5;
        boolean lost = false;
        for (int e = -1; e <= 1; e += 2) {
            double at = x + 0.5 + (e * (Past.BED + 4) - side);
            int[] n = AbyssMap.column(i, at, p.past().road(l.line.j(), p.sheet(), at));
            // The bank has to come as far as the end of it.
            double near = x + 0.5 + (e * (Past.BED + 1) - side);
            if (n != null && AbyssMap.column(i, near, z + 0.5) == null) n = null;
            // Nor can they be at two heights.
            if (n != null && y != -9999 && Math.abs(y - n[0]) > 3) n = null;
            if (n != null) y = Math.max(y, n[0]);
            // Where the far bank went, so did that half of the bridge.
            else lost |= side * e > Math.min(out * e, -1 + noise(h + 2, z / 1.4, 0.5) * 3);
        }
        if (y == -9999) return;
        y += river < 4 ? 2 : river < 7 ? 1 : 0;
        boolean gone = lost || Math.abs(side - out) < gap, rail = a > wide - 1;
        if (!gone) {
            b.put(x, y, z, pick(rail ? Stone.KERB : a < 0.8 ? Stone.CROWN : Stone.WORN, roll));
            b.put(x, y - 1, z, pick(Stone.BRICK, roll));
            if (rail && noise(h + 1, x / 3.0, z / 3.0) > 0.42) b.put(x, y + 1, z, pick(Stone.BRICK, roll));
        } else if (c != null && roll < 0.45) b.put(x, c[0] + 1, z, pick(Stone.HEAP, roll * 2 % 1));
        // Its piers, and those of the bridge that was there before it.
        if (c != null && Math.abs(river - 4.6) < 0.8) for (int d = y - 2; d > c[0]; d--) b.put(x, d, z, pick(Stone.BRICK, roll * (d & 3) % 1));
    }

    /** The posts at the road's ends go up last, on whatever the ground is by then: a house by the road brings its own earth. */
    static void posts(AbyssGenerator.Builder b, Island i) {
        Piece p = OldKingdom.of(i);
        if (p == OldKingdom.NOTHING || !b.near(i, 9)) return;
        for (Track l : p.lines()) if (l.line.what() == What.ROAD) for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
            double off = l.off(x + 0.5, z + 0.5);
            if (Math.abs(off) < Past.ROAD || Math.abs(off) > Past.ROAD + 0.95 || Math.abs(p.past().toRiver(p.sheet(), x + 0.5, z + 0.5)) < Past.BED + 2) continue;
            if (p.keep() > 0 && AbyssMap.hypot(x + 0.5 - i.x(), z + 0.5 - i.z()) < p.keep()) continue;
            boolean taken = false;
            for (Spots.Spot s : Spots.of(i)) taken |= s.to(x + 0.5, z + 0.5) < s.level();
            int[] c = AbyssMap.column(i, x + 0.5, z + 0.5);
            if (c != null && !taken) posts(b, i, l, off, c[0], x, z);
        }
    }

    /** A pair of posts wherever the road was cut, so that its end can be seen from the next piece of it. */
    private static void posts(AbyssGenerator.Builder b, Island i, Track l, double off, int ground, long x, long z) {
        double[] f = l.foot(x + 0.5, z + 0.5, off);
        for (int e = -1; e <= 1; e += 2) {
            // The one column where the land ends three steps on, in the row just outside the kerb.
            if (AbyssMap.column(i, x + 0.5 + f[2] * e * 3, z + 0.5 + f[3] * e * 3) != null || AbyssMap.column(i, x + 0.5 + f[2] * e * 2, z + 0.5 + f[3] * e * 2) == null) continue;
            // Only where it's really cut: not where the next island carries it on at much the same height.
            for (Island o : b.map.islands(i.slab(), x - 14, z - 14, x + 14, z + 14, ground - 9, ground + 9)) if (o != i) for (int d = 4; d <= 13; d += 3) {
                int[] n = AbyssMap.column(o, x + 0.5 + f[2] * e * d, z + 0.5 + f[3] * e * d);
                if (n != null && Math.abs(n[0] - ground) < 9) return;
            }
            // Of most pairs only one is whole.
            long h = AbyssMap.mix(i.hash(), l.line.j(), e, 632);
            boolean broken = AbyssMap.unit(h, 0) < 0.7 && off > 0 == AbyssMap.unit(h, 1) < 0.5;
            boolean plain = i.country() == Countries.CHESED_MEADOW;
            int high = plain ? broken ? 1 : 3 : broken ? 1 + (int) (AbyssMap.unit(h, 2) * 4) : 7 + (int) (b.hash(x, 5, z, 622) * 2);
            int foot = ground;
            while (foot > ground - 12 && !b.get(x, foot, z).isSolid()) foot--;
            if (foot == ground - 12) return;
            for (int y = foot + 1; y <= ground + high; y++) b.put(x, y, z, plain || y < ground + 2 ? pick(plain ? Stone.HEAP : Stone.KERB, b.hash(x, y, z, 633)) : Stone.POST[0]);
            if (!broken && !plain) b.put(x, ground + high + 1, z, Stone.SLAB[0]);
            return;
        }
    }

    /** What kept the river out. It's up in lengths, and between those there's only the foot of it. */
    private static void wall(AbyssGenerator.Builder b, Piece p, Track l, int[] c, long x, long z, double off, double roll) {
        double a = Math.abs(off);
        if (a > 5) return;
        long h = l.line.town().hash() + 60;
        int full = 7 + Math.min(3, l.line.town().stage());
        double up = noise(h, z / 13.0, 0.5) + (noise(h + 1, x / 2.0, z / 2.0) - 0.5) * 0.12;
        int high = up > 0.5 ? full - (int) (noise(h + 2, z / 2.0, 3.5) * 3) : up > 0.44 ? 4 : up > 0.2 ? 1 : 0;
        if (a <= Past.WALL) {
            for (int y = 0; y <= high; y++) b.put(x, c[0] + y, z, pick(y == 3 ? Stone.KERB : Stone.BRICK, b.hash(x, y, z, 623)));
        } else if (off > 0 && high < 5 && up > 0.2) {
            // It came down into the town, the way the water pushed it.
            int heap = (int) (2.6 - (a - Past.WALL) * 0.7 + (roll - 0.5) * 1.6);
            for (int y = 1; y <= heap; y++) b.put(x, c[0] + y, z, pick(Stone.HEAP, y < heap ? 0.1 : b.hash(x, y, z, 624)));
        }
    }

    /** The well goes through the land, and its foot hangs out underneath: over the tank of the town that was there before. */
    private static void well(AbyssGenerator.Builder b, Island i, Past.Lot l) {
        long mx = (long) l.x(), mz = (long) l.z();
        int[] mid = AbyssMap.column(i, mx + 0.5, mz + 0.5);
        if (mid == null || AbyssSites.pooled(i, mx, mz)) return;
        for (Spots.Spot s : Spots.of(i)) if (s.to(mx + 0.5, mz + 0.5) < s.level() + 3) return;
        int low = mid[1] - 6 - (int) (AbyssMap.unit(l.hash(), 3) * 4);
        for (long x = Math.max(b.vx, mx - 2); x <= Math.min(b.vx + 15, mx + 2); x++) for (long z = Math.max(b.vz, mz - 2); z <= Math.min(b.vz + 15, mz + 2); z++) {
            long dx = Math.abs(x - mx), dz = Math.abs(z - mz);
            if (dx == 2 && dz == 2) {
                // Two of the four posts that held its roof.
                if (AbyssMap.column(i, x + 0.5, z + 0.5) != null && (x < mx) == (AbyssMap.unit(l.hash(), 4) < 0.5)) for (int y = AbyssMap.column(i, x + 0.5, z + 0.5)[0] + 1; y <= mid[0] + 8; y++) b.put(x, y, z, Stone.POST[0]);
                continue;
            }
            boolean in = dx < 2 && dz < 2;
            for (int y = low; y <= mid[0] + 1; y++) {
                if (in) {
                    if (!b.get(x, y, z).isAir()) b.put(x, y, z, Stone.AIR);
                } else if (y > low + b.hash(x, 7, z, 625) * 4) b.put(x, y, z, pick(y > mid[0] ? Stone.KERB : Stone.BRICK, b.hash(x, y, z, 626)));
            }
            if (in) for (int y = mid[0] + 2; y < mid[0] + 5; y++) if (!b.get(x, y, z).isAir()) b.put(x, y, z, Stone.AIR);
        }
    }

    private static boolean pooled(Island i, long x, long z) {
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) if (AbyssSites.pooled(i, x + dx, z + dz)) return true;
        return false;
    }

    /** The King lit the turnings of the road, for whoever was on it. One in six still is; and a good many lie along it. */
    private static void lantern(AbyssGenerator.Builder b, Island i, Past.Lot l) {
        long x = (long) l.x(), z = (long) l.z();
        int[] c = AbyssMap.column(i, x + 0.5, z + 0.5);
        if (c == null || pooled(i, x, z)) return;
        double how = AbyssMap.unit(l.hash(), 3);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if (AbyssMap.column(i, x + dx + 0.5, z + dz + 0.5) != null) for (int y = -1; y <= 1; y++) b.put(x + dx, c[0] + y, z + dz, pick(Stone.KERB, b.hash(x + dx, y, z + dz, 627)));
        if (how < 0.6) {
            for (int y = 2; y <= 12; y++) b.put(x, c[0] + y, z, Stone.POST[0]);
            b.put(x, c[0] + 13, z, Stone.BLANK[0]);
            b.put(x, c[0] + 14, z, how < 0.17 ? Stone.LAMP[0] : Stone.SLAB[0]);
            return;
        }
        BlockState flat = Stone.POST[0].setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.X);
        int way = how < 0.8 ? 1 : -1, y = c[0];
        for (int d = 2; d <= 12; d++) {
            int[] n = AbyssMap.column(i, x + d * way + 0.5, z + 0.5);
            if (n == null || Math.abs(n[0] - y) > 1) return;
            y = n[0];
            if (d % 5 != 0) b.put(x + d * way, y + 1, z, d == 12 ? Stone.BLANK[0] : flat);
        }
    }

    /** What was dug deep enough comes out underneath: the bowl of a tank, or the vault under a hall. It's what a town looks like from below. */
    private static void under(AbyssGenerator.Builder b, Island i, Past.Lot l, int u, int v) {
        long mx = (long) l.x(), mz = (long) l.z();
        int[] mid = AbyssMap.column(i, mx + 0.5, mz + 0.5);
        if (mid == null || mid[0] - mid[1] > 26) return;
        boolean bowl = u == v;
        for (long x = Math.max(b.vx, mx - u); x <= Math.min(b.vx + 15, mx + u); x++) for (long z = Math.max(b.vz, mz - v); z <= Math.min(b.vz + 15, mz + v); z++) {
            int[] c = AbyssMap.column(i, x + 0.5, z + 0.5);
            if (c == null) continue;
            double out = bowl ? AbyssMap.hypot(x - mx, z - mz) / (u + 0.6) : Math.max(Math.abs(x - mx) / (u + 0.5), Math.abs(z - mz) / (v + 0.5));
            // Where the underside slopes away from it, it goes up to meet it, or isn't there.
            if (out > 1 || c[1] > mid[1] + 9) continue;
            int deep = bowl ? (int) (6 * Math.sqrt(1 - out * out)) : 4;
            // Some of it has come away.
            deep -= (int) (noise(l.hash() + 3, Math.floorDiv(x, 2) / 1.6, Math.floorDiv(z, 2) / 1.6) * 9 - 4.6 > 0 ? noise(l.hash() + 3, Math.floorDiv(x, 2) / 1.6, Math.floorDiv(z, 2) / 1.6) * 9 - 4.6 : 0);
            for (int y = c[1] - 1; y >= mid[1] - deep; y--) b.put(x, y, z, pick(!bowl && Math.floorMod(x - mx + z - mz, 4L) == 0 ? Stone.KERB : Stone.BRICK, b.hash(x, y, z, 629)));
        }
    }

    /** They set a pale stone in it every time they had to raise the bridge: one at the bottom of the country, and five at the top. */
    private static void post(AbyssGenerator.Builder b, Island i, Piece p, Past.Lot l) {
        long x = (long) l.x(), z = (long) l.z();
        int[] c = AbyssMap.column(i, x + 0.5, z + 0.5);
        if (c == null || pooled(i, x, z)) return;
        int cuts = Past.age(p.sheet()) + 1, high = 3 + cuts * 3;
        for (int y = 1; y <= high; y++) for (int dx = 0; dx < 2; dx++) b.put(x + dx, c[0] + y, z, y > 3 && y % 3 == 1 ? Stone.BLANK[0] : pick(Stone.WORN, b.hash(x + dx, y, z, 630)));
        // The later stones are smaller than the first, and the last was never finished.
        b.put(x, c[0] + high + 1, z, Stone.HEAP[3]);
        for (int dx = -1; dx <= 2; dx++) for (int dz = -1; dz <= 1; dz++) if (b.hash(x + dx, 1, z + dz, 628) < 0.75 && (dz != 0 || dx < 0 || dx > 1)) {
            int[] g = AbyssMap.column(i, x + dx + 0.5, z + dz + 0.5);
            if (g != null && Math.abs(g[0] - c[0]) < 2) b.put(x + dx, g[0] + 1, z + dz, pick(Stone.HEAP, b.hash(x + dx, 1, z + dz, 631)));
        }
    }

    private static BlockState pick(BlockState[] of, double roll) {
        return of[(int) (roll * of.length) % of.length];
    }
}
