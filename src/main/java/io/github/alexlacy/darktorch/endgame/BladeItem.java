package io.github.alexlacy.darktorch.endgame;

import io.github.alexlacy.darktorch.ModParticles;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The Solar Blade sets what it strikes alight and sears the undead for more; the Abyssal Blade blinds,
 * withers and slows. Both hit with a burst of light or void.
 */
public class BladeItem extends Item {
    private final boolean abyssal;

    public BladeItem(Properties properties, boolean abyssal) {
        super(properties);
        this.abyssal = abyssal;
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
        if (!(target.level() instanceof ServerLevel level)) return;
        double x = target.getX(), y = target.getY() + target.getBbHeight() * 0.6, z = target.getZ();
        if (abyssal) {
            target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0), attacker);
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), attacker);
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1), attacker);
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), attacker);
            level.sendParticles(ModParticles.VOID_FOG.get(), x, y, z, 14, 0.4, 0.5, 0.4, 0.02);
            level.sendParticles(ParticleTypes.SCULK_SOUL, x, y, z, 6, 0.3, 0.4, 0.3, 0.05);
            level.playSound(null, target, SoundEvents.WARDEN_ATTACK_IMPACT, SoundSource.PLAYERS, 0.9f, 0.7f);
        } else {
            target.igniteForSeconds(8);
            if (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(target.getType()).is(BrightwaterBlock.UNDEAD)) {
                target.hurtServer(level, level.damageSources().magic(), 6.0f);
                level.sendParticles(ParticleTypes.END_ROD, x, y, z, 20, 0.2, 0.3, 0.2, 0.25);
            }
            level.sendParticles(ParticleTypes.FLAME, x, y, z, 16, 0.3, 0.4, 0.3, 0.08);
            level.sendParticles(ParticleTypes.END_ROD, x, y, z, 6, 0.2, 0.2, 0.2, 0.15);
            level.playSound(null, target, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.8f, 1.3f);
        }
    }
}
