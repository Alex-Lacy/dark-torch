package darktorch.garden.makeshift.walk.more;

import darktorch.garden.makeshift.walk.Walk;

/** Slime: its feet stick, the rest of it stretches on ahead, and they let go. It lies low in water, half of it under. */
public final class SlimeSquelch extends Walk {
    private static final double HALF = 0.69;

    public SlimeSquelch() {
        super(18, 12.96f, 0.85f);
        floats = true;
        draws = HALF;
    }
}
