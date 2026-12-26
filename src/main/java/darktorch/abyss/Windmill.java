package darktorch.abyss;

import java.util.function.UnaryOperator;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** A windmill of Yesod's: the shape the Giant of the Great Mill has when it's sitting down (see MillGiantModel), so that nobody can tell it from any other. */
public final class Windmill {
    private Windmill() {}

    @FunctionalInterface
    public interface Put {
        void at(int x, int y, int z, BlockState what);
    }

    private static BlockState of(String id) {
        return BuiltInRegistries.BLOCK.getValue(darktorch.DarkTorchMod.id(id)).defaultBlockState();
    }

    /** Its door is to the south. {@code face} is which way that really is, and {@code turn} how far round its sails are, in radians. */
    public static void stands(Put put, UnaryOperator<Direction> face, int cx, int cz, double turn) {
        BlockState air = Blocks.AIR.defaultBlockState(), stone = of("polished_violet_rock"), boards = of("laurelwood_planks");
        Put p = (x, y, z, b) -> put.at(cx + x, y, cz + z, b);
        // Two floors and a loft, each inside the last.
        for (int y = 0; y <= 10; y++) {
            int wide = y <= 4 ? 4 : y <= 7 ? 3 : 2, deep = y <= 4 ? 3 : 2;
            for (int x = -wide; x <= wide; x++) for (int z = -deep; z <= deep; z++) {
                boolean wall = Math.abs(x) == wide || Math.abs(z) == deep;
                p.at(x, y, z, y == 0 ? stone : y == 4 || y == 8 && !wall ? boards : wall ? stone : air);
            }
        }
        for (int x = -3; x <= 3; x += 6) for (int z = -2; z <= 2; z += 4) for (int y = 5; y <= 7; y++) p.at(x, y, z, of("stripped_laurelwood_log"));
        // The skirt of a roof over the second floor, and the great one.
        roof(p, face, 3, 2, 8);
        for (int k = 0; k < 4; k++) roof(p, face, 3 - k, 3 - k, 11 + k);
        for (int k = 0; k < 4; k++) for (int x = k - 3; x <= 3 - k; x++) for (int z = k - 3; z <= 3 - k; z++) p.at(x, 11 + k, z, of("violet_bricks"));
        p.at(0, 15, 0, of("bellmetal_slab"));
        // A door, a hatch over it, a window either side of the sails, and shutters on the windows of the second floor.
        p.at(0, 1, 3, air);
        p.at(0, 2, 3, air);
        BlockState shut = Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.OPEN, true);
        for (int x = -1; x <= 1; x++) p.at(x, 6, 3, shut.setValue(TrapDoorBlock.FACING, face.apply(Direction.SOUTH)));
        for (int x = -1; x <= 1; x += 2) p.at(x, 9, 2, Blocks.TINTED_GLASS.defaultBlockState());
        for (int k = -1; k <= 1; k += 2) for (int z = -1; z <= 1; z += 2) for (int y = 5; y <= 6; y++) {
            p.at(k * 4, y, z, shut.setValue(TrapDoorBlock.FACING, face.apply(k > 0 ? Direction.EAST : Direction.WEST)));
            if (y == 6) p.at(k * 3, y, z, Blocks.TINTED_GLASS.defaultBlockState());
        }
        // A way up.
        for (int y = 1; y <= 3; y++) p.at(-1, y, -2, stone);
        for (int y = 1; y <= 8; y++) p.at(-1, y, -1, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, face.apply(Direction.SOUTH)));
        // The pole it's turned to the wind by.
        for (int k = 0; k <= 5; k++) p.at(0, 8 - k - k / 3, -3 - k, of("stripped_laurelwood_log"));
        p.at(0, 1, -8, of("bellmetal"));
        // Its sails.
        Direction.Axis along = face.apply(Direction.SOUTH).getAxis();
        for (int z = 3; z <= 4; z++) p.at(0, 8, z, of("stripped_laurelwood_log").setValue(RotatedPillarBlock.AXIS, along));
        p.at(0, 8, 5, of("bellmetal"));
        for (int arm = 0; arm < 4; arm++) {
            double a = turn + arm * Math.PI / 2, c = Math.cos(a), n = Math.sin(a);
            for (double t = 1.7; t <= 7; t += 0.5) p.at((int) Math.round(c * t - n), (int) Math.round(8 + n * t + c), 5, Blocks.WOOL.white().defaultBlockState());
            for (double t = 1; t <= 7; t += 0.5) p.at((int) Math.round(c * t), (int) Math.round(8 + n * t), 5, of("laurelwood_fence"));
        }
    }

    /** One course of roof: eaves out over whatever's so wide and so deep under it. */
    private static void roof(Put p, UnaryOperator<Direction> face, int wide, int deep, int y) {
        BlockState stairs = of("violet_brick_stairs");
        for (int x = -wide - 1; x <= wide + 1; x++) for (int z = -deep - 1; z <= deep + 1; z++) {
            boolean side = Math.abs(x) == wide + 1, end = Math.abs(z) == deep + 1;
            if (side && end) p.at(x, y, z, of("violet_brick_slab").setValue(SlabBlock.TYPE, SlabType.BOTTOM));
            else if (side) p.at(x, y, z, stairs.setValue(StairBlock.FACING, face.apply(x > 0 ? Direction.WEST : Direction.EAST)));
            else if (end) p.at(x, y, z, stairs.setValue(StairBlock.FACING, face.apply(z > 0 ? Direction.NORTH : Direction.SOUTH)));
        }
    }
}
