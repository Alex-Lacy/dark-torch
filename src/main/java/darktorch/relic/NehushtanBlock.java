package darktorch.relic;

import darktorch.abyss.ChesedStorms;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Nehushtan (abyss-chesed-spec.md section 14): Assiah, a placed relic. The bronze serpent on its pole draws Chesed's
 * bolts from 16 blocks, and anyone within 16 blocks who looks at it is cleared of Shocked and poison. Picked up again
 * with an empty hand.
 */
public final class NehushtanBlock extends BaseEntityBlock {
    /** How far it draws bolts and is seen, in blocks. */
    public static final int REACH = 16;
    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 30, 11);

    /** Where the Nehushtans stand in loaded ground, by level. */
    private static final Map<Level, Set<BlockPos>> STANDING = Collections.synchronizedMap(new WeakHashMap<>());

    NehushtanBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Stood up: counted at once, not only when its chunk next loads. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        stand(level, pos);
    }

    static void stand(Level level, BlockPos pos) {
        if (!level.isClientSide()) STANDING.computeIfAbsent(level, l -> ConcurrentHashMap.newKeySet()).add(pos.immutable());
    }

    /** The serpent stands just under two blocks tall, so it needs a free block above it. */
    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        return context.getLevel().getBlockState(context.getClickedPos().above()).canBeReplaced() ? defaultBlockState() : null;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Pole(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, Relics.NEHUSHTAN_POLE.get(), (l, pos, s, pole) -> pole.tick((ServerLevel) l, pos));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        level.removeBlock(pos, false);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Relics.NEHUSHTAN.get()));
        level.playSound(null, pos, SoundEvents.COPPER_BREAK, SoundSource.BLOCKS, 1f, 0.8f);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** The nearest Nehushtan within reach of where a bolt would land, or null. */
    public static BlockPos nearest(ServerLevel level, BlockPos on) {
        Set<BlockPos> here = STANDING.get(level);
        if (here == null) return null;
        BlockPos best = null;
        double least = REACH * REACH;
        for (BlockPos p : here) {
            double d = p.distSqr(on);
            if (d <= least && level.getBlockState(p).getBlock() instanceof NehushtanBlock) {
                least = d;
                best = p;
            }
        }
        return best;
    }

    /** Stands in a level while its chunk is loaded, and keeps watch. */
    public static final class Pole extends BlockEntity {
        public Pole(BlockPos pos, BlockState state) {
            super(Relics.NEHUSHTAN_POLE.get(), pos, state);
        }

        @Override
        public void onLoad() {
            super.onLoad();
            if (level != null) stand(level, worldPosition);
        }

        @Override
        public void setRemoved() {
            super.setRemoved();
            if (level != null) {
                Set<BlockPos> here = STANDING.get(level);
                if (here != null) here.remove(worldPosition);
            }
        }

        /** Whoever looks at it, from within reach and with nothing between, is cleared of Shocked and poison. */
        void tick(ServerLevel level, BlockPos pos) {
            if (level.getGameTime() % 10 == 0) watch(level, pos);
        }

        public static void watch(ServerLevel level, BlockPos pos) {
            Vec3 at = Vec3.atCenterOf(pos).add(0, 0.3, 0);
            for (ServerPlayer p : level.players()) {
                if (p.distanceToSqr(at) > REACH * REACH || !(p.hasEffect(ChesedStorms.SHOCKED) || p.hasEffect(MobEffects.POISON))) continue;
                if (!looksAt(level, p, at)) continue;
                p.removeEffect(ChesedStorms.SHOCKED);
                p.removeEffect(MobEffects.POISON);
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.WAX_OFF, p.getX(), p.getY() + 1, p.getZ(), 8, 0.3, 0.5, 0.3, 0.05);
                level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1f, 0.8f);
            }
        }

        static boolean looksAt(ServerLevel level, Player p, Vec3 at) {
            Vec3 eye = p.getEyePosition(), to = at.subtract(eye);
            if (p.getViewVector(1).dot(to.normalize()) < 0.97) return false;
            BlockHitResult hit = level.clip(new ClipContext(eye, at, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().closerToCenterThan(at, 1.5);
        }
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        STANDING.clear();
    }
}
