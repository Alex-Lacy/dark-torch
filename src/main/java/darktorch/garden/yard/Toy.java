package darktorch.garden.yard;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Something of a child's that's out of her hands for a moment: her boat on the pond, her snail in a race, or a flower held up to be seen. Nobody can pick it up. */
public final class Toy extends Entity {
    public enum What {BOAT, SNAIL, FLOWER, PART, PENNANT}

    private static final int OLD = 1200;
    private static final EntityDataAccessor<Integer> WHAT = SynchedEntityData.defineId(Toy.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PART = SynchedEntityData.defineId(Toy.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockState> KIND = SynchedEntityData.defineId(Toy.class, EntityDataSerializers.BLOCK_STATE);

    /** Whose it is. It goes when she does. */
    private @Nullable YardChild by;
    /** Held over somebody, so high up. */
    private @Nullable Entity over;
    private double high;
    private Vec3 @Nullable [] way;
    private int gone, old = OLD;

    public Toy(EntityType<? extends Toy> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static Toy put(ServerLevel level, YardChild by, What what, Vec3 at) {
        Toy t = new Toy(YardToys.TOY.get(), level);
        t.by = by;
        t.entityData.set(WHAT, what.ordinal());
        t.snapTo(at.x, at.y, at.z, by.getYRot(), 0);
        level.addFreshEntity(t);
        return t;
    }

    /** Any part of hers, just as it is when she has it. */
    static Toy part(ServerLevel level, YardChild by, Part what, Vec3 at) {
        Toy t = put(level, by, What.PART, at);
        t.entityData.set(PART, what.ordinal());
        return t;
    }

    public Part part() {
        return Part.values()[Math.floorMod(entityData.get(PART), Part.values().length)];
    }

    /** So long, and no longer. */
    void lasts(int ticks) {
        old = tickCount + ticks;
    }

    static Toy flower(ServerLevel level, YardChild by, BlockState kind, double high) {
        Toy t = put(level, by, What.FLOWER, by.position().add(0, high, 0));
        t.entityData.set(KIND, kind);
        t.over(by, high);
        return t;
    }

    /** Held up over her wherever she goes. */
    static Toy over(ServerLevel level, YardChild by, What what, double high) {
        Toy t = put(level, by, what, by.position().add(0, high, 0));
        t.over(by, high);
        return t;
    }

    void is(BlockState kind) {
        entityData.set(KIND, kind);
    }

    /** Out of whoever's hands it was in. */
    void lets(Vec3 at) {
        over = null;
        setPos(at);
    }

    void over(Entity who, double high) {
        over = who;
        this.high = high;
    }

    /** Off it goes, a tick to each. */
    void goes(Vec3[] way) {
        this.way = way;
        gone = 0;
    }

    boolean there() {
        return way == null || gone >= way.length - 1;
    }

    public What what() {
        return What.values()[Math.floorMod(entityData.get(WHAT), What.values().length)];
    }

    public BlockState kind() {
        return entityData.get(KIND);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (by == null || by.isRemoved() || !by.awake() || tickCount > old || over != null && over.isRemoved()) {
            discard();
            return;
        }
        if (over != null) {
            setPos(over.position().add(0, high, 0));
            setYRot(over.getYRot());
        }
        else if (!there()) {
            Vec3 next = way[++gone], by = next.subtract(position());
            if (by.horizontalDistanceSqr() > 1.0E-6) setYRot((float) Math.toDegrees(Math.atan2(-by.x, by.z)));
            setPos(next);
        }
    }

    @Override
    protected InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this, 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(WHAT, 0);
        builder.define(PART, 0);
        builder.define(KIND, Blocks.POPPY.defaultBlockState());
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
