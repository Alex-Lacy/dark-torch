package darktorch.client.fight;

/** A row of angles, and how a body goes from one to another. Which is which is up to the body. */
final class Pose {
    private Pose() {}

    static float[] of(float... angles) {
        return angles;
    }

    static float[] mix(float[] a, float[] b, float t) {
        float[] out = new float[a.length];
        for (int k = 0; k < a.length; k++) out[k] = a[k] + ((k < b.length ? b[k] : 0) - a[k]) * t;
        return out;
    }

    /** Draws back by {@code back}, waits, comes down in the last four ticks before {@code falls}, and is itself again by {@code ends}. */
    static float[] swing(FightState s, float[] rest, float[] drawn, float[] struck, float back, float falls, float ends) {
        float[] at = mix(rest, drawn, s.t(0, back));
        // It strains a little further, just before.
        at = mix(at, mix(rest, drawn, 1.12f), s.t(falls - 9, falls - 4));
        float hits = Math.clamp((s.age - (falls - 4)) / 4, 0, 1);
        at = mix(at, struck, hits * hits);
        return mix(at, rest, s.t(falls + (ends - falls) * 0.4f, ends));
    }
}
