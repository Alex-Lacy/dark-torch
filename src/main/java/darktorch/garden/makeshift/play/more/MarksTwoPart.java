package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.play.Glances;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What one that has been led somewhere does there: it stands in its place, turned one way, looking at somebody, for as long as whoever leads it goes on. */
final class MarksTwoPart {
    /** On whoever leads: until when others are at it. */
    static final String LEADS = "marktwo.leads";
    private static final String PART = "marktwo.part";
    /** Unless whoever leads it says so again within this many ticks, it is over. */
    private static final int LAPSES = 10;
    /** How near its place is near enough, in blocks, and how fast it turns, in degrees a tick. */
    private static final double NEAR = 1.1;
    /** Turned near enough that way, as a cosine. */
    private static final double TURNED = 0.999;
    private static final float TURNS = 20, HEAD_TURNS = 55;

    final Makeshift leader;
    final Vec3 place;
    /** One of the acts that last, and where it is turned. */
    int act;
    Vec3 turned;
    /** Whom its head follows, if anybody. */
    @Nullable Entity watches;
    /** Its own turn to strut, if it is. */
    @Nullable FanStrut struts;
    private long said;

    private MarksTwoPart(Makeshift leader, Vec3 place, int act, Vec3 turned) {
        this.leader = leader;
        this.place = place;
        this.act = act;
        this.turned = turned;
    }

    static @Nullable MarksTwoPart of(Makeshift m) {
        return m.notes.get(PART) instanceof MarksTwoPart p ? p : null;
    }

    /** Leads one to its place, to do this there. Null if it won't come. */
    static @Nullable MarksTwoPart give(Makeshift leader, Makeshift to, Vec3 place, int act, Vec3 turned, int ticks) {
        if (!MarksTwoHerds.lead(leader, to, place, ticks)) return null;
        MarksTwoPart p = new MarksTwoPart(leader, place, act, turned);
        p.said = to.level().getGameTime();
        to.notes.put(PART, p);
        leader.notes.put(LEADS, p.said + LAPSES);
        return p;
    }

    /** Whoever leads it is still at it. */
    void goesOn(Makeshift m) {
        said = m.level().getGameTime();
        leader.notes.put(LEADS, said + LAPSES);
    }

    /** Lets it go. */
    static void drop(Makeshift m) {
        m.notes.remove(PART);
        MarksTwoHerds.free(m);
    }

    /** Whether it is standing in its place. */
    boolean there(Makeshift m) {
        return of(m) == this && m.sent == null && m.position().subtract(place).horizontalDistance() < NEAR && Math.abs(m.getY() - place.y) < 1 && !Knocked.sliding(m);
    }

    /** Every tick, for every makeshift. */
    static void tick(Makeshift m) {
        if (of(m) instanceof MarksTwoPart p && (m.level().getGameTime() > p.said + LAPSES || !MarksTwoHerds.led(m))) drop(m);
    }

    /** Doing it. Its mark, and whatever it does idly, wait until it is over. */
    static final class Doings implements Doing {
        private @Nullable MarksTwoPart part;

        @Override
        public boolean wants(Makeshift m) {
            part = of(m);
            return part != null && part.there(m) && PlayActs.free(m);
        }

        @Override
        public void start(Makeshift m) {
            m.walk().halt(m);
        }

        @Override
        public void tick(Makeshift m, int t) {
            if (part.struts != null) {
                part.struts.tick(m);
                return;
            }
            // Turning it brings its head round to the front again, so only until it is turned.
            Vec3 way = Vec3.directionFromRotation(0, m.yBodyRot);
            if (way.dot(MarksTwoGround.flat(part.turned)) < TURNED) Living.turn(m, m.position().add(part.turned), TURNS);
            if (part.watches != null && !part.watches.isRemoved()) Glances.look(m, part.watches.getEyePosition(), HEAD_TURNS);
            Held.hold(m, 3);
            if (m.act() != part.act && (PlayActs.idle(m) || MarksTwoActs.lasts(m.act()))) m.act(part.act);
        }

        @Override
        public boolean done(Makeshift m, int t) {
            return of(m) != part || part.struts == null && !part.there(m) || m.sent != null || !PlayActs.free(m) || Knocked.sliding(m);
        }

        @Override
        public void stop(Makeshift m) {
            m.walk().halt(m);
            if (MarksTwoActs.lasts(m.act())) m.act(0);
        }
    }
}
