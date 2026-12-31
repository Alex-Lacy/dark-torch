package darktorch.garden.fledge;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The body of one {@link Bird}, which is only a view of it: never saved, and put there and taken away by {@link Lofts}. It goes along set curves and
 * finds no paths, and nothing can hurt, push, lead or carry it. It belongs to somebody, which is also what makes the Little Ark leave it alone.
 */
public final class FledgeBird extends Mob implements OwnableEntity {
    /** Its spiral away, each tick: how far round (radians), how much wider and how much higher (blocks). */
    private static final double CLIMB_TURN = 0.15, CLIMB_WIDEN = 0.06, CLIMB_RISE = 0.22;
    /** Under a roof it leaves along the most open way instead: how far, how fast (blocks a tick), and how far it stays off the wall at the end. */
    private static final double OUT_FAR = 24, OUT_SPEED = 0.4, OFF_WALL = 0.6;
    private static final int OUT_WAYS = 8;
    /** Flying in takes this long for each block of the way, and never less than the least. */
    private static final double TICKS_PER_BLOCK = 3.4;
    private static final int LEAST_FLIGHT = 20;
    /** Above 1, it starts fast and slows to land. */
    private static final double SLOWING = 1.5;
    /** The curve it flies in on: how far it bows to one side at most and for its length, and the point just off the perch that it comes down through (out, up). */
    private static final double BOW = 8, BOW_SHARE = 0.27, NEAR_OUT = 4, NEAR_UP = 3, NEAR_SHARE = 0.3;
    /** The stray comes down in rings: how many, how wide and how high at the top, how long it takes, and how many places on the way are looked at for a wall. */
    private static final double RINGS = 2, RING_WIDE = 6, RING_HIGH = 9;
    static final int RINGS_TICKS = 110;
    private static final int LOOKED_AT = 24;
    /** The last of those places are over the straw itself, and aren't looked at. */
    private static final int LANDING = 2;
    /** One hop: how long, how far and how high. A flier hops no further than this, and flies the rest. */
    private static final int HOP_TICKS = 10;
    private static final double HOP_LONG = 0.9, HOP_HIGH = 0.3, HOPS_FAR = 4;
    /** Nearer its seat than this, it's on it. */
    private static final double THERE = 0.02;
    /** When in hatching the three taps come from inside, and the chirp. */
    private static final int TAP_1 = 62, TAP_2 = 72, TAP_3 = 78, CHIRP = 174;
    /** It is small, but it's to be seen coming (blocks). */
    private static final double SEEN_FROM = 128;

    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> ACT_START = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> MARKS = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> STRAY = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> OWNER = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);

    /** Whose record it shows, on the server. A body that shows none goes at once. */
    @Nullable UUID owner, bird;
    /** Where it belongs when it has nothing else to do. */
    private Loft.Seat seat = new Loft.Seat(Vec3.ZERO, 0);

    /** One thing it does: standing still, or going somewhere. */
    private record Leg(Act act, int ticks, @Nullable Path path, float yaw) {}

    /** Where it is so far (0 to 1) along a leg. */
    private interface Path {
        Vec3 at(double t);
    }

    private final Deque<Leg> legs = new ArrayDeque<>();
    private @Nullable Leg leg;
    private int into;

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
        b.entityData.set(OWNER, Optional.of(EntityReference.of(owner)));
        b.show(bird);
        return b;
    }

    /** Takes its looks from the record again. */
    void show(Bird bird) {
        entityData.set(STAGE, bird.stage.ordinal());
        entityData.set(MARKS, bird.marks.packed());
        entityData.set(STRAY, bird.stray);
    }

    // ---- What everyone can see ----

    public Act act() {
        return Named.at(Act.values(), entityData.get(ACT));
    }

    /** The game time it began what it's doing. */
    public long actStart() {
        return entityData.get(ACT_START);
    }

    public Stage stage() {
        return Named.at(Stage.values(), entityData.get(STAGE));
    }

    public Marks marks() {
        return Marks.unpacked(entityData.get(MARKS));
    }

    public Down down() {
        return marks().down();
    }

    public Crown crown() {
        return marks().crown();
    }

    public Wings wings() {
        return marks().wings();
    }

    public Tail tail() {
        return marks().tail();
    }

    public Down crownFrom() {
        return marks().crownFrom();
    }

    public Down wingsFrom() {
        return marks().wingsFrom();
    }

    public Down tailFrom() {
        return marks().tailFrom();
    }

    public boolean crownKept() {
        return marks().crownKept();
    }

    public boolean wingsKept() {
        return marks().wingsKept();
    }

    public boolean tailKept() {
        return marks().tailKept();
    }

    /** The colour of its outer wings, or null if it was never let go. */
    public @Nullable Down wingOuter() {
        return marks().wingOuter();
    }

    /** The grey one: {@link Down#STRAY_COLOUR}, whatever its marks say. */
    public boolean stray() {
        return entityData.get(STRAY);
    }

    public @Nullable UUID ownerId() {
        EntityReference<LivingEntity> o = getOwnerReference();
        return o == null ? null : o.getUUID();
    }

    @Override
    public @Nullable EntityReference<LivingEntity> getOwnerReference() {
        return entityData.get(OWNER).orElse(null);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACT, Act.SIT.ordinal());
        builder.define(ACT_START, 0L);
        builder.define(STAGE, Stage.FLIER.ordinal());
        builder.define(MARKS, Marks.PLAIN.packed());
        builder.define(STRAY, false);
        builder.define(OWNER, Optional.empty());
    }

    // ---- What it's told to do ----

    private void begin(Act act, long at) {
        entityData.set(ACT_START, at);
        entityData.set(ACT, act.ordinal());
    }

    private void put(Vec3 at, float yaw) {
        snapTo(at);
        turn(yaw);
        setOldPosAndRot();
    }

    /** Sits it on its seat, asleep if it was home before its owner. */
    void sit(Loft.Seat at, boolean asleep) {
        seat = at;
        put(at.at(), at.yaw());
        begin(asleep ? Act.SLEEP : Act.SIT, level().getGameTime());
    }

    /** Its seat is somewhere else now. If it's sitting it goes there, and if it's busy it goes there next. */
    void seatAt(Loft.Seat at) {
        seat = at;
    }

    /** Begins a way in through the air: first the nest, if there's an egg to lay in it, then its seat. Gives how long it is until the first landing. */
    int flyIn(Vec3 start, Loft.Seat to, Loft.@Nullable Seat nest) {
        seat = to;
        Loft.Seat first = nest == null ? to : nest;
        Path path = curve(start, first.at());
        int ticks = flight(start, first.at());
        put(start, 0);
        legs.add(new Leg(Act.FLY_IN, ticks, path, first.yaw()));
        if (nest != null) legs.add(new Leg(Act.LAY, Numbers.LAY_TICKS, null, nest.yaw()));
        next();
        face(path.at(0.01).subtract(start), true);
        setOldPosAndRot();
        return ticks;
    }

    /** The stray's first coming: down in rings, an egg as it lands, and then to its seat. Or up out of the box, where there's no way down to it. Gives how long until it begins to lay. */
    int come(ServerLevel level, Loft.Seat to, Loft.Seat nest) {
        seat = to;
        Path rings = rings(nest.at(), nest.yaw());
        boolean open = clear(level, rings);
        put(open ? rings.at(0) : nest.at(), nest.yaw());
        if (open) legs.add(new Leg(Act.FLY_IN, RINGS_TICKS, rings, nest.yaw()));
        legs.add(new Leg(Act.LAY, Numbers.LAY_TICKS, null, nest.yaw()));
        next();
        return open ? RINGS_TICKS : 0;
    }

    /** From its seat to the nest, to lay, and back. Gives how long until it begins to. */
    int goAndLay(Loft.Seat nest) {
        legs.clear();
        Leg there = to(nest);
        legs.add(there);
        legs.add(new Leg(Act.LAY, Numbers.LAY_TICKS, null, nest.yaw()));
        next();
        return there.ticks;
    }

    /** Hatches where the egg stands. It has been at it since {@code since}. */
    void hatch(Loft.Seat egg, Loft.Seat after, long since) {
        seat = after;
        put(egg.at(), egg.yaw());
        long gone = Math.max(0, level().getGameTime() - since);
        legs.add(new Leg(Act.HATCH, Numbers.HATCH_TICKS, null, egg.yaw()));
        next();
        into = (int) Math.min(gone, Numbers.HATCH_TICKS);
        begin(Act.HATCH, since);
    }

    /** From its owner's fist to its seat. */
    void goHome(Vec3 fist, float yaw, Loft.Seat to) {
        put(fist, yaw);
        seat = to;
        Sounds.wings(this);
    }

    /** Starts it climbing, the way somebody faces, or along the most open way if there's a roof. Then it's gone. */
    void climb(ServerLevel level, Vec3 start, float yaw) {
        // The spiral's first step is along its angle.
        double turned = Math.toRadians(yaw + 90);
        Path path = t -> {
            double tick = t * Numbers.CLIMB_TICKS, angle = turned + tick * CLIMB_TURN, out = tick * CLIMB_WIDEN;
            return start.add(Math.cos(angle) * out, tick * CLIMB_RISE, Math.sin(angle) * out);
        };
        int ticks = Numbers.CLIMB_TICKS;
        if (!clear(level, path)) {
            Vec3 end = outFrom(level, start, turned);
            path = t -> start.lerp(end, t);
            ticks = Math.max(HOP_TICKS, (int) (start.distanceTo(end) / OUT_SPEED));
        }
        put(start, yaw);
        legs.add(new Leg(Act.CLIMB, ticks, path, yaw));
        next();
        face(path.at(0.02).subtract(start), true);
        setOldPosAndRot();
    }

    /** The end of the longest open way out of a closed place, the way they face first. */
    private Vec3 outFrom(ServerLevel level, Vec3 start, double facing) {
        Vec3 best = start.add(0, HOP_HIGH, 0);
        for (int i = 0; i < OUT_WAYS; i++) {
            double angle = facing + Mth.TWO_PI * i / OUT_WAYS;
            for (double up : new double[] {0, 0.5}) {
                Vec3 way = new Vec3(Math.cos(angle), up, Math.sin(angle)).normalize();
                var hit = level.clip(new ClipContext(start, start.add(way.scale(OUT_FAR)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                double far = Math.max(0, hit.getLocation().distanceTo(start) - OFF_WALL);
                if (far > best.distanceTo(start) + 1) best = start.add(way.scale(far));
            }
        }
        return best;
    }

    /** Whether nothing is in the way along a path. */
    private boolean clear(ServerLevel level, Path path) {
        for (int i = 0; i < LOOKED_AT - LANDING; i++) {
            var hit = level.clip(new ClipContext(path.at((double) i / LOOKED_AT), path.at((i + 0.9) / LOOKED_AT), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() != HitResult.Type.MISS) return false;
        }
        return true;
    }

    // ---- Doing it ----

    private void next() {
        leg = legs.poll();
        into = 0;
        if (leg != null) begin(leg.act, level().getGameTime());
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level) || isRemoved()) return;
        if (bird == null) {
            discard();
            return;
        }
        setDeltaMovement(Vec3.ZERO);
        if (leg == null) {
            rest(level);
            return;
        }
        into++;
        switch (leg.act) {
            case HATCH -> {
                if (into == TAP_1 || into == TAP_2 || into == TAP_3) Sounds.tap(this);
                else if (into == CHIRP) Sounds.chirp(this);
            }
            case LAY -> {
                if (into == Numbers.LAID_AT) Sounds.laid(this);
            }
            case FLY_IN, CLIMB -> {
                if (into % HOP_TICKS == 1 && into < 3 * HOP_TICKS) Sounds.wings(this);
            }
            default -> {}
        }
        if (into < leg.ticks) {
            if (leg.path != null) go(leg.path.at((double) into / leg.ticks));
            return;
        }
        if (leg.act == Act.CLIMB) {
            discard();
            return;
        }
        if (leg.path != null) setPos(leg.path.at(1));
        turn(leg.yaw);
        boolean stretched = leg.act == Act.STRETCH;
        next();
        if (leg == null) {
            begin(Act.SIT, level.getGameTime());
            if (stretched) seen(level);
        }
    }

    /** Nothing to do: it goes to its seat if it isn't on it, and otherwise sits. One that got home first sleeps there until its owner comes close, and then shows them a wing. */
    private void rest(ServerLevel level) {
        if (position().distanceTo(seat.at()) > THERE) {
            legs.add(to(seat));
            next();
            return;
        }
        setPos(seat.at());
        turn(seat.yaw());
        if (act() == Act.SLEEP && level.getPlayerByUUID(owner) instanceof ServerPlayer p && p.distanceToSqr(this) <= Numbers.WAKE_BLOCKS * Numbers.WAKE_BLOCKS) {
            legs.add(new Leg(Act.STRETCH, Numbers.STRETCH_TICKS, null, seat.yaw()));
            next();
        }
    }

    private void seen(ServerLevel level) {
        Lofts lofts = Lofts.of(level.getServer());
        Loft loft = lofts.get(owner);
        Bird record = loft == null ? null : loft.bird(bird);
        if (record == null) return;
        record.changedUnseen = false;
        lofts.setDirty();
    }

    /** The way to somewhere near: a chick hops there, however far, and a flier flies if it's more than a few hops. */
    private Leg to(Loft.Seat to) {
        Vec3 start = position();
        double far = start.distanceTo(to.at());
        if (stage() == Stage.FLIER && far > HOPS_FAR) return new Leg(Act.FLY_IN, flight(start, to.at()), curve(start, to.at()), to.yaw());
        int hops = Math.max(1, (int) Math.ceil(far / HOP_LONG));
        return new Leg(Act.HOP, hops * HOP_TICKS, t -> start.lerp(to.at(), t).add(0, Math.abs(Math.sin(Math.PI * t * hops)) * HOP_HIGH, 0), to.yaw());
    }

    private static int flight(Vec3 start, Vec3 end) {
        return Math.max(LEAST_FLIGHT, (int) (start.distanceTo(end) * TICKS_PER_BLOCK));
    }

    /** A curve that bows to one side, and comes down onto its end from just above. */
    private static Path curve(Vec3 start, Vec3 end) {
        double far = start.distanceTo(end), bow = Math.min(BOW, far * BOW_SHARE), near = Math.min(1, far * NEAR_SHARE / NEAR_OUT);
        Vec3 back = start.subtract(end).multiply(1, 0, 1).normalize();
        Vec3 bowed = start.lerp(end, 1 / 3.0).add(-back.z * bow, 0, back.x * bow), over = end.add(back.x * NEAR_OUT * near, NEAR_UP * near, back.z * NEAR_OUT * near);
        return t -> {
            double s = 1 - Math.pow(1 - t, SLOWING), r = 1 - s;
            return start.scale(r * r * r).add(bowed.scale(3 * r * r * s)).add(over.scale(3 * r * s * s)).add(end.scale(s * s * s));
        };
    }

    private static Path rings(Vec3 end, float yaw) {
        // It ends coming in over the front of the box.
        double last = Math.toRadians(yaw + 90);
        return t -> {
            double left = 1 - t, angle = last - left * RINGS * Mth.TWO_PI, wide = RING_WIDE * Math.sqrt(left) * Math.min(1, left * 4);
            return end.add(Math.cos(angle) * wide, RING_HIGH * left, Math.sin(angle) * wide);
        };
    }

    private void go(Vec3 to) {
        face(to.subtract(position()), leg != null && leg.act != Act.HOP);
        setPos(to);
    }

    private void turn(float yaw) {
        setYRot(yaw);
        yBodyRot = yHeadRot = yaw;
        setXRot(0);
    }

    /** Turns all of it, and tips it up or down the way it's going. */
    private void face(Vec3 way, boolean tip) {
        if (way.horizontalDistanceSqr() > 1.0E-6) {
            setYRot((float) Math.toDegrees(Math.atan2(-way.x, way.z)));
            yBodyRot = yHeadRot = getYRot();
        }
        setXRot(tip ? (float) -Math.toDegrees(Mth.atan2(way.y, way.horizontalDistance())) : 0);
    }

    // ---- What its owner does ----

    /** Crouching, with an empty hand, its owner takes a perched flier along on their back. Nothing else can be done to it: no lead, name tag or bucket. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty() || !player.isSecondaryUseActive() || !player.getUUID().equals(ownerId())) return InteractionResult.PASS;
        if (stage() != Stage.FLIER || !act().resting()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer p) return Lofts.of(p.level().getServer()).ride(p, bird) ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
        return InteractionResult.SUCCESS;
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

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < SEEN_FROM * SEEN_FROM;
    }
}
