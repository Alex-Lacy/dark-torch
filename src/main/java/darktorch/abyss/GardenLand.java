package darktorch.abyss;

import static darktorch.abyss.AbyssMap.hypot;
import static darktorch.abyss.AbyssMap.mix;
import static darktorch.abyss.AbyssMap.noise;
import static darktorch.abyss.AbyssMap.unit;
import static darktorch.abyss.AbyssSites.block;
import static darktorch.abyss.Garden.LEVEL;

import darktorch.abyss.AbyssGenerator.Builder;
import darktorch.abyss.Garden.Land;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Builds the garden: its ground and water, the great tree with the spring, the throne and the door round it, the trees and flowers, and what stands among them. */
final class GardenLand {
    private GardenLand() {}

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    static void build(Builder b) {
        int[] tops = new int[256];
        ground(b, tops);
        double from = Math.hypot(b.vx + 8, b.vz + 8);
        if (from < Garden.SHADE + 26) {
            tree(b);
            spring(b);
            door(b);
        }
        if (from < Garden.PARTS + 60 && from > Garden.PARTS - 60) parting(b);
        for (int head = 0; head < 4; head++) for (double r : new double[] {90, 330, 760, 1300}) stones(b, head, r);
        Garden g = b.map.garden;
        for (Garden.Site s : g.places(b.vx - 34, b.vz - 34, b.vx + 50, b.vz + 50)) find(b, s);
        for (Garden.Site s : g.pieces(b.vx - 16, b.vz - 16, b.vx + 32, b.vz + 32)) {
            find(b, s);
            disc(b, s);
        }
        trees(b);
        growths(b, tops);
    }

    private static void find(Builder b, Garden.Site s) {
        if (KingdomLand.touches(b, s.x(), s.z(), s.r() + 6)) FindSites.build(new AbyssSites.Site(b, new AbyssMap.Island(AbyssMap.PARADISE, s.x() + 0.5, s.y(), s.z() + 0.5, s.r(), 9, AbyssMap.Kind.FIND, false, s.hash(), null, AbyssMap.Form.PLAIN, s.find())));
    }

    /** One in so many of the small things has one of the garden's songs lying by it, since there are no chests here to find them in. */
    static final int DISCS = 14;
    private static final String[] SONGS = {"paradise", "paradise_2", "paradise_3"};

    /** Which song lies by one of the garden's small things, or null for none. */
    static @org.jspecify.annotations.Nullable String song(Garden.Site s) {
        return AbyssMap.unit(s.hash(), 341) * DISCS >= 1 ? null : SONGS[(int) (AbyssMap.unit(s.hash(), 342) * SONGS.length)];
    }

    private static void disc(Builder b, Garden.Site s) {
        String song = song(s);
        if (song == null) return;
        double a = AbyssMap.unit(s.hash(), 343) * Math.PI * 2, x = s.x() + 0.5 + Math.cos(a) * 3.2, z = s.z() + 0.5 + Math.sin(a) * 3.2;
        b.figure("minecraft:item", new net.minecraft.world.phys.Vec3(x, b.map.garden.top(x, z) + 1.1, z), t -> {
            net.minecraft.nbt.CompoundTag item = new net.minecraft.nbt.CompoundTag();
            item.putString("id", "darktorch:music_disc_" + song);
            item.putInt("count", 1);
            t.put("Item", item);
            // It has lain here since the beginning, and goes on lying here.
            t.putShort("Age", (short) -32768);
        });
    }

    // ---- Ground ----

