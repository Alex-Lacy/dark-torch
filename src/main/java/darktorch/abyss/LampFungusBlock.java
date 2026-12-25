package darktorch.abyss;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Bracket fungus on the last roots, dull above and bright in the gills beneath. */
public class LampFungusBlock extends Block {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final Map<Direction, VoxelShape> SHAPES = ImmutableMap.of(Direction.NORTH, Block.box(1, 3, 6, 15, 13, 16), Direction.SOUTH, Block.box(1, 3, 0, 15, 13, 10),
            Direction.WEST, Block.box(6, 3, 1, 16, 13, 15), Direction.EAST, Block.box(0, 3, 1, 10, 13, 15));

    public LampFungusBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction out = context.getClickedFace();
        BlockState s = defaultBlockState().setValue(FACING, out.getAxis().isHorizontal() ? out : context.getHorizontalDirection().getOpposite());
        return s.canSurvive(context.getLevel(), context.getClickedPos()) ? s : null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction out = state.getValue(FACING);
        return level.getBlockState(pos.relative(out.getOpposite())).isFaceSturdy(level, pos.relative(out.getOpposite()), out);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos other, BlockState now, RandomSource random) {
        return side == state.getValue(FACING).getOpposite() && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, ticks, pos, side, other, now, random);
    }

    @Override
    protected BlockState rotate(BlockState state, net.minecraft.world.level.block.Rotation turn) {
        return state.setValue(FACING, turn.rotate(state.getValue(FACING)));
    }
}
