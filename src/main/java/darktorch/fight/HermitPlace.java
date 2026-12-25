package darktorch.fight;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The Great Hermit's reef, and the houses on it. Its two great ones are only blocks while they're sat on the ground: see {@link Hermit}. */
final class HermitPlace {
    private HermitPlace() {}

    /** How far out the reef goes, how far its middle is in front of the bathhouse, where the bell tower stands, and how far behind the row of shells is. */
    static final int REEF = 35, MIDDLE = 15, TOWER = 38, ROW = -13;
    /** Where in the row each shell lies, the smallest first. */
    static final int[] SHELLS = {13, 9, 4, -3, -11};

    /**
     * A house as it stands when it faces south: {@code x} to its left, {@code z} the way it faces. It can be put down facing any of the four
     * ways, on whatever block it's over.
     */
    static final class House {
        final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

        void set(int x, int y, int z, BlockState s) {
            blocks.put(new BlockPos(x, y, z), s);
        }

        void set(int x, int y, int z, Block b) {
            set(x, y, z, b.defaultBlockState());
        }

        void puts(ServerLevel level, BlockPos at, Direction way) {
            blocks.forEach((o, s) -> level.setBlock(at.offset(turned(o, way)), s.rotate(level, at, turn(way)), 2 | 16));
        }

        void lifts(ServerLevel level, BlockPos at, Direction way) {
            blocks.forEach((o, s) -> {
                if (!s.isAir()) level.setBlock(at.offset(turned(o, way)), Blocks.AIR.defaultBlockState(), 2 | 16);
            });
        }
    }

    static net.minecraft.world.level.block.Rotation turn(Direction way) {
        return switch (way) {
            case WEST -> net.minecraft.world.level.block.Rotation.CLOCKWISE_90;
            case NORTH -> net.minecraft.world.level.block.Rotation.CLOCKWISE_180;
            case EAST -> net.minecraft.world.level.block.Rotation.COUNTERCLOCKWISE_90;
            default -> net.minecraft.world.level.block.Rotation.NONE;
        };
    }

    static BlockPos turned(BlockPos o, Direction way) {
        return o.rotate(turn(way));
    }

    private static BlockState of(String id) {
        return BuiltInRegistries.BLOCK.getValue(DarkTorchMod.id(id)).defaultBlockState();
    }

    private static final double[] DOME = {3.65, 3.2, 2.3, 1.2};
    private static final Block[] DEAD = {Blocks.DEAD_BRAIN_CORAL_BLOCK, Blocks.DEAD_BUBBLE_CORAL_BLOCK, Blocks.DEAD_FIRE_CORAL_BLOCK, Blocks.DEAD_HORN_CORAL_BLOCK, Blocks.DEAD_TUBE_CORAL_BLOCK};

    static final House BATH = bath(), BELL = bell();

    /** The holes shaped like stars, as {x, z} of the wall each is in. A player can climb through any of them, and stand in it. */
    static final int[][] STARS = {{-10, -1}, {-4, -1}, {-3, -1}, {3, -1}, {4, -1}, {10, -1}};

