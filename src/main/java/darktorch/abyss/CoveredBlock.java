package darktorch.abyss;

import com.mojang.serialization.Codec;
import darktorch.relic.Pall;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Something with a cloth over it, which passes for a mound of bare rock: it has folds where rock has cracks. On Binah's shore somebody has covered
 * chests, headstones and the lamps of camps, and a Mourner kneels facing each. Touch it or hit it and the cloth comes off, and what was there is there again.
 * A camp whose lamp is covered is no camp. The Pall ({@link Pall}) covers things the same way.
 */
@net.neoforged.fml.common.EventBusSubscriber(modid = darktorch.DarkTorchMod.MODID)
public final class CoveredBlock extends Block implements EntityBlock {
    /** Whether it's a camp's lamp under here, which then neither shines nor keeps anything off. */
    public static final BooleanProperty LAMP = BooleanProperty.create("lamp");
    /** Which cloth it is: the black one of Binah's shore, or the Pall, a low grey mound whatever is under it. */
    public enum Cloth implements net.minecraft.util.StringRepresentable {
        BLACK, PALL;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final net.minecraft.world.level.block.state.properties.EnumProperty<Cloth> CLOTH = net.minecraft.world.level.block.state.properties.EnumProperty.create("cloth", Cloth.class);
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 13, 16), LOW = Block.box(1, 0, 1, 15, 6, 15);

    // Balance's (balance/floor-changes.md Part V): how many of Binah's camps have their lamp covered, of its chests are covered, and of its graveyards have a headstone covered.
    static final double LAMPS = 0.25, CHESTS = 1 / 3.0, STONES = 1 / 3.0;
    /** One covered chest in so many has the Pall in it, over its ordinary loot. */
    public static final int PALL_IN = 20;

