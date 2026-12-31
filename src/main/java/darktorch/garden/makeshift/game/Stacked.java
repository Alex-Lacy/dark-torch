package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;

/** Standing in a stack, getting up from one or standing beside it, or pointing at one: it does nothing else until that is over. */
public final class Stacked implements Doing {
    /** Ticks after which being trodden on, sneezing and cheering are all over. */
    private static final int PASSES = 36;

    @Override
    public boolean wants(Makeshift m) {
        return busy(m);
    }

    private static boolean busy(Makeshift m) {
        return Stack.of(m) != null || Stack.fallen(m) || Stack.aside(m) || m.act() == GameActs.POINTS;
    }

    @Override
    public void start(Makeshift m) {
        m.walk().halt(m);
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return !busy(m);
    }

    @Override
    public boolean holds() {
        return true;
    }

    /** Every tick, whatever it is doing. */
    public static void check(Makeshift m) {
        if (m.notes.get(Stack.IN) instanceof Stack s) {
            if (s.over()) m.notes.remove(Stack.IN);
            else m.walk().halt(m);
        }
        if (Stack.aside(m)) {
            Stack.lands(m);
            // Its feet smoke for as long as it blows on them.
            if (m.act() == GameActs.HOT && m.onGround() && (int) m.into(0) % 8 == 0) ((ServerLevel) m.level()).sendParticles(ParticleTypes.SMOKE, m.getX(), m.getY() + 0.1, m.getZ(), 2, 0.12, 0.03, 0.12, 0.005);
            if (m.onGround() && m.into(0) > 2) m.setDeltaMovement(m.getDeltaMovement().multiply(0.6, 1, 0.6));
        }
        if (m.act() == GameActs.POINTS) Points.looks(m);
        // These come to nothing by themselves, and have to be cleared for the next to show.
        if (m.act() >= GameActs.BOING && m.act() <= GameActs.CHEER && m.act() != GameActs.TUMBLE && m.into(0) > PASSES) GameActs.over(m);
        if (m.notes.get(Stack.FALLEN) instanceof Stack.Fall f) Stack.falling(m, f, m.level().getGameTime());
        else if (m.isNoGravity() && Stack.of(m) == null && !m.notes.containsKey(Climb.ON)) m.setNoGravity(false);
    }
}
