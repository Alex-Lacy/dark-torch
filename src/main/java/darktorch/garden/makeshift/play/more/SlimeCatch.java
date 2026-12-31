package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Noise;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A slime belly catches a knock. Whoever ran into it is held against it, both of them wobbling, and then pops off one block clear. Only a makeshift sticks. */
public final class SlimeCatch {
    private SlimeCatch() {}

    /** Ticks it holds on, and the hop after: ticks, blocks along, and blocks up. */
    public static final int HOLDS = 20, HOP = 10;
    private static final double CLEAR = 1.45, HIGH = 0.5;
    /** Which way it hops, in degrees from straight back, in the order they're tried. */
    private static final int[] TURNS = {0, 45, -45, 90, -90, 135, -135};
    private static final String STUCK = "stuck";

    private record Stuck(Makeshift to, Vec3 away, long until) {}

    public static boolean stuck(Makeshift m) {
        return m.notes.containsKey(STUCK);
    }

    /** {@code hitter} is a makeshift that ran into it, if one did. Nothing is passed on. */
    public static void knocked(Makeshift m, Vec3 way, @Nullable Makeshift hitter) {
        if (hitter == null || !PlayActs.play(hitter, FamiliesOne.STUCK)) return;
        hitter.walk().halt(hitter);
        hitter.notes.put(STUCK, new Stuck(m, way.reverse(), m.level().getGameTime() + HOLDS));
        Held.hold(m, HOLDS + HOP);
        Held.hold(hitter, HOLDS + HOP);
    }

    static void tick(Makeshift m) {
        if (!(m.notes.get(STUCK) instanceof Stuck s)) return;
        // Something else has hold of it now.
        if (m.act() != FamiliesOne.STUCK) {
            m.notes.remove(STUCK);
            return;
        }
        m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
        if (m.level().getGameTime() < s.until && !s.to.isRemoved()) return;
        m.notes.remove(STUCK);
        Vec3 by = Vec3.ZERO;
        for (int turn : TURNS) {
            Vec3 to = s.away.yRot((float) Math.toRadians(turn)).scale(CLEAR);
            if (!FamiliesOneFlights.clear(m, to, HIGH)) continue;
            by = to;
            break;
        }
        FamiliesOneFlights.go(m, by, HIGH, HOP, null);
        Noise.make(m, SoundEvents.SLIME_JUMP_SMALL, 0.8f, 1.5f);
        ((ServerLevel) m.level()).sendParticles(ParticleTypes.ITEM_SLIME, m.getX() - s.away.x * 0.3, m.getY() + 0.5, m.getZ() - s.away.z * 0.3, 8, 0.1, 0.2, 0.1, 0.05);
    }
}
