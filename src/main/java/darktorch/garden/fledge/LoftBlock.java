package darktorch.garden.fledge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import org.jspecify.annotations.Nullable;

/** What the nest box and the perch share: they belong to whoever set them down, and in survival nobody and nothing else can break them. */
abstract class LoftBlock extends BaseEntityBlock {
    /** Hard enough for any explosion. */
    static final float BLAST_PROOF = 3_600_000;

    LoftBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(way(), Direction.NORTH));
    }

    /** The property that turns it. */
    abstract EnumProperty<Direction> way();

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(way());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(way(), context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(way(), rotation.rotate(state.getValue(way())));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(way())));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        super.setPlacedBy(level, pos, state, by, stack);
        if (level instanceof ServerLevel l && by instanceof Player p && level.getBlockEntity(pos) instanceof Owned o) {
            o.own(p.getUUID());
            Lofts.of(l.getServer()).placed(l, pos, p.getUUID(), this instanceof NestBoxBlock);
        }
    }

    static boolean owns(BlockGetter level, BlockPos pos, Player player) {
        return level.getBlockEntity(pos) instanceof Owned o && player.getUUID().equals(o.owner());
    }

    /** It's somebody's, and not this player's. */
    private static boolean others(BlockGetter level, BlockPos pos, Player player) {
        return level.getBlockEntity(pos) instanceof Owned o && o.owner() != null && !o.owner().equals(player.getUUID());
    }

    /** Nor by any tool or spell that takes many blocks at once and doesn't ask how hard they are. In creative mode anybody can. */
    static void breaks(BreakBlockEvent e) {
        if (e.getState().getBlock() instanceof LoftBlock && !e.getPlayer().hasInfiniteMaterials() && others(e.getLevel(), e.getPos(), e.getPlayer())) e.setCanceled(true);
    }

    /** With anything in the hand, a use on the loft's blocks and birds places nothing and uses nothing. A bird can be given its name tag. */
    static void full(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) {
        if (e.getItemStack().isEmpty() || e.getEntity().isSpectator() || !(e.getLevel().getBlockState(e.getPos()).getBlock() instanceof LoftBlock)) return;
        e.setCanceled(true);
        e.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
        full(e.getEntity(), e.getHand());
    }

    static void full(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract e) {
        if (e.getItemStack().isEmpty() || e.getItemStack().is(net.minecraft.world.item.Items.NAME_TAG) || e.getEntity().isSpectator() || !(e.getTarget() instanceof FledgeBird)) return;
        e.setCanceled(true);
        // Anything else, and the item would be used on the air.
        e.setCancellationResult(net.minecraft.world.InteractionResult.CONSUME);
        full(e.getEntity(), e.getHand());
    }

    private static void full(Player by, net.minecraft.world.InteractionHand hand) {
        if (hand == net.minecraft.world.InteractionHand.MAIN_HAND && by instanceof net.minecraft.server.level.ServerPlayer p) Lofts.tell(p, "full_hand");
    }

    /** Somebody else gets nowhere with it. One that was never set down by anybody is anyone's. */
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (others(level, pos, player)) return 0;
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return false;
    }
}
