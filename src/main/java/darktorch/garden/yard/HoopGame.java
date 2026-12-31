package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The hoop game (The Yard, section 6). A child rolls her hoop through a gate, goes after it and sends it back to you; you hit it, and she has
 * her go from where you stood, off the same wall if yours went in off one. Every pass puts a ring on the post. Only your misses take them
 * off. Every one you get in, she sends it back a block further off, somewhere new. With nobody to play with, two children roll it to each
 * other, and one alone practises.
 */
public final class HoopGame {
    enum Phase {HERS, HERS_ROLLS, BACK, BACK_ROLLS, YOURS, YOURS_ROLLS, ENDS}

    private static final List<HoopGame> ALL = new ArrayList<>();
    /** How far from a gate you're still playing and how near to be asked, how far off she'll send it, and how far off others watch from. */
    private static final double PLAYING = 20, ASKED = 12, NEAREST = 3, FURTHEST = 12, TURNED = 45, WATCHING = 12;
    /** Ticks: she waits for you, a gate may be gone while a post is being moved, she's given to put the hoop away, and to look at what stopped her. */
    private static final int WAITS = 1200, GONE = 200, PUTS_AWAY = 240, LOOKS = YardChild.LOOKS + 2;
    /** Ticks of her movements, and into the roll before the hoop leaves her hand. */
    private static final int AIMS = 24, ROLLS = 14, LEAVES = 5, REACHES = 8;
    /** Goes they have with nobody else there: two of them, and one alone. */
    private static final int BETWEEN_THEM = 8, ALONE = 3;
    /** Ticks: she waits for somebody who never asked her to and hasn't touched it, she leaves them out of it after that, and she does other things before another of her own. */
    private static final int HOPES = 400, LEFT_OUT = 6000, RESTS = 2400;
    private static final Map<UUID, Long> NOT_PLAYING = new HashMap<>();
    private static final Map<YardChild, Long> LAST = new java.util.WeakHashMap<>();
    private static final int GIVES_UP = 3;
    /** How likely she is to get your shot off a wall at her first go, and how much likelier at each after it; and how far past missing she is if she doesn't, in degrees. */
    private static final float LEARNS = 0.25f;
    private static final double OUT = 2;

    final ServerLevel level;
    private final YardChild lead;
    private @Nullable YardChild friend;
    /** Whoever's go it is, or whoever has just had it. */
    private YardChild active;
    private Gate gate;
    private @Nullable UUID player;
    private @Nullable RollingHoop hoop;
    private Phase phase = Phase.HERS;
    private final List<GateRing> rings = new ArrayList<>();
    /** What each had in her hands before. */
    private final Map<YardChild, Hands> hands = new LinkedHashMap<>();
    /** Goes she has had off each wall at each gate. */
    private final Map<String, Integer> tried = new HashMap<>();

    private record Hands(@Nullable Part part, int size) {}

    /** Where she's having her go from, where you had yours from, and what yours came off. */
    private Vec3 from = Vec3.ZERO, stood = Vec3.ZERO;
    private Roll.@Nullable Bounce wall;
    private Aim.@Nullable Shot shot;
    /** Yours in a row, how far off the first was, and how far round the last was sent to. */
    private int made, missed;
    private double round;
    private boolean scored, over, fell, theirs;
    /** Whether whoever it's with asked for it, or has had a go. */
    private boolean wanted;
    private int since, gone, refusals, again = -1, goes;
    /** Steps given out for anything that's no longer happening do nothing: see {@link #now}. */
    private int turn;
    private @Nullable List<Step> pending;
    /** For tests: whether her straight ones go in. Null for as it comes. */
    @Nullable Boolean sure;

    private HoopGame(ServerLevel level, Gate gate, YardChild lead, @Nullable ServerPlayer player) {
        this.level = level;
        this.gate = gate;
        this.lead = lead;
        this.player = player == null ? null : player.getUUID();
        wanted = player != null;
        if (wanted) NOT_PLAYING.remove(this.player);
        active = lead;
        hands.put(lead, new Hands(Part.HOOP, Math.max(1, lead.size(Part.Place.HANDS))));
    }

    // ---- Starting ----

