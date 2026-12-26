package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The light round somebody in Malkuth with a flame in their hand. It goes where they go, and goes out by itself if they're gone. */
public class CarriedLightBlock extends Block {
    private static final int LOOK = 10;
    /** The least of lights: a badge's little lantern, and not a flame in the hand. */
    public static final BooleanProperty FAINT = BooleanProperty.create("faint");

    public CarriedLightBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FAINT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FAINT);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState was, boolean moved) {
        level.scheduleTick(pos, this, LOOK);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (Malkuth.carriedHere(level, pos)) level.scheduleTick(pos, this, LOOK);
        else level.removeBlock(pos, false);
    }
}
