package darktorch.abyss;

import static darktorch.abyss.AbyssMap.hypot;
import static darktorch.abyss.AbyssMap.noise;
import static darktorch.abyss.AbyssMap.unit;
import static darktorch.abyss.AbyssSites.block;

import darktorch.abyss.AbyssGenerator.Builder;
import darktorch.abyss.Kingdom.Altar;
import darktorch.abyss.Kingdom.Ground;
import darktorch.abyss.Kingdom.Quarter;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Builds Malkuth: its ground, caves and rivers, the roots that reach it, and what stands on it. See {@link Kingdom} for where it all is. */
final class KingdomLand {
    private KingdomLand() {}

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final int LEVEL = Kingdom.LEVEL, BED = Kingdom.BED;

    static void build(Builder b) {
        int[] tops = new int[256];
        ground(b, tops);
        Altar here = b.map.kingdom.altar(b.vx + 8, b.vz + 8);
        for (Kingdom.Pit p : b.map.kingdom.pits(here)) if (touches(b, p.x(), p.z(), p.half() + 30)) KingdomPits.build(b, p, tops);
        roots(b);
        for (Hearts.Heart h : b.map.hearts.touching(b.vx - 140, b.vz - 140, b.vx + 156, b.vz + 156)) hearth(b, b.map.kingdom.hearth(h));
        KingdomPits.bridges(b, here);
        for (Altar a : new Altar[] {here}) if (touches(b, a.x(), a.z(), Kingdom.PAVED + 2)) altar(b, a);
        for (Kingdom.Site s : b.map.kingdom.sites(b.vx - 44, b.vz - 44, b.vx + 60, b.vz + 60)) {
            if (!touches(b, s.x(), s.z(), s.r() + 6)) continue;
            Plot p = new Plot(b, s.x(), s.y(), s.z(), (int) (unit(s.hash(), 61) * 4), s.hash());
            if (s.find() >= 0) find(b, s);
            else if (s.kind() == Kingdom.Kind.TEMPLE) temple(p);
            else town(p);
        }
        for (Kingdom.Site s : b.map.kingdom.pieces(b.vx - 16, b.vz - 16, b.vx + 32, b.vz + 32)) if (touches(b, s.x(), s.z(), s.r() + 4)) find(b, s);
        Kingdom.Site city = b.map.kingdom.city(here);
        if (city != null && touches(b, city.x(), city.z(), Kingdom.CITY + 4)) city(new Plot(b, city.x(), city.y(), city.z(), (int) (unit(city.hash(), 61) * 4), city.hash()));
        growths(b, tops);
    }

    /** One of the small things or buildings of the four quarters, which are made as those of the floors with islands are. */
    private static void find(Builder b, Kingdom.Site s) {
        FindSites.build(new AbyssSites.Site(b, new AbyssMap.Island(AbyssMap.MALKUTH, s.x() + 0.5, s.y(), s.z() + 0.5, s.r(), 9, AbyssMap.Kind.FIND, false, s.hash(), Finds.ALL.get(s.find()).country(), AbyssMap.Form.PLAIN, s.find())));
    }

    static boolean touches(Builder b, double x, double z, double r) {
        return x + r >= b.vx && x - r <= b.vx + 16 && z + r >= b.vz && z - r <= b.vz + 16;
    }

    // ---- Ground ----

