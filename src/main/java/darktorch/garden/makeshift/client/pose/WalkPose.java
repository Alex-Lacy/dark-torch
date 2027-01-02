package darktorch.garden.makeshift.client.pose;

import darktorch.garden.makeshift.client.Body;

/**
 * What a walk looks like. {@code p} is how far through the cycle it is. {@link Body#forward}, and each block's own {@code z}, are measured from
 * where the cycle began, so a block that isn't moved stays put on the ground while the rest goes on. At 0 and at 1 it must stand the same.
 */
public interface WalkPose {
    /** How it's going: how much it is walking rather than standing, how much it is in the air, and ticks since it came down. */
    record Going(float walking, float air, float landed) {}

    void pose(Body b, float p, Going g);
}
