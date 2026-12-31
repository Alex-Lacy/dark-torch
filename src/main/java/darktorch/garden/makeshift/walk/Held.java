package darktorch.garden.makeshift.walk;

import darktorch.garden.makeshift.Makeshift;

/** Stops a makeshift's walk for a moment without its losing its way: it has tripped, or is dawdling, or has been knocked. */
public final class Held {
    private Held() {}

    private static final String UNTIL = "held";

    public static void hold(Makeshift m, int ticks) {
        m.notes.put(UNTIL, m.level().getGameTime() + ticks);
    }

    public static boolean still(Makeshift m) {
        return m.notes.get(UNTIL) instanceof Long until && m.level().getGameTime() < until;
    }
}
