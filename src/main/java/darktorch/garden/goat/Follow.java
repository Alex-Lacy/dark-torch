package darktorch.garden.goat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Follow: a goat hops a route and its owner follows it, then the owner hops and the goat copies (goat concept, sections 6 and 8). Whatever it
 * copies cleanly joins the route. Nothing's lost by missing, or by walking away.
 */
final class Follow {
    private Follow() {}

    /** Blocks: how near an owner has to be to be asked, how near to say yes by jumping, how far from the middle is leaving, and how far a route goes from the post or from anywhere else. */
    static final int ASKS = 8, YES = 6, LEAVES = 16, FOLD = 12, CAMP = 8;
    /** Ticks: how long an owner's about before the first offer and between any two, how long it waits for an answer, how long standing still after a hop means that was all, and how long it's glad. */
    private static final int FIRST = 400, BETWEEN = 2400, ANSWER = 200, NEXT = 60, GLAD = 24;
    /** Perches in a route, at most; how few are always shown from the start; and the hops an owner leads. */
    static final int LONGEST = 32, SHOWN = 3, LED = 3;
    /** Ticks: how long somebody has to have been still for one that listens to hop. */
    private static final int STILL = 4;
    /** The colour of the light on a perch that's only looked at, and how many ticks one mote of it lasts. */
    private static final int LIGHT = 0xFFF4D6, SHINES = 30;
    /** Blocks: how far off a goat looks for the first perch of a new route. */
    private static final int STARTS = 7;
    /** The hops it takes to get somewhere, at most. */
    private static final int FARTHEST = 24;

    /** Somebody following a route: how far they've come, and whether they've done it all by jumping. */
    static final class Run {
        enum Step { NOTHING, NEXT, MISS, DONE }

        final List<BlockPos> route;
        int next;
        boolean clean = true;

        /** It ends where it began, which is one perch and not two. */
        final boolean closes;

        Run(List<BlockPos> route) {
            this(route, false);
        }

        Run(List<BlockPos> route, boolean closes) {
            List<BlockPos> all = new ArrayList<>(route);
            if (closes) all.add(route.getFirst());
            this.route = List.copyOf(all);
            this.closes = closes;
        }

        int perches() {
            return closes ? route.size() - 1 : route.size();
        }

        /** They're standing on another block. One on the same level as everything round it only counts as a wrong one if they jumped onto it: they may be walking. */
        Step stands(BlockPos at, boolean jumped, boolean raised) {
            if (next >= route.size() || next > 0 && at.equals(route.get(next - 1))) return Step.NOTHING;
            if (at.equals(route.get(next))) {
                if (next > 0 && !jumped) clean = false;
                return ++next == route.size() ? Step.DONE : Step.NEXT;
            }
            int k = route.indexOf(at);
            if (k > next && (jumped || raised)) return Step.MISS;
            if (k < 0 && next > 0) clean = false;
            return Step.NOTHING;
        }
    }

    /** A notch, if it was done without touching the ground, by different perches, and it's longer than any before. */
    static boolean notches(GoatRecord g, Run run) {
        if (run.next < run.route.size() || !run.clean || g.fixed() || run.perches() <= g.best || new HashSet<>(run.route).size() < run.perches()) return false;
        g.best = run.perches();
        return true;
    }

    /** One hop of its owner's. */
    record Led(BlockPos from, BlockPos to, HopKind kind) {}

    /** ENDS is only being glad about it, when somebody else's goat has been followed. */
    enum Phase { OFFERS, LEADS, FOLLOWS, WATCHES, COPIES, ENDS }

    static final class Game {
        final Kid kid;
        final ServerPlayer p;
        final ServerLevel level;
        final BlockPos middle;
        /** Played at its post, so that the route and the notches are kept. */
        final boolean kept;
        /** It's an old goat's, or that of one with the bell on: the whole route as it stands. */
        final boolean old;
        /** One of their own at home that has taken the bell. */
        final boolean elder;
        /** Somebody else's goat, met below, or one with the bell on that's there as a guest: it only leads, and nothing about it's changed but for a bead. */
        final boolean stranger;
        final List<BlockPos> route = new ArrayList<>();
        final List<Led> led = new ArrayList<>();
        final List<BlockPos> embers = new ArrayList<>();
        final Set<BlockPos> liked = new LinkedHashSet<>();
        /** Ones that were put in for others that had gone, which nobody has followed yet. */
        private final Set<BlockPos> mended = new HashSet<>();
        /** The hops its owner led last, and what sort the last of them was. */
        private List<Led> theirs = List.of();
        /** Da'at's: a place with no block in it that it leaps at, the same one all game. Whoever follows it there has missed. */
        @Nullable BlockPos wrong;
        /** Whoever follows has gone through that place since they left the ground. */
        private boolean through;
        /** Chokmah's: a new perch that it only looks at. */
        @Nullable BlockPos looks;
        /** The wheel's: it has gone on from the last perch to the first. */
        private boolean closes;
        /** Ticks since whoever it plays with last moved, and where that left them. */
        private int still;
        private Vec3 moved = Vec3.ZERO;
        /** What it does next, one after another, each once it has finished the last. False means it couldn't. */
        final Deque<BooleanSupplier> next = new ArrayDeque<>();
        Phase phase;
        Run run = new Run(List.of());
        /** The first perch its owner hasn't followed yet. */
        int fresh;
        int since, quiet, rests;
        /** The widest gap it asks for, and the widest that has been followed. */
        int reach;
        double proven;
        boolean over, leapt, aside;
        /** Something other than a jump has taken them wherever they come down next. And it has just slid. */
        private boolean carried, slides;
        /** Its own owner has sat down near here, and it goes to them. */
        boolean leaves;
        private Vec3 rested = Vec3.ZERO;
        private int resting;
        BlockPos stood, tookOff;
        /** What comes of it once they've both been let go. */
        private @Nullable Runnable after;