    /** Starts one with this child, who has a hoop. Null if there's no gate free near her home or she's busy. */
    public static @Nullable HoopGame start(ServerLevel level, YardChild lead, @Nullable Gate at, @Nullable ServerPlayer with) {
        if (!lead.wears(Part.HOOP) || of(lead) != null || lead.airborne() || !lead.awake()) return null;
        Vec3 home = lead.home() == null ? lead.position() : lead.home();
        Gate gate = at;
        if (gate == null) for (Gate g : Gate.round(level, home, Playthings.REACH - 2)) if (gate == null && at(level, g) == null) gate = g;
        if (gate == null || at(level, gate) != null) return null;
        HoopGame game = new HoopGame(level, gate, lead, with);
        Tricks.learnt(level, lead, Tricks.HOOP);
        ALL.add(game);
        game.begins();
        return game;
    }

    private void begins() {
        finds();
        if (player == null) {
            ServerPlayer near = near(ASKED);
            if (near != null) player = near.getUUID();
        }
        if (player == null) {
            for (YardChild c : level.getEntitiesOfClass(YardChild.class, around(WATCHING), c -> c != lead && c.free() && of(c) == null).stream().sorted(Comparator.comparingInt(Joins::turn)).toList()) {
                if (!c.wears(Part.HOOP) && !Tricks.known(level, c, Tricks.HOOP)) continue;
                friend = c;
                hands.put(c, new Hands(c.worn(Part.Place.HANDS), c.size(Part.Place.HANDS)));
                break;
            }
            goes = friend == null ? ALONE : BETWEEN_THEM;
        }
        int side = gate.side(lead.position());
        if (friend != null) {
            Vec3 there = Hops.nearest(level, spot(-side, 5).add(new Vec3(gate.along().getStepX(), 0, gate.along().getStepZ()).scale(gate.gap() / 2.0 + 1)), 2, v -> true);
            if (there != null) {
                List<Step> joins = new ArrayList<>(Joins.first(friend, level, gate.middle()));
                joins.add(Steps.goTo(there));
                joins.add(new Watches(turn + 1));
                friend.starts(joins, null);
            }
        }
        hers(lead, spot(side, 4));
    }

    private AABB around(double far) {
        return AABB.ofSize(gate.middle(), 2 * far, 12, 2 * far);
    }

    private Vec3 spot(int side, double far) {
        return gate.middle().add(gate.through().scale(side * far));
    }

    private @Nullable ServerPlayer near(double far) {
        return level.players().stream().filter(p -> p.isAlive() && !p.isSpectator() && p.position().distanceTo(gate.middle()) < far && NOT_PLAYING.getOrDefault(p.getUUID(), 0L) <= level.getGameTime())
                .min(Comparator.comparingDouble(p -> (p.getUUID().equals(lead.owner()) ? 0 : 1000) + p.position().distanceTo(gate.middle()))).orElse(null);
    }

    public static @Nullable HoopGame of(YardChild child) {
        for (HoopGame g : ALL) if (g.hands.containsKey(child)) return g;
        return null;
    }

    static @Nullable HoopGame at(ServerLevel level, Gate gate) {
        for (HoopGame g : ALL) if (g.level == level && g.gate.equals(gate)) return g;
        return null;
    }

    /** What's really hers to hold, whatever she has in her hands in the middle of a game: for whatever writes her down. Null if she isn't in one. */
    public static @Nullable Part holds(YardChild child) {
        HoopGame g = of(child);
        return g == null ? null : g.hands.get(child).part;
    }

    /** Somebody has tapped a gate's post with an empty hand. True if that brought a child over. */
    static boolean asked(ServerLevel level, BlockPos post, ServerPlayer by) {
        Gate gate = Gate.at(level, post);
        if (gate == null) return false;
        HoopGame on = at(level, gate);
        if (on != null) return on.joins(by);
        Vec3 m = gate.middle();
        YardChild c = level.getEntitiesOfClass(YardChild.class, AABB.ofSize(m, 32, 16, 32), x -> x.wears(Part.HOOP) && x.awake() && of(x) == null && !x.airborne() && !Tricks.passing(x) && (x.free() || Jobs.asked(x)))
                .stream().min(Comparator.comparingDouble(x -> x.distanceToSqr(m))).orElse(null);
        return c != null && start(level, c, gate, by) != null;
    }

    /** They were at it without you, or the hoop has got away from you. */
    private boolean joins(ServerPlayer by) {
        if (phase == Phase.ENDS) return false;
        wanted = true;
        NOT_PLAYING.remove(by.getUUID());
        if (player == null) {
            player = by.getUUID();
            goes = 0;
            return true;
        }
        if (!by.getUUID().equals(player) || phase != Phase.YOURS) return false;
        back();
        return true;
    }

