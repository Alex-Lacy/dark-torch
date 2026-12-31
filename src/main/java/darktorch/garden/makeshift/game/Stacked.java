package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.doing.Doing;

/** Standing in a stack, or getting up from one: it does nothing else until it's out of it. */
public final class Stacked implements Doing {
    /** Ticks after which being trodden on, sneezing and cheering are all over. */
    private static final int PASSES = 36;

    @Override
    public boolean wants(Makeshift m) {
        return busy(m);
    }

    private static boolean busy(Makeshift m) {
        return Stack.of(m) != null || Stack.fallen(m);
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
        // These come to nothing by themselves, and have to be cleared for the next to show.
        if (m.act() >= GameActs.BOING && m.act() <= GameActs.CHEER && m.act() != GameActs.TUMBLE && m.into(0) > PASSES) m.act(Acts.NONE);
        if (m.notes.get(Stack.FALLEN) instanceof Stack.Fall f) Stack.falling(m, f, m.level().getGameTime());
        else if (m.isNoGravity() && Stack.of(m) == null && !m.notes.containsKey(Climb.ON)) m.setNoGravity(false);
    }
}
