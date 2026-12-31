package darktorch.garden.makeshift.client.pose;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.game.GameActs;
import darktorch.garden.makeshift.game.client.VisitPoses;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** How a makeshift is held in its games: lobbing its head, catching it, feeling about for it, and climbing, standing in and falling off a stack. */
public final class GamePoses {
    private GamePoses() {}

    private static final Map<Integer, ActPose> BUILT = Map.ofEntries(
            Map.entry(GameActs.SERVE, (b, t, m) -> serve(b, t)),
            Map.entry(GameActs.CATCH, (b, t, m) -> caught(b, t)),
            Map.entry(GameActs.BLIND, (b, t, m) -> blind(b, t, m)),
            Map.entry(GameActs.PUT_ON, (b, t, m) -> putOn(b, t)),
            Map.entry(GameActs.LEAP, (b, t, m) -> leap(b, t)),
            Map.entry(GameActs.CLAPS, (b, t, m) -> claps(b, t)),
            Map.entry(GameActs.HOPS, (b, t, m) -> hops(b, t)),
            Map.entry(GameActs.STACKED, (b, t, m) -> stacked(b, t, m)),
            Map.entry(GameActs.CLIMB, (b, t, m) -> climb(b, t)),
            Map.entry(GameActs.BOING, (b, t, m) -> {
                stacked(b, t, m);
                // Down under the foot, and back past where it was, twice.
                float k = t < 3 ? -0.4f * out(t / 3) : 0.35f * wave((t - 3) / 8 + 0.25f) * -1 * (1 - part(t, 3, 18));
                b.squash(BELLY, 1 + k);
            }),
            Map.entry(GameActs.SNEEZE, (b, t, m) -> {
                stacked(b, t, m);
                float in = out(part(t, 0, 5)) * (1 - part(t, 5, 7)), go = part(t, 5, 7) * (1 - smooth(part(t, 8, 16)));
                b.pitched[HEAD] += -16 * in + 22 * go;
                b.squash(BELLY, 1 + 0.12f * in - 0.25f * go);
                b.shut = Math.max(b.shut, part(t, 2, 5) * (1 - part(t, 10, 13)));
            }),
            Map.entry(GameActs.TROUBLED, (b, t, m) -> troubled(b, t, m)),
            Map.entry(GameActs.TUMBLE, (b, t, m) -> tumble(b, t)),
            Map.entry(GameActs.CHEER, (b, t, m) -> {
                if (m.isNoGravity()) stacked(b, t, m);
                float on = smooth(part(t, 0, 4)) * (1 - smooth(part(t, 30, 36)));
                mitts(b, on, 4.6f, 6 + 1.2f * wave(t / 9), 0.6f);
                b.up += 1.5f * on * Math.abs(wave(t / 18));
            }),
            Map.entry(GameActs.PERCH, (b, t, m) -> {
                // As far as it can see, with a mitt up to its brow.
                float on = smooth(part(t, 0, 8)) * (1 - smooth(part(t, 150, 160)));
                b.turned[HEAD] += 28 * wave(t / 90) * on;
                b.mittOut[0] = on;
                b.mittX[0] = 2.4f;
                b.mittY[0] = 7.6f;
                b.mittZ[0] = 4.4f;
            }));

    public static final Map<Integer, ActPose> ALL = all();

    private static Map<Integer, ActPose> all() {
        Map<Integer, ActPose> all = new HashMap<>(BUILT);
        all.putAll(VisitPoses.ALL);
        return Map.copyOf(all);
    }

    /** Run every frame for every makeshift, after its walk and before its act: for what shows whatever it is doing. */
    public static void always(Body b, Makeshift m, float partial) {
        // With no head on, its mitts are out for balance as it runs.
        if (m.headOut()) mitts(b, 1, 4.2f, 1.5f, 1.5f);
        VisitPoses.always(b, m, partial);
    }

    private static void mitts(Body b, float out, float x, float y, float z) {
        for (int k = 0; k < 2; k++) {
            b.mittOut[k] = out;
            b.mittX[k] = k == 0 ? x : -x;
            b.mittY[k] = y;
            b.mittZ[k] = z;
        }
    }