    /** Whether she'd rather do something else for now: she has only just been at it. */
    static boolean rests(YardChild c) {
        Long last = LAST.get(c);
        return last != null && c.level().getGameTime() - last < RESTS;
    }

    // ---- Each tick ----

    static void tick(ServerLevel level) {
        if (level.getGameTime() % 40 == 0) for (Left l : List.copyOf(LEFT)) if (l.level == level && !l.gate.stands(level)) {
            l.rings.forEach(GateRing::drops);
            LEFT.remove(l);
        }
        for (HoopGame g : List.copyOf(ALL)) if (g.level == level) g.tick();
    }

    /** Before the world's saved for the last time: everybody has her own things back. */
    static void stop() {
        List.copyOf(ALL).forEach(HoopGame::finish);
    }

    static void clear() {
        ALL.clear();
        LEFT.clear();
        NOT_PLAYING.clear();
        LAST.clear();
    }

    private void tick() {
        since++;
        // Taken away, or a statue again because her owner has gone.
        if (lead.isRemoved() || !lead.awake() || friend != null && (friend.isRemoved() || !friend.awake())) {
            finish();
            return;
        }
        if (pending != null && !active.airborne()) {
            List<Step> steps = pending;
            int t = turn;
            pending = null;
            active.starts(steps, () -> {
                if (t == turn) refused();
            });
        }
        if (phase == Phase.ENDS) {
            if (since > PUTS_AWAY) finish();
            return;
        }
        if (player != null && you() == null) {
            ends();
            return;
        }
        if (level.getGameTime() % 5 == 0 && !gateStands() && gone > GONE) {
            ends();
            return;
        }
        if (again >= 0 && --again < 0) {
            if (phase == Phase.HERS) hers(active, from);
            else if (phase == Phase.BACK) back();
        }
        switch (phase) {
            case HERS_ROLLS, YOURS_ROLLS -> rolling();
            case BACK_ROLLS -> {
                if (hoop == null || hoop.flat()) yours();
            }
            case YOURS -> {
                if (!wanted && since > HOPES && player != null) NOT_PLAYING.put(player, level.getGameTime() + LEFT_OUT);
                if (since > (wanted ? WAITS : HOPES) || hoop == null) ends();
            }
            default -> {}
        }
    }

    private @Nullable ServerPlayer you() {
        return player != null && level.getPlayerByUUID(player) instanceof ServerPlayer p && p.isAlive() && !p.isSpectator() && p.position().distanceTo(gate.middle()) < PLAYING ? p : null;
    }

    private void phase(Phase to) {
        phase = to;
        since = 0;
    }

    /** Follows the gate if a post has been moved. False while there isn't one. */
    private boolean gateStands() {
        if (gate.stands(level)) {
            gone = 0;
            return true;
        }
        for (Gate g : Gate.round(level, gate.middle(), 5)) {
            if (at(level, g) != null) continue;
            gate = g;
            gone = 0;
            int n = rings.size();
            rings.forEach(GateRing::discard);
            rings.clear();
            for (int i = 0; i < n; i++) rings.add(GateRing.put(level, gate, i));
            // Whatever she was lining up isn't there any more.
            if (phase == Phase.HERS) hers(active, from);
            return true;
        }
        gone += 5;
        return false;
    }

    /** The hoop's on its way to the gate, from her or from you. */
    private void rolling() {
        if (hoop == null || hoop.roll() == null) {
            ends();
            return;
        }
        Roll r = hoop.roll();
        boolean yours = phase == Phase.YOURS_ROLLS;
        if (!scored) {
            int in = gate.passed(r.way, 1);
            if (in >= 0 && gate.stands(level)) {
                scored = true;
                Roll.Bounce off = Aim.banked(gate, r, in);
                if (yours && !theirs) {
                    made++;
                    wall = off;
                }
                ring();
                watched(off == null ? Tricks.HOOP : Tricks.BANK);
            }
        }
        if (!hoop.flat()) return;
        // A post has gone: nobody has missed anything.
        if (!scored && !gateStands()) return;
        if (yours) {
            // Only nudged, or up against something: it's still your go.
            if (!scored && r.far < 1) {
                phase(Phase.YOURS);
                return;
            }
            if (theirs) {
                // It wasn't yours: you have it back.
                back();
                return;
            }
            if (!scored) {
                missed++;
                drops();
                made = 0;
                wall = null;
            }
            hers(lead, stood);
            return;
        }
        List<Step> does = new ArrayList<>();
        does.add(Steps.doing(scored ? Acts.GLAD : Acts.SHAKE, scored ? YardChild.GLADDENS : 16, null));
        if (player == null && near(ASKED - 4) instanceof ServerPlayer p) player = p.getUUID();
        if (player != null) back(does);
        else if (--goes <= 0) ends();
        else hers(friend == null ? lead : active == lead ? friend : lead, spot(gate.side(hoop.position()), 4));
    }