        Game(Kid kid, ServerPlayer p, Phase phase) {
            this.kid = kid;
            this.p = p;
            this.phase = phase;
            level = p.level();
            GoatRecord g = kid.goat();
            elder = !g.old && g.fixed() && g.home() && g.post != null && g.owner.equals(p.getUUID());
            old = g.old || elder;
            stranger = !g.owner.equals(p.getUUID()) || !old && g.fixed();
            kept = !old && !stranger && g.home() && g.post != null;
            BlockPos anchor = Fold.of(level.getServer()).views.anchor(kid);
            middle = g.home() && !kept && !old || anchor == null ? kid.standing() : anchor;
            // It starts again from what they've proved.
            if (kept) route.addAll(g.route.subList(0, Math.min(g.route.size(), Math.max(2, g.best))));
            if (old) route.addAll(g.route);
            reach = Perches.reach(old || g.best > 0 ? route : List.of());
            proven = Math.max(Perches.LEAST, g.best > 0 ? widest() : 0);
            stood = tookOff = support(p);
        }

        int within() {
            return kept || old || stranger ? FOLD : CAMP;
        }

        void phase(Phase to) {
            phase = to;
            since = quiet = 0;
        }

        // ---- What it does ----

        void acts(Kid.Act act) {
            next.add(() -> {
                kid.face(p);
                kid.play(act);
                return true;
            });
        }

        /** Goes on doing something that doesn't end by itself. */
        void acts(Kid.Act act, int ticks) {
            acts(act);
            next.add(() -> {
                rests = ticks;
                return true;
            });
        }

        /** Goes to a block, however many hops that takes. If it can't get there it says so, and carries on with whatever's next. */
        void goes(BlockPos to, Runnable cannot) {
            next.addLast(way(to, cannot, -1));
        }

        private BooleanSupplier way(BlockPos to, Runnable cannot, int style) {
            return new BooleanSupplier() {
                int hops;

                @Override
                public boolean getAsBoolean() {
                    if (kid.standing().equals(to)) return true;
                    List<BlockPos> way = hops++ > FARTHEST ? null : Perches.path(kid, to);
                    // The last of what it shows is with a flourish.
                    if (phase == Phase.LEADS && way != null && way.size() == 1 && last(1, route.size())) Tricks.ends(kid);
                    // Something hangs in the way of that hop: another that brings it nearer, and it looks again from there.
                    if (way == null || way.isEmpty() || !hops(way.getFirst(), style) && !kid.hopToBest(q -> q.distSqr(to), 4)) cannot.run();
                    else next.addFirst(this);
                    return true;
                }
            };
        }

        private boolean hops(BlockPos to, int style) {
            // Not every way of hopping gets it up on everything. A plain one does.
            return (style < 0 ? kid.hop(to, 0) : kid.hop(to, 0, style)) || kid.hop(to, 0, Hop.PLAIN);
        }

        /** Shows a perch in the way of the mark that leads it. */
        private void shows(BlockPos at) {
            Mark lead = lead();
            next.add(() -> {
                if (!kid.standing().equals(at)) fancies(lead, at);
                return true;
            });
            if (lead == Mark.FROZEN) next.add(() -> {
                if (!kid.standing().equals(at) && Styles.slide(level, kid.standing(), at) instanceof BlockPos on && kid.hop(on, 0, Hop.PLAIN)) slides = true;
                return true;
            });
            next.add(way(at, () -> route.remove(at), Styles.hop(lead)));
            next.add(() -> {
                if (route.contains(at)) embers.add(at);
                lands(lead, at);
                return true;
            });
        }

        /** Before a hop: one pretends to go and doesn't, and another butts the air where it's going. */
        private void fancies(@Nullable Mark lead, BlockPos at) {
            turns(Vec3.atCenterOf(at).subtract(kid.position()));
            if (lead == Mark.MAULED) kid.hop(kid.standing(), 0, Hop.PLAIN);
            if (lead == Mark.THROWN) kid.play(Kid.Act.BUTT);
            // Once more, and then twice, as it ripens.
            if (lead == Mark.MAULED || lead == Mark.THROWN) for (int n = stage(); n > 0; n--) next.addFirst(() -> {
                if (lead == Mark.MAULED) kid.hop(kid.standing(), 0, Hop.PLAIN);
                else kid.play(Kid.Act.BUTT);
                return true;
            });
        }

        /** After one: one clings to its wall, and another looks round at whoever's to follow, without a sound. */
        private void lands(@Nullable Mark lead, BlockPos at) {
            if (slides && Habits.pose("SLIDE", null) instanceof Kid.Act flat) kid.play(flat);
            slides = false;
            if (lead == Mark.WEBBED && Styles.walled(level, at) instanceof net.minecraft.core.Direction d) {
                kid.setYRot(d.getOpposite().toYRot());
                rests = 8;
            }
            if (lead == Mark.SCULKED) {
                kid.face(p);
                rests = 8 + 8 * stage();
            }
        }

        private void turns(Vec3 way) {
            if (way.horizontalDistanceSqr() > 0.01) kid.setYRot((float) (net.minecraft.util.Mth.atan2(-way.x, way.z) * net.minecraft.util.Mth.RAD_TO_DEG));
        }

