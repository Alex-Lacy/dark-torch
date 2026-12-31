package darktorch.garden.goat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

/** The plain page: what can and cannot happen to a goat, and what is waiting to be licked off (goat concept, section 12). */
final class Page {
    private Page() {}

    static void opens(ServerPlayer p) {
        opens(p, true);
    }

    /** From somebody else's goat or post it's only what it says, and the switches. */
    static void opens(ServerPlayer p, boolean own) {
        GoatNet.send(p, page(p, own));
    }

    static GoatNet.OpenPage page(ServerPlayer p, boolean own) {
        return own ? new GoatNet.OpenPage(waiting(p), goats(p)) : new GoatNet.OpenPage(List.of(), List.of());
    }

    /** Their own goats: each one's record, and how many of its last forty hops were of each kind. */
    static List<GoatNet.Hops> goats(ServerPlayer p) {
        return Fold.of(p.level().getServer()).of(p.getUUID()).stream().map(g -> new GoatNet.Hops(g.name, g.best, Arrays.stream(HopKind.values()).skip(1).map(k -> Collections.frequency(g.practised, k.ordinal())).toList())).toList();
    }

    static List<Integer> waiting(ServerPlayer p) {
        return Kept.marks(p).stream().map(Mark::ordinal).toList();
    }
}
