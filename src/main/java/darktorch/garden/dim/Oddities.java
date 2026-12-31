package darktorch.garden.dim;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.minecraft.server.MinecraftServer;
import org.jspecify.annotations.Nullable;

/**
 * The four odd ones (the Dark Room spec, section 5.3): in every world each comes to a pair of dark lights and wants one
 * thing more, but which pair and which thing the world's seed decides. Only the server knows, and it tells no client:
 * a player finds the pair by trying, and the want by watching the outline act it out.
 */
final class Oddities {
    private Oddities() {}

    /** One odd one: the two families that draw it, and what it wants. */
    record Odd(Kind kind, Kind a, Kind b, Arrivals.Want want) {
        boolean drawnBy(Kind x, Kind y) {
            return a == x && b == y || a == y && b == x;
        }
    }

    static final List<Kind> KINDS = List.of(Kind.KNOT, Kind.BLOT, Kind.HUSH, Kind.STRAY);
    /** Mixed into the seed, so that knowing how a world was made isn't enough to look these up elsewhere. */
    private static final long OURS = 0x5D1A_7E0B_44C9_31F3L;
    private static final List<Arrivals.Want> WANTS = List.of(Arrivals.Want.SOUL_FLOOR, Arrivals.Want.HANGING, Arrivals.Want.HIGH, Arrivals.Want.WATER, Arrivals.Want.MUSHROOM, Arrivals.Want.DEEP, Arrivals.Want.LAVA);

    /** Every pair of the fifteen families that draws nobody else. */
    static List<Kind[]> pool() {
        List<Kind[]> out = new ArrayList<>();
        for (int a = 0; a <= Kind.COAL.ordinal(); a++)
            for (int b = a + 1; b <= Kind.COAL.ordinal(); b++)
                if (Arrivals.between(Kind.of(a), Kind.of(b)) == null) out.add(new Kind[] {Kind.of(a), Kind.of(b)});
        return out;
    }

    static List<Odd> pick(long seed) {
        SplittableRandom random = new SplittableRandom(seed ^ OURS);
        List<Kind[]> pool = pool();
        List<Odd> out = new ArrayList<>();
        for (Kind k : KINDS) {
            Kind[] pair = pool.remove(random.nextInt(pool.size()));
            Arrivals.Want want;
            // Only a lantern can hang.
            do want = WANTS.get(random.nextInt(WANTS.size()));
            while (want == Arrivals.Want.HANGING && pair[0] != Kind.HOOP && pair[1] != Kind.HOOP);
            out.add(new Odd(k, pair[0], pair[1], want));
        }
        return List.copyOf(out);
    }

    static List<Odd> of(MinecraftServer server) {
        Roost roost = Roost.of(server);
        if (roost.odd == null) roost.odd = pick(server.overworld().getSeed());
        return roost.odd;
    }

    static @Nullable Odd of(MinecraftServer server, Kind k) {
        if (!KINDS.contains(k)) return null;
        for (Odd o : of(server)) if (o.kind == k) return o;
        return null;
    }
}
