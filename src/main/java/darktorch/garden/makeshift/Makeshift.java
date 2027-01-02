package darktorch.garden.makeshift;

import darktorch.abyss.mob.SquareOn;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.doing.Chooser;
import darktorch.garden.makeshift.walk.Feet;
import darktorch.garden.makeshift.walk.Steer;
import darktorch.garden.makeshift.walk.Walk;
import darktorch.garden.makeshift.walk.Walks;
import darktorch.garden.makeshift.parts.GameParts;
import darktorch.garden.makeshift.parts.LifeParts;
import darktorch.garden.makeshift.parts.PlayParts;
import darktorch.garden.makeshift.parts.Touch;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * Up to three blocks with a pair of dots on top, who walks as its lowest block would. Nothing can hurt it and nothing minds it.
 *
 * <p>This class is only its body and what is sent about it. To add to it, leave this alone and:
 * <ul>
 * <li><b>something it does:</b> a class in {@code doing} that implements {@code Doing}, and a line in {@code Chooser.ALL};
 * <li><b>how that looks:</b> a number in {@code Acts}, a class in {@code client.pose} that implements {@code ActPose}, and a line in {@code ActPoses};
 * <li><b>a walk:</b> a {@code Walk} and a line in {@code Walks}, a {@code WalkPose} and a line in {@code WalkPoses};
 * <li><b>a mark:</b> a line in {@code Mark}.
 * </ul>
 */
