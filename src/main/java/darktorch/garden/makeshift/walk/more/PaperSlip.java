package darktorch.garden.makeshift.walk.more;

import darktorch.garden.makeshift.walk.Walk;

/** Paper: turns edge on, slips forward, and is square and still again. It lies on top of water like a leaf. */
public final class PaperSlip extends Walk {
    private static final double DRAWS = 0.15;

    public PaperSlip() {
        super(16, 14.08f, 0.375f);
        floats = true;
        draws = DRAWS;
    }
}
