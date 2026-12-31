package darktorch.garden.makeshift.life;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.doing.Doing;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What one body has in mind of its owner: what it is in the middle of, whether it is being asked for, when it may next sleep. Kept on the body and never saved. */
public final class Living {
    /** In the order they are asked. */
    public static final List<Supplier<Doing>> URGENT = List.of(Busy::new, Unmade::new, GoesAlong::new, Sleeps::new, Toddles::new, Greets::new), IDLE = List.of(Sees::new, Naps::new);
    public static final List<Consumer<Makeshift>> TICKS = List.of(Living::tick);

    private static final String KEPT = "life";
    /** Ticks it stays up once a hand has woken it. */
    static final int STAYS_UP = 600;
    /** Blocks: how near a hand must be to lift it, how near anyone must come to wake a wild one, how far its new owner gets before it runs after them. */
    private static final double LIFTED = 3, WOKEN = 3, LEFT = 6;
    /** How far its owner goes to have been away, and how near they come to be home again. */
    private static final double AWAY = 32, HOME = 12;
    /** How many of one owner's are up at once. */
    static final int UP = 12;

    /** The act it is seeing through, until when, for whom, and what comes of it. */
    private int scene = Acts.NONE;
    private long until;
    private @Nullable UUID with;
    private @Nullable Runnable then;
    private boolean asking, ownerWasAway;
    boolean leaving;
    /** Told to sleep by an operator. */
    boolean told;
    long awakeUntil;
    /** Who a wild one that has just woken toddles over to. */
    private @Nullable UUID toddles;

    static Living of(Makeshift m) {
        return (Living) m.notes.computeIfAbsent(KEPT, k -> new Living());
    }

    /** Whether it is asleep, or settling down to be. */
    public static boolean asleep(Makeshift m) {
        return m.act() == LifeActs.SLEEP || m.act() == LifeActs.STACK;
    }

    /** Whether it is waking, being rebuilt or being picked up, and shouldn't be started on anything else. */
    public static boolean busy(Makeshift m) {
        Living l = of(m);
        return l.scene != Acts.NONE || l.asking;
    }

    /** It stands still and does this to the end, looking at somebody. */
    static void scene(Makeshift m, int act, int ticks, @Nullable ServerPlayer with, @Nullable Runnable then) {
        Living l = of(m);
        l.scene = act;
        l.until = m.level().getGameTime() + ticks;
        l.with = with == null ? null : with.getUUID();
        l.then = then;
        l.asking = false;
        m.walk().halt(m);
        m.act(act);
    }

    static void rouse(Makeshift m) {
        of(m).awakeUntil = m.level().getGameTime() + STAYS_UP;
        scene(m, LifeActs.ROUSE, LifeActs.ROUSE_TICKS, null, null);
    }

    static @Nullable ServerPlayer owner(Makeshift m) {
        return m.owner != null && m.level().getPlayerByUUID(m.owner) instanceof ServerPlayer p ? p : null;
    }

    static float towards(Vec3 from, Vec3 to) {
        return (float) Math.toDegrees(Math.atan2(from.x - to.x, to.z - from.z));
    }

    /** The same, but square with the world, as whole blocks stand. */
    static float squarely(Vec3 from, Vec3 to) {
        return Math.round(towards(from, to) / 90) * 90f;
    }

    private static void turn(Makeshift m, Vec3 to) {
        float yaw = Mth.approachDegrees(m.getYRot(), towards(m.position(), to), 15);
        m.setYRot(yaw);
        m.yBodyRot = m.yHeadRot = yaw;
    }

    /** Whether its owner is crouching over it to lift it. */
    static boolean asks(Makeshift m, ServerPlayer p) {
        if (!p.isShiftKeyDown() || m.headOut() || p.distanceTo(m) > LIFTED || Family.fits(p.getMainHandItem())) return false;
        Vec3 from = p.getEyePosition();
        return m.getBoundingBox().inflate(0.3).clip(from, from.add(p.getViewVector(1).scale(LIFTED + 2))).isPresent();
    }

    // ---- Every tick ----

