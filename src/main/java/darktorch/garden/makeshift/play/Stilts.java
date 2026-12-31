package darktorch.garden.makeshift.play;

import darktorch.darkness.DarknessField;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;

/** In drunk light a makeshift's soot grows, and it stands up on long thin legs. It only reads the darkness, and changes nothing about it. */
public final class Stilts {
    private Stilts() {}

    private static final int EVERY = 10, RISES = 2;

    public static int drunk(Makeshift m) {
        return DarknessField.of(m.level()).at(m.blockPosition());
    }

    public static void tick(Makeshift m) {
        if ((m.tickCount + m.getId()) % EVERY != 0) return;
        int dark = drunk(m);
        // Gilt marble stands still in the dark instead.
        boolean can = m.block(Makeshift.FEET) != null && m.family(Makeshift.FEET) != Family.GILT;
        if (!m.stilts() && can && dark >= RISES) m.stilts(true);
        else if (m.stilts() && (dark == 0 || !can)) m.stilts(false);
    }
}
