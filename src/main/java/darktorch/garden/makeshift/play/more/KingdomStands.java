package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import net.minecraft.world.phys.Vec3;

/** A kingdom belly takes a knock, however hard, with one step back and one step forward, and passes none of it on. */
public final class KingdomStands {
    private KingdomStands() {}

    /** Blocks back, and the ticks each way takes. */
    private static final double BACK = 0.5;
    public static final int GOES = 6, COMES = 10;
    private static final String NOTE = "kingdom.takes";

    /** {@code each} is how far back it goes in a tick: not at all with nothing there to stand on. */
    private record Take(Vec3 from, Vec3 each, long began) {}

    public static boolean taking(Makeshift m) {
        return m.notes.containsKey(NOTE);
    }

    public static void knocked(Makeshift m, Vec3 way) {
        if (!PlayActs.free(m) || m.ride().lengthSquared() > 0) return;
        FamiliesTwo.stops(m);
        Vec3 from = m.notes.get(NOTE) instanceof Take t ? t.from : m.position();
        boolean room = FamiliesTwo.stands(m, from.add(way.scale(BACK)));
        PlayActs.play(m, FamiliesTwo.TAKES_IT);
        Held.hold(m, FamiliesTwo.LENGTHS.get(FamiliesTwo.TAKES_IT));
        m.notes.put(NOTE, new Take(from, from.add(way.scale(room ? BACK : 0)).subtract(m.position()).multiply(1, 0, 1).scale(1.0 / GOES), m.level().getGameTime()));
    }

    static void tick(Makeshift m) {
        if (!(m.notes.get(NOTE) instanceof Take t)) return;
        long now = m.level().getGameTime() - t.began;
        if (now > GOES + COMES || m.act() != FamiliesTwo.TAKES_IT || Knocked.sliding(m) || m.family(Makeshift.BELLY) != Family.KINGDOM) {
            m.notes.remove(NOTE);
            if (!Knocked.sliding(m)) FamiliesTwo.moves(m, Vec3.ZERO);
        } else if (now > GOES) FamiliesTwo.moves(m, t.from.subtract(m.position()).scale(1.0 / (GOES + COMES + 1 - now)));
        else if (now > 0) FamiliesTwo.moves(m, t.each);
    }
}
