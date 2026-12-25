package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A wild comb under one of Chesed's boughs. Nobody guards it: hold out a bottle and it's filled, and in time the comb is full again. */
public class BoughNestBlock extends Block {
    public static final BooleanProperty FULL = BooleanProperty.create("full");
    private static final VoxelShape SHAPE = Block.column(12, 2, 16);

    public BoughNestBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FULL, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FULL);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(FULL) || !held.is(Items.GLASS_BOTTLE)) return super.useItemOn(held, state, level, pos, player, hand, hit);
        if (!level.isClientSide()) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.HONEY_BOTTLE)));
            level.setBlockAndUpdate(pos, state.setValue(FULL, false));
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 1f);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(5) == 0) level.setBlockAndUpdate(pos, state.setValue(FULL, true));
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(FULL);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(FULL) && random.nextInt(8) == 0) level.addParticle(ParticleTypes.DRIPPING_HONEY, pos.getX() + 0.25 + random.nextDouble() * 0.5, pos.getY() + 0.1, pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0, 0, 0);
    }
}
