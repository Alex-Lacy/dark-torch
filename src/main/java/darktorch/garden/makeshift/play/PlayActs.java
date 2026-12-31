package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.play.more.FamiliesOne;
import darktorch.garden.makeshift.play.more.FamiliesTwo;
import darktorch.garden.makeshift.play.more.MarksOne;
import darktorch.garden.makeshift.play.more.MarksTwo;
import darktorch.garden.makeshift.walk.Walks;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/** The numbers of the acts of play, 30 to 69 and from 100, and how many ticks each lasts. Their poses are in {@code play.client}. From 130 they are
 * numbered in {@code play.more}, each class there in a range of its own. */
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
    /** The signature moves, in the order of {@link Move}: the first fourteen, and the rest. */
    public static final int MOVE = 42, MORE_MOVES = 100;
    /** The born habits, by number. */
    public static final int HABIT = 56;
    public static final int GREET = 68;
    /** Gilt marble with too little light to be looked at. */
    public static final int STATUE = 69;

    /** About to do a signature move: down, and up on its toes with its dots on whoever is by. {@link Learning} ends it. */
    public static final int TELL = 123, TELLS = 18;
    /** Sat down for a bit, awake. */
    public static final int SIT = 124;
    /** Its head is being set straight by its best friend, and goes crooked again. */
    public static final int STRAIGHTENED = 125;
    /** Sets its own head straight, having nobody else's to see to. */
    public static final int STRAIGHTENS_ITS_OWN = 126;
    /** Leans out to its left, and to its right, to see round something, for as long as it likes. */
    public static final int LEANS_LEFT = 127, LEANS_RIGHT = 128;
    /** Two who have just come to know each other well enough to hold on to one another: both mitts out, and they meet. {@link Clasps} begins it. */
    public static final int CLASP = 129;

    private static final int FIRST = 30, LAST = 69, MORE = 123;
    private static final int[] MOVE_LENGTHS = {
            30, 36, 44, 36, 48, 60, 28, 44, 40, 40, 48, 56,
            36, 40, 48, 32, 40, 44, 28, 48, 48, 30, 56};
    private static final int[] MORE_LENGTHS = {0, 70, 84, 80, 0, 0, 40};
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
    public static boolean echoes(int act) {
        return act >= FIRST && act <= LAST || moreMoves(act) || added(act) != null;
    }

    /** How long an act numbered in {@code play.more} lasts, or null if there is no such act. */
    private static @Nullable Integer added(int act) {
        for (Map<Integer, Integer> each : List.of(FamiliesOne.LENGTHS, FamiliesTwo.LENGTHS, MarksOne.LENGTHS, MarksTwo.LENGTHS)) if (each.get(act) instanceof Integer ticks) return ticks;
        return null;
    }

    private static boolean moreMoves(int act) {
        return act >= MORE_MOVES && act < MORE_MOVES + MOVE_LENGTHS.length;
    }

    public static int length(int act) {
        if (act == Acts.DOWNSTAIRS) return Walks.DOWNSTAIRS;
        if (act > Acts.NONE && act < Acts.DOWNSTAIRS) return WALKS;
        if (added(act) instanceof Integer ticks) return ticks;
        if (moreMoves(act)) return MOVE_LENGTHS[act - MORE_MOVES];
        return echoes(act) ? LENGTHS[act - FIRST] : ours(act) ? MORE_LENGTHS[act - MORE] : 0;
    }

    /** Whether it isn't waking, asleep, being swapped, or in the middle of a game. */
    public static boolean free(Makeshift m) {
        return m.act() < 10 || ours(m.act());
    }

    /** Whether it is doing nothing in particular. Bobbing to a song is nothing in particular. */
    public static boolean idle(Makeshift m) {
        return (m.act() < 10 && m.act() != Acts.DOWNSTAIRS || m.act() == BOB) && m.ride().lengthSquared() == 0 && !m.headOut();
    }

    /** Does it, unless another part of its life has hold of it. */
    public static boolean play(Makeshift m, int act) {
        if (!free(m)) return false;
        m.act(act);
        return true;
    }

    /** Ends what has run its length. */
    public static void tick(Makeshift m) {
        int n = length(m.act());
        if (n > 0 && m.into(0) >= n && !(Knocked.sliding(m) && (m.act() == KNOCKED || m.act() == KNOCKED_ON))) m.act(0);
    }
}
