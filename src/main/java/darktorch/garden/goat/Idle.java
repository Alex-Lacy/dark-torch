package darktorch.garden.goat;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What a goat does when nothing has hold of it: hops about its fold, rests, and looks at its owner. One with no post goes after its owner instead. */
final class Idle {
    /** Blocks: the fold, how near its owner it stops, how far behind it gives up hopping, and where it turns up again. */
    static final int FOLD = 12, CLOSE = 4, LOST = 28, BEHIND = 9;
    /** Ticks: how long it tries to reach its owner when it comes, and by when it's gone when it goes. */
    private static final int COMES_BY = 100, GONE_BY = 260, BOWS = 100, ROUND = 5;
    /** Blocks, and half seconds: how near its owner has to be to make it stand still by looking at it, and for how long that works. */
    private static final double NEAR = 4.5;
    private static final int STANDS = 20;
    /** One hop in so many is a trick, if it knows any. */
    private static final int FLOURISHES = 6;
    private final Kid kid;
    private int rest = 20, stuck, stood;
    /** Ticks since it set out to its owner, or on its way down, or -1. */
    private int arriving = -1, leaving = -1, lap;
    private boolean left;
    private Vec3 from = Vec3.ZERO;
    /** The perches of its route that it has still to run over, home again. */
    private final java.util.ArrayDeque<BlockPos> runs = new java.util.ArrayDeque<>();
    private int tries;
    /** A trick it has just seen, which it does as well as soon as it can. */
    private @Nullable Flourish seen;

    Idle(Kid kid) {
        this.kid = kid;
    }

    /** It has just come, and goes straight up to its owner. */
    void arrives() {
        arriving = 0;
        rest = 0;
    }

    /** It has been let go: once round its owner, and away. */
    void leaves(boolean round) {
        leaving = 0;
        lap = round ? 0 : ROUND;
        from = kid.position();
        runs.clear();
        arriving = -1;
        rest = 0;
        kid.hold(null);
        kid.play(Kid.Act.IDLE);
    }

    /** It's home, and has its own route to run once when it has said so. */
    void runs(java.util.List<BlockPos> route) {
        runs.clear();
        if (route.size() > 1) runs.addAll(route);
        tries = 0;
    }

    /** It has been shown a trick. */
    void copies(Flourish f, Kid by) {
        seen = f;
        rest = 24;
        kid.face(by);
    }

    /** On its way to or from its owner, or running its route because it's home again. Nothing else begins until that's over. */
    boolean going() {
        return arriving >= 0 || leaving >= 0 || !runs.isEmpty();
    }

    /** Out of sight, or as good as. */
    boolean left() {
        return left;
    }

    void step(ServerLevel level) {
        if (arriving >= 0) arriving++;
        if (leaving >= 0 && ++leaving > GONE_BY + (kid.old() ? BOWS : 0)) left = true;
        if (kid.busy() || --rest > 0) return;
        GoatRecord g = kid.goat();
        if (g == null) return;
        ServerPlayer owner = kid.owner();
        if (owner != null && (owner.level() != level || owner.isSpectator())) owner = null;
        // One that's nobody's minds whoever is here.
        if (Elders.is(g) && level.getNearestPlayer(kid, FOLD) instanceof ServerPlayer near) owner = near;
        if (seen != null && leaving < 0) {
            kid.flourishes(seen);
            seen = null;
            return;
        }
        if (leaving >= 0) goes(owner);
        else if (arriving >= 0) comes(owner);
        else if (Fold.of(level.getServer()).views.knots.isLoose(g.id)) loose(owner);
        else if (!runs.isEmpty() && g.home() && g.post != null) laps(level);
        else if (g.home() && g.waits != null) waits(level, owner);
        else if (g.home() && g.post == null) follows(level, owner);
        else about(level, owner);
    }

    private void comes(@Nullable ServerPlayer owner) {
        rest = 1;
        // Just put down, it hasn't found its feet yet.
        if (arriving < 20 && !kid.onGround()) return;
        if (owner == null || arriving > COMES_BY || kid.distanceTo(owner) < 3 || !nears(owner) && !kid.hopToBest(towards(owner.position(), 1.8), 8)) {
            arriving = -1;
            if (owner == null) return;
            kid.face(owner);
            kid.play(Kid.Act.GREET);
        }
    }

    /** By the shortest way there is, over a fence if need be. */
    private boolean nears(ServerPlayer owner) {
        var way = Perches.path(kid, Follow.support(owner));
        return way != null && way.size() > 1 && kid.hop(way.getFirst(), 0);
    }

    private void laps(ServerLevel level) {
        rest = 1;
        BlockPos to = runs.peek();
        if (kid.standing().equals(to)) {
            runs.poll();
            tries = 0;
            if (runs.isEmpty()) kid.play(Kid.Act.PROUD);
            return;
        }
        // One that's gone, or out of reach, is left out.
        var way = Perches.stands(level, to) && tries++ < 12 ? Perches.path(kid, to) : null;
        if (way != null && !way.isEmpty() && (kid.hop(way.getFirst(), 0) || kid.hopToBest(q -> q.distSqr(to), 4))) return;
        runs.poll();
        tries = 0;
    }

