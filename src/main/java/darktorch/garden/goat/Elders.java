package darktorch.garden.goat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

/**
 * The old goats of the Abyss: one to a floor with camps, wearing that floor's mark, and nobody's. Each leads the same route at the same camp
 * for as long as the blocks are there, one perch longer than the floor above's. It's there to be beaten by anybody, as often as they like.
 */
final class Elders {
    private Elders() {}

    static final UUID NOBODY = new UUID(0, 0);
    /** Perches in the route of the highest of them, and ticks before it looks at a camp again that had too few. */
    static final int SHORTEST = OldGoat.FIRST + 1, AGAIN = 1200;
    /** Fewer than this isn't a route. Hod's only camp is a small room, with hardly more. */
    static final int LEAST = 4;

    /** Camps with nowhere to lead anybody, and when it may look again. */
    private static final Map<BlockPos, Long> BARE = new HashMap<>();

    /** How often it has looked at a camp that wasn't all there yet, and how often it does before it makes do. */
    private static final Map<BlockPos, Integer> WAITED = new HashMap<>();
    static final int WAITS = 20;

    static void clear() {
        WAITED.clear();
        BARE.clear();
    }

    static boolean is(GoatRecord g) {
        return g.old && g.owner.equals(NOBODY);
    }

    static UUID id(int floor) {
        return new UUID(0x6F6C645F676F6174L, floor);
    }

    static int length(Flourish f) {
        return SHORTEST + f.ordinal() - 1;
    }

    /** The one that lives on a floor, or null if nobody camps there. */
    static @Nullable GoatRecord of(Fold fold, int floor) {
        Flourish f = Flourish.of(floor);
        if (f == null || f.wears == null) return null;
        if (fold.get(id(floor)) instanceof GoatRecord g) return g;
        GoatRecord g = new GoatRecord(id(floor), NOBODY, "", "Old Goat", null, new int[3]);
        g.old = true;
        g.floor = floor;
        g.worn.put(f.wears.place, f.wears);
        g.lead = f.wears.place.ordinal();
        fold.add(g);
        return g;
    }

    /** Finds its route round a camp. False if there aren't perches enough there. */
    static boolean lays(Fold fold, GoatRecord g, ServerLevel level, BlockPos lamp) {
        long now = level.getGameTime();
        if (BARE.getOrDefault(lamp, 0L) > now) return false;
        // It can't tell yet what there is while the land round it is still coming, but nor does it wait for ever.
        for (int x = -Follow.FOLD; x <= Follow.FOLD; x += Follow.FOLD) for (int z = -Follow.FOLD; z <= Follow.FOLD; z += Follow.FOLD) if (!level.isPositionEntityTicking(lamp.offset(x, 0, z)) && WAITED.merge(lamp.immutable(), 1, Integer::sum) <= WAITS) return false;
        WAITED.remove(lamp);
        // Thought of in the same order every time, so that it's the same one.
        List<BlockPos> route = null;
        for (int n = length(Flourish.of(g.floor)); route == null && n >= LEAST; n--) route = OldGoat.route(level, lamp, n, RandomSource.create(lamp.asLong() * 31 + g.floor));
        if (route == null) {
            BARE.put(lamp.immutable(), now + AGAIN);
            return false;
        }
        g.route.clear();
        g.route.addAll(route);
        g.best = route.size();
        fold.setDirty();
        return true;
    }

    /** The one at the camp that somebody's at, or null. */
    static @Nullable Kid body(ServerPlayer p) {
        int floor = Floors.at(p.level(), p.position());
        return Floors.CAMPED.contains(floor) && Lick.body(Fold.of(p.level().getServer()), id(floor)) instanceof Kid kid && kid.level() == p.level() && kid.distanceTo(p) <= Views.CAMP_GOES ? kid : null;
    }

    /** Somebody's goat and the old one are at the same camp. It'll come home with a bead of bone, once for each of them. */
    static void meets(Fold fold, Kid kid, Kid elder) {
        GoatRecord g = kid.goat(), old = elder.goat();
        if (g == null || old == null || g.old || g.fixed() || !g.meets(old.floor)) return;
        fold.setDirty();
        for (Kid k : List.of(kid, elder)) {
            if (k.busy() || k.heldBy() != null || k.idle.going()) continue;
            k.face(k == kid ? elder : kid);
            k.play(Kid.Act.GREET);
        }
    }
}
