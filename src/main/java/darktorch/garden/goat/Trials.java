package darktorch.garden.goat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

/** Who tries what, and when (goat spec, R172 to R181, R200, R228). At home a trial comes of its owner having followed the same route clean, and below of the two having met. {@link Attempt} is the trying. */
final class Trials {
    private Trials() {}

    /** The hop that was too much for each goat last time. It's only for the page, and is forgotten when the world's closed. */
    private static final Map<UUID, HopKind> STOPPED = new HashMap<>();
    /** The goats of each player's that have had their one try since they went down. */
    private static final Map<UUID, Set<UUID>> TRIED = new HashMap<>();

    static void clear() {
        STOPPED.clear();
        TRIED.clear();
    }

    static @Nullable HopKind stopped(UUID goat) {
        return STOPPED.get(goat);
    }

    /** They've followed the old goat of their fold without a foot on the ground. It lets the nearest of their youngsters that hasn't passed yet have a try before it goes. */
    static void followed(ServerPlayer p, Kid leader) {
        GoatRecord old = leader.goat();
        if (old == null) return;
        Fold fold = Fold.of(p.level().getServer());
        Runnable goes = () -> {
            if (!leader.isRemoved() && leader.goat() == old && old.post != null) OldGoat.beaten(fold, old, leader, p);
        };
        for (Kid kid : young(p, leader)) {
            GoatRecord g = kid.goat();
            if (g.passed(0)) continue;
            if (tries(p, kid, leader, Trial.of(GoatRecord.HOME), () -> {
                // The fold's own bead of bone. The floors' come with passing them.
                if (fold.passes(g, 0)) g.beads.add(-1);
                kid.refresh();
            }, goes)) return;
        }
        goes.run();
    }

    /** They've followed one that has taken the bell. Its own kid has a try at that, until it has passed once. */
    static void examined(ServerPlayer p, Kid mother) {
        GoatRecord m = mother.goat();
        if (m == null) return;
        Fold fold = Fold.of(p.level().getServer());
        for (Kid kid : young(p, mother)) {
            GoatRecord g = kid.goat();
            if (!m.id.equals(g.family.mother) || g.family.patches.isEmpty() || g.family.patches.getLast().stitched()) continue;
            if (tries(p, kid, mother, Trial.of(m), () -> fold.stitches(g), () -> {})) return;
        }
    }

    /** Those of theirs at home that can still learn, the nearest first. */
    private static List<Kid> young(ServerPlayer p, Kid leader) {
        List<Kid> all = new ArrayList<>(Lick.bodies(p));
        all.removeIf(k -> k == leader || k.level() != p.level() || k.goat() == null || k.goat().fixed() || !k.goat().home());
        all.sort(Comparator.comparingDouble(k -> k.distanceToSqr(leader)));
        return all;
    }

    /** Every second: somebody at a camp whose goat has met them there. */
    static void pass(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (Floors.at(p.level(), p.position()) == Floors.NONE) {
                TRIED.remove(p.getUUID());
                continue;
            }
            if (Elders.body(p) instanceof Kid leader && p.onGround()) for (Kid kid : Lick.bodies(p)) if (below(p, kid, leader)) break;
        }
    }

    /** One of theirs has met them at an old goat's camp: once in a dive it follows that one. */
    static boolean below(ServerPlayer p, Kid kid, Kid leader) {
        GoatRecord g = kid.goat(), old = leader.goat();
        if (g == null || old == null || g.home() || g.fixed() || kid.level() != p.level() || kid.distanceTo(leader) > Follow.FOLD || g.passed(old.floor) || Trial.of(old.floor) == null || kid.busy() || leader.busy() || !once(p, g.id, true)) return false;
        Fold fold = Fold.of(p.level().getServer());
        if (tries(p, kid, leader, Trial.of(old.floor), () -> fold.passes(g, old.floor), () -> {})) return true;
        once(p, g.id, false);
        return false;
    }

    /** Takes a goat's one try in a dive, if it still has it, or gives it back. This is the only thing that knows. */
    private static boolean once(ServerPlayer p, UUID goat, boolean takes) {
        Set<UUID> all = TRIED.computeIfAbsent(p.getUUID(), k -> new HashSet<>());
        return takes ? all.add(goat) : all.remove(goat);
    }

    private static boolean tries(ServerPlayer p, Kid kid, Kid leader, Trial trial, Runnable passes, Runnable then) {
        UUID id = kid.of();
        return Attempt.starts(p, kid, leader, trial, o -> {
            switch (o.end()) {
                case PASSED -> {
                    STOPPED.remove(id);
                    passes.run();
                }
                case FAILED -> STOPPED.put(id, o.stopped());
                case GIVEN_BACK -> once(p, id, false);
            }
            then.run();
        }) != null;
    }
}
