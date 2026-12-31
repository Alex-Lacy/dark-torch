package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.play.Habits;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.play.more.LaurelFeats.Feat;
import darktorch.garden.makeshift.walk.Held;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.SoundType;
import org.jspecify.annotations.Nullable;

/**
 * The laurel: runs to whoever has just done something well and cheers them, and everyone near joins in, each in its head's voice. It never does it
 * for itself. With nobody to cheer, it claps for its owner.
 */
public final class LaurelWant implements Doing {
    private static final double THERE = 1.9, HEARD = 8, NEAR_ENOUGH = 9;
    private static final int RUNS = 160, AGAIN = 40;
    /** Ticks after it that the first of the others joins in, and between that one and the next. */
    private static final int JOINS = 5, EACH = 3;
    /** Whoever is busy just then may join in this much later. */
    private static final int LATE = 45;
    private static final String JOINING = "marktwo.joins";
    /** What the first and second hop of a cheer are sung to, from its head's own low note. */
    private static final int LOW = 8, UP = 12, HIGH = 15;

    private record Joining(Entity who, long at) {}

    private @Nullable Entity who;
    private boolean claps, over;
    private int cheering;

    @Override
    public boolean wants(Makeshift m) {
        if (!MarksTwoWant.able(m)) return false;
        long now = m.level().getGameTime();
        Feat cheer = m.notes.get(LaurelFeats.TO_CHEER) instanceof Feat f ? f : null, clap = m.notes.get(LaurelFeats.TO_CLAP) instanceof Feat f ? f : null;
        if (m.notes.remove(MarksTwoWant.NOW) != null) {
            Makeshift near = MarksTwoWant.others(m, HEARD).stream().filter(MarksTwoWant::minds).findFirst().orElse(null);
            if (near != null) cheer = new Feat(near, now);
            else if (Habits.owner(m) instanceof Player p) clap = new Feat(p, now);
        }
        m.notes.remove(LaurelFeats.TO_CHEER);
        claps = !news(m, cheer, now);
        if (claps) m.notes.remove(LaurelFeats.TO_CLAP);
        if (claps && !news(m, clap, now)) return false;
        who = (claps ? clap : cheer).who();
        return true;
    }

    private static boolean news(Makeshift m, @Nullable Feat f, long now) {
        return f != null && now - f.at() < LaurelFeats.NEWS && !f.who().isRemoved() && f.who().level() == m.level();
    }

    @Override
    public void start(Makeshift m) {
        cheering = 0;
        over = false;
        m.walk().halt(m);
    }

    @Override
    public void tick(Makeshift m, int t) {
        if (cheering > 0) {
            cheers(m);
            return;
        }
        if (who.isRemoved()) {
            over = true;
            return;
        }
        double far = who.distanceTo(m);
        if (!claps && far > THERE && t < RUNS) {
            if (t % AGAIN == 0) MarksTwoLooking.go(m, who.position());
            return;
        }
        m.walk().halt(m);
        if (far > (claps ? NEAR_ENOUGH * 2 : NEAR_ENOUGH)) {
            over = true;
            return;
        }
        // As near as its feet would get it in the time will do.
        MarksTwoWant.turn(m, who.position());
        m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
        if (!PlayActs.play(m, claps ? MarksTwoActs.CLAPS : MarksTwoActs.CHEERS)) over = true;
        cheering = 1;
        if (claps) return;
        long at = m.level().getGameTime() + JOINS;
        for (Makeshift o : MarksTwoWant.others(m, HEARD)) if (o != who && MarksTwoWant.soon(o)) {
            o.notes.put(JOINING, new Joining(who, at));
            at += EACH;
        }
    }

    private void cheers(Makeshift m) {
        int t = cheering++;
        if (m.act() != (claps ? MarksTwoActs.CLAPS : MarksTwoActs.CHEERS)) {
            over = true;
            return;
        }
        if (claps) {
            if (t % 7 == 5 && t < 27) Noise.of(m, Makeshift.BELLY, SoundType::getHitSound, 0.6f, 1.5f);
        } else sings(m, t);
    }

    /** One note to each hop, and one to the turn. */
    static void sings(Makeshift m, int t) {
        if (t == 3) Noise.sing(m, LOW, 0.8f);
        if (t == 17) Noise.sing(m, UP, 0.8f);
        if (t == 31) Noise.sing(m, HIGH, 0.9f);
    }

    /** Every tick, for every makeshift: whether it is its moment to join in. */
    static void tick(Makeshift m) {
        if (!(m.notes.get(JOINING) instanceof Joining j) || m.level().getGameTime() < j.at) return;
        if (!MarksTwoWant.minds(m) && m.level().getGameTime() < j.at + LATE) return;
        m.notes.remove(JOINING);
        if (!MarksTwoWant.minds(m) || j.who.isRemoved()) return;
        // Two laurels cheer the same one together, and neither cheers twice.
        if (m.notes.get(LaurelFeats.TO_CHEER) instanceof Feat f && f.who() == j.who) m.notes.remove(LaurelFeats.TO_CHEER);
        MarksTwoWant.turn(m, j.who.position());
        m.walk().halt(m);
        Held.hold(m, MarksTwoActs.LENGTHS.get(MarksTwoActs.JOINS));
        if (PlayActs.play(m, MarksTwoActs.JOINS)) Noise.sing(m, UP, 0.8f);
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return over || MarksTwoWant.taken(m) || cheering > MarksTwoActs.LENGTHS.get(claps ? MarksTwoActs.CLAPS : MarksTwoActs.CHEERS);
    }

    @Override
    public void stop(Makeshift m) {
        m.walk().halt(m);
    }
}
