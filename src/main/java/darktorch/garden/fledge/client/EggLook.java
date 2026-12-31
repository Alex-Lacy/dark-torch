package darktorch.garden.fledge.client;

import darktorch.garden.fledge.Sling;
import org.jspecify.annotations.Nullable;

/** What an egg's shell shows of its trip. The fill is the name of a {@code Down}, or null before it commits; filled goes 0 to 6; kept is 0 none, 1 crown, 2 down, 3 wings, 4 tail. */
record EggLook(@Nullable String fill, int filled, int crack, boolean askew, int kept, long peepAt) {
    static final EggLook PLAIN = new EggLook(null, 0, 0, false, 0, -1);
    static final int FULL = 6;

    /** The only place that reads the egg on a back. */
    static EggLook of(Sling.Shell shell) {
        // seam: eggFill, eggFilled, crack, capAskew, eggKept and peepAt of Sling. Until they are there, damage stands in for hits, and six crack it all round.
        return new EggLook(shell.down().name(), FULL, shell.cracks() >= 6 ? 2 : shell.cracks() >= 1 ? 1 : 0, false, 0, -1);
    }

    /** The overlay for the mark it keeps, or null. */
    @Nullable String keptSkin() {
        return switch (kept) {
            case 1 -> "ring";
            case 2 -> "tuft";
            case 3 -> "feather";
            case 4 -> "tail";
            default -> null;
        };
    }
}
