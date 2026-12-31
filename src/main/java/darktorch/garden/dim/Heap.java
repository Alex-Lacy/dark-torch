package darktorch.garden.dim;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

/**
 * The heap (the Dark Room spec, section 9): eight or more residents left alone for a while flatten and stack like
 * bricks, two or three high. A tap wakes them. With every kind home they lie as one long sleeper.
 */
final class Heap {
    static final int LEAST = 8;
    /** How long with nobody within eight blocks, or with nobody touching the glass, before they heap up. */
    static final int ALONE = 600, UNTOUCHED = 2400;
    /** {@link Dim#HEAP}'s number is the layer (0 to 2), and these added to it. */
    static final int HALF = 4, ONE_SLEEPER = 8, ITS_HEAD = 16;

    private record Place(Resident who, BlockPos cell, int arg) {}

    private final Nook nook;
    private final List<Place> places;
    /** Who has still to lie down, and who is on the way. */
    private int next;
    private @Nullable Place going;

    private Heap(Nook nook, List<Place> places) {
        this.nook = nook;
        this.places = places;
    }

    /** How many fit in some cells side by side: a row, one fewer on its gaps, and a row again. */
    static int room(int cells) {
        return cells < 2 ? 0 : 3 * cells - 1;
    }

    /** Whether everyone has lain down. */
    boolean whole() {
        return next == places.size() && going == null;
    }

    int size() { return places.size(); }

    /** They begin to heap up. False if there are too few, or no row of open cells wide enough. */
    static boolean begin(ServerLevel level, Nook n, Household h) {
        if (n.held || n.show != null || n.heap != null) return false;
        List<Resident> all = new ArrayList<>();
        for (Resident r : h.all()) if (r.nook == n && r.body() != null && !r.body.is(Dim.OUTLINE)) all.add(r);
        if (all.size() < LEAST) return false;
        List<BlockPos> cells = row(n, all.size());
        if (room(cells.size()) < LEAST) return false;
        // The bottom row first, from the viewer's left; whoever lives in these cells anyway comes before the rest.
        all.sort(Comparator.comparing((Resident r) -> !cells.contains(r.at)).thenComparing(r -> r.arrival));
        List<Resident> in = all.subList(0, Math.min(all.size(), room(cells.size())));
        int each = h.kinds() >= Kind.values().length ? ONE_SLEEPER : 0, wide = cells.size();
        List<Place> places = new ArrayList<>();
        for (int i = 0; i < in.size(); i++) {
            int layer = i < wide ? 0 : i < 2 * wide - 1 ? 1 : 2, at = layer == 0 ? i : layer == 1 ? i - wide : i - (2 * wide - 1);
            places.add(new Place(in.get(i), cells.get(at), layer + (layer == 1 ? HALF : 0) + each + (each != 0 && i == 0 ? ITS_HEAD : 0)));
        }
        n.heap = new Heap(n, places);
        return true;
    }

    /** The narrowest row that holds this many (or the widest there is), from the viewer's left. */
    private static List<BlockPos> row(Nook n, int many) {
        List<BlockPos> best = List.of(), run = new ArrayList<>();
        for (BlockPos c : n.cells()) {
            if (n.open().contains(c) && !n.kept(c)) run.add(c);
            else run = new ArrayList<>();
            if (run.size() > best.size()) best = List.copyOf(run);
            if (room(run.size()) >= many) break;
        }
        if (best.size() > 1 && n.shape().across(best.getFirst(), best.getLast()) < 0) best = best.reversed();
        return best;
    }

    /** Called every ten ticks. One lies down at a time. */
    void think(ServerLevel level) {
        for (Place p : places) {
            if (nook.open().contains(p.cell) && !nook.kept(p.cell)) continue;
            // The place has changed under them.
            wake(level, nook);
            return;
        }
        // Somebody has moved to another window: the rest won't lie on nothing.
        for (Place p : places.subList(0, next)) {
            if (p.who.nook == nook) continue;
            wake(level, nook);
            return;
        }
        // Those who lie there already lie there again, if they have been out of sight.
        for (Place p : places.subList(0, next)) if (p != going && here(p.who) && p.who.body.act() != Dim.HEAP) p.who.body.act(Dim.HEAP, p.arg);
        if (level.getGameTime() < nook.busyUntil) return;
        if (going != null) {
            if (here(going.who)) {
                going.who.body.lookAhead();
                going.who.body.act(Dim.HEAP, going.arg);
            }
            going = null;
        }
        while (next < places.size() && !here(places.get(next).who)) next++;
        if (next == places.size()) return;
        going = places.get(next++);
        Resident r = going.who;
        r.awayUntil = Long.MAX_VALUE;
        if (going.cell.equals(r.at)) return;
        if (nook.reach(r.at).contains(going.cell)) {
            Nooks.hop(nook, r, going.cell);
            return;
        }
        // There is something in the way, and nobody is watching.
        Dim d = r.body;
        d.eyesOnly(true);
        r.at = going.cell;
        d.seat(going.cell);
        Nooks.later(level, 8, () -> d.eyesOnly(false));
    }

    private boolean here(Resident r) {
        return r.nook == nook && r.body() != null;
    }

    /** Somebody has touched the glass: they jump up, and go home one after another. */
    static void wake(ServerLevel level, Nook n) {
        n.stirred = n.nobody = level.getGameTime();
        if (n.heap == null) return;
        Heap heap = n.heap;
        n.heap = null;
        for (Place p : heap.places) {
            if (p.who.nook != n) continue;
            p.who.awayUntil = level.getGameTime() + 20;
            if (p.who.body() == null) continue;
            p.who.body.lookAtPlayer();
            p.who.body.act(Dim.JUMP, 0);
        }
    }
}
