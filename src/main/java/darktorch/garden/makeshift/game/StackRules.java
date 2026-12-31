package darktorch.garden.makeshift.game;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import java.util.Arrays;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** What holds a stack of makeshifts up: what each weighs, what each can bear, and how much the whole of it sways. */
public final class StackRules {
    private StackRules() {}

    /** Each bears this many times the weight of its own feet and belly. */
    public static final int BEARS = 3;
    /** Swaying more than this, it goes over. */
    public static final double TOPPLES = 6;
    /** What a wooden belly adds while it is stood on, and how many a stone one takes on top before it comes apart. */
    public static final double ROCKS = 1;
    public static final int STONE_HOLDS = 2;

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
            return BEARS * (weight(feet) + weight(belly));
        }
    }

    public static int weight(List<Built> stack) {
        return stack.stream().mapToInt(Built::weight).sum();
    }

    /** What each of them adds to the sway, bottom first: what it carries beyond what it can bear, and one for a wooden belly that is stood on. */
    public static double[] strains(List<Built> stack) {
        double[] each = new double[stack.size()];
        int above = 0;
        for (int i = stack.size() - 1; i >= 0; i--) {
            Built b = stack.get(i);
            each[i] = Math.max(0, above - b.bears()) + (above > 0 && rocks(b.belly) ? ROCKS : 0);
            above += b.weight();
        }
        return each;
    }

    /** How much it sways by itself. */
    public static double sway(List<Built> stack) {
        return Arrays.stream(strains(stack)).sum();
    }

    /** What a belly does to one that steps on it. */
    enum Answer { STEADY, BOINGS, SNEEZES, FALLS_APART, SLIDES, DROPS }

    /** {@code on} is how many would be standing on it, the climber too. A friend of the climber's is always steady, unless it's too many. */
    public static Answer answer(Built on, Built climber, int many, boolean friend) {
        if (on.belly == null) return Answer.STEADY;
        return switch (on.belly) {
            case STONE -> many > STONE_HOLDS ? Answer.FALLS_APART : Answer.STEADY;
            case WOOL -> friend ? Answer.STEADY : Answer.BOINGS;
            case HAY -> Answer.SNEEZES;
            case ICE -> friend || grips(climber.feet) ? Answer.STEADY : Answer.SLIDES;
            case DARK -> friend ? Answer.STEADY : Answer.DROPS;
            case METAL, WOOD, GILT -> Answer.STEADY;
            case SLIME -> Answer.STEADY; // borrowed for now
            case GLASS -> friend || grips(climber.feet) ? Answer.STEADY : Answer.SLIDES; // borrowed for now
            case LOOSE -> many > STONE_HOLDS ? Answer.FALLS_APART : Answer.STEADY; // borrowed for now
            case ASH -> Answer.SNEEZES; // borrowed for now
            case STAR -> friend ? Answer.STEADY : Answer.BOINGS; // borrowed for now
            case NIGHT -> many > STONE_HOLDS ? Answer.FALLS_APART : Answer.STEADY; // borrowed for now
            case MERCY -> friend || grips(climber.feet) ? Answer.STEADY : Answer.SLIDES; // borrowed for now
            case WRATH -> many > STONE_HOLDS ? Answer.FALLS_APART : Answer.STEADY; // borrowed for now
            case LAUREL -> Answer.STEADY; // borrowed for now
            case PAPER -> friend ? Answer.STEADY : Answer.BOINGS; // borrowed for now
            case DREAM -> friend ? Answer.STEADY : Answer.BOINGS; // borrowed for now
            case KINGDOM -> many > STONE_HOLDS ? Answer.FALLS_APART : Answer.STEADY; // borrowed for now
        };
    }

    private static boolean rocks(@Nullable Family belly) {
        return belly == Family.WOOD
                || belly == Family.LAUREL; // borrowed for now
    }

    private static boolean grips(@Nullable Family feet) {
        return feet == Family.HAY || feet == Family.WOOL || feet == Family.DARK
                || feet == Family.SLIME // borrowed for now
                || feet == Family.ASH // borrowed for now
                || feet == Family.STAR // borrowed for now
                || feet == Family.PAPER // borrowed for now
                || feet == Family.DREAM; // borrowed for now
    }

    /** Whether these, climbing on one after another, end up in this order without a slip and without a sway. */
    public static boolean clean(List<Built> stack) {
        if (sway(stack) > 0) return false;
        for (int top = 1; top < stack.size(); top++) for (int i = 0; i < top; i++) {
            Answer a = answer(stack.get(i), stack.get(top), top - i, false);
            if (a == Answer.FALLS_APART || a == Answer.SLIDES || a == Answer.DROPS) return false;
        }
        return true;
    }
}