    static void tick(Makeshift m) {
        if (!Bodies.stands(m)) return;
        Living l = of(m);
        long now = m.level().getGameTime();
        Record r = m.record == null ? null : Records.of(m);
        if (r != null && !r.woken) {
            m.walk().halt(m);
            if (m.act() != LifeActs.STACK) m.act(LifeActs.STACK);
            if (m.tickCount % 5 == 0) for (var p : m.level().players()) if (p instanceof ServerPlayer s && !p.isSpectator() && !p.isSleeping() && p.distanceTo(m) <= WOKEN && (r.meant == null || r.meant.equals(p.getUUID()))) {
                wakes(m, r, s);
                break;
            }
            return;
        }
        if (r != null && m.tickCount % 20 == 0 && m.mark().ordinal() != 0 && (r.marksWorn >> m.mark().ordinal() & 1) == 0) {
            r.marksWorn |= 1L << m.mark().ordinal();
            r.changed();
        }
        if (l.scene != Acts.NONE) {
            m.walk().halt(m);
            // Nothing of it moves until it has popped down to its own size.
            boolean whole = l.scene == LifeActs.WAKE && l.until - now > LifeActs.WAKE_TICKS - LifeActs.POPS;
            if (!whole && l.with != null && m.level().getPlayerByUUID(l.with) instanceof ServerPlayer p) turn(m, p.position());
            if (now < l.until) return;
            if (m.act() == l.scene) m.act(Acts.NONE);
            Runnable then = l.then;
            l.scene = Acts.NONE;
            l.then = null;
            if (then != null) then.run();
            return;
        }
        ServerPlayer owner = owner(m);
        boolean asks = owner != null && asks(m, owner);
        if (asks && m.act() == LifeActs.SLEEP) {
            rouse(m);
            return;
        }
        if (asks) {
            m.walk().halt(m);
            turn(m, owner.position());
            if (m.act() != LifeActs.ASK) m.act(LifeActs.ASK);
        } else if (l.asking && m.act() == LifeActs.ASK) m.act(Acts.NONE);
        l.asking = asks;
        if (owner == null || owner.distanceTo(m) > AWAY) l.ownerWasAway = true;
    }

    /** Somebody has come near a wild one. */
    static void wakes(Makeshift m, Record r, ServerPlayer p) {
        r.woken = true;
        r.changed();
        Hands.met(p, r);
        Living l = of(m);
        l.awakeUntil = m.level().getGameTime() + STAYS_UP;
        l.toddles = p.getUUID();
        scene(m, LifeActs.WAKE, LifeActs.WAKE_TICKS, p, null);
    }

    // ---- What it does ----

    /** Nothing else, while it sees something through. */
    static final class Busy implements Doing {
        @Override
        public boolean wants(Makeshift m) {
            return busy(m) || m.act() == LifeActs.STACK;
        }

        @Override
        public boolean done(Makeshift m, int t) {
            return !wants(m);
        }

        @Override
        public boolean holds() {
            return true;
        }
    }

    /** With fewer than three blocks it can't get up. */
    static final class Unmade implements Doing {
        private static int size(Makeshift m) {
            int n = 0;
            for (int i = 0; i < 3; i++) if (m.block(i) != null) n++;
            return n;
        }

        @Override
        public boolean wants(Makeshift m) {
            return size(m) < 3 && !m.headOut();
        }

        @Override
        public void start(Makeshift m) {
            m.walk().halt(m);
        }

        @Override
        public void tick(Makeshift m, int t) {
            if (busy(m)) return;
            int act = switch (size(m)) {
                case 0 -> LifeActs.BARE;
                case 1 -> LifeActs.WRIGGLE;
                default -> LifeActs.FLOP;
            };
            if (m.act() != act) m.act(act);
        }

        @Override
        public boolean done(Makeshift m, int t) {
            return !wants(m);
        }

        @Override
        public void stop(Makeshift m) {
            if (m.act() == LifeActs.BARE || m.act() == LifeActs.WRIGGLE || m.act() == LifeActs.FLOP) m.act(Acts.NONE);
        }

        @Override
        public boolean holds() {
            return true;
        }
    }

    /** One that has just been given its first owner runs after them and hops in. */
    static final class GoesAlong implements Doing {
        private static final int LONGEST = 100;
        private static final double THERE = 2.5;

        private static boolean unsettled(Makeshift m) {
            return m.record != null && m.owner != null && !Records.of(m).settled;
        }

        @Override
        public boolean wants(Makeshift m) {
            ServerPlayer p = owner(m);
            return p != null && !p.isSpectator() && p.isAlive() && unsettled(m) && p.distanceTo(m) > LEFT;
        }

        @Override
        public void tick(Makeshift m, int t) {
            ServerPlayer p = owner(m);
            if (p == null || busy(m)) return;
            // Some feet would never catch them up.
            if (p.distanceTo(m) <= THERE || t > LONGEST) Hands.goesIn(m, p);
            else if (t % 10 == 0) m.walk().go(m, p.position());
        }

        @Override
        public boolean done(Makeshift m, int t) {
            return owner(m) == null || !unsettled(m) || t > LONGEST * 2;
        }

        @Override
        public void stop(Makeshift m) {
            m.walk().halt(m);
        }

        @Override
        public boolean holds() {
            return true;
        }
    }

    /** Sleeps while its owner does, while they're away, and while twelve others of theirs are up. */
    static final class Sleeps implements Doing {
        @Override
        public boolean wants(Makeshift m) {
            if (m.level().getGameTime() < of(m).awakeUntil) return false;
            if (of(m).told) return true;
            if (m.record == null) return false;
            Record r = Records.of(m);
            UUID whose = r.owner != null ? r.owner : r.meant;
            if (whose == null) return false;
            if (!(m.level().getPlayerByUUID(whose) instanceof ServerPlayer p) || !Bodies.near(p, r)) return true;
            return p.isSleeping() || r.owner != null && tooMany(r);
        }

