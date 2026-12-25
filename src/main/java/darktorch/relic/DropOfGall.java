package darktorch.relic;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The Drop of Gall (relics/build-entries/08-netzach.md): a sword with netherite's damage and speed. What it hits is Blinded and
 * Slowed for 3 seconds and Withered for 5. A mob struck at a quarter of its health or less dies at once; a boss or a player
 * there only takes half again as much. Each outright kill withers its wielder for 4 seconds. The Hydra gives it, 1 time in 8.
 */
public final class DropOfGall extends RelicItem {
    static final float QUARTER = 0.25f, BLEED = 1.5f;

    public DropOfGall(Properties properties) {
        super(properties, Grade.BRIAH, true);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60), attacker);
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60), attacker);
        target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100), attacker);
    }

    /** Whether a blow from this wielder is the Gall's own: struck by hand, with it in the main hand. */
    static boolean wields(LivingEntity by, net.minecraft.world.damagesource.DamageSource source) {
        return by != null && source.getDirectEntity() == by && by.getMainHandItem().is(Relics.DROP_OF_GALL.get());
    }

    /** Before the blow lands: at a quarter or less, a mob dies outright, and a boss or player bleeds half again. */
    static void incoming(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (!(event.getSource().getEntity() instanceof LivingEntity by) || !wields(by, event.getSource())) return;
        if (target.getHealth() > target.getMaxHealth() * QUARTER) return;
        if (target instanceof Player || ClarentItem.great(target)) {
            event.setAmount(event.getAmount() * BLEED);
            return;
        }
        event.setAmount(Math.max(event.getAmount(), (target.getHealth() + target.getAbsorptionAmount()) * 100));
        by.addEffect(new MobEffectInstance(MobEffects.WITHER, 80));
    }
}
