package darktorch.garden.makeshift.walk.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.more.AshPrints;
import darktorch.garden.makeshift.walk.Walk;

/** Ash: its bottom block blows away, the rest slides on, and it comes together again. Where each step ends it leaves a print. */
public final class AshDrift extends Walk {
    private final Paces paces = new Paces(1);

    public AshDrift() {
        super(20, 16, 0.85f);
        floats = true;
        draws = 0.4;
    }

    @Override
    public void tick(Makeshift m) {
        if (paces.steps(m) && !m.isInWater()) AshPrints.leave(m);
    }
}
