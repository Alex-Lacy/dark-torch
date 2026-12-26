package darktorch.endgame;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/** Brightwater: glows, heals whatever living thing bathes in it, and sears the undead. */
public class BrightwaterBlock extends LiquidBlock {
    public static final TagKey<EntityType<?>> UNDEAD = TagKey.create(Registries.ENTITY_TYPE, Identifier.withDefaultNamespace("undead"));

    public BrightwaterBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean past) {
        super.entityInside(state, level, pos, entity, effects, past);
        if (!(level instanceof ServerLevel sl) || !(entity instanceof LivingEntity living) || living.tickCount % 20 != 0) return;
        if (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(living.getType()).is(UNDEAD)) {
            living.hurtServer(sl, sl.damageSources().magic(), 4.0f);
            living.igniteForSeconds(3);
            sl.sendParticles(ParticleTypes.END_ROD, living.getX(), living.getY() + 1, living.getZ(), 8, 0.3, 0.5, 0.3, 0.05);
            sl.playSound(null, living, SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.6f, 1.6f);
        } else {
            living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1, true, false, true));
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, living.getX(), living.getY() + 0.2, living.getZ(), 3, 0.4, 0.15, 0.4, 0.0);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // Motes of light rising off the surface, but not in the face of anybody standing in it.
        if (random.nextInt(4) == 0 && level.getBlockState(pos.above()).isAir() && level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 3.5, false) == null)
            level.addParticle(ParticleTypes.END_ROD, pos.getX() + random.nextDouble(), pos.getY() + 0.95, pos.getZ() + random.nextDouble(), 0, 0.02 + random.nextDouble() * 0.02, 0);
    }
}
