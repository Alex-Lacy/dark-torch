package darktorch.abyss;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;

/** Which of the crabs' colonies on Yesod's lowland are on a reef, and how high it is: dry only for the darkest part of the Moon. */
public final class Reefs {
    private Reefs() {}

    private static final int TOP = YesodLand.LOW + 5, UNEVEN = 6;

    /** {@code at}: the first block of air over it. */
    public record Reef(BlockPos at, long hash) {}

    /** Every one within so many blocks. {@code share} is how many of the colonies have one, and {@code out} how wide the ground has to be. */
    public static List<Reef> near(AbyssMap map, double x, double z, double within, double share, int out) {
        List<Reef> all = new ArrayList<>();
        long n = YesodSites.LOWS;
        for (long ix = Math.floorDiv((long) (x - within), n); ix <= Math.floorDiv((long) (x + within), n); ix++) for (long iz = Math.floorDiv((long) (z - within), n); iz <= Math.floorDiv((long) (z + within), n); iz++) {
            YesodSites.Find f = YesodSites.find(map, ix, iz);
            if (f == null || f.kind() != YesodSites.Low.COLONY || AbyssMap.unit(f.hash(), 77) >= share || AbyssMap.hypot(f.x() - x, f.z() - z) > within) continue;
            // It isn't cut into the side of a hill.
            boolean fits = true;
            for (int k = 0; k < 16 && fits; k++) {
                double a = k * Math.PI / 4, r = k < 8 ? out : out * 0.5;
                fits = YesodLand.low(map, f.x() + Math.cos(a) * r, f.z() + Math.sin(a) * r) < TOP + UNEVEN;
            }
            if (fits) all.add(new Reef(BlockPos.containing(f.x(), TOP, f.z()), f.hash()));
        }
        return all;
    }

    public static boolean low(double y) {
        return y < YesodLand.LOW + 70;
    }
}
