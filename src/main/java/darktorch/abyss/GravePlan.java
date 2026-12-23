package darktorch.abyss;

import java.util.ArrayList;
import java.util.List;

/** Where the graves lie in a graveyard, worked out from the island alone so the land and the rules agree. */
final class GravePlan {
    private GravePlan() {}

    /** Half the width of the fenced ground, and how level it is out to its corners. */
    static final int YARD = 17;
    /** One plot, before the graveyard is turned: its headstone's place, whether it's dug and empty, and whether a Mourner kneels at it. */
    record Plot(int dx, int dz, boolean open, boolean mourned, int shape) {}

    static List<Plot> plots(AbyssMap.Island i) {
        List<int[]> at = new ArrayList<>();
        for (int dz = -12; dz <= 12; dz += 4)
            for (int col : new int[] {4, 7, 10, 13})
                for (int side = -1; side <= 1; side += 2)
                    if ((dz < 10 || col > 6) && AbyssMap.unit(AbyssMap.mix(i.hash(), col * side, 5, dz), 0) > 0.12) at.add(new int[] {col * side, dz});
        int open = 3 + (int) (AbyssMap.unit(i.hash(), 71) * 6), mourners = 2 + (int) (AbyssMap.unit(i.hash(), 72) * 3);
        List<Plot> out = new ArrayList<>();
        // The first few in a shuffled order are the open ones, and the next few have someone at them.
        List<int[]> order = new ArrayList<>(at);
        order.sort(java.util.Comparator.comparingDouble(p -> AbyssMap.unit(AbyssMap.mix(i.hash(), p[0], 6, p[1]), 0)));
        for (int[] p : at) {
            int n = order.indexOf(p);
            double s = AbyssMap.unit(AbyssMap.mix(i.hash(), p[0], 7, p[1]), 0);
            out.add(new Plot(p[0], p[1], n < open, n >= open && n < open + mourners, s < 0.45 ? 0 : s < 0.65 ? 1 : s < 0.8 ? 2 : 3));
        }
        return out;
    }
}