public final class Makeshift extends PathfinderMob {
    /** Its places, bottom to top. */
    public static final int FEET = 0, BELLY = 1, HEAD = 2;
    /** How many dot shapes there are, and how many born habits. */
    public static final int SHAPES = 12, HABITS = 12;

    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Optional<BlockState>>[] BLOCKS = new EntityDataAccessor[] {
            SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE),
            SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE),
            SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE)};
    private static final EntityDataAccessor<Integer> MARK = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DOTS = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HABIT = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.INT);
    /** What it has learned: one bit for each signature move, kept for good. The second number has the thirty-third and on. */
    private static final EntityDataAccessor<Integer> LEARNED = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LEARNED_NEXT = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.INT);
    /** The world's time when the act began. */
    private static final EntityDataAccessor<Long> SINCE = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Boolean> HEAD_OUT = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> STILTS = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> STAR = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.BOOLEAN);
    /** Where it is drawn from where it stands, while another carries it. */
    private static final EntityDataAccessor<Vector3fc> RIDE = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.VECTOR3);
    /** The number of the body it is asleep against, or 0. */
    private static final EntityDataAccessor<Integer> AGAINST = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.INT);
    /** Drawn all in one grey, to judge its walk by. */
    private static final EntityDataAccessor<Boolean> GREY = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.BOOLEAN);

    /** Has stood in the last summit, and has been told to sit where it is. */
    private static final EntityDataAccessor<Boolean> STAR_LAST = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SITS = SynchedEntityData.defineId(Makeshift.class, EntityDataSerializers.BOOLEAN);

    /** Only the side that draws it keeps this. */
    public final Stride stride = new Stride();
    /** Only for drawing: what it wore in each place before the last change, and what it wears. */
    public final @Nullable BlockState[] before = new BlockState[3], now = new BlockState[3];
    private final Chooser chooser = new Chooser();
    private @Nullable Walk walk;
    private boolean planning;
    /** Told to stop wandering, and told to go somewhere. */
    public boolean stays;
    public @Nullable Vec3 sent;
    /** What it wanders round. */
    public @Nullable Vec3 home;
    /** Whose it is and which somebody it is, on the server. A wild one has no owner yet. */
    public java.util.@Nullable UUID owner, record;
    /** Whatever a part of the makeshifts wants to keep on the body between ticks, under a name of its own. Never saved. */
    public final java.util.Map<String, Object> notes = new java.util.HashMap<>();

    public Makeshift(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        moveControl = new Steer(this);
        setPersistenceRequired();
    }

    static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.FOLLOW_RANGE, 40);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        for (var b : BLOCKS) builder.define(b, Optional.empty());
        builder.define(MARK, 0);
        builder.define(DOTS, 0);
        builder.define(HABIT, 0);
        builder.define(LEARNED, 0);
        builder.define(LEARNED_NEXT, 0);
        builder.define(ACT, Acts.NONE);
        builder.define(SINCE, 0L);
        builder.define(HEAD_OUT, false);
        builder.define(STILTS, false);
        builder.define(STAR, false);
        builder.define(RIDE, new Vector3f());
        builder.define(AGAINST, 0);
        builder.define(GREY, false);
        builder.define(STAR_LAST, false);
        builder.define(SITS, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        // The first of these come while it is still being made.
        if (before != null) for (int i = 0; i < 3; i++) if (BLOCKS[i].equals(key)) {
            before[i] = now[i];
            now[i] = block(i);
        }
        if (BLOCKS[FEET].equals(key) || STILTS.equals(key)) walk = null;
    }

    // ---- What it is made of ----

    public @Nullable BlockState block(int place) {
        return entityData.get(BLOCKS[place]).orElse(null);
    }

    public void wear(int place, @Nullable BlockState block) {
        if (place == FEET && walk != null && !level().isClientSide()) walk.halt(this);
        entityData.set(BLOCKS[place], Optional.ofNullable(block));
        if (place == FEET) walk().begin(this);
    }

    /** What the block in that place is made of. With nothing there, stone. */
    public Family family(int place) {
        BlockState b = block(place);
        return b == null ? Family.STONE : Family.of(b);
    }

    /** How it walks: by its feet, unless it is up on stilts. */
    public Walk walk() {
        if (walk == null) walk = stilts() ? Walks.stilts() : Walks.of(family(FEET));
        return walk;
    }

    // ---- What is sent about it ----

    public Mark mark() {
        return Mark.of(entityData.get(MARK));
    }

    public void mark(Mark m) {
        entityData.set(MARK, m.ordinal());
    }

    public int dots() {
        return entityData.get(DOTS);
    }

    public int habit() {
        return entityData.get(HABIT);
    }

    /** Who it is, for good. */
    public void born(int dots, int habit) {
        entityData.set(DOTS, Math.floorMod(dots, SHAPES));
        entityData.set(HABIT, Math.floorMod(habit, HABITS));
    }

    /** One bit for each signature move it has learned. */
    public long learned() {
        return Integer.toUnsignedLong(entityData.get(LEARNED)) | (long) entityData.get(LEARNED_NEXT) << 32;
    }

    public void learned(long moves) {
        entityData.set(LEARNED, (int) moves);
        entityData.set(LEARNED_NEXT, (int) (moves >>> 32));
    }

    public int act() {
        return entityData.get(ACT);
    }

    /** Ticks into what it's doing. */
    public float into(float partial) {
        return Math.max(0, level().getGameTime() - entityData.get(SINCE) + partial);
    }

    /** One of {@link Acts}, from its beginning. */
    public void act(int what) {
        entityData.set(ACT, what);
        entityData.set(SINCE, level().getGameTime());
    }

    public boolean headOut() {
        return entityData.get(HEAD_OUT);
    }

    public void headOut(boolean out) {
        entityData.set(HEAD_OUT, out);
    }

    public boolean stilts() {
        return entityData.get(STILTS);
    }

    public void stilts(boolean on) {
        if (on == stilts()) return;
        walk().halt(this);
        entityData.set(STILTS, on);
        walk().begin(this);
    }

    public boolean star() {
        return entityData.get(STAR);
    }

    public void star(boolean has) {
        entityData.set(STAR, has);
    }

    public boolean starLast() {
        return entityData.get(STAR_LAST);
    }

    public void starLast(boolean has) {
        entityData.set(STAR_LAST, has);
    }

    /** Whether it sits where it was told to. Kept in its record, which says so to each new body. */
    public boolean sits() {
        return entityData.get(SITS);
    }

    public void sits(boolean on) {
        entityData.set(SITS, on);
    }

    public Vector3fc ride() {
        return entityData.get(RIDE);
    }

    public void ride(Vector3fc from) {
        entityData.set(RIDE, new Vector3f(from));
    }

    /** Who it is leaning on in its sleep, by the number of their body, or 0 for nobody. */
    public int against() {
        return entityData.get(AGAINST);
    }

    public void against(int body) {
        entityData.set(AGAINST, body);
    }

    public boolean grey() {
        return entityData.get(GREY);
    }

    public void grey(boolean on) {
        entityData.set(GREY, on);
    }

    // ---- Getting about ----

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new Feet(this, level);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.always(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) stride.tick(this, walk());
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (home == null) home = position();
        chooser.tick(this);
        for (var part : List.of(LifeParts.TICKS, GameParts.TICKS, PlayParts.TICKS)) for (var each : part) each.accept(this);
        walk().tick(this);
        Vec3 v = getDeltaMovement();
        if (isInWater()) {
            double deep = getFluidHeight(FluidTags.WATER);
            if (walk().floats) setDeltaMovement(v.x, Math.clamp((deep - walk().draws) * 0.25 + 0.012 * Math.sin(tickCount * 0.16), -0.08, 0.12), v.z);
            else if (v.y < -0.14) setDeltaMovement(v.x, -0.14, v.z);
        }
    }

    /** While it plans a way, it says how high it can get. Walking, it steps up no more than half a block, unless it is on stilts. */
    @Override
    public float maxUpStep() {
        return planning ? Math.max(1, walk().climbs) : stilts() ? walk().climbs : 0.6f;
    }

    @Override
    public void onPathfindingStart() {
        super.onPathfindingStart();
        planning = true;
    }

    @Override
    public void onPathfindingDone() {
        super.onPathfindingDone();
        planning = false;
    }

    @Override
    public boolean isAffectedByFluids() {
        return walk().floats;
    }

    @Override
    public boolean isPushedByFluid() {
        return walk().floats;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    // ---- Nothing hurts it, and it is in nobody's way ----

    /** Hitting it isn't an attack. Each part may make something of it. */
    @Override
    public boolean skipAttackInteraction(Entity by) {
        if (!level().isClientSide() && by instanceof Player p) for (var part : List.of(GameParts.TOUCHES, LifeParts.TOUCHES, PlayParts.TOUCHES)) for (Touch t : part) if (t.hit(this, p)) return true;
        return true;
    }

    /** A hand on it: games first, then living with it, then play, which is where a plain pat ends up. */
    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand hand) {
        int place = lookedAt(p);
        for (var part : List.of(GameParts.TOUCHES, LifeParts.TOUCHES, PlayParts.TOUCHES)) for (Touch t : part) {
            InteractionResult r = t.use(this, p, hand, place);
            if (r != InteractionResult.PASS) return r;
        }
        return super.mobInteract(p, hand);
    }

    /** Which of its blocks a player is looking at, by how high their gaze meets it. */
    public int lookedAt(Player p) {
        Vec3 from = p.getEyePosition(), to = from.add(p.getViewVector(1).scale(8));
        double y = getBoundingBox().clip(from, to).map(v -> v.y).orElse(getY() + getBbHeight() / 2) - getY();
        double third = getBbHeight() / 3;
        return y < third ? FEET : y < 2 * third ? BELLY : HEAD;
    }

    /** Only the void and an operator can take the body away, and it goes without dying. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) discard();
        return false;
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {}

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

    /** It presses no plate and trips no wire. */
    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public boolean dampensVibrations() {
        return true;
    }

    /** Nor does it wake a sculk sensor or light redstone ore by standing on it. */
    @Override
    protected boolean isAffectedByBlocks() {
        return false;
    }

    @Override
    protected void playStepSound(net.minecraft.core.BlockPos pos, BlockState state) {}

    @Override
    public boolean startRiding(Entity entity, boolean force, boolean tell) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean ignorePassenger) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
