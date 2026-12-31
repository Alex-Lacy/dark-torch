package darktorch.garden.dim;

import java.util.ArrayList;
import java.util.List;

/**
 * What a Dim does before it grows up (the Dark Room spec, section 17.3): the seven firsts of a first life, and the three deeds of every later one.
 * Like a knack, each comes only from something its owner did with it.
 */
public final class Firsts {
    private Firsts() {}

    /** A first life's, as bits of its {@code firsts}. */
    public static final int TAG = 0, SEEK = 1, DRINK = 2, RIDE = 3, RUN = 4, FIVE = 5, SHOW = 6, COUNT = 7;
    /** A later life's: a trick learned in a School, the strongest caller raced, a show with an elder in the row. */
    public static final int LEARNED = 0, RACED = 1, ELDER = 2, DEEDS = 3;
    /** Rounds of Tag for the first of them; housemates for the sixth, and how many stand in the seventh's row. */
    static final int ROUNDS = 3, HOUSEMATES = 5, ROW = 5;

    static boolean done(Resident r, int which) { return (r.firsts & 1 << which) != 0; }

    /** Whether it has done all that its life asks before it grows up. */
    static boolean all(Resident r) {
        int all = (1 << (r.lives == 0 ? COUNT : DEEDS)) - 1;
        return (r.firsts & all) == all;
    }

    /** One of a first life's. */
    static void first(Household h, Resident r, int which) { does(h, r, which, r != null && r.lives == 0); }

    /** One of a later life's. */
    static void deed(Household h, Resident r, int which) { does(h, r, which, r != null && r.lives > 0); }

    private static void does(Household h, Resident r, int which, boolean right) {
        if (!right || !r.ofLine() || r.elder || r.grown != 0 || r != h.yours() || done(r, which)) return;
        r.firsts |= 1 << which;
        Growing.refresh(h);
    }

    /** A round of Tag, won or lost. */
    static void round(Household h, Resident r) {
        if (r.lives == 0 && ++r.rounds >= ROUNDS) first(h, r, TAG);
    }

    /** Its housemates, counted whenever its window thinks. */
    static void housemates(Household h) {
        Resident r = h.yours();
        if (r != null && r.lives == 0 && !done(r, FIVE) && h.each().stream().filter(o -> !o.ofLine()).count() >= HOUSEMATES) first(h, r, FIVE);
    }

    /** Whether of the seven only one is missing. */
    static boolean only(Resident r, int which) {
        return r.lives == 0 && r.grown == 0 && !r.elder && (r.firsts | 1 << which) == (1 << COUNT) - 1 && !done(r, which);
    }

    /** For the page. */
    static List<Boolean> list(Resident r) {
        List<Boolean> out = new ArrayList<>();
        for (int i = 0; i < (r.lives == 0 ? COUNT : DEEDS); i++) out.add(done(r, i));
        return out;
    }
}
