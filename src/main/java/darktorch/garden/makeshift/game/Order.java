package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Makeshift;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * The order a stack stood in before it came down, bottom first. They climb again in that order, each when it comes to its turn, until somebody
 * gives one of them another block or another mark, or one of them isn't about any more, or it has taken them too long.
 */
final class Order {
    private static final String KEPT = "stack.order";
    /** Ticks each has to get up there. */
    private static final int EACH = 400;

    private record Looks(int mark, @Nullable BlockState feet, @Nullable BlockState belly, @Nullable BlockState head) {
        static Looks of(Makeshift m) {
            return new Looks(m.mark().ordinal(), m.block(Makeshift.FEET), m.block(Makeshift.BELLY), m.block(Makeshift.HEAD));
        }
    }

    private final List<Makeshift> all;
    private final List<Looks> looks;
    private final long until;

    private Order(List<Makeshift> all, long until) {
        this.all = List.copyOf(all);
        this.until = until;
        looks = all.stream().map(Looks::of).toList();
    }

    /** {@code from} is when the first of them can start. */
    static void keep(List<Makeshift> all, long from) {
        if (all.size() < 2) return;
        Order o = new Order(new ArrayList<>(all), from + (long) EACH * all.size());
        for (Makeshift m : all) {
            if (m.notes.get(KEPT) instanceof Order was) was.forget();
            m.notes.put(KEPT, o);
        }
    }

    /** The one this makeshift has a place in, if that still holds. */
    static @Nullable Order of(Makeshift m) {
        if (!(m.notes.get(KEPT) instanceof Order o)) return null;
        if (o.holds(m)) return o;
        o.forget();
        return null;
    }

    private boolean holds(Makeshift by) {
        if (by.level().getGameTime() > until) return false;
        for (int i = 0; i < all.size(); i++) {
            Makeshift m = all.get(i);
            if (m.isRemoved() || m.level() != by.level() || m.sits() || !Looks.of(m).equals(looks.get(i))) return false;
        }
        return true;
    }

    void forget() {
        for (Makeshift m : all) m.notes.remove(KEPT, this);
    }

    int size() {
        return all.size();
    }

    /** Whether it may start up it. */
    boolean next(Makeshift m, Stack s) {
        return s.size() == all.indexOf(m);
    }

    /** The stack it is to climb now, if it is its turn, or nearly. */
    @Nullable Stack turn(Makeshift m) {
        int at = all.indexOf(m);
        if (at < 1) return null;
        Makeshift bottom = all.getFirst();
        Stack s = Stack.of(bottom);
        if (s == null) return at == 1 && Climb.still(bottom) ? new Stack(bottom) : null;
        if (s.over() || s.parading() || s.members.getFirst() != bottom) return null;
        if (s.size() > at) {
            // Somebody else is in its place.
            forget();
            return null;
        }
        return s.size() == at || s.size() == at - 1 && s.climber == all.get(at - 1) ? s : null;
    }
}
