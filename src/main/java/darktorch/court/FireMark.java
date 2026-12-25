package darktorch.court;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/**
 * What the court has written on the floor, so that it can be seen: a red mark and the pillar of fire that comes up in it, or a brand.
 * It does nothing. Who is burned, and when, is its maker's to say. It goes when its time is up, or when its maker does.
 */
public class FireMark extends Entity {
    /** A mark; one written in red, which follows; and a brand, which stays until its maker takes it up. */
    public static final int MARK = 0, WRATH = 1, BRAND = 2;

    private static final EntityDataAccessor<Integer> DATA_KIND = SynchedEntityData.defineId(FireMark.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(FireMark.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HEIGHT = SynchedEntityData.defineId(FireMark.class, EntityDataSerializers.FLOAT);
    /** Game times: when it was written, when the fire comes up, and when the fire goes. */
    private static final EntityDataAccessor<Long> DATA_FROM = SynchedEntityData.defineId(FireMark.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> DATA_RISE = SynchedEntityData.defineId(FireMark.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Long> DATA_END = SynchedEntityData.defineId(FireMark.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> DATA_FLARING = SynchedEntityData.defineId(FireMark.class, EntityDataSerializers.BOOLEAN);

    private Entity maker;

    public FireMark(EntityType<? extends FireMark> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    /** A mark, and the pillar that stands in it from {@code rise} to {@code end}, up to {@code top}. */
    static FireMark mark(ServerLevel level, Entity maker, Vec3 at, double radius, boolean follows, long rise, long end, double top) {
        return add(level, maker, at, follows ? WRATH : MARK, radius, rise, end, top - at.y);
    }

    static FireMark brand(ServerLevel level, Entity maker, Vec3 at) {
        return add(level, maker, at, BRAND, 1.5, Long.MAX_VALUE, Long.MAX_VALUE, 0);
    }

    private static FireMark add(ServerLevel level, Entity maker, Vec3 at, int kind, double radius, long rise, long end, double height) {
        FireMark m = new FireMark(Court.FIRE_MARK.get(), level);
        m.maker = maker;
        m.setPos(at);
        m.entityData.set(DATA_KIND, kind);
        m.entityData.set(DATA_RADIUS, (float) radius);
        m.entityData.set(DATA_HEIGHT, (float) height);
        m.entityData.set(DATA_FROM, level.getGameTime());
        m.entityData.set(DATA_RISE, rise);
        m.entityData.set(DATA_END, end);
        level.addFreshEntity(m);
        return m;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_KIND, MARK);
        builder.define(DATA_RADIUS, 1.5f);
        builder.define(DATA_HEIGHT, 0f);
        builder.define(DATA_FROM, 0L);
        builder.define(DATA_RISE, Long.MAX_VALUE);
        builder.define(DATA_END, Long.MAX_VALUE);
        builder.define(DATA_FLARING, false);
    }

    public int kind() { return entityData.get(DATA_KIND); }
    public float radius() { return entityData.get(DATA_RADIUS); }
    public float height() { return entityData.get(DATA_HEIGHT); }
    public boolean flaring() { return entityData.get(DATA_FLARING); }
    void flare(boolean on) { entityData.set(DATA_FLARING, on); }

    /** Ticks since it was written. */
    public float age(float partial) {
        return level().getGameTime() - entityData.get(DATA_FROM) + partial;
    }

    /** How near the fire is, from 0 when the mark is written to 1 when the fire comes up. */
    public float nearness(float partial) {
        long from = entityData.get(DATA_FROM), rise = entityData.get(DATA_RISE);
        return rise <= from ? 1 : Math.clamp((level().getGameTime() - from + partial) / (rise - from), 0, 1);
    }

    /** Ticks since the fire came up, or less than 0 before it has. */
    public float burning(float partial) {
        long rise = entityData.get(DATA_RISE);
        return rise == Long.MAX_VALUE ? -1 : level().getGameTime() - rise + partial;
    }

    /** Ticks of fire left. */
    public float left(float partial) {
        return entityData.get(DATA_END) - level().getGameTime() - partial;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (maker == null || !maker.isAlive() || level().getGameTime() >= entityData.get(DATA_END)) discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override public boolean displayFireAnimation() { return false; }
    @Override protected void readAdditionalSaveData(ValueInput in) {}
    @Override protected void addAdditionalSaveData(ValueOutput out) {}
    @Override public boolean shouldBeSaved() { return false; }
}
