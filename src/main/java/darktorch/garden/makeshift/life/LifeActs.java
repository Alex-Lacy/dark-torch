package darktorch.garden.makeshift.life;

/** The numbers of what a makeshift is seen doing as it wakes, sleeps, is rebuilt and is picked up, and how many ticks each takes. */
public final class LifeActs {
    private LifeActs() {}

    /** Three blocks at their full size with two shut dots, until somebody comes. */
    public static final int STACK = 10;
    public static final int WAKE = 11, WAKE_TICKS = 48, POPS = 14;
    /** Settling down, and then asleep for as long as it likes. */
    public static final int SLEEP = 12, SETTLED = 36;
    public static final int ROUSE = 13, ROUSE_TICKS = 16;
    /** A block of it has been swapped: this and the two after it are feet, belly and head. Until {@link #SWAP_OFF} the old one is seen lifted off. */
    public static final int SWAP = 14, SWAP_TICKS = 20, SWAP_OFF = 7;
    /** Both mitts up, to be lifted. */
    public static final int ASK = 17;
    public static final int GO_IN = 18, GO_IN_TICKS = 20;
    /** One block can't get up, two fall on their face, and none only blinks. */
    public static final int WRIGGLE = 19, FLOP = 20, BARE = 21;
    /** Its third block has been put under it. */
    public static final int GET_UP = 22, GET_UP_TICKS = 37;
    public static final int HOP_ON = 23, HOP_ON_TICKS = 12;
    /** Falls on its face, or with a stone belly into three, and gets up. */
    public static final int TRIP = 24, TRIP_TICKS = 30;
    public static final int GREET = 25, GREET_TICKS = 20;
    /** Has seen a block in its owner's hand. */
    public static final int SEE = 26, SEE_TICKS = 14;
    /** Told to sit where it is, or sitting again after a knock, and told to get up. How it sits meanwhile shows whatever else it does. */
    public static final int SITS_DOWN = 27, SITS_DOWN_TICKS = 12, STANDS_UP = 28, STANDS_UP_TICKS = 10;
}
