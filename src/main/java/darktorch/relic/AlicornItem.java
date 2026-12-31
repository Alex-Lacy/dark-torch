package darktorch.relic;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * The Alicorn (abyss-chesed-spec.md section 14): Yetzirah, held, unique. Strike anything with it to strip every effect
 * from it. Use it to clear your own harmful effects, every 2 minutes.
 */
public final class AlicornItem extends RelicItem {
    static final int COOLDOWN = 2400;

    AlicornItem(Properties properties) {
        super(properties, Grade.YETZIRAH, true);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        ItemStack stack = p.getItemInHand(hand);
        var harmful = p.getActiveEffects().stream().filter(e -> e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL).map(MobEffectInstance::getEffect).toList();
        if (harmful.isEmpty()) return InteractionResult.PASS;
        harmful.forEach(p::removeEffect);
        p.getCooldowns().addCooldown(stack, COOLDOWN);
        RelicShow.on(p, RelicShow.Kind.HORN, 24);
        p.level().sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1, p.getZ(), 20, 0.3, 0.6, 0.3, 0.05);
        level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1f, 1.4f);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Struck with it, a creature loses every effect on it. */
    static void hit(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || event.getSource().getDirectEntity() != p || !p.getMainHandItem().is(Relics.ALICORN.get())) return;
        LivingEntity e = event.getEntity();
        if (e.getActiveEffects().isEmpty()) return;
        e.removeAllEffects();
        if (e.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.END_ROD, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 12, 0.3, 0.4, 0.3, 0.05);
    }
}
