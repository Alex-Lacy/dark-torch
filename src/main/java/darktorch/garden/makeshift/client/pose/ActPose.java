package darktorch.garden.makeshift.client.pose;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;

/** What an act looks like, on top of its walk. It must have come to nothing by its end, as nobody may tell it to stop. */
public interface ActPose {
    /** {@code t} is ticks since the act began. The body has been stood and walked already: change what this act changes. */
    void pose(Body b, float t, Makeshift m);
}
