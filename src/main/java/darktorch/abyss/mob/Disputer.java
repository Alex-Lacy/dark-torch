package darktorch.abyss.mob;

import darktorch.abyss.AbyssBlocks;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * One half of a dead king. There are two, in one hall, and they blame each other. The Elder died and has a great sword; the
 * Younger has the crown and a staff. {@link GreatScales} says whose turn it is.
 */
public class Disputer extends Monster {
    // ---- Starting numbers, for Balance ----
    public static final double HEALTH = 800, EACH_MORE = 0.6;
    private static final double CLEAVE = 2.5, LEAP = 3, LEAP_WAVE = 1.5, SECONDED = 3, CHARGE = 2.5, REBUKE = 1, BACK_AT = 0.25;
    /**
     * How near these two come to the twin princes everybody will think of, as one number: 0 and the Elder never leaves his
     * brother's side of the hall; 1 and he keeps on top of you. AL has it as an open question.
     */
    static final double PRESSES = 1;

    // ---- Timed to the movements ----
    public static final int RISES = 40, FLINCHES = 12, CUT_LANDS = 20, CUT_DONE = 44, LEAVES = 24, LANDS = 38, STUCK = 68, GRIPS = 6, OVERHEAD = 32, LETS_GO = 40, THROWN = 56, SECOND_CUT = 24, SECOND_DONE = 36, BOLT = 20, BETWEEN = 3, REBUKED = 36,
            KNOCK_1 = 6, KNOCK_2 = 14, WALL = 20, OBJECTED = 32, STRIKES = 24, APPEALED = 40, PANNED = 60, KNEELS = 200, DIES = 120,
            BACK_FROM = 23, BACK_LANDS = 12, BACK_DONE = 34, TOP = 31, HANGS = 10, ROW = 6, SECOND_AGAIN = 16;

