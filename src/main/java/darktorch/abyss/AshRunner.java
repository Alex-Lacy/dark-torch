package darktorch.abyss;

import darktorch.DarkTorchMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * A figure of ash that waits on its marks, runs, flies and beckons. It was made for Keter's courses, where there's to be nobody (AL, 28 December), and
 * is kept for another place: nothing puts one anywhere yet. It's never in the world, only on the screen of whoever is told of it.
 */
public final class AshRunner extends Entity {
    static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<AshRunner>> TYPE = TYPES.register("ash_runner", key -> EntityType.Builder.<AshRunner>of(AshRunner::new, MobCategory.MISC)
            .noLootTable().sized(0.6f, 1.8f).fireImmune().noSave().noSummon().clientTrackingRange(16).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** What it does. PATS is only ever between two WAITS, and each player's own game sees to it. */
    public enum Does { WAITS, PATS, SETS, RUNS, FLIES, BECKONS }

    private static final EntityDataAccessor<Integer> DOES = SynchedEntityData.defineId(AshRunner.class, EntityDataSerializers.INT);
    /** How often it looks at you and then at the empty place beside it, how long into that it pats the place, and from how near, in ticks and blocks. */
    private static final int ROUND = 120, PAT = 62, PATTED = 48, NEAR = 18;
    /** How far it goes in one turn of its legs. */
    private static final double STRIDE = 3.6;

    /** How much of each thing it's doing now, and was a tick ago. */
    private final float[] much = new float[Does.values().length], was = new float[much.length];
    private float legs, legsWas, yaw, yawWas, pitch, pitchWas, minds, mindsWas;
    private int near;

    public AshRunner(EntityType<? extends AshRunner> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
        much[0] = was[0] = 1;
    }

    Does does() {
        return Does.values()[Mth.clamp(entityData.get(DOES), 0, much.length - 1)];
    }

    /** Returns whether that's something new. */
    boolean set(Does d) {
        boolean other = does() != d;
        entityData.set(DOES, d.ordinal());
        return other;
    }

    @Override
    protected InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this, 2);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) return;
        Does d = does();
        Player p = level().getNearestPlayer(this, NEAR);
        // It starts with a look at whoever has just come up to it.
        near = d == Does.WAITS && p != null ? near + 1 : 0;
        int t = near % ROUND;
        boolean pats = t >= PAT && t < PAT + PATTED;
        if (pats) d = Does.PATS;
        for (int i = 0; i < much.length; i++) {
            was[i] = much[i];
            much[i] = Mth.approach(much[i], i == d.ordinal() ? 1 : 0, d == Does.RUNS ? 0.34f : pats || d == Does.WAITS ? 0.25f : 0.17f);
        }
        legsWas = legs;
        legs += (float) Math.min(0.2, position().subtract(xOld, yOld, zOld).horizontalDistance() / STRIDE);
        yawWas = yaw;
        pitchWas = pitch;
        mindsWas = minds;
        boolean looks = near > 0 || d == Does.BECKONS && p != null;
        minds = Mth.approach(minds, looks ? 1 : 0, 0.12f);
        if (!looks) return;
        float toYaw = -78, toPitch = 14;
        if (!pats) {
            Vec3 to = p.getEyePosition().subtract(position().add(0, does() == Does.WAITS ? 0.95 : 1.6, 0));
            toYaw = Mth.clamp(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-to.x, to.z)) - getYRot()), -105, 105);
            toPitch = Mth.clamp((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())), -50, 40);
        }
        yaw += (toYaw - yaw) * 0.22f;
        pitch += (toPitch - pitch) * 0.22f;
    }

    // ---- For whatever draws it ----

    public float much(Does d, float partial) {
        return Mth.lerp(partial, was[d.ordinal()], much[d.ordinal()]);
    }

    /** How many times its legs have been round. */
    public float legs(float partial) {
        return Mth.lerp(partial, legsWas, legs);
    }

    /** How long it has been patting the place, in ticks. */
    public float pat(float partial) {
        return Mth.clamp(near % ROUND - PAT + partial, 0, PATTED);
    }

    /** Where it's looking, from the way it's facing: to its right, down, and how much it means to. */
    public float[] look(float partial) {
        return new float[] {Mth.lerp(partial, yawWas, yaw), Mth.lerp(partial, pitchWas, pitch), Mth.lerp(partial, mindsWas, minds)};
    }

    /** A course goes a long way in one leap. */
    @Override
    public boolean shouldRenderAtSqrDistance(double far) {
        return far < 220 * 220;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DOES, 0);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {}
}
