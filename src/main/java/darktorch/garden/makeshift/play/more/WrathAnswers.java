package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Clasps;
import darktorch.garden.makeshift.play.FistWant;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A wrath belly gives a knock back, once: it stays where it is, turns, and butts whoever knocked it. Then it is spent, and stands steaming. Hit
 * again before it has got over that, or by a knock that is itself a wrath one's answer, it falls in three as stone does.
 */
public final class WrathAnswers {
    private WrathAnswers() {}

    /** How near whoever knocked it must be for the butt to land, and how near a player must be to be butted at. */
    private static final double REACH = 1.6, NOTICES = 6;
    /** Ticks between puffs of steam. */
    private static final int STEAMS = 6;
    private static final String NOTE = "wrath.answer";

    private static final class Answer {
        final @Nullable Makeshift to;
        final long began;
        boolean landed;

        Answer(@Nullable Makeshift to, long began) {
            this.to = to;
            this.began = began;
        }
    }

    /** From the moment it turns to when it has cooled. */
    public static boolean spent(Makeshift m) {
        return m.notes.get(NOTE) instanceof Answer a && m.level().getGameTime() - a.began < FamiliesTwo.LENGTHS.get(FamiliesTwo.ANSWERS) + FamiliesTwo.LENGTHS.get(FamiliesTwo.SPENT);
    }

    /** False if it has nothing to answer with, and is knocked as stone is. */
    public static boolean knocked(Makeshift m, Vec3 way, @Nullable Makeshift hitter, @Nullable Entity by) {
        if (WrathKnock.answered(by) || spent(m) || !PlayActs.free(m)) return false;
        Makeshift to = hitter != null ? hitter : by instanceof Makeshift b && b != m && near(m, b) ? b : behind(m, way);
        Vec3 towards = to != null ? to.position().subtract(m.position()) : by instanceof Player p && p.distanceTo(m) < NOTICES ? p.position().subtract(m.position()) : way.reverse();
        FamiliesTwo.stops(m);
        Knocked.turn(m, towards);
        PlayActs.play(m, FamiliesTwo.ANSWERS);
        m.notes.put(NOTE, new Answer(to, m.level().getGameTime()));
        return true;
    }

    private static boolean near(Makeshift m, Makeshift o) {
        return o.position().subtract(m.position()).horizontalDistance() < REACH && Math.abs(o.getY() - m.getY()) < 1;
    }

    /** Whoever stands where the knock came from: it was passed on by something that doesn't say who it is. */
    private static @Nullable Makeshift behind(Makeshift m, Vec3 way) {
        Makeshift best = null;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(REACH), o -> o != m && near(m, o))) {
            Vec3 to = o.position().subtract(m.position()).multiply(1, 0, 1);
            if (to.normalize().dot(way) < -0.7 && (best == null || o.distanceToSqr(m) < best.distanceToSqr(m))) best = o;
        }
        return best;
    }

    static void tick(Makeshift m) {
        if (!(m.notes.get(NOTE) instanceof Answer a)) return;
        if (!spent(m) || m.family(Makeshift.BELLY) != Family.WRATH) {
            m.notes.remove(NOTE);
            if (m.act() == FamiliesTwo.SPENT) m.act(0);
            return;
        }
        long t = m.level().getGameTime() - a.began;
        if (PlayActs.free(m)) Held.hold(m, 2);
        if (m.act() == FamiliesTwo.ANSWERS) {
            if (!a.landed && t >= FistWant.LANDS) {
                a.landed = true;
                lands(m, a.to);
            }
            return;
        }
        if (t < FamiliesTwo.LENGTHS.get(FamiliesTwo.ANSWERS)) return;
        // Whatever has it falling down or up again comes first.
        if (m.act() == 0) m.act(FamiliesTwo.SPENT);
        if (t % STEAMS == 0) ((ServerLevel) m.level()).sendParticles(ParticleTypes.CLOUD, m.getX(), m.getY() + 1.3, m.getZ(), 1, 0.12, 0.05, 0.12, 0.01);
    }

    private static void lands(Makeshift m, @Nullable Makeshift to) {
        Noise.of(m, Makeshift.HEAD, SoundType::getHitSound, 0.8f, 0.75f);
        if (to == null || to.isRemoved() || !near(m, to)) return;
        Clasps.touched(m, to);
        Knocked.knock(to, to.position().subtract(m.position()), FistWant.STRENGTH + m.family(Makeshift.HEAD).weight, new WrathKnock(m));
    }
}
