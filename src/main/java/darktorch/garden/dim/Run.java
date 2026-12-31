package darktorch.garden.dim;

import darktorch.darkness.DarknessField;
import darktorch.garden.dim.Course.Piece;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Run (the Dark Room spec, section 17.2): two race from the note block to the far end of a course and back, your Dim and a caller, or a friend's Dim that is staying
 * here. How long each cell takes is worked out from the runner's knacks and what stands there ({@link #ticks}); who hops when follows from that alone. Before each
 * cell your Dim's belly flickers, and a tap in that moment on the pane it is about to reach gives it a clean stride.
 */
public final class Run {
    /** From the ring to the start, while another ring calls somebody else; and how long both stand there when it is over. */
    static final int READY = 60, OVER = 70;
    /** The flicker before a cell, how long after it a cheer still counts, for lag, and with that when the hop begins. */
    static final int FLICKER = 8, GRACE = Tag.GRACE, OFF = FLICKER + GRACE;
    /** An open cell, and any other, for one with no knack for it; what forty points take off each; and what a clean crossing saves, from so many points on. */
    static final int SPRINT = 27, PIECE = 35, SPRINT_LESS = 5, PIECE_LESS = 8, CLEAN = 5, CLEAN_FROM = 8;
    /** What the Pair loses on the change at the far end. */
    static final int CHANGE = 30;
    /** A good cheer, one for a Dim that is Near, and what one that is Apart gains on every cell without any. */
    static final int CHEER = 3, CHEER_NEAR = 4, STEADY = 2;
    /** No cell is crossed faster, so that nothing flickers more than once a second. */
    static final int FASTEST = 20;
    /** Two open cells in one bound take this much of one, in tenths. */
    static final int BOUND = 18;
    private static final double GONE = 16;

    /** One of the two. */
    static final class Runner {
        /** Whose Dim it is, or null for a caller; and which caller, or -1. */
        final @Nullable Resident who;
        final int caller;
        final int[] knacks;
        final @Nullable Piece weak;
        final int weakness, steady, cheer;
        final boolean fin;
        /** The body running, and the one of a Pair that runs back. */
        Dim body;
        @Nullable Dim second;
        final @Nullable int[] back;
        /** Where it is along the course, whether it has turned, when its step began, and when it lands. */
        int at;
        boolean turned;
        long steps, lands;
        /** The step it is on: where to, what it crosses there, how long in all, and whether it is off yet. */
        int to = -1;
        Piece piece = Piece.SPRINT;
        int takes;
        boolean off, clean, done;

        Runner(@Nullable Resident who, int caller, int[] knacks, int @Nullable [] back, @Nullable Piece weak, int steady, int cheer, boolean fin, Dim body) {
            this.who = who;
            this.caller = caller;
            this.knacks = knacks;
            this.back = back;
            this.weak = weak;
            this.weakness = caller < 0 ? 0 : Callers.weakness(caller);
            this.steady = steady;
            this.cheer = cheer;
            this.fin = fin;
            this.body = body;
        }

        int[] now() { return turned && back != null ? back : knacks; }

        /** One of a line, running as itself. */
        static Runner of(Resident r) {
            boolean apart = r.bond <= -Bond.TURNED;
            return new Runner(r, -1, r.knacks, null, null, apart ? STEADY : 0, apart ? 0 : r.bond >= Bond.TURNED ? CHEER_NEAR : CHEER, r.kind == Kind.FIN, r.body);
        }

        static Runner of(int caller, int lives, @Nullable Dim body) {
            return new Runner(null, caller, Callers.knacks(caller, lives, false), caller == Dim.PAIR ? Callers.knacks(caller, lives, true) : null, Callers.weak(caller), Callers.steady(caller, lives), 0, false, body);
        }
    }

    // ---- The rules, from numbers alone ----

