package darktorch.garden.yard;

import java.util.function.BooleanSupplier;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Something a child has scratched on the ground (The Yard, sections 3 and 10): a picture of what she'd like, or the mark she landed on. */
public final class Scratch extends Entity {
    /** What it's of. Nobody asks for anything there's no picture of. A mark is only a line, and a print only a foot. */
    public enum Of {
        STEPS, POSTS, WATER, PERCH, BELL, HOOP, SAND, COLUMN, LADDER, FLOWERS, MARK, CHILDREN, PRINT,
        /** Each school's own event. */
        SCHOOL_HILL, SCHOOL_POND, SCHOOL_NIGHT, SCHOOL_RAIN, SCHOOL_FORGE, SCHOOL_PAPER, SCHOOL_OLD,
        /** The events of a yard's own day. */
        OVER_THE_WATER, TWO_ON_THE_WIND, INTO_THE_DARK, FERRY, DRY_FEET, HOME_FROM_THE_DARK,
        /** What a child who's done enough of everything would be dressed in. */
        SMOCK_AIR, SMOCK_WATER, SMOCK_GAMES, SMOCK_COMPANY, SMOCK_AWAY,
        /** A dark torch, for whoever knows her way in the dark. */
        TORCH;

        /** There's a picture of it. A mark and a footprint are only shapes. */
        final boolean drawn;

        Of() {
            drawn = name().equals("MARK") || name().equals("PRINT") || Scratch.class.getResource("/assets/darktorch/textures/block/garden_yard_draw_" + id() + ".png") != null;
        }

        public String id() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** Ticks to be scratched in, and to fade. */
    public static final int DRAWS = 40, FADES = 40;
    private static final EntityDataAccessor<Integer> OF = SynchedEntityData.defineId(Scratch.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FADING = SynchedEntityData.defineId(Scratch.class, EntityDataSerializers.BOOLEAN);

    @Nullable YardChild by;
    /** Asked every two seconds: whether there's no more need of it, and what happens then. */
    private @Nullable BooleanSupplier done;
    private @Nullable Runnable then;
    private int faded;
    private boolean lasts;
    /** On a screen: when it began to fade. */
    private int since = -1;

    public Scratch(EntityType<? extends Scratch> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static Scratch put(ServerLevel level, @Nullable YardChild by, Of of, Vec3 at, float yaw, @Nullable BooleanSupplier done, @Nullable Runnable then) {
        Scratch s = new Scratch(YardToys.SCRATCH.get(), level);
        s.entityData.set(OF, of.ordinal());
        s.by = by;
        s.done = done;
        s.then = then;
        s.snapTo(at.x, at.y, at.z, yaw, 0);
        level.addFreshEntity(s);
        return s;
    }

    /** Nobody's in particular, and it stays till something's built on it. */
    static Scratch lasting(ServerLevel level, Of of, Vec3 at, float yaw) {
        Scratch s = put(level, null, of, at, yaw, null, null);
        s.lasts = true;
        return s;
    }

    public Of of() {
        return Of.values()[Math.floorMod(entityData.get(OF), Of.values().length)];
    }

    public boolean fading() {
        return entityData.get(FADING);
    }

    void fades() {
        entityData.set(FADING, true);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (fading()) {
            if (++faded > FADES) discard();
            return;
        }
        // Somebody has built on it, or she isn't here any more.
        if (!lasts && (by == null || by.isRemoved()) || tickCount % 10 == 0 && (!level().getBlockState(blockPosition()).getCollisionShape(level(), blockPosition()).isEmpty() || !level().getBlockState(blockPosition().below()).isFaceSturdy(level(), blockPosition().below(), net.minecraft.core.Direction.UP))) {
            fades();
            return;
        }
        if (done == null || tickCount < DRAWS || tickCount % 40 != 0 || !done.getAsBoolean()) return;
        fades();
        if (then != null) then.run();
    }

    /** From nothing to 1 as it's scratched, and back to nothing as it fades. */
    public float shows(float partial) {
        float t = tickCount + partial;
        return since >= 0 ? Math.max(0, 1 - (t - since) / FADES) : Math.min(1, t / DRAWS);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (FADING.equals(key) && fading()) since = tickCount;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OF, 0);
        builder.define(FADING, false);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public boolean canUsePortal(boolean ridden) {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {}

    @Override
    protected void readAdditionalSaveData(ValueInput in) {}
}
