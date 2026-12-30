package darktorch.endgame;

import darktorch.abyss.mob.SquareOn;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * A Watching Eye: torn off Abaddon's wheels in the Eclipse. It circles the boss on a visible tether and,
 * while any lives, the boss takes a quarter damage. It also fires a weaker gaze of its own.
 */
public class WatchingEye extends Monster {
    public static final double HEALTH = 30;
    public static final float GAZE_DAMAGE = 4f;
    static final int CHARGE = 20, LOCK = 15;

    private static final EntityDataAccessor<Boolean> DATA_CHARGING = SynchedEntityData.defineId(WatchingEye.class, EntityDataSerializers.BOOLEAN);

    private UUID owner;
    private double orbit;
    private int gazeTicks = -1, gazeCd = 60;
    private LivingEntity gazeTarget;
    private Vec3 aim;

    public WatchingEye(EntityType<? extends WatchingEye> type, Level level) {
        super(type, level);
        setNoGravity(true);
        xpReward = 5;
        setPersistenceRequired();
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.whenTurning(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CHARGING, false);
    }

    public boolean charging() { return entityData.get(DATA_CHARGING); }

    void setOwner(Abaddon boss, double angle) {
        owner = boss.getUUID();
        orbit = angle;
        gazeCd = 40 + (int) (angle * 20);
    }

    boolean isOwnedBy(Abaddon boss) {
        return boss.getUUID().equals(owner);
    }

    @Override
    public void tick() {
        noPhysics = true;
        super.tick();
        noPhysics = false;
        setNoGravity(true);
    }

    @Override
    public void travel(Vec3 input) {
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(0.85));
    }

    @Override public boolean isPushable() { return false; }
    @Override public void push(Entity entity) {}
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public void checkDespawn() {}
    @Override public boolean causeFallDamage(double distance, float multiplier, DamageSource source) { return false; }
    @Override public boolean canBeAffected(MobEffectInstance effect) { return effect.is(MobEffects.GLOWING); }
    @Override protected SoundEvent getAmbientSound() { return null; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.AMETHYST_CLUSTER_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENDER_EYE_DEATH; }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypes.IN_WALL) || source.getEntity() instanceof Abaddon || source.getEntity() instanceof WatchingEye))
            return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!(owner != null && level.getEntity(owner) instanceof Abaddon boss && boss.isAlive())) {
            kill(level);
            return;
        }
        Vec3 c = boss.centre();
        // Circle the boss, bobbing, a little further out than its wheels. (The goal is for its feet: its middle rides
        // where it always did, half a block under the boss's centre plus the bob.)
        orbit += 0.02;
        Vec3 goal = c.add(Math.cos(orbit) * 9, 0.45 - getBbHeight() / 2 - 0.5 + Math.sin(tickCount * 0.07 + orbit) * 2, Math.sin(orbit) * 9);
        Vec3 v = getDeltaMovement().scale(0.7).add(goal.subtract(position()).scale(0.05));
        if (v.length() > 0.5) v = v.normalize().scale(0.5);
        setDeltaMovement(v);
        Vec3 me = position().add(0, getBbHeight() / 2, 0);
        if (tickCount % 4 == 0) Abaddon.tracer(level, me, c, new DustParticleOptions(Abaddon.EYE_VIOLET, 0.7f), 1.1);

        // Its own gaze: pick the nearest fighter, trace a line, lock, fire.
        if (gazeTicks < 0 && --gazeCd <= 0) {
            ServerPlayer best = null;
            double bd = 32 * 32;
            for (ServerPlayer p : level.players()) {
                if (!p.isAlive() || p.isSpectator() || p.isCreative()) continue;
                double d = p.distanceToSqr(this);
                if (d < bd) { bd = d; best = p; }
            }
            if (best != null) {
                gazeTarget = best;
                gazeTicks = 0;
                entityData.set(DATA_CHARGING, true);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.HOSTILE, 1.5f, 0.6f);
            } else gazeCd = 20;
        }
        if (gazeTarget != null) {
            double dx = gazeTarget.getX() - getX(), dz = gazeTarget.getZ() - getZ();
            float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
            setYRot(yaw);
            yBodyRot = yaw;
            yHeadRot = yaw;
        }
        if (gazeTicks >= 0) {
            gazeTicks++;
            if (gazeTicks <= LOCK) aim = gazeTarget.position().add(0, gazeTarget.getBbHeight() * 0.6, 0);
            if (gazeTicks % 2 == 0) Abaddon.tracer(level, me, aim, new DustParticleOptions(Abaddon.GAZE_RED, gazeTicks > LOCK ? 1.1f : 0.6f), 0.8);
            if (gazeTicks >= CHARGE) {
                Abaddon.beam(level, this, me, aim, GAZE_DAMAGE, 3);
                gazeTicks = -1;
                gazeCd = 110 + getRandom().nextInt(40);
                gazeTarget = null;
                entityData.set(DATA_CHARGING, false);
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel level) {
            Vec3 me = position().add(0, getBbHeight() / 2, 0);
            level.sendParticles(new DustParticleOptions(Abaddon.EYE_VIOLET, 1.5f), me.x, me.y, me.z, 30, 0.4, 0.4, 0.4, 0);
            level.sendParticles(ParticleTypes.END_ROD, me.x, me.y, me.z, 20, 0.1, 0.1, 0.1, 0.2);
            level.playSound(null, me.x, me.y, me.z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 2f, 0.6f);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        if (owner != null) out.store("Owner", UUIDUtil.CODEC, owner);
        out.putDouble("Orbit", orbit);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        in.read("Owner", UUIDUtil.CODEC).ifPresent(u -> owner = u);
        orbit = in.getDoubleOr("Orbit", 0);
    }
}
