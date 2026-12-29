package darktorch.client.relic;

/** A square burial cloth let fall over a shape, worked out once: points held a step apart, pushed out of what stands under them and out of the ground. Lengths are in blocks. */
final class PallDrape {
    /** Points from the middle to the hem, and the cloth's grid. */
    static final int HALF = 15, N = HALF * 2 + 1;
    private static final int STEPS = 620, FIRM = 8;
    private static final int[] FALLS = {0, 18, 32, 46, 62, 82, 110, 150, 210, 320};

    private final float[] x = new float[N * N], y = new float[N * N], z = new float[N * N];
    /** How it lay on its way down, first to last. */
    final float[][] falls = new float[FALLS.length + 1][];
    private final float step;
    private final float wide, high;
    private final boolean upright;

    PallDrape(float wide, float high) {
        this.wide = wide;
        this.high = high;
        upright = high > 1.2f && high > wide * 1.7f;
        // Enough of it to reach the ground all round and lie there a little.
        float reach = wide * 0.45f + high * 0.9f + 0.05f;
        step = reach / HALF;
        float[] ox = new float[N * N], oy = new float[N * N], oz = new float[N * N];
        for (int i = 0; i < N * N; i++) {
            float a = (i % N - HALF) * step, b = (i / N - HALF) * step;
            x[i] = ox[i] = a + 0.004f * (float) Math.sin(i * 12.9898);
            z[i] = oz[i] = b + 0.004f * (float) Math.sin(i * 78.233);
            y[i] = oy[i] = high + 0.12f + 0.01f * (float) Math.sin(i * 3.7);
        }
        for (int s = 0, f = 0; s < STEPS; s++) {
            if (f < FALLS.length && FALLS[f] == s) falls[f++] = now();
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
                for (int i = 0; i < N * N; i++) out(i, ox, oz);
                // The middle stays where it landed, or the weight of a corner would draw it all off.
                int mid = HALF * N + HALF;
                x[mid] = 0;
                z[mid] = 0;
            }
        }
        falls[FALLS.length] = now();
    }

    private float[] now() {
        float[] all = new float[N * N * 3];
        for (int i = 0; i < N * N; i++) {
            all[i * 3] = x[i];
            all[i * 3 + 1] = y[i];
            all[i * 3 + 2] = z[i];
        }
        return all;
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
    private void out(int i, float[] ox, float[] oz) {
        if (upright) {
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
