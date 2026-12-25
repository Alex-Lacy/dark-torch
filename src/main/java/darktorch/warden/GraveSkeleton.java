package darktorch.warden;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Binah's heavy skeleton, as the Grave Warden calls it: slower than vanilla's, much more health, hard to knock back,
 * and its arrows slow you. It climbs up out of the ground.
 */
public class GraveSkeleton extends AbstractSkeleton {
    // First guesses, for the Balance pass.
    public static final double HEALTH = 40, SPEED = 0.18, KNOCKBACK_RESISTANCE = 0.7, ARROW_DAMAGE = 3;
    public static final int SLOW_TICKS = 40;
    public static final int CLIMB_TICKS = 30;
    private static final double DEPTH = 2;

    private int climbing;
    private double surface;

    public GraveSkeleton(EntityType<? extends GraveSkeleton> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.MOVEMENT_SPEED, SPEED)
                .add(Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_RESISTANCE);
    }

    /** The space it needs to stand at a spot. */
    static AABB room(Vec3 at) { return new AABB(at.x - 0.3, at.y + 0.05, at.z - 0.3, at.x + 0.3, at.y + 1.95, at.z + 0.3); }

    /** Starts it under a spot, to climb out over a second and a half. */
    public void climbOut(ServerLevel level, Vec3 at) {
        climbing = CLIMB_TICKS;
        surface = at.y;
        snapTo(at.x, at.y - DEPTH, at.z, getRandom().nextFloat() * 360, 0);
        finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(at)), EntitySpawnReason.MOB_SUMMONED, null);
        setCanPickUpLoot(false);
        setPersistenceRequired();
    }

    public boolean climbing() { return climbing > 0; }

    @Override
    public void tick() {
        if (climbing > 0 && level() instanceof ServerLevel level) {
            climbing--;
            setDeltaMovement(Vec3.ZERO);
            setPos(getX(), surface - DEPTH * climbing / CLIMB_TICKS, getZ());
            BlockState earth = level.getBlockState(BlockPos.containing(getX(), surface - 0.5, getZ()));
            if (climbing % 3 == 0 && !earth.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, earth), getX(), surface + 0.1, getZ(), 8, 0.3, 0.05, 0.3, 0.05);
            if (climbing % 10 == 5) {
                level.playSound(null, getX(), surface, getZ(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.5f, 0.6f);
                level.playSound(null, getX(), surface, getZ(), WardenSounds.CLIMB.get(), SoundSource.HOSTILE, 1.5f, 1f);
            }
            // The bones 0.3 seconds after the earth.
            if ((climbing + 6) % 10 == 5 && climbing + 6 < CLIMB_TICKS) level.playSound(null, getX(), surface, getZ(), WardenSounds.CLIMB_BONES.get(), SoundSource.HOSTILE, 1.5f, 1f);
        }
        super.tick();
    }

    @Override protected boolean isImmobile() { return climbing > 0 || super.isImmobile(); }

    @Override
    public void travel(Vec3 input) {
        if (climbing <= 0) super.travel(input);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (climbing > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        // Its fellows' stray arrows don't hurt it.
        if (source.getEntity() instanceof GraveSkeleton && source.getEntity() != this) return false;
        return super.hurtServer(level, source, amount);
    }

    /** Binah's mobs walk the sea floor and don't drown. */
    @Override public boolean canBreatheUnderwater() { return true; }

    @Override
    protected AbstractArrow getArrow(ItemStack projectile, float power, @Nullable ItemStack weapon) {
        AbstractArrow arrow = super.getArrow(projectile, power, weapon);
        arrow.setBaseDamage(ARROW_DAMAGE);
        return arrow;
    }

    /** How long since its arrows last slowed someone, so the slowing never fills the view: at most 2 s in any 6. */
    public static final int SLOW_EVERY = 120;
    private static final String SLOWED = "darktorch_grave_slowed";

    /** Its arrow has landed: slowed, unless its arrows slowed them less than 6 s ago. */
    static void landed(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (!(event.getSource().getDirectEntity() instanceof AbstractArrow) || !(event.getSource().getEntity() instanceof GraveSkeleton)) return;
        var e = event.getEntity();
        long now = e.level().getGameTime(), last = e.getPersistentData().getLongOr(SLOWED, -SLOW_EVERY);
        if (now - last < SLOW_EVERY && now >= last) return;
        e.getPersistentData().putLong(SLOWED, now);
        e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, SLOW_TICKS, 0, false, false, true));
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SKELETON_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SKELETON_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SKELETON_DEATH; }
    @Override protected SoundEvent getStepSound() { return SoundEvents.SKELETON_STEP; }
    @Override public float getVoicePitch() { return 0.7f; }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Climbing", climbing);
        out.putDouble("Surface", surface);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        climbing = in.getIntOr("Climbing", 0);
        surface = in.getDoubleOr("Surface", getY());
    }
}
