package darktorch.abyss;

import org.jspecify.annotations.Nullable;

/**
 * A star of Chokmah lives and dies, and is born again: a small sun, a red giant that swallows the islands round it, a collapse, a supernova, a
 * neutron star that pulls at everything, a cinder, and dust that gathers and catches fire. Each keeps its own time. All of it is worked out from
 * the map and the clock and nothing else, so that the server, every client and the light agree with nothing being sent. Every number is a
 * starting value for Balance (abyss-build/star-life/star-life-spec.md).
 */
public final class StarLife {
    private StarLife() {}

    public enum Stage {
        STAR(50 * 1200), SWELLING(20 * 1200), GIANT(5 * 1200), COLLAPSE(200), NEUTRON(15 * 1200), INERT(5 * 1200), DUST(5 * 1200);

        /** How long it lasts, in ticks. */
        public final int length;

        Stage(int length) {
            this.length = length;
        }

        /** How far into a star's life it begins. */
        public int start() {
            int n = 0;
            for (Stage s : values()) if (s.ordinal() < ordinal()) n += s.length;
            return n;
        }
    }

    public static final int LIFE = Stage.DUST.start() + Stage.DUST.length;
    /** How big a giant gets, how far past its surface it burns, and how far any star's light reaches at the most. */
    public static final double GIANT = 64, HEAT = 32, LIGHT = 128;
    /** A star at rest burns this far from its middle and lights this far, and a flare burns further. */
    public static final double BURN = 24, LIT = 64, FLARE = 96;
    /** What a neutron star burns and lights, and how far it pulls. */
    public static final double DENSE = 8, GLIMMER = 24, PULL = 64;
    /** Past this only what's off the ground is pulled, or somebody standing still would slide all the way in. */
    public static final double FIRM = 40;
    /** Its pull, by the square of the distance: as strong as the world's own at 16 blocks. */
    private static final double WEIGHT = 0.08 * 16 * 16, MOST = 0.32;
    /** How far a supernova's blast goes, and in how many ticks. */
    public static final double BLAST = 128;
    public static final int BLOWN = 40;
    /** The three parts of the collapse: its surface falls in, a core burns alone, and everything stops. */
    public static final int FALLS = 80, CORE = 160;
    /** For how long a neutron star is failing before it goes out, and how big the cinder has grown when it catches fire. */
    public static final int FAILS = 2400;
    private static final double SEED = 1.4;

    /** Where a star is in its life: which stage, how many ticks into it, and how much of it is gone, 0 to 1. */
    public record Now(Stage stage, double in, double part) {
        public boolean is(Stage s) {
            return stage == s;
        }
    }

    /** How far a star is through its life at a time, in ticks. */
    private static double age(AbyssMap map, AbyssMap.Star s, double time) {
        double t = (time + map.starSet + Math.floorMod(s.hash() >>> 17, (long) LIFE)) % LIFE;
        return t < 0 ? t + LIFE : t;
    }

    public static Now now(AbyssMap map, AbyssMap.Star s, double time) {
        return at(age(map, s, time));
    }

    static Now at(double age) {
        for (Stage g : Stage.values()) {
            if (age < g.length) return new Now(g, age, age / g.length);
            age -= g.length;
        }
        return new Now(Stage.STAR, 0, 0);
    }

