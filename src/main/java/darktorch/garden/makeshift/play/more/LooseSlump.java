package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A belly of sand soaks a knock up, and slumps where it stands. While it is down, another that slides into it goes up over it and on, with all it had. */
public final class LooseSlump {
    private LooseSlump() {}

    /** Ticks it is down for, and how many of them it is still going down and already coming up in. */
    public static final int LIES = 40, DROPS = 4, RISES = 8;
    /** Over it: ticks, blocks up, and blocks past its middle. */
    private static final int OVER = 11;
    private static final double HIGH = 1, PAST = 0.85;
    private static final String DOWN = "slumped";

    private record Down(long from, long until) {}

    /** Whether it is lying in a heap that something could slide up. */
    public static boolean lies(Makeshift m) {
        long now = m.level().getGameTime();
        return m.family(Makeshift.BELLY) == Family.LOOSE && m.notes.get(DOWN) instanceof Down d && now >= d.from + DROPS && now < d.until - RISES;
    }

    /** {@code whole} is what the hitter had before any of it was lost in the passing. */
    public static void knocked(Makeshift m, Vec3 way, float whole, @Nullable Makeshift hitter, @Nullable Entity by, FamiliesOneKnocks.Launch launch, Predicate<Makeshift> slips) {
        boolean lay = lies(m);
        long now = m.level().getGameTime();
        // One slid over a moment after it went down is as flat as it was.
        m.notes.put(DOWN, new Down(lay ? now - DROPS : now, now + LIES));
        Held.hold(m, LIES);
        if (!lay) return;
        PlayActs.play(m, FamiliesOne.SLID_OVER);
        if (hitter == null) return;
        Vec3 to = m.position().subtract(hitter.position()).multiply(1, 0, 1), over = way.scale(Math.max(0.3, to.dot(way)) + PAST);
        if (!FamiliesOneFlights.clear(hitter, over, HIGH)) return;
        FamiliesOneFlights.go(hitter, over, HIGH, OVER, () -> launch.go(hitter, way, whole, slips.test(hitter), m, by));
    }

    static void tick(Makeshift m) {
        if (m.family(Makeshift.BELLY) != Family.LOOSE) return;
        // It has fallen from somewhere, and slumps for that too.
        boolean falls = (m.act() == PlayActs.KNOCKED || m.act() == PlayActs.KNOCKED_ON) && m.into(0) < 1;
        long now = m.level().getGameTime();
        if (falls && !(m.notes.get(DOWN) instanceof Down d && now < d.until)) m.notes.put(DOWN, new Down(now, now + LIES));
    }
}
