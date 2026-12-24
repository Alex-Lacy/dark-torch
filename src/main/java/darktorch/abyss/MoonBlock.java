package darktorch.abyss;

import darktorch.abyss.Moon.State;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Yesod's two stones that come and go with the Moon. The block itself never changes: every question about it (what stands on it, what sees it,
 * what's drawn) is answered from {@link Moon}. Anywhere but Yesod both are ordinary stone.
 */
public class MoonBlock extends Block {
    /** How it lies in its island: at the rim, in the body, or in a knot that is among the last to go. */
    public static final IntegerProperty LIES = IntegerProperty.create("lies", Moon.RIM, Moon.DOOR);

    private final boolean dark;

    MoonBlock(BlockBehaviour.Properties p, boolean dark) {
        super(p.dynamicShape().noOcclusion().isSuffocating((s, l, q) -> false).isRedstoneConductor((s, l, q) -> false));
        this.dark = dark;
    }

    /** The bright stone. */
    public static class Bright extends MoonBlock {
        /** Moondew, which gathers on top while the Moon is full or near it. */
        public static final BooleanProperty DEW = BooleanProperty.create("dew");

        public Bright(BlockBehaviour.Properties p) {
            super(p.randomTicks(), false);
            registerDefaultState(defaultBlockState().setValue(LIES, Moon.BODY).setValue(DEW, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(LIES, DEW);
        }

        @Override
        protected net.minecraft.world.InteractionResult useItemOn(net.minecraft.world.item.ItemStack held, BlockState state, net.minecraft.world.level.Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
            if (!state.getValue(DEW) || !held.is(net.minecraft.world.item.Items.GLASS_BOTTLE)) return super.useItemOn(held, state, level, pos, player, hand, hit);
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(DEW, false), Block.UPDATE_CLIENTS);
                held.consume(1, player);
                player.getInventory().placeItemBackInInventory(new net.minecraft.world.item.ItemStack(AbyssBlocks.MOONDEW.get()), net.minecraft.util.Prediction.SERVER_ONLY);
                level.playSound(null, pos, net.minecraft.sounds.SoundEvents.BOTTLE_FILL, net.minecraft.sounds.SoundSource.BLOCKS, 1, 1.3f);
            }
            return net.minecraft.world.InteractionResult.SUCCESS;
        }

