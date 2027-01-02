package darktorch.abyss.mob;

import darktorch.abyss.kin.Fighter;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Backstabber. Seen a way off, it fades from sight, walks round behind you, and comes back into sight with its knife up a second before
 * it stabs. Then, whether it hit or not, it can be seen for a little over a second, and fades to try again. It never comes at your face, and a blow that
 * lands while it can't be seen brings it out. Its numbers are Balance's to set.
 */
public class Backstabber extends Fighter {
    /** In sight and after nobody, or only just after somebody; out of sight; its knife up, coming into sight; stabbing; and in sight afterwards. */
    public static final int SEEN = 0, FADED = 1, RAISED = 2, STABS = 3, AFTER = 4;
    /** Ticks: how long it lets itself be seen first, how long its knife is up, how far into the stab it lands, how long it's in sight after that, and the least it's gone for. */
    static final int FIRST = 30, RAISES = 20, LANDS = 3, STAYS = 25, GONE = 50;
    /** Blocks: how near it lets itself be seen before it fades, where it stands to raise its knife, and how far the knife reaches. */
    private static final double NEAR = 20, CLOSE = 2.8, REACH = 2.7;
    /** How much of it can be seen, this tick and the last. Only kept where it's drawn. */
    private float seen = 1, seenBefore = 1;
    /** Which way round it's going. */
    private boolean left;

    public Backstabber(EntityType<? extends Backstabber> type, Level level) {
        super(type, level);
        left = random.nextBoolean();
    }

    static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.7) {
            @Override
            public boolean canUse() {
                return getTarget() == null && super.canUse();
            }
        });
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (p, level) -> !taken(level, p)));
    }

    /** Whether another of them is after somebody already. */
    private boolean taken(ServerLevel level, LivingEntity who) {
        return !level.getEntitiesOfClass(Backstabber.class, who.getBoundingBox().inflate(48), b -> b != this && b.isAlive() && b.getTarget() == who).isEmpty();
    }

    /** Whether there's none about a place yet. */
    static boolean alone(ServerLevel level, BlockPos at) {
        return level.getEntitiesOfClass(Backstabber.class, new AABB(at).inflate(96)).isEmpty();
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) return;
        seenBefore = seen;
        // It goes slowly and comes back fast.
        seen = act() == FADED && !isDeadOrDying() ? Math.max(0, seen - 1 / 16f) : Math.min(1, seen + 1 / 8f);
    }

    /** How much of it there is to see, from 0 to 1. */
    public float seen(float partial) {
        return Mth.lerp(partial, seenBefore, seen);
    }

    /** How square its face is to somebody: 1 when they look right at it, -1 when it's right behind them. */
    private double faced(LivingEntity who) {
        Vec3 to = position().subtract(who.position()).horizontal().normalize();
        return to.dot(Vec3.directionFromRotation(0, who.getYHeadRot()));
    }

    private static boolean standing(LivingEntity who) {
        return who.onGround() || who.isInWater() || who.isPassenger() || who.onClimbable();
    }

    @Override
    protected void step(ServerLevel level) {
        LivingEntity who = getTarget();
        if (who != null && !canAttack(who)) who = null;
        switch (act()) {
            case SEEN -> {
                if (who == null) {
                    at = 0;
                    return;
                }
                look(who);
                if (distanceTo(who) > NEAR) {
                    at = Math.min(at, FIRST / 2);
                    walk(who.position(), 0.9);
                } else {
                    getNavigation().stop();
                    if (at >= FIRST) act(FADED);
                }
            }
            case FADED -> {
                if (who == null) {
                    act(SEEN);
                    return;
                }
                look(who);
                round(who);
                if (at >= GONE && distanceTo(who) < CLOSE && faced(who) < -0.5 && standing(who) && hasLineOfSight(who)) {
                    act(RAISED);
                    playSound(SoundEvents.ARMOR_EQUIP_IRON.value(), 0.9f, 1.7f);
                }
            }
            case RAISED -> {
                if (who != null) {
                    look(who);
                    // It keeps up with somebody walking, and not with somebody who runs.
                    if (distanceTo(who) > 1.6) walk(ahead(who), 1.15);
                    else getNavigation().stop();
                }
                if (at >= RAISES) act(STABS);
            }
            case STABS -> {
                getNavigation().stop();
                if (at < LANDS) return;
                playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8f, 1.5f);
                if (who != null && distanceTo(who) < REACH && hasLineOfSight(who)) stab(level, who);
                act(AFTER);
            }
            default -> {
                if (who != null) look(who);
                if (at == 1) getNavigation().stop();
                if (at >= STAYS) act(FADED);
            }
        }
    }

    private void look(LivingEntity who) {
        getLookControl().setLookAt(who, 30, 30);
        if (getNavigation().isDone()) turn(who.position().subtract(position()), 30);
    }

    private boolean walk(Vec3 to, double speed) {
        return tickCount % 4 != 0 && !getNavigation().isDone() || getNavigation().moveTo(to.x, to.y, to.z, speed);
    }

    /** Where somebody will be by the time it has taken a few steps: always going for where they are, it never catches them up. */
    private static Vec3 ahead(LivingEntity who) {
        return who.position().add(who.getKnownMovement().horizontal().scale(6));
    }

    /** Round behind somebody, well out of their way until it's there. */
    private void round(LivingEntity who) {
        Vec3 from = position().subtract(who.position()).horizontal(), back = Vec3.directionFromRotation(0, who.getYHeadRot()).scale(-1);
        double now = Math.atan2(from.z, from.x), to = Math.atan2(back.z, back.x), off = Mth.wrapDegrees(Math.toDegrees(to - now));
        if (Math.abs(off) < 45) {
            walk(ahead(who).add(back.scale(1.4)), 1.35);
            return;
        }
        // Near enough straight in front, either way round is as good, and it keeps to the one it's on.
        if (Math.abs(off) < 130) left = off < 0;
        double next = now + Math.toRadians(left ? -50 : 50), out = Math.clamp(from.length(), 4, 7);
        if (!walk(who.position().add(Math.cos(next) * out, 0, Math.sin(next) * out), 1.35)) left = !left;
    }

    /** No one stab kills whoever was unhurt. */
    public void stab(ServerLevel level, LivingEntity who) {
        spared = who.getHealth() >= who.getMaxHealth() ? who : null;
        try {
            doHurtTarget(level, who);
        } finally {
            spared = null;
        }
    }

    /** Who a stab may not kill, while it lands. */
    private static @Nullable LivingEntity spared;

    /** What's left of a stab once armor and the rest have been at it. */
    static void spare(LivingDamageEvent.Pre event) {
        if (event.getEntity() == spared) event.setNewDamage(Math.min(event.getNewDamage(), spared.getHealth() + spared.getAbsorptionAmount() - 1));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        // Struck with its knife up, it loses the stab.
        if (hurt && isAlive() && source.getEntity() instanceof LivingEntity && (act() == FADED || act() == RAISED)) {
            act(AFTER);
            getNavigation().stop();
        }
        return hurt;
    }

    /** Nobody is nudged by what they can't see. */
    @Override
    public boolean isPushable() {
        return act() != FADED && super.isPushable();
    }

    @Override
    protected void doPush(Entity other) {
        if (act() != FADED) super.doPush(other);
    }

    @Override
    public int dies() {
        return 20;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }
}
