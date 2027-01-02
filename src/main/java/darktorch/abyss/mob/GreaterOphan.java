package darktorch.abyss.mob;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.WheelEyeBlock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Greater Ophan, Chokmah's miniboss: a wheel of three burning rings asleep over the hub of a broken wheel. Two of the
 * wheel's own eyes, out along the fighting ring, are its Warding Eyes: while any of them watches it, nothing can hurt it.
 * Shut them all and it is unwatched for 10 s. It has two of the Lesser Ophanim's attacks, one that aims and one that
 * moves, each built half again as big and half again as slow to come, and nothing it does pushes you off the band sideways.
 */
public class GreaterOphan extends Monster {
    public static final double HEALTH = 400;
    /** How high over the hub's floor it hangs, and how high it sinks to when unwatched. */
    public static final double HOVER = 5, SUNK = 2;
    public static final float EYE_HEALTH = 20;
    public static final int SHUT = 600, UNWATCHED = 200, SINK = 30, RISE = 30, EVERY = 100, BOTH_GAP = 20, BOTH_REST = 120;
    public static final double WAKE = 20, EYE_REACH = 32, STEAL = 3, BURN = 1.5, FIGHT = 48;
    public static final int BURN_PLACED = 80, FORGET = 600;
    /** The Lesser Ophan's warnings and reach, half again. */
    public static final int GAZE_LOCK = 36, GAZE_FIRE = 48, EMBER = 30, GRACE_RISE = 24, GRACE_HANG = 12, SUNS = 51, PULL_WARN = 30, PULL = 60;
    public static final float GAZE_DAMAGE = 18, SLAM_DAMAGE = 15, SUN_DAMAGE = 18;
    public static final double GAZE_REACH = 45, SLAM_REACH = 10.5, SUN_SPREAD = 6.75, SUN_SIZE = 2.7, PULL_REACH = 21, PULL_TUG = 0.085, SLAM_PUSH = 0.5;

    public static final LesserOphan.Kind[] AIMS = {LesserOphan.Kind.GAZE, LesserOphan.Kind.EMBER, LesserOphan.Kind.SUNFALL};
    public static final LesserOphan.Kind[] MOVES = {LesserOphan.Kind.PULL, LesserOphan.Kind.GRACE};

    // What it is doing, for the model and the tests.
    public static final int ASLEEP = 0, AWAKE = 1, SINKING = 2, UNWATCHED_NOW = 3, RISING = 4;
    /** Nothing starts in the second after an eye shuts; alarmed, it comes along the band to within 8 of you. */
    public static final int AFTER_SHUT = 20;
    public static final double ALARM_NEAR = 8, AT_EYE = 4;

