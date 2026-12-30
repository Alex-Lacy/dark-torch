package darktorch.court;

import darktorch.abyss.mob.SquareOn;
import darktorch.court.trial.Arena;
import darktorch.court.trial.Trial;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Executioner, round 5 of Gevurah's trial (gevurah-boss-trial.md section 3). A hooded headsman about 5 blocks tall with a great axe, on a floor
 * 20 across with the block in the middle. He calls nothing. He walks 3 blocks a second and turns a quarter turn a second, and stops turning halfway
 * through any warning. Shots from further than 8 blocks glance off the axe unless it is stuck.
 *
 * Form one (to two thirds): the chop, the reap, the heel, Judgment on every third swing, and the summons. At two thirds, and again at one third, the
 * block scene. Form two (to one third): the dragged axe leaves a groove of fire; the rising cut replaces the reap; Judgment every second swing. Form
 * three: the hood burns, chop and rising cut only, and every swing leaves a Judgment line. At no health he kneels, and only the challenger's own
 * blow ends it.
 *
 * <p>His routine (boss-behaviour-pass-2026-12-25.md, the Executioner). Coming: he walks straight at you at his one speed. By where you stand: in front
 * within 3, a chop or the form's sweep; at his side, the sweep; behind, the heel or (form one) the full turn, a whole ring that reaches in to his legs
 * behind; 4 to 7 off, a chop. Stay within 4 after a single chop and the next is a double: a lighter, shorter blow that bounces, and the full one 0.9 s
 * later that sticks. In form three half his chops are doubles. Never more than two chops running. A reap that throws you is followed by a chop where
 * you land. Waiting: stay more than 8 off for 2 s and he goes to stand at the block, axe grounded, until you come in or the summons fills. Unhurried:
 * once the axe is free he takes a full second to face you again. Struck from behind he stops and turns his head first. He lets you finish eating.
 */
public class Executioner extends Monster {
    public static final float MOST_HEARTS = 8, CHOP_HEARTS = 7, REAP_HEARTS = 4, HEEL_HEARTS = 2, JUDGMENT_HEARTS = 5, SUMMON_HEARTS = 1, RISING_HEARTS = 4,
            BLOCK_HEARTS = 12, GROOVE_HEARTS = 0.5f, LINKS_ONE = 15, LINKS_TWO = 20, BITTEN_TAKES = 1.5f;
    public static final int ENTERING = 0, WALK = 1, CHOP = 2, STUCK = 3, REAP = 4, HEEL = 5, SUMMONING = 6, BLOODING = 7, RISING = 8,
            PINNING = 9, AWAY = 10, STEPPING = 11, RAISING = 12, BITTEN = 13, KNEELING = 14, SENTENCED = 15, SWUNG = 16, DOUBLE = 17, REDOUBLE = 18, TURNING = 19;
    public static final int ENTER = 40, CHOP_WARN = 30, STUCK_FOR = 40, REAP_WARN = 24, HEEL_WARN = 16, HEEL_AFTER = 60, SUMMON_AT = 80, SUMMON_WARN = 26,
            BLOOD = 20, RISING_WARN = 24, GAP = 50, SWING = 6, LINE_RISE = 20, LINE_STANDS = 20, GROOVE = 60, PIN = 10, AWAY_FOR = 40, STEP = 20,
            STEPS = 4, RAISE = 30, BITE = 80, KNEEL = 30, STILL = 40, CRUMBLE = 40, BURST_WINDOW = 40, SHIELD_TORN = 100, MOST_OVER = 60,
            AGAIN = 18, FREE = 20, WAIT_AFTER = 40, LOOK_BACK = 12;
    public static final double CHOP_REACH = 7, REAP_REACH = 6, REAP_INSIDE = 2, HEEL_REACH = 2.5, SHOTS_FROM = 8, RISING_REACH = 6, TURN = 4.5, SPEED = 0.15, DOUBLE_REACH = 5;
    public static final float BOUNCE_HEARTS = 4;

    /** What he is about, as a player would name it. */
    public enum Mood { COMING, WAITING, RITE, UNHURRIED }

    private static final EntityDataAccessor<Integer> DATA_ACTION = SynchedEntityData.defineId(Executioner.class, EntityDataSerializers.INT);
    /** 1, 2 or 3. */
    private static final EntityDataAccessor<Integer> DATA_FORM = SynchedEntityData.defineId(Executioner.class, EntityDataSerializers.INT);
    /** The blade is lit red for a Judgment swing. */
    private static final EntityDataAccessor<Boolean> DATA_LIT = SynchedEntityData.defineId(Executioner.class, EntityDataSerializers.BOOLEAN);

    /** A Judgment line on the floor: red, then fire from it 1 s later for 1 s. */
    public static final class Line {
        public final Vec3 from, to;
        public final long rise, end;
        final Set<UUID> hit = new HashSet<>();
        boolean risen;

        Line(Vec3 from, Vec3 to, long rise) {
            this.from = from;
            this.to = to;
            this.rise = rise;
            this.end = rise + LINE_STANDS;
        }
    }

