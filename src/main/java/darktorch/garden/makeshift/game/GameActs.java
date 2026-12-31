package darktorch.garden.makeshift.game;

/** The numbers of what a makeshift is seen doing in its games: Heads, the Stack, and the crews. 70 to 99 are theirs. */
public final class GameActs {
    private GameActs() {}

    /** Heads: lifting its own head off to lob it, taking one on the neck, feeling about for it, and getting it on the wrong way round. */
    public static final int SERVE = 70, CATCH = 71, BLIND = 72, PUT_ON = 73, LEAP = 74, WON = 75;
    /** The Stack: standing in one, climbing one, throwing a climber, sneezing at one, and what comes after. */
    public static final int STACKED = 80, CLIMB = 81, BOING = 82, SNEEZE = 83, TUMBLE = 84, CHEER = 85, PERCH = 86;

    /** Ticks: the windup, which never shortens; a head on the neck; getting one back on; getting up from a fall. */
    public static final int WINDUP = 12, CAUGHT = 4, PUTTING = 20, TUMBLES = 46;
}
