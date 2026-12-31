package darktorch.garden.makeshift.client.pose;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.walk.Walks;

/** Gilt marble: bolt upright, it glides on in one smooth rise, and stops to be looked at. {@code PlayPoses} turns its head, one way and then the other. */
final class ParadePose implements WalkPose {
    private static final float STRIDE = Walks.of(Family.GILT).stride, HIGH = 1, GLIDES = 0.5f;

    @Override
    public void pose(Body b, float p, Going g) {
        float on = part(p, 0, GLIDES);
        b.forward = STRIDE * smooth(on);
        b.up = HIGH * bump(on) * g.walking();
        b.stub = STUB * (1 - 0.5f * bump(on));
    }
}