    public enum Act { SIT, RISE, IDLE, WAIT, CLOSE, READY, CLEAVE, LEAP, FETCH, THRONE, CHARGE, SECONDED, REBUKE, OBJECTION, APPEAL, POINT, STAGGER, KNEEL, DEATH, RETURN, HANG, ROW, SECONDED_TWICE, POINT_TWICE }

    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Disputer.class, EntityDataSerializers.INT), FLINCH = SynchedEntityData.defineId(Disputer.class, EntityDataSerializers.INT);

    /** What each of them picks from when he has the floor: the Elder the first three, his brother the rest. */
    private enum Move { CLEAVE, LEAP, THRONE, REBUKE, OBJECTION, APPEAL }

    private final ServerBossEvent bar;
    private @Nullable GreatScales of;
    private @Nullable HallThrone throne;
    private @Nullable ServerPlayer foe;
    private int since, hits, leapCd, throneCd = 160, waits, chase;
    private boolean hit, follows, across, stayed, slams, once;
    private final Routine<Move> routine = new Routine<>();
    private Vec3 from = Vec3.ZERO, to = Vec3.ZERO, way = Vec3.ZERO;

    // ---- Client only ----
    private int began, flinched = -1000;
    private Act was = Act.SIT, before = Act.SIT;
    private int beforeFor = 1000;

    public Disputer(EntityType<? extends Disputer> type, Level level) {
        super(type, level);
        xpReward = 150;
        bar = new ServerBossEvent(UUID.randomUUID(), type.getDescription(), isElder() ? BossEvent.BossBarColor.YELLOW : BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
        bar.setVisible(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1);
    }

    /** Not a field: the constructor above this one asks before there would be one. */
    public boolean isElder() {
        return getType() == TiferetMobs.DISPUTER_ELDER.get();
    }

    void sits(GreatScales of, HallThrone on) {
        this.of = of;
        Vec3 front = Vec3.directionFromRotation(0, on.getYRot());
        snapTo(on.getX() + front.x * 0.1, on.getY(), on.getZ() + front.z * 0.1, on.getYRot(), 0);
        yBodyRot = yHeadRot = getYRot();
        act(Act.SIT);
    }

    // ---- Synced ----

    @Override
    protected BodyRotationControl createBodyControl() {
        return SquareOn.always(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACT, Act.IDLE.ordinal());
        builder.define(FLINCH, 0);
    }

    public Act act() {
        return Act.values()[Math.floorMod(entityData.get(ACT), Act.values().length)];
    }

    public void act(Act to) {
        entityData.set(ACT, to.ordinal());
        since = 0;
        hit = false;
        if (to != Act.WAIT) hits = 0;
        getNavigation().stop();
    }

    public float age(float partial) {
        return tickCount - began + partial;
    }

    /** What he was at before this, and for how long, so that one runs into the other. */
    public Act before() {
        return before;
    }

    public int beforeFor() {
        return beforeFor;
    }

    /** How long since the other one was hurt, on the client. */
    public float flinch(float partial) {
        return tickCount - flinched + partial;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (FLINCH.equals(key)) flinched = tickCount;
        if (!ACT.equals(key)) return;
        if (was != act()) {
            before = was;
            beforeFor = tickCount - began;
            began = tickCount;
        }
        was = act();
    }

    /** How far a throne he has hold of is over his head, 0 to 1. */
    public double lift(float partial) {
        double t = level().isClientSide() ? age(partial) : since;
        return act() != Act.THRONE ? 0 : Mth.smoothstep((float) Math.clamp((t - GRIPS) / (OVERHEAD - GRIPS), 0, 1));
    }

    // ---- What the scales ask ----

    public float share() {
        return getHealth() / getMaxHealth();
    }

    public boolean fallen() {
        return act() == Act.KNEEL || act() == Act.DEATH;
    }

    /** Whether he's in the middle of something, or getting over it. */
    boolean busy() {
        return act() != Act.IDLE && act() != Act.WAIT;
    }

    /** Hit three times while somebody else had the floor. */
    boolean interrupted() {
        return hits >= 3;
    }

    void stops() {
        if (busy() && act() != Act.STAGGER) return;
        act(Act.IDLE);
    }

    void grow(int fighters) {
        Blows.grow(this, HEALTH, EACH_MORE, fighters);
    }

    /** Healed level with the other. */
    void mended(float share) {
        setHealth(Math.max(getHealth(), getMaxHealth() * share));
        if (level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.HEART, getX(), getY() + 2.6, getZ(), 8, 0.5, 0.4, 0.5, 0);
    }

    void looks(Entity at) {
        turn(at.position(), 14);
    }

    /** Picks something to do about somebody. {@code all} is false while his brother is down, and he won't leave him. */
    void chooses(boolean all) {
        if (of == null || (foe = of.mark(this)) == null) return;
        double d = foe.position().subtract(position()).horizontalDistance(), up = foe.getY() - of.getY();
        boolean high = up > 2.5;
        HallThrone shelter = shelter(foe);
        if (isElder()) {
            boolean throwable = all && throneCd <= 0 && nearest() != null;
            // With no thrones left to throw, he comes himself.
            boolean none = nearest() == null;
            routine.may(Move.CLEAVE, high ? 0.5 : d < 5 ? 6 : d < 12 ? 3 : 1).may(Move.LEAP, leapCd > 0 && !none || routine.last() == Move.LEAP && !hit ? 0 : d < 5 && !high ? 1.5 : 5)
                    .may(Move.THRONE, !throwable ? 0 : shelter != null ? 8 : high || d > 12 ? 6 : 1.5);
            Move move = routine.next(random::nextDouble, Move.CLEAVE);
            switch (move) {
                case THRONE -> {
                    // The one they're hiding behind, if they're hiding.
                    throne = shelter != null ? shelter : nearest();
                    throneCd = 260;
                    act(Act.FETCH);
                }
                case LEAP -> leaps(foe);
                default -> {
                    chase = 70;
                    // He has to get there first.
                    act(Act.CLOSE);
                }
            }
            return;
        }
        // He won't shut himself off from somebody who's trying to even things up.
        routine.may(Move.REBUKE, 4).may(Move.OBJECTION, !all || !of.mayWall() || of.better(this) ? 0 : d < 6 ? 6 : 2).may(Move.APPEAL, !all || !of.maySwing() ? 0 : shelter != null ? 7 : 2);
        Move move = routine.next(random::nextDouble, Move.REBUKE);
        boolean known = routine.knows(move);
        routine.met(move);
        switch (move) {
            case OBJECTION -> {
                of.raised();
                Vec3 mine = position(), his = of.other(this).position(), across = his.subtract(mine).multiply(1, 0, 1);
                if (across.length() < 4) across = foe.position().subtract(mine).multiply(1, 0, 1);
                across = across.normalize();
                Vec3 at = mine.lerp(his, 0.5);
                // Down the hall and not over it, some of the time.
                if (known && random.nextInt(5) < 2) across = new Vec3(-across.z, 0, across.x);
                // Not through anybody.
                double off = foe.position().subtract(at).dot(across);
                if (Math.abs(off) < 2) at = at.subtract(across.scale((off < 0 ? -1 : 1) * (2 - Math.abs(off))));
                objects(at, across);
            }
            case APPEAL -> {
                of.loosed();
                appeals(known && random.nextInt(5) < 2);
            }
            default -> act(known && random.nextInt(5) < 2 ? Act.ROW : Act.REBUKE);
        }
    }

    /** The throne that's between him and somebody, or null. */
    private @Nullable HallThrone shelter(ServerPlayer p) {
        Vec3 a = position().add(0, 1.2, 0), b = p.position().add(0, 0.9, 0);
        for (HallThrone t : of.thrones()) if (t.stands() && open(t) && t.getBoundingBox().inflate(0.2).clip(a, b).isPresent()) return t;
        return null;
    }

    /** Whether there's nothing between him and it: his brother's wall, as a rule. */
    private boolean open(HallThrone t) {
        return level().clip(new net.minecraft.world.level.ClipContext(position().add(0, 2.5, 0), t.position().add(0, 2.5, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this)).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }

    private @Nullable HallThrone nearest() {
        return of == null ? null : of.thrones().stream().filter(t -> t.stands() && distanceTo(t) < 14 && open(t)).min(java.util.Comparator.comparingDouble(t -> t.distanceToSqr(this))).orElse(null);
    }

    private void leaps(ServerPlayer p) {
        foe = p;
        leapCd = 90;
        across = false;
        act(routine.knows(Move.LEAP) && random.nextInt(5) < 2 ? Act.HANG : Act.LEAP);
        routine.met(Move.LEAP);
    }

    // ---- What they do together ----

    /** The Younger's wall, on a line. */
    void objects(Vec3 at, Vec3 across) {
        to = at;
        way = across;
        act(Act.OBJECTION);
    }

    void appeals(boolean once) {
        this.once = once;
        act(Act.APPEAL);
    }

    void points(ServerPlayer p, boolean twice) {
        foe = p;
        act(twice ? Act.POINT_TWICE : Act.POINT);
    }

    void cleaves(ServerPlayer p) {
        foe = p;
        chase = 40;
        act(Act.CLOSE);
    }

    /** The Elder's cut, which comes down the line of the staff. */
    void seconds(boolean twice) {
        act(twice ? Act.SECONDED_TWICE : Act.SECONDED);
    }

    /** Through his brother's wall. */
    void follows(ServerPlayer p) {
        foe = p;
        follows = true;
        waits = WALL + 8;
        act(Act.READY);
    }

    /** To the far end of the scales' path, with them between. */
    void leapsAcross(ServerPlayer p) {
        foe = p;
        across = true;
        act(Act.LEAP);
    }

    // ---- What he does ----

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (of == null) {
            // Called up by hand: a hall comes with him, wherever he is.
            if (tickCount > 5) {
                GreatScales s = new GreatScales(TiferetMobs.GREAT_SCALES.get(), level);
                s.setPos(position());
                level.addFreshEntity(s);
                discard();
            }
            return;
        }
        if (of.isRemoved()) {
            discard();
            return;
        }
        since++;
        leapCd--;
        throneCd--;
        bar(level);
        if (foe != null && (!Blows.fair(foe) || !of.holds(foe.position(), 1))) foe = of.mark(this);
        switch (act()) {
            case SIT -> setDeltaMovement(0, 0, 0);
            case RISE -> {
                if (since < 32) setDeltaMovement(Vec3.directionFromRotation(0, getYRot()).scale(0.045));
                if (since >= RISES) act(Act.IDLE);
            }
            case IDLE -> stands();
            case WAIT -> waits();
            case CLOSE -> closes();
            case READY -> readies();
            case CLEAVE -> cleave(level);
            case RETURN -> returns(level);
            case LEAP, HANG -> leap(level);
            case FETCH -> fetch();
            case THRONE -> lifts(level);
            case CHARGE -> charge(level);
            case SECONDED, SECONDED_TWICE -> {
                boolean twice = act() == Act.SECONDED_TWICE;
                if (foe != null) turn(foe.position(), 10);
                if (since == 4 || twice && since == SECOND_CUT + 3) sound(Voices.ELDER_LIFTS.get(), 1.5f, since == 4 ? 1.2f : 1.5f);
                if (since >= SECOND_DONE + (twice ? SECOND_AGAIN : 0)) act(Act.IDLE);
            }
            case REBUKE, ROW -> rebuke(level);
            case OBJECTION -> objection(level);
            case APPEAL -> {
                turn(of.position(), 14);
                if (since == 4) sound(Voices.SCALES_CHAIN.get(), 2, 0.8f);
                if (since < STRIKES && since % 2 == 0) {
                    double t = (double) since / STRIKES;
                    Vec3 at = of.position().add(0, Mth.lerp(t, 2, GreatScales.CEILING), 0).lerp(position().add(0, 3, 0), Math.max(0, 1 - t * 2.5));
                    // A spark for each pass.
                    for (int k = once ? 0 : -1; k <= (once ? 0 : 1); k++) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x + k * 0.7, at.y - Math.abs(k) * 0.7, at.z, 4, 0.06, 0.06, 0.06, 0.01);
                }
                if (since == STRIKES) of.swings(level, once);
                if (since >= APPEALED) act(Act.IDLE);
            }
            case POINT, POINT_TWICE -> point(level);
            case STAGGER -> {
                if (since >= PANNED) act(Act.IDLE);
            }
            case KNEEL -> kneels(level);
            case DEATH -> setDeltaMovement(getDeltaMovement().multiply(0, 1, 0));
        }
    }

    /** While his brother has the floor. */
    private void waits() {
        ServerPlayer p = of.mark(this);
        // Up in the scales: they both stop and look at that.
        if (p != null && p.getY() > of.getY() + 2.5) {
            getNavigation().stop();
            turn(p.position(), 8);
            return;
        }
        // He has had the worst of it. He gets back to a throne, and leaves it to the other.
        Disputer other = of.other(this);
        if (p != null && other != null && of.shields(other) && distanceTo(p) < 9) {
            HallThrone t = of.thrones().stream().filter(x -> x.stands() && x.distanceTo(p) > 7).min(java.util.Comparator.comparingDouble(x -> x.distanceToSqr(this))).orElse(null);
            if (t != null) {
                turn(p.position(), 10);
                if (distanceTo(t) > 3) walk(t.position().add(Vec3.directionFromRotation(0, t.getYRot()).scale(2)), 0.8);
                return;
            }
        }
        looks(other);
    }

    /** Between one thing and the next. The Younger keeps his distance, at a walk. */
    private void stands() {
        if (of == null || foe == null && (foe = of.mark(this)) == null) return;
        double d = foe.position().subtract(position()).horizontalDistance();
        Disputer other = of.other(this);
        if (other != null && other.act() == Act.KNEEL && distanceTo(other) > 5) {
            getNavigation().moveTo(other, isElder() ? 0.9 : 1);
            return;
        }
        turn(foe.position(), 12);
        if (of.shields(this) && other != null) {
            // Between them and his brother.
            Vec3 off = other.position().subtract(foe.position()).multiply(1, 0, 1);
            if (off.length() > 3) {
                walk(foe.position().add(off.normalize().scale(Math.min(isElder() ? 3 : 5, off.length() / 2))), 1);
                return;
            }
        }
        if (isElder()) {
            if (d > 4 && PRESSES > 0) walk(foe.position(), 0.8 * PRESSES);
            else if (other != null && !other.fallen()) {
                // Round to where they're between the two of them.
                Vec3 off = foe.position().subtract(other.position()).multiply(1, 0, 1);
                if (off.length() > 2) walk(foe.position().add(off.normalize().scale(3.2)), 0.6);
            } else getNavigation().stop();
        } else if (d < 9 && since % 8 == 1) {
            // Away from them, and round the wall when his back's to it.
            Vec3 off = position().subtract(foe.position()).multiply(1, 0, 1).normalize(), out = position().subtract(of.position()).multiply(1, 0, 1), at = position().add(off.scale(5));
            if (at.subtract(of.position()).horizontalDistance() > 15) {
                double side = out.x * off.z - out.z * off.x > 0 ? 1 : -1, a = Math.atan2(out.z, out.x) + side * 0.5;
                at = of.position().add(Math.cos(a) * 15, 0, Math.sin(a) * 15);
            }
            walk(at, 0.85);
        }
    }

    private void walk(Vec3 at, double speed) {
        if (since % 8 == 1 || getNavigation().isDone()) getNavigation().moveTo(at.x, at.y, at.z, speed);
    }

    private void closes() {
        if (foe == null) {
            act(Act.IDLE);
            return;
        }
        turn(foe.position(), 14);
        if (foe.position().subtract(position()).horizontalDistance() < 3.6 && foe.getY() - getY() < 2.5) act(Act.CLEAVE);
        else if (chase-- <= 0) {
            if (leapCd <= 0) leaps(foe);
            else act(Act.IDLE);
        } else if (chase % 6 == 0) getNavigation().moveTo(foe, 1.15);
    }

    private void cleave(ServerLevel level) {
        if (since == 1) sound(Voices.ELDER_SCRAPE.get(), 1.8f, 0.8f);
        if (since < CUT_LANDS - 5) {
            if (foe != null) turn(foe.position(), 10);
            Vec3 tip = position().subtract(Vec3.directionFromRotation(0, getYRot()).scale(1.6));
            if (since > 3) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, tip.x, tip.y + 0.1, tip.z, 2, 0.2, 0.05, 0.2, 0.05);
        }
        if (since == CUT_LANDS - 3) setDeltaMovement(Vec3.directionFromRotation(0, getYRot()).scale(0.5));
        if (since == BACK_FROM) {
            boolean met = routine.knows(Move.CLEAVE), was = stayed;
            routine.met(Move.CLEAVE);
            // For somebody who stood there.
            stayed = foe != null && foe.position().subtract(position()).horizontalDistance() < 4.6;
            if (met && stayed && random.nextFloat() < (was ? 0.7f : 0.35f)) {
                act(Act.RETURN);
                return;
            }
        }
        if (since == CUT_LANDS) {
            sound(Voices.ELDER_BLOW.get(), 2, 0.8f);
            Vec3 ahead = Vec3.directionFromRotation(0, getYRot());
            Blows.ripple(level, position().add(ahead.scale(2)), 4, 0.3, ahead, 0.1);
            for (ServerPlayer p : of.players()) {
                Vec3 off = p.position().subtract(position()), flat = off.multiply(1, 0, 1);
                // Inside his arm there's room.
                if (Math.abs(off.y) < 2.6 && flat.length() > 1.3 && flat.length() < 4.6 && flat.normalize().dot(ahead) > -0.1 && Blows.hit(level, this, p, CLEAVE * of.harder())) Blows.push(p, flat, 0.6, 0.2);
            }
        }
        if (since >= CUT_DONE) act(Act.IDLE);
    }

    /** The point never left the floor. Round, and back the way it came, and lighter. */
    private void returns(ServerLevel level) {
        Vec3 ahead = Vec3.directionFromRotation(0, getYRot());
        if (since == 1) sound(Voices.ELDER_SCRAPE.get(), 2, 1.1f);
        if (since < BACK_LANDS) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX() + ahead.x * 2.4, getY() + 0.1, getZ() + ahead.z * 2.4, 2, 0.5, 0.05, 0.5, 0.05);
        if (since == BACK_LANDS) {
            sound(Voices.ELDER_BLOW.get(), 1.6f, 1);
            for (ServerPlayer p : of.players()) {
                Vec3 off = p.position().subtract(position()), flat = off.multiply(1, 0, 1);
                if (Math.abs(off.y) < 2.6 && flat.length() > 1.3 && flat.length() < 4.6 && flat.normalize().dot(ahead) > -0.1 && Blows.hit(level, this, p, CLEAVE * 0.6 * of.harder())) Blows.push(p, flat, 0.5, 0.2);
            }
        }
        if (since >= BACK_DONE) act(Act.IDLE);
    }

    /** How far into a leap he is, with the time he hangs under the ceiling taken out. */
    public static float leapt(Act act, float since) {
        return act != Act.HANG || since < TOP ? since : Math.max(TOP, since - HANGS);
    }

    private boolean leaping() {
        return act() == Act.LEAP || act() == Act.HANG;
    }

    private void leap(ServerLevel level) {
        int since = (int) leapt(act(), this.since);
        // Up there, he looks again for where to come down.
        if (act() == Act.HANG && this.since > TOP && this.since < TOP + HANGS && foe != null) {
            Vec3 out = foe.position().subtract(of.position()).multiply(1, 0, 1);
            if (out.length() > 17.5) out = out.normalize().scale(17.5);
            to = to.lerp(of.position().add(out), 0.3);
            if (this.since % 2 == 0) level.sendParticles(ParticleTypes.WHITE_ASH, foe.getX(), Math.min(foe.getY() + 6, of.getY() + 11), foe.getZ(), 20, 0.7, 0.4, 0.7, 0);
        }
        if (foe == null && since < LEAVES) {
            act(Act.IDLE);
            return;
        }
        if (since < LEAVES) {
            turn(foe.position(), 14);
            if (since == 2) sound(Voices.ELDER_CROUCH.get(), 2, 0.8f);
            // Dust comes down over whoever it's for.
            if (since % 3 == 0) level.sendParticles(ParticleTypes.WHITE_ASH, foe.getX(), Math.min(foe.getY() + 6, of.getY() + 11), foe.getZ(), 14, 0.7, 0.4, 0.7, 0);
        }
        if (since == LEAVES) {
            from = position();
            to = foe.position();
            if (across) {
                // Past them, on the line the pans run along.
                Vec3 past = to.subtract(of.position());
                double side = past.x >= 0 ? 1 : -1, end = past.z > 0 ? 1 : -1;
                to = of.position().add(side * GreatScales.REACH, 0, end * Math.min(13, Math.abs(past.z) + 5));
            }
            Vec3 out = to.subtract(of.position()).multiply(1, 0, 1);
            if (out.length() > 17.5) out = out.normalize().scale(17.5);
            to = of.position().add(out);
            way = new Vec3(0, Math.max(5, Math.min(9.5, foe.getY() - of.getY() + 1)), 0);
            sound(Voices.ELDER_LEAPS.get(), 2.5f, 0.7f);
            setNoGravity(true);
            noPhysics = true;
        }
        if (since >= LEAVES && since < LANDS) {
            double t = (since - LEAVES + 1.0) / (LANDS - LEAVES);
            Vec3 at = from.lerp(to, t).add(0, way.y * 4 * t * (1 - t), 0);
            setDeltaMovement(Vec3.ZERO);
            setPos(at);
            for (ServerPlayer p : of.players()) if (!hit && p.getY() > of.getY() + 1.5 && p.position().add(0, 0.9, 0).distanceTo(at.add(0, 1.4, 0)) < 2.2) {
                hit = true;
                if (Blows.hit(level, this, p, LEAP * of.harder())) Blows.push(p, to.subtract(from), 0.4, -1);
            }
        }
        if (since == LANDS) {
            setNoGravity(false);
            noPhysics = false;
            sound(Voices.ELDER_LANDS.get(), 3.5f, 0.7f);
            Blows.ripple(level, position(), 6, 0.5);
            of.clear(level, position(), 4);
            for (ServerPlayer p : of.players()) {
                Vec3 off = p.position().subtract(position());
                if (off.horizontalDistance() < 2 && Math.abs(off.y) < 2.5) {
                    hit = true;
                    if (Blows.hit(level, this, p, LEAP * of.harder())) Blows.push(p, off, 0.6, 0.35);
                }
            }
            of.wave(position(), 6.5, LEAP_WAVE * of.harder(), this);
        }
        if (since >= STUCK) act(Act.IDLE);
    }

    private void fetch() {
        if (throne == null || !throne.stands() || since > 110) {
            // Not that way, then.
            chase = 50;
            act(foe == null ? Act.IDLE : Act.CLOSE);
            return;
        }
        Vec3 front = throne.position().add(Vec3.directionFromRotation(0, throne.getYRot()).scale(1.9)), left = front.subtract(position());
        if (left.horizontalDistance() > 0.9) {
            walk(front, 1.15);
            turn(front, 14);
            return;
        }
        act(Act.THRONE);
        sound(Voices.ELDER_LIFTS.get(), 3, 0.6f);
    }

    private void lifts(ServerLevel level) {
        if (throne == null || throne.isRemoved()) {
            act(Act.IDLE);
            return;
        }
        if (since < GRIPS) turn(throne.position(), 25);
        if (since == GRIPS) throne.lifted(this);
        // Somebody right under him gets it brought down on them. He doesn't turn to throw.
        if (since == OVERHEAD - 6) slams = foe != null && foe.position().subtract(position()).horizontalDistance() < 5;
        if (since > OVERHEAD - 14 && since < (slams ? OVERHEAD - 5 : LETS_GO) && foe != null) turn(foe.position(), 16);
        if (since == LETS_GO) {
            Vec3 at = slams ? position().add(Vec3.directionFromRotation(0, getYRot()).scale(3)) : foe != null ? foe.position().add(foe.getKnownMovement().multiply(4, 0, 4)) : of.position();
            throne.thrown(position().add(0, 3.2, 0).add(Vec3.directionFromRotation(0, getYRot()).scale(0.6)), at);
            sound(Voices.ELDER_THROWS.get(), 2.5f, 0.7f);
            throne = null;
        }
        if (throne == null && since < LETS_GO) act(Act.IDLE);
    }

    /** He looks at them through it while it's being raised. */
    private void readies() {
        if (foe == null) {
            act(Act.IDLE);
            return;
        }
        turn(foe.position(), 12);
        if (since < waits) return;
        way = foe.position().subtract(position()).multiply(1, 0, 1).normalize();
        act(Act.CHARGE);
        sound(Voices.ELDER_LEAPS.get(), 2, 0.9f);
    }

    private void charge(ServerLevel level) {
        turn(position().add(way), 30);
        setDeltaMovement(way.x * 0.62, getDeltaMovement().y, way.z * 0.62);
        if (follows) {
            BlockPos ahead = BlockPos.containing(position().add(way.scale(1.3)).add(0, 1, 0));
            for (BlockPos p : new BlockPos[] {ahead, BlockPos.containing(position().add(way.scale(2)).add(0, 1, 0))}) if (follows && level.getBlockState(p).is(AbyssBlocks.JUDGMENT_LIGHT.get())) {
                follows = false;
                of.unwall(level);
                sound(Voices.ELDER_BREAKS.get(), 3, 0.7f);
                level.sendParticles(ParticleTypes.END_ROD, p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 90, 0.9, 1.3, 0.9, 0.25);
            }
        }
        if (!hit) for (ServerPlayer p : of.players()) if (p.position().subtract(position()).length() < 2 && Blows.hit(level, this, p, CHARGE * of.harder())) {
            hit = true;
            Blows.push(p, way, 1.1, 0.35);
        }
        boolean wall = position().add(way.scale(2)).subtract(of.position()).horizontalDistance() > 18.5;
        if (since > 34 || wall) {
            follows = false;
            setDeltaMovement(getDeltaMovement().multiply(0.2, 1, 0.2));
            // Out of breath, which is the opening.
            act(Act.STAGGER);
            since = PANNED - 26;
        }
    }

    private void rebuke(ServerLevel level) {
        if (foe == null) foe = of.mark(this);
        if (foe == null) {
            act(Act.IDLE);
            return;
        }
        boolean row = act() == Act.ROW;
        int between = row ? ROW : BETWEEN;
        if (since < BOLT + between * 2) turn(foe.position(), 14);
        // Three lights at the end of the staff: side by side, or one over another.
        if (since < BOLT && since % 2 == 0) {
            Vec3 at = staff(), side = Vec3.directionFromRotation(0, getYRot() + 90);
            for (int k = -1; k <= 1; k++) level.sendParticles(ParticleTypes.END_ROD, at.x + (row ? 0 : side.x * k * 0.7), at.y + 0.6 + (row ? k * 0.6 : -Math.abs(k) * 0.4), at.z + (row ? 0 : side.z * k * 0.7), 1, 0, 0, 0, 0);
        }
        if (since < BOLT && since % 6 == 1) sound(Voices.YOUNGER_TAPS.get(), 1, 0.9f + since * 0.03f);
        for (int k = 0; k < 3; k++) if (since == BOLT + k * between) {
            var all = of.players();
            ServerPlayer at = all.isEmpty() ? foe : all.size() == 1 ? all.getFirst() : k == 0 ? foe : all.get(random.nextInt(all.size()));
            RebukeBolt.loose(level, of, this, at, staff(), REBUKE * of.harder(), row ? 0 : (k - 1) * 0.14);
            sound(Voices.YOUNGER_BOLT.get(), 1.5f, 1 + k * 0.1f);
        }
        if (since >= REBUKED + (row ? 2 * (ROW - BETWEEN) : 0)) act(Act.IDLE);
    }

    /** The end of the staff, held out. */
    public Vec3 staff() {
        Vec3 ahead = Vec3.directionFromRotation(0, getYRot());
        return position().add(ahead.scale(2)).add(0, 1.9, 0);
    }

    private void objection(ServerLevel level) {
        turn(to, 14);
        if (since % 3 == 1 && since < WALL) of.line(level, to, way);
        if (since == KNOCK_1 || since == KNOCK_2) sound(Voices.YOUNGER_KNOCK.get(), 2.5f, 0.9f);
        if (since == WALL) of.wall(level, to, way);
        if (since >= OBJECTED) act(Act.IDLE);
    }

    private void point(ServerLevel level) {
        if (foe == null) {
            act(Act.IDLE);
            return;
        }
        if (since == 1) sound(Voices.YOUNGER_TAPS.get(), 1.6f, 0.8f);
        // The line stops following a third of a second before the cut.
        // The staff stays where it is after the first of two, and finds them again.
        boolean twice = act() == Act.POINT_TWICE;
        if (twice && since == SECOND_CUT + 2) sound(Voices.YOUNGER_TAPS.get(), 1.6f, 1.1f);
        if (since < SECOND_CUT - 7 || twice && since > SECOND_CUT && since < SECOND_CUT + SECOND_AGAIN - 7) {
            turn(foe.position(), 14);
            Vec3 at = foe.position().add(0, 0.9, 0).subtract(staff()).normalize();
            // The length of the hall, and not into the floor at their feet.
            way = new Vec3(at.x, Math.max(at.y, -0.035), at.z).normalize();
        }
        if (since < SECOND_CUT + (twice ? SECOND_AGAIN : 0) && since % 2 == 0) for (double k = 0; k < 26; k += 0.9) {
            Vec3 at = staff().add(way.scale(k));
            if (of.holds(at, 0) && at.y > of.getY()) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 1, 0.02, 0.02, 0.02, 0);
        }
        if (since == SECOND_CUT) of.cuts(level, staff(), way, SECONDED);
        if (twice && since == SECOND_CUT + SECOND_AGAIN) of.cuts(level, staff(), way, SECONDED * 0.6);
        if (since >= SECOND_DONE + (twice ? SECOND_AGAIN : 0)) act(Act.IDLE);
    }

    /** Struck by a pan. */
    void panned(ServerLevel level) {
        if (act() == Act.STAGGER || fallen() || act() == Act.SIT || act() == Act.RISE) return;
        if (leaping() && since >= LEAVES) {
            setNoGravity(false);
            noPhysics = false;
        }
        if (throne != null && act() == Act.THRONE && throne.held() == this) throne.thrown(position().add(0, 3, 0), position().add(Vec3.directionFromRotation(0, getYRot()).scale(2)));
        sound(Voices.SCALES_STRUCK.get(), 3, 0.7f);
        act(Act.STAGGER);
        setHealth(Math.max(1, getHealth() - 14));
    }

    // ---- Down ----

    private void kneels(ServerLevel level) {
        setDeltaMovement(getDeltaMovement().multiply(0, 1, 0));
        if (since == 1) sound(Voices.DISPUTERS_KNEELS.get(), 2, isElder() ? 0.7f : 1);
        if (since > 16 && since % 50 == 0) sound(Voices.DISPUTERS_KNEELS.get(), 1.2f, (isElder() ? 0.8f : 1.1f) + since * 0.001f);
        if (since < KNEELS) return;
        setHealth((float) (getMaxHealth() * BACK_AT));
        sound(Voices.DISPUTERS_SPEAK.get(), 2.5f, isElder() ? 0.6f : 1);
        act(Act.IDLE);
    }

    /** Both of them, facing each other. */
    void dies(Disputer other) {
        setNoGravity(false);
        noPhysics = false;
        act(Act.DEATH);
        Vec3 off = other.position().subtract(position());
        float yaw = (float) Math.toDegrees(Math.atan2(-off.x, off.z));
        setYRot(yaw);
        yBodyRot = yHeadRot = yaw;
        bar.setProgress(0);
    }

    /** What's left of him goes. */
    void falls() {
        bar.removeAllPlayers();
        if (level() instanceof ServerLevel level) {
            net.minecraft.world.entity.ExperienceOrb.award(level, position(), xpReward);
            level.sendParticles(ParticleTypes.ASH, getX(), getY() + 0.8, getZ(), 60, 0.4, 0.6, 0.4, 0.02);
        }
        discard();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || of == null) return super.hurtServer(level, source, amount);
        if (fallen() || act() == Act.SIT || act() == Act.RISE || of.mood() == GreatScales.Mood.ENTRANCE || source.getEntity() instanceof Disputer) return false;
        if (leaping() && noPhysics && source.getEntity() == null) return false;
        boolean hurt = super.hurtServer(level, source, Blows.capped(this, amount));
        if (!hurt) return false;
        // They're one man.
        Disputer other = of.other(this);
        if (other != null && !other.fallen()) {
            other.entityData.set(FLINCH, other.entityData.get(FLINCH) + 1);
            if (random.nextInt(2) == 0) other.sound(Voices.DISPUTERS_BREATH.get(), 0.9f, other.isElder() ? 0.7f : 1.1f);
        }
        if (act() == Act.WAIT && source.getEntity() instanceof Player) hits++;
        return true;
    }

    /** Neither of them dies while the other's standing. */
    @Override
    public void die(DamageSource source) {
        if (level() instanceof ServerLevel level && of != null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !fallen()) {
            setHealth(1);
            dead = false;
            removeAllEffects();
            clearFire();
            setNoGravity(false);
            noPhysics = false;
            if (throne != null && throne.held() == this) throne.discard();
            act(Act.KNEEL);
            of.falls(level, this);
            return;
        }
        super.die(source);
    }

    // ---- Odds and ends ----

    private void turn(Vec3 at, float most) {
        Vec3 off = at.subtract(position());
        if (off.horizontalDistanceSqr() < 0.01) return;
        float yaw = Mth.approachDegrees(getYRot(), (float) Math.toDegrees(Math.atan2(-off.x, off.z)), most);
        setYRot(yaw);
        yBodyRot = yHeadRot = yaw;
    }

    private void bar(ServerLevel level) {
        bar.setVisible(of != null && of.fighting());
        bar.setProgress(act() == Act.KNEEL ? rising(since) : fallen() ? 0 : Mth.clamp(share(), 0, 1));
        if (since % 20 != 0) return;
        for (ServerPlayer p : java.util.List.copyOf(bar.getPlayers())) if (!of.holds(p.position(), 12)) bar.removePlayer(p);
        for (ServerPlayer p : level.players()) if (of.holds(p.position(), 6)) bar.addPlayer(p);
    }

    /** While he's down, the bar fills as he gets up. */
    private static float rising(int since) {
        return (float) (BACK_AT * Math.clamp((double) since / KNEELS, 0, 1));
    }

    private void sound(SoundEvent sound, float volume, float pitch) {
        level().playSound(null, getX(), getY() + 1.5, getZ(), sound, getSoundSource(), volume, pitch);
    }

    /** Whoever goes out of sight of it stops seeing its bar, even if they went somewhere so far off that nothing here runs any more. */
    @Override
    public void stopSeenByPlayer(net.minecraft.server.level.ServerPlayer p) {
        super.stopSeenByPlayer(p);
        bar.removePlayer(p);
    }

    @Override
    public void remove(RemovalReason reason) {
        bar.removeAllPlayers();
        super.remove(reason);
    }

    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean causeFallDamage(double distance, float modifier, DamageSource source) { return false; }
    @Override public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance e) { return !e.is(net.minecraft.world.effect.MobEffects.SLOWNESS) && super.canBeAffected(e); }
    @Override protected @Nullable SoundEvent getAmbientSound() { return null; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return Voices.DISPUTERS_HURT.get(); }
    @Override public float getVoicePitch() { return isElder() ? 0.75f : 1.05f; }
}