    private int actionTicks, actionStart, swings, heelCount, summonCount, scenes;
    /** Only for how he looks, on the client. */
    private int shown, lastAction, swung;
    private float lastAge;
    private boolean doubled;
    private long nextAttack;
    private boolean judging;
    /** The attack the blood on the blade is for. */
    private int after;
    private Vec3 aimed = Vec3.ZERO, pinAt, awayAt;
    @Nullable private Arena court;
    @Nullable private UUID target;
    @Nullable private Shackles shackles;
    private Vec3 home;
    private final List<Line> lines = new ArrayList<>();
    private final List<double[]> groove = new ArrayList<>();
    /** All of it that is on the floor to be seen. */
    private final List<FireMark> written = new ArrayList<>();
    private Vec3 cutFrom = Vec3.ZERO;
    private long dragged = -99;
    private final java.util.ArrayDeque<float[]> recent = new java.util.ArrayDeque<>();
    /** What each challenger has had of him lately: when, and how many hearts. */
    private final java.util.Map<UUID, java.util.ArrayDeque<double[]>> dealt = new java.util.HashMap<>();
    private boolean testHold, spoken;
    /** Chops in a row; whether the next chop is to be a double; whether the next swing follows a throw. */
    private int chopsRunning;
    private boolean doubleNext, follow;
    private int awayTicks;
    private long freeUntil, lookBackUntil;

