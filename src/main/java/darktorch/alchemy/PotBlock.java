package darktorch.alchemy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * The pot (alchemy-spec.md section 2): a water cauldron with something in it. It takes a water cauldron's place when the
 * first thing goes in, and gives it back when it's empty. Nothing but a player's hand, or what a player threw, feeds it.
 */
public final class PotBlock extends LayeredCauldronBlock implements EntityBlock {
    /** At its bright moment, when it gives off light. */
    public static final BooleanProperty BRIGHT = BooleanProperty.create("bright");

    PotBlock(Properties properties) {
        super(Biome.Precipitation.NONE, CauldronInteractions.WATER, properties);
        registerDefaultState(defaultBlockState().setValue(BRIGHT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BRIGHT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PotBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != Alchemy.POT_ENTITY.get()) return null;
        BlockEntityTicker<PotBlockEntity> ticks = level.isClientSide() ? PotBlockEntity::clientTick : PotBlockEntity::serverTick;
        return (BlockEntityTicker<T>) ticks;
    }

    /** Every click with something in the hand is the pot's: a bucket, or a bottle of water, does nothing to it. */
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (player instanceof ServerPlayer p) Pots.use(p, hand, pos);
        return InteractionResult.SUCCESS;
    }

    /** It puts out whoever falls in, and loses nothing by it. */
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier applier, boolean precise) {
        applier.apply(InsideBlockEffectType.EXTINGUISH);
    }

    /** Rain and dripping stone leave a brew alone. */
    @Override
    public void handlePrecipitation(BlockState state, Level level, BlockPos pos, Biome.Precipitation precipitation) {}

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(Items.CAULDRON);
    }
}