        /** Stamps, to say that it's asking. One that's led by the Warden's mark never does: it only looks. */
        private void invites() {
            if (lead() == Mark.SCULKED) acts(Kid.Act.WATCH, 20);
            else acts(Kid.Act.INVITE);
        }

        /** Da'at's: it leaps at a place where there's nothing, drops, climbs back up, and shakes its head. */
        private boolean feints() {
            if (route.isEmpty() || !kid.standing().equals(route.getFirst())) return true;
            // The same one again, unless there's something there now.
            if (wrong == null || !nothing(wrong) || !kid.hop(wrong, 1, Hop.UP)) {
                wrong = null;
                for (BlockPos q : nowhere()) if (kid.hop(q, 1, Hop.UP)) {
                    wrong = q;
                    break;
                }
            }
            if (wrong != null) next.addFirst(() -> {
                kid.face(p);
                kid.play(Kid.Act.SHAKE_HEAD);
                return true;
            });
            return true;
        }

        /** Places as far off as a perch would be, with nothing in them and somewhere to come down under them, nowhere near the route. */
        private List<BlockPos> nowhere() {
            List<BlockPos> out = new ArrayList<>();
            BlockPos from = kid.standing();
            Vec3 top = Hop.top(level, from);
            for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) for (int side = -1; side <= 1; side++) {
                BlockPos q = from.relative(d, Perches.LEAST + 1).relative(d.getClockWise(), side);
                if (top != null && Perches.within(q, middle, within()) && nothing(q) && Hop.foot(level, top, q) instanceof Vec3 down && down.y < top.y - 0.5 && route.stream().noneMatch(r -> beside(r, q))) out.add(q);
            }
            java.util.Collections.rotate(out, kid.getRandom().nextInt(12));
            return out;
        }

        private boolean nothing(BlockPos q) {
            for (int y = 0; y <= 2; y++) if (!level.getBlockState(q.above(y)).getCollisionShape(level, q.above(y)).isEmpty()) return false;
            for (int y = 1; y <= 3; y++) if (Perches.stands(level, q.below(y))) return true;
            return false;
        }

        private static boolean beside(BlockPos a, BlockPos b) {
            return Math.abs(a.getX() - b.getX()) < 2 && Math.abs(a.getZ() - b.getZ()) < 2;
        }

        /** Somewhere it can stamp from by whoever it's asking, that it can get to, or null. */
        private @Nullable BlockPos near() {
            BlockPos on = support(p);
            List<BlockPos> all = new ArrayList<>();
            for (BlockPos q : BlockPos.betweenClosed(on.offset(-4, -2, -4), on.offset(4, 2, 4)))
                if (Perches.within(q, middle, within()) && !q.closerThan(on, 2) && Perches.stands(level, q)) all.add(q.immutable());
            all.sort(java.util.Comparator.comparingDouble(q -> Math.sqrt(q.distSqr(kid.standing())) + (Perches.raised(level, q) ? 0 : 20)));
            for (int k = 0; k < Math.min(4, all.size()); k++) if (Perches.path(kid, all.get(k)) != null) return all.get(k);
            return null;
        }

        void offers() {
            // From across the fold it comes over first.
            BlockPos by = kid.distanceTo(p) > YES - 1 ? near() : null;
            if (by != null) goes(by, () -> {});
            else next.add(() -> {
                kid.hopToBest(q -> (Perches.stands(level, q) && Perches.raised(level, q) ? 0 : 20) + Math.sqrt(q.distSqr(p.blockPosition())) + (q.closerThan(p.blockPosition(), 2) ? 10 : 0), 6);
                return true;
            });
            invites();
            // They have as long to answer however long that took.
            next.add(() -> {
                since = 0;
                return true;
            });
        }

        /** Shows the route: all of it, or only what's new if it's long, and then one more of its own. */
        void leads(boolean all, boolean more) {
            phase(Phase.LEADS);
            next.clear();
            embers.clear();
            aside = false;
            rests = 0;
            looks = null;
            closes = false;
            if (stranger && route.isEmpty()) lays();
            checks();
            int from = all || route.size() < SHOWN ? 0 : Math.max(0, Math.min(fresh, route.size()) - 1);
            int adds = old || stranger ? 0 : Math.max(more ? lead() == Mark.NETZACH ? 2 + stage() : 1 : 0, 2 - route.size());
            boolean feints = !old && lead() == Mark.DAAT;
            // It has been round it already: it stays where it is, and only looks at what's new.
            boolean stays = lead() == Mark.CHOKMAH && !all && adds > 0 && route.size() > 1;
            if (feints && from > 0) goes(route.getFirst(), () -> {});
            if (feints && from > 0) wrongs();
            for (int k = from; k < route.size() && !stays; k++) {
                shows(route.get(k));
                if (feints && k == 0) wrongs();
            }
            if (adds > 0 && route.isEmpty() && begins()) {
                adds--;
                if (feints) wrongs();
            }
            for (int n = adds; n > 0; n--) {
                next.add(this::picks);
                next.add(stays ? this::points : this::adds);
            }
            if (!old && lead() == Mark.WHEEL) next.add(this::closes);
        }

        /** One leap at nothing, and another for each stage of its mark. */
        private void wrongs() {
            next.add(this::feints);
            for (int n = stage(); n > 0; n--) {
                next.add(() -> {
                    if (wrong != null) next.addFirst(way(route.getFirst(), () -> {}, -1));
                    return true;
                });
                next.add(this::feints);
            }
        }

