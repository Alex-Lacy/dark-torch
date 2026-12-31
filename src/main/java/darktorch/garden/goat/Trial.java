package darktorch.garden.goat;

import darktorch.abyss.AbyssMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/**
 * What an old goat's route asks of a goat that follows it: kinds of hop it has to land clean, and kinds it has to be sure of. It's asked of the goat's
 * record and never of the blocks at hand, so the same goat does as well anywhere. {@link Attempt} is what's seen of it.
 *
 * @param help whether its owner may show it one kind that it can't do
 */
record Trial(Set<HopKind> clean, Set<HopKind> sure, boolean help) {
    Trial {
        // In the order of HopKind, whatever they were given in.
        clean = Collections.unmodifiableSet(sorted(clean));
        sure = Collections.unmodifiableSet(sorted(sure));
    }

    private static Set<HopKind> sorted(Set<HopKind> kinds) {
        Set<HopKind> all = EnumSet.noneOf(HopKind.class);
        all.addAll(kinds);
        return all;
    }

    /** For whoever sets the balance: this is all of it. Each floor asks for what the hops of its own mark's style need ({@link Styles}). */
    static final Map<Integer, Trial> TABLE = Map.of(
            // The fold's grey old goat. The two that anybody learns first, on any pile of blocks and over any gap.
            GoatRecord.HOME, clean(HopKind.UP, HopKind.LONG),
            // It only goes where it can be seen from the first perch: open ground, and wide gaps over it.
            AbyssMap.CHOKMAH, clean(HopKind.LONG),
            // It never goes up, so all it does is drop.
            AbyssMap.BINAH, clean(HopKind.DROP),
            // It goes from green to green, and that's up among the leaves.
            AbyssMap.CHESED, clean(HopKind.UP),
            // No gap shorter than the last, and a sharp turn at each.
            AbyssMap.GEVURAH, clean(HopKind.LONG, HopKind.TWIST),
            // Up as far as there's anything higher.
            AbyssMap.TIFERET, sure(true, HopKind.UP),
            // It leads one long hop more than it was asked for, and gets back up when it falls short.
            AbyssMap.NETZACH, sure(true, HopKind.UP, HopKind.LONG),
            // It does over again whatever it was shown. All but the climb, which the two floors above it have asked for.
            AbyssMap.HOD, sure(true, HopKind.LONG, HopKind.DROP, HopKind.TWIST),
            // The moon goes through every phase. It proves a goat that's sure of everything, so nobody can help.
            AbyssMap.YESOD, sure(false, HopKind.UP, HopKind.LONG, HopKind.DROP, HopKind.TWIST));

    private static Trial clean(HopKind... kinds) {
        return new Trial(Set.of(kinds), Set.of(), true);
    }

    private static Trial sure(boolean help, HopKind... kinds) {
        return new Trial(Set.of(), Set.of(kinds), help);
    }

    /** What the old goat of a floor asks, or the one at the fold for {@link GoatRecord#HOME}. Null where there's none. */
    static @Nullable Trial of(int floor) {
        return TABLE.get(floor);
    }

    /** What one with the bell on asks of its own kid: to be as sure as it is. */
    static Trial of(GoatRecord elder) {
        Set<HopKind> all = sorted(Set.of());
        for (HopKind k : HopKind.values()) if (k != HopKind.PLAIN && elder.sure(k)) all.add(k);
        return new Trial(Set.of(), all, true);
    }

    /** Every kind it asks for at all. */
    Set<HopKind> asks() {
        Set<HopKind> all = sorted(clean);
        all.addAll(sure);
        return all;
    }

    /** Of what it asks, whatever a goat can't do that knows its hops this well. */
    List<HopKind> missing(Predicate<HopKind> lands, Predicate<HopKind> certain) {
        List<HopKind> out = new ArrayList<>();
        for (HopKind k : asks()) if (clean.contains(k) && !lands.test(k) || sure.contains(k) && !certain.test(k)) out.add(k);
        return List.copyOf(out);
    }

    /** Nothing is missing but the kind its owner showed it, if they did and that's allowed. */
    boolean passes(List<HopKind> missing, @Nullable HopKind helped) {
        return missing.isEmpty() || help && missing.size() == 1 && missing.getFirst() == helped;
    }
}
