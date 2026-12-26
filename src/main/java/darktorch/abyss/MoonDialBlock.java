package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A stone table with the Moon on it. It keeps to Yesod's Moon wherever it's put, and in the country of the ivory gate it runs backwards. */
public class MoonDialBlock extends Block {
    public static final IntegerProperty PHASE = IntegerProperty.create("phase", 0, 7);
    private static final VoxelShape SHAPE = Shapes.or(Block.box(3, 0, 3, 13, 10, 13), Block.box(0, 10, 0, 16, 14, 16));

    public MoonDialBlock(BlockBehaviour.Properties p) {
        super(p.randomTicks());
        registerDefaultState(defaultBlockState().setValue(PHASE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PHASE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** It shows what the Moon's doing, and which way it has opened a well. The ivory gate's are as sure of themselves, and wrong. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!Yesod.here(level, pos)) return InteractionResult.PASS;
        if (level instanceof ServerLevel server && player instanceof ServerPlayer p) p.sendOverlayMessage(Yesod.dial(p, server, pos, state.getValue(PHASE)));
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!oldState.is(this)) level.scheduleTick(pos, this, 1);
    }

    /** One that came with the land has no tick coming, and is started by this. */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) tick(state, level, pos, random);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        long time = Yesod.time(level);
        int phase = Yesod.ivory(level, pos) ? 8 - Moon.phase(time) & 7 : Moon.phase(time);
        if (state.getValue(PHASE) != phase) level.setBlock(pos, state.setValue(PHASE, phase), Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, this, Moon.left(time) + 1);
    }
}
