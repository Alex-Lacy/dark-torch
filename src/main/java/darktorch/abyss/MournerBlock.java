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

    /** She answers a touch or a blow the same way: a low sob, and she goes on watching. */
    private static void sob(net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.world.entity.player.Player player) {
        if (!(level instanceof net.minecraft.server.level.ServerLevel server)) return;
        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.GHAST_AMBIENT, net.minecraft.sounds.SoundSource.BLOCKS, 0.35f, 0.55f + level.getRandom().nextFloat() * 0.1f);
        server.sendParticles(net.minecraft.core.particles.ParticleTypes.FALLING_WATER, pos.getX() + 0.5, pos.getY() + 0.85, pos.getZ() + 0.5, 6, 0.12, 0.05, 0.12, 0);
        if (player instanceof net.minecraft.server.level.ServerPlayer p) p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.mourner"), true);
    }

    @Override
    protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.BlockHitResult hit) {
        sob(level, pos, player);
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    @Override
    protected void attack(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.world.entity.player.Player player) {
        sob(level, pos, player);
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
