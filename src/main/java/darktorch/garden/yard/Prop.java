package darktorch.garden.yard;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Any small thing a child plays with at a camp, drawn as an item. Nobody can pick it up, and it goes when she's done with it. */
public final class Prop extends Entity {
    private static final EntityDataAccessor<ItemStack> WHAT = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.ITEM_STACK);
    /** Lying on its side, and in its own light. */
    private static final EntityDataAccessor<Boolean> FLAT = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.BOOLEAN), LIT = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(Prop.class, EntityDataSerializers.FLOAT);

    @Nullable YardChild by;
    /** Hers for as long as she's waiting to be found, whatever she's doing. */
    boolean stays;
    private Vec3 @Nullable [] way;
    private int gone;

    public Prop(EntityType<? extends Prop> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static Prop put(ServerLevel level, YardChild by, ItemStack what, Vec3 at, float size, boolean flat, boolean lit) {
        Prop p = new Prop(Yard.PROP.get(), level);
        p.by = by;
        p.entityData.set(WHAT, what);
        p.entityData.set(FLAT, flat);
        p.entityData.set(LIT, lit);
        p.entityData.set(SIZE, size);
        p.snapTo(at.x, at.y, at.z, by.getRandom().nextInt(360), 0);
        level.addFreshEntity(p);
        return p;
    }

    /** Off it goes, a tick to each. */
    void goes(Vec3[] way) {
        this.way = way;
        gone = 0;
    }

    boolean stays() {
        return stays;
    }

    boolean there() {
        return way == null || gone >= way.length - 1;
    }

    public ItemStack what() {
        return entityData.get(WHAT);
    }

    public boolean flat() {
        return entityData.get(FLAT);
    }

    public boolean lit() {
        return entityData.get(LIT);
    }

    public float size() {
        return entityData.get(SIZE);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (by == null || by.isRemoved() || (stays ? !by.waiting() : by.playing() != YardChild.Play.GAME)) {
            discard();
            return;
        }
        if (there()) return;
        Vec3 next = way[++gone], step = next.subtract(position());
        if (step.horizontalDistanceSqr() > 1.0E-6) setYRot(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-step.x, step.z))));
        setPos(next);
    }

    @Override
    protected InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this, 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(WHAT, ItemStack.EMPTY);
        builder.define(FLAT, false);
        builder.define(LIT, false);
        builder.define(SIZE, 0.5f);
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
