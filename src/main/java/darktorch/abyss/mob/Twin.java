package darktorch.abyss.mob;

import darktorch.abyss.AbyssRules;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.jspecify.annotations.Nullable;

/**
 * One of a pair. Everything hostile on Tiferet's ordinary islands comes as two that were made to fight together, and
 * the way to beat them is to get them apart. When one dies, the other carries on just as it was.
 */
public class Twin extends Monster {
    /** What each one is, how tough it is, and how fast. */
    public enum Role {
        DIOSCURUS(44, 8, 12, 0.27), HUNTER(34, 4, 3, 0.25), HOUND(28, 3, 6, 0.36), SHIELD(50, 14, 5, 0.23), SPEAR(34, 6, 8, 0.26), PUTTO(16, 0, 5, 0.3), HIEROPHANT(36, 4, 6, 0.24), ACOLYTE(26, 2, 3, 0.25);

        final double health, armour, damage, speed;

        Role(double health, double armour, double damage, double speed) {
            this.health = health;
            this.armour = armour;
            this.damage = damage;
            this.speed = speed;
        }
    }

    /** What shows on it: a stone twin that can't be hurt, or a priest whose twin is warding him. */
    private static final EntityDataAccessor<Boolean> SAFE = SynchedEntityData.defineId(Twin.class, EntityDataSerializers.BOOLEAN);
    /** Drawing a bow, raising a shield, lifting its hands. */
    private static final EntityDataAccessor<Boolean> BUSY = SynchedEntityData.defineId(Twin.class, EntityDataSerializers.BOOLEAN);

    /** Holding a ward over its twin. */
    private static final EntityDataAccessor<Boolean> WARDS = SynchedEntityData.defineId(Twin.class, EntityDataSerializers.BOOLEAN);
    /** What the client is told when one begins to change places, and when a ward is broken. */
    private static final byte TRADES = 91, BREAKS = 92;
    /** How far into its movement each thing happens: the Dioscurus's sword, the Hound's jaws, a shield, a spear, a putto's fists, and the turn from stone. */
    private static final int SWORD = 8, JAWS = 6, SHIELD = 8, SPEAR = 7, FISTS = 6, TURN = 8;

    /** How long the Dioscuri hold their places, how long the Hound holds on, how long a struck priest can't ward. */
    public static final int TRADE = 160, GRIP = 40, BROKEN = 120;
    /** What's left of the Hound's rest when it lets go. */
    private static final int LET_GO = 80;

    public final Role role;
    private @Nullable UUID other;
    /** The first of the two: it takes the first turn, and does whatever only one of them does. */
    private boolean first = true;
    private int rest = 30, draw, broken, landing;
    /** On the client, the ticks it last struck, began to change places, had its ward broken, and began or stopped whatever it's busy with. */
    public int struck = -1000, trades = -1000, brokeAt = -1000, busied = -1000, freed = -1000;
    /** On the client, whether a putto is inside a wall, and the tick it went in or came out. */
    public boolean within;
    public int passed = -1000;

    public Twin(EntityType<? extends Twin> type, Level level, Role role) {
        super(type, level);
        this.role = role;
        xpReward = 10;
        if (role == Role.PUTTO) {
            setNoGravity(true);
            noPhysics = true;
        }
    }