    /** What it is about, as a player would name it (boss-behaviour-pass-2026-12-25.md, the Greater Ophan). */
    public enum Mood { NESTING, WATCHED, ALARMED, UNWATCHED }
    /** Its rings: turning, lined up face-on (about to aim), tumbling (about to move you), dead still (unwatched). */
    public static final int TURNING = 0, FACE_ON = 1, TUMBLING = 2, STILL = 3;

    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(GreaterOphan.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_POSTURE = SynchedEntityData.defineId(GreaterOphan.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PAIR = SynchedEntityData.defineId(GreaterOphan.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FORM = SynchedEntityData.defineId(GreaterOphan.class, EntityDataSerializers.INT);

    /** Its Warding Eyes that are watching it now, 0 where there is none. */
    @SuppressWarnings("unchecked")
    private static final EntityDataAccessor<Long>[] DATA_WATCHED = new EntityDataAccessor[] {SynchedEntityData.defineId(GreaterOphan.class, EntityDataSerializers.LONG),
            SynchedEntityData.defineId(GreaterOphan.class, EntityDataSerializers.LONG), SynchedEntityData.defineId(GreaterOphan.class, EntityDataSerializers.LONG)};

    /** The thread of light from one of its Warding Eyes, as it is drawn: how far it has grown, and how far it has snapped back since the eye shut. */
    public static final class Thread {
        public @Nullable BlockPos from;
        public float grown, gone, lastGrown, lastGone;
    }

    /** On the client only: its threads, and how long its rings have been giving the warning they give now. */
    public final Thread[] threads = {new Thread(), new Thread(), new Thread()};
    public int warned;

    /** What its rings are seen to do, on the client only: this, since that tick, and what they did before. */
    public enum Show { ASLEEP, WAKE, TURNING, FACE_ON, TUMBLING, LOOSE, DRAW, SINK, UNWATCHED, RISE, DEATH }

    public Show show, shown;
    public int showSince, shownSince;

    /** One of its Warding Eyes. */
    public static final class Ward {
        public final BlockPos pos;
        float health = EYE_HEALTH;
        long shutUntil = -1;
        boolean stolen;

        Ward(BlockPos pos) {
            this.pos = pos;
        }

        public boolean shut(long now) {
            return stolen || shutUntil > now;
        }
    }

    private BlockPos home = BlockPos.ZERO;
    private Vec3 middle = Vec3.ZERO, normal = new Vec3(0, 1, 0);
    private double radius = 30;
    private List<BlockPos> spots = new ArrayList<>();
    private final List<Ward> wards = new ArrayList<>();
    private List<BlockPos> lastWards = new ArrayList<>();
    private final Map<BlockPos, Long> placed = new HashMap<>();
    private int stateTicks, spell, lonely, rest = 60, act = -1, second = -1;
    private float spellFloor;
    private boolean aimNext = true, testHold, bypass;
    private LesserOphan.Kind acting;
    private Vec3 aim = Vec3.ZERO, land = Vec3.ZERO;
    private final List<Vec3> marks = new ArrayList<>();
    private double wave = -1;
    private int shutCount;
    private long lastShut = -100;
    private boolean alarmed;

    public GreaterOphan(EntityType<? extends GreaterOphan> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
        xpReward = 80;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.ARMOR, 0).add(Attributes.FOLLOW_RANGE, FIGHT).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.whenTurning(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_STATE, ASLEEP);
        builder.define(DATA_POSTURE, TURNING);
        builder.define(DATA_PAIR, 0);
        builder.define(DATA_FORM, 1);
        for (EntityDataAccessor<Long> each : DATA_WATCHED) builder.define(each, 0L);
    }

    // ---- What it is ----

    public int state() { return entityData.get(DATA_STATE); }
    public int posture() { return entityData.get(DATA_POSTURE); }
    public int form() { return entityData.get(DATA_FORM); }
    public LesserOphan.Kind aims() { return AIMS[entityData.get(DATA_PAIR) % 3]; }
    public LesserOphan.Kind moves() { return MOVES[entityData.get(DATA_PAIR) / 3 % 2]; }
    public List<Ward> wards() { return wards; }
    public BlockPos home() { return home; }
    public Vec3 wheelMiddle() { return middle; }
    /** Whether its fire is lit: not while it is unwatched, sinking or rising. */
    public boolean lit() { return state() == ASLEEP || state() == AWAKE; }
    public boolean unwatched() { return state() == UNWATCHED_NOW; }

    private void state(int s) {
        entityData.set(DATA_STATE, s);
        stateTicks = 0;
    }

    private void posture(int p) {
        if (posture() != p) entityData.set(DATA_POSTURE, p);
    }

    /** Sets its nest up. Called by the tests and when the generator's tag is read. */
    public void nest(BlockPos home, Vec3 middle, Vec3 normal, double radius, List<BlockPos> spots, int pair) {
        this.home = home;
        this.middle = middle;
        this.normal = normal.normalize();
        this.radius = radius;
        this.spots = new ArrayList<>(spots);
        entityData.set(DATA_PAIR, Math.floorMod(pair, 6));
    }

    public void setPair(LesserOphan.Kind aim, LesserOphan.Kind move) {
        int a = java.util.Arrays.asList(AIMS).indexOf(aim), m = java.util.Arrays.asList(MOVES).indexOf(move);
        entityData.set(DATA_PAIR, Math.max(0, a) + 3 * Math.max(0, m));
    }

    // ---- Test hooks ----

    /** Holds it from attacking, for the tests. */
    public void hold(boolean hold) { testHold = hold; }

    public void wake() {
        if (state() == ASLEEP) {
            state(AWAKE);
            for (int k = 0; k < 3; k++) playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2f, 0.5f + k * 0.25f);
        }
    }

    /** Starts one of its two attacks now, for the tests. */
    public void attackNow(LesserOphan.Kind kind) {
        acting = kind;
        act = 0;
    }

    public int acting() { return act; }

    // ---- Ticking ----

    private Vec3 centre() {
        return position().add(0, getBbHeight() / 2, 0);
    }

    private Vec3 hub() {
        return Vec3.atBottomCenterOf(home);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            tickShow();
            tickThreads();
        }
        else setDeltaMovement(getDeltaMovement().scale(0.8));
    }

    /** Whether one of its Warding Eyes is here and watching it. */
    public boolean watchedFrom(BlockPos pos) {
        for (EntityDataAccessor<Long> each : DATA_WATCHED) if (entityData.get(each) == pos.asLong()) return true;
        return false;
    }

    private void tickShow() {
        int age = tickCount - showSince;
        Show now = !isAlive() ? Show.DEATH : switch (state()) {
            case ASLEEP -> Show.ASLEEP;
            case SINKING -> Show.SINK;
            case UNWATCHED_NOW -> Show.UNWATCHED;
            case RISING -> Show.RISE;
            default -> posture() == FACE_ON ? Show.FACE_ON : posture() == TUMBLING ? Show.TUMBLING
                    : show == Show.ASLEEP || show == Show.WAKE && age < 30 ? Show.WAKE
                    : show == Show.FACE_ON || show == Show.LOOSE && age < 12 ? Show.LOOSE
                    : moves() == LesserOphan.Kind.PULL && (show == Show.TUMBLING || show == Show.DRAW && age < PULL) ? Show.DRAW : Show.TURNING;
        };
        if (now == show) return;
        shown = show == null ? now : show;
        shownSince = showSince;
        show = now;
        showSince = tickCount;
    }

