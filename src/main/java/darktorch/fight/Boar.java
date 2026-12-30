package darktorch.fight;

import darktorch.abyss.mob.Blows;
import darktorch.abyss.mob.SquareOn;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A boar of the dead garden. It has one thing it does, which is to charge: a straight run it can't turn out of, and a moment's breath after.
 * Dead, it's a patch of flowers, and it comes up out of them unless they're burned ({@link darktorch.abyss.Bodies}).
 */
public class Boar extends Monster {
    private static final EntityDataAccessor<Integer> DOES = SynchedEntityData.defineId(Boar.class, EntityDataSerializers.INT);
    public static final int WALKS = 0, PAWS = 1, RUNS = 2, BLOWS = 3;
    private static final int PAW = 22, RUN = 24, BREATH = 40;
    private static final double HEARTS = 3;
    private int since, began, rest;
    private Vec3 line = Vec3.ZERO;
    private boolean met;

    public Boar(EntityType<? extends Boar> type, Level level) {
        super(type, level);
        xpReward = 6;
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.always(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DOES, WALKS);
    }

    public int does() {
        return entityData.get(DOES);
    }

    /** How long it has been at it, as its picture sees it. */
    public float age(float partial) {
        return tickCount - began + partial;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DOES.equals(key)) began = tickCount;
    }

    private void does(int what) {
        entityData.set(DOES, what);
        since = 0;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        since++;
        rest--;
        LivingEntity t = getTarget();
        switch (does()) {
            case PAWS -> {
                getNavigation().stop();
                setDeltaMovement(0, getDeltaMovement().y, 0);
                if (since < PAW - 7 && t != null) turn(Zone.yaw(t.position().subtract(position())));
                line = Vec3.directionFromRotation(0, getYRot());
                if (since % 7 == 3) playSound(SoundEvents.HOGLIN_STEP, 1, 0.8f);
                if (since >= PAW) {
                    met = false;
                    does(RUNS);
                    playSound(SoundEvents.HOGLIN_ATTACK, 1, 1.1f);
                }
            }
            case RUNS -> {
                setDeltaMovement(line.x * 0.6, getDeltaMovement().y, line.z * 0.6);
                turn(Zone.yaw(line));
                if (!met && t != null && getBoundingBox().inflate(0.4).move(line.scale(0.5)).intersects(t.getBoundingBox())) {
                    met = true;
                    if (Blows.hit(level, this, t, HEARTS)) Blows.push(t, line, 1, 0.4);
                }
                if (since >= RUN || since > 3 && horizontalCollision || met && since > 6) does(BLOWS);
            }
            case BLOWS -> {
                if (since >= BREATH) {
                    does(WALKS);
                    rest = 10;
                }
            }
            default -> {
                if (t == null || !t.isAlive()) return;
                double d = distanceTo(t);
                if (d > 11 || !getSensing().hasLineOfSight(t)) {
                    if (since % 10 == 0) getNavigation().moveTo(t, 1.25);
                } else if (rest <= 0 && onGround()) does(PAWS);
            }
        }
    }

    private void turn(float yaw) {
        setYRot(net.minecraft.util.Mth.approachDegrees(getYRot(), yaw, 25));
        yBodyRot = yHeadRot = getYRot();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.HOGLIN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.HOGLIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.HOGLIN_DEATH;
    }
}
