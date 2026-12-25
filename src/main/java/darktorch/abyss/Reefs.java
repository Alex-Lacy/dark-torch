package darktorch.abyss;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;

/** Which of the crabs' colonies among Yesod's low islands are on a reef, and how high it is: dry only for the darkest part of the Moon. */
public final class Reefs {
    private Reefs() {}

    private static final int TOP = YesodMap.LOW + 5;

    /** {@code at}: the first block of air over it. */
    public record Reef(BlockPos at, long hash) {}

    /** Every one within so many blocks. {@code share} is how many of the colonies have one. */
    public static List<Reef> near(AbyssMap map, double x, double z, double within, double share) {
        List<Reef> all = new ArrayList<>();
        long n = YesodMap.LOWS;
        for (long ix = Math.floorDiv((long) (x - within), n); ix <= Math.floorDiv((long) (x + within), n); ix++) for (long iz = Math.floorDiv((long) (z - within), n); iz <= Math.floorDiv((long) (z + within), n); iz++) {
            YesodMap.Find f = YesodMap.find(map, ix, iz);
            if (f == null || f.kind() != YesodMap.Low.COLONY || AbyssMap.unit(f.hash(), 77) >= share || AbyssMap.hypot(f.x() - x, f.z() - z) > within) continue;
            // It takes the place of a low island that's about as high.
            int is = YesodMap.low(map, f.x() + 0.5, f.z() + 0.5);
            if (is < TOP + 3 && is > TOP - 14) all.add(new Reef(BlockPos.containing(f.x(), TOP, f.z()), f.hash()));
        }
        return all;
    }

    public static boolean low(double y) {
        return y < YesodMap.LOW + 70;
    }
}
