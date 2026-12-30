package darktorch.client.relic;

/**
 * A square burial cloth let fall over a shape: points held a step apart, pushed out of what stands under them and out of the ground. While it
 * comes down it's kept above every part of the creature, whatever its shape and pose. Once it hangs over all of it the creature is no longer
 * drawn, and the cloth sinks onto the plainer shape it lies in. Lengths are in blocks.
 */
final class PallDrape {
    /** Points from the middle to the hem, and the cloth's grid. */
    static final int HALF = 15, N = HALF * 2 + 1;
    private static final int STEPS = 620, FIRM = 8;
    /** The steps it's kept at, and when each is shown, in ticks. */
    private static final int[] FALLS = {0, 6, 12, 18, 24, 30, 36, 42, 48, 54, 60, 66, 74, 84, 110, 150, 210, 320, STEPS};
    static final float[] WHEN = {0, 0.45f, 0.9f, 1.3f, 1.8f, 2.3f, 2.8f, 3.3f, 3.8f, 4.3f, 4.8f, 5.2f, 5.7f, 6.2f, 7.4f, 8.6f, 9.8f, 10.9f, 12};
    /** The one it's all covered at. From there on the creature is gone from under it. */
    static final int HID = 13;
    /** How high the creature is, looked at from straight above, in squares this wide and this many across. */
    static final float CELL = 0.1f;
    static final int CELLS = 81;

    private final float[] x = new float[N * N], y = new float[N * N], z = new float[N * N];
    private final float[] ox = new float[N * N], oy = new float[N * N], oz = new float[N * N];
    /** Whether the creature is still under it. */
    private boolean in;
    /** How it lay on its way down, first to last. */
    final float[][] falls = new float[FALLS.length][];
    /** How many of those are worked out so far. They come quicker than they're shown. */
    volatile int done;
    private final float step;
    private final float wide, high;
    private final boolean upright;
    /** What the cloth may not sink below while the creature is still under it: its height, with room round it for the cloth's flat pieces. */
    private final float[] over = new float[CELLS * CELLS];

    /** {@code tops}: the creature's height square by square, its middle in the middle, and 0 where there's nothing of it. */
    PallDrape(float wide, float high, float[] tops) {
        this.wide = wide;
        this.high = high;
        upright = high > 1.2f && high > wide * 1.7f;
        // Enough of it to reach the ground all round and lie there a little.
        float reach = wide * 0.45f + high * 0.9f + 0.05f, peak = high;
        for (int i = 0; i < tops.length; i++) if (tops[i] > 0) {
            peak = Math.max(peak, tops[i]);
            float out = Math.max(Math.abs(i % CELLS - CELLS / 2), Math.abs(i / CELLS - CELLS / 2)) * CELL;
            reach = Math.max(reach, out + tops[i] * 0.75f + 0.1f);
        }
        step = reach / HALF;
        int round = (int) Math.ceil(step * 1.1f / CELL);
        for (int i = 0; i < tops.length; i++) if (tops[i] > 0)
            for (int r = -round; r <= round; r++) for (int c = -round; c <= round; c++) {
                int x = i % CELLS + c, z = i / CELLS + r;
                if (x >= 0 && z >= 0 && x < CELLS && z < CELLS && r * r + c * c <= round * round) over[z * CELLS + x] = Math.max(over[z * CELLS + x], tops[i] + 0.12f);
            }
        for (int i = 0; i < N * N; i++) {
            float a = (i % N - HALF) * step, b = (i / N - HALF) * step;
            x[i] = ox[i] = a + 0.004f * (float) Math.sin(i * 12.9898);
            z[i] = oz[i] = b + 0.004f * (float) Math.sin(i * 78.233);
            y[i] = oy[i] = peak + 0.2f + 0.01f * (float) Math.sin(i * 3.7);
        }
    }

