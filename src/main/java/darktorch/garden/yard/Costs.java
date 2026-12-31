package darktorch.garden.yard;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;

/** What {@link YardChild#cost} comes to in the games (The Yard, section 8), and what a few parts add to a slide. */
final class Costs {
    private Costs() {}

    /** Whoever has been in the pond with a paper hat on, till she's next down a slide. */
    private static final Map<YardChild, Boolean> SOAKED = new WeakHashMap<>();
    private static final double STAR = 1, PAPER = 1.5;

    /** Ticks before she joins a game that's there. */
    static int late(YardChild c) {
        return (int) Math.round(20 * c.cost(Part.Cost.LATE));
    }

    /** Ticks sooner that she's found when she hides. A scarf only gives her away by day. */
    static int found(YardChild c, boolean day) {
        return !day && c.wears(Part.SCARF) ? 0 : (int) Math.round(20 * c.cost(Part.Cost.FOUND));
    }

    static boolean climbs(YardChild c) {
        return c.cost(Part.Cost.HANDS_FULL) == 0;
    }

    /** Ticks more that something on her head keeps her in the pond. */
    static int sinks(YardChild c) {
        return (int) Math.round(20 * c.cost(Part.Cost.SINKS));
    }

    /** How she counts as being built: with a grey apple in her hand, nearer the middle than she looks. */
    static int build(YardChild c) {
        int lean = c.leaning(), less = (int) Math.round(c.cost(Part.Cost.BUILD));
        return Integer.signum(lean) * Math.max(0, Math.abs(lean) - less);
    }

    static void soaks(YardChild c) {
        if (c.wears(Part.PAPER_HAT)) SOAKED.put(c, true);
    }

    /** Blocks further off the foot of a slide for what's on her head, or on the slide. It's only asked as she goes. */
    static double flies(YardChild c, ServerLevel level, Playthings.Slide s) {
        double far = Plays.lifted(level, s);
        if (c.wears(Part.STAR_WREATH) && level.isDarkOutside()) far += STAR + c.reach(Part.STAR_WREATH);
        if (c.wears(Part.PAPER_HAT)) {
            far += PAPER + c.reach(Part.PAPER_HAT);
            if (SOAKED.remove(c) != null) far -= c.cost(Part.Cost.WET);
        }
        return far;
    }

    static void clear() {
        SOAKED.clear();
    }
}
