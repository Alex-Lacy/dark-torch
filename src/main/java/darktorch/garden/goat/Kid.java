package darktorch.garden.goat;

import darktorch.abyss.kin.Quiet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A goat's body, while somebody's near enough to see it. It's never written to disk, and it goes the moment {@link Views} doesn't know it:
 * the goat itself is a {@link GoatRecord}. It isn't one of Minecraft's goats, or the Altar would take it for an offering.
 */
public final class Kid extends Quiet {
    private static final EntityDataAccessor<String> RECORD = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> WORN = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT), LEAD = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT),
            HAIR = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT), TOP = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT), LEGS = SynchedEntityData.defineId(Kid.class, EntityDataSerializers.INT);
    /** How far it plays from where it belongs, and the ticks between one hop and the next. */
    private static final double ROAMS = 4;
    private static final int LEAST = 25, MORE = 60;

    private @Nullable UUID of;
    private @Nullable BlockPos anchor;
    private int hop = LEAST;

    public Kid(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(RECORD, "");
        builder.define(WORN, 0);
        builder.define(LEAD, -1);
        builder.define(HAIR, 0);
        builder.define(TOP, 0);
        builder.define(LEGS, 0);
    }

    /** Makes it look like its record. */
    void wears(GoatRecord g, BlockPos anchor) {
        of = g.id;
        this.anchor = anchor;
        entityData.set(RECORD, g.id.toString());
        entityData.set(WORN, g.packed());
        entityData.set(LEAD, g.lead);
        entityData.set(HAIR, g.blanket[0]);
        entityData.set(TOP, g.blanket[1]);
        entityData.set(LEGS, g.blanket[2]);
    }

    /** Whose body it is, on the server. */
    public @Nullable UUID of() {
        return of;
    }

    public String record() {
        return entityData.get(RECORD);
    }

    public @Nullable Mark worn(Mark.Place at) {
        return Mark.worn(entityData.get(WORN), at);
    }

    /** The place whose mark leads, or -1. */
    public int lead() {
        return entityData.get(LEAD);
    }

    /** The blanket's bands, from the top: hair, top, legs. */
    public int band(int k) {
        return entityData.get(k == 0 ? HAIR : k == 1 ? TOP : LEGS);
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel level && !Fold.of(level.getServer()).views.isBody(this)) {
            discard();
            return;
        }
        super.tick();
    }

    /** Rough: it hops about near where it belongs, and never off an edge. */
    @Override
    protected void step(ServerLevel level) {
        if (anchor == null || !onGround() || --hop > 0) return;
        hop = LEAST + random.nextInt(MORE);
        Vec3 home = Vec3.atBottomCenterOf(anchor);
        double a = random.nextDouble() * Math.PI * 2;
        Vec3 way = position().subtract(home).horizontalDistanceSqr() > ROAMS * ROAMS ? home.subtract(position()).multiply(1, 0, 1).normalize() : new Vec3(Math.cos(a), 0, Math.sin(a));
        turn(way, 180);
        BlockPos lands = BlockPos.containing(position().add(way.scale(2)));
        boolean ground = false;
        for (int d = 1; d <= 2; d++) ground |= level.getBlockState(lands.below(d)).isFaceSturdy(level, lands.below(d), net.minecraft.core.Direction.UP);
        double along = ground && level.getFluidState(lands).isEmpty() ? 0.22 : 0;
        setDeltaMovement(way.x * along, 0.42, way.z * along);
        needsSync = true;
    }

    // ---- Nothing can happen to it ----

    /** It never does, but every quiet creature has to say how long that takes. */
    @Override
    public int dies() {
        return 20;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean canMate(Animal other) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean riding) {
        return false;
    }

    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return SoundEvents.GOAT_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.5f;
    }
}
