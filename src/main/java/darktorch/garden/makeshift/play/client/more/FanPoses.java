package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.play.more.MarksTwoActs;

/** The fan: mitts right out beside its head, leaning back behind its own belly, one side and then the other. */
final class FanPoses {
    private FanPoses() {}

    /** Pixels out beside its head, up from the middle of its belly, and behind it. */
    private static final float OUT = 8, UP = 7.5f, BEHIND = -1.5f;
    /** Degrees: how far back it leans, how far it rocks, and how far round it turns to each side. */
    private static final float BACK = 9, ROCKS = 5, QUARTER = 80;
    /** Ticks its mitts take to go up, and that it keeps them up through a hop or a push of its walk. */
    private static final float RISES = 7, KEEPS = 20;
    /** Everyone looking on tilts their heads by this, together, this often. */
    private static final float TILT = 14, EVERY = 56;
    private static final String SPREAD = "marktwo spread";

    private static final class Spread {
        float much, at, last = -100;
    }

    /** How its mitts are held, this much of the way there. */
    private static void spread(Body b, float much, float shimmers) {
        mitts(b, much, OUT, UP + 0.8f * shimmers, BEHIND);
        b.lean -= BACK * much;
        b.pitched[HEAD] -= 4 * much;
    }

    /** Over whatever walk its feet give it, from the first step to the last and not only while the act itself is on. */
    static void always(Body b, Makeshift m, float partial) {
        Spread s = (Spread) m.notes.computeIfAbsent(SPREAD, k -> new Spread());
        float now = m.tickCount + partial, since = Math.clamp(now - s.at, 0, RISES);
        s.at = now;
        int act = m.act();
        if (act == MarksTwoActs.STRUTS || act == MarksTwoActs.SHOWS) s.last = now;
        boolean on = now - s.last < 2 || act >= Acts.NONE && act <= Acts.DOWNSTAIRS && now - s.last < KEEPS;
        s.much = Math.clamp(s.much + (on ? since : -since) / RISES, 0, 1);
        if (s.much <= 0) return;
        float much = smooth(s.much);
        spread(b, much, wave(now / 9));
        b.tip += ROCKS * 0.6f * wave(now / 24) * much * m.stride.going(partial);
    }

    /** At the end of its walk: this side, that side, and the front, rocking. The mitts are up already. */
    static void shows(Body b, float t) {
        float left = held(t, 2, 8, 14, 20), right = held(t, 16, 23, 30, 37), front = held(t, 34, 39, 44, 48);
        b.turn += QUARTER * (left - right);
        float on = held(t, 0, 4, 43, 48);
        rocks(b, t, on, 1);
        for (int k = 0; k < 2; k++) b.mittY[k] += 1.5f * front;
        b.squash(BELLY, 1 + 0.07f * front);
        b.lookY = Math.max(b.lookY, 0.5f * front);
    }

    static void move(Body b, float t, float light) {
        float on = held(t, 0, 6, 41, 47);
        spread(b, on, wave(t / 9));
        b.turn += QUARTER * (held(t, 6, 12, 17, 23) - held(t, 19, 26, 32, 39));
        rocks(b, t, on, 0.4f + 0.9f * light);
        b.up += 2.4f * light * Math.abs(wave(t / 16)) * on;
    }

    private static void rocks(Body b, float t, float on, float big) {
        b.tip += ROCKS * big * wave(t / 12) * on;
        b.edge = b.tip > 0 ? 3 : -3;
    }

    /** Every head at the same moment to the same side. */
    static void watches(Body b, float t, Makeshift m) {
        float in = smooth(part(t, 0, 8)), beat = wave((m.level().getGameTime() % 100000 + t % 1) / EVERY);
        b.rolled[HEAD] += TILT * beat * in;
        b.x[HEAD] -= 0.8f * beat * in;
        mitts(b, in, 1.8f, 0, 5);
        b.lookY = Math.max(b.lookY, 0.3f * in);
    }
}
