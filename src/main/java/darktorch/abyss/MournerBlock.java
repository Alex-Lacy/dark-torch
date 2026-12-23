package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A veiled figure kneeling at a graveside. She does nothing and nothing can be done to her, but she turns her head to
 * watch a grave robber, and each one watching brings a graveyard's Warden a grave sooner. A block and not a creature,
 * since she never leaves the grave; only her head moves, and each player sees it turned to them.
 */
public class MournerBlock extends Block implements EntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    /** How far off she notices someone. */
    public static final double WATCHES = 12;
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 18, 13);

    public MournerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Watcher(pos, state);
    }

    /** Holds nothing: it's here so she can be drawn. */
    public static class Watcher extends BlockEntity {
        /** Which way her head is turned now, on this player's screen only. */
        public float yaw, pitch = 24;
        public double last;

        public Watcher(BlockPos pos, BlockState state) {
            super(AbyssBlocks.MOURNER_ENTITY.get(), pos, state);
        }
    }
}
