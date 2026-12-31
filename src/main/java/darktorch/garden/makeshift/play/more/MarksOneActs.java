package darktorch.garden.makeshift.play.more;

import java.util.Map;

/** The numbers of what the marks wave, flame, crown, wheel, oar and rain have a makeshift seen doing, and how many ticks each lasts. */
public final class MarksOneActs {
    private MarksOneActs() {}

    /** In the water: swims round and round, or stands on the bottom and looks up. */
    public static final int PADDLES = 190, UNDER = 191;
    /** From the edge, a foot through the water; and across the top of it, frozen in its push. */
    public static final int KICKS = 192, SKATES = 193;
    /** With no water anywhere, a mitt out for rain. Both mitts through the water at somebody. */
    public static final int HOPES = 194, SPRAYS = 195;
    /** Sits by something warm with its mitts out, or, with ice for a belly, fans itself. With nothing warm, rubs its mitts and blows on them. */
    public static final int WARMS = 196, FANS = 197, RUBS = 198;
    /** Both arms, at somebody it wants over there. */
    public static final int SHOOS = 199;
    /** A nod to whatever is nearest. */
    public static final int NODS = 200;
    /** Over and over on its mitts and its feet, and then up with its arms out. Having watched that go round it: dizzy. */
    public static final int WHEELS = 201, LANDS = 202, DIZZY = 203;
    /** Sits and rows, on the ground or on the water. */
    public static final int ROWS = 204;
    /** Rained on by somebody else's cloud: its soot runs, and it shakes. */
    public static final int DRIPS = 205;

    /** Ticks into a kick, a spray and a shooing that it gets to where it was going. */
    public static final int KICKED = 9, SPRAYED = 6, SHOOED = 5;
    /** Ticks for one turn of a cartwheel, for one stroke of the oar, and strokes from one look over its shoulder to the next. */
    public static final int TURN = 32, STROKE = 20, LOOKS = 3;
    /** Ticks into {@link #DRIPS} that it starts to shake. */
    public static final int SHAKES = 26;

    public static final Map<Integer, Integer> LENGTHS = Map.ofEntries(Map.entry(PADDLES, 0), Map.entry(UNDER, 0), Map.entry(KICKS, 22), Map.entry(SKATES, 0), Map.entry(HOPES, 60), Map.entry(SPRAYS, 18),
            Map.entry(WARMS, 0), Map.entry(FANS, 0), Map.entry(RUBS, 60), Map.entry(SHOOS, 18), Map.entry(NODS, 24), Map.entry(WHEELS, 0), Map.entry(LANDS, 20), Map.entry(DIZZY, 40), Map.entry(ROWS, 0),
            Map.entry(DRIPS, 40));
}
