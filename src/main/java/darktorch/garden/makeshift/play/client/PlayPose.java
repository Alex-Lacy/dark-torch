package darktorch.garden.makeshift.play.client;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPose;
import darktorch.garden.makeshift.play.Move;
import darktorch.garden.makeshift.play.PlayActs;
import java.util.HashMap;
import java.util.Map;

/** Which pose goes with each act of play, and what shows whatever it is doing: its stilts, and the stops gilt marble makes to be looked at. */
public final class PlayPose {
    private PlayPose() {}

    public static final Map<Integer, ActPose> ALL = all();

    private static Map<Integer, ActPose> all() {
        Map<Integer, ActPose> all = new HashMap<>();
        all.put(PlayActs.PAT, TemperPoses::pat);
        all.put(PlayActs.KNOCKED, (b, t, m) -> TemperPoses.knocked(b, t, m, false));
        all.put(PlayActs.KNOCKED_ON, (b, t, m) -> TemperPoses.knocked(b, t, m, true));
        all.put(PlayActs.HEADBUTT, PlayPose::headbutt);
        all.put(PlayActs.SING, (b, t, m) -> {
            float on = bump(part(t, 0, 10));
            b.pitched[HEAD] -= 13 * on;
            b.squash(HEAD, 1 + 0.12f * on);
            b.squash(BELLY, 1 + 0.06f * on);
            mitts(b, on, 5.5f, 2.5f, 1.5f);
        });
        all.put(PlayActs.BOB, (b, t, m) -> b.squash(1 - 0.1f * bump(part(t, 0, 7))));
        all.put(PlayActs.PEEK, PlayPose::peek);
        all.put(PlayActs.STARE, (b, t, m) -> {
            b.lean += 5 * smooth(part(t, 0, 8));
            b.shut = 0;
        });
        all.put(PlayActs.LOSES, PlayPose::loses);
        all.put(PlayActs.TAPS_BROW, (b, t, m) -> {
            float on = held(t, 0, 6, 28, 35), taps = bump(part(t, 8, 13)) + bump(part(t, 15, 20));
            mitt(b, 0, on, 1.2f, 9.5f, 6.8f - 1.6f * taps);
            b.pitched[HEAD] -= 4 * taps;
            b.lookY = Math.max(b.lookY, on);
        });
        all.put(PlayActs.FLOURISH, (b, t, m) -> {
            float on = held(t, 2, 6, 20, 27), hop = bump(part(t, 3, 14));
            b.squash(1 - 0.18f * bump(part(t, 0, 5)));
            mitts(b, on, 6, 9, 0);
            b.up += 4 * hop;
            b.turn += 360 * smooth(part(t, 3, 14));
            b.lookY = Math.max(b.lookY, on);
        });
        all.put(PlayActs.FOUND, (b, t, m) -> {
            float hop = bump(part(t, 1, 9));
            b.up += 6 * hop;
            b.squash(1 + 0.14f * hop - 0.14f * bump(part(t, 9, 14)));
            mitts(b, held(t, 0, 4, 18, 28), 6.5f, 6, 0);
            b.tip += 4 * shake(t, 8, 28);
        });
        all.put(PlayActs.GREET, (b, t, m) -> {
            float on = held(t, 0, 5, 25, 31);
            mitts(b, on, 7 + 1.5f * wave(t / 7), 8, 2);
            b.up += 2.5f * (bump(part(t, 2, 9)) + bump(part(t, 11, 18)));
            b.tip += 4 * wave(t / 14) * on;
        });
        all.put(PlayActs.STATUE, (b, t, m) -> {
            still(b);
            TemperPoses.posed(b, smooth(part(t, 0, 4)), m.getId() % 2 == 0 ? 1 : -1);
            b.shut = 0;
        });
        for (Move move : Move.values()) all.put(move.act, (b, t, m) -> MovePoses.pose(move, b, t, m));
        for (int i = 0; i < Makeshift.HABITS; i++) {
            int habit = i;
            all.put(PlayActs.HABIT + i, (b, t, m) -> HabitPoses.pose(habit, b, t, m));
        }
        return Map.copyOf(all);
    }

    public static void always(Body b, Makeshift m, float partial) {
        StiltPose.always(b, m, partial);
        int act = m.act();
        // Shoved along, it isn't walking.
        if ((act == PlayActs.KNOCKED || act == PlayActs.KNOCKED_ON) && !m.stilts()) still(b);
        else if (m.family(FEET) == Family.GILT && !m.stilts()) parades(b, m, partial);
    }

    private static final class Parade {
        float phase;
        int side = 1;
    }

    /** Its walk stops in the second half of each cycle: there it turns its head and puts a mitt out, one side and then the other. */
    private static void parades(Body b, Makeshift m, float partial) {
        Parade at = (Parade) m.notes.computeIfAbsent("parade", k -> new Parade());
        float p = m.stride.phase(partial);
        if (p < at.phase - 0.3f) at.side = -at.side;
        at.phase = p;
        TemperPoses.posed(b, held(p, 0.5f, 0.6f, 0.9f, 1) * m.stride.going(partial), at.side);
    }

    /** Back, back, and through. */
    private static void headbutt(Body b, float t, Makeshift m) {
        float back = held(t, 0, 6, 7, 9), on = held(t, 7, 9, 10, 17);
        b.lean += -15 * back + 24 * on;
        b.z[HEAD] += -2 * back + 5 * on;
        b.pitched[HEAD] += 14 * on;
        b.squash(1 - 0.08f * back);
        b.shut = Math.max(b.shut, held(t, 7, 8, 11, 14));
    }

    /** Down low with its mitts up, and out it looks, one side and then the other. */
    private static void peek(Body b, float t, Makeshift m) {
        float in = smooth(part(t, 0, 6)), round = t % 70, left = held(round, 22, 26, 36, 40), right = held(round, 48, 52, 60, 64);
        b.squash(1 - 0.25f * in);
        covers(b, in);
        b.mittX[0] += 3 * left;
        b.mittX[1] -= 3 * right;
        b.mittY[0] -= 1.5f * left;
        b.mittY[1] -= 1.5f * right;
        b.tip += 7 * (left - right);
        b.edge = b.tip > 0 ? 3 : -3;
        b.lookX = left - right;
    }

    /** It blinked. Over it goes on its back, lies there, and rocks up again. */
    private static void loses(Body b, float t, Makeshift m) {
        b.shut = Math.max(bump(part(t, 0, 5)), held(t, 14, 17, 22, 26));
        float over = part(t, 6, 14);
        falls(b, -86 * over * over * (1 - smooth(part(t, 36, 48))) + 6 * bump(part(t, 14, 19)));
        mitts(b, held(t, 8, 12, 38, 46), 7, 2, 0);
    }
}
