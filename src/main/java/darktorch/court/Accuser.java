package darktorch.court;

import darktorch.abyss.Gevurah;
import darktorch.abyss.mob.SquareOn;
import darktorch.court.trial.Arena;
import darktorch.court.trial.Trial;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Accuser, round 4 of Gevurah's trial (gevurah-boss-trial.md section 2). A tall robed prosecutor with a scroll and a branding iron. He keeps his
 * distance and can be hurt only while he reads. What you do in the ring is the charge sheet: each reading has two lines, and one more for every witness
 * you killed since the last (a Seraph counts two), up to six. Each line puts a red mark under you, and 1.5 s later a pillar rises there to the roof.
 * A kill made at three or more Wrath is written in red: its mark follows you for a second. Off the ground for a second when he begins, and one more
 * mark waits where you're heading. From half health, every reading ends "so sworn": his brands flare white and erupt.
 *
 * <p>His routine (boss-behaviour-pass-2026-12-25.md, the Accuser): presiding, he keeps 8 off on the side of the thickest witnesses, so reaching him
 * means crossing them. Reading, he is rooted. Camp his feet and Contempt deals with you. Hurt by a tenth of his health in one reading, he is pressed:
 * the next two he reads standing on one of his brands. From half health, sentencing, he reads beside a brand when he can. With five lines or more he
 * reads the last two together, one mark under you and one 6 blocks ahead of you. Stand still for 4 s when a brand is due and he throws it at you.
 */
public class Accuser extends Monster {
    public static final float HEALTH = 1000, LINE_HEARTS = 5, BRAND_HEARTS = 3, SWEEP_HEARTS = 3, SWORN_HEARTS = 5;
    public static final int KNOCK = 20, OPEN = 14, LINE = 20, HOLD = 20, RISE = 30, STANDS = 20, BRAND_RISE = 14, FOLLOW = 20, LINGER = 10,
            EVERY = 100, EVERY_TWO = 80, BRAND_EVERY = 300, STAMP = 16, TIP = 40, SWING = 14, SWORN = 10, FLARE = 20, MOST_BRANDS = 5, MOST_LINES = 6,
            AIRBORNE = 20, BURST_WINDOW = 40, THROW = 16, THROWN_RISE = 10, STILL = 80, PRESSED_READINGS = 2;
    public static final double KEEP = 8, IN_FROM_EDGE = 4, CONTEMPT = 3, AHEAD = 6, BRAND_R = 1.6;

    public static final int ENTERING = 0, ROLLED = 1, OPENING = 2, READING = 3, HOLDING = 4, STAMPING = 5, TIPPING = 6, SWEEPING = 7, SWEARING = 8, THROWING = 9;

    /** What he wants, as a player would name it after a fight or two. */
    public enum Mood { PRESIDING, READING, CONTEMPT, PRESSED, SENTENCING }

    /** What a line charges you with. */
    public enum Charge { STANDS, WITNESS, WRATH }

    private static final EntityDataAccessor<Integer> DATA_ACTION = SynchedEntityData.defineId(Accuser.class, EntityDataSerializers.INT);
    /** Seals on the rolled scroll: the next reading's lines. */
    private static final EntityDataAccessor<Integer> DATA_SEALS = SynchedEntityData.defineId(Accuser.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_LINE = SynchedEntityData.defineId(Accuser.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CONTEMPT = SynchedEntityData.defineId(Accuser.class, EntityDataSerializers.INT);
    private static final int DYING = 50;

    /** A red mark under someone, and the pillar that comes up there. */
    public static final class Mark {
        public Vec3 at;
        public final double r;
        public final long rise, end;
        final float hearts;
        @Nullable final UUID follow;
        final long followUntil;
        final Set<UUID> hit = new HashSet<>();
        boolean risen;
        @Nullable FireMark drawn;

        Mark(Vec3 at, double r, long rise, float hearts, @Nullable UUID follow, long followUntil) {
            this.at = at;
            this.r = r;
            this.rise = rise;
            this.end = rise + STANDS;
            this.hearts = hearts;
            this.follow = follow;
            this.followUntil = followUntil;
        }
    }

    private int actionTicks, actionStart, seen, lastAction, lastActionAge;
    private float tipped, tippedBefore;
    private long nextReading, nextBrand, airSince = -1;
    private int contempt, pressed;
    private float healthAtOpen;
    private long stillSince = -1;
    @Nullable private Vec3 stillAt, throwAt;
    private boolean paired;
    private boolean formTwo, swornDue, fled;
    private final List<Charge> pending = new ArrayList<>(), lines = new ArrayList<>();
    private final Deque<Vec3> brands = new ArrayDeque<>();
    private final List<Mark> marks = new ArrayList<>();
    /** What is on the floor to be seen, for each brand. */
    private final Map<Vec3, FireMark> branded = new IdentityHashMap<>();
    private final Deque<float[]> recent = new ArrayDeque<>();
    @Nullable private Arena court;
    @Nullable private UUID target;
    private Vec3 home;
    private boolean testHold;

    public Accuser(EntityType<? extends Accuser> type, Level level) {
        super(type, level);
        xpReward = 60;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.MOVEMENT_SPEED, 0.36).add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.ARMOR, 0);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.whenTurning(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ACTION, ENTERING);
        builder.define(DATA_SEALS, 2);
        builder.define(DATA_LINE, -1);
        builder.define(DATA_CONTEMPT, 0);
    }

