package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.game.visit.Visits;
import java.util.Map;

/** The numbers of what a makeshift is seen doing in its games: Heads, the Stack, and the crews. 70 to 99 are theirs, and 250 to 289. Visits number their own, from 290. */
public final class GameActs {
    private GameActs() {}

    /**
     * Heads: lifting its own head off to lob it, taking one on the neck, feeling about for it, and getting it on the wrong way
     * round. Then whose point it was: it claps for the player's, and hops for its own.
     */
    public static final int SERVE = 70, CATCH = 71, BLIND = 72, PUT_ON = 73, LEAP = 74, CLAPS = 75, HOPS = 76;
    /** The Stack: standing in one, climbing one, throwing a climber, sneezing at one, and what comes after. */
    public static final int STACKED = 80, CLIMB = 81, BOING = 82, SNEEZE = 83, TUMBLE = 84, CHEER = 85, PERCH = 86;
    /** The one in a stack that is about to bring it down: more on it than it can bear. */
    public static final int TROUBLED = 87;

    /**
     * Standing in a stack with both mitts on the one below, whom it knows well enough; and giving both mitts to one of those who is climbing on.
     */
    public static final int GRIPS = 250, HOISTS = 251;
    /** Off a belly that was too hot for its feet, blowing on them; out from under a foot, to the side; and slime and star under one. */
    public static final int HOT = 252, STEPS_OUT = 253, STICKS = 254, DIPS = 255;
    /** Points the way to a crew nobody of its yard has beaten, and then looks round at its owner to see if they have seen. */
    public static final int POINTS = 256, LOOKS_ROUND = 38;
    /** One of a crew that is asked for something it won't do. */
    public static final int REFUSES = 257;

    /** Ticks: the windup, which never shortens; a head on the neck; getting one back on; showing whose point it was; getting up from a fall. */
    public static final int WINDUP = 12, CAUGHT = 4, PUTTING = 20, SHOWS = 22, TUMBLES = 46;

    private static final int FIRST = 70, LAST = 99;
    /** How many ticks each act from 250 to 289 lasts, by its number. 0 lasts until something ends it. */
    public static final Map<Integer, Integer> MORE = Map.of(GRIPS, 0, HOISTS, 24, HOT, 60, STEPS_OUT, 24, STICKS, 24, DIPS, 16, POINTS, 60, REFUSES, 20);

    /** Whether it is something done in a game or on a visit. */
    public static boolean ours(int act) {
        return act >= FIRST && act <= LAST || MORE.containsKey(act) || Visits.LENGTHS.containsKey(act);
    }

    /** Whether it is something done standing in a stack, or on the way up one. */
    static boolean stacked(int act) {
        return act >= STACKED && act <= TROUBLED || act == GRIPS || act == HOISTS || act == STICKS || act == DIPS;
    }

    /** 0 if it lasts until something ends it, as all of the first ones do. */
    public static int length(int act) {
        return MORE.getOrDefault(act, Visits.LENGTHS.getOrDefault(act, 0));
    }

    /** Back to standing in its stack, or to nothing. */
    static void over(Makeshift m) {
        m.act(Stack.of(m) != null ? STACKED : Acts.NONE);
    }

    /** Ends what has run its length. */
    public static void tick(Makeshift m) {
        int n = length(m.act());
        if (n > 0 && m.into(0) >= n) over(m);
    }
}
