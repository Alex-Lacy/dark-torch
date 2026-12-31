package darktorch.garden.fledge;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

/** What birds do at home by themselves while their owner is about (spec 6 and 8.2): fly rounds, sit where they like, bob at an empty hand, and show the chicks what they know. None of it waits for anybody, and nothing comes of leaving it. */
final class Life {
    private Life() {}

    /** Off only while something else is being tested. */
    static boolean on = true;

    /** Seconds between one bird's going somewhere and the next one's: at least, and up to so many more. */
    private static final int ROUNDS = 20, ROUNDS_MORE = 20;
    /** The same for bobbing, and how long before chicks are shown something. */
    private static final int BOBS = 3, BOBS_MORE = 4, LESSON = 6;
    /** Of all the times a bird goes somewhere, one in so many is only a round. */
    private static final int ONLY_ROUND = 3;
    /** An owner who has moved less than this in a second is standing (blocks). */
    private static final double STANDS = 0.3;

    /** Once a second, for an owner who is at home. */
    static void second(ServerPlayer p, Loft loft) {
        if (!on || loft.home == null || !loft.near(p.level(), p.position()) || p.level().dimension() != loft.home.dimension()) return;
        ServerLevel level = p.level();
        RandomSource random = level.getRandom();
        boolean stands = loft.stood != null && loft.stood.distanceTo(p.position()) < STANDS;
        loft.stood = p.position();
        List<FledgeBird> all = Lofts.bodies(p.getUUID());
        for (FledgeBird b : all) if (!likes(level, loft, b)) b.spotAt(null);
        // One in the air at a time.
        if (Play.of(p.getUUID()) != null || all.stream().anyMatch(b -> !b.idle())) return;
        List<FledgeBird> fliers = all.stream().filter(b -> b.stage() == Stage.FLIER && b.act().resting()).sorted(Comparator.comparingDouble(b -> b.distanceToSqr(p))).toList();
        if (fliers.isEmpty()) return;
        if (++loft.lessonIn >= LESSON && lesson(level, p.getUUID(), loft, fliers)) return;
        if (--loft.roundIn <= 0) {
            loft.roundIn = ROUNDS + random.nextInt(ROUNDS_MORE);
            FledgeBird b = fliers.get(random.nextInt(fliers.size()));
            if (b.act() != Act.SLEEP) goes(level, loft, b, random.nextInt(ONLY_ROUND) == 0);
            return;
        }
        FledgeBird nearest = fliers.getFirst();
        if (stands && p.getMainHandItem().isEmpty() && !p.isSpectator() && nearest.act() == Act.SIT && nearest.distanceTo(p) <= Numbers.BOB_BLOCKS && --loft.bobIn <= 0) {
            loft.bobIn = BOBS + random.nextInt(BOBS_MORE);
            nearest.bob();
        }
    }

    // ---- Where they like to be ----

    /** Off to a spot its down likes, or only once round and home. */
    static void goes(ServerLevel level, Loft loft, FledgeBird b, boolean onlyRound) {
        if (!onlyRound && b.spot() == null) b.spotAt(level.isBrightOutside() ? Spots.of(level, loft, b) : null);
        b.round(loft);
    }

    /** Whether it may stay where it is: it's day, and what it likes is still there. */
    private static boolean likes(ServerLevel level, Loft loft, FledgeBird b) {
        return b.spot() == null || level.isBrightOutside() && Spots.still(level, loft, b);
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
            if (bird != null && bird.stage == Stage.CHICK && !bird.hatching() && b.idle() && !bird.knows(m)) out.add(b);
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
        for (FledgeBird b : Lofts.bodies(owner)) if (b.stage() == Stage.CHICK && b.idle()) b.copy(m);
    }

    // ---- A chick and a fist ----

    /** How many tries fail before one lands, and how many have to land. */
    static final int FAILS = 2, LANDS = 3;

    /** Its owner holds a fist out low, and it tries to get up on it. The third that lands makes a flier of it. */
    static boolean hop(ServerPlayer p, FledgeBird body) {
        Lofts lofts = Lofts.of(p.level().getServer());
        Loft loft = lofts.get(p.getUUID());
        Bird bird = loft == null || body.bird == null ? null : loft.bird(body.bird);
        if (bird == null || bird.stage != Stage.CHICK || bird.hatching() || !body.idle() || !p.isAlive() || !p.getMainHandItem().isEmpty() || Play.onFist(p) != null) return false;
        int tries = bird.hops++;
        boolean grows = bird.hops >= FAILS + LANDS;
        if (grows) bird.stage = Stage.FLIER;
        lofts.setDirty();
        body.hopTo(p, tries, grows);
        return true;
    }
}
