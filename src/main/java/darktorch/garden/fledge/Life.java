package darktorch.garden.fledge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * What birds do at home by themselves while their owner is about (spec 6 and 8.2): fly rounds, sit where they like, step along their perch, see to their
 * feathers alone or in twos, bob at an empty hand, and show the chicks what they know; and chicks hop about, go after a flier, and try what they were shown.
 * One or two things go on at a time. None of it waits for anybody, any of it can be left for whoever calls, and nothing comes of leaving it.
 */
final class Life {
    private Life() {}

    /** Off only while something else is being tested. */
    static boolean on = true;

    /** Seconds between one bird's going somewhere and the next one's: at least, and up to so many more. */
    private static final int ROUNDS = 20, ROUNDS_MORE = 20;
    /** The same for bobbing, and how long before chicks are shown something. */
    private static final int BOBS = 6, BOBS_MORE = 6, LESSON = 6;
    /** Seconds until something small goes on: when nothing does, and when something does already. No more than so many at once. */
    private static final int QUIET = 1, QUIET_MORE = 3, BUSY = 3, BUSY_MORE = 4, AT_ONCE = 2;
    /** Of all the times a bird goes somewhere, one in so many is only a round. */
    private static final int ONLY_ROUND = 3;
    /** An owner who has moved less than this in a second is standing (blocks). */
    private static final double STANDS = 0.3;

    /** The small things, and how likely each is. */
    private enum Whim {
        SHUFFLE(3), STRETCH(2), PREEN(2), TWO_PREEN(3), GOES_AFTER(4), TRIES(3), WANDERS(3), GLARES(1);

        final int likely;

        Whim(int likely) {
            this.likely = likely;
        }
    }

    /** Once a second, for an owner who is at home. */
    static void second(ServerPlayer p, Loft loft) {
        if (loft.home == null || !loft.near(p.level(), p.position()) || p.level().dimension() != loft.home.dimension()) return;
        ServerLevel level = p.level();
        RandomSource random = level.getRandom();
        boolean stands = loft.stood != null && loft.stood.distanceTo(p.position()) < STANDS;
        loft.stood = p.position();
        List<FledgeBird> all = Lofts.bodies(p.getUUID());
        // An egg waits for room: the one that has been here longest looks for a way to make some.
        FledgeBird oldest = waiting(loft) ? all.stream().filter(b -> b.stage() == Stage.FLIER).min(Comparator.comparingInt(b -> order(loft, b))).orElse(null) : null;
        for (FledgeBird b : all) b.looksOut(b == oldest);
        for (FledgeBird b : all) if (!likes(level, loft, b)) b.spotAt(null);
        FledgeBird hatches = all.stream().filter(b -> b.act() == Act.HATCH).findFirst().orElse(null);
        // Everybody turns to see it, and nobody begins anything.
        for (FledgeBird b : all) if (b != hatches) b.watch(hatches != null && b.distanceTo(hatches) < WATCHES ? hatches : null);
        if (!on || hatches != null || Play.of(p.getUUID()) != null || all.stream().anyMatch(FledgeBird::arriving)) return;
        List<FledgeBird> idle = all.stream().filter(b -> b.idle() && b != oldest && b.act() != Act.SLEEP).toList();
        List<FledgeBird> fliers = idle.stream().filter(b -> b.stage() == Stage.FLIER && b.act().resting()).sorted(Comparator.comparingDouble(b -> b.distanceToSqr(p))).toList();
        List<FledgeBird> chicks = idle.stream().filter(b -> b.stage() == Stage.CHICK).toList();
        long busy = all.stream().filter(b -> !b.idle()).count();
        if (busy >= AT_ONCE) return;
        // One in the air at a time.
        boolean air = all.stream().anyMatch(b -> b.act().flies());
        if (!air && !fliers.isEmpty() && ++loft.lessonIn >= LESSON && lesson(level, p.getUUID(), loft, fliers)) return;
        if (!air && !fliers.isEmpty() && --loft.roundIn <= 0) {
            loft.roundIn = ROUNDS + random.nextInt(ROUNDS_MORE);
            goes(level, loft, fliers.get(random.nextInt(fliers.size())), random.nextInt(ONLY_ROUND) == 0);
            return;
        }
        FledgeBird nearest = fliers.isEmpty() ? null : fliers.getFirst();
        if (nearest != null && stands && p.getMainHandItem().isEmpty() && !p.isSpectator() && nearest.act() == Act.SIT && nearest.distanceTo(p) <= Numbers.BOB_BLOCKS && --loft.bobIn <= 0) {
            loft.bobIn = BOBS + random.nextInt(BOBS_MORE);
            nearest.bob();
            return;
        }
        if (--loft.whimIn > 0) return;
        loft.whimIn = busy == 0 ? QUIET + random.nextInt(QUIET_MORE) : BUSY + random.nextInt(BUSY_MORE);
        List<Whim> whims = new ArrayList<>();
        for (Whim w : Whim.values()) if (w.ordinal() != loft.lastWhim) whims.addAll(Collections.nCopies(w.likely, w));
        while (!whims.isEmpty()) {
            Whim w = whims.get(random.nextInt(whims.size()));
            if (does(w, level, loft, fliers, chicks, all, air, random)) {
                loft.lastWhim = w.ordinal();
                return;
            }
            whims.removeIf(o -> o == w);
        }
    }

