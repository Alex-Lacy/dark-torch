package darktorch.relic;

import darktorch.DarkTorchMod;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * The Burner (relics/build-entries/06-gevurah.md): its key sets you alight. 60% harder blows, 20% faster, and what you hit
 * catches fire; but a heart goes every 3 seconds, past any armour or potion, and nothing heals you until it's out. Only
 * three kills of hostile things or players, or water, put it out. Taking the ring off does not.
 */
public final class Burner extends RelicItem implements RelicItem.Power {
    static final int EVERY = 60, KILLS = 3;
    static final float HEART = 2;
    static final double HARDER = 0.6, FASTER = 0.2;
    private static final String KEY = "darktorch_burner";
    private static final Identifier ID = DarkTorchMod.id("burner");

    public Burner(Properties properties) {
        super(properties, Grade.BRIAH, true);
    }

    @Override
    public boolean power(ServerPlayer p, ItemStack stack) {
        if (burning(p) || p.isInWater()) return false;
        p.getPersistentData().putInt(KEY, 0);
        p.level().playSound(null, p.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1f, 0.7f);
        return true;
    }

    public static boolean burning(Player p) {
        return p.getPersistentData().contains(KEY);
    }

    static void out(ServerPlayer p) {
        p.getPersistentData().remove(KEY);
        set(p, Attributes.ATTACK_DAMAGE, 0);
        set(p, Attributes.MOVEMENT_SPEED, 0);
        p.level().playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8f, 1f);
    }

    /** Every tick, for anyone burning. */
    static void tick(ServerPlayer p) {
        if (!burning(p)) return;
        if (p.isInWater()) {
            out(p);
            return;
        }
        set(p, Attributes.ATTACK_DAMAGE, HARDER);
        set(p, Attributes.MOVEMENT_SPEED, FASTER);
        if (p.tickCount % 4 == 0) p.level().sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 1, p.getZ(), 3, 0.3, 0.5, 0.3, 0.01);
        if (p.tickCount % EVERY != 0 || p.isCreative() || p.isSpectator()) return;
        if (p.getHealth() > HEART) p.setHealth(p.getHealth() - HEART);
        else p.hurtServer(p.level(), p.damageSources().genericKill(), Float.MAX_VALUE);
    }

    static void hit(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer p && event.getSource().getDirectEntity() == p && burning(p)) event.getEntity().igniteForSeconds(4);
    }

    static void healed(LivingHealEvent event) {
        if (event.getEntity() instanceof Player p && burning(p)) event.setCanceled(true);
    }

    static void killed(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer dead && burning(dead)) dead.getPersistentData().remove(KEY);
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || !burning(p)) return;
        LivingEntity victim = event.getEntity();
        if (!(victim instanceof Enemy) && !(victim instanceof Player)) return;
        int n = p.getPersistentData().getIntOr(KEY, 0) + 1;
        if (n >= KILLS) out(p);
        else p.getPersistentData().putInt(KEY, n);
    }

    private static void set(ServerPlayer p, Holder<Attribute> attribute, double amount) {
        AttributeInstance a = p.getAttribute(attribute);
        if (a == null) return;
        AttributeModifier now = a.getModifier(ID);
        if ((now == null ? 0 : now.amount()) == amount) return;
        a.removeModifier(ID);
        if (amount != 0) a.addPermanentModifier(new AttributeModifier(ID, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
}
