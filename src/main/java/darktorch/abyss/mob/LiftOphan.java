package darktorch.abyss.mob;

import darktorch.abyss.AbyssRules;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A wide thin wheel lying flat in Chokmah's air, one eye at its hub looking up. Whoever falls through it is held there, floating, with their
 * wings shut. It does no harm itself: the Pull Ophanim that keep with it do that. {@link FallCatch} puts them under a faller; others just hang
 * about over the drops.
 */
public class LiftOphan extends Monster {
    /** Half its width, how far past its rim it still takes hold, and for how long it holds, in blocks and ticks. For Balance. */
    public static final double RADIUS = 4.5, PAST_RIM = 4;
    public static final int HOLDS = 120;
    /** How long its death takes, in ticks. */
    public static final int DIES = 40;
    /** How fast it can slide to stay under someone, in blocks a tick, and for how much of the end of their fall it lies still, so that a late swerve gets past it. */
    static final double SLIDES = 1;
    static final double STILL = 15;
    /** One that was put under somebody goes again after this long. */
    private static final int STAYS = 400;

    /** Whom it's holding, for the model. */
    private static final EntityDataAccessor<Boolean> HOLDING = SynchedEntityData.defineId(LiftOphan.class, EntityDataSerializers.BOOLEAN);

    private @Nullable UUID after;
    private int holding, left = -1;
    /** Where each was a tick ago, and who has been caught already: nobody twice by the same wheel. */
    private final Map<UUID, Vec3> were = new HashMap<>();
    private final Set<UUID> caught = new HashSet<>();

    /** Client only: the age at which it was first seen to hold somebody, or -1. */
    public int holdingSince = -1;

    public LiftOphan(EntityType<? extends LiftOphan> type, Level level) {
        super(type, level);
        setNoGravity(true);
        xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HOLDING, false);
    }

    public boolean holding() {
        return entityData.get(HOLDING);
    }

    @Override
    protected void registerGoals() {}

    /** Set there for somebody who's falling, and staying under them if it's told whom. */
    void follow(@Nullable ServerPlayer p) {
        after = p == null ? null : p.getUUID();
        left = STAYS;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (left >= 0 && --left < 0) {
            discard();
            return;
        }
        if (holding > 0 && --holding == 0) entityData.set(HOLDING, false);
        Vec3 slide = Vec3.ZERO;
        for (ServerPlayer p : level.players()) {
            Vec3 now = p.position(), was = were.put(p.getUUID(), now);
            if (was == null || now.distanceToSqr(was) > 400 || caught.contains(p.getUUID())) continue;
            if (p.getUUID().equals(after)) slide = slide(now, FallCatch.going(p));
            if (!AbyssRules.canHurt(p) || p.isPassenger() || !through(was, now)) continue;
            hold(level, p);
        }
        setDeltaMovement(slide.add(0, Math.sin(tickCount * 0.05) * 0.01, 0));
        needsSync = true;
    }

    /** Towards where they'd come through its height, as they're going now. */
    private Vec3 slide(Vec3 at, Vec3 going) {
        double drop = at.y - getY();
        if (going.y > -0.5 || drop < 0) return Vec3.ZERO;
        double ticks = drop / -going.y;
        if (ticks < STILL) return Vec3.ZERO;
        Vec3 to = new Vec3(at.x + going.x * ticks - getX(), 0, at.z + going.z * ticks - getZ());
        return to.length() < 0.5 ? Vec3.ZERO : to.normalize().scale(Math.min(SLIDES, to.length() * 0.3));
    }

    /** Whether somebody who went from one place to another in a tick went down through it. */
    private boolean through(Vec3 from, Vec3 to) {
        double y = getY() + getBbHeight() / 2;
        if (from.y < y || to.y > y + 0.5 || from.y - to.y < 0.05) return false;
        double k = Math.clamp((from.y - y) / (from.y - to.y), 0, 1), x = from.x + (to.x - from.x) * k - getX(), z = from.z + (to.z - from.z) * k - getZ();
        return x * x + z * z < (RADIUS + PAST_RIM) * (RADIUS + PAST_RIM);
    }

    private void hold(ServerLevel level, ServerPlayer p) {
        caught.add(p.getUUID());
        // They're out below it by now, as fast as they were going. Told to stop in the same breath as where they are, or they'd be five blocks under it before they heard.
        Vec3 rises = new Vec3(0, 0.05, 0);
        p.connection.teleport(new PositionMoveRotation(new Vec3(p.getX(), getY() + 1, p.getZ()), rises, 0, 0), Set.of(Relative.X_ROT, Relative.Y_ROT));
        p.setDeltaMovement(rises);
        p.resetFallDistance();
        // Nobody can glide while they float (LivingEntity.canGlide), but the Divine Wings don't glide, they fly.
        darktorch.warden.Grounding.shut(p, HOLDS);
        p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, HOLDS, 0, false, false, true), this);
        holding = HOLDS;
        entityData.set(HOLDING, true);
        if (left >= 0) left = HOLDS + 60;
        level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, getSoundSource(), 2f, 0.6f);
        level.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, getSoundSource(), 1f, 1.6f);
        for (int k = 0; k < 40; k++) {
            double a = k * Math.PI / 20, x = p.getX() + Math.cos(a) * 2, z = p.getZ() + Math.sin(a) * 2, y = getY();
            level.sendParticles(new TrailParticleOption(new Vec3(x, y + 5, z), 0xE8F4F0, 24 + random.nextInt(12)), x, y, z, 1, 0, 0, 0, 0);
        }
        for (LesserOphan o : level.getEntitiesOfClass(LesserOphan.class, getBoundingBox().inflate(28))) if (o.kind() == LesserOphan.Kind.PULL) o.rouse(p);
        FallCatch.caught(p);
    }

    /** Whether one of these has hold of somebody, or anything else has them floating. */
    static boolean lifted(LivingEntity e) {
        return e.hasEffect(MobEffects.LEVITATION);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return left < 0;
    }

    @Override
    public boolean shouldBeSaved() {
        return left < 0 && super.shouldBeSaved();
    }

    /** It has to be seen from far over it. */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 260 * 260;
    }

    /** It takes two seconds to come apart. */
    @Override
    protected void tickDeath() {
        if (++deathTime < DIES || level().isClientSide() || isRemoved()) return;
        level().broadcastEntityEvent(this, EntityEvent.POOF);
        remove(RemovalReason.KILLED);
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.AMETHYST_CLUSTER_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.AMETHYST_BLOCK_BREAK;
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1f;
    }
}
