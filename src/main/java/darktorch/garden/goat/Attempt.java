package darktorch.garden.goat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A goat at an old goat's {@link Trial}, as it's seen: it follows the old one from perch to perch by itself while its owner looks on. Where it comes to a hop it
 * can't do it looks back at them, once, and if they do that hop it does it after them. Nothing it does here is practice.
 */
final class Attempt {
    enum End { PASSED, FAILED, GIVEN_BACK }

    /**
     * How it went.
     *
     * @param stopped the kind of hop that was too much for it, if it failed
     */
    record Outcome(End end, @Nullable HopKind stopped) {}

    /** Blocks: how near it their owner's hop has to be for it to see how that's done. */
    static final int SEES = 6;
    /** Ticks between one look back and the next while it waits. */
    private static final int BECKONS = 200;

    /** One perch to go to, and the kind of hop it's for. A kind that the route has no place for is done where it stands. */
    record Step(BlockPos to, HopKind kind, boolean asked) {}

    private static final Map<UUID, Attempt> ALL = new HashMap<>();

    final Kid kid, leader;
    final ServerPlayer p;
    final ServerLevel level;
    final Trial trial;
    final List<HopKind> missing;
    final List<Step> steps;
    private final Predicate<HopKind> lands;
    private final BlockPos middle;
    private final Consumer<Outcome> then;
    private final Deque<BooleanSupplier> next = new ArrayDeque<>();
    /** What it's stopped at and waits to be shown, and what it has been shown. */
    @Nullable HopKind waits, helped;
    private @Nullable Outcome outcome;
    private int waited, at;
    private boolean over, leapt;
    private BlockPos stood, tookOff;
    /** The way its owner's last jump went, and where that ended: a twist is only one after another hop. */
    private @Nullable BlockPos way, ended;

    private Attempt(ServerPlayer p, Kid kid, Kid leader, Trial trial, Predicate<HopKind> lands, Predicate<HopKind> certain, Consumer<Outcome> then) {
        this.p = p;
        this.kid = kid;
        this.leader = leader;
        this.trial = trial;
        this.lands = lands;
        this.then = then;
        level = p.level();
        List<BlockPos> route = OldGoat.led(leader);
        steps = steps(route, trial);
        // In the order that they'll come to them.
        List<HopKind> lacks = trial.missing(lands, certain);
        missing = steps.stream().filter(s -> s.asked && lacks.contains(s.kind)).map(Step::kind).toList();
        BlockPos anchor = Fold.of(level.getServer()).views.anchor(leader);
        middle = anchor == null ? leader.standing() : anchor;
        stood = tookOff = Follow.support(p);
    }

    // ---- Which goats, and when ----

    static @Nullable Attempt of(ServerPlayer p) {
        return ALL.get(p.getUUID());
    }

    static void clear() {
        ALL.clear();
    }

    /**
     * It sets off after the old goat, or null if either of them can't just now.
     *
     * @param lands   the kinds of hop it lands clean
     * @param certain the kinds it's sure of
     * @param then    told how it went, once, when that's settled. If it's given back it's as if it had never been tried
     */
    static @Nullable Attempt starts(ServerPlayer p, Kid kid, Kid leader, Trial trial, Predicate<HopKind> lands, Predicate<HopKind> certain, Consumer<Outcome> then) {
        GoatRecord g = kid.goat(), old = leader.goat();
        Fold fold = Fold.of(p.level().getServer());
        if (g == null || old == null || kid == leader || g.old || !g.owner.equals(p.getUUID()) || g.waits != null || kid.level() != p.level() || leader.level() != p.level() || ALL.containsKey(p.getUUID()) || Follow.game(p) != null || fold.views.knots.isLoose(g.id)
                || Lick.body(fold, g.id) != kid || !(OldGoat.leads(p, leader) || old.fixed() && old.owner.equals(p.getUUID())) || OldGoat.led(leader).size() < 2) return null;
        for (Kid k : List.of(kid, leader)) {
            if (k.heldBy() instanceof GoatHabits.Routine r) r.ends();
            if (k.heldBy() != null) return null;
        }
        Attempt a = new Attempt(p, kid, leader, trial, lands, certain, then);
        if (a.away()) return null;
        ALL.put(p.getUUID(), a);
        kid.hold(a);
        leader.hold(a);
        a.begins();
        return a;
    }

