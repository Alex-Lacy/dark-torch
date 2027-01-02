package darktorch.garden.makeshift.play.more;

import darktorch.ModParticles;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Learning;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.ArrayDeque;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The puff: pops itself a block straight up on a puff of soot and drifts down again, whatever it weighs. With others about, it goes round putting one under each. */
public final class PuffWant extends MarksTwoWant {
    /** How far it looks for others, how many it sees to, and how close it goes. */
    private static final double SEES = 7, BESIDE = 1.15;
    private static final int MOST = 4;
    /** Ticks it spends getting to one, and altogether. */
    private static final int EACH = 160, LONGEST = 560;
    /** How high it pops, and the least that is worth it. */
    static final double HIGH = 1;
    private static final double LEAST = 0.25;
    /** Alone, how many times, and ticks between. */
    private static final int POPS = 2, BETWEEN = 24;
    /** Ticks it waits for one that is busy. */
    private static final int BUSY = 25;
    /** Up at this many blocks a tick, one that is puffed under gets four pixels off the ground. */
    private static final double LIFTS = 0.22;

    private final ArrayDeque<Makeshift> round = new ArrayDeque<>();
    private @Nullable Makeshift at;
    private int going, blowing, pops, waits, again;

    @Override
    public boolean wants(Makeshift m) {
        if (!begins(m)) return false;
        round.clear();
        for (Makeshift o : others(m, SEES)) if (soon(o) && round.size() < MOST) round.add(o);
        return true;
    }

    @Override
    public void start(Makeshift m) {
        super.start(m);
        pops = round.isEmpty() ? POPS : 1;
        going = blowing = waits = 0;
        again = round.size() * 2;
        at = null;
    }

    @Override
    public void tick(Makeshift m, int t) {
        if (t > LONGEST) {
            over = true;
            return;
        }
        // Between one and the next is when it can stop for something of its own.
        if (at == null && !MarksTwoArc.on(m) && Learning.late(m)) {
            over = true;
            return;
        }
        if (at == null && !round.isEmpty()) {
            if (waits-- > 0) return;
            waits = 0;
            at = round.poll();
            going = blowing = 0;
        }
        if (at != null) {
            if (blowing > 0) blows(m);
            else goes(m);
            return;
        }
        if (MarksTwoArc.on(m) || m.act() == MarksTwoActs.POPS) return;
        if (waits-- > 0) return;
        waits = BETWEEN;
        MarksTwoArc up = pops-- > 0 ? MarksTwoArc.pop(m, HIGH, LEAST) : null;
        if (up == null) over = true;
        else up.begin(m);
    }

    private void goes(Makeshift m) {
        if (!minds(at) || going > EACH) {
            // Busy just now with something of its own: it comes back to it, after the rest.
            if (again > 0 && going <= EACH && soon(at)) {
                again--;
                round.add(at);
                waits = BUSY;
            }
            at = null;
            m.walk().halt(m);
            return;
        }
        Vec3 to = at.position().subtract(m.position());
        if (to.horizontalDistance() < BESIDE && Math.abs(to.y) < 0.8 && m.onGround()) {
            m.walk().halt(m);
            m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
            turn(m, at.position());
            Held.hold(at, MarksTwoActs.BLOWN + 4);
            m.act(MarksTwoActs.BLOWS);
            blowing = 1;
            return;
        }
        if (going++ % 50 == 0 || !m.walk().going(m) && going % 20 == 0) MarksTwoLooking.go(m, at.position());
    }

    private void blows(Makeshift m) {
        if (++blowing == MarksTwoActs.BLOWN) {
            puffs(m, at.position(), 0.8f);
            shoved(at, m);
        }
        if (blowing > MarksTwoActs.LENGTHS.get(MarksTwoActs.BLOWS)) at = null;
    }

    /** Hardly a touch: it answers as it would a hand, and goes nowhere but a little way up. Nothing is passed on. */
    static void shoved(Makeshift hit, Makeshift by) {
        if (!minds(hit) || hit.position().subtract(by.position()).horizontalDistance() > BESIDE + 0.6) return;
        turn(hit, by.position());
        hit.walk().halt(hit);
        Held.hold(hit, 20);
        if (!PlayActs.play(hit, PlayActs.PAT)) return;
        Noise.of(hit, Makeshift.BELLY, SoundType::getHitSound, 0.4f, 1.1f);
        hit.setDeltaMovement(0, LIFTS, 0);
    }

    /** A puff of soot out from under there. */
    static void puffs(Makeshift m, Vec3 under, float loud) {
        ServerLevel level = (ServerLevel) m.level();
        level.sendParticles(ModParticles.SOOT.get(), under.x, under.y + 0.08, under.z, 16, 0.22, 0.03, 0.22, 0.05);
        level.sendParticles(ParticleTypes.POOF, under.x, under.y + 0.1, under.z, 5, 0.2, 0.02, 0.2, 0.03);
        Noise.make(m, SoundEvents.WIND_CHARGE_BURST.value(), 0.35f * loud, 1.5f);
    }
}
