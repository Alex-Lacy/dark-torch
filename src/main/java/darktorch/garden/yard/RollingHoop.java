package darktorch.garden.yard;

import java.util.List;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A wooden hoop on the ground (The Yard, section 6). Hit it and it rolls the way you're looking, harder if you're moving. It hurts and pushes nobody. */
public final class RollingHoop extends Entity {
    /** How fast a hit sends it from somebody standing still, and how much of their own speed it gets as well. */
    static final double HIT = 0.45, RUNNING = 1.4;
    private static final EntityDataAccessor<Boolean> FLAT = SynchedEntityData.defineId(RollingHoop.class, EntityDataSerializers.BOOLEAN);

    private @Nullable Roll roll;
    /** The game it's in, if it's in one. */
    @Nullable HoopGame game;
    /** On a screen: how far it has rolled, and when it fell over. */
    private float rolled, rolledO;
    private int fell = -100;

    public RollingHoop(EntityType<? extends RollingHoop> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    static RollingHoop put(ServerLevel level, Vec3 at, @Nullable HoopGame game) {
        RollingHoop h = new RollingHoop(YardToys.HOOP.get(), level);
        h.snapTo(at.x, at.y, at.z, 0, 0);
        h.game = game;
        level.addFreshEntity(h);
        return h;
    }

    // ---- Rolling ----

    void rolls(Vec3 speed) {
        if (speed.horizontalDistanceSqr() < 1.0E-8) return;
        roll = new Roll(level(), position(), speed);
        entityData.set(FLAT, false);
        face(speed);
    }

    /** What it's doing, or did last. */
    @Nullable Roll roll() {
        return roll;
    }

    public boolean flat() {
        return entityData.get(FLAT);
    }

    private void face(Vec3 way) {
        if (way.horizontalDistanceSqr() > 1.0E-8) setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            rolledO = rolled;
            rolled += (float) Math.hypot(getX() - xo, getZ() - zo);
            return;
        }
        if (roll == null || roll.over()) return;
        int bounced = roll.bounces.size();
        roll.tick();
        setPos(roll.at);
        face(roll.speed());
        if (roll.bounces.size() > bounced) playSound(SoundEvents.WOOD_HIT, 0.5f, 1.3f);
        else if (tickCount % 6 == 0) playSound(SoundEvents.WOOD_STEP, 0.15f, 1.5f);
        if (roll.over()) {
            entityData.set(FLAT, true);
            playSound(SoundEvents.WOOD_PLACE, 0.3f, 1.5f);
        }
    }

    // ---- Being hit ----

    @Override
    public boolean skipAttackInteraction(Entity by) {
        if (by instanceof ServerPlayer p && !p.isSpectator()) hit(p);
        return by instanceof Player;
    }

    /** By where the server has them looking, and how fast it has them going. */
    private void hit(ServerPlayer p) {
        Vec3 look = p.getLookAngle().multiply(1, 0, 1);
        if (look.lengthSqr() < 1.0E-4) look = Vec3.directionFromRotation(0, p.getYRot());
        look = look.normalize();
        double with = Math.max(0, p.getKnownMovement().multiply(1, 0, 1).dot(look));
        rolls(look.scale(Math.min(Roll.MOST, HIT + with * RUNNING)));
        playSound(SoundEvents.WOOD_HIT, 0.6f, 1 + (float) with);
        if (game != null) game.struck(p);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean isPushable() {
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

    // ---- The rest ----

    @Override
    protected InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this, 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(FLAT, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (FLAT.equals(key) && flat()) fell = tickCount;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {}

    @Override
    protected void readAdditionalSaveData(ValueInput in) {}

    /** For its renderer: how far it has rolled, in blocks, and ticks since it fell over. */
    public float rolled(float partial) {
        return Mth.lerp(partial, rolledO, rolled);
    }

    public float fell(float partial) {
        return tickCount - fell + partial;
    }
}
