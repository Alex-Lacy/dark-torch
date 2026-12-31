package darktorch.garden.fledge;

import darktorch.garden.fledge.Course.Aim;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * One catching game (spec 9): a flier that somebody has called flies round and comes down to their fist, and they lift it as the wings snap wide. All of it is
 * decided here, on the server. Nothing is won or lost by it, and one that's left alone ends by itself. There's one to a loft at a time.
 */
final class Play {
    /** By whose birds they are. */
    private static final Map<UUID, Play> GAMES = new HashMap<>();

    /** Raised fists: until when, or for as long as a body is on its way there or on it. */
    private record Raised(long until, @Nullable FledgeBird bird, boolean stays) {}

    private static final Map<UUID, Raised> FISTS = new HashMap<>();

    static void forget() {
        GAMES.clear();
        FISTS.clear();
    }

    private final UUID owner;
    private final ServerPlayer who;
    /** Somebody else's birds only fly past. */
    private final boolean visitor;
    private FledgeBird body;
    private Bird bird;
    private Ways.@Nullable Approach next;
    private Vec3 to = Vec3.ZERO;
    private float faced;
    /** The approach that's being flown, by the time it began, or 0; whether it has been pressed at; and whether it was right. */
    private long coming;
    private boolean pressed, caught, onFist;
    private int misses, turns;
    /** How well the bird flies the way it's coming, and where its ribbons are from if it has any. */
    private Grade flown = Grade.ROUGH;
    private Down ribbon = Down.DUN;
    /** It follows another that was caught, and so comes by its newest way; and one has gone by, so that no more follow. */
    private boolean follows, broken;
    /** The way it's to come, whatever it knows, or null: for {@link FledgeCommand}. */
    private @Nullable Manoeuvre only;
    /** Those already caught one after another. */
    private final Set<UUID> string = new HashSet<>();

    private Play(UUID owner, ServerPlayer who, FledgeBird body, Bird bird) {
        this.owner = owner;
        this.who = who;
        this.body = body;
        this.bird = bird;
        visitor = !owner.equals(who.getUUID());
    }

    static @Nullable Play of(UUID owner) {
        return GAMES.get(owner);
    }

    /** The bird on somebody's fist, or null. */
    static @Nullable FledgeBird onFist(ServerPlayer p) {
        Play g = GAMES.get(p.getUUID());
        return g != null && g.onFist && !g.body.isRemoved() ? g.body : null;
    }

    private Lofts lofts() {
        return Lofts.of(who.level().getServer());
    }

    // ---- Beginning ----

    /** Somebody has called a perched flier. False if it can't come: another is in the air, or it's busy. */
    static boolean start(ServerPlayer who, FledgeBird body) {
        return start(who, body, 1);
    }

    /** @param round 0 for it to leave out the round */
    static boolean start(ServerPlayer who, FledgeBird body, int round) {
        return start(who, body, round, null);
    }

    static boolean start(ServerPlayer who, FledgeBird body, int round, @Nullable Manoeuvre only) {
        if (!who.isAlive() || who.isSpectator() || !who.getMainHandItem().isEmpty() || body.level() != who.level() || !body.free()) return false;
        Loft loft = Lofts.of(who.level().getServer()).get(body.owner);
        Bird bird = loft == null ? null : loft.bird(body.bird);
        if (bird == null || bird.stage != Stage.FLIER || bird.where != Where.NEST) return false;
        // One that's on its way home comes to nobody else.
        if (body.homeward() && !body.owner.equals(who.getUUID())) return false;
        Play now = GAMES.get(body.owner);
        if (now != null) {
            // The one on the fist makes way for the one they've called, and so does one that's still on its way round.
            if (now.body == body || !now.onFist && (now.who != who || now.coming != 0)) return false;
            now.end();
        }
        Play g = new Play(body.owner, who, body, bird);
        g.only = only;
        GAMES.put(body.owner, g);
        raise(who);
        // From over the loft it comes straight down.
        g.set(body.homeward() ? 0 : round);
        return true;
    }

