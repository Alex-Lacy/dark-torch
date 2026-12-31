package darktorch.garden.dim;

/** A Dim's build: shown only in its torso and belly, never in its head (spec section 2). */
public enum Build {
    LONG, PLAIN, ROUND;

    /** The build a body shows at a stage from -2 (long 2) to 2 (round 2). */
    public static Build of(int stage) {
        return stage < 0 ? LONG : stage > 0 ? ROUND : PLAIN;
    }
}
