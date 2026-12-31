package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.PlayActs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The fan: struts to and fro before whoever is near enough to look, its mitts spread behind its head, and shows them both its sides. Others of its
 * owner's come and stand round it in half a ring. Where two of them have a fan on their brows they take turns, and every head goes from one to the other.
 */
public final class FanWant extends MarksTwoWant {
    /** How far it looks for others and for a player, how far off they stand, and how near a player leaves no room. */
    private static final double SEES = 8, SEEN_BY = 12, RING = 3, INNER = 2.3, ROOM = 0.9;
    /** How far it goes each way, and where two of them leave off for each other. */
    private static final double EACH_WAY = 3, MIDDLE = 0.8;
    /** Where each of them stands, in degrees round from the middle. */
    private static final int[] ROUND = {0, 30, -30, 60, -60};
    /** How many times it goes from end to end, and each of two in their turn. And ticks: it waits for some of them to come, and it is over. */
    private static final int LEGS = 4, TURN = 2, TURNS = 2, GATHERS = 70, LONGEST = 590;

    private record Seat(Makeshift who, Vec3 at) {}

    private final List<Seat> asked = new ArrayList<>();
    private List<Makeshift> about = List.of();
    private @Nullable Entity for_;
    private @Nullable Makeshift rival;
    private @Nullable FanStrut strut;
    private Vec3 toward = Vec3.ZERO, across = Vec3.ZERO, middle = Vec3.ZERO;
    private double left, right;
    private int turn;
    private boolean begun;

    @Override
    public boolean wants(Makeshift m) {
        if (!begins(m)) return false;
        about = others(m, SEES).stream().filter(o -> MarksTwoHerds.may(m, o)).toList();
        Player p = onlooker(m, SEEN_BY);
        for_ = p != null ? p : about.isEmpty() ? others(m, SEES).stream().filter(MarksTwoWant::minds).findFirst().orElse(null) : about.getFirst();
        return for_ != null;
    }

    @Override
    public void start(Makeshift m) {
        super.start(m);
        asked.clear();
        strut = null;
        turn = 0;
        begun = false;
        middle = m.position();
        toward = MarksTwoGround.flat(for_.position().subtract(middle));
        if (toward == Vec3.ZERO) toward = Vec3.directionFromRotation(0, m.yBodyRot);
        across = new Vec3(-toward.z, 0, toward.x);
        left = MarksTwoGround.clear(m, middle, across, EACH_WAY);
        right = MarksTwoGround.clear(m, middle, across.scale(-1), EACH_WAY);
        rival = about.stream().filter(o -> o.mark() == Mark.FAN).findFirst().orElse(null);
        if (rival != null) asked.add(new Seat(rival, middle.add(across.scale(-Math.min(right, MIDDLE)))));
        int next = 0;
        for (Makeshift o : about) {
            if (o == rival) continue;
            Vec3 seat = null;
            while (seat == null && next < ROUND.length) seat = seat(m, ROUND[next++]);
            if (seat == null) break;
            asked.add(new Seat(o, seat));
        }
    }

    private @Nullable Vec3 seat(Makeshift m, int round) {
        Vec3 way = toward.yRot((float) Math.toRadians(round));
        for (double far : new double[] {RING, INNER}) {
            Vec3 at = middle.add(way.scale(far));
            if (MarksTwoGround.stands(m.level(), at) && !(for_ instanceof Player p && p.position().subtract(at).horizontalDistance() < ROOM)) return at;
        }
        return null;
    }

    @Override
    public void tick(Makeshift m, int t) {
        goesOn();
        if (t > LONGEST) {
            over = true;
            return;
        }
        // One time of the three it keeps, to go somewhere itself.
        if (!asked.isEmpty() && MarksTwoLooking.left(m) > 1) {
            Seat s = asked.removeFirst();
            Vec3 faces = s.who == rival ? toward : middle.subtract(s.at);
            if (MarksTwoHerds.may(m, s.who) && MarksTwoLooking.asks(m) && MarksTwoPart.give(m, s.who, s.at, MarksTwoActs.WATCHES, faces, LONGEST - t) != null) with.add(s.who);
            else if (s.who == rival) rival = null;
        }
        if (!begun) {
            if (PlayActs.idle(m)) m.act(MarksTwoActs.STRUTS);
            Living.turn(m, m.position().add(toward), 20);
            if (!with.isEmpty() && there() == 0 && t < GATHERS * 2 || !with.isEmpty() && there() < with.size() && t < GATHERS) return;
            begun = true;
        }
        boolean two = rival != null && with.contains(rival);
        MarksTwoPart its = two ? MarksTwoPart.of(rival) : null;
        boolean mine = its == null || turn % 2 == 0;
        for (Makeshift o : with) if (MarksTwoPart.of(o) instanceof MarksTwoPart p) p.watches = o == rival || mine ? m : rival;
        if (mine) {
            if (its != null) its.struts = null;
            if (strut == null) strut = two ? new FanStrut(middle.add(across.scale(left)), middle.add(across.scale(Math.min(left, MIDDLE))), toward, TURN)
                    : new FanStrut(middle.add(across.scale(left)), middle.add(across.scale(-right)), toward, LEGS);
            strut.tick(m);
            if (strut.over()) next(two);
            // What it has to show of its own can't wait for ever.
            else if (!two && strut.showing() && Learning.late(m) && m.act() != MarksTwoActs.SHOWS) over = true;
            return;
        }
        if (its.struts == null) its.struts = new FanStrut(middle.add(across.scale(-right)), middle.add(across.scale(-Math.min(right, MIDDLE))), toward, TURN);
        Living.turn(m, rival.position(), 15);
        if (PlayActs.idle(m)) m.act(MarksTwoActs.WATCHES);
        else if (m.act() == MarksTwoActs.STRUTS) m.act(MarksTwoActs.WATCHES);
        if (its.struts.over()) next(true);
    }

    private void next(boolean two) {
        strut = null;
        turn++;
        if (two) enough(rival);
        if (!two || turn >= TURNS) over = true;
    }
}
