package darktorch.garden.fledge;

/** The four faces of a flier's egg, in the order it turns. The one that's up is the mark the egg keeps from its parent. */
public enum Face {
    CROWN, DOWN, WINGS, TAIL;

    /** The one that's up on an egg just laid. */
    static final Face FIRST = WINGS;
}
