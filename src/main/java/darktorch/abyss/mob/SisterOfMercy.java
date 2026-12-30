package darktorch.abyss.mob;

import darktorch.abyss.Abyss;
import darktorch.abyss.ChesedStorms;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** She never harms anyone, and is merciful to everyone: she heals whoever near her is worst hurt, and raises the dead. */
public class SisterOfMercy extends Monster {
    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(SisterOfMercy.class, EntityDataSerializers.INT);

    /** What she's in the middle of: how long it takes, and the tick of it that the water or the flask leaves her hands. */
    public enum Act {
        NONE(0, 0), MINISTER(36, 14), ANOINT(40, 16), DRINK(38, 21), RITES(0, 0);

        final int takes, at;

        Act(int takes, int at) {
            this.takes = takes;
            this.at = at;
        }
    }

    /** Marks a creature she has already raised once. */
    private static final String RISEN = "darktorch_risen";
    private static final int KNEELS = 40, MINISTERS = 60, ANOINTS = 100;
    private static final double NEAR = 16, RITES = 12;

    /** On the client, the tick that what she's doing last changed. */
    public int changed;
    private LivingEntity whom;
    private int doing;
    private EntityType<?> dead;
    private Vec3 where;
    private int kneeling, patience, thirsty;

    public SisterOfMercy(EntityType<? extends SisterOfMercy> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 36).add(Attributes.MOVEMENT_SPEED, 0.22);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.whenTurning(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACT, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (ACT.equals(data)) changed = tickCount;
    }

    public Act act() {
        return Act.values()[entityData.get(ACT)];
    }

