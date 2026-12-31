package darktorch.garden.makeshift.walk;

import darktorch.garden.makeshift.Family;

/** Which walk each kind of feet has. To add one, give its family a line here, and one in {@code client.pose.WalkPoses}. */
public final class Walks {
    private Walks() {}

    /** A new one, as some keep count of what they're doing. */
    public static Walk of(Family feet) {
        return switch (feet) {
            case WOOL -> new WoolBounce();
            case HAY, SLIME -> new Walk(16, 5, 1).floats(0.5).clambers(0.09);
            case METAL -> new MetalStomp();
            case STONE, LOOSE -> new Walk(30, 12, 0.85f).clambers(0.11);
            case WOOD -> new Walk(20, 8, 0.99f).floats(0.7).clambers(0.2);
            case ICE, GLASS -> new IceGlide();
            case DARK -> new Walk(14, 10, 1).floats(0.3).clambers(0.16);
        };
    }
}
