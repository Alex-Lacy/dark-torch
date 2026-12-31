package darktorch.garden.fledge;

import darktorch.garden.fledge.Course.Aim;
import darktorch.garden.fledge.Course.Beat;
import darktorch.garden.fledge.Course.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.PositionAndRotation;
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
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PositionPath;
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
    /** One hop, for a flier and for a chick, and how high it goes. A flier hops no further than this, and flies the rest. */
    static final int HOP_TICKS = 10, CHICK_HOP_TICKS = 8;
    private static final double HOP_HIGH = 0.3, HOPS_FAR = 2;
    /** In a hop both feet leave the ground at this tick, and come down so long before the end of it. It turns by this much at a time (degrees). */
    private static final int LEAPS = 2, LANDED = 1;
    static final float HOP_TURN = 45;
    /** Nearer its seat than this, it's on it. */
    private static final double THERE = 0.02;
    /** When in hatching the three taps come from inside, and the chirp. */
    private static final int TAP_1 = 62, TAP_2 = 72, TAP_3 = 78, CROWN = 174;
    /** Blocks a tick when it flies about and home; and how hard it sets off and lands, as shares of that. */
    private static final double FLIES = 0.42, SETS_OFF = 0.12, LANDS = 0.3;
    private static final int LEAST_ROUND = 30;
    /** Setting off, it keeps facing as it sat for this long, and then turns at most this far each tick (degrees). */
    private static final int FACES_ON = 12, TURNS = 18;
    /** Where the perch was, it drops this far, from and until these ticks, and then goes across. */
    private static final double DROPS = 10 / 16.0;
    private static final int DROPS_AT = 10, DROPPED = 14, LOOKS_ROUND = 20, ACROSS = 24;
    /** Missed, it comes down this near its owner's feet, at this speed at most. */
    private static final double AT_FEET = 1.3, FALLS = 1.1;
    private static final int LEAST_FALL = 8;
    /** Following somebody's fist, it goes no further out of its way than this. */
    private static final double FOLLOWS = 8;
    /** Set down somewhere else than this screen had it, by less than this, it eases over. */
    private static final double EASES = 5, EASED = 0.8;
    /** After a press in the window, this screen takes it that the bird is caught, and waits so long to be told. */
    private static final int WAITS = 12;
    /** It is small, but it's to be seen coming (blocks). */
    private static final double SEEN_FROM = 128;

    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> ACT_START = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> MARKS = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> STRAY = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<Course>> COURSE = SynchedEntityData.defineId(FledgeBird.class, Fledge.COURSE.get());
    /** The number of the entity it looks at, or 0. */
    private static final EntityDataAccessor<Integer> EYES = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.INT);
    /** How it flies the way down it's on, or that the round it's on leads to; which way that is; and where its ribbons are from: {@link #flies}. */
    private static final EntityDataAccessor<Integer> FLOWN = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> OWNER = SynchedEntityData.defineId(FledgeBird.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);

    /** Whose record it shows, on the server. A body that shows none goes at once. */
    @Nullable UUID owner, bird;
    /** Where it belongs when it has nothing else to do. */
    private Loft.Seat seat = new Loft.Seat(Vec3.ZERO, 0);

    /** How often it has been caught, which decides how it comes down next. */
    int shown;
    /** It has grown up, and hasn't been seen to yet: it still looks like a chick. */
    private boolean young;
    /** Where it last sat, which it goes back to until it has seen that the perch has been swung. */
    private Loft.@Nullable Seat knows;

    /** One thing it does: standing still, or going somewhere. The yaw is how it faces at the end of it. */
    private record Leg(Act act, int ticks, @Nullable Path path, float yaw, List<Beat> beats, @Nullable Aim aim, @Nullable Runnable then) {
        Leg(Act act, int ticks, @Nullable Path path, float yaw) {
            this(act, ticks, path, yaw, null);
        }

        Leg(Act act, int ticks, @Nullable Path path, float yaw, @Nullable Runnable then) {
            this(act, ticks, path, yaw, List.of(), null, then);
        }
    }

    private final Deque<Leg> legs = new ArrayDeque<>();
    private @Nullable Leg leg;
    private int into;
    /** It set off from sitting. */
    private boolean tookOff;
    /** The way it's on, here or on a screen, and how far out of it a fist has led it. */
    private @Nullable Course course;
    private Vec3 lead = Vec3.ZERO;

    // On a screen: ticks along the way, what's left of a jump to ease over, and how long to wait for word of a catch.
    private double along;
    private Vec3 ease = Vec3.ZERO;
    private int waits;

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
        entityData.set(STAGE, (young ? Stage.CHICK : bird.stage).ordinal());
        entityData.set(MARKS, bird.marks.packed());
        entityData.set(STRAY, bird.stray);
        setCustomName(bird.name == null ? null : net.minecraft.network.chat.Component.literal(bird.name));
    }

    // ---- What everyone can see ----

    public Act act() {
        Beat b = beat();
        return b != null ? b.act() : Named.at(Act.values(), entityData.get(ACT));
    }

    /** On a screen, what it's doing on a way that has more than one thing in it. */
    private @Nullable Beat beat() {
        return course != null && level().isClientSide() ? course.beat(along) : null;
    }

    /** The game time it began what it's doing. */
    public long actStart() {
        Beat b = beat();
        return b != null ? course.start() + b.tick() : entityData.get(ACT_START);
    }

    /** Whose fist it's coming down to, or null. */
    public @Nullable Aim aim() {
        return course == null ? null : course.aim();
    }

    /** Whether it's on a way down that begins high over somebody, and hasn't opened its wings yet. */
    public boolean fromOverhead() {
        Aim a = aim();
        return a != null && a.catchable() && along < a.opens() && Ways.overhead(a.how());
    }

    /** Which approach this is, to tell the server: the game time it began. And how far into it this screen shows it. */
    public long approach() {
        return course == null ? 0 : course.start();
    }

    public int seen() {
        return (int) along;
    }

    /** What it's looking at, or null. */
    public @Nullable Entity eyes() {
        int id = entityData.get(EYES);
        return id == 0 ? null : level().getEntity(id);
    }

    /** What it does looks like something that can be left for a fist. Whether it can is for the server to say. */
    private boolean seemsFree() {
        return act().resting() || switch (act()) {
            case SHUFFLE, PREEN, HOP, LAND, ROUND, FLY_IN -> true;
            default -> false;
        };
    }

    /** Whether a fist held up here calls it: it isn't at anything that matters, not too far off, and somewhere in front of them. */
    public boolean calledBy(Player player) {
        if (stage() != Stage.FLIER || !seemsFree() || player.distanceTo(this) > Numbers.CALL_BLOCKS) return false;
        return player.getLookAngle().dot(getEyePosition().subtract(player.getEyePosition()).normalize()) > IN_FRONT;
    }

    private static final double IN_FRONT = 0.5;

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
        builder.define(COURSE, Optional.empty());
        builder.define(EYES, 0);
        builder.define(FLOWN, 0);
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
        seat = knows = at;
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
        Path path = in((ServerLevel) level(), start, first.at());
        int ticks = flight(start, first.at());
        put(start, 0);
        legs.add(new Leg(Act.FLY_IN, ticks, path, first.yaw(), nest == null ? () -> lands(to) : null));
        if (nest != null) legs.add(new Leg(Act.LAY, Numbers.LAY_TICKS, null, nest.yaw()));
        next();
        face(path.at(0.01).subtract(start), true);
        setOldPosAndRot();
        return ticks;
    }

    /** The first of the curves in that goes through nothing: bowed to either side, and then from higher and higher. */
    private Path in(ServerLevel level, Vec3 start, Vec3 end) {
        for (double up : ARCS) for (int side = 1; side >= -1; side -= 2) {
            Path path = curve(start, end, side, up);
            if (clear(level, path)) return path;
        }
        return curve(start, end, 1, 0);
    }

    private static final double[] ARCS = {0, 6, 14};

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
        List<Leg> there = to(nest);
        legs.addAll(there);
        legs.add(new Leg(Act.LAY, Numbers.LAY_TICKS, null, nest.yaw()));
        next();
        return there.stream().mapToInt(Leg::ticks).sum();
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

    // ---- To a back and off it ----

    /** Over the shoulder, on the way out of the basket and into it: this far up and to the side. */
    private static final double SHOULDER_UP = 0.75, SHOULDER_OUT = 0.35;
    private static final int LEAVES = 10, LEAST_BOARDING = 22;
    /** Beating hard and hardly rising, before it's away. */
    private static final int HEAVY = 20;
    private static final double HEAVY_RISE = 0.5;
    /** It's on its way to its owner's back, and hasn't got there. */
    private boolean boards;

    boolean boards() {
        return boards;
    }

    /** It's on its way up and out of the world. */
    boolean leaves() {
        return leaves;
    }

    private boolean leaves;

    /** Down from overhead to pass low over a place, and up again out of sight. */
    void lookIn(ServerLevel level, Vec3 start, Vec3 over) {
        Vec3 low = over.add(0, 2.4, 0), on = low.subtract(start).multiply(1, 0, 1).normalize();
        List<Vec3> way = List.of(start, low.add(on.scale(-5)).add(0, 3, 0), low, low.add(on.scale(5)).add(0, 3, 0), low.add(on.scale(11)).add(0, start.y - low.y, 0));
        put(start, 0);
        leaves = true;
        legs.add(new Leg(Act.FLY_IN, (int) (Ways.length(way) / COMES), Ways.through(way, 1, 1), 0, this::discard));
        next();
        face(on, false);
        setOldPosAndRot();
    }

    /** Off its perch, or off a fist, and into the basket on its owner's back, wherever they go meanwhile. */
    void board(ServerPlayer p, Runnable there) {
        homeward = false;
        Vec3 here = position(), basket = Fist.basket(p);
        List<Vec3> way = List.of(here, here.lerp(basket, 0.3).add(0, 0.9, 0), basket.add(here.subtract(basket).multiply(1, 0, 1).normalize().scale(0.5)).add(0, SHOULDER_UP, 0), basket);
        int ticks = Math.max(LEAST_BOARDING, (int) (Ways.length(way) / FLIES));
        boolean sitting = !act().flies();
        stop();
        boards = true;
        legs.add(new Leg(Act.BOARD, ticks, Ways.through(way, sitting ? SETS_OFF : 1, 0.35), p.getYRot(), List.of(), new Aim(p.getUUID(), basket, ticks, ticks, Manoeuvre.STOOP, false), () -> {
            boards = false;
            there.run();
            discard();
        }));
        next();
        tookOff = sitting;
        Sounds.wings(this);
    }

    private static Vec3 shoulder(ServerPlayer p) {
        Vec3 ahead = Vec3.directionFromRotation(0, p.yBodyRot);
        return Fist.basket(p).add(new Vec3(ahead.z, 0, -ahead.x).scale(SHOULDER_OUT)).add(0, SHOULDER_UP, 0);
    }

    /** Out of the basket over their shoulder, and to its seat. */
    void goHome(ServerPlayer from, Loft.Seat to) {
        Vec3 basket = Fist.basket(from), over = shoulder(from);
        put(basket, from.getYRot());
        seat = to;
        legs.add(new Leg(Act.LEAVE, LEAVES, t -> basket.lerp(over, 1 - (1 - t) * (1 - t)), from.getYRot(), this::home));
        next();
        Sounds.wings(this);
    }

    /** Out of the basket to their fist, and from there it climbs away. */
    void leave(ServerLevel level, ServerPlayer from) {
        Vec3 basket = Fist.basket(from), over = shoulder(from), fist = Fist.of(from, 0);
        // With their nose to a wall there's no room for a fist.
        boolean room = open(level, from.getEyePosition(), fist);
        Vec3 to = room ? fist : over;
        stop();
        leaves = true;
        put(basket, from.getYRot());
        legs.add(new Leg(Act.LEAVE, LEAVES, Ways.through(List.of(basket, over, to), 1, 0.4), from.getYRot(), List.of(), room ? new Aim(from.getUUID(), to, LEAVES, LEAVES, Manoeuvre.STOOP, false) : null, () -> climb(level, position(), from.getYRot(), room ? from : null)));
        next();
        Play.raise(from, LEAVES + HEAVY);
    }

    /** Three heavy flaps, and it climbs, the way somebody faces, or goes along the most open way if there's a roof. Then it's gone. */
    void climb(ServerLevel level, Vec3 start, float yaw) {
        climb(level, start, yaw, null);
    }

    /** @param fist whose fist it's on, if it is on one: as long as it beats there it goes where that goes, and from there up */
    private void climb(ServerLevel level, Vec3 start, float yaw, @Nullable Player fist) {
        // The spiral's first step is along its angle.
        double turned = Math.toRadians(yaw + 90);
        int all = HEAVY + Numbers.CLIMB_TICKS;
        Vec3 up = start.add(0, HEAVY_RISE, 0);
        Path path = t -> {
            double tick = t * all - HEAVY, angle = turned + tick * CLIMB_TURN, out = tick * CLIMB_WIDEN;
            if (tick < 0) return start.add(0, HEAVY_RISE * Math.pow(1 + tick / HEAVY, 2), 0);
            return up.add(Math.cos(angle) * out, tick * CLIMB_RISE, Math.sin(angle) * out);
        };
        int ticks = all;
        stop();
        leaves = true;
        if (!clear(level, path)) {
            Vec3 end = outFrom(level, start, turned);
            path = t -> start.lerp(end, t);
            ticks = Math.max(HOP_TICKS, (int) (start.distanceTo(end) / OUT_SPEED));
        }
        put(start, yaw);
        begin(Act.SIT, level().getGameTime());
        // For opens it has 0: there's nothing to press for.
        Aim on = fist == null ? null : new Aim(fist.getUUID(), start, 0, Math.min(HEAVY, ticks), Manoeuvre.STOOP, false);
        legs.add(new Leg(Act.CLIMB, ticks, path, yaw, List.of(), on, null));
        next();
        tookOff = false;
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
    boolean clear(ServerLevel level, Path path) {
        return clear(level, path, LOOKED_AT);
    }

    /** The same for a way down: a long one winds more, and is looked at more closely. */
    boolean clear(ServerLevel level, Ways.Approach a, int until) {
        return clear(level, t -> a.at(t * until), Math.max(LOOKED_AT, until / 3));
    }

    private boolean clear(ServerLevel level, Path path, int looks) {
        for (int i = 0; i < looks - LANDING; i++) {
            var hit = level.clip(new ClipContext(path.at((double) i / looks), path.at((i + 0.9) / looks), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() != HitResult.Type.MISS) {
                if (saysWhatBlocks) com.mojang.logging.LogUtils.getLogger().info("garden_fledge: a way is blocked by {} at {}, {} blocks from home", level.getBlockState(hit.getBlockPos()), hit.getBlockPos(), seat == null ? "?" : String.format("%.1f", seat.at().distanceTo(hit.getLocation())));
                return false;
            }
        }
        return true;
    }

    /** Set by the tests, so that a run that fails for want of room says what stood in the way. */
    static boolean saysWhatBlocks;

    // ---- Flying about, for {@link Play} and {@link Life} ----

    /** Drops whatever it was doing. */
    private void stop() {
        legs.clear();
        leg = null;
        // Called away on its way to lay, it does that afterwards.
        if (layBegins != null) lays = layBegins;
        layBegins = null;
        pastime = boards = leaves = arriving = circles = false;
        flown = null;
        target = null;
        entityData.set(FLOWN, 0);
        look(null);
    }

    /** What it's at is only for its own sake, and can be left at any moment. */
    private boolean pastime;

    /** It has nothing on at all. */
    boolean idle() {
        return leg == null || legs.isEmpty() && leg.path == null && (act().resting() || act() == Act.LAND);
    }

    /** It has nothing on that can't be left when somebody asks for it. */
    boolean free() {
        return pastime || idle();
    }

    Vec3 seatAt() {
        return place().at();
    }

    /** The spot it likes, while it's there, or null. */
    private Loft.@Nullable Seat spot;

    Loft.@Nullable Seat spot() {
        return spot;
    }

    void spotAt(Loft.@Nullable Seat at) {
        spot = at;
    }

    private Loft.Seat place() {
        return aside != null && level().getGameTime() < asideUntil ? aside : spot == null ? seat : spot;
    }

    /** Off it goes along a smooth curve through these points, and then something else. */
    void fly(List<Vec3> points, double speed, Runnable then) {
        fly(points, speed, LEAST_ROUND, then);
    }

    /** @param least how long that takes at least */
    private void fly(List<Vec3> points, double speed, int least, Runnable then) {
        stop();
        boolean sitting = !act().flies();
        int ticks = Math.max(least, (int) (Ways.length(points) / (FLIES * speed)));
        legs.add(new Leg(Act.ROUND, ticks, Ways.through(points, sitting ? SETS_OFF : 1, 1), getYRot(), then));
        next();
        Sounds.wings(this);
    }

    /** Comes down to somebody's fist. If nobody catches it, it goes by, and then something else. */
    void dive(Ways.Approach a, Aim aim, Runnable then) {
        stop();
        List<Beat> beats = new ArrayList<>();
        beats.addAll(a.beats());
        if (aim.catchable()) beats.add(new Beat(a.opens(), Act.FLARE));
        beats.add(new Beat(a.closes(), Act.LATE_MISS));
        legs.add(new Leg(a.beats().getFirst().act(), a.ticks(), a.path(), getYRot(), beats, aim, then));
        next();
    }

    /** It's on somebody's fist, or it has been caught and its feet haven't touched yet. */
    boolean wantsFist() {
        return leg != null && (leg.act == Act.ON_FIST || !legs.isEmpty() && legs.peek().act == Act.ON_FIST);
    }

    /** Whether nothing solid is between two places. */
    boolean open(ServerLevel level, Vec3 from, Vec3 to) {
        return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
    }

    /** Ticks into what it's doing. */
    int into() {
        return into;
    }

    /** Caught: its feet come down on the fist as the window would have shut. Gives how many ticks that is. */
    int caught(ServerPlayer by, int stays, Runnable then) {
        homeward = false;
        Aim aim = course.aim();
        long flared = course.start() + aim.opens();
        int left = Math.max(2, aim.closes() - into);
        Vec3 from = position(), to = Fist.of(by);
        stop();
        legs.add(new Leg(Act.FLARE, left, t -> from.lerp(to, 1 - (1 - t) * (1 - t)), getYRot(), List.of(), new Aim(aim.who(), to, 0, left, aim.how(), true), () -> Sounds.caught(this)));
        legs.add(new Leg(Act.ON_FIST, stays, null, getYRot(), then));
        next();
        // It's still the same flare.
        begin(Act.FLARE, flared);
        return left;
    }

    /** Pressed too early: it stops in the air, comes down at their feet, turns its back, looks round once, and goes home. */
    void tooEarly(ServerPlayer by) {
        homeward = false;
        Vec3 here = position(), was = here.subtract(xOld, yOld, zOld), slid = here.add(was.scale(HANG_TICKS * 0.35));
        Vec3 side = here.subtract(by.position()).multiply(1, 0, 1);
        side = side.lengthSqr() < 0.01 ? by.getLookAngle().multiply(1, 0, 1).normalize() : side.normalize();
        Vec3 feet = ground((ServerLevel) level(), by.position().add(side.scale(AT_FEET)));
        float to = (float) Math.toDegrees(Math.atan2(side.x, -side.z));
        int falls = Math.max(LEAST_FALL, (int) (slid.distanceTo(feet) / FALLS)), all = Numbers.HANG_TICKS + falls;
        stop();
        legs.add(new Leg(Act.FLARE, all, t -> {
            double tick = t * all;
            if (tick < Numbers.HANG_TICKS) return here.lerp(slid, 1 - Math.pow(1 - tick / Numbers.HANG_TICKS, 2));
            double s = (tick - Numbers.HANG_TICKS) / falls;
            // Along quickly, and down faster and faster.
            Vec3 along = slid.lerp(feet, 1 - (1 - s) * (1 - s));
            return new Vec3(along.x, Mth.lerp(s * s, slid.y, feet.y), along.z);
        }, to));
        legs.add(new Leg(Act.EARLY_MISS, Numbers.EARLY_MISS_TICKS, null, to + 180));
        next();
        Sounds.wings(this);
    }

    private static final int HANG_TICKS = Numbers.HANG_TICKS;

    /** Goes home by itself, from wherever it is. */
    void home() {
        stop();
        if (toLay()) return;
        knowsWay();
        pastime = true;
    }

    /** Once round all the perches, and home. */
    void round(Loft loft) {
        List<Vec3> way = new ArrayList<>(List.of(position()));
        Vec3 up = position().add(Vec3.directionFromRotation(0, getYRot()).scale(0.8)).add(0, 1.4, 0);
        if (open((ServerLevel) level(), position().add(0, 0.6, 0), up)) way.add(up);
        way.addAll(loft.round((ServerLevel) level(), this, way.getLast(), MOST_POINTS));
        if (way.size() <= 2) return;
        fly(way, 1, this::home);
        pastime = true;
    }

    private static final int MOST_POINTS = 12;

    /** The way down itself, the last of which brings its feet onto the perch. */
    private Leg onto(Loft.Seat to, Ways.Approach how, Runnable done) {
        int all = how.closes();
        Vec3 near = how.at(all);
        Path path = t -> {
            double tick = t * all, last = Math.max(0, (tick - how.opens()) / (all - how.opens()));
            return how.at(tick).add(to.at().subtract(near).scale(last));
        };
        List<Beat> beats = new ArrayList<>(how.beats());
        beats.add(new Beat(how.opens(), Act.FLARE));
        return new Leg(beats.getFirst().act(), all, path, to.yaw(), beats, null, () -> {
            lands(to);
            done.run();
        });
    }

    // ---- Coming home with something to show ----

    /** The egg it has yet to be seen to lay, and what to do as it begins to. */
    private @Nullable Runnable lays;
    private Loft.@Nullable Seat layAt;
    /** It's on its way in from far out. */
    private boolean arriving;

    boolean arriving() {
        return arriving;
    }

    /** It still has an egg to be seen to lay. */
    boolean willLay() {
        return lays != null || layBegins != null;
    }

    /** It will lay there as soon as it's done with what it's at. {@code begins} is told when it does. */
    void willLay(Loft.Seat nest, Runnable begins) {
        layAt = nest;
        lays = begins;
    }

    /** If it has an egg to lay it goes and does. */
    private boolean toLay() {
        if (lays == null || othersFirst()) return false;
        Runnable begins = lays;
        lays = null;
        legs.addAll(to(layAt));
        legs.add(new Leg(Act.LAY, Numbers.LAY_TICKS, null, layAt.yaw()));
        // The last of the way there ends as the laying begins.
        layBegins = begins;
        next();
        return true;
    }

    /** The chicks that saw it come home try that first, and those that are to grow up do. */
    private boolean othersFirst() {
        Player p = level().getPlayerByUUID(owner);
        return p != null && Lofts.bodies(owner).stream().anyMatch(b -> b != this && (b.act() == Act.COPY_TOPPLE || b.young && b.inSight(p)));
    }

    private @Nullable Runnable layBegins;

    /** Blocks a tick, coming in from far out. */
    private static final double COMES = 0.5;

    /** A chick has seen something done. It does it badly, onto its rump, and then well: up, over, and down on both feet. */
    void copy(Manoeuvre m) {
        stop();
        legs.add(new Leg(Act.COPY_TOPPLE, Numbers.TOPPLE_TICKS, null, getYRot()));
        legs.add(tries(m));
        next();
        pastime = true;
    }

    /** As a small hop goes, it's that way of coming down: straight up and down, low and long, with a stop in it, or from side to side. */
    private Leg tries(Manoeuvre m) {
        Vec3 here = position(), side = Vec3.directionFromRotation(0, getYRot()), left = new Vec3(side.z, 0, -side.x);
        double up = switch (m) {
            case SKIM, HUSH, CORRIDOR -> 0.35;
            case DROP, STALL, ASHFALL, SECOND_LIFE, VERDICT -> 1.4;
            default -> 0.9;
        };
        double out = up > 1 ? 0 : up < 0.5 ? 1.2 : 0.7;
        double aside = switch (m) {
            case SQUALL, SPIRAL, SHOOTING_STAR, MIRROR, CORRIDOR -> 0.45;
            default -> 0;
        };
        boolean twice = m == Manoeuvre.TIDE || m == Manoeuvre.FALSE_START || m == Manoeuvre.LANDFALL, slow = m == Manoeuvre.ASHFALL || m == Manoeuvre.HOMECOMING || m == Manoeuvre.HUSH;
        Vec3 there = open((ServerLevel) level(), here.add(0, 0.4, 0), here.add(side.scale(out + 0.4)).add(0, 0.4, 0)) ? side.scale(out) : Vec3.ZERO;
        return new Leg(Act.HOP, twice || slow ? COPIES * 3 / 2 : COPIES, t -> {
            double high = m == Manoeuvre.HANG || m == Manoeuvre.STALL ? Math.min(1, Math.sin(Math.PI * t) * 1.7) : twice ? Math.abs(Math.sin(Math.PI * 2 * t)) : Math.sin(Math.PI * t);
            return here.add(there.scale(Math.sin(Math.PI * t))).add(left.scale(aside * Math.sin(Mth.TWO_PI * t))).add(0, up * high, 0);
        }, getYRot(), () -> Sounds.chirp(this));
    }

    private static final int COPIES = 16;

    // ---- Of its own accord, while its owner is about: {@link Life} ----

    /** Begins something that can be left at any moment, after a little while, so that no two are in step. */
    private void pastime(int wait, List<Leg> does) {
        stop();
        legs.add(new Leg(Act.SIT, Math.max(1, wait), null, getYRot()));
        legs.addAll(does);
        next();
        pastime = true;
    }

    private static final double SIDESTEP = 3 / 16.0;
    private static final int STEP_TICKS = 8;

    /** A step along its perch and, after a look round, back. */
    void shuffles(int wait, boolean left, int stays) {
        Vec3 here = position(), there = here.add(Vec3.directionFromRotation(0, getYRot() + (left ? -90 : 90)).scale(SIDESTEP));
        pastime(wait, List.of(new Leg(Act.SHUFFLE, STEP_TICKS, t -> here.lerp(there, smooth(t)), getYRot()), new Leg(Act.SIT, stays, null, getYRot()),
                new Leg(Act.SHUFFLE, STEP_TICKS, t -> there.lerp(here, smooth(t)), getYRot())));
    }

    void stretches(int wait) {
        pastime(wait, List.of(new Leg(Act.STRETCH, Numbers.STRETCH_TICKS, null, getYRot())));
    }

    /** Sees to its feathers. */
    void preens(int wait, int ticks) {
        pastime(wait, List.of(new Leg(Act.PREEN, ticks, null, getYRot())));
    }

    /** The shard chick looks at the world for a while as it did when it first saw it. */
    void glares(int wait) {
        pastime(wait, List.of(new Leg(Act.GLARE, GLARE_TICKS, null, getYRot())));
    }

    private static final int GLARE_TICKS = 36;

    /** Tries what it was shown, by itself: well by now, if not always. */
    void practises(int wait, Manoeuvre m, boolean falls) {
        List<Leg> does = new ArrayList<>();
        if (falls) does.add(new Leg(Act.COPY_TOPPLE, Numbers.TOPPLE_TICKS, null, getYRot()));
        does.add(tries(m));
        pastime(wait, does);
    }

    /** Down beside another, and both see to each other's feathers. Gives how long it is until it has landed. */
    int visits(int wait, Loft.Seat beside, int stays, Entity other) {
        List<Leg> there = to(beside);
        pastime(wait, there);
        int far = wait + there.stream().mapToInt(Leg::ticks).sum() + Numbers.LAND_TICKS;
        legs.add(new Leg(Act.SIT, 8, null, beside.yaw(), () -> look(other)));
        legs.add(new Leg(Act.PREEN, stays, null, beside.yaw(), this::homeInTurn));
        return far;
    }

    /** Hops to a place on the ground, and stays there until it thinks of something else. If it's after somebody, it hops twice under them and looks up. False if there's no way there. */
    boolean hopsOver(int wait, Loft.Seat to, @Nullable Entity after) {
        // Somebody who will pass there may come after it.
        for (FledgeBird b : Lofts.bodies(owner)) if (b != this) for (Vec3 at : b.bound()) if (at.subtract(to.at()).horizontalDistance() < Hops.APART) return false;
        List<Leg> way = hops(to);
        if (way.isEmpty()) return false;
        spot = to;
        pastime(wait, way);
        if (after == null) return true;
        legs.add(new Leg(Act.HOP, 2 * hopTicks(), null, to.yaw(), () -> look(after)));
        legs.add(new Leg(Act.SIT, 70, null, to.yaw(), () -> look(null)));
        return true;
    }

    /** Looks at something, for as long as it does what it's doing now. */
    void look(@Nullable Entity at) {
        entityData.set(EYES, at == null ? 0 : at.getId());
    }

    /** Turned by hops, as near to facing something as it can sit, or null for the way it sits. */
    private @Nullable Entity watched;

    /** Something is going on over there, and it watches; or that's over. */
    void watch(@Nullable Entity at) {
        if (at == watched) return;
        watched = at;
        look(at);
    }

    /** The way it faces where it sits: as the seat has it, or toward what it watches, by eighths of a turn. */
    private float faces(Loft.Seat at) {
        if (watched == null || watched.isRemoved()) return at.yaw();
        Vec3 way = watched.position().subtract(position());
        if (way.horizontalDistanceSqr() < 0.01) return at.yaw();
        float off = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-way.x, way.z)) - at.yaw());
        return at.yaw() + Math.round(off / HOP_TURN) * HOP_TURN;
    }

    /** No bird has room, and an egg waits for one: it looks at the sky, for as long as that's so. */
    void looksOut(boolean on) {
        if (on == (act() == Act.LOOK_OUT) || !idle() || on && act() != Act.SIT) return;
        begin(on ? Act.LOOK_OUT : Act.SIT, level().getGameTime());
    }

    // ---- A chick and a fist ----

    private static final int UP_TICKS = 8, DOWN_TICKS = 6;
    /** How far in front of somebody a chick stands to try, how far out and how low the fist is held at most, and how far under it a beak holds on. */
    private static final double STANDS_OFF = 2.3, REACHES = 1.7, ASIDE = 0.25, LOW = 0.95, BEAK = 0.72;
    /** The tick of FAIL_HOP at which it's on its rump. */
    private static final int RUMP = 21;

    /** Its owner's fist is out: the first try falls short, the second gets hold with its beak, and the rest land. {@code grows} if this one makes a flier of it. */
    void hopTo(ServerPlayer p, int tries, boolean grows) {
        stop();
        young = grows;
        ServerLevel level = (ServerLevel) level();
        // In front of them, a little to the side of the fist, where they see all of it; or on its own side if there's no room there.
        Vec3 ahead = Vec3.directionFromRotation(0, p.getYRot()), side = ahead.add(ahead.yRot(-Mth.HALF_PI).scale(ASIDE)).normalize();
        if (!open(level, p.position().add(0, 0.4, 0), p.position().add(side.scale(STANDS_OFF + 0.3)).add(0, 0.4, 0))) {
            Vec3 its = position().subtract(p.position()).multiply(1, 0, 1);
            if (its.lengthSqr() > 0.01) side = its.normalize();
        }
        Vec3 from = ground(level, p.position().add(side.scale(STANDS_OFF)));
        float to = (float) Math.toDegrees(Math.atan2(side.x, -side.z));
        Vec3 fist = new Vec3(p.getX() + side.x * REACHES, Math.min(Fist.of(p).y, p.getY() + LOW), p.getZ() + side.z * REACHES);
        double far = position().distanceTo(from);
        if (far > 0.3) {
            Vec3 here = position();
            List<Vec3> way = Hops.way(level, here, from, others(from));
            legs.add(hops(way == null ? List.of(from) : way, to));
        } else legs.add(new Leg(Act.HOP, hopTicks(), null, to));
        int before = legs.peek().ticks;
        if (tries == 0) {
            legs.add(new Leg(Act.FAIL_HOP, Numbers.FAIL_HOP_TICKS, null, to));
            Play.raise(p, before + Numbers.FAIL_HOP_TICKS);
        } else if (tries < Life.FAILS) {
            Vec3 hangs = fist.add(0, -BEAK, 0), rump = from;
            legs.add(new Leg(Act.DANGLE, UP_TICKS, t -> from.lerp(hangs, t).add(0, Math.sin(Math.PI * t) * 0.15, 0), to));
            legs.add(new Leg(Act.DANGLE, Numbers.DANGLE_TICKS, null, to));
            legs.add(new Leg(Act.DANGLE, DOWN_TICKS, t -> hangs.lerp(rump, t * t), to));
            legs.add(new Leg(Act.FAIL_HOP, Numbers.FAIL_HOP_TICKS - RUMP, null, to));
            Play.raise(p, before + UP_TICKS + Numbers.DANGLE_TICKS + DOWN_TICKS);
        } else {
            legs.add(new Leg(Act.HOP, UP_TICKS, t -> from.lerp(Fist.of(p), t).add(0, Math.sin(Math.PI * t) * 0.35, 0), to, () -> {
                Play.hold(p, this, 0);
                Sounds.chirp(this);
            }));
            legs.add(new Leg(Act.ON_FIST, Numbers.CHICK_ON_FIST_TICKS, null, to, () -> {
                if (grows) {
                    grow(0);
                    return;
                }
                Vec3 off = position();
                legs.add(new Leg(Act.HOP, UP_TICKS, t -> off.lerp(from, t).add(0, Math.sin(Math.PI * t) * 0.3, 0), to));
            }));
            Play.raise(p, before + UP_TICKS + 2);
        }
        next();
    }

    /** It has been seen as a flier, however that came about. */
    void isGrown(Bird bird) {
        young = false;
        show(bird);
    }

    /** It's a flier on record: it is to look like a chick until its owner is near enough to see it change. */
    void growsUp() {
        young = true;
    }

    /** Up it goes as a chick, and in a puff of its own down it's a flier, flies once round, and lands on its perch. */
    void grow(int wait) {
        stop();
        Vec3 here = position();
        if (wait > 0) legs.add(new Leg(Act.SIT, wait, null, getYRot()));
        legs.add(new Leg(Act.HOP, UP_TICKS, t -> here.add(0, 1.1 * Math.sin(Math.PI / 2 * t), 0), getYRot(), () -> {
            grown((ServerLevel) level());
            List<Vec3> way = new ArrayList<>(List.of(position()));
            Player p = level().getPlayerByUUID(owner);
            Vec3 middle = p == null ? here : p.position().add(here).scale(0.5);
            double first = Math.atan2(here.z - middle.z, here.x - middle.x);
            for (double ring : new double[] {GROWN_RING, 1.6, 0.8}) {
                if (way.size() > 2) break;
                way = new ArrayList<>(List.of(position()));
                for (int i = 1; i <= RINGED; i++) {
                    double angle = first + Mth.TWO_PI * i / RINGED;
                    Vec3 next = new Vec3(middle.x + Math.cos(angle) * ring, here.y + (ring < GROWN_RING ? 1.5 : 2.6), middle.z + Math.sin(angle) * ring);
                    if (open((ServerLevel) level(), way.getLast(), next)) way.add(next);
                }
            }
            if (way.size() > 1) fly(way, 0.9, this::home);
        }));
        next();
        if (wait > 0) return;
        Sounds.chirp(this);
    }

    private static final int RINGED = 5;
    private static final double GROWN_RING = 3;

    private void grown(ServerLevel level) {
        young = false;
        entityData.set(STAGE, Stage.FLIER.ordinal());
        // From here on it has a flier's place.
        Lofts lofts = Lofts.of(level.getServer());
        Loft loft = lofts.get(owner);
        Bird record = loft == null ? null : loft.bird(bird);
        if (record != null) {
            lofts.seenGrown(loft, record, this);
            if (loft.home != null && loft.home.dimension() == level.dimension()) seat = loft.seat(level, record);
        }
        int colour = stray() ? Down.STRAY_COLOUR : down().body;
        Vec3 at = position().add(0, 0.4, 0);
        level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(colour, 1.4f), at.x, at.y, at.z, 26, 0.28, 0.25, 0.28, 0.02);
        level.sendParticles(new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM, net.minecraft.world.item.Items.FEATHER), at.x, at.y, at.z, 8, 0.2, 0.2, 0.2, 0.05);
        Sounds.grown(this);
    }

    // ---- Showing what an egg will keep ----

    /** Its egg has been turned: it comes over to the roof of the box and lifts the part that's up, and then the other that the egg keeps, if there is one. */
    void lifts(Loft.Seat roof, int kept, int also) {
        boolean there = position().distanceTo(roof.at()) < THERE;
        stop();
        if (!there) legs.addAll(to(roof));
        for (int face : new int[] {kept, also}) if (face >= 0) legs.add(new Leg(SHOWS[face], SHOW_TICKS[face], null, roof.yaw()));
        legs.add(new Leg(Act.SIT, LIFTED, null, roof.yaw()));
        next();
    }

    private static final Act[] SHOWS = {Act.SHOW_CROWN, Act.SHOW_DOWN, Act.SHOW_WINGS, Act.SHOW_TAIL};
    private static final int[] SHOW_TICKS = {24, 24, 30, 28};
    /** It stays on the box a little, for the next turn. */
    private static final int LIFTED = 60;

    void bob() {
        stop();
        legs.add(new Leg(Act.BOB, Numbers.BOB_TICKS, null, getYRot()));
        next();
        pastime = true;
    }

    /** The ground at about somebody's feet. */
    static Vec3 ground(ServerLevel level, Vec3 at) {
        var hit = level.clip(new ClipContext(at.add(0, 1.2, 0), at.add(0, -4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS ? at : hit.getLocation();
    }

    // ---- Doing it ----

    private void next() {
        leg = legs.poll();
        into = 0;
        if (leg == null) {
            on(null);
            return;
        }
        long now = level().getGameTime();
        tookOff = leg.act == Act.ROUND && !act().flies() && act() != Act.FLARE;
        on(leg.path == null ? null : Course.of(now, leg.ticks, leg.path, leg.beats, leg.aim));
        begin(leg.beats.isEmpty() ? leg.act : leg.beats.getFirst().act(), now);
        if (leg.act == Act.LAY && layBegins != null) {
            Runnable begins = layBegins;
            layBegins = null;
            begins.run();
        }
    }

    private void on(@Nullable Course now) {
        course = now;
        lead = Vec3.ZERO;
        entityData.set(COURSE, Optional.ofNullable(now));
    }

    @Override
    public void tick() {
        super.tick();
        if (isRemoved()) return;
        if (!(level() instanceof ServerLevel level)) {
            follow();
            return;
        }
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
        for (Beat b : leg.beats) if (b.tick() == into) begin(b.act(), level.getGameTime());
        noises();
        if (into < leg.ticks) {
            if (leg.path != null) go(spot(course, into));
            else if (leg.act == Act.ON_FIST) ride();
            else turns();
            return;
        }
        if (leg.act == Act.CLIMB) {
            discard();
            return;
        }
        if (leg.path != null) setPos(spot(course, leg.ticks));
        if (!leg.act.flies() && !Float.isNaN(leg.yaw)) turn(leg.yaw);
        Leg was = leg;
        leg = null;
        if (was.then != null) was.then.run();
        if (leg == null && !isRemoved()) next();
        if (leg != null || isRemoved()) return;
        pastime = false;
        flown = null;
        target = null;
        entityData.set(FLOWN, 0);
        look(watched);
        begin(Act.SIT, level.getGameTime());
    }

    /** A glint on the new crown, for those who haven't asked for no flashes. */
    private void glint() {
        for (ServerPlayer p : ((ServerLevel) level()).players())
            if (p.distanceToSqr(this) < Numbers.HOME_BLOCKS * Numbers.HOME_BLOCKS && !Lofts.settings(p).gentle())
                ((ServerLevel) level()).sendParticles(p, net.minecraft.core.particles.ParticleTypes.FIREWORK, false, false, getX(), getY() + 0.8, getZ(), 1, 0, 0, 0, 0);
    }

    private static final int BEAT = 9;

    /** What's heard of it. */
    private void noises() {
        switch (act()) {
            case HATCH -> {
                if (into == TAP_1 || into == TAP_2 || into == TAP_3) Sounds.tap(this);
                else if (into == CROWN) {
                    glint();
                    if (marks().order() != null && !stray()) stared();
                }
                if (into < CROWN && into % CLEARS == 1) clears();
                int note = (into - CROWN) / Sounds.NOTE_APART;
                if (into >= CROWN && note < Sounds.NOTES && (into - CROWN) % Sounds.NOTE_APART == 0) Sounds.hatched(this, note);
            }
            case LAY -> {
                if (into == Numbers.LAID_AT) Sounds.laid(this);
            }
            case FLY_IN, CLIMB -> {
                if (into % BEAT == 1 && into < 3 * BEAT) Sounds.wings(this);
            }
            case FLARE -> {
                if (course != null && course.aim() != null && into == course.aim().opens()) Sounds.flare(this);
            }
            default -> {}
        }
    }

    /** On a fist it goes where the fist goes. */
    private void ride() {
        Player p = owner == null ? null : level().getPlayerByUUID(owner);
        if (p != null) setPos(Fist.of(p));
    }

    /** Where it is at a tick of its way. One that's coming to a fist is led over to where the fist is now, until it's there or has gone by. */
    private Vec3 spot(Course c, double tick) {
        Aim a = c.aim();
        if (a == null) return c.at(tick);
        Player p = tick <= a.closes() ? level().getPlayerByUUID(a.who()) : null;
        if (p != null) {
            Vec3 off = (act() == Act.BOARD ? Fist.basket(p) : Fist.of(p)).subtract(a.at());
            if (off.length() > FOLLOWS) off = off.normalize().scale(FOLLOWS);
            lead = lead.lerp(off.scale(a.opens() <= 0 ? 1 : smooth(Math.min(1, tick / a.opens()))), 0.6);
        }
        return c.at(tick).add(lead);
    }

    private static double smooth(double x) {
        return x * x * (3 - 2 * x);
    }

    // ---- On a screen ----

    /** Keeps to the way it was sent, by this screen's own clock. */
    private void follow() {
        Course now = entityData.get(COURSE).orElse(null);
        double should = now == null ? 0 : level().getGameTime() - now.start();
        if (now != course) {
            Vec3 was = position();
            boolean first = tickCount <= 1;
            course = now;
            lead = Vec3.ZERO;
            waits = 0;
            if (now == null) {
                if (told != null && told.distanceTo(was) > THERE) setPos(told);
                return;
            }
            along = Math.max(0, should);
            Vec3 off = was.subtract(spot(now, along));
            ease = first || off.length() > EASES ? Vec3.ZERO : off;
        } else if (now == null) return;
        else {
            along++;
            // The server's clock comes over in jumps. It's caught up with a little at a time.
            if (Math.abs(should - along) > 1.5) along += Math.signum(should - along) * 0.5;
        }
        if (waits > 0 && now.aim() != null && along >= now.aim().closes()) {
            waits--;
            along = now.aim().closes() - 0.01;
        }
        setPos(spot(now, along).add(ease));
        ease = ease.scale(EASED);
    }

    /** Its owner has just pressed in time, on this screen: it isn't seen to go by while word of that goes there and back. */
    public void expectCatch() {
        waits = WAITS;
    }

    /** Where the server last said it was. While it's on a way of its own that isn't used. */
    private @Nullable Vec3 told;

    @Override
    protected InterpolationHandler createInterpolationHandler() {
        InterpolationHandler usual = super.createInterpolationHandler();
        if (!level().isClientSide()) return usual;
        return new InterpolationHandler() {
            @Override
            public @Nullable PositionAndRotation target() {
                return usual.target();
            }

            @Override
            public boolean interpolateTo(@Nullable PositionPath position, float yRot, float xRot, boolean hasRotation) {
                if (position != null) told = position.endPosition();
                if (entityData.get(COURSE).isEmpty() && course == null) return usual.interpolateTo(position, yRot, xRot, hasRotation);
                usual.cancel();
                if (hasRotation) setRot(yRot, xRot);
                return true;
            }

            @Override
            public void interpolate() {
                usual.interpolate();
            }

            @Override
            public void applyPredictedMovement(Vec3 delta) {
                usual.applyPredictedMovement(delta);
            }

            @Override
            public boolean hasActiveInterpolation() {
                return usual.hasActiveInterpolation();
            }

            @Override
            public void cancel() {
                usual.cancel();
            }
        };
    }

    // ---- At home ----

    /** Nothing to do: it goes to its seat if it isn't on it, and otherwise sits. One that got home first sleeps there until its owner comes close, and then shows them a wing. */
    private void rest(ServerLevel level) {
        Loft.Seat place = place();
        // One that's coming home is seen first, and what it brings. Then they grow up one by one.
        if (young && level.getPlayerByUUID(owner) instanceof ServerPlayer p && inSight(p) && Lofts.bodies(owner).stream().noneMatch(b -> b.arriving() || b != this && b.act().flies() && !b.circles)) {
            grow(0);
            return;
        }
        if (toLay()) return;
        if (position().distanceTo(place.at()) > THERE) {
            // No more than two are up at once at home: one that only wants its own place back sits where it is until there's room.
            if (waitsForSky()) return;
            knowsWay();
            return;
        }
        setPos(place.at());
        knows = place;
        float off = Mth.wrapDegrees(faces(place) - getYRot());
        if (Math.abs(off) > 1) {
            // Round it goes, an eighth of a turn to a hop.
            legs.add(new Leg(Act.HOP, HOP_TICKS, null, getYRot() + Mth.clamp(off, -HOP_TURN, HOP_TURN)));
            next();
            pastime = true;
            return;
        }
        if (act() == Act.SLEEP && level.getPlayerByUUID(owner) instanceof ServerPlayer p && p.distanceToSqr(this) <= Numbers.WAKE_BLOCKS * Numbers.WAKE_BLOCKS) {
            legs.add(new Leg(Act.STRETCH, Numbers.STRETCH_TICKS, null, seat.yaw(), () -> seen(level)));
            next();
        }
    }

    /** Sets off for its seat. If the perch was swung while it was out it doesn't know, and makes for where the arm used to be. */
    private void knowsWay() {
        Loft.Seat to = place();
        boolean wrong = knows != null && knows.perch() != null && knows.perch().equals(to.perch()) && position().distanceTo(knows.at()) > THERE;
        if (wrong) to = knows;
        // Onto an arm that isn't there any more it always flies, however near it is, or it would hop up into thin air.
        legs.addAll(to(to, wrong && knows.at().distanceTo(place().at()) > THERE));
        next();
    }

    /** Whether a grown bird that sits or stands somewhere, and has nothing to do but go back to its place, must wait for one of two others to come down first. */
    private boolean waitsForSky() {
        if (stage() != Stage.FLIER || act().flies() || act() == Act.ON_FIST || act() == Act.FLARE || homeward) return false;
        return Lofts.bodies(owner).stream().filter(b -> b != this && b.inTheAir()).count() >= Life.IN_THE_AIR;
    }

    /** It can leave what it's doing to show something. */
    boolean canLift() {
        return stage() == Stage.FLIER && (free() || leg != null && leg.act == Act.SIT || leg != null && List.of(SHOWS).contains(leg.act));
    }

    /** At the end of a flight home. */
    private void lands(Loft.Seat at) {
        Loft.Seat now = place();
        knows = now;
        homeward = false;
        boolean there = at.at().distanceTo(now.at()) <= THERE;
        if (!there && (at.perch() == null || !at.perch().equals(now.perch()))) return;
        // Before whatever it came to do.
        legs.addFirst(new Leg(Act.LAND, Numbers.LAND_TICKS + (flown == null ? 0 : flown.landsLonger()), null, now.yaw()));
        if (!there) legs.addFirst(new Leg(Act.NO_PERCH, Numbers.NO_PERCH_TICKS, noPerch(at.at(), now.at()), now.yaw()));
    }

    /** It stands in the air where the arm was, drops, catches itself, and flutters across. */
    private static Path noPerch(Vec3 was, Vec3 is) {
        Vec3 low = was.add(0, -DROPS, 0);
        return t -> {
            double tick = t * Numbers.NO_PERCH_TICKS;
            if (tick < DROPS_AT) return was;
            if (tick < DROPPED) return was.lerp(low, Math.pow((tick - DROPS_AT) / (DROPPED - DROPS_AT), 2));
            if (tick < ACROSS) return low.add(0, 0.12 * Math.sin((tick - DROPPED) * 0.7), 0);
            double s = smooth((tick - ACROSS) / (Numbers.NO_PERCH_TICKS - ACROSS));
            return low.lerp(is, s).add(0, Math.sin(Math.PI * s) * 0.35, 0);
        };
    }

    private void seen(ServerLevel level) {
        Lofts lofts = Lofts.of(level.getServer());
        Loft loft = lofts.get(owner);
        Bird record = loft == null ? null : loft.bird(bird);
        if (record == null) return;
        record.changedUnseen = false;
        lofts.setDirty();
    }

    /** Brushing past a corner, its middle may be inside a block, where it's dark: then it's as light as it is over that. */
    @Override
    public Vec3 getLightProbePosition(float partial) {
        Vec3 at = super.getLightProbePosition(partial);
        for (int up = 0; up < 3 && level().getBlockState(BlockPos.containing(at)).isSolidRender(); up++) at = at.add(0, 1, 0);
        return at;
    }

    private int hopTicks() {
        return stage() == Stage.CHICK ? CHICK_HOP_TICKS : HOP_TICKS;
    }

    /** Where the others are that it must go round, and not end up in. */
    private List<Vec3> others(Vec3 to) {
        List<Vec3> out = new ArrayList<>();
        for (FledgeBird b : Lofts.bodies(owner)) if (b != this && b.level() == level() && !b.act().flies() && b.act() != Act.ON_FIST) {
            out.add(b.position());
            out.addAll(b.bound());
        }
        return out;
    }

    /** Where it has yet to pass over the ground, and where that ends: two that set off one after the other would else meet on the way. */
    private List<Vec3> bound() {
        List<Vec3> out = new ArrayList<>();
        if (leg != null && leg.act == Act.HOP && leg.path != null) for (int i = into * PASSES / Math.max(1, leg.ticks); i <= PASSES; i++) out.add(leg.path.at((double) i / PASSES));
        for (Leg l : legs) if (l.act == Act.HOP && l.path != null) for (int i = 0; i <= PASSES; i++) out.add(l.path.at((double) i / PASSES));
        return out;
    }

    /** So many places along each stretch. */
    private static final int PASSES = 16;

    /** One hop for each landing: both feet at once, up and over in a bow, and down. */
    private Leg hops(List<Vec3> lands, float yaw) {
        Vec3 from = position();
        int one = hopTicks();
        return new Leg(Act.HOP, lands.size() * one, t -> {
            double tick = t * lands.size() * one;
            int i = Math.min(lands.size() - 1, (int) (tick / one));
            Vec3 a = i == 0 ? from : lands.get(i - 1), b = lands.get(i);
            double s = Mth.clamp((tick - i * one - LEAPS) / (one - LEAPS - LANDED), 0, 1), high = HOP_HIGH + Math.abs(b.y - a.y) * 0.35;
            return a.lerp(b, s).add(0, 4 * s * (1 - s) * high + (b.y > a.y ? (b.y - a.y) * s * (1 - s) : 0), 0);
        }, yaw);
    }

    /** Over the ground to somewhere, turning first. Empty if there's no way. */
    private List<Leg> hops(Loft.Seat to) {
        List<Vec3> way = Hops.way((ServerLevel) level(), position(), to.at(), others(to.at()));
        if (way == null) return List.of();
        List<Leg> out = new ArrayList<>();
        Vec3 first = way.getFirst().subtract(position());
        float yaw = getYRot();
        if (first.horizontalDistanceSqr() > 1.0E-4) {
            float off = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-first.x, first.z)) - yaw);
            for (int n = Math.round(Math.abs(off) / HOP_TURN) - 1; n > 0; n--) {
                yaw += Math.signum(off) * HOP_TURN;
                out.add(new Leg(Act.HOP, hopTicks(), null, yaw));
            }
        }
        // It lands facing the way it came, and turns by itself after that.
        out.add(hops(way, Float.NaN));
        return out;
    }

    /** The way to somewhere near: over the ground if there is one and it isn't far, and for a chick always. A flier flies the rest, and so does one that leaves a fist. */
    private List<Leg> to(Loft.Seat to) {
        return to(to, false);
    }

    private List<Leg> to(Loft.Seat to, boolean flies) {
        Vec3 start = position();
        double far = start.distanceTo(to.at());
        boolean flier = stage() == Stage.FLIER, up = flies || act() == Act.ON_FIST || act().flies();
        if (!up && (!flier || far <= HOPS_FAR)) {
            List<Leg> way = hops(to);
            if (!way.isEmpty()) return way;
        }
        if (flier) {
            Path path = in((ServerLevel) level(), start, to.at());
            return List.of(new Leg(Act.ROUND, Math.max(LEAST_ROUND, (int) (far / FLIES * 1.2)), act().flies() ? path : t -> path.at(sitting(t)), to.yaw(), () -> lands(to)));
        }
        // Nowhere to hop: a chick goes in one long flutter, up over what's between.
        double high = 0.6 + Math.max(0, to.at().y - start.y) * 0.3;
        return List.of(new Leg(Act.HOP, Math.max(2 * hopTicks(), (int) (far / FLUTTERS)), t -> start.lerp(to.at(), t).add(0, Math.sin(Math.PI * t) * high, 0), to.yaw()));
    }

    private static final double FLUTTERS = 0.25;

    /** The same way, but setting off from sitting: slow at first. */
    private static double sitting(double t) {
        return (t < 0.3 ? t * t / 0.6 : t - 0.15) / 0.85;
    }

    private static int flight(Vec3 start, Vec3 end) {
        return Math.max(LEAST_FLIGHT, (int) (start.distanceTo(end) * TICKS_PER_BLOCK));
    }

    /** A curve that bows to one side (1 or -1), perhaps going up on the way, and comes down onto its end from just above. */
    private static Path curve(Vec3 start, Vec3 end, int side, double up) {
        double far = start.distanceTo(end), bow = Math.min(BOW, far * BOW_SHARE) * side, near = Math.min(1, far * NEAR_SHARE / NEAR_OUT);
        Vec3 back = start.subtract(end).multiply(1, 0, 1).normalize();
        Vec3 bowed = start.lerp(end, 1 / 3.0).add(-back.z * bow, up, back.x * bow), over = end.add(back.x * NEAR_OUT * near, NEAR_UP * near + up, back.z * NEAR_OUT * near);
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
        Vec3 way = to.subtract(position());
        Act doing = act();
        if (doing == Act.HOP) {
            if (way.horizontalDistanceSqr() > 1.0E-6) turn(Mth.approachDegrees(getYRot(), (float) Math.toDegrees(Math.atan2(-way.x, way.z)), TURNS));
        }
        // One that's held up by its wings stays as it was, and one that isn't on its way turns to face as it will at the end.
        else if (doing == Act.HOVER) {}
        else if (!doing.flies()) turns();
        else if (!tookOff) face(way, true);
        else if (into > FACES_ON && way.horizontalDistanceSqr() > 1.0E-6) turn(Mth.approachDegrees(getYRot(), (float) Math.toDegrees(Math.atan2(-way.x, way.z)), TURNS));
        setPos(to);
    }

    /** Round to how it will face at the end. Once it's coming to somebody it stays facing them, and one that turned its back turns in the movement itself. */
    private void turns() {
        if (leg.act == Act.HOP && leg.path == null) {
            // Only while its feet are off the ground.
            int one = hopTicks(), at = into % one;
            if (at > LEAPS && at <= one - LANDED) turn(Mth.approachDegrees(getYRot(), leg.yaw, HOP_TURN / (one - LEAPS - LANDED)));
            return;
        }
        boolean keeps = Float.isNaN(leg.yaw) || leg.aim != null || leg.act == Act.EARLY_MISS || leg.act == Act.HATCH || leg.act == Act.NO_PERCH && into < LOOKS_ROUND;
        if (!keeps) turn(Mth.approachDegrees(getYRot(), leg.yaw, TURNS));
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

    /** With an empty hand, somebody calls a perched flier to their fist, and its owner, crouching, takes it along on their back. A name tag names it. Nothing else can be done to it: no lead or bucket. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (named(player, player.getItemInHand(hand))) return InteractionResult.SUCCESS;
        if (hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty() || player.isSpectator()) return InteractionResult.PASS;
        boolean mine = player.getUUID().equals(ownerId()), low = player.isSecondaryUseActive();
        // One that's grown up unseen shows it now.
        if (mine && !low && stage() == Stage.CHICK) {
            if (!(player instanceof ServerPlayer p)) return InteractionResult.CONSUME;
            if (young && free()) grow(0);
            else if (!Life.hop(p, this)) return InteractionResult.PASS;
            return InteractionResult.CONSUME;
        }
        if (stage() != Stage.FLIER || !seemsFree() || low && !mine) return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer p)) return InteractionResult.CONSUME;
        return (low ? Lofts.of(p.level().getServer()).ride(p, bird) : Play.start(p, this)) ? InteractionResult.CONSUME : InteractionResult.PASS;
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

    // ---- What a hatching does to the others ----

    /** Out of the way of a hatching: there until then, and not where it belongs. */
    private Loft.@Nullable Seat aside;
    private long asideUntil;
    /** How often it's looked at who is in the way (ticks), how near the line that is, and how far off they go (blocks). */
    private static final int CLEARS = 10;
    private static final double IN_LINE = 0.75, LEVEL_WITH = 0.95;
    private static final double[] ASIDES = {1.3, -1.3, 1.9, -1.9, 2.6, -2.6};

    /** Whoever sits on the ground between this egg and its owner hops aside. */
    private void clears() {
        if (!(level().getPlayerByUUID(owner) instanceof ServerPlayer p) || p.level() != level()) return;
        Vec3 egg = position(), eyes = p.position();
        Loft loft = Lofts.of(((ServerLevel) level()).getServer()).get(owner);
        if (loft == null || eyes.distanceTo(egg) > Numbers.HOME_BLOCKS) return;
        for (FledgeBird b : Lofts.bodies(owner)) if (b != this && b.level() == level() && b.act() != Act.HATCH) b.standsAside(loft, egg, eyes, ((long) level().getGameTime()) - into + Numbers.HATCH_TICKS);
    }

    /** How far a place is from the line between two others, seen from above; or much, if it isn't about level with them. */
    static double off(Vec3 at, Vec3 egg, Vec3 owner) {
        if (Math.abs(at.y - egg.y) > LEVEL_WITH) return Double.MAX_VALUE;
        return at.subtract(nearest(at, egg, owner)).horizontalDistance();
    }

    private static Vec3 nearest(Vec3 at, Vec3 egg, Vec3 owner) {
        Vec3 line = owner.subtract(egg).multiply(1, 0, 1);
        double long_ = line.lengthSqr(), t = long_ < 1.0E-4 ? 0 : Mth.clamp(at.subtract(egg).multiply(1, 0, 1).dot(line) / long_, 0, 1);
        return egg.add(line.scale(t));
    }

    private void standsAside(Loft loft, Vec3 egg, Vec3 eyes, long until) {
        Vec3 at = place().at();
        if (off(at, egg, eyes) > IN_LINE) {
            // It belongs somewhere else, and goes there.
            if (pastime && !act().flies() && off(position(), egg, eyes) <= IN_LINE) home();
            return;
        }
        Vec3 from = nearest(at, egg, eyes), line = eyes.subtract(egg).multiply(1, 0, 1);
        if (line.lengthSqr() < 1.0E-4 || place().perch() != null) return;
        Vec3 left = new Vec3(line.z, 0, -line.x).normalize();
        double side = at.subtract(from).dot(left) < 0 ? -1 : 1;
        for (double far : ASIDES) {
            Vec3 to = from.add(left.scale(far * side));
            Vec3 on = Hops.stand((ServerLevel) level(), to.x, egg.y, to.z);
            if (on == null || off(on, egg, eyes) <= IN_LINE || loft.nests.stream().anyMatch(n -> n.pos().equals(BlockPos.containing(on)))) continue;
            if (Lofts.bodies(owner).stream().anyMatch(b -> b != this && (b.place().at().distanceTo(on) < Hops.APART || b.position().distanceTo(on) < Hops.APART))) continue;
            aside = new Loft.Seat(on, getYRot());
            asideUntil = until;
            if (pastime) {
                stop();
                if (position().distanceTo(on) > THERE) knowsWay();
                pastime = true;
            }
            return;
        }
    }

    /** So long everybody looks at an order bird as its crown comes, from this near. */
    static final int STARES = 40;
    private static final double STARES_NEAR = 48;

    private void stared() {
        for (FledgeBird b : Lofts.bodies(owner)) if (b != this && b.level() == level() && b.distanceTo(this) <= STARES_NEAR) b.stares(this);
    }

    /** It turns to face something, and holds still. One that's in the air, on a fist or in the middle of a hop only looks. */
    private void stares(FledgeBird at) {
        look(at);
        if (act().flies() || wantsFist() || boards || leaves || act() == Act.HATCH || leg != null && leg.path != null) return;
        boolean slept = act() == Act.SLEEP;
        stop();
        Vec3 way = at.position().subtract(position());
        float yaw = way.horizontalDistanceSqr() < 0.01 ? getYRot() : (float) Math.toDegrees(Math.atan2(-way.x, way.z));
        legs.add(new Leg(Act.SIT, STARES, null, yaw, slept ? () -> seen((ServerLevel) level()) : null));
        next();
        look(at);
    }

    /** What its owner sees: it's near, and before their eyes with nothing between; or so near that they can't miss it. */
    private boolean inSight(Player p) {
        double far = p.distanceTo(this);
        if (far > Numbers.GROWS_BLOCKS || p.level() != level()) return false;
        Vec3 to = getEyePosition().subtract(p.getEyePosition());
        return far <= CANT_MISS || p.getLookAngle().dot(to.normalize()) > IN_FRONT && open((ServerLevel) level(), p.getEyePosition(), getEyePosition());
    }

    private static final double CANT_MISS = 3;

    /** Whether a press at it, by somebody who looks at it, asks anything of it: a chick or a flier that isn't at anything that matters. The rest is for the server to say. */
    public boolean answers() {
        return stage() == Stage.CHICK ? act() != Act.HATCH && act() != Act.ON_FIST : seemsFree();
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

    // ---- How well it flies ----

    /** The grade of what it flies now, or null when it isn't on a way down or about to be. */
    private @Nullable Grade flown;

    /** Tells every screen how it flies the way down it's on, or that it goes on to from here. */
    private void flies(Manoeuvre m, Grade g, Down ribbon) {
        flown = g;
        entityData.set(FLOWN, 1 | g.ordinal() << 1 | m.ordinal() << 3 | ribbon.ordinal() << 11);
    }

    /** What somebody's game has it fly: off along a curve, long enough that there's room in the end of it for a roll, and then something else. */
    void roundBefore(List<Vec3> points, double speed, Manoeuvre m, Grade g, Down ribbon, Runnable then) {
        fly(points, speed, Flair.ROUND_BEFORE, then);
        flies(m, g, ribbon);
    }

    /** {@link #dive} so well. */
    void dive(Ways.Approach a, Aim aim, Grade g, Down ribbon, Runnable then) {
        dive(a, aim, then);
        flies(a.how(), g, ribbon);
    }

    /** {@link #caught}, and it keeps its ribbons until its feet touch. */
    int caught(ServerPlayer by, int stays, Manoeuvre m, Grade g, Down ribbon, Runnable then) {
        int left = caught(by, stays, then);
        flies(m, g, ribbon);
        return left;
    }

    /** On a screen: how it flies what it's flying or landing from, or null. */
    public @Nullable Grade flown() {
        int n = entityData.get(FLOWN);
        return n == 0 ? null : Named.at(Grade.values(), n >> 1 & 3);
    }

    /** Where its ribbons are from. */
    public Down ribbon() {
        return Named.at(Down.values(), entityData.get(FLOWN) >> 11 & 255);
    }

    /** On a screen: what its grade adds to how it's drawn, this far between two ticks. */
    public Flair flair(float partial) {
        Grade g = flown();
        if (g == null || course == null) return Flair.NONE;
        float tick = (float) along + partial;
        int opens = course.opens();
        if (opens > 0) return Flair.at(g, Named.at(Manoeuvre.values(), entityData.get(FLOWN) >> 3 & 255), opens, course.beats(), tick);
        return switch (act()) {
            case ROUND, FLY_IN -> Flair.before(g, tick - course.ticks());
            case FLARE -> Flair.caught(g);
            default -> Flair.NONE;
        };
    }

    // ---- Coming down onto something by itself ----

    private static final double[] ROOMS = {0.8, 0.5};
    private static final int[] FROM_SIDES = {0, 40, -40, 80, -80, 130, -130, 180};
    /** Flying by itself it comes no nearer to somebody than this (blocks). */
    private static final double GIVES_ROOM = 1.5;

    /** A way down onto a seat, the way it does it at a fist, from where there's room, and clear of somebody if it says whom; or null. */
    private Ways.@Nullable Approach onto(Loft.Seat to, Manoeuvre m, int dive, @Nullable Player clearOf) {
        ServerLevel level = (ServerLevel) level();
        for (double share : ROOMS) for (int side : FROM_SIDES) {
            Vec3 from = Vec3.directionFromRotation(0, to.yaw() + side);
            Ways.Approach a = Ways.approach(m, to.at(), from, ground(level, to.at().add(from.scale(3))).y, dive, share);
            if (clear(level, a, a.closes()) && (clearOf == null || !passes(a, clearOf))) return a;
        }
        return null;
    }

    private static boolean passes(Ways.Approach a, Player p) {
        Vec3 middle = p.position().add(0, p.getBbHeight() / 2, 0);
        for (int t = 0; t <= a.closes(); t++) {
            Vec3 off = a.at(t).subtract(middle);
            if (off.horizontalDistance() < GIVES_ROOM && Math.abs(off.y) < p.getBbHeight() / 2 + 1) return true;
        }
        return false;
    }

    /** The same onto its own place, from as near that as there is if there's no room at all. */
    private Ways.Approach ontoPerch(Loft loft, Manoeuvre m) {
        Loft.Seat to = place();
        Ways.Approach how = onto(to, m, Numbers.DIVE_TICKS[0], null);
        return how != null ? how : Ways.approach(m, to.at(), Vec3.directionFromRotation(0, to.yaw()), loft.middle().y, Numbers.DIVE_TICKS[0], 0.5);
    }

    // ---- Practice: {@link Life} ----

    /** What it flies at when it practises, while it does, or null: nobody else comes down there. */
    private Loft.@Nullable Seat target;
    /** This near somebody it stretches a wing before it goes, so that nobody is startled (blocks). */
    private static final double BESIDE = 4;
    /** How long it stands where it came down, and how fast it goes. */
    private static final int STANDS = 12;
    private static final double PRACTISES = 1.15;

    Loft.@Nullable Seat target() {
        return target;
    }

    /** Off its perch, and down onto a roof or the like as it would come to a fist; then home. {@code shown} is once it's down. False if there's no room for that. */
    boolean practises(Loft.Seat at, Manoeuvre m, Grade g, Down ribbon, @Nullable Player near, Runnable shown) {
        Ways.Approach how = onto(at, m, Numbers.DIVE_TICKS[1], near);
        if (how == null) return false;
        boolean own = at.at().distanceTo(place().at()) <= THERE;
        Loft.Seat was = knows;
        gently(near, () -> {
            Vec3 here = position(), up = here.add(Vec3.directionFromRotation(0, getYRot()).scale(0.8)).add(0, 1.3, 0);
            List<Vec3> way = new ArrayList<>(List.of(here));
            if (open((ServerLevel) level(), here.add(0, 0.6, 0), up)) way.add(up);
            Vec3 over = way.getLast().lerp(how.start(), 0.5).add(0, 1.2, 0);
            if (open((ServerLevel) level(), way.getLast(), over) && open((ServerLevel) level(), over, how.start())) way.add(over);
            way.add(how.start());
            roundBefore(way, PRACTISES, m, g, ribbon, () -> {
                legs.add(onto(at, how, () -> {
                    if (!own) {
                        knows = was;
                        legs.addFirst(new Leg(Act.SIT, STANDS, null, at.yaw(), this::homeInTurn));
                        legs.addFirst(new Leg(Act.LAND, Numbers.LAND_TICKS + g.landsLonger(), null, at.yaw()));
                    }
                    shown.run();
                }));
            });
            pastime = true;
            target = at;
        });
        target = at;
        return true;
    }

    /** Home from where it was by itself, but not while as many as may be are in the air: then it sits a little longer. */
    private void homeInTurn() {
        if (Lofts.bodies(owner).stream().filter(b -> b != this && b.inTheAir()).count() < Life.IN_THE_AIR) home();
        else legs.add(new Leg(Act.SIT, SITS_ON, null, getYRot(), this::homeInTurn));
    }

    private static final int SITS_ON = 10;

    /** It's flying, or about to as soon as it has stretched, or once another is down that it's to join. */
    boolean inTheAir() {
        return pastime && legs.stream().anyMatch(l -> l.act.flies()) || act().flies() || act() == Act.FLARE || target != null || leg != null && leg.act == Act.STRETCH && leg.then != null;
    }

    /** Off it goes, but beside somebody it stretches a wing first. */
    void gently(@Nullable Player near, Runnable goes) {
        if (near == null || near.distanceTo(this) > BESIDE || act().flies()) {
            goes.run();
            return;
        }
        stop();
        legs.add(new Leg(Act.STRETCH, Numbers.STRETCH_TICKS, null, getYRot(), goes));
        next();
        pastime = true;
    }

    /** A chick has seen a flier come down, but not its own parent: it hops on the spot, wings going, and looks at it. */
    void cheers(int wait, Entity at) {
        pastime(wait, List.of(new Leg(Act.HOP, 2 * hopTicks(), null, getYRot()), new Leg(Act.SIT, CHEERED, null, getYRot(), () -> look(null))));
        look(at);
    }

    private static final int CHEERED = 20;

    // ---- Beaten home ----

    /** It's on its way in from where it was let go, and hasn't been on a perch or a fist yet. */
    private boolean homeward;
    /** It goes round over the loft, and waits for its owner's fist. */
    private boolean circles;
    /** How wide it goes round, and how high over home, as there's room; how long one time round takes; and how much higher the next bird goes. */
    private static final double[] CIRCLE_HIGH = {6.5, 5, 8.5, 11, 3.5}, CIRCLE_WIDE = {6, 4.5, 3};
    private static final int CIRCLE_TICKS = 100, CIRCLE_LOOKS = 40;
    private static final double CIRCLE_APART = 0.9;

    boolean homeward() {
        return homeward;
    }

    boolean circles() {
        return circles;
    }

    /** Going round once, loosely, and ending where it began. */
    private static Path circle(Vec3 middle, double high, double wide, double from) {
        return t -> {
            double angle = from + t * Mth.TWO_PI, out = wide * (1 + 0.12 * Math.sin(2 * angle));
            return middle.add(Math.cos(angle) * out, high + 0.45 * Math.sin(angle + 1), Math.sin(angle) * out);
        };
    }

    /**
     * Its owner was home first. In it comes from far out, and goes round over the loft until they hold up a fist at it, or for long enough if they don't. Then it comes
     * down onto its own perch, for the chicks to see.
     *
     * @param start where it's first seen, or null for over the loft
     * @param others how many are going round already
     * @param shown once it's on its perch
     */
    void comesHome(@Nullable Vec3 from0, Loft loft, int others, Manoeuvre m, Grade g, Down ribbon, Runnable shown) {
        ServerLevel level = (ServerLevel) level();
        Vec3 middle = loft.middle();
        // Its own side first. Where something stands in the way there, it comes round from the nearest side that's open, sooner than be all at once over the loft.
        Vec3 start = from0;
        if (from0 != null) for (double turn : SIDES) {
            Vec3 tried = middle.add(from0.subtract(middle).yRot((float) Math.toRadians(turn)));
            if (turn != 0 && !level.isPositionEntityTicking(BlockPos.containing(tried))) continue;
            Path over = over(level, middle, tried, others);
            if (over != null && wayIn(level, tried, over) != null) {
                start = tried;
                break;
            }
        }
        Path round = over(level, middle, start == null ? position() : start, others);
        homeward = true;
        if (round == null) {
            // Under a roof, or among trees.
            Loft.Seat to = place();
            put(start == null ? middle.add(0, 1.5, 0) : start, 0);
            legs.add(new Leg(Act.FLY_IN, flight(position(), to.at()), in(level, position(), to.at()), to.yaw(), () -> {
                arriving = false;
                lands(to);
                shown.run();
            }));
            next();
            arriving = pastime = true;
            return;
        }
        Path loose = round;
        Vec3 first = loose.at(0), on = loose.at(0.01).subtract(first).normalize();
        Path in = start == null ? null : wayIn(level, start, loose);
        Vec3 began = start;
        Runnable then = () -> {
            arriving = false;
            circles(loose, 0, 0, loft, m, g, ribbon, shown);
        };
        put(in == null ? first : began, 0);
        if (in == null) then.run();
        else legs.add(new Leg(Act.FLY_IN, Math.max(LEAST_FLIGHT, (int) (began.distanceTo(first) / COMES)), in, 0, then));
        if (in != null) arriving = true;
        next();
        pastime = true;
        face(in == null ? on : first.subtract(began), true);
        setOldPosAndRot();
    }

    /** The sides it's tried from, its own first (degrees round the loft). */
    private static final double[] SIDES = {0, 45, -45, 90, -90, 135, -135, 180};

    /** The first way round over the loft that goes through nothing, for one that comes to it from this side, already turning. Or null. */
    private @Nullable Path over(ServerLevel level, Vec3 middle, Vec3 comesFrom, int others) {
        Vec3 side = comesFrom.subtract(middle);
        double from = Math.atan2(side.z, side.x) + 0.9;
        for (double wide : CIRCLE_WIDE) for (double high : CIRCLE_HIGH) {
            Path p = circle(middle, high + others % 3 * CIRCLE_APART, wide, from);
            if (clear(level, p, CIRCLE_LOOKS)) return p;
        }
        return null;
    }

    /** The first way in from far out onto that round that goes through nothing. Or null. */
    private @Nullable Path wayIn(ServerLevel level, Vec3 start, Path loose) {
        Vec3 first = loose.at(0), on = loose.at(0.01).subtract(first).normalize();
        for (double up : new double[] {0, 3, 7}) {
            Path p = Ways.through(List.of(start, start.lerp(first, 0.6).add(on.scale(-3)).add(0, up, 0), first), 1, 1);
            if (clear(level, p)) return p;
        }
        return null;
    }

    /** Once more round, or down. Only what its owner could have seen counts, and nothing while they're busy with another. */
    private void circles(Path round, int seen, int all, Loft loft, Manoeuvre m, Grade g, Down ribbon, Runnable shown) {
        circles = true;
        if (seen < Numbers.CIRCLES_TICKS && all < Numbers.CIRCLES_MOST) {
            legs.add(new Leg(Act.ROUND, CIRCLE_TICKS, round, getYRot(), () -> {
                Player p = level().getPlayerByUUID(owner);
                boolean could = p != null && p.position().distanceTo(loft.middle()) <= Numbers.CIRCLES_NEAR && Play.of(owner) == null;
                circles(round, could ? seen + CIRCLE_TICKS : seen, all + CIRCLE_TICKS, loft, m, g, ribbon, shown);
            }));
            return;
        }
        circles = false;
        Ways.Approach how = ontoPerch(loft, m);
        Loft.Seat to = place();
        roundBefore(List.of(position(), position().lerp(how.start(), 0.5).add(0, 0.8, 0), how.start()), 1, m, g, ribbon, () -> legs.add(onto(to, how, shown)));
        pastime = true;
    }

    /** Off a fist, and home in one bound: straight there, low and quick, if nothing is in the way. */
    void hopsHome() {
        Vec3 from = position();
        Loft.Seat to = place();
        double far = from.distanceTo(to.at()), high = 0.5 + far * 0.08;
        Path path = t -> from.lerp(to.at(), t).add(0, Math.sin(Math.PI * t) * high, 0);
        if (willLay() || !to.equals(knows) || !clear((ServerLevel) level(), path)) {
            home();
            return;
        }
        stop();
        legs.add(new Leg(Act.ROUND, Math.max(BOUND, (int) (far / BOUNDS)), path, to.yaw(), () -> lands(to)));
        next();
        tookOff = false;
        pastime = true;
        Sounds.wings(this);
    }

    /** A bound's least length (ticks), and its speed. */
    private static final int BOUND = 14;
    private static final double BOUNDS = 0.6;

    // ---- What it's called ----

    /** Its owner names it with a name tag, which is used up. */
    private boolean named(Player player, net.minecraft.world.item.ItemStack tag) {
        net.minecraft.network.chat.Component says = tag.is(net.minecraft.world.item.Items.NAME_TAG) ? tag.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME) : null;
        if (says == null || player.isSpectator() || !player.getUUID().equals(ownerId())) return false;
        if (!(player instanceof ServerPlayer p)) return true;
        Lofts lofts = Lofts.of(p.level().getServer());
        Loft loft = lofts.get(owner);
        Bird record = loft == null ? null : loft.bird(bird);
        if (record == null) return false;
        record.name = says.getString();
        lofts.setDirty();
        show(record);
        tag.consume(1, player);
        Sounds.chirp(this);
        return true;
    }
}