    // ---- Rings ----

    /** How often you've missed. */
    int missed() {
        return missed;
    }

    /** Whether there's a player in it. */
    boolean played() {
        return player != null;
    }

    int rings() {
        return rings.size();
    }

    private void ring() {
        rings.add(GateRing.put(level, gate, rings.size()));
        Vec3 m = gate.middle();
        level.playSound(null, m.x, m.y, m.z, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 0.35f, (float) Math.pow(2, Math.min(12, rings.size()) / 12.0) * 0.8f);
        // Only one that's yours goes on her plinth.
        if (!Tricks.passing(lead) && player != null) Tricks.of(level.getServer()).rallied(Tricks.id(lead), rings.size());
    }

    /** Nobody has missed, so they're still there for whoever plays here next, till the world's shut or the gate's gone. */
    private void leaves() {
        rings.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        if (!rings.isEmpty()) LEFT.add(new Left(level, gate, new ArrayList<>(rings)));
        rings.clear();
    }

    private void finds() {
        for (Left l : List.copyOf(LEFT)) if (l.level == level && l.gate.equals(gate)) {
            l.rings.stream().filter(r -> !r.isRemoved()).forEach(rings::add);
            LEFT.remove(l);
        }
    }

    private record Left(ServerLevel level, Gate gate, List<GateRing> rings) {}

    private static final List<Left> LEFT = new ArrayList<>();

    /** A gate with none on it, for a game that's counted from the start. */
    static void clears(ServerLevel level, Gate gate) {
        HoopGame on = at(level, gate);
        if (on != null) on.finish();
        for (Left l : List.copyOf(LEFT)) if (l.level == level && l.gate.equals(gate)) {
            l.rings.forEach(net.minecraft.world.entity.Entity::discard);
            LEFT.remove(l);
        }
    }

    private void drops() {
        if (rings.isEmpty()) return;
        rings.forEach(GateRing::drops);
        rings.clear();
        Vec3 m = gate.middle();
        level.playSound(null, m.x, m.y, m.z, SoundEvents.WOOD_PLACE, SoundSource.NEUTRAL, 0.4f, 1.4f);
    }

    /** Others who can see it done pick it up: at the third time they try it, fall over, and then they know it. */
    private void watched(String trick) {
        Vec3 m = gate.middle();
        for (YardChild c : level.getEntitiesOfClass(YardChild.class, around(WATCHING), c -> c != active && c.isAlive())) {
            if (!Tricks.passing(c)) Teach.watched(level, Tricks.passing(active) ? null : active, c, trick, m, Acts.ROLL, hands.containsKey(c) ? List.of() : List.of(Steps.doing(Acts.IDLE, 40, m)));
        }
    }

    // ---- What the child does ----

    /** Gives whoever's go it is something to do, as soon as she's on the ground. After it she waits and watches. */
    private void order(YardChild who, List<Step> steps) {
        turn++;
        active = who;
        pending = new ArrayList<>(steps);
        pending.add(new Watches(turn));
    }

    private Step now(Runnable what) {
        int t = turn + 1; // the order it's made for
        return Steps.then(() -> {
            if (t == turn) what.run();
        });
    }

    /** She couldn't do some of it. She has had a look at what stopped her; then she tries again. */
    private void refused() {
        if (phase == Phase.ENDS) {
            finish();
            return;
        }
        if (phase != Phase.HERS && phase != Phase.BACK) return;
        if (++refusals > GIVES_UP) {
            ends();
            return;
        }
        // Not from there, then.
        if (phase == Phase.HERS) from = spot(gate.side(from), 4);
        again = LOOKS;
    }

    /** One movement, with something happening partway into it. */
    private final class Partway implements Step {
        private final int act, ticks, at;
        private final Vec3 facing;
        private final Runnable what;
        private int t;

        Partway(int act, int ticks, int at, Vec3 facing, Runnable what) {
            this.act = act;
            this.ticks = ticks;
            this.at = at;
            this.facing = facing;
            this.what = what;
        }

