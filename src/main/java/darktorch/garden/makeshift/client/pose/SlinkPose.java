package darktorch.garden.makeshift.client.pose;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.walk.Walks;

/** Dark: low and wide, it shoots its feet on, then its belly, then its head, and lies dead flat until the next. */
final class SlinkPose implements WalkPose {
    private static final float STRIDE = Walks.of(Family.DARK).stride, FLAT = 0.6f, LEAN = 20, LATE = 0.1f, SHOT = 0.4f;
    /** Leaning, a block's front edge would be this far into the ground. */
    private static final float DIPS = 1.3f;

    @Override
    public void pose(Body b, float p, Going g) {
        float w = g.walking(), lean = bump(part(p, 0, SHOT + 2 * LATE)) * w;
        b.stub = STUB * (1 - w);
        // Nothing of it is turned or rolled, however crookedly it was stacked.
        b.askew *= 1 - w;
        b.forward = 0;
        for (int i = 0; i < 3; i++) {
            b.squash(i, 1 - (1 - FLAT) * w);
            b.z[i] = STRIDE * smooth(part(p, i * LATE, i * LATE + SHOT));
            b.forward += b.z[i] / 3;
        }
        for (int i = 0; i < 3; i++) b.z[i] -= b.forward;
        // Its head stays level, so its dots look ahead.
        b.pitched[FEET] = b.pitched[BELLY] = LEAN * lean;
        b.up += DIPS * lean;
        b.gap[HEAD] += DIPS * lean;
    }
}
