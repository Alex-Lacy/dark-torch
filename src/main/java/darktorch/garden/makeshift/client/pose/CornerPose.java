package darktorch.garden.makeshift.client.pose;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.walk.Walks;

/** Wood: one stiff pole, walked along on its bottom corners as you'd walk a wardrobe. */
final class CornerPose implements WalkPose {
    private static final float STRIDE = Walks.of(Family.WOOD).stride, TIP = 12, TURN = 25, EDGE = 3;

    @Override
    public void pose(Body b, float p, Going g) {
        boolean left = p < 0.5f;
        float u = left ? p : p - 0.5f, swing = smooth(part(u, 0, 0.4f)), knock = part(u, 0.4f, 0.5f);
        float side = left ? 1 : -1;
        b.forward = STRIDE / 2 * ((left ? 0 : 1) + swing);
        b.tip = side * TIP * (bump(swing * 0.5f) - knock * knock);
        b.edge = side * EDGE;
        // On its left corner, its right side comes round, which turns it left.
        b.turn = side * TURN * (swing - 0.5f) * g.walking();
    }
}