        @Override
        public How tick(YardChild child, ServerLevel level) {
            if (t == 0) child.does(act);
            child.faces(facing, 20);
            if (t == at) what.run();
            return ++t < ticks ? How.GOING : How.DONE;
        }
    }

    /** She stands and watches the hoop if it's rolling, and you if not, till there's something else to do. */
    private final class Watches implements Step {
        private final int of;
        private boolean begun;

        Watches(int of) {
            this.of = of;
        }

        @Override
        public How tick(YardChild child, ServerLevel level) {
            // The friend waits for her go, whatever the other's told to do meanwhile.
            if (over || child == active && of != turn) return How.DONE;
            if (!begun) child.does(Acts.IDLE);
            begun = true;
            ServerPlayer p = you();
            if (hoop != null && !hoop.flat()) child.faces(hoop.position(), 20);
            else if (p != null) child.faces(p.position(), 12);
            else if (child != active) child.faces(active.position(), 12);
            return How.GOING;
        }

        @Override
        public boolean waits() {
            return true;
        }
    }

    private void holds(YardChild c, boolean hoop) {
        Hands had = hands.get(c);
        if (hoop) c.shows(Part.Place.HANDS, Part.HOOP, hands.get(lead).size);
        else if (c == lead || had.part == Part.HOOP) c.shows(Part.Place.HANDS, null, 0);
        else c.shows(Part.Place.HANDS, had.part, had.size);
    }

    private void picksUp(YardChild c) {
        if (hoop != null) hoop.discard();
        hoop = null;
        holds(c, true);
    }

    /** Going to the hoop, if it's lying about, and picking it up. */
    private void fetch(List<Step> steps, YardChild who) {
        if (hoop == null) return;
        Vec3 at = hoop.position(), beside = beside(at, who);
        // Out of her reach, she has it back anyway: she can't lose it.
        if (beside != null) {
            steps.add(Steps.goTo(beside));
            steps.add(Steps.doing(Acts.REACH, REACHES, at));
        }
        steps.add(now(() -> picksUp(who)));
        YardChild kind = level.getEntitiesOfClass(YardChild.class, around(WATCHING), c -> !hands.containsKey(c) && c.temperament() == Temperament.KIND && c.freed() && c.free() && !Tricks.passing(c)).stream().min(Comparator.comparingDouble(c -> c.position().distanceTo(at))).orElse(null);
        // Somebody kind who's nearer gets it for her.
        if (kind == null || who.position().distanceTo(at) < kind.position().distanceTo(at) + 1.5) return;
        Vec3 there = Moves.near(level, kind, at, 0.4, 2.2), to = Moves.near(level, kind, who.position(), 0.8, 2.2);
        if (there == null || to == null) return;
        steps.clear();
        Hands had = new Hands(kind.worn(Part.Place.HANDS), kind.size(Part.Place.HANDS));
        boolean[] here = {false};
        Runnable done = () -> {
            if (!here[0]) kind.shows(Part.Place.HANDS, had.part, had.size);
            here[0] = true;
        };
        steps.add(now(() -> {
            RollingHoop it = hoop;
            if (it == null || !kind.free()) {
                here[0] = true;
                return;
            }
            if (!kind.starts(List.of(Steps.goTo(there), Steps.doing(Acts.REACH, REACHES, at), Steps.then(() -> {
                if (over || hoop != it) return;
                hoop.discard();
                hoop = null;
                kind.shows(Part.Place.HANDS, Part.HOOP, hands.get(lead).size);
            }), Moves.beside(x -> who.position(), 0.8, 2.2), Steps.doing(Acts.HOLD, 12, who.position()), Steps.then(() -> {
                done.run();
                kind.did("fetch");
                kind.met(who);
                who.met(kind);
            }), Steps.doing(Acts.GLAD, YardChild.GLADDENS, who.position())), done)) here[0] = true;
        }));
        steps.add(Moves.until(Acts.WAVE, () -> here[0] || kind.isRemoved(), 300));
        steps.add(now(() -> picksUp(who)));
    }

    private @Nullable Vec3 beside(Vec3 at, YardChild who) {
        Vec3 home = who.home() == null ? who.position() : who.home();
        ServerPlayer p = you();
        return Hops.nearest(level, at, 2, v -> Math.abs(v.x - home.x) <= Hops.REACH && Math.abs(v.z - home.z) <= Hops.REACH && v.distanceTo(at) < 2.2
                && (p == null || v.distanceTo(p.position()) > 0.7) && !taken(v, who) && Hops.route(level, who.position(), v, home, List.of()) != null);
    }