    private void begin(Act act, LivingEntity whom) {
        entityData.set(ACT, act.ordinal());
        this.whom = whom;
        doing = 0;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 7, 1, 1.25));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (dead != null) {
            rites(level);
            return;
        }
        if (act() != Act.NONE) {
            act(level);
            return;
        }
        if (tickCount % MINISTERS == 0) minister(level);
        if (act() == Act.NONE && tickCount % ANOINTS == 0) anoint(level);
        if (act() == Act.NONE && tickCount % 20 == 0 && tickCount >= thirsty && getHealth() < getMaxHealth()) {
            thirsty = tickCount + 100;
            begin(Act.DRINK, null);
        }
    }

    /** Carries on with what she's started, and does it at the moment her hands do. */
    private void act(ServerLevel level) {
        Act act = act();
        if (whom != null) getLookControl().setLookAt(whom, 60, 60);
        if (++doing == act.at) {
            boolean there = whom != null && whom.isAlive() && whom.level() == level && distanceTo(whom) < NEAR * 1.5;
            if (act == Act.MINISTER && there) pour(level, whom);
            if (act == Act.ANOINT && there) lob(level, whom);
            if (act == Act.DRINK) {
                heal(6);
                playSound(SoundEvents.WITCH_DRINK, 1, 1.2f);
            }
        }
        if (doing >= act.takes) begin(Act.NONE, null);
    }

    /** Heals the worst hurt creature near her. It may well be you. */
    private void minister(ServerLevel level) {
        LivingEntity worst = null;
        float least = 0.95f;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(NEAR), e -> e != this && e.isAlive() && !e.isSpectator() && !(e instanceof SisterOfMercy) && !darktorch.fight.AtBay.shut(e, false))) {
            float left = e.getHealth() / e.getMaxHealth();
            if (left < least && hasLineOfSight(e)) {
                least = left;
                worst = e;
            }
        }
        if (worst == null) return;
        lookAt(worst, 60, 60);
        begin(Act.MINISTER, worst);
    }

    private void pour(ServerLevel level, LivingEntity worst) {
        worst.heal(6);
        worst.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
        lookAt(worst, 60, 60);
        Vec3 from = position().add(0, 1.2, 0), to = worst.getBoundingBox().getCenter();
        for (double k = 0; k < 1; k += 1.5 / Math.max(1.5, from.distanceTo(to))) {
            Vec3 p = from.lerp(to, k).add(0, Math.sin(k * Math.PI) * 1.2, 0);
            level.sendParticles(ParticleTypes.FALLING_WATER, p.x, p.y, p.z, 3, 0.1, 0.1, 0.1, 0);
        }
        level.sendParticles(ParticleTypes.HEART, to.x, to.y + 0.6, to.z, 3, 0.3, 0.3, 0.3, 0);
        playSound(SoundEvents.BOTTLE_EMPTY, 1, 1.3f);
    }

    /** Lobs a flask of oil, slowly, at someone in the air. It heals nobody and it's meant kindly. */
    private void anoint(ServerLevel level) {
        Player flier = level.getNearestPlayer(getX(), getY(), getZ(), NEAR, e -> e instanceof Player q && darktorch.abyss.AbyssRules.canHurt(q) && !q.onGround() && (q.getAbilities().flying || q.isFallFlying()) && !q.hasEffect(ChesedStorms.OILED) && hasLineOfSight(q));
        if (flier == null) return;
        lookAt(flier, 60, 60);
        begin(Act.ANOINT, flier);
    }

    public void lob(ServerLevel level, LivingEntity p) {
        lookAt(p, 60, 60);
        var flask = new darktorch.abyss.ChesedOil.Flask(level, this, new net.minecraft.world.item.ItemStack(darktorch.abyss.AbyssBlocks.ANOINTING_OIL.get()));
        // Worked back from where it should be in a second or so, with the weight and drag every thrown thing has.
        Vec3 to = p.getBoundingBox().getCenter().subtract(flask.position());
        int flight = 8 + (int) (to.horizontalDistance() * 1.1);
        double carry = 0, drop = 0, falling = 0;
        for (int t = 0; t < flight; t++) {
            carry += Math.pow(0.99, t + 1);
            falling = (falling + darktorch.abyss.ChesedOil.Flask.WEIGHT) * 0.99;
            drop += falling;
        }
        flask.setDeltaMovement(to.x / carry, (to.y + drop) / carry, to.z / carry);
        level.addFreshEntity(flask);
        playSound(SoundEvents.WITCH_THROW, 1, 0.8f);
    }

    /** Goes to whatever fell and kneels over it; if nobody stops her, it gets up again. */
    private void rites(ServerLevel level) {
        if (--patience <= 0) {
            forget();
            return;
        }
        if (position().distanceTo(where) > 2.2) {
            getNavigation().moveTo(where.x, where.y, where.z, 1.4);
            return;
        }
        getNavigation().stop();
        if (act() != Act.RITES) begin(Act.RITES, null);
        level.sendParticles(ParticleTypes.SOUL, where.x, where.y + 0.2, where.z, 1, 0.4, 0.1, 0.4, 0.02);
        if (++kneeling < KNEELS) return;
        if (dead.create(level, EntitySpawnReason.TRIGGERED) instanceof Mob risen) {
            risen.snapTo(where.x, where.y, where.z, getYRot(), 0);
            risen.finalizeSpawn(level, level.getCurrentDifficultyAt(blockPosition()), EntitySpawnReason.TRIGGERED, null);
            risen.setHealth(risen.getMaxHealth() / 2);
            risen.getPersistentData().putBoolean(RISEN, true);
            level.addFreshEntity(risen);
            level.playSound(null, risen.blockPosition(), SoundEvents.BELL_RESONATE, getSoundSource(), 0.8f, 1.6f);
        }
        forget();
    }

    private void forget() {
        dead = null;
        kneeling = 0;
        if (act() == Act.RITES) begin(Act.NONE, null);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        // Lightning bends away from her.
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING)) return false;
        boolean hurt = super.hurtServer(level, source, damage);
        if (hurt) forget();
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (source.getEntity() instanceof ServerPlayer p && p.level().dimension() == Abyss.LEVEL) {
            ChesedStorms.spend(p);
            p.sendSystemMessage(Component.translatable("message.darktorch.chesed.sister"), true);
        }
    }

    /** Any hostile creature that dies near her, she goes to. */
    static void died(LivingDeathEvent event) {
        LivingEntity e = event.getEntity();
        if (!(e.level() instanceof ServerLevel level) || !(e instanceof Mob m) || !(e instanceof Enemy) || e instanceof SisterOfMercy || m.getPersistentData().getBooleanOr(RISEN, false)) return;
        if (e.level().dimension() != Abyss.LEVEL) return;
        for (SisterOfMercy s : level.getEntitiesOfClass(SisterOfMercy.class, new AABB(e.position(), e.position()).inflate(RITES), s -> s.isAlive() && s.dead == null)) {
            s.dead = e.getType();
            s.where = e.position();
            s.patience = 200;
            s.kneeling = 0;
            return;
        }
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITCH_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return SoundEvents.WITCH_DEATH;
    }
}
