package darktorch.garden.fledge;

import darktorch.garden.fledge.Course.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The curves that birds fly: rounds, and the ways of coming down to a fist (spec 7 and 9). Only {@link Manoeuvre#STOOP}, {@link Manoeuvre#DROP} and {@link Manoeuvre#SKIM} have ways of their own yet. */
final class Ways {
    private Ways() {}

    static final Vec3 UP = new Vec3(0, 1, 0);
    /** Points looked at between two that a curve goes through, to know how long it is. */
    private static final int FINE = 12;

    /** A smooth curve through some points, at an even speed, but starting and ending at these shares of it. */
    static Path through(List<Vec3> points, double startSpeed, double endSpeed) {
        List<Vec3> fine = new ArrayList<>();
        for (int i = 0; i + 1 < points.size(); i++) {
            Vec3 b = points.get(i), c = points.get(i + 1);
            // Past the ends it goes straight on.
            Vec3 a = i > 0 ? points.get(i - 1) : b.add(b.subtract(c)), d = i + 2 < points.size() ? points.get(i + 2) : c.add(c.subtract(b));
            for (int n = 0; n < FINE; n++) fine.add(Course.between(a, b, c, d, (double) n / FINE));
        }
        fine.add(points.getLast());
        double[] far = new double[fine.size()];
        for (int i = 1; i < far.length; i++) far[i] = far[i - 1] + fine.get(i).distanceTo(fine.get(i - 1));
        double all = far[far.length - 1];
        return t -> {
            double at = eased(t, startSpeed, endSpeed) * all;
            int i = 1;
            while (i < far.length - 1 && far[i] < at) i++;
            double gap = far[i] - far[i - 1];
            return fine.get(i - 1).lerp(fine.get(i), gap <= 0 ? 0 : Mth.clamp((at - far[i - 1]) / gap, 0, 1));
        };
    }

    static double length(List<Vec3> points) {
        double all = 0;
        for (int i = 1; i < points.size(); i++) all += points.get(i).distanceTo(points.get(i - 1));
        return all;
    }

    /** Speeds up over the first quarter and slows down over the last, from and to these shares of its full speed. */
    private static double eased(double t, double from, double to) {
        double q = 0.25, whole = q * (from + 1) / 2 + (1 - 2 * q) + q * (to + 1) / 2, gone;
        if (t < q) gone = t * (from + (1 - from) * t / q / 2);
        else gone = q * (from + 1) / 2 + Math.min(t, 1 - q) - q;
        if (t > 1 - q) {
            double x = t - (1 - q);
            gone += x * (1 - (1 - to) * x / q / 2);
        }
        return gone / whole;
    }

    /** Round somebody from one side of them to another, keeping its distance, and coming to this height. */
    static List<Vec3> round(Vec3 middle, Vec3 from, Vec3 to) {
        List<Vec3> out = new ArrayList<>();
        out.add(from);
        double a = Math.atan2(from.z - middle.z, from.x - middle.x), b = Math.atan2(to.z - middle.z, to.x - middle.x);
        double turn = Mth.wrapDegrees((float) Math.toDegrees(b - a)) * Mth.DEG_TO_RAD;
        double r0 = Math.max(4, from.subtract(middle).horizontalDistance()), r1 = to.subtract(middle).horizontalDistance();
        int n = (int) Math.ceil(Math.abs(turn) / 0.8);
        for (int i = 1; i < n; i++) {
            double s = (double) i / n, angle = a + turn * s, r = Mth.lerp(s, r0, Math.max(r1, 6)) + Math.sin(Math.PI * s);
            out.add(new Vec3(middle.x + Math.cos(angle) * r, Mth.lerp(s, from.y, to.y) + Math.sin(Math.PI * s) * 1.2, middle.z + Math.sin(angle) * r));
        }
        out.add(to);
        return out;
    }

    // ---- Coming down ----

    /** Ticks it tucks its wings in for; and how long a drop hangs overhead before that. */
    static final int TUCK = 6, HANGS = 16;
    /** After the window shuts, it goes by and up. */
    static final int GOES_BY = 13;
    /** How far off its wings open, and how near it has come when they shut (blocks). */
    private static final double FLARE_FAR = 3, FLARE_NEAR = 0.8, PAST = 0.6;
    private static final double STOOP_OUT = 9, STOOP_UP = 5.6, FARTHER = 2, DROP_UP = 13, SKIM_OUT = 13;

    /** One way down to a fist (or a perch), in ticks from its start. */
    record Approach(Manoeuvre how, Vec3 start, int opens, int closes, Path path) {
        /** To the end of going by. */
        int ticks() {
            return closes + GOES_BY;
        }
    }

    /**
     * @param to the fist
     * @param side from the fist to the side it comes from, level, one block long
     * @param ground the height of the ground it skims
     * @param share how much of the usual distance there's room for
     * @param farther 0, or more for each time it was caught
     */
    static Approach approach(Manoeuvre how, Vec3 to, Vec3 side, double ground, int dive, int window, double share, int farther) {
        // To the left of whoever looks at it coming. It starts there, and goes by on the left.
        Vec3 left = new Vec3(side.z, 0, -side.x);
        double more = 1 + farther * FARTHER / STOOP_OUT;
        Vec3 near, open, start, over;
        int hangs = 0;
        switch (how) {
            case DROP -> {
                hangs = HANGS;
                start = to.add(side.scale(0.6)).add(0, DROP_UP * share * more, 0);
                open = to.add(side.scale(0.35)).add(0, FLARE_FAR, 0);
                over = start.lerp(open, 0.5);
                near = to.add(side.scale(0.25)).add(0, FLARE_NEAR, 0);
            }
            case SKIM -> {
                dive = dive * 5 / 4;
                double low = Math.min(ground + 0.45, to.y - 0.3);
                start = to.add(side.scale(SKIM_OUT * share * more)).multiply(1, 0, 1).add(0, low, 0);
                open = to.add(side.scale(FLARE_FAR)).multiply(1, 0, 1).add(0, low + 0.25, 0);
                over = to.add(side.scale(FLARE_FAR + 3)).multiply(1, 0, 1).add(0, low - 0.15, 0);
                near = to.add(side.scale(FLARE_NEAR)).add(0, -0.1, 0);
            }
            default -> {
                start = to.add(side.scale(STOOP_OUT * share * more)).add(left.scale(2.2 * share)).add(0, STOOP_UP * share * more, 0);
                open = to.add(side.scale(FLARE_FAR)).add(left.scale(0.3)).add(0, 0.7, 0);
                // It falls steeply and then levels out.
                over = to.add(side.scale(FLARE_FAR + 2.4 * share)).add(left.scale(1.9 * share)).add(0, 0.7, 0);
                near = to.add(side.scale(FLARE_NEAR)).add(0, 0.1, 0);
            }
        }
        int tucked = hangs + TUCK, opens = tucked + dive, closes = opens + window, all = closes + GOES_BY, hung = hangs, dives = dive;
        Vec3 set = how == Manoeuvre.DROP ? start.add(0, -0.4, 0) : start.lerp(over, 0.09);
        Vec3 by = to.add(left.scale(-PAST)).add(0, how == Manoeuvre.DROP ? -0.3 : 0.1, 0), away = side.scale(-1);
        Path goesBy = through(List.of(near, by, to.add(away.scale(3)).add(left.scale(-1.1)).add(0, 0.7, 0), to.add(away.scale(6)).add(left.scale(-2.4)).add(0, 3.6, 0)), 0.7, 0.8);
        Path path = t -> {
            double tick = t * all;
            if (tick < hung) {
                // Small circles overhead, ending where it started.
                double angle = Mth.TWO_PI * tick / hung;
                return start.add(left.scale(Math.sin(angle) * 0.9)).add(side.scale((1 - Math.cos(angle)) * 0.5));
            }
            if (tick < tucked) return start.lerp(set, square((tick - hung) / TUCK));
            if (tick < opens) {
                double s = Math.pow((tick - tucked) / dives, how == Manoeuvre.SKIM ? 1.15 : 1.6), r = 1 - s;
                return set.scale(r * r).add(over.scale(2 * r * s)).add(open.scale(s * s));
            }
            if (tick < closes) return open.lerp(near, 1 - square(1 - (tick - opens) / window));
            return goesBy.at((tick - closes) / GOES_BY);
        };
        return new Approach(how, start, opens, closes, path);
    }

    private static double square(double x) {
        return x * x;
    }
}