    public int action() { return entityData.get(DATA_ACTION); }
    public int seals() { return entityData.get(DATA_SEALS); }
    public int line() { return entityData.get(DATA_LINE); }
    public float actionAge(float partial) { return tickCount - actionStart + partial; }
    public boolean formTwo() { return formTwo; }
    public List<Mark> marks() { return List.copyOf(marks); }
    public List<Vec3> brands() { return List.copyOf(brands); }
    public List<Charge> lines() { return List.copyOf(lines); }
    public boolean paired() { return paired; }

    public Mood mood() {
        int a = action();
        if (a == TIPPING || a == SWEEPING) return Mood.CONTEMPT;
        if (a == OPENING || a == READING || a == HOLDING || a == SWEARING) return Mood.READING;
        if (formTwo) return Mood.SENTENCING;
        return pressed > 0 ? Mood.PRESSED : Mood.PRESIDING;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!DATA_ACTION.equals(key)) return;
        lastAction = seen;
        lastActionAge = tickCount - actionStart;
        seen = action();
        actionStart = tickCount;
    }

    /** For drawing: what he did before this and for how long, and how far through his patience you are, from 0 to 1. */
    public int lastAction() { return lastAction; }
    public int lastActionAge() { return lastActionAge; }
    public float contempt(float partial) { return Mth.lerp(partial, tippedBefore, tipped); }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) return;
        tippedBefore = tipped;
        tipped += (entityData.get(DATA_CONTEMPT) / (float) TIP - tipped) * 0.2f;
    }

    /** The paper takes a while to burn up to his hand. */
    @Override
    protected void tickDeath() {
        deathTime++;
        if (deathTime < DYING || level().isClientSide() || isRemoved()) return;
        level().broadcastEntityEvent(this, (byte) 60);
        remove(RemovalReason.KILLED);
    }

    private void act(int a) {
        entityData.set(DATA_CONTEMPT, 0);
        entityData.set(DATA_ACTION, a);
        actionTicks = 0;
        actionStart = tickCount;
    }

    /** Sets him in an arena: he keeps to its floor and his pillars reach its roof. */
    public void court(Arena a) {
        court = a;
    }

    public void accuse(Player p) {
        target = p.getUUID();
    }

    @Nullable
    private ServerPlayer accused(ServerLevel level) {
        if (target == null) {
            Player near = level.getNearestPlayer(this, 48);
            if (near == null || near.isCreative() || near.isSpectator()) return null;
            target = near.getUUID();
        }
        return level.getServer().getPlayerList().getPlayer(target);
    }

    private Vec3 middle() {
        if (court != null) return Vec3.atBottomCenterOf(court.middle);
        if (home == null) home = position();
        return home;
    }

    private double floor() {
        return court != null ? court.floor() : Arena.FLOOR[3];
    }

    private double roof() {
        return court != null ? court.roofY() : middle().y + Arena.ROOF;
    }

    // ---- The charge sheet ----

    /** A witness has been killed: one more line for the next reading (two for a Seraph; red if killed in wrath). */
    public void charged(Player by, Entity killed) {
        Charge c = Gevurah.wrath(by) >= 3 ? Charge.WRATH : Charge.WITNESS;
        pending.add(c);
        if (killed instanceof Seraph) pending.add(Charge.WITNESS);
        entityData.set(DATA_SEALS, Math.min(MOST_LINES, 2 + pending.size()));
        if (level() instanceof ServerLevel level) level.playSound(null, blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.HOSTILE, 1.4f, 0.6f);
    }

    // ---- Each tick ----

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        actionTicks++;
        long now = level.getGameTime();
        ServerPlayer p = accused(level);
        tickMarks(level, now);
        tickBrands(level);
        if (p != null) airSince = p.onGround() || p.isInLiquid() ? -1 : airSince < 0 ? now : airSince;
        if (p != null) {
            // Standing still: within half a block of where you were when you stopped.
            if (stillAt == null || p.position().distanceToSqr(stillAt) > 0.25) {
                stillAt = p.position();
                stillSince = now;
            }
        }
        if (testHold && action() == ROLLED) return;
        // Whatever he is saying, he says it to you.
        if (p != null && (action() == OPENING || action() == READING || action() == HOLDING || action() == SWEARING || action() == TIPPING)) face(p.getEyePosition());
        switch (action()) {
            case ENTERING -> {
                getNavigation().stop();
                if (p != null) {
                    // His back to you, until the third knock.
                    Vec3 away = position().subtract(p.position());
                    setYRot((float) (Mth.atan2(away.z, away.x) * Mth.RAD_TO_DEG) - 90);
                    yBodyRot = yHeadRot = getYRot();
                }
                if (actionTicks % KNOCK == 1 && actionTicks <= KNOCK * 2 + 1) level.playSound(null, blockPosition(), darktorch.abyss.AbyssSounds.BOSS_GAVEL.get(), SoundSource.HOSTILE, 1.5f, 1);
                if (actionTicks > KNOCK * 2) {
                    act(ROLLED);
                    nextReading = now + 40;
                    nextBrand = now + BRAND_EVERY;
                }
            }
            case ROLLED -> rolled(level, p, now);
            case OPENING -> {
                root();
                if (actionTicks >= OPEN) {
                    act(READING);
                    readLine(level, p, now, 0);
                }
            }
            case READING -> {
                root();
                if (actionTicks % LINE == 0) {
                    int next = actionTicks / LINE;
                    if (next < lines.size() - (paired ? 1 : 0)) readLine(level, p, now, next);
                    else act(HOLDING);
                }
            }
            case HOLDING -> {
                root();
                if ((formTwo || swornDue) && actionTicks == HOLD + SWORN - FLARE) level.playSound(null, blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 2f, 1.2f);
                if (actionTicks >= HOLD) shut(level, now);
            }
            case SWEARING -> {
                root();
                if (actionTicks >= SWORN) {
                    for (Vec3 b : brands) marks.add(new Mark(b, 1.6, now, SWORN_HEARTS, null, 0));
                    level.playSound(null, blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2f, 0.5f);
                    act(ROLLED);
                    afterReading(level, now, false);
                }
            }
            case STAMPING -> {
                root();
                if (actionTicks >= STAMP) {
                    brands.addLast(position());
                    while (brands.size() > MOST_BRANDS) brands.removeFirst();
                    level.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.4f, 0.4f);
                    level.playSound(null, blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 1.2f, 0.6f);
                    nextBrand = now + BRAND_EVERY;
                    act(ROLLED);
                }
            }
            case THROWING -> {
                root();
                if (throwAt != null) face(throwAt.add(0, 1, 0));
                if (actionTicks >= THROW) thrown(level, now);
            }
            case TIPPING -> {
                root();
                if (actionTicks >= SWING) sweep(level, p);
            }
            case SWEEPING -> {
                if (actionTicks >= 6) act(ROLLED);
            }
            default -> act(ROLLED);
        }
    }

    private void face(Vec3 at) {
        getLookControl().setLookAt(at);
        Vec3 d = at.subtract(position());
        if (d.horizontalDistanceSqr() < 0.01) return;
        setYRot(Mth.approachDegrees(getYRot(), (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90, 12));
        yBodyRot = yHeadRot = getYRot();
    }

    private void root() {
        getNavigation().stop();
        setDeltaMovement(0, getDeltaMovement().y, 0);
    }

    /** Scroll rolled: he keeps 8 from you on the floor, stands in to read when it's time, and won't have you standing over him. */
    private void rolled(ServerLevel level, @Nullable ServerPlayer p, long now) {
        if (p == null) return;
        getLookControl().setLookAt(p);
        Vec3 mid = middle();
        double fromMid = Math.hypot(getX() - mid.x, getZ() - mid.z), d = distanceTo(p);
        // Contempt: stand within 3 for 2 s and he deals with you.
        contempt = d <= CONTEMPT ? contempt + 1 : 0;
        // Every fourth tick is often enough to see his head tip.
        if (contempt % 4 == 0) entityData.set(DATA_CONTEMPT, contempt);
        if (contempt >= TIP) {
            contempt = 0;
            act(TIPPING);
            return;
        }
        // Stood still for 4 s when a brand is due: he throws it at you instead of stamping it where he stands.
        if (now >= nextBrand && stillSince >= 0 && now - stillSince >= STILL && d >= 4) {
            throwAt = ground(p.position());
            act(THROWING);
            level.playSound(null, blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.2f, 0.5f);
            return;
        }
        // You stand on one of his brands: he looks at it, not at you.
        Vec3 under = brandUnder(p.position());
        if (under != null) getLookControl().setLookAt(under.x, under.y, under.z);
        if (now >= nextReading) {
            // Pressed, he reads from on top of a brand; sentencing, from beside one.
            Vec3 at = pressed > 0 || formTwo ? brandToReadFrom(p) : null;
            if (at != null) at = formTwo && pressed == 0 ? beside(at, p) : at;
            if (at != null && Math.hypot(getX() - at.x, getZ() - at.z) > 1.2) {
                getNavigation().moveTo(at.x, mid.y, at.z, 1.1);
                if (now < nextReading + 80) return;
            }
            if (at == null && fromMid > floor() - IN_FROM_EDGE) {
                getNavigation().moveTo(mid.x, mid.y, mid.z, 1.0);
                return;
            }
            act(OPENING);
            beginReading(level, p, now);
            return;
        }
        if (tickCount % 10 == 0 && d >= KEEP && d < KEEP + 6) {
            // Presiding: round to the side where his witnesses are thickest, so reaching him means crossing them.
            Vec3 w = witnesses(level);
            if (w != null) {
                Vec3 toward = w.subtract(p.position()).multiply(1, 0, 1);
                if (toward.lengthSqr() > 1) {
                    Vec3 to = p.position().add(toward.normalize().scale(KEEP + 1));
                    Vec3 off = to.subtract(mid).multiply(1, 0, 1);
                    if (off.length() > floor() - 2) to = mid.add(off.normalize().scale(floor() - 3));
                    if (to.distanceToSqr(position()) > 9) getNavigation().moveTo(to.x, mid.y, to.z, 0.8);
                }
            }
        }
        if (tickCount % 10 == 0 && d < KEEP) {
            // Away from you, but never off the floor.
            Vec3 away = position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(KEEP - d + 3), to = position().add(away);
            Vec3 off = to.subtract(mid).multiply(1, 0, 1);
            if (off.length() > floor() - 2) {
                // Along the edge instead.
                Vec3 side = new Vec3(-off.z, 0, off.x).normalize().scale(6);
                to = mid.add(off.normalize().scale(floor() - 3)).add(side);
            }
            getNavigation().moveTo(to.x, mid.y, to.z, 1.0);
        }
    }

    /** The middle of his living witnesses, or null if there are none. */
    @Nullable
    private Vec3 witnesses(ServerLevel level) {
        AABB all = court != null ? court.box() : getBoundingBox().inflate(32);
        List<Entity> them = level.getEntities(this, all, e -> e instanceof Mob && e.isAlive() && e.entityTags().contains(Trial.TAG));
        if (them.isEmpty()) return null;
        Vec3 sum = Vec3.ZERO;
        for (Entity e : them) sum = sum.add(e.position());
        return sum.scale(1.0 / them.size());
    }

    @Nullable
    private Vec3 brandUnder(Vec3 at) {
        for (Vec3 b : brands) if (Math.abs(b.x - at.x) <= BRAND_R && Math.abs(b.z - at.z) <= BRAND_R) return b;
        return null;
    }

    /** The brand he reads from: the nearest to him that is in from the edge and not under you. */
    @Nullable
    private Vec3 brandToReadFrom(ServerPlayer p) {
        Vec3 mid = middle(), best = null;
        for (Vec3 b : brands) {
            if (Math.hypot(b.x - mid.x, b.z - mid.z) > floor() - IN_FROM_EDGE || Math.hypot(b.x - p.getX(), b.z - p.getZ()) < 3) continue;
            if (best == null || b.distanceToSqr(position()) < best.distanceToSqr(position())) best = b;
        }
        return best;
    }

    /** Two blocks off the brand, on his side of it from you. */
    private Vec3 beside(Vec3 brand, ServerPlayer p) {
        Vec3 away = brand.subtract(p.position()).multiply(1, 0, 1);
        return away.lengthSqr() < 0.01 ? brand : brand.add(away.normalize().scale(2));
    }

    /** The thrown brand lands where you stood when he drew back, and its pillar comes half a second later. */
    private void thrown(ServerLevel level, long now) {
        if (throwAt != null) {
            brands.addLast(throwAt);
            while (brands.size() > MOST_BRANDS) brands.removeFirst();
            marks.add(new Mark(throwAt, 1.2, now + THROWN_RISE, BRAND_HEARTS, null, 0));
            level.playSound(null, BlockPos.containing(throwAt), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 1.4f, 0.6f);
            level.playSound(null, BlockPos.containing(throwAt), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1f, 0.6f);
        }
        throwAt = null;
        stillSince = -1;
        stillAt = null;
        nextBrand = now + BRAND_EVERY;
        act(ROLLED);
    }

    /** The scroll opens with a snap: the lines are what you have done. */
    private void beginReading(ServerLevel level, ServerPlayer p, long now) {
        lines.clear();
        lines.add(Charge.STANDS);
        lines.add(Charge.STANDS);
        for (Charge c : pending) if (lines.size() < MOST_LINES) lines.add(c);
        pending.clear();
        entityData.set(DATA_SEALS, 2);
        // Five lines or more: the last two are read together.
        paired = lines.size() >= 5;
        healthAtOpen = getHealth();
        if (pressed > 0) pressed--;
        level.playSound(null, blockPosition(), darktorch.abyss.AbyssSounds.BOSS_PARCHMENT.get(), SoundSource.HOSTILE, 1.5f, 1);
        // Off the ground for a full second as he begins: fled the court.
        fled = airSince >= 0 && now - airSince >= AIRBORNE;
    }

    /** One line: a low note, his arm out at you, and a red mark under you. */
    private void readLine(ServerLevel level, @Nullable ServerPlayer p, long now, int n) {
        entityData.set(DATA_LINE, n);
        // One falling note for each line read, in order.
        level.playSound(null, blockPosition(), darktorch.abyss.AbyssSounds.BOSS_VERSE.get(Math.clamp(n, 0, 7)).get(), SoundSource.HOSTILE, 1.5f, 1);
        if (p == null) return;
        Charge c = lines.get(n);
        Vec3 at = ground(p.position());
        boolean onBrand = n == 0 && brands.stream().anyMatch(b -> Math.abs(b.x - p.getX()) <= 1.6 && Math.abs(b.z - p.getZ()) <= 1.6);
        if (c == Charge.WRATH) marks.add(new Mark(at, 1.5, now + FOLLOW + LINGER, LINE_HEARTS, p.getUUID(), now + FOLLOW));
        else marks.add(new Mark(at, n < 2 ? 1.5 : 2.5, now + (onBrand ? BRAND_RISE : RISE), onBrand ? BRAND_HEARTS : LINE_HEARTS, null, 0));
        // Fled the court: one more mark with the first line, where you're heading. It takes no time of its own.
        // Read in pairs: the last two lines at once, one under you and one 6 blocks ahead of you, the way you're facing.
        if (paired && n == lines.size() - 2) {
            Vec3 ahead = Vec3.directionFromRotation(0, p.getYRot()).scale(AHEAD);
            Charge c2 = lines.get(n + 1);
            Vec3 at2 = ground(p.position().add(ahead));
            if (c2 == Charge.WRATH) marks.add(new Mark(at2, 1.5, now + FOLLOW + LINGER, LINE_HEARTS, null, 0));
            else marks.add(new Mark(at2, 2.5, now + RISE, LINE_HEARTS, null, 0));
        }
        if (n == 0 && fled) marks.add(new Mark(ground(p.position().add(p.getDeltaMovement().multiply(1, 0, 1).scale(RISE))), 1.5, now + RISE, LINE_HEARTS, null, 0));
    }

    private Vec3 ground(Vec3 at) {
        return new Vec3(at.x, middle().y, at.z);
    }

    /** The scroll snaps shut. From half health, so sworn. */
    private void shut(ServerLevel level, long now) {
        entityData.set(DATA_LINE, -1);
        // Hurt by a tenth of himself in one reading, he is pressed: the next two he reads from on top of a brand.
        if (healthAtOpen - getHealth() >= getMaxHealth() / 10 - 0.01f) pressed = PRESSED_READINGS;
        level.playSound(null, blockPosition(), SoundEvents.BOOK_PUT, SoundSource.HOSTILE, 1.6f, 1.4f);
        if (formTwo || swornDue) {
            swornDue = false;
            act(SWEARING);
            return;
        }
        act(ROLLED);
        afterReading(level, now, true);
    }

    private void afterReading(ServerLevel level, long now, boolean mayStamp) {
        nextReading = now + (formTwo ? EVERY_TWO : EVERY);
        // No brand in the same breath as a So sworn.
        if (mayStamp && now >= nextBrand) act(STAMPING);
    }

    /** Contempt: side on, the iron across to the far shoulder, then a sweep. 3 hearts, thrown 3 blocks, alight. */
    private void sweep(ServerLevel level, @Nullable ServerPlayer p) {
        act(SWEEPING);
        if (p == null || distanceTo(p) > CONTEMPT + 1.5) return;
        p.hurtServer(level, damageSources().mobAttack(this), Judgment.raw(SWEEP_HEARTS));
        Vec3 away = p.position().subtract(position()).multiply(1, 0, 1).normalize();
        p.setDeltaMovement(away.x * 0.55, 0.32, away.z * 0.55);
        p.needsSync = true;
        p.igniteForSeconds(4);
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.4f, 0.6f);
    }

    // ---- Marks, pillars and brands ----

    private void tickMarks(ServerLevel level, long now) {
        ServerPlayer p = accused(level);
        for (Iterator<Mark> it = marks.iterator(); it.hasNext(); ) {
            Mark m = it.next();
            if (m.follow != null && now < m.followUntil && p != null && p.getUUID().equals(m.follow)) m.at = ground(p.position());
            if (m.drawn == null) m.drawn = FireMark.mark(level, this, m.at, m.r, m.follow != null, m.rise, m.end, roof());
            else if (!m.drawn.position().equals(m.at)) m.drawn.setPos(m.at);
            if (now < m.rise) {
                if ((m.rise - now) % 10 == 0) level.playSound(null, BlockPos.containing(m.at), SoundEvents.FIRE_AMBIENT, SoundSource.HOSTILE, 1.4f, 2f - (m.rise - now) / 30f);
                continue;
            }
            if (!m.risen) {
                m.risen = true;
                Trial.burnPlaced(level, m.at, m.r, roof());
                level.playSound(null, BlockPos.containing(m.at), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2f, 0.6f);
                level.playSound(null, BlockPos.containing(m.at), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1.4f, 0.5f);
            }
            if (now % 4 == 0) level.sendParticles(ParticleTypes.LAVA, m.at.x, m.at.y + 0.2, m.at.z, 2, m.r * 0.5, 0.1, m.r * 0.5, 0);
            AABB column = new AABB(m.at.x - m.r, m.at.y - 1, m.at.z - m.r, m.at.x + m.r, roof(), m.at.z + m.r);
            for (Player hit : level.getEntitiesOfClass(Player.class, column, e -> e.isAlive() && !m.hit.contains(e.getUUID()) && Math.hypot(e.getX() - m.at.x, e.getZ() - m.at.z) <= m.r + e.getBbWidth() / 2)) {
                m.hit.add(hit.getUUID());
                hit.setInvulnerableTime(0);
                hit.damageCooldownTime = 0;
                hit.hurtServer(level, Judgment.by(level, this, this), Judgment.raw(m.hearts));
            }
            if (now >= m.end) it.remove();
        }
    }

    private void tickBrands(ServerLevel level) {
        // Every brand flares white for the second before So sworn: from the end of the held second through the lifted iron.
        boolean flaring = action() == SWEARING || action() == HOLDING && (formTwo || swornDue) && actionTicks >= HOLD + SWORN - FLARE;
        branded.entrySet().removeIf(e -> {
            if (brands.stream().anyMatch(b -> b == e.getKey())) return false;
            e.getValue().discard();
            return true;
        });
        for (Vec3 b : brands) branded.computeIfAbsent(b, at -> FireMark.brand(level, this, at)).flare(flaring);
    }

    // ---- Being hurt ----

    /** Whether the scroll is open, the only time he can be hurt. */
    public boolean open() {
        return action() == READING || action() == HOLDING;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        if (source.getEntity() instanceof ServerPlayer p) target = p.getUUID();
        if (!open()) {
            // Blows ring off the rolled scroll.
            level.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.7f, 1.3f);
            return false;
        }
        long now = level.getGameTime();
        while (!recent.isEmpty() && recent.peekFirst()[0] < now - BURST_WINDOW) recent.removeFirst();
        float taken = 0;
        for (float[] r : recent) taken += r[1];
        // No burst kills: a tenth of his health in any 2 s; and nothing takes him past half until he has sworn.
        amount = Math.min(amount, getMaxHealth() / 10 - taken);
        if (!formTwo) amount = Math.min(amount, getHealth() - getMaxHealth() / 2);
        if (amount <= 0) return false;
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt) recent.addLast(new float[] {now, amount});
        if (!formTwo && getHealth() <= getMaxHealth() / 2 + 0.01f) {
            // The move to form two is itself the first "so sworn".
            formTwo = true;
            swornDue = true;
        }
        return hurt;
    }

    @Override public boolean isPushable() { return false; }
    @Override public void knockback(double power, double x, double z, DamageSource source, float damage, boolean fromEffect) {}
    @Override public boolean fireImmune() { return true; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }

    /** He dies: the paper burns up to his hand, everything he called burns with him, and the gavel knocks once. */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(level() instanceof ServerLevel level)) return;
        level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 2, getZ(), 60, 0.4, 0.6, 0.4, 0.05);
        level.playSound(null, blockPosition(), darktorch.abyss.AbyssSounds.BOSS_GAVEL.get(), SoundSource.HOSTILE, 1.5f, 1);
        AABB all = court != null ? court.box() : getBoundingBox().inflate(48);
        for (Entity e : level.getEntities(this, all, e -> e instanceof Mob && e.isAlive() && (e.entityTags().contains(Trial.TAG) || Gevurah.burner(e)))) {
            level.sendParticles(ParticleTypes.FLAME, e.getX(), e.getY() + 1, e.getZ(), 30, 0.3, 0.6, 0.3, 0.04);
            e.discard();
        }
        marks.clear();
        brands.clear();
    }

    // ---- For the tests ----

    public void hold(boolean held) { testHold = held; }
    /** Skips his entrance and opens the scroll at once. */
    public void readNow() {
        if (!(level() instanceof ServerLevel level)) return;
        ServerPlayer p = accused(level);
        if (p == null) return;
        act(OPENING);
        beginReading(level, p, level.getGameTime());
    }
    public void skipEntrance() {
        act(ROLLED);
        if (level() instanceof ServerLevel level) nextBrand = level.getGameTime() + BRAND_EVERY;
    }
    /** Makes a brand due now, as if 15 s had passed. */
    public void brandDue() { nextBrand = 0; }
    public int pressed() { return pressed; }
    /** No reading for this long. */
    public void restFor(int ticks) { if (level() instanceof ServerLevel level) nextReading = level.getGameTime() + ticks; }
    /** Stamps a brand where he stands, at once. */
    public void brandNow(Vec3 at) { brands.addLast(at); }
}