    private static void ground(Builder b, int[] tops) {
        BlockState stone = block("kingdomstone"), sealed = block("sealed_kingdomstone"), iron = block("kingdomstone_iron_ore"), gold = block("kingdomstone_gold_ore"), diamond = block("kingdomstone_diamond_ore"),
                black = block("black_earth"), sand = block("russet_sand"), russet = block("russet_rock"), mud = block("fen_mud"), moss = block("fen_moss"), turf = block("citrine_turf"), citrine = block("citrine_rock"), water = Blocks.WATER.defaultBlockState();
        long h = b.map.seed();
        for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) {
            long x = b.vx + lx, z = b.vz + lz;
            Ground g = b.map.kingdom.ground(x + 0.5, z + 0.5);
            int top = b.map.kingdom.top(x + 0.5, z + 0.5);
            boolean pitch = g.pitch() && top <= LEVEL + 1, open = noise(h + 431, x / 90.0, z / 90.0) > 0.62 && g.toRiver() > 20 && AbyssMap.hypot(g.altar().x() - x, g.altar().z() - z) > 70 && b.map.kingdom.sites(x - 50, z - 50, x + 50, z + 50).isEmpty() && b.map.kingdom.pieces(x - 14, z - 14, x + 14, z + 14).isEmpty() && b.map.kingdom.pits(g.altar()).stream().allMatch(q -> q.out(x, z) > 14);
            // The colours run into each other a little at the edges of the rivers and between one altar's land and the next.
            double soil = noise(h + 432, x / 9.0, z / 9.0), broad = noise(h + 433, x / 31.0, z / 31.0);
            int deep = switch (g.quarter()) { case BLACK -> 2 + (int) (soil * 3); case RUSSET -> top > LEVEL + 13 ? 0 : 2 + (int) (soil * 4); case FEN -> 3 + (int) (soil * 3); case HIGHLAND -> 1; };
            for (int y = BED - 3; y <= top; y++) {
                BlockState s;
                int down = top - y;
                if (y < BED) s = sealed;
                else if (down < deep) s = switch (g.quarter()) { case BLACK -> black; case RUSSET -> sand; case FEN -> down == 0 && broad > 0.4 ? moss : mud; case HIGHLAND -> broad > 0.18 ? turf : citrine; };
                else if (g.quarter() == Quarter.RUSSET && y > LEVEL - 8) s = russet;
                else if (g.quarter() == Quarter.HIGHLAND && y > LEVEL - 4) s = citrine;
                else {
                    double cave = noise(h + 441, (x + y * 1.7) / 19.0, (z - y * 0.6) / 19.0), other = noise(h + 442, (x - y * 0.8) / 17.0, (z + y * 1.9) / 17.0);
                    if (y > BED + 4 && Math.abs(cave - 0.5) < 0.085 && Math.abs(other - 0.5) < 0.1 && (down > 9 || open)) continue;
                    double vein = noise(h + 443, (x + y * 0.7) / 5.0, (z - y * 0.7) / 5.0), kind = noise(h + 444, (x - y * 0.5) / 5.0, (z + y * 0.8) / 5.0);
                    s = stone;
                    if (Math.abs(vein - 0.5) < 0.055 && Math.abs(kind - 0.5) < 0.1) s = iron;
                    else if (Math.abs(vein - 0.32) < 0.035 && Math.abs(kind - 0.5) < 0.1) s = gold;
                    else if (vein > 0.8 && Math.abs(kind - 0.45) < 0.08) s = diamond;
                }
                b.put(x, y, z, s);
            }
            // A cave that comes up under loose sand would be a cave with no roof.
            if (pitch) {
                for (int y = LEVEL; y <= top; y++) b.put(x, y, z, AIR);
                Direction runs = Math.abs(g.flowX()) > Math.abs(g.flowZ()) ? g.flowX() > 0 ? Direction.EAST : Direction.WEST : g.flowZ() > 0 ? Direction.SOUTH : Direction.NORTH;
                boolean burns = g.along() < Kingdom.BURNS && b.hash(x, 0, z, 21) < Math.pow(1 - g.along() / Kingdom.BURNS, 0.6) * 1.1;
                b.put(x, LEVEL - 1, z, block(burns ? "burning_pitch" : "pitch").setValue(HorizontalDirectionalBlock.FACING, runs));
                b.put(x, LEVEL - 2, z, stone);
                top = Integer.MIN_VALUE;
            } else if (top < LEVEL - 1 && g.toRiver() > 9) {
                for (int y = top + 1; y < LEVEL; y++) b.put(x, y, z, water);
                top = -LEVEL - top;
            }
            tops[lz * 16 + lx] = top;
        }
    }

    // ---- What grows ----

    private static void growths(Builder b, int[] tops) {
        long h = b.map.seed();
        for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) {
            long x = b.vx + lx, z = b.vz + lz;
            int top = tops[lz * 16 + lx];
            if (top < 0) {
                // Reeds stand in the shallows.
                int y = -LEVEL - top;
                if (top != Integer.MIN_VALUE && y == LEVEL - 2 && noise(h + 451, x / 6.0, z / 6.0) > 0.5 && b.hash(x, y, z, 31) < 0.6) {
                    b.put(x, LEVEL - 1, z, block("fen_mud"));
                    b.put(x, LEVEL, z, block("fen_reeds"));
                }
                continue;
            }
            if (!b.get(x, top + 1, z).isAir()) continue;
            BlockState on = b.get(x, top, z);
            double thick = noise(h + 452, x / 13.0, z / 13.0), roll = b.hash(x, 1, z, 32);
            if (on.is(AbyssBlocks.CITRINE_TURF.get())) {
                if (roll < 0.1 + thick * 0.5) b.put(x, top + 1, z, block("citrine_grass"));
            } else if (on.is(AbyssBlocks.RUSSET_SAND.get())) {
                if (roll < (thick - 0.45) * 0.3) b.put(x, top + 1, z, block("russet_bone_grass"));
            } else if (on.is(AbyssBlocks.BLACK_EARTH.get())) {
                if (roll < (thick - 0.4) * 0.35) b.put(x, top + 1, z, block(b.hash(x, 2, z, 32) < 0.7 ? "edom_thorn" : "edom_nettle"));
            } else if (on.is(AbyssBlocks.FEN_MOSS.get())) {
                if (roll < (thick - 0.35) * 0.4) b.put(x, top + 1, z, block("fen_reeds"));
            }
        }
        // One olive to a square of the fen at most, and a few on the black plains.
        for (long cx = Math.floorDiv(b.vx - 6, 13); cx <= Math.floorDiv(b.vx + 22, 13); cx++) for (long cz = Math.floorDiv(b.vz - 6, 13); cz <= Math.floorDiv(b.vz + 22, 13); cz++) {
            long t = AbyssMap.mix(h, cx, 0x4F6C697665L, cz);
            long x = cx * 13 + 2 + (long) (unit(t, 0) * 9), z = cz * 13 + 2 + (long) (unit(t, 1) * 9);
            Ground g = b.map.kingdom.ground(x + 0.5, z + 0.5);
            double some = g.quarter() == Quarter.FEN ? 0.34 : g.quarter() == Quarter.BLACK ? 0.05 : 0;
            if (unit(t, 2) > some * (0.4 + 1.2 * noise(h + 453, x / 60.0, z / 60.0)) || g.toRiver() < 9 || hypot(g.altar().x() - x, g.altar().z() - z) < 44) continue;
            int top = b.map.kingdom.top(x + 0.5, z + 0.5);
            if (top < LEVEL - 1 || !b.map.kingdom.sites(x - 40, z - 40, x + 40, z + 40).isEmpty() || !b.map.kingdom.pieces(x - 16, z - 16, x + 16, z + 16).isEmpty() || b.map.kingdom.pits(g.altar()).stream().anyMatch(q -> q.out(x, z) < 6)) continue;
            olive(b, x, top + 1, z, t);
        }
    }

    /** An old olive: a thick twisted bole that splits low into two or three limbs, each with a thin head of leaves or none. */
    static void olive(Builder b, long x, int y, long z, long h) {
        BlockState wood = block("olive_log"), leaves = block("olive_leaves");
        int bole = 2 + (int) (unit(h, 3) * 2), limbs = 2 + (int) (unit(h, 4) * 2);
        for (int k = -2; k < bole; k++) b.put(x, y + k, z, wood);
        long rx = x + (unit(h, 5) < 0.5 ? 1 : -1), rz = z + (unit(h, 6) < 0.5 ? 1 : -1);
        for (int k = -2; k <= 0; k++) {
            b.put(rx, y + k, z, wood);
            b.put(x, y + k - 1, rz, wood);
        }
        for (int l = 0; l < limbs; l++) {
            double a = (l + unit(h, 10 + l) * 0.7) / limbs * Math.PI * 2, px = x + 0.5, py = y + bole - 1, pz = z + 0.5;
            int len = 3 + (int) (unit(h, 20 + l) * 3);
            boolean bare = unit(h, 30 + l) < 0.35;
            for (int k = 1; k <= len; k++) {
                double nx = px + Math.cos(a), nz = pz + Math.sin(a);
                a += (unit(h, 40 + l * 8 + k) - 0.5) * 1.3;
                Direction.Axis lies = Math.abs(Math.floor(nx) - Math.floor(px)) > 0 ? Direction.Axis.X : Direction.Axis.Z;
                b.put((long) Math.floor(nx), (int) py, (long) Math.floor(nz), wood.setValue(RotatedPillarBlock.AXIS, lies));
                if (unit(h, 80 + l * 8 + k) < 0.65) b.put((long) Math.floor(nx), (int) (py += 1), (long) Math.floor(nz), wood);
                px = nx;
                pz = nz;
            }
            if (!bare) for (int dx = -2; dx <= 2; dx++) for (int dy = 0; dy <= 1; dy++) for (int dz = -2; dz <= 2; dz++) {
                long lx = (long) Math.floor(px) + dx, lz = (long) Math.floor(pz) + dz;
                int ly = (int) py + dy;
                if (dx * dx + dz * dz + dy * dy * 2 <= 4 && b.hash(lx, ly, lz, 33) < 0.72 && b.get(lx, ly, lz).isAir()) b.put(lx, ly, lz, leaves);
            }
        }
    }

    // ---- The last roots ----

    /** The strand that hangs in the shaft of a Well, and goes on down, thicker and thicker, to the ground of Malkuth. It can be climbed all the way. */
    static void roots(Builder b) {
        BlockState root = AbyssBlocks.PITCH_ROOT.get().defaultBlockState();
        BlockState bark = AbyssBlocks.VEILBARK.get().defaultBlockState();
        int top = Slabs.MAX_Y, end = b.slab == AbyssMap.MALKUTH ? LEVEL - 14 : Math.max(Slabs.MIN_Y, Slabs.downAt(b.slab) - 90);
        for (Hearts.Heart h : b.map.hearts.touching(b.vx - 140, b.vz - 140, b.vx + 156, b.vz + 156)) {
            double[] first = Kingdom.root(h, Slabs.exactDepth(b.slab, top)), last = Kingdom.root(h, Slabs.exactDepth(b.slab, end));
            double least = Math.min(first[0], last[0]) - 40, most = Math.max(first[0], last[0]) + 40, leastZ = Math.min(first[1], last[1]) - 40, mostZ = Math.max(first[1], last[1]) + 40;
            if (b.vx + 16 < least || b.vx > most || b.vz + 16 < leastZ || b.vz > mostZ) continue;
            for (int y = top; y >= end; y--) {
                double[] c = Kingdom.root(h, Slabs.exactDepth(b.slab, y));
                double flare = b.slab == AbyssMap.MALKUTH && y < LEVEL + 40 ? Math.pow((LEVEL + 40 - y) / 40.0, 2) * 9 : 0, r = c[2] + flare;
                if (!touches(b, c[0], c[1], r + 2)) continue;
                for (long x = Math.max(b.vx, (long) Math.floor(c[0] - r - 2)); x <= Math.min(b.vx + 15, (long) Math.ceil(c[0] + r + 2)); x++) for (long z = Math.max(b.vz, (long) Math.floor(c[1] - r - 2)); z <= Math.min(b.vz + 15, (long) Math.ceil(c[1] + r + 2)); z++) {
                    double dx = x + 0.5 - c[0], dz = z + 0.5 - c[1], a = Math.atan2(dz, dx);
                    double edge = c[2] + (c[2] > 3 ? Math.sin(a * 5 + y * 0.03) * 0.7 + Math.sin(a * 3 - y * 0.05) * 0.5 : 0) + flare * Math.max(0, Math.cos(a * 5 + 1));
                    double d = hypot(dx, dz);
                    if (d > edge) continue;
                    boolean pitch = b.slab == AbyssMap.MALKUTH && Slabs.fromSeam(b.slab, y) > 40 + b.hash(x, y, z, 51) * 40;
                    b.put(x, y, z, pitch ? root : bark);
                    // Light, as far as the dark: brackets of fungus in small steps up the root.
                    if (!pitch || d < edge - 1.5 || noise(b.map.seed() + 913, a * 2, y / 9.0) < 0.62 || b.hash(x, y, z, 52) > 0.16 * Math.clamp((Kingdom.DARK - 30 - y) / 110.0, 0, 1)) continue;
                    Direction side = Direction.getApproximateNearest(dx, 0, dz);
                    long tx = x + side.getStepX(), tz = z + side.getStepZ();
                    if (b.inside(tx, tz) && b.get(tx, y, tz).isAir()) b.put(tx, y, tz, AbyssBlocks.LAMP_FUNGUS.get().defaultBlockState().setValue(LampFungusBlock.FACING, side));
                }
            }
        }
    }

    /** Whoever comes down has to be able to find the way back up. A keepers' fire, on a round of their brick, with two old torches to dip in the pitch. */
    private static void hearth(Builder b, int[] at) {
        if (!touches(b, at[0], at[2], 6)) return;
        BlockState brick = block("fire_temple_brick"), step = block("fire_temple_brick_slab");
        for (int u = -4; u <= 4; u++) for (int v = -4; v <= 4; v++) {
            double d = hypot(u, v);
            if (d > 4.3) continue;
            long x = at[0] + u, z = at[2] + v;
            for (int up = 1; up <= 6; up++) b.put(x, at[1] + up, z, AIR);
            for (int down = 0; down < 5; down++) b.put(x, at[1] - down, z, brick);
            if (d <= 1.5) b.put(x, at[1] + 1, z, d == 0 ? brick : step);
        }
        b.put(at[0], at[1] + 2, at[2], block("fire_bowl"));
    }

    // ---- Building ----

    /** Places blocks round a middle, turned so many quarters. v grows towards the front, and up 0 is the ground's own top block. */
    private record Plot(Builder b, int x, int y, int z, int turn, long hash) {
        long wx(int u, int v) {
            return x + switch (turn & 3) { case 0 -> u; case 1 -> -v; case 2 -> -u; default -> v; };
        }

        long wz(int u, int v) {
            return z + switch (turn & 3) { case 0 -> v; case 1 -> u; case 2 -> -v; default -> -u; };
        }

        void set(int u, int up, int v, BlockState s) {
            long wx = wx(u, v), wz = wz(u, v);
            if (b.inside(wx, wz)) b.put(wx, y + up, wz, turned(s));
        }

        BlockState turned(BlockState s) {
            return s.rotate(Rotation.values()[turn & 3]);
        }

        double roll(int u, int up, int v, int salt) {
            return b.hash(wx(u, v), y + up, wz(u, v), salt);
        }

        /** Another plot whose middle is here, turned as well. */
        Plot at(int u, int up, int v, int more, int salt) {
            return new Plot(b, (int) wx(u, v), y + up, (int) wz(u, v), turn + more & 3, AbyssMap.mix(hash, u, salt, v));
        }

        void barrel(int u, int up, int v, String table) {
            b.put(wx(u, v), y + up, wz(u, v), Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP), "minecraft:barrel", t -> t.putString("LootTable", "darktorch:chests/" + table));
        }
    }

    static BlockState stairs(String id, Direction up, boolean over) {
        return block(id + "_stairs").setValue(StairBlock.FACING, up).setValue(StairBlock.HALF, over ? Half.TOP : Half.BOTTOM);
    }

    static BlockState slab(String id, boolean over) {
        return block(id + "_slab").setValue(SlabBlock.TYPE, over ? SlabType.TOP : SlabType.BOTTOM);
    }

    // ---- An altar, the empty throne, and the door ----

    private static void altar(Builder b, Altar a) {
        Plot p = new Plot(b, (int) Math.floor(a.x()), LEVEL, (int) Math.floor(a.z()), (int) (unit(a.hash(), 5) * 2), a.hash());
        BlockState flag = block("polished_kingdomstone"), brick = block("kingdomstone_bricks"), cracked = block("cracked_kingdomstone_bricks"), crown = block("chiseled_kingdomstone"), marble = block("clean_marble"), trim = block("clean_marble_trim");
        int out = (int) Kingdom.PAVED;
        for (int u = -out; u <= out; u++) for (int v = -out; v <= out; v++) {
            double d = hypot(u, v);
            if (d > out + 0.4) continue;
            long x = p.wx(u, v), z = p.wz(u, v);
            if (!b.inside(x, z)) continue;
            boolean pitch = b.get(x, LEVEL - 1, z).getBlock() instanceof PitchBlock;
            // Rings of paving round the altar, and four plain ways out to the rivers' heads.
            BlockState s = Math.abs(d - 21.5) < 0.6 || Math.abs(d - 10) < 0.6 ? crown : d > 14 && d < 19 ? p.roll(u, 0, v, 41) < 0.3 ? cracked : brick : p.roll(u, 0, v, 41) < 0.12 ? cracked : flag;
            if (!pitch) p.set(u, 0, v, s);
            for (int up = 1; up < 14; up++) p.set(u, up, v, AIR);
            // Three broad steps up.
            for (int k = 0; k < 3; k++) if (d <= 7.4 - k * 1.7) p.set(u, 1 + k, v, d > 6.4 - k * 1.7 ? brick : flag);
        }
        for (int u = -1; u <= 1; u++) {
            p.set(u, 4, 0, block("offering_stone"));
            p.set(u, 3, 0, block("offering_stone"));
        }
        // Where each river rises, a fire stands between its two banks.
        for (int k = 0; k < 4; k++) {
            double[] at = Kingdom.river(a, k, 16.5);
            long x = (long) Math.floor(at[0]), z = (long) Math.floor(at[1]);
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) b.put(x + dx, LEVEL + 1, z + dz, dx == 0 && dz == 0 ? brick : block("kingdomstone_brick_slab"));
            b.put(x, LEVEL + 2, z, block("fire_bowl"));
        }
        // The throne. It faces the altar, and the door beyond.
        for (int u = -3; u <= 3; u++) for (int v = -17; v <= -12; v++) {
            int edge = Math.max(Math.abs(u), v == -17 ? 3 : v == -12 ? 3 : 0);
            p.set(u, 1, v, edge == 3 ? trim : marble);
            if (Math.abs(u) <= 2 && v <= -13 && v >= -16) p.set(u, 2, v, marble);
        }
        for (int u = -1; u <= 1; u++) for (int up = 3; up <= 10; up++) {
            boolean point = up == 10 && u != 0 || up == 9 && u != 0;
            if (!point) p.set(u, up, -16, Math.abs(u) == 1 && up > 3 || up == 8 ? trim : marble);
        }
        for (int up = 3; up <= 6; up++) for (int s = -1; s <= 1; s += 2) if (up <= 4) for (int v = -15; v <= -14; v++) p.set(2 * s, up, v, up == 4 ? trim : marble);
        for (int u = -1; u <= 1; u++) for (int v = -15; v <= -14; v++) p.set(u, 3, v, marble);
        // The door, shut. There's nothing behind it.
        BlockState frame = block("shut_door_frame"), leaf = block("shut_door_leaf");
        for (int u = -5; u <= 5; u++) for (int v = 13; v <= 17; v++) if (Math.abs(u) < 5 || v > 13 && v < 17) p.set(u, 1, v, frame);
        for (int u = -4; u <= 4; u++) for (int up = 2; up <= 11; up++) {
            int side = Math.abs(u);
            // A round head to it, like a gate in an old wall.
            boolean way = side <= 1 && up <= 7, stands = side + Math.max(0, up - 8) <= 5 && !(up == 11 && side > 2);
            if (way) p.set(u, up, 15, leaf.setValue(ShutDoorBlock.FACING, Direction.NORTH).setValue(ShutDoorBlock.PART, (7 - up) * ShutDoorBlock.WIDE + 1 - u));
            else if (stands) for (int v = 14; v <= 16; v++) if (v == 15 || side >= 3 && up < 10 || up == 9 || up == 10 && side < 3) p.set(u, up, v, frame);
        }
        // Cut over it, on the side of the altar, a crown, with an empty setting where its stone would be.
        for (int u = -2; u <= 2; u++) {
            p.set(u, 9, 14, u == 0 ? AIR : marble);
            if (u % 2 == 0) p.set(u, 10, 14, trim);
        }
    }

    // ---- A fire temple ----

    /** A chahartaq: a dome on four arches, open on every side, with the fire under it. */
    private static void temple(Plot p) {
        BlockState brick = block("fire_temple_brick"), plaster = block("fire_temple_plaster"), sooty = block("fire_temple_plaster_sooty");
        for (int u = -9; u <= 9; u++) for (int v = -9; v <= 9; v++) {
            int far = Math.max(Math.abs(u), Math.abs(v)), near = Math.min(Math.abs(u), Math.abs(v));
            for (int up = 1; up <= 18; up++) p.set(u, up, v, AIR);
            p.set(u, 0, v, brick);
            if (far == 9) {
                if (near <= 2) p.set(u, 0, v, brick);
                Direction in = Math.abs(u) == 9 && Math.abs(v) != 9 ? u > 0 ? Direction.WEST : Direction.EAST : v > 0 ? Direction.NORTH : Direction.SOUTH;
                p.set(u, 1, v, near == 9 ? slab("fire_temple_brick", false) : stairs("fire_temple_brick", in, false));
                continue;
            }
            p.set(u, 1, v, brick);
            double d = hypot(u, v);
            if (far <= 6) for (int up = 2; up <= 9; up++) {
                // Walls three thick, with an arch through the middle of each.
                boolean wall = far >= 4, arch = near <= 2 && up <= 5 || near <= 1 && up == 6;
                if (wall && !arch) p.set(u, up, v, far == 4 ? up > 4 ? sooty : plaster : far == 6 && near > 5 && up < 9 && p.roll(u, up, v, 42) < 0.08 ? stairs("fire_temple_brick", Direction.NORTH, false) : brick);
                // The corners come in under the dome.
                if (!wall && up == 8 && near == 3) p.set(u, up, v, sooty);
                if (!wall && up == 9 && d > 3.6) p.set(u, up, v, sooty);
            }
            // The dome, with a hole in the top for the smoke.
            for (int up = 10; up <= 16; up++) {
                double at = Math.sqrt(d * d + Math.pow((up - 9.5) * 1.05, 2));
                if (at <= 6.2 && at > 5.2) p.set(u, up, v, brick);
                else if (at <= 5.2 && at > 4.3 && up < 14) p.set(u, up, v, sooty);
                if (d < 1.2 && up > 12) p.set(u, up, v, AIR);
            }
            if (far == 6 && near == 6) p.set(u, 10, v, slab("fire_temple_brick", false));
        }
        for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) p.set(u, 2, v, u == 0 && v == 0 ? brick : slab("fire_temple_brick", false));
        p.set(0, 3, 0, block("fire_bowl"));
        // What the keepers left in the corners.
        p.barrel(3, 2, 3, "malkuth_camp_barrel");
        p.barrel(-3, 2, -3, "malkuth_camp");
        p.set(-3, 2, 3, Blocks.CRAFTING_TABLE.defaultBlockState());
        p.set(3, 2, -3, block("olive_planks"));
        p.set(3, 3, -3, slab("fire_temple_brick", false));
    }

    // ---- A ruined town ----

    private static void town(Plot p) {
        BlockState flag = block("polished_kingdomstone"), brick = block("kingdomstone_bricks"), cracked = block("cracked_kingdomstone_bricks"), crown = block("chiseled_kingdomstone");
        // What's left of the streets: a square, a ring, and four ways out.
        for (int u = -34; u <= 34; u++) for (int v = -34; v <= 34; v++) {
            double d = hypot(u, v);
            boolean street = d < 8.5 || Math.abs(d - 13) < 1.6 || (Math.abs(u) <= 1 || Math.abs(v) <= 1) && d < 34;
            if (street && noise(p.hash + 1, u / 5.0 + 20, v / 5.0 + 20) > 0.3 && p.roll(u, 0, v, 43) < 0.86) p.set(u, 0, v, p.roll(u, 0, v, 44) < 0.35 ? cracked : p.roll(u, 0, v, 44) < 0.7 ? brick : flag);
            // The wall round it, standing in lengths.
            if (Math.abs(d - 32) < 1.3 && Math.abs(u) > 3 && Math.abs(v) > 3) {
                double stands = noise(p.hash + 2, u / 9.0 + 30, v / 9.0 + 30);
                int high = stands < 0.36 ? 0 : (int) ((stands - 0.36) * 11 + p.roll(u, 0, v, 45) * 1.4);
                for (int up = 0; up <= high; up++) p.set(u, up, v, p.roll(u, up, v, 46) < 0.3 ? cracked : brick);
            }
        }
        well(p);
        // Eight plots round the ring, of which most were built on. One was a watchtower.
        int tower = (int) (unit(p.hash, 8) * 8);
        for (int k = 0; k < 8; k++) {
            int[] at = new int[][] {{-9, -21}, {9, -21}, {21, -9}, {21, 9}, {9, 21}, {-9, 21}, {-21, 9}, {-21, -9}}[k];
            // Each faces in, towards the ring.
            int more = k < 2 ? 0 : k < 4 ? 1 : k < 6 ? 2 : 3;
            Plot q = p.at(at[0], 0, at[1], more, 50 + k);
            if (k == tower) tower(q);
            else if (unit(q.hash, 1) < 0.86) house(q, k);
        }
        for (int s = -1; s <= 1; s += 2) for (int t = -1; t <= 1; t += 2) {
            // Broken columns at the corners of the square.
            int high = (int) (unit(p.hash, 30 + s + t * 3) * 5);
            for (int up = 1; up <= high; up++) p.set(6 * s, up, 6 * t, up == 1 ? crown : flag);
        }
    }

    /** A dead city, three times as wide as a town: a wall with four gates, two rings of houses between broad streets, and in the middle a palace with thorns in it. */
    private static void city(Plot p) {
        BlockState flag = block("polished_kingdomstone"), brick = block("kingdomstone_bricks"), cracked = block("cracked_kingdomstone_bricks"), crown = block("chiseled_kingdomstone");
        int out = (int) Kingdom.CITY;
        for (int u = -out; u <= out; u++) for (int v = -out; v <= out; v++) {
            if (!p.b.inside(p.wx(u, v), p.wz(u, v))) continue;
            double d = hypot(u, v);
            int cross = Math.min(Math.abs(u), Math.abs(v));
            boolean street = d < 27 || Math.abs(d - 50) < 2.4 || Math.abs(d - 74) < 2.4 || cross <= 3 && d < 90;
            if (street && noise(p.hash + 1, u / 7.0 + 20, v / 7.0 + 20) > 0.28 && p.roll(u, 0, v, 43) < 0.9) p.set(u, 0, v, p.roll(u, 0, v, 44) < 0.35 ? cracked : p.roll(u, 0, v, 44) < 0.7 ? brick : flag);
            // The wall, with a gate at the end of each great street, and a tower at each side of it.
            boolean gate = cross <= 3;
            double beside = hypot(cross - 7, d - 87);
            if (Math.abs(d - 87) < 2 && !gate || beside < 4.2 && d > 60) {
                double stands = noise(p.hash + 2, u / 13.0 + 30, v / 13.0 + 30);
                int high = beside < 4.2 ? 13 + (int) (stands * 9) : stands < 0.3 ? (int) (stands * 7) : 6 + (int) ((stands - 0.3) * 9 + p.roll(u, 0, v, 45) * 1.6);
                for (int up = 0; up <= high; up++) if (!(beside < 2.4 && up > 0 && up < high - 2)) p.set(u, up, v, up == 9 ? crown : p.roll(u, up, v, 46) < 0.3 ? cracked : brick);
            }
            if (gate && Math.abs(d - 87) < 1.6) for (int up = 8; up <= 11; up++) if (up > 8 + (3 - cross) / 2 || p.roll(u, up, v, 46) < 0.2) p.set(u, up, v, up == 11 ? crown : brick);
        }
        int n = 0;
        for (int[] ring : new int[][] {{38, 10}, {62, 18}}) for (int k = 0; k < ring[1]; k++) {
            double a = (k + 0.5) / ring[1] * Math.PI * 2;
            int u = (int) Math.round(Math.cos(a) * ring[0]), v = (int) Math.round(Math.sin(a) * ring[0]);
            if (Math.min(Math.abs(u), Math.abs(v)) < 10) continue;
            // Each faces the street inside it.
            int more = Math.abs(u) > Math.abs(v) ? u > 0 ? 1 : 3 : v > 0 ? 2 : 0;
            Plot q = p.at(u, 0, v, more, 90 + n++);
            if (!touches(p.b, q.x, q.z, 9)) continue;
            if (unit(q.hash, 9) < 0.09) tower(q);
            else if (unit(q.hash, 1) < 0.86) house(q, k);
        }
        palace(p);
    }

    /** "And thorns shall come up in her palaces": a pillared hall with its roof gone, and at the far end of it a throne nobody has sat in for a long time. */
    private static void palace(Plot p) {
        BlockState flag = block("polished_kingdomstone"), brick = block("kingdomstone_bricks"), cracked = block("cracked_kingdomstone_bricks"), crown = block("chiseled_kingdomstone");
        for (int u = -13; u <= 13; u++) for (int v = -19; v <= 19; v++) {
            if (!p.b.inside(p.wx(u, v), p.wz(u, v))) continue;
            boolean edge = Math.abs(u) == 13 || Math.abs(v) == 19;
            p.set(u, 1, v, edge ? brick : (Math.floorMod(u, 4) == 0 || Math.floorMod(v, 4) == 0) ? brick : flag);
            for (int up = 2; up < 16; up++) p.set(u, up, v, AIR);
            boolean door = Math.abs(v) == 19 && Math.abs(u) <= 2;
            if (edge && !door) {
                int high = 3 + (int) (noise(p.hash + 5, u / 5.0 + 9, v / 5.0 + 9) * 12);
                for (int up = 2; up <= high; up++) if (!(up >= 5 && up <= 7 && Math.floorMod(Math.abs(v) == 19 ? u : v, 5) == 2)) p.set(u, up, v, up == 9 ? crown : p.roll(u, up, v, 46) < 0.3 ? cracked : brick);
                continue;
            }
            if (door && v == 19) p.set(u, 1, 20, stairs("kingdomstone_brick", Direction.NORTH, false));
            // Two rows of pillars, few of them whole.
            if (Math.abs(Math.abs(u) - 7) <= 1 && Math.floorMod(v + 16, 8) <= 1 && v < 18) {
                int high = 3 + (int) (unit(AbyssMap.mix(p.hash, u > 0 ? 1 : 0, Math.floorDiv(v + 16, 8), 77), 0) * 12);
                for (int up = 2; up <= high; up++) p.set(u, up, v, up == 2 || up == 13 ? crown : flag);
            } else if (v > -13 && p.roll(u, 2, v, 78) < 0.22 * noise(p.hash + 6, u / 4.0 + 3, v / 4.0 + 3) * 2) p.set(u, 2, v, block(p.roll(u, 2, v, 79) < 0.75 ? "edom_thorn" : "edom_nettle"));
            // The steps and the seat.
            for (int k = 0; k < 3; k++) if (Math.abs(u) <= 5 - k && v <= -12 - k) p.set(u, 2 + k, v, flag);
        }
        for (int up = 5; up <= 11; up++) for (int u = -1; u <= 1; u++) if (up < 10 || u == 0) p.set(u, up, -17, up == 9 ? crown : brick);
        p.set(0, 5, -16, stairs("polished_kingdomstone", Direction.NORTH, false));
        for (int s = -1; s <= 1; s += 2) {
            p.set(s, 5, -16, block("kingdomstone_brick_wall"));
            p.set(5 * s, 2, -10, block("spent_torch"));
        }
        long cx = p.wx(3, -17), cz = p.wz(3, -17);
        Direction out = Direction.SOUTH;
        for (int k = 0; k < (p.turn & 3); k++) out = out.getClockWise();
        p.b.chest(cx, p.y + 5, cz, out, "malkuth_city");
    }

    private static void well(Plot p) {
        BlockState brick = block("kingdomstone_bricks"), wall = block("kingdomstone_brick_wall");
        for (int u = -2; u <= 2; u++) for (int v = -2; v <= 2; v++) {
            boolean rim = Math.max(Math.abs(u), Math.abs(v)) == 2;
            if (rim && Math.abs(u) == 2 && Math.abs(v) == 2) {
                for (int up = 1; up <= 3; up++) p.set(u, up, v, wall);
                p.set(u, 4, v, slab("olive", false));
                continue;
            }
            for (int up = -18; up <= 1; up++) p.set(u, up, v, rim ? up == 1 ? slab("kingdomstone_brick", false) : brick : AIR);
            if (!rim) p.set(u, -18, v, block("pitch"));
        }
    }

    /** Four broken walls, a doorway and what the family left. The front is towards +v. */
    private static void house(Plot p, int k) {
        BlockState brick = block("kingdomstone_bricks"), cracked = block("cracked_kingdomstone_bricks"), flag = block("polished_kingdomstone"), stone = block("kingdomstone");
        int hw = 4 + (int) (unit(p.hash, 2) * 2), hd = 3 + (int) (unit(p.hash, 3) * 2), storeys = unit(p.hash, 4) < 0.35 ? 2 : 1, full = storeys * 5;
        boolean plain = unit(p.hash, 5) < 0.4;
        for (int u = -hw; u <= hw; u++) for (int v = -hd; v <= hd; v++) {
            boolean eu = Math.abs(u) == hw, ev = Math.abs(v) == hd;
            p.set(u, 0, v, p.roll(u, 0, v, 47) < 0.25 ? cracked : flag);
            for (int up = 1; up <= full + 2; up++) p.set(u, up, v, AIR);
            double left = noise(p.hash + 3, u / 3.4 + 40, v / 3.4 + 40);
            int high = (int) Math.min(full, 1 + left * (full + 3) + (eu && ev ? 2 : 0));
            if (eu || ev) for (int up = 1; up <= high; up++) {
                int along = eu ? v : u, reach = eu ? hd : hw;
                boolean door = v == hd && Math.abs(u) <= 1 && up <= (u == 0 ? 3 : 2), window = !(eu && ev) && Math.floorMod(along + reach, 3) == 0 && Math.abs(along) < reach - 1 && (up % 5 == 2 || up % 5 == 3);
                if (door || window && !(v == hd && Math.abs(u) <= 2)) continue;
                p.set(u, up, v, up % 5 == 0 ? flag : eu && ev ? flag : p.roll(u, up, v, 48) < 0.28 ? cracked : plain && up > 2 ? stone : brick);
            }
            // Some of the upper floor is still up, on its beams.
            if (storeys == 2 && !eu && !ev && left > 0.52) p.set(u, 5, v, Math.floorMod(u, 3) == 0 ? block("olive_log").setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z) : block("olive_planks"));
            if (!eu && !ev) {
                double lies = p.roll(u, 1, v, 49);
                if (lies < 0.07) p.set(u, 1, v, block("edom_nettle"));
                else if (lies < 0.13) p.set(u, 1, v, block("edom_thorn"));
                else if (lies < 0.18) p.set(u, 1, v, slab("kingdomstone_brick", false));
                else if (lies < 0.2) p.set(u, 1, v, cracked);
            }
        }
        if (unit(p.hash, 6) < 0.55) p.barrel(-hw + 1, 1, -hd + 1, "malkuth_town");
        p.set(hw - 1, 1, -hd + 1, Blocks.DECORATED_POT.defaultBlockState());
        if (unit(p.hash, 7) < 0.5) for (int up = 1; up <= full + 1; up++) p.set(0, up, -hd, up < 3 ? up == 1 ? Blocks.CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false) : AIR : brick);
    }

    /** What's left of a watchtower: a stair up the inside of it, to a chest and a view of nothing. */
    private static void tower(Plot p) {
        BlockState brick = block("kingdomstone_bricks"), cracked = block("cracked_kingdomstone_bricks"), flag = block("polished_kingdomstone");
        int high = 17 + (int) (unit(p.hash, 2) * 7);
        int[][] round = {{2, 2}, {2, 1}, {2, 0}, {2, -1}, {2, -2}, {1, -2}, {0, -2}, {-1, -2}, {-2, -2}, {-2, -1}, {-2, 0}, {-2, 1}, {-2, 2}, {-1, 2}, {0, 2}, {1, 2}};
        for (int u = -4; u <= 4; u++) for (int v = -4; v <= 4; v++) {
            int far = Math.max(Math.abs(u), Math.abs(v)), near = Math.min(Math.abs(u), Math.abs(v));
            for (int up = 1; up <= high + 4; up++) p.set(u, up, v, AIR);
            p.set(u, 0, v, flag);
            if (far == 4) for (int up = 1; up <= 3 - (near == 4 ? 1 : 0); up++) p.set(u, up, v, up == 3 ? slab("kingdomstone_brick", false) : brick);
            if (far == 3) for (int up = 1; up <= high + (int) (noise(p.hash + 4, u / 2.5 + 9, v / 2.5 + 9) * 6) - 2; up++) {
                boolean slit = near == 0 && up % 6 == 4;
                if (!slit) p.set(u, up, v, up == high - 3 ? flag : p.roll(u, up, v, 48) < 0.26 ? cracked : brick);
            }
            if (v >= 3 && Math.abs(u) <= 1) for (int up = 1; up <= (u == 0 ? 3 : 2); up++) p.set(u, up, v, AIR);
            if (far <= 1) for (int up = 1; up < high - 4; up++) if (far == 0) p.set(u, up, v, brick);
        }
        for (int n = 0; n < (high - 4) * 2; n++) {
            int[] at = round[n % round.length];
            p.set(at[0], 1 + n / 2, at[1], slab("kingdomstone_brick", n % 2 == 1));
        }
        int floor = high - 4;
        for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) p.set(u, floor, v, flag);
        p.barrel(0, floor + 1, 0, "malkuth_tower");
    }
}
