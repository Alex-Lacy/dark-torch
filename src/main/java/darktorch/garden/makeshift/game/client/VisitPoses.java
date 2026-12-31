package darktorch.garden.makeshift.game.client;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPose;
import java.util.Map;

/** How the acts of a visit look. */
public final class VisitPoses {
    private VisitPoses() {}

    /** By act. */
    public static final Map<Integer, ActPose> ALL = Map.of();

    /** Run every frame for every makeshift, after its walk and before its act: for what shows whatever it is doing. */
    public static void always(Body b, Makeshift m, float partial) {}
}