    /** Three rooms side by side, each seven across, with a door on the front of each and a dome over it. */
    private static House bath() {
        House h = new House();
        BlockState white = of("whitewash"), blue = Blocks.GLAZED_TERRACOTTA.blue().defaultBlockState(), glass = Blocks.STAINED_GLASS.lightBlue().defaultBlockState(), brass = Blocks.END_ROD.defaultBlockState();
        for (int room = -1; room <= 1; room++) {
            int cx = room * 7, tall = room == 0 ? 6 : 4;
            for (int x = -3; x <= 3; x++) for (int z = -4; z <= 2; z++) {
                boolean wall = Math.abs(x) == 3 || z == -4 || z == 2, corner = Math.abs(x) == 3 && (z == -4 || z == 2);
                for (int y = 0; y <= tall; y++) {
                    if (!wall) {
                        h.set(cx + x, y, z, Blocks.AIR);
                        continue;
                    }
                    boolean door = z == 2 && Math.abs(x) <= 1 && y < 3, star = Math.abs(x) == 3 && z == -1 && (y == 1 || y == 2);
                    boolean points = Math.abs(x) == 3 && (z == -1 && y == 3 || (z == -2 || z == 0) && y == 2) || z == 2 && Math.abs(x) <= 1 && y == 3;
                    h.set(cx + x, y, z, door || star ? Blocks.AIR.defaultBlockState() : y == tall ? white : points ? blue : y == 0 ? Blocks.TUFF_BRICKS.defaultBlockState() : y == tall - 1 && !corner ? blue : white);
                }
                // The dome, with one star let into the top of it.
                double out = Math.hypot(x, z + 1);
                for (int up = 1; up <= 4; up++) if (out <= DOME[up - 1]) h.set(cx + x, tall + up, z, up < 4 && out <= DOME[up] - 0.9 ? Blocks.AIR.defaultBlockState() : up == 4 && out < 0.5 ? glass : white);
            }
            h.set(cx, tall + 5, -1, brass);
        }
        return h;
    }

    /** How high the coil can be on the bell's post. */
    static final double[] COILS = {1, 5.2, 9.4};
    static final int HIGH = 16;