    public CoveredBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LAMP, false).setValue(CLOTH, Cloth.BLACK));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAMP, CLOTH);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(CLOTH) == Cloth.PALL ? LOW : SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(CLOTH) == Cloth.BLACK ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Under(pos, state);
    }

    // ---- Taking it off ----

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel sl) uncover(sl, pos, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
        if (level instanceof ServerLevel sl) uncover(sl, pos, player);
    }

    /** A blast takes the cloth, and only the cloth. It's only hit by blasts that touch blocks. */
    @Override
    protected void onExplosionHit(BlockState state, ServerLevel level, BlockPos pos, net.minecraft.world.level.Explosion explosion, java.util.function.BiConsumer<ItemStack, BlockPos> drops) {
        uncover(level, pos, null);
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, net.minecraft.world.entity.projectile.Projectile projectile) {
        if (level instanceof ServerLevel sl && !(projectile instanceof Pall.Thrown)) uncover(sl, hit.getBlockPos(), null);
    }

    /** Covers what's here, whatever is in it included. The cloth belongs to whoever threw it. */
    public static void cover(ServerLevel level, BlockPos pos, List<ItemStack> lying, @Nullable ServerPlayer by, @Nullable ItemStack pall) {
        BlockState was = level.getBlockState(pos);
        BlockEntity in = level.getBlockEntity(pos);
        CompoundTag data = in == null ? null : in.saveWithFullMetadata(level.registryAccess());
        // Emptied without its things falling out: they're in the copy.
        if (in != null) level.removeBlockEntity(pos);
        level.setBlock(pos, AbyssBlocks.COVERED.get().defaultBlockState().setValue(LAMP, was.is(AbyssBlocks.VIGIL_LAMP.get())).setValue(CLOTH, pall == null ? Cloth.BLACK : Cloth.PALL), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
        if (level.getBlockEntity(pos) instanceof Under u) {
            u.under = was;
            u.data = data;
            u.lying.addAll(lying);
            u.pall = pall == null ? ItemStack.EMPTY : pall;
            u.thrower = by == null ? null : by.getUUID();
            u.setChanged();
        }
    }

    /** Takes the cloth off. What was under it is as it was. */
    public static void uncover(ServerLevel level, BlockPos pos, @Nullable Player by) {
        if (!(level.getBlockEntity(pos) instanceof Under u)) return;
        BlockState was = u.under;
        CompoundTag data = u.data;
        List<ItemStack> lying = List.copyOf(u.lying);
        ItemStack pall = u.pall;
        UUID thrower = u.thrower;
        u.taken = true;
        level.setBlock(pos, was, Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE);
        if (data != null && level.getBlockEntity(pos) instanceof BlockEntity in) {
            in.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), data));
            in.setChanged();
            level.sendBlockUpdated(pos, was, was, Block.UPDATE_CLIENTS);
        }
        for (ItemStack s : lying) Pall.drop(level, pos, s);
        boolean black = pall.isEmpty();
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, (black ? Blocks.WOOL.black() : Blocks.WOOL.gray()).defaultBlockState()), pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 30, 0.45, 0.25, 0.45, 0.04);
        level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1.2f, 0.6f);
        if (!pall.isEmpty()) Pall.goesBack(level, pos, thrower, pall);
        else if (thrower == null && was.getBlock() instanceof net.minecraft.world.level.block.ChestBlock && level.getRandom().nextInt(PALL_IN) == 0) Pall.drop(level, pos, new ItemStack(darktorch.relic.Relics.PALL.get()));
    }

    // ---- The lamps ----

    /** Camp lamps with a cloth over them, and those seen shining, by their virtual places. Kept for both sides, as light is worked out on both. */
    private static final Set<Long> DARK = ConcurrentHashMap.newKeySet(), LIT = ConcurrentHashMap.newKeySet();

    private static long key(double x, double y, double z) {
        return BlockPos.asLong((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
    }

    private static long key(BlockPos real) {
        return key(Slabs.virtualX(real.getX()), real.getY(), Slabs.virtualZ(real.getZ()));
    }

    /** Whether the camp lamp at a virtual place is covered. */
    public static boolean dark(double x, double y, double z) {
        return !DARK.isEmpty() && DARK.contains(key(x, y, z));
    }

    /** Whether a camp was made with its lamp covered. */
    static boolean born(AbyssMap.Island i) {
        return i.slab() == AbyssMap.BINAH && i.kind() == AbyssMap.Kind.CAMP && AbyssMap.unit(i.hash(), 76) < LAMPS;
    }

    /** For the client: whether a camp's lamp can be seen from far off, going by what's there if that's near enough to know, and otherwise by what was seen or how it was made. */
    public static boolean shines(Level level, AbyssMap.Island i, net.minecraft.world.phys.Vec3 lamp) {
        if (i.slab() != AbyssMap.BINAH) return true;
        BlockPos real = BlockPos.containing(Slabs.realX(i.slab(), (long) Math.floor(lamp.x)), lamp.y, Slabs.realZ(i.slab(), (long) Math.floor(lamp.z)));
        long k = key(lamp.x, lamp.y, lamp.z);
        if (level.isLoaded(real)) {
            if (level.getBlockState(real).is(AbyssBlocks.VIGIL_LAMP.get())) LIT.add(k);
            else LIT.remove(k);
        }
        return LIT.contains(k) || !DARK.contains(k) && !born(i);
    }

    /** For another world. */
    public static void forget() {
        DARK.clear();
        LIT.clear();
    }

    @net.neoforged.bus.api.SubscribeEvent
    static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        forget();
    }

    /** What's under the cloth. Clients aren't told. */
    public static final class Under extends BlockEntity {
        private BlockState under = Blocks.AIR.defaultBlockState();
        private @Nullable CompoundTag data;
        private final List<ItemStack> lying = new ArrayList<>();
        private ItemStack pall = ItemStack.EMPTY;
        private @Nullable UUID thrower;
        private boolean taken;

        public Under(BlockPos pos, BlockState state) {
            super(AbyssBlocks.COVERED_ENTITY.get(), pos, state);
        }

        public BlockState under() {
            return under;
        }

        @Override
        public void setLevel(Level level) {
            super.setLevel(level);
            if (getBlockState().getValue(LAMP)) DARK.add(key(worldPosition));
        }

        @Override
        public void setRemoved() {
            super.setRemoved();
            if (level != null && getBlockState().getValue(LAMP) && level.isLoaded(worldPosition) && !level.getBlockState(worldPosition).is(AbyssBlocks.COVERED.get())) DARK.remove(key(worldPosition));
        }

        /** Taken away by some other means than a hand, it leaves the Pall, whatever lay loose, and whatever the thing under it would have left. */
        @Override
        public void preRemoveSideEffects(BlockPos pos, BlockState state) {
            super.preRemoveSideEffects(pos, state);
            if (taken || !(level instanceof ServerLevel sl)) return;
            taken = true;
            BlockEntity was = data == null ? null : BlockEntity.loadStatic(pos, under, data, sl.registryAccess());
            if (was != null) {
                was.setLevel(sl);
                was.preRemoveSideEffects(pos, under);
            }
            // And the thing itself, as if it had been broken: a shulker box keeps what's in it this way.
            if (!under.isAir()) for (ItemStack s : Block.getDrops(under, sl, pos, was)) Block.popResource(sl, pos, s);
            for (ItemStack s : lying) Pall.drop(sl, pos, s);
            if (!pall.isEmpty()) Pall.goesBack(sl, pos, thrower, pall);
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            out.store("under", BlockState.CODEC, under);
            if (data != null) out.store("data", CompoundTag.CODEC, data);
            if (!lying.isEmpty()) out.store("lying", ItemStack.CODEC.listOf(), List.copyOf(lying));
            if (!pall.isEmpty()) out.store("pall", ItemStack.CODEC, pall);
            if (thrower != null) out.store("thrower", UUIDUtil.CODEC, thrower);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            under = in.read("under", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
            data = in.read("data", CompoundTag.CODEC).orElse(null);
            lying.clear();
            in.read("lying", ItemStack.CODEC.listOf()).ifPresent(lying::addAll);
            pall = in.read("pall", ItemStack.CODEC).orElse(ItemStack.EMPTY);
            thrower = in.read("thrower", UUIDUtil.CODEC).orElse(null);
        }
    }
}
