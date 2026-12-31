package darktorch.garden.makeshift.client.pose;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.walk.Walks;
import darktorch.garden.makeshift.Family;

/** Wool: squashes, hops with its blocks coming apart, and lands a block at a time. */
final class BouncePose implements WalkPose {
    private static final float STRIDE = Walks.of(Family.WOOL).stride, HIGH = 10, LOW = 0.7f, BELLY_GAP = 1.5f, HEAD_GAP = 3;
    private static final float OFF = 0.15f, DOWN = 0.75f, APART = 0.07f;

    @Override
    public void pose(Body b, float p, Going g) {
        float ground = 1 - g.air(), u = part(p, OFF, DOWN), open = smooth(part(p, OFF, 0.4f));
        b.forward = STRIDE * u;
        b.up = HIGH * 4 * u * (1 - u) * ground;
        // Down into the crouch, and a little past full height coming out of it.
        float crouch = p < OFF ? out(p / OFF) : 1 - part(p, OFF, OFF + 0.07f);
        b.squash(1 - (1 - LOW) * crouch * ground);
        b.squash(1 + 0.1f * bump(part(p, OFF + 0.05f, 0.45f)) * ground);
        for (int i = 0; i < 3; i++) b.squash(i, 1 - (1 - LOW) * bump(part(p, DOWN + i * APART, Math.min(1, DOWN + i * APART + 0.2f))) * ground);
        b.gap[BELLY] = BELLY_GAP * Math.max(open * (1 - part(p, DOWN, DOWN + APART)), g.air());
        b.gap[HEAD] = HEAD_GAP * Math.max(open * (1 - part(p, DOWN, DOWN + 2 * APART)), g.air());
        // The feet trail, then swing through.
        float aloft = bump(u) * ground;
        b.stubZ[0] = b.stubZ[1] = 1.6f * aloft * (u * 2 - 1);
        b.stub += 0.8f * Math.max(aloft, g.air()) - crouch * ground;
        // Down from a real leap, the same way: feet, belly, head.
        for (int i = 0; i < 3; i++) b.squash(i, 1 - (1 - LOW) * bump(part(g.landed(), i * 1.4f, i * 1.4f + 5)));
    }
}
