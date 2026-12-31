package darktorch.garden.makeshift.walk;

import darktorch.garden.makeshift.Family;

/** Which walk each kind of feet has. To add one, give its family a line here, and one in {@code client.pose.WalkPoses}. */
public final class Walks {
    private Walks() {}

    /** Ticks a stone one's going down a step shows for, from the first block leaving to its walk taking over again. */
    public static final int DOWNSTAIRS = StoneRestack.TUMBLE + StoneRestack.SETTLES;

    /** Out of the light, on long thin legs of soot, whatever its feet are. */
    public static Walk stilts() {
        return new StiltStride();
    }

    /** A new one, as some keep count of what they're doing. */
    public static Walk of(Family feet) {
        return switch (feet) {
            case WOOL -> new WoolBounce();
            case HAY, SLIME -> new Walk(16, 12.8f, 1).floats(0.5).clambers(0.09);
            case METAL -> new MetalStomp();
            case STONE, LOOSE -> new StoneRestack();
            case WOOD -> new Walk(20, 16, 0.99f).floats(0.7).clambers(0.2);
            case ICE, GLASS -> new IceGlide();
            case GILT -> new Walk(24, 17.3f, 0.5f);
            case DARK -> new Walk(14, 20.2f, 0.6f).floats(0.3).clambers(0.16);
        };
    }
}
