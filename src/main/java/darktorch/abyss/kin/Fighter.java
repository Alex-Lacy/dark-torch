package darktorch.abyss.kin;

import darktorch.abyss.mob.SquareOn;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A monster with movements of its own. */
public abstract class Fighter extends Monster implements Acting {
    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Fighter.class, EntityDataSerializers.INT);
    private int since;
    /** Ticks into what it's doing, on the server. */
    protected int at;

    protected Fighter(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.whenTurning(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACT, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ACT.equals(key)) since = tickCount;
    }

    @Override
    public int act() {
        return entityData.get(ACT);
    }

    @Override
    public int since() {
        return since;
    }

    protected void act(int what) {
        // Set to the same thing again, it begins again.
        entityData.set(ACT, what, true);
        since = tickCount;
        at = 0;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        at++;
        step(level);
    }

    /** What it does each tick it can think. */
    protected abstract void step(ServerLevel level);

    /** Turns all of it, not only its head. */
    protected void turn(Vec3 to, float most) {
        if (to.horizontalDistanceSqr() < 1.0E-4) return;
        setYRot(net.minecraft.util.Mth.approachDegrees(getYRot(), (float) Math.toDegrees(Math.atan2(-to.x, to.z)), most));
        yBodyRot = getYRot();
    }

    /** It has an end of its own to act out. */
    @Override
    protected void tickDeath() {
        if (++deathTime < dies() || level().isClientSide() || isRemoved()) return;
        level().broadcastEntityEvent(this, (byte) 60);
        remove(RemovalReason.KILLED);
    }
}