    /** Lets it fall. {@code falls} fills up as it goes. */
    void fall() {
        for (int s = 0; s < STEPS; s++) {
            if (FALLS[done] == s) keep();
            in = s <= FALLS[HID];
            for (int i = 0; i < N * N; i++) {
                float vx = (x[i] - ox[i]) * 0.93f, vy = (y[i] - oy[i]) * 0.95f, vz = (z[i] - oz[i]) * 0.93f;
                ox[i] = x[i];
                oy[i] = y[i];
                oz[i] = z[i];
                x[i] += vx - x[i] * 0.0012f;
                y[i] += vy - 0.004f;
                z[i] += vz - z[i] * 0.0012f;
            }
            for (int k = 0; k < FIRM; k++) {
                for (int i = 0; i < N * N; i++) {
                    int c = i % N, r = i / N;
                    if (c + 1 < N) hold(i, i + 1, step, 1);
                    if (r + 1 < N) hold(i, i + N, step, 1);
                    // Heavy cloth: it shears a little, and doesn't like a tight fold.
                    if (c + 1 < N && r + 1 < N) hold(i, i + N + 1, step * 1.4142f, 0.12f);
                    if (c > 0 && r + 1 < N) hold(i, i + N - 1, step * 1.4142f, 0.12f);
                    if (c + 2 < N) hold(i, i + 2, step * 2, 0.05f);
                    if (r + 2 < N) hold(i, i + 2 * N, step * 2, 0.05f);
                }
                for (int i = 0; i < N * N; i++) out(i);
                // The middle stays where it landed, or the weight of a corner would draw it all off.
                int mid = HALF * N + HALF;
                x[mid] = 0;
                z[mid] = 0;
            }
        }
        keep();
    }

    private void keep() {
        float[] all = new float[N * N * 3];
        for (int i = 0; i < N * N; i++) {
            all[i * 3] = x[i];
            all[i * 3 + 1] = y[i];
            all[i * 3 + 2] = z[i];
        }
        falls[done] = all;
        done++;
    }

    private void hold(int a, int b, float far, float firm) {
        float dx = x[b] - x[a], dy = y[b] - y[a], dz = z[b] - z[a];
        float d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (d < 1e-5f) return;
        float m = (d - far) / d * 0.5f * firm;
        x[a] += dx * m;
        y[a] += dy * m;
        z[a] += dz * m;
        x[b] -= dx * m;
        y[b] -= dy * m;
        z[b] -= dz * m;
    }

    /** Pushes a point out of what's under the cloth, and out of the ground, where it stays put. */
    private void out(int i) {
        if (in) {
            if (y[i] < over(x[i], z[i])) {
                // Swung in against its side, it hangs where it hung; sunk into its top, it lies on it.
                if (y[i] >= over(ox[i], oz[i])) {
                    x[i] = ox[i];
                    z[i] = oz[i];
                } else {
                    y[i] = over(x[i], z[i]);
                    oy[i] = Math.max(oy[i], y[i]);
                }
            }
        } else if (upright) {
            // Somebody stands there: a square head, shoulders and a body.
            box(i, 0.17f, high - 0.09f, 0.17f, 0.12f);
            box(i, wide * 0.42f, high - 0.56f, wide * 0.2f, 0.12f);
        } else box(i, wide * 0.32f, high * 0.72f, wide * 0.32f, Math.min(wide, high) * 0.28f);
        if (y[i] < 0.015f) {
            y[i] = 0.015f;
            x[i] = ox[i] + (x[i] - ox[i]) * 0.5f;
            z[i] = oz[i] + (z[i] - oz[i]) * 0.5f;
        }
    }

    private float over(float x, float z) {
        int c = Math.round(x / CELL) + CELLS / 2, r = Math.round(z / CELL) + CELLS / 2;
        return c >= 0 && r >= 0 && c < CELLS && r < CELLS ? over[r * CELLS + c] : 0;
    }

    /** A box from the ground up with round edges. */
    private void box(int i, float hx, float top, float hz, float r) {
        float qx = Math.clamp(x[i], -hx, hx), qy = Math.min(y[i], top), qz = Math.clamp(z[i], -hz, hz);
        float dx = x[i] - qx, dy = y[i] - qy, dz = z[i] - qz, d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (d >= r) return;
        if (d > 1e-5f) {
            x[i] = qx + dx / d * r;
            y[i] = qy + dy / d * r;
            z[i] = qz + dz / d * r;
            return;
        }
        float ax = hx - Math.abs(x[i]), az = hz - Math.abs(z[i]), ay = top - y[i];
        // (What has only just sunk in goes back up, or a fast fall would pass right through.)
        if (ay < 0.4f || ay < ax && ay < az) y[i] = top + r;
        else if (ax < az) x[i] = Math.copySign(hx + r, x[i]);
        else z[i] = Math.copySign(hz + r, z[i]);
    }
}
