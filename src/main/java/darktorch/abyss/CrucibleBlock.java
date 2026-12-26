package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** The middle of a pot of dark lava, three blocks wide, hung on chains. Something under it tips it, once. */
public class CrucibleBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty EMPTY = BooleanProperty.create("empty");
    /** How long it takes to tip, how far down it looks for a floor, and how far round it something can set it off. */
    public static final int TIPS = 14;
    private static final int DEEP = 14, ROUND = 4;

    public CrucibleBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(EMPTY, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, EMPTY);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Pot(pos, state);
    }

    /** It drips, and it creaks. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(EMPTY)) return;
        if (random.nextInt(3) == 0) level.addParticle(ParticleTypes.DRIPPING_LAVA, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 2, pos.getY() - 0.05, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 2, 0, 0, 0);
        if (random.nextInt(14) == 0) level.playLocalSound(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 1.2f, 0.4f + random.nextFloat() * 0.15f, false);
    }

    /** Tips any full pot hanging over a place. */
    public static void under(ServerLevel level, BlockPos at) {
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-ROUND, 2, -ROUND), at.offset(ROUND, DEEP, ROUND)))
            if (level.getBlockState(p) instanceof BlockState s && s.getBlock() instanceof CrucibleBlock && !s.getValue(EMPTY)) tip(level, p.immutable());
    }

    public static void tip(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        level.setBlockAndUpdate(pos, state.setValue(EMPTY, true));
        level.blockEvent(pos, state.getBlock(), 1, 0);
        level.scheduleTick(pos, state.getBlock(), TIPS);
        level.playSound(null, pos, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 1.6f, 0.5f);
        level.playSound(null, pos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.4f, 0.4f);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int b0, int b1) {
        if (level.isClientSide() && level.getBlockEntity(pos) instanceof Pot pot) pot.since = level.getGameTime();
        return true;
    }

    /** What was in it lands. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(EMPTY)) return;
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(pos.getX() + dx, pos.getY() - 1, pos.getZ() + dz);
                int low = pos.getY() - DEEP;
                while (p.getY() > low && level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty() && level.getFluidState(p.below()).isEmpty()) p.move(0, -1, 0);
                if (p.getY() > low && level.getBlockState(p).canBeReplaced() && level.getFluidState(p).isEmpty()) level.setBlockAndUpdate(p.immutable(), AbyssBlocks.POURED_LAVA.get().defaultBlockState());
                level.sendParticles(ParticleTypes.LAVA, p.getX() + 0.5, p.getY() + 0.3, p.getZ() + 0.5, 1, 0.3, 0.1, 0.3, 0);
                for (int y = p.getY(); y < pos.getY() && Math.abs(dx) + Math.abs(dz) < 3; y++) level.sendParticles(ParticleTypes.FALLING_LAVA, p.getX() + 0.5, y + 0.5, p.getZ() + 0.5, 2, 0.3, 0.3, 0.3, 0);
            }
        level.playSound(null, pos.below(3), SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 2, 0.6f);
        level.playSound(null, pos.below(3), SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.8f, 0.6f);
    }

    public static class Pot extends BlockEntity {
        /** When it was seen to tip, on this player's screen. */
        public long since = Long.MIN_VALUE / 2;

        public Pot(BlockPos pos, BlockState state) {
            super(AbyssBlocks.CRUCIBLE_ENTITY.get(), pos, state);
        }
    }

    /** A loose stone in the floor, which tips whatever hangs over it. */
    public static class Plate extends Block {
        public Plate(Properties properties) {
            super(properties);
        }

        @Override
        public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
            if (level instanceof ServerLevel s && entity instanceof LivingEntity && !(entity instanceof Enemy) && !entity.isIgnoringBlockTriggers() && AbyssRules.canHurt(entity)) under(s, pos);
            super.stepOn(level, pos, state, entity);
        }
    }
}
