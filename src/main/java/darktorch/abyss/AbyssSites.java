package darktorch.abyss;

import darktorch.DarkFluids;
import darktorch.abyss.AbyssGenerator.Builder;
import darktorch.abyss.AbyssMap.Island;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The built things of the Abyss: what stands in the level middle of an island. Each chunk builds the part inside it. */
final class AbyssSites {
    private AbyssSites() {}

    static void build(Builder b, Island i) {
        double reach = AbyssMap.flat(i.kind()) + 4;
        if (reach == 4) return;
        Site s = new Site(b, i);
        switch (i.kind()) {
            case ARRIVAL -> arrival(s);
            case POOL -> pool(s);
            case REMNANT -> {
                switch (AbyssPlaces.remnant(i)) {
                    case 0 -> throne(s);
                    case 1 -> doorway(s);
                    case 2 -> stair(s);
                    case 3 -> table(s);
                    case 4 -> colonnade(s);
                    default -> casts(s);
                }
            }
            case STACKS -> stacks(s);
            case CAMP -> camp(s);
            default -> {}
        }
    }

    static BlockState block(String id) {
        return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("darktorch", id)).defaultBlockState();
    }

    /** Places blocks round an island's middle, turned a quarter turn or more by its hash. dy 1 is the first block above the ground. */
    static final class Site {
        final Builder b;
        final Island i;
        final long x, z;
        final int y, turn;

        Site(Builder b, Island i) {
            this.b = b;
            this.i = i;
            x = (long) Math.floor(i.x());
            z = (long) Math.floor(i.z());
            y = (int) Math.floor(i.y());
            turn = (int) (AbyssMap.unit(i.hash(), 61) * 4);
        }

        long wx(int dx, int dz) {
            return x + switch (turn) { case 0 -> dx; case 1 -> -dz; case 2 -> -dx; default -> dz; };
        }

        long wz(int dx, int dz) {
            return z + switch (turn) { case 0 -> dz; case 1 -> dx; case 2 -> -dz; default -> -dx; };
        }

        Direction face(Direction d) {
            for (int k = 0; k < turn; k++) d = d.getClockWise();
            return d;
        }

        void set(int dx, int dy, int dz, BlockState s) {
            b.put(wx(dx, dz), y + dy, wz(dx, dz), s);
        }

        void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) {
            for (int dx = x0; dx <= x1; dx++) for (int dy = y0; dy <= y1; dy++) for (int dz = z0; dz <= z1; dz++) set(dx, dy, dz, s);
        }

        void stairs(int dx, int dy, int dz, String id, Direction up) {
            set(dx, dy, dz, block(id).setValue(StairBlock.FACING, face(up)));
        }

        double roll(int a, int c, int n) {
            return AbyssMap.unit(AbyssMap.mix(i.hash(), a, c, n), 0);
        }

        /** Clears whatever stands over a rectangle, down to the ash lying on its floor. */
        void clear(int x0, int z0, int x1, int z1, int up) {
            fill(x0, 2, z0, x1, up, z1, Blocks.AIR.defaultBlockState());
        }

        void chest(int dx, int dy, int dz, Direction facing, String table) {
            b.chest(wx(dx, dz), y + dy, wz(dx, dz), face(facing), table);
        }
    }

    private static final Direction N = Direction.NORTH, S = Direction.SOUTH, E = Direction.EAST, W = Direction.WEST;

    /** The way home: a ring laid flat in the ash like a fallen halo. Stand in it and it lifts you out (see AbyssRules). */
    private static void arrival(Site s) {
        for (int dx = -5; dx <= 5; dx++)
            for (int dz = -5; dz <= 5; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 4.6) continue;
                s.set(dx, 0, dz, d > 3.4 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : d > 2.4 ? block("inscribed_halo_stone") : block("polished_crownstone"));
                for (int k = 1; k < 4; k++) s.set(dx, k, dz, Blocks.AIR.defaultBlockState());
            }
    }

    private static void pool(Site s) {
        double wide = 2.6 + 2 * AbyssMap.unit(s.i.hash(), 62);
        for (int dx = -7; dx <= 7; dx++)
            for (int dz = -7; dz <= 7; dz++) {
                double d = Math.hypot(dx, dz) + (AbyssMap.noise(s.i.hash() + 63, dx / 2.5, dz / 2.5) - 0.5) * 1.8;
                if (d > wide + 1.8) continue;
                s.set(dx, -3, dz, block("crownstone"));
                s.set(dx, -2, dz, block("crownstone"));
                if (d <= wide) {
                    s.set(dx, -1, dz, d < wide - 1.4 ? DarkFluids.BRIGHTWATER_BLOCK.get().defaultBlockState() : block("crownstone"));
                    s.set(dx, 0, dz, DarkFluids.BRIGHTWATER_BLOCK.get().defaultBlockState());
                } else {
                    s.set(dx, -1, dz, block("crownstone"));
                    s.set(dx, 0, dz, block("polished_crownstone"));
                }
            }
    }

    private static void throne(Site s) {
        // A dais of three steps, and one high-backed seat facing the void.
        s.clear(-4, -4, 4, 4, 12);
        for (int k = 0; k < 3; k++) {
            int r = 4 - k;
            s.fill(-r, 1 + k, -r, r, 1 + k, r - k, block("polished_crownstone"));
            for (int dx = -r; dx <= r; dx++) s.stairs(dx, 1 + k, r - k, "crownstone_brick_stairs", N);
        }
        // Wide enough for something far bigger than you, its arms reaching forward to the edge of the dais.
        for (int dx = -1; dx <= 1; dx++) s.stairs(dx, 4, -1, "halo_stone_stairs", N);
        for (int side = -2; side <= 2; side += 4) {
            s.fill(side, 4, -1, side, 5, 1, block("crownstone_bricks"));
            s.set(side, 6, 1, block("halo_stone"));
            s.set(side, 9, -2, block("halo_stone"));
        }
        s.fill(-2, 4, -2, 2, 8, -2, block("crownstone_bricks"));
        s.fill(-1, 6, -2, 1, 8, -2, block("inscribed_halo_stone"));
        s.fill(-1, 9, -2, 1, 9, -2, block("halo_stone"));
        s.fill(0, 10, -2, 0, 11, -2, block("halo_stone"));
    }

    private static void doorway(Site s) {
        s.clear(-3, -2, 3, 2, 8);
        s.fill(-3, 0, -2, 3, 0, 2, block("crownstone_bricks"));
        s.fill(-2, 1, 0, -2, 5, 0, block("halo_stone"));
        s.fill(2, 1, 0, 2, 5, 0, block("halo_stone"));
        s.fill(-1, 6, 0, 1, 6, 0, block("inscribed_halo_stone"));
        s.set(-3, 1, 0, block("halo_stone"));
        s.set(3, 1, 0, block("halo_stone"));
        s.set(-2, 6, 0, block("halo_stone"));
        s.set(2, 6, 0, block("halo_stone"));
        s.set(0, 7, 0, block("halo_stone"));
        for (int dx = -1; dx <= 1; dx++) s.set(dx, 1, 0, block("crownstone_brick_slab"));
    }

    private static void stair(Site s) {
        s.clear(-2, -8, 2, 8, 16);
        for (int k = 0; k < 13; k++) {
            int width = k > 10 ? 0 : 1;
            for (int dx = -1; dx <= width; dx++) {
                if (k > 8 && s.roll(dx, k, 1) < 0.35) continue;
                s.stairs(dx, 1 + k, 7 - k, "crownstone_brick_stairs", N);
                if (k > 0) s.set(dx, k, 7 - k, block("crownstone_bricks"));
            }
            if (k < 6) for (int y = 1; y < k; y++) s.fill(-1, y, 7 - k, 1, y, 7 - k, block("crownstone_bricks"));
        }
    }

    private static void table(Site s) {
        s.clear(-3, -7, 3, 7, 4);
        for (int dz = -5; dz <= 5; dz++) {
            for (int dx = -1; dx <= 0; dx++) {
                s.set(dx, 1, dz, Math.abs(dz) == 5 || dz == 0 ? block("crownstone_brick_wall") : Blocks.AIR.defaultBlockState());
                s.set(dx, 2, dz, block("crownstone_slab").setValue(SlabBlock.TYPE, SlabType.TOP));
                double set = s.roll(dx, dz, 2);
                if (set < 0.3) s.set(dx, 3, dz, Blocks.CANDLE.defaultBlockState());
                else if (set < 0.75) s.set(dx, 3, dz, block("pale_ash").setValue(PaleAshBlock.LAYERS, 1 + (int) (set * 3)));
                else if (set < 0.85) s.set(dx, 3, dz, Blocks.FLOWER_POT.defaultBlockState());
            }
            if (dz % 2 == 0 && Math.abs(dz) < 5) {
                if (s.roll(9, dz, 3) < 0.85) s.stairs(-3, 1, dz, "crownwood_stairs", W);
                if (s.roll(8, dz, 3) < 0.85) s.stairs(2, 1, dz, "crownwood_stairs", E);
            }
        }
        // One guest never left.
        if (s.roll(7, 7, 3) < 0.6) {
            BlockState guest = block("ash_cast").setValue(AshCastBlock.FACING, s.face(N));
            s.set(0, 1, 7, guest);
            s.set(0, 2, 7, guest.setValue(AshCastBlock.HALF, DoubleBlockHalf.UPPER));
        }
        s.stairs(-1, 1, -7, "halo_stone_stairs", N);
        s.stairs(0, 1, -7, "halo_stone_stairs", N);
    }

    private static void colonnade(Site s) {
        for (int side = -1; side <= 1; side += 2)
            for (int k = -2; k <= 2; k++) {
                int dx = side * 4, dz = k * 4, high = s.roll(dx, dz, 4) < 0.3 ? 2 + (int) (s.roll(dx, dz, 5) * 3) : 8;
                if (Math.abs(dz) > 7 && s.i.r() < 17) continue;
                s.fill(dx - 1, 0, dz - 1, dx + 1, 0, dz + 1, block("polished_crownstone"));
                s.set(dx, 1, dz, block("halo_stone"));
                s.fill(dx, 2, dz, dx, high, dz, block("polished_crownstone"));
                if (high == 8) {
                    s.fill(dx - 1, 9, dz - 1, dx + 1, 9, dz + 1, block("crownstone_brick_slab"));
                    s.set(dx, 9, dz, block("halo_stone"));
                    s.set(dx, 10, dz, block("crownstone_brick_slab"));
                } else s.set(dx + side, 1, dz + 1, block("crownstone_brick_slab"));
            }
    }

    private static void casts(Site s) {
        int n = 2 + (int) (AbyssMap.unit(s.i.hash(), 64) * 4);
        for (int k = 0; k < n; k++) {
            // A line of them, all walking the same way.
            int dx = (int) Math.round((s.roll(k, 1, 6) - 0.5) * 3), dz = -5 + k * 2 + (int) (s.roll(k, 2, 6) * 2);
            s.set(dx, 0, dz, block("packed_ash"));
            s.set(dx, 3, dz, Blocks.AIR.defaultBlockState());
            for (int y = 3; y <= 5; y++) s.set(dx, y, dz, Blocks.AIR.defaultBlockState());
            BlockState cast = block("ash_cast").setValue(AshCastBlock.FACING, s.face(S));
            s.set(dx, 1, dz, cast);
            s.set(dx, 2, dz, cast.setValue(AshCastBlock.HALF, DoubleBlockHalf.UPPER));
        }
    }

    // ---- Chokmah ----

    /** A ruined library: long aisles of stone shelves, some fallen against each other like dominoes. */
    private static void stacks(Site s) {
        BlockState shelf = block("sage_shelf"), brick = block("sagestone_bricks");
        for (int dx = -22; dx <= 22; dx++)
            for (int dz = -20; dz <= 20; dz++)
                if (Math.hypot(dx, dz) < 23 && s.roll(dx, dz, 1) < 0.86) s.set(dx, 0, dz, block((dx + dz & 3) == 0 ? "sagestone_bricks" : "polished_sagestone"));
        for (int a = -3; a <= 3; a++) {
            int cx = a * 6;
            int half = (int) Math.sqrt(Math.max(0, 20 * 20 - cx * cx)) - 2;
            int high = 6 + (int) (s.roll(a, 0, 2) * 5);
            boolean fallen = a != 0 && s.roll(a, 1, 2) < 0.4;
            int lean = a > 0 ? 1 : -1;
            for (int dz = -half; dz <= half; dz++) {
                if (Math.abs(dz) < 3 || Math.floorMod(dz, 11) == 0) continue;
                double broken = AbyssMap.noise(s.i.hash() + 70 + a, dz / 4.0, 0);
                int top = (int) (high * (0.45 + 0.75 * broken));
                for (int y = 1; y <= Math.min(high, top); y++) {
                    int off = fallen ? lean * (y * 2 / 3) : 0;
                    boolean end = Math.floorMod(dz, 11) == 1 || Math.floorMod(dz, 11) == 10;
                    s.set(cx + off, y, dz, end ? brick : shelf);
                }
            }
        }
        // The reading place in the middle: a lectern, desks, and one tall lantern-stand of a dead lamp.
        boolean page = AbyssMap.unit(s.i.hash(), 65) < 0.34;
        BlockState lectern = Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, s.face(S)).setValue(LecternBlock.HAS_BOOK, page);
        s.b.put(s.wx(0, 0), s.y + 2, s.wz(0, 0), lectern, "minecraft:lectern", t -> {
            if (!page) return;
            t.store("Book", net.minecraft.world.item.ItemStack.CODEC, darktorch.relic.PageItem.page((int) Math.floorMod(s.i.hash() >>> 9, (long) darktorch.relic.PageItem.PAGES)));
        });
        s.fill(-1, 1, -1, 1, 1, 1, block("polished_sagestone"));
        for (int dx = -1; dx <= 1; dx++) s.stairs(dx, 1, 2, "sagestone_brick_stairs", N);
        s.chest(8, 1, 0, W, "chokmah_stacks");
        if (AbyssMap.unit(s.i.hash(), 66) < 0.5) s.chest(-14, 1, 0, E, "chokmah_stacks");
    }

    /** Someone's camp: a low ring of wall, a sloped roof against one side, and a lamp that truly shines. */
    private static void camp(Site s) {
        for (int dx = -7; dx <= 7; dx++)
            for (int dz = -7; dz <= 7; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 7.2 || d < 6.1 || dz > 5 && Math.abs(dx) < 2) continue;
                int high = 1 + (int) (AbyssMap.noise(s.i.hash() + 80, dx / 2.5, dz / 2.5) * 3.2);
                s.fill(dx, 0, dz, dx, high, dz, block("sagestone_bricks"));
            }
        // The lean-to.
        for (int dx = -3; dx <= 3; dx++) {
            for (int k = 0; k < 4; k++) s.stairs(dx, 4 - k, -5 + k, "starwood_stairs", N);
            s.set(dx, 1, -5, block("starwood_planks"));
            s.set(dx, 2, -5, block("starwood_planks"));
            s.set(dx, 3, -5, block("starwood_planks"));
        }
        s.fill(-3, 1, -4, -3, 2, -4, block("starwood_fence"));
        s.fill(3, 1, -4, 3, 2, -4, block("starwood_fence"));
        s.set(-1, 1, -4, Blocks.CARPET.gray().defaultBlockState());
        s.set(-1, 1, -3, Blocks.CARPET.gray().defaultBlockState());
        s.chest(1, 1, -4, S, "chokmah_camp");
        s.b.put(s.wx(2, -4), s.y + 1, s.wz(2, -4), Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP), "minecraft:barrel",
                t -> t.putString("LootTable", "darktorch:chests/chokmah_camp_barrel"));
        s.set(0, 0, 0, block("polished_sagestone"));
        s.set(0, 1, 0, block("vigil_lamp"));
        s.set(-2, 1, 1, block("stripped_starwood_log").setValue(RotatedPillarBlock.AXIS, s.face(E).getAxis()));
        s.set(2, 1, 1, block("stripped_starwood_log").setValue(RotatedPillarBlock.AXIS, s.face(S).getAxis()));
    }
}
