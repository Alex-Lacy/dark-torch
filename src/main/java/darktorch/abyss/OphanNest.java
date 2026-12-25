package darktorch.abyss;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Where a Greater Ophan's nest is laid on its wheel: the hub on the fighting ring at the axle's far end, the lidded chest
 * in the hub's middle, and the stalks out along the ring's outer edge where its Warding Eyes can open. Shared by the world
 * generator and the tests, so both build the same thing.
 */
public final class OphanNest {
    private OphanNest() {}

    /** How far along the ring, either way from the hub, the Warding Eyes' stalks stand. */
    public static final int[] ALONG = {10, 13, 16};
    /** The hub is 9 across. */
    public static final double HUB = 4.5;

    /**
     * A nest, in the generator's own coordinates. The hub's floor is the block at (x, y, z); the chest stands on it and
     * its lid above that. Each spot is where a Warding Eye sits, on top of two blocks of stalk.
     */
    public record Layout(long x, int y, long z, List<long[]> spots) {}

    public interface Placer {
        void at(long x, int y, long z, BlockState state);
    }

    /** A point on ring A's middle line at an angle, pushed out from it, and the top of the band there. */
    private static double[] onRing(AbyssMap.Arc a, double angle, double out) {
        double c = (a.r() + out) * Math.cos(angle), s = (a.r() + out) * Math.sin(angle), up = a.thick() / 2;
        return new double[] {a.x() + a.u()[0] * c + a.v()[0] * s + a.n()[0] * up, a.y() + a.u()[1] * c + a.v()[1] * s + a.n()[1] * up, a.z() + a.u()[2] * c + a.v()[2] * s + a.n()[2] * up};
    }

    public static Layout of(AbyssMap.Arc a) {
        double[] hub = onRing(a, Math.PI, 0);
        List<long[]> spots = new ArrayList<>();
        for (int side : new int[] {-1, 1})
            for (int d : ALONG) {
                double[] p = onRing(a, Math.PI + side * d / a.r(), 2.6);
                spots.add(new long[] {(long) Math.floor(p[0]), (int) Math.floor(p[1] - 0.5) + 2, (long) Math.floor(p[2])});
            }
        return new Layout((long) Math.floor(hub[0]), (int) Math.floor(hub[1] - 0.5), (long) Math.floor(hub[2]), spots);
    }

    /** Lays the hub, its stalks and closed eyes, and the lid; the chest itself is the caller's, since it holds loot. */
    public static void lay(Layout n, Placer put) {
        BlockState work = AbyssBlocks.WHEELWORK.get().defaultBlockState();
        for (int dx = -5; dx <= 5; dx++)
            for (int dz = -5; dz <= 5; dz++) {
                if (dx * dx + dz * dz > HUB * HUB) continue;
                for (int k = 0; k <= 2; k++) put.at(n.x + dx, n.y - k, n.z + dz, work);
                for (int k = 1; k <= 5; k++) put.at(n.x + dx, n.y + k, n.z + dz, Blocks.AIR.defaultBlockState());
            }
        for (long[] s : n.spots) {
            put.at(s[0], (int) s[1] - 1, s[2], work);
            put.at(s[0], (int) s[1] - 2, s[2], work);
            put.at(s[0], (int) s[1], s[2], eye(s, n, false));
        }
        put.at(n.x, n.y + 2, n.z, lid());
    }

    /** A Warding Eye's block, open or shut, turned toward the hub. */
    public static BlockState eye(long[] s, Layout n, boolean open) {
        return AbyssBlocks.WHEEL_EYE.get().defaultBlockState().setValue(WheelEyeBlock.FACING, Direction.getApproximateNearest(n.x - s[0], 0, n.z - s[2])).setValue(WheelEyeBlock.OPEN, open);
    }

    /** The closed eyelid of Wheelwork that holds the chest shut until the Ophan dies. */
    public static BlockState lid() {
        return AbyssBlocks.WHEEL_EYE.get().defaultBlockState().setValue(WheelEyeBlock.FACING, Direction.UP).setValue(WheelEyeBlock.OPEN, false);
    }
}
