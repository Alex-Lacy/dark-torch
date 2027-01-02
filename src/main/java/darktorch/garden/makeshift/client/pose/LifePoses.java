package darktorch.garden.makeshift.client.pose;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.life.LifeActs;
import darktorch.garden.makeshift.life.Sitting;
import java.util.Map;
import net.minecraft.util.Mth;

/** Waking, sleeping, being rebuilt, being picked up, and what it does with fewer than three blocks. */
public final class LifePoses {
    private LifePoses() {}

    public static final Map<Integer, ActPose> ALL = Map.ofEntries(
            Map.entry(LifeActs.STACK, (b, t, m) -> {
                calm(b, 1);
                whole(b, 1);
                b.shut = 1;
            }),
            Map.entry(LifeActs.WAKE, (b, t, m) -> wake(b, t, true)),
            Map.entry(LifeActs.SLEEP, (b, t, m) -> {
                sleep(b, t);
                against(b, t, m);
            }),
            Map.entry(LifeActs.ROUSE, (b, t, m) -> rouse(b, t)),
            Map.entry(LifeActs.SWAP + FEET, (b, t, m) -> swap(b, t, FEET)),
            Map.entry(LifeActs.SWAP + BELLY, (b, t, m) -> swap(b, t, BELLY)),
            Map.entry(LifeActs.SWAP + HEAD, (b, t, m) -> swap(b, t, HEAD)),
            Map.entry(LifeActs.ASK, (b, t, m) -> ask(b, t)),
            Map.entry(LifeActs.GO_IN, (b, t, m) -> goIn(b, t)),
            Map.entry(LifeActs.WRIGGLE, (b, t, m) -> wriggle(b, t)),
            Map.entry(LifeActs.FLOP, (b, t, m) -> flop(b, t)),
            Map.entry(LifeActs.BARE, (b, t, m) -> {
                b.stub = 0;
                b.shut = Math.max(b.shut, blink(t % 45, 20) + blink(t % 45, 27));
            }),
            // As it does when it wakes, but it is already small.
            Map.entry(LifeActs.GET_UP, (b, t, m) -> wake(b, t + LifeActs.WAKE_TICKS - LifeActs.GET_UP_TICKS, false)),
            Map.entry(LifeActs.HOP_ON, (b, t, m) -> {
                b.stub = 0;
                b.up += 5 * bump(part(t, 0, 7));
                b.squash(1 - 0.3f * bump(part(t, 7, 12)));
            }),
            Map.entry(LifeActs.TRIP, (b, t, m) -> {
                Family belly = m.family(BELLY);
                if (TripPoses.pose(belly, b, t)) return;
                if (belly == Family.STONE) fallApart(b, t);
                else trip(b, t);
            }),
            Map.entry(LifeActs.GREET, (b, t, m) -> {
                float on = part(t, 0, 3) * (1 - part(t, 17, 20));
                b.up += 3 * bump(part(t, 1, 6)) + 2 * bump(part(t, 7, 11));
                mitt(b, 0, on, 4.5f + 1.5f * wave(t / 6), 7, 2.5f);
                b.lookY = Mth.lerp(on, b.lookY, 0.8f);
            }),
            Map.entry(LifeActs.SEE, (b, t, m) -> {
                b.squash(1 - 0.18f * bump(part(t, 0, 3)) - 0.18f * bump(part(t, 6, 8)) - 0.15f * bump(part(t, 12, 14)));
                b.up += 3 * bump(part(t, 2, 7)) + 3 * bump(part(t, 7, 12));
                b.lookY = Mth.lerp(bump(part(t, 0, 14)), b.lookY, 1);
            }),
            // A small hop, and down with a bump.
            Map.entry(LifeActs.SITS_DOWN, (b, t, m) -> {
                b.up += 2.5f * bump(part(t, 0, 6));
                b.squash(1 - 0.2f * bump(part(t, 5, 11)));
                b.shut = Math.max(b.shut, bump(part(t, 5, 10)));
            }),
            Map.entry(LifeActs.STANDS_UP, (b, t, m) -> {
                b.squash(1 - 0.14f * bump(part(t, 0, 4)));
                b.squash(1 + 0.1f * bump(part(t, 3, 10)));
                b.up += 1.5f * bump(part(t, 3, 9));
            }));

    /** Run every frame for every makeshift, after its walk and before its act: for what shows whatever it is doing. */
    public static void always(Body b, Makeshift m, float partial) {
        float seat = seat(m, partial);
        if (seat > 0) sits(b, seat);
    }

    // ---- Sitting where it was told to ----