    /** How many points a runner has for a piece. */
    static int skill(int[] knacks, Piece p, boolean fin) {
        int s = p == Piece.DARK ? Math.max(knacks[Dim.SLIP], knacks[Dim.GLOW]) : knacks[p.knack];
        return p == Piece.SWIM && fin ? Math.max(s, Knacks.GREAT) : s;
    }

    /** How long a cell takes, from the flicker before it to landing in it. {@code loses}: what a weakness for it costs. */
    static int ticks(int[] knacks, Piece p, int loses, boolean fin) {
        int s = skill(knacks, p, fin);
        int t = p == Piece.SPRINT ? SPRINT - SPRINT_LESS * s / Knacks.SINGLE_MOST : PIECE - PIECE_LESS * s / Knacks.SINGLE_MOST - (s >= CLEAN_FROM ? CLEAN : 0);
        return Math.max(FASTEST, t + loses);
    }

    /** {@link Dim#RUN_CELL}'s number for how a cell is crossed. */
    static int crossing(int[] knacks, Piece p, boolean fin) {
        return switch (p) {
            case SPRINT -> 0;
            case HURDLE -> knacks[Dim.SPRING] >= CLEAN_FROM ? 1 : 2;
            case SWIM -> 3;
            case POST -> 4;
            case DARK -> skill(knacks, p, fin) < CLEAN_FROM ? 5 : knacks[Dim.SLIP] >= knacks[Dim.GLOW] ? 6 : 7;
        };
    }

    /** The cell a runner goes to next: the one beyond, or with a good Spring the second beyond, if both are open. */
    static int next(Course c, int at, boolean turned, int[] knacks) {
        int way = turned ? -1 : 1, one = at + way, two = one + way;
        boolean bounds = knacks[Dim.SPRING] >= Knacks.GOOD && two >= 0 && two < c.cells().size() && c.pieces().get(one) == Piece.SPRINT && c.pieces().get(two) == Piece.SPRINT;
        return bounds ? two : one;
    }

    private static int takes(Course c, Runner r, int to) {
        int t = ticks(r.now(), c.pieces().get(to), c.pieces().get(to) == r.weak ? r.weakness : 0, r.fin);
        return Math.abs(to - r.at) > 1 ? t * BOUND / 10 : t;
    }

    /** How long a runner takes over a course with nobody cheering, or cheering every time. For the tests and the tables. */
    static int over(Course c, Runner r, boolean cheered) {
        int all = 0;
        r.at = 0;
        r.turned = false;
        while (!(r.turned && r.at == 0)) {
            int to = next(c, r.at, r.turned, r.now());
            all += Math.max(FASTEST, takes(c, r, to) - r.steady - (cheered ? r.cheer : 0));
            r.at = to;
            if (!r.turned && to == c.cells().size() - 1) {
                r.turned = true;
                if (r.back != null) all += CHANGE;
            }
        }
        r.at = 0;
        r.turned = false;
        return all;
    }

    // ---- A race ----

    enum Part { CALLED, MIMES, RACES, OVER }

    private final Nook nook;
    final Course course;
    private final Resident dim;
    /** Who rang. */
    final UUID player;
    private final int lives;
    /** Those who may be called here, in the order the rings go through them: a guest as -1, then the callers. */
    private final List<Integer> callable = new ArrayList<>();
    private int call;
    Part part = Part.CALLED;
    /** When this part ends. */
    private long ends;
    Runner mine;
    @Nullable Runner other;
    /** Who won, once it is over. */
    @Nullable Runner winner;

    private Run(Nook nook, Course course, Resident dim, UUID player) {
        this.nook = nook;
        this.course = course;
        this.dim = dim;
        this.player = player;
        lives = dim.lives;
    }

    static boolean racing(Nook n) { return n.run != null; }

    /** The pane a cheer would count on now, or null. */
    @Nullable BlockPos cheers(Runner r) {
        return part != Part.RACES || r.who == null || r.off || r.done || r.to < 0 ? null : course.cells().get(r.to);
    }

