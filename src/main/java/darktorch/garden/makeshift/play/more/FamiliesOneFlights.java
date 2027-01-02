package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.walk.Held;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A makeshift thrown through the air by another, along an arc it is held to: popped off slime, or up over slumped sand. */
public final class FamiliesOneFlights {
    private FamiliesOneFlights() {}

    private static final String FLIGHT = "flight";
    /** How many places along an arc are looked at before it is thrown along it. */
    private static final int LOOKS = 6;

    private static final class Flight {
        final Vec3 by;
        final double high;
        final int ticks;
        final @Nullable Runnable then;
        int t;

        Flight(Vec3 by, double high, int ticks, @Nullable Runnable then) {
            this.by = by;
            this.high = high;
            this.ticks = ticks;
            this.then = then;
        }

        double up(int t) {
            double p = t / (double) ticks;
            return 4 * high * p * (1 - p);
        }
    }

    public static boolean flies(Makeshift m) {
        return m.notes.containsKey(FLIGHT);
    }

    /** Whether nothing solid is in its way. */
    static boolean clear(Makeshift m, Vec3 by, double high) {
        AABB box = m.getBoundingBox().deflate(0.02);
        for (int i = 1; i <= LOOKS; i++) {
            double p = i / (double) LOOKS;
            if (!m.level().noCollision(m, box.move(by.x * p, 4 * high * p * (1 - p), by.z * p))) return false;
        }
        return true;
    }

    /** That far along the ground and that high in the middle. {@code then} is what comes of it as it lands. */
    static void go(Makeshift m, Vec3 by, double high, int ticks, @Nullable Runnable then) {
        m.walk().halt(m);
        m.notes.put(FLIGHT, new Flight(by, high, ticks, then));
    }

    static void tick(Makeshift m) {
        if (!(m.notes.get(FLIGHT) instanceof Flight f)) return;
        Held.hold(m, 2);
        if (f.t < f.ticks && !(f.t > 1 && m.isInWater())) {
            f.t++;
            m.setDeltaMovement(f.by.x / f.ticks, f.up(f.t) - f.up(f.t - 1), f.by.z / f.ticks);
            return;
        }
        m.notes.remove(FLIGHT);
        m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
        if (f.then != null) f.then.run();
    }
}
