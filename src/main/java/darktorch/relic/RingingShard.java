package darktorch.relic;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * The Ringing Shard (relics/round-2027-01-02-a.md, sections 2 and 7; AL: the Watcher's prize is "player unique guaranteed"): Briah,
 * charm, the Watcher's certain prize, once for each player. It stops one whole blow from a creature or a player and rings, and
 * everything hidden within 12 blocks is shown to everyone near for 3 seconds. Then it's dull for 90 seconds. Press its key just before
 * a blow and it rings true, back in 45; a press with no blow after it dulls it for 20. Fire, poison, falls and the void neither spend
 * it nor are stopped.
 *
 * <p>What the ring shows (section 7): anything under invisibility and every creature made unseen (anything the game draws as
 * invisible). Not a player who is only sneaking. The Pall's mound, the Hiding Place's stones, the real Sleepwalker and mimics are
 * left for when those show themselves (see the PR).
 */
public final class RingingShard extends RelicItem implements RelicItem.Power {
    public static final int DULL = 90 * 20, TRUE = 45 * 20, MISTIMED = 20 * 20, SHOWS = 60, READY = 10;
    public static final double REACH = 12;
    private static final String DULL_UNTIL = "darktorch_shard_dull", PRESSED = "darktorch_shard_pressed";

    public RingingShard(Properties properties) {
        super(properties, Grade.BRIAH, false);
    }

    public static boolean worn(Player p) {
        return Relics.isWorn(p, Relics.RINGING_SHARD.get());
    }

    public static boolean ready(ServerPlayer p) {
        return worn(p) && p.level().getGameTime() >= p.getPersistentData().getLongOr(DULL_UNTIL, 0);
    }

    static void dull(ServerPlayer p, int ticks) {
        long until = p.level().getGameTime() + ticks;
        p.getPersistentData().putLong(DULL_UNTIL, until);
        mark(p, until);
    }

    /** The worn shard carries its dull time too, so everyone's client can draw it dull. 0 clears it. */
    private static void mark(ServerPlayer p, long until) {
        var places = Relics.places(p);
        for (int i = 0; i < places.size(); i++) if (places.get(i).is(Relics.RINGING_SHARD.get())) {
            var shard = places.get(i).copy();
            if (until > 0) shard.set(Relics.RESTS_UNTIL.get(), until);
            else shard.remove(Relics.RESTS_UNTIL.get());
            Relics.put(p, i, shard);
        }
    }

    /** Its key, just before a blow: rings true if a blow comes within half a second; if none does, it's dull for 20. */
    @Override
    public boolean power(ServerPlayer p, ItemStack stack) {
        if (!ready(p)) return false;
        p.getPersistentData().putLong(PRESSED, p.level().getGameTime());
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_STEP, SoundSource.PLAYERS, 0.7f, 1.8f);
        return true;
    }

    /** A press that no blow followed. */
    static void tick(ServerPlayer p) {
        CompoundTag t = p.getPersistentData();
        if (!t.contains(PRESSED) || p.level().getGameTime() - t.getLongOr(PRESSED, 0) <= READY) return;
        t.remove(PRESSED);
        dull(p, MISTIMED);
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, 0.8f, 0.5f);
    }

    /** Whether it stops this: a blow from a creature or a player, not fire, poison, a fall or the void. */
    public static boolean stops(DamageSource source) {
        return source.getEntity() instanceof LivingEntity && !source.is(DamageTypeTags.IS_FIRE) && !source.is(DamageTypeTags.IS_FALL)
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !source.is(net.minecraft.world.damagesource.DamageTypes.MAGIC) && !source.is(net.minecraft.world.damagesource.DamageTypes.WITHER);
    }

    static void struck(LivingIncomingDamageEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer p) || !stops(event.getSource()) || !ready(p)) return;
        event.setCanceled(true);
        CompoundTag t = p.getPersistentData();
        boolean rungTrue = t.contains(PRESSED) && p.level().getGameTime() - t.getLongOr(PRESSED, 0) <= READY;
        t.remove(PRESSED);
        dull(p, rungTrue ? TRUE : DULL);
        ring(p.level(), p, rungTrue);
    }

    /** It rings, and what's hidden near is shown to all. */
    public static int ring(ServerLevel level, ServerPlayer p, boolean rungTrue) {
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.5f, rungTrue ? 1.6f : 1.1f);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.6f, rungTrue ? 2f : 1.5f);
        level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.2, p.getZ(), rungTrue ? 30 : 16, 0.5, 0.6, 0.5, 0.05);
        int shown = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p.position(), p.position()).inflate(REACH), e -> e != p && e.isAlive() && e.distanceTo(p) <= REACH)) {
            if (!hidden(e)) continue;
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, SHOWS, 0, false, false));
            shown++;
        }
        return shown;
    }

    /** Hidden from sight: invisible by effect, or made unseen. Not a player who only sneaks. */
    public static boolean hidden(LivingEntity e) {
        return e.isInvisible() || e.hasEffect(MobEffects.INVISIBILITY);
    }

    /** Film helper: the shard on, a zombie coming, and a pig made invisible off to the side. */
    public static void film(ServerPlayer p) {
        forget(p);
        Relics.putOn(p, new ItemStack(Relics.RINGING_SHARD.get()));
        ServerLevel level = p.level();
        var look = p.getLookAngle().multiply(1, 0, 1).normalize();
        var z = net.minecraft.world.entity.EntityTypes.ZOMBIE.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        z.snapTo(p.getX() + look.x * 4, p.getY(), p.getZ() + look.z * 4, p.getYRot() + 180, 0);
        z.setTarget(p);
        level.addFreshEntity(z);
        var pig = net.minecraft.world.entity.EntityTypes.PIG.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        pig.snapTo(p.getX() + look.x * 7 - look.z * 2, p.getY(), p.getZ() + look.z * 7 + look.x * 2, 0, 0);
        pig.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20 * 60, 0, false, false));
        level.addFreshEntity(pig);
    }

    public static void tickForTests(ServerPlayer p) {
        tick(p);
    }

    public static void forget(ServerPlayer p) {
        mark(p, 0);
        p.getPersistentData().remove(DULL_UNTIL);
        p.getPersistentData().remove(PRESSED);
    }
}
