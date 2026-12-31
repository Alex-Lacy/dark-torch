package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.game.visit.Visits;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.parts.GameParts;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Heads: with nothing better to do, a makeshift lifts its head off, leans back, and lobs it to whoever is looking at it. Hit it back; its body
 * runs under it and bumps it over again, a little faster each time. Down on your side of the halfway line, the point is the makeshift's. Down past
 * its body, it is yours. Down in front of its body, nobody has won anything: it runs to it, scoops it up and bumps it back. Then the body, which
 * can't see, claps for you or hops for itself, and feels about until it finds its head, or has it handed back.
 *
 * <p>Two makeshifts with nothing to do toss one between themselves, which nobody wins: one lobs its head, the other catches it over its own and
 * throws it back, and after a few of those it stays where it belongs. A player can bat it at any time, and then it is a game with them.
 */
public final class Heads implements Doing {
    /** Notes: whom to play with now, and the world's time before which it won't start by itself. */
    public static final String NOW = "heads.now", NEXT = "heads.next";
    /** The same for a toss: the time until which it is to start one if it can, and the time before which it won't be in another. */
    private static final String TOSS = "heads.toss", TOSSED = "heads.tossed";
    /** The note on each of those playing that says in which game. */
    private static final String ON = "heads.on";

    /** How near a player must be to be lobbed to, and to go on playing. */
    private static final double NEAR = 6, STILL_NEAR = 10;
    /** One time in this many that it thinks of it, it starts. */
    private static final int CHANCE = 4;
    private static final int POINTS = 5;
    /** Ticks before it starts again by itself: after a game, and after one nobody else joined in. */
    private static final int AFTER = 600, IGNORED = 2400, YOUNG = 60;
    private static final double SEES = 0.93;

    /** A flight's ticks at first and at its fastest, for a head of middling weight. */
    public static final int FIRST = 18, FASTEST = 10;
    /** Ticks before its body, which has no eyes just now, sets off after a head. */
    private static final int LISTENS = 4;
    /** Metal's returns are this many ticks quicker. */
    private static final int HARD = 2;

    /** From losing its head to having it back, however it goes: when it hops, when it stops missing, and when it comes by itself. */
    private static final int STIRS = 40, SURE = 54, HOMES = 86;
    private static final double PAST = 0.9, OVER_THE_LINE = 0.6;
    private static final float WRONG = 50;
    /** How far from the player it likes to serve from, how far out it can be and not mind, and how long it will take getting there. */
    private static final double PLACE = 4.5, STANDS_BACK = 5.2, NEARLY = 0.6;
    private static final int PLACES = 60;
    /** A loose head: how far past its body it can roll before it counts as past, ticks before it is given up, and the hop back up onto the neck. */
    private static final double ROLLS_PAST = 0.6;
    private static final int GIVES_UP = 120, SCOOP = 5;

    /** A toss: how far apart the two stand, how level, and how far the one who catches will go for it. */
    /** Ticks one has to have been about before it thinks of tossing by itself, and how near a crew keeps it from that, in blocks. */
    private static final int SETTLES = 1800;
    private static final double CREW_BY = 24;
    private static final double TOSS_LEAST = 3, TOSS_MOST = 6, TOSS_LEVEL = 1, GOES_FOR_IT = 2;
    /** How near its way anyone else can stand, how near another toss can be, and how high one with its own head on can catch. */
    private static final double CLEAR = 1, TOSSES_APART = 16, OVERHEAD = 1.75;
    /** One time in this many that it thinks of it, it starts. Ticks before either is in another, and if it came to nothing; and how long it waits for the other to look up. */
    private static final int TOSS_CHANCE = 10, TOSS_REST = 2400, TOSS_AGAIN = 200, LOOKS_UP = 60, SOON = 200;
    /** How many times it is thrown back, at least and at most. */
    private static final int RETURNS_LEAST = 2, RETURNS_MOST = 5;
    /** Everyone who has begun one that isn't over. */
    private static final Set<Makeshift> TOSSING = new HashSet<>();

    /** Whose point it is when a head comes down. */
    enum Whose { PLAYERS, ITS, NOBODYS }

    private enum Now { TURNING, WINDING, RALLY, BLIND, PUTTING, RESTING, CHEERING, OVER }

