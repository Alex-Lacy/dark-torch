package darktorch.garden.fledge;

import darktorch.garden.fledge.Course.Beat;
import darktorch.garden.fledge.Course.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The curves that birds fly: rounds, and the eighteen ways of coming down to a fist (spec 7 and 9). */
final class Ways {
    private Ways() {}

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
        return along(fine, startSpeed, endSpeed);
    }

    /** Straight from point to point. */
    private static Path along(List<Vec3> points, double startSpeed, double endSpeed) {
        double[] far = new double[points.size()];
        for (int i = 1; i < far.length; i++) far[i] = far[i - 1] + points.get(i).distanceTo(points.get(i - 1));
        double all = far[far.length - 1];
        return t -> {
            double at = eased(t, startSpeed, endSpeed) * all;
            int i = 1;
            while (i < far.length - 1 && far[i] < at) i++;
            double gap = far[i] - far[i - 1];
            return points.get(i - 1).lerp(points.get(i), gap <= 0 ? 0 : Mth.clamp((at - far[i - 1]) / gap, 0, 1));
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

    /** Ticks it tucks its wings in for, always, so that they can snap wide after it. */
    static final int TUCK = 6;
    /** After the window shuts, it goes by and up. */
    static final int GOES_BY = 13;
    /** How far off its wings open, and how near it has come when they shut (blocks). */
    private static final double FLARE_FAR = 3, FLARE_NEAR = 0.8, PAST = 0.6;
    /** The fist is this far in front of whoever holds it. */
    private static final double AHEAD = 1.5;

    /**
     * One way down to a fist (or a perch), in ticks from its start.
     *
     * @param opens when its wings snap wide
     * @param closes when they shut again
     * @param beats what it does until they open
     */
    record Approach(Manoeuvre how, Vec3 start, int opens, int closes, List<Beat> beats, Path path) {
        /** To the end of going by. */
        int ticks() {
            return closes + GOES_BY;
        }

        /** Where it is at a tick. */
        Vec3 at(double tick) {
            return path.at(tick / ticks());
        }
    }

    /** Whether it begins high over whoever it comes to, where they may not be looking: its shadow goes before it. */
    static boolean overhead(Manoeuvre how) {
        return switch (how) {
            case DROP, STALL, ASHFALL, VERDICT, SECOND_LIFE -> true;
            default -> false;
        };
    }

    /** The ways down are laid out from the fist: so far toward the side it comes from, so far to the left of whoever faces that way, and so far up. */
    private record Bearings(Vec3 fist, Vec3 side, Vec3 left) {
        Vec3 at(double out, double aside, double up) {
            return fist.add(side.scale(out)).add(left.scale(aside)).add(0, up, 0);
        }
    }

    /** A way put together out of stretches, each beginning where the last ended. */
    private static final class Sketch {
        private final List<Path> paths = new ArrayList<>();
        private final List<Integer> ends = new ArrayList<>();
        private final List<Beat> beats = new ArrayList<>();
        private int ticks;

        Sketch add(Act act, double long_, Path path) {
            int n = Math.max(2, (int) Math.round(long_));
            if (beats.isEmpty() || beats.getLast().act() != act) beats.add(new Beat(ticks, act));
            paths.add(path);
            ticks += n;
            ends.add(ticks);
            return this;
        }

        /** Its wings go in shortly before they open. */
        Sketch tuck() {
            if (beats.getLast().act() != Act.STOOP) beats.add(new Beat(ticks - TUCK, Act.STOOP));
            return this;
        }

        Vec3 at(double tick) {
            int i = 0;
            while (i < ends.size() - 1 && ends.get(i) <= tick) i++;
            int from = i == 0 ? 0 : ends.get(i - 1);
            return paths.get(i).at(Mth.clamp((tick - from) / (ends.get(i) - from), 0, 1));
        }
    }

    /** From one place to another, drawn over toward a third; above 1, faster and faster. */
    private static Path bend(Vec3 from, Vec3 over, Vec3 to, double hurries) {
        return t -> {
            double s = Math.pow(t, hurries), r = 1 - s;
            return from.scale(r * r).add(over.scale(2 * r * s)).add(to.scale(s * s));
        };
    }

    private static Path line(Vec3 from, Vec3 to, double hurries) {
        return t -> from.lerp(to, Math.pow(t, hurries));
    }

    /** Held in one place on beating wings. */
    private static Path hover(Vec3 at) {
        return t -> at.add(0, 0.2 * Math.sin(t * Mth.TWO_PI * 2), 0);
    }

    /**
     * @param to the fist
     * @param side from the fist to the side it comes from, level, one block long
     * @param ground the height of the ground there
     * @param dive how long a plain dive is: the others are longer or shorter with it
     * @param share how much of the usual distance there's room for
     */
    static Approach approach(Manoeuvre how, Vec3 to, Vec3 side, double ground, int dive, double share) {
        Bearings f = new Bearings(to, side, new Vec3(side.z, 0, -side.x));
        Sketch w = new Sketch();
        double k = share, slow = dive / (double) Numbers.DIVE_TICKS[0];
        Vec3 open = f.at(FLARE_FAR, 0.3, 0.7), near = f.at(FLARE_NEAR, 0, 0.1), past = side;
        switch (how) {
            // A curved dive from the front, steep and then levelling out.
            case STOOP -> {
                Vec3 start = f.at(9 * k, 2.2 * k, 5.6 * k), over = f.at(FLARE_FAR + 2.4 * k, 1.9 * k, 0.7), set = start.lerp(over, 0.09);
                w.add(Act.STOOP, TUCK, line(start, set, 2)).add(Act.STOOP, dive, bend(set, over, open, 1.6));
            }
            // Small circles overhead, and then straight down.
            case DROP -> {
                Vec3 start = f.at(0.6, 0, 13 * k), set = start.add(0, -0.4, 0);
                open = f.at(0.35, 0, FLARE_FAR);
                near = f.at(0.25, 0, FLARE_NEAR);
                w.add(Act.ROUND, 16, t -> start.add(f.left.scale(Math.sin(Mth.TWO_PI * t) * 0.9)).add(side.scale((1 - Math.cos(Mth.TWO_PI * t)) * 0.5)))
                        .add(Act.STOOP, TUCK, line(start, set, 2)).add(Act.STOOP, dive, line(set, open, 1.7));
            }
            // Low along the ground, rising late.
            case SKIM -> {
                double low = Math.min(ground + 0.45, to.y - 0.3) - to.y;
                Vec3 start = f.at(13 * k, 0, low);
                open = f.at(FLARE_FAR, 0, low + 0.25);
                near = f.at(FLARE_NEAR, 0, -0.1);
                w.add(Act.STOOP, TUCK + dive * 5 / 4.0, bend(start, f.at(FLARE_FAR + 3, 0, low - 0.15), open, 1.3));
            }
            // Hangs high up in front of them, beating, for longer than they'd like, and then falls.
            case STALL -> {
                Vec3 start = f.at(9 * k, 0, 6 * k), top = f.at(4.4 * k + 0.6, 0, 7.5 * k);
                w.add(Act.ROUND, 12 * slow, bend(start, f.at(7 * k, 0, 7.8 * k), top, 0.8)).add(Act.HOVER, 34 * slow, hover(top))
                        .add(Act.STOOP, TUCK, line(top, top.add(0, -0.3, 0), 2)).add(Act.STOOP, 13 * slow, bend(top.add(0, -0.3, 0), f.at(4.4 * k + 0.4, 0, 0.8), open, 1.5));
            }
            // Twice round them, closer and closer.
            case SPIRAL -> {
                Vec3 them = f.at(-AHEAD, 0, 0);
                w.add(Act.SAIL, 84 * Math.max(slow, 0.75), t -> {
                    double angle = -(1 - t) * 2 * Mth.TWO_PI, r = Mth.lerp(t, 9 * k, FLARE_FAR + AHEAD), h = Mth.lerp(t, 4 * k, 0.7);
                    return them.add(side.scale(Math.cos(angle) * r)).add(f.left.scale(Math.sin(angle) * r)).add(0, h, 0);
                }).tuck();
                open = f.at(FLARE_FAR, 0, 0.7);
            }
            // Down like a stoop, and stops dead halfway with its wings shut. Then it goes on.
            case HANG -> {
                Vec3 start = f.at(11 * k, 1.4 * k, 7.5 * k), over = f.at(FLARE_FAR + 3 * k, 1.2 * k, 1.6 * k);
                Path whole = bend(start, over, open, 1);
                Vec3 half = whole.at(0.5);
                w.add(Act.STOOP, TUCK + 11 * slow, t -> whole.at(0.5 * Math.pow(t, 1.5))).add(Act.STOOP, 16, t -> half).add(Act.STOOP, 10 * slow, t -> whole.at(0.5 + 0.5 * Math.pow(t, 1.5)));
            }
            // Sinks as slowly as ash, from side to side a little, wings still.
            case ASHFALL -> {
                w.add(Act.SAIL, 88 * slow, t -> f.at(Mth.lerp(t, 6 * k, FLARE_FAR), 0.3 + Math.sin(t * Math.PI * 4) * 1.1 * (1 - t), Mth.lerp(t, 9 * k, 0.7))).tuck();
            }
            // A wide flat arc from one side of the sky to the other, and then it cuts in.
            case SHOOTING_STAR -> {
                Vec3 turns = f.at(8.5 * k, -6 * k, 3.4 * k);
                w.add(Act.SAIL, 30 * Math.max(slow, 0.85), through(List.of(f.at(9 * k, 14 * k, 5.6 * k), f.at(11.5 * k, 7 * k, 5 * k), f.at(11 * k, 0, 4.2 * k), turns), 1, 1))
                        .add(Act.STOOP, 9 * Math.max(slow, 0.85), bend(turns, f.at(5.5, -4 * k, 0.9), open, 1.1));
            }
            // From far off, dead level, with not one beat.
            case HUSH -> w.add(Act.SAIL, 62 * slow, line(f.at(22 * k, 0.3, 0.7), open, 1)).tuck();
            // Down like a stoop, away again, and only then in earnest.
            case FALSE_START -> {
                Vec3 start = f.at(9 * k, 2.2 * k, 5.6 * k), turns = f.at(5, 1.1, 1.3), again = f.at(9.5 * k, -1.5 * k, 4 * k);
                w.add(Act.STOOP, TUCK + 16 * slow, bend(start, f.at(FLARE_FAR + 3 * k + 1, 1.9 * k, 1.2), turns, 1.5))
                        .add(Act.ROUND, 34 * slow, through(List.of(turns, f.at(5.2, 3.2 * k + 0.6, 2), f.at(8.5 * k, 6 * k, 4.2 * k), f.at(11 * k, 2.5 * k, 5 * k), again), 0.9, 0.9))
                        .add(Act.STOOP, 14 * slow, bend(again, f.at(FLARE_FAR + 2.4 * k, -1 * k, 0.8), open, 1.4));
            }
            // From side to side, each swing narrower than the last.
            case SQUALL -> w.add(Act.ROUND, 68 * slow, t -> f.at(Mth.lerp(t, 16 * k, FLARE_FAR), 0.3 + Math.sin(t * Mth.TWO_PI * 2) * 5 * k * Math.pow(1 - t, 0.7), Mth.lerp(t, 3 * k, 0.7))).tuck();
            // Up from one side to high on the other, waits there, and comes down in one slanting line.
            case VERDICT -> {
                Vec3 top = f.at(7.5 * k, 7 * k, 8 * k), set = top.lerp(open, 0.03);
                w.add(Act.ROUND, 28 * slow, bend(f.at(7 * k, -7 * k, 0.8), f.at(8.5 * k, 4 * k, 2 * k), top, 0.9)).add(Act.HOVER, 14 * slow, hover(top))
                        .add(Act.STOOP, TUCK, line(top, set, 2)).add(Act.STOOP, 13 * slow, line(set, open, 1.5));
            }
            // By on one side of them, round behind, and back on the other.
            case MIRROR -> {
                Vec3 behind = f.at(-7 * k - AHEAD, -5 * k, 1.8 * k), in = side.scale(-0.6).add(f.left.scale(-0.8));
                open = to.add(in.scale(FLARE_FAR)).add(0, 0.7, 0);
                near = to.add(in.scale(FLARE_NEAR)).add(0, 0.1, 0);
                past = in;
                w.add(Act.ROUND, 54 * slow, through(List.of(f.at(13 * k, 2.6, 2.4 * k), f.at(4, 2.4, 0.9), f.at(-AHEAD - 1, 2.4, 0.9), f.at(-6 * k - AHEAD, 1.6 * k, 2 * k), f.at(-9 * k - AHEAD, -2 * k, 2.4 * k), behind), 1, 1))
                        .add(Act.STOOP, 10 * slow, bend(behind, to.add(in.scale(FLARE_FAR + 2 * k)).add(0, 0.8, 0), open, 1.2));
            }
            // Over and over down out of the sky as if it were lost, and opens just over the ground.
            case SECOND_LIFE -> {
                double low = Math.min(ground + 0.5, to.y - 0.3) - to.y;
                open = f.at(FLARE_FAR - 0.3, 0, low);
                near = f.at(FLARE_NEAR, 0, -0.1);
                Vec3 top = f.at(6 * k, 1 * k, 9 * k), end = open;
                w.add(Act.ROUND, 10 * slow, bend(f.at(10 * k, 2 * k, 8.4 * k), f.at(8 * k, 1.5 * k, 9.2 * k), top, 1)).add(Act.TUMBLE, 34 * slow, t -> {
                    double wide = 0.7 * Math.sin(Math.PI * t), angle = t * Mth.TWO_PI * 2.5;
                    return top.lerp(end, t).add(0, (end.y - top.y) * (Math.pow(t, 1.5) - t), 0).add(side.scale(Math.cos(angle) * wide)).add(f.left.scale(Math.sin(angle) * wide));
                });
            }
            // As if between walls: along, a square corner, along.
            case CORRIDOR -> {
                open = f.at(FLARE_FAR, 0, 0.7);
                w.add(Act.ROUND, 62 * slow, along(List.of(f.at(14 * k, -4 * k, 1.4), f.at(14 * k, 6 * k, 1.4), f.at(9.5 * k, 6 * k, 1.2), f.at(9.5 * k, -4.5 * k, 1.1), f.at(5 * k + 1, -4.5 * k, 0.9), f.at(5 * k + 1, 0, 0.8), open), 1, 1)).tuck();
            }
            // Up and down twice, and near enough the first time to fool somebody.
            case TIDE -> w.add(Act.ROUND, 80 * slow, t -> f.at(FLARE_FAR + 11 * k * Math.pow(1 - t, 1.6), 0.3, 0.7 + 4.6 * k * (1 - Math.cos(t * Mth.TWO_PI * 2)) / 2)).tuck();
            // Comes down on the ground, short of them, stands there, and hops the rest.
            case LANDFALL -> {
                open = f.at(2.6, 0, ground + 0.02 - to.y);
                Vec3 lands = open;
                near = f.at(FLARE_NEAR, 0, 0);
                w.add(Act.SAIL, 30 * slow, bend(f.at(11 * k, 1.5 * k, 5 * k), f.at(5.2 * k + 0.6, 0.6 * k, lands.y - to.y + 0.7), lands, 0.85)).add(Act.LAND, 26 * slow, t -> lands);
            }
            // Straight in and slowly.
            case HOMECOMING -> w.add(Act.ROUND, 60 * slow, line(f.at(16 * k, 0.3, 2.4 * k), open, 1)).tuck();
        }
        int opens = w.ticks, closes = opens + (how == Manoeuvre.HOMECOMING ? Numbers.WINDOW_TICKS_HOMECOMING : Numbers.WINDOW_TICKS), all = closes + GOES_BY;
        Vec3 out = open, in = near, away = past.scale(-1), left = new Vec3(past.z, 0, -past.x);
        Path goesBy = through(List.of(near, to.add(left.scale(-PAST)).add(0, how == Manoeuvre.DROP ? -0.3 : 0.1, 0), to.add(away.scale(3)).add(left.scale(-1.1)).add(0, 0.7, 0),
                to.add(away.scale(6)).add(left.scale(-2.4)).add(0, 3.6, 0)), 0.7, 0.8);
        Path path = t -> {
            double tick = t * all;
            if (tick < opens) return w.at(tick);
            if (tick < closes) {
                double left_ = 1 - (tick - opens) / (closes - opens);
                return out.lerp(in, 1 - left_ * left_);
            }
            return goesBy.at((tick - closes) / GOES_BY);
        };
        return new Approach(how, w.at(0), opens, closes, List.copyOf(w.beats), path);
    }
}
