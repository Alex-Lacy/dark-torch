package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;

/** The numbers of the acts of play, 30 to 69, and how many ticks each lasts. Their poses are in {@code play.client}. */
public final class PlayActs {
    private PlayActs() {}

    /** Answers a hand, and a knock from in front and from behind, each as its belly would. */
    public static final int PAT = 30, KNOCKED = 31, KNOCKED_ON = 32;
    public static final int HEADBUTT = 33, SING = 34, BOB = 35;
    /** Hides its dots and looks out, and stares, for as long as it likes. */
    public static final int PEEK = 36, STARE = 37;
    /** Blinked first, and falls over. */
    public static final int LOSES = 38;
    /** Looks at something, taps its brow, and looks at its owner. */
    public static final int TAPS_BROW = 39;
    /** Has learned something. */
    public static final int FLOURISH = 40;
    /** Was found. */
    public static final int FOUND = 41;
    /** The signature moves, in the order of {@link Move}. */
    public static final int MOVE = 42;
    /** The born habits, by number. */
    public static final int HABIT = 56;
    public static final int GREET = 68;
    /** Gilt marble with too little light to be looked at. */
    public static final int STATUE = 69;

    private static final int FIRST = 30, LAST = 69;
    /** 0 lasts until something ends it. */
    private static final int[] LENGTHS = {
            30, 40, 40, 18, 10, 8, 0, 0, 56, 36, 28, 30,
            32, 36, 36, 40, 40, 32, 36, 44, 40, 32, 36, 40, 44, 40,
            26, 18, 24, 30, 20, 30, 26, 40, 40, 36, 32, 24,
            32, 0};

    public static boolean ours(int act) {
        return act >= FIRST && act <= LAST;
    }

    public static int length(int act) {
        return ours(act) ? LENGTHS[act - FIRST] : 0;
    }

    /** Whether it isn't waking, asleep, being swapped, or in the middle of a game. */
    static boolean free(Makeshift m) {
        return m.act() < 10 || ours(m.act());
    }

    /** Whether it is doing nothing in particular. Bobbing to a song is nothing in particular. */
    static boolean idle(Makeshift m) {
        return (m.act() < 10 || m.act() == BOB) && m.ride().lengthSquared() == 0 && !m.headOut();
    }

    /** Does it, unless another part of its life has hold of it. */
    static boolean play(Makeshift m, int act) {
        if (!free(m)) return false;
        m.act(act);
        return true;
    }

    /** Ends what has run its length. */
    static void tick(Makeshift m) {
        int n = length(m.act());
        if (n > 0 && m.into(0) >= n && !(Knocked.sliding(m) && (m.act() == KNOCKED || m.act() == KNOCKED_ON))) m.act(0);
    }
}
