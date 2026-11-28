package io.github.alexlacy.darktorch.endgame;

import io.github.alexlacy.darktorch.ModParticles;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Abaddon, the fallen ophanim: called down when a Micro Sun is pressed into a Corrupted Singularity. A
 * wither in black and gold, three times as hardy, wrapped in an abyssal blackout (see the client auras;
 * a full abyssal set or the Abyssal Halo lets you see it). Drops three Angel Cores, and the nether star
 * that went into the sun.
 */
public class Abaddon extends WitherBoss {
    public static final double HEALTH = 900.0;
    public static final int ANGEL_CORES = 3;

    public Abaddon(EntityType<? extends WitherBoss> type, Level level) {
        super(type, level);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        Level level = level();
        if (!level.isClientSide()) return;
        var r = getRandom();
        double x = getX(), y = getY() + getBbHeight() * 0.6, z = getZ();
        // Void boiling off it, and sparks of the light it swallowed.
        for (int i = 0; i < 2; i++)
            level.addParticle(ModParticles.VOID_FOG.get(), x + (r.nextDouble() - 0.5) * 3, y + (r.nextDouble() - 0.5) * 3, z + (r.nextDouble() - 0.5) * 3, 0, 0.01, 0);
        if (r.nextInt(3) == 0)
            level.addParticle(ParticleTypes.END_ROD, x + (r.nextDouble() - 0.5) * 2, y + r.nextDouble() * 1.5, z + (r.nextDouble() - 0.5) * 2, 0, 0.05, 0);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        var core = spawnAtLocation(level, new ItemStack(Endgame.ANGEL_CORE.get(), ANGEL_CORES));
        if (core != null) core.setExtendedLifetime();
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(level() instanceof ServerLevel level)) return;
        double x = getX(), y = getY() + 2, z = getZ();
        level.sendParticles(ParticleTypes.END_ROD, x, y, z, 240, 0.4, 0.4, 0.4, 0.6);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 2, 0.5, 0.5, 0.5, 0);
        level.sendParticles(ModParticles.VOID_FOG.get(), x, y, z, 120, 2, 2, 2, 0.1);
        level.playSound(null, x, y, z, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 4.0f, 0.6f);
        level.playSound(null, x, y, z, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 4.0f, 0.5f);
    }
}
