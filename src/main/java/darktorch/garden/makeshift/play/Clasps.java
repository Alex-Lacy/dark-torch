package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.game.GameActs;
import darktorch.garden.makeshift.game.Stack;
import darktorch.garden.makeshift.walk.Held;

/** Two who have shared enough climbs and knocks to hold on to each other clasp mitts, once: there and then, or as soon as both are over the knock that did it. */
public final class Clasps {
    private Clasps() {}

    private static final String DUE = "clasp";
    /** No further apart than this. */
    private static final double NEAR = 4;

    /** A knock passed from one to the other, or one climbing onto the other. */
    public static void touched(Makeshift a, Makeshift b) {
        Records.shared(a, b);
        if (Records.gripped(a, b)) a.notes.put(DUE, b);
    }

    public static void tick(Makeshift m) {
        if (!(m.notes.get(DUE) instanceof Makeshift o)) return;
        if (o.isRemoved() || o.level() != m.level()) {
            m.notes.remove(DUE);
            return;
        }
        Stack in = Stack.of(m);
        if (in != Stack.of(o) || m.distanceTo(o) > NEAR || !ready(m) || !ready(o)) return;
        m.notes.remove(DUE);
        for (Makeshift each : new Makeshift[] {m, o}) {
            each.act(PlayActs.CLASP);
            // In a stack, they stand as it does.
            if (in != null) continue;
            each.walk().halt(each);
            Held.hold(each, PlayActs.length(PlayActs.CLASP));
            Knocked.turn(each, (each == m ? o : m).position().subtract(each.position()));
        }
    }

    private static boolean ready(Makeshift m) {
        return m.act() == GameActs.STACKED || PlayActs.free(m) && m.act() != PlayActs.KNOCKED && m.act() != PlayActs.KNOCKED_ON && !Knocked.sliding(m) && !m.headOut();
    }
}