    private final boolean asked, tosses;
    private Now now = Now.OVER;
    private int t, points, bumps, caught, loose;
    private @Nullable UUID player;
    private @Nullable ThrownHead head;
    /** Where its body and the player each stood as it was lobbed: halfway between is the line. */
    private Vec3 mine = Vec3.ZERO, theirs = Vec3.ZERO;
    /** Where the player has been standing. */
    private Vec3 stood = Vec3.ZERO;
    /** How its body runs, and the other's in a toss. */
    private final HeadsFeet legs = new HeadsFeet(), others = new HeadsFeet();
    /** Who it is tossing with, where they stood, whether they are looking, whether it is on its way to them, how often they have thrown it back and how often they will. */
    private @Nullable Makeshift with, thrower;
    private Vec3 stands = Vec3.ZERO;
    private boolean ready, over;
    private int returns, most;
    /** Whether this was a toss, as long as no player has joined it. */
    private boolean tossing;
    private boolean joined, missed, scooping, placed;
    private int placing;
    /** Ticks after a point before it starts feeling about for its head. */
    private int feels;
    private float wrong;
    /** Hits in this rally, and the last one that was counted. */
    int rally;
    private int counted;
    /** Its habit's own shot, if that was its last. */
    @Nullable Shot signature;
    /** Where it meant that to come down. */
    Vec3 aimed = Vec3.ZERO;

    /** Asked to by a command, or of its own accord. */
    public Heads(boolean asked) {
        this(asked, false);
    }

    private Heads(boolean asked, boolean tosses) {
        this.asked = asked;
        this.tosses = tosses;
    }

    /** A toss with another makeshift: when told to, or of its own accord. */
    public static Heads toss(boolean asked) {
        return new Heads(asked, true);
    }

    /** With the world gone. */
    public static void clear() {
        TOSSING.clear();
    }

    public static @Nullable ThrownHead of(Makeshift m) {
        return m.notes.get("heads.head") instanceof ThrownHead h && !h.isRemoved() ? h : null;
    }

    public static boolean playing(Makeshift m) {
        return m.notes.containsKey(ON);
    }

    /** Whether it is in a toss, at either end of it. */
    public static boolean tossing(Makeshift m) {
        return m.notes.get(ON) instanceof Heads h && h.tossing;
    }

    // ---- Starting ----

    @Override
    public boolean wants(Makeshift m) {
        if (m.block(Makeshift.HEAD) == null || m.block(Makeshift.FEET) == null || m.headOut() || !m.onGround() || Stack.of(m) != null || Crew.member(m) && !Visits.visitor(m) || Visits.leaving(m)) return false;
        if (tosses) return tosses(m);
        if (asked) {
            Player p = m.notes.remove(NOW) instanceof UUID id ? m.level().getPlayerByUUID(id) : null;
            return take(p);
        }
        if (m.tickCount < YOUNG || m.notes.get(NEXT) instanceof Long next && m.level().getGameTime() < next) return false;
        if (m.getRandom().nextInt(CHANCE) != 0) return false;
        for (Player p : m.level().players()) if (p.distanceTo(m) <= NEAR && ready(m, p)) return take(p);
        return false;
    }

    private boolean tosses(Makeshift m) {
        if (asked) {
            if (!(m.notes.get(TOSS) instanceof Long until)) return false;
            if (m.level().getGameTime() > until) m.notes.remove(TOSS);
        } else if (m.getRandom().nextInt(TOSS_CHANCE) != 0) return false;
        with = partner(m, asked);
        if (with != null) m.notes.remove(TOSS);
        return with != null;
    }

    /** It is to start one as soon as it can, if that is soon. */
    public static void tossSoon(Makeshift m) {
        m.notes.put(TOSS, m.level().getGameTime() + SOON);
    }

