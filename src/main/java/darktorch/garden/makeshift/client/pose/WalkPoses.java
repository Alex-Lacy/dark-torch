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
            case HAY, SLIME -> SHUFFLE;
            case METAL -> STOMP;
            case STONE, LOOSE -> RESTACK;
            case WOOD -> CORNERS;
            case ICE, GLASS -> GLIDE;
            case DARK -> SLINK;
            case GILT -> PARADE;
        };
    }
}
