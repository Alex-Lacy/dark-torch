package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.play.PlayActs;
import net.minecraft.world.phys.Vec3;

/** One turn in front of whoever is looking: to one end, where it shows itself off, and to the other. Each at the walk its feet give it. */
final class FanStrut {
    private static final int LONGEST = 170, SETTLES = 8;
    private static final double THERE = 0.5;
    private static final float TURNS = 25;

    private final Vec3[] ends;
    private final Vec3 toward;
    private final int legs;
    private int leg, t, shows;
    private boolean set;

    /** From where it is to one end and then the other, this many times in all, facing that way at each. */
    FanStrut(Vec3 one, Vec3 other, Vec3 toward, int legs) {
        ends = new Vec3[] {one, other};
        this.toward = toward;
        this.legs = legs;
    }

    boolean over() {
        return leg >= legs;
    }

    /** Whether it has just come to an end of its walk, and stands there. */
    boolean showing() {
        return shows > 0;
    }

    void tick(Makeshift m) {
        if (over()) return;
        if (shows > 0) {
            Living.turn(m, m.position().add(toward), TURNS);
            // It turns to them first, and has its mitts up for it already.
            if (shows == SETTLES) m.act(MarksTwoActs.SHOWS);
            // Just before it would be over by itself, so that it doesn't take it into its head to do something else in between.
            if (++shows < SETTLES + MarksTwoActs.LENGTHS.get(MarksTwoActs.SHOWS)) return;
            m.act(MarksTwoActs.STRUTS);
            shows = t = 0;
            set = false;
            leg++;
            return;
        }
        if (PlayActs.idle(m)) m.act(MarksTwoActs.STRUTS);
        Vec3 left = ends[leg % 2].subtract(m.position());
        if (!set && left.horizontalDistance() > THERE) set = MarksTwoLooking.go(m, ends[leg % 2]);
        t++;
        if (left.horizontalDistance() > THERE && t < LONGEST && !(set && t > 20 && !m.walk().going(m))) return;
        m.walk().halt(m);
        m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
        shows = 1;
    }
}
