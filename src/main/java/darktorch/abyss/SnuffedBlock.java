package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A light that has been put out for a few seconds: it looks like what it was and gives no light, and then it's that again, by itself. What it was is kept
 * here and nowhere else, so nothing that happens to whatever put it out can lose it. Broken meanwhile, it leaves what it would have left.
 */
public final class SnuffedBlock extends Block implements EntityBlock {
    /** Which put-out thing of our own to draw: none, a lantern, a hanging lantern, glowstone, or a torch on a wall (facing east, south, west, north). Only for drawing: one in the world is always 0. */
    public static final IntegerProperty LOOK = IntegerProperty.create("look", 0, 7);

    public SnuffedBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LOOK, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LOOK);
    }

    /** Whether the light here can be put out this way: somebody's own, not a temple's, and not something that's working on what's in it. */
    public static boolean takes(ServerLevel level, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        // A light with the Wick in it is never put out.
        if (darktorch.relic.Wick.holds(level, pos)) return false;
        return s.getLightEmission() > 0 && Malkuth.setDown(s) && s.getFluidState().isEmpty() && !(s.getBlock() instanceof net.minecraft.world.level.block.DoublePlantBlock) && !(level.getBlockEntity(pos) instanceof Container) && !Malkuth.kept(level, pos);
    }

    public static void snuff(ServerLevel level, BlockPos pos, int ticks) {
        if (!takes(level, pos)) return;
        BlockState was = level.getBlockState(pos);
        BlockEntity in = level.getBlockEntity(pos);
        CompoundTag data = in == null ? null : in.saveWithFullMetadata(level.registryAccess());
        // Emptied without its things falling out: they're in the copy.
        if (in != null) level.removeBlockEntity(pos);
        level.setBlock(pos, AbyssBlocks.SNUFFED.get().defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
        if (level.getBlockEntity(pos) instanceof Out o) {
            o.was = was;
            o.data = data;
            o.until = level.getGameTime() + ticks;
            o.setChanged();
            level.sendBlockUpdated(pos, o.getBlockState(), o.getBlockState(), Block.UPDATE_CLIENTS);
        }
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 5, 0.12, 0.12, 0.12, 0.01);
        level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 0.7f, 0.7f);
    }

    /** As it was. */
    public static void relight(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof Out o)) return;
        BlockState was = o.was;
        CompoundTag data = o.data;
        // What it hung on has gone: it falls, as it would have.
        if (!was.canSurvive(level, pos)) {
            level.removeBlock(pos, false);
            return;
        }
        o.taken = true;
        level.setBlock(pos, was, Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE);
        if (data != null && level.getBlockEntity(pos) instanceof BlockEntity in) {
            in.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), data));
            in.setChanged();
            level.sendBlockUpdated(pos, was, was, Block.UPDATE_CLIENTS);
        }
        level.sendParticles(ParticleTypes.SMALL_FLAME, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 4, 0.1, 0.1, 0.1, 0.01);
        level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.4f, 1.4f);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return level.getBlockEntity(pos) instanceof Out o && !o.was.isAir() ? o.was.getShape(level, pos, context) : Shapes.block();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return level.getBlockEntity(pos) instanceof Out o ? o.was.getCollisionShape(level, pos, context) : Shapes.empty();
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Out(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : (l, pos, s, e) -> {
            if (e instanceof Out o && l instanceof ServerLevel sl && sl.getGameTime() >= o.until) relight(sl, pos);
        };
    }

    public static final class Out extends BlockEntity {
        private BlockState was = Blocks.AIR.defaultBlockState();
        private @Nullable CompoundTag data;
        private long until;
        private boolean taken;

        public Out(BlockPos pos, BlockState state) {
            super(AbyssBlocks.SNUFFED_ENTITY.get(), pos, state);
        }

        /** What to draw: the same thing with its flame out, if there's such a thing. */
        public BlockState looks() {
            if (was.is(Blocks.LANTERN) || was.is(Blocks.SOUL_LANTERN)) return AbyssBlocks.SNUFFED.get().defaultBlockState().setValue(LOOK, was.getValue(BlockStateProperties.HANGING) ? 2 : 1);
            if (was.is(Blocks.GLOWSTONE)) return AbyssBlocks.SNUFFED.get().defaultBlockState().setValue(LOOK, 3);
            if (was.is(Blocks.WALL_TORCH) || was.is(Blocks.SOUL_WALL_TORCH) || was.is(Blocks.COPPER_WALL_TORCH))
                return AbyssBlocks.SNUFFED.get().defaultBlockState().setValue(LOOK, 4 + (was.getValue(BlockStateProperties.HORIZONTAL_FACING).get2DDataValue() + 1) % 4);
            return was.hasProperty(BlockStateProperties.LIT) ? was.setValue(BlockStateProperties.LIT, false)
                    : was.is(Blocks.TORCH) || was.is(Blocks.SOUL_TORCH) || was.is(Blocks.COPPER_TORCH) ? AbyssBlocks.SPENT_TORCH.get().defaultBlockState() : was.is(net.minecraft.tags.BlockTags.FIRE) ? Blocks.AIR.defaultBlockState() : was;
        }

        @Override
        public void preRemoveSideEffects(BlockPos pos, BlockState state) {
            super.preRemoveSideEffects(pos, state);
            if (taken || was.isAir() || !(level instanceof ServerLevel sl)) return;
            taken = true;
            BlockEntity in = data == null ? null : BlockEntity.loadStatic(pos, was, data, sl.registryAccess());
            if (in != null) {
                in.setLevel(sl);
                in.preRemoveSideEffects(pos, was);
            }
            for (ItemStack s : Block.getDrops(was, sl, pos, in)) Block.popResource(sl, pos, s);
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            out.store("was", BlockState.CODEC, was);
            if (data != null) out.store("data", CompoundTag.CODEC, data);
            out.putLong("until", until);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            was = in.read("was", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
            data = in.read("data", CompoundTag.CODEC).orElse(null);
            until = in.getLongOr("until", 0);
        }

        /** Clients are told what it was, and not what was in it. */
        @Override
        public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
            CompoundTag tag = new CompoundTag();
            tag.store("was", BlockState.CODEC, was);
            return tag;
        }

        @Override
        public ClientboundBlockEntityDataPacket getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }
    }
}