    public Executioner(EntityType<? extends Executioner> type, Level level) {
        super(type, level);
        xpReward = 800;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, darktorch.boss.BossHealth.attribute(darktorch.boss.BossHealth.CAP)).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.ARMOR, 0).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.always(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ACTION, ENTERING);
        builder.define(DATA_FORM, 1);
        builder.define(DATA_LIT, false);
    }

    public int action() { return entityData.get(DATA_ACTION); }
    public int form() { return entityData.get(DATA_FORM); }
    public boolean lit() { return entityData.get(DATA_LIT); }
    public float actionAge(float partial) { return tickCount - actionStart + partial; }
    /** What he did before this, and for how long, so that one movement can run into the next. */
    public int lastAction() { return lastAction; }
    public float lastActionAge() { return lastAge; }
    /** What the blow was that he is following through. */
    public int swung() { return swung; }
    /** For the client: the axe sticks from the second blow of a double, not from a single chop. */
    public boolean doubled() { return doubled; }
    public List<Line> lines() { return List.copyOf(lines); }
    public int grooves() { return groove.size(); }
    @Nullable public Shackles shackles() { return shackles; }
    /** Whether the axe is stuck in the floor or the block, when shots and blows land from anywhere. */
    public boolean stuck() { return action() == STUCK || action() == BITTEN; }
    public boolean kneeling() { return action() == KNEELING || action() == SENTENCED; }

    public Mood mood() {
        int a = action();
        if (inScene() || kneeling()) return Mood.RITE;
        if (level() instanceof ServerLevel l && l.getGameTime() < freeUntil) return Mood.UNHURRIED;
        if (a == WALK && awayTicks >= WAIT_AFTER) return Mood.WAITING;
        return Mood.COMING;
    }
    /** Whether his head has lain still long enough for the blow. */
    public boolean ready() { return action() == KNEELING && actionTicks >= KNEEL + STILL; }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!DATA_ACTION.equals(key) || !level().isClientSide()) return;
        lastAction = shown;
        lastAge = tickCount - actionStart;
        shown = action();
        if (shown != SWUNG && shown != WALK) swung = shown;
        if (shown == STUCK) doubled = lastAction == REDOUBLE;
        actionStart = tickCount;
    }

    private void act(int a) {
        entityData.set(DATA_ACTION, a);
        actionTicks = 0;
        actionStart = tickCount;
    }

    public void court(Arena a) { court = a; }
    public void accuse(Player p) { target = p.getUUID(); }

    @Nullable
    private ServerPlayer condemned(ServerLevel level) {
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

    private double floor() { return court != null ? court.floor() : Arena.FLOOR[4]; }
    private double roof() { return middle().y + Arena.ROOF; }

    private Vec3 facing() {
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
    }

    /** A quarter turn a second toward a point, at most. */
    private void turnTo(Vec3 at) {
        turnTo(at, TURN);
    }

    private void turnTo(Vec3 at, double most) {
        Vec3 d = at.subtract(position());
        if (d.horizontalDistanceSqr() < 0.01) return;
        float want = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90;
        setYRot(Mth.approachDegrees(getYRot(), want, (float) most));
        yBodyRot = yHeadRot = getYRot();
    }

    private void root() {
        getNavigation().stop();
        setDeltaMovement(0, getDeltaMovement().y, 0);
    }

    // ---- Each tick ----

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        actionTicks++;
        long now = level.getGameTime();
        ServerPlayer p = condemned(level);
        tickLines(level, now);
        tickGroove(level, now);
        written.removeIf(FireMark::isRemoved);
        if (testHold && action() == WALK) return;
        if (p == null && action() != KNEELING && action() != SENTENCED) return;
        switch (action()) {
            case ENTERING -> {
                root();
                if (actionTicks % 10 == 0) level.playSound(null, blockPosition(), SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 2.4f, 0.5f);
                if (actionTicks >= ENTER) {
                    act(WALK);
                    nextAttack = now + 20;
                }
            }
            case WALK -> walk(level, p, now);
            case BLOODING -> {
                root();
                if (actionTicks == 2) level.playSound(null, blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 1.6f, 0.5f);
                if (actionTicks >= BLOOD) {
                    entityData.set(DATA_LIT, true);
                    begin(level, after);
                }
            }
            case CHOP -> {
                root();
                if (actionTicks < CHOP_WARN / 2) turnTo(p.position());
                if (actionTicks == 1) level.playSound(null, blockPosition(), darktorch.abyss.AbyssSounds.BOSS_HOOD_BREATH.get(), SoundSource.HOSTILE, 1.5f, 1);
                if (actionTicks >= CHOP_WARN) chop(level, now);
            }
            case DOUBLE -> {
                root();
                if (actionTicks < CHOP_WARN / 2) turnTo(p.position());
                if (actionTicks == 1) level.playSound(null, blockPosition(), darktorch.abyss.AbyssSounds.BOSS_HOOD_BREATH.get(), SoundSource.HOSTILE, 1.5f, 1);
                if (actionTicks >= CHOP_WARN) bounce(level);
            }
            case REDOUBLE -> {
                root();
                if (actionTicks >= AGAIN) chop(level, now);
            }
            case TURNING -> {
                root();
                if (actionTicks == 1) level.playSound(null, blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.HOSTILE, 2f, 0.4f);
                if (actionTicks >= REAP_WARN) fullTurn(level, now);
            }
            case STUCK -> {
                root();
                if (actionTicks == 1) level.playSound(null, blockPosition(), darktorch.abyss.AbyssSounds.BOSS_AXE_RING.get(), SoundSource.HOSTILE, 1.5f, 1);
                if (actionTicks >= STUCK_FOR) {
                    done(now);
                    // Unhurried: he works the axe free, shakes it once, and takes a full second to face you again.
                    freeUntil = now + FREE;
                    // Stayed within 4 of a single chop: the next chop is a double.
                    doubleNext = p != null && distanceTo(p) <= 4;
                }
            }
            case REAP -> {
                root();
                if (actionTicks < REAP_WARN / 2) turnTo(p.position());
                if (actionTicks == 1) level.playSound(null, blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.HOSTILE, 2f, 0.5f);
                if (actionTicks >= REAP_WARN) reap(level, now);
            }
            case RISING -> {
                root();
                if (actionTicks < RISING_WARN / 2) turnTo(p.position());
                if (actionTicks >= RISING_WARN) rising(level, now);
            }
            case HEEL -> {
                root();
                if (actionTicks >= HEEL_WARN) heel(level, p, now);
            }
            case SUMMONING -> {
                root();
                if (actionTicks % 4 == 0) level.playSound(null, blockPosition(), SoundEvents.CHAIN_STEP, SoundSource.HOSTILE, 1.6f, 0.6f);
                // Its shadow runs all the way out, because it takes you anywhere along its line.
                if (actionTicks == 1) written.add(FireMark.chain(level, this, middle(), clamp(middle().add(aimed.subtract(middle()).normalize().scale(2 * floor()))), now + SUMMON_WARN - 1));
                if (actionTicks >= SUMMON_WARN) summon(level, p, now);
            }
            case SWUNG -> {
                if (actionTicks >= SWING) done(now);
            }
            case PINNING, AWAY, STEPPING, RAISING -> block(level, p, now);
            case BITTEN -> {
                root();
                if (actionTicks % 10 == 0) level.sendParticles(ParticleTypes.CRIT, middle().x, middle().y + 1, middle().z, 6, 0.3, 0.2, 0.3, 0.1);
                if (actionTicks >= BITE) done(now);
            }
            case KNEELING -> {
                root();
                if (ready() && !spoken && p != null) {
                    spoken = true;
                    level.playSound(null, blockPosition(), SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.AMBIENT, 0.4f, 0.4f);
                }
                if (ready() && p != null && actionTicks % 20 == 0) p.sendOverlayMessage(Component.translatable("message.darktorch.trial.sentence"));
            }
            case SENTENCED -> {
                root();
                if (actionTicks >= CRUMBLE) {
                    level.sendParticles(ParticleTypes.ASH, getX(), getY() + 1.5, getZ(), 120, 1, 1.5, 1, 0.02);
                    level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), 30, 0.8, 1, 0.8, 0.02);
                    level.playSound(null, blockPosition(), SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 2f, 0.5f);
                    crumbling = true;
                    hurtServer(level, damageSources().genericKill(), Float.MAX_VALUE);
                }
            }
            default -> act(WALK);
        }
    }

    private boolean crumbling;

    /** Walking at you, at 3 a second and a quarter turn a second; the heel and the summons build while he walks. */
    private void walk(ServerLevel level, ServerPlayer p, long now) {
        Vec3 to = p.position().subtract(position()).multiply(1, 0, 1);
        double d = to.length();
        awayTicks = d > 8 ? awayTicks + 1 : 0;
        // Unhurried, or turning his head to whoever struck him from behind: he stands, and his body does not turn yet.
        if (now < freeUntil || now < lookBackUntil) {
            root();
            getLookControl().setLookAt(p);
            return;
        }
        // Waiting: stay off for 2 s and he goes to stand behind the block, the axe grounded, facing you across it.
        if (awayTicks >= WAIT_AFTER && summonCount < SUMMON_AT) {
            Vec3 mid = middle(), back = mid.subtract(p.position().subtract(mid).multiply(1, 0, 1).normalize().scale(2));
            if (Math.hypot(getX() - back.x, getZ() - back.z) > 1) {
                turnTo(back);
                Vec3 step = facing().scale(SPEED);
                setDeltaMovement(step.x, getDeltaMovement().y, step.z);
            } else {
                root();
                turnTo(p.position());
            }
            summonCount++;
            if (summonCount >= SUMMON_AT && now >= nextAttack) {
                summonCount = 0;
                act(SUMMONING);
                aimed = new Vec3(p.getX(), middle().y, p.getZ());
                level.playSound(null, blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2f, 0.5f);
            }
            return;
        }
        turnTo(p.position());
        Vec3 f = facing();
        boolean behind = d <= HEEL_REACH && to.normalize().dot(f) < -0.2;
        heelCount = behind ? heelCount + 1 : 0;
        boolean away = d > 8 || !p.onGround() && !p.isInLiquid();
        summonCount = Math.max(0, summonCount + (away ? 1 : -1));
        if (d > 3.5) {
            Vec3 step = f.scale(SPEED), next = position().add(step), mid = middle();
            if (Math.hypot(next.x - mid.x, next.z - mid.z) < floor() - 1.5) setDeltaMovement(step.x, getDeltaMovement().y, step.z);
            else root();
            if (form() >= 2) groove(level, now);
            if (tickCount % 7 == 0) level.playSound(null, blockPosition(), SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 1.6f, 0.5f);
        } else root();
        if (form() >= 2 && tickCount % 10 == 0) level.playSound(null, blockPosition(), SoundEvents.GRINDSTONE_USE, SoundSource.HOSTILE, 1.2f, 0.5f);
        if (now < nextAttack) return;
        // He lets you finish eating: an executioner, not a brawler.
        if (p.isUsingItem() && p.getUseItem().has(net.minecraft.core.component.DataComponents.FOOD) && d <= CHOP_REACH) return;
        if (summonCount >= SUMMON_AT) {
            summonCount = 0;
            act(SUMMONING);
            // Led, if you're in the air.
            Vec3 at = p.position();
            if (!p.onGround()) at = at.add(p.getDeltaMovement().multiply(1, 0, 1).scale(SUMMON_WARN));
            aimed = new Vec3(at.x, middle().y, at.z);
            level.playSound(null, blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2f, 0.5f);
            return;
        }
        if (heelCount >= HEEL_AFTER && form() == 1) {
            heelCount = 0;
            act(HEEL);
            return;
        }
        double ahead = to.normalize().dot(f);
        int swing = -1;
        // Behind him in form one, near enough: half the time the full turn, without waiting for the heel.
        if (form() == 1 && ahead < -0.2 && d > HEEL_REACH && d <= REAP_REACH && getRandom().nextBoolean()) swing = TURNING;
        else if (d <= CHOP_REACH && ahead > 0.85 && (d > 3.5 || form() == 3 || follow)) swing = CHOP;
        else if (d <= REAP_REACH && ahead > 0) swing = form() == 1 ? REAP : RISING;
        if (swing < 0) return;
        // Never more than two chops running: the third choice is the sweep, or he walks on.
        if (swing == CHOP && chopsRunning >= 2 && !follow) {
            if (d <= REAP_REACH && ahead > 0) swing = form() == 1 ? REAP : RISING;
            else return;
        }
        if (swing == CHOP && (doubleNext || form() == 3 && getRandom().nextBoolean())) swing = DOUBLE;
        chopsRunning = swing == CHOP || swing == DOUBLE ? chopsRunning + 1 : 0;
        doubleNext = false;
        follow = false;
        swings++;
        int every = form() == 1 ? 3 : form() == 2 ? 2 : 1;
        judging = swings % every == 0;
        if (judging && !lit()) {
            after = swing;
            act(BLOODING);
        } else begin(level, swing);
    }

    private void begin(ServerLevel level, int swing) {
        act(swing);
    }

    /** The double chop's first blow: lighter and shorter, and it bounces. No Judgment from it; that comes from the second. */
    private void bounce(ServerLevel level) {
        Vec3 f = facing(), from = position(), to = from.add(f.scale(DOUBLE_REACH));
        level.playSound(null, BlockPos.containing(to), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.8f, 0.7f);
        for (ServerPlayer hit : level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(DOUBLE_REACH + 1), e -> near(e.position(), from, to) <= 1.0 + e.getBbWidth() / 2))
            blow(level, hit, BOUNCE_HEARTS);
        act(REDOUBLE);
    }

    /** Form one's full turn: the reap's half-ring goes on round into a whole ring, and its back half reaches in to his legs. */
    private void fullTurn(ServerLevel level, long now) {
        Vec3 f = facing();
        level.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2.4f, 0.3f);
        for (ServerPlayer hit : level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(REAP_REACH + 1), e -> true)) {
            Vec3 to = hit.position().subtract(position()).multiply(1, 0, 1);
            double d = to.length();
            if (d > REAP_REACH + 0.5 || d < REAP_INSIDE && to.dot(f) >= 0) continue;
            blow(level, hit, REAP_HEARTS);
            throwBy(hit, to.lengthSqr() < 0.01 ? f.reverse() : to.normalize().scale(0.75), 0.3);
            follow = true;
        }
        Trial.burnPlaced(level, position(), REAP_REACH, roof());
        if (judging) {
            Vec3 across = f.scale(2 * floor());
            judgment(level, position().subtract(across), position().add(across), now);
        }
        act(SWUNG);
    }

    /** An attack is over: 2.5 s to the next warning. */
    private void done(long now) {
        act(WALK);
        nextAttack = now + (follow ? SWING : GAP);
        if (form() < 3) entityData.set(DATA_LIT, false);
    }

    // ---- The swings ----

    /** 7 hearts down a strip 7 long, and the axe sticks for 2 s. Judgment runs on along its line across the floor. */
    private void chop(ServerLevel level, long now) {
        Vec3 f = facing(), from = position(), to = from.add(f.scale(CHOP_REACH));
        level.playSound(null, BlockPos.containing(to), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.4f, 0.4f);
        level.playSound(null, BlockPos.containing(to), SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 2.4f, 0.5f);
        for (ServerPlayer hit : level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(CHOP_REACH + 1), e -> near(e.position(), from, to) <= 1.0 + e.getBbWidth() / 2))
            blow(level, hit, CHOP_HEARTS);
        Trial.burnPlaced(level, from.add(to).scale(0.5), CHOP_REACH / 2, roof());
        if (judging) judgment(level, to, to.add(f.scale(2 * floor())), now);
        act(STUCK);
    }

    /** A half-ring of reach 6: 4 hearts and thrown 4 along the swing, never out toward the lava. Inside 2, you're safe. */
    private void reap(ServerLevel level, long now) {
        Vec3 f = facing(), side = new Vec3(f.z, 0, -f.x);
        level.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2.4f, 0.4f);
        for (ServerPlayer hit : level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(REAP_REACH + 1), e -> true)) {
            Vec3 to = hit.position().subtract(position()).multiply(1, 0, 1);
            double d = to.length();
            if (d < REAP_INSIDE || d > REAP_REACH + 0.5 || to.dot(f) < 0) continue;
            blow(level, hit, REAP_HEARTS);
            // Along the swing: the tangent at you, sideways.
            Vec3 tangent = new Vec3(-to.z, 0, to.x).normalize();
            if (tangent.dot(side) < 0) tangent = tangent.reverse();
            throwBy(hit, tangent.scale(0.75), 0.3);
            // He follows: the next swing is a chop aimed where you land, and it comes as soon as he can.
            follow = true;
        }
        Trial.burnPlaced(level, position(), REAP_REACH, roof());
        if (judging) {
            Vec3 across = side.scale(2 * floor());
            judgment(level, position().subtract(across), position().add(across), now);
        }
        act(SWUNG);
    }

    /** Form two's rising cut: a dark line 6 long, 4 hearts, thrown 5 straight up. Its Judgment runs on like a chop's. */
    private void rising(ServerLevel level, long now) {
        Vec3 f = facing(), from = position(), to = from.add(f.scale(RISING_REACH));
        level.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.HOSTILE, 2.4f, 0.4f);
        for (ServerPlayer hit : level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(RISING_REACH + 1), e -> near(e.position(), from, to) <= 0.8 + e.getBbWidth() / 2)) {
            blow(level, hit, RISING_HEARTS);
            throwBy(hit, Vec3.ZERO, 1.05);
        }
        Trial.burnPlaced(level, from.add(to).scale(0.5), RISING_REACH / 2, roof());
        if (judging) judgment(level, to, to.add(f.scale(2 * floor())), now);
        act(SWUNG);
    }

    /** Behind him for 3 s: a stamp backward, 2 hearts and a 3-block shove. */
    private void heel(ServerLevel level, ServerPlayer p, long now) {
        level.playSound(null, blockPosition(), SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 2.4f, 0.4f);
        Vec3 to = p.position().subtract(position()).multiply(1, 0, 1);
        if (to.length() <= HEEL_REACH + 1 && to.normalize().dot(facing()) < 0) {
            blow(level, p, HEEL_HEARTS);
            throwBy(p, to.normalize().scale(0.6), 0.25);
        }
        act(SWUNG);
    }

    /** The open hand closes: a chain from the block along the floor. On its line, you are reeled to 4 in front of him. */
    private void summon(ServerLevel level, ServerPlayer p, long now) {
        Vec3 from = middle(), along = aimed.subtract(from);
        Vec3 end = from.add(along.normalize().scale(2 * floor()));
        if (near(p.position(), from, end) <= 1.0 + p.getBbWidth() / 2 && p.position().y < from.y + 4) {
            Vec3 at = position().add(facing().scale(4));
            p.teleportTo(level, at.x, middle().y, at.z, Set.of(), p.getYRot(), p.getXRot(), true);
            lands(level, damageSources().mobAttack(this), p, SUMMON_HEARTS);
            level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 1.6f, 0.5f);
        }
        act(SWUNG);
    }

    /** An axe blow: through a shield, the shield is knocked aside for 5 s and half comes through. */
    private void blow(ServerLevel level, ServerPlayer p, float hearts) {
        if (p.isBlocking()) {
            ItemStack shield = p.getUseItem();
            p.stopUsingItem();
            p.getCooldowns().addCooldown(shield, SHIELD_TORN);
            level.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BREAK.value(), SoundSource.PLAYERS, 1.4f, 0.7f);
            hearts /= 2;
        }
        p.setInvulnerableTime(0);
        p.damageCooldownTime = 0;
        lands(level, damageSources().mobAttack(this), p, hearts);
    }

    /** So many hearts, by the rules every boss keeps, and never more than so many in any three seconds. Only the block is outside this. */
    private void lands(ServerLevel level, DamageSource source, ServerPlayer p, float hearts) {
        if (!darktorch.ModConfigs.EXECUTIONER_IN_LINE.get()) {
            p.hurtServer(level, source, Judgment.raw(hearts));
            return;
        }
        long now = level.getGameTime();
        java.util.ArrayDeque<double[]> had = dealt.computeIfAbsent(p.getUUID(), k -> new java.util.ArrayDeque<>());
        while (!had.isEmpty() && had.peekFirst()[0] <= now - MOST_OVER) had.removeFirst();
        double left = MOST_HEARTS;
        for (double[] d : had) left -= d[1];
        double takes = Math.min(hearts, left);
        if (takes > 0.01 && darktorch.abyss.mob.Blows.hit(level, source, p, takes)) had.addLast(new double[] {now, takes});
    }

    /** Throws are set distances, whatever armour says. */
    private static void throwBy(ServerPlayer p, Vec3 flat, double up) {
        p.setDeltaMovement(flat.x, up, flat.z);
        p.needsSync = true;
    }

    /** Distance from a point to a segment, flat. */
    static double near(Vec3 at, Vec3 a, Vec3 b) {
        double dx = b.x - a.x, dz = b.z - a.z, len = dx * dx + dz * dz;
        double t = len < 1e-6 ? 0 : Mth.clamp(((at.x - a.x) * dx + (at.z - a.z) * dz) / len, 0, 1);
        return Math.hypot(at.x - (a.x + t * dx), at.z - (a.z + t * dz));
    }

    // ---- Judgment lines and the groove ----

    private void judgment(ServerLevel level, Vec3 from, Vec3 to, long now) {
        // Kept to the floor.
        Vec3 a = clamp(from), b = clamp(to);
        Line l = new Line(a, b, now + LINE_RISE);
        lines.add(l);
        written.add(FireMark.line(level, this, a, b, 0.75, l.rise, l.end));
        level.playSound(null, BlockPos.containing(a), SoundEvents.FIRE_AMBIENT, SoundSource.HOSTILE, 2f, 0.6f);
    }

    private Vec3 clamp(Vec3 at) {
        Vec3 mid = middle(), off = at.subtract(mid).multiply(1, 0, 1);
        double r = floor() + 0.5;
        return off.length() > r ? mid.add(off.normalize().scale(r)) : new Vec3(at.x, mid.y, at.z);
    }

    private void tickLines(ServerLevel level, long now) {
        for (Iterator<Line> it = lines.iterator(); it.hasNext(); ) {
            Line l = it.next();
            double len = l.from.distanceTo(l.to);
            if (now < l.rise) continue;
            if (!l.risen) {
                l.risen = true;
                level.playSound(null, BlockPos.containing(l.from.add(l.to).scale(0.5)), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.4f, 0.5f);
                for (double s = 0; s <= len; s += 1) Trial.burnPlaced(level, l.from.lerp(l.to, s / Math.max(len, 1)), 0.75, roof());
            }
            if (now % 4 == 0) for (double s = 0; s <= len; s += 3) level.sendParticles(ParticleTypes.LAVA, Mth.lerp(s / len, l.from.x, l.to.x), l.from.y + 0.2, Mth.lerp(s / len, l.from.z, l.to.z), 1, 0.2, 0.1, 0.2, 0);
            for (ServerPlayer hit : level.getEntitiesOfClass(ServerPlayer.class, new net.minecraft.world.phys.AABB(l.from, l.to).inflate(1.5, 4, 1.5), e -> !l.hit.contains(e.getUUID()) && near(e.position(), l.from, l.to) <= 0.75 + e.getBbWidth() / 2)) {
                l.hit.add(hit.getUUID());
                hit.setInvulnerableTime(0);
                hit.damageCooldownTime = 0;
                lands(level, Judgment.by(level, this, this), hit, JUDGMENT_HEARTS);
            }
            if (now >= l.end) it.remove();
        }
    }

    /** Form two on: the dragged axe leaves fire for 3 s behind it, on his right, where its head trails. */
    private void groove(ServerLevel level, long now) {
        Vec3 f = facing(), at = position().add(f.scale(-1.8)).add(new Vec3(-f.z, 0, f.x).scale(0.9));
        at = new Vec3(at.x, middle().y, at.z);
        groove.add(new double[] {at.x, at.y, at.z, now + GROOVE});
        // To be seen, it is cut into lengths. A new one starts wherever the axe is put down again.
        if (now - dragged > 2) cutFrom = at;
        dragged = now;
        if (at.distanceTo(cutFrom) < 0.7) return;
        written.add(FireMark.groove(level, this, cutFrom, at, now + GROOVE));
        cutFrom = at;
    }

    private void tickGroove(ServerLevel level, long now) {
        groove.removeIf(g -> g[3] <= now);
        if (groove.isEmpty()) return;
        if (now % 20 != 0) return;
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(2 * floor()), e -> true))
            for (double[] g : groove)
                if (Math.abs(p.getX() - g[0]) < 0.7 && Math.abs(p.getZ() - g[2]) < 0.7 && Math.abs(p.getY() - g[1]) < 1.5) {
                    lands(level, damageSources().inFire(), p, GROOVE_HEARTS);
                    break;
                }
    }

    /** Every fire on the floor and on the challenger goes out. */
    private void quench(ServerLevel level, @Nullable ServerPlayer p) {
        lines.clear();
        groove.clear();
        written.forEach(FireMark::discard);
        written.clear();
        if (p != null) p.clearFire();
        entityData.set(DATA_LIT, false);
    }

    // ---- The block ----

    /** At two thirds and again at one third. Pinned to the block, he walks to the far edge and comes back in four steps; one link taut at a time. */
    private void startBlock(ServerLevel level, ServerPlayer p) {
        scenes++;
        quench(level, p);
        Vec3 mid = middle(), u = p.position().subtract(mid).multiply(1, 0, 1);
        u = u.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : u.normalize();
        pinAt = mid.add(u.scale(1.0));
        awayAt = mid.subtract(u.scale(floor() - 2));
        if (shackles == null || shackles.isRemoved()) {
            shackles = Court.SHACKLES.get().create(level, EntitySpawnReason.TRIGGERED);
            shackles.setPos(mid.x, mid.y + 1, mid.z);
            level.addFreshEntity(shackles);
        }
        shackles.links(scenes == 1 ? LINKS_ONE : LINKS_TWO);
        level.playSound(null, BlockPos.containing(mid), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2.4f, 0.5f);
        p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.executioner.block"));
        act(PINNING);
    }

    private void block(ServerLevel level, ServerPlayer p, long now) {
        // Pinned against the block, facing him. Nothing dodges the four chains.
        if (p.position().distanceTo(pinAt) > 0.3) p.teleportTo(level, pinAt.x, pinAt.y, pinAt.z, Set.of(), p.getYRot(), p.getXRot(), true);
        p.setDeltaMovement(Vec3.ZERO);
        switch (action()) {
            case PINNING -> {
                root();
                if (actionTicks >= PIN) act(AWAY);
            }
            case AWAY -> {
                Vec3 to = awayAt.subtract(position()).multiply(1, 0, 1);
                // His back to you as he goes, and round again at the edge.
                turnTo(to.length() > 0.4 && actionTicks < AWAY_FOR - 14 ? awayAt : middle(), 14);
                if (to.length() > 0.4) setDeltaMovement(to.normalize().scale(Math.min(0.4, to.length())).add(0, getDeltaMovement().y, 0));
                if (actionTicks >= AWAY_FOR) {
                    setPos(awayAt.x, getY(), awayAt.z);
                    act(STEPPING);
                }
            }
            case STEPPING -> {
                root();
                turnTo(middle(), 14);
                // Each step a quarter of the way in, louder than the last. He leans into it, and is carried over at the end of the second.
                Vec3 stand = middle().add(awayAt.subtract(middle()).normalize().scale(2.5));
                double over = Mth.clamp((actionTicks % STEP == 0 ? STEP : actionTicks % STEP) / (double) STEP * 2.5 - 1.5, 0, 1), whole = (actionTicks - 1) / STEP;
                Vec3 at = awayAt.lerp(stand, (whole + over * over * (3 - 2 * over)) / STEPS);
                setPos(at.x, getY(), at.z);
                if (form() >= 2 && over > 0) groove(level, now);
                if (actionTicks % STEP == 0) {
                    int step = actionTicks / STEP;
                    level.playSound(null, blockPosition(), SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 1.2f + step * 0.5f, 0.5f);
                    // The next link pulls taut on each of the first two steps; the last as the axe goes up.
                    if (step <= 2 && shackles != null) taut(level, step);
                    if (step >= STEPS) {
                        act(RAISING);
                        if (shackles != null) taut(level, 3);
                        // The last there is to be told: it's over them, and they're still held.
                        level.playSound(null, blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 3f, 0.5f);
                        p.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.executioner.raises"));
                    }
                }
            }
            case RAISING -> {
                root();
                turnTo(middle());
                if (actionTicks >= RAISE) fall(level, p, now);
            }
            default -> {}
        }
    }

    private void taut(ServerLevel level, int k) {
        shackles.taut(k);
        level.playSound(null, shackles.blockPosition(), SoundEvents.CHAIN_HIT, SoundSource.HOSTILE, 1.6f, 0.5f + k * 0.15f);
    }

    /** The axe comes down on the block. All four broken, you're thrown clear and it bites deep; any left, 12 hearts. */
    private void fall(ServerLevel level, ServerPlayer p, long now) {
        boolean free = shackles != null && shackles.allBroken();
        level.playSound(null, BlockPos.containing(middle()), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.8f, 0.3f);
        if (shackles != null) {
            shackles.discard();
            shackles = null;
        }
        if (free) {
            Vec3 away = pinAt.subtract(middle()).multiply(1, 0, 1).normalize();
            Vec3 clear = middle().add(away.scale(4));
            p.teleportTo(level, clear.x, clear.y, clear.z, Set.of(), p.getYRot(), p.getXRot(), true);
            act(BITTEN);
        } else {
            p.setInvulnerableTime(0);
            p.damageCooldownTime = 0;
            p.hurtServer(level, Judgment.by(level, this, this), Judgment.raw(BLOCK_HEARTS));
            act(SWUNG);
        }
        entityData.set(DATA_FORM, scenes + 1);
        if (scenes >= 2) entityData.set(DATA_LIT, true);
    }

    // ---- Being hurt ----

    public boolean inScene() {
        int a = action();
        return a == PINNING || a == AWAY || a == STEPPING || a == RAISING;
    }

    /** His health as the fight counts it: about five minutes of a sword, with the two scenes at the block. */
    public static double worth() {
        return darktorch.ModConfigs.EXECUTIONER_HEALTH.get();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (crumbling || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && !kneeling()) {
            // /kill and the void still work.
            crumbling = true;
            return super.hurtServer(level, source, amount);
        }
        if (action() == ENTERING || inScene() || action() == SENTENCED) return false;
        if (source.getEntity() instanceof ServerPlayer p) {
            target = p.getUUID();
            // Struck from behind while walking: he stops, and turns his head first, slowly.
            Vec3 to = p.position().subtract(position()).multiply(1, 0, 1);
            if (action() == WALK && to.lengthSqr() > 0.01 && to.normalize().dot(facing()) < -0.2) lookBackUntil = level.getGameTime() + LOOK_BACK;
        }
        if (kneeling()) {
            // Only a blow struck by the challenger's own hand, once his head has lain still.
            if (ready() && source.getDirectEntity() instanceof ServerPlayer p && p.getUUID().equals(target)) {
                act(SENTENCED);
                level.playSound(null, BlockPos.containing(middle()), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 3f, 0.5f);
            }
            return false;
        }
        // Shots from further than 8 glance off the axe, unless it is stuck.
        if (source.getDirectEntity() instanceof Projectile && source.getEntity() != null && source.getEntity().distanceTo(this) > SHOTS_FROM && !stuck()) {
            level.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.8f, 1.6f);
            return false;
        }
        // What he is worth (Balance, Part N3).
        amount = darktorch.boss.BossHealth.take(this, worth(), amount);
        if (action() == BITTEN) amount *= BITTEN_TAKES;
        long now = level.getGameTime();
        while (!recent.isEmpty() && recent.peekFirst()[0] < now - BURST_WINDOW) recent.removeFirst();
        float taken = 0;
        for (float[] r : recent) taken += r[1];
        amount = Math.min(amount, getMaxHealth() / 10 - taken);
        float stop = stop();
        if (getHealth() <= stop) return false;
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt) recent.addLast(new float[] {now, amount});
        if (getHealth() <= stop + 0.01f && source.getEntity() instanceof ServerPlayer p) {
            if (scenes < 2) startBlock(level, p);
            else kneel(level, p);
        }
        return hurt;
    }

    /** Where damage stops: at each form's threshold, so no form is skipped, and at none he doesn't fall. */
    private float stop() {
        return scenes == 0 ? getMaxHealth() * 2 / 3 : scenes == 1 ? getMaxHealth() / 3 : 1;
    }

    /** Whatever the blow, after armour and every multiplier, health stops at the threshold. */
    @Override
    public void setHealth(float health) {
        if (tickCount > 0 && !crumbling && health < getHealth()) health = Math.max(health, Math.min(getHealth(), stop()));
        super.setHealth(health);
    }

    /** At no health he does not fall. Every fire goes out; he kneels on the far side of the block and lays his head down; the door stands open. */
    private void kneel(ServerLevel level, ServerPlayer p) {
        quench(level, p);
        Vec3 mid = middle(), u = p.position().subtract(mid).multiply(1, 0, 1);
        u = u.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : u.normalize();
        Vec3 at = mid.subtract(u.scale(1.8));
        setPos(at.x, getY(), at.z);
        Vec3 look = mid.subtract(at);
        setYRot((float) (Mth.atan2(look.z, look.x) * Mth.RAD_TO_DEG) - 90);
        yBodyRot = yHeadRot = getYRot();
        act(KNEELING);
        if (court != null) court.between(false);
    }

    @Override public boolean isPushable() { return false; }
    @Override public void knockback(double power, double x, double z, DamageSource source, float damage, boolean fromEffect) {}
    @Override public boolean fireImmune() { return true; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }

    @Override
    public void remove(RemovalReason reason) {
        if (shackles != null) shackles.discard();
        super.remove(reason);
    }

    // ---- For the tests ----

    public void hold(boolean held) { testHold = held; }
    public void skipEntrance() { act(WALK); }
    /** Starts an attack at once, as if it were time. */
    public void attackNow(int swing, boolean judged) {
        judging = judged;
        if (judged) entityData.set(DATA_LIT, true);
        act(swing);
    }
    /** Sets his form, as if the block scenes before it had passed. */
    public void formNow(int form) {
        scenes = form - 1;
        entityData.set(DATA_FORM, form);
        setHealth(form == 1 ? getMaxHealth() : form == 2 ? getMaxHealth() * 2 / 3 : getMaxHealth() / 3);
    }
    public void summonAim(Vec3 at) {
        aimed = at;
        act(SUMMONING);
    }
}