    private static double ease(double t) {
        t = Math.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    /** How far a neutron star is on its way out, 0 to 1. */
    public static double failing(Now n) {
        return n.is(Stage.NEUTRON) ? Math.clamp((n.in - Stage.NEUTRON.length + FAILS) / FAILS, 0, 1) : 0;
    }

    /** How big the body of it is. What's inside is swallowed. */
    public static double radius(AbyssMap.Star s, Now n) {
        return switch (n.stage) {
            case STAR -> s.r();
            case SWELLING -> lerp(s.r(), GIANT, ease(n.part));
            case GIANT -> GIANT;
            case COLLAPSE -> n.in < FALLS ? lerp(GIANT, 3, Math.pow(n.in / FALLS, 1.6)) : n.in < CORE ? lerp(3, 1.6, (n.in - FALLS) / (CORE - FALLS)) : Math.max(0.35, lerp(1.6, 0.35, (n.in - CORE) / 25));
            case NEUTRON -> 1;
            case INERT -> lerp(1, 0.8, ease(n.part * 4));
            case DUST -> n.part < 0.9 ? lerp(0.8, SEED, ease(n.part / 0.9)) : lerp(SEED, s.r(), ease((n.part - 0.9) * 10));
        };
    }

    /** How far from its middle everything burns, or 0. */
    public static double heat(AbyssMap.Star s, Now n, double time) {
        return switch (n.stage) {
            case STAR -> s.flare(time) >= 1 ? FLARE : BURN;
            case SWELLING -> radius(s, n) + lerp(BURN - s.r(), HEAT, n.part);
            case GIANT -> GIANT + HEAT;
            case COLLAPSE -> Math.max(DENSE, radius(s, n) + HEAT * radius(s, n) / GIANT);
            case NEUTRON -> DENSE;
            case INERT -> 0;
            case DUST -> n.part < 0.9 ? 0 : BURN * (n.part - 0.9) * 10;
        };
    }

    /**
     * How far it lights the land: fully this far, at all this far, and how brightly at the most. The game draws its brightest light white whatever
     * its colour is, so a big red star gives a little less, and what's near it is seen redder and brighter ({@code StarSky}). Land is drawn with its light in it, so both go in steps, and in the collapse
     * the light is only taken away at the end, the screen being dimmed until then.
     */
    public static double[] light(AbyssMap.Star s, Now n) {
        double full, far, most = 15;
        switch (n.stage) {
            case STAR -> {
                full = BURN;
                far = LIT;
            }
            case SWELLING -> {
                full = radius(s, n) + lerp(BURN - s.r(), HEAT, n.part);
                far = lerp(LIT, LIGHT, ease(n.part));
                most = Math.rint(lerp(15, 12, Math.min(1, n.part * 2)));
            }
            case GIANT, COLLAPSE -> {
                if (n.is(Stage.COLLAPSE) && n.in >= CORE) return new double[] {DENSE, GLIMMER, 15};
                full = GIANT + HEAT;
                far = LIGHT;
                most = 12;
            }
            case NEUTRON -> {
                full = DENSE * (1 - failing(n));
                far = GLIMMER * (1 - failing(n));
            }
            case DUST -> {
                double t = Math.max(0, (n.part - 0.9) * 10);
                full = BURN * t;
                far = LIT * t;
            }
            default -> {
                return new double[] {0, 0, 15};
            }
        }
        return new double[] {Math.rint(full / 4) * 4, Math.rint(far / 4) * 4, most};
    }

    /** The block light (0 to 15) so far from a star that lights so much. */
    public static int light(double[] lit, double d) {
        if (d >= lit[1]) return 0;
        if (d <= lit[0]) return (int) lit[2];
        double t = (d - lit[0]) / (lit[1] - lit[0]);
        return (int) Math.round((t < 0.5 ? 15 - 18 * t : 12 * (1 - t)) * lit[2] / 15);
    }

    /** How hard it pulls at something so far away, in blocks a tick for every tick. */
    public static double pull(Now n, double d) {
        double most = n.is(Stage.NEUTRON) ? Math.clamp((n.in - 160) / 200, 0, 1) : n.is(Stage.INERT) ? Math.clamp(1 - n.part * 3, 0, 1) : 0;
        return most <= 0 || d >= PULL || d < 0.5 ? 0 : most * Math.min(MOST, WEIGHT / (d * d)) * Math.min(1, (PULL - d) / 8);
    }

    /** The star that pulls at a place, or null. */
    public static AbyssMap.@Nullable Star pulling(AbyssMap map, double x, double y, double z, double time) {
        AbyssMap.Star s = map.nearestStar(AbyssMap.CHOKMAH, x, y, z, PULL);
        return s == null || pull(now(map, s, time), 1) <= 0 ? null : s;
    }

    /** Whether a place is in a star's fire now, or within so much of it. */
    public static boolean burns(AbyssMap map, double x, double y, double z, double margin) {
        return burning(map, x, y, z, margin, Double.NaN) != null;
    }

    /** The star whose fire a place is in, or within so much of, or null: the one that's deepest in it if there are two. With no time given it's now, and flares, which come and go too quickly, aren't counted. */
    public static AbyssMap.@Nullable Star burning(AbyssMap map, double x, double y, double z, double margin, double time) {
        double r = GIANT + HEAT + margin, deepest = 0;
        AbyssMap.Star found = null;
        for (AbyssMap.Star s : map.stars(AbyssMap.CHOKMAH, x - r, y - r, z - r, x + r, y + r, z + r)) {
            Now n = now(map, s, Double.isNaN(time) ? map.clock : time);
            double heat = n.is(Stage.STAR) && Double.isNaN(time) ? BURN : heat(s, n, time);
            double in = heat <= 0 ? 0 : heat + margin - AbyssMap.hypot(AbyssMap.hypot(s.x() - x, s.z() - z), s.y() - y);
            if (in > deepest) {
                deepest = in;
                found = s;
            }
        }
        return found;
    }

    /** How far into a flare it is, 0 to 1. Only a star at rest has them. */
    public static float flare(AbyssMap map, AbyssMap.Star s, double time) {
        return now(map, s, time).is(Stage.STAR) ? s.flare(time) : 0;
    }

    /** The biggest it has been at any time from one to another. */
    public static double most(AbyssMap map, AbyssMap.Star s, long from, long to) {
        if (to <= from) return radius(s, now(map, s, to));
        double age = age(map, s, from), end = age + (to - from);
        double giant = Stage.GIANT.start();
        if (age < giant ? end >= giant : age < giant + Stage.GIANT.length || end >= giant + LIFE) return GIANT;
        return Math.max(radius(s, at(age)), radius(s, at(end % LIFE)));
    }

    /** In how many ticks it will have swallowed what's so far from its middle: 0 if it has now, or -1 if it never will. */
    public static long until(AbyssMap map, AbyssMap.Star s, double d, long time) {
        if (d >= GIANT) return -1;
        double age = age(map, s, time);
        if (radius(s, at(age)) >= d) return 0;
        // It only grows in one stage, so that's looked through by halves.
        double from = Stage.SWELLING.start(), low = 0, high = 1;
        for (int k = 0; k < 24; k++) {
            double mid = (low + high) / 2;
            if (lerp(s.r(), GIANT, ease(mid)) >= d) high = mid;
            else low = mid;
        }
        double when = from + high * Stage.SWELLING.length;
        return (long) (when >= age ? when - age : when + LIFE - age);
    }
}
