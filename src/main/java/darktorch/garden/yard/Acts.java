package darktorch.garden.yard;

/**
 * The numbers of everything a {@link YardChild} can be seen doing. They're sent to players, and {@code client/ActMoves} says which movement
 * each is drawn with. Another class can have acts of its own from {@link #WAKE = 24, ASLEEP = 25, TICKLE = 26, LAUGH = 27, COUNT = 28, CHEER = 29, OTHERS} up, and give their movements there.
 */
public final class Acts {
    private Acts() {}

    public static final int IDLE = 0, HOP = 1, SLIDE = 2, FREE = 3, BUTT = 4, TUMBLE = 5, GLAD = 6, LOOK = 7, SIT = 8;
    /** Stone still, as she's left when nobody should see her move. */
    public static final int STILL = 9;
    public static final int PAT = 10, FEEL = 11, ROLL = 12, AIM = 13, DRAW = 14, WAVE = 15, CLAP = 16, HOLD = 17, WOBBLE = 18, SPLASH = 19, PEEK = 20, SHAKE = 21, TEACH = 22, REACH = 23;
    public static final int WAKE = 24, ASLEEP = 25, TICKLE = 26, LAUGH = 27, COUNT = 28, CHEER = 29;
    /** Nothing to be seen of her but her block. */
    public static final int HIDDEN = 30;
    /** On her owner's back, peering past their shoulder and pointing; and mittens out to a fire. */
    public static final int TRACK = 31, WARM = 32;
    /** The first number that's free for another class. */
    public static final int OTHERS = 64;
}
