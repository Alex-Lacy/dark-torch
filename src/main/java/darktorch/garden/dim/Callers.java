package darktorch.garden.dim;

import darktorch.garden.dim.Course.Piece;
import org.jspecify.annotations.Nullable;

/**
 * The six callers (the Dark Room spec, section 17.2): wild Dims who come to race, met in order. Each is strong at something, has one weakness that shows in how it
 * runs, and comes back stronger for each life of a line with one thing it wants of the course.
 */
final class Callers {
    private Callers() {}

    static final int COUNT = 6;

    /** What one wants of a course before it will race: so many of a piece (null: one of each), or so many cells; and the mime that shows it. */
    record Demand(@Nullable Piece piece, int many, int cells, int mime) {}

    /** Numbers of {@link Dim#MIME} beyond the outlines' wants: a low dark light to jump, a lit one to sip at, a stretch of dark, and all of them one after another. */
    static final int MIME_HURDLES = 12, MIME_POSTS = 13, MIME_DARK = 14, MIME_ALL = 15;

    /** Its four knacks against a Dim with so many lives before it. {@code second}: the one of the Pair that runs back. */
    static int[] knacks(int caller, int lives, boolean second) {
        int few = 3 * lives, more = 5 * lives;
        return switch (caller) {
            case Dim.HOPPER -> new int[] {12 + more, 4 + few, 4 + few, 2 + few};
            case Dim.BRIGHT_ONE -> new int[] {6 + few, 16 + more, 4 + few, 6 + few};
            case Dim.SHY_ONE -> new int[] {7 + few, 7 + few, 18 + more, 7 + few};
            case Dim.SPONGE -> new int[] {6 + few, 8 + few, 8 + few, 20 + more};
            case Dim.PAIR -> second ? new int[] {10 + few, 20 + more, 20 + more, 10 + few} : new int[] {20 + more, 10 + few, 10 + few, 20 + more};
            default -> new int[] {20 + few, 20 + few, 20 + few, 20 + few};
        };
    }

    /**
     * Where it is slow whatever its knacks: the Hopper won't stand still at a post, the Bright One is put out by water, the Shy One hates an open cell, the Sponge
     * is too heavy for a hurdle, and the Unlit shrinks from a lit light. The Pair's is the change at the far end ({@link Run#CHANGE}).
     */
    static @Nullable Piece weak(int caller) {
        return switch (caller) {
            case Dim.HOPPER, Dim.UNLIT -> Piece.POST;
            case Dim.BRIGHT_ONE -> Piece.SWIM;
            case Dim.SHY_ONE -> Piece.SPRINT;
            case Dim.SPONGE -> Piece.HURDLE;
            default -> null;
        };
    }

    /** How much it loses on its weak piece: the Shy One less, since every course has open cells. */
    static int weakness(int caller) { return caller == Dim.SHY_ONE ? 5 : 8; }

    /** What it gains on every cell, having done this before: nothing for the Hopper, and more for each two lives of the line it comes back to. */
    static int steady(int caller, int lives) {
        return switch (caller) {
            case Dim.HOPPER -> 0;
            case Dim.BRIGHT_ONE -> 1;
            case Dim.SPONGE, Dim.PAIR -> 3;
            default -> 2;
        } + Math.min(2, lives / 2);
    }

    /** What it demands of the course; nothing in a first life. */
    static @Nullable Demand demand(int caller, int lives) {
        if (lives == 0) return null;
        return switch (caller) {
            case Dim.HOPPER -> new Demand(Piece.HURDLE, 3, 0, MIME_HURDLES);
            case Dim.BRIGHT_ONE -> new Demand(Piece.DARK, 1, 0, MIME_DARK);
            case Dim.SHY_ONE -> new Demand(Piece.SWIM, 1, 0, Arrivals.Want.WATER.mime);
            case Dim.SPONGE -> new Demand(Piece.POST, 2, 0, MIME_POSTS);
            // Room enough that each has a proper turn.
            case Dim.PAIR -> new Demand(Piece.SPRINT, 0, 9, Arrivals.Want.NONE.mime);
            default -> new Demand(null, 1, 0, MIME_ALL);
        };
    }

    static boolean met(Course c, @Nullable Demand d) {
        if (d == null) return true;
        if (d.piece == null) return c.count(Piece.HURDLE) >= d.many && c.count(Piece.POST) >= d.many && c.count(Piece.SWIM) >= d.many && c.count(Piece.DARK) >= d.many;
        return c.count(d.piece) >= d.many && c.cells().size() + 1 >= d.cells;
    }

    /** What each looks like until it is drawn: a tuft, a belly and a stage. */
    static final int[][] LOOKS = {{0xF05040, 0xF07858, -1}, {0xFFF0A0, 0xFFE040, 0}, {0x90A8C0, 0x506890, -2}, {0x40D0C0, 0x2890B0, 2}, {0xF0A0D0, 0xC070E0, 0}, {0x605870, 0x302838, 1}};

    /** The strongest that a line has beaten, or -1. */
    static int strongest(int pennants) { return 31 - Integer.numberOfLeadingZeros(pennants); }

    /** The last one a line may call: the first it hasn't beaten. */
    static int furthest(int pennants) {
        for (int i = 0; i < COUNT; i++) if ((pennants & 1 << i) == 0) return i;
        return COUNT - 1;
    }
}