    /** Whether another child's standing there. */
    private boolean taken(Vec3 at, YardChild but) {
        return !level.getEntitiesOfClass(YardChild.class, AABB.ofSize(at, 1.5, 2, 1.5), c -> c != but && c.position().distanceToSqr(at) < 0.6).isEmpty();
    }

    /** Her go, from about there. */
    private void hers(YardChild who, Vec3 from) {
        this.from = from;
        phase(Phase.HERS);
        again = -1;
        List<Step> steps = new ArrayList<>();
        fetch(steps, who);
        if (hoop == null && !who.wears(Part.HOOP)) holds(who, true);
        // And a shy one has a good look round the post first.
        if (who == lead && who.temperament() == Temperament.SHY && !fell) {
            fell = true;
            steps.add(Moves.until(Acts.PEEK, () -> false, Joins.LINES_UP));
        }
        // Once a game a silly one goes over on purpose, before anybody else can.
        if (who == lead && who.temperament() == Temperament.SILLY && !fell) {
            fell = true;
            steps.add(Moves.falls(null));
            steps.add(Steps.doing(Acts.LAUGH, 16, null));
        }
        steps.add(now(() -> linesUp(who)));
        order(who, steps);
    }

    /** She finds somewhere to stand that it'll go in from, and how. */
    private void linesUp(YardChild who) {
        if (!gate.stands(level)) {
            again = 10;
            return;
        }
        ServerPlayer p = you();
        Vec3 best = null;
        Aim.Shot good = null;
        int looked = 0;
        // The more she's been given it, the further back she can send it from.
        Vec3 back = from.subtract(gate.middle()).multiply(1, 0, 1).normalize();
        for (double far = wall == null ? who.reach(Part.HOOP) : 0; far >= 0.5 && good == null; far -= 0.5) {
            Vec3 at = Hops.nearest(level, from.add(back.scale(far)), 1, v -> Moves.inYard(who, v) && v.distanceTo(gate.middle()) > from.distanceTo(gate.middle()) + 0.4 && (p == null || v.distanceTo(p.position()) > 0.8) && !taken(v, who));
            if (at == null || !Moves.reaches(level, who, at) || (good = Aim.straight(level, gate, at)) == null) continue;
            best = at;
        }
        for (int i = 0; i < 25 && good == null; i++) {
            // Out from there in a square, the nearest first.
            int[] d = NEAR[i];
            Vec3 at = Hops.nearest(level, from.add(d[0], 0, d[1]), 1, v -> (p == null || v.distanceTo(p.position()) > 0.8) && !taken(v, who));
            if (at == null || at.distanceTo(gate.middle()) < 1.5) continue;
            if (best == null) best = at;
            if (wall != null && looked++ < 4) good = Aim.bank(level, gate, at, wall);
            else if (wall == null || looked > 4) good = Aim.straight(level, gate, at);
            // From somewhere there's no way to for her, it's no good to anybody.
            if (good != null && !Moves.reaches(level, who, at)) good = null;
            if (good != null) best = at;
        }
        if (good == null) {
            refused();
            return;
        }
        if (good.wall() != null) {
            String key = who.getUUID() + " " + gate + " " + good.wall().off() + " " + Math.round(good.wall().off() == net.minecraft.core.Direction.Axis.X ? good.wall().at().x : good.wall().at().z);
            int n = tried.merge(key, 1, Integer::sum) - 1;
            if (level.getRandom().nextFloat() >= LEARNS * (n + 1)) good = Aim.missing(level, gate, good, OUT, level.getRandom().nextBoolean());
        } else if (sure == null && who.cost(Part.Cost.AIM) > 0 && gate.gap() < 2 * who.cost(Part.Cost.AIM) + 1) {
            // She can't see where she's sending it, and there's not that much room to be out in.
            good = Aim.missing(level, gate, good, 1, level.getRandom().nextBoolean());
        } else if (sure != null ? !sure : level.getRandom().nextFloat() < misses(who)) good = Aim.missing(level, gate, good, 1, level.getRandom().nextBoolean());
        shot = good;
        Aim.Shot goes = good;
        Vec3 ends = goes.tried(level).at;
        List<Step> steps = new ArrayList<>(List.of(Steps.goTo(best), Steps.doing(Acts.AIM, who.temperament() == Temperament.CAREFUL ? AIMS + Joins.LINES_UP / 2 : who.temperament() == Temperament.BOLD ? AIMS / 2 : AIMS, goes.at())));
        int t = turn;
        steps.add(rolls(goes, () -> {
            if (t == turn) leaves(who, goes, Phase.HERS_ROLLS);
        }));
        // And after it.
        steps.add((child, l) -> {
            // The other one's waiting for it, if there is one.
            Vec3 to = t == turn && (friend == null || player != null) ? beside(ends, child) : null;
            // A silly one can't help running after it all the same, as far as the gate, and laughs at herself.
            if (child.temperament() == Temperament.SILLY && t == turn) {
                if (to == null) to = Hops.nearest(l, child.position().lerp(gate.middle(), 0.6), 1, v -> v.distanceTo(gate.middle()) > 1.2 && !taken(v, child));
                child.next(List.of(Steps.doing(Acts.LAUGH, 16, ends)));
            }
            if (to != null) child.goes(l, to);
            return Step.How.DONE;
        });
        who.next(steps);
    }

