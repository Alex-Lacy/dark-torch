package darktorch.alchemy;

import net.minecraft.util.Mth;

/**
 * How a brew ripens (alchemy-spec.md section 5). How far along it is is counted in ticks of a civil fire, whichever fire is
 * under it: a martial one only goes through them faster, so a pot can be moved from one to the other halfway.
 */
public final class Ripening {
    private Ripening() {}

    public enum Stage { STEEPING, THIN, RIPE, BRIGHT, TURNING, DROSS }

    private static final int STEEPS = 100, THIN_UNTIL = 400, EACH_MORE = 100, RIPE_FOR = 200, BRIGHT_FOR = 80, TURNS_FOR = 300;
    /** The bright window is never shorter than this, so that a slow connection doesn't decide it. */
    public static final int LEAST_BRIGHT = 40;
    /** Each return takes a fifth off every time. */
    private static final double SOONER = 0.8;

    /** When each stage ends, in civil ticks, for a brew of so many measures returned so many times. */
    public record Times(double steeped, double thin, double ripe, double bright, double turned, double brightSpeed) {
        public Stage at(double cook) {
            return cook < steeped ? Stage.STEEPING : cook < thin ? Stage.THIN : cook < ripe ? Stage.RIPE : cook < bright ? Stage.BRIGHT : cook < turned ? Stage.TURNING : Stage.DROSS;
        }

        /** How far through its stage it is, 0 to 1. */
        public double through(double cook) {
            return switch (at(cook)) {
                case STEEPING -> cook / steeped;
                case THIN -> (cook - steeped) / (thin - steeped);
                case RIPE -> (cook - thin) / (ripe - thin);
                case BRIGHT -> (cook - ripe) / (bright - ripe);
                case TURNING -> (cook - bright) / (turned - bright);
                case DROSS -> 1;
            };
        }

        /** What one tick over this fire adds. */
        public double speed(Heat heat, double cook) {
            return switch (heat) {
                case NONE -> 0;
                case CIVIL -> 1;
                case MARTIAL -> at(cook) == Stage.BRIGHT ? brightSpeed : 2;
            };
        }
    }

    public static Times times(int measures, int returns) {
        double k = Math.pow(SOONER, returns);
        double steeped = STEEPS * k, thin = (THIN_UNTIL + EACH_MORE * Math.max(0, measures - 1)) * k, ripe = thin + RIPE_FOR * k;
        double window = Math.max(LEAST_BRIGHT, BRIGHT_FOR * k);
        return new Times(steeped, thin, ripe, ripe + window, ripe + window + TURNS_FOR * k, window / LEAST_BRIGHT);
    }

    /** The note it gives: a low one climbing through Thin, near the top while Ripe, and falling while it turns. */
    public static float note(Times t, double cook) {
        double k = t.through(cook);
        double semitones = switch (t.at(cook)) {
            case STEEPING -> -12;
            case THIN -> Math.floor(-12 + 18 * k);
            case RIPE -> 7 + Math.floor(3 * k);
            case BRIGHT -> 12;
            case TURNING, DROSS -> 6 - 17 * k;
        };
        return Mth.clamp((float) Math.pow(2, semitones / 12), 0.5f, 2f);
    }
}
