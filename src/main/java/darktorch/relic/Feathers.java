package darktorch.relic;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * Two of Tiferet's feathers (relics/build-entries/07-tiferet.md). The Peacock Feather cries in your ear, from the hunter's
 * side, when anything begins to hunt you, at most once in 5 seconds. The Phoenix Feather burns you to ash instead of letting
 * you die: you rise where you fell at full health with everything within 6 blocks alight, and the feather is spent.
 */
public final class Feathers {
    private Feathers() {}

    static final int CRY_EVERY = 100, RISE = 60;
    static final double ALIGHT = 6;
    private static final String CRIED = "darktorch_peacock_cried";

    static void hunted(LivingChangeTargetEvent event) {
        if (!(event.getNewAboutToBeSetTarget() instanceof ServerPlayer p) || event.getEntity() instanceof net.minecraft.world.entity.player.Player) return;
        if (event.getEntity() instanceof net.minecraft.world.entity.Mob m && m.getTarget() == p) return;
        if (!Relics.isWorn(p, Relics.PEACOCK_FEATHER.get())) return;
        long now = p.level().getGameTime();
        if (now - p.getPersistentData().getLongOr(CRIED, Long.MIN_VALUE / 2) < CRY_EVERY) return;
        p.getPersistentData().putLong(CRIED, now);
        cry(p, event.getEntity());
    }

    /** A cry only this player hears, a few blocks off toward the hunter. */
    static void cry(ServerPlayer p, LivingEntity hunter) {
        Vec3 toward = hunter.position().subtract(p.position());
        Vec3 at = p.getEyePosition().add(toward.lengthSqr() < 1e-4 ? Vec3.ZERO : toward.normalize().scale(4));
        p.connection.send(new ClientboundSoundPacket(Holder.direct(SoundEvents.PARROT_AMBIENT), SoundSource.PLAYERS, at.x, at.y, at.z, 0.9f, 1.6f, p.getRandom().nextLong()));
    }

    /** About one shed feather every 2 hours from a flock of four: each peacock, once a minute, 1 time in 480. */
    static final int SHED_IN = 480;

    static void shed(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof darktorch.abyss.kin.QuietBeasts.Peacock bird) || bird.tickCount % 1200 != 0 || !(bird.level() instanceof net.minecraft.server.level.ServerLevel level)) return;
        if (level.getRandom().nextInt(SHED_IN) == 0) bird.spawnAtLocation(level, new ItemStack(Relics.PEACOCK_FEATHER.get()));
    }

    static void died(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) && p.getY() < p.level().getMinY()) return;
        List<ItemStack> places = Relics.places(p);
        int at = -1;
        for (int i = 0; i < places.size(); i++) if (places.get(i).is(Relics.PHOENIX_FEATHER.get())) at = i;
        if (at < 0) return;
        event.setCanceled(true);
        Relics.put(p, at, ItemStack.EMPTY);
        p.setHealth(p.getMaxHealth());
        p.removeAllEffects();
        p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, RISE, 4, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, RISE + 100, 0, false, false));
        var level = p.level();
        RelicShow.on(p, RelicShow.Kind.ASH, RISE);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, p.getX(), p.getY() + 1, p.getZ(), 80, 0.6, 1, 0.6, 0.05);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 30, 0.4, 0.8, 0.4, 0.02);
        level.playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.2f, 0.6f);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(ALIGHT), e -> e != p && e.distanceTo(p) <= ALIGHT)) e.igniteForSeconds(5);
    }
}