    /** Whoever it could toss its head to now: the nearest with nothing to do. Null if there is nobody, or if it can't itself. */
    public static @Nullable Makeshift partner(Makeshift m, boolean asked) {
        if (!canToss(m, asked)) return null;
        TOSSING.removeIf(o -> o.isRemoved() || !tossing(o));
        for (Makeshift o : TOSSING) if (o.level() == m.level() && o.distanceTo(m) < TOSSES_APART) return null;
        Makeshift best = null;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(TOSS_MOST, TOSS_LEVEL, TOSS_MOST))) {
            double far = o.position().subtract(m.position()).horizontalDistance();
            if (o == m || far < TOSS_LEAST || far > TOSS_MOST || Math.abs(o.getY() - m.getY()) > TOSS_LEVEL || best != null && far > best.distanceTo(m)) continue;
            if (canToss(o, asked) && m.hasLineOfSight(o) && clear(m, o)) best = o;
        }
        return best;
    }


    private static boolean canToss(Makeshift m, boolean asked) {
        for (int i = 0; i < 3; i++) if (m.block(i) == null) return false;
        return PlayActs.idle(m) && !playing(m) && m.onGround() && !m.isInWater() && !m.sits() && m.sent == null && !m.walk().going(m) && !Knocked.sliding(m) && !Living.busy(m)
                && Stack.of(m) == null && !Stack.fallen(m) && !m.notes.containsKey(Climb.ON) && (!Crew.member(m) || Visits.visitor(m)) && !Visits.leaving(m)
                && (asked || m.tickCount >= SETTLES && !(m.notes.get(TOSSED) instanceof Long next && m.level().getGameTime() < next) && !crewBy(m));
    }

    /** With a crew to be climbed against, there are better things to do. */
    private static boolean crewBy(Makeshift m) {
        for (Crew c : Crew.ALL) for (Makeshift o : c.members) if (o.level() == m.level() && o.distanceTo(m) < CREW_BY) return true;
        return false;
    }

    /** Nobody else is between them to be hit by it. */
    private static boolean clear(Makeshift m, Makeshift to) {
        Vec3 way = to.position().subtract(m.position());
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().minmax(to.getBoundingBox()).inflate(CLEAR), o -> o != m && o != to)) {
            double along = Math.clamp(o.position().subtract(m.position()).dot(way) / way.lengthSqr(), 0, 1);
            if (o.position().distanceTo(m.position().add(way.scale(along))) < CLEAR) return false;
        }
        return true;
    }

    private boolean take(@Nullable Player p) {
        player = p == null ? null : p.getUUID();
        return p != null;
    }

    /** Looking its way, with nothing in hand that it would take for itself. */
    private static boolean ready(Makeshift m, Player p) {
        return p.isAlive() && !p.isSpectator() && !p.isShiftKeyDown() && !(p.getMainHandItem().getItem() instanceof BlockItem) && looks(m, p) && p.hasLineOfSight(m);
    }

    private static boolean looks(Makeshift m, Player p) {
        return m.getEyePosition().subtract(p.getEyePosition()).normalize().dot(p.getLookAngle()) > SEES;
    }

    private @Nullable Player player(Makeshift m) {
        Player p = player == null ? null : m.level().getPlayerByUUID(player);
        return p == null || !p.isAlive() || p.isSpectator() || p.distanceTo(m) > STILL_NEAR ? null : p;
    }

    @Override
    public void start(Makeshift m) {
        m.walk().halt(m);
        thrower = m;
        m.notes.put(ON, this);
        points = counted = rally = 0;
        joined = ready = false;
        tossing = tosses;
        if (tossing) {
            TOSSING.add(m);
            with.notes.put(ON, this);
            stands = with.position();
            returns = 0;
            most = RETURNS_LEAST + m.getRandom().nextInt(RETURNS_MOST - RETURNS_LEAST + 1);
        }
        to(Now.TURNING);
    }

    private void to(Now next) {
        now = next;
        t = 0;
        if (next == Now.TURNING) {
            placed = false;
            placing = 0;
        }
    }

    /** Before it serves it walks to where it can play from, if it isn't there already and the way is level. True once it has done what it can. */
    private boolean takesPlace(Makeshift m, Player p) {
        if (placed) return true;
        Vec3 off = m.position().subtract(p.position()).multiply(1, 0, 1);
        double far = off.length();
        Vec3 to = far < 0.1 ? null : ground(m, p.position().add(off.scale(place(m) / far)).add(0, m.getY() - p.getY(), 0));
        if (to == null || Math.abs(far - place(m)) < NEARLY || Math.abs(to.y - m.getY()) > 1.1 || ++placing > PLACES) {
            placed = true;
            legs.stands();
            m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
            return true;
        }
        legs.run(m, to, 0.8);
        return false;
    }

    @Override
    public boolean holds() {
        return true;
    }

    @Override
    public boolean done(Makeshift m, int ticks) {
        return now == Now.OVER;
    }

    /** However it ends, its head is back on. */
    @Override
    public void stop(Makeshift m) {
        if (head != null) head.discard();
        head = null;
        m.headOut(false);
        m.notes.remove(ON);
        m.notes.remove("heads.head");
        long time = m.level().getGameTime();
        if (tosses) {
            m.notes.put(TOSSED, time + (returns > 0 ? TOSS_REST : TOSS_AGAIN));
            TOSSING.remove(m);
            lets(m);
        }
        if (!tossing) m.notes.put(NEXT, time + (joined ? AFTER : IGNORED));
        tossing = false;
        if (m.act() >= GameActs.SERVE && m.act() <= GameActs.HOPS || m.act() == Visits.HURRAH) m.act(Acts.NONE);
        now = Now.OVER;
    }

    // ---- Playing ----

    @Override
    public void tick(Makeshift m, int ticks) {
        Player p = player(m);
        if (p != null) stood = stood.lerp(p.position(), 0.05);
        if (m.headOut() && (head == null || head.isRemoved())) {
            // Whatever became of it, it is on its neck.
            now = Now.OVER;
            return;
        }
        // Given a new one while it is off, that is the one in the air.
        if (head != null) head.of(m);
        t++;
        if (tossing && !m.headOut() && Living.busy(m)) {
            // Somebody wants to pick it up, and that comes first.
            now = Now.OVER;
            return;
        }
        if (with != null && !stillIn(m)) lets(m);
        if (tossing && (now == Now.TURNING || now == Now.WINDING)) {
            begins(m);
            return;
        }
        switch (now) {
            case TURNING -> {
                if (p == null) now = Now.OVER;
                else if (!takesPlace(m, p)) t = 0;
                else {
                    look(m, p.position(), 20);
                    if (t >= 8) {
                        m.act(GameActs.SERVE);
                        to(Now.WINDING);
                    }
                }
            }
            case WINDING -> {
                if (p == null) {
                    m.act(Acts.NONE);
                    now = Now.OVER;
                } else {
                    look(m, p.position(), 20);
                    if (t >= GameActs.WINDUP) serve(m, p);
                }
            }
            case RALLY -> rally(m, p);
            case BLIND -> blind(m, p);
            case PUTTING -> {
                if (p != null && t > 10) look(m, p.position(), 20);
                if (t >= GameActs.PUTTING) {
                    if (tossing && with != null) cheers(m);
                    else to(Now.RESTING);
                }
            }
            case CHEERING -> {
                if (with != null) look(m, with.position(), 20);
                if (t >= Visits.HURRAHS) now = Now.OVER;
            }
            case RESTING -> {
                if (p == null || points >= POINTS || !joined || Visits.leaving(m) || !looks(m, p) && t > 60) now = Now.OVER;
                else {
                    look(m, p.position(), 12);
                    if (t >= 24 && looks(m, p)) to(Now.TURNING);
                }
            }
            case OVER -> {}
        }
    }

    private void serve(Makeshift m, Player p) {
        theirs = stood = p.position();
        // Down at their feet, so that it passes their hands on the way.
        Vec3 near = m.position().subtract(theirs).multiply(1, 0, 1);
        off(m, floor(m, theirs.add(near.lengthSqr() < 0.01 ? Vec3.ZERO : near.normalize().scale(0.5))), true);
    }

    /** Its head leaves its neck. False if it couldn't. */
    private boolean off(Makeshift m, Vec3 to, boolean shortens) {
        ServerLevel level = (ServerLevel) m.level();
        ThrownHead h = new ThrownHead(GameParts.HEAD.get(), level);
        h.of(m);
        Vec3 back = facing(m).scale(-0.22);
        h.setPos(m.position().add(back.x, 18 / 16.0, back.z));
        h.setYRot(m.getYRot());
        mine = m.position();
        rally = bumps = counted = 0;
        scooping = false;
        legs.stands();
        h.with = with;
        h.lob(shortens ? gets(m, h, to) : to, h.longFor(FIRST));
        if (!level.addFreshEntity(h)) {
            now = Now.OVER;
            return false;
        }
        head = h;
        m.notes.put("heads.head", h);
        m.headOut(true);
        level.playSound(null, m.getX(), m.getY(), m.getZ(), h.sound().getPlaceSound(), SoundSource.NEUTRAL, 0.9f, 1.2f);
        to(Now.RALLY);
        return true;
    }

    /** Where one it means for a place really comes down: loose is too heavy in the hand, and falls short, though never short of the line. */
    private Vec3 gets(Makeshift m, ThrownHead h, Vec3 to) {
        if (h.family() != Family.LOOSE) return to;
        Vec3 way = to.subtract(m.position()).multiply(1, 0, 1), deep = theirs.subtract(mine).multiply(1, 0, 1).normalize();
        double line = mine.lerp(theirs, 0.5).subtract(m.position()).dot(deep) + OVER_THE_LINE;
        double far = way.dot(deep), least = far < 1e-6 ? 1 : line / far;
        return floor(m, m.position().add(way.scale(Math.min(1, Math.max(ThrownHead.SHORT, least)))).add(0, to.y - m.getY(), 0));
    }

    private static Vec3 facing(Makeshift m) {
        return Vec3.directionFromRotation(0, m.getYRot());
    }

    /** The ground under a place, or the place if there is none near. */
    private static Vec3 floor(Makeshift m, Vec3 at) {
        Vec3 ground = ground(m, at);
        return ground == null ? at : ground;
    }

    private static @Nullable Vec3 ground(Makeshift m, Vec3 at) {
        var hit = m.level().clip(new ClipContext(at.add(0, 1.2, 0), at.add(0, -5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m));
        return hit.getType() == HitResult.Type.MISS ? null : hit.getLocation();
    }

    static void look(Makeshift m, Vec3 at, float most) {
        double dx = at.x - m.getX(), dz = at.z - m.getZ();
        if (dx * dx + dz * dz < 0.01) return;
        float yaw = Mth.approachDegrees(m.getYRot(), (float) Math.toDegrees(Math.atan2(-dx, dz)), most);
        m.setYRot(yaw);
        m.yBodyRot = m.yHeadRot = yaw;
    }

    private void rally(Makeshift m, @Nullable Player p) {
        ThrownHead h = head;
        if (h.hits != counted) {
            // A player's hit. Only one that answers its body's counts for the rally.
            counted = h.hits;
            joined = true;
            t = 0;
            rally++;
            player = h.last.getUUID();
            legs.sets(m);
            if (tossing) {
                // From here on it's theirs, wherever they are standing.
                tossing = false;
                lets(m);
                mine = m.position();
                theirs = stood = h.last.position();
            }
        }
        if (tossing && !scooping) {
            tossed(m, h);
            return;
        }
        if (scooping) {
            if (h.doing() != ThrownHead.HOME) return;
            scooping = false;
            takes(m, h);
        }
        switch (h.doing()) {
            case ThrownHead.CAUGHT -> {
                if (++caught >= GameActs.CAUGHT) bump(m, p);
            }
            case ThrownHead.FLYING, ThrownHead.STUCK -> {
                if (p != null) h.turn(p.position());
                if (h.last == null) legs.run(m, mine, 0.7);
                else chase(m, h);
            }
            case ThrownHead.LOOSE -> fetch(m, h);
            default -> {
                Whose w = !joined ? Whose.ITS : whose(h.fell == null ? h.position() : h.fell, m.position(), mine, theirs);
                if (w == Whose.NOBODYS) {
                    loose = 0;
                    h.doing(ThrownHead.LOOSE);
                    fetch(m, h);
                } else point(m, h, w == Whose.PLAYERS);
            }
        }
    }

    /** It fell short, in front of its body: it runs to it, and up it hops onto the neck. If it rolls on past or can't be got at, that's the player's. */
    private void fetch(Makeshift m, ThrownHead h) {
        double off = h.position().subtract(m.position()).horizontalDistance(), up = h.getY() - m.getY();
        if (off < HeadsFeet.under(m) && Math.abs(up) < HeadsFeet.REACHES && (h.onGround() || h.isInWater())) {
            scooping = true;
            legs.stands();
            m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
            h.home(SCOOP);
            return;
        }
        if (++loose > GIVES_UP || past(h.position(), m.position()) > ROLLS_PAST) {
            h.doing(ThrownHead.LYING);
            point(m, h, true);
            return;
        }
        legs.run(m, h.position(), 1);
    }

    private void takes(Makeshift m, ThrownHead h) {
        h.doing(ThrownHead.CAUGHT);
        h.setDeltaMovement(Vec3.ZERO);
        caught = 0;
        legs.stands();
        m.act(GameActs.CATCH);
        sound(m, h, 0.9f);
    }

    /** How far from the player it serves from and comes back to. Metal stands well back, since nothing behind it will be got. */
    private static double place(Makeshift m) {
        return m.family(Makeshift.FEET) == Family.METAL ? STANDS_BACK : PLACE;
    }

    private void chase(Makeshift m, ThrownHead h) {
        double off = h.position().subtract(m.position()).horizontalDistance(), up = h.getY() - m.getY();
        if (reaches(m, h, off, up)) {
            takes(m, h);
            return;
        }
        // Some go up for the high ones.
        if (legs.leaps(m, off, up)) {
            m.setDeltaMovement(m.getDeltaMovement().x, HeadsFeet.LEAPS, m.getDeltaMovement().z);
            m.act(GameActs.LEAP);
        }
        if (t < LISTENS + (m.family(Makeshift.HEAD) == Family.WOOL ? 1 : 0)) return;
        Vec3 to = h.comesDown(m.getY() + 1.1);
        Vec3 from = to.subtract(mine).multiply(1, 0, 1);
        double leash = HeadsFeet.leash(m);
        if (from.length() > leash) to = mine.add(from.normalize().scale(leash));
        legs.run(m, to, 1);
    }

    /** Whether it can take it on its neck where it is. */
    private static boolean reaches(Makeshift m, ThrownHead h, double off, double up) {
        return off < HeadsFeet.under(m) && up > HeadsFeet.low(m) && up < HeadsFeet.REACHES + (m.onGround() ? 0 : 0.2) && h.getDeltaMovement().y < 0.15;
    }

    // ---- Tossing it to and fro ----

    /** Whether the other is still there to throw it to, with nothing better to do. */
    private boolean stillIn(Makeshift m) {
        return !with.isRemoved() && with.level() == m.level() && !Living.busy(with) && !with.sits() && Stack.of(with) == null && !Stack.fallen(with) && with.distanceTo(m) < STILL_NEAR;
    }

    /** The other is out of it. What it has hold of drops. */
    private void lets(Makeshift m) {
        if (with == null) return;
        if (with.notes.get(ON) == this) with.notes.remove(ON);
        with.notes.put(TOSSED, m.level().getGameTime() + (returns > 0 ? TOSS_REST : TOSS_AGAIN));
        // It still doesn't knock them on its way down.
        if (head != null && head.held && head.doing() == ThrownHead.CAUGHT) head.lob(head.position().add(0, -1, 0), 8);
        with = null;
    }

    /** Whether this one is still the other in it, for as long as it's on. */
    private boolean goesOnWith(Makeshift o) {
        return with == o && now != Now.OVER && o.notes.get(ON) == this && !thrower.isRemoved() && thrower.notes.get(ON) == this;
    }

    private void begins(Makeshift m) {
        if (with == null) {
            if (now == Now.WINDING) m.act(Acts.NONE);
            now = Now.OVER;
            return;
        }
        look(m, with.position(), 20);
        if (now == Now.TURNING) {
            if (t >= 8 && ready) {
                m.act(GameActs.SERVE);
                to(Now.WINDING);
            } else if (t > LOOKS_UP) now = Now.OVER;
        } else if (t >= GameActs.WINDUP) {
            theirs = stood = stands = with.position();
            over = off(m, theirs.add(0, 1, 0), false);
        }
    }

    /** One tick of its being in the air, or in somebody's hands, with nobody but the two of them playing. */
    private void tossed(Makeshift m, ThrownHead h) {
        switch (h.doing()) {
            case ThrownHead.CAUGHT -> {
                if (++caught < GameActs.CAUGHT) return;
                if (h.held) {
                    if (returns++ == 0) Records.shared(m, with);
                    over = false;
                    sound(with, h, 1 + 0.05f * returns);
                    h.lob(m.position().add(0, 1, 0), h.longFor(FIRST));
                } else if (with == null || returns >= most) putOn(m);
                else {
                    over = true;
                    stands = with.position();
                    h.setPos(h.getX(), m.getY() + 1, h.getZ());
                    h.lob(with.position().add(0, 1, 0), h.longFor(FIRST));
                    sound(m, h, 0.9f + 0.05f * returns);
                    m.act(Acts.NONE);
                }
            }
            case ThrownHead.FLYING, ThrownHead.STUCK -> {
                if (with != null) h.turn(over ? m.position() : with.position());
                if (!over || with == null) {
                    chase(m, h);
                    return;
                }
                legs.run(m, mine, 0.7);
                look(with, h.position(), 20);
                double up = h.getY() - with.getY();
                if (h.position().subtract(with.position()).horizontalDistance() < HeadsFeet.under(with) && up > HeadsFeet.low(with) && up < OVERHEAD && h.getDeltaMovement().y < 0) {
                    h.doing(ThrownHead.CAUGHT);
                    h.setDeltaMovement(Vec3.ZERO);
                    h.held = true;
                    caught = 0;
                    others.stands();
                    with.setDeltaMovement(0, with.getDeltaMovement().y, 0);
                    look(with, m.position(), 180);
                    with.act(Visits.CATCHES);
                    sound(with, h, 1.1f);
                    return;
                }
                Vec3 to = h.comesDown(with.getY() + 1.4), from = to.subtract(stands).multiply(1, 0, 1);
                if (from.length() > GOES_FOR_IT) to = stands.add(from.normalize().scale(GOES_FOR_IT));
                if (to.subtract(with.position()).horizontalDistance() > 0.3) others.run(with, to, 1);
            }
            default -> {
                // One of them missed it. It's found as it always is, and that's that.
                lets(m);
                point(m, h, false);
            }
        }
    }

    private void cheers(Makeshift m) {
        for (Makeshift o : new Makeshift[] {m, with}) {
            o.act(Visits.HURRAH);
            BlockState b = o.block(Makeshift.FEET);
            o.level().playSound(null, o.getX(), o.getY(), o.getZ(), b.getSoundType().getFallSound(), SoundSource.NEUTRAL, 0.6f, 1.2f);
        }
        look(with, m.position(), 180);
        to(Now.CHEERING);
    }

    /** The other end of a toss: it looks up, and does nothing else until that's over. The one who began it moves it. */
    public static final class Catches implements Doing {
        private @Nullable Heads in;

        @Override
        public boolean wants(Makeshift m) {
            in = m.notes.get(ON) instanceof Heads h && h.with == m ? h : null;
            return in != null;
        }

        @Override
        public void start(Makeshift m) {
            m.notes.remove(TOSS);
            m.walk().halt(m);
            m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
            in.others.stands();
            in.ready = true;
        }

        @Override
        public void tick(Makeshift m, int t) {
            if (m.act() < 10 && in.goesOnWith(m)) m.act(Visits.READY);
            if (in.now == Now.TURNING || in.now == Now.WINDING) look(m, in.thrower.position(), 20);
        }

        @Override
        public boolean done(Makeshift m, int t) {
            return !in.goesOnWith(m);
        }

        @Override
        public void stop(Makeshift m) {
            if (m.act() == Visits.READY || m.act() == Visits.CATCHES || m.act() == Visits.HURRAH) m.act(Acts.NONE);
            in = null;
        }

        @Override
        public boolean holds() {
            return true;
        }
    }

    /** Up off its neck and away again, to where the player hasn't been standing. */
    private void bump(Makeshift m, @Nullable Player p) {
        ThrownHead h = head;
        rally++;
        bumps++;
        Vec3 at = p == null ? theirs : p.position();
        Vec3 deep = at.subtract(m.position()).multiply(1, 0, 1);
        deep = deep.lengthSqr() < 0.04 ? facing(m) : deep.normalize();
        Vec3 side = new Vec3(-deep.z, 0, deep.x);
        Vec3 to;
        int extra = 0;
        signature = null;
        if (bumps % Shot.OFTEN == 0) {
            Shot s = Shot.of(m.habit());
            signature = s;
            to = at.add(side.scale(s.side())).add(deep.scale(s.deep()));
            extra = s.ticks();
        } else {
            // Of the places they could still get to, the one furthest from where they have been.
            double wide = Math.min(2.2, 1 + 0.2 * rally);
            to = null;
            double best = -1;
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
                Vec3 c = at.add(side.scale(i * wide)).add(deep.scale(j * 0.9));
                double from = c.distanceTo(stood) + m.getRandom().nextDouble() * 0.3;
                if (from > best) {
                    best = from;
                    to = c;
                }
            }
        }
        // It can't be thrown short of the line: that would be giving the point away.
        double line = mine.lerp(theirs, 0.5).subtract(m.position()).dot(deep) + OVER_THE_LINE, far = to.subtract(m.position()).dot(deep);
        if (far < line) to = to.add(deep.scale(line - far));
        h.setPos(h.getX(), m.getY() + 1, h.getZ());
        h.lob(aimed = gets(m, h, floor(m, to)), Math.max(7, h.longFor(Math.max(FASTEST, FIRST - rally - (m.family(Makeshift.FEET) == Family.METAL ? HARD : 0))) + extra));
        sound(m, h, 0.9f + 0.05f * Math.min(rally, 14));
        m.act(Acts.NONE);
    }

    private static void sound(Makeshift m, ThrownHead h, float pitch) {
        m.level().playSound(null, m.getX(), m.getY() + 1, m.getZ(), h.sound().getHitSound(), SoundSource.NEUTRAL, 1, pitch);
        BlockState belly = m.block(Makeshift.BELLY);
        if (belly != null) m.level().playSound(null, m.getX(), m.getY(), m.getZ(), belly.getSoundType().getStepSound(), SoundSource.NEUTRAL, 0.7f, pitch);
    }

    /** How far one place is past another, going from the player to the makeshift as they stood when it was lobbed. */
    private double past(Vec3 at, Vec3 other) {
        return at.subtract(other).dot(mine.subtract(theirs).multiply(1, 0, 1).normalize());
    }

    /** It is on the ground. Nearer the player than halfway, it is the makeshift's point; past the makeshift, it is the player's; between, it is still to be played. */
    public static Whose whose(Vec3 fell, Vec3 body, Vec3 mine, Vec3 theirs) {
        Vec3 along = mine.subtract(theirs).multiply(1, 0, 1);
        if (fell.subtract(theirs.lerp(mine, 0.5)).dot(along) <= 0) return Whose.ITS;
        return fell.subtract(body).dot(along) > 0 ? Whose.PLAYERS : Whose.NOBODYS;
    }

    private void point(Makeshift m, ThrownHead h, boolean won) {
        // One that nobody went for was only an invitation.
        if (joined) {
            points++;
            Record r = Records.of(m);
            if (won) r.headsWon++;
            else r.headsLost++;
            r.longestRally = Math.max(r.longestRally, rally);
            r.changed();
            Visits.point(m, player, won, rally);
            m.level().playSound(null, h.getX(), h.getY(), h.getZ(), won ? SoundEvents.NOTE_BLOCK_BELL.value() : SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), SoundSource.NEUTRAL, 0.7f, won ? 1.4f : 1);
        }
        missed = false;
        legs.stands();
        m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
        wrong = (m.getRandom().nextBoolean() ? 1 : -1) * WRONG;
        feels = joined ? GameActs.SHOWS : 0;
        m.act(joined ? won ? GameActs.CLAPS : GameActs.HOPS : GameActs.BLIND);
        to(Now.BLIND);
    }

    /** With no head to nod, it says whose point that was with its mitts and its feet, turned to where the player was. */
    private void shows(Makeshift m, @Nullable Player p) {
        if (p != null) look(m, p.position(), 20);
        boolean claps = m.act() == GameActs.CLAPS;
        BlockState b = m.block(claps ? Makeshift.BELLY : Makeshift.FEET);
        if (b != null && (claps ? t % 6 == 3 : t % 9 == 8)) m.level().playSound(null, m.getX(), m.getY() + 0.5, m.getZ(), claps ? b.getSoundType().getHitSound() : b.getSoundType().getFallSound(), SoundSource.NEUTRAL, 0.6f, claps ? 1.6f : 1.1f);
        if (t == feels) m.act(GameActs.BLIND);
    }

    /** Leaning into the dark with its mitts out. It hears roughly where its head is, and is less wrong every second. */
    private void blind(Makeshift m, @Nullable Player p) {
        ThrownHead h = head;
        if (h.doing() == ThrownHead.HOME) {
            putOn(m);
            return;
        }
        if (h.doing() == ThrownHead.HOMING) {
            look(m, h.position(), 20);
            return;
        }
        if (t <= feels) {
            shows(m, p);
            return;
        }
        if (m.act() == Acts.NONE) m.act(GameActs.BLIND);
        if (t < feels + 10) return;
        if (t == STIRS && h.onGround()) h.setDeltaMovement(0, 0.24, 0);
        if (t >= HOMES) {
            h.home(12);
            return;
        }
        Vec3 way = h.position().subtract(m.position()).multiply(1, 0, 1);
        double far = way.length();
        if (!missed) {
            // It goes for a place just past it, and pats the grass there.
            if (t >= SURE || far < 0.5) missed = true;
            else {
                Vec3 to = h.position().add(way.normalize().scale(PAST));
                way = to.subtract(m.position()).multiply(1, 0, 1);
                if (way.length() < 0.35) missed = true;
            }
        } else if (far < 0.65 && Math.abs(h.getY() - m.getY()) < 1.2 && t > 30) {
            h.home(6);
            return;
        }
        float off = wrong * (float) Math.pow(-0.55, (t - feels - 10) / 20);
        if (missed) off *= 0.3f;
        if (way.length() < 0.05) return;
        way = way.normalize().yRot(off * Mth.DEG_TO_RAD);
        double speed = Math.clamp(far / Math.max(14, HOMES - 14 - t), 0.05, 0.3);
        look(m, m.position().add(way), 12);
        double y = m.horizontalCollision && m.onGround() && m.walk().climbs >= 1 ? 0.42 : m.getDeltaMovement().y;
        m.setDeltaMovement(way.x * speed, y, way.z * speed);
    }

    private void putOn(Makeshift m) {
        m.level().playSound(null, m.getX(), m.getY() + 1, m.getZ(), head.sound().getPlaceSound(), SoundSource.NEUTRAL, 1, 1);
        head.discard();
        head = null;
        m.notes.remove("heads.head");
        m.headOut(false);
        m.act(GameActs.PUT_ON);
        to(Now.PUTTING);
    }

    /** Every tick, whatever it is doing: a head that is off with nobody playing goes back on. */
    public static void check(Makeshift m) {
        // The one it was tossing with has gone from the world.
        if (m.notes.get(ON) instanceof Heads h && h.with == m && !h.goesOnWith(m)) m.notes.remove(ON);
        if (m.notes.get("heads.head") instanceof ThrownHead h && !playing(m)) {
            h.discard();
            m.notes.remove("heads.head");
            m.headOut(false);
        }
    }
}