    /** A hatching is watched from this near (blocks). */
    private static final double WATCHES = 24;

    private static boolean waiting(Loft loft) {
        return loft.places() >= Numbers.MAX_BODIES && loft.birds.stream().anyMatch(b -> b.stage == Stage.EGG && b.ready && b.nest != null);
    }

    private static int order(Loft loft, FledgeBird b) {
        Bird bird = loft.bird(b.bird);
        return bird == null ? Integer.MAX_VALUE : bird.order;
    }

    private static final int WAITS = 20;

    /** One of them does this, if any can. */
    private static boolean does(Whim w, ServerLevel level, Loft loft, List<FledgeBird> fliers, List<FledgeBird> chicks, List<FledgeBird> all, boolean air, RandomSource random) {
        // Not on the second, or everything would begin in step.
        int wait = 1 + random.nextInt(WAITS);
        List<FledgeBird> sitting = fliers.stream().filter(b -> b.act() == Act.SIT).toList();
        FledgeBird flier = any(sitting, random), chick = any(chicks, random);
        switch (w) {
            case SHUFFLE -> {
                if (flier == null) return false;
                flier.shuffles(wait, random.nextBoolean(), 20 + random.nextInt(40));
            }
            case STRETCH -> {
                if (flier == null) return false;
                flier.stretches(wait);
            }
            case PREEN -> {
                if (flier == null) return false;
                flier.preens(wait, PREENS + random.nextInt(40));
            }
            case TWO_PREEN -> {
                if (air || sitting.size() < 2) return false;
                List<FledgeBird> two = new ArrayList<>(sitting);
                Collections.shuffle(two, new java.util.Random(random.nextLong()));
                return pair(level, loft, two.get(0), two.get(1), wait, random);
            }
            case GOES_AFTER -> {
                // To under where a flier sits, or is bound for.
                FledgeBird after = any(all.stream().filter(b -> b.stage() == Stage.FLIER && b.act() != Act.ON_FIST).toList(), random);
                if (chick == null || after == null) return false;
                Loft.Seat under = place(level, loft, chick, after.seatAt(), 0.6, 1.8, random);
                if (under == null) return false;
                Vec3 way = after.seatAt().subtract(under.at());
                return chick.hopsOver(wait, new Loft.Seat(under.at(), yaw(way)), after);
            }
            case TRIES -> {
                Bird bird = chick == null ? null : loft.bird(chick.bird);
                if (bird == null || bird.learned.isEmpty()) return false;
                chick.practises(wait, bird.learned.get(random.nextInt(bird.learned.size())), random.nextInt(3) == 0);
            }
            case WANDERS -> {
                if (chick == null) return false;
                Loft.Seat to = random.nextInt(3) == 0 ? hay(level, loft, chick) : null;
                if (to == null) to = place(level, loft, chick, loft.middle(), 1.4, ROAMS, random);
                return to != null && chick.hopsOver(wait, to, null);
            }
            case GLARES -> {
                FledgeBird shard = any(chicks.stream().filter(b -> b.crown() == Crown.SHARD).toList(), random);
                if (shard == null) return false;
                shard.glares(wait);
            }
        }
        return true;
    }

