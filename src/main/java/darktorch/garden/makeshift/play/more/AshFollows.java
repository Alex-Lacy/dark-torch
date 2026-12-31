package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.play.PlayActs;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** With nothing better to do near a trail of ashy prints, it steps along them, from one to the next, until they run out. */
public final class AshFollows implements Doing {
    /** How near whoever left them is looked for, how near a print is to set out from, how near is on it, and how near it steps straight to it. */
    private static final double SEES = 16, NEAR = 4, ON = 0.45, STEPS = 1.7;
    /** Fewer than this are no trail. */
    private static final int LEAST = 3;
    private static final int LONGEST = 400, REST = 500, SOON = 40, FIRST = 160, EACH = 60;

    private @Nullable Makeshift whose;
    private AshPrints.@Nullable Print to;
    private int trying;
    private long next;

    @Override
    public boolean wants(Makeshift m) {
        long now = m.level().getGameTime();
        if (now < next || m.stays || m.sits() || !PlayActs.idle(m) || !m.onGround()) return false;
        next = now + 20;
        for (Makeshift o : m.level().getEntitiesOfClass(Makeshift.class, m.getBoundingBox().inflate(SEES), o -> o != m)) {
            List<AshPrints.Print> all = AshPrints.left(o);
            int first = -1;
            for (int i = 0; i < all.size(); i++) if (far(m, all.get(i)) < NEAR && (first < 0 || far(m, all.get(i)) < far(m, all.get(first)))) first = i;
            if (first < 0 || all.size() - first < LEAST) continue;
            whose = o;
            to = all.get(first);
            return true;
        }
        return false;
    }

    private static double far(Makeshift m, AshPrints.Print p) {
        return Math.abs(p.at().y - m.getY()) > 1.2 ? Double.MAX_VALUE : p.at().subtract(m.position()).horizontalDistance();
    }

    /** Which print it is on its way to, for whoever wants to know. */
    static boolean follows(Makeshift m) {
        return m.notes.containsKey("follows prints");
    }

    @Override
    public void start(Makeshift m) {
        m.notes.put("follows prints", true);
        trying = EACH - FIRST;
        m.walk().go(m, to.at());
    }

    @Override
    public void tick(Makeshift m, int t) {
        if (to == null) return;
        if (far(m, to) < ON) {
            AshPrints.Print from = to;
            to = AshPrints.left(whose).stream().filter(p -> p.number() > from.number()).findFirst().orElse(null);
            trying = 0;
        } else if (++trying > EACH) to = null;
        else if (far(m, to) < STEPS) {
            // Its way there would end somewhere in the same block. A print is to be stepped on.
            if (m.walk().going(m)) m.walk().halt(m);
            m.getMoveControl().setWantedPosition(to.at().x, to.at().y, to.at().z, 1);
        } else if (trying % 10 == 9 && !m.walk().going(m)) m.walk().go(m, to.at());
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return to == null || whose.isRemoved() || t > LONGEST || !PlayActs.free(m);
    }

    @Override
    public void stop(Makeshift m) {
        m.notes.remove("follows prints");
        m.walk().halt(m);
        // Called away in the middle of it, it soon comes back to it.
        next = m.level().getGameTime() + (to == null ? REST + m.getRandom().nextInt(REST) : SOON);
    }
}
