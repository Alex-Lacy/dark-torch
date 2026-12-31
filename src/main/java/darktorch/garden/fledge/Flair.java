package darktorch.garden.fledge;

import darktorch.garden.fledge.Course.Beat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;

/**
 * What a bird's {@link Grade} adds to the way it flies, at one moment, for a screen to draw. It is never more than drawing: where the bird is, how fast it comes and
 * when its wings open are the same for all three, and from {@link #QUIET} ticks before they open until its feet touch, so is everything about how it's held.
 *
 * @param left how far its left wing has got away from it, 0 to 1: flung up over its back; below 0 the same, but it buckles in the middle
 * @param right the same for the right
 * @param bank how far over it leans to its left (degrees)
 * @param aside how far it has slid to its left (blocks)
 * @param drop how far it has slid the way its belly faces
 * @param roll how much of one whole roll it has done, 0 to 1
 * @param glide how much its wings are held out for that, 0 to 1
 * @param fan how much wider than usual its tail is, 0 to 1
 * @param ribbon ribbons grow from the tips of its first wings
 * @param shed how many puffs of down it has lost on this way
 */
public record Flair(float left, float right, float bank, float aside, float drop, float roll, float glide, float fan, boolean ribbon, int shed) {
    public static final Flair NONE = still(false, 0);

    /** Nothing differs from this long before the wings open. */
    static final int QUIET = 6;
    /** A round is at least this long before a way down, so that there's room for a roll in the end of it after setting off. */
    static final int ROUND_BEFORE = 44;
    /** The roll and the ribbons begin this long before the round is over. The roll itself is from and until these. */
    private static final int BEGINS = 14, ROLLS = 13, ROLLED = 3, OPENS_OUT = 2;
    /** How much longer the two landings are than the plain one. */
    static final int STUMBLE = 12, BOW = 16;

    /** One slip: how long it is, and when in it the wing is out, is yanked back, and all is well again; and when the down comes off. On a way down as long as the last of these there is time to see more of it, and it takes that much longer. */
    private static final int SLIP = 10, ROOMY = 36;
    private static final float SLOWER = 1.5f;
    private static final float OUT = 3, HELD = 5, BACK = 8, SHEDS = 3;
    /** It's over this long before the wings open. Ways down as long as this have two. */
    private static final int OVER = QUIET, LONG = 60;
    private static final float FIRST = 0.4f, SECOND = 0.7f;
    private static final float BANK = 25, SWINGS_BACK = -12, ASIDE = 0.5f, DROP = 0.6f, SWAYS_DROP = 1.1f, SWAYS_BANK = 0.3f;

    private static Flair still(boolean ribbon, int shed) {
        return new Flair(0, 0, 0, 0, 0, 0, 0, 0, ribbon, shed);
    }

    /** The end of the round, so many ticks (below 0) before a way down begins. */
    static Flair before(Grade g, float t) {
        if (g != Grade.FLOURISHED || t < -BEGINS) return NONE;
        float in = Mth.clamp((t + BEGINS) / OPENS_OUT, 0, 1), out = Mth.clamp(-t / OPENS_OUT, 0, 1);
        return new Flair(0, 0, 0, 0, 0, Mth.smoothstep(Mth.clamp((t + ROLLS) / (ROLLS - ROLLED), 0, 1)), Math.min(in, out), in, true, 0);
    }

    /** Its feet are on their way to a fist that has caught it. */
    static Flair caught(Grade g) {
        return g == Grade.FLOURISHED ? still(true, 0) : NONE;
    }

