package darktorch.garden.fledge;

/** The loft's numbers, in one place. Ticks and blocks unless they say otherwise. */
final class Numbers {
    private Numbers() {}

    /** An egg's trip begins this far from home, and a flier can be let go from here on. */
    static final int COMMIT_BLOCKS = 64;
    /** The owner this near is home: birds arrive, and anyone this near sees them. */
    static final int HOME_BLOCKS = 48;
    /** Perches and boxes further than this from home aren't the loft's. */
    static final int LOFT_BLOCKS = 32;
    static final int MAX_BODIES = 12;

    /** Hits for the shell cap and for the eye shard. */
    static final int CAP_HITS = 1, SHARD_HITS = 6;
    /** Burning and the like is one hit until it has stopped for this long. */
    static final int LASTING_HARM_GAP = 100;
    /** So long in darkness gives soot. */
    static final int SOOT_SECONDS = 10;
    /** Off the ground for longer than this is through the air. */
    static final int AIRBORNE_TICKS = 20;
    /** Moved further than this in one tick, somebody was teleported. */
    static final int TELEPORT_BLOCKS = 10;
    /** While within this of the farthest point, the place is read again. */
    static final int FARTHEST_SLACK = 2;
    /** Deep cave: below this height, and this far under the top of the land. */
    static final int SLATE_HEIGHT = 40, SLATE_COVER = 16;
    static final int HIGH_GROUND = 120;
    static final int BOSS_CREDIT_BLOCKS = 64;

    static final int STRAY_ARRIVES = 100;
    static final int ARRIVE_FROM_BLOCKS = 30, WAKE_BLOCKS = 8;
    static final int CLIMB_TICKS = 80, STRETCH_TICKS = 40, LAY_TICKS = 50, HATCH_TICKS = 190;
    /** When in laying the egg is there. */
    static final int LAID_AT = 31;
    /** The colour climbs the shell in so many steps, this long each. */
    static final int FILL_STEPS = 6, FILL_STEP_TICKS = 3;
    /** How long a rider keeps its head down after its owner is hit. */
    static final int DUCK_TICKS = 34;

    static final int FLIGHT_BLOCKS_PER_SECOND = 6;
    /** Seconds. */
    static final int FLIGHT_SECONDS_LEAST = 30, FLIGHT_SECONDS_NETHER = 240, FLIGHT_SECONDS_END = 300, FLIGHT_SECONDS_PER_FLOOR = 90;
}
