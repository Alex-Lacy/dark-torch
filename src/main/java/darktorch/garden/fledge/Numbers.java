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
    /** How many of the birds overhead are drawn, and how high over home they fly. */
    static final int FLOCK_DRAWN = 64, FLOCK_LOW = 20, FLOCK_HIGH = 45;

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
    static final int CLIMB_TICKS = 80, STRETCH_TICKS = 40, LAY_TICKS = 50;
    /** From the first rock until the chick leaves the nest: the crown comes at 174, its longest joke is 34 long, and the end of it is held a little. After that, how long the nest stays empty for it to get clear. */
    static final int HATCH_TICKS = 244, CLEARS_TICKS = 40;
    /** When in laying the egg is there. */
    static final int LAID_AT = 31;
    /** The colour climbs the shell in so many steps, this long each. */
    static final int FILL_STEPS = 6, FILL_STEP_TICKS = 3;
    /** How long a rider keeps its head down after its owner is hit. */
    static final int DUCK_TICKS = 34;
    /** How long it shakes its head at a hand that isn't empty. */
    static final int SHRUG_TICKS = 26;

    static final int FLIGHT_BLOCKS_PER_SECOND = 6;
    /** Seconds. */
    static final int FLIGHT_SECONDS_LEAST = 30, FLIGHT_SECONDS_NETHER = 240, FLIGHT_SECONDS_END = 300, FLIGHT_SECONDS_PER_FLOOR = 90;

    // ---- The catching game. All of it is a first guess, to be tuned by feel ----

    /** How far off a bird can be called from, and how near its owner stands for it to bob at them. */
    static final int CALL_BLOCKS = 24, BOB_BLOCKS = 10;
    /** Standing this near its perch, or within the second, or farther: how long the dive is. */
    static final int NEAR_BLOCKS = 8, MIDDLE_BLOCKS = 16;
    static final int[] DIVE_TICKS = {20, 16, 12};
    /** How long its wings are open and a press is right, however it comes; and for the gentlest way of coming. */
    static final int WINDOW_TICKS = 8, WINDOW_TICKS_HOMECOMING = 12;
    /** Ticks a press may be late in coming, over and above the time it takes to travel; and the most of both. */
    static final int PING_EXTRA = 3, PING_MAX = 10;
    /** The fist follows whoever holds it, but a bird this far off when it's pressed isn't caught. */
    static final int REACH_BLOCKS = 8;
    /** How long a caught bird stays; with another waiting its turn, how long until that one sets off. */
    static final int ON_FIST_TICKS = 100, STRING_TICKS = 34;
    /** Never pressed for, it comes again until it has gone by this often. */
    static final int PASSES = 3;
    static final int LAND_TICKS = 27, BOB_TICKS = 40, EARLY_MISS_TICKS = 34, NO_PERCH_TICKS = 34;
    static final int FAIL_HOP_TICKS = 58, TOPPLE_TICKS = 52;
    /** How long a chick hangs by its beak, and how long one that has landed on the fist stays there. */
    static final int DANGLE_TICKS = 14, CHICK_ON_FIST_TICKS = 34;
    /** One that has grown up while its owner was away shows them when they're this near. */
    static final int GROWS_BLOCKS = 14;
    /** It holds in the air this long after a press that came too early. */
    static final int HANG_TICKS = 6;
    /** A press this soon after the wings snap wide is on the beat. */
    static final int BEAT_TICKS = 4;
    /** One that's beaten home goes round over the loft for this long, once its owner is near enough to see it (blocks), before it goes to its perch. It doesn't wait for them longer than the last of these. */
    static final int CIRCLES_TICKS = 400, CIRCLES_NEAR = 32, CIRCLES_MOST = 1200;
    /** After so many tries in a row that weren't on the beat, they're told once that there's a gentler way. */
    static final int TRIES_TOLD = 3;
    /** A fist held up for nothing goes down again after this. */
    static final int FIST_UP_TICKS = 14;
}
