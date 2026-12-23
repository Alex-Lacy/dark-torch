package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A grave marker, in one of four shapes. Looking at one shows what's carved on it (see {@link Graves}). */
public class HeadstoneBlock extends Block {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    /** Slab, cross, obelisk, and a slab that leans. */
    public static final IntegerProperty SHAPE = IntegerProperty.create("shape", 0, 3);
    /** Nothing carved on it yet. */
    public static final BooleanProperty BLANK = BooleanProperty.create("blank");
    private static final VoxelShape NORTH_SOUTH = Block.box(2, 0, 5, 14, 15, 11), EAST_WEST = Block.box(5, 0, 2, 11, 15, 14);

    public HeadstoneBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SHAPE, 0).setValue(BLANK, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SHAPE, BLANK);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? NORTH_SOUTH : EAST_WEST;
    }

    /** A new stone is blank; sneaking turns out the other shapes. */
    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        int shape = context.getPlayer() != null && context.getPlayer().isSecondaryUseActive() ? 1 + context.getLevel().getRandom().nextInt(3) : 0;
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(SHAPE, shape).setValue(BLANK, true);
    }
}
