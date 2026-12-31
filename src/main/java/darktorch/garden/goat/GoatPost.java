package darktorch.garden.goat;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.TriState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** The fold post: a fence somebody has tied their goats to. It stands in the fence it was made from, and is that fence again when it's undone. */
public final class GoatPost extends FenceBlock implements EntityBlock {
    /** The sides, in the order the goats take them. */
    private static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    /** What a knot can be. */
    /** Knots for the young, and then as many for those with the bell on. How high up the post those go. */
    public static final int KNOTS = 3;
    private static final double FOOT = 5.5 / 16;
    public static final int NONE = 0, RED = 1, LOOSE = 2, WHITE = 3;

    public GoatPost(Properties properties) {
        super(properties);
    }

    /** It joins every fence, whatever that's made of, and they join it, as they did what was here before. */
    @Override
    public boolean connectsTo(BlockState state, boolean sturdy, Direction direction) {
        return state.getBlock() instanceof FenceBlock || super.connectsTo(state, sturdy, direction);
    }

    @Override
    public TriState canBeConnectedTo(BlockState state, Direction side, Block other) {
        return other instanceof FenceBlock ? TriState.TRUE : TriState.DEFAULT;
    }

    private static boolean owns(BlockGetter level, BlockPos pos, Player p) {
        return level.getBlockEntity(pos) instanceof Knotted k && p.getUUID().equals(k.owner);
    }

    /** Nobody else gets anywhere with it. */
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return owns(level, pos, player) ? super.getDestroyProgress(state, player, level, pos) : 0;
    }

    /** Broken, it's the fence it was. */
    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, ItemStack tool, boolean harvest, FluidState fluid) {
        if (level instanceof ServerLevel l && owns(level, pos, player)) undo(l, pos);
        return false;
    }

    /** Puts back the fence. What becomes of the goats and the thread follows from that ({@link Knotted#preRemoveSideEffects}). */
    static void undo(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof Knotted k)) return;
        Block was = BuiltInRegistries.BLOCK.getOptional(k.fence).filter(b -> b instanceof FenceBlock).orElse(Blocks.OAK_FENCE);
        level.setBlock(pos, Block.updateFromNeighbourShapes(was.withPropertiesOf(level.getBlockState(pos)), level, pos), UPDATE_ALL);
    }

    /** The side a goat's knot is on: the first ones no fence is joined to, and after those the rest. */
    public static Direction side(BlockState state, int slot) {
        List<Direction> all = new ArrayList<>(4), joined = new ArrayList<>(4);
        for (Direction d : SIDES) (state.getValue(PROPERTY_BY_DIRECTION.get(d)) ? joined : all).add(d);
        all.addAll(joined);
        return all.get(slot);
    }

    /** Which goat's knot somebody has pointed at, or -1. The young have theirs on the upper half of the post, and those with the bell on theirs at its foot, on the same sides. */
    static int slot(BlockState state, Knotted k, BlockHitResult hit) {
        double high = hit.getLocation().y - hit.getBlockPos().getY();
        if (high >= FOOT && high < 0.5) return -1;
        int first = high < FOOT ? KNOTS : 0;
        for (int i = 0; i < KNOTS; i++) if (k.knot(first + i) != NONE && side(state, i) == hit.getDirection()) return first + i;
        return -1;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Knotted(pos, state);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() || type != Scapegoats.KNOTTED.get() ? null : (l, pos, s, k) -> {
            if (l.getGameTime() % Views.EVERY == 0) ((Knotted) k).reads();
        };
    }

    /** Whose it is, what fence it was, and what its knots show. The knots are only read off the {@link Fold}. */
    public static final class Knotted extends BlockEntity {
        @Nullable UUID owner;
        Identifier fence = BuiltInRegistries.BLOCK.getKey(Blocks.OAK_FENCE);
        /** For each goat, what its knot is and, over that, its record. */
        int[] knots = new int[KNOTS * 2];
        /** The three colours of a blanket that's lying over it, or none, and until when it may. */
        private List<Integer> draped = List.of();
        private long until;

        public Knotted(BlockPos pos, BlockState state) {
            super(Scapegoats.KNOTTED.get(), pos, state);
        }

        public int knot(int slot) {
            return knots[slot] & 3;
        }

        public int notches(int slot) {
            return knots[slot] >> 2;
        }

        public @Nullable UUID owner() {
            return owner;
        }

        void of(UUID owner, Block fence) {
            this.owner = owner;
            this.fence = BuiltInRegistries.BLOCK.getKey(fence);
            setChanged();
        }

        /** The goats tied here that have a knot of their own, in the order of those. */
        List<GoatRecord> goats() {
            return owner == null || !(level instanceof ServerLevel l) ? List.of()
                    : Fold.of(l.getServer()).young(owner).stream().filter(g -> g.post != null && g.post.pos().equals(worldPosition) && g.post.dimension() == l.dimension()).limit(KNOTS).toList();
        }

        /** And those with the bell on that stand here, or would if they weren't away. */
        private List<GoatRecord> elders() {
            return owner == null || !(level instanceof ServerLevel l) ? List.of()
                    : Fold.of(l.getServer()).elders(owner).stream().filter(g -> g.family.stands && g.post != null && g.post.pos().equals(worldPosition) && g.post.dimension() == l.dimension()).limit(KNOTS).toList();
        }

        /** Whose knot that is, or null. */
        @Nullable GoatRecord at(int slot) {
            List<GoatRecord> all = slot < KNOTS ? goats() : elders();
            return slot < 0 || slot % KNOTS >= all.size() ? null : all.get(slot % KNOTS);
        }

        /** Somebody's blanket is over it, or null. */
        void drapes(int @Nullable [] colours, long until) {
            draped = colours == null ? List.of() : List.of(colours[0], colours[1], colours[2]);
            this.until = until;
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), UPDATE_CLIENTS);
        }

        public List<Integer> draped() {
            return draped;
        }

        /** Shows what's so now. */
        void reads() {
            if (!(level instanceof ServerLevel l)) return;
            if (!draped.isEmpty() && l.getGameTime() > until) drapes(null, 0);
            int[] now = new int[KNOTS * 2];
            for (int i = 0; i < now.length; i++) if (at(i) instanceof GoatRecord g) now[i] = (!g.home() ? WHITE : Fold.of(l.getServer()).views.knots.isLoose(g.id) ? LOOSE : RED) | g.best << 2;
            if (java.util.Arrays.equals(now, knots)) return;
            knots = now;
            setChanged();
            l.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), UPDATE_CLIENTS);
        }

        /** However it came to go. */
        @Override
        public void preRemoveSideEffects(BlockPos pos, BlockState state) {
            super.preRemoveSideEffects(pos, state);
            if (level instanceof ServerLevel l && owner != null) Fold.of(l.getServer()).views.knots.undone(l, this);
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            out.storeNullable("owner", UUIDUtil.STRING_CODEC, owner);
            out.store("fence", Identifier.CODEC, fence);
            out.store("knots", Codec.INT.listOf(), java.util.Arrays.stream(knots).boxed().toList());
            out.store("draped", Codec.INT.listOf(), draped);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            owner = in.read("owner", UUIDUtil.STRING_CODEC).orElse(null);
            in.read("fence", Identifier.CODEC).ifPresent(f -> fence = f);
            List<Integer> all = in.read("knots", Codec.INT.listOf()).orElse(List.of());
            draped = in.read("draped", Codec.INT.listOf()).filter(d -> d.size() == 3).orElse(List.of());
            knots = new int[KNOTS * 2];
            for (int i = 0; i < Math.min(knots.length, all.size()); i++) knots[i] = all.get(i);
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
}