    private static final int PREENS = 60;
    /** Two that see to each other sit this far apart, and turned this far in from side by side (degrees). */
    private static final double BESIDE = 1.55;
    private static final float TURNED_IN = 62;
    /** A chick goes no further from home than this by itself (blocks). */
    private static final double ROAMS = 5;

    private static @Nullable FledgeBird any(List<FledgeBird> of, RandomSource random) {
        return of.isEmpty() ? null : of.get(random.nextInt(of.size()));
    }

    private static float yaw(Vec3 way) {
        return (float) Math.toDegrees(Math.atan2(-way.x, way.z));
    }

    /** One comes down on the ground by the nest, another beside it, and they see to each other's feathers. The second sets off when the first is down. */
    static boolean pair(ServerLevel level, Loft loft, FledgeBird one, FledgeBird two, int wait, RandomSource random) {
        for (int i = 0; i < 6; i++) {
            Loft.Seat first = place(level, loft, one, loft.middle(), 1.6, 3.5, random);
            if (first == null) return false;
            Vec3 out = first.at().subtract(loft.middle()).multiply(1, 0, 1).normalize(), along = new Vec3(out.z, 0, -out.x);
            Vec3 beside = Hops.stand(level, first.at().x + along.x * BESIDE, first.at().y, first.at().z + along.z * BESIDE);
            if (beside == null || Math.abs(beside.y - first.at().y) > 0.1 || !clear(loft, two, beside, one)) continue;
            // They face out from the nest, and in toward each other.
            float facing = yaw(out);
            int down = one.visits(wait, new Loft.Seat(first.at(), facing - TURNED_IN), PREENS * 2 + 90, two);
            two.visits(down, new Loft.Seat(beside, facing + TURNED_IN), PREENS + 20, one);
            return true;
        }
        return false;
    }

    /** Whether there's nobody at a place, and it's nobody's own. */
    private static boolean clear(Loft loft, FledgeBird bird, Vec3 at, @Nullable FledgeBird but) {
        for (FledgeBird b : Lofts.bodies(bird.owner)) if (b != bird && b != but && (b.position().distanceTo(at) < Hops.APART || b.seatAt().distanceTo(at) < Hops.APART)) return false;
        for (GlobalPos n : loft.nests) if (n.pos().equals(BlockPos.containing(at))) return false;
        return !loft.inFront(bird.level(), at);
    }

    /** Somewhere to stand on the ground, so far from a place, or null. */
    private static Loft.@Nullable Seat place(ServerLevel level, Loft loft, FledgeBird bird, Vec3 round, double least, double most, RandomSource random) {
        for (int i = 0; i < 12; i++) {
            double angle = random.nextDouble() * Mth.TWO_PI, far = Mth.lerp(random.nextDouble(), least, most);
            Vec3 at = Hops.stand(level, round.x + Math.cos(angle) * far, round.y, round.z + Math.sin(angle) * far);
            if (at != null && Math.abs(at.y - loft.middle().y) <= LEVEL && clear(loft, bird, at, null)) return new Loft.Seat(at, random.nextInt(8) * FledgeBird.HOP_TURN);
        }
        return null;
    }

    /** Chicks keep near enough level with the nest (blocks). */
    private static final double LEVEL = 2.1;

    /** The top of a hay bale that a chick can get up on, or null. */
    private static Loft.@Nullable Seat hay(ServerLevel level, Loft loft, FledgeBird chick) {
        BlockPos home = loft.home.pos();
        int r = (int) ROAMS + 1;
        for (BlockPos at : BlockPos.betweenClosed(home.offset(-r, -1, -r), home.offset(r, 1, r))) {
            if (!level.isLoaded(at) || !level.getBlockState(at).is(Blocks.HAY_BLOCK)) continue;
            Vec3 top = Hops.stand(level, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5);
            if (top != null && top.y == at.getY() + 1 && clear(loft, chick, top, null)) return new Loft.Seat(top, yaw(loft.middle().subtract(top)));
        }
        return null;
    }

