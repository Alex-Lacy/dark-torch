package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Knocked;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A way through the air that is known before it leaves the ground: a leap, or a pop straight up. It weighs nothing on the way, and comes down as
 * softly as it likes, so nothing is knocked. Whatever else is done to it in the air, it only falls from there.
 */
final class MarksTwoArc {
    private static final String ON = "marktwo.arc";
    /** What a fall is measured by. A leap is none, however far down it goes. */
    private static final String FALLS_FROM = "highest";
    /** How far a pop has gone up by what part of the way, 0 to 1. */
    private static final double BURST = 0.28;
    /** How many places on the way are looked at beforehand, and how much of the ground's edge it may brush. */
    private static final int LOOKS = 15;
    private static final double BRUSHES = 0.02;

    private final int act, flight;
    private final Vec3 from, to;
    /** Blocks above the line from one end to the other, at the middle; or how high a pop goes. */
    private final double high;
    private final boolean pop;
    private int t;
    private boolean landed;

    private MarksTwoArc(int act, int flight, Vec3 from, Vec3 to, double high, boolean pop) {
        this.act = act;
        this.flight = flight;
        this.from = from;
        this.to = to;
        this.high = high;
        this.pop = pop;
    }

    static boolean on(Makeshift m) {
        return m.notes.containsKey(ON);
    }

    /** From here to there, and never more than so much higher than here. Null if anything is in the way. */
    static @Nullable MarksTwoArc leap(Makeshift m, Vec3 from, Vec3 to, double peak) {
        double up = to.y - from.y;
        if (peak < Math.max(0, up)) return null;
        double high = (2 * peak - up + Math.sqrt(Math.max(0, 4 * peak * peak - 4 * peak * up))) / 4;
        MarksTwoArc a = new MarksTwoArc(MarksTwoActs.LEAPS, MarksTwoActs.LEAP_FLIGHT, from, to, high, false);
        return a.clear(m) ? a : null;
    }

    /** Straight up and down again where it stands, this high, or as high as there is room for. Null if there's hardly any. */
    static @Nullable MarksTwoArc pop(Makeshift m, double high, double least) {
        for (double h = high; h >= least; h -= 0.25) {
            MarksTwoArc a = new MarksTwoArc(MarksTwoActs.POPS, MarksTwoActs.POP_FLIGHT, m.position(), m.position(), h, true);
            if (a.clear(m)) return a;
        }
        return null;
    }

    /** Where it is that much of the way there, 0 to 1. */
    Vec3 at(double p) {
        if (!pop) return from.lerp(to, p).add(0, 4 * high * p * (1 - p), 0);
        if (p < BURST) {
            double left = 1 - p / BURST;
            return from.add(0, high * (1 - left * left), 0);
        }
        double down = (p - BURST) / (1 - BURST);
        return from.add(0, high * (1 - down * down * (3 - 2 * down)), 0);
    }

    private boolean clear(Makeshift m) {
        AABB box = m.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(Vec3.ZERO).deflate(BRUSHES);
        for (int i = 0; i <= LOOKS; i++) if (!m.level().noBlockCollision(m, box.move(at(i / (double) LOOKS)).move(0, BRUSHES, 0))) return false;
        return true;
    }

    /** Down it crouches, and off it goes. */
    void begin(Makeshift m) {
        m.walk().halt(m);
        m.act(act);
        m.notes.put(ON, this);
        t = 0;
    }

    /** Every tick, for every makeshift. */
    static void tick(Makeshift m) {
        if (!(m.notes.get(ON) instanceof MarksTwoArc a)) return;
        if (!a.landed && m.act() != a.act || Knocked.sliding(m)) {
            m.setNoGravity(false);
            m.notes.remove(ON);
            return;
        }
        a.go(m);
    }

    private void go(Makeshift m) {
        int up = t++ - MarksTwoActs.CROUCH;
        if (up < 0) return;
        // Not a fall.
        m.notes.put(FALLS_FROM, m.getY());
        if (up < flight) {
            if (up == 0) {
                if (pop) PuffWant.puffs(m, m.position(), 1);
                else MoonWant.sets(m);
            }
            m.setNoGravity(true);
            m.setDeltaMovement(at((up + 1) / (double) flight).subtract(m.position()));
            m.fallDistance = 0;
            return;
        }
        m.setNoGravity(false);
        m.setDeltaMovement(Vec3.ZERO);
        landed = true;
        m.notes.remove(ON);
        if (pop) MarksTwoWant.lands(m, 0.9f);
        else MoonWant.lands(m, m.position().distanceTo(to) < 0.8);
    }
}
