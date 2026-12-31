package darktorch.garden.makeshift.play.more;

import java.util.Map;
import java.util.TreeMap;

/** The numbers of what a makeshift marked puff, fan, laurel, moon or root is seen doing, 230 to 249, and how many ticks each lasts. */
public final class MarksTwoActs {
    private MarksTwoActs() {}

    /** Fan: walking with its mitts spread, showing one side and then the other, and looking on. */
    public static final int STRUTS = 230, SHOWS = 231, WATCHES = 232;
    /** Laurel: cheering somebody, joining in with that, and clapping for its owner. */
    public static final int CHEERS = 233, JOINS = 234, CLAPS = 235;
    /** Moon: a leap, looking up when there's nowhere higher to go, and what the one being leapt over does. */
    public static final int LEAPS = 236, MOONS = 237, DUCKS = 238;
    /** Root: going down, down, being pulled at, and coming out. */
    public static final int PLANTS = 239, PLANTED = 240, TUGGED = 241, OUT = 242;
    /** And those who pull at it: holding on, pulling, having had enough, and going over backward when it gives. */
    public static final int HOLDS_ON = 243, TUGS = 244, TIRED = 245, FALLS = 246;
    /** Root on hard ground: taps it, and sits. */
    public static final int TAPS = 247;
    /** Puff: a puff under somebody else, and one under itself. */
    public static final int BLOWS = 248, POPS = 249;

    /** Ticks down before leaving the ground, in the air, and coming to rest, for a leap and for a pop. */
    public static final int CROUCH = 8, LEAP_FLIGHT = 30, POP_FLIGHT = 36, SETTLE = 8;
    /** Ticks into it that a puff goes off under somebody. */
    public static final int BLOWN = 10;

    /** 0 lasts until something ends it. */
    public static final Map<Integer, Integer> LENGTHS = Map.ofEntries(
            Map.entry(STRUTS, 0), Map.entry(SHOWS, 48), Map.entry(WATCHES, 0),
            Map.entry(CHEERS, 48), Map.entry(JOINS, 30), Map.entry(CLAPS, 30),
            Map.entry(LEAPS, CROUCH + LEAP_FLIGHT + SETTLE), Map.entry(MOONS, 50), Map.entry(DUCKS, 40),
            Map.entry(PLANTS, 30), Map.entry(PLANTED, 0), Map.entry(TUGGED, 0), Map.entry(OUT, 30),
            Map.entry(HOLDS_ON, 0), Map.entry(TUGS, 0), Map.entry(TIRED, 60), Map.entry(FALLS, 44),
            Map.entry(TAPS, 60), Map.entry(BLOWS, 26), Map.entry(POPS, CROUCH + POP_FLIGHT + SETTLE));

    /** For the command that shows one. */
    static final Map<String, Integer> BY_NAME = new TreeMap<>(Map.ofEntries(
            Map.entry("struts", STRUTS), Map.entry("shows", SHOWS), Map.entry("watches", WATCHES), Map.entry("cheers", CHEERS), Map.entry("joins", JOINS), Map.entry("claps", CLAPS),
            Map.entry("leaps", LEAPS), Map.entry("moons", MOONS), Map.entry("ducks", DUCKS), Map.entry("plants", PLANTS), Map.entry("planted", PLANTED), Map.entry("tugged", TUGGED),
            Map.entry("out", OUT), Map.entry("holds_on", HOLDS_ON), Map.entry("tugs", TUGS), Map.entry("tired", TIRED), Map.entry("falls", FALLS), Map.entry("taps", TAPS),
            Map.entry("blows", BLOWS), Map.entry("pops", POPS)));

    /** In the ground, all but its head. */
    public static boolean planted(int act) {
        return act == PLANTED || act == TUGGED;
    }

    /** One that lasts until whoever is in charge of it says otherwise. */
    static boolean lasts(int act) {
        return LENGTHS.getOrDefault(act, 1) == 0;
    }
}
