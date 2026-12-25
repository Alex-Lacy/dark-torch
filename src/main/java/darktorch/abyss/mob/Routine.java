package darktorch.abyss.mob;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.DoubleSupplier;

/**
 * How a boss settles on what to do next. Everything it might do is given a chance by how the fight stands, and one is drawn.
 * Nothing is ever certain, nothing comes three times running, and a harder version of a move waits until the plain one has
 * been met. The principles are boss-behaviour-tenets.md.
 */
final class Routine<M> {
    /** What missing with a move does to its chance of being next. */
    private static final double MISSED = 0.5;

    private final Map<M, Double> chances = new LinkedHashMap<>();
    private final Set<M> met = new HashSet<>();
    private M last, before;
    private boolean missed;

    /** Whoever it's fighting has seen this now. */
    void met(M move) {
        met.add(move);
    }

    boolean knows(M move) {
        return met.contains(move);
    }

    M last() {
        return last;
    }

    /** How the last one went. */
    void landed(boolean hit) {
        missed = !hit;
    }

    /** Something it might do. Given twice, the chances add up. */
    Routine<M> may(M move, double chance) {
        if (chance > 0) chances.merge(move, chance, Double::sum);
        return this;
    }

    /** The same, for a harder version of something. */
    Routine<M> may(M move, double chance, M plain) {
        return knows(plain) ? may(move, chance) : this;
    }

    /** Draws one, and forgets the chances. {@code least} is what it does if there's nothing else. */
    M next(DoubleSupplier random, M least) {
        double all = 0;
        for (var e : chances.entrySet()) {
            M m = e.getKey();
            if (m.equals(last) && m.equals(before)) e.setValue(0.0);
            else if (m.equals(last) && missed) e.setValue(e.getValue() * MISSED);
            all += e.getValue();
        }
        M pick = least;
        double at = random.getAsDouble() * all;
        for (var e : chances.entrySet()) {
            if (e.getValue() <= 0) continue;
            pick = e.getKey();
            if ((at -= e.getValue()) < 0) break;
        }
        chances.clear();
        before = last;
        last = pick;
        missed = false;
        return pick;
    }
}
