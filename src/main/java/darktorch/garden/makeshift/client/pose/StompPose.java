package darktorch.garden.makeshift.client.pose;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.walk.Walk;
import darktorch.garden.makeshift.walk.Walks;

/** Metal: hoists itself up, hangs, drops, clanks and is dead still. It never bends. */
final class StompPose implements WalkPose {
    private static final Walk WALK = Walks.of(Family.METAL);
    private static final float HIGH = 4, UP = 0.35f, HANGS = 0.5f, DROPPED = HANGS + 2f / WALK.cycle;

    @Override
    public void pose(Body b, float p, Going g) {
        float drop = part(p, HANGS, DROPPED);
        b.forward = WALK.stride * smooth(part(p, 0, UP));
        b.up = HIGH * (p < HANGS ? out(part(p, 0, UP)) : 1 - drop * drop);
        b.gap[HEAD] = bump(part(p, DROPPED, WALK.hold));
    }
}
