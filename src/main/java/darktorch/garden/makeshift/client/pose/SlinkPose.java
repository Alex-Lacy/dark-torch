package darktorch.garden.makeshift.client.pose;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.walk.Walks;
import net.minecraft.util.Mth;

/** Dark: flattens, leans, and pours itself along the ground, one surge to a cycle, its head always last to arrive. */
final class SlinkPose implements WalkPose {
    private static final float STRIDE = Walks.of(Family.DARK).stride, FLAT = 0.6f, LEAN = (float) Math.tan(Math.toRadians(20)), LATE = 0.12f;

    @Override
    public void pose(Body b, float p, Going g) {
        float w = g.walking();
        b.forward = STRIDE * p;
        b.pour = LEAN * w;
        b.stub = STUB * (1 - w);
        for (int i = 0; i < 3; i++) {
            float late = p - i * LATE;
            // Drawn out as it surges, gathered as it slows.
            b.squash(i, 1 - (1 - FLAT) * w + 0.07f * w * wave(late + 0.25f));
            b.z[i] = STRIDE * w * -wave(late) / Mth.TWO_PI * 1.3f;
        }
    }
}
