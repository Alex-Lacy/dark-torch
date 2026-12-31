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
            case SLIME -> darktorch.garden.makeshift.play.client.more.SlimePoses.WALK;
            case GLASS -> darktorch.garden.makeshift.play.client.more.GlassPoses.WALK;
            case LOOSE -> darktorch.garden.makeshift.play.client.more.LoosePoses.WALK;
            case ASH -> darktorch.garden.makeshift.play.client.more.AshPoses.WALK;
            case STAR -> darktorch.garden.makeshift.play.client.more.StarPoses.WALK;
            case NIGHT -> darktorch.garden.makeshift.play.client.more.NightPoses.WALK;
            // -
            // -
            case MERCY -> darktorch.garden.makeshift.play.client.more.MercyPoses.WALK;
            case WRATH -> darktorch.garden.makeshift.play.client.more.WrathPoses.WALK;
            case LAUREL -> darktorch.garden.makeshift.play.client.more.LaurelPoses.WALK;
            case PAPER -> darktorch.garden.makeshift.play.client.more.PaperPoses.WALK;
            case DREAM -> darktorch.garden.makeshift.play.client.more.DreamPoses.WALK;
            case KINGDOM -> darktorch.garden.makeshift.play.client.more.KingdomPoses.WALK;
        };
    }
}
