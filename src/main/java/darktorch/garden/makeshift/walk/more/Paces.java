package darktorch.garden.makeshift.walk.more;

import darktorch.garden.makeshift.Makeshift;
import net.minecraft.world.phys.Vec3;

/** Counts a makeshift's steps on the server, by the ground it covers. One for each walk that leaves something behind it. */
final class Paces {
    /** Further than this in a tick, it was put there. */
    private static final double PUT = 1;

    private final double each;
    private double gone;
    private Vec3 last;

    /** {@code each}: how many blocks a step covers. */
    Paces(double each) {
        this.each = each;
    }

    /** Asked once a tick. True as it finishes a step, with something under it. */
    boolean steps(Makeshift m) {
        Vec3 at = m.position();
        double far = last == null ? 0 : at.subtract(last).horizontalDistance();
        last = at;
        if (far > PUT || !m.onGround()) return false;
        gone += far;
        if (gone < each) return false;
        gone -= each;
        return true;
    }
}
