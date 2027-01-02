package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Family;
import net.minecraft.world.phys.Vec3;

/**
 * How a head goes through the air, a tick at a time, by what it is made of. Whatever draws it, whoever runs under it and whoever aims it all use
 * this, so that they agree. Glass and paper bend to one side, a head of stars hangs for a moment at the top, and paper and dream come down slowly.
 */
final class HeadFlight {
    /** What a head falls at each tick, and what each weight adds: wool floats, metal drops. Then the part of that some fall at. */
    private static final double FALLS = 0.032, HEAVIER = 0.003, PAPER_FALLS = 0.6, DREAM_FALLS = 0.75;
    /** Blocks a tick, each tick, to one side. */
    private static final double GLASS_BENDS = 0.006, PAPER_BENDS = 0.004;
    /** Ticks a head of stars stays at the top, and how much of its way over the ground it still makes meanwhile. */
    static final int HANGS = 10;
    private static final double HANGING = 0.25;
    /** A throw this short bends less, so that it can still get there: at most this much of the way is sideways. */
    private static final double MOST_SIDEWAYS = 0.6;

    Vec3 at, v;
    /** Added to {@link #v} each tick, to one side of the way it set out. */
    private final Vec3 side;
    private final double falls;
    /** Ticks it has still to hang. */
    int hangs;

    HeadFlight(Vec3 at, Vec3 v, Vec3 side, double falls, int hangs) {
        this.at = at;
        this.v = v;
        this.side = side;
        this.falls = falls;
        this.hangs = hangs;
    }

    HeadFlight copy() {
        return new HeadFlight(at, v, side, falls, hangs);
    }

    /** Where it is a tick later. */
    Vec3 step() {
        if (hangs > 0 && v.y <= 0) {
            hangs--;
            return at = at.add(v.x * HANGING, 0, v.z * HANGING);
        }
        at = at.add(v);
        v = v.add(side.x, -falls, side.z);
        return at;
    }

    static double falls(Family f, int weight) {
        return (FALLS + HEAVIER * weight) * slowly(f);
    }

    private static double slowly(Family f) {
        return f == Family.PAPER ? PAPER_FALLS : f == Family.DREAM ? DREAM_FALLS : 1;
    }

    /** What it bends by, if anything. */
    static double bends(Family f) {
        return f == Family.GLASS ? GLASS_BENDS : f == Family.PAPER ? PAPER_BENDS : 0;
    }

    /** One that sets out downward has no top to hang at. */
    static int hangs(Family f, Vec3 how) {
        return f == Family.STAR && how.y > 0 ? HANGS : 0;
    }

    /** What a flight of this many ticks for a head of middling weight takes this one. */
    static int longFor(Family f, int weight, int ticks) {
        return (int) Math.round(ticks * (1.26 - 0.05 * weight) / Math.sqrt(slowly(f))) + (f == Family.STAR ? HANGS : 0);
    }

    /** To the right of a way over the ground, by this much. */
    static Vec3 aside(Vec3 way, double much) {
        double far = way.horizontalDistance();
        return far < 1e-3 || much == 0 ? Vec3.ZERO : new Vec3(-way.z / far * much, 0, way.x / far * much);
    }

    /** How a head must leave, how long it will take, and how much it bends on the way. */
    record Throw(Vec3 how, int ticks, double bends) {}

    /** To come down from one place to another in this many ticks, or as few more as it needs. */
    static Throw to(Family f, int weight, Vec3 from, Vec3 to, int ticks, double bends) {
        double falls = falls(f, weight), dy = to.y - from.y, dx = to.x - from.x, dz = to.z - from.z, up;
        boolean hangs = f == Family.STAR;
        if (hangs) ticks = Math.max(ticks, HANGS + 4);
        int moves;
        while (true) {
            moves = hangs ? ticks - HANGS : ticks;
            up = (dy + falls * moves * (moves - 1) / 2) / moves;
            if (!hangs || up > 0) break;
            ticks++;
        }
        double over = hangs ? moves + HANGS * HANGING : moves;
        double far = Math.sqrt(dx * dx + dz * dz), aside = bends * moves * (moves - 1) / 2;
        if (Math.abs(aside) > far * MOST_SIDEWAYS) {
            bends *= far * MOST_SIDEWAYS / Math.abs(aside);
            aside = Math.signum(aside) * far * MOST_SIDEWAYS;
        }
        // It sets out turned to one side by as much as it will bend back.
        double on = Math.sqrt(far * far - aside * aside), turn = far < 1e-6 ? 0 : -Math.atan2(aside, on);
        double cos = Math.cos(turn), sin = Math.sin(turn), each = far < 1e-6 ? 0 : on / far / over;
        return new Throw(new Vec3((dx * cos - dz * sin) * each, up, (dx * sin + dz * cos) * each), ticks, bends);
    }
}