    int caller() { return other == null ? -1 : other.caller; }

    // ---- Ringing it ----

    /** A tap on a note block's pane. False if there is no note block there. */
    static boolean ring(ServerPlayer p, ServerLevel level, Nook n, BlockPos cell) {
        if (!level.getBlockState(cell).is(net.minecraft.world.level.block.Blocks.NOTE_BLOCK)) return false;
        Hands.sound(level, cell, DimSounds.RING.get(), 1);
        n.touched = level.getGameTime();
        if (n.run != null) {
            if (n.run.player.equals(p.getUUID())) n.run.another(level);
            return true;
        }
        if (n.held) return true;
        Household h = Roost.of(level.getServer()).household(n.owner);
        Resident dim = h.yours();
        Course c = Course.read(level, n.cells());
        if (dim == null || dim.nook != n || dim.body() == null || dim.body.is(Dim.OUTLINE)) {
            Arrivals.heard(level, n, cell);
            return true;
        }
        if (c == null) {
            // Too short, or the note block isn't at an end: it acts out the open cells it would need.
            dim.body.lookAtPlayer();
            dim.body.act(Dim.MIME, Arrivals.Want.NONE.mime);
            n.quietUntil = Math.max(n.quietUntil, level.getGameTime() + Arrivals.MIME_TICKS);
            Nooks.later(level, Arrivals.MIME_TICKS, () -> {
                if (dim.body() != null && dim.body.act() == Dim.MIME && !dim.body.is(Dim.OUTLINE)) dim.body.act(Dim.IDLE, 0);
            });
            return true;
        }
        Run run = new Run(n, c, dim, p.getUUID());
        for (Resident g : n.guests) if (g.body() != null) run.callable.add(-1);
        int first = -1, last = Callers.furthest(h.pennants);
        for (int i = 0; i <= last; i++) run.callable.add(i);
        // The first of them that this Dim hasn't beaten, or its friend.
        if (n.guests.isEmpty()) for (int i = 0; i <= last && first < 0; i++) if ((dim.beat & 1 << i) == 0) first = run.callable.indexOf(i);
        run.start(level, h, Math.max(0, first));
        return true;
    }

    /** Only for the staging command: a race with one caller, whoever has been met. */
    static boolean stage(ServerPlayer p, ServerLevel level, Nook n, int caller) {
        Household h = Roost.of(level.getServer()).household(n.owner);
        Resident dim = h.yours();
        Course c = Course.read(level, n.cells());
        if (n.held || !n.live() || c == null || dim == null || dim.nook != n || dim.body() == null) return false;
        Run run = new Run(n, c, dim, p.getUUID());
        run.callable.add(caller);
        run.start(level, h, 0);
        return true;
    }

    private void start(ServerLevel level, Household h, int first) {
        Heap.wake(level, nook);
        if (nook.show != null) nook.show.stop(level);
        nook.invited = nook.asking = 0;
        nook.held = true;
        nook.run = this;
        Bond.answered(level, h, player, Bond.RUN);
        call = first;
        // The others watch from where they are.
        for (Resident r : around()) {
            r.body.bright(Nooks.HOLDING);
            r.body.act(Dim.WATCH_RUN, 0);
        }
        goes(level, dim, course.cells().getFirst());
        mine = Runner.of(dim);
        calls(level);
    }

    private List<Resident> around() {
        List<Resident> out = new ArrayList<>();
        for (Resident r : Roost.of(((ServerLevel) dim.body.level()).getServer()).household(nook.owner).each())
            if (r != dim && r.nook == nook && r.body() != null && !r.body.is(Dim.OUTLINE) && !r.body.is(Dim.ASLEEP)) out.add(r);
        for (Resident g : nook.guests) if (g.body() != null && (other == null || other.who != g)) out.add(g);
        return out;
    }

