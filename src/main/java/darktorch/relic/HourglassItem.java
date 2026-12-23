package darktorch.relic;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

/** Saturn's Hourglass: turned over, it drags at every mob within 16 blocks for ten seconds. */
public final class HourglassItem extends RelicItem implements RelicItem.Power {
    private static final int TIME = 200, COOLDOWN = 1800;
    private static final double REACH = 16;

    HourglassItem(Properties properties) {
        super(properties, Grade.YETZIRAH, true);
    }

    @Override
    public boolean power(ServerPlayer player, ItemStack stack) {
        if (player.getCooldowns().isOnCooldown(stack)) return false;
        var level = player.level();
        for (Mob m : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(REACH), m -> m.distanceTo(player) <= REACH)) {
            m.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, TIME, 3), player);
            level.sendParticles(ParticleTypes.ASH, m.getX(), m.getY(0.6), m.getZ(), 30, 0.4, 0.6, 0.4, 0);
        }
        player.getCooldowns().addCooldown(stack, COOLDOWN);
        RelicNet.burst(player, player.position(), RelicNet.Burst.SAND);
        level.playSound(null, player.blockPosition(), SoundEvents.SAND_FALL, SoundSource.PLAYERS, 1.5f, 0.6f);
        level.playSound(null, player.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.7f, 0.5f);
        return true;
    }
}
