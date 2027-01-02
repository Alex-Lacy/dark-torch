package darktorch.relic;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent;
import org.jspecify.annotations.Nullable;

/**
 * Queequeg's Coffin (relics/round-2026-12-30-a.md, section 1 as mended, and AL's rulings of 30 Dec 23:40 UTC): Briah, one to a
 * player, placed. Set it down and it's where you wake when you die, the Abyss included, every time (no cooldown, AL). You wake in
 * it at full health with 10 safe seconds, and the lid swings open. Nothing breaks it; only its owner lifts it, by hand (AL:
 * "Correct"), and then you wake where you did before. It can't be set within 128 blocks of a boss's place. Set on water or lava,
 * it floats there.
 *
 * <p>It isn't a bed, and it never touches the game's own spawn point, so whatever sends a player "home" (the way out of the
 * Abyss, Paradise, the Lamp Room) still sends them to the spawn they had before.
 */
public final class QueequegsCoffin extends BaseEntityBlock {
    public static final double BOSS = 128;
    public static final int SAFE = 200, LID = 40;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    /** Two blocks long, as a bed is: the head, where the lid's carving and the rest for the head are, and the foot with its rope. */
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.BedPart> PART = BlockStateProperties.BED_PART;
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 12, 15);
    private static final String KEPT = "darktorch_coffin";

    QueequegsCoffin(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH).setValue(OPEN, false).setValue(PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, OPEN, PART);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        BlockPos head = context.getClickedPos().relative(facing);
        if (!context.getLevel().getBlockState(head).canBeReplaced(context) || !context.getLevel().getWorldBorder().isWithinBounds(head)) return null;
        return defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
    }

    /** The head of a coffin, from either end of it. */
    public static BlockPos head(BlockState state, BlockPos pos) {
        return state.getValue(PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD ? pos : pos.relative(state.getValue(HorizontalDirectionalBlock.FACING));
    }

    /** Its other end. */
    static BlockPos other(BlockState state, BlockPos pos) {
        Direction f = state.getValue(HorizontalDirectionalBlock.FACING);
        return state.getValue(PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD ? pos.relative(f.getOpposite()) : pos.relative(f);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == net.minecraft.world.level.block.state.properties.BedPart.HEAD ? new Lid(pos, state) : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        super.setPlacedBy(level, pos, state, by, stack);
        if (level.isClientSide()) return;
        BlockPos head = pos.relative(state.getValue(HorizontalDirectionalBlock.FACING));
        level.setBlock(head, state.setValue(PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD), Block.UPDATE_ALL);
        if (by instanceof ServerPlayer p && level.getBlockEntity(head) instanceof Lid lid) bind(p, lid);
    }

    /** Its owner lifts it, by hand, crouching so that nobody does it by chance; nobody else can. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        pos = head(state, pos);
        if (!(level.getBlockEntity(pos) instanceof Lid lid) || lid.owner == null || !lid.owner.equals(player.getUUID())) return InteractionResult.PASS;
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        lift(p.level(), pos);
        ItemStack back = new ItemStack(Relics.QUEEQUEGS_COFFIN.get());
        if (!p.getInventory().add(back)) p.spawnAtLocation(p.level(), back);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** The lid, shut again after waking. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(OPEN)) {
            open(level, pos, state, false);
            level.playSound(null, pos, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.6f, 0.7f);
        }
    }

    // ---- Whose, and where ----

    static CompoundTag kept(Player p) {
        return p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG).getCompoundOrEmpty(KEPT);
    }

    static void keep(Player p, @Nullable CompoundTag t) {
        CompoundTag all = p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        if (t == null) all.remove(KEPT);
        else all.put(KEPT, t);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, all);
    }

    static void bind(ServerPlayer p, Lid lid) {
        lid.owner = p.getUUID();
        lid.setChanged();
        CompoundTag t = new CompoundTag();
        t.putString("level", p.level().dimension().identifier().toString());
        t.putLong("at", lid.getBlockPos().asLong());
        keep(p, t);
        p.level().playSound(null, lid.getBlockPos(), SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1, 0.6f);
    }

    /** Where their coffin is, if it still stands there and is theirs. */
    public static @Nullable BlockPos coffin(ServerPlayer p, @Nullable ServerLevel[] in) {
        CompoundTag t = kept(p);
        if (t.isEmpty()) return null;
        ResourceKey<Level> dim = ResourceKey.create(Registries.DIMENSION, Identifier.parse(t.getStringOr("level", "minecraft:overworld")));
        ServerLevel level = p.level().getServer().getLevel(dim);
        if (level == null) return null;
        BlockPos at = BlockPos.of(t.getLongOr("at", 0));
        if (!(level.getBlockEntity(at) instanceof Lid lid) || !p.getUUID().equals(lid.owner)) return null;
        if (in != null) in[0] = level;
        return at;
    }

    public static boolean has(ServerPlayer p) {
        return coffin(p, null) != null;
    }

    /** Taken up: the block is gone, and whoever it was theirs wakes where they did before. */
    public static void lift(ServerLevel level, BlockPos at) {
        BlockState s = level.getBlockState(at);
        if (!isCoffin(s)) return;
        at = head(s, at);
        UUID owner = level.getBlockEntity(at) instanceof Lid lid ? lid.owner : null;
        BlockPos o = other(level.getBlockState(at), at);
        level.removeBlock(at, false);
        if (isCoffin(level.getBlockState(o))) level.removeBlock(o, false);
        level.playSound(null, at, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 1, 0.6f);
        if (owner != null && level.getServer().getPlayerList().getPlayer(owner) instanceof ServerPlayer p) keep(p, null);
    }

    /** Both ends' lids, open or shut. */
    static void open(ServerLevel level, BlockPos at, BlockState state, boolean open) {
        level.setBlock(at, state.setValue(OPEN, open), Block.UPDATE_ALL);
        BlockPos o = other(state, at);
        if (isCoffin(level.getBlockState(o))) level.setBlock(o, level.getBlockState(o).setValue(OPEN, open), Block.UPDATE_ALL);
    }

    public static boolean isCoffin(BlockState state) {
        return state.getBlock() instanceof QueequegsCoffin;
    }

    // ---- Waking ----

    private static final Set<UUID> WAKING = new HashSet<>();

    /** Where they'll wake: in it, if it stands. A coffin that's gone is forgotten. */
    public static void where(PlayerRespawnPositionEvent event) {
        if (event.isFromEndFight() || !(event.getEntity() instanceof ServerPlayer p) || kept(p).isEmpty()) return;
        ServerLevel[] in = new ServerLevel[1];
        BlockPos at = coffin(p, in);
        if (at == null) {
            keep(p, null);
            return;
        }
        Direction f = in[0].getBlockState(at).getValue(HorizontalDirectionalBlock.FACING);
        // Sitting up in the middle of it, facing the foot.
        Vec3 stand = Vec3.atBottomCenterOf(at).add(f.getStepX() * -0.5, 0.2, f.getStepZ() * -0.5);
        event.setTeleportTransition(new TeleportTransition(in[0], stand, Vec3.ZERO, f.getOpposite().toYRot(), 0, TeleportTransition.DO_NOTHING));
        // Their own bed or anchor is kept for when the coffin is lifted.
        event.setCopyOriginalSpawnPosition(true);
        WAKING.add(p.getUUID());
    }

    /** Full health, ten safe seconds, and the lid swings open as they sit up. */
    static void woke(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !WAKING.remove(p.getUUID())) return;
        wake(p);
    }

    public static void wake(ServerPlayer p) {
        p.setHealth(p.getMaxHealth());
        p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, SAFE, 4, false, false, true));
        ServerLevel[] in = new ServerLevel[1];
        BlockPos at = coffin(p, in);
        if (at == null) return;
        BlockState s = in[0].getBlockState(at);
        open(in[0], at, s, true);
        in[0].scheduleTick(at, s.getBlock(), LID);
        in[0].playSound(null, at, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.8f, 0.6f);
        RelicShow.on(p, RelicShow.Kind.COFFIN, LID);
    }

    /** The lid: whose coffin it is. */
    public static final class Lid extends BlockEntity {
        public @Nullable UUID owner;

        public Lid(BlockPos pos, BlockState state) {
            super(Relics.COFFIN_LID.get(), pos, state);
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            if (owner != null) out.store("owner", UUIDUtil.CODEC, owner);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            owner = in.read("owner", UUIDUtil.CODEC).orElse(null);
        }
    }

    // ---- The relic, before it's set down ----

    public static final class CoffinItem extends PlacedRelicItem {
        CoffinItem(Block block, Properties properties) {
            super(block, properties, Grade.BRIAH);
        }

        /** One to a player, never near a boss's place. */
        @Override
        protected boolean canPlace(BlockPlaceContext context, BlockState state) {
            if (!super.canPlace(context, state)) return false;
            if (!(context.getPlayer() instanceof ServerPlayer p)) return true;
            if (has(p)) {
                p.sendOverlayMessage(Component.translatable("block.darktorch.queequegs_coffin.one"));
                return false;
            }
            if (darktorch.fight.Lairs.nearBoss(p.level(), Vec3.atCenterOf(context.getClickedPos()), BOSS)) {
                p.sendOverlayMessage(Component.translatable("block.darktorch.queequegs_coffin.boss"));
                return false;
            }
            return true;
        }

        /** Held over water or lava, it's set floating there. */
        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
            if (hit.getType() != HitResult.Type.BLOCK || level.getFluidState(hit.getBlockPos()).isEmpty()) return super.use(level, player, hand);
            BlockHitResult on = new BlockHitResult(hit.getLocation(), Direction.UP, hit.getBlockPos(), false);
            return place(new BlockPlaceContext(level, player, hand, player.getItemInHand(hand), on));
        }
    }
}
