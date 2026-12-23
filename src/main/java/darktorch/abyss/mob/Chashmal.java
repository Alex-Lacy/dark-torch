package darktorch.abyss.mob;

import darktorch.abyss.AbyssNet;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.ChesedStorms;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A knot of gold lightning round an amber heart. It speaks for eight seconds, burning and throwing bolts, and is silent
 * for four, dim and with nothing round it: that's when to strike.
 */
public class Chashmal extends Monster implements ChesedMobs.Charged {
    private static final EntityDataAccessor<Boolean> SPEAKING = SynchedEntityData.defineId(Chashmal.class, EntityDataSerializers.BOOLEAN);
    private static final int SPEAKS = 160, SILENT = 80, LOUD = 240, AIMS = 20, RESTS = 30;

    /** Ticks left of this turn, and of the bolt it's aiming. */
    private int turn, aiming = -RESTS;

    public Chashmal(EntityType<? extends Chashmal> type, Level level) {
        super(type, level);
        setNoGravity(true);
        xpReward = 10;
        turn = 40 + random.nextInt(60);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 28).add(Attributes.ARMOR, 4).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SPEAKING, false);
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public boolean speaking() {
        return entityData.get(SPEAKING);
    }

    /** A bolt heals it and sets it speaking at once, for longer. */
    @Override
    public void charge() {
        heal(getMaxHealth());
        speak(LOUD);
    }

    @Override
    public boolean charged() {
        return speaking();
    }

    private void speak(int ticks) {
        entityData.set(SPEAKING, true);
        turn = ticks;
        playSound(SoundEvents.BEACON_POWER_SELECT, 1.4f, 1.6f);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        LivingEntity target = getTarget();
        if (--turn <= 0) {
            if (speaking()) {
                entityData.set(SPEAKING, false);
                turn = SILENT;
                playSound(SoundEvents.BEACON_DEACTIVATE, 0.9f, 1.8f);
            } else speak(SPEAKS);
        }
        Vec3 wish;
        if (target == null || !target.isAlive()) {
            wish = new Vec3(Math.sin(tickCount * 0.02 + getId()), Math.sin(tickCount * 0.05) * 0.4, Math.cos(tickCount * 0.017 + getId())).scale(0.05);
            aiming = -RESTS;
        } else {
            // It keeps off while it speaks. Silent, it only drifts, and can be caught.
            double a = tickCount * 0.02 + getId() * 1.7, r = speaking() ? 9 : 5;
            Vec3 to = target.position().add(Math.cos(a) * r, speaking() ? 3.5 : 1.2, Math.sin(a) * r).subtract(position());
            wish = to.normalize().scale(Math.min(speaking() ? 0.3 : 0.1, to.length() * 0.1));
            if (horizontalCollision) wish = wish.add(0, 0.25, 0);
            lookAt(target, 30, 30);
            bolt(level, target);
        }
        setDeltaMovement(getDeltaMovement().lerp(wish, 0.15));
        needsSync = true;
        if (speaking() && tickCount % 12 == 0) playSound(SoundEvents.BEE_LOOP_AGGRESSIVE, 0.5f, 0.6f + random.nextFloat() * 0.9f);
    }

    /** A second's aiming, then a bolt that jumps on to two more players near the first. */
    private void bolt(ServerLevel level, LivingEntity target) {
        if (!speaking()) {
            aiming = -RESTS;
            return;
        }
        if (++aiming < 0) return;
        if (distanceTo(target) > 24 || !hasLineOfSight(target)) {
            aiming = -5;
            return;
        }
        Vec3 from = position().add(0, 0.45, 0), at = target.getBoundingBox().getCenter();
        if (aiming < AIMS) {
            if (aiming % 2 == 0) for (double k = 0.1; k < 1; k += 0.08) {
                Vec3 q = from.lerp(at, k);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 1, 0.02, 0.02, 0.02, 0);
            }
            return;
        }
        aiming = -RESTS;
        playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 1.2f, 1.5f);
        Vec3 link = from;
        LivingEntity next = target;
        java.util.Set<LivingEntity> had = new java.util.HashSet<>();
        for (int k = 0; k < 3 && next != null; k++) {
            had.add(next);
            Vec3 on = next.getBoundingBox().getCenter();
            AbyssNet.bolt(level, link, on.y, on);
            if (AbyssRules.canHurt(next)) {
                next.hurtServer(level, damageSources().mobAttack(this), 7 - k * 2);
                if (next instanceof Player p) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(ChesedStorms.SHOCKED, 30, 0, false, false, true));
            }
            link = on;
            next = level.getEntitiesOfClass(Player.class, new AABB(on, on).inflate(8), p -> !had.contains(p) && AbyssRules.canHurt(p)).stream().findFirst().orElse(null);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (!speaking()) damage *= 2;
        boolean hurt = super.hurtServer(level, source, damage);
        // Struck by hand while it speaks, it strikes back.
        if (hurt && speaking() && source.getDirectEntity() instanceof Player p && AbyssRules.canHurt(p)) {
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(ChesedStorms.SHOCKED, 30, 0, false, false, true));
            p.hurtServer(level, damageSources().mobAttack(this), 3);
            AbyssNet.bolt(level, position().add(0, 0.45, 0), p.getY() + 1, p.position());
        }
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(level() instanceof ServerLevel level) || !speaking()) return;
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.5, getZ(), 60, 0.4, 0.4, 0.4, 0.8);
        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(3), AbyssRules::canHurt)) ChesedStorms.jolt(level, p, 5);
    }

    @Override
    public boolean causeFallDamage(double distance, float by, DamageSource source) {
        return false;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.AMETHYST_CLUSTER_HIT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return SoundEvents.AMETHYST_CLUSTER_BREAK;
    }
}
