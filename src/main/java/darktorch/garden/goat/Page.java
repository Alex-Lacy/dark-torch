package darktorch.garden.goat;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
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
        return own ? new GoatNet.OpenPage(waiting(p), goats(p), false) : new GoatNet.OpenPage(List.of(), List.of(), false);
    }

    /** Straight to the pictures of their goats, to pick which of those with the bell on stand: when a fourth is to have it, one of the three has to go in first. */
    static void picks(ServerPlayer p) {
        GoatNet.send(p, new GoatNet.OpenPage(waiting(p), goats(p), true));
    }

    /** One with the bell on is to stand in the fold, or go in. Only its owner's say counts, there are never more than three, and the place of one that's away is kept for it. */
    static boolean stands(ServerPlayer p, UUID goat, boolean is) {
        Fold fold = Fold.of(p.level().getServer());
        GoatRecord g = fold.get(goat);
        return g != null && g.owner.equals(p.getUUID()) && g.fixed() && g.family.stands != is && (is || g.home()) && fold.stands(g, is);
    }

    static void asked(ServerPlayer p, UUID goat, boolean is) {
        stands(p, goat, is);
        picks(p);
    }

    /** How full the picture of a hop is: to the brim once it does it clean, or if it can be sure of it, once it's that. */
    static int known(GoatRecord g, HopKind k) {
        int tries = g.tries[k.ordinal()], needs = !g.canBeSure(k) ? HopKind.CLEAN : g.own() == k.ordinal() ? GoatRecord.SURE_OWN : GoatRecord.SURE_REACH;
        return Math.min(GoatNet.FULL, tries * GoatNet.FULL / needs);
    }

    private static GoatNet.Hops hops(GoatRecord g) {
        List<HopKind> kinds = Arrays.stream(HopKind.values()).skip(1).toList();
        int sure = 0;
        for (int k = 0; k < kinds.size(); k++) if (g.canBeSure(kinds.get(k))) sure |= 1 << k;
        HopKind stopped = Trials.stopped(g.id);
        return new GoatNet.Hops(g.id, g.name, g.best, kinds.stream().map(k -> Collections.frequency(g.practised, k.ordinal())).toList(), kinds.stream().map(k -> known(g, k)).toList(), sure,
                stopped == null ? -1 : stopped.ordinal() - 1, !g.fixed() ? 0 : !g.home() ? 3 : g.family.stands ? 2 : 1, g.family.patches.stream().map(q -> q.mark().ordinal() * 2 + (q.stitched() ? 1 : 0)).toList());
    }

    /** Their own goats: each one's record, and how many of its last forty hops were of each kind. */
    static List<GoatNet.Hops> goats(ServerPlayer p) {
        return Fold.of(p.level().getServer()).of(p.getUUID()).stream().limit(GoatNet.GOATS).map(Page::hops).toList();
    }

    static List<Integer> waiting(ServerPlayer p) {
        return Kept.marks(p).stream().map(Mark::ordinal).toList();
    }
}
