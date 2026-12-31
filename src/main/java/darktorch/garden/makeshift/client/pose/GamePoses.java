package darktorch.garden.makeshift.client.pose;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import java.util.Map;

/** The poses one part of the makeshifts adds. Its acts' numbers are its own range in {@code doing.Acts}. */
public final class GamePoses {
    private GamePoses() {}

    public static final Map<Integer, ActPose> ALL = Map.of();

    /** Run every frame for every makeshift, after its walk and before its act: for what shows whatever it is doing. */
    public static void always(Body b, Makeshift m, float partial) {}
}
