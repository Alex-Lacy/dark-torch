package darktorch.garden.yard;

import java.util.Locale;
import java.util.Map;

/**
 * What a child can wear or hold, where it goes, which way it leans her and what it costs her (The Yard, section 8): heavy is under nothing and light is
 * over it. They're saved by name and sent by number, so a new one goes at the end.
 */
public enum Part {
    HORNS(Place.HEAD, -1, Cost.SINKS, 2), BUCKET(Place.HEAD, -1, Cost.SINKS, 2), LEAF_HAT(Place.HEAD, 1, Cost.HOLD, 1), POT(Place.HEAD, 0, Cost.LATE, 3), SCARF(Place.HEAD, 0, Cost.FOUND, 2), MASK(Place.HEAD, -1, Cost.AIM, 0.5),
    HOOP(Place.HANDS, 0, Cost.HANDS_FULL, 0.25), BOAT(Place.HANDS, -1, Cost.HANDS_FULL, 0.25), BELL(Place.HANDS, 0, Cost.SHY, 3), FEATHER(Place.HANDS, 1, Cost.LAUGHS, 2),
    SNAIL(Place.RIDER, 1, Cost.LATE, 4),
    // Two from each floor of the Abyss, with the horns.
    ASH_CAP(Place.HEAD, 1, Cost.LATE, 1), BROKEN_TOY(Place.HANDS, 1, Cost.LATE, 3),
    STAR_WREATH(Place.HEAD, 1, Cost.FOUND, 3), GLIMMER_BEETLE(Place.RIDER, 1, Cost.LATE, 2),
    SKIPPING_STONE(Place.HANDS, -1, Cost.SHORT, 0.25), RAVEN(Place.RIDER, -1, Cost.FOUND, 2),
    GREY_APPLE(Place.HANDS, 0, Cost.BUILD, 1), SMALL_SERPENT(Place.RIDER, 0, Cost.SHY_OFF, 2),
    RAIN_HAT(Place.HEAD, 1, Cost.FOUND, 2), FROG(Place.RIDER, 1, Cost.LATE, 2),
    TONGS(Place.HANDS, -1, Cost.HANDS_FULL, 0.25),
    GILT_CIRCLET(Place.HEAD, 1, Cost.HOLD, 1), HAND_MIRROR(Place.HANDS, 1, Cost.LATE, 2),
    SKIPPING_VINE(Place.HANDS, 1, Cost.TRIPS, 1), BEE(Place.RIDER, 1, Cost.FOUND, 2),
    PAPER_HAT(Place.HEAD, 1, Cost.WET, 1), PAPER_BIRD(Place.HANDS, 1, Cost.HOLD, 1),
    SHELL_HAT(Place.HEAD, -1, Cost.LATE, 3), MOON_BALL(Place.HANDS, -1, Cost.HANDS_FULL, 0.25),
    MINERS_CANDLE(Place.HEAD, -1, Cost.FOUND, 3), CLOD(Place.HANDS, -1, Cost.FLIES, 0.5);

    public enum Place {HEAD, HANDS, RIDER}

    /** What having a part on is worse for. {@link YardChild#cost} says by how much. */
    public enum Cost {
        /** No ladders, and every hop so many blocks shorter. */
        HANDS_FULL(Acts.REACH),
        /** Every hop so many blocks shorter. */
        SHORT(Acts.WOBBLE),
        /** So much easier to shift off a perch. */
        HOLD(Acts.WOBBLE),
        /** So many seconds late to a game. */
        LATE(Acts.SIT),
        /** Found so many seconds sooner in hide and seek; with the scarf, only by day. */
        FOUND(Acts.PEEK),
        /** So many seconds slower out of a pond. */
        SINKS(Acts.SIT),
        /** A hoop goes so many blocks wide. */
        AIM(Acts.WOBBLE),
        /** Shy children hide for so many seconds. */
        SHY(Acts.PEEK),
        /** Shy children keep so many blocks away. */
        SHY_OFF(Acts.PEEK),
        /** She laughs as well, for so many seconds. */
        LAUGHS(Acts.LAUGH),
        /** She trips, for so many seconds. */
        TRIPS(Acts.TUMBLE),
        /** After a pond she flies so many blocks less, once. */
        WET(Acts.SHAKE),
        /** She flies so many blocks less. */
        FLIES(Acts.SHAKE),
        /** Her own build counts for so many steps less. */
        BUILD(Acts.WOBBLE);

        /** How she shows it when she's offered something with it. */
        final int act;

        Cost(int act) {
            this.act = act;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** It grows for its first three gifts, and what she does with it gets better up to the twelfth. */
    public static final int LARGEST = 3, MOST = 12;

    /** What she does as she shows what a part is for. Those that aren't here are felt, and held up. */
    private static final Map<Part, Integer> SHOWS = Map.ofEntries(Map.entry(HORNS, Acts.BUTT), Map.entry(BUCKET, Acts.SPLASH), Map.entry(LEAF_HAT, Acts.CHEER), Map.entry(POT, Acts.SIT), Map.entry(SCARF, Acts.PEEK), Map.entry(MASK, Acts.CHEER),
            Map.entry(HOOP, Acts.ROLL), Map.entry(BOAT, Acts.REACH), Map.entry(BELL, Acts.WAVE), Map.entry(FEATHER, Acts.TICKLE), Map.entry(SNAIL, Acts.PAT), Map.entry(ASH_CAP, Acts.PEEK), Map.entry(BROKEN_TOY, Acts.PAT), Map.entry(STAR_WREATH, Acts.CHEER),
            Map.entry(GLIMMER_BEETLE, Acts.LOOK), Map.entry(SKIPPING_STONE, Acts.ROLL), Map.entry(RAVEN, Acts.WAVE), Map.entry(GREY_APPLE, Acts.TEACH), Map.entry(SMALL_SERPENT, Acts.HOLD), Map.entry(RAIN_HAT, Acts.SPLASH), Map.entry(FROG, Acts.GLAD),
            Map.entry(TONGS, Acts.BUTT), Map.entry(GILT_CIRCLET, Acts.CHEER), Map.entry(HAND_MIRROR, Acts.AIM), Map.entry(SKIPPING_VINE, Acts.GLAD), Map.entry(BEE, Acts.LOOK), Map.entry(PAPER_HAT, Acts.CHEER), Map.entry(PAPER_BIRD, Acts.ROLL),
            Map.entry(SHELL_HAT, Acts.SIT), Map.entry(MOON_BALL, Acts.ROLL), Map.entry(MINERS_CANDLE, Acts.PEEK), Map.entry(CLOD, Acts.PAT));

    public final Place place;
    public final int leans;
    public final Cost cost;
    /** For one that's no better than new. */
    public final double costs;

    Part(Place place, int leans, Cost cost, double costs) {
        this.place = place;
        this.leans = leans;
        this.cost = cost;
        this.costs = costs;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    int shows() {
        return SHOWS.getOrDefault(this, Acts.FEEL);
    }
}