    /** Another ring before they are off sends this one away and calls the next. */
    private void another(ServerLevel level) {
        if (part != Part.CALLED && part != Part.MIMES || callable.size() < 2) return;
        dismiss(level);
        call = (call + 1) % callable.size();
        calls(level);
    }

    private void calls(ServerLevel level) {
        long now = level.getGameTime();
        int who = callable.get(call);
        dim.body.lookAtPlayer();
        dim.body.act(Dim.RUN_READY, 0);
        if (who < 0) {
            Resident g = nook.guests.getFirst();
            goes(level, g, course.cells().getFirst());
            g.body.lookAtPlayer();
            g.body.act(Dim.RUN_READY, 0);
            other = Runner.of(g);
            part = Part.CALLED;
            ends = now + READY;
            return;
        }
        BlockPos start = course.cells().getFirst();
        Dim body = body(level, who, start);
        other = Runner.of(who, lives, body);
        if (Callers.met(course, Callers.demand(who, lives))) {
            body.act(Dim.RUN_READY, who);
            if (who == Dim.PAIR) {
                other.second = body(level, who, course.cells().getLast());
                other.second.act(Dim.RUN_READY, who);
            }
            part = Part.CALLED;
            ends = now + READY;
            return;
        }
        // It acts out what is missing, at the nearest empty cell, and goes again.
        int empty = course.pieces().indexOf(Piece.SPRINT);
        body.lookAt(empty < 0 ? course.bell() : course.cells().get(empty));
        body.act(Dim.MIME, Callers.demand(who, lives).mime());
        part = Part.MIMES;
        ends = now + Arrivals.MIME_TICKS;
    }

    private Dim body(ServerLevel level, int who, BlockPos at) {
        Dim d = new Dim(DimGarden.DIM.get(), level);
        d.front(nook.front());
        d.seat(at);
        int[] look = Callers.LOOKS[who];
        d.tuft(look[0]);
        d.belly(look[1]);
        d.stage(look[2]);
        d.flags(Dim.CALLER | who * Dim.CALLER_IS);
        int[] k = Callers.knacks(who, lives, false);
        d.knacks(k[0], k[1], k[2], k[3]);
        d.lives(lives);
        d.lookAtPlayer();
        d.blackout(DarknessField.of(level).inAbyssalRange(at));
        level.addFreshEntity(d);
        return d;
    }

    /** Whoever was called goes again. */
    private void dismiss(ServerLevel level) {
        if (other == null) return;
        if (other.who != null) comesBack(level, nook, other.who);
        else {
            Nooks.wavesOff(level, other.body);
            Nooks.wavesOff(level, other.second);
        }
        other = null;
    }

    // ---- Running ----

    void tick(ServerLevel level) {
        long now = level.getGameTime();
        var p = level.getPlayerByUUID(player);
        if (dim.body() == null || dim.nook != nook || !nook.live() || p == null || nook.distance(p.position()) > GONE || !same(level)
                || other != null && (other.body.isRemoved() || other.who != null && other.who.nook != nook)) {
            end(level);
            return;
        }
        switch (part) {
            case CALLED -> {
                if (now < ends || dim.body.hopping()) return;
                part = Part.RACES;
                sets(mine, now);
                sets(other, now);
            }
            case MIMES -> {
                if (now >= ends) end(level);
            }
            case RACES -> {
                runs(level, mine, now);
                runs(level, other, now);
                if (mine.done || other.done) over(level, mine.done ? mine : other);
            }
            case OVER -> {
                Runner last = winner == mine ? other : mine;
                if (last.lands != 0 && now >= last.lands) {
                    last.lands = 0;
                    last.body.lookAtPlayer();
                    last.body.act(Dim.RUN_END, 0);
                }
                if (now >= ends) end(level);
            }
        }
    }

    /** Whether the course is still what it was at the ring: a race on one that changes is called off. */
    private boolean same(ServerLevel level) {
        return course.equals(Course.read(level, nook.cells()));
    }