    // ---- Where they like to be ----

    /** Off to a spot its down likes, or only once round and home. */
    static void goes(ServerLevel level, Loft loft, FledgeBird b, boolean onlyRound) {
        if (!onlyRound && b.spot() == null) b.spotAt(level.isBrightOutside() ? Spots.of(level, loft, b) : null);
        b.round(loft);
    }

    /** Whether it may stay where it is. For a flier it's day, and what it likes is still there; for a chick there's ground under it, and it isn't where another belongs. */
    private static boolean likes(ServerLevel level, Loft loft, FledgeBird b) {
        if (b.spot() == null) return true;
        if (b.stage() == Stage.FLIER) return level.isBrightOutside() && Spots.still(level, loft, b);
        Vec3 at = b.spot().at(), on = Hops.stand(level, at.x, at.y, at.z);
        if (on == null || Math.abs(on.y - at.y) > 0.1) return false;
        for (FledgeBird o : Lofts.bodies(b.owner)) if (o != b && o.seatAt().distanceTo(at) < Hops.APART) return false;
        return true;
    }

    // ---- Showing the chicks ----

    /** A flier that knows something a chick doesn't does it at its own perch. False if there's nothing to show anybody. */
    static boolean lesson(ServerLevel level, UUID owner, Loft loft, List<FledgeBird> fliers) {
        for (FledgeBird b : fliers) {
            Bird bird = loft.bird(b.bird);
            if (bird == null) continue;
            for (Manoeuvre m : bird.learned) {
                if (watching(owner, loft, m).isEmpty()) continue;
                loft.lessonIn = 0;
                b.show(loft, m, () -> copied(owner, loft, m));
                return true;
            }
        }
        return false;
    }

    /** The chicks at rest that don't know this one. */
    private static List<FledgeBird> watching(UUID owner, Loft loft, Manoeuvre m) {
        List<FledgeBird> out = new ArrayList<>();
        for (FledgeBird b : Lofts.bodies(owner)) {
            Bird bird = loft.bird(b.bird);
            if (bird != null && bird.stage == Stage.CHICK && !bird.hatching() && b.free() && !bird.knows(m)) out.add(b);
        }
        return out;
    }

    /** Every chick that saw it knows it from now on, and tries it: badly, and then well. */
    static void copied(UUID owner, Loft loft, Manoeuvre m) {
        for (FledgeBird b : watching(owner, loft, m)) {
            loft.bird(b.bird).learn(m);
            b.copy(m);
        }
    }

    /** Whoever let one go comes home, and it brings something new: every chick knows it now, though those that grow up today do so in the same moment. */
    static void brought(Loft loft, Manoeuvre m) {
        for (Bird b : loft.birds) if (b.stage == Stage.CHICK && !b.hatching()) b.learn(m);
    }

    /** They try it once it has landed. */
    static void tried(UUID owner, Manoeuvre m) {
        for (FledgeBird b : Lofts.bodies(owner)) if (b.stage() == Stage.CHICK && b.free()) b.copy(m);
    }

    // ---- A chick and a fist ----

    /** How many tries fail before one lands, and how many have to land. */
    static final int FAILS = 2, LANDS = 3;

    /** Its owner holds a fist out low, and it tries to get up on it. The third that lands makes a flier of it. */
    static boolean hop(ServerPlayer p, FledgeBird body) {
        Lofts lofts = Lofts.of(p.level().getServer());
        Loft loft = lofts.get(p.getUUID());
        Bird bird = loft == null || body.bird == null ? null : loft.bird(body.bird);
        if (bird == null || bird.stage != Stage.CHICK || bird.hatching() || !body.free() || !p.isAlive() || !p.getMainHandItem().isEmpty()) return false;
        Play.makeWay(p);
        int tries = bird.hops++;
        boolean grows = bird.hops >= FAILS + LANDS;
        if (grows) bird.stage = Stage.FLIER;
        lofts.setDirty();
        body.hopTo(p, tries, grows);
        return true;
    }
}
