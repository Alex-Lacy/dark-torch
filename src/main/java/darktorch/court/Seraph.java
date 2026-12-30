package darktorch.court;

import darktorch.abyss.mob.SquareOn;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import javax.annotation.Nullable;

/**
 * The Seraph (gevurah-boss-seraph.md, draft 2): six burning wings, two over its face, two over its feet, two to fly.
 * Three things only. The dive down a burning line, which you can strike it out of; the coal, which sticks, and which
 * cleanses whoever it bursts on and lets them look at it a while; and, from half health, the face you must not look at.
 *
 * <p>PROVISIONAL numbers, for Balance: everything under Tuning. Hearts are hearts through full enchanted netherite.
 *
 * <p>Its routine (boss-behaviour-pass-2026-12-25.md, the Seraph). Attending, it circles high. You on open ground: the dive. You standing still or
 * under cover: the coal, which arcs in. Two or more creatures within 6 of each other: it comes down and sets the coal among them, and that coal
 * waits 4 s and bursts twice as wide. Shamed after a stun, it climbs to 16 to 18 blocks for 6 s and opens with a coal. Unveiled, it circles lower
 * and tighter and drifts slowly toward where you look. A coal bursts on you and it holds still in the air for a second.
 */
public class Seraph extends Monster {
    // ---- Tuning ----
    static final double HEALTH = 200, HEIGHT_LOW = 10, HEIGHT_HIGH = 14, REACH = 32, NOTICE = 40;
    static final float MOST_BLOW = 40, DIVE_HEARTS = 6, GAZE_HEARTS = 1;
    /** Ticks: the line to the dive; the sword's window before it arrives; stunned; the climb after; the coal's warning; unveiling. */
    public static final int DIVE_AT = 34, WINDOW = 8, STUN = 60, CLIMB_TICKS = 40, COAL_WARN = 20, UNVEIL = 30, BARE_GRACE = 20, LOOK = 10, BURNS = 80;
    static final int DIVE_EVERY = 160, COAL_EVERY = 120, SHAMED = 120, LAY_MOST = 50, STILL = 40, PAUSE = 20;
    static final double SHAMED_LOW = 16, SHAMED_HIGH = 18, BARE_UP = 10, BARE_RING = 5, DRIFT = 0.1, CROWD = 6;
    /** Blocks a tick in the dive (25 a second), and how far each side of its point the line reaches. */
    static final double SPEED = 1.25, LINE_BACK = 14, LINE_ON = 14;

    public static final int CIRCLE = 0, LINE = 1, DIVE = 2, STUNNED = 3, CLIMB = 4, COAL = 5, UNVEILING = 6, FOLDING = 7, LAYING = 9;

    /** What it is about, as a player would name it. */
    public enum Mood { ATTENDING, FALLEN, SHAMED, UNVEILED }
    /** For the client only: the dive once its flying wings have snapped wide. */
    public static final int SNAP = 8;
    /** Ticks it takes to fold up and go out when it dies. */
    static final int DYING = 50;