        private static boolean tooMany(Record r) {
            int before = 0;
            for (Makeshift o : Bodies.all()) if (r.owner.equals(o.owner) && o.record.compareTo(r.id) < 0) before++;
            return before >= UP;
        }

        @Override
        public void start(Makeshift m) {
            m.walk().halt(m);
        }

        @Override
        public boolean done(Makeshift m, int t) {
            return t % 20 == 0 && !wants(m);
        }

        @Override
        public void stop(Makeshift m) {
            if (m.act() == LifeActs.SLEEP) scene(m, LifeActs.ROUSE, LifeActs.ROUSE_TICKS, null, null);
        }

        @Override
        public int act() {
            return LifeActs.SLEEP;
        }
    }

    /** Newly woken, a wild one goes to whoever woke it, and falls over. */
    static final class Toddles implements Doing {
        private static final int LONGEST = 160;
        private static final double THERE = 2;

        private static @Nullable ServerPlayer to(Makeshift m) {
            UUID to = of(m).toddles;
            return to != null && m.level().getPlayerByUUID(to) instanceof ServerPlayer p ? p : null;
        }

        @Override
        public boolean wants(Makeshift m) {
            return to(m) != null;
        }

        @Override
        public void tick(Makeshift m, int t) {
            ServerPlayer p = to(m);
            if (p == null || busy(m)) return;
            if (t % 10 == 0) m.walk().go(m, p.position());
            if (p.distanceTo(m) > THERE && t < LONGEST) return;
            of(m).toddles = null;
            scene(m, LifeActs.TRIP, LifeActs.TRIP_TICKS, p, null);
        }

        @Override
        public boolean done(Makeshift m, int t) {
            return to(m) == null;
        }

        @Override
        public void stop(Makeshift m) {
            m.walk().halt(m);
        }
    }

    /** Its owner is home again. Each comes by its own walk, so wool is first and metal last. */
    static final class Greets implements Doing {
        private static final int LONGEST = 400;
        private static final double THERE = 2.5;

        @Override
        public boolean wants(Makeshift m) {
            ServerPlayer p = owner(m);
            return p != null && !p.isSpectator() && of(m).ownerWasAway && p.distanceTo(m) < HOME;
        }

        @Override
        public void tick(Makeshift m, int t) {
            ServerPlayer p = owner(m);
            if (p == null || busy(m)) return;
            if (t % 10 == 0) m.walk().go(m, p.position());
            if (p.distanceTo(m) > THERE && t < LONGEST) return;
            of(m).ownerWasAway = false;
            scene(m, LifeActs.GREET, LifeActs.GREET_TICKS, p, null);
        }

        @Override
        public boolean done(Makeshift m, int t) {
            return !wants(m) && !(owner(m) != null && of(m).ownerWasAway && t < LONGEST);
        }

        @Override
        public void stop(Makeshift m) {
            m.walk().halt(m);
        }
    }

    /** A block in its owner's hand is worth a bounce, once each time it is held out. */
    static final class Sees implements Doing {
        private static final double SIGHT = 5;
        private @Nullable Object seen;

        @Override
        public boolean wants(Makeshift m) {
            ServerPlayer p = m.level().getNearestPlayer(m, SIGHT) instanceof ServerPlayer s ? s : null;
            Object held = p != null && Family.fits(p.getMainHandItem()) && (m.owner == null || p.getUUID().equals(m.owner)) ? p.getMainHandItem().getItem() : null;
            if (held == null || held == seen) {
                if (held == null) seen = null;
                return false;
            }
            seen = held;
            return true;
        }

        @Override
        public void start(Makeshift m) {
            scene(m, LifeActs.SEE, LifeActs.SEE_TICKS, m.level().getNearestPlayer(m, SIGHT) instanceof ServerPlayer s ? s : null, null);
        }

        @Override
        public boolean done(Makeshift m, int t) {
            return !busy(m);
        }
    }

    /** A minute's sleep, for no reason. */
    static final class Naps implements Doing {
        private static final int LONG = 1200, SELDOM = 90;
        private static final double BESIDE = 2;

        @Override
        public boolean wants(Makeshift m) {
            return !m.stays && m.onGround() && m.level().getGameTime() >= of(m).awakeUntil && m.getRandom().nextInt(SELDOM) == 0;
        }

        @Override
        public void start(Makeshift m) {
            m.walk().halt(m);
            for (Makeshift o : ((ServerLevel) m.level()).getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(BESIDE), o -> o != m && o.act() == LifeActs.SLEEP)) Records.shared(m, o);
        }

        @Override
        public boolean done(Makeshift m, int t) {
            return t > LONG || m.level().getGameTime() < of(m).awakeUntil;
        }

        @Override
        public void stop(Makeshift m) {
            if (m.act() != LifeActs.SLEEP) return;
            scene(m, LifeActs.ROUSE, LifeActs.ROUSE_TICKS, null, null);
            of(m).awakeUntil = m.level().getGameTime() + STAYS_UP;
        }

        @Override
        public int act() {
            return LifeActs.SLEEP;
        }
    }
}
