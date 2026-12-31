package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Held;
import java.util.UUID;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/**
 * On dream feet it goes about asleep, with its dots shut, and opens them when its owner comes near or a hand has just patted it. A dream belly that
 * has been patted yawns, and leans on the leg of whoever did it if they stay by.
 */
public final class DreamSleeps {
    private DreamSleeps() {}

    /** Blocks: how near its owner is when its dots open, how near a leg must be to lean on, and how far that may go before it gives up. */
    public static final double OWNER = 4;
    private static final double LEG = 1.4, GONE = 1.7;
    /** Ticks a pat keeps its dots open. */
    public static final int PATTED = 100;
    private static final int LOOKS = 5;
    private static final String NOTE = "dream.sleeps";

    private static final class Sleep {
        /** When the last pat it was given began, and whose it was. */
        long patted = -PATTED;
        @Nullable UUID by;
        boolean leans;
    }

    /**
     * Whether its dots are open on feet that sleepwalk. A creature of Minecraft's has one thing sent about it that nothing here has any use for,
     * whether it is after somebody, and this is sent as that.
     */
    public static boolean open(Makeshift m) {
        return m.isAggressive();
    }

    static void tick(Makeshift m) {
        boolean feet = m.block(Makeshift.FEET) != null && m.family(Makeshift.FEET) == Family.DREAM, belly = m.block(Makeshift.BELLY) != null && m.family(Makeshift.BELLY) == Family.DREAM;
        if (!feet && open(m)) m.setAggressive(false);
        if (!feet && !belly) return;
        Sleep s = (Sleep) m.notes.computeIfAbsent(NOTE, k -> new Sleep());
        long now = m.level().getGameTime(), since = now - (long) m.into(0);
        if (m.act() == PlayActs.PAT && since != s.patted) {
            s.patted = since;
            Player p = m.level().getNearestPlayer(m, OWNER + 1);
            s.by = p == null ? null : p.getUUID();
            s.leans = belly;
        }
        boolean patted = now - s.patted < PATTED;
        if (feet && ((m.tickCount + m.getId()) % LOOKS == 0 || patted && !open(m))) {
            Player owner = m.owner == null ? null : m.level().getPlayerByUUID(m.owner);
            boolean open = patted || owner != null && !owner.isSpectator() && owner.distanceTo(m) < OWNER;
            if (open != open(m)) m.setAggressive(open);
        }
        if (belly) leans(m, s, patted);
    }

    private static void leans(Makeshift m, Sleep s, boolean patted) {
        Player p = s.by == null ? null : m.level().getPlayerByUUID(s.by);
        if (m.act() == FamiliesTwo.LEANS_ON) {
            if (p == null || p.distanceTo(m) > GONE || !patted) m.act(0);
            return;
        }
        // Once for each pat, as soon as that is over.
        if (!s.leans || m.act() == PlayActs.PAT) return;
        s.leans = false;
        if (!patted || p == null || p.distanceTo(m) > LEG || !PlayActs.idle(m) || Knocked.sliding(m)) return;
        m.walk().halt(m);
        Knocked.turn(m, p.position().subtract(m.position()));
        if (PlayActs.play(m, FamiliesTwo.LEANS_ON)) Held.hold(m, FamiliesTwo.LENGTHS.get(FamiliesTwo.LEANS_ON));
    }
}
