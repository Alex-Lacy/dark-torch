package darktorch.abyss;

import static darktorch.abyss.AbyssSites.block;

import darktorch.DarkFluids;
import darktorch.abyss.CityBuilder.Frame;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/** The kit of buildings that a Heart city's districts are put together from. Every one has its front towards +z. */
final class Buildings {
    private Buildings() {}

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final Direction N = Direction.NORTH, S = Direction.SOUTH, E = Direction.EAST, W = Direction.WEST;

    private static BlockState axis(String id, Direction.Axis a) {
        return block(id).setValue(RotatedPillarBlock.AXIS, a);
    }

    // ---- Houses ----

    /** A house of one to three floors. Its walls, posts, windows and roof are all chosen from its hash. */
    static void house(CityBuilder c, Frame f, int hw, int hd) {
        int floors = 1 + (int) (f.roll(1, 1, 1) * (hw > 3 ? 3 : 2.4)), look = (int) (f.roll(2, 1, 1) * 4);
        boolean flat = f.roll(3, 1, 1) < 0.25, jetty = look >= 2 && floors > 1 && !flat;
        BlockState post = look % 2 == 0 ? block("bethel_pillar") : block("stripped_heartwood_log"), low = look == 1 ? block("bethel_stone") : block("bethel_bricks"), high = look >= 2 ? block("polished_bethel_stone") : look == 1 ? block("bethel_stone") : block("bethel_bricks"),
                glass = block("amber_glass"), plank = block("heartwood_planks");
        for (int n = 0; n < floors; n++) {
            int y = n * 5;
            for (int x = -hw; x <= hw; x++)
                for (int z = -hd; z <= hd; z++) {
                    boolean ex = Math.abs(x) == hw, ez = Math.abs(z) == hd;
                    f.set(x, y, z, n == 0 && !ex && !ez ? plank : n == 0 ? block("polished_bethel_stone") : plank);
                    for (int up = 1; up <= 4; up++) {
                        BlockState s = AIR;
                        if (ex && ez) s = post;
                        else if (ex || ez) {
                            int along = ex ? z : x, reach = ex ? hd : hw;
                            boolean window = Math.floorMod(along + reach, 3) == (reach % 3 == 0 ? 0 : 2) && Math.abs(along) < reach - 0 && Math.abs(along) != reach;
                            s = window && (up == 2 || up == 3) ? glass : n == 0 ? low : high;
                        }
                        f.set(x, y + up, z, s);
                    }
                    if (ex || ez) f.set(x, y + 5, z, axis("stripped_heartwood_log", ex ? Direction.Axis.Z : Direction.Axis.X));
                }
            if (n > 0) {
                f.fill(hw - 1, y - 4, -hd + 1, hw - 1, y, -hd + 1, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, S));
                // A balcony over the door.
                if (jetty && n == 1) for (int x = -2; x <= 2; x++) {
                    f.slab(x, y, hd + 1, "heartwood_slab", true);
                    f.set(x, y + 1, hd + 1, block("heartwood_fence"));
                    if (x == 0) f.fill(0, y + 1, hd, 0, y + 2, hd, AIR);
                }
            }
            furnish(c, f, n, y, hw, hd);
        }
        // The door, under a little arch, with a light over it.
        if (c.alive || f.roll(6, 1, 1) < 0.4) f.door(0, 1, hd, N);
        else f.fill(0, 1, hd, 0, 2, hd, AIR);
        f.stairs(0, 3, hd, "bethel_brick_stairs", f.roll(4, 1, 1) < 0.5 ? E : W, true);
        for (int side = -1; side <= 1; side += 2) f.fill(side, 1, hd, side, 3, hd, block("bethel_pillar"));
        f.stairs(0, 0, hd + 1, "polished_bethel_stone_stairs", N, false);
        f.set(0, 0, hd + 1, block("polished_bethel_stone"));
        if (!(jetty)) f.lantern(0, 4, hd + 1, true);
        if (!jetty) f.stairs(0, 5, hd + 1, "gilded_tile_stairs", N, false);
        int top = floors * 5;
        if (flat) {
            f.fill(-hw, top, -hd, hw, top, hd, plank);
            for (int x = -hw; x <= hw; x++) for (int z = -hd; z <= hd; z++) if (Math.abs(x) == hw || Math.abs(z) == hd) f.set(x, top + 1, z, Math.abs(x) == hw && Math.abs(z) == hd ? block("chiseled_bethel_stone") : block("bethel_brick_wall"));
            f.fill(hw - 1, top - 4, -hd + 1, hw - 1, top, -hd + 1, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, S));
            // Somebody grew things up here.
            for (int k = 0; k < 5; k++) {
                int x = (int) (f.roll(k, 1, 20) * (hw * 2 - 1)) - hw + 1, z = (int) (f.roll(k, 2, 20) * (hd * 2 - 1)) - hd + 1;
                if (x == hw - 1 && z == -hd + 1) continue;
                f.set(x, top + 1, z, block("sun_moss"));
                f.set(x, top + 2, z, k % 2 == 0 ? block("heartwood_leaves") : Blocks.DEAD_BUSH.defaultBlockState());
            }
            return;
        }
        f.moved(0, top, 0, 0).gable(hw, hd, 0, high);
        f.fill(hw - 1, top, -hd + 2, hw - 1, top + hw + 3, -hd + 2, block("bethel_bricks"));
        f.set(hw - 1, top + hw + 4, -hd + 2, block("bethel_brick_wall"));
        if (hw > 3) for (int side = -1; side <= 1; side += 2) f.set(0, top + hw - 1, side * hd, glass);
    }

    private static void furnish(CityBuilder c, Frame f, int n, int y, int hw, int hd) {
        if (f.roll(n, 5, 5) < 0.85) f.lantern(0, y + 4, 0, true);
        double kind = f.roll(n, 6, 5);
        int back = -hd + 1, left = -hw + 1;
        if (n > 0 || kind < 0.3) {
            // Somewhere to sleep, long since made and left.
            f.set(left, y + 1, back, block("heartwood_slab"));
            f.set(left, y + 1, back + 1, block("heartwood_slab"));
            f.set(left, y + 2, back, Blocks.CARPET.pick(net.minecraft.world.item.DyeColor.WHITE).defaultBlockState());
            f.set(left, y + 2, back + 1, Blocks.CARPET.pick(net.minecraft.world.item.DyeColor.YELLOW).defaultBlockState());
        } else if (kind < 0.65) {
            f.set(left + 1, y + 1, 0, block("heartwood_fence"));
            // Some have a cloth on them. The bare ones have a wooden top, with room for something to stand there.
            if (f.roll(n, 9, 5) < 0.6) f.set(left + 1, y + 2, 0, Blocks.CARPET.pick(net.minecraft.world.item.DyeColor.YELLOW).defaultBlockState());
            else {
                f.slab(left + 1, y + 1, 0, "heartwood_slab", true);
                f.table(left + 1, y + 2, 0);
            }
            f.stairs(left, y + 1, 0, "heartwood_stairs", W, false);
            f.set(left, y + 1, back, Blocks.SMOKER.defaultBlockState());
            f.set(left + 1, y + 1, back, Blocks.WATER_CAULDRON.defaultBlockState().setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, 2));
        } else for (int z = back; z <= back + 2 && z < hd; z++) f.fill(left, y + 1, z, left, y + 2 + (z & 1), z, Blocks.BOOKSHELF.defaultBlockState());
        double extra = f.roll(n, 7, 5);
        if (extra < 0.32) f.chest(hw - 1, y + 1, hd - 1, W, c.alive ? "tiferet_house" : "tiferet_dead");
        else if (extra < 0.6) f.set(hw - 1, y + 1, hd - 1, Blocks.DECORATED_POT.defaultBlockState());
        else if (extra < 0.75) f.set(hw - 1, y + 1, hd - 1, Blocks.LOOM.defaultBlockState());
        if (!c.alive && f.roll(n, 8, 5) < 0.5) f.set(left, y + 4, back, Blocks.COBWEB.defaultBlockState());
    }

    /** A tall round house with a pointed roof. */
    static void towerHouse(CityBuilder c, Frame f) {
        int high = 12 + (int) (f.roll(1, 2, 1) * 2) * 5;
        for (int x = -4; x <= 4; x++)
            for (int z = -4; z <= 4; z++) {
                double d = Math.hypot(x, z);
                if (d > 4.4) continue;
                f.set(x, 0, z, block("heartwood_planks"));
                for (int up = 1; up <= high; up++) {
                    boolean wall = d > 3.4, floor = up % 5 == 0;
                    int least = Math.min(Math.abs(x), Math.abs(z));
                    f.set(x, up, z, wall ? floor ? block("polished_bethel_stone") : least == 0 && up % 5 > 1 && up % 5 < 4 ? block("amber_glass") : f.roll(9, 9, 9) < 0.5 ? block("bethel_bricks") : block("bethel_stone") : floor ? block("heartwood_planks") : AIR);
                }
            }
        f.fill(0, 1, -3, 0, high - 1, -3, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, S));
        f.fill(0, 1, 4, 0, 2, 4, AIR);
        f.lantern(0, 4, 5, true);
        f.set(0, 5, 5, block("bethel_brick_slab"));
        for (int up = 4; up < high; up += 5) f.lantern(1, up, 1, true);
        f.chest(-2, high / 5 * 5 + 1 > high - 2 ? 6 : high / 5 * 5 + 1, 1, E, c.alive ? "tiferet_house" : "tiferet_dead");
        for (int k = 0; k < 16; k++) f.set((int) Math.round(Math.cos(k * Math.PI / 8) * 5), high, (int) Math.round(Math.sin(k * Math.PI / 8) * 5), k % 2 == 0 ? block("chiseled_bethel_stone") : block("polished_bethel_stone"));
        f.cone(5.7, high + 1, 1.9);
    }

    // ---- Districts ----

    /** A trial court: a sunk ring round a brazen bowl, two rows of seats, and the four angels it belongs to. */
    static void court(CityBuilder c, Frame f, CityPlan.Lot l) {
        for (int x = -14; x <= 14; x++)
            for (int z = -14; z <= 14; z++) {
                double d = Math.hypot(x, z), a = Math.atan2(z, x);
                if (d > 14.4) continue;
                BlockState s = d < 1.5 ? c.mosaic() : d > 12.5 && d < 13.6 ? block("chiseled_bethel_stone") : d < 13 && Math.abs(Math.sin(a * 3)) < 0.9 / Math.max(1, d) ? c.mosaic() : d < 4.6 && d > 3.5 || d < 9.1 && d > 8 ? block("polished_bethel_stone") : (x + z & 1) == 0 ? block("bethel_stone") : block("bethel_bricks");
                f.set(x, 0, z, s);
                for (int up = 1; up < 7; up++) f.set(x, up, z, AIR);
                // Low seats at the corners between the angels, leaving a way in on each side.
                if (d > 13.4 && Math.abs(Math.abs(x) - Math.abs(z)) < 9) f.stairs(x, 1, z, "bethel_brick_stairs", Math.abs(x) > Math.abs(z) ? x > 0 ? E : W : z > 0 ? S : N, false);
            }
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {
            f.column(sx * 10, sz * 10, 1, 6);
            // Under each light, the lamp that hangs unlit by the crypt's door.
            f.set(sx * 10, 7, sz * 10, AbyssBlocks.TRIAL_LAMP.get().defaultBlockState());
            f.set(sx * 10, 8, sz * 10, c.lamp());
        }
        int[] at = f.at(0, 0);
        double[] w = c.h.out(at[0], at[1]);
        c.b.put((long) w[0], f.y + 1, (long) w[1], block("brazen_bowl"));
        f.set(0, 0, 0, block("chiseled_bethel_stone"));
        if (c.alive) f.chest(0, 1, -14, S, "tiferet_court");
    }

    /** Two rows of arches with a street between them, and stalls under both. */
    static void market(CityBuilder c, Frame f) {
        BlockState[] cloth = {Blocks.WOOL.pick(net.minecraft.world.item.DyeColor.YELLOW).defaultBlockState(), Blocks.WOOL.pick(net.minecraft.world.item.DyeColor.WHITE).defaultBlockState(), Blocks.WOOL.pick(net.minecraft.world.item.DyeColor.ORANGE).defaultBlockState(), Blocks.WOOL.pick(net.minecraft.world.item.DyeColor.RED).defaultBlockState()};
        f.fill(-10, 0, -6, 10, 0, 6, block("polished_bethel_stone"));
        for (int side = -1; side <= 1; side += 2) {
            for (int x = -10; x <= 10; x++) {
                for (int up = 1; up <= 6; up++) f.set(x, up, side * 6, x % 5 == 0 ? block("bethel_pillar") : up > 1 && up < 5 && Math.floorMod(x, 5) % 5 > 1 && Math.floorMod(x, 5) < 4 ? block("amber_glass") : block("bethel_bricks"));
                for (int z = 3; z <= 6; z++) f.set(x, 7, side * z, block("bethel_bricks"));
                for (int k = 0; k < 4; k++) f.stairs(x, 8 + k / 2 * 1, side * (3 + k), "gilded_tile_stairs", k < 2 ? side > 0 ? S : N : side > 0 ? N : S, false);
            }
            for (int x = -10; x <= 10; x += 5) {
                f.column(x, side * 3, 1, 6);
                if (x < 10) f.arch(x, side * 3, x + 5, side * 3, 6);
                if (x == 10) continue;
                int own = (int) (f.roll(x, side, 6) * 4);
                // A counter with something still on it, under a striped awning.
                for (int k = 1; k <= 4; k++) {
                    f.set(x + k, 1, side * 4, k == 2 ? Blocks.BARREL.defaultBlockState() : axis("stripped_heartwood_log", Direction.Axis.X));
                    f.set(x + k, 4, side * 2, k % 2 == 0 ? cloth[own] : cloth[1]);
                    f.set(x + k, 5, side * 3, k % 2 == 0 ? cloth[own] : cloth[1]);
                    if (f.roll(x + k, side, 7) < 0.4) f.set(x + k, 2, side * 4, new BlockState[] {Blocks.DECORATED_POT.defaultBlockState(), Blocks.CAKE.defaultBlockState(), Blocks.CANDLE.defaultBlockState(), Blocks.FLOWER_POT.defaultBlockState()}[(int) (f.roll(x + k, side, 8) * 4)]);
                    else if (k != 2) f.table(x + k, 2, side * 4);
                }
                if (f.roll(x, side, 9) < 0.45) f.chest(x + 3, 1, side * 5, side > 0 ? N : S, c.alive ? "tiferet_house" : "tiferet_dead");
                f.lantern(x + 2, 6, side * 5, true);
            }
        }
        f.set(0, 1, 0, block("chiseled_bethel_stone"));
        f.fill(0, 2, 0, 0, 5, 0, block("bethel_pillar"));
        f.set(0, 6, 0, c.lamp());
    }

    /** A covered walk round a garden, with a tree in the middle. */
    static void cloister(CityBuilder c, Frame f) {
        for (int x = -9; x <= 9; x++)
            for (int z = -9; z <= 9; z++) {
                int edge = Math.max(Math.abs(x), Math.abs(z)), least = Math.min(Math.abs(x), Math.abs(z));
                f.set(x, 0, z, edge < 5 ? least == 0 ? block("polished_bethel_stone") : block("sun_moss") : (x + z & 1) == 0 ? block("polished_bethel_stone") : block("bethel_bricks"));
                if (edge == 9) for (int up = 1; up <= 5; up++) f.set(x, up, z, least == 9 ? block("bethel_pillar") : least % 4 == 0 && least > 0 && (up == 2 || up == 3) ? block("amber_glass") : block("bethel_bricks"));
                if (edge > 5 && edge < 9) f.set(x, 5, z, block("heartwood_planks"));
                if (edge >= 5) f.set(x, 6, z, edge == 9 || edge == 5 ? block("chiseled_bethel_stone") : block("gilded_tiles"));
                if (edge == 7 && least < 7) f.slab(x, 7, z, "gilded_tile_slab", false);
                if (edge < 5 && least > 1 && f.roll(x, z, 11) < 0.25) f.set(x, 1, z, f.roll(x, z, 12) < 0.5 ? Blocks.DANDELION.defaultBlockState() : Blocks.OXEYE_DAISY.defaultBlockState());
            }
        for (int k = -5; k <= 5; k += 5) for (int side = -5; side <= 5; side += 10) {
            f.column(k, side, 1, 5);
            f.column(side, k, 1, 5);
            if (k < 5) {
                f.arch(k, side, k + 5, side, 5);
                f.arch(side, k, side, k + 5, 5);
            }
        }
        // Cells along the back, each with a bench and a niche.
        for (int x = -6; x <= 6; x += 4) {
            f.stairs(x, 1, -8, "heartwood_stairs", N, false);
            f.lantern(x, 4, 7, true);
            f.lantern(x, 4, -7, true);
        }
        f.fill(-1, 1, 9, 1, 3, 9, AIR);
        f.tree(0, 0);
        // In the moss of the garden, by the path to the door.
        if (f.roll(0, 0, 13) < 0.25) {
            f.set(1, 1, 3, AIR);
            f.lay(1, 1, 3, "golden_link_tiferet");
        }
        f.chest(-8, 1, -8, S, c.alive ? "tiferet_house" : "tiferet_dead");
    }

    /** Four basins, one above another. */
    static void fountain(CityBuilder c, Frame f) {
        BlockState water = c.alive ? DarkFluids.BRIGHTWATER_BLOCK.get().defaultBlockState() : AIR;
        f.disc(7, 0, block("polished_bethel_stone"));
        int[] r = {6, 4, 2};
        for (int k = 0; k < 3; k++) {
            int y = k * 3;
            f.disc(r[k], y, block("bethel_bricks"));
            if (k > 0) f.fill(-1, y - 2, -1, 1, y - 1, 1, block("bethel_pillar"));
            f.disc(r[k] - 1, y + 1, water);
            f.ring(r[k], y + 1, y + 1, k == 0 ? block("chiseled_bethel_stone") : block("polished_bethel_stone"));
        }
        f.fill(0, 7, 0, 0, 9, 0, block("bethel_pillar"));
        f.set(0, 10, 0, c.gold());
        for (int k = 0; k < 6; k++) {
            double a = k * Math.PI / 3 + 0.5;
            f.fill((int) Math.round(Math.cos(a) * 6), 2, (int) Math.round(Math.sin(a) * 6), (int) Math.round(Math.cos(a) * 6), 3, (int) Math.round(Math.sin(a) * 6), block("bethel_brick_wall"));
            f.set((int) Math.round(Math.cos(a) * 6), 4, (int) Math.round(Math.sin(a) * 6), c.lamp());
        }
    }

    /** One long room of books. */
    static void scriptorium(CityBuilder c, Frame f) {
        hall(f, 5, 7, 9);
        for (int z = -5; z <= 5; z += 2) for (int side = -1; side <= 1; side += 2) {
            f.fill(side * 4, 1, z, side * 4, 4, z, Blocks.BOOKSHELF.defaultBlockState());
            f.fill(side * 3, 1, z, side * 3, 3, z, f.roll(z, side, 3) < 0.7 ? Blocks.BOOKSHELF.defaultBlockState() : AIR);
        }
        f.set(0, 1, -4, Blocks.LECTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LecternBlock.FACING, S));
        f.set(0, 1, -1, Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        f.table(0, 2, -1);
        f.set(0, 1, 2, Blocks.LECTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LecternBlock.FACING, S));
        for (int z = -4; z <= 4; z += 4) f.lantern(0, 8, z, true);
        f.chest(0, 1, -6, S, "tiferet_scriptorium");
    }

    /** Four walls, tall windows and a pitched roof. */
    private static void hall(Frame f, int hw, int hd, int high) {
        for (int x = -hw; x <= hw; x++)
            for (int z = -hd; z <= hd; z++) {
                boolean ex = Math.abs(x) == hw, ez = Math.abs(z) == hd;
                f.set(x, 0, z, block("polished_bethel_stone"));
                for (int up = 1; up <= high; up++) {
                    int along = ex ? z : x;
                    f.set(x, up, z, ex && ez ? block("bethel_pillar") : ex || ez ? up > 2 && up < high - 1 && along % 2 == 0 && Math.abs(along) < (ex ? hd : hw) ? block("amber_glass") : up == 1 || up == high ? block("polished_bethel_stone") : block("bethel_bricks") : AIR);
                }
            }
        for (int x = -1; x <= 1; x++) f.fill(x, 1, hd, x, x == 0 ? 4 : 3, hd, AIR);
        for (int side = -2; side <= 2; side += 4) f.fill(side, 1, hd, side, 4, hd, block("bethel_pillar"));
        for (int x = -hw; x <= hw; x++) for (int z = -hd; z <= hd; z += 4) if (Math.abs(x) < hw) f.set(x, high, z, axis("stripped_heartwood_log", Direction.Axis.X));
        f.moved(0, high + 1, 0, 0).gable(hw, hd, 0, block("bethel_bricks"));
    }

    static void belfry(CityBuilder c, Frame f) {
        int high = 30;
        for (int x = -4; x <= 4; x++)
            for (int z = -4; z <= 4; z++) {
                int edge = Math.max(Math.abs(x), Math.abs(z)), least = Math.min(Math.abs(x), Math.abs(z)), in = 3;
                f.set(x, 0, z, block("polished_bethel_stone"));
                for (int up = 1; up <= high; up++) {
                    boolean foot = up < 4;
                    if (edge > (foot ? 4 : in)) continue;
                    BlockState s = edge == (foot ? 4 : in) || foot && edge == 3 ? least >= in ? block("bethel_pillar") : up % 8 == 0 ? block("polished_bethel_stone") : block("bethel_bricks") : up % 8 == 0 && up < 25 ? block("heartwood_planks") : AIR;
                    if (edge == in && least < 2 && up > 24 && up < 29) s = AIR;
                    if (edge == in && least == 0 && up % 8 > 2 && up % 8 < 6 && up < 24 && !foot) s = block("amber_glass");
                    f.set(x, up, z, s);
                }
            }
        f.fill(0, 1, -2, 0, 24, -2, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, S));
        f.fill(0, 1, 3, 0, 3, 4, AIR);
        f.set(0, 28, 0, axis("stripped_heartwood_log", Direction.Axis.X));
        f.set(0, 27, 0, Blocks.BELL.defaultBlockState().setValue(net.minecraft.world.level.block.BellBlock.ATTACHMENT, net.minecraft.world.level.block.state.properties.BellAttachType.CEILING));
        for (int k = -4; k <= 4; k++) for (int side = -4; side <= 4; side += 8) {
            f.set(k, high, side, block("chiseled_bethel_stone"));
            f.set(side, high, k, block("chiseled_bethel_stone"));
        }
        for (int up = 7; up < 25; up += 8) f.lantern(1, up, 1, true);
        f.cone(4.8, high + 1, 2.4);
    }

    /** Half a bowl of steps looking at a stage. */
    static void theatre(CityBuilder c, Frame f) {
        for (int x = -10; x <= 10; x++)
            for (int z = -8; z <= 8; z++) {
                double d = Math.hypot(x, z - 7);
                f.set(x, 0, z, block("polished_bethel_stone"));
                if (d > 15 || z > 6) continue;
                int up = (int) Math.max(0, (d - 5) / 1.6);
                if (up == 0 || Math.abs(x) == 0 && d < 14) {
                    for (int k = 1; k <= up; k++) f.set(x, k, z, block("bethel_bricks"));
                    if (up > 0) f.stairs(x, up, z, "polished_bethel_stone_stairs", N, false);
                    continue;
                }
                for (int k = 1; k < up; k++) f.set(x, k, z, block("bethel_bricks"));
                f.slab(x, up, z, (int) ((d - 5) / 0.8) % 2 == 0 ? "bethel_brick_slab" : "polished_bethel_stone_slab", (int) ((d - 5) / 0.8) % 2 != 0);
            }
        for (int x = -6; x <= 6; x++) {
            f.fill(x, 1, 7, x, 1, 8, block("heartwood_planks"));
            if (x % 3 == 0) f.column(x, 8, 2, 5);
            f.set(x, 7, 8, x % 3 == 0 ? c.gold() : block("chiseled_bethel_stone"));
        }
        for (int side = -1; side <= 1; side += 2) f.set(side * 6, 2, 7, c.lamp());
    }

    /** Clipped hedges round three pairs of statues. */
    static void garden(CityBuilder c, Frame f) {
        for (int x = -9; x <= 9; x++)
            for (int z = -6; z <= 6; z++) {
                int a = Math.abs(x), b = Math.abs(z);
                boolean path = b < 2 || a % 6 < 2 && a > 1 && a < 5 || a < 2;
                f.set(x, 0, z, path ? block("polished_bethel_stone") : block("sun_moss"));
                if (a == 9 && b > 1 || b == 6) f.set(x, 1, z, a % 3 == 0 && b == 6 ? block("bethel_brick_wall") : c.alive ? block("heartwood_leaves") : Blocks.DEAD_BUSH.defaultBlockState());
                if (a == 3 && b == 4) f.fill(x, 1, z, x, 4, z, c.alive ? block("heartwood_leaves") : block("heartwood_log"));
                if (!path && f.roll(x, z, 13) < 0.2) f.set(x, 1, z, Blocks.DANDELION.defaultBlockState());
            }
        for (int side = -1; side <= 1; side += 2) f.fill(side, 1, 6, side, 1, 6, block("chiseled_bethel_stone"));
        f.fill(0, 1, 6, 0, 1, 6, AIR);
        f.fill(0, 1, -6, 0, 1, -6, AIR);
        f.stairs(-8, 1, 0, "bethel_brick_stairs", W, false);
        f.stairs(8, 1, 0, "bethel_brick_stairs", E, false);
    }

    /** A street of small houses for the dead. */
    static void tombs(CityBuilder c, Frame f) {
        f.fill(-8, 0, -5, 8, 0, 5, block("bethel_stone"));
        for (int k = -1; k <= 1; k++) {
            int x0 = k * 5;
            f.fill(x0 - 2, 1, -4, x0 + 2, 4, 0, block("polished_bethel_stone"));
            f.fill(x0 - 1, 1, -3, x0 + 1, 3, 0, AIR);
            for (int side = -1; side <= 1; side += 2) f.column(x0 + side * 2, 1, 1, 4);
            for (int x = -2; x <= 2; x++) f.set(x0 + x, 5, 1, Math.abs(x) == 2 ? block("chiseled_bethel_stone") : block("bethel_bricks"));
            f.moved(x0, 5, -2, 0).gable(2, 2, 0, block("bethel_bricks"));
            f.fill(x0, 1, -3, x0, 1, -2, block("chiseled_bethel_stone"));
            f.slab(x0, 2, -3, "polished_bethel_stone_slab", false);
            f.slab(x0, 2, -2, "polished_bethel_stone_slab", false);
            if (f.roll(k, 1, 14) < 0.6) f.set(x0 + 1, 1, -3, Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.LIT, c.alive));
            if (f.roll(k, 2, 14) < 0.35) f.chest(x0 - 1, 1, -3, S, "tiferet_dead");
        }
    }

    /** The treasury: thick walls, two pairs of angels, and the city's reliquary at the end of a mosaic floor. */
    static void treasury(CityBuilder c, Frame f) {
        for (int x = -6; x <= 6; x++)
            for (int z = -7; z <= 7; z++) {
                int a = Math.abs(x), b = Math.abs(z);
                boolean wall = a > 4 && a <= 6 || b > 5;
                f.set(x, 0, z, wall ? block("bethel_bricks") : c.mosaic());
                for (int up = 1; up <= 9; up++) f.set(x, up, z, wall ? a == 6 && b == 7 ? block("bethel_pillar") : up % 4 == 1 ? block("polished_bethel_stone") : block("bethel_bricks") : up == 9 ? block("polished_bethel_stone") : AIR);
                if (a == 6 || b == 7) f.set(x, 10, z, (x + z & 1) == 0 ? block("chiseled_bethel_stone") : block("bethel_brick_slab"));
            }
        for (int z = 6; z <= 7; z++) for (int x = -1; x <= 1; x++) f.fill(x, 1, z, x, x == 0 ? 4 : 3, z, AIR);
        for (int side = -1; side <= 1; side += 2) {
            f.set(side * 2, 5, 7, c.gold());
            f.set(side * 4, 1, -4, Blocks.GOLD_BLOCK.defaultBlockState());
            f.set(side * 4, 2, -4, block("bethel_brick_slab"));
            f.fill(side * 4, 7, -4, side * 4, 7, -4, c.lamp());
            f.fill(side * 4, 7, 4, side * 4, 7, 4, c.lamp());
            f.set(side * 3, 1, -5, Blocks.GOLD_BLOCK.defaultBlockState());
        }
        f.fill(-1, 1, -5, 1, 1, -4, block("chiseled_bethel_stone"));
        f.chest(0, 2, -5, S, "tiferet_reliquary");
        f.dome(4, 10);
    }

    // ---- Landmarks ----

    /** A golden wheel within a wheel within a wheel, standing on a single foot. */
    static void wheel(CityBuilder c, Frame f) {
        f.disc(8, 0, block("polished_bethel_stone"));
        f.disc(5, 1, block("bethel_bricks"));
        f.disc(3.4, 2, block("polished_bethel_stone"));
        f.fill(0, 3, 0, 0, 14, 0, block("bethel_pillar"));
        int cy = 30;
        for (int x = -16; x <= 16; x++)
            for (int z = -16; z <= 16; z++)
                for (int y = -16; y <= 16; y++) {
                    double d = Math.sqrt(x * x + y * y + z * z);
                    if (d > 16 || d < 4 && d > 3.2) continue;
                    if (d < 3.3) {
                        f.set(x, cy + y, z, c.gold());
                        continue;
                    }
                    // Three rings, each tipped a different way.
                    boolean one = d > 14.6 && Math.abs(z) < 1.1, two = d > 10.6 && d < 12 && Math.abs(x * 0.6 + y * 0.8) < 1.0, three = d > 6.8 && d < 8.1 && Math.abs(y * 0.75 - z * 0.66) < 1.0;
                    boolean spoke = one || Math.abs(z) < 0.6 && (x == 0 && y < 0);
                    if (one || two || three) f.set(x, cy + y, z, (x + y + z) % 5 == 0 ? c.gold() : block("gilded_tiles"));
                    else if (spoke) f.set(x, cy + y, z, block("bethel_pillar"));
                }
    }

    /** A lamp-tower. Its light is a real one. */
    static void lighthouse(CityBuilder c, Frame f) {
        int high = 34;
        f.disc(8, 0, block("polished_bethel_stone"));
        for (int up = 1; up <= high; up++) {
            double r = 6.4 - up * 0.085;
            for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
                double d = Math.hypot(x, z), a = Math.floorMod((long) Math.floor(Math.atan2(z, x) * 6 / Math.PI + up * 0.32), 4);
                if (d > r + 0.3) continue;
                if (d > r - 1) f.set(x, up, z, a == 0 ? block("bethel_pillar") : up % 9 == 0 ? block("polished_bethel_stone") : a == 2 && up % 9 > 3 && up % 9 < 6 ? block("amber_glass") : block("bethel_bricks"));
                else f.set(x, up, z, up % 9 == 0 ? block("heartwood_planks") : AIR);
            }
            // A stair winds up the inside.
            f.set(0, up, -2, block("bethel_pillar"));
            f.set(0, up, -1, up < high ? Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, S) : block("polished_bethel_stone"));
        }
        f.fill(0, 1, 5, 0, 3, 7, AIR);
        f.disc(6, high + 1, block("polished_bethel_stone"));
        f.set(0, high + 1, -1, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, S));
        f.set(0, high + 1, -2, block("bethel_pillar"));
        f.ring(6, high + 2, high + 2, block("bethel_brick_wall"));
        for (int k = 0; k < 8; k++) f.column((int) Math.round(Math.cos(k * Math.PI / 4) * 4), (int) Math.round(Math.sin(k * Math.PI / 4) * 4), high + 2, 6);
        for (int y = 0; y < 5; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.sqrt(x * x + z * z + (y - 2) * (y - 2)) < 2.4) f.set(x, high + 3 + y, z, c.lamp());
        f.dome(4.6, high + 8);
    }

    /** A colossal hand, broken off at the wrist, palm up to the light. */
    static void hand(CityBuilder c, Frame f) {
        BlockState skin = block("polished_bethel_stone"), worn = block("bethel_stone"), seam = c.gold();
        f.disc(8, 0, block("sun_moss"));
        for (int up = -2; up <= 22; up++)
            for (int x = -9; x <= 9; x++)
                for (int z = -7; z <= 7; z++) {
                    double wrist = Math.hypot(x / 4.6, (z + 0.5) / 3.6), palm = Math.hypot(x / 7.2, z / 3.4) * (up < 9 || up > 21 ? 9 : 1);
                    boolean in = up < 11 ? wrist < 1 + up * 0.015 : palm < 1 - Math.pow(Math.max(0, up - 18) / 6.0, 2) * 0.2;
                    if (in) f.set(x, up, z, AbyssMap.noise(f.hash, x / 2.0 + up * 0.7 + 60, z / 2.0 + 60) > 0.86 ? seam : f.roll(x * 32 + z, up, 15) < 0.2 ? worn : skin);
                }
        double[][] fingers = {{-5.6, 14, 0.06}, {-2, 16, 0.02}, {1.8, 15, -0.02}, {5.4, 11, -0.08}};
        for (int n = 0; n < 4; n++) {
            double fx = fingers[n][0];
            boolean broken = f.roll(n, 1, 16) < 0.3;
            for (int k = 0; k < (broken ? 6 : (int) fingers[n][1]); k++) finger(f, fx - fingers[n][2] * k * 3, 22 + k * Math.cos(k * 0.055), k * k * 0.035, 1.75 - k * 0.03, skin, worn, k % 6 == 5);
        }
        for (int k = 0; k < 11; k++) finger(f, -7.5 - k * 0.55, 13 + k * 0.85, k * k * 0.03, 1.9 - k * 0.04, skin, worn, k % 5 == 4);
        f.fill(-1, 22, 0, 1, 22, 2, c.lamp());
    }

    private static void finger(Frame f, double x, double up, double z, double r, BlockState skin, BlockState worn, boolean joint) {
        for (int dx = -2; dx <= 2; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -2; dz <= 2; dz++)
            if (Math.sqrt(dx * dx + dy * dy + dz * dz) <= r + (joint ? 0.3 : 0)) f.set((int) Math.round(x) + dx, (int) Math.round(up) + dy, (int) Math.round(z) + dz, joint ? worn : skin);
    }

    /** A ship of stone, set on a wave of stone, with its sail full. */
    static void ship(CityBuilder c, Frame f) {
        for (int z = -14; z <= 14; z++) {
            double k = z / 14.0, half = 4.6 * Math.pow(Math.max(0, 1 - Math.pow(Math.abs(k), 2.6)), 0.7);
            int keel = 4 + (int) (Math.pow(Math.abs(k), 3) * 4), rail = 11 + (int) (Math.pow(Math.abs(k), 2) * 5);
            for (int x = -6; x <= 6; x++) {
                double wave = 3.5 + 1.6 * Math.sin(z * 0.6) - Math.abs(x) * 0.3;
                for (int up = 0; up <= wave; up++) if (Math.abs(z) < 13) f.set(x, up, z, up > wave - 1 ? block("polished_bethel_stone") : block("bethel_stone"));
                for (int up = keel; up <= rail; up++) {
                    double w = half * Math.pow((up - keel + 1.0) / (rail - keel + 1.0), 0.45);
                    if (Math.abs(x) > w) continue;
                    boolean hull = Math.abs(x) > w - 1.2 || up == keel;
                    if (hull) f.set(x, up, z, up == rail ? block("chiseled_bethel_stone") : up % 3 == 0 ? block("gilded_tiles") : block("bethel_bricks"));
                    else if (up == 9) f.set(x, up, z, block("heartwood_planks"));
                    else if (up > 9) f.set(x, up, z, AIR);
                }
            }
        }
        for (int m = -6; m <= 6; m += 12) {
            f.fill(0, 9, m, 0, 34, m, block("bethel_pillar"));
            for (int up = 14; up <= 31; up++) {
                double wide = 8 - Math.abs(up - 20) * 0.18, belly = 3.2 * Math.sin((up - 13) / 19.0 * Math.PI);
                for (int x = (int) -wide; x <= wide; x++) f.set(x, up, m + 1 + (int) Math.round(belly * Math.cos(x / wide * Math.PI / 2)), up == 14 || up == 31 ? c.gold() : Math.hypot(x, up - 22) < 3.4 ? block("gilded_tiles") : block("polished_bethel_stone"));
            }
            f.set(0, 35, m, c.lamp());
        }
        f.chest(0, 10, -11, S, c.alive ? "tiferet_house" : "tiferet_dead");
    }
}