    private void tickThreads() {
        warned = posture() == FACE_ON || posture() == TUMBLING ? warned + 1 : 0;
        for (int i = 0; i < threads.length; i++) {
            Thread t = threads[i];
            t.lastGrown = t.grown;
            t.lastGone = t.gone;
            long at = state() == AWAKE && isAlive() ? entityData.get(DATA_WATCHED[i]) : 0;
            if (at != 0 && (t.from == null || t.from.asLong() != at || t.gone > 0)) {
                t.from = BlockPos.of(at);
                t.grown = t.lastGrown = t.gone = t.lastGone = 0;
            }
            if (t.from == null) continue;
            if (at != 0) t.grown = Math.min(1, t.grown + 0.1f);
            else if ((t.gone += 0.14f) >= 1) t.from = null;
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        darktorch.music.MusicNet.quiet(this);
        super.customServerAiStep(level);
        long now = level.getGameTime();
        stateTicks++;
        if (wards.isEmpty() && !spots.isEmpty() && state() != UNWATCHED_NOW && state() != SINKING) openWards(level, form() >= 2 ? 3 : 2);
        burnPlaced(level, now);
        Player target = target(level);
        switch (state()) {
            case ASLEEP -> {
                float over = (float) (getMaxHealth() - getHealth());
                if (over > 0 && tickCount % 20 == 0) heal(Math.min(over, 10));
                hang(HOVER, 0.03);
                posture(TURNING);
                if (tickCount % 60 == 0) playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.2f, 0.5f);
                if (target != null && target.position().distanceTo(centre()) < WAKE) wake();
            }
            case AWAKE -> awake(level, target, now);
            case SINKING -> {
                hang(SUNK, 0.12);
                if (stateTicks >= SINK) {
                    state(UNWATCHED_NOW);
                    float h = getHealth(), quarter = getMaxHealth() / 4;
                    spellFloor = h - quarter;
                    // Half health always falls between spells, never in one.
                    if (h > getMaxHealth() / 2 + 0.01f) spellFloor = Math.max(spellFloor, getMaxHealth() / 2);
                }
            }
            case UNWATCHED_NOW -> {
                hang(SUNK, 0.2);
                if (stateTicks % 20 == 0) playSound(SoundEvents.NOTE_BLOCK_HAT.value(), 0.6f, 0.5f);
                if (stateTicks >= UNWATCHED) {
                    state(RISING);
                    spell++;
                }
            }
            case RISING -> {
                hang(HOVER, 0.1);
                if (stateTicks >= RISE) {
                    if (form() < 2 && getHealth() <= getMaxHealth() / 2 + 0.01f) {
                        entityData.set(DATA_FORM, 2);
                        playSound(SoundEvents.BLAZE_AMBIENT, 2f, 0.4f);
                    }
                    openWards(level, form() >= 2 ? 3 : 2);
                    state(AWAKE);
                    rest = 40;
                }
            }
            default -> {}
        }
        for (int i = 0; i < DATA_WATCHED.length; i++) entityData.set(DATA_WATCHED[i], lit() && i < wards.size() && !wards.get(i).shut(now) ? wards.get(i).pos.asLong() : 0L);
        if (lit()) contact(level);
        wave(level);
    }

    /** The nearest player it can hurt who is near its nest. */
    private Player target(ServerLevel level) {
        Player best = null;
        double least = FIGHT * FIGHT;
        for (Player p : level.players()) {
            if (!AbyssRules.canHurt(p)) continue;
            double d = p.distanceToSqr(hub());
            if (d < least) {
                least = d;
                best = p;
            }
        }
        return best;
    }

    /** Hangs over the hub. */
    /** Alarmed: along the band toward you, to within 8, at its hovering height over the band. */
    private void follow(Player target) {
        Vec3 hub = hub(), off = target.position().subtract(hub).multiply(1, 0, 1);
        double d = off.length();
        Vec3 at = d <= ALARM_NEAR ? hub : hub.add(off.normalize().scale(d - ALARM_NEAR));
        Vec3 to = at.add(0, HOVER, 0).subtract(position()).scale(0.05);
        setDeltaMovement(to.length() > 0.3 ? to.normalize().scale(0.3) : to);
        needsSync = true;
    }

    private void hang(double height, double ease) {
        Vec3 to = hub().add(0, height, 0).subtract(position());
        Vec3 step = to.scale(ease);
        setDeltaMovement(step.length() > 0.6 ? step.normalize().scale(0.6) : step);
        needsSync = true;
    }

    public Mood mood() {
        return switch (state()) {
            case ASLEEP -> Mood.NESTING;
            case SINKING, UNWATCHED_NOW -> Mood.UNWATCHED;
            default -> alarmed ? Mood.ALARMED : Mood.WATCHED;
        };
    }

    /** The open eye nearest to this point, or null. */
    private Ward nearestOpen(Vec3 at, long now) {
        Ward best = null;
        for (Ward w : wards)
            if (!w.shut(now) && (best == null || Vec3.atCenterOf(w.pos).distanceToSqr(at) < Vec3.atCenterOf(best.pos).distanceToSqr(at))) best = w;
        return best;
    }

