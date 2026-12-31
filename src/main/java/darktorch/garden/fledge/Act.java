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
    NO_PERCH, COPY_TOPPLE, DANGLE,
    /** Ways of being in the air as it comes down to a fist: wings out and still, beating without going anywhere, and tumbling as if it were lost. */
    SAIL, HOVER, TUMBLE,
    /** To its owner's back, and off it again to their fist. */
    BOARD, LEAVE,
    /** What it does of itself: a step sideways along its perch, seeing to its feathers, and the shard chick's look at the world. */
    SHUFFLE, PREEN, GLARE;

    /** It's in the air, and its body follows its path. */
    boolean flies() {
        return switch (this) {
            case FLY_IN, CLIMB, ROUND, STOOP, LATE_MISS, SAIL, HOVER, TUMBLE, BOARD, LEAVE -> true;
            default -> false;
        };
    }

    /** It's on its perch, or by its nest, with nothing begun. */
    boolean resting() {
        return this == SIT || this == SLEEP || this == STRETCH || this == BOB || this == LOOK_OUT;
    }
}
