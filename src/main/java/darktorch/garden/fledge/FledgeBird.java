package darktorch.garden.fledge;

import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The body of one {@link Bird}, which is only a view of it: never saved, and put there and taken away by {@link Lofts}. It goes along set curves and
 * finds no paths, and nothing can hurt, push, lead or carry it.
 */
public final class FledgeBird extends Mob {
    /** Sitting on its perch; flying in to it; or climbing away from where it was let go, after which it's gone. */
    public static final int PERCHED = 0, FLYING_IN = 1, CLIMBING = 2;

    /** How long a bird just let go can be seen climbing. */
    static final int CLIMB_TICKS = 80;
    /** Its spiral, each tick: how far round (radians), how much wider and how much higher (blocks). */
    private static final double CLIMB_TURN = 0.15, CLIMB_WIDEN = 0.06, CLIMB_RISE = 0.22;
    /** Flying in takes this long for each block of the way, and never less than the least. */
    private static final double TICKS_PER_BLOCK = 3.4;
    private static final int LEAST_FLIGHT = 40;
    /** Above 1, it starts fast and slows to land. */
    private static final double SLOWING = 1.5;
    /** The curve it flies in on: how far it bows to one side, and the point just off the perch that it comes down through (out, up). */
    private static final double BOW = 8, NEAR_OUT = 4, NEAR_UP = 3;
    /** It is small, but it's to be seen coming (blocks). */
    private static final double SEEN_FROM = 128;

    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MARKS = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.INT);

    /** Whose record it shows, on the server. A body that shows none goes at once. */
    @Nullable UUID owner, bird;
    /** Where it sits, or where its path begins and ends. */
    private Vec3 from = Vec3.ZERO, spot = Vec3.ZERO;
    private int into, flight;
    private double turned;

    public FledgeBird(EntityType<? extends FledgeBird> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    /** A body for a record, not in the world yet. */
    static FledgeBird of(ServerLevel level, UUID owner, Bird bird) {
        FledgeBird b = new FledgeBird(Fledge.BIRD.get(), level);
        b.owner = owner;
        b.bird = bird.id;
        b.show(bird);
        return b;
    }

    /** Takes its looks from the record again. */
    void show(Bird bird) {
        entityData.set(STAGE, bird.stage.ordinal());
        entityData.set(MARKS, bird.marks.packed());
    }

    /** Sits it on its perch, facing a point. */
    void sit(Vec3 at, Vec3 facing) {
        spot = at;
        entityData.set(ACT, PERCHED);
        snapTo(at);
        face(facing.subtract(at), false);
        setOldPosAndRot();
    }

    /** Its perch is somewhere else now. In flight it makes for the new one; sitting, it's there. */
    void perchAt(Vec3 at) {
        spot = at;
    }

    /** Starts it on its way to a perch. */
    void flyIn(Vec3 start, Vec3 perch) {
        from = start;
        spot = perch;
        into = 0;
        flight = Math.max(LEAST_FLIGHT, (int) (start.distanceTo(perch) * TICKS_PER_BLOCK));
        entityData.set(ACT, FLYING_IN);
        snapTo(start);
        face(along(0.01).subtract(start), true);
        setOldPosAndRot();
    }

    /** Starts it climbing, the way somebody faces. */
    void climb(Vec3 start, float yaw) {
        from = start;
        into = 0;
        // The spiral's first step is along its angle.
        turned = Math.toRadians(yaw + 90);
        entityData.set(ACT, CLIMBING);
        snapTo(start);
        face(risen(1).subtract(start), true);
        setOldPosAndRot();
    }

    public int act() {
        return entityData.get(ACT);
    }

    public Stage stage() {
        return Named.at(Stage.values(), entityData.get(STAGE));
    }

    public Marks marks() {
        return Marks.unpacked(entityData.get(MARKS));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACT, PERCHED);
        builder.define(STAGE, Stage.FLIER.ordinal());
        builder.define(MARKS, Marks.PLAIN.packed());
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || isRemoved()) return;
        if (bird == null) {
            discard();
            return;
        }
        setDeltaMovement(Vec3.ZERO);
        switch (act()) {
            case FLYING_IN -> {
                if (++into >= flight) {
                    entityData.set(ACT, PERCHED);
                    setPos(spot);
                    setXRot(0);
                } else go(along((double) into / flight));
            }
            case CLIMBING -> {
                if (++into >= CLIMB_TICKS) discard();
                else go(risen(into));
            }
            default -> setPos(spot);
        }
    }

    /** Where it is so far (0 to 1) through flying in: a curve that bows to one side, and comes down onto the perch from just above. */
    private Vec3 along(double t) {
        double s = 1 - Math.pow(1 - t, SLOWING), r = 1 - s;
        Vec3 back = from.subtract(spot).multiply(1, 0, 1).normalize();
        Vec3 bowed = from.lerp(spot, 1 / 3.0).add(-back.z * BOW, 0, back.x * BOW), near = spot.add(back.x * NEAR_OUT, NEAR_UP, back.z * NEAR_OUT);
        return from.scale(r * r * r).add(bowed.scale(3 * r * r * s)).add(near.scale(3 * r * s * s)).add(spot.scale(s * s * s));
    }

    private Vec3 risen(int tick) {
        double angle = turned + tick * CLIMB_TURN, out = tick * CLIMB_WIDEN;
        return from.add(Math.cos(angle) * out, tick * CLIMB_RISE, Math.sin(angle) * out);
    }

    private void go(Vec3 to) {
        face(to.subtract(position()), true);
        setPos(to);
    }

    /** Turns all of it, and tips it up or down the way it's going. */
    private void face(Vec3 way, boolean tip) {
        if (way.horizontalDistanceSqr() > 1.0E-6) {
            setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
            yBodyRot = yHeadRot = getYRot();
        }
        setXRot(tip ? (float) -Math.toDegrees(Mth.atan2(way.y, way.horizontalDistance())) : 0);
    }

    /** All of it faces one way. */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                yBodyRot = yHeadRot = getYRot();
            }
        };
    }

    // ---- What can't be done to it ----

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    /** Only {@link Lofts} takes it away. */
    @Override
    public void checkDespawn() {}

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    /** /kill takes the body away, and if its bird is at home it gets another. */
    @Override
    public void kill(ServerLevel level) {
        discard();
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return false;
    }

    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    public boolean isAffectedByPotions() {
        return false;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void push(double x, double y, double z) {}

    @Override
    protected void pushEntities() {}

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean startRiding(Entity vehicle, boolean force, boolean sendEventAndTriggers) {
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean ignorePassenger) {
        return false;
    }

    /** No lead, name tag or bucket. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        return InteractionResult.PASS;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < SEEN_FROM * SEEN_FROM;
    }
}