        /** The wheel's: from the last perch on round to the first, if that's a hop like the others. */
        private boolean closes() {
            closes = route.size() >= Styles.round(stage()) && kid.standing().equals(route.getLast()) && Perches.jumps(level, route.getLast(), route.getFirst(), reach);
            if (!closes) return true;
            Tricks.ends(kid);
            closes = hops(route.getFirst(), -1);
            return true;
        }

        /** Whether the hop it's about to make ends the route, with so much still to come after it. The wheel goes on round once its ring is long enough. */
        private boolean last(int more, int size) {
            if (old || lead() != Mark.WHEEL) return next.size() <= more;
            return next.size() <= more + 1 && size < Styles.round(stage());
        }

        /** Chokmah's: looks across at one more perch, where a light stays until it has been found. */
        private boolean points() {
            if (could.isEmpty()) return !route.isEmpty();
            looks = could.getFirst();
            route.add(looks);
            kid.play(Kid.Act.WATCH);
            rests = GLAD;
            sees();
            shines();
            return true;
        }

        /** It doesn't flicker. Each goes on until the next is there. */
        private void shines() {
            if (looks != null) kid.glints(SHINES + 4);
            if (looks != null && Hop.top(level, looks) instanceof Vec3 at) level.sendParticles(new net.minecraft.core.particles.TrailParticleOption(at.add(0, 0.3, 0), LIGHT, SHINES + 4), at.x, at.y + 0.3, at.z, 1, 0, 0, 0, 0);
        }

        private void sees() {
            if (looks == null) kid.face(p);
            else turns(Vec3.atCenterOf(looks).subtract(kid.position()));
        }

        /** A route starts on something worth jumping onto, near it, with something else in reach to go on to. If there's nothing like that the grass will do. */
        private boolean begins() {
            BlockPos q = starts();
            if (q == null) return false;
            route.add(q);
            shows(q);
            return true;
        }

        /** Its route at home is only a list of kinds of hop here. It lays them out again on whatever there is round the lamp, as near as it can. */
        private void lays() {
            List<BlockPos> home = kid.goat().route;
            BlockPos first = starts();
            route.add(first == null ? kid.standing() : first);
            for (int k = 1; k < Math.max(2, home.size()) && route.size() < LONGEST; k++) {
                HopKind like = k >= home.size() ? HopKind.PLAIN : HopKind.of(home.get(k - 1), home.get(k), k < 2 ? null : HopKind.way(home.get(k - 2), home.get(k - 1)));
                BlockPos from = route.getLast(), before = route.size() < 2 ? null : HopKind.way(route.get(route.size() - 2), from);
                List<BlockPos> could = Perches.next(level, from, before, middle, within(), Perches.MOST, route, Set.of(), lead(), kid.getRandom());
                if (could.isEmpty()) return;
                route.add(could.stream().filter(q -> HopKind.of(from, q, before) == like).findFirst().orElseGet(() -> could.stream().min(java.util.Comparator.comparingDouble(q -> HopKind.gap(from, q))).orElseThrow()));
            }
        }

        private @Nullable BlockPos starts() {
            // Near whoever's to follow it, not wherever it happened to be.
            BlockPos here = p.blockPosition().below();
            List<BlockPos> all = new ArrayList<>();
            for (BlockPos q : BlockPos.betweenClosed(here.offset(-STARTS, -2, -STARTS), here.offset(STARTS, 3, STARTS)))
                if (Perches.within(q, middle, within()) && Perches.perch(level, q, lead()) && Perches.raised(level, q) && Hop.top(level, q).y <= p.getY() + 1.2) all.add(q.immutable());
            // One that only ever goes down starts from as high as it can, and one that keeps low from as low.
            int up = lead() == Mark.BINAH ? -100 : lead() == Mark.MALKUTH || lead() == Mark.TIFERET ? 100 : 0;
            all.sort(java.util.Comparator.comparingDouble(q -> q.distSqr(here) + up * Styles.high(level, q)));
            for (BlockPos q : all.subList(0, Math.min(12, all.size()))) {
                List<BlockPos> then = Perches.next(level, q, null, middle, within(), reach, List.of(q), liked, lead(), kid.getRandom());
                if (then.isEmpty() || !Perches.raised(level, then.getFirst()) || Perches.path(kid, q) == null) continue;
                return q;
            }
            return null;
        }

        /** What's no longer there, or no longer in reach, is left out. */
        private void checks() {
            List<BlockPos> was = List.copyOf(route);
            route.clear();
            int kept = 0;
            for (int k = 0; k < was.size(); k++) {
                BlockPos at = was.get(k);
                if (!Perches.stands(level, at) || !Perches.within(at, middle, within())) continue;
                // Two that have always been next to each other have been followed, or its owner jumped from one to the other. Any others have to be a jump for anybody.
                if (route.isEmpty() ? Perches.path(kid, at) == null : !Perches.hops(level, route.getLast(), at) || !(route.getLast().equals(was.get(k - 1)) && !mended.contains(at) && !mended.contains(was.get(k - 1))) && !Perches.jumps(level, route.getLast(), at, Perches.MOST)) continue;
                route.add(at);
                if (k < fresh) kept++;
            }
            fresh = kept;
        }

        private @Nullable Mark lead() {
            GoatRecord g = kid.goat();
            return g.lead < 0 ? null : g.worn.get(Mark.Place.values()[g.lead]);
        }

