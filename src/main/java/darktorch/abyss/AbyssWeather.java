package darktorch.abyss;

import java.util.List;

/**
 * Chesed's rain, worked out from the map like everything else, so the server and every screen agree on where it falls.
 * None of it is the game's own weather. Drizzle falls from the underside of a weeping island as far as the next land;
 * some of those weep oil instead. A downpour falls from a storm's cloud.
 */
public final class AbyssWeather {
    private AbyssWeather() {}

    public enum Rain { NONE, DRIZZLE, DOWNPOUR, OIL }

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
        boolean calm = false;
        for (AbyssMap.Storm s : storms) calm |= s.shelters(x, y, z, 0);
        if (!calm) for (AbyssMap.Storm s : storms) if (s.over(x, y, z) && roof > s.y() - 8) return new Fall(Rain.DOWNPOUR, Math.min(roof, s.y() + 10), Math.max(floor, s.y() - AbyssMap.STORM_DEEP));
        if (over != null && oily(over) && dry(over, storms)) return Fall.DRY;
        if (over != null && over.kind() == AbyssMap.Kind.RAIN && y > roof - FALLS) return new Fall(oily(over) ? Rain.OIL : Rain.DRIZZLE, roof, Math.max(floor, roof - FALLS));
        return Fall.DRY;
    }

    /** Whether a weeping island weeps oil: about one in four of all the kinds. */
    public static boolean oily(AbyssMap.Island i) {
        return i.kind() == AbyssMap.Kind.RAIN && AbyssMap.unit(i.hash(), 90) < 0.3;
    }

    /** The oil stops for as long as there's a storm over any of its island. */
    public static boolean dry(AbyssMap.Island i, List<AbyssMap.Storm> storms) {
        return clear(i, storms) < 0;
    }

    /** How far the nearest storm is from being over any of an island. Less than nothing if it is. */
    public static double clear(AbyssMap.Island i, List<AbyssMap.Storm> storms) {
        double clear = Double.MAX_VALUE;
        for (AbyssMap.Storm s : storms) if (Math.abs(s.y() - i.y()) < 160) {
            double off = Math.hypot(s.x() - i.x(), s.z() - i.z());
            clear = Math.min(clear, Math.max(off - s.r(), s.eye() - off) - i.r());
        }
        return clear;
    }

    /** Far enough out to know of any storm over any island that's overhead here. */
    private static final double ISLAND = 90;

    static List<AbyssMap.Island> islands(AbyssMap map, double x, double y, double z, double wide) {
        return map.islands(AbyssMap.CHESED, x - wide, z - wide, x + wide, z + wide, y - 120, y + 160);
    }

    /** The rain on one virtual position now. */
    public static Rain on(AbyssMap map, double time, double x, double y, double z) {
        return at(islands(map, x, y, z, 1), map.storms(AbyssMap.CHESED, time, x, y, z, ISLAND), x, y, z).rain;
    }
}
