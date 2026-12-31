package darktorch.abyss;

import java.util.ArrayList;
import java.util.List;

/** Where the graves lie in a graveyard, worked out from the island alone so the land and the rules agree. */
final class GravePlan {
    private GravePlan() {}

    /** Half the width of the fenced ground, and how level it is out to its corners. */
    static final int YARD = 17;
    /** The four kinds of graveyard (abyss-findability-rule.md, Binah): rows, a ring round a statue, terraces up the slope, a walled yard round a chapel. */
    static final int ROWS = 0, RING = 1, TERRACES = 2, CHAPEL = 3;
    /** How many graveyards have a mausoleum (or, in a walled yard, a chapel with a chest): about 1 in 4. Graves are Binah's loot; the house is the rare extra. */
    static final double MAUSOLEUM = 0.25;

    /** One plot, before the graveyard is turned: its headstone's place and height, whether it's dug and empty, and whether a Mourner kneels at it. */
    record Plot(int dx, int dy, int dz, boolean open, boolean mourned, int shape) {}

    /** How far round a beaten Warden's graveyard the others are laid to rest with it, up and down as well as across (AL, 31 December). */
    static final double QUIETS = 250;

    /** The graveyards that a Warden's fall lays to rest: its own, and every one within {@link #QUIETS} of it. */
    static List<AbyssMap.Island> quieted(AbyssMap map, AbyssMap.Island own) {
        double r = QUIETS;
        return map.islands(AbyssMap.BINAH, own.x() - r, own.z() - r, own.x() + r, own.z() + r, own.y() - r, own.y() + r).stream().filter(i -> i.kind() == AbyssMap.Kind.GRAVEYARD
                && Math.sqrt(Math.pow(i.x() - own.x(), 2) + Math.pow(i.y() - own.y(), 2) + Math.pow(i.z() - own.z(), 2)) <= r).toList();
    }

    /** Balance's (balance/floor-changes.md Part V): how many graveyards have no stones. */
    static final double UNMARKED = 0.12;

    /**
     * A graveyard nobody marked (AL, 31 December): black sand with asphodels in rows, no stones, fence, house or anybody mourning. Its graves are the richest
     * on the floor, and it always has a Warden. Nothing says what it is until the bell.
     */
    static boolean unmarked(AbyssMap.Island i) {
        return i.kind() == AbyssMap.Kind.GRAVEYARD && AbyssMap.unit(i.hash(), 75) < UNMARKED;
    }

    static int layout(AbyssMap.Island i) {
        if (unmarked(i)) return ROWS;
        return (int) (AbyssMap.unit(i.hash(), 73) * 4);
    }

    /** Whether this graveyard's house has a chest. */
    static boolean mausoleum(AbyssMap.Island i) {
        return !unmarked(i) && AbyssMap.unit(i.hash(), 74) < MAUSOLEUM;
    }

    /** How high a terrace stands at this depth into the yard: four steps up from the gate. */
    static int terrace(int dz) {
        return dz < -6 ? 0 : dz < 2 ? 1 : dz < 10 ? 2 : 3;
    }

    /** The grave whose headstone somebody has covered, in one marked graveyard in three. It's a rich one. */
    static Plot covered(AbyssMap.Island i) {
        return AbyssMap.unit(i.hash(), 77) >= CoveredBlock.STONES ? null : plots(i).stream().filter(Plot::mourned).findFirst().orElse(null);
    }

    static List<Plot> plots(AbyssMap.Island i) {
        int layout = layout(i);
        boolean house = mausoleum(i);
        List<int[]> at = new ArrayList<>();
        switch (layout) {
            case RING -> {
                // Two rings round the statue in the middle, a gap left for the path from the gate (and the house, if there is one).
                for (int[] ring : new int[][] {{8, 12}, {13, 20}})
                    for (int k = 0; k < ring[1]; k++) {
                        double a = (k + 0.5) * Math.PI * 2 / ring[1];
                        int dx = (int) Math.round(Math.sin(a) * ring[0]), dz = (int) Math.round(-Math.cos(a) * ring[0]);
                        if (Math.abs(dx) < 3 && dz < 0 || house && Math.abs(dx) < 6 && dz > 8 || Math.abs(dx) > YARD - 2 || Math.abs(dz) > YARD - 2) continue;
                        at.add(new int[] {dx, dz});
                    }
            }
            case CHAPEL -> {
                // Along the walls, two deep, either side of the chapel in the middle.
                for (int dz = -12; dz <= 12; dz += 3)
                    for (int col : new int[] {11, 14})
                        for (int side = -1; side <= 1; side += 2)
                            if (AbyssMap.unit(AbyssMap.mix(i.hash(), col * side, 5, dz), 0) > 0.15) at.add(new int[] {col * side, dz});
            }
            default -> {
                for (int dz = -12; dz <= 12; dz += 4)
                    for (int col : new int[] {4, 7, 10, 13})
                        for (int side = -1; side <= 1; side += 2)
                            if ((dz < 10 || col > 6 || !house) && AbyssMap.unit(AbyssMap.mix(i.hash(), col * side, 5, dz), 0) > 0.12) at.add(new int[] {col * side, dz});
            }
        }
        int open = 3 + (int) (AbyssMap.unit(i.hash(), 71) * 6), mourners = 2 + (int) (AbyssMap.unit(i.hash(), 72) * 3);
        List<Plot> out = new ArrayList<>();
        if (unmarked(i)) {
            // Three rows of four.
            for (int dz = -8; dz <= 8; dz += 8) for (int dx : new int[] {-10, -4, 4, 10}) out.add(new Plot(dx, 0, dz, false, false, 0));
            return out;
        }
        // The first few in a shuffled order are the open ones, and the next few have someone at them.
        List<int[]> order = new ArrayList<>(at);
        order.sort(java.util.Comparator.comparingDouble(p -> AbyssMap.unit(AbyssMap.mix(i.hash(), p[0], 6, p[1]), 0)));
        for (int[] p : at) {
            int n = order.indexOf(p);
            double s = AbyssMap.unit(AbyssMap.mix(i.hash(), p[0], 7, p[1]), 0);
            out.add(new Plot(p[0], layout == TERRACES ? terrace(p[1]) : 0, p[1], n < open, n >= open && n < open + mourners, s < 0.45 ? 0 : s < 0.65 ? 1 : s < 0.8 ? 2 : 3));
        }
        return out;
    }
}
