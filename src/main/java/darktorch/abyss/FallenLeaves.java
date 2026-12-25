package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Gold leaves lying where they fell, thick or thin. The wind has them again in a few minutes. */
public class FallenLeaves extends Block {
    public static final IntegerProperty THICK = IntegerProperty.create("thick", 1, 3);
    private static final VoxelShape FLAT = Block.box(0, 0, 0, 16, 1, 16);

    public FallenLeaves(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(THICK, 2).setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
    }

    static void lay(ServerLevel level, BlockPos pos, double how) {
        BlockState s = AbyssBlocks.FALLEN_GOLD_LEAVES.get().defaultBlockState().setValue(THICK, 1 + (int) (how * 2.99)).setValue(HorizontalDirectionalBlock.FACING, Direction.from2DDataValue(level.getRandom().nextInt(4)));
        level.setBlock(pos, s, 2 | 16);
        level.scheduleTick(pos, s.getBlock(), 1800 + level.getRandom().nextInt(1800));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction to, BlockPos next, BlockState neighbour, RandomSource random) {
        return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FLAT;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(THICK, HorizontalDirectionalBlock.FACING);
    }
}
