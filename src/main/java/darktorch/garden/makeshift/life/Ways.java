package darktorch.garden.makeshift.life;

import net.minecraft.util.Mth;

/** The sums behind the page's pictures: which way an arrow points, how big a totem is from here, and where a ring of friends stand. */
public final class Ways {
    private Ways() {}

    /** A totem is as big as it gets from this near, and as small from this far, in blocks. */
    private static final double NEAREST = 16, FARTHEST = 1600;
    private static final float SMALLEST = 0.5f;
    /** Higher or lower than this many blocks, and by more than half of how far off it is, there is some climbing to be done. */
    private static final double STEEP = 6;
    /** Nearer than this along the ground there is no way to point. */
    private static final double HERE = 1.5;

    /** How far round to the right of the way somebody faces a place is, in degrees, -180 to 180. */
    public static float turned(double x, double z, float yaw, double toX, double toZ) {
        return Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(x - toX, toZ - z)) - yaw);
    }

    /** Whether it is right here, apart from being above or below. */
    public static boolean here(double dx, double dz) {
        return Math.hypot(dx, dz) < HERE;
    }

    /** 1 if it is well above, -1 if it is well below, 0 if it is more along than up or down. */
    public static int steep(double dx, double dy, double dz) {
        return Math.abs(dy) > STEEP && Math.abs(dy) > Math.hypot(dx, dz) / 2 ? dy > 0 ? 1 : -1 : 0;
    }

    /** How big a totem is drawn, up to 1: larger the nearer it is, by as much for each halving of the way. */
    public static float grows(double far) {
        double on = Math.log(Math.clamp(far, NEAREST, FARTHEST) / NEAREST) / Math.log(FARTHEST / NEAREST);
        return (float) Mth.lerp(on, 1, SMALLEST);
    }

    /** Where each of so many stands on a ring this wide and high about its middle: the first at the top, and round to the right, as far apart as each other. */
    public static float[][] ring(int many, float wide, float high) {
        float[][] all = new float[many][];
        double round = 0;
        int steps = 720;
        double[] gone = new double[steps + 1];
        for (int i = 1; i <= steps; i++) {
            double a = Mth.TWO_PI * (i - 0.5) / steps;
            round += Math.hypot(Math.cos(a) * wide / 2, Math.sin(a) * high / 2) * Mth.TWO_PI / steps;
            gone[i] = round;
        }
        for (int k = 0, i = 0; k < many; k++) {
            while (i < steps && gone[i] < round * k / many) i++;
            double a = Mth.TWO_PI * i / steps;
            all[k] = new float[] {(float) Math.sin(a) * wide / 2, (float) -Math.cos(a) * high / 2};
        }
        return all;
    }
}