        /** How ripe the mark that leads is worn, from nothing to two. */
        private int stage() {
            return lead() instanceof Mark m ? kid.goat().worn(m) : 0;
        }

        /** One that somebody has moved or broken is changed for the nearest that will do, or left out, and the whole route's shown again. It's nobody's mistake. */
        private boolean mends() {
            boolean gone = false;
            for (int k = route.size() - 1; k >= 0; k--) {
                BlockPos was = route.get(k);
                if (Perches.stands(level, was)) continue;
                gone = true;
                BlockPos before = k == 0 ? null : route.get(k - 1), after = k + 1 < route.size() ? route.get(k + 1) : null;
                BlockPos other = BlockPos.betweenClosedStream(was.offset(-2, -2, -2), was.offset(2, 1, 2)).filter(q -> !route.contains(q) && Perches.perch(level, q, lead()) && Perches.within(q, middle, within())
                        && (before == null || Perches.apart(before, q)) && (after == null || Perches.apart(q, after)) && (before == null || !Perches.stands(level, before) || Perches.jumps(level, before, q, reach))).map(BlockPos::immutable).min(java.util.Comparator.comparingDouble(q -> q.distSqr(was) + (Perches.raised(level, q) ? 0 : 100))).orElse(null);
                if (other == null) route.remove(k);
                else {
                    route.set(k, other);
                    mended.add(other);
                }
            }
            return gone;
        }

        /** Where it might go next, in the style of the mark that leads it. */
        private List<BlockPos> could = List.of();

        private boolean picks() {
            Mark lead = lead();
            BlockPos before = route.size() < 2 ? null : HopKind.way(route.get(route.size() - 2), route.getLast()), from = lead == Mark.CHOKMAH && !route.isEmpty() ? route.getLast() : kid.standing();
            List<BlockPos> not = new ArrayList<>(route);
            // It does what they did, and not where.
            if (lead == Mark.HOD) for (Led l : theirs) not.add(l.to);
            could = route.size() >= LONGEST ? List.of() : new ArrayList<>(Perches.styled(level, from, before, middle, within(), reach, not, liked, new Styles.Look(lead, List.copyOf(route), middle, p.position(), proven, theirs.isEmpty() ? null : theirs.getLast().kind, theirs.isEmpty() ? null : theirs.getLast().to.subtract(theirs.getLast().from), stage()), kid.getRandom()));
            if (wrong != null) could.removeIf(q -> beside(q, wrong));
            if (!could.isEmpty()) fancies(lead, could.getFirst());
            return true;
        }

        /** One more perch. */
        private boolean adds() {
            Mark lead = lead();
            BlockPos from = kid.standing();
            int tries = 8;
            for (BlockPos to : could) {
                if (tries-- == 0) break;
                if (lead != Mark.FROZEN && last(0, route.size() + 1)) Tricks.ends(kid);
                BlockPos on = lead == Mark.FROZEN ? Styles.slide(level, from, to) : null;
                if (on == null || !kid.hop(on, 0, Hop.PLAIN)) {
                    on = null;
                    if (!hops(to, Styles.hop(lead))) continue;
                }
                route.add(to);
                next.addFirst(() -> {
                    embers.add(to);
                    lands(lead, to);
                    return true;
                });
                // It stops on the one that counts.
                if (on != null) next.addFirst(way(to, () -> route.remove(to), Hop.PLAIN));
                return true;
            }
            // Nowhere new to go. The same route will do, if there is one.
            return !route.isEmpty();
        }

        /** Out of the way of whoever's coming. */
        private void steps() {
            next.add(() -> {
                if (!run.route.contains(kid.standing()) && !kid.standing().closerThan(p.blockPosition(), 1.5)) return true;
                for (BlockPos q : kid.perches(q -> q.distSqr(kid.standing()) + (route.contains(q) ? 100 : 0) + (q.closerThan(p.blockPosition(), 1.5) ? 50 : 0))) {
                    if (route.contains(q) || !q.closerThan(kid.standing(), 4)) return true;
                    if (!Perches.stands(level, q)) continue;
                    if (kid.hop(q, 0)) return true;
                }
                return true;
            });
        }

        private void copies() {
            phase(Phase.COPIES);
            next.clear();
            theirs = List.copyOf(led);
            for (Led l : List.copyOf(led)) {
                goes(l.from, () -> {});
                next.add(() -> {
                    copy(l);
                    return true;
                });
            }
            led.clear();
        }

        private void copy(Led l) {
            GoatRecord g = kid.goat();
            if (!kid.standing().equals(l.from)) return;
            int flub = l.kind.flub(g.tries[l.kind.ordinal()] + 1);
            // With no room to fall short in, it teeters.
            if (!kid.hop(l.to, flub, l.kind.ordinal()) && !(flub == 1 && kid.hop(l.to, 2, l.kind.ordinal()))) return;
            l.kind.tries(g);
            // How sure it is of its hops shows on its horns.
            kid.refresh();
            // Once it's down.
            if (HopKind.lands(flub)) next.addFirst(() -> {
                joins(l.from, l.to);
                return true;
            });
            // Short of it, it goes back and then scrambles over, and that's no practice. One that never stays down has the same hop again at once.
            else if (flub == 1) {
                next.addFirst(way(l.to, () -> {}, -1));
                if (lead() == Mark.NETZACH) next.addFirst(() -> {
                    kid.hop(l.to, 3, l.kind.ordinal());
                    return true;
                });
            }
            saves(g);
        }