    /** They hold up their fist: at a bird that's coming, or to send off the one that's on it, or to call the nearest they're looking at. */
    static Pressed lift(ServerPlayer p, long approach, int seen) {
        if (!p.isAlive() || p.isSpectator() || !p.getMainHandItem().isEmpty()) return Pressed.NOTHING;
        if (Lofts.of(p.level().getServer()).offFist(p)) return Pressed.SENT;
        for (Play g : GAMES.values()) if (g.who == p && g.coming != 0) return approach == g.coming ? g.press(seen) : Pressed.NOTHING;
        Play mine = GAMES.get(p.getUUID());
        if (mine != null && mine.onFist) {
            mine.sendOff();
            return Pressed.SENT;
        }
        if (approach != 0) return Pressed.NOTHING;
        List<FledgeBird> near = new ArrayList<>(Lofts.calledBy(p));
        // One that waits overhead for just this comes before those that sit nearer.
        near.sort(Comparator.comparing((FledgeBird b) -> !b.homeward()).thenComparingDouble(b -> b.distanceToSqr(p)));
        for (FledgeBird b : near) if (start(p, b)) return Pressed.CALLED;
        return Pressed.NOTHING;
    }

    /** The one on somebody's fist goes home, to leave it free for another. */
    static void makeWay(ServerPlayer p) {
        Play g = GAMES.get(p.getUUID());
        if (g == null || !g.onFist) return;
        lower(p);
        g.end();
    }

    /** What became of a press. */
    enum Pressed { NOTHING, CALLED, SENT, EARLY, CAUGHT, LATE }

    // ---- The round, and the way down ----

    /** How far they stand from its perch is how fast it comes: near, middling, far. On its way home it's always fast. */
    private int pace() {
        if (body.homeward()) return Numbers.DIVE_TICKS.length - 1;
        double far = who.position().distanceTo(body.seatAt());
        return far <= Numbers.NEAR_BLOCKS ? 0 : far <= Numbers.MIDDLE_BLOCKS ? 1 : 2;
    }

    /** Off round the perches, and to where it comes down from. */
    private void set(int round) {
        onFist = false;
        coming = 0;
        ServerLevel level = who.level();
        plan(level);
        Vec3 from = body.position();
        List<Vec3> way = new ArrayList<>(List.of(from));
        Loft loft = lofts().get(owner);
        if (round > 0 && loft != null) {
            Vec3 up = from.add(from.subtract(who.position()).multiply(1, 0, 1).normalize().scale(0.8)).add(0, 1.4, 0);
            if (body.open(level, from.add(0, 0.6, 0), up)) way.add(up);
            way.addAll(loft.round(level, body, way.getLast(), ROUND_POINTS));
        }
        // The last stretch goes round whoever called it, so that it comes from in front.
        List<Vec3> last = Ways.round(who.position(), way.getLast(), next.start());
        way.addAll(last.subList(1, last.size()));
        Manoeuvre how = next.how();
        flown = bird.grade(how);
        ribbon = bird.ribbon(how);
        body.roundBefore(way, HURRIES, how, flown, ribbon, this::dive);
    }

    private static final int ROUND_POINTS = 2;
    /** In a game it doesn't dawdle. */
    private static final double HURRIES = 1.35;
    /** Turned away by more than this since it set off (degrees), or gone further than that (blocks), it goes round to be in front of them again, this often at most. */
    private static final float TURNED = 65;
    private static final double MOVED = 7;
    private static final int TURNS = 3;
    private static final double[] SHARES = {1, 0.7, 0.45};
    private static final int[] SIDES = {0, 35, -35, 70, -70, 110, -110, 180};

    /** Which way it will come down, and from where: from in front if there's room, or as near that as there is. */
    private void plan(ServerLevel level) {
        faced = who.getYRot();
        Vec3 look = Vec3.directionFromRotation(0, faced);
        // Wherever they look, up or down, it's led to the fist as it comes.
        to = Fist.of(who, 0);
        int dive = Numbers.DIVE_TICKS[pace()];
        for (Manoeuvre how : new Manoeuvre[] {knows(), Manoeuvre.STOOP}) for (double share : SHARES) for (int side : SIDES) {
            Vec3 from = Vec3.directionFromRotation(0, faced + side), short_ = who.position().add(from.scale(SHORT));
            next = Ways.approach(how, to, from, FledgeBird.ground(level, short_).y, dive, share);
            if (body.clear(level, next, next.ticks())) return;
        }
        next = Ways.approach(Manoeuvre.STOOP, to, look, FledgeBird.ground(level, who.position()).y, dive, SHARES[SHARES.length - 1]);
    }

    /** The ground is looked for this far in front of them, where a bird that comes low is just before it opens its wings (blocks). */
    private static final double SHORT = 4;

