package darktorch.garden.makeshift.client.pose;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.walk.Walks;

/** Hay: sags, and waddles along without ever stopping or leaving the ground, each block twisting against the one below. */
final class ShufflePose implements WalkPose {
    private static final float STRIDE = Walks.of(Family.HAY).stride, SAG = 0.92f, WIDE = 1.08f;

    @Override
    public void pose(Body b, float p, Going g) {
        float w = g.walking();
        b.forward = STRIDE * p;
        for (int i = 0; i < 3; i++) {
            b.tall[i] = 1 - (1 - SAG) * w;
            b.wide[i] = 1 + (WIDE - 1) * w;
        }
        b.turned[FEET] = 18 * wave(p) * w;
        b.turned[BELLY] = -10 * wave(p) * w;
        b.rolled[HEAD] = 6 * wave(p - 0.25f) * w;
        // One foot slides on as the other is stood on.
        b.stubZ[0] = -2 * wave(p) * w;
        b.stubZ[1] = 2 * wave(p) * w;
    }
}
