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

    /** The same for the hunter's ribs, which stand over the lower of the ordinary ones. The highest tide leaves eight blocks of them dry. */
    public static List<Reef> ribs(AbyssMap map, double x, double z, double within) {
        List<Reef> all = new ArrayList<>();
        long n = YesodMap.LOWS;
        for (long ix = Math.floorDiv((long) (x - within), n); ix <= Math.floorDiv((long) (x + within), n); ix++) for (long iz = Math.floorDiv((long) (z - within), n); iz <= Math.floorDiv((long) (z + within), n); iz++) {
            YesodMap.Find f = YesodMap.find(map, ix, iz);
            if (f == null || f.kind() != YesodMap.Low.RIBS || AbyssMap.hypot(f.x() - x, f.z() - z) > within || YesodMap.low(map, f.x() + 0.5, f.z() + 0.5) > YesodMap.LOW) continue;
            // And with nothing else among them: none at all in the middle, and little round it.
            if (crowded(map, AbyssMap.YESOD, f.x(), f.z(), 20, 14, Moon.HIGH_TIDE - 20, Moon.HIGH_TIDE + 18, 0) > 0 || crowded(map, AbyssMap.YESOD, f.x(), f.z(), 50, 26, Moon.HIGH_TIDE - 20, Moon.HIGH_TIDE + 18, 0) > MOST) continue;
            all.add(new Reef(BlockPos.containing(f.x(), Moon.HIGH_TIDE - 32, f.z()), f.hash()));
        }
        return all;
    }

    /** The wrecks that the Eel-mother's hulk hangs off the south side of: a share of those lying at about the height it needs. {@code at}: the first air at its broken stern. */
    public static List<Reef> hulks(AbyssMap map, double x, double z, double within) {
        List<Reef> all = new ArrayList<>();
        long n = YesodMap.LOWS;
        for (long ix = Math.floorDiv((long) (x - within), n); ix <= Math.floorDiv((long) (x + within), n); ix++) for (long iz = Math.floorDiv((long) (z - within - 20), n); iz <= Math.floorDiv((long) (z + within), n); iz++) {
            YesodMap.Find f = YesodMap.find(map, ix, iz);
            if (f == null || f.kind() != YesodMap.Low.WRECK || AbyssMap.unit(f.hash(), 77) >= 0.23) continue;
            long hz = f.z() + 20;
            int g = YesodMap.low(map, f.x() + 0.5, hz + 0.5) + 1;
            if (Math.abs(g - HULK) > 4 || AbyssMap.hypot(f.x() - x, hz - z) > within || crowded(map, AbyssMap.YESOD, f.x(), hz + 22, 10, 26, HULK - 24, HULK + 8, 0) > 0) continue;
            all.add(new Reef(BlockPos.containing(f.x(), HULK, hz), f.hash()));
        }
        return all;
    }

    /** The rings of standing stones among them, for whatever's in the middle: a share of them, others each {@code time}. */
    public static List<Reef> stones(AbyssMap map, double x, double z, double within, double share, int time) {
        List<Reef> all = new ArrayList<>();
        long n = YesodMap.LOWS;
        for (long ix = Math.floorDiv((long) (x - within), n); ix <= Math.floorDiv((long) (x + within), n); ix++) for (long iz = Math.floorDiv((long) (z - within), n); iz <= Math.floorDiv((long) (z + within), n); iz++) {
            YesodMap.Find f = YesodMap.find(map, ix, iz);
            if (f == null || f.kind() != YesodMap.Low.STONES || AbyssMap.unit(f.hash(), 1000 + time) >= share || AbyssMap.hypot(f.x() - x, f.z() - z) > within) continue;
            all.add(new Reef(BlockPos.containing(f.x(), YesodMap.low(map, f.x() + 0.5, f.z() + 0.5) + 1, f.z()), f.hash()));
        }
        return all;
    }

    /** The height of its stern: the lowest tide leaves its bilge dry, and only just. */
    private static final int HULK = (int) Moon.LOW_TIDE + 22;

    /** The most of the hunter's water that may have an island in it. */
    private static final double MOST = 0.15;

    /** The share of a box, so far each way from its middle and between two heights, with the land of some island in it. One island may be left out of it by its hash. */
    public static double crowded(AbyssMap map, int slab, double x, double z, double wide, double deep, double low, double high, long but) {
        // Islands come by the cell, so most of these are nowhere near.
        List<AbyssMap.Island> all = map.islands(slab, x - wide, z - deep, x + wide, z + deep, low, high);
        all.removeIf(i -> but != 0 && i.hash() == but || Math.abs(i.x() - x) > wide + i.r() * 1.3 + 1 || Math.abs(i.z() - z) > deep + i.r() * 1.3 + 1);
        int land = 0, looked = 0;
        for (double dx = -wide; dx <= wide; dx += 4) for (double dz = -deep; dz <= deep; dz += 4) {
            looked++;
            for (AbyssMap.Island i : all) {
                int[] c = AbyssMap.column(i, x + dx, z + dz);
                if (c == null || c[0] < low || c[1] > high) continue;
                land++;
                break;
            }
        }
        return land / (double) looked;
    }

    public static boolean low(double y) {
        return y < YesodMap.LOW + 70;
    }
}