    /** The newest it knows, and after each catch the one before it, and so round again. In a string it's always the newest, and on its way home {@link Bird#comingHome}. */
    private Manoeuvre knows() {
        if (only != null) return only;
        if (body.homeward()) return bird.comingHome();
        List<Manoeuvre> all = bird.all();
        return all.get(follows ? 0 : body.shown % all.size());
    }

    private void dive() {
        if (gone()) return;
        if (turns < TURNS && (Math.abs(Mth.wrapDegrees(who.getYRot() - faced)) > TURNED || Fist.of(who).distanceTo(to) > MOVED)) {
            turns++;
            set(0);
            return;
        }
        turns = 0;
        pressed = caught = false;
        body.dive(next, new Aim(who.getUUID(), to, next.opens(), next.closes(), next.how(), !visitor), flown, ribbon, this::wentBy);
        coming = body.approach();
        if (next.how() == Manoeuvre.DROP) Sounds.coo(body);
    }

    // ---- The press ----

    /** Before the wings open is too early, and from when they shut too late. */
    static Pressed judge(int tick, int opens, int closes) {
        return tick < opens ? Pressed.EARLY : tick < closes ? Pressed.CAUGHT : Pressed.LATE;
    }

    /** What they say they saw is taken at their word, as far as the time it took to say so allows. */
    static int allowed(int seen, int now, int latency) {
        return Mth.clamp(seen, now - Math.min(Numbers.PING_MAX, Numbers.PING_EXTRA + latency / 50), now);
    }

    /** With the wings just open, and not later on while they still are. */
    static boolean onBeat(int tick, int opens) {
        return tick >= opens && tick < opens + Numbers.BEAT_TICKS;
    }

    /** Takes note of a try. After a few that weren't on the beat, they're told of the gentler way, once and for all. */
    private void tried(boolean beat) {
        Loft loft = lofts().get(owner);
        if (loft == null) return;
        loft.missed = beat ? 0 : loft.missed + 1;
        if (loft.missed < Numbers.TRIES_TOLD || loft.toldGentler || loft.settings.wholeCatch()) return;
        loft.toldGentler = true;
        lofts().setDirty();
        who.sendOverlayMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.garden_fledge.gentler"));
    }

    private Pressed press(int seen) {
        raise(who);
        if (visitor || pressed || body.distanceTo(who) > Numbers.REACH_BLOCKS && body.into() >= next.opens()) return Pressed.NOTHING;
        pressed = true;
        int at = allowed(seen, body.into(), who.connection.latency());
        Pressed how = judge(at, next.opens(), next.closes());
        boolean beat = how == Pressed.CAUGHT && (onBeat(at, next.opens()) || Lofts.settings(who).wholeCatch());
        tried(beat);
        switch (how) {
            case EARLY -> {
                body.tooEarly(who);
                over();
            }
            case CAUGHT -> {
                caught = onFist = true;
                coming = 0;
                misses = 0;
                string.add(bird.id);
                body.shown++;
                bird.caught(next.how(), beat, body.homeward(), who.position().distanceTo(body.seatAt()) > Numbers.NEAR_BLOCKS);
                lofts().setDirty();
                boolean more = following() != null;
                int lands = body.caught(who, more ? Numbers.STRING_TICKS : Numbers.ON_FIST_TICKS, next.how(), flown, ribbon, this::leaves);
                // It lands as it will fly from now on.
                hold(who, body, lands, bird.grade(next.how()), beat);
                if (beat) Sounds.beat(body);
                Life.copied(owner, lofts().get(owner), next.how(), flown);
            }
            default -> {}
        }
        return how;
    }

    /** Nobody caught it, or they were too late. It comes round again, until it has been left alone often enough. */
    private void wentBy() {
        coming = 0;
        if (gone()) return;
        // It was flown to its end, and there may have been chicks to see it.
        Life.copied(owner, lofts().get(owner), next.how(), flown);
        // A string is over with the first that isn't caught, though that one comes again.
        broken |= !string.isEmpty();
        // Whoever presses is playing, however late.
        misses = pressed ? 0 : misses + 1;
        if (visitor || misses >= Numbers.PASSES) end();
        else set(0);
    }

    // ---- Caught ----