    /** The same, by what its record says it can do. */
    static @Nullable Attempt starts(ServerPlayer p, Kid kid, Kid leader, Trial trial, Consumer<Outcome> then) {
        GoatRecord g = kid.goat();
        return g == null || g.fixed() ? null : starts(p, kid, leader, trial, g::clean, g::sure, then);
    }

    static void tick(MinecraftServer server) {
        for (Attempt a : List.copyOf(ALL.values())) {
            a.tick();
            if (a.over) a.ends();
        }
    }

    static void jumped(ServerPlayer p) {
        if (of(p) instanceof Attempt a) {
            a.leapt = true;
            a.tookOff = a.stood;
        }
    }

    /** However they come down after this, it wasn't by jumping. */
    static void carried(ServerPlayer p) {
        if (of(p) instanceof Attempt a) a.leapt = false;
    }

    // ---- What's asked where ----

    /** The route's own hops, each kind that's asked for at the first of its kind. One that has none takes the place of a hop that nobody asks for, or is done on the last perch. */
    static List<Step> steps(List<BlockPos> route, Trial trial) {
        List<Step> out = new ArrayList<>(List.of(new Step(route.getFirst(), HopKind.PLAIN, false)));
        List<HopKind> left = new ArrayList<>(trial.asks());
        for (int k = 1; k < route.size(); k++) {
            HopKind kind = HopKind.of(route.get(k - 1), route.get(k), k < 2 ? null : HopKind.way(route.get(k - 2), route.get(k - 1)));
            out.add(new Step(route.get(k), kind, left.remove(kind)));
        }
        for (HopKind kind : left) {
            int free = 1;
            while (free < out.size() && out.get(free).asked) free++;
            if (free < out.size()) out.set(free, new Step(out.get(free).to, kind, true));
            else out.add(new Step(route.getLast(), kind, true));
        }
        return List.copyOf(out);
    }

    // ---- What they do ----

    private void begins() {
        next.add(() -> {
            leader.face(kid);
            leader.play(Kid.Act.GREET);
            kid.face(leader);
            kid.play(Kid.Act.EAGER);
            return true;
        });
        next.add(this::steps);
    }

    /** The old goat goes on ahead, and it comes after to where that was. */
    private boolean steps() {
        if (at >= steps.size()) {
            passes();
            return true;
        }
        Step s = steps.get(at);
        // The old one keeps one perch ahead, and gets off the last.
        BlockPos ahead = steps.subList(at, steps.size()).stream().map(Step::to).filter(q -> !q.equals(s.to)).findFirst().orElse(null);
        next.add(ahead != null ? goes(leader, ahead) : () -> {
            if (leader.standing().equals(s.to)) leader.hopToBest(q -> Math.abs(Math.sqrt(q.distSqr(s.to)) - 3), 8);
            return true;
        });
        next.add(() -> {
            leader.face(kid);
            leader.play(Kid.Act.WATCH);
            return true;
        });
        if (at == 0) {
            next.add(goes(kid, s.to));
            next.add(this::on);
        } else next.add(() -> hops(s));
        return true;
    }

    /** It does it, or it looks back, or it's too much for it. */
    private boolean hops(Step s) {
        boolean cannot = s.asked && missing.contains(s.kind) && helped != s.kind;
        if (cannot && trial.help() && helped == null) {
            waits = s.kind;
            waited = 0;
            return true;
        }
        if (cannot) {
            fails(s);
            return true;
        }
        // One that isn't asked for is done as well as it can do it, which is no more than plainly if it can't.
        int style = s.asked || lands.test(s.kind) ? s.kind.ordinal() : Hop.PLAIN;
        turns(kid, s.to);
        if (!kid.hop(s.to, 0, style)) next.addFirst(goes(kid, s.to));
        next.addLast(this::on);
        return true;
    }

    private boolean on() {
        at++;
        return steps();
    }

    private void fails(Step s) {
        GoatRecord g = kid.goat();
        // By its own count, but one that lands it and isn't sure of it teeters.
        int flub = s.kind.flub(g.tries[s.kind.ordinal()] + 1);
        if (HopKind.lands(flub)) flub = 2;
        turns(kid, s.to);
        // With no room to fall short in it teeters too.
        if (!kid.hop(s.to, flub, s.kind.ordinal())) kid.hop(s.to, 2, s.kind.ordinal());
        outcome = new Outcome(End.FAILED, s.kind);
        next.add(this::glad);
    }

    private void passes() {
        // What's seen follows what's known. They can't disagree, but only one of them counts.
        outcome = trial.passes(missing, helped) ? new Outcome(End.PASSED, null) : new Outcome(End.GIVEN_BACK, null);
        next.add(this::glad);
    }

