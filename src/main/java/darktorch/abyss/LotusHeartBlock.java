package darktorch.abyss;

import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What a pool of lotus grows from, on the bottom of it. The pool truly heals you. It also makes you slow to leave, and everything near can smell it. */
public class LotusHeartBlock extends BaseEntityBlock {
    /** How far the sweet air reaches, how long it clings to you afterwards, and how far off and how many it calls. */
    public static final double REACH = 6;
    public static final int CLINGS = 60, CALLS = 32, MOST = 6;

    public LotusHeartBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Heart(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, AbyssBlocks.LOTUS_HEART_ENTITY.get(), (l, p, s, heart) -> heart.tick((ServerLevel) l));
    }

    public static class Heart extends BlockEntity {
        public Heart(BlockPos pos, BlockState state) {
            super(AbyssBlocks.LOTUS_HEART_ENTITY.get(), pos, state);
        }

        private void tick(ServerLevel level) {
            long now = level.getGameTime() + getBlockPos().asLong();
            if (now % 10 != 0) return;
            Vec3 middle = Vec3.atCenterOf(getBlockPos());
            Player guest = null;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(getBlockPos()).inflate(REACH), e -> e.isAlive() && !e.isSpectator())) {
                if (e.position().distanceTo(middle) > REACH) continue;
                // Renewed only when it's nearly out, or it would never get as far as healing.
                MobEffectInstance on = e.getEffect(MobEffects.REGENERATION);
                // It shuts to whoever has drawn blood from a unicorn.
                if (darktorch.fight.AtBay.shut(e, true)) {
                    if (on != null) e.removeEffect(MobEffects.REGENERATION);
                } else if (on == null || on.getDuration() < 15) e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 65, 1, true, true));
                if (!(e instanceof Player p) || !AbyssRules.canHurt(p)) continue;
                p.addEffect(new MobEffectInstance(ChesedStorms.HEAVY_AIR, CLINGS, 0, false, false, true));
                guest = p;
            }
            if (guest == null || now % 60 != 0) return;
            Player prey = guest;
            level.getEntitiesOfClass(Mob.class, new AABB(getBlockPos()).inflate(CALLS), m -> m instanceof Enemy && m.isAlive() && !(m instanceof darktorch.abyss.mob.SisterOfMercy)).stream()
                    .sorted(Comparator.comparingDouble(m -> m.distanceToSqr(middle))).limit(MOST).filter(m -> m.getTarget() == null).forEach(m -> m.setTarget(prey));
        }
    }

    /** Slow, and neither wings nor running are any good in it. */
    static final class Heavy extends MobEffect {
        Heavy() {
            super(MobEffectCategory.HARMFUL, 0x7FB4E8);
            addAttributeModifier(Attributes.MOVEMENT_SPEED, Identifier.fromNamespaceAndPath("darktorch", "heavy_air"), -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int left, int amplifier) {
            return true;
        }

        @Override
        public boolean applyEffectTick(ServerLevel level, LivingEntity e, int amplifier) {
            if (e instanceof Player p && !p.isCreative()) {
                ChesedStorms.drop(p);
                p.setSprinting(false);
            }
            return true;
        }
    }
}
