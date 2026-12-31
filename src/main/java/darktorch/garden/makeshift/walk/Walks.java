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
            case HAY -> new Walk(16, 12.8f, 1).floats(0.5).clambers(0.09);
            case METAL -> new MetalStomp();
            case STONE -> new StoneRestack();
            case WOOD -> new Walk(20, 16, 0.99f).floats(0.7).clambers(0.2);
            case ICE -> new IceGlide();
            case GILT -> new Walk(24, 17.3f, 0.5f);
            case DARK -> new Walk(14, 20.2f, 0.6f).floats(0.3).clambers(0.16);
            case SLIME -> of(Family.HAY); // borrowed for now
            case GLASS -> of(Family.ICE); // borrowed for now
            case LOOSE -> of(Family.STONE); // borrowed for now
            case ASH -> of(Family.HAY); // borrowed for now
            case STAR -> of(Family.WOOL); // borrowed for now
            case NIGHT -> of(Family.STONE); // borrowed for now
            // -
            // -
            case MERCY -> new darktorch.garden.makeshift.walk.more.MercySlosh();
            case WRATH -> new darktorch.garden.makeshift.walk.more.WrathMarch();
            case LAUREL -> new darktorch.garden.makeshift.walk.more.LaurelJog();
            case PAPER -> new darktorch.garden.makeshift.walk.more.PaperSlip();
            case DREAM -> new darktorch.garden.makeshift.walk.more.DreamSleepwalk();
            case KINGDOM -> new darktorch.garden.makeshift.walk.more.KingdomPlod();
        };
    }
}
