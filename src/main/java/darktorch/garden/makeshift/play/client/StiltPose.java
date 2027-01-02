package darktorch.garden.makeshift.play.client;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.walk.Walk;
import darktorch.garden.makeshift.walk.Walks;

/** Up on long thin legs of soot, striding: one swings through while the other stays where it is, and then both are still. */
public final class StiltPose {
    private StiltPose() {}

    private static final Walk WALK = Walks.stilts();
    private static final float LONG = 12, GROWS = 10, SWINGS = 0.35f, REACH = WALK.stride / 4, SHORTENS = 3, SWAYS = 6;
    private static final String GROWN = "stilts grown";

    private static final class Grown {
        float much, at;
    }

    public static void always(Body b, Makeshift m, float partial) {
        Grown g = (Grown) m.notes.computeIfAbsent(GROWN, k -> new Grown());
        float now = m.tickCount + partial, since = Math.clamp(now - g.at, 0, GROWS);
        g.at = now;
        g.much = Math.clamp(g.much + (m.stilts() ? since : -since) / GROWS, 0, 1);
        if (g.much <= 0) return;
        float grown = smooth(g.much), w = m.stride.going(partial), p = m.stride.phase(partial);
        if (m.stilts()) {
            Hold.still(b);
            boolean left = p < 0.5f;
            float u = left ? p : p - 0.5f, swing = smooth(part(u, 0, SWINGS));
            b.forward = WALK.stride / 2 * ((left ? 0 : 1) + swing) + m.stride.back(partial, WALK);
            int goes = left ? 0 : 1, stays = 1 - goes;
            // The one that stays is left behind as the body goes over it.
            foot(b, goes, REACH * (2 * swing - 1) * w, SHORTENS * bump(part(u, 0, SWINGS)) * w);
            foot(b, stays, REACH * (1 - 2 * swing) * w, 0);
            b.tip = SWAYS * (left ? -1 : 1) * bump(part(u, 0, SWINGS)) * w;
        }
        b.stub += (LONG - STUB) * grown;
    }

    /** Its tip this far forward, in pixels, and lifted. */
    private static void foot(Body b, int which, float on, float up) {
        b.stubZ[which] = 0;
        b.stubLean[which] = (float) Math.toDegrees(Math.atan2(on, LONG));
        b.stubUp[which] = up;
    }
}