    /** Its next step begins: the flicker, if it is one of a line that anybody can cheer. */
    private void sets(Runner r, long now) {
        r.to = next(course, r.at, r.turned, r.now());
        r.piece = course.pieces().get(r.to);
        r.takes = Math.max(FASTEST, takes(course, r, r.to) - r.steady);
        r.steps = now;
        r.off = r.clean = false;
        if (r.who != null) r.body.flare(FLICKER);
    }

    private void runs(ServerLevel level, Runner r, long now) {
        if (r.done) return;
        if (!r.off) {
            if (now < r.steps + OFF) return;
            r.off = true;
            r.lands = r.steps + Math.max(FASTEST, r.takes - (r.clean ? r.cheer : 0));
            BlockPos to = course.cells().get(r.to);
            r.body.blackout(DarknessField.of(level).inAbyssalRange(to));
            r.body.hop(to, (int) (r.lands - now));
            r.body.act(Dim.RUN_CELL, crossing(r.now(), r.piece, r.fin) + (r.clean ? Dim.RUN_CLEAN : 0));
            return;
        }
        if (now < r.lands) return;
        r.at = r.to;
        if (r.turned && r.at == 0) {
            r.done = true;
            return;
        }
        if (!r.turned && r.at == course.cells().size() - 1) {
            r.turned = true;
            if (r.second != null) {
                // The other of the Pair has waited here, and it takes a moment to change over.
                Dim ran = r.body;
                r.body = r.second;
                r.second = ran;
                ran.lookAt(r.body.to());
                ran.act(Dim.RUN_READY, r.caller);
                r.to = -1;
                r.off = false;
                r.steps = now + CHANGE;
                // Nothing flickers before a caller's step, so its next one is only set a little later.
                sets(r, now + CHANGE);
                return;
            }
        }
        sets(r, now);
    }

    /** A tap while there is a race. */
    void tap(ServerPlayer p, ServerLevel level, BlockPos cell, @Nullable Vec3 hit) {
        if (part != Part.RACES) return;
        Runner r = other.who != null && other.who.guestOf != null && other.who.guestOf.owner.equals(p.getUUID()) ? other : p.getUUID().equals(nook.owner) || p.getUUID().equals(player) ? mine : null;
        if (r == null) return;
        // For one that is Apart no cheer is needed, and none does anything.
        boolean good = cell.equals(cheers(r)) && !r.clean && r.cheer > 0;
        if (good) r.clean = true;
        Hands.fx(level, DimNet.Fx.CHEER, nook.shape(), cell, hit, r.who.belly, good ? 1 : 0);
    }

    private void over(ServerLevel level, Runner won) {
        long now = level.getGameTime();
        winner = won;
        part = Part.OVER;
        ends = now + OVER;
        won.body.lookAtPlayer();
        won.body.act(Dim.RUN_END, 1);
        Runner lost = won == mine ? other : mine;
        // Whoever is behind finishes the cell it is crossing.
        if (!lost.off) lost.lands = now;
        Hands.sound(level, course.bell(), DimSounds.RING.get(), won == mine ? 1.4f : 0.8f);
        Roost roost = Roost.of(level.getServer());
        Household h = roost.household(nook.owner);
        boolean owners = player.equals(nook.owner);
        if (owners) {
            if (other.caller >= 0) {
                // The strongest its line has beaten, back with its demand, which it has here or it wouldn't be running.
                if (other.caller == Callers.strongest(h.pennants)) Firsts.deed(h, dim, Firsts.RACED);
                if (won == mine) {
                    dim.beat |= 1 << other.caller;
                    h.pennants |= 1 << other.caller;
                    pennants(level, nook, course.bell(), h);
                }
            }
            Firsts.first(h, dim, Firsts.RUN);
            Knacks.finished(level, nook, dim, player, course.asks(dim), around());
        }
        // A friend's Dim has run for its own owner, if they are here to see it.
        if (other.who != null && other.who.guestOf instanceof Household g && level.getPlayerByUUID(g.owner) instanceof ServerPlayer f && nook.distance(f.position()) <= GONE && other.who == g.yours()) {
            Firsts.first(g, other.who, Firsts.RUN);
            Knacks.earns(other.who, course.asks(other.who), 0);
            Growing.refresh(g);
        }
        roost.setDirty();
    }

