package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.walk.Held;
import java.util.Objects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** One born to dawdle, called somewhere: it sets off after the others, stops halfway to look at something, and gets there last. */
public final class Dawdles {
    private Dawdles() {}

    /** Ticks it sets off late, and how long it looks at least. */
    private static final int LATE = 30, LOOKS = PlayActs.length(PlayActs.HABIT + Habits.DAWDLES), AGAIN = 50;
    /** However slow the others are, it is there itself this long after it was called: to its owner, who won't be greeted later, and to a place. */
    private static final int HOME = 370, PLACE = 900;
    /** How far apart two makeshifts' errands end and are still the same one, how near its owner is to them, and how far off the others can be. */
    private static final double SAME = 3, TO_OWNER = 2.5, AMONG = 32;
    /** Ticks without going anywhere before it is over. */
    private static final int OVER = 20;
    private static final String ERRAND = "errand";

    private static final class Errand {
        final Vec3 from;
        final long began;
        long last, looking;

        Errand(Vec3 from, long began) {
            this.from = from;
            this.began = began;
        }
    }

    /** Where it has been called to: wherever it was sent, or its owner. */
    public static @Nullable Vec3 errand(Makeshift m) {
        if (m.sent != null) return m.sent;
        Vec3 to = m.walk().bound(m);
        Player p = to == null ? null : Habits.owner(m);
        return p != null && to.distanceTo(p.position()) < TO_OWNER ? to : null;
    }

    public static void tick(Makeshift m) {
        if (m.habit() != Habits.DAWDLES) return;
        long now = m.level().getGameTime();
        Vec3 to = m.headOut() || !PlayActs.free(m) ? null : errand(m);
        Errand e = m.notes.get(ERRAND) instanceof Errand on ? on : null;
        if (to == null) {
            if (e != null && now - e.last > OVER) m.notes.remove(ERRAND);
            return;
        }
        if (e == null) {
            m.notes.put(ERRAND, e = new Errand(m.position(), now));
            Held.hold(m, LATE);
        }
        e.last = now;
        double left = to.subtract(m.position()).horizontalDistance();
        if (e.looking == 0 && now > e.began + LATE && m.position().subtract(e.from).horizontalDistance() >= left) e.looking = now;
        if (e.looking == 0) return;
        double latest = e.began + (m.sent != null ? PLACE : HOME) - left / m.walk().pace();
        if (now >= e.looking + LOOKS && (now >= latest || !waits(m, to))) return;
        Held.hold(m, 2);
        if ((now - e.looking) % AGAIN == 0 && PlayActs.idle(m)) PlayActs.play(m, PlayActs.HABIT + Habits.DAWDLES);
    }

    /** Whether any of the others is still on its way there. */
    private static boolean waits(Makeshift m, Vec3 to) {
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(AMONG), o -> o != m && Objects.equals(o.owner, m.owner))) {
            // Two of them would wait for each other.
            if (o.habit() == Habits.DAWDLES && o.getId() > m.getId()) continue;
            Vec3 its = errand(o);
            if (its != null && its.distanceTo(to) < SAME) return true;
        }
        return false;
    }
}