    /** Sitting, how far its feet stick out in front, how thin they lie, how much lower and wider it is, and how far it leans back, in degrees. */
    private static final float LEGS = 3.4f, LIE = 1.2f, LOWER = 0.1f, BACK = 4;
    /** Ticks into sitting down that it touches the ground, and into getting up that it is on its feet. */
    private static final float SAT = 6, STOOD = 5;

    /** How far down it is, 0 to 1. */
    public static float seat(Makeshift m, float partial) {
        if (m.stilts()) return 0;
        float t = m.into(partial);
        if (m.act() == LifeActs.STANDS_UP) return 1 - smooth(part(t, 1, STOOD));
        if (!m.sits() || !Sitting.seated(m.act())) return 0;
        // Lying down to sleep, it draws its feet in.
        float feet = m.act() == LifeActs.SLEEP ? 1 - smooth(part(t, 8, 13)) : 1;
        return feet * (m.act() == LifeActs.SITS_DOWN ? smooth(part(t, 2, SAT)) : 1) * (1 - m.stride.going(partial));
    }

    /** Down on the ground with both feet out in front of it, square to where it was turned. It goes on looking where it was. */
    public static void sits(Body b, float by) {
        float lookX = b.lookX, lookY = b.lookY, head = b.turned[HEAD];
        calm(b, by);
        b.lookX = lookX;
        b.lookY = lookY;
        b.turned[HEAD] = head;
        b.up = Mth.lerp(by, b.up, -LIE);
        b.stub = Mth.lerp(by, b.stub, LIE);
        for (int k = 0; k < 2; k++) {
            b.stubLean[k] *= 1 - by;
            b.stubZ[k] = Mth.lerp(by, b.stubZ[k], LEGS);
            b.stubUp[k] = Mth.lerp(by, b.stubUp[k], LIE);
            b.mittOut[k] *= 1 - by;
        }
        for (int i = 0; i < 3; i++) if (by > 0.5f) b.hidden[i] = false;
        b.squash(1 - LOWER * by);
        b.lean -= BACK * by;
    }

    // ---- Pieces ----

    /** Puts one mitt out, or some of the way out. */
    private static void mitt(Body b, int which, float out, float across, float high, float on) {
        b.mittOut[which] = Math.max(b.mittOut[which], out);
        b.mittX[which] = which == 0 ? across : -across;
        b.mittY[which] = high;
        b.mittZ[which] = on;
    }

    private static void mitts(Body b, float out, float across, float high, float on) {
        mitt(b, 0, out, across, high, on);
        mitt(b, 1, out, across, high, on);
    }

    /** Square and still, by this much, whatever its walk or its idling had it doing. */
    private static void calm(Body b, float by) {
        for (float[] each : new float[][] {b.x, b.z, b.turned, b.pitched, b.rolled, b.gap}) for (int i = 0; i < 3; i++) each[i] *= 1 - by;
        b.lean *= 1 - by;
        b.turn *= 1 - by;
        b.tip *= 1 - by;
        b.pour *= 1 - by;
        b.lookX *= 1 - by;
        b.lookY *= 1 - by;
        for (int i = 0; i < 3; i++) {
            b.tall[i] = Mth.lerp(by, b.tall[i], 1);
            b.wide[i] = Mth.lerp(by, b.wide[i], 1);
            b.deep[i] = Mth.lerp(by, b.deep[i], 1);
        }
    }

    /** As big as the blocks it is made of, by this much, with nothing of its own showing but its dots. */
    private static void whole(Body b, float by) {
        for (int i = 0; i < 3; i++) {
            float k = Mth.lerp(by, 1, 16 / SIZE[i]);
            b.tall[i] *= k;
            b.wide[i] *= k;
        }
        b.stub *= 1 - by;
        if (by > 0) mitts(b, 1, 0, 0, 0);
    }

    private static float blink(float t, float at) {
        return bump(part(t, at, at + 5));
    }

    /** Lands a block at a time, from the bottom. */
    private static void land(Body b, float t, float at, float by) {
        for (int i = 0; i < 3; i++) b.squash(i, 1 - by * bump(part(t, at + i * 1.4f, at + i * 1.4f + 5)));
    }

    // ---- Waking and sleeping ----

