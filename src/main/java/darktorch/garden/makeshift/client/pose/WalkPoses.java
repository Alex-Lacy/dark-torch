package darktorch.garden.makeshift.client.pose;

import darktorch.garden.makeshift.Family;

/** Which pose goes with each kind of feet. */
public final class WalkPoses {
    private WalkPoses() {}

    private static final WalkPose BOUNCE = new BouncePose(), SHUFFLE = new ShufflePose(), STOMP = new StompPose(), RESTACK = new RestackPose(), CORNERS = new CornerPose(),
            GLIDE = new GlidePose(), SLINK = new SlinkPose(), PARADE = new ParadePose();

    public static WalkPose of(Family feet) {
        return switch (feet) {
            case WOOL -> BOUNCE;
            case HAY -> SHUFFLE;
            case METAL -> STOMP;
            case STONE -> RESTACK;
            case WOOD -> CORNERS;
            case ICE -> GLIDE;
            case DARK -> SLINK;
            case GILT -> PARADE;
            case SLIME -> of(Family.HAY); // borrowed for now
            case GLASS -> of(Family.ICE); // borrowed for now
            case LOOSE -> of(Family.STONE); // borrowed for now
            case ASH -> of(Family.HAY); // borrowed for now
            case STAR -> of(Family.WOOL); // borrowed for now
            case NIGHT -> of(Family.STONE); // borrowed for now
            // -
            // -
            case MERCY -> of(Family.ICE); // borrowed for now
            case WRATH -> of(Family.STONE); // borrowed for now
            case LAUREL -> of(Family.WOOD); // borrowed for now
            case PAPER -> of(Family.WOOL); // borrowed for now
            case DREAM -> of(Family.WOOL); // borrowed for now
            case KINGDOM -> of(Family.STONE); // borrowed for now
        };
    }
}
