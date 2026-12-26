package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Someone who came before, caught mid-step under ash. Two blocks tall, and it never moves. Touch it, however lightly, and it all falls to ash. */
public class AshCastBlock extends Block {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    private static final VoxelShape SHAPE = Block.column(9.0, 0.0, 16.0);

    public AshCastBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** There's nothing to it: whoever walks into one walks through it. */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        if (entity instanceof LivingEntity && !entity.isSpectator()) puff(level, pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        puff(level, pos, state);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
        puff(level, pos, state);
    }

    /** It comes down as dust in its own shape, and leaves a little heap. */
    static void puff(Level level, BlockPos pos, BlockState state) {
        if (!level.getBlockState(pos).is(state.getBlock())) return;
        BlockPos foot = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
        if (!(level instanceof ServerLevel server)) {
            // Gone from in front of them at once, without waiting to hear it from the server.
            level.setBlock(foot.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            level.setBlock(foot, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return;
        }
        BlockState ash = AbyssBlocks.PALE_ASH.get().defaultBlockState().setValue(PaleAshBlock.LAYERS, 2);
        // What whoever it was had on them falls out of it, as it does when it's broken.
        boolean empty = darktorch.fight.Watcher.empty(level, foot);
        if (!empty) Block.dropResources(state.setValue(HALF, DoubleBlockHalf.LOWER), server, foot);
        server.setBlock(foot.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        server.setBlock(foot, !empty && server.getBlockState(foot.below()).isFaceSturdy(server, foot.below(), Direction.UP) ? ash : Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        double x = foot.getX() + 0.5, y = foot.getY(), z = foot.getZ() + 0.5;
        // It hangs in the air for a second, so that it's seen by whoever walked into it.
        server.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.FALLING_DUST, ash), x, y + 1, z, 60, 0.25, 0.5, 0.25, 0.01);
        server.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, ash), x, y + 1, z, 50, 0.18, 0.45, 0.18, 0.02);
        server.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, x, y + 1, z, 22, 0.2, 0.45, 0.2, 0.03);
        server.sendParticles(net.minecraft.core.particles.ParticleTypes.WHITE_ASH, x, y + 1.2, z, 60, 0.7, 0.8, 0.7, 0);
        server.playSound(null, foot, net.minecraft.sounds.SoundEvents.POWDER_SNOW_BREAK, net.minecraft.sounds.SoundSource.BLOCKS, 0.9f, 0.55f);
        server.playSound(null, foot, net.minecraft.sounds.SoundEvents.SAND_FALL, net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 0.7f);
    }

    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        BlockPos above = context.getClickedPos().above();
        return context.getLevel().getBlockState(above).canBeReplaced(context) ? defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()) : null;
    }

    @Override
    public void setPlacedBy(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.LivingEntity by, net.minecraft.world.item.ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction toNeighbour, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
        Direction other = state.getValue(HALF) == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN;
        if (toNeighbour == other && !neighbour.is(this)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, level, ticks, pos, toNeighbour, neighbourPos, neighbour, random);
    }
}
