package darktorch.abyss;

import darktorch.DarkTorchMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

/** A stone in a floor that isn't quite like the others. Tread on it, and a spiked wall comes up on either side and claps shut on you. */
public class MaidenBlock extends BaseEntityBlock {
    /** The way the walls run. They stand to either side of it. */
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    /** In ticks from the step: up, shut, let go, gone, and ready again. */
    public static final int UP = 4, SHUT = 7, OPENS = SHUT + 40, GONE = OPENS + 12, AGAIN = 600;
    public static final float HURTS = 16;
    private static final ResourceKey<DamageType> MAIDEN = ResourceKey.create(Registries.DAMAGE_TYPE, DarkTorchMod.id("maiden"));

    public MaidenBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getAxis());
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Jaws(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, AbyssBlocks.MAIDEN_ENTITY.get(), (l, p, s, jaws) -> jaws.tick((ServerLevel) l));
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level instanceof ServerLevel s && entity instanceof LivingEntity && !(entity instanceof Enemy) && !entity.isIgnoringBlockTriggers() && AbyssRules.canHurt(entity) && s.getBlockEntity(pos) instanceof Jaws jaws) jaws.spring(s);
        super.stepOn(level, pos, state, entity);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int b0, int b1) {
        if (level.isClientSide() && level.getBlockEntity(pos) instanceof Jaws jaws) jaws.since = level.getGameTime();
        return true;
    }

    public static class Jaws extends BlockEntity {
        /** When it was last sprung. On a player's own screen, that's when they were told. */
        public long since = Long.MIN_VALUE / 2;

        public Jaws(BlockPos pos, BlockState state) {
            super(AbyssBlocks.MAIDEN_ENTITY.get(), pos, state);
        }

        private void spring(ServerLevel level) {
            long gone = level.getGameTime() - since;
            if (gone >= 0 && gone < AGAIN) return;
            since = level.getGameTime();
            setChanged();
            level.blockEvent(getBlockPos(), getBlockState().getBlock(), 1, 0);
            level.playSound(null, getBlockPos(), SoundEvents.TRIPWIRE_CLICK_ON, SoundSource.BLOCKS, 1, 0.5f);
            level.playSound(null, getBlockPos(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.4f, 0.5f);
        }

        private void tick(ServerLevel level) {
            long at = level.getGameTime() - since;
            BlockPos pos = getBlockPos();
            if (at == OPENS) level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1, 0.5f);
            if (at != SHUT) return;
            boolean x = getBlockState().getValue(AXIS) == Direction.Axis.X;
            level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.9f, 0.6f);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockState()), pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 24, x ? 1 : 0.4, 0.1, x ? 0.4 : 1, 0.05);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos.above()).inflate(x ? 1 : 0.9, 0, x ? 0.9 : 1).expandTowards(0, 2, 0), AbyssRules::canHurt)) {
                e.hurtServer(level, level.damageSources().source(MAIDEN), HURTS);
                if (!e.isAlive()) continue;
                e.stopRiding();
                e.setDeltaMovement(0, Math.min(0, e.getDeltaMovement().y), 0);
                if (e instanceof net.minecraft.server.level.ServerPlayer p) {
                    p.stopFallFlying();
                    p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(p));
                }
                e.addEffect(new MobEffectInstance(Gevurah.HELD, OPENS - SHUT, 0, false, false, true));
            }
        }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            out.putLong("Since", since);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            since = in.getLongOr("Since", Long.MIN_VALUE / 2);
        }
    }
}