    private static void wake(Body b, float t, boolean fromWhole) {
        calm(b, 1 - part(t, 40, 48));
        float whole = fromWhole ? 1 - out(part(t, 11, 14)) : 0;
        if (fromWhole) {
            float swell = 1 + 0.08f * part(t, 9, 11) * (1 - part(t, 11, 13));
            for (int i = 0; i < 3; i++) {
                b.tall[i] *= swell;
                b.wide[i] *= swell;
            }
        }
        whole(b, whole);
        if (whole <= 0) for (int k = 0; k < 2; k++) b.mittOut[k] = 0;
        float fall = part(t, 14, 17);
        b.up += 6 * out(part(t, 11, 14)) * (1 - fall * fall);
        b.stub = STUB * out(part(t, 14, 16));
        land(b, t, 17, 0.3f);
        // One dot, then the other.
        b.shut = 1 - 0.5f * part(t, 23, 24.5f) - 0.5f * part(t, 26, 27.5f);
        b.tip += 8 * wave(1.5f * part(t, 26, 36)) * (1 - 0.5f * part(t, 32, 36));
        float away = 1 - part(t, 45, 48);
        if (t > 36) {
            mitt(b, 0, part(t, 36, 38) * away, 3, 1.5f, 5.5f);
            mitt(b, 1, part(t, 39.5f, 41.5f) * away, 3, 1.5f, 5.5f);
        }
        b.lookY -= part(t, 36, 38) * (1 - part(t, 43, 45));
    }

    /** Always stacked, and breathing. */
    private static void sleep(Body b, float t) {
        calm(b, smooth(part(t, 13, 20)));
        b.up += 3 * bump(part(t, 8, 13));
        b.stub *= 1 - part(t, 10, 13);
        land(b, t, 13, 0.22f);
        float peek = part(t, 27, 28.5f) * (1 - part(t, 31, 33));
        b.shut = Math.max(b.shut, part(t, 20, 23) - 0.5f * peek);
        float in = 0.5f - 0.5f * Mth.cos(Math.max(0, t - LifeActs.SETTLED) / 60 * Mth.TWO_PI);
        b.tall[BELLY] *= 1 + 0.04f * in;
        b.wide[BELLY] *= 1 + 0.015f * in;
    }

    /** How far it leans on another, in degrees. */
    private static final float LEANS = 11;

    /** Two friends asleep side by side lean on each other, once both of them have settled. */
    private static void against(Body b, float t, Makeshift m) {
        if (m.against() == 0 || !(m.level().getEntity(m.against()) instanceof Makeshift by) || by.act() != LifeActs.SLEEP) return;
        float on = smooth(part(Math.min(t, by.into(t % 1)), 24, LifeActs.SETTLED));
        if (on == 0) return;
        double dx = by.getX() - m.getX(), dz = by.getZ() - m.getZ(), far = Math.max(0.01, Math.hypot(dx, dz));
        float yaw = m.yBodyRot * Mth.DEG_TO_RAD, left = (float) ((dx * Mth.cos(yaw) + dz * Mth.sin(yaw)) / far), ahead = (float) ((dz * Mth.cos(yaw) - dx * Mth.sin(yaw)) / far);
        b.tip += LEANS * left * on;
        b.edge = left > 0 ? 3 : -3;
        b.lean += LEANS * ahead * on;
    }

    private static void rouse(Body b, float t) {
        calm(b, 1 - smooth(part(t, 6, 14)));
        b.stub *= out(part(t, 6, 9));
        b.shut = Math.max(b.shut, 1 - part(t, 2, 6));
        b.squash(1 + 0.12f * bump(part(t, 6, 14)));
        mitts(b, bump(part(t, 5, 15)), 4.5f, 5, 1);
    }

    // ---- Hands ----

    /** Its mitts take the old block out of it and hold it out, the new one pops in, and it tries it: a sway, then a step, a pat of itself, or a nod. */
    private static void swap(Body b, float t, int place) {
        float away = LifeActs.SWAP_OFF, high = place == FEET ? -6 : place == BELLY ? 0 : 7;
        if (t < away) {
            // Its dots stay where they are, on nothing, while a head is changed.
            float off = smooth(part(t, 1, away - 1));
            b.offOn[place] = 11 * off;
            b.offUp[place] = 2.5f * bump(off) + (place == FEET ? 1.5f * off : 0);
            b.size[place] = 1 - 0.75f * part(t, away - 2, away);
            mitts(b, out(part(t, 0, 1.5f)), 4.2f, high + b.offUp[place], 1 + 11 * off);
            b.lookY = 0;
            return;
        }
        float s = t - away, in = out(part(s, 0, 2.5f));
        b.size[place] = in + 0.25f * bump(part(s, 1.5f, 5));
        mitts(b, 1 - part(s, 2, 5), 4.5f, high, 1 + 6 * (1 - in));
        b.up += 2.5f * bump(part(s, 0, 4));
        b.squash(1 - 0.12f * bump(part(s, 4, 7)));
        b.tip += 7 * wave(part(s, 4, 10)) * (1 - part(s, 9, 10));
        float tries = bump(part(s, 7, 13));
        if (place == FEET) {
            b.stubUp[0] += 1.8f * bump(part(s, 7, 10));
            b.stubUp[1] += 1.8f * bump(part(s, 10, 13));
        } else if (place == BELLY) {
            float pats = part(s, 5, 7) * (1 - part(s, 12, 13));
            if (s > 5) mitts(b, pats, 1.8f, 0, 3.6f + 1.4f * Math.abs(wave(t / 5)));
        } else {
            b.pitched[HEAD] -= 14 * tries;
            b.squash(HEAD, 1 + 0.12f * tries);
        }
    }

