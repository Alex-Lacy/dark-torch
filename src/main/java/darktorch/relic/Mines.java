package darktorch.relic;

import java.util.ArrayDeque;
import net.minecraft.util.RandomSource;

/** What somebody in the Brazen Vessel works at to get out: sixteen by sixteen, forty mines, and the first dig is always safe. */
public final class Mines {
    public static final int SIDE = 16, MINES = 40, CLOSED = 9, MINE = 10;

    public enum Dug { NOTHING, OPENED, MINE, SOLVED }

    private final boolean[] mine = new boolean[SIDE * SIDE], open = new boolean[SIDE * SIDE];
    private boolean laid, over;

    /** Laid only once it's known where they dig first, and never next to there. */
    private void lay(int first, RandomSource random) {
        laid = true;
        for (int left = MINES; left > 0; ) {
            int k = random.nextInt(mine.length);
            if (mine[k] || Math.abs(k % SIDE - first % SIDE) <= 1 && Math.abs(k / SIDE - first / SIDE) <= 1) continue;
            mine[k] = true;
            left--;
        }
    }

    public int near(int k) {
        int n = 0;
        for (int j : round(k)) if (mine[j]) n++;
        return n;
    }

    private static int[] round(int k) {
        return java.util.stream.IntStream.range(0, 9).filter(d -> d != 4 && k % SIDE + d % 3 - 1 >= 0 && k % SIDE + d % 3 - 1 < SIDE && k / SIDE + d / 3 - 1 >= 0 && k / SIDE + d / 3 - 1 < SIDE)
                .map(d -> k + d % 3 - 1 + (d / 3 - 1) * SIDE).toArray();
    }

    public Dug dig(int k, RandomSource random) {
        if (over || k < 0 || k >= mine.length || open[k]) return Dug.NOTHING;
        if (!laid) lay(k, random);
        if (mine[k]) {
            over = true;
            return Dug.MINE;
        }
        // Where there's nothing near, what's round it opens too.
        ArrayDeque<Integer> todo = new ArrayDeque<>();
        todo.add(k);
        while (!todo.isEmpty()) {
            int at = todo.remove();
            if (open[at]) continue;
            open[at] = true;
            if (near(at) == 0) for (int j : round(at)) if (!open[j]) todo.add(j);
        }
        for (int j = 0; j < mine.length; j++) if (!mine[j] && !open[j]) return Dug.OPENED;
        over = true;
        return Dug.SOLVED;
    }

    public boolean mined(int k) {
        return mine[k];
    }

    /** What they may see of it: how many mines are near, or that it's closed. Once they've hit one, where they all were. */
    public byte[] shown() {
        byte[] out = new byte[mine.length];
        for (int k = 0; k < out.length; k++) out[k] = (byte) (open[k] ? near(k) : over && mine[k] ? MINE : CLOSED);
        return out;
    }
}
