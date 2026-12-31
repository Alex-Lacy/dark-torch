package darktorch.garden.makeshift.client.pose;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.doing.Acts;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/** Which pose goes with each act. Add a line for each, and a class if it needs more than one. */
public final class ActPoses {
    private ActPoses() {}

    private static final Map<Integer, ActPose> ALL = Map.ofEntries(
            Map.entry(Acts.CROUCH, (b, t, m) -> b.squash(1 - 0.3f * out(part(t, 0, 3)) * (1 - part(t, 3, 4.5f)))),
            Map.entry(Acts.PUSH, (b, t, m) -> push(b, t)),
            Map.entry(Acts.BUMP, (b, t, m) -> bump(b, t)),
            Map.entry(Acts.DOWNSTAIRS, new DownstairsPose()));

    public static @Nullable ActPose of(int act) {
        ActPose p = ALL.get(act);
        if (p == null) p = LifePoses.ALL.get(act);
        if (p == null) p = PlayPoses.ALL.get(act);
        if (p == null) p = GamePoses.ALL.get(act);
        return p;
    }

    /** What shows whatever it is doing. */
    public static void always(darktorch.garden.makeshift.client.Body b, darktorch.garden.makeshift.Makeshift m, float partial) {
        LifePoses.always(b, m, partial);
        PlayPoses.always(b, m, partial);
        GamePoses.always(b, m, partial);
    }

    /** Down, and one foot kicks out behind. */
    private static void push(Body b, float t) {
        b.squash(1 - 0.15f * smooth(part(t, 0, 5)) * (1 - part(t, 6, 8)));
        float kick = part(t, 4.5f, 6.5f) * (1 - part(t, 8, 11));
        b.stubZ[0] -= 4 * kick;
        b.stubUp[0] += kick;
        b.stub = Math.max(b.stub, STUB * (1 - part(t, 8, 11)));
    }

    /** Its feet stop. The rest is a little late to hear of it. */
    private static void bump(Body b, float t) {
        float on = t < 1 ? t : 1 - smooth(part(t, 1, 5));
        b.z[BELLY] += 2 * on;
        b.z[HEAD] += 4 * on;
    }
}
