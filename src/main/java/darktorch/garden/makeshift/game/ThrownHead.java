package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Knocks;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.game.visit.Visits;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * A makeshift's head while it is off its body, in a game of Heads. It flies in an arc that is known from the moment it is hit, so both sides work
 * it out the same. It goes through everyone and hurts nobody. It is never saved: with it gone, the head is back on the body.
 */
public final class ThrownHead extends Entity {
    /** In the air; on its body's neck, about to be bumped; where it fell; on its own way home; home; and on the ground in front of its body, still to be played;
     * and stuck to a wall or a ceiling, about to drop. */
    public static final int FLYING = 0, CAUGHT = 1, LYING = 2, HOMING = 3, HOME = 4, LOOSE = 5, STUCK = 6;

    private static final EntityDataAccessor<Optional<BlockState>> BLOCK = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE);
    private static final EntityDataAccessor<Integer> DOTS = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MARK = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DOING = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.INT);
    /** How it left, and one more each time it does. */
    private static final EntityDataAccessor<Vector3fc> THROWN = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> THROWS = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.INT);
    /** Ticks it is meant to be in the air. */
    private static final EntityDataAccessor<Integer> FLIGHT = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.INT);
    /** How much it bends to the right of the way it set out, each tick. */
    private static final EntityDataAccessor<Float> BENDS = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.FLOAT);
    /** Whether its dots are always open while it is off: on dream feet they are shut the rest of the time. */
    private static final EntityDataAccessor<Boolean> OPEN = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.BOOLEAN);

    /** A batted head's speed at the start of its flight and what waiting adds, and what each weight takes off. */
    private static final double BAT = 0.16, LATE = 0.2, HEAVY = 0.025, LIFT = 0.12, EVEN = 1.055;
    /** Wrath leaves the bat this much faster, paper this much slower, as it is all air and floats a long way, and loose lands this part of the way there. */
    private static final double HOT = 1.25, PAPERY = 0.75;
    static final double SHORT = 0.8;
    /** Slime: ticks it sticks to a wall, and how far off it its middle is. Laurel: how fast it goes up for its last bounce, which is five pixels. */
    private static final int STICKS = 10;
    private static final double OFF_WALL = 0.23, BOUNCES = 0.153;
    /** How high over its feet one with its own head on holds another. */
    private static final double TOP = 22 / 16.0;
    /** Ticks before it can be batted again. */
    private static final int AGAIN = 4;
    /** On ice, ordinary ground: how much of its speed it keeps as it lands, and each tick after. */
    private static final double[] SKIDS = {0.9, 0.965}, ROLLS = {0.4, 0.75};
    private static final float SLIPPERY = 0.9f;
    /** Further than this from its body, or longer in the air, it comes home. */
    private static final double LOST = 24;
    private static final int LOST_AFTER = 120;
    /** It is light enough to float up to this weight. */
    private static final int FLOATS = 3;

    /** Whose it is. Server only: without it, this goes. */
    @Nullable Makeshift body;
    /** Who hit it last: a player, or null if its body did. */
    @Nullable Player last;
    /** How many times a player has hit it. */
    int hits;
    /** Where it first touched the ground this time. */
    @Nullable Vec3 fell;
    /** Another makeshift it is being tossed to and fro with, which it doesn't knock, and whether that one has hold of it. */
    @Nullable Makeshift with;
    boolean held;
    private final Set<Entity> knocked = new HashSet<>();
    private int into, since, stuck;
    /** Which way it bends: 1 to the right, -1 to the left. */
    private int spin = 1;
    private boolean bounced;
    /** Ticks it has still to hang at the top of its arc. */
    private int hangs;
    /** Where it will come down, on the side that draws it. */
    public @Nullable Vec3 landing;
    /** Ticks since it was last hit, on the side that draws it. */
    public int flown;

    public ThrownHead(EntityType<? extends ThrownHead> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BLOCK, Optional.empty());
        builder.define(DOTS, 0);
        builder.define(MARK, 0);
        builder.define(DOING, FLYING);
        builder.define(THROWN, new Vector3f());
        builder.define(THROWS, 0);
        builder.define(FLIGHT, 18);
        builder.define(BENDS, 0f);
        builder.define(OPEN, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (level().isClientSide() && THROWS.equals(key)) {
            Vector3fc v = entityData.get(THROWN);
            setDeltaMovement(v.x(), v.y(), v.z());
            hangs = HeadFlight.hangs(family(), getDeltaMovement());
            flown = 0;
            landing = null;
        }
    }

    // ---- What it is ----

    void of(Makeshift m) {
        body = m;
        entityData.set(BLOCK, Optional.ofNullable(m.block(Makeshift.HEAD)));
        entityData.set(DOTS, m.dots());
        entityData.set(MARK, m.mark().ordinal());
        entityData.set(OPEN, m.family(Makeshift.FEET) == Family.DREAM);
    }

    /** Whether its dots never shut while it is off. */
    public boolean open() {
        return entityData.get(OPEN);
    }

    /** How much it bends to its right as it flies, or to its left if less than 0. */
    public float bends() {
        return entityData.get(BENDS);
    }

    public @Nullable BlockState block() {
        return entityData.get(BLOCK).orElse(null);
    }

    public int dots() {
        return entityData.get(DOTS);
    }

    public Mark mark() {
        return Mark.of(entityData.get(MARK));
    }

    public int doing() {
        return entityData.get(DOING);
    }

    void doing(int what) {
        entityData.set(DOING, what);
    }

    /** Where it touched the ground, if it has since it was last thrown. Server only. */
    public @Nullable Vec3 landed() {
        return fell;
    }

    public int flight() {
        return entityData.get(FLIGHT);
    }

    public int throwsSoFar() {
        return entityData.get(THROWS);
    }

    public int weight() {
        return family().weight;
    }

    public Family family() {
        BlockState b = block();
        return b == null ? Family.STONE : Family.of(b);
    }

    public SoundType sound() {
        BlockState b = block();
        return b == null ? SoundType.STONE : b.getSoundType();
    }

    // ---- In the air ----

    double falls() {
        return HeadFlight.falls(family(), weight());
    }

    /** A flight this long, for a head of middling weight, is this long for this one. */
    int longFor(int ticks) {
        return HeadFlight.longFor(family(), weight(), ticks);
    }

    /** The rest of its way through the air. */
    HeadFlight ahead() {
        Vector3fc how = entityData.get(THROWN);
        return new HeadFlight(position(), getDeltaMovement(), HeadFlight.aside(new Vec3(how.x(), 0, how.z()), bends()), falls(), hangs);
    }

    /** How it must leave one place to come to another this many ticks later, if it doesn't bend or hang. */
    public static Vec3 arc(Vec3 from, Vec3 to, int ticks, double falls) {
        return new Vec3((to.x - from.x) / ticks, (to.y - from.y + falls * ticks * (ticks - 1) / 2) / ticks, (to.z - from.z) / ticks);
    }

    /** Sends it from where it is: a player's hit, or if there is none, its body's. */
    void send(Vec3 how, int ticks, @Nullable Player by) {
        last = by;
        Family f = family();
        if (by != null) {
            hits++;
            with = null;
            // Glass bends the other way each time it's batted, and paper the way that turned it.
            Vec3 was = getDeltaMovement();
            double turned = was.x * how.z - was.z * how.x;
            if (f == Family.GLASS) spin = -spin;
            else if (Math.abs(turned) > 1e-4) spin = turned > 0 ? 1 : -1;
        }
        fling(how, ticks, HeadFlight.bends(f) * spin);
    }

    /** Sends it without anyone having hit it. */
    private void fling(Vec3 how, int ticks, double bends) {
        fell = null;
        held = bounced = false;
        into = since = 0;
        hangs = HeadFlight.hangs(family(), how);
        knocked.clear();
        doing(FLYING);
        setDeltaMovement(how);
        entityData.set(FLIGHT, ticks);
        entityData.set(BENDS, (float) bends);
        entityData.set(THROWN, new Vector3f((float) how.x, (float) how.y, (float) how.z));
        entityData.set(THROWS, entityData.get(THROWS) + 1);
        needsSync = true;
    }

    /** Lobs it to come down there, allowing for whatever it does on the way. */
    void lob(Vec3 to, int ticks) {
        HeadFlight.Throw t = HeadFlight.to(family(), weight(), position(), to, ticks, HeadFlight.bends(family()) * spin);
        last = null;
        fling(t.how(), t.ticks(), t.bends());
    }

    /** It makes its own way back to its neck. */
    void home(int ticks) {
        if (doing() == HOMING || doing() == HOME) return;
        fling(arc(position(), neck(), ticks, falls()), ticks, 0);
        doing(HOMING);
    }

    /** Where it belongs. */
    Vec3 neck() {
        if (held && with != null) return with.position().add(0, TOP, 0);
        return body == null ? position() : body.position().add(0, 14 / 16.0, 0);
    }

    /** Which way, and how hard, a player looking that way hits it now. The later, the harder. */
    Vec3 batted(Vec3 look) {
        double late = Math.clamp(since / (double) Math.max(1, flight()), 0, 1);
        Family f = family();
        Vec3 how = look.normalize().scale((BAT + LATE * late) * (EVEN - HEAVY * weight()) * (f == Family.WRATH ? HOT : f == Family.PAPER ? PAPERY : 1));
        if (f == Family.LOOSE) how = how.multiply(SHORT, 1, SHORT);
        return how.add(0, LIFT, 0);
    }

    /** A player's hand on it. In the air it goes where they are looking; on the ground they are giving it back. */
    boolean touched(Player p) {
        Visits.touched(body, p);
        Visits.touched(with, p);
        if (doing() == LYING) {
            if (level() instanceof ServerLevel s) s.sendParticles(ParticleTypes.NOTE, getX(), getY() + 0.6, getZ(), 1, 0, 0, 0, 1);
            home(10);
            return true;
        }
        if (doing() != STUCK && (doing() != FLYING || last != null && since < AGAIN)) return false;
        send(batted(p.getLookAngle()), 18, p);
        level().playSound(null, getX(), getY(), getZ(), sound().getHitSound(), SoundSource.NEUTRAL, 1, 1.1f);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.NEUTRAL, 0.35f, 1.5f);
        return true;
    }

    @Override
    public boolean skipAttackInteraction(Entity by) {
        if (!level().isClientSide() && by instanceof Player p) touched(p);
        return true;
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand hand, Vec3 at) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (level().isClientSide()) return isPickable() ? InteractionResult.SUCCESS : InteractionResult.PASS;
        return touched(p) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override
    public void tick() {
        super.tick();
        flown++;
        if (level() instanceof ServerLevel level) {
            if (body == null || body.isRemoved() || body.level() != level) {
                discard();
                return;
            }
            since++;
            switch (doing()) {
                case FLYING -> {
                    if (++into > LOST_AFTER || distanceTo(body) > LOST || getY() < level.getMinY() - 4) {
                        fell = position();
                        home(12);
                    } else {
                        fly();
                        if (doing() == FLYING) pass(level);
                        trail(level);
                    }
                }
                case CAUGHT -> setPos(neck());
                case STUCK -> {
                    if (--stuck <= 0) fling(Vec3.ZERO, Math.max(4, flight() - into), 0);
                }
                case LYING, LOOSE -> lie(level);
                case HOMING -> {
                    // Its body may have moved since: whatever is left of the way, in whatever is left of the time.
                    int left = Math.max(1, flight() - into++);
                    setDeltaMovement(arc(position(), neck(), left, falls()));
                    setPos(position().add(getDeltaMovement()));
                    if (left <= 1) doing(HOME);
                }
                default -> setPos(neck());
            }
            return;
        }
        if (doing() == FLYING || doing() == HOMING) fly();
        if (doing() == FLYING && landing == null) landing = comesDown(-64);
        if (doing() != FLYING) landing = null;
    }

    /** One tick of its arc. */
    private void fly() {
        boolean through = doing() == HOMING;
        HeadFlight f = ahead();
        if (through) f.hangs = 0;
        Vec3 v = getDeltaMovement(), from = position(), to = f.step();
        BlockHitResult hit = through ? null : level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit == null || hit.getType() == HitResult.Type.MISS) {
            setPos(to);
            setDeltaMovement(f.v);
            hangs = f.hangs;
            if (!level().isClientSide() && !through && level().getFluidState(BlockPos.containing(to)).isSource()) land(to, v);
            return;
        }
        Vec3 at = hit.getLocation();
        if (level().isClientSide()) {
            setPos(at);
            return;
        }
        Direction side = hit.getDirection();
        if (side == Direction.UP) {
            land(at, v);
            return;
        }
        // Off a wall or a ceiling, unless it's slime.
        Vec3 out = side.getUnitVec3();
        if (family() == Family.SLIME) {
            setPos(at.add(out.multiply(OFF_WALL, side == Direction.DOWN ? getBbHeight() : 0, OFF_WALL)));
            setDeltaMovement(Vec3.ZERO);
            doing(STUCK);
            stuck = STICKS;
            level().playSound(null, getX(), getY(), getZ(), sound().getPlaceSound(), SoundSource.NEUTRAL, 1, 0.8f);
            return;
        }
        setPos(at.add(out.scale(0.05)));
        Vec3 back = v.subtract(out.scale(v.dot(out) * 1.4));
        level().playSound(null, getX(), getY(), getZ(), sound().getHitSound(), SoundSource.NEUTRAL, 0.8f, 0.9f);
        int left = Math.max(4, flight() - into);
        fling(back, left, bends());
    }

    private void land(Vec3 at, Vec3 v) {
        fell = at;
        setPos(at.add(0, 0.01, 0));
        doing(LYING);
        BlockPos under = BlockPos.containing(at.x, at.y - 0.2, at.z);
        BlockState ground = level().getBlockState(under);
        double keeps = keeps(ground, under, 0);
        setDeltaMovement(v.x * keeps, keeps > 0 ? Math.min(0.16, -v.y * 0.3) : 0, v.z * keeps);
        level().playSound(null, getX(), getY(), getZ(), sound().getFallSound(), SoundSource.NEUTRAL, 1, 0.9f);
        level().playSound(null, getX(), getY(), getZ(), ground.getSoundType().getStepSound(), SoundSource.NEUTRAL, 0.8f, 0.8f);
        if (level() instanceof ServerLevel level && !ground.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), getX(), getY() + 0.05, getZ(), soft(ground) ? 14 : 5, 0.2, 0.02, 0.2, 0.05);
    }

    /** How much of its speed a head keeps, landing (0) or already down (1). Some stay where they come down whatever that is, and mercy skids on anything. */
    private double keeps(BlockState ground, BlockPos under, int down) {
        return switch (family()) {
            case SLIME, LOOSE, ASH, NIGHT, KINGDOM -> 0;
            case MERCY -> SKIDS[down];
            default -> ground.getFriction(level(), under, this) > SLIPPERY ? SKIDS[down] : soft(ground) ? 0 : ROLLS[down];
        };
    }

    /** What shows of how it flies: ash all the way, and a spark or two off stars while they hang. */
    private void trail(ServerLevel level) {
        Family f = family();
        if (f == Family.ASH) {
            level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 0.2, getZ(), 3, 0.1, 0.1, 0.1, 0);
            if (block() != null) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, block()), getX(), getY() + 0.2, getZ(), 1, 0.08, 0.08, 0.08, 0);
        } else if (f == Family.STAR && hangs > 0 && hangs < HeadFlight.HANGS && hangs % 3 == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.2, getZ(), 2, 0.25, 0.25, 0.25, 0.02);
    }

    /** What a head goes dead in. */
    private static boolean soft(BlockState b) {
        return b.is(BlockTags.SAND) || b.is(Blocks.SOUL_SAND) || b.is(Blocks.SOUL_SOIL) || b.is(Blocks.MUD) || b.is(Blocks.GRAVEL) || b.is(Blocks.SNOW_BLOCK) || b.is(Blocks.POWDER_SNOW);
    }

    private void lie(ServerLevel level) {
        BlockPos under = BlockPos.containing(getX(), getY() - 0.2, getZ());
        BlockState ground = level.getBlockState(under);
        Vec3 v = getDeltaMovement();
        double keeps = !onGround() ? 0.99 : keeps(ground, under, 1), y = v.y - 0.05;
        if (isInWater()) y = weight() <= FLOATS ? 0.04 : -0.06;
        else if (onGround() && v.y <= 0) {
            y = -0.05;
            if (family() == Family.LAUREL && !bounced && !soft(ground)) {
                bounced = true;
                keeps = 1;
                y = BOUNCES;
                level.playSound(null, getX(), getY(), getZ(), sound().getFallSound(), SoundSource.NEUTRAL, 0.6f, 1.3f);
            }
        }
        setDeltaMovement(v.x * keeps, y, v.z * keeps);
        move(MoverType.SELF, getDeltaMovement());
        if (getDeltaMovement().horizontalDistanceSqr() < 1e-5) setDeltaMovement(0, getDeltaMovement().y, 0);
        if (body != null) turn(body.position());
    }

    /** Whoever else is under it is knocked, and it comes off them. */
    private void pass(ServerLevel level) {
        for (Makeshift m : level.getEntitiesOfClass(Makeshift.class, getBoundingBox().inflate(0.1), m -> m != body && m != with && !m.isRemoved())) {
            if (!knocked.add(m)) continue;
            Vec3 v = getDeltaMovement(), along = v.multiply(1, 0, 1);
            Knocks.knock(m, along.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : along.normalize(), weight(), body);
            Set<Entity> had = new HashSet<>(knocked);
            fling(new Vec3(-v.x * 0.35, 0.28, -v.z * 0.35), 10, 0);
            knocked.addAll(had);
            return;
        }
    }

    void turn(Vec3 to) {
        double dx = to.x - getX(), dz = to.z - getZ();
        if (dx * dx + dz * dz > 0.01) setYRot(Mth.approachDegrees(getYRot(), (float) Math.toDegrees(Math.atan2(-dx, dz)), 30));
    }

    /** Where it will be when it next comes down to this height, or meets the ground. */
    Vec3 comesDown(double height) {
        HeadFlight f = ahead();
        Vec3 at = position();
        for (int i = 0; i < LOST_AFTER; i++) {
            Vec3 v = f.v, to = f.step();
            BlockHitResult hit = level().clip(new ClipContext(at, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() != HitResult.Type.MISS) return hit.getLocation();
            if (v.y < 0 && to.y <= height) return to;
            at = to;
        }
        return at;
    }

    // ---- It is nobody's business but a player's ----

    @Override
    public boolean isPickable() {
        return !isRemoved() && (doing() == FLYING || doing() == LYING || doing() == STUCK);
    }

    /** Easier to hit than it looks. */
    @Override
    public float getPickRadius() {
        return doing() == FLYING || doing() == STUCK ? 0.35f : 0.05f;
    }

    @Override
    public boolean canBeHitByProjectile() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public boolean dampensVibrations() {
        return true;
    }

    @Override
    public boolean canUsePortal(boolean ignorePassenger) {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {}
}