    /** The next in the order they perch that hasn't been caught yet, or null. */
    private @Nullable FledgeBird following() {
        Loft loft = lofts().get(owner);
        if (loft == null || broken) return null;
        return loft.birds.stream().filter(b -> b.stage == Stage.FLIER && b.where == Where.NEST && !string.contains(b.id))
                .sorted(Comparator.comparingInt((Bird b) -> b.order - bird.order <= 0 ? b.order - bird.order + 100_000 : b.order - bird.order))
                .map(b -> Lofts.body(owner, b)).filter(b -> b != null && b.stage() == Stage.FLIER && b.free() && b.level() == who.level()).findFirst().orElse(null);
    }

    /** It has been on the fist long enough. The next one follows, if there's one that hasn't had its turn. */
    private void leaves() {
        FledgeBird then = who.isAlive() ? following() : null;
        if (then == null || gone()) {
            end();
            return;
        }
        body.hopsHome();
        body = then;
        body.shown = 0;
        follows = true;
        bird = lofts().get(owner).bird(then.bird);
        set(body.homeward() ? 0 : 1);
    }

    /** They sent it off the fist themselves, so it comes again. */
    private void sendOff() {
        string.clear();
        broken = follows = false;
        lower(who);
        set(0);
    }

    // ---- Ending ----

    /** Whoever called it has left, or can't be reached. */
    private boolean gone() {
        if (GAMES.get(owner) == this && !body.isRemoved() && who.isAlive() && !who.isRemoved() && who.level() == body.level()) return false;
        end();
        return true;
    }

    private void end() {
        if (!body.isRemoved()) body.home();
        over();
    }

    /** It has something better to do than this game. */
    static void takes(FledgeBird body) {
        for (Play g : List.copyOf(GAMES.values())) if (g.body == body) g.over();
    }

    private void over() {
        GAMES.remove(owner, this);
        coming = 0;
        onFist = false;
    }

    // ---- Fists ----

    static void raise(ServerPlayer p) {
        raise(p, Numbers.FIST_UP_TICKS);
    }

    static void raise(ServerPlayer p, int ticks) {
        Raised now = FISTS.get(p.getUUID());
        if (now != null && (now.bird != null || now.stays)) return;
        FISTS.put(p.getUUID(), new Raised(p.level().getGameTime() + ticks, null, false));
        p.setData(Fledge.FIST, Fist.RAISED);
    }

    /** This one is on their fist, or will be in so many ticks. */
    static void hold(ServerPlayer p, FledgeBird body, int lands) {
        hold(p, body, lands, Grade.CLEAN, false);
    }

    /** @param how the way it lands, and whether that was on the beat */
    private static void hold(ServerPlayer p, FledgeBird body, int lands, Grade how, boolean beat) {
        FISTS.put(p.getUUID(), new Raised(0, body, false));
        p.setData(Fledge.FIST, new Fist(true, body.marks(), body.stray(), body.stage() == Stage.CHICK, body.getId(), p.level().getGameTime() + lands, how, beat));
    }

    /** One that has no body of its own gets up on their fist off their back, and stays while they're in Keter with an empty hand. */
    static void stays(ServerPlayer p, Bird bird) {
        FISTS.put(p.getUUID(), new Raised(0, null, true));
        p.setData(Fledge.FIST, new Fist(true, bird.marks, bird.stray, false, NO_BODY, p.level().getGameTime()));
    }

    private static final int NO_BODY = -1;

    /** Whether one that stays on their fist still would. */
    private static boolean still(ServerPlayer p) {
        Loft loft = Lofts.of(p.level().getServer()).get(p.getUUID());
        return loft != null && loft.onFist && p.isAlive() && !p.isSpectator() && p.getMainHandItem().isEmpty() && loft.carried(Stage.FLIER) != null && Places.down(p.level(), p.position(), 0) == Down.KETER;
    }

    static void lower(ServerPlayer p) {
        FISTS.remove(p.getUUID());
        p.setData(Fledge.FIST, Fist.DOWN);
    }

    static void tick(MinecraftServer server) {
        for (Play g : List.copyOf(GAMES.values())) if (g.body.isRemoved() || g.who.isRemoved()) g.over();
        for (Map.Entry<UUID, Raised> e : List.copyOf(FISTS.entrySet())) {
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            Raised r = e.getValue();
            if (p == null) FISTS.remove(e.getKey());
            else if (r.stays) {
                if (!still(p) && !Lofts.of(server).offFist(p)) lower(p);
            }
            else if (r.bird == null ? p.level().getGameTime() >= r.until : r.bird.isRemoved() || !r.bird.wantsFist()) lower(p);
        }
    }
}
