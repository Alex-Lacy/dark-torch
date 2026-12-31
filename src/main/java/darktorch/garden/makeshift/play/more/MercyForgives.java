package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A mercy belly forgives a knock: it stays where it is, turns, and pats whoever knocked it, who answers that as they would any pat. */
public final class MercyForgives {
    private MercyForgives() {}

    /** Ticks in that the pat lands, and the last at which it still will if they were in the middle of something. */
    public static final int LANDS = 10;
    private static final int LATEST = 26;
    private static final double REACH = 2.2, NOTICES = 6;
    private static final String NOTE = "mercy.pats";

    /** {@code felt} is the sound of a soft touch on whoever it is given. */
    private record Pat(Makeshift to, long began, Consumer<Makeshift> felt) {}

    public static void knocked(Makeshift m, Vec3 way, @Nullable Makeshift hitter, @Nullable Entity by, Consumer<Makeshift> felt) {
        if (!PlayActs.free(m)) return;
        Makeshift to = hitter != null ? hitter : by instanceof WrathKnock w ? w.who : by instanceof Makeshift b ? b : null;
        boolean near = to != null && to != m && near(m, to);
        Vec3 towards = near ? to.position().subtract(m.position()) : by instanceof Player p && p.distanceTo(m) < NOTICES ? p.position().subtract(m.position()) : way.reverse();
        FamiliesTwo.stops(m);
        Knocked.turn(m, towards);
        int act = near ? FamiliesTwo.PATS_BACK : FamiliesTwo.HOLDS_OUT;
        PlayActs.play(m, act);
        Held.hold(m, FamiliesTwo.LENGTHS.get(act));
        if (near) m.notes.put(NOTE, new Pat(to, m.level().getGameTime(), felt));
    }

    private static boolean near(Makeshift m, Makeshift o) {
        return !o.isRemoved() && o.position().subtract(m.position()).horizontalDistance() < REACH && Math.abs(o.getY() - m.getY()) < 1;
    }

    static void tick(Makeshift m) {
        if (!(m.notes.get(NOTE) instanceof Pat p)) return;
        long t = m.level().getGameTime() - p.began;
        if (t < LANDS) return;
        boolean gone = m.act() != FamiliesTwo.PATS_BACK || m.family(Makeshift.BELLY) != Family.MERCY || !near(m, p.to);
        if (!gone && pat(m, p.to)) {
            m.notes.remove(NOTE);
            p.felt.accept(p.to);
        } else if (gone || t > LATEST) m.notes.remove(NOTE);
    }

    /** One makeshift pats another, which is a pat like any other. False if that one is being moved, or is in the middle of its life. */
    public static boolean pat(Makeshift m, Makeshift other) {
        if (Knocked.sliding(other) || !PlayActs.play(other, PlayActs.PAT)) return false;
        Knocked.turn(other, m.position().subtract(other.position()));
        other.walk().halt(other);
        Held.hold(other, 20);
        return true;
    }
}