    /** Nearest to a place, but not nearer than this. */
    private static java.util.function.ToDoubleFunction<BlockPos> towards(Vec3 to, double least) {
        return p -> {
            double d = Vec3.atBottomCenterOf(p).add(0, 1, 0).distanceTo(to);
            return d < least ? 10 + d : d;
        };
    }

    /** Five hops round its owner, and then straight away from them. */
    private void goes(@Nullable ServerPlayer owner) {
        rest = 1;
        Vec3 middle = owner == null || lap >= ROUND && owner.position().distanceTo(from) > 32 ? from : owner.position(), out = kid.position().subtract(middle).multiply(1, 0, 1);
        if (out.lengthSqr() < 0.01) out = new Vec3(1, 0, 0);
        boolean round = lap++ < ROUND && owner != null;
        if (!round && out.length() > 18) {
            left = true;
            return;
        }
        Vec3 to = round ? middle.add(out.normalize().scale(2.6).yRot(1.25f)) : middle.add(out.normalize().scale(out.length() + 4));
        if (!kid.hop(BlockPos.containing(to.x, kid.getY() - 0.5, to.z), 0, round ? Hop.PLAIN : Hop.LONG) && !kid.hopToBest(p -> Vec3.atBottomCenterOf(p).add(0, 1, 0).distanceTo(to), 10)) rest = 5;
    }

    /** Its knot is undone: it dances, and tugs. */
    private void loose(@Nullable ServerPlayer owner) {
        if (owner != null) kid.face(owner);
        kid.play(kid.playing() == Kid.Act.EAGER ? Kid.Act.TUG : Kid.Act.EAGER);
        rest = 45;
    }

    private void waits(ServerLevel level, @Nullable ServerPlayer owner) {
        rest = 20;
        if (owner != null && kid.distanceTo(owner) < 24) kid.face(owner);
    }

    private void follows(ServerLevel level, @Nullable ServerPlayer owner) {
        rest = 5;
        if (owner == null) return;
        double far = kid.distanceTo(owner);
        if (far <= CLOSE) {
            stuck = 0;
            if (kid.getRandom().nextInt(4) == 0) kid.face(owner);
            if (kid.getRandom().nextInt(30) == 0) kid.play(Kid.Act.PROUD);
            return;
        }
        // Too far behind, or something's in the way: it turns up again where they aren't looking.
        if (far > LOST || stuck > 6) {
            Vec3 at = Views.unseen(level, owner, BEHIND);
            if (at != null) {
                kid.putAt(at);
                stuck = 0;
            }
            return;
        }
        Vec3 to = owner.position();
        double was = kid.position().distanceTo(to);
        boolean nearer = kid.hopToBest(towards(to, 2), 8);
        rest = 1;
        stuck = nearer && kid.standing() != null && Vec3.atBottomCenterOf(kid.standing()).distanceTo(to) < was - 0.5 ? 0 : stuck + 1;
        if (!nearer) rest = 10;
    }

    private void about(ServerLevel level, @Nullable ServerPlayer owner) {
        RandomSource r = kid.getRandom();
        BlockPos middle = Fold.of(level.getServer()).views.anchor(kid);
        if (middle == null) return;
        boolean near = owner != null && kid.distanceTo(owner) < 8;
        // Somebody who has come right up and is looking at it wants something of it. It stands still for them.
        boolean looked = owner != null && kid.distanceTo(owner) < NEAR && owner.getViewVector(1).dot(kid.getEyePosition().subtract(owner.getEyePosition()).normalize()) > 0.85;
        if (!looked) stood = 0;
        else if (stood++ < STANDS) {
            kid.face(owner);
            rest = 10;
            return;
        }
        int k = r.nextInt(12);
        if (k == 0 && near) {
            kid.face(owner);
            kid.play(Kid.Act.GREET);
        } else if (k == 1) kid.play(near ? Kid.Act.PROUD : Kid.Act.IDLE);
        else if (k == 2 && near) kid.face(owner);
        else {
            // Up onto things as often as not, or it would never leave the grass.
            boolean climbs = r.nextInt(2) == 0;
            double turn = r.nextDouble() * Math.PI * 2;
            // How it has practised is how far it goes, as well as how high.
            int style = kid.style();
            double want = switch (style) { case Hop.LONG -> 3; case Hop.TWIST, Hop.DROP -> 2; default -> 1; };
            Vec3 way = kid.position().add(Math.cos(turn) * want, 0, Math.sin(turn) * want);
            if (r.nextInt(FLOURISHES) == 0) kid.flourishes();
            kid.hopToBest(p -> {
                double out = Math.sqrt(p.distSqr(middle));
                return Vec3.atBottomCenterOf(p).subtract(way).horizontalDistance() - (climbs && style != Hop.DROP ? Math.min(3, p.getY() - middle.getY()) * 1.5 : style == Hop.DROP ? (kid.getY() - p.getY()) * 1.5 : 0) + (out > FOLD ? out * 10 : 0);
            }, 6, style);
            // Two or three together, and then a rest.
            rest = r.nextInt(3) == 0 ? 40 + r.nextInt(80) : 2;
            return;
        }
        rest = 40 + r.nextInt(60);
    }
}