    /** One room, seven across outside and all the way up, with a stair round the wall of it. */
    private static House bell() {
        House h = new House();
        BlockState stone = Blocks.STONE_BRICKS.defaultBlockState(), worn = Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), green = Blocks.CUT_COPPER.waxed().oxidized().defaultBlockState();
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            boolean wall = Math.max(Math.abs(x), Math.abs(z)) == 3, corner = Math.abs(x) == 3 && Math.abs(z) == 3;
            for (int y = 0; y <= HIGH; y++) {
                boolean door = z == 3 && Math.abs(x) <= 1 && y < 3, slit = wall && (x == 0 || z == 0) && y % 5 == 4, arch = y >= HIGH - 3 && y < HIGH && Math.abs(x) < 3 | Math.abs(z) < 3 && !corner;
                h.set(x, y, z, !wall || door || slit || arch && !corner ? Blocks.AIR.defaultBlockState() : Math.floorMod(x * 7 + y * 5 + z * 3, 9) == 0 ? worn : stone);
            }
        }
        for (int k = 0; k <= 3; k++) for (int x = -3 + k; x <= 3 - k; x++) for (int z = -3 + k; z <= 3 - k; z++) h.set(x, HIGH + 1 + k, z, green);
        // The post, from the bell's beam down to the floor.
        for (int y = 0; y < HIGH - 1; y++) h.set(0, y, 0, Blocks.IRON_CHAIN);
        h.set(0, HIGH, 0, Blocks.STRIPPED_OAK_LOG);
        // Round it goes, a landing at each corner.
        int[][] round = {{-2, 2}, {-2, 1}, {-2, 0}, {-2, -1}, {-2, -2}, {-1, -2}, {0, -2}, {1, -2}, {2, -2}, {2, -1}, {2, 0}, {2, 1}, {2, 2}, {1, 2}, {0, 2}, {-1, 2}};
        int y = 0;
        for (int k = 1; y < 12; k++) {
            int[] at = round[k % 16], was = round[(k - 1) % 16];
            boolean landing = Math.abs(at[0]) == 2 && Math.abs(at[1]) == 2;
            if (landing) h.set(at[0], y - 1, at[1], Blocks.SMOOTH_STONE);
            else {
                Direction up = Direction.getApproximateNearest(at[0] - was[0], 0, at[1] - was[1]);
                h.set(at[0], y, at[1], Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, up));
                y++;
            }
        }
        return h;
    }

    // ---- The row ----

    /** One of the shells in the row, by its size. The smallest is only as big as a crab ought to need. */
    static void shell(Arena a, int k) {
        int x = SHELLS[k], z = ROW;
        switch (k) {
            case 0 -> a.set(x, 0, z, AbyssBlocks.HERMIT_CRAB_SHELL.get());
            case 1 -> a.set(x, 0, z, Blocks.BARREL);
            case 2 -> {
                for (int dx = -1; dx <= 1; dx++) for (int dz = 0; dz <= 1; dz++) a.set(x + dx, 0, z + dz, Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING, dz == 0 ? Direction.NORTH : Direction.SOUTH));
            }
            case 3 -> {
                for (int dx = -2; dx <= 2; dx++) for (int dz = 0; dz <= 1; dz++) a.set(x + dx, 0, z + dz, Math.abs(dx) == 2 ? of("laurelwood_slab").getBlock() : of("laurelwood_planks").getBlock());
                a.set(x, 1, z, of("laurelwood_slab").getBlock());
            }
            default -> {
                for (int dx = -2; dx <= 2; dx++) for (int dz = -1; dz <= 1; dz++) for (int y = 0; y <= 2; y++) if (y < 2 || Math.abs(dx) < 2) a.set(x + dx, y, z + dz, dz == 1 && dx == 0 && y < 2 ? Blocks.AIR : Blocks.BRICKS);
                a.set(x, 3, z - 1, Blocks.BRICK_WALL);
            }
        }
    }

    static Arena reef() {
        Arena a = new Arena();
        for (int x = -REEF; x <= REEF; x++) for (int z = -REEF; z <= REEF; z++) {
            double r = Math.hypot(x, z) + 1.2 * Math.sin(Math.atan2(z, x) * 7) + Math.sin(Math.atan2(z, x) * 17 + 1);
            if (r > REEF) continue;
            int wx = x, wz = z + MIDDLE;
            double pick = AbyssMap.unit(wx * 341873128712L + wz * 132897987541L, 1);
            int patch = (int) (50 + 25 * (Math.sin(wx * 0.31 + 2 * Math.sin(wz * 0.17)) + Math.sin(wz * 0.27 + 2 * Math.sin(wx * 0.13))));
            // Like the low islands round it, it hangs there with nothing under it.
            int deep = 2 + (int) (Math.pow(1 - r / REEF, 0.7) * 11 + pick * 3);
            for (int y = 1; y < deep; y++) a.set(wx, -1 - y, wz, AbyssBlocks.VIOLET_ROCK.get());
            Block dead = DEAD[(int) (pick * 50) % 5];
            a.set(wx, -1, wz, patch < 40 ? pick < 0.7 ? AbyssBlocks.VIOLET_SILT.get() : AbyssBlocks.VIOLET_ROCK.get() : patch < 58 ? pick < 0.6 ? AbyssBlocks.VIOLET_ROCK.get() : dead : pick < 0.82 ? dead : Blocks.CALCITE);
            for (int y = 0; y < 26; y++) a.set(wx, y, wz, Blocks.AIR);
        }
        BATH.blocks.forEach((o, s) -> a.set(o.getX(), o.getY(), o.getZ(), s));
        BELL.blocks.forEach((o, s) -> a.set(o.getX(), o.getY(), o.getZ() + TOWER, s));
        for (int k = 0; k < SHELLS.length; k++) shell(a, k);
        return a;
    }

    /** Where the sides of the bathhouse are, from the middle of the block it's put down over. */
    static final double WIDE = 10.5, BACK = -4.5, FRONT = 2.5;

    /** A place as the house has it: x to its left, z the way it faces. */
    static Vec3 within(Vec3 p, Vec3 house, Direction way) {
        Vec3 o = p.subtract(house);
        double fx = way.getStepX(), fz = way.getStepZ();
        return new Vec3(o.x * fz - o.z * fx, o.y, o.x * fx + o.z * fz);
    }

    /** And back again. */
    static Vec3 without(Vec3 o, Vec3 house, Direction way) {
        double fx = way.getStepX(), fz = way.getStepZ();
        return house.add(o.x * fz + o.z * fx, o.y, -o.x * fx + o.z * fz);
    }
}