    private void awake(ServerLevel level, Player target, long now) {
        tickWards(level, now);
        int shut = (int) wards.stream().filter(w -> w.shut(now)).count();
        if (shut > shutCount) lastShut = now;
        shutCount = shut;
        // Alarmed: an eye is shut and you are not at it. It leaves the hub and comes along the band after you; when the eye reopens it goes back.
        alarmed = target != null && shut > 0 && shut < wards.size();
        if (target == null) {
            hang(HOVER, 0.1);
            if (++lonely > FORGET) sleep(level);
            return;
        }
        lonely = 0;
        if (!wards.isEmpty() && wards.stream().allMatch(w -> w.shut(now))) {
            unwatched(level);
            return;
        }
        lookAt(target, 10, 10);
        if (act >= 0) {
            attack(level, target);
            if (act >= 0) act++;
            return;
        }
        if (alarmed) follow(target);
        else hang(HOVER, 0.1);
        posture(TURNING);
        if (testHold) return;
        // Nothing starts in the second after an eye shuts.
        if (now - lastShut < AFTER_SHUT) return;
        if (second == 0) {
            second = -1;
            begin(aimNext ? aims() : moves());
            aimNext = !aimNext;
            return;
        }
        if (second > 0) second--;
        else if (--rest <= 0) {
            // At an eye striking it: the moving attack. Running toward one: the aiming attack. Otherwise each in turn.
            Ward eye = nearestOpen(target.position(), now);
            if (eye != null) {
                Vec3 to = Vec3.atCenterOf(eye.pos).subtract(target.position());
                if (to.length() <= AT_EYE) aimNext = false;
                else if (target.getDeltaMovement().multiply(1, 0, 1).dot(to.normalize()) > 0.05) aimNext = true;
            }
            begin(aimNext ? aims() : moves());
            aimNext = !aimNext;
            // In form two it uses both, one after the other, then rests longer.
            if (form() >= 2) second = BOTH_GAP;
        }
    }

    private void begin(LesserOphan.Kind kind) {
        acting = kind;
        act = 0;
        marks.clear();
    }

    private void done(int pause) {
        act = -1;
        acting = null;
        marks.clear();
        posture(TURNING);
        rest = second >= 0 ? 0 : form() >= 2 ? BOTH_REST : EVERY;
    }

    private void sleep(ServerLevel level) {
        state(ASLEEP);
        act = -1;
        lonely = 0;
        for (Ward w : wards) {
            w.health = EYE_HEALTH;
            w.shutUntil = -1;
            w.stolen = false;
            show(level, w, true);
        }
    }

    // ---- The Warding Eyes ----

    /** Opens new Warding Eyes on the stalks, none of them the ones that were open last. */
    private void openWards(ServerLevel level, int count) {
        for (BlockPos p : spots) if (!level.isLoaded(p)) return;
        for (Ward w : wards) show(level, w, false);
        lastWards = wards.stream().map(w -> w.pos).toList();
        wards.clear();
        List<BlockPos> left = new ArrayList<>(), right = new ArrayList<>();
        for (int i = 0; i < spots.size(); i++) (i < spots.size() / 2 ? left : right).add(spots.get(i));
        List<BlockPos> pick = new ArrayList<>();
        // One each side, then a third from either.
        for (List<BlockPos> side : List.of(left, right)) {
            List<BlockPos> fresh = side.stream().filter(p -> !lastWards.contains(p)).toList();
            List<BlockPos> from = fresh.isEmpty() ? side : fresh;
            if (!from.isEmpty()) pick.add(from.get(random.nextInt(from.size())));
        }
        if (count > 2) {
            List<BlockPos> rest = spots.stream().filter(p -> !pick.contains(p) && !lastWards.contains(p)).toList();
            if (rest.isEmpty()) rest = spots.stream().filter(p -> !pick.contains(p)).toList();
            if (!rest.isEmpty()) pick.add(rest.get(random.nextInt(rest.size())));
        }
        for (BlockPos p : pick) {
            Ward w = new Ward(p);
            wards.add(w);
            show(level, w, true);
            level.playSound(null, p, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.5f, 0.6f);
        }
    }

    private void show(ServerLevel level, Ward w, boolean open) {
        BlockState s = level.getBlockState(w.pos);
        if (s.is(AbyssBlocks.WHEEL_EYE.get()) && s.getValue(WheelEyeBlock.OPEN) != open) level.setBlock(w.pos, s.setValue(WheelEyeBlock.OPEN, open), 3);
    }

    public Ward wardAt(BlockPos pos) {
        for (Ward w : wards) if (w.pos.equals(pos)) return w;
        return null;
    }

