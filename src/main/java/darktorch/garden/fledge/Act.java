package darktorch.garden.fledge;

/** What a bird's body is doing, sent by number: add at the end, and never move one. */
public enum Act {
    SIT, SLEEP, FLY_IN, CLIMB,
    /** In the egg and out of it, from the first rock: the bird is there from the start, and to be drawn once the cap lifts. */
    HATCH, HOP, FAIL_HOP, STRETCH, BOB, LAY, LOOK_OUT,
    /** The catching game: flying about, the dive, the wings snapping wide, feet touching, and the two ways of missing. */
    ROUND, STOOP, FLARE, LAND, EARLY_MISS, LATE_MISS,
    /** On its owner's arm, where it's drawn, and not in the world. */
    ON_FIST,
    /** Lifting the mark its egg would keep. */
    SHOW_CROWN, SHOW_DOWN, SHOW_WINGS, SHOW_TAIL,
    /** Coming down where the perch used to be; and a chick copying a flier, and hanging from a fist by its beak. */
    NO_PERCH, COPY_TOPPLE, DANGLE;

    /** It's in the air, and its body follows its path. */
    boolean flies() {
        return this == FLY_IN || this == CLIMB || this == ROUND || this == STOOP || this == LATE_MISS;
    }

    /** It's on its perch, or by its nest, with nothing begun. */
    boolean resting() {
        return this == SIT || this == SLEEP || this == STRETCH || this == BOB || this == LOOK_OUT;
    }
}
