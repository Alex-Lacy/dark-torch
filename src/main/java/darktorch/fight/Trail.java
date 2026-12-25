package darktorch.fight;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

/** Where the head of something long has been, so that the rest of it can follow. It's kept on both sides, from nothing but where the head is each tick. */
final class Trail {
    private static final double STEP = 0.45;
    private final List<Vec3> been = new ArrayList<>();
    private final int most;

    /** So many blocks of it. */
    Trail(double length) {
        most = (int) Math.ceil(length / STEP) + 8;
    }

    void clear() {
        been.clear();
    }

    /** The head's here now. If that's nowhere near where it was, it lies out straight behind, the way {@code back} points. */
    void to(Vec3 now, Vec3 back) {
        Vec3 was = been.isEmpty() ? null : been.getLast();
        if (was == null || was.distanceTo(now) > 12) {
            been.clear();
            for (int k = most; k >= 0; k--) been.add(now.add(back.scale(k * STEP)));
        } else while (was.distanceTo(now) > STEP) {
            was = was.add(now.subtract(was).normalize().scale(STEP));
            been.add(was);
        }
        while (been.size() > most) been.removeFirst();
    }

    /** So many places along it, so far apart, from a head that's there. */
    Vec3[] line(Vec3 head, int many, double gap) {
        Vec3[] out = new Vec3[many];
        Vec3 at = head;
        int k = been.size() - 1;
        for (int n = 0; n < many; n++) {
            double want = n == 0 ? 0 : gap;
            while (want > 0) {
                Vec3 next = k >= 0 ? been.get(k) : at.add(0, -STEP, 0);
                double far = at.distanceTo(next);
                if (far > want) {
                    at = at.add(next.subtract(at).scale(want / far));
                    want = 0;
                } else {
                    want -= Math.max(far, 1e-3);
                    at = next;
                    k--;
                }
            }
            out[n] = at;
        }
        return out;
    }
}