    static AttributeSupplier.Builder attributes(Role r) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, r.health).add(Attributes.ARMOR, r.armour).add(Attributes.ATTACK_DAMAGE, r.damage).add(Attributes.MOVEMENT_SPEED, r.speed).add(Attributes.FOLLOW_RANGE, 32)
                .add(Attributes.KNOCKBACK_RESISTANCE, r == Role.SHIELD ? 0.8 : 0.1).add(Attributes.STEP_HEIGHT, 1.1);
    }

    public void with(Twin twin) {
        other = twin.getUUID();
        twin.other = getUUID();
        first = true;
        twin.first = false;
    }

    private @Nullable Twin twin() {
        return other != null && level() instanceof ServerLevel s && s.getEntity(other) instanceof Twin t && t.isAlive() ? t : null;
    }

    public boolean safe() {
        return entityData.get(SAFE);
    }

    public boolean busy() {
        return entityData.get(BUSY);
    }

    public boolean wards() {
        return entityData.get(WARDS);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.whenTurning(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (role != Role.PUTTO || !level().isClientSide()) return;
        boolean in = !level().noCollision(this, getBoundingBox().deflate(0.1));
        if (in != within) passed = tickCount;
        within = in;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!BUSY.equals(key)) return;
        if (busy()) busied = tickCount;
        else freed = tickCount;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == Strike.EVENT) struck = tickCount;
        else if (id == TRADES) trades = tickCount;
        else if (id == BREAKS) brokeAt = tickCount;
        else super.handleEntityEvent(id);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SAFE, false);
        builder.define(BUSY, false);
        builder.define(WARDS, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, Twin.class, Malach.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    // ---- What each does ----

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (rest > 0) rest--;
        if (broken > 0) broken--;
        Twin twin = twin();
        if (role == Role.DIOSCURUS) trade(level);
        if (role == Role.HIEROPHANT) ward(level, twin);
        LivingEntity target = getTarget();
        if (target != null && (!target.isAlive() || !AbyssRules.canHurt(target))) setTarget(target = null);
        // What one of them sees, both know.
        if (target == null && twin != null && twin.getTarget() != null) setTarget(target = twin.getTarget());
        // Alone, or so it thinks, it lets itself do its small habits.
        setAggressive(target != null);
        if (target == null) {
            entityData.set(BUSY, false);
            draw = landing = 0;
            if (twin != null && distanceToSqr(twin) > 64 && role != Role.PUTTO) getNavigation().moveTo(twin, 0.9);
            if (role == Role.PUTTO) drift(twin);
            return;
        }
        if (role == Role.PUTTO) {
            harry(level, target);
            return;
        }
        getLookControl().setLookAt(target, 30, 30);
        if (landing > 0 || busy() && (role == Role.HOUND || role == Role.HUNTER || role == Role.ACOLYTE || role == Role.SPEAR)) {
            lookAt(target, 40, 40);
            setYBodyRot(getYRot());
        }
        double d = distanceTo(target);
        switch (role) {
            case DIOSCURUS -> {
                // From both sides at once.
                Vec3 side = twin == null || d < 3 ? target.position() : target.position().add(target.position().subtract(twin.position()).multiply(1, 0, 1).normalize().scale(1.6));
                if (d - target.getBbWidth() / 2 > 1.3) getNavigation().moveTo(side.x, side.y, side.z, 1.15);
                else getNavigation().stop();
                if (blow(level, target, 2.6, 3.3, 26, SWORD)) doHurtTarget(level, target);
            }
            case HOUND -> {
                boolean holding = busy() && rest > LET_GO;
                entityData.set(BUSY, holding);
                if (holding || landing > 0) {
                    // So that it's their ankle it has hold of.
                    getNavigation().stop();
                    Vec3 off = position().subtract(target.position()).multiply(1, 0, 1), at = target.position().add(off.normalize().scale(target.getBbWidth() / 2 + 1.05));
                    setDeltaMovement(at.subtract(position()).multiply(0.35, 0, 0.35).add(0, getDeltaMovement().y, 0));
                } else if (rest < 60 && d < target.getBbWidth() / 2 + 1.3) getNavigation().stop();
                else if (rest < 60) getNavigation().moveTo(target, 1.2);
                else getNavigation().moveTo(getX() * 2 - target.getX(), getY(), getZ() * 2 - target.getZ(), 1);
                if (blow(level, target, 2.2, 2.9, LET_GO + GRIP + JAWS, JAWS) && doHurtTarget(level, target)) {
                    hold(target);
                    entityData.set(BUSY, true);
                }
            }
            case SHIELD -> {
                entityData.set(BUSY, landing == 0 && (rest <= 0 || rest < 27));
                // Between its twin and whoever's coming for them.
                Vec3 to = twin == null || d < 4 ? target.position() : twin.position().lerp(target.position(), 0.55);
                getNavigation().moveTo(to.x, to.y, to.z, 1);
                if (d - target.getBbWidth() / 2 < 1.2) getNavigation().stop();
                if (blow(level, target, 2.4, 2.9, 48, SHIELD)) doHurtTarget(level, target);
            }
            case SPEAR -> {
                Vec3 back = position().subtract(target.position()).multiply(1, 0, 1).normalize();
                Vec3 to = twin != null ? twin.position().add(twin.position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(1.8)) : target.position().add(back.scale(3.4));
                getNavigation().moveTo(to.x, to.y, to.z, 1.1);
                if (landing == 0 && (draw > 0 || target.getY() - getY() > 3 || d > 9)) shoot(level, target, 50, 5, false);
                else if (blow(level, target, 3.2, 3.8, 41, SPEAR)) doHurtTarget(level, target);
            }
            case HUNTER -> {
                keep(target, d, 12);
                shoot(level, target, 70, 3, true);
            }
            case ACOLYTE -> {
                keep(target, d, 10);
                shoot(level, target, 44, 2.6, false);
            }
            case HIEROPHANT -> {
                keep(target, d, 9);
                fangs(level, target);
            }
            default -> {}
        }
    }

    /** Walks to a comfortable distance from someone, and stays there. */
    private void keep(LivingEntity target, double d, double want) {
        if (d > want + 3) getNavigation().moveTo(target, 1);
        else if (d < want - 4) {
            Vec3 away = position().add(position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(5));
            getNavigation().moveTo(away.x, away.y, away.z, 1.15);
        } else getNavigation().stop();
    }

    /** Begins a blow when it's near enough, and says when it lands, if they're still there. */
    private boolean blow(ServerLevel level, LivingEntity target, double reach, double stillReaches, int every, int lands) {
        double gap = distanceTo(target) - target.getBbWidth() / 2;
        if (landing > 0) return --landing == 0 && gap < stillReaches && hasLineOfSight(target);
        if (rest > 0 || gap > reach || !hasLineOfSight(target)) return false;
        rest = every;
        landing = lands;
        level.broadcastEntityEvent(this, Strike.EVENT);
        return false;
    }

    /** Draws for a second, so that it can be seen coming, and lets go. */
    private void shoot(ServerLevel level, LivingEntity target, int every, double damage, boolean corded) {
        if (rest > 0 || !hasLineOfSight(target)) {
            entityData.set(BUSY, false);
            draw = 0;
            return;
        }
        entityData.set(BUSY, true);
        if (++draw < 20) return;
        draw = 0;
        rest = every;
        entityData.set(BUSY, false);
        AbstractArrow arrow = role == Role.SPEAR ? new Javelin(level, this) : new AbyssArrow(TiferetMobs.PORCELAIN_ARROW.get(), level, this);
        double x = target.getX() - getX(), z = target.getZ() - getZ(), y = target.getY(0.4) - arrow.getY();
        arrow.shoot(x, y + Math.hypot(x, z) * 0.12, z, 1.9f, 4);
        arrow.setBaseDamage(damage);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        if (corded && arrow instanceof AbyssArrow a) a.cord();
        level.addFreshEntity(arrow);
        playSound(role == Role.SPEAR ? SoundEvents.TRIDENT_THROW.value() : SoundEvents.ARROW_SHOOT, 1, corded ? 0.6f : 0.9f);
    }

    /** Held fast by the ankle, wings and all. */
    private static void hold(LivingEntity target) {
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, GRIP, 9, false, false, true));
        if (target instanceof Player p && p.isFallFlying()) p.stopFallFlying();
        target.setDeltaMovement(0, Math.min(0, target.getDeltaMovement().y), 0);
        target.syncVelocity = true;
        target.level().playSound(null, target.blockPosition(), SoundEvents.CHAIN_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 1.4f, 0.7f);
    }

    /** The Hunter's arrow has a cord on it: it drags whoever it hits down, and to the Hound. */
    public static void corded(LivingDamageEvent.Post event) {
        if (!(event.getSource().getDirectEntity() instanceof AbyssArrow a) || !a.corded() || !(a.getOwner() instanceof Twin hunter) || !(event.getEntity().level() instanceof ServerLevel level)) return;
        LivingEntity hit = event.getEntity();
        Twin hound = hunter.twin();
        Vec3 way = (hound == null ? hunter : hound).position().subtract(hit.position());
        if (hit instanceof Player p && p.isFallFlying()) p.stopFallFlying();
        hit.setDeltaMovement(way.normalize().scale(Math.min(1.5, way.length() * 0.16)).add(0, hit.onGround() ? 0.25 : -0.5, 0));
        hit.syncVelocity = true;
        for (int k = 1; k < 14; k++) {
            Vec3 at = hunter.getEyePosition().lerp(hit.getBoundingBox().getCenter(), k / 14.0);
            level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
        if (hound != null) hound.rest = Math.min(hound.rest, 10);
    }

    /** One of the Dioscuri is stone and one is warm, and they change places with a chime. */
    private void trade(ServerLevel level) {
        if (level.getGameTime() % TRADE == TRADE - TURN && landing == 0) level.broadcastEntityEvent(this, TRADES);
        boolean stone = (level.getGameTime() / TRADE + (first ? 0 : 1)) % 2 == 0;
        if (stone == safe()) return;
        entityData.set(SAFE, stone);
        if (tickCount < 5) return;
        playSound(SoundEvents.BELL_RESONATE, 0.9f, stone ? 0.8f : 1.4f);
        playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.6f, stone ? 0.6f : 1.3f);
        level.sendParticles(stone ? ParticleTypes.ASH : ParticleTypes.END_ROD, getX(), getY() + 1, getZ(), 18, 0.35, 0.7, 0.35, 0.03);
    }

    /** The second priest wards the first. Hit the one who's warding, and it stops for a while. */
    private void ward(ServerLevel level, @Nullable Twin twin) {
        boolean warded = first && twin != null && twin.broken <= 0 && distanceToSqr(twin) < 400;
        entityData.set(SAFE, warded);
        if (first || twin == null) entityData.set(WARDS, false);
        if (first && twin != null) twin.entityData.set(WARDS, warded);
        if (!warded) return;
        if (tickCount % 3 == 0) {
            Vec3 at = twin.getEyePosition().lerp(getBoundingBox().getCenter(), (tickCount % 30) / 30.0);
            level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
    }

    private void fangs(ServerLevel level, LivingEntity target) {
        if (rest > 0 || !first && twin() != null && broken <= 0) {
            entityData.set(BUSY, false);
            draw = 0;
            return;
        }
        entityData.set(BUSY, true);
        if (++draw == 1) playSound(SoundEvents.EVOKER_PREPARE_ATTACK, 1, 1.2f);
        if (draw < 22) return;
        draw = 0;
        rest = 60;
        // A ring under whoever it is, that closes: stand still and it has you.
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4;
            fang(level, target, target.getX() + Math.cos(a) * 1.9, target.getZ() + Math.sin(a) * 1.9, (float) a, 6);
        }
        fang(level, target, target.getX(), target.getZ(), 0, 14);
    }

    private void fang(ServerLevel level, LivingEntity target, double x, double z, float turn, int wait) {
        BlockPos.MutableBlockPos at = BlockPos.containing(x, target.getY() + 1, z).mutable();
        for (int k = 0; k < 5; k++, at.move(0, -1, 0)) if (level.getBlockState(at.below()).isFaceSturdy(level, at.below(), net.minecraft.core.Direction.UP)) {
            level.addFreshEntity(new StoneJaw(level, x, at.getY(), z, turn, wait, this));
            return;
        }
    }

    // ---- The small ones ----

    private void drift(@Nullable Twin twin) {
        Vec3 to = twin != null && !first ? twin.position().add(1.5, 0.5, 0) : position();
        setDeltaMovement(getDeltaMovement().lerp(to.subtract(position()).scale(0.05).add(0, Math.sin(tickCount * 0.1) * 0.03, 0), 0.1));
    }

    /** One keeps in your face; the other waits behind you. Then they swap. */
    private void harry(ServerLevel level, LivingEntity target) {
        boolean face = (level.getGameTime() / 120 + (first ? 0 : 1)) % 2 == 0 || twin() == null;
        Vec3 look = target.getViewVector(1).multiply(1, 0, 1).normalize(), eye = target.getEyePosition();
        double sway = Math.sin((tickCount + getId() * 9) * 0.17);
        Vec3 at = face ? eye.add(look.scale(1.9 + sway * 0.6)).add(look.z * sway * 1.3, 0.1, -look.x * sway * 1.3) : eye.add(look.scale(-3.2)).add(look.z * sway * 2, 0.8, -look.x * sway * 2);
        // It darts in to strike, and then has to come round again.
        boolean dart = rest <= 12;
        Vec3 to = dart ? eye.add(0, -0.4, 0) : at;
        Vec3 way = to.subtract(position().add(0, getBbHeight() / 2, 0));
        double speed = dart ? face ? 0.3 : 0.42 : 0.3;
        setDeltaMovement(getDeltaMovement().lerp(way.length() < speed ? way : way.normalize().scale(speed), 0.25));
        setYRot((float) Math.toDegrees(Math.atan2(-(target.getX() - getX()), target.getZ() - getZ())));
        setYBodyRot(getYRot());
        setYHeadRot(getYRot());
        needsSync = true;
        if (rest <= 0 && landing == 0 && distanceToSqr(eye) < 3.2) {
            landing = FISTS;
            level.broadcastEntityEvent(this, Strike.EVENT);
        }
        if (landing > 0 && --landing == 0) {
            rest = face ? 44 : 60;
            if (distanceToSqr(eye) < 4.5) doHurtTarget(level, target);
            setDeltaMovement(way.normalize().scale(-0.5).add(0, 0.2, 0));
        }
    }

    // ---- What can be done to them ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypes.FELL_OUT_OF_WORLD) || source.is(DamageTypes.GENERIC_KILL)) return super.hurtServer(level, source, amount);
        if (source.getEntity() instanceof Twin || source.getEntity() instanceof Malach) return false;
        if (role == Role.HIEROPHANT && !first && broken <= 0 && source.getEntity() instanceof Player) {
            broken = BROKEN;
            level.broadcastEntityEvent(this, BREAKS);
            draw = 0;
            rest = Math.max(rest, 20);
            playSound(SoundEvents.SHIELD_BREAK.value(), 1.2f, 1.2f);
        }
        if (safe()) {
            if (source.getEntity() instanceof Player && getInvulnerableTime() <= 0) {
                playSound(role == Role.DIOSCURUS ? SoundEvents.ANVIL_LAND : SoundEvents.AMETHYST_BLOCK_HIT, 0.5f, 1.6f);
                setInvulnerableTime(10);
            }
            return false;
        }
        Vec3 from = source.getSourcePosition();
        if (role == Role.SHIELD && busy() && from != null && from.subtract(position()).multiply(1, 0, 1).normalize().dot(Vec3.directionFromRotation(0, getYHeadRot())) > 0.3) {
            playSound(SoundEvents.SHIELD_BLOCK.value(), 1.2f, 0.8f);
            amount *= 0.12f;
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean isPushable() {
        return role != Role.PUTTO && super.isPushable();
    }

    @Override
    public boolean isInWall() {
        return role != Role.PUTTO && super.isInWall();
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return role != Role.PUTTO && super.causeFallDamage(distance, multiplier, source);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("First", first);
        out.storeNullable("Twin", net.minecraft.core.UUIDUtil.CODEC, other);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        first = in.getBooleanOr("First", true);
        other = in.read("Twin", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.DECORATED_POT_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DECORATED_POT_SHATTER;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return role == Role.HOUND ? SoundEvents.WOLF_SOUNDS.get(net.minecraft.world.entity.animal.wolf.WolfSoundVariants.SoundSet.CLASSIC).adultSounds().growlSound().value() : SoundEvents.AMETHYST_BLOCK_RESONATE;
    }

    @Override
    public float getVoicePitch() {
        return role == Role.PUTTO ? 1.7f : super.getVoicePitch() * 0.8f;
    }
}
