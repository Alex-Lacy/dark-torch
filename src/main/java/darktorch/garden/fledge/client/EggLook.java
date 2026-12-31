package darktorch.garden.fledge.client;

import org.jspecify.annotations.Nullable;

/**
 * What an egg's shell shows of its trip. The fill is the name of a {@code Down}, or null before it commits, and under is the colour it's climbing over; filled goes
 * 0 to 6; kept is 0 none, 1 crown, 2 down, 3 wings, 4 tail, and also is the second mark it keeps, the same way.
 */
record EggLook(@Nullable String fill, @Nullable String under, int filled, int crack, boolean askew, int kept, int also, long peepAt) {
    static final EggLook PLAIN = new EggLook(null, null, 0, 0, false, 0, 0, -1);
    static final int FULL = 6;

    /** The only place that reads an egg, on a back or in a nest. */
    static @Nullable EggLook of(darktorch.garden.fledge.@Nullable EggLook e) {
        return e == null ? null : new EggLook(e.fill() == null ? null : e.fill().name(), e.was() == null ? null : e.was().name(), e.filled(), e.crack(), e.capAskew(), e.kept(), e.also(), e.peepAt());
    }

    /** The overlay for a mark it keeps, or null. */
    static @Nullable String keptSkin(int kept) {
        return switch (kept) {
            case 1 -> "ring";
            case 2 -> "tuft";
            case 3 -> "feather";
            case 4 -> "tail";
            default -> null;
        };
    }
}
