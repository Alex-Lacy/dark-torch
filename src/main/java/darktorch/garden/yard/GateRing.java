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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** One pass of the rally, round a gate's post (The Yard, section 6). It drops off when you miss. */
public final class GateRing extends Entity {
    /** So many fit on a post before they go on the other, and then outside those already there. Blocks from each to the next. */
    static final int ON_A_POST = 10;
    private static final double APART = 0.1;
    private static final int LIES = 30;
    private static final EntityDataAccessor<Integer> NUMBER = SynchedEntityData.defineId(GateRing.class, EntityDataSerializers.INT);

    /** On a plinth, how wide it is; on a post that goes by its number, and this is 0. */
    private static final EntityDataAccessor<Float> WIDE = SynchedEntityData.defineId(GateRing.class, EntityDataSerializers.FLOAT);

    private int dropping = -1;
    private Vec3 falls = Vec3.ZERO;
    private double floor;

    public GateRing(EntityType<? extends GateRing> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static GateRing put(ServerLevel level, Gate gate, int number) {
        GateRing r = new GateRing(YardToys.RING.get(), level);
        Vec3 at = Vec3.atBottomCenterOf(number / ON_A_POST % 2 == 0 ? gate.a() : gate.b()).add(0, 0.08 + APART * (number % ON_A_POST), 0);
        r.snapTo(at.x, at.y, at.z, number * 67 % 360, 0);
        r.entityData.set(NUMBER, number);
        r.floor = gate.a().getY();
        level.addFreshEntity(r);
        return r;
    }

    /** Round the foot of a plinth: two high, and then outside those. */
    static GateRing round(ServerLevel level, Vec3 foot, int number) {
        GateRing r = new GateRing(YardToys.RING.get(), level);
        r.snapTo(foot.x, foot.y + 0.03 + 0.07 * (number % 2), foot.z, number * 67 % 360, 0);
        r.entityData.set(WIDE, 1.12f + 0.1f * (number / 2));
        r.floor = foot.y;
        level.addFreshEntity(r);
        return r;
    }

    /** Off it comes. */
    void drops() {
        if (dropping >= 0) return;
        dropping = 0;
        falls = Vec3.directionFromRotation(0, getYRot()).scale(0.07).add(0, 0.12, 0);
    }

    boolean dropping() {
        return dropping >= 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || dropping < 0) return;
        if (getY() > floor || falls.y > 0) {
            falls = falls.add(0, -0.035, 0);
            Vec3 to = position().add(falls);
            setPos(to.x, Math.max(floor, to.y), to.z);
        }
        if (++dropping > LIES) discard();
    }

    /** How big it is: bigger once both posts are full, to go outside those there. */
    public float wide() {
        return entityData.get(WIDE) > 0 ? entityData.get(WIDE) : 0.55f + 0.2f * Math.min(3, entityData.get(NUMBER) / (2 * ON_A_POST));
    }

    @Override
    protected InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this, 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(NUMBER, 0);
        builder.define(WIDE, 0f);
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
