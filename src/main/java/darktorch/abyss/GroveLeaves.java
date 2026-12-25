package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The gold leaves of the King's tree. They come down in the middle of a duel, and inside a minute or so they've grown again. */
public class GroveLeaves extends Block {
    public static final BooleanProperty BARE = BooleanProperty.create("bare");
    private static final int GROWS = 700;

    public GroveLeaves(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BARE, false));
    }

    static void strip(ServerLevel level, BlockPos pos, BlockState s) {
        level.setBlock(pos, s.setValue(BARE, true), 2 | 16);
        level.scheduleTick(pos, s.getBlock(), GROWS + level.getRandom().nextInt(500));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(BARE)) level.setBlock(pos, state.setValue(BARE, false), 2 | 16);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(BARE) ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(BARE) ? Shapes.empty() : super.getShape(state, level, pos, context);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BARE);
    }
}