        /**
         * A hop it can do is part of the route from now on. If that carries on from where the route ends, whatever the gap: its owner has just jumped it.
         * If they led from somewhere else, the block they jumped from comes first, so that nobody's ever asked for a jump that nobody has done.
         */
        void joins(BlockPos from, BlockPos to) {
            if (route.isEmpty() || route.contains(to) || !could(to)) return;
            BlockPos last = route.getLast();
            if (last.equals(from) ? !Perches.hops(level, last, to) : !Perches.hops(level, last, to) || !Perches.jumps(level, last, to, Perches.MOST)) {
                if (last.equals(from) || route.contains(from) || !could(from) || route.size() + 1 >= LONGEST || !Perches.hops(level, last, from) || !Perches.jumps(level, last, from, Perches.MOST)) return;
                route.add(from.immutable());
            }
            route.add(to.immutable());
            saves(kid.goat());
        }

        private boolean could(BlockPos at) {
            return route.size() < LONGEST && Perches.within(at, middle, within()) && Perches.perch(level, at, lead());
        }

        /** The widest gap in the route. */
        private double widest() {
            double most = 0;
            for (int k = 1; k < route.size(); k++) most = Math.max(most, HopKind.gap(route.get(k - 1), route.get(k)));
            return most;
        }

        private void saves(GoatRecord g) {
            if (g.fixed()) return;
            if (kept) {
                g.route.clear();
                g.route.addAll(route);
            }
            Fold.of(level.getServer()).setDirty();
        }

        // ---- What its owner does ----

        void jumps() {
            leapt = true;
            carried = through = false;
            tookOff = stood;
            quiet = 0;
            if (phase == Phase.OFFERS && kid.distanceTo(p) <= YES) accepts();
        }

        /** Something else than their legs has them. */
        void carries() {
            leapt = false;
            carried = true;
        }

        void accepts() {
            next.clear();
            leads(true, false);
        }

        void lands(BlockPos at) {
            boolean jumped = leapt, other = carried;
            leapt = carried = false;
            BlockPos from = jumped ? tookOff : stood;
            stood = at;
            if (phase == Phase.FOLLOWS) follows(at, jumped);
            else if (phase == Phase.WATCHES && !at.equals(from) && led.size() < LED && (other || jumped && !Perches.hops(level, from, at))) {
                // Further than it could ever hop, or nothing it could copy at all.
                if (!next.isEmpty() || kid.busy()) return;
                next.add(() -> {
                    kid.face(p);
                    return true;
                });
                acts(Habits.pose("TILT", Kid.Act.SHAKE_HEAD));
                acts(Kid.Act.WATCH);
            } else if (phase == Phase.WATCHES && jumped && !at.equals(from) && led.size() < LED) {
                led.add(new Led(from, at, HopKind.of(from, at, led.isEmpty() ? null : HopKind.way(led.getLast().from, led.getLast().to))));
                likes(at);
                quiet = 0;
            }
        }

        void likes(BlockPos at) {
            liked.remove(at);
            liked.add(at.immutable());
            while (liked.size() > LONGEST) liked.remove(liked.iterator().next());
        }

        /** They jumped at the place where there's nothing. */
        private boolean fooled(BlockPos at, boolean jumped) {
            return wrong != null && jumped && (run.next >= run.route.size() || !at.equals(run.route.get(run.next))) && (through || at.getX() == wrong.getX() && at.getZ() == wrong.getZ() && at.getY() <= wrong.getY());
        }

        private void follows(BlockPos at, boolean jumped) {
            switch (fooled(at, jumped) ? Run.Step.MISS : run.stands(at, jumped, Perches.raised(level, at))) {
                case NEXT -> quiet = 0;
                case MISS -> {
                    // The same again, from the start.
                    leads(true, false);
                    BooleanSupplier laughs = () -> {
                        kid.face(p);
                        kid.play(Kid.Act.LAUGH);
                        return true;
                    };
                    next.addFirst(laughs);
                }
                case DONE -> {
                    GoatRecord g = kid.goat();
                    if (elder) {
                        if (run.clean) after = () -> Trials.examined(p, kid);
                        enough();
                        return;
                    }
                    if (old) {
                        if (run.clean && run.route.size() >= g.best) {
                            over = true;
                            if (Elders.is(g)) OldGoat.beaten(Fold.of(level.getServer()), g, kid, p);
                            else after = () -> Trials.followed(p, kid);
                            return;
                        }
                        // It wants to see it done without a foot on the ground.
                        leads(true, false);
                        next.addFirst(() -> {
                            kid.face(p);
                            kid.play(Kid.Act.SHAKE_HEAD);
                            return true;
                        });
                        return;
                    }
                    if (stranger) {
                        if (run.clean && !g.owner.equals(p.getUUID())) Beads.gives(p, kid);
                        enough();
                        return;
                    }
                    fresh = route.size();
                    mended.clear();
                    if (run.clean) {
                        reach = Perches.reach(route);
                        proven = Math.max(proven, widest());
                    }
                    if (kept) notches(g, run);
                    // Its horns come in at the end of a clean run, once it's grown and has forty hops to go by. They're longer with its record, too.
                    if (kept && run.clean && g.setsHorns()) g.setHorns();
                    kid.refresh();
                    saves(g);
                    embers.clear();
                    led.clear();
                    next.clear();
                    phase(Phase.WATCHES);
                    acts(Kid.Act.EAGER, GLAD);
                    invites();
                    steps();
                    acts(Kid.Act.WATCH);
                }
                default -> {}
            }
        }

