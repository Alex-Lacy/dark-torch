package darktorch.court;

import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Seraph's coal. It sticks where it lands, to the ground, to a mob or to you, glows hotter for 3 seconds, and bursts.
 * Bursting on you, it burns away your Wrath and the ordinary harms on you, and for 6 seconds you may look at the face.
 */
public class SeraphCoal extends ThrowableItemProjectile {
    /** Ticks from sticking to the burst; how far the burst reaches; how long the licence to look lasts. */
    public static final int FUSE = 60, GRACE = 120, LAID_FUSE = 80;
    /** A laid coal bursts twice as wide. */
    private boolean laid;
    static final double REACH = 2;
    static final float HEARTS = 5;

    /** Told to clients, so that it is drawn heating up. */
    private static final EntityDataAccessor<Boolean> DATA_STUCK = SynchedEntityData.defineId(SeraphCoal.class, EntityDataSerializers.BOOLEAN);
    /** The id of the creature it has stuck to, or -1. */
    private static final EntityDataAccessor<Integer> DATA_ON = SynchedEntityData.defineId(SeraphCoal.class, EntityDataSerializers.INT);

    private int stuckSince;
    private Vec3 stuckAt;
    private UUID stuckTo;
    private int stuckFor = -1;

    public SeraphCoal(EntityType<? extends SeraphCoal> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STUCK, false);
        builder.define(DATA_ON, -1);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_STUCK.equals(key)) stuckSince = tickCount;
    }

    /** Ticks since it stuck, and ticks it flew, for drawing. */
    public float stuckAge(float partial) { return stuck() ? tickCount - stuckSince + partial : 0; }
    public float flown(float partial) { return stuck() ? stuckSince : tickCount + partial; }

    @Override
    protected Item getDefaultItem() {
        return Court.COAL_ITEM.get();
    }

    /** Thrown from the Seraph's tongs in an arc that comes down at this spot. */
    static SeraphCoal thrown(ServerLevel level, Seraph by, Vec3 at) {
        SeraphCoal c = new SeraphCoal(Court.COAL.get(), level);
        c.setOwner(by);
        Vec3 start = by.position().add(0, 0.6, 0);
        c.setPos(start);
        // Flight time in ticks for the distance; the gravity of a thrown thing is 0.03 a tick.
        double flat = Math.hypot(at.x - start.x, at.z - start.z);
        int t = (int) Math.max(12, Math.min(40, flat * 1.2));
        double g = c.getDefaultGravity();
        c.setDeltaMovement((at.x - start.x) / t, (at.y - start.y) / t + 0.5 * g * t, (at.z - start.z) / t);
        level.addFreshEntity(c);
        return c;
    }

    /** Set down by the Seraph among a crowd: it lies where it is put, waits 4 s, and bursts twice as wide. */
    static SeraphCoal laid(ServerLevel level, Seraph by, Vec3 at) {
        SeraphCoal c = new SeraphCoal(Court.COAL.get(), level);
        c.setOwner(by);
        c.setPos(at.add(0, 0.2, 0));
        c.laid = true;
        level.addFreshEntity(c);
        c.stuckAt = c.position();
        c.stick();
        return c;
    }

    public boolean laid() { return laid; }

    @Override
    public void tick() {
        if (stuckFor < 0 && !stuck()) {
            super.tick();
            if (!level().isClientSide() && tickCount > 200) discard();
            return;
        }
        if (!(level() instanceof ServerLevel level)) {
            baseTick();
            return;
        }
        Entity on = stuckTo != null ? level.getEntity(stuckTo) : null;
        if (stuckTo != null && (on == null || !on.isAlive())) {
            stuckAt = position();
            stuckTo = null;
            on = null;
        }
        entityData.set(DATA_ON, on != null ? on.getId() : -1);
        setPos(on != null ? on.position().add(0, on.getBbHeight() * 0.6, 0) : stuckAt);
        setDeltaMovement(Vec3.ZERO);
        stuckFor++;
        // A tick that quickens for 3 seconds.
        int every = Math.max(2, 12 - stuckFor / 6);
        if (stuckFor % every == 0) level.playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.HOSTILE, 1.2f, 1.2f + stuckFor / 60f);
        level.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 1 + stuckFor / 20, 0.1, 0.1, 0.1, 0.01);
        if (stuckFor >= (laid ? LAID_FUSE : FUSE)) burst(level, on);
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        if (stuckFor >= 0) return;
        stuckAt = hit.getLocation();
        stick();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (stuckFor >= 0 || hit.getEntity() == getOwner() || !(hit.getEntity() instanceof LivingEntity)) return;
        stuckTo = hit.getEntity().getUUID();
        stick();
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return e != getOwner() && !(e instanceof Seraph) && super.canHitEntity(e);
    }

    private void stick() {
        stuckFor = 0;
        entityData.set(DATA_STUCK, true);
        setNoGravity(true);
        setDeltaMovement(Vec3.ZERO);
        if (stuckAt == null) stuckAt = position();
    }

    /** Sticks it to this creature at once: for tests. */
    public void stickTo(LivingEntity e) {
        stuckTo = e.getUUID();
        stick();
    }

    public boolean stuckOn(Entity e) { return e != null && entityData.get(DATA_ON) == e.getId(); }

    public boolean stuck() {
        return entityData.get(DATA_STUCK);
    }

    /** 4 blocks across, 5 hearts at the centre, and alight. It hurts mobs as much as you. */
    private void burst(ServerLevel level, Entity on) {
        Vec3 at = position();
        level.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 20, 0.6, 0.4, 0.6, 0.2);
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 40, 1, 0.6, 1, 0.08);
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2f, 1.5f);
        DamageSource fire = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(DamageTypes.IN_FIRE), this, getOwner());
        double reach = laid ? REACH * 2 : REACH;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(reach + 1), e -> e.isAlive() && !(e instanceof Seraph))) {
            double d = e == on ? 0 : e.getBoundingBox().distanceToSqr(at);
            if (d > reach * reach) continue;
            float share = (float) (1 - 0.5 * Math.sqrt(d) / reach);
            e.damageCooldownTime = 0;
            e.hurtServer(level, fire, Judgment.raw(HEARTS) * share);
            e.igniteForSeconds(4);
        }
        if (on instanceof ServerPlayer p && p.isAlive()) {
            cleanse(p);
            if (getOwner() instanceof Seraph s) s.coalBurst(level.getGameTime());
        }
        discard();
    }

    /**
     * "Your guilt is taken away." Every point of Wrath and every ordinary harmful effect burns off; not the ascent curse,
     * whose medicine is manna, nor anything of the mod's own. For 6 seconds the bare face doesn't burn you.
     */
    public static void cleanse(ServerPlayer p) {
        darktorch.abyss.Gevurah.setWrath(p, 0);
        for (MobEffectInstance e : java.util.List.copyOf(p.getActiveEffects())) {
            var effect = e.getEffect();
            if (effect.value().getCategory() != MobEffectCategory.HARMFUL) continue;
            if (effect.is(MobEffects.NAUSEA) || effect.is(MobEffects.HUNGER) || effect.is(MobEffects.WEAKNESS)) continue;
            if (effect.unwrapKey().map(k -> !k.identifier().getNamespace().equals("minecraft")).orElse(true)) continue;
            p.removeEffect(effect);
        }
        p.addEffect(new MobEffectInstance(Court.CLEANSED, GRACE, 0, true, false, false));
        p.level().playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.6f, 1.8f);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Stuck", stuckFor);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        stuckFor = in.getIntOr("Stuck", -1);
        if (stuckFor >= 0) {
            stuckAt = position();
            entityData.set(DATA_STUCK, true);
            setNoGravity(true);
        }
    }
}