        @Override
        protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (!Yesod.here(level, pos)) return;
            int phase = Moon.phase(Yesod.time(level));
            boolean bright = phase == Moon.FULL || phase == 1 || phase == 7;
            if (state.getValue(DEW)) {
                if (!bright) level.setBlock(pos, state.setValue(DEW, false), Block.UPDATE_CLIENTS);
            } else if (bright && random.nextInt(phase == Moon.FULL ? 5 : 9) == 0 && level.getBlockState(pos.above()).isAir() && state(state, level, pos).solid()) level.setBlock(pos, state.setValue(DEW, true), Block.UPDATE_CLIENTS);
        }
    }

    /** The dark one. */
    public static class Dark extends MoonBlock {
        public Dark(BlockBehaviour.Properties p) {
            super(p, true);
            registerDefaultState(defaultBlockState().setValue(WHOLE, false).setValue(UNDER, 0).setValue(EDGE, false));
        }

        /** Part of the Pit, which comes and goes in one piece. */
        public static final BooleanProperty WHOLE = BooleanProperty.create("whole");
        /** How far over it the top of the island is that it's under, 0 if there isn't one, and whether that's the island's rim. */
        public static final net.minecraft.world.level.block.state.properties.IntegerProperty UNDER = net.minecraft.world.level.block.state.properties.IntegerProperty.create("under", 0, 63);
        public static final BooleanProperty EDGE = BooleanProperty.create("edge");

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(WHOLE, UNDER, EDGE);
        }
    }

    /** What this block is doing at a place, by the clock of whichever side is asking. */
    public final State state(BlockState state, BlockGetter level, BlockPos pos) {
        return Yesod.here(level, pos) ? state(state, pos, Yesod.time(level), Yesod.lamps(level)) : State.SOLID;
    }

    /** The same, for a time and the lit dew lanterns already known. */
    public final State state(BlockState state, BlockPos pos, long time, Yesod.Lamp[] lamps) {
        if (dark) return state.getValue(Dark.WHOLE) ? Moon.pit(pos.getX(), pos.getZ(), time) : Moon.shadowstone(pos.getX(), pos.getY() + state.getValue(Dark.UNDER), pos.getZ(), state.getValue(Dark.EDGE) ? Moon.RIM : Moon.BODY, time);
        if (state.getValue(LIES) == Moon.DOOR) return Moon.door(pos.getX(), pos.getZ(), time);
        State s = Moon.moonstone(pos.getX(), pos.getY(), pos.getZ(), state.getValue(LIES), time);
        if (s != State.SOLID) for (Yesod.Lamp l : lamps) if (l.holds(pos)) return l.until() - time < 100 && !s.solid() ? State.GOING : State.SOLID;
        return s;
    }

    private boolean solid(BlockState state, BlockGetter level, BlockPos pos) {
        return state(state, level, pos).solid();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return solid(state, level, pos) ? Shapes.block() : Shapes.empty();
    }

    /** Neither stone comes back into anyone: whoever is standing where it returns can go on moving through it until they're out. */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!solid(state, level, pos)) return Shapes.empty();
        if (context instanceof EntityCollisionContext e && e.getEntity() instanceof Entity in && in.getBoundingBox().deflate(1e-3).intersects(new AABB(pos))) return Shapes.empty();
        return Shapes.block();
    }

    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state) {
        return Shapes.empty();
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return solid(state, level, pos) ? 0.45f : 1;
    }

    /** What's about to go sheds dust, and hums if it's bright, or lets a falling note go if it's dark. */
    @Override
    public void animateTick(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, RandomSource random) {
        if (!Yesod.here(level, pos) || state(state, level, pos) != State.GOING) return;
        if (level.getBlockState(pos.below()).isAir()) for (int k = 0; k < 8; k++) level.addParticle(dark ? net.minecraft.core.particles.ParticleTypes.ASH : new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.FALLING_DUST, state), pos.getX() + random.nextDouble(), pos.getY() - 0.05, pos.getZ() + random.nextDouble(), 0, 0, 0);
        if (random.nextInt(28) != 0) return;
        float left = Math.clamp((Moon.left(Yesod.time(level)) + 60) / (float) Moon.TURNING, 0, 1);
        if (dark) level.playLocalSound(pos, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.BLOCKS, 1, 0.5f + left * 0.7f, false);
        else level.playLocalSound(pos, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_RESONATE, net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 0.5f, false);
    }

    /** A face is hidden by stone that's there, and by a neighbour that is as gone as it is. */
    @Override
    public boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
        if (solid(state, level, pos)) return true;
        return neighborState.getBlock() == this && !solid(neighborState, level, pos.relative(dir));
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return !solid(state, context.getLevel(), context.getClickedPos());
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public @Nullable PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
        State s = state(state, level, pos);
        return s.solid() ? s == State.GOING ? PathType.DAMAGING : PathType.BLOCKED : PathType.OPEN;
    }

    /** Moonstone can't be cut at all while the Moon is full, and softens as it wanes. Shadowstone is the other way about. */
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        float usual = super.getDestroyProgress(state, player, level, pos);
        if (!Yesod.here(level, pos)) return usual;
        int phase = Moon.phase(Yesod.time(level)), dim = phase <= 4 ? phase : 8 - phase;
        return usual * SOFT[dark ? 4 - dim : dim];
    }

    private static final float[] SOFT = {0, 0.25f, 0.6f, 1, 1.4f};
}
