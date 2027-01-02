package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What the wants of these five marks have in common: when each may begin, how long it rests after, and letting go of whoever it has led. */
abstract class MarksTwoWant implements Doing {
    /** Told to by an operator, without waiting. */
    static final String NOW = "marktwo.now";
    /** Until when it has had enough, having been in another's. */
    private static final String ENOUGH = "marktwo.enough";
    /** Ticks before its first, at most, and between one and the next. */
    private static final int FIRST = 80, REST = 200, RANGE = 160;

    /** When it last did each of its moves, as {@code Learning} keeps it. */
    private static final String PERFORMED = "performed";
    /** Ticks after one of its own moves, and after the last of any it has learned, in which there is still time for something else first. */
    private static final int OWN_WAITS = 300, LEARNED_WAITS = 700;

    private long next;
    boolean over;
    /** Whoever it is leading, each with its part. */
    final List<Makeshift> with = new ArrayList<>();

    /** Whether it could begin now, and hasn't only just looked round for what it wants. That counts as its look. */
    final boolean begins(Makeshift m) {
        long now = m.level().getGameTime();
        if (next == 0) next = now + m.getRandom().nextInt(FIRST);
        if (!able(m)) return false;
        if (m.notes.remove(NOW) != null) {
            next = now;
            m.notes.remove(ENOUGH);
            MarksTwoLooking.afresh(m);
        } else if (moves(m)) return false;
        return now >= next && !(m.notes.get(ENOUGH) instanceof Long until && now < until) && MarksTwoLooking.round(m);
    }

    /** Whether what it can do has waited long enough: one of its own moves nearly too long, or everything it has learned for a good while. */
    private static boolean moves(Makeshift m) {
        if (!(m.notes.get(PERFORMED) instanceof long[] played)) return false;
        long now = m.level().getGameTime(), learned = now - m.tickCount;
        boolean any = false;
        for (Move move : Move.values()) {
            long at = played[move.ordinal()];
            if (move.ownedBy(m)) {
                if (at != 0 && now - at > OWN_WAITS) return true;
            } else if ((m.learned() & move.bit) != 0) {
                any = true;
                learned = Math.max(learned, at);
            }
        }
        return any && now - learned > LEARNED_WAITS;
    }

    /** One that has had its turn in another's doesn't want its own straight after. */
    static void enough(Makeshift m) {
        m.notes.put(ENOUGH, m.level().getGameTime() + REST + m.getRandom().nextInt(RANGE));
    }

    static boolean able(Makeshift m) {
        return !m.sits() && PlayActs.idle(m) && !Knocked.sliding(m) && m.onGround() && m.block(Makeshift.FEET) != null && m.block(Makeshift.HEAD) != null;
    }

    /** Whether it could be puffed under, leapt over or cheered along with: up, about, and nobody's crew. */
    static boolean minds(Makeshift o) {
        return !o.isRemoved() && !o.sits() && !Crew.member(o) && !Living.asleep(o) && !Living.busy(o) && PlayActs.idle(o) && !Knocked.sliding(o);
    }

    /** Whether it would, once it is done with whatever small thing of its own it is at. */
    static boolean soon(Makeshift o) {
        return !o.isRemoved() && !o.sits() && !Crew.member(o) && !Living.asleep(o) && !Living.busy(o) && !o.headOut() && PlayActs.free(o);
    }

    /** Whoever else is near, nearest first. */
    static List<Makeshift> others(Makeshift m, double within) {
        List<Makeshift> all = m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(within, 2, within), o -> o != m && m.hasLineOfSight(o));
        all.sort(Comparator.comparingDouble(m::distanceToSqr));
        return all;
    }

    static @Nullable Player onlooker(Makeshift m, double within) {
        Player p = m.level().getNearestPlayer(m, within);
        return p != null && !p.isSpectator() && m.hasLineOfSight(p) ? p : null;
    }

    /** Those it leads that are still with it. The rest have gone, or been taken away. */
    final void goesOn() {
        with.removeIf(o -> o.isRemoved() || !(MarksTwoPart.of(o) instanceof MarksTwoPart p) || !with(o, p));
    }

    private boolean with(Makeshift o, MarksTwoPart p) {
        p.goesOn(o);
        return true;
    }

    /** How many of them are in their places. */
    final int there() {
        int n = 0;
        for (Makeshift o : with) if (MarksTwoPart.of(o) instanceof MarksTwoPart p && p.there(o)) n++;
        return n;
    }

    @Override
    public void start(Makeshift m) {
        over = false;
        with.clear();
        m.walk().halt(m);
    }

    /** Something else has hold of it: a hand, a knock, another's game. */
    static boolean taken(Makeshift m) {
        return !PlayActs.free(m) || Knocked.sliding(m) || m.act() == PlayActs.PAT || m.act() == PlayActs.KNOCKED || m.act() == PlayActs.KNOCKED_ON;
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return over || taken(m);
    }

    @Override
    public void stop(Makeshift m) {
        with.forEach(MarksTwoPart::drop);
        with.clear();
        m.notes.remove(MarksTwoPart.LEADS);
        m.walk().halt(m);
        if (MarksTwoActs.lasts(m.act())) m.act(0);
        next = m.level().getGameTime() + REST + m.getRandom().nextInt(RANGE);
    }

    static void turn(Makeshift m, Vec3 at) {
        Vec3 way = at.subtract(m.position()).multiply(1, 0, 1);
        if (way.lengthSqr() > 1.0e-4) Knocked.turn(m, way);
    }

    /** It comes down, and is heard to by what it is made of. */
    static void lands(Makeshift m, float loud) {
        float heavy = Knocked.weight(m) / 18;
        Noise.of(m, Makeshift.BELLY, SoundType::getFallSound, loud * (0.4f + 0.6f * heavy), 1.3f - 0.4f * heavy);
        if (clangs(m)) Noise.make(m, SoundEvents.BELL_BLOCK, loud * 0.5f, 1.6f);
    }

    private static boolean clangs(Makeshift m) {
        return m.family(Makeshift.FEET) == Family.METAL || m.family(Makeshift.BELLY) == Family.METAL;
    }
}
