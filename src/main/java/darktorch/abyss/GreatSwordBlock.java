package darktorch.abyss;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * What you bump into, climb and cut yourself on when you meet a giant's sword. It can't be seen: one block at the foot holds the
 * sword's shape, and the whole of it is drawn from there. Break any part and the whole sword comes down; the bigger it is, the longer that takes.
 */
public class GreatSwordBlock extends BladeBlock implements EntityBlock {
    /** The one that holds the sword. */
    public static final BooleanProperty ROOT = BooleanProperty.create("root");
    /** No part of a sword is further than this from the block that holds it. */
    private static final int REACH = 40;

    public GreatSwordBlock(Properties properties, boolean sharp) {
        super(properties, sharp);
        registerDefaultState(defaultBlockState().setValue(ROOT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ROOT);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state) {
        return Shapes.empty();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(ROOT) ? new Root(pos, state) : null;
    }

    /** Every sword that has a part at this place. Two that cross can share one. */
    private static List<Root> through(BlockGetter in, BlockPos pos) {
        List<Root> out = new ArrayList<>(1);
        if (!(in instanceof Level level)) return out;
        for (int cx = pos.getX() - REACH >> 4; cx <= pos.getX() + REACH >> 4; cx++)
            for (int cz = pos.getZ() - REACH >> 4; cz <= pos.getZ() + REACH >> 4; cz++)
                if (level.getChunk(cx, cz, ChunkStatus.FULL, false) instanceof LevelChunk chunk)
                    for (BlockEntity b : chunk.getBlockEntities().values()) if (b instanceof Root r && r.has(pos)) out.add(r);
        return out;
    }

    /** A sword as tall as you gives way like a block of iron. One like a tower takes sixteen times as long. */
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        List<Root> swords = through(level, pos);
        return swords.isEmpty() ? 1 : super.getDestroyProgress(state, player, level, pos) / Math.clamp(swords.getFirst().size() / 10f, 0.5f, 16);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel s) for (Root r : through(level, pos)) {
            if (!player.getAbilities().instabuild && player.hasCorrectToolForDrops(state, level, pos)) r.drop(s, pos);
            r.fall(s, pos);
            break;
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    /** However else a part of it goes, the rest goes too, so that nothing unseen is left standing. */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean piston) {
        for (Root r : through(level, pos)) r.fall(level, pos);
        super.affectNeighborsAfterRemoval(state, level, pos, piston);
    }

    /** Holds one sword's shape. */
    public static class Root extends BlockEntity {
        private GreatSword sword;
        private Long2IntOpenHashMap cells;
        private boolean fallen;
        /** Whatever the renderer has worked out for this shape. It's forgotten when the shape changes. */
        public Object drawn;

        public Root(BlockPos pos, BlockState state) {
            super(AbyssBlocks.GREAT_SWORD.get(), pos, state);
        }

        public GreatSword sword() {
            return sword;
        }

        public void set(GreatSword sword) {
            this.sword = sword;
            cells = null;
            drawn = null;
            setChanged();
        }

        private Long2IntOpenHashMap cells() {
            if (cells == null) cells = sword == null ? new Long2IntOpenHashMap() : sword.cells();
            return cells;
        }

        int size() {
            return cells().size();
        }

        boolean has(BlockPos pos) {
            return !fallen && (pos.equals(worldPosition) || cells().containsKey(BlockPos.asLong(pos.getX() - worldPosition.getX(), pos.getY() - worldPosition.getY(), pos.getZ() - worldPosition.getZ())));
        }

        /** Stands it in the world. */
        public void build(ServerLevel level) {
            for (var e : cells().long2IntEntrySet()) {
                BlockPos at = worldPosition.offset(BlockPos.getX(e.getLongKey()), BlockPos.getY(e.getLongKey()), BlockPos.getZ(e.getLongKey()));
                if (!at.equals(worldPosition) && level.getBlockState(at).isAir()) level.setBlock(at, piece(e.getIntValue()), 2);
            }
        }

        /** Takes the whole sword away. What it shares with another stays. */
        void fall(ServerLevel level, BlockPos hit) {
            if (fallen) return;
            fallen = true;
            BlockState steel = AbyssBlocks.BLADE.get().defaultBlockState();
            int n = 0, every = Math.max(1, size() / 60);
            for (long c : cells().keySet().toLongArray()) {
                BlockPos at = worldPosition.offset(BlockPos.getX(c), BlockPos.getY(c), BlockPos.getZ(c));
                BlockState there = level.getBlockState(at);
                if (at.equals(worldPosition) || at.equals(hit) || !(there.getBlock() instanceof GreatSwordBlock) || there.getValue(ROOT) || !through(level, at).isEmpty()) continue;
                level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
                if (n++ % every == 0) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, steel), at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.05);
            }
            if (!worldPosition.equals(hit) && level.getBlockState(worldPosition).getBlock() instanceof GreatSwordBlock) level.setBlock(worldPosition, Blocks.AIR.defaultBlockState(), 2);
            float deep = Math.clamp(1.2f - size() / 250f, 0.4f, 1.1f);
            level.playSound(null, hit, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.6f, deep);
        }

        /** Iron for its size, and the leather off its grip. */
        void drop(ServerLevel level, BlockPos at) {
            int nuggets = (int) Math.ceil(size() * 0.4);
            if (nuggets >= 9) Block.popResource(level, at, new ItemStack(Items.IRON_INGOT, nuggets / 9));
            if (nuggets % 9 > 0) Block.popResource(level, at, new ItemStack(Items.IRON_NUGGET, nuggets % 9));
            if (sword != null && sword.to() >= sword.whole()) Block.popResource(level, at, new ItemStack(Items.LEATHER));
        }

        @Override
        public void preRemoveSideEffects(BlockPos pos, BlockState state) {
            if (level instanceof ServerLevel s) fall(s, pos);
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            out.storeNullable("Sword", GreatSword.CODEC, sword);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            sword = in.read("Sword", GreatSword.CODEC).orElse(null);
            cells = null;
            drawn = null;
        }

        @Override
        public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
            return saveCustomOnly(registries);
        }

        @Override
        public ClientboundBlockEntityDataPacket getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }
    }

    /** The unseen piece for one of a sword's cells. */
    static BlockState piece(int cell) {
        return of((cell >> 8 == GreatSword.STEEL ? AbyssBlocks.GREAT_BLADE : AbyssBlocks.GREAT_HILT).get().defaultBlockState(), cell & 255);
    }
}
