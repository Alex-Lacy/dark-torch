package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import java.util.Arrays;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * What holds a stack of makeshifts up: what each weighs, what each can bear, what each belly does to whoever steps on it, and how much the whole
 * of it sways. {@code holds}, wherever it is asked for, says of each, bottom first, whether it holds on to the one right under it, as two do who
 * have climbed and been knocked together often enough. The bottom one has nobody to hold on to.
 */
public final class StackRules {
    private StackRules() {}

    /** Each bears this many times the weight of its own feet and belly, and one with a belly of kingdomstone this many. */
    public static final int BEARS = 3, KINGDOM_BEARS = 4;
    /** Swaying more than this, it goes over. */
    public static final double TOPPLES = 6;
    /** What a wooden belly adds while it is stood on, and what a loose one that is stood on takes off, once for the whole stack. */
    public static final double ROCKS = 1, STEADIES = 1;
    /** What each shake adds, and for how many ticks: hay sneezing, slime letting go of a foot, wool throwing somebody up. */
    public static final double SNEEZE_SHAKES = 2, SLIME_SHAKES = 1, BOING_SHAKES = 1;
    public static final int SHAKES = 40, BOING_SHAKES_FOR = 30;
    /** How many stone and paper take on top before the one comes apart and the other slips out. */
    public static final int HOLDS = 2;
    /** What a belly of nightstone leaves of a rival's shove, however many there are. */
    public static final double NIGHT_TAKES = 0.5;

    /** What one makeshift is, for this. Null where it has no block. */
    public record Built(@Nullable Family feet, @Nullable Family belly, @Nullable Family head) {
        static Built of(Makeshift m) {
            return new Built(at(m, Makeshift.FEET), at(m, Makeshift.BELLY), at(m, Makeshift.HEAD));
        }

        private static @Nullable Family at(Makeshift m, int place) {
            return m.block(place) == null ? null : m.family(place);
        }

        private static int weight(@Nullable Family f) {
            return f == null ? 0 : f.weight;
        }

        public int weight() {
            return weight(feet) + weight(belly) + weight(head);
        }

        public int bears() {
            return (belly == Family.KINGDOM ? KINGDOM_BEARS : BEARS) * (weight(feet) + weight(belly));
        }
    }

    /** What it really weighs. */
    public static int weight(List<Built> stack) {
        return stack.stream().mapToInt(Built::weight).sum();
    }

    private static boolean holds(boolean[] holds, int i) {
        return i > 0 && i < holds.length && holds[i];
    }

    /**
     * What each of them adds to the sway, bottom first: what it carries beyond what it can bear, and one for a wooden belly that is stood on. One
     * that holds on to who is under it is carried so well that it counts for half, rounded up.
     */
    public static double[] strains(List<Built> stack, boolean... holds) {
        double[] each = new double[stack.size()];
        int above = 0;
        for (int i = stack.size() - 1; i >= 0; i--) {
            Built b = stack.get(i);
            each[i] = Math.max(0, above - b.bears()) + (i < stack.size() - 1 && b.belly == Family.WOOD ? ROCKS : 0);
            above += holds(holds, i) ? (b.weight() + 1) / 2 : b.weight();
        }
        return each;
    }

    /** What is taken off however much it sways, for a loose belly that settles under whoever stands on it. */
    public static double steadied(List<Built> stack) {
        for (int i = 0; i < stack.size() - 1; i++) if (stack.get(i).belly == Family.LOOSE) return STEADIES;
        return 0;
    }

    /** How much it sways by itself. */
    public static double sway(List<Built> stack, boolean... holds) {
        return Math.max(0, Arrays.stream(strains(stack, holds)).sum() - steadied(stack));
    }

    /** What is left of another stack's shove. */
    public static double shoved(List<Built> stack, double shove) {
        return stack.stream().anyMatch(b -> b.belly == Family.NIGHT) ? shove * NIGHT_TAKES : shove;
    }

    /** What a belly does to one that steps on it. */
    enum Answer {
        /** Bears it, throws it a place higher, sneezes, and lets its foot go again with a pop. */
        STEADY, BOINGS, SNEEZES, STICKS,
        /** It is one too many, and the whole stack comes down. */
        FALLS_APART,
        /** It slides off the side, falls through to the one below, or hops off with hot feet. */
        SLIDES, DROPS, TOO_HOT,
        /** The one stepped on goes out from under it, and all above come down a place. */
        STEPS_OUT;

        /** Whether everyone is still where they were, or on the way there. */
        boolean stays() {
            return this == STEADY || this == BOINGS || this == SNEEZES || this == STICKS;
        }
    }

    /**
     * Too hot comes before too many, that before whether they hold on to each other, and that before what is on the climber's feet. {@code on} is
     * how many would be standing on it, the climber too.
     */
    public static Answer answer(Built on, Built climber, int many, boolean friend) {
        if (on.belly == null) return Answer.STEADY;
        return switch (on.belly) {
            case WRATH -> hard(climber.feet) ? Answer.STEADY : Answer.TOO_HOT;
            case STONE -> many > HOLDS ? Answer.FALLS_APART : Answer.STEADY;
            case PAPER -> many > HOLDS ? Answer.STEPS_OUT : Answer.STEADY;
            case WOOL -> friend ? Answer.STEADY : Answer.BOINGS;
            case HAY -> Answer.SNEEZES;
            case SLIME -> Answer.STICKS;
            case ICE, MERCY -> friend || grips(climber.feet) ? Answer.STEADY : Answer.SLIDES;
            case DARK -> friend ? Answer.STEADY : Answer.DROPS;
            case GLASS -> !friend && hard(climber.feet) ? Answer.STEPS_OUT : Answer.STEADY;
            case METAL, WOOD, GILT, LOOSE, ASH, STAR, NIGHT, LAUREL, DREAM, KINGDOM -> Answer.STEADY;
        };
    }

    /** Feet that hold on where it is slippery. */
    static boolean grips(@Nullable Family feet) {
        return feet == Family.HAY || feet == Family.WOOL || feet == Family.DARK || feet == Family.SLIME || feet == Family.MERCY;
    }

    /** Feet that don't mind heat, and that glass doesn't care for. */
    static boolean hard(@Nullable Family feet) {
        return feet == Family.METAL || feet == Family.STONE || feet == Family.NIGHT || feet == Family.WRATH || feet == Family.GILT || feet == Family.KINGDOM;
    }

    /**
     * Whether these, climbing on one after another, end up in this order without anyone going astray on the way. A climber passes whoever is below
     * as a stranger, and only {@code holds} on to the one it ends up standing on.
     */
    public static boolean climbs(List<Built> stack, boolean... holds) {
        for (int top = 1; top < stack.size(); top++) for (int i = 0; i < top; i++)
            if (!answer(stack.get(i), stack.get(top), top - i, i == top - 1 && holds(holds, top)).stays()) return false;
        return true;
    }

    /** Whether they get up in that order, and stay up. */
    public static boolean stands(List<Built> stack, boolean... holds) {
        return sway(stack, holds) <= TOPPLES && climbs(stack, holds);
    }

    /** Whether they get up in that order without a slip, and stand there without a sway. */
    public static boolean clean(List<Built> stack, boolean... holds) {
        return sway(stack, holds) == 0 && climbs(stack, holds);
    }
}
