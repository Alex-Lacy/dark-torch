package darktorch.abyss;

import java.util.List;

/**
 * Chesed's rain, worked out from the map like everything else, so the server and every screen agree on where it falls.
 * None of it is the game's own weather. Drizzle falls from the underside of a weeping island as far as the next land;
 * a downpour falls from a storm's cloud.
 */
public final class AbyssWeather {
    private AbyssWeather() {}

    public enum Rain { NONE, DRIZZLE, DOWNPOUR }

    /** What falls in one column at a height: the kind, and the heights it falls between. */
    public record Fall(Rain rain, double from, double to) {
        static final Fall DRY = new Fall(Rain.NONE, 0, 0);
    }

    /** How far drizzle falls before it's lost in the air. */
    public static final double FALLS = 100;
    /** How long before a storm arrives the frogs go quiet, in ticks. */
    public static final int HUSH = 600;

    /** The rain at a virtual position. The islands and storms near it are passed in, since a caller asks about many columns at once. */
    public static Fall at(List<AbyssMap.Island> islands, List<AbyssMap.Storm> storms, double x, double y, double z) {
        double roof = Double.MAX_VALUE, floor = -Double.MAX_VALUE;
        AbyssMap.Island over = null;
        for (AbyssMap.Island i : islands) {
            int[] c = AbyssMap.column(i, x, z);
            if (c == null) continue;
            if (c[1] > y && c[1] < roof) {
                roof = c[1];
                over = i;
            }
            if (c[0] + 1 <= y + 0.5) floor = Math.max(floor, c[0] + 1);
        }
        for (AbyssMap.Storm s : storms) if (s.over(x, y, z) && roof > s.y() - 8) return new Fall(Rain.DOWNPOUR, Math.min(roof, s.y() + 10), Math.max(floor, s.y() - AbyssMap.STORM_DEEP));
        if (over != null && over.kind() == AbyssMap.Kind.RAIN && y > roof - FALLS) return new Fall(Rain.DRIZZLE, roof, Math.max(floor, roof - FALLS));
        return Fall.DRY;
    }

    static List<AbyssMap.Island> islands(AbyssMap map, double x, double y, double z, double wide) {
        return map.islands(AbyssMap.CHESED, x - wide, z - wide, x + wide, z + wide, y - 120, y + 160);
    }

    /** The rain on one virtual position now. */
    public static Rain on(AbyssMap map, double time, double x, double y, double z) {
        return at(islands(map, x, y, z, 1), map.storms(AbyssMap.CHESED, time, x, y, z, 1), x, y, z).rain;
    }
}