    /** Everyone back to where they were, whoever was called gone, the course as it was. */
    void end(ServerLevel level) {
        nook.run = null;
        nook.held = false;
        long now = level.getGameTime();
        nook.touched = now;
        nook.askAgain = Math.max(nook.askAgain, now + Tag.ASK_AGAIN);
        nook.quietUntil = Math.max(nook.quietUntil, now + 30);
        dismiss(level);
        if (dim.body() != null) comesBack(level, nook, dim);
        if (dim.body() != null) for (Resident r : around()) {
            r.body.bright(Nooks.brightness(level, r));
            if (r.body.act() == Dim.WATCH_RUN) r.body.act(Dim.IDLE, 0);
        }
    }

    /** A runner's body goes to a cell, by a hop if nothing stands between, and otherwise as a Dim gets past a lamp: only eyes, there. Where it lives in the record doesn't change. */
    private static void goes(ServerLevel level, Resident r, BlockPos to) {
        Dim d = r.body;
        if (to.equals(d.to())) return;
        if (r.nook.reach(d.to()).contains(to)) d.hop(to, Math.min(20, 6 + 3 * d.to().distManhattan(to)));
        else {
            d.seat(to);
            Nooks.opensEyes(level, d, Arrivals.EYES_TICKS);
        }
        d.blackout(DarknessField.of(level).inAbyssalRange(to));
    }

    private static void comesBack(ServerLevel level, Nook n, Resident r) {
        if (r.body() == null || r.nook != n) return;
        r.body.flare(0);
        r.body.bright(Nooks.brightness(level, r));
        r.body.act(Dim.IDLE, 0);
        goes(level, r, r.at);
    }

    // ---- Pennants ----

    /** The pennants of a household on a note block, for everyone near. */
    private static void pennants(ServerLevel level, Nook n, BlockPos bell, Household h) {
        DimNet.show(level, fx(n, bell, h));
    }

    private static DimNet.Fx fx(Nook n, BlockPos bell, Household h) {
        return new DimNet.Fx(DimNet.Fx.PENNANTS, n.pane(bell), n.front().get2DDataValue(), 0.5f, 0.5f, 0xFFFFFF, h.pennants);
    }

    /** Called every ten ticks for a window with a note block at one end: somebody new to it hears which pennants hang there. */
    static void tell(ServerLevel level, Nook n, Household h) {
        BlockPos bell = null;
        for (BlockPos c : List.of(n.cells().getFirst(), n.cells().getLast())) if (level.isLoaded(c) && level.getBlockState(c).is(net.minecraft.world.level.block.Blocks.NOTE_BLOCK)) bell = c;
        if (bell == null) {
            n.flagged.clear();
            return;
        }
        BlockPos at = bell;
        n.flagged.removeIf(id -> level.getPlayerByUUID(id) == null);
        for (ServerPlayer p : level.players()) {
            if (!p.blockPosition().closerThan(n.pane(at), Drinking.TOLD)) n.flagged.remove(p.getUUID());
            else if (n.flagged.add(p.getUUID()) && h.pennants != 0 && p.connection.hasChannel(DimNet.Fx.TYPE)) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, fx(n, at, h));
        }
    }

    /** Whether a window has a note block at an end, course or not. */
    static boolean bell(ServerLevel level, Nook n) {
        return level.getBlockState(n.cells().getFirst()).is(net.minecraft.world.level.block.Blocks.NOTE_BLOCK) || level.getBlockState(n.cells().getLast()).is(net.minecraft.world.level.block.Blocks.NOTE_BLOCK);
    }
}
