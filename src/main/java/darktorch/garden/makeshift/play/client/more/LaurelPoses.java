package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.walk.Walk;
import darktorch.garden.makeshift.walk.Walks;
import net.minecraft.util.Mth;

/** Laurelwood, which can't keep still: how it jogs, on its way and on the spot, answers a hand and a knock, gets back to where it was, and runs a lap. */
public final class LaurelPoses {
    private LaurelPoses() {}

    private static final Walk JOG = Walks.of(Family.LAUREL);
    /** Degrees it leans into it. Pixels: how high it bounces, how far its feet go before and behind, and how high its heels come. */
    private static final float LEANS = 10, BOUNCES = 3, REACH = 3.5f, HEELS = 1.6f;
    /** Its mitts, over its head: how far out, how high from the middle of its belly, and how far they pump. */
    private static final float OUT = 3.6f, OVERHEAD = 11.5f, PUMPS = 1.2f;
    /** On the spot it lifts itself this much of that. */
    private static final float ON_THE_SPOT = 0.6f;
    /** Pixels across, half of the lap it runs. */
    static final float ROUND = 8;
    private static final float LAP_FROM = 3, LAP_TO = 37;

    /** Its mitts over its head, and both feet off the ground twice in every cycle. */
    public static final WalkPose WALK = (b, p, g) -> {
        b.forward = JOG.stride * p;
        jogs(b, p, g.walking());
        b.lean = LEANS * g.walking();
    };

    /** {@code much} is 0 for standing and 1 for going at its own pace. */
    private static void jogs(Body b, float p, float much) {
        float up = Math.abs(wave(p)), swings = wave(p + 0.25f);
        b.up += BOUNCES * up * much;
        b.stubZ[0] += REACH * swings * much;
        b.stubZ[1] -= REACH * swings * much;
        b.stubUp[0] += HEELS * Math.max(0, wave(p)) * much;
        b.stubUp[1] += HEELS * Math.max(0, -wave(p)) * much;
        b.squash(1 - 0.05f * (1 - up) * much);
        overhead(b, Math.max(b.mittOut[0], Math.min(1, 1.5f * much)), PUMPS * wave(p));
    }

    private static void overhead(Body b, float out, float pumps) {
        mitt(b, 0, out, OUT, OVERHEAD + pumps, 0);
        mitt(b, 1, out, OUT, OVERHEAD - pumps, 0);
    }

    /** With nothing to do and nowhere to go it jogs where it is. */
    static void jogsOnTheSpot(Body b, Makeshift m, float partial) {
        if (m.act() != Acts.NONE && m.act() != PlayActs.BOB || m.stilts() || m.sits() || m.isInWater() || m.isNoGravity()) return;
        float idle = (1 - m.stride.going(partial)) * (1 - m.stride.air(partial));
        if (idle <= 0) return;
        float p = (m.tickCount + partial + m.getId() * 3) / JOG.cycle, up = Math.abs(wave(p));
        b.up += BOUNCES * ON_THE_SPOT * up * idle;
        b.stubUp[0] += HEELS * Math.max(0, wave(p)) * idle;
        b.stubUp[1] += HEELS * Math.max(0, -wave(p)) * idle;
        b.squash(1 - 0.05f * (1 - up) * idle);
        // Its elbows in, as anyone's are who is only keeping warm.
        for (int k = 0; k < 2; k++) {
            // Setting off, they go up over its head from there.
            float goes = b.mittOut[k] > 0 ? m.stride.going(partial) : 0;
            mitt(b, k, Math.max(b.mittOut[k], idle), Mth.lerp(goes, 4.4f, Math.abs(b.mittX[k])), Mth.lerp(goes, 1.5f + (k == 0 ? 1 : -1) * wave(p), b.mittY[k]), Mth.lerp(goes, 2.5f, b.mittZ[k]));
        }
    }

    /** Two hops with its mitts up. */
    public static void pat(Body b, float t) {
        float hops = bump(part(t, 2, 10)) + bump(part(t, 12, 20));
        b.up += 6 * hops;
        b.squash(1 - 0.16f * (bump(part(t, 0, 3)) + bump(part(t, 9, 13)) + bump(part(t, 19, 24))));
        b.squash(1 + 0.08f * hops);
        overhead(b, held(t, 0, 4, 21, 28), 0.8f * hops);
    }

    /** Right over on its side as wood goes, but its mitts are up again before the rest of it. */
    public static void knocked(Body b, float t, float way) {
        float over = held(t, 0, 6, 9, 16);
        falls(b, way * 76 * over);
        b.turn += 24 * bump(part(t, 2, 15));
        b.up += 2.5f * bump(part(t, 14, 20));
        overhead(b, held(t, 11, 16, 30, 38), 0);
    }

    /** Back to where it was as fast as it can go, a longer stride and not a quicker one. */
    static void returns(Body b, float t) {
        FamiliesTwoPoses.quiet(b);
        float p = t / JOG.cycle, on = smooth(part(t, 0, 3));
        jogs(b, p, 1.3f * on);
        b.lean += 15 * on;
    }

    /** Once round a ring a block across, and back where it began. A heavy one leans out of it and hardly leaves the ground. */
    static void lap(Body b, float t, float light, float room) {
        FamiliesTwoPoses.quiet(b);
        float on = held(t, 0, LAP_FROM, LAP_TO, 40), turn = smooth(part(t, LAP_FROM, LAP_TO)), round = Math.min(ROUND, room / 2);
        float a = turn * (float) (Math.PI * 2);
        // The middle of the ring is to its left, and it goes round with its face the way it is going.
        for (int i = 0; i < 3; i++) {
            b.x[i] += round * ((float) Math.cos(a) - 1);
            b.z[i] += round * (float) Math.sin(a);
        }
        b.turn += 360 * turn;
        float p = t / JOG.cycle, up = Math.abs(wave(p));
        b.up += (1 + 3 * light) * up * on;
        b.stubUp[0] += HEELS * Math.max(0, wave(p)) * on;
        b.stubUp[1] += HEELS * Math.max(0, -wave(p)) * on;
        b.lean += (12 - 6 * light) * on;
        overhead(b, on, PUMPS * wave(p));
    }
}
