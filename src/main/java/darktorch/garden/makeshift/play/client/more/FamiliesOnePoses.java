package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPose;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.more.FamiliesOne;
import java.util.Map;

/** How the acts and the moves of slime, glass, loose, ash, star and night look. Each has a class of its own. */
public final class FamiliesOnePoses {
    private FamiliesOnePoses() {}

    /** By act. */
    public static final Map<Integer, ActPose> ALL = Map.of(
            FamiliesOne.STUCK, (b, t, m) -> SlimePoses.stuck(b, t),
            FamiliesOne.SLID_OVER, (b, t, m) -> LoosePoses.slidOver(b, t),
            FamiliesOne.STANDS_IN_RAIN, (b, t, m) -> NightPoses.inRain(b, t),
            FamiliesOne.LETS_GO, (b, t, m) -> NightPoses.letsGo(b, t),
            FamiliesOne.GATHERS, (b, t, m) -> LoosePoses.gathers(b, t));

    /** Whether it stays the right way up however heavy its head is, and wherever the knock comes from. */
    public static boolean keepsItsFeet(Family belly) {
        return belly == Family.SLIME || belly == Family.LOOSE || belly == Family.ASH || belly == Family.STAR || belly == Family.NIGHT;
    }

    /** Run every frame for every makeshift, after its walk and before its act: for what shows whatever it is doing. */
    public static void always(Body b, Makeshift m, float partial) {
        Family feet = m.family(FEET), belly = m.family(BELLY);
        if (feet == Family.STAR) StarPoses.hovers(b, m, partial);
        if (feet == Family.NIGHT && !m.stilts()) NightPoses.treads(b, m, partial);
        if (belly == Family.GLASS || feet == Family.GLASS) GlassPoses.looksAside(b, m, partial);
        if (belly == Family.STAR) StarPoses.borne(b, m, partial);
        if (belly == Family.NIGHT) NightPoses.rises(b, m, partial);
    }

    /** A signature move. {@code light} is 1 in wool, and a tenth in copper. */
    public static void move(Move move, Body b, float t, Makeshift m, float light) {
        switch (move) {
            case WOBBLE -> SlimePoses.wobble(b, t, light);
            case TIPTOE -> GlassPoses.tiptoe(b, t, light);
            case HEAP -> LoosePoses.heap(b, t, light);
            case DUST -> AshPoses.dust(b, t, light);
            case ORBIT -> StarPoses.orbit(b, t, light);
            case VIGIL -> NightPoses.vigil(b, t, light);
            default -> {}
        }
    }

    // ---- What the six share ----

    /** Through these, in pairs of when and what, easing from each to the next. */
    static float keys(float t, float... at) {
        if (t <= at[0]) return at[1];
        for (int i = 2; i < at.length; i += 2) if (t <= at[i]) return at[i - 1] + (at[i + 1] - at[i - 1]) * smooth(part(t, at[i - 2], at[i]));
        return at[at.length - 1];
    }

    /** That much of the way from as it stands to this. */
    static float some(float much, float to) {
        return 1 + (to - 1) * much;
    }

    /** Moves that much towards a mark, for what follows something a little late. */
    static float after(float now, float want, float most) {
        return now + Math.clamp(want - now, -most, most);
    }

    /** Ticks since this was last asked of it, and never many. */
    static final class Clock {
        private float at = Float.NaN;

        float since(Makeshift m, float partial) {
            float now = m.tickCount + partial, since = Float.isNaN(at) ? 0 : Math.clamp(now - at, 0, 5);
            at = now;
            return since;
        }
    }

    /** Both mitts together before its belly. */
    static void clasped(Body b, float out, float up) {
        mitts(b, out, 1.6f, up, 4.6f);
    }
}
