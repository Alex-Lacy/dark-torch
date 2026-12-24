package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The great bowl in the middle of a trial court. A real flame put to it begins the trial (see {@link Trials}). */
public class BrazenBowlBlock extends Block {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape SHAPE = Shapes.or(Block.column(8, 0, 7), Block.column(16, 7, 14));

    public BrazenBowlBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Anything that is itself on fire will do. */
    static boolean flame(ItemStack held) {
        return held.is(Items.FLINT_AND_STEEL) || held.is(Items.FIRE_CHARGE) || held.is(Items.TORCH) || held.is(Items.SOUL_TORCH) || held.is(Items.LANTERN) || held.is(Items.LAVA_BUCKET) || held.is(ItemTags.CANDLES);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(LIT) || !flame(held)) return super.useItemOn(held, state, level, pos, player, hand, hit);
        if (level instanceof ServerLevel s) Trials.light(s, pos, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!state.getValue(LIT) && level instanceof ServerLevel) player.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.tiferet.bowl"));
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        for (int k = 0; k < 4; k++) level.addParticle(ParticleTypes.FLAME, pos.getX() + 0.15 + random.nextDouble() * 0.7, pos.getY() + 0.95, pos.getZ() + 0.15 + random.nextDouble() * 0.7, 0, 0.02 + random.nextDouble() * 0.05, 0);
        if (random.nextInt(8) == 0) level.playLocalSound(pos, net.minecraft.sounds.SoundEvents.CAMPFIRE_CRACKLE, net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 0.9f, false);
    }
}
