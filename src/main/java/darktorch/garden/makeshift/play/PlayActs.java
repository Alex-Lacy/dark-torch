package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.walk.Walks;

/** The numbers of the acts of play, 30 to 69 and from 100, and how many ticks each lasts. Their poses are in {@code play.client}. */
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

    /** About to do a signature move: down, and up on its toes with its dots on whoever is by. {@link Learning} ends it. */
    public static final int TELL = 100, TELLS = 18;
    /** Sat down for a bit, awake. */
    public static final int SIT = 101;
    /** Its head is being set straight by its best friend, and goes crooked again. */
    public static final int STRAIGHTENED = 102;
    /** Sets its own head straight, having nobody else's to see to. */
    public static final int STRAIGHTENS_ITS_OWN = 103;
    /** Leans out to its left, and to its right, to see round something, for as long as it likes. */
    public static final int LEANS_LEFT = 104, LEANS_RIGHT = 105;

    private static final int FIRST = 30, LAST = 69, MORE = 100;
    private static final int[] MORE_LENGTHS = {0, 70, 84, 80, 0, 0};
    /** What a walk plays shows for this long at most, so that what comes next finds it doing nothing. */
    private static final int WALKS = 12;
    /** 0 lasts until something ends it. */
    private static final int[] LENGTHS = {
            30, 40, 40, 18, 10, 8, 0, 0, 56, 36, 28, 30,
            32, 36, 36, 40, 40, 32, 36, 44, 40, 32, 40, 40, 44, 48,
            26, 18, 24, 30, 20, 30, 26, 40, 40, 36, 32, 24,
            32, 0};

    public static boolean ours(int act) {
        return echoes(act) || act >= MORE && act < MORE + MORE_LENGTHS.length;
    }

    /** Whether it is an act of its own that another can do after it. */
    static boolean echoes(int act) {
        return act >= FIRST && act <= LAST;
    }

    public static int length(int act) {
        if (act == Acts.DOWNSTAIRS) return Walks.DOWNSTAIRS;
        if (act > Acts.NONE && act < Acts.DOWNSTAIRS) return WALKS;
        return echoes(act) ? LENGTHS[act - FIRST] : ours(act) ? MORE_LENGTHS[act - MORE] : 0;
    }

    /** Whether it isn't waking, asleep, being swapped, or in the middle of a game. */
    static boolean free(Makeshift m) {
        return m.act() < 10 || ours(m.act());
    }

    /** Whether it is doing nothing in particular. Bobbing to a song is nothing in particular. */
    static boolean idle(Makeshift m) {
        return (m.act() < 10 && m.act() != Acts.DOWNSTAIRS || m.act() == BOB) && m.ride().lengthSquared() == 0 && !m.headOut();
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