        /** It has led all it's going to. */
        private void enough() {
            embers.clear();
            next.clear();
            phase(Phase.ENDS);
            acts(Kid.Act.EAGER, GLAD);
            acts(Kid.Act.PROUD);
        }

        // ---- Every tick ----

        void tick() {
            GoatRecord g = kid.isRemoved() ? null : kid.goat();
            if (g == null || p.hasDisconnected() || !p.isAlive() || p.isSpectator() || p.level() != level || kid.level() != level || Math.hypot(p.getX() - middle.getX() - 0.5, p.getZ() - middle.getZ() - 0.5) > LEAVES || kid.heldBy() != this) {
                over = true;
                return;
            }
            if (stranger && kid.owner() != p && rests(kid.owner())) {
                over = leaves = true;
                return;
            }
            since++;
            quiet++;
            // Flying or riding isn't jumping.
            boolean borne = p.getAbilities().flying || p.isFallFlying() || p.isPassenger();
            if (borne) carries();
            still = p.position().distanceToSqr(moved) > 1.0E-4 ? 0 : still + 1;
            moved = p.position();
            if (leapt && wrong != null && p.getBlockX() == wrong.getX() && p.getBlockZ() == wrong.getZ() && p.getY() > wrong.getY() + 0.2 && p.getY() < wrong.getY() + 2.6) through = true;
            BlockPos on = p.onGround() && !borne ? support(p) : null;
            if (on != null && (leapt || !on.equals(stood))) lands(on);
            else if (on != null) carried = false;
            if (level.getGameTime() % 5 == 0 && g.lead >= 0 && g.worn.get(Mark.Place.values()[g.lead]) == Mark.BURNED)
                for (BlockPos e : embers) if (Hop.top(level, e) instanceof Vec3 at) level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y + 0.05, at.z, 1 + stage(), 0.18, 0.02, 0.18, 0);
            if (phase == Phase.FOLLOWS && since % SHINES == 1) shines();
            if (kid.busy() || !kid.onGround() || rests > 0 && --rests > 0) return;
            if (!next.isEmpty() && lead() == Mark.SCULKED && still < STILL && !p.isCrouching()) {
                // It has heard something. It won't stir until that stops.
                if (kid.playing() == Kid.Act.IDLE) {
                    kid.face(p);
                    kid.play(Kid.Act.WATCH);
                }
                return;
            }
            if (!next.isEmpty()) {
                if (!next.poll().getAsBoolean()) over = true;
                return;
            }
            switch (phase) {
                case OFFERS -> over = since > ANSWER;
                case LEADS -> {
                    if (route.size() < 2) {
                        over = true;
                        return;
                    }
                    run = new Run(route, closes);
                    phase(Phase.FOLLOWS);
                    // Whoever's standing on the first perch already is on the first perch.
                    if (p.onGround() && stood.equals(route.getFirst())) run.stands(stood, false, true);
                    sees();
                    kid.play(Kid.Act.WATCH);
                }
                case FOLLOWS -> {
                    if (level.getGameTime() % 10 == 0 && mends()) {
                        leads(true, false);
                        return;
                    }
                    // Out of the way before they come to where it is. One that can't stir for their steps goes at once.
                    if (aside || lead() != Mark.SCULKED && run.next < run.route.size() - 1 && !run.route.get(Math.min(run.next, run.route.size() - 1)).equals(kid.standing())) return;
                    aside = true;
                    steps();
                    next.add(() -> {
                        sees();
                        kid.play(Kid.Act.WATCH);
                        return true;
                    });
                }
                case WATCHES -> {
                    if (level.getGameTime() % 10 == 0) kid.face(p);
                    if (led.size() >= LED && !leapt || !led.isEmpty() && Math.min(quiet, still) > NEXT && !leapt) copies();
                }
                case COPIES -> leads(false, true);
                case ENDS -> over = true;
            }
        }

        /** Whether its owner has stood still near it for as long as brings a goat to them. */
        private boolean rests(@Nullable ServerPlayer owner) {
            if (owner == null || owner.level() != level || !owner.isAlive() || owner.isSpectator() || owner.distanceTo(kid) > Views.CAMP_COMES) {
                resting = 0;
                return false;
            }
            if (!owner.onGround() || owner.position().distanceToSqr(rested) > 0.01) resting = 0;
            rested = owner.position();
            return ++resting > Views.RESTS;
        }
    }

    // ---- Every game there is ----

    private static final Map<UUID, Game> GAMES = new HashMap<>();
    /** How long each goat's owner has been about since it last asked. */
    private static final Map<UUID, Integer> ABOUT = new HashMap<>();
    /** Goats that have asked at least once since the server started. */
    private static final Set<UUID> ASKED = new HashSet<>();
    /** Goats that have just been petted. */
    private static final Set<UUID> PETTED = new HashSet<>();
    /** Goats met below, and who has just petted them, that isn't their owner. */
    private static final Map<UUID, UUID> STROKED = new HashMap<>();

    static void clear() {
        GAMES.clear();
        ABOUT.clear();
        ASKED.clear();
        PETTED.clear();
        STROKED.clear();
    }

    /** The block somebody's standing on. */
    static BlockPos support(ServerPlayer p) {
        return p.mainSupportingBlockPos.orElseGet(p::getOnPos).immutable();
    }

    static @Nullable Game game(Kid kid) {
        return kid.of() == null ? null : GAMES.get(kid.of());
    }

    static @Nullable Game game(ServerPlayer p) {
        return GAMES.values().stream().filter(g -> g.p == p).findFirst().orElse(null);
    }

    /** It leads now, or first asks. Only for its owner at home, and for anybody below. */
    static @Nullable Game starts(ServerPlayer p, Kid kid, boolean asks) {
        GoatRecord g = kid.goat();
        if (GoatHabits.dozes(kid)) ((GoatHabits.Routine) kid.heldBy()).ends();
        if (g == null || !(g.old ? OldGoat.leads(p, kid) : g.owner.equals(p.getUUID()) || below(kid)) || kid.heldBy() != null || game(p) != null || Attempt.of(p) != null || Lick.body(Fold.of(p.level().getServer()), g.id) != kid || loose(p, g)) return null;
        Game game = new Game(kid, p, Phase.OFFERS);
        GAMES.put(g.id, game);
        ABOUT.put(g.id, 0);
        kid.hold(game);
        // The Warden's mark plays without a sound.
        if (game.lead() == Mark.SCULKED) kid.setSilent(true);
        if (asks) game.offers();
        else game.leads(true, false);
        return game;
    }

    /** It lives in the Abyss, and is there now for whoever comes by. */
    static boolean below(Kid kid) {
        GoatRecord g = kid.goat();
        return g != null && !g.old && !g.home() && Lick.body(Fold.of(((ServerLevel) kid.level()).getServer()), g.id) == kid;
    }

    /** Its knot's undone, and it's thinking of nothing else. */
    private static boolean loose(ServerPlayer p, GoatRecord g) {
        return Fold.of(p.level().getServer()).views.knots.isLoose(g.id);
    }

    /** Its owner used it while it was asking. */
    static boolean accepted(ServerPlayer p, Kid kid) {
        Game g = game(kid);
        if (g == null || g.p != p || g.phase != Phase.OFFERS) return false;
        g.accepts();
        return true;
    }

    /** Petted, it asks as soon as it's done being glad. */
    static void petted(Kid kid) {
        PETTED.add(kid.of());
    }

    /** Petted by somebody else, below. */
    static void stroked(ServerPlayer p, Kid kid) {
        if (below(kid)) STROKED.put(kid.of(), p.getUUID());
    }

    /** It goes back to its own business. */
    static boolean stops(Kid kid) {
        Game g = kid.of() == null ? null : GAMES.remove(kid.of());
        if (g == null) return false;
        g.over = true;
        ends(g);
        return true;
    }

    private static void ends(Game g) {
        g.kid.release(g);
        g.kid.setSilent(false);
        if (g.leaves && !g.kid.isRemoved()) g.kid.idle.arrives();
        if (!g.kid.isRemoved() && (g.kid.playing() == Kid.Act.WATCH || g.kid.playing() == Kid.Act.INVITE)) g.kid.play(Kid.Act.IDLE);
        if (g.after != null && !g.kid.isRemoved() && !g.p.hasDisconnected()) g.after.run();
    }

    static void jumped(ServerPlayer p) {
        Game g = game(p);
        if (g != null) g.jumps();
    }

    static void placed(ServerPlayer p, BlockPos at) {
        Game g = game(p);
        if (g != null) g.likes(at);
    }

    static void tick(MinecraftServer server) {
        for (Game g : List.copyOf(GAMES.values())) {
            g.tick();
            if (!g.over) continue;
            GAMES.remove(g.kid.of(), g);
            ends(g);
        }
    }

    /** Near enough to be asked: anywhere in the fold, if that's where it is. */
    private static boolean about(ServerPlayer p, Kid kid, GoatRecord g) {
        return g.home() && g.post != null ? Perches.within(p.blockPosition(), g.post.pos(), FOLD) : kid.distanceTo(p) <= ASKS;
    }

    /** However they come down after this, it wasn't by jumping. */
    static void pearls(ServerPlayer p) {
        Game g = game(p);
        if (g != null) g.carries();
    }

    /** Every so many ticks: an owner who's been about for a while is asked. */
    static void offers(ServerPlayer p, int ticks) {
        if (!p.isAlive() || p.isSpectator() || game(p) != null || Attempt.of(p) != null) return;
        List<Kid> all = Lick.bodies(p);
        if (OldGoat.body(p) instanceof Kid o) all.add(o);
        for (Kid kid : p.level().getEntitiesOfClass(Kid.class, p.getBoundingBox().inflate(FOLD), k -> p.getUUID().equals(STROKED.get(k.of())))) {
            if (kid.busy() || kid.heldBy() != null || !p.onGround()) continue;
            STROKED.remove(kid.of());
            if (starts(p, kid, true) != null) return;
        }
        for (Kid kid : all) {
            GoatRecord g = kid.goat();
            if (g.waits != null || loose(p, g) || kid.level() != p.level() || !about(p, kid, g)) continue;
            boolean petted = PETTED.contains(g.id);
            // One with the bell on leaves the asking to the young ones.
            if (g.fixed() && !petted) continue;
            int about = ABOUT.merge(g.id, ticks, (a, b) -> Math.min(BETWEEN * 2, a + b));
            if (!petted && about < (ASKED.contains(g.id) ? BETWEEN : FIRST) || !p.onGround() || kid.busy() || kid.heldBy() != null && !GoatHabits.dozes(kid) || Lick.could(p, kid) || !petted && kid.getRandom().nextInt(8) != 0) continue;
            ASKED.add(g.id);
            PETTED.remove(g.id);
            if (starts(p, kid, true) != null) return;
        }
    }
}