    /** A blow or an arrow on one of its Warding Eyes, from where the one who struck it stands. */
    public boolean hurtWard(ServerLevel level, BlockPos pos, Vec3 from, float amount) {
        Ward w = wardAt(pos);
        if (w == null || !(lit() || state() == ASLEEP)) return false;
        if (from.distanceTo(Vec3.atCenterOf(pos)) > EYE_REACH) return false;
        wake();
        long now = level.getGameTime();
        if (w.shut(now)) return true;
        w.health -= amount;
        level.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.1);
        if (w.health <= 0) {
            w.shutUntil = now + SHUT;
            // Shutting another eye starts every shut eye's 30 s again.
            for (Ward o : wards) if (o != w && o.shutUntil > now) o.shutUntil = now + SHUT;
            show(level, w, false);
            level.playSound(null, pos, darktorch.abyss.AbyssSounds.BOSS_BLINK.get(), SoundSource.HOSTILE, 1.6f, 1);
        }
        return true;
    }

    private void tickWards(ServerLevel level, long now) {
        for (Ward w : wards) {
            Vec3 eye = Vec3.atCenterOf(w.pos);
            boolean was = w.shut(now);
            // Stand close in front of it and it turns from the Ophan to you.
            w.stolen = false;
            for (Player p : level.players())
                if (AbyssRules.canHurt(p) && p.position().add(0, 1, 0).distanceTo(eye) < STEAL) w.stolen = true;
            if (w.shutUntil > 0 && w.shutUntil <= now) {
                w.shutUntil = -1;
                w.health = EYE_HEALTH;
            }
            boolean shut = w.shut(now);
            if (shut != was) {
                // Hurt, it shuts. With its gaze stolen it stays open, and looks at the thief.
                show(level, w, w.shutUntil <= now);
                level.playSound(null, w.pos, shut ? darktorch.abyss.AbyssSounds.BOSS_BLINK.get() : SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.4f, shut ? 1 : 0.8f);
            }
            if (shut) continue;
            if (tickCount % 40 == 0) level.playSound(null, w.pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 0.5f, 1.9f);
        }
    }

    private void unwatched(ServerLevel level) {
        act = -1;
        acting = null;
        second = -1;
        state(SINKING);
        posture(STILL);
        playSound(SoundEvents.AMETHYST_BLOCK_BREAK, 2f, 0.5f);
    }

    /** Every warning also runs out along the threads, in that attack's colour, which the client draws, with its sound. */
    private void warn(ServerLevel level, LesserOphan.Kind kind, int ticks) {
        if (ticks != 0) return;
        for (Ward w : wards) level.playSound(null, w.pos, SoundEvents.BLAZE_AMBIENT, SoundSource.HOSTILE, 1.2f, 0.3f + kind.ordinal() * 0.08f);
        playSound(SoundEvents.BLAZE_AMBIENT, 2f, 0.3f + kind.ordinal() * 0.08f);
    }

    public static int colour(LesserOphan.Kind kind) {
        return switch (kind) { case GAZE -> 0xFF3C28; case EMBER -> 0xFF8A28; case GRACE -> 0x78C4FF; case SUNFALL -> 0xFFD048; case PULL -> 0x58F0A8; default -> 0xFFFFFF; };
    }

    private void light(ServerLevel level, LesserOphan.Kind kind, double x, double y, double z, double spread, double drift, int ticks) {
        x += random.nextGaussian() * spread;
        y += random.nextGaussian() * spread;
        z += random.nextGaussian() * spread;
        level.sendParticles(new TrailParticleOption(new Vec3(x, y + drift, z), colour(kind), ticks + random.nextInt(4)), x, y, z, 1, 0, 0, 0, 0);
    }

    // ---- Along the band ----

    /** Which way along the ring runs at a point, flat, pointing away from another point. */
    private Vec3 along(Vec3 at, Vec3 awayFrom) {
        Vec3 out = at.subtract(middle);
        Vec3 t = normal.cross(out);
        t = new Vec3(t.x, 0, t.z);
        if (t.lengthSqr() < 1e-6) return Vec3.ZERO;
        t = t.normalize();
        return t.dot(at.subtract(awayFrom)) < 0 ? t.reverse() : t;
    }

    private boolean onHub(Vec3 at) {
        return Math.hypot(at.x - hub().x, at.z - hub().z) < darktorch.abyss.OphanNest.HUB + 0.5;
    }

    // ---- The attacks ----

    private void attack(ServerLevel level, Player target) {
        LesserOphan.Kind kind = acting;
        if (kind == null) {
            act = -1;
            return;
        }
        boolean aims = kind != LesserOphan.Kind.PULL && kind != LesserOphan.Kind.GRACE;
        int warning = switch (kind) { case GAZE -> GAZE_FIRE; case EMBER -> EMBER; case SUNFALL -> SUNS; case PULL -> PULL_WARN; case GRACE -> GRACE_RISE + GRACE_HANG; default -> 20; };
        if (act < warning) {
            posture(aims ? FACE_ON : TUMBLING);
            warn(level, kind, act);
        } else posture(TURNING);
        switch (kind) {
            case GAZE -> gaze(level, target);
            case EMBER -> embers(level, target);
            case SUNFALL -> sunfall(level, target);
            case PULL -> pull(level);
            case GRACE -> grace(level, target);
        }
    }

    private void gaze(ServerLevel level, Player target) {
        hang(HOVER, 0.2);
        if (act < GAZE_LOCK) aim = target.getBoundingBox().getCenter();
        Vec3 from = centre(), dir = aim.subtract(from).normalize();
        HitResult wall = level.clip(new ClipContext(from, from.add(dir.scale(GAZE_REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        double reach = wall.getLocation().distanceTo(from);
        if (act < GAZE_FIRE) {
            if (act % 2 == 0) for (double d = 1.4; d < reach; d += act >= GAZE_LOCK ? 0.4 : 0.9) light(level, LesserOphan.Kind.GAZE, from.x + dir.x * d, from.y + dir.y * d, from.z + dir.z * d, 0, 0, 1);
            if (act == GAZE_LOCK) playSound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.4f, 0.3f);
            return;
        }
        for (double d = 1.2; d < reach; d += 0.3) level.sendParticles(new DustParticleOptions(colour(LesserOphan.Kind.GAZE), 2.6f), from.x + dir.x * d, from.y + dir.y * d, from.z + dir.z * d, 2, 0.08, 0.08, 0.08, 0);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, from.add(dir.scale(reach))).inflate(1), e -> e instanceof Player && AbyssRules.canHurt(e)))
            if (e.getBoundingBox().inflate(0.5).clip(from, from.add(dir.scale(reach))).isPresent()) {
                e.igniteForSeconds(3);
                e.hurtServer(level, damageSources().mobAttack(this), FloorDamage.pick(GAZE_DAMAGE, 35f));
            }
        playSound(SoundEvents.BLAZE_SHOOT, 2f, 0.3f);
        done(EVERY);
    }

    private void embers(ServerLevel level, Player target) {
        hang(HOVER, 0.2);
        Vec3 from = centre();
        if (act < EMBER) {
            level.sendParticles(ParticleTypes.FLAME, from.x, from.y, from.z, 6, 1.1, 1.1, 1.1, 0.02);
            return;
        }
        Vec3 at = target.getBoundingBox().getCenter().subtract(from).normalize(), side = at.cross(new Vec3(0, 1, 0)).normalize();
        int n = 15;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            Vec3 dir = at.scale(Math.cos(a)).add(side.scale(Math.sin(a)));
            WheelFire ball = new WheelFire(level, this, dir, true);
            ball.setPos(from.add(dir.scale(1.8)));
            level.addFreshEntity(ball);
        }
        playSound(SoundEvents.BLAZE_SHOOT, 2f, 0.4f);
        done(EVERY);
    }

    private void sunfall(ServerLevel level, Player target) {
        hang(HOVER, 0.2);
        if (act == 0)
            for (int i = 0; i < 6; i++) {
                Vec3 at = i == 0 ? target.position() : target.position().add((random.nextDouble() - 0.5) * SUN_SPREAD * 2, 0, (random.nextDouble() - 0.5) * SUN_SPREAD * 2);
                HitResult hit = level.clip(new ClipContext(at.add(0, 3, 0), at.add(0, -8, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                if (hit.getType() != HitResult.Type.MISS) marks.add(hit.getLocation());
            }
        for (Vec3 m : marks) {
            if (act < SUNS) {
                if (act % 2 == 0)
                    for (int k = 0; k < 8; k++) {
                        double a = k * Math.PI / 4 + act * 0.1;
                        light(level, LesserOphan.Kind.SUNFALL, m.x + Math.cos(a) * SUN_SIZE, m.y + 0.1, m.z + Math.sin(a) * SUN_SIZE, 0, 0, 6);
                    }
                double y = m.y + (SUNS - act) * 0.45;
                level.sendParticles(new DustParticleOptions(colour(LesserOphan.Kind.SUNFALL), 3f), m.x, y, m.z, 4, 0.4, 0.4, 0.4, 0);
                continue;
            }
            level.sendParticles(ParticleTypes.LAVA, m.x, m.y + 0.2, m.z, 20, 1.2, 0.2, 1.2, 0);
            level.sendParticles(ParticleTypes.FLAME, m.x, m.y + 0.6, m.z, 60, 1.3, 0.5, 1.3, 0.05);
            level.playSound(null, BlockPos.containing(m), SoundEvents.FIRECHARGE_USE, getSoundSource(), 1.4f, 0.4f);
            for (Player p : level.getEntitiesOfClass(Player.class, new AABB(m, m).inflate(SUN_SIZE), AbyssRules::canHurt)) {
                p.igniteForSeconds(4);
                p.hurtServer(level, damageSources().mobAttack(this), FloorDamage.pick(SUN_DAMAGE, 31f));
            }
        }
        if (act >= SUNS) done(EVERY);
    }

    /** 1.5 s of warning, then 3 s of pull that drags you along the band toward the hub, never straight across the void. */
    private void pull(ServerLevel level) {
        hang(HOVER, 0.2);
        if (act < PULL_WARN) return;
        Vec3 c = centre();
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(PULL_REACH), AbyssRules::canHurt)) {
            if (p.distanceTo(this) > PULL_REACH || !hasLineOfSight(p)) continue;
            Vec3 tug = tug(p.position());
            p.push(tug.x, p.onGround() ? 0.02 : 0, tug.z);
            p.syncVelocity = true;
            Vec3 from = p.getBoundingBox().getCenter(), to = c.subtract(from);
            for (int n = 0; n < 6; n++) {
                double k = (act * 0.05 + n / 6.0) % 1;
                light(level, LesserOphan.Kind.PULL, from.x + to.x * k, from.y + to.y * k, from.z + to.z * k, 0.05, 0, 5);
            }
        }
        if (act % 15 == 0) playSound(SoundEvents.PORTAL_TRIGGER, 0.4f, 0.9f);
        if (act >= PULL_WARN + PULL) done(EVERY);
    }

    /** Which way, and how hard, the Pull drags someone standing here: along the band toward the hub, or across the hub to its middle. */
    public Vec3 tug(Vec3 at) {
        Vec3 h = hub();
        if (onHub(at)) {
            Vec3 in = new Vec3(h.x - at.x, 0, h.z - at.z);
            return in.lengthSqr() < 0.25 ? Vec3.ZERO : in.normalize().scale(PULL_TUG);
        }
        return along(at, h).reverse().scale(PULL_TUG);
    }

    /** It rises over you, hangs, and drops onto the band; the shock runs both ways along the band only. Jump it. */
    private void grace(ServerLevel level, Player target) {
        if (act < GRACE_RISE) {
            Vec3 to = target.position().add(0, 10.5, 0).subtract(position());
            setDeltaMovement(to.normalize().scale(Math.min(0.9, to.length() * 0.3)));
            needsSync = true;
            if (act == 0) land = target.position();
            return;
        }
        if (act < GRACE_RISE + GRACE_HANG) {
            setDeltaMovement(Vec3.ZERO);
            for (int i = 0; i < 6; i++) light(level, LesserOphan.Kind.GRACE, getX(), getY(), getZ(), 0.6, -0.8, 8);
            if (act == GRACE_RISE + GRACE_HANG - 1) {
                HitResult hit = level.clip(new ClipContext(position(), position().add(0, -24, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                land = hit.getLocation();
            }
            return;
        }
        setDeltaMovement(0, -1.6, 0);
        needsSync = true;
        if (getY() <= land.y + 0.2 || act > GRACE_RISE + GRACE_HANG + 40) {
            setPos(getX(), land.y, getZ());
            setDeltaMovement(Vec3.ZERO);
            slam(level, position());
            done(EVERY);
        }
    }

    /** For the tests: the shock of a landing, here. */
    public void slam(ServerLevel level, Vec3 at) {
        wave = 0.5;
        land = at;
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.3, at.z, 4, 0.6, 0.1, 0.6, 0);
        playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2f, 0.5f);
    }

    /** Which way the shock pushes someone standing here: along the band, away from where it landed; on the hub, not at all. */
    public Vec3 shove(Vec3 at, Vec3 from) {
        if (onHub(at)) return Vec3.ZERO;
        return along(at, from).scale(SLAM_PUSH);
    }

    private void wave(ServerLevel level) {
        if (wave < 0) return;
        double before = wave;
        wave += 0.6;
        Vec3 from = land;
        for (int i = 0; i < 2; i++) {
            // The shock runs along the band, both ways.
            Vec3 way = along(from.add(0.01, 0, 0.01), middle).scale(i == 0 ? 1 : -1);
            Vec3 at = from.add(way.scale(wave));
            light(level, LesserOphan.Kind.GRACE, at.x, at.y + 0.2, at.z, 0.5, 0.3, 6);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.2, at.z, 3, 0.8, 0.1, 0.8, 0);
        }
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(from, from).inflate(wave + 1, 2, wave + 1))) {
            double d = p.position().distanceTo(from);
            if (d < before - 0.4 || d > wave + 0.4 || !p.onGround() || !AbyssRules.canHurt(p)) continue;
            p.hurtServer(level, damageSources().mobAttack(this), FloorDamage.pick(SLAM_DAMAGE, 31f));
            Vec3 push = shove(p.position(), from);
            p.push(push.x, onHub(p.position()) ? 0 : 0.45, push.z);
            p.syncVelocity = true;
        }
        if (wave > SLAM_REACH) wave = -1;
    }

    private void contact(ServerLevel level) {
        if (tickCount % 10 != 0) return;
        Vec3 c = centre();
        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(BURN + 1), AbyssRules::canHurt))
            if (p.getBoundingBox().distanceToSqr(c) < Math.pow(getBbWidth() / 2 + BURN, 2)) {
                p.igniteForSeconds(3);
                p.hurtServer(level, damageSources().inFire(), 3f);
            }
    }

    // ---- The nest ----

    /** Whether a block is part of its nest, as far as protecting it goes. */
    public boolean guards(BlockPos pos) {
        double dx = pos.getX() + 0.5 - middle.x, dz = pos.getZ() + 0.5 - middle.z;
        return dx * dx + dz * dz < Math.pow(radius + 6, 2) && Math.abs(pos.getY() - home.getY()) < radius + 6;
    }

    public BlockPos lid() {
        return home.above();
    }

    public boolean asleep() {
        return state() == ASLEEP;
    }

    /** A block a player put on its wheel while it is awake burns away after 4 s. */
    public void placedOnWheel(BlockPos pos, long now) {
        if (!asleep() && guards(pos)) placed.put(pos.immutable(), now + BURN_PLACED);
    }

    private void burnPlaced(ServerLevel level, long now) {
        placed.entrySet().removeIf(e -> {
            if (e.getValue() > now) {
                if ((now + e.getKey().hashCode()) % 8 == 0) level.sendParticles(ParticleTypes.SMALL_FLAME, e.getKey().getX() + 0.5, e.getKey().getY() + 1, e.getKey().getZ() + 0.5, 2, 0.3, 0.1, 0.3, 0);
                return false;
            }
            BlockState s = level.getBlockState(e.getKey());
            if (!s.isAir() && !s.is(AbyssBlocks.WHEELWORK.get()) && !s.is(AbyssBlocks.WHEEL_EYE.get()) && !darktorch.abyss.FloorChestBlock.is(s)) {
                level.destroyBlock(e.getKey(), false);
                level.sendParticles(ParticleTypes.FLAME, e.getKey().getX() + 0.5, e.getKey().getY() + 0.5, e.getKey().getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.02);
            }
            return true;
        });
    }

    public boolean placedSoon(BlockPos pos) {
        return placed.containsKey(pos);
    }

    // ---- Hurting it ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            bypass = true;
            try {
                return super.hurtServer(level, source, amount);
            } finally {
                bypass = false;
            }
        }
        if (!unwatched() && !spots.isEmpty()) {
            // Blows and arrows pass through its rings with a glassy ring.
            playSound(SoundEvents.AMETHYST_BLOCK_HIT, 1.6f, 1.4f);
            if (source.getEntity() instanceof Player) wake();
            return false;
        }
        if (source.is(DamageTypeTags.IS_FIRE)) return false;
        if (unwatched()) {
            float can = getHealth() - spellFloor;
            if (can <= 0) {
                playSound(SoundEvents.AMETHYST_BLOCK_HIT, 1.6f, 1.4f);
                return false;
            }
            amount = Math.min(amount, can);
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void setHealth(float health) {
        if (unwatched() && !bypass && health < spellFloor) health = spellFloor;
        super.setHealth(health);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel level) GreaterOphans.died(level, this);
    }

    /** Its death lasts three seconds, so its three rings can fall one at a time. */
    public static final int DEATH_TICKS = 60;

    @Override
    protected void tickDeath() {
        deathTime++;
        // What held it up is gone: it comes down to the hub, and there its rings fall over.
        if (!level().isClientSide()) {
            double floor = spots.isEmpty() ? Math.floor(level().clip(new ClipContext(position().add(0, 0.5, 0), position().add(0, -8, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation().y + 0.01) : hub().y;
            setDeltaMovement(Vec3.ZERO);
            if (getY() > floor) setPos(getX(), Math.max(floor, getY() - deathTime * 0.06), getZ());
            needsSync = true;
        }
        if (deathTime < DEATH_TICKS || level().isClientSide() || isRemoved()) return;
        level().broadcastEntityEvent(this, (byte) 60);
        remove(RemovalReason.KILLED);
    }

    /** Called by its death: the rings drop, the lid opens, and every open eye on the wheel shuts. Returns those it shut. */
    List<BlockPos> shutTheWheel(ServerLevel level) {
        for (int k = 0; k < 3; k++) level.playSound(null, home, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.2f, 1.2f + k * 0.3f);
        BlockState lid = level.getBlockState(lid());
        if (lid.is(AbyssBlocks.WHEEL_EYE.get())) level.setBlock(lid(), Blocks.AIR.defaultBlockState(), 3);
        List<BlockPos> shut = new ArrayList<>();
        int reach = (int) Math.ceil(radius) + 4;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int mx = (int) Math.floor(middle.x), my = (int) Math.floor(middle.y), mz = (int) Math.floor(middle.z);
        for (int cx = (mx - reach) >> 4; cx <= (mx + reach) >> 4; cx++)
            for (int cz = (mz - reach) >> 4; cz <= (mz + reach) >> 4; cz++) {
                if (!level.hasChunk(cx, cz)) continue;
                for (int x = Math.max(cx << 4, mx - reach); x <= Math.min((cx << 4) + 15, mx + reach); x++)
                    for (int z = Math.max(cz << 4, mz - reach); z <= Math.min((cz << 4) + 15, mz + reach); z++)
                        for (int y = my - reach; y <= my + reach; y++) {
                            at.set(x, y, z);
                            BlockState s = level.getBlockState(at);
                            if (s.is(AbyssBlocks.WHEEL_EYE.get()) && s.getValue(WheelEyeBlock.OPEN)) {
                                level.setBlock(at, s.setValue(WheelEyeBlock.OPEN, false), 2);
                                shut.add(at.immutable());
                            }
                        }
            }
        level.playSound(null, home, SoundEvents.WEATHER_RAIN, SoundSource.HOSTILE, 1f, 0.6f);
        return shut;
    }

    List<BlockPos> spots() {
        return spots;
    }

    double radius() {
        return radius;
    }

    Vec3 normal() {
        return normal;
    }

    int pair() {
        return entityData.get(DATA_PAIR);
    }

    // ---- Saving ----

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.store("Home", BlockPos.CODEC, home);
        out.store("Middle", Vec3.CODEC, middle);
        out.store("Normal", Vec3.CODEC, normal);
        out.putDouble("Radius", radius);
        out.store("Spots", BlockPos.CODEC.listOf(), spots);
        out.putInt("Pair", pair());
        out.putInt("Form", form());
        out.putInt("Spell", spell);
        out.putBoolean("Awake", state() != ASLEEP);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        home = in.read("Home", BlockPos.CODEC).orElse(blockPosition());
        middle = in.read("Middle", Vec3.CODEC).orElse(position());
        normal = in.read("Normal", Vec3.CODEC).orElse(new Vec3(0, 1, 0));
        radius = in.getDoubleOr("Radius", 30);
        spots = new ArrayList<>(in.read("Spots", BlockPos.CODEC.listOf()).orElse(List.of()));
        entityData.set(DATA_PAIR, in.getIntOr("Pair", 0));
        entityData.set(DATA_FORM, in.getIntOr("Form", 1));
        spell = in.getIntOr("Spell", 0);
        // Its eyes are chosen again when it next ticks; a fight broken off by a reload begins again awake.
        if (in.getBooleanOr("Awake", false)) entityData.set(DATA_STATE, AWAKE);
    }

    // ---- The rest ----

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BLAZE_DEATH;
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1f;
    }

    public Direction facingHub(BlockPos from) {
        return Direction.getApproximateNearest(home.getX() - from.getX(), 0, home.getZ() - from.getZ());
    }
}
