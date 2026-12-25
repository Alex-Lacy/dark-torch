package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** An iron-banded keg half sunk in the ground. Move near it and it hisses, then goes off, and every other one nearby goes with it. Shears cut the match. */
public class PetardBlock extends BaseEntityBlock {
    /** Whether its match is still in it. */
    public static final BooleanProperty LIVE = BooleanProperty.create("live");
    /** How far off it feels you to the side, how far overhead, how long it hisses, and how far it sets off others. */
    public static final double FEELS = 4, OVERHEAD = 6, CHAINS = 6;
    public static final int HISS = 30;
    private static final float BLAST = 4;
    /** Slower than this is standing still, in blocks a tick. */
    private static final double STILL = 0.02;
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 10, 13);

    public PetardBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIVE);
    }

    /** A keg you carry home has no match in it. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(LIVE, context.getPlayer() != null && context.getPlayer().hasInfiniteMaterials());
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
        return new Keg(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() || !state.getValue(LIVE) ? null : createTickerHelper(type, AbyssBlocks.PETARD_ENTITY.get(), (l, p, s, keg) -> keg.tick((ServerLevel) l));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIVE) || random.nextInt(3) != 0) return;
        level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 0, 0.005, 0);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!state.getValue(LIVE) || !stack.is(Items.SHEARS)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (level instanceof ServerLevel server) {
            level.setBlockAndUpdate(pos, state.setValue(LIVE, false));
            popResource(server, pos, new ItemStack(Items.GUNPOWDER, 2));
            level.playSound(null, pos, SoundEvents.SHEARS_SNIP, SoundSource.BLOCKS, 1, 0.9f);
            stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        return InteractionResult.SUCCESS;
    }

    /** Knocking a live one apart sets it off. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (state.getValue(LIVE) && level instanceof ServerLevel server) goOff(server, pos);
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onExplosionHit(BlockState state, ServerLevel level, BlockPos pos, Explosion explosion, java.util.function.BiConsumer<ItemStack, BlockPos> drops) {
        if (state.getValue(LIVE)) light(level, pos, 3 + level.getRandom().nextInt(6));
        else super.onExplosionHit(state, level, pos, explosion, drops);
    }

    /** Starts one hissing, with this long to go. One that's already nearer going off stays as it is. */
    public static void light(ServerLevel level, BlockPos pos, int ticks) {
        if (!(level.getBlockEntity(pos) instanceof Keg keg) || !keg.getBlockState().getValue(LIVE) || keg.fuse >= 0 && keg.fuse <= ticks) return;
        if (keg.fuse < 0) level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.4f, 1.3f);
        keg.fuse = ticks;
        keg.setChanged();
    }

    private static void goOff(ServerLevel level, BlockPos pos) {
        level.removeBlock(pos, false);
        int r = (int) CHAINS;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -r, -r), pos.offset(r, r, r)))
            if (p.distSqr(pos) <= CHAINS * CHAINS && AbyssRules.ready(level, p) && level.getBlockState(p).getBlock() instanceof PetardBlock) light(level, p.immutable(), 3 + level.getRandom().nextInt(6));
        level.explode(null, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, BLAST, Level.ExplosionInteraction.TNT);
    }

    public static class Keg extends BlockEntity {
        private int fuse = -1;

        public Keg(BlockPos pos, BlockState state) {
            super(AbyssBlocks.PETARD_ENTITY.get(), pos, state);
        }

        public boolean lit() {
            return fuse >= 0;
        }

        private void tick(ServerLevel level) {
            BlockPos pos = getBlockPos();
            if (fuse < 0) {
                if ((level.getGameTime() + pos.asLong()) % 2 != 0) return;
                double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
                for (Player p : level.getEntitiesOfClass(Player.class, new AABB(x - FEELS, y - FEELS, z - FEELS, x + FEELS, y + OVERHEAD, z + FEELS), AbyssRules::canHurt))
                    if (Math.hypot(p.getX() - x, p.getZ() - z) < FEELS && p.getKnownMovement().lengthSqr() > STILL * STILL) {
                        light(level, pos, HISS);
                        return;
                    }
                return;
            }
            level.sendParticles(fuse % 2 == 0 ? ParticleTypes.FLAME : ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 2, 0.05, 0.08, 0.05, 0.02);
            if (--fuse < 0) goOff(level, pos);
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            out.putInt("Fuse", fuse);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            fuse = in.getIntOr("Fuse", -1);
        }
    }
}