    /** 0 to 4 its mitts clap to its head, to 8 they lift it, to 12 it leans back with its dots on you. Then it's gone, and they follow it. */
    private static void serve(Body b, float t) {
        float lift = smooth(part(t, 4, 8)), clap = out(part(t, 0, 4)), after = part(t, 12, 14), away = 1 - smooth(part(t, 16, 22));
        mitts(b, clap * away, 4.5f - 0.8f * bump(part(t, 3, 5)), (6.5f + 4 * lift) * (1 - after) + 7 * after, 0.8f + 3 * after);
        b.gap[HEAD] += 4 * lift * (1 - part(t, 12, 13));
        b.lean += -12 * smooth(part(t, 8, 11.5f)) * (1 - part(t, 12, 13.5f)) + 14 * after * away;
        b.squash(FEET, 1 - 0.12f * smooth(part(t, 8, 12)) * (1 - part(t, 12, 14)));
        b.squash(BELLY, 1 + 0.08f * lift * away);
    }

    /** It lands on the neck, and each block below gives in turn. */
    private static void caught(Body b, float t) {
        mitts(b, 1 - part(t, 6, 10), 4.2f, 3.5f + 3 * out(part(t, 2, 5)), 1);
        for (int i = BELLY; i >= FEET; i--) {
            float late = (BELLY - i) * 0.8f;
            b.squash(i, 1 - 0.3f * bump(part(t, late, late + 3.2f)) + 0.12f * bump(part(t, 4 + late, 8 + late)));
        }
    }

    /** Three claps, well out in front, with a little bow to each. It has no head on to nod with. */
    private static void claps(Body b, float t) {
        float on = smooth(part(t, 0, 2)) * (1 - smooth(part(t, 19, 22))), shut = Math.max(0, wave(t / 6 - 0.25f));
        mitts(b, 1, 4.2f - (0.2f + 2.6f * shut) * on, 1.5f + 5 * on, 1.5f + 4 * on);
        b.lean += 5 * shut * on;
        b.squash(BELLY, 1 + 0.06f * shut * on);
    }

    /** Two hops for joy, mitts flung up. */
    private static void hops(Body b, float t) {
        float p = (t % 9) / 9, done = 1 - part(t, 18, 19), up = bump(part(p, 0.15f, 0.9f)) * done;
        b.up += 6 * up;
        b.squash(FEET, 1 - 0.25f * bump(part(p, 0, 0.2f)) * done - 0.25f * bump(part(p, 0.85f, 1)) * done);
        b.squash(BELLY, 1 + 0.1f * up);
        mitts(b, 1, 4.8f, 1.5f + 7 * up, 1.5f * (1 - up));
        b.turn += (t < 9 ? 14 : -14) * up;
    }

    /** Leaning into it with both mitts out, patting one after the other. */
    private static void blind(Body b, float t, Makeshift m) {
        if (!m.headOut()) return;
        float on = smooth(part(t, 4, 10));
        b.lean += 15 * on;
        // For a moment it only stands there, feeling where its head was.
        float feel = bump(part(t, 0, 9));
        for (int k = 0; k < 2; k++) {
            float pat = Math.max(0, wave(t / 16 + k * 0.5f));
            b.mittOut[k] = 1;
            b.mittX[k] = (k == 0 ? 1 : -1) * (2.4f - 0.6f * feel + 1.2f * wave(t / 50) * on);
            b.mittY[k] = 6 * feel + on * (1.2f - 4.4f * pat * pat);
            b.mittZ[k] = 3 + 5 * on;
        }
    }

    /** On it goes, the wrong way round, and it spins it right. */
    private static void putOn(Body b, float t) {
        float down = smooth(part(t, 0, 4)), done = 1 - smooth(part(t, 15, 20));
        b.gap[HEAD] += 5 * (1 - down);
        b.turned[HEAD] += t < 10 ? 180 : 180 + 540 * out(part(t, 10, 14));
        b.squash(HEAD, 1 - 0.2f * bump(part(t, 3, 7)));
        b.squash(BELLY, 1 - 0.12f * bump(part(t, 4, 8)));
        mitts(b, done, 4.6f, 6.5f, 0.8f);
        // Dizzy, a little.
        b.rolled[HEAD] += 7 * wave(part(t, 14, 20)) * done;
    }

