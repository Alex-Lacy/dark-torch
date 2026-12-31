package darktorch.garden.fledge;

/** What a bird's body is doing, sent by number: add at the end, and never move one. */
public enum Act {
    SIT, SLEEP, FLY_IN, CLIMB,
    /** In the egg and out of it, from the first rock: the bird is there from the start, and to be drawn once the cap lifts. */
    HATCH, HOP, FAIL_HOP, STRETCH, BOB, LAY, LOOK_OUT,
    /** Not used yet. */
    ROUND, STOOP, FLARE, LAND, EARLY_MISS, LATE_MISS, ON_FIST, SHOW_CROWN, SHOW_DOWN, SHOW_WINGS, SHOW_TAIL;

    /** It's on its perch, or by its nest, with nothing begun. */
    boolean resting() {
        return this == SIT || this == SLEEP || this == STRETCH || this == BOB || this == LOOK_OUT;
    }
}
