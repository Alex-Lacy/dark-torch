package darktorch.abyss;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** An iron chest with a spike where its lid should be. Hold your hand down on it for a second, and it opens for two hearts; each person pays once. */
public class BloodChestBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14, 15);
    /** How long you hold, what it takes, and how long a gap between two presses still counts as holding (they come every 4 ticks). */
    static final int HOLD = 20;
    static final float PRICE = 4;
    private static final int GAP = 8;

    private record Press(BlockPos pos, long began, long last) {}

    private static final Map<UUID, Press> PRESSES = new HashMap<>();

    public BloodChestBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Chest(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel s && player instanceof ServerPlayer p && level.getBlockEntity(pos) instanceof Chest c) press(s, p, c);
        return InteractionResult.CONSUME;
    }

    /** One press of the use key, which repeats for as long as it's held. */
    public static void press(ServerLevel level, ServerPlayer p, Chest chest) {
        if (chest.paid.contains(p.getUUID()) || p.isCreative()) {
            CrucibleBlock.under(level, chest.getBlockPos());
            p.openMenu(chest);
            return;
        }
        long now = level.getGameTime();
        BlockPos pos = chest.getBlockPos();
        Press was = PRESSES.get(p.getUUID());
        if (was == null || !was.pos.equals(pos) || now - was.last > GAP || now < was.last) was = new Press(pos, now, now);
        PRESSES.put(p.getUUID(), new Press(pos, was.began, now));
        if (p.getHealth() <= PRICE) {
            p.sendSystemMessage(Component.translatable("message.darktorch.blood.too_little"), true);
            return;
        }
        double x = pos.getX() + 0.5, y = pos.getY() + 0.95, z = pos.getZ() + 0.5;
        level.sendParticles(new DustParticleOptions(0xA01818, 1), x, y, z, 3, 0.12, 0.05, 0.12, 0);
        if (now - was.began < HOLD) {
            level.playSound(null, pos, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 0.5f, 0.7f + (now - was.began) * 0.02f);
            return;
        }
        PRESSES.remove(p.getUUID());
        chest.paid.add(p.getUUID());
        chest.setChanged();
        // It's a price and not a blow: armour doesn't lower it.
        p.setHealth(p.getHealth() - PRICE);
        CrucibleBlock.under(level, pos);
        p.connection.send(new ClientboundHurtAnimationPacket(p));
        level.playSound(null, pos, SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH, SoundSource.PLAYERS, 1, 0.8f);
        level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.8f, 0.6f);
        level.sendParticles(new DustParticleOptions(0x8A1010, 1.4f), x, y, z, 24, 0.25, 0.1, 0.25, 0);
        p.openMenu(chest);
    }

    /** Whether someone still has to pay for this one. */
    static boolean wants(ServerLevel level, BlockPos pos, Player p) {
        return level.getBlockEntity(pos) instanceof Chest c && !c.paid.contains(p.getUUID());
    }

    public static class Chest extends RandomizableContainerBlockEntity implements WorldlyContainer {
        private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
        private final Set<UUID> paid = new HashSet<>();

        public Chest(BlockPos pos, BlockState state) {
            super(AbyssBlocks.BLOOD_CHEST_ENTITY.get(), pos, state);
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            if (!trySaveLootTable(out)) ContainerHelper.saveAllItems(out, items);
            out.store("Paid", UUIDUtil.CODEC.listOf(), java.util.List.copyOf(paid));
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            items = NonNullList.withSize(27, ItemStack.EMPTY);
            if (!tryLoadLootTable(in)) ContainerHelper.loadAllItems(in, items);
            paid.clear();
            in.read("Paid", UUIDUtil.CODEC.listOf()).ifPresent(paid::addAll);
        }

        @Override
        public int getContainerSize() {
            return 27;
        }

        @Override
        protected NonNullList<ItemStack> getItems() {
            return items;
        }

        @Override
        protected void setItems(NonNullList<ItemStack> to) {
            items = to;
        }

        @Override
        protected Component getDefaultName() {
            return Component.translatable("block.darktorch.blood_chest");
        }

        @Override
        protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
            return ChestMenu.threeRows(id, inventory, this);
        }

        // A hopper has no blood, so it gets nothing.

        @Override
        public int[] getSlotsForFace(Direction side) {
            return new int[0];
        }

        @Override
        public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
            return false;
        }

        @Override
        public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
            return false;
        }
    }
}