    private static void leap(Body b, float t) {
        float up = bump(part(t, 0, 12));
        b.squash(1 + 0.12f * up);
        mitts(b, up, 3.4f, 7.5f, 1);
    }

    /** Nothing its walk does shows while it is carried or carrying. */
    private static void still(Body b) {
        b.forward = b.up = b.tip = b.edge = b.pour = b.lean = 0;
        for (float[] none : new float[][] {b.gap, b.x, b.z, b.stubZ, b.stubUp, b.pitched}) Arrays.fill(none, 0);
        Arrays.fill(b.tall, 1);
        Arrays.fill(b.wide, 1);
        Arrays.fill(b.deep, 1);
        Arrays.fill(b.hidden, false);
        b.apart = false;
        b.stub = STUB;
    }

    /** Leaning as far as the stack does, which comes as the way it is pitched, and minding its balance. */
    public static void stacked(Body b, float t, Makeshift m) {
        still(b);
        b.lookY = 0;
        float lean = m.getXRot(t % 1), worry = Math.min(1, Math.abs(lean) / 5);
        b.lean = lean;
        float n = m.tickCount + t % 1 + m.getId() * 5;
        b.squash(BELLY, 1 + 0.02f * wave(n / 50));
        b.rolled[HEAD] += worry * 5 * wave(n / 14);
        for (int k = 0; k < 2; k++) {
            b.mittOut[k] = worry;
            b.mittX[k] = (k == 0 ? 1 : -1) * 5;
            b.mittY[k] = 1.5f + 1.8f * wave(n / 11 + k * 0.5f);
            b.mittZ[k] = 0;
        }
    }

    /** More on it than it can bear: its dots go wide and up to what is on top of it, its mitts go up to hold that, and its blocks shake, worse and worse. */
    private static void troubled(Body b, float t, Makeshift m) {
        stacked(b, t, m);
        float on = out(part(t, 0, 5)), worse = 0.35f + 0.9f * part(t, 0, 30);
        for (int i = FEET; i <= HEAD; i++) {
            b.x[i] += worse * wave(t / 3.4f + i * 0.37f);
            b.rolled[i] += 3 * worse * wave(t / 4.3f + i * 0.29f);
            b.squash(i, 1 - 0.05f * on - 0.04f * worse * Math.abs(wave(t / 5 + i * 0.2f)));
        }
        b.shut = 0;
        b.dotsWide = on;
        b.lookY = on;
        mitts(b, on, 4.4f, 8.5f + 0.8f * worse * wave(t / 3), 0.5f);
    }

    /** Down, a stretch, and down onto the next one, with its mitts up for a hold. */
    private static void climb(Body b, float t) {
        still(b);
        float p = t / 9;
        b.squash(1 - 0.25f * bump(part(p, 0, 0.2f)) + 0.12f * bump(part(p, 0.15f, 0.8f)) - 0.22f * bump(part(p, 0.95f, 1.4f)));
        float reach = bump(part(p, 0, 1));
        mitts(b, Math.min(1, reach * 1.5f), 3.2f, 4 + 3.5f * reach, 3);
        b.stubZ[0] = 1.2f * reach;
        b.stubZ[1] = -1.2f * reach;
    }

    /** Head over heels, flat for a moment, and up again. */
    private static void tumble(Body b, float t) {
        still(b);
        float flat = 90 * (1 - smooth(part(t, 28, 38)));
        b.lean = t < 16 ? 450 * out(t / 16) : flat;
        b.up = 3 * part(t, 0, 4) * (1 - part(t, 30, 38));
        float loose = part(t, 0, 5) * (1 - part(t, 20, 30));
        b.gap[BELLY] = 1.5f * loose;
        b.gap[HEAD] = 2.5f * loose;
        mitts(b, loose, 5, 2 + 2 * wave(t / 7), 0);
        // It shakes itself once it's up.
        b.turned[HEAD] += 14 * wave(t / 5) * part(t, 37, 39) * (1 - part(t, 42, 46));
        b.squash(1 - 0.15f * bump(part(t, 36, 41)));
    }
}