    /** So many ticks into a way down whose wings open at {@code opens}. */
    static Flair at(Grade g, Manoeuvre how, int opens, List<Beat> beats, float tick) {
        if (g == Grade.CLEAN) return NONE;
        if (g == Grade.FLOURISHED) {
            if (tick >= opens - QUIET) return still(true, 0);
            // Its tail is as wide as ever before the wings go in.
            return new Flair(0, 0, 0, 0, 0, 0, 0, Mth.clamp((opens - QUIET - tick) / QUIET, 0, 1), true, 0);
        }
        List<Slip> slips = slips(how, opens, beats);
        int shed = 0;
        for (Slip s : slips) if (tick >= s.from + SHEDS * s.slow) shed++;
        if (tick >= opens - QUIET) return still(false, shed);
        for (Slip s : slips) {
            float t = (tick - s.from) / s.slow;
            if (t <= 0 || t >= SLIP || s.kind == Kind.ONLY_DOWN) continue;
            float wing = t < OUT ? Mth.smoothstep(t / OUT) : 1 - Mth.smoothstep(Mth.clamp((t - HELD) / (BACK - HELD), 0, 1));
            float gone = t < OUT ? Mth.smoothstep(t / OUT) : 1 - Mth.smoothstep(Mth.clamp((t - HELD) / (SLIP - HELD), 0, 1));
            float bank = t < OUT ? BANK * Mth.smoothstep(t / OUT) : t < HELD ? BANK : t < BACK ? Mth.lerp(Mth.smoothstep((t - HELD) / (BACK - HELD)), BANK, SWINGS_BACK) : SWINGS_BACK * (1 - Mth.smoothstep((t - BACK) / (SLIP - BACK)));
            // Tucked in, one wing gets out; held out, one folds up.
            float turned = s.kind == Kind.GETS_OUT ? wing : -wing;
            int side = s.left ? 1 : -1;
            return new Flair(s.left ? turned : 0, s.left ? 0 : turned, side * bank * (sways(how) ? SWAYS_BANK : 1), side * ASIDE * gone, (sways(how) ? SWAYS_DROP : DROP) * gone, 0, 0, 0, false, shed);
        }
        return still(false, shed);
    }

    /** On these it goes from side to side or up and down anyway, and a slip has to be deeper to be seen for one. It leans over in every turn too, so then it hardly does: one wing straight up and the other level is what it never looks like otherwise. */
    private static boolean sways(Manoeuvre how) {
        return how == Manoeuvre.SQUALL || how == Manoeuvre.TIDE || how == Manoeuvre.ASHFALL;
    }

    private enum Kind { GETS_OUT, FOLDS, ONLY_DOWN }

    private record Slip(int from, float slow, boolean left, Kind kind) {}

    /** When it slips on a way down, and how. */
    private static List<Slip> slips(Manoeuvre how, int opens, List<Beat> beats) {
        List<Slip> out = new ArrayList<>();
        // It stands on the ground, or hangs dead still, at the end of these; and goes behind whoever it comes to on that.
        int last = opens - OVER;
        for (Beat b : beats) if (b.act() == Act.LAND) last = Math.min(last, b.tick());
        if (how == Manoeuvre.HANG) last = Math.min(last, hangs(opens));
        float slow = opens < ROOMY ? 1 : SLOWER;
        int half = Math.round(SLIP * slow / 2);
        if (how == Manoeuvre.MIRROR) out.add(slip(Math.round(opens * 0.05f), last, slow, beats, true));
        else {
            out.add(slip(Math.round(opens * FIRST) - half, last, slow, beats, true));
            if (opens >= LONG && last > opens * SECOND + half) {
                Slip again = slip(Math.round(opens * SECOND) - half, last, slow, beats, false);
                // One is over before the next.
                if (again.from >= out.getFirst().from + SLIP * slow) out.add(again);
            }
        }
        return out;
    }

    /** The tick a bird that hangs stops at, going by how long all of it is. */
    private static int hangs(int opens) {
        return 6 + 11 * (opens - 22) / 21;
    }

    private static Slip slip(int from, int last, float slow, List<Beat> beats, boolean left) {
        int all = Math.round(SLIP * slow);
        from = Math.max(0, Math.min(from, last - all));
        // Not while the wings are going in or out for another reason: after that, or before it.
        for (Beat b : beats) if (b.tick() > from && b.tick() < from + all && kind(beats, b.tick() - 1) != kind(beats, b.tick())) {
            if (b.tick() + all <= last) from = b.tick();
            else if (b.tick() - all >= 0) from = b.tick() - all;
            break;
        }
        return new Slip(from, slow, left, kind(beats, from + (int) (OUT * slow)));
    }

    private static Kind kind(List<Beat> beats, int tick) {
        Act now = Act.STOOP;
        for (Beat b : beats) if (b.tick() <= tick) now = b.act();
        return now == Act.STOOP ? Kind.GETS_OUT : now == Act.TUMBLE ? Kind.ONLY_DOWN : Kind.FOLDS;
    }

    /** The same to the other side. */
    public Flair mirrored() {
        return new Flair(right, left, -bank, -aside, drop, roll, glide, fan, ribbon, shed);
    }

    /** Whether it's held just as a bird of any other grade is. */
    boolean plain() {
        return left == 0 && right == 0 && bank == 0 && aside == 0 && drop == 0 && roll % 1 == 0 && glide == 0 && fan == 0;
    }
}