    private static void ground(Builder b, int[] tops) {
        Garden g = b.map.garden;
        BlockState turf = block("garden_turf"), loam = block("garden_loam"), stone = Blocks.STONE.defaultBlockState(), marble = block("palace_marble"), polished = block("polished_palace_marble"), clear = block("clear_marble"),
                sand = block("gold_sand"), water = Blocks.WATER.defaultBlockState(), bed = block("clean_marble");
        long h = b.map.seed();
        for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) {
            long x = b.vx + lx, z = b.vz + lz;
            int top = g.top(x + 0.5, z + 0.5);
            double river = g.toRiver(x + 0.5, z + 0.5), half = Garden.half(Math.hypot(x, z)), broad = noise(h + 611, x / 14.0, z / 14.0), fine = noise(h + 612, x / 4.0, z / 4.0);
            Land land = g.land(x + 0.5, z + 0.5);
            boolean paved = land == Land.MARBLE && broad > 0.34 + 0.12 * fine;
            // Low places in the pavement lie so clear and level that anyone would say water.
            boolean pool = paved && noise(h + 613, x / 11.0, z / 11.0) > 0.71;
            // Deep enough to see all of whoever stands on it, where nothing round it is lower.
            boolean deep = pool && g.top(x + 1.5, z + 0.5) >= top && g.top(x - 0.5, z + 0.5) >= top && g.top(x + 0.5, z + 1.5) >= top && g.top(x + 0.5, z - 0.5) >= top;
            for (int y = Garden.BED; y <= top; y++) {
                int down = top - y;
                BlockState s;
                if (y == Garden.BED) s = bed;
                else if (river < half + 0.6 + fine * 1.6 && down < 2) s = sand;
                else if (land == Land.MARBLE && down < 5) s = paved ? deep && down < 3 ? clear.setValue(Paradise.ClearMarbleBlock.UP, down > 0).setValue(Paradise.ClearMarbleBlock.DOWN, down < 2) : pool && down == 0 ? clear : down == 0 && broad < 0.62 ? polished : marble : down == 0 ? turf : loam;
                else s = down == 0 ? turf : down < 4 ? loam : land == Land.MARBLE && down < 14 ? marble : stone;
                b.put(x, y, z, s);
            }
            for (int y = top + 1; y < LEVEL; y++) b.put(x, y, z, water);
            tops[lz * 16 + lx] = top < LEVEL - 1 ? -top : top;
        }
    }

    // ---- The great tree ----

    private static BlockState leaf(Block block) {
        return block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
    }

    private static void tree(Builder b) {
        BlockState bark = block("overgrown_laurelwood"), leaves = leaf(Blocks.OAK_LEAVES), dark = leaf(Blocks.AZALEA_LEAVES), bloom = leaf(Blocks.FLOWERING_AZALEA_LEAVES);
        for (Garden.Head q : Garden.HEADS) {
            if (!KingdomLand.touches(b, q.x(), q.z(), q.r() + 1)) continue;
            for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
                double dx = (x + 0.5 - q.x()) / q.r(), dz = (z + 0.5 - q.z()) / q.r();
                if (dx * dx + dz * dz > 1.1) continue;
                for (int y = (int) (q.y() - q.high() * 0.7); y <= q.y() + q.high(); y++) {
                    // Flat below and round above, thick only near the outside, with the light coming through.
                    double dy = (y - q.y()) / (y < q.y() ? q.high() * 0.6 : q.high()), d = dx * dx + dy * dy + dz * dz, ragged = b.hash(x, y, z, 620);
                    if (d > 1.02 - ragged * 0.22 || d < 0.36 && ragged < 0.8) continue;
                    double kind = noise(621, x / 5.0 + y * 0.3, z / 5.0);
                    b.put(x, LEVEL + y, z, ragged > 0.965 ? bloom : kind > 0.6 ? dark : leaves);
                }
            }
        }
        for (Garden.Limb l : Garden.LIMBS) {
            double len = Math.max(1, Math.sqrt((l.x1() - l.x0()) * (l.x1() - l.x0()) + (l.y1() - l.y0()) * (l.y1() - l.y0()) + (l.z1() - l.z0()) * (l.z1() - l.z0())));
            if (!KingdomLand.touches(b, (l.x0() + l.x1()) / 2, (l.z0() + l.z1()) / 2, len / 2 + l.r0() + 2)) continue;
            double ax = Math.abs(l.x1() - l.x0()), ay = Math.abs(l.y1() - l.y0()), az = Math.abs(l.z1() - l.z0());
            BlockState wood = bark.setValue(RotatedPillarBlock.AXIS, ay > ax && ay > az ? Direction.Axis.Y : ax > az ? Direction.Axis.X : Direction.Axis.Z);
            for (double t = 0; t <= len; t += 0.7) {
                double k = t / len, cx = l.x0() + (l.x1() - l.x0()) * k, cy = l.y0() + (l.y1() - l.y0()) * k, cz = l.z0() + (l.z1() - l.z0()) * k, r = l.r0() + (l.r1() - l.r0()) * k;
                if (!KingdomLand.touches(b, cx, cz, r + 2)) continue;
                int n = (int) Math.ceil(r + 1);
                for (int dx = -n; dx <= n; dx++) for (int dz = -n; dz <= n; dz++) for (int dy = -1; dy <= 1; dy++) {
                    long x = (long) Math.floor(cx) + dx, z = (long) Math.floor(cz) + dz;
                    // Folds in the bark, that run up it.
                    double fold = r > 3 ? 0.7 * Math.sin(Math.atan2(dz, dx) * 7 + cy * 0.08) : 0;
                    if (hypot(x + 0.5 - cx, z + 0.5 - cz) <= r + fold && (r > 1.4 || dy == 0)) b.put(x, LEVEL + (int) Math.floor(cy) + dy, z, wood);
                }
            }
        }
    }

    // ---- The spring, the table, the throne and the door ----

    private static void spring(Builder b) {
        BlockState rim = block("clean_marble"), trim = block("clean_marble_trim"), sand = block("gold_sand"), water = Blocks.WATER.defaultBlockState(), glow = block("spring_eye");
        for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
            double d = hypot(x, z - Garden.SPRING);
            if (d > 7.2) continue;
            boolean mouth = z < Garden.SPRING && Math.abs(x) < 4;
            if (d < Garden.POOL) {
                b.put(x, LEVEL - 5, z, rim);
                b.put(x, LEVEL - 4, z, d < 1.6 ? glow : sand);
                for (int y = LEVEL - 3; y < LEVEL; y++) b.put(x, y, z, water);
                for (int y = LEVEL; y < LEVEL + 6; y++) b.put(x, y, z, AIR);
            } else if (!mouth) {
                b.put(x, LEVEL - 1, z, rim);
                b.put(x, LEVEL, z, d < 6.3 ? trim : AIR);
                for (int y = LEVEL + 1; y < LEVEL + 6; y++) b.put(x, y, z, AIR);
            }
        }
    }

    private static void door(Builder b) {
        BlockState rim = block("clean_marble"), trim = block("clean_marble_trim"), frame = block("shut_door_frame"), light = block("garden_light");
        int d = Garden.DOOR, y = LEVEL + 1;
        // A path from the door to the throne, and the ground it stands on.
        for (long x = -9; x <= 9; x++) for (long z = 13; z <= d + 9; z++) {
            double round = hypot(x, z - d);
            for (int up = 1; up <= (Math.abs(x) < 6 ? 12 : 5); up++) if (round < 9 || Math.abs(x) <= 3) b.put(x, y - 1 + up, z, AIR);
            if (round < 8.6) b.put(x, y - 1, z, round > 7.4 ? trim : (x + z & 3) == 0 && round > 3 ? trim : rim);
            else if (Math.abs(x) <= 1 && z < d) b.put(x, y - 1, z, b.hash(x, 0, z, 630) < 0.7 ? rim : block("garden_turf"));
        }
        for (int u = -4; u <= 4; u++) for (int up = 1; up <= 10; up++) {
            int side = Math.abs(u);
            boolean way = side <= 1 && up <= 6, stands = side + Math.max(0, up - 7) <= 5 && !(up == 10 && side > 2);
            if (way) b.put(u, y - 1 + up, d, light);
            else if (stands) for (int v = -1; v <= 1; v++) if (v == 0 || side >= 3 && up < 9 || up == 8 || up == 9 && side < 3) b.put(u, y - 1 + up, d + v, frame);
        }
        // The throne under the tree is a small one, and it faces whoever comes in.
        for (int u = -2; u <= 2; u++) for (int v = 11; v <= 14; v++) b.put(u, y, v, Math.abs(u) == 2 || v == 14 ? trim : rim);
        for (int u = -1; u <= 1; u++) {
            b.put(u, y + 1, 12, rim);
            for (int up = 1; up <= (u == 0 ? 4 : 3); up++) b.put(u, y + up, 11, up == 3 || up == 4 ? trim : rim);
            if (u != 0) b.put(u, y + 2, 12, trim);
        }
        // A table laid for one, and nothing on it has any dust.
        Direction away = Direction.SOUTH;
        for (int u = -1; u <= 1; u++) b.put(u, y, Garden.TABLE, block("olive_slab").setValue(BlockStateProperties.SLAB_TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP));
        b.put(0, y, 25, block("olive_stairs").setValue(BlockStateProperties.HORIZONTAL_FACING, away));
        b.put(-1, y + 1, 23, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
        for (Object[] on : new Object[][] {{0.0, "minecraft:bread", 0.55f}, {0.45, "minecraft:apple", 0.4f}, {0.9, "minecraft:honey_bottle", 0.5f}}) {
            b.figure("minecraft:item_display", new net.minecraft.world.phys.Vec3(0.5 + (double) on[0], y + 1.03, 23.5), t -> {
                t.store("item", net.minecraft.world.item.ItemStack.CODEC, new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse((String) on[1]))));
                t.putString("item_display", "fixed");
                t.store("transformation", com.mojang.math.Transformation.EXTENDED_CODEC, new com.mojang.math.Transformation(new org.joml.Vector3f(), new org.joml.Quaternionf().rotationX((float) Math.PI / 2), new org.joml.Vector3f((float) on[2]), new org.joml.Quaternionf()));
            });
        }
    }

    /** Where the river becomes four: an island of white stone with four faces on it, and a head going off under each. */
    private static void parting(Builder b) {
        BlockState rim = block("clean_marble"), trim = block("clean_marble_trim");
        int cz = -(int) Garden.PARTS;
        for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
            double d = hypot(x, z - cz);
            if (d > 15) continue;
            if (d > 6) {
                // A round pool, before they go their ways.
                for (int y = LEVEL - 3; y < LEVEL + 7; y++) b.put(x, y, z, y >= LEVEL ? AIR : y == LEVEL - 3 ? block("gold_sand") : Blocks.WATER.defaultBlockState());
                continue;
            }
            for (int y = LEVEL - 4; y <= LEVEL + (d < 4.2 ? 1 : 0); y++) b.put(x, y, z, d < 4.2 && d > 3.2 || d > 5 ? trim : rim);
            for (int y = LEVEL + 2; y < LEVEL + 12; y++) {
                double w = y < LEVEL + 4 ? 2.3 : y < LEVEL + 9 ? 1.5 : 2.2;
                b.put(x, y, z, Math.max(Math.abs(x), Math.abs(z - cz)) <= w ? y == LEVEL + 4 || y == LEVEL + 9 ? trim : rim : AIR);
            }
            if (d < 0.5) b.put(x, LEVEL + 12, z, block("spring_eye"));
        }
        // Four spouts, one to each river.
        for (Direction f : Direction.Plane.HORIZONTAL) {
            long x = f.getStepX() * 2L, z = cz + f.getStepZ() * 2L;
            b.put(x, LEVEL + 7, z, trim);
            b.put(x + f.getStepX(), LEVEL + 7, z + f.getStepZ(), Blocks.WATER.defaultBlockState().setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, 0));
        }
    }

    /** Stepping stones, straight over a river. */
    private static void stones(Builder b, int head, double r) {
        Garden g = b.map.garden;
        if (r < Garden.PARTS && head > 0) return;
        double[] at = g.river(head, r), on = g.river(head, r + 2);
        double wide = Garden.half(r) + 3;
        if (!KingdomLand.touches(b, at[0], at[1], wide + 2)) return;
        double len = Math.max(0.01, hypot(on[0] - at[0], on[1] - at[1])), ux = -(on[1] - at[1]) / len, uz = (on[0] - at[0]) / len;
        for (double t = -wide; t <= wide; t += 2) {
            long x = (long) Math.floor(at[0] + ux * t), z = (long) Math.floor(at[1] + uz * t);
            for (int y = LEVEL - 4; y < LEVEL; y++) for (int k = 0; k < 2; k++) if (g.toRiver(x + 0.5, z + 0.5) < Garden.half(r) + 0.5) b.put(Math.abs(ux) > Math.abs(uz) ? x : x + k, y, Math.abs(ux) > Math.abs(uz) ? z + k : z, block("palace_marble"));
        }
    }

    // ---- Trees ----

    private static boolean free(Garden g, long x, long z, double r) {
        if (Math.hypot(x, z) < Garden.SHADE + 8 + r || Math.hypot(x, z + Garden.PARTS) < 20) return false;
        for (Garden.Site s : g.places(x - 34, z - 34, x + 34, z + 34)) if (Math.hypot(s.x() - x, s.z() - z) < s.r() + r) return false;
        for (Garden.Site s : g.pieces(x - 14, z - 14, x + 14, z + 14)) if (Math.hypot(s.x() - x, s.z() - z) < s.r() + r) return false;
        return true;
    }

    private static void trees(Builder b) {
        Garden g = b.map.garden;
        long h = b.map.seed();
        // Loose rows, with a sort of tree to each part of the orchard.
        for (long cx = Math.floorDiv(b.vx - 5, 9); cx <= Math.floorDiv(b.vx + 21, 9); cx++) for (long cz = Math.floorDiv(b.vz - 5, 9); cz <= Math.floorDiv(b.vz + 21, 9); cz++) {
            long t = mix(h, cx, 0x4F72636861L, cz), x = cx * 9 + 4 + (long) (unit(t, 0) * 3 - 1), z = cz * 9 + 4 + (long) (unit(t, 1) * 3 - 1);
            Land land = g.land(x, z);
            double thick = noise(h + 641, x / 70.0, z / 70.0);
            if (unit(t, 2) > (land == Land.ORCHARD ? 0.15 + thick * 0.75 : land == Land.MARBLE ? 0.07 : 0.05) || g.toRiver(x, z) < Garden.half(Math.hypot(x, z)) + 7 || !free(g, x, z, 2.5)) continue;
            int y = g.top(x + 0.5, z + 0.5);
            // Before any of yours there were these, and they're still no higher than your knee.
            if (land == Land.ORCHARD && unit(t, 3) < 0.03) {
                b.put(x, y + 1, z, block("first_shoot"));
                continue;
            }
            double sort = noise(h + 642, x / 95.0, z / 95.0) + (unit(t, 4) - 0.5) * 0.16;
            if (land == Land.MARBLE || sort > 0.74) KingdomLand.olive(b, x, y + 1, z, t);
            else if (sort > 0.57) blossom(b, x, y + 1, z, t);
            else fruit(b, x, y + 1, z, t, sort < 0.3 ? "yellow" : sort < 0.45 ? "red" : "fig");
        }
        // Willows by the water.
        for (long cx = Math.floorDiv(b.vx - 8, 19); cx <= Math.floorDiv(b.vx + 24, 19); cx++) for (long cz = Math.floorDiv(b.vz - 8, 19); cz <= Math.floorDiv(b.vz + 24, 19); cz++) {
            long t = mix(h, cx, 0x57696C6CL, cz), x = cx * 19 + 3 + (long) (unit(t, 0) * 13), z = cz * 19 + 3 + (long) (unit(t, 1) * 13);
            double off = g.toRiver(x, z) - Garden.half(Math.hypot(x, z));
            if (off < 2 || off > 24 || unit(t, 2) > 0.62 || !free(g, x, z, 5)) continue;
            willow(b, x, g.top(x + 0.5, z + 0.5) + 1, z, t);
        }
    }

    private static void head(Builder b, long x, int y, long z, double r, double high, BlockState leaves, long h) {
        int n = (int) Math.ceil(r);
        for (int dx = -n; dx <= n; dx++) for (int dy = (int) -Math.ceil(high * 0.6); dy <= high; dy++) for (int dz = -n; dz <= n; dz++) {
            double d = (dx * dx + dz * dz) / (r * r) + dy * dy / (high * high) * (dy < 0 ? 2.4 : 1);
            if (d <= 1.05 - 0.28 * b.hash(x + dx, y + dy, z + dz, 650) && b.get(x + dx, y + dy, z + dz).isAir()) b.put(x + dx, y + dy, z + dz, leaves);
        }
    }

    /** An old orchard tree: short in the trunk, wide in the head, and hung with what it bears. */
    private static void fruit(Builder b, long x, int y, long z, long h, String bears) {
        BlockState wood = (bears.equals("fig") ? Blocks.DARK_OAK_LOG : Blocks.OAK_LOG).defaultBlockState(), leaves = leaf(bears.equals("fig") ? Blocks.DARK_OAK_LEAVES : Blocks.OAK_LEAVES);
        int bole = 3 + (int) (unit(h, 5) * 2);
        for (int k = -1; k <= bole; k++) b.put(x, y + k, z, wood);
        int[][] limbs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        head(b, x, y + bole + 1, z, 2.9 + unit(h, 6) * 0.7, 2.2, leaves, h);
        for (int k = 0; k < 4; k++) if (unit(h, 7 + k) < 0.6) {
            long lx = x + limbs[k][0], lz = z + limbs[k][1];
            b.put(lx, y + bole - 1, lz, wood.setValue(RotatedPillarBlock.AXIS, limbs[k][0] != 0 ? Direction.Axis.X : Direction.Axis.Z));
            head(b, x + limbs[k][0] * 2L, y + bole, z + limbs[k][1] * 2L, 2.2, 1.6, leaves, h + k);
        }
        BlockState hangs = block("garden_fruit").setValue(Paradise.FruitBlock.SORT, bears.equals("red") ? 0 : bears.equals("yellow") ? 1 : 2);
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            if (b.hash(x + dx, 3, z + dz, 651) > 0.3 || dx == 0 && dz == 0) continue;
            for (int k = bole - 2; k < bole + 2; k++) if (b.get(x + dx, y + k, z + dz).isAir() && b.get(x + dx, y + k + 1, z + dz).getBlock() instanceof LeavesBlock) {
                b.put(x + dx, y + k, z + dz, hangs);
                break;
            }
        }
    }

    private static void blossom(Builder b, long x, int y, long z, long h) {
        BlockState wood = Blocks.CHERRY_LOG.defaultBlockState(), leaves = leaf(Blocks.CHERRY_LEAVES);
        int bole = 4 + (int) (unit(h, 5) * 2), way = (int) (unit(h, 6) * 4);
        Direction to = Direction.from2DDataValue(way);
        for (int k = -1; k < bole; k++) b.put(x, y + k, z, wood);
        for (int k = 0; k < 2; k++) {
            Direction d = k == 0 ? to : to.getOpposite();
            int out = 2 + (int) (unit(h, 7 + k) * 2), at = y + bole - 2 + k;
            for (int n = 1; n <= out; n++) b.put(x + d.getStepX() * n, at, z + d.getStepZ() * n, wood.setValue(RotatedPillarBlock.AXIS, d.getAxis()));
            for (int n = 0; n < 2; n++) b.put(x + d.getStepX() * out, at + n, z + d.getStepZ() * out, wood);
            head(b, x + d.getStepX() * (long) out, at + 2, z + d.getStepZ() * (long) out, 3.4, 2.3, leaves, h + k);
        }
        head(b, x, y + bole + 1, z, 3, 2, leaves, h + 9);
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) if (b.hash(x + dx, 4, z + dz, 652) < 0.3 && hypot(dx, dz) < 5) {
            int g = b.map.garden.top(x + dx + 0.5, z + dz + 0.5);
            if (b.get(x + dx, g + 1, z + dz).isAir() && b.get(x + dx, g, z + dz).is(AbyssBlocks.GARDEN_TURF.get()))
                b.put(x + dx, g + 1, z + dz, Blocks.PINK_PETALS.defaultBlockState().setValue(BlockStateProperties.FLOWER_AMOUNT, 1 + (int) (b.hash(x + dx, 5, z + dz, 652) * 4)));
        }
    }

    /** A willow, with its hair in the water. */
    private static void willow(Builder b, long x, int y, long z, long h) {
        BlockState wood = Blocks.MANGROVE_LOG.defaultBlockState(), leaves = leaf(Blocks.MANGROVE_LEAVES);
        int bole = 5 + (int) (unit(h, 5) * 3);
        for (int k = -1; k <= bole; k++) b.put(x, y + k, z, wood);
        for (int k = 0; k < 2; k++) {
            b.put(x + (unit(h, 6 + k) < 0.5 ? 1 : -1), y, z, wood);
            b.put(x, y, z + (unit(h, 8 + k) < 0.5 ? 1 : -1), wood);
        }
        double r = 4.6 + unit(h, 10);
        head(b, x, y + bole + 1, z, r, 2.6, leaves, h);
        for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) {
            double d = hypot(dx, dz);
            if (d < r - 1.7 || d > r + 0.2 || b.hash(x + dx, 6, z + dz, 653) > 0.62) continue;
            int len = 2 + (int) (b.hash(x + dx, 7, z + dz, 653) * (bole - 1)), g = Math.max(LEVEL - 1, b.map.garden.top(x + dx + 0.5, z + dz + 0.5));
            for (int k = 0; k <= len; k++) {
                int at = y + bole + 1 - k;
                if (at <= g + 1) break;
                if (b.get(x + dx, at, z + dz).isAir()) b.put(x + dx, at, z + dz, leaves);
            }
        }
    }

    // ---- What grows ----

    private static final String[] MEADOW = {"dandelion", "poppy", "cornflower", "oxeye_daisy", "azure_bluet", "allium", "red_tulip", "white_tulip", "orange_tulip", "pink_tulip"};
    /** What grew nowhere but in one floor of the Abyss, each in a patch of its own here. */
    private static final String[] BELOW = {"ghost_grass", "stargrass", "comet_thistle", "asphodel", "citrine_grass", "fen_reeds", "edom_nettle", "russet_bone_grass"};

    private static void growths(Builder b, int[] tops) {
        long h = b.map.seed();
        Garden g = b.map.garden;
        for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) {
            long x = b.vx + lx, z = b.vz + lz;
            int top = tops[lz * 16 + lx];
            double roll = b.hash(x, 1, z, 660), thick = noise(h + 661, x / 17.0, z / 17.0);
            if (top < 0) {
                if (-top == LEVEL - 2 && b.get(x, LEVEL, z).isAir() && b.get(x, LEVEL - 1, z).is(Blocks.WATER) && thick > 0.55 && roll < 0.16) b.put(x, LEVEL, z, Blocks.LILY_PAD.defaultBlockState());
                continue;
            }
            BlockState on = b.get(x, top, z);
            if (!b.get(x, top + 1, z).isAir() || Math.hypot(x, z) < 12) continue;
            double river = g.toRiver(x + 0.5, z + 0.5) - Garden.half(Math.hypot(x, z));
            if (on.is(AbyssBlocks.GOLD_SAND.get())) {
                if (river < 2.5 && thick > 0.52 && roll < 0.5) for (int k = 1; k <= 2 + (int) (roll * 4); k++) b.put(x, top + k, z, Blocks.SUGAR_CANE.defaultBlockState());
                continue;
            }
            if (!on.is(AbyssBlocks.GARDEN_TURF.get())) continue;
            // The path is kept clear.
            if (Math.abs(x) <= 2 && z > 0 && z < Garden.DOOR + 9) continue;
            boolean kept = Math.abs(x) < 10 && z > 0 && z < Garden.DOOR + 10;
            double flowers = noise(h + 662, x / 23.0, z / 23.0), sort = noise(h + 663, x / 31.0, z / 31.0), below = noise(h + 664, x / 19.0, z / 19.0);
            if (below > 0.8 && !kept) {
                if (roll < 0.45) b.put(x, top + 1, z, block(BELOW[(int) Math.floorMod(Math.floorDiv(x, 40) * 3 + Math.floorDiv(z, 40) * 5, (long) BELOW.length)]));
            } else if (flowers > 0.6 && roll < 0.34) {
                String f = MEADOW[Math.clamp((int) (sort * 1.6 * MEADOW.length - 0.3 * MEADOW.length + (b.hash(x, 2, z, 660) - 0.5) * 3), 0, MEADOW.length - 1)];
                b.put(x, top + 1, z, block(river < 12 && b.hash(x, 3, z, 660) < 0.5 ? b.hash(x, 4, z, 660) < 0.5 ? "blue_orchid" : "lily_of_the_valley" : f));
            } else if (roll < (river < 30 ? 0.62 : 0.3) * (0.35 + thick)) {
                if (!kept && b.hash(x, 5, z, 660) < (river < 30 ? 0.22 : 0.07) && b.get(x, top + 2, z).isAir()) {
                    Block tall = b.hash(x, 6, z, 660) < 0.9 ? Blocks.TALL_GRASS : sort > 0.5 ? Blocks.PEONY : Blocks.ROSE_BUSH;
                    b.put(x, top + 1, z, tall.defaultBlockState());
                    b.put(x, top + 2, z, tall.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
                } else b.put(x, top + 1, z, (b.hash(x, 7, z, 660) < 0.12 ? Blocks.FERN : Blocks.SHORT_GRASS).defaultBlockState());
            } else if (!kept && sort > 0.66 && roll > 0.985) b.put(x, top + 1, z, Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(BlockStateProperties.AGE_3, 3));
            else if (!kept && sort < 0.3 && roll > 0.993) b.put(x, top + 1, z, (b.hash(x, 8, z, 660) < 0.5 ? Blocks.MELON : Blocks.PUMPKIN).defaultBlockState());
        }
    }
}
