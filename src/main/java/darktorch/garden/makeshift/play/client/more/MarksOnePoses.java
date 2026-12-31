package darktorch.garden.makeshift.play.client.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPose;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.client.PlayPose;
import java.util.Map;

/** How the wants and the moves of the marks wave, flame, crown, wheel, oar and rain look. */
public final class MarksOnePoses {
    private MarksOnePoses() {}

    /** By act. */
    public static final Map<Integer, ActPose> ALL = Map.of();

    /** Run every frame for every makeshift, after its walk and before its act: for what shows whatever it is doing. */
    public static void always(Body b, Makeshift m, float partial) {}

    /** A signature move. {@code light} is 1 in wool, and a tenth in copper. */
    public static void move(Move move, Body b, float t, Makeshift m, float light) {
        PlayPose.flourish(b, t, 1 + 3 * light); // borrowed for now
    }
}
