package darktorch.garden.dim;

import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

/**
 * The four knacks (the Dark Room spec, section 17.1): Spring, Glow, Slip and Thirst. A point comes only from things finished by the
 * owner with their own Dim, each point dearer than the last, up to a cap past which only the player makes room. Other
 * residents have their kind's gift and pick up a little by being there.
 */
public final class Knacks {
    private Knacks() {}

    public static final int COUNT = 4;
    /** What a first life holds, in all and in one knack; what each life adds; and the most there ever is. */
    static final int CAP = 40, SINGLE = 20, CAP_MORE = 8, SINGLE_MORE = 4, CAP_MOST = 80, SINGLE_MOST = 40;
    /** Points in a knack for each step its price goes up by. */
    static final int STEP = 5;
    /** From how many points Spring clears two cells and Glow lights its neighbours; and Thirst's sips count double, then triple. */
    public static final int GOOD = 10, GREAT = 20;
    /** Other residents: finished things for a point, and the most they come to in all, their gift with it. */
    static final int OTHERS_NEED = 3, OTHERS_MOST = 12;

    /** The most points a life holds in all, by how many came before it. */
    public static int cap(int lives) { return Math.min(CAP_MOST, CAP + CAP_MORE * lives); }
    /** The most in one knack. */
    public static int single(int lives) { return Math.min(SINGLE_MOST, SINGLE + SINGLE_MORE * lives); }
    /** How many finished things the next point costs, with so many already in that knack. */
    public static int cost(int points) { return 1 + points / STEP; }

    /** What a kind has a gift for: the knack, and two to six points of it. The Stub, whom its owner raises, has none. */
    static void gift(Resident r) {
        int[] g = switch (r.kind) {
            case STUB -> null;
            case VEE -> new int[] {Dim.SPRING, 6};
            case PLUME, BELL -> new int[] {Dim.SPRING, 4};
            case FAN, SPIRE, STAR_COUNTER -> new int[] {Dim.SPRING, 3};
            case NEEDLE, KNOT -> new int[] {Dim.SPRING, 2};
            case LITTLE_SUN -> new int[] {Dim.GLOW, 6};
            case CROWN, GRIN, HOOP -> new int[] {Dim.GLOW, 4};
            case STAIR, COAL, GLINT, CINDER, LAST_ONE -> new int[] {Dim.GLOW, 3};
            case TWIN, SMOULDER -> new int[] {Dim.GLOW, 2};
            case HUSH -> new int[] {Dim.SLIP, 6};
            case FORK, TEAR, BLOT, STRAY -> new int[] {Dim.SLIP, 4};
            case SOOT, ECHO_EAR, ECHO, MOON_CALF -> new int[] {Dim.SLIP, 3};
            case FROST, SITTER -> new int[] {Dim.SLIP, 2};
            case FIN -> new int[] {Dim.THIRST, 6};
            case CROAK, CAP, DRIP -> new int[] {Dim.THIRST, 4};
            case DRIFT, MOSS, WEEP, SPROUT -> new int[] {Dim.THIRST, 3};
            case LUMP -> new int[] {Dim.THIRST, 2};
        };
        if (g != null) r.knacks[g[0]] = g[1];
    }

    /** The two strongest, the first ahead of the second; of two as strong, the one raised later is ahead. */
    static int[] strongest(Resident r) {
        List<Integer> all = new java.util.ArrayList<>(List.of(0, 1, 2, 3));
        all.sort(java.util.Comparator.<Integer>comparingInt(k -> r.knacks[k]).thenComparingInt(k -> r.raised[k]).reversed());
        return new int[] {all.get(0), all.get(1)};
    }

    /**
     * Something was finished in a window by a player: a game, a show, a light, a Run. {@code dim} is the one it was done with, and gains only if it is the
     * player's own; whoever else lives there and was awake for it gains a little.
     */
    static void finished(ServerLevel level, Nook n, @Nullable Resident dim, @Nullable UUID by, int knack, List<Resident> others) {
        if (by == null || !by.equals(n.owner)) return;
        Roost roost = Roost.of(level.getServer());
        Household h = roost.household(n.owner);
        if (dim != null && dim.guestOf == null && dim == h.yours()) earns(dim, knack, School.eases(level, n, h, dim, knack));
        for (Resident r : others) if (r != dim && r.guestOf == null && !r.ofLine()) picksUp(r, knack);
        Growing.refresh(h);
        roost.setDirty();
    }

    /** One finished thing towards a point of the player's own Dim's. {@code eases}: how many fewer a point costs. True if it was a point. */
    static boolean earns(Resident r, int knack, int eases) {
        if (r.elder || r.points() >= cap(r.lives) || r.knacks[knack] >= single(r.lives)) return false;
        if (++r.towards[knack] < Math.max(1, cost(r.knacks[knack]) - eases)) return false;
        r.towards[knack] = 0;
        r.knacks[knack]++;
        r.raised[knack] = java.util.Arrays.stream(r.raised).max().getAsInt() + 1;
        r.wears();
        return true;
    }

    private static void picksUp(Resident r, int knack) {
        if (r.points() >= OTHERS_MOST || ++r.towards[knack] < OTHERS_NEED) return;
        r.towards[knack] = 0;
        r.knacks[knack]++;
        r.wears();
    }

    /** The player makes room: a point off one wick, only once the cap is reached. False if there is nothing to take. */
    static boolean shorten(Resident r, int knack) {
        if (r == null || r.elder || knack < 0 || knack >= COUNT || r.points() < cap(r.lives) || r.knacks[knack] == 0) return false;
        r.knacks[knack]--;
        r.towards[knack] = 0;
        r.wears();
        return true;
    }

    /** What one sip of a Dim's counts for. */
    static int sip(Resident r) {
        return r.knacks[Dim.THIRST] >= GREAT ? 3 : r.knacks[Dim.THIRST] >= GOOD ? 2 : 1;
    }
}
