package darktorch.relic;

import net.minecraft.util.RandomSource;

/** What somebody set in the altar works at instead: twenty-five wicks. Touching one changes it and the four beside it. With all of them out, she has a little more dark. */
public final class Wicks {
    public static final int SIDE = 5;
    private final boolean[] lit = new boolean[SIDE * SIDE];

    /** It's made by touching a dark one here and there, so there's always a way back. */
    public Wicks(RandomSource random) {
        do for (int k = 0; k < lit.length; k++) if (random.nextBoolean()) touch(k);
        while (count() < 8);
    }

    private int count() {
        int n = 0;
        for (boolean b : lit) if (b) n++;
        return n;
    }

    /** Whether that was the last of them. */
    public boolean touch(int k) {
        if (k < 0 || k >= lit.length) return false;
        int x = k % SIDE, y = k / SIDE;
        for (int[] d : new int[][] {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (x + d[0] >= 0 && x + d[0] < SIDE && y + d[1] >= 0 && y + d[1] < SIDE) lit[x + d[0] + (y + d[1]) * SIDE] ^= true;
        return count() == 0;
    }

    public byte[] shown() {
        byte[] out = new byte[lit.length];
        for (int k = 0; k < out.length; k++) out[k] = (byte) (lit[k] ? 1 : 0);
        return out;
    }
}