    private static final int[][] NEAR = new int[25][];

    static {
        int n = 0;
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) NEAR[n++] = new int[] {x, z};
        java.util.Arrays.sort(NEAR, Comparator.comparingInt(d -> d[0] * d[0] + d[1] * d[1]));
    }

    private static float misses(YardChild c) {
        return switch (c.temperament()) {
            case CAREFUL -> 0.12f;
            case BOLD, SILLY -> 0.35f;
            default -> 0.22f;
        };
    }

    private Step rolls(Aim.Shot shot, Runnable leaves) {
        return new Partway(Acts.ROLL, ROLLS, LEAVES, shot.from().add(shot.speed().scale(20)), leaves);
    }

    private void leaves(YardChild who, Aim.Shot shot, Phase to) {
        holds(who, false);
        if (hoop != null) hoop.discard();
        hoop = RollingHoop.put(level, shot.from(), this);
        hoop.rolls(shot.speed());
        hoop.playSound(SoundEvents.WOOD_HIT, 0.4f, 1.2f);
        scored = false;
        refusals = 0;
        phase(to);
    }

    /** She goes after the hoop and sends it back to you. */
    private void back() {
        back(new ArrayList<>());
    }

    private void back(List<Step> before) {
        if (friend != null) {
            // You're playing now, so the other one can go and do as she likes.
            Hands had = hands.remove(friend);
            friend.shows(Part.Place.HANDS, had.part, had.size);
            friend.stops();
            friend = null;
        }
        phase(Phase.BACK);
        again = -1;
        if (hoop == null && !lead.wears(Part.HOOP)) holds(lead, true);
        fetch(before, lead);
        before.add(now(this::sends));
        order(lead, before);
    }

    private void sends() {
        ServerPlayer p = you();
        if (p == null) return;
        Vec3 to = made > 0 ? further() : null;
        if (to == null) to = feet(p);
        List<Vec3> tries = new ArrayList<>(List.of(lead.position(), spot(1, 2), spot(-1, 2)));
        for (int d = 0; d < 8; d++) tries.add(to.add(Vec3.directionFromRotation(0, d * 45).scale(3)));
        Aim.Shot good = null;
        Vec3 stands = null;
        for (Vec3 v : tries) {
            stands = v == lead.position() ? v : Hops.nearest(level, v, 1, x -> x.distanceTo(p.position()) > 1);
            if (stands == null || (good = Aim.to(level, stands, to)) == null) continue;
            if (Moves.reaches(level, lead, stands)) break;
            good = null;
        }
        if (good == null && beside(to, lead) == null) {
            // There's no way for her to you, and none for it: she leaves it on your side of the gate, as far your way as she can, and shows you where.
            Vec3 way = p.position().subtract(gate.middle()).multiply(1, 0, 1).normalize();
            for (double d = Math.min(FURTHEST, p.position().distanceTo(gate.middle())); d >= 2 && beside(to, lead) == null; d--) {
                Vec3 at = Hops.nearest(level, gate.middle().add(way.scale(d)), 1, v -> gate.side(v) == gate.side(p.position()));
                if (at != null) to = at;
            }
        }
        List<Step> steps = new ArrayList<>();
        int t = turn;
        Vec3 target = to;
        if (good == null) {
            // No room to roll it: she brings it over and puts it down.
            Vec3 by = beside(to, lead);
            if (by != null) steps.add(Steps.goTo(by));
            steps.add(new Partway(Acts.REACH, REACHES, 4, to, () -> {}));
            steps.add(Steps.then(() -> {
                if (t == turn) leaves(lead, new Aim.Shot(target, new Vec3(Roll.FALLS, 0, 0), target, null), Phase.BACK_ROLLS);
            }));
        } else {
            Aim.Shot goes = good;
            steps.add(Steps.goTo(stands));
            steps.add(Steps.doing(Acts.AIM, AIMS / 2, to));
            steps.add(rolls(goes, () -> {
                if (t == turn) leaves(lead, goes, Phase.BACK_ROLLS);
            }));
        }
        lead.next(steps);
    }

    /** On the ground in front of you, on her side. */
    private Vec3 feet(ServerPlayer p) {
        Vec3 way = lead.position().subtract(p.position()).multiply(1, 0, 1);
        way = way.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : way.normalize();
        Vec3 floor = Hops.nearest(level, p.position(), 2, v -> true);
        double y = floor == null ? p.getY() : floor.y;
        for (int d = 0; d < 8; d++) {
            Vec3 at = p.position().with(net.minecraft.core.Direction.Axis.Y, y).add(Aim.turned(way, (d + 1) / 2 * (d % 2 == 0 ? 45 : -45)).scale(0.7));
            if (Roll.room(level, at)) return at;
        }
        return p.position();
    }

    /** Somewhere new, a block further off for every one you've got in, that one can still be got in from. */
    private @Nullable Vec3 further() {
        Vec3 home = lead.home() == null ? lead.position() : lead.home();
        int side = gate.side(stood);
        double far = Math.min(FURTHEST, NEAREST + made);
        for (int i = 0; i < 16; i++) {
            double turned = (level.getRandom().nextDouble() * 2 - 1) * TURNED;
            if (Math.abs(turned - round) < 14) continue;
            Vec3 want = gate.middle().add(Aim.turned(gate.through().scale(side), turned).scale(far));
            Vec3 at = Hops.nearest(level, want, 1, v -> true);
            if (at == null || at.distanceTo(want) > 1 || Math.abs(at.x - home.x) > Hops.REACH || Math.abs(at.z - home.z) > Hops.REACH || Aim.straight(level, gate, at) == null) continue;
            round = turned;
            return at;
        }
        return null;
    }

    /** It has got to you. */
    private void yours() {
        phase(Phase.YOURS);
        ServerPlayer p = you();
        List<Step> steps = new ArrayList<>();
        // It isn't at your feet this time, so she shows you.
        if (hoop != null && p != null && hoop.position().distanceTo(p.position()) > 2) steps.add(Steps.doing(Acts.TEACH, 30, hoop.position()));
        order(lead, steps);
    }

    /** You've hit it. */
    void struck(ServerPlayer by) {
        if (over || phase == Phase.ENDS || hoop == null) return;
        wanted = true;
        NOT_PLAYING.remove(by.getUUID());
        if (player == null) {
            player = by.getUUID();
            active = lead;
        }
        // Anybody may have a hit at it. Only whoever's playing it can lose the rings.
        theirs = !player.equals(by.getUUID());
        stood = by.position();
        scored = false;
        wall = null;
        again = -1;
        refusals = 0;
        phase(Phase.YOURS_ROLLS);
        order(lead, List.of());
    }

    // ---- Ending ----

    private void ends() {
        if (phase == Phase.ENDS) return;
        phase(Phase.ENDS);
        List<Step> steps = new ArrayList<>();
        fetch(steps, lead);
        steps.add(now(() -> holds(lead, true)));
        steps.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        steps.add(now(this::finish));
        order(lead, steps);
    }

    /** Stops it now, and gives everybody back what they had. */
    void finish() {
        if (over) return;
        over = true;
        // A rally's one thing done, for whoever had a hand in it.
        if (turn > 0) hands.keySet().forEach(c -> c.deed(Raising.Tally.GAMES, "rally", played()));
        turn++;
        ALL.remove(this);
        LAST.put(lead, level.getGameTime());
        leaves();
        if (hoop != null) hoop.discard();
        hands.forEach((c, had) -> c.shows(Part.Place.HANDS, had.part, had.size));
    }

    // ---- For tests ----

    Phase phase() {
        return phase;
    }

    @Nullable RollingHoop hoop() {
        return hoop;
    }

    Aim.@Nullable Shot shot() {
        return shot;
    }

    Gate gate() {
        return gate;
    }
}