    /** Up on its toes with both mitts high, as someone small asks to be lifted. */
    private static void ask(Body b, float t) {
        float on = out(part(t, 0, 5));
        mitts(b, on, 3.8f, 9.5f + 0.8f * wave(t / 14), 3.2f);
        b.up += on * Math.max(0, 0.8f * wave(t / 14));
        b.pitched[HEAD] -= 10 * on;
        b.lookX *= 1 - on;
        b.lookY = Mth.lerp(on, b.lookY, 1);
        b.shut = Math.max(b.shut, 0);
    }

    /** A yawn, a breath, and a hop that gets smaller as it goes. */
    private static void goIn(Body b, float t) {
        float yawn = bump(part(t, 0, 8));
        b.pitched[HEAD] -= 14 * yawn;
        b.gap[HEAD] += 1.2f * yawn;
        mitts(b, yawn, 4.2f, 5, 2);
        b.shut = Math.max(b.shut, part(t, 5, 8));
        b.tall[BELLY] *= 1 + 0.08f * bump(part(t, 8, 13));
        b.squash(1 - 0.25f * bump(part(t, 12, 15)));
        float hop = part(t, 14, 20), small = 1 - 0.92f * hop * hop;
        b.up += 14 * Mth.sin(hop * Mth.PI * 0.6f);
        b.forward += 10 * hop;
        for (int i = 0; i < 3; i++) {
            b.tall[i] *= small;
            b.wide[i] *= small;
        }
        b.stub *= small;
    }

    // ---- Not enough of it ----

    /** One block, which can only rock. */
    private static void wriggle(Body b, float t) {
        float s = t % 56, on = bump(part(s, 6, 30));
        b.stub = 0;
        b.rolled[HEAD] += 11 * wave(s / 8) * on;
        b.turned[HEAD] += 8 * wave(s / 11) * on;
        b.up += 1.2f * Math.abs(wave(s / 8)) * on;
        b.shut = Math.max(b.shut, blink(s, 36) + blink(s, 43));
    }

    /** Two blocks: up, a wobble, and down on its face. */
    private static void flop(Body b, float t) {
        float s = t % 80, rise = out(part(s, 4, 14)), down = part(s, 26, 32), back = smooth(part(s, 60, 72));
        b.stub = STUB * rise * (1 - back);
        b.tip += 7 * wave(part(s, 12, 26) * 1.5f);
        b.lean += 84 * (down * down * (1 - back)) - 8 * bump(part(s, 32, 36));
        b.up += 2.5f * bump(part(s, 60, 72));
        b.squash(1 - 0.15f * bump(part(s, 31, 36)));
        b.shut = Math.max(b.shut, bump(part(s, 30, 40)));
    }

    /** Flat on its face, a moment to think about it, and up. */
    private static void trip(Body b, float t) {
        float down = part(t, 0, 6), up = smooth(part(t, 18, 27));
        b.lean += 84 * down * down * (1 - up) - 7 * bump(part(t, 6, 10));
        b.squash(1 - 0.15f * bump(part(t, 5, 10)));
        mitts(b, part(t, 1, 4) * (1 - part(t, 24, 29)), 5, 4, 2.5f);
        b.shut = Math.max(b.shut, bump(part(t, 5, 12)));
        b.up += 1.5f * bump(part(t, 20, 27));
    }

    /** A stone belly: in three on the ground, each dropping in front of the last, and back up one at a time. */
    private static void fallApart(Body b, float t) {
        float y = b.up + b.stub;
        b.apart = true;
        for (int i = 0; i < 3; i++) {
            float out = smooth(part(t, i, 5 + i)), in = smooth(part(t, 17 + i * 3, 23 + i * 3)), off = out * (1 - in);
            float over = 3 * bump(part(t, 17 + i * 3, 23 + i * 3));
            b.bottom[i] = Mth.lerp(i == 0 ? 0 : off, y, 0) + over * (i == 0 ? 0 : 1);
            b.z[i] += i * 8 * off;
            b.turned[i] += (i == 1 ? 25 : -18) * off;
            y += SIZE[i] * b.tall[i];
        }
        b.shut = Math.max(b.shut, bump(part(t, 5, 13)));
    }
}
