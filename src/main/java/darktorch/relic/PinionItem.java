package darktorch.relic;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Grey Owl's Pinion: snap it, and you fall softly for fifteen seconds. */
public final class PinionItem extends RelicItem {
    private static final int TIME = 300;

    PinionItem(Properties properties) {
        super(properties, Grade.ASSIAH, false);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel server) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, TIME));
            player.resetFallDistance();
            server.sendParticles(ParticleTypes.WHITE_ASH, player.getX(), player.getY() + 1, player.getZ(), 60, 0.5, 0.7, 0.5, 0.05);
            level.playSound(null, player.blockPosition(), SoundEvents.BAMBOO_BREAK, SoundSource.PLAYERS, 0.8f, 1.5f);
            level.playSound(null, player.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.7f, 1.3f);
        }
        player.getItemInHand(hand).consume(1, player);
        return InteractionResult.SUCCESS;
    }
}
