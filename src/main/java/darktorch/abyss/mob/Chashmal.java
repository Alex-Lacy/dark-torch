package darktorch.abyss.mob;

import darktorch.abyss.AbyssNet;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.ChesedStorms;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.ai.control.BodyRotationControl;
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
    private static final EntityDataAccessor<Boolean> SPEAKING = SynchedEntityData.defineId(Chashmal.class, EntityDataSerializers.BOOLEAN), FALLEN = SynchedEntityData.defineId(Chashmal.class, EntityDataSerializers.BOOLEAN);
    /** Tells players that it has begun to aim. */
    private static final byte AIM = 70;
    private static final int SPEAKS = 160, SILENT = 80, LOUD = 240, AIMS = 20, RESTS = 30;

    /** The tether: how near it takes hold, how far you must get, and how long it lasts. The fence: how near two must be, how long it sweeps, and how far to either side. */
    private static final double HOLDS = 10, BREAKS = 12, PAIR = 16, SWEEP = 8, STRETCH = 6.5;
    /** How far up it the crystal hangs. */
    private static final double MIDDLE = 0.85;
    private static final int TETHER = 100, FENCE = 120, GATHER = 25;

    /** For how it's drawn: when it last fell silent or began to speak, and when it began to aim. */
    public int changed = -100, aimed = -100;

    /** Ticks left of this turn, and of the bolt it's aiming. */
    private int turn, aiming = -RESTS;
    /** Ticks left of a tether, of a fence, and until it may start another of either. */
    private int tether, fence, idle = 60;
    private Chashmal other;
    private Vec3 post;
    private double line;
    private boolean leads;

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
    protected BodyRotationControl createBodyControl() {
        return SquareOn.whenTurning(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SPEAKING, false);
        builder.define(FALLEN, false);
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public boolean speaking() {
        return entityData.get(SPEAKING);
    }

    /** With oil on it: down on the ground, and dark. */
    public boolean fallen() {
        return entityData.get(FALLEN);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SPEAKING.equals(key) && tickCount > 1) changed = tickCount;
        if (SPEAKING.equals(key) && !speaking()) aimed = -100;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == AIM) aimed = tickCount;
        else super.handleEntityEvent(id);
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
        darktorch.music.MusicNet.quiet(this);
        super.customServerAiStep(level);
        LivingEntity target = getTarget();
        entityData.set(FALLEN, hasEffect(ChesedStorms.OILED));
        // With oil on it, it's only a stone.
        if (hasEffect(ChesedStorms.OILED)) {
            letGo();
            if (speaking()) entityData.set(SPEAKING, false);
            turn = Math.max(turn, SILENT / 2);
            aiming = -RESTS;
            setDeltaMovement(getDeltaMovement().multiply(0.7, 1, 0.7).add(0, onGround() ? 0 : -0.07, 0));
            needsSync = true;
            return;
        }
        if (--turn <= 0 && fence <= 0) {
            if (speaking()) {
                tether = 0;
                entityData.set(SPEAKING, false);
                turn = SILENT;
                playSound(SoundEvents.BEACON_DEACTIVATE, 0.9f, 1.8f);
            } else speak(SPEAKS);
        }
        Vec3 wish;
        if (target == null || !target.isAlive()) {
            wish = new Vec3(Math.sin(tickCount * 0.02 + getId()), Math.sin(tickCount * 0.05) * 0.4, Math.cos(tickCount * 0.017 + getId())).scale(0.05);
            aiming = -RESTS;
            letGo();
        } else if (fence > 0) {
            wish = fence(level);
        } else {
            // It keeps off while it speaks. Silent, it only drifts, and can be caught.
            double a = tickCount * 0.02 + getId() * 1.7, r = speaking() ? 9 : 5;
            Vec3 to = target.position().add(Math.cos(a) * r, speaking() ? 3.5 : 1.2, Math.sin(a) * r).subtract(position());
            wish = to.normalize().scale(Math.min(speaking() ? 0.3 : 0.1, to.length() * 0.1));
            if (horizontalCollision) wish = wish.add(0, 0.25, 0);
            lookAt(target, 30, 30);
            if (tether > 0) hold(level, target);
            else if (speaking() && --idle <= 0 && begin(level, target)) aiming = -RESTS;
            else bolt(level, target);
        }
        setDeltaMovement(getDeltaMovement().lerp(wish, 0.15));
        needsSync = true;
        if (speaking() && tickCount % 12 == 0) playSound(SoundEvents.BEE_LOOP_AGGRESSIVE, 0.5f, 0.6f + random.nextFloat() * 0.9f);
    }

    // ---- The tether, and the fence ----

    private void letGo() {
        tether = 0;
        if (fence > 0 && other != null) other.fence = 0;
        fence = 0;
        other = null;
        idle = Math.max(idle, 100);
    }

    /** Strings a fence with another if there's one near, or takes hold of whoever's close. */
    private boolean begin(ServerLevel level, LivingEntity target) {
        for (Chashmal c : level.getEntitiesOfClass(Chashmal.class, getBoundingBox().inflate(PAIR), c -> c != this && c.isAlive() && c.fence <= 0 && c.idle <= 40 && c.distanceTo(this) < PAIR && c.getTarget() == target && !c.hasEffect(ChesedStorms.OILED))) {
            post = target.position();
            line = random.nextDouble() * Math.PI;
            fence = FENCE;
            other = c;
            leads = true;
            c.letGo();
            if (!c.speaking()) c.speak(FENCE + 20);
            c.post = post;
            c.line = line;
            c.fence = FENCE;
            c.other = this;
            c.leads = false;
            turn = Math.max(turn, FENCE + 20);
            playSound(SoundEvents.BEACON_ACTIVATE, 1.2f, 1.8f);
            return true;
        }
        if (distanceTo(target) > HOLDS || !hasLineOfSight(target) || !(target instanceof Player p) || !AbyssRules.canHurt(p)) {
            idle = 10;
            return false;
        }
        tether = TETHER;
        playSound(SoundEvents.BEACON_POWER_SELECT, 1, 2);
        return true;
    }

    /** An arc that stays on you. Get clear of it, get behind something, or let a rod have it. */
    private void hold(ServerLevel level, LivingEntity target) {
        BlockPos rod = tether % 5 == 0 ? ChesedStorms.rod(level, target.blockPosition()) : null;
        boolean stolen = rod != null && rod.distToCenterSqr(target.position()) < 16;
        if (stolen) ChesedStorms.grounds(level, position().add(0, MIDDLE, 0), rod);
        if (--tether <= 0 || stolen || distanceTo(target) > BREAKS || !hasLineOfSight(target)) {
            tether = 0;
            idle = 160;
            return;
        }
        Vec3 on = target.getBoundingBox().getCenter();
        if (tether % 5 == 0) AbyssNet.bolt(level, position().add(0, MIDDLE, 0), on.y, on);
        if (target instanceof Player p) ChesedStorms.tether(p, 10);
        if (tether % 20 == 0) {
            target.hurtServer(level, damageSources().mobAttack(this), 1.5f);
            playSound(SoundEvents.BEE_LOOP_AGGRESSIVE, 0.7f, 1.8f);
        }
    }

    /** Two of them stand off to either side of where you were, and draw the arc between them back and forth across it. */
    private Vec3 fence(ServerLevel level) {
        if (--fence <= 0 || other == null || !other.isAlive() || other.distanceTo(this) > PAIR * 1.6) {
            letGo();
            idle = 200;
            return Vec3.ZERO;
        }
        int into = FENCE - fence;
        double across = into < GATHER ? -SWEEP : -SWEEP * Math.cos((into - GATHER) / (double) (FENCE - GATHER) * Math.PI * 2), side = leads ? STRETCH : -STRETCH;
        Vec3 along = new Vec3(Math.cos(line), 0, Math.sin(line)), out = new Vec3(-along.z, 0, along.x);
        Vec3 to = post.add(along.scale(side)).add(out.scale(across)).add(0, 0.9, 0).subtract(position());
        if (leads && into >= GATHER) {
            Vec3 a = position().add(0, MIDDLE, 0), b = other.position().add(0, MIDDLE, 0);
            boolean clear = level.clip(new net.minecraft.world.level.ClipContext(a, b, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this)).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
            if (into % 2 == 0 && clear) AbyssNet.bolt(level, a, b.y, b);
            if (clear) for (Player p : level.getEntitiesOfClass(Player.class, new AABB(a, b).inflate(1), AbyssRules::canHurt)) {
                if (p.getBoundingBox().inflate(0.2).clip(a, b).isEmpty() || p.hasEffect(ChesedStorms.SHOCKED)) continue;
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(ChesedStorms.SHOCKED, 60, 0, false, false, true));
                p.hurtServer(level, damageSources().mobAttack(this), 5);
                playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 1, 1.6f);
            }
        }
        // It has to keep pace with the line, so it goes there directly, and over whatever's in the way.
        setDeltaMovement(to.normalize().scale(Math.min(0.7, to.length() * 0.35)).add(0, horizontalCollision ? 0.35 : 0, 0));
        return getDeltaMovement();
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
        Vec3 from = position().add(0, MIDDLE, 0), at = target.getBoundingBox().getCenter();
        if (aiming < AIMS) {
            if (aiming == 0) level.broadcastEntityEvent(this, AIM);
            if (aiming % 2 == 0) for (double k = 0.1; k < 1; k += 0.08) {
                Vec3 q = from.lerp(at, k);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 1, 0.02, 0.02, 0.02, 0);
            }
            return;
        }
        aiming = -RESTS;
        playSound(SoundEvents.LIGHTNING_BOLT_IMPACT, 1.2f, 1.5f);
        BlockPos rod = ChesedStorms.rod(level, BlockPos.containing(at));
        if (rod != null) {
            ChesedStorms.grounds(level, from, rod);
            return;
        }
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
            AbyssNet.bolt(level, position().add(0, MIDDLE, 0), p.getY() + 1, p.position());
        }
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        letGo();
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
