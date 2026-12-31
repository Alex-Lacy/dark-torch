package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Knocks;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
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
    /** In the air; on its body's neck, about to be bumped; where it fell; on its own way home; home; and on the ground in front of its body, still to be played. */
    public static final int FLYING = 0, CAUGHT = 1, LYING = 2, HOMING = 3, HOME = 4, LOOSE = 5;

    private static final EntityDataAccessor<Optional<BlockState>> BLOCK = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE);
    private static final EntityDataAccessor<Integer> DOTS = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MARK = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DOING = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.INT);
    /** How it left, and one more each time it does. */
    private static final EntityDataAccessor<Vector3fc> THROWN = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> THROWS = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.INT);
    /** Ticks it is meant to be in the air. */
    private static final EntityDataAccessor<Integer> FLIGHT = SynchedEntityData.defineId(ThrownHead.class, EntityDataSerializers.INT);

    /** What a head falls at each tick, and what each weight adds: wool floats, metal drops. */
    private static final double FALLS = 0.032, HEAVIER = 0.003;
    /** A batted head's speed at the start of its flight and what waiting adds, and what each weight takes off. */
    private static final double BAT = 0.16, LATE = 0.2, HEAVY = 0.025, LIFT = 0.12, EVEN = 1.055;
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
    private final Set<Entity> knocked = new HashSet<>();
    private int into, since;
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
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (level().isClientSide() && THROWS.equals(key)) {
            Vector3fc v = entityData.get(THROWN);
            setDeltaMovement(v.x(), v.y(), v.z());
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

    public int flight() {
        return entityData.get(FLIGHT);
    }

    public int throwsSoFar() {
        return entityData.get(THROWS);
    }

    public int weight() {
        BlockState b = block();
        return b == null ? Family.STONE.weight : Family.of(b).weight;
    }

    public SoundType sound() {
        BlockState b = block();
        return b == null ? SoundType.STONE : b.getSoundType();
    }

    // ---- In the air ----

    double falls() {
        return FALLS + HEAVIER * weight();
    }

    /** A flight this long, for a head of middling weight, is this long for this one. */
    int longFor(int ticks) {
        return Math.round(ticks * (1.26f - 0.05f * weight()));
    }

    /** How it must leave one place to come to another this many ticks later. */
    public static Vec3 arc(Vec3 from, Vec3 to, int ticks, double falls) {
        return new Vec3((to.x - from.x) / ticks, (to.y - from.y + falls * ticks * (ticks - 1) / 2) / ticks, (to.z - from.z) / ticks);
    }

    /** Sends it from where it is: a player's hit, or if there is none, its body's. */
    void send(Vec3 how, int ticks, @Nullable Player by) {
        last = by;
        if (by != null) hits++;
        fling(how, ticks);
    }

    /** Sends it without anyone having hit it. */
    private void fling(Vec3 how, int ticks) {
        fell = null;
        into = since = 0;
        knocked.clear();
        doing(FLYING);
        setDeltaMovement(how);
        entityData.set(FLIGHT, ticks);
        entityData.set(THROWN, new Vector3f((float) how.x, (float) how.y, (float) how.z));
        entityData.set(THROWS, entityData.get(THROWS) + 1);
        needsSync = true;
    }

    /** Lobs it to come down there. */
    void lob(Vec3 to, int ticks) {
        send(arc(position(), to, ticks, falls()), ticks, null);
    }

    /** It makes its own way back to its neck. */
    void home(int ticks) {
        if (doing() == HOMING || doing() == HOME) return;
        fling(arc(position(), neck(), ticks, falls()), ticks);
        doing(HOMING);
    }

    /** Where it belongs. */
    Vec3 neck() {
        return body == null ? position() : body.position().add(0, 14 / 16.0, 0);
    }

    /** Which way, and how hard, a player looking that way hits it now. The later, the harder. */
    Vec3 batted(Vec3 look) {
        double late = Math.clamp(since / (double) Math.max(1, flight()), 0, 1);
        return look.normalize().scale((BAT + LATE * late) * (EVEN - HEAVY * weight())).add(0, LIFT, 0);
    }

    /** A player's hand on it. In the air it goes where they are looking; on the ground they are giving it back. */
    boolean touched(Player p) {
        if (doing() == LYING) {
            if (level() instanceof ServerLevel s) s.sendParticles(ParticleTypes.NOTE, getX(), getY() + 0.6, getZ(), 1, 0, 0, 0, 1);
            home(10);
            return true;
        }
        if (doing() != FLYING || last != null && since < AGAIN) return false;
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
        if (level().isClientSide()) return doing() == FLYING || doing() == LYING ? InteractionResult.SUCCESS : InteractionResult.PASS;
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
                    }
                }
                case CAUGHT -> setPos(neck());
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
        Vec3 v = getDeltaMovement(), from = position(), to = from.add(v);
        boolean through = doing() == HOMING;
        BlockHitResult hit = through ? null : level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit == null || hit.getType() == HitResult.Type.MISS) {
            setPos(to);
            setDeltaMovement(v.x, v.y - falls(), v.z);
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
        // Off a wall or a ceiling.
        Vec3 out = side.getUnitVec3();
        setPos(at.add(out.scale(0.05)));
        Vec3 back = v.subtract(out.scale(v.dot(out) * 1.4));
        level().playSound(null, getX(), getY(), getZ(), sound().getHitSound(), SoundSource.NEUTRAL, 0.8f, 0.9f);
        int left = Math.max(4, flight() - into);
        fling(back, left);
    }

    private void land(Vec3 at, Vec3 v) {
        fell = at;
        setPos(at.add(0, 0.01, 0));
        doing(LYING);
        BlockPos under = BlockPos.containing(at.x, at.y - 0.2, at.z);
        BlockState ground = level().getBlockState(under);
        double keeps = ground.getFriction(level(), under, this) > SLIPPERY ? SKIDS[0] : soft(ground) ? 0 : ROLLS[0];
        setDeltaMovement(v.x * keeps, keeps > 0 ? Math.min(0.16, -v.y * 0.3) : 0, v.z * keeps);
        level().playSound(null, getX(), getY(), getZ(), sound().getFallSound(), SoundSource.NEUTRAL, 1, 0.9f);
        level().playSound(null, getX(), getY(), getZ(), ground.getSoundType().getStepSound(), SoundSource.NEUTRAL, 0.8f, 0.8f);
        if (level() instanceof ServerLevel level && !ground.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), getX(), getY() + 0.05, getZ(), soft(ground) ? 14 : 5, 0.2, 0.02, 0.2, 0.05);
    }

    /** What a head goes dead in. */
    private static boolean soft(BlockState b) {
        return b.is(BlockTags.SAND) || b.is(Blocks.SOUL_SAND) || b.is(Blocks.SOUL_SOIL) || b.is(Blocks.MUD) || b.is(Blocks.GRAVEL) || b.is(Blocks.SNOW_BLOCK) || b.is(Blocks.POWDER_SNOW);
    }

    private void lie(ServerLevel level) {
        BlockPos under = BlockPos.containing(getX(), getY() - 0.2, getZ());
        BlockState ground = level.getBlockState(under);
        Vec3 v = getDeltaMovement();
        double keeps = !onGround() ? 0.99 : ground.getFriction(level, under, this) > SLIPPERY ? SKIDS[1] : soft(ground) ? 0 : ROLLS[1], y = v.y - 0.05;
        if (isInWater()) y = weight() <= FLOATS ? 0.04 : -0.06;
        else if (onGround() && v.y < 0) y = -0.05;
        setDeltaMovement(v.x * keeps, y, v.z * keeps);
        move(MoverType.SELF, getDeltaMovement());
        if (getDeltaMovement().horizontalDistanceSqr() < 1e-5) setDeltaMovement(0, getDeltaMovement().y, 0);
        if (body != null) turn(body.position());
    }

    /** Whoever else is under it is knocked, and it comes off them. */
    private void pass(ServerLevel level) {
        for (Makeshift m : level.getEntitiesOfClass(Makeshift.class, getBoundingBox().inflate(0.1), m -> m != body && !m.isRemoved())) {
            if (!knocked.add(m)) continue;
            Vec3 v = getDeltaMovement(), along = v.multiply(1, 0, 1);
            Knocks.knock(m, along.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : along.normalize(), weight(), body);
            Set<Entity> had = new HashSet<>(knocked);
            fling(new Vec3(-v.x * 0.35, 0.28, -v.z * 0.35), 10);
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
        Vec3 at = position(), v = getDeltaMovement();
        for (int i = 0; i < LOST_AFTER; i++) {
            Vec3 to = at.add(v);
            BlockHitResult hit = level().clip(new ClipContext(at, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() != HitResult.Type.MISS) return hit.getLocation();
            if (v.y < 0 && to.y <= height) return to;
            at = to;
            v = v.add(0, -falls(), 0);
        }
        return at;
    }

    // ---- It is nobody's business but a player's ----

    @Override
    public boolean isPickable() {
        return !isRemoved() && (doing() == FLYING || doing() == LYING);
    }

    /** Easier to hit than it looks. */
    @Override
    public float getPickRadius() {
        return doing() == FLYING ? 0.35f : 0.05f;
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