    private static final EntityDataAccessor<Integer> DATA_ACTION = SynchedEntityData.defineId(Seraph.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_BARE = SynchedEntityData.defineId(Seraph.class, EntityDataSerializers.BOOLEAN);
    /** Its flying wings have snapped wide: it is 0.4 s from the nearest player on the line. */
    private static final EntityDataAccessor<Boolean> DATA_SNAP = SynchedEntityData.defineId(Seraph.class, EntityDataSerializers.BOOLEAN);

    private int actionTicks, actionStart, lastAction;
    private long nextDive, nextCoal, bareFrom = Long.MAX_VALUE;
    private UUID target;
    private Vec3 from, to, burnFrom, burnTo;
    private long burnUntil;
    private final Set<UUID> struck = new HashSet<>(), swinging = new HashSet<>();
    private final Map<UUID, Long> swung = new HashMap<>();
    private final Map<UUID, Integer> looked = new HashMap<>();
    private SeraphCoal coal;
    private boolean held;
    private long shamedUntil = -1, pausedUntil = -1, stillSince = -1;
    @Nullable private Vec3 stillAt, layAt;
    /** For the client: what it is seen doing, since when, and what it did before that and for how long. */
    private int move, moveStart, lastMove, lastMoveAge;

    public Seraph(EntityType<? extends Seraph> type, Level level) {
        super(type, level);
        setNoGravity(true);
        xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.FOLLOW_RANGE, NOTICE).add(Attributes.FLYING_SPEED, 0.6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.always(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ACTION, CIRCLE);
        builder.define(DATA_BARE, false);
        builder.define(DATA_SNAP, false);
    }

    public int action() { return entityData.get(DATA_ACTION); }
    /** Its face wings are open. */
    public boolean bare() { return entityData.get(DATA_BARE); }
    public boolean snapped() { return entityData.get(DATA_SNAP); }

    public Mood mood() {
        if (action() == STUNNED) return Mood.FALLEN;
        if (level() instanceof ServerLevel l && l.getGameTime() < shamedUntil) return Mood.SHAMED;
        return bare() ? Mood.UNVEILED : Mood.ATTENDING;
    }

    /** A coal of its own has burst on someone: it holds still for a second. */
    void coalBurst(long now) {
        pausedUntil = now + PAUSE;
    }
    public float actionAge(float partial) { return tickCount - actionStart + partial; }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_ACTION.equals(key)) actionStart = tickCount;
        if (DATA_ACTION.equals(key) || DATA_SNAP.equals(key)) {
            int next = action() == DIVE && snapped() ? SNAP : action();
            if (next == move) return;
            lastMove = move;
            lastMoveAge = tickCount - moveStart;
            move = next;
            moveStart = tickCount;
        }
    }

    public int move() { return move; }
    public float moveAge(float partial) { return tickCount - moveStart + partial; }
    public int lastMove() { return lastMove; }
    public int lastMoveAge() { return lastMoveAge; }

    /** It folds its wings round itself and goes out, which takes longer than most deaths. */
    @Override
    protected void tickDeath() {
        deathTime++;
        if (deathTime < DYING || level().isClientSide() || isRemoved()) return;
        level().broadcastEntityEvent(this, (byte) 60);
        remove(RemovalReason.KILLED);
    }

    private void act(int a) {
        lastAction = action();
        entityData.set(DATA_ACTION, a);
        entityData.set(DATA_SNAP, false);
        actionTicks = 0;
        actionStart = tickCount;
        setNoGravity(a != STUNNED);
    }

    @Override public boolean isPushable() { return false; }
    @Override public void knockback(double power, double x, double z, DamageSource source, float damage, boolean fromEffect) {}
    @Override public boolean causeFallDamage(double distance, float multiplier, DamageSource source) { return false; }
    @Override protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}
    @Override public boolean fireImmune() { return true; }

    @Override
    public void travel(Vec3 input) {
        move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        if (action() == STUNNED) setDeltaMovement(getDeltaMovement().multiply(0.6, 1, 0.6).add(0, -0.08, 0));
        else setDeltaMovement(getDeltaMovement().scale(0.8));
    }

    // ---- Each tick ----

    @Override
    protected void customServerAiStep(ServerLevel level) {
        darktorch.music.MusicNet.quiet(this);
        super.customServerAiStep(level);
        actionTicks++;
        long now = level.getGameTime();
        if (coal != null && coal.isRemoved()) coal = null;
        swings(level, now);
        burning(level, now);
        if (bare()) gaze(level, now);
        if (!bare() && getHealth() <= getMaxHealth() / 2 && action() != STUNNED && action() != LINE && action() != DIVE && action() != UNVEILING) act(UNVEILING);
        ServerPlayer t = target(level);
        switch (action()) {
            case LINE -> line(level, t);
            case DIVE -> dive(level, now);
            case STUNNED -> { if (actionTicks >= STUN) act(CLIMB); }
            case CLIMB -> climb(level, t, now);
            case COAL -> coal(level, t, now);
            case UNVEILING -> unveil(level, now);
            case LAYING -> lay(level, now);
            default -> circle(level, t, now);
        }
        if (tickCount % 20 == 0) level.playSound(null, blockPosition(), darktorch.abyss.AbyssSounds.BOSS_WING_BEAT.get(), SoundSource.HOSTILE, 1, 1.15f);
    }

    private ServerPlayer target(ServerLevel level) {
        if (target != null && level.getPlayerByUUID(target) instanceof ServerPlayer p && p.isAlive() && !p.isSpectator() && !p.isCreative() && p.distanceTo(this) < NOTICE * 1.5) return p;
        target = null;
        ServerPlayer best = null;
        for (ServerPlayer p : level.getPlayers(p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && p.distanceTo(this) < NOTICE))
            if (best == null || p.distanceToSqr(this) < best.distanceToSqr(this)) best = p;
        if (best != null) target = best.getUUID();
        return best;
    }

    /** At rest it circles 10 to 14 blocks above whoever it hunts, and chooses. */
    private void circle(ServerLevel level, ServerPlayer t, long now) {
        if (held) {
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        if (t == null) {
            setDeltaMovement(getDeltaMovement().add(0, Math.sin(tickCount / 20.0) * 0.01, 0));
            return;
        }
        if (now < pausedUntil) {
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        if (stillAt == null || t.position().distanceToSqr(stillAt) > 0.25) {
            stillAt = t.position();
            stillSince = now;
        }
        double angle = tickCount / 60.0 + getId();
        double wave = 0.5 + 0.5 * Math.sin(tickCount / 47.0);
        boolean shamed = now < shamedUntil;
        double up = shamed ? SHAMED_LOW + (SHAMED_HIGH - SHAMED_LOW) * wave : bare() ? BARE_UP : HEIGHT_LOW + (HEIGHT_HIGH - HEIGHT_LOW) * wave;
        double ring = bare() ? BARE_RING : 8;
        Vec3 want = t.position().add(Math.cos(angle) * ring, up, Math.sin(angle) * ring);
        if (bare()) {
            // Unveiled, it drifts toward where you look, slowly and at its own height: looking up costs more.
            Vec3 look = t.getLookAngle().multiply(1, 0, 1);
            if (look.lengthSqr() > 0.01) want = want.add(look.normalize().scale(6));
            steer(want, DRIFT * 3);
        } else steer(want, 0.5);
        look(t.position());
        if (actionTicks < 20) return;
        boolean still = now - stillSince >= STILL, covered = covered(level, t);
        Vec3 crowd = coal == null ? crowd(level) : null;
        if (crowd != null && now >= nextCoal) {
            layAt = crowd;
            act(LAYING);
        } else if (now >= nextDive && coal == null && !still && !covered && !shamed) act(LINE);
        else if (now >= nextCoal && (still || covered || shamed || now >= nextDive)) act(COAL);
    }

    /** Something solid over your head within 6 blocks. */
    private static boolean covered(ServerLevel level, ServerPlayer t) {
        BlockPos at = t.blockPosition().above(2);
        for (int k = 0; k < 6; k++) if (!level.getBlockState(at.above(k)).isAir()) return true;
        return false;
    }

    /** Where two or more creatures stand within 6 of each other on the ground: the middle of the first such pair it finds, or null. */
    @Nullable
    private Vec3 crowd(ServerLevel level) {
        List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(REACH), e -> e.isAlive() && !(e instanceof Seraph) && (e.onGround() || e instanceof Player)
                && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));
        for (int i = 0; i < near.size(); i++)
            for (int j = i + 1; j < near.size(); j++)
                if (near.get(i).distanceTo(near.get(j)) <= CROWD && (near.get(i) instanceof Player || near.get(j) instanceof Player))
                    return near.get(i).position().add(near.get(j).position()).scale(0.5);
        return null;
    }

    /** It comes down to lay the coal among them: the tongs do not throw. Then it climbs away. */
    private void lay(ServerLevel level, long now) {
        if (layAt == null) {
            act(CIRCLE);
            return;
        }
        Vec3 over = layAt.add(0, 3, 0);
        steer(over, 0.6);
        look(layAt);
        if (actionTicks == 1) level.playSound(null, blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1.5f, 1.0f);
        if (position().distanceToSqr(over) > 2.25 && actionTicks < LAY_MOST) return;
        coal = SeraphCoal.laid(level, this, layAt);
        nextCoal = now + COAL_EVERY;
        nextDive = Math.max(nextDive, now + 60);
        layAt = null;
        act(CLIMB);
    }

    private void steer(Vec3 want, double speed) {
        Vec3 go = want.subtract(position());
        double d = go.length();
        if (d > 0.01) setDeltaMovement(getDeltaMovement().scale(0.5).add(go.scale(Math.min(speed, d) / d * 0.5)));
    }

    private void look(Vec3 at) {
        Vec3 d = at.subtract(position());
        setYRot((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90);
        yBodyRot = yHeadRot = getYRot();
    }

    // ---- The dive ----

    /** It hangs at one end of its line; a burning line runs from it through where you stand; three notes and a rest. */
    private void line(ServerLevel level, ServerPlayer t) {
        if (actionTicks == 1) {
            if (t == null) {
                act(CIRCLE);
                return;
            }
            Vec3 at = t.position();
            Vec3 dir = at.subtract(position()).multiply(1, 0, 1);
            if (dir.lengthSqr() < 0.01) dir = new Vec3(1, 0, 0);
            dir = dir.normalize();
            from = at.subtract(dir.scale(LINE_BACK)).add(0, 1, 0);
            to = end(level, from, dir, LINE_BACK + LINE_ON);
            struck.clear();
            swung.clear();
        }
        if (from == null) {
            act(CIRCLE);
            return;
        }
        // To its end of the line, quickly, and hang there.
        if (actionTicks <= 10) setPos(position().lerp(from, actionTicks / 10.0));
        else {
            setPos(from);
            setDeltaMovement(Vec3.ZERO);
        }
        look(to);
        if (actionTicks % 2 == 0) drawLine(level, ParticleTypes.FLAME, 0.7);
        if (actionTicks == 8 || actionTicks == 16 || actionTicks == 24)
            level.playSound(null, BlockPos.containing(from), darktorch.abyss.AbyssSounds.BOSS_SERAPH_NOTE.get(actionTicks / 8 - 1).get(), SoundSource.HOSTILE, 2.5f, 1f);
        if (actionTicks >= DIVE_AT) {
            act(DIVE);
            level.playSound(null, blockPosition(), SoundEvents.ELYTRA_FLYING, SoundSource.HOSTILE, 2f, 1.6f);
        }
    }

    /** Where the line stops: at its full length, or at the first of the island's walls more than a block high. */
    private static Vec3 end(ServerLevel level, Vec3 from, Vec3 dir, double length) {
        for (double d = 1; d <= length; d += 0.5) {
            Vec3 at = from.add(dir.scale(d));
            BlockPos b = BlockPos.containing(at);
            if (solid(level, b) && solid(level, b.above())) return from.add(dir.scale(Math.max(0, d - 1)));
        }
        return from.add(dir.scale(length));
    }

    private static boolean solid(ServerLevel level, BlockPos b) {
        return !level.getBlockState(b).getCollisionShape(level, b).isEmpty();
    }

    private void drawLine(ServerLevel level, net.minecraft.core.particles.SimpleParticleType p, double density) {
        Vec3 a = from, b = to;
        Vec3 dir = b.subtract(a).normalize(), side = new Vec3(-dir.z, 0, dir.x);
        double len = a.distanceTo(b);
        for (double d = 0; d < len; d += 1 / density)
            for (int s = -1; s <= 1; s += 2) {
                Vec3 at = a.add(dir.scale(d)).add(side.scale(s * 0.5)).add(0, -0.9, 0);
                level.sendParticles(p, at.x, at.y, at.z, 1, 0.05, 0.02, 0.05, 0.002);
            }
    }

    /** Down the line at 25 blocks a second, a block above the ground. Strike it in the dive and it falls. */
    private void dive(ServerLevel level, long now) {
        Vec3 dir = to.subtract(from).normalize();
        Vec3 next = position().add(dir.scale(SPEED));
        boolean end = next.distanceToSqr(from) >= to.distanceToSqr(from);
        if (end) next = to;
        setPos(next);
        setDeltaMovement(Vec3.ZERO);
        look(to);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() - 0.5, getZ(), 4, 0.4, 0.1, 0.4, 0.02);
        // The crack: 0.4 s before it reaches the nearest player ahead on the line.
        if (!snapped())
            for (ServerPlayer p : onLine(level)) {
                double ahead = p.position().subtract(position()).dot(dir);
                if (ahead > 0 && ahead <= SPEED * WINDOW) {
                    entityData.set(DATA_SNAP, true);
                    level.playSound(null, blockPosition(), darktorch.abyss.AbyssSounds.BOSS_WING_SNAP.get(), SoundSource.HOSTILE, 1.5f, 1);
                    break;
                }
            }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.9, 0.5, 0.9), e -> e != this && e.isAlive() && !(e instanceof Seraph))) {
            if (!struck.add(e.getUUID())) continue;
            if (e instanceof ServerPlayer p && answered(p, now)) {
                // A sword swung in the last moment, standing in its way: it is struck out of the air.
                level.playSound(null, blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 2f, 0.6f);
                stun(level);
                return;
            }
            e.damageCooldownTime = 0;
            e.hurtServer(level, Judgment.by(level, this, this), Judgment.raw(DIVE_HEARTS));
            Vec3 side = new Vec3(-dir.z, 0, dir.x);
            if (side.dot(e.position().subtract(position())) < 0) side = side.reverse();
            e.push(side.x * 1.1, 0.4, side.z * 1.1);
            e.needsSync = true;
        }
        if (end) {
            burnFrom = from;
            burnTo = to;
            burnUntil = now + BURNS;
            act(CLIMB);
        }
    }

    private List<ServerPlayer> onLine(ServerLevel level) {
        return level.getPlayers(p -> p.isAlive() && !p.isSpectator() && from != null && distanceToLine(p.position()) <= 1.3);
    }

    private double distanceToLine(Vec3 v) {
        Vec3 d = to.subtract(from);
        double t = Mth.clamp(v.subtract(from).dot(d) / d.lengthSqr(), 0, 1);
        Vec3 near = from.add(d.scale(t));
        return Math.hypot(v.x - near.x, v.z - near.z) + Math.max(0, Math.abs(v.y + 1 - near.y) - 2);
    }

    /** Whether this player swung a sword in the last 0.4 s, standing on the line. */
    private boolean answered(ServerPlayer p, long now) {
        Long at = swung.get(p.getUUID());
        return at != null && now - at <= WINDOW && p.getMainHandItem().is(ItemTags.SWORDS) && distanceToLine(p.position()) <= 1.3;
    }

    /** Notes when each player near it begins a swing. */
    private void swings(ServerLevel level, long now) {
        if (action() != LINE && action() != DIVE) return;
        for (ServerPlayer p : level.getPlayers(p -> p.distanceToSqr(this) < 48 * 48)) {
            boolean now_ = p.isSwinging();
            if (now_ && !swinging.contains(p.getUUID())) swung.put(p.getUUID(), now);
            if (now_) swinging.add(p.getUUID());
            else swinging.remove(p.getUUID());
        }
    }

    /** For a test, or anything else that knows a player has just swung. */
    public void swungBy(ServerPlayer p) {
        swung.put(p.getUUID(), level().getGameTime());
    }

    private void stun(ServerLevel level) {
        act(STUNNED);
        setDeltaMovement(0, -0.3, 0);
        level.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.8f, 0.5f);
        level.sendParticles(ParticleTypes.LAVA, getX(), getY() + 1, getZ(), 12, 0.6, 0.6, 0.6, 0.1);
    }

    /** The line burns behind it for 4 seconds: ordinary fire. */
    private void burning(ServerLevel level, long now) {
        if (burnFrom == null || now > burnUntil) return;
        Vec3 keepFrom = from, keepTo = to;
        from = burnFrom;
        to = burnTo;
        if (now % 3 == 0) drawLine(level, ParticleTypes.FLAME, 0.5);
        if (now % 10 == 0)
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(burnFrom, burnTo).inflate(1.5, 2, 1.5), e -> e != this && distanceToLine(e.position()) <= 1.1))
                e.igniteForSeconds(3);
        from = keepFrom;
        to = keepTo;
    }

    /** A slow climb back to height over 2 seconds: a bowman's opening. */
    private void climb(ServerLevel level, ServerPlayer t, long now) {
        // Up from a stun it is shamed: higher than usual for 6 s, and it opens with a coal, never a dive.
        if (actionTicks == 1 && lastAction == STUNNED) {
            shamedUntil = now + SHAMED;
            nextCoal = now + CLIMB_TICKS;
        }
        Vec3 up = t != null ? new Vec3(getX(), t.getY() + (now < shamedUntil ? SHAMED_LOW : HEIGHT_LOW), getZ()) : position().add(0, 0.2, 0);
        steer(up, 0.25);
        if (actionTicks >= CLIMB_TICKS) {
            nextDive = Math.max(now + DIVE_EVERY, shamedUntil);
            act(CIRCLE);
        }
    }

    // ---- The coal ----

    /** The two wings over its feet part; a coal in tongs, then thrown in an arc at where you are. */
    private void coal(ServerLevel level, ServerPlayer t, long now) {
        if (t == null) {
            act(CIRCLE);
            return;
        }
        setDeltaMovement(getDeltaMovement().scale(0.5));
        look(t.position());
        if (actionTicks == 1) level.playSound(null, blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1.5f, 1.4f);
        if (actionTicks < COAL_WARN) return;
        coal = SeraphCoal.thrown(level, this, t.position().add(t.getKnownMovement().scale(10)));
        nextCoal = now + COAL_EVERY;
        // Never a dive while a coal is live, and not straight after.
        nextDive = Math.max(nextDive, now + 40);
        act(CIRCLE);
    }

    public boolean coalLive() {
        return coal != null && !coal.isRemoved();
    }

    // ---- The face ----

    /** The two wings over its face tremble and open; one second more, the bare face does no harm. */
    private void unveil(ServerLevel level, long now) {
        setDeltaMovement(getDeltaMovement().scale(0.5));
        if (actionTicks == 1) level.playSound(null, blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2.5f, 1.8f);
        if (actionTicks < UNVEIL) return;
        entityData.set(DATA_BARE, true);
        bareFrom = now + BARE_GRACE;
        act(CIRCLE);
    }

    /** Whether looking at it now burns: bare, past its first second, not stunned, and not turned down a dive's line. */
    public boolean burnsToLook() {
        return bare() && level().getGameTime() >= bareFrom && action() != STUNNED && action() != LINE && action() != DIVE && action() != UNVEILING;
    }

    /** Half a second with your crosshair on it, and you are alight, and lose a heart a second while you look. */
    private void gaze(ServerLevel level, long now) {
        if (!burnsToLook()) {
            looked.clear();
            return;
        }
        if (now % 40 == 0) level.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.5f, 2f);
        for (ServerPlayer p : level.getPlayers(p -> p.isAlive() && !p.isSpectator() && p.distanceToSqr(this) < 64 * 64)) {
            if (!looking(level, p) || p.hasEffect(Court.CLEANSED)) {
                looked.remove(p.getUUID());
                continue;
            }
            int t = looked.merge(p.getUUID(), 1, Integer::sum);
            if (t == LOOK - 3) level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 3f, 2f);
            if (t >= LOOK && (t - LOOK) % 20 == 0) {
                p.igniteForSeconds(3);
                p.damageCooldownTime = 0;
                p.hurtServer(level, Judgment.by(level, this, this), Judgment.raw(GAZE_HEARTS));
            }
        }
    }

    /** Where a player looks. A test can say instead: the test server turns a player without a client back to face ahead. */
    public static java.util.function.Function<Player, Vec3> VIEW = Player::getLookAngle;

    /** Why {@link #looking} says what it does: for a test that fails. */
    public String lookReport(ServerLevel level, Player p) {
        Vec3 eye = p.getEyePosition(), view = VIEW.apply(p);
        AABB body = getBoundingBox().inflate(1.2, 0.4, 1.2);
        var hit = body.clip(eye, eye.add(view.scale(64)));
        StringBuilder r = new StringBuilder("view " + view + " body " + body + " hit " + hit);
        double far = hit.map(eye::distanceTo).orElse(0.0);
        for (double d = 0.5; d < far; d += 0.5) {
            BlockPos b = BlockPos.containing(eye.add(view.scale(d)));
            if (level.getBlockState(b).canOcclude()) return r + " hidden by " + level.getBlockState(b) + " at " + d;
        }
        return r.toString();
    }

    /** The crosshair on any part of it, wings and all. A pumpkin, a spyglass or glass between make no difference. */
    public boolean looking(ServerLevel level, Player p) {
        Vec3 eye = p.getEyePosition(), view = VIEW.apply(p);
        AABB body = getBoundingBox().inflate(1.2, 0.4, 1.2);
        var hit = body.clip(eye, eye.add(view.scale(64)));
        if (hit.isEmpty() && !body.contains(eye)) return false;
        double far = hit.map(eye::distanceTo).orElse(0.0);
        // Only what light can't pass hides it.
        for (double d = 0.5; d < far; d += 0.5) {
            BlockPos b = BlockPos.containing(eye.add(view.scale(d)));
            if (level.getBlockState(b).canOcclude()) return false;
        }
        return true;
    }

    // ---- Damage ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        if (action() == UNVEILING) return false;
        Entity by = source.getEntity();
        // From further than 32 blocks it can't be hurt, and it comes for whoever tried.
        if (by instanceof ServerPlayer p && p.distanceTo(this) > REACH) {
            target = p.getUUID();
            return false;
        }
        if (by instanceof ServerPlayer p) target = p.getUUID();
        boolean diving = action() == DIVE || action() == LINE && actionTicks > DIVE_AT - 10;
        if (diving && (source.getDirectEntity() instanceof Projectile || by instanceof Player && source.getDirectEntity() == by)) stun(level);
        if (bare()) amount *= 2;
        amount = Math.min(amount, MOST_BLOW);
        // Until the face is bare, nothing takes it below half.
        if (!bare()) amount = Math.min(amount, getHealth() - getMaxHealth() / 2);
        if (amount <= 0) return false;
        return super.hurtServer(level, source, amount);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        spawnAtLocation(level, new ItemStack(Court.COAL_ITEM.get()));
        level.sendParticles(ParticleTypes.ASH, getX(), getY() + 1, getZ(), 60, 0.6, 1, 0.6, 0.02);
        level.sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1, getZ(), 30, 0.5, 1, 0.5, 0.02);
        level.playSound(null, blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 1.5f, 0.6f);
    }

    // ---- Saving ----

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putBoolean("Bare", bare());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        entityData.set(DATA_BARE, in.getBooleanOr("Bare", false));
        if (bare()) bareFrom = 0;
    }

    // ---- For the tests ----

    /** Stops it choosing, so a test can do one thing at a time. */
    public void hold(boolean held) { this.held = held; }
    public void lineUp() { act(LINE); }
    public void throwCoal() { act(COAL); }
    /** Struck out of the air, as if by a sword in time. */
    public void stunNow() { if (level() instanceof ServerLevel level) stun(level); }
    public int ticksInAction() { return actionTicks; }
    public void target(Player p) { target = p.getUUID(); }
    /** Opens its face at once, past the first harmless second. */
    public void unveilNow() {
        entityData.set(DATA_BARE, true);
        bareFrom = level().getGameTime();
        act(CIRCLE);
    }
}
