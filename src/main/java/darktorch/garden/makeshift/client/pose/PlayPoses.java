package darktorch.garden.makeshift.client.pose;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.play.client.PlayPose;
import java.util.Map;

/** The poses play adds. Its acts' numbers are in {@code play.PlayActs}. */
public final class PlayPoses {
    private PlayPoses() {}

    public static final Map<Integer, ActPose> ALL = PlayPose.ALL;

    /** Run every frame for every makeshift, after its walk and before its act: for what shows whatever it is doing. */
    public static void always(Body b, Makeshift m, float partial) {
        PlayPose.always(b, m, partial);
    }
}