    /** It's as pleased with itself either way, and so is the old one. */
    private boolean glad() {
        kid.face(p);
        kid.play(Kid.Act.PROUD);
        leader.face(kid);
        leader.play(outcome.end == End.PASSED ? Kid.Act.PROUD : Kid.Act.GREET);
        next.add(() -> over = true);
        return true;
    }

    /** Goes to a block in as many hops as that takes. False if there's no getting there. */
    private BooleanSupplier goes(Kid who, BlockPos to) {
        return new BooleanSupplier() {
            int hops;

            @Override
            public boolean getAsBoolean() {
                if (who.standing().equals(to)) return true;
                if (hops++ > 24) return false;
                List<BlockPos> path = Perches.path(who, to);
                if (path == null || path.isEmpty() || !who.hop(path.getFirst(), 0) && !who.hop(path.getFirst(), 0, Hop.PLAIN) && !who.hopToBest(q -> q.distSqr(to), 4)) return false;
                next.addFirst(this);
                return true;
            }
        };
    }

    private static void turns(Kid kid, BlockPos to) {
        Vec3 way = Vec3.atCenterOf(to).subtract(kid.position());
        if (way.horizontalDistanceSqr() > 0.01) kid.setYRot((float) (net.minecraft.util.Mth.atan2(-way.x, way.z) * net.minecraft.util.Mth.RAD_TO_DEG));
    }

    // ---- What its owner does ----

    /** They've come down somewhere. If that was the hop it's waiting for, near enough for it to see, it has it from now on. */
    private void lands(BlockPos on) {
        boolean jumped = leapt;
        leapt = false;
        BlockPos from = jumped ? tookOff : stood;
        stood = on;
        if (!jumped || on.equals(from)) {
            if (!on.equals(ended)) way = null;
            return;
        }
        HopKind kind = HopKind.of(from, on, from.equals(ended) ? way : null);
        way = HopKind.way(from, on);
        ended = on;
        if (waits == null || kid.distanceTo(p) > SEES) return;
        if (kind != waits || !Perches.hops(level, from, on)) {
            // Not that one.
            if (kid.busy()) return;
            kid.face(p);
            kid.play(Habits.pose("TILT", Kid.Act.SHAKE_HEAD));
            return;
        }
        helped = waits;
        waits = null;
        Step s = steps.get(at);
        next.clear();
        next.add(() -> hops(s));
    }

    private boolean away() {
        return p.hasDisconnected() || !p.isAlive() || p.isSpectator() || p.level() != level || Math.hypot(p.getX() - middle.getX() - 0.5, p.getZ() - middle.getZ() - 0.5) > Follow.LEAVES;
    }

    private boolean here(Kid k) {
        return !k.isRemoved() && k.goat() != null && k.level() == level && k.heldBy() == this;
    }

    private void tick() {
        // Whatever it had already done or not done, it's all settled or none of it is.
        if (away() || !here(kid) || !here(leader)) {
            over = true;
            return;
        }
        boolean borne = p.getAbilities().flying || p.isFallFlying() || p.isPassenger();
        if (borne) leapt = false;
        BlockPos on = p.onGround() && !borne ? Follow.support(p) : null;
        if (on != null && (leapt || !on.equals(stood))) lands(on);
        if (kid.busy() || !kid.onGround()) return;
        if (waits != null) {
            // For as long as they like. It looks at them, and stamps now and then.
            if (waited % 10 == 0) kid.face(p);
            if (waited++ % BECKONS == 0) kid.play(Kid.Act.INVITE);
            else if (kid.playing() != Kid.Act.WATCH) kid.play(Kid.Act.WATCH);
            return;
        }
        if (leader.busy() || !leader.onGround()) return;
        if (next.isEmpty() || !next.poll().getAsBoolean()) over = true;
    }

    private void ends() {
        ALL.remove(p.getUUID(), this);
        for (Kid k : List.of(kid, leader)) {
            k.release(this);
            if (!k.isRemoved() && k.heldBy() == null && !k.hopping() && k.playing().ticks == 0 && k.playing() != Kid.Act.IDLE) k.play(Kid.Act.IDLE);
        }
        then.accept(outcome == null ? new Outcome(End.GIVEN_BACK, null) : outcome);
    }

    /** Whoever wants one of them for something else. */
    static void stops(ServerPlayer p) {
        if (of(p) instanceof Attempt a) a.ends();
    }
}
