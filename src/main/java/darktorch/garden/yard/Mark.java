package darktorch.garden.yard;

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

/** The furthest anybody has flown off a slide: a line, and a stick with a rag on it. {@link Marks} keeps it. */
public final class Mark extends Entity {
    private static final EntityDataAccessor<Integer> TONE = SynchedEntityData.defineId(Mark.class, EntityDataSerializers.INT);

    public Mark(EntityType<? extends Mark> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static Mark put(ServerLevel level, Vec3 at, float yaw, int tone) {
        Mark m = new Mark(YardToys.MARK.get(), level);
        m.snapTo(at.x, at.y, at.z, yaw, 0);
        m.entityData.set(TONE, tone);
        level.addFreshEntity(m);
        return m;
    }

    /** From 0 to 6: the smock-band of whoever it was. */
    public int tone() {
        return entityData.get(TONE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TONE, 3);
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
