package darktorch.garden.makeshift.client.pose;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.walk.Walks;

/** Stone: its bottom block shoots out from under, and the others hop back on top of it, one at a time. */
final class RestackPose implements WalkPose {
    private static final float STRIDE = Walks.of(Family.STONE).stride;

    @Override
    public void pose(Body b, float p, Going g) {
        if (p <= 0 || p >= 0.9f || g.air() > 0.5f) {
            b.forward = p >= 0.9f ? STRIDE : STRIDE * smooth(part(p, 0, 0.85f));
            return;
        }
        b.apart = true;
        // The feet fold away first, and come back out once it's whole.
        b.stub = STUB * Math.max(1 - part(p, 0, 0.05f), part(p, 0.85f, 0.9f));
        float whole = b.stub, belly = part(p, 0.3f, 0.55f), head = part(p, 0.6f, 0.85f);
        b.z[FEET] = STRIDE * out(part(p, 0, 0.2f));
        b.bottom[FEET] = whole;
        // The two above come down once there is nothing under them.
        float fall = part(p, 0.09f, 0.2f), headFall = part(p, 0.4f, 0.55f);
        b.z[BELLY] = STRIDE * hopped(belly);
        b.bottom[BELLY] = whole + (belly <= 0 ? SIZE[FEET] * (1 - fall * fall) : SIZE[FEET] * out(belly) + 3 * bump(belly));
        b.z[HEAD] = STRIDE * hopped(head);
        b.bottom[HEAD] = whole + (head <= 0
                ? SIZE[FEET] * (1 - fall * fall) + SIZE[BELLY] * (1 - headFall * headFall)
                : (SIZE[FEET] + SIZE[BELLY]) * out(head) + 3.5f * bump(head));
        // Each lands with a knock, too hard to squash: it jumps a hair instead.
        b.bottom[BELLY] += 0.6f * bump(part(p, 0.2f, 0.27f));
        b.bottom[HEAD] += 0.6f * bump(part(p, 0.2f, 0.27f)) + 0.6f * bump(part(p, 0.55f, 0.6f));
        b.pitched[BELLY] = 14 * bump(belly);
        b.pitched[HEAD] = 14 * bump(head);
        // Where the three of them are between them, for its shadow to go by.
        b.forward = (b.z[FEET] + b.z[BELLY] + b.z[HEAD]) / 3;
        for (int i = 0; i < 3; i++) b.z[i] -= b.forward;
    }

    /** Up before it is over, so it clears the block it's getting onto. */
    private static float hopped(float t) {
        return smooth((float) Math.pow(t, 1.5));
    }
}
