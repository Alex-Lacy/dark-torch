package darktorch.garden.makeshift.client.pose;

import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.walk.Walks;

/** Ice: frozen, leaning back, its feet tucked in. The push and the bump are acts of their own. */
final class GlidePose implements WalkPose {
    private static final float STRIDE = Walks.of(Family.ICE).stride, BACK = 8;

    @Override
    public void pose(Body b, float p, Going g) {
        b.forward = STRIDE * p;
        b.lean = -BACK * g.walking();
        b.stub = Body.STUB * (1 - g.walking());
    }
}
