package darktorch.garden.makeshift.client.pose;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.walk.StoneRestack;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Stone, down a step: its feet go over the edge, then its belly, then its head, each rolling right over and landing on the last. */
final class DownstairsPose implements ActPose {
    private static final String NOTE = "downstairs";
    /** When each block sets off and lands, as a part of the whole. */
    private static final float[] GOES = {0, 0.28f, 0.53f}, LANDS = {0.42f, 0.7f, 0.95f};
    /** How high each goes over the edge, in pixels, and how quickly what's above drops into the room it leaves. */
    private static final float OVER = 4, DROPS = 0.12f;

    /** Where the step it is on began and ends, which the first look at each step settles. */
    private static final class Step {
        long since = -1000;
        Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
        boolean goesOn;
    }

    private static Step step(Makeshift m, float t, Vec3 here) {
        Step s = (Step) m.notes.computeIfAbsent(NOTE, k -> new Step());
        long since = m.level().getGameTime() - (long) t;
        // The time it is told may be a tick out.
        if (Math.abs(since - s.since) <= 2) return s;
        s.goesOn = since - s.since <= StoneRestack.TUMBLE + 4;
        s.since = since;
        // It is still being moved to where the last step ended.
        s.from = s.goesOn ? s.to : here;
        Vec3 low = StoneRestack.below(m.level(), s.from, m.getDirection());
        s.to = low != null ? low : s.from.add(Vec3.atLowerCornerOf(m.getDirection().getUnitVec3i())).subtract(0, 1, 0);
        return s;
    }

    @Override
    public void pose(Body b, float t, Makeshift m) {
        Vec3 here = m.getPosition(t % 1);
        Step s = step(m, t, here);
        Direction d = m.getDirection();
        Vec3 way = Vec3.atLowerCornerOf(d.getUnitVec3i());
        float span = (float) s.to.subtract(s.from).dot(way) * 16, down = (float) (s.from.y - s.to.y) * 16;
        float gone = (float) here.subtract(s.from).dot(way) * 16, sunk = (float) (s.from.y - here.y) * 16;

        // How its walk has it, to come out of and go back into.
        float[] low = new float[3], on = new float[3];
        float y = b.up + b.stub, stood = b.stub;
        for (int i = 0; i < 3; i++) {
            low[i] = b.apart ? b.bottom[i] : y;
            on[i] = b.forward + b.z[i];
            y += SIZE[i] * b.tall[i];
        }
        float much = (s.goesOn ? 1 : part(t, 0, 3)) * (1 - smooth(part(t, StoneRestack.TUMBLE, StoneRestack.TUMBLE + StoneRestack.SETTLES)));

        float p = part(t, 0, StoneRestack.TUMBLE), feet = STUB * Math.max(1 - part(p, 0, 0.08f), part(p, 0.94f, 1)), above = 0, mean = 0;
        for (int i = 0; i < 3; i++) {
            float u = part(p, GOES[i], LANDS[i]), level = above;
            // Whatever it stood on has gone.
            for (int k = 0; k < i; k++) {
                float fall = part(p, GOES[k] + 0.08f, GOES[k] + 0.08f + DROPS);
                level -= SIZE[k] * fall * fall;
            }
            float end = above - down, turned = 360 * smooth(u), half = SIZE[i] / 2, a = turned * Mth.DEG_TO_RAD;
            // It rolls about its own middle.
            float bottom = feet + Mth.lerp(u * u, level, end) + OVER * bump(u) + half * (1 - Mth.cos(a)) + sunk;
            float ahead = span * smooth(u) - half * Mth.sin(a) - gone;
            b.bottom[i] = Mth.lerp(much, low[i], bottom);
            b.z[i] = Mth.lerp(much, on[i], ahead);
            b.pitched[i] = b.pitched[i] * (1 - much) + turned % 360 * much;
            mean += b.z[i] / 3;
            above += SIZE[i];
        }
        b.apart = true;
        b.stub = Mth.lerp(much, stood, feet);
        b.forward = mean;
        for (int i = 0; i < 3; i++) b.z[i] -= mean;
    }
}
