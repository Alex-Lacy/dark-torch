package darktorch.garden.dim.client;

import static darktorch.garden.dim.client.DimPose.L;
import static darktorch.garden.dim.client.DimPose.R;
import static darktorch.garden.dim.client.DimPose.during;
import static darktorch.garden.dim.client.DimPose.keys;
import static darktorch.garden.dim.client.DimPose.ring;
import static darktorch.garden.dim.client.DimPose.wave;

import darktorch.garden.dim.Dim;
import net.minecraft.util.Mth;

/**
 * How a raised Dim and those round it hold themselves (the Dark Room spec, section 17): which way its bond turns it, what it asks for, growing up, passing its flame on,
 * the School, the Watch, and the start and end of a Run. As in {@link DimPose}, which this fills in. First draft art; needs Astra review.
 */
final class DimRaised {
    private DimRaised() {}

    /** When in the change the old shape is all there is to see, when it gives way to the new one, and when the new flame catches. */
    static final float DARK = 14, TURNS = 60, CATCHES = 72, GROWN = 100;
    /** How long one round of an ask is, and how much of that the chalk is up. */
    static final float ASK = 120;
    private static final float DRAWS = 56, SHOWS = 94;

    private static void paws(DimPose p, float k, float raised, float forward, float longer) {
        for (int i = 0; i < 2; i++) {
            p.raise[i] = Mth.lerp(k, p.raise[i], raised);
            p.reach[i] = Mth.lerp(k, p.reach[i], forward);
            p.longer[i] = Mth.lerp(k, p.longer[i], longer);
        }
    }

    // ---- Which way it is turned (17.5) ----

    /** Near: it leans to the glass with its paws open to whoever is there. Apart: it sits side on with its paws tucked in, and looks back over its shoulder now and then. */
    static void bonds(DimPose p, DimPose.Of o, float t) {
        float near = Math.max(0, o.bond) / 7f, apart = Math.max(0, -o.bond) / 7f;
        if (o.bearing == 1) near = Math.max(near, 0.6f);
        if (o.bearing == 2) apart = Math.max(apart, 0.6f);
        if (near > apart) {
            float k = 0.25f + 0.75f * near, come = 0.5f + 0.5f * wave(t, 97);
            p.out += 0.16f * k;
            p.touch = Math.max(p.touch, 0.62f * k);
            p.bow += 9 * k + 2 * k * come;
            p.roll *= 1 - 0.6f * k;
            paws(p, k, 0.66f + 0.05f * wave(t, 41), 0.45f, 1.4f);
            p.eyeX = Mth.lerp(k, p.eyeX, o.lookX);
            p.eyeY = Mth.lerp(k, p.eyeY, o.lookY);
            p.headRoll += 5 * k * wave(t, 130);
        } else if (apart > 0) {
            // Always the same way for one Dim, and round to the glass again for a glance.
            float way = DimPose.chance(o.id, 77) < 0.5f ? -1 : 1, k = 0.25f + 0.75f * apart, every = 128, c = t % every, glance = during(c, 84, 118, 7);
            p.turn = Mth.lerp(k, p.turn, way * 62) - way * 30 * k * glance;
            p.headRoll -= way * 7 * k * glance;
            p.headSide -= way * 0.03f * k * glance;
            p.out -= 0.05f * k;
            p.high *= 1 - 0.07f * k;
            paws(p, k, -0.12f, 0.1f, 0.8f);
            p.eyeX = Mth.lerp(k, p.eyeX, Mth.lerp(glance, way * 0.9f, -way * 1.1f));
            p.eyeY = Mth.lerp(k * (1 - glance), p.eyeY, 0.15f);
        }
    }

    /** One that has passed its flame on sits, low and broad, and is in no hurry about anything. */
    static void sits(DimPose p, DimPose.Of o) {
        p.high *= 0.87f + 0.015f * wave(o.now, 92);
        p.wide *= 1.05f;
        p.wick *= 0.4f;
        p.roll *= 0.4f;
        if (o.act == Dim.IDLE) paws(p, 0.8f, -0.06f, 0.15f, 0.9f);
    }

    // ---- What it asks for (17.5) ----

    static void asks(DimPose p, DimPose.Of o, float all) {
        float t = all % ASK;
        p.icon = o.arg;
        p.iconDrawn = Mth.clamp((t - 6) / 18, 0, 1);
        p.iconLit = during(t, 6, o.arg == 3 ? ASK - 4 : DRAWS - 1, 4);
        // To pass its flame on, everything is about the empty cell beside it.
        if (o.arg == 3) {
            int way = o.spot < 0 ? -1 : 1;
            float lean = during(t, 12, 82, 9), ask = during(t, 76, 100, 5);
            p.iconX = 32 * way;
            p.roll += way * 21 * lean;
            p.side += way * 0.07f * lean;
            p.headRoll += way * 13 * lean;
            p.wick += way * (30 + 5 * wave(t, 13)) * lean;
            p.wickHigh += 0.35f * lean;
            p.raise[way > 0 ? R : L] += 0.42f * lean;
            p.longer[way > 0 ? R : L] += 0.9f * lean;
            // The other paw shelters its flame.
            p.raise[way > 0 ? L : R] += 0.75f * lean;
            p.eyeX = Mth.lerp(during(t, 4, 76, 6), p.eyeX, way * 1.1f);
            p.eyeX = Mth.lerp(ask, p.eyeX, o.lookX);
            p.eyeY = Mth.lerp(ask, p.eyeY, o.lookY);
            p.eyeWide += 0.25f * ask;
            return;
        }
        // It ducks under the drawing and looks up at it, then does what that is for, and then asks with its eyes.
        float duck = during(t, 0, DRAWS + 4, 6), m = t - DRAWS, on = during(t, DRAWS, SHOWS, 4), ask = during(t, SHOWS, ASK, 5);
        p.iconY = 24.5f;
        p.high = Mth.lerp(duck, p.high, 0.56f + 0.02f * wave(t, 12));
        p.size = Mth.lerp(duck, p.size, 0.86f);
        p.eyeY = Mth.lerp(duck, p.eyeY, -1);
        p.eyeX = Mth.lerp(duck, p.eyeX, 0.3f * wave(t, 24));
        p.raise[R] += duck * (0.5f + 0.12f * wave(t, 6));
        p.longer[R] += 0.3f * duck;
        p.eyeX = Mth.lerp(ask, p.eyeX, o.lookX);
        p.eyeY = Mth.lerp(ask, p.eyeY, o.lookY);
        p.eyeWide += 0.3f * ask;
        p.headRoll += 12 * ask;
        p.wickHigh += 0.25f * ask;
        paws(p, ask, 0.42f, 0.5f, 1.3f);
        if (on <= 0) return;
        switch (o.arg) {
            case 0 -> {
                // On your marks: it runs on the spot, and takes a hurdle.
                float leap = Mth.sin(Mth.PI * Mth.clamp((m - 20) / 12, 0, 1)), step = wave(m, 5);
                p.turn += 34 * on;
                p.roll += 15 * on + 10 * leap;
                p.up += 0.06f * on * Math.abs(step) + 0.24f * leap;
                p.high *= 1 - 0.1f * on * Math.abs(step) + 0.05f * leap;
                p.raise[L] += on * (0.35f + 0.35f * step);
                p.raise[R] += on * (0.35f - 0.35f * step);
                p.eyeX = Mth.lerp(on, p.eyeX, 1.1f);
                p.wick -= 34 * on;
                p.flies = Math.max(p.flies, on);
            }
            case 1 -> {
                // Small, and hanging by its paws from the handle, it swings as you walk.
                p.size = Mth.lerp(on, p.size, 0.66f);
                p.up += 0.2f * on;
                p.pivot = 0.55f * on;
                p.roll += 16 * on * wave(m, 19);
                paws(p, on, 1, 0, 1.6f);
                p.wick -= 20 * on * wave(m - 4, 19);
                p.happy = on;
            }
            case 2 -> {
                // Sets something down before it, shuffles back, and lights up.
                float set = during(m, 0, 13, 3), flare = during(m, 16, 36, 4);
                p.bow += 22 * set;
                paws(p, set, 0.1f, 0.9f, 1.3f);
                p.eyeY = Mth.lerp(set, p.eyeY, 0.9f);
                p.out -= 0.1f * flare;
                p.light += 0.9f * p.flash * flare;
                p.belly += 0.14f * flare;
                p.high *= 1 + 0.08f * flare;
                paws(p, flare, 0.95f, 0, 1.3f);
                p.mouth = 0.6f * flare;
            }
            case 4 -> {
                // Knocks on something low, once for each note, and bobs to it.
                float beat = Math.max(0, wave(m, 9.5f));
                p.raise[R] += on * (0.55f - 0.6f * beat);
                p.reach[R] = 0.6f * on;
                p.longer[R] += 0.4f * on;
                p.bow += 12 * on * beat;
                p.headRoll += 11 * on * wave(m, 19);
                p.up += 0.07f * on * Math.max(0, -wave(m, 9.5f));
                p.eyeY = Mth.lerp(on, p.eyeY, 0.6f);
                p.mouth = 0.5f * on * beat;
            }
            default -> {
                // Opens a book, runs its eyes along the lines, and turns a page.
                float along = (m / 9) % 1, turn = during(m, 18, 26, 3);
                paws(p, on, 0.12f, 0.75f, 1.25f);
                p.raise[R] += 0.45f * turn;
                p.bow += 11 * on;
                p.eyeX = Mth.lerp(on, p.eyeX, -0.9f + 1.8f * along);
                p.eyeY = Mth.lerp(on, p.eyeY, 0.75f);
                p.headRoll += on * (-3 + 6 * along);
                p.wick += 9 * turn;
            }
        }
    }

    /**
     * The palm (17.5). It sees the hand, and is still. Then its paw goes up to it, and its brow after, and it stays there and burns a little brighter. It takes its paw down slowly, and
     * turns to the others; and what it leaves on the glass goes out by itself.
     */
    static void palm(DimPose p, DimPose.Of o, float t) {
        float sees = during(t, 0, 44, 4), up = keys(t, 6, 0, 13, 1, 40, 1, 50, 0), brow = keys(t, 15, 0, 22, 1, 36, 1, 43, 0), gone = keys(t, 46, 0, 56, 1), way = Math.abs(o.spot) > 0.3f ? Math.signum(o.spot) : 1;
        p.roll *= 1 - sees;
        p.headRoll *= 1 - sees;
        p.wick *= 1 - 0.7f * sees;
        p.touch = Math.max(p.touch, 0.55f * up + 0.4f * brow);
        p.out += 0.1f * sees;
        p.eyeWide += 0.3f * during(t, 1, 12, 3);
        // Its eyes are on the hand, and then on whose it is.
        p.eyeX = Mth.lerp(sees, p.eyeX, Mth.lerp(during(t, 20, 42, 5), 0.75f, o.lookX));
        p.eyeY = Mth.lerp(sees, p.eyeY, Mth.lerp(during(t, 20, 42, 5), -0.1f, o.lookY));
        p.side -= 0.07f * up;
        p.raise[R] = Mth.lerp(up, p.raise[R], 0.93f);
        p.reach[R] = Mth.lerp(up, p.reach[R], 0.25f);
        p.longer[R] = Mth.lerp(up, p.longer[R], 1.75f);
        p.raise[L] = Mth.lerp(up, p.raise[L], -0.06f);
        p.bow += 12 * brow;
        p.headRoll += 8 * brow;
        p.headSide += 0.02f * brow;
        p.high *= 1 + 0.03f * up - 0.035f * brow;
        p.light += p.flash * (0.35f * up + 0.3f * brow);
        p.wickHigh += 0.25f * brow;
        p.print = keys(t, 12, 0, 15, 1, 40, 1, 78, 0);
        p.turn += way * 42 * gone * during(t, 40, 90, 8);
        p.eyeX = Mth.lerp(gone * during(t, 40, 90, 8), p.eyeX, way * 1.1f);
        p.up += 0.06f * Mth.sin(Mth.PI * Mth.clamp((t - 56) / 8, 0, 1));
    }

    // ---- Growing up, and passing its flame on (17.3 and 17.4) ----

    /** Whether the new body is the one to show, so far through the change. Between the two the shape itself can't settle, for whoever doesn't mind that. */
    static boolean turned(float t, float flash) {
        if (t < 46) return false;
        if (t >= TURNS + 4) return true;
        return flash > 0.5f ? (int) (t < 54 ? t / 4 : t / 2) % 2 == 1 : t >= TURNS;
    }

    static void grows(DimPose p, DimPose.Of o, float t) {
        float dark = keys(t, 0, 0, DARK, 1, CATCHES, 1, CATCHES + 7, 0), shake = during(t, 30, TURNS + 2, 14), born = t - CATCHES;
        p.still = true;
        p.shade = dark;
        p.gutter = t < CATCHES ? keys(t, 0, 1, 9, 0.25f, 12, 0) : keys(born, 0, 0, 3, 1.5f, 9, 1);
        p.light = t < CATCHES ? Mth.lerp(dark, 1, 0) : 1 + 0.9f * p.flash * during(born, 0, 18, 4);
        p.behind = during(t, 8, CATCHES + 6, 7);
        // It draws itself in, trembles, goes flat, and stands up as somebody else.
        p.side += 0.018f * shake * wave(t, 2.3f);
        p.high *= keys(t, 0, 1, 12, 0.93f, 30, 0.9f, 44, 1.04f, 52, 0.86f, 58, 0.62f, 64, 1.16f, 69, 0.96f, 73, 1.05f, 80, 1);
        p.wide *= keys(t, 0, 1, 44, 0.94f, 58, 1.12f, 64, 0.92f, 70, 1);
        p.roll *= 1 - during(t, 4, 80, 6);
        p.wick *= 1 - during(t, 4, CATCHES, 6);
        paws(p, during(t, 4, CATCHES + 2, 5), -0.1f, 0, 0.9f);
        p.lid = Math.min(p.lid, 1 - during(t, 4, CATCHES + 5, 4));
        if (born > 0) {
            // And looks itself over: one side, the other, and up at what is burning there.
            float joy = during(born, 1, 34, 3);
            p.wickHigh += 0.7f * ring(born, 14, 24);
            p.up += 0.2f * Mth.sin(Mth.PI * Mth.clamp((born - 1) / 8, 0, 1)) + 0.1f * Mth.sin(Mth.PI * Mth.clamp((born - 10) / 7, 0, 1));
            paws(p, joy, 0.85f, 0, 1.3f);
            p.turn += 30 * during(born, 8, 28, 5) * wave(born - 8, 20);
            p.eyeWide += 0.3f * joy;
            p.eyeY = Mth.lerp(during(born, 2, 11, 3), p.eyeY, -1);
            p.mouth = 0.7f * during(born, 3, 24, 3);
        }
    }

    /** Leans over from the hip and holds the tip of its wick to the candle beside it until that has caught, then draws back to see. */
    static void lights(DimPose p, DimPose.Of o, float t) {
        int way = o.arg < 0 ? -1 : 1;
        float lean = keys(t, 0, 0, 5, -0.2f, 15, 1, 27, 1, 40, 0.25f, 80, 0), touch = during(t, 13, 28, 3);
        p.roll = p.roll * (1 - touch) + way * 36 * lean;
        p.side += way * 0.13f * lean;
        p.headRoll += way * 26 * lean;
        p.wick = p.wick * (1 - touch) + way * 44 * lean;
        p.wickHigh += 0.45f * lean;
        p.raise[way > 0 ? R : L] += 0.2f * lean;
        p.raise[way > 0 ? L : R] += 0.7f * lean;
        p.longer[way > 0 ? L : R] += 0.3f * lean;
        p.eyeX = Mth.lerp(during(t, 1, 70, 5), p.eyeX, way * 1.1f);
        p.eyeY = Mth.lerp(during(t, 8, 60, 5), p.eyeY, 0.7f);
        // The candle is somebody itself from tick 30.
        p.lights = t > 17 && t < 31 ? Mth.clamp((t - 17) / 6, 0, 1) : 0;
        p.eyeWide += 0.3f * during(t, 20, 60, 4);
        p.gutter = 1 + 0.2f * p.flash * touch;
    }

    static final float WAKES = 7, STANDS = 19;

    /** The candle's flame is up; it opens two eyes; it stretches into somebody small with a straight wick; and the wick, which it looks up at, bends. */
    static void kindles(DimPose p, DimPose.Of o, float t) {
        p.still = true;
        if (t < STANDS) {
            p.candle = keys(t, 0, 0.86f, 4, 1, 14, 1, 17, 1.12f, STANDS, 0.9f);
            p.lid = during(t, WAKES, 40, 2.5f) * (1 - during(t, 11.5f, 13.5f, 0.8f));
            p.eyeWide = 1;
            p.side += 0.02f * during(t, 12, 20, 3) * wave(t, 2.4f);
            p.roll = 0;
            p.up = 0;
            p.bow = 0;
            return;
        }
        float s = t - STANDS;
        p.size = keys(s, 0, 0.42f, 5, 0.86f, 8, 0.74f, 31, 0.8f, 40, 1);
        p.high *= keys(s, 0, 1.25f, 4, 0.72f, 7, 1.12f, 11, 0.96f, 14, 1);
        p.bend = keys(s, 9, 0, 17, 1.35f, 21, 0.8f, 25, 1);
        p.wickHigh *= 1 + 0.35f * during(s, 0, 14, 4);
        p.light += 0.5f * p.flash * during(s, 0, 12, 4);
        p.eyeY = Mth.lerp(during(s, 5, 24, 3), p.eyeY, -1);
        p.eyeX = Mth.lerp(during(s, 5, 24, 3), p.eyeX, 0.5f * Math.min(1, p.bend));
        p.eyeWide += 0.3f * during(s, 2, 26, 3);
        p.headRoll += 7 * during(s, 11, 24, 4);
        paws(p, during(s, 14, 30, 4), 0.7f, 0, 1.2f);
        p.up += 0.12f * Mth.sin(Mth.PI * Mth.clamp((s - 23) / 7, 0, 1));
    }

    // ---- The School and the Watch (17.2) ----

    static void teaches(DimPose p, DimPose.Of o, float t) {
        // One paw behind it; the other draws in the air what it is telling, and stops at the end of each part to see whether that was understood.
        float way = o.spot < 0 ? -1 : 1, k = during(t, 0, 400, 6), c = t % 34, tells = during(c, 0, 22, 4), sees = during(c, 21, 34, 4);
        int paw = way > 0 ? R : L;
        p.high = Mth.lerp(k, p.high, 1.03f);
        p.turn += way * 17 * k;
        p.raise[paw] += k * (0.72f * tells + 0.4f * sees + 0.13f * tells * wave(c, 7));
        p.longer[paw] += k * (0.7f + 0.2f * tells * wave(c + 2, 5));
        p.raise[1 - paw] = Mth.lerp(k, p.raise[1 - paw], -0.1f);
        p.mouth = k * tells * (0.35f + 0.35f * Math.max(0, wave(c, 5.5f)));
        p.headRoll += way * k * (6 * sees - 5 * tells * wave(c, 17));
        p.bow += 6 * k * sees;
        p.eyeWide += 0.2f * k * sees;
        p.icon = LESSON;
        // What it draws is small, and up between the two of them; each part of the lesson is drawn afresh.
        p.iconX = 16 * way;
        p.iconDrawn = Mth.clamp(c / 18, 0, 1);
        p.iconLit = k * during(c, 0, 33, 3);
        p.roll -= way * 5 * k;
    }

    static final int LESSON = 6;

    static void learns(DimPose p, DimPose.Of o, float t) {
        // Upright, paws in its lap, all eyes; it nods; and once it tries it in small.
        float k = during(t, 0, 400, 6), c = t % 34, nod = during(c, 20, 32, 3), tries = during(c, 6, 17, 4);
        p.high *= 1 + 0.06f * k;
        p.eyeWide += 0.28f * k;
        p.roll *= 1 - k;
        paws(p, k, -0.04f, 0.2f, 0.9f);
        p.bow += 9 * k * nod * Math.max(0, wave(c - 20, 6));
        p.headUp -= 0.02f * k * nod * Math.max(0, wave(c - 20, 6));
        p.raise[R] += 0.35f * k * tries + 0.1f * k * tries * wave(c, 6);
        p.wickHigh += 0.2f * k;
    }

    /** It has seen something out there. One paw goes straight at it, the other to its own mouth, and all of it leans the same way. */
    static void points(DimPose p, DimPose.Of o, float t) {
        float k = keys(t, 0, 0, 4, 1.15f, 7, 1, 54, 1, 62, 0), jab = Math.max(0, ring((t - 5) % 18, 9, 16)), way = Math.abs(o.lookX) < 0.12f ? 0 : Math.signum(o.lookX);
        int paw = way < 0 ? L : R;
        p.touch = Math.max(p.touch, 0.6f * k);
        p.eyeWide += 0.42f * k;
        p.high *= 1 + 0.1f * during(t, 1, 8, 2) - 0.04f * k;
        p.up += 0.13f * Mth.sin(Mth.PI * Mth.clamp((t - 1) / 7, 0, 1));
        p.turn += way * 20 * k;
        p.roll += way * (13 + 5 * jab) * k;
        p.raise[paw] = Mth.lerp(Math.min(1, k), p.raise[paw], way == 0 ? 0.66f : 0.83f - 0.07f * jab);
        p.reach[paw] = (way == 0 ? 0.8f : 0.25f) * k;
        p.longer[paw] = 1 + (1.1f + 0.35f * jab) * k;
        p.raise[1 - paw] = Mth.lerp(k, p.raise[1 - paw], -0.24f);
        p.mouth = 0.7f * during(t, 2, 26, 3);
        p.wick -= way * 26 * k;
        p.wickHigh += 0.35f * k;
        p.side += 0.012f * k * wave(t, 2.6f);
    }

    /** Two elders who could make something together play it for the young one, and between them on the wall is its shadow. */
    static void acts(DimPose p, DimPose.Of o, float t) {
        float way = o.spot < 0 ? -1 : 1, k = during(t, 0, 118, 8), m = t - 16, on = during(t, 14, 108, 6);
        int paw = way > 0 ? R : L;
        p.high = Mth.lerp(k, p.high, 1);
        p.turn += way * 20 * k;
        p.eyeX = Mth.lerp(k, p.eyeX, way);
        // A paw each toward the middle.
        p.raise[paw] += 0.45f * k;
        p.longer[paw] += 0.9f * k;
        p.cast = on;
        switch (o.arg) {
            case Dim.FLICKER -> {
                // Here, and there, and here.
                float at = Math.floorMod((int) (m / 9), 2) == 0 ? -1 : 1;
                p.side += 0.11f * on * at;
                p.roll += 9 * on * at;
                p.high *= 1 - 0.1f * on * during(m % 9, 0, 3, 1);
            }
            case Dim.GEYSER -> {
                // Down, down, and up with everything it has.
                float c = m % 31, go = Mth.sin(Mth.PI * Mth.clamp((c - 17) / 11, 0, 1));
                p.high *= 1 + on * (keys(c, 0, 0, 14, -0.36f, 17, -0.4f, 20, 0.14f, 31, 0));
                p.up += 0.28f * on * go;
                paws(p, on * go, 1, 0, 1.4f);
                p.belly += 0.12f * on * during(c, 6, 18, 5);
            }
            case Dim.LIGHTHOUSE -> {
                // Tall and still, and round and round.
                p.turn += 58 * on * wave(m, 52);
                p.high *= 1 + 0.06f * on;
                p.light += 0.7f * p.flash * on * Math.max(0, Mth.cos(m * Mth.TWO_PI / 52));
                p.raise[1 - paw] += 0.4f * on;
            }
            default -> {
                // Goes dark in the middle, and spreads all it has to every side.
                float c = during(m % 62, 6, 56, 14);
                p.light *= 1 - 0.8f * on * c;
                paws(p, on * c, 0.62f + 0.05f * wave(m, 9), 0, 1.9f);
                p.wickHigh += 0.5f * on * c;
                p.high *= 1 - 0.05f * on * c;
            }
        }
    }

    // ---- Before and after a Run (17.2) ----

    static void ready(DimPose p, DimPose.Of o, float t) {
        float k = keys(t, 0, 0, 8, 1), way = o.way == 0 ? 1 : o.way;
        switch (o.caller) {
            case Dim.HOPPER -> {
                // Can't stand still.
                float c = t % 12;
                p.high *= keys(c, 0, 0.72f, 4, 1.12f, 8, 0.95f, 12, 0.72f);
                p.up += 0.2f * k * Mth.sin(Mth.PI * Mth.clamp((c - 2) / 8, 0, 1));
                p.eyeX = way;
                p.wick += 18 * wave(c, 12);
            }
            case Dim.BRIGHT_ONE -> {
                // Shows itself off: a turn to each side, brightest to the front.
                p.turn += 34 * k * wave(t, 44);
                p.light += 0.35f * p.flash * k * Math.max(0, Mth.cos(t * Mth.TWO_PI / 22));
                p.high *= 1.05f;
                paws(p, k, 0.55f, 0, 1.2f);
                p.lid = Math.min(p.lid, 0.75f);
            }
            case Dim.SHY_ONE -> {
                // Down inside its pot, and one look out.
                float peek = during(t % 58, 18, 40, 4);
                p.shy = Mth.lerp(peek, 1, 0.05f);
                p.high *= 0.8f + 0.12f * peek;
                p.side += 0.012f * wave(t, 2.6f) * (1 - peek);
                p.eyeX = Mth.lerp(peek, 0, 1.1f * wave(t, 30));
            }
            case Dim.SPONGE -> {
                // Wrings itself out from side to side.
                p.roll += 15 * k * wave(t, 26);
                p.headRoll -= 20 * k * wave(t, 26);
                p.grown += 0.5f * k * wave(t, 13);
                paws(p, k, 0.2f, 0.2f, 1);
                p.mouth = 0.35f;
            }
            case Dim.PAIR -> {
                // Waves to its other half.
                float to = o.id % 2 == 0 ? 1 : -1;
                int paw = to > 0 ? R : L;
                p.raise[paw] += k * (0.92f + 0.18f * wave(t, 8));
                p.longer[paw] += 0.5f * k;
                p.roll -= to * 6 * k;
                p.up += 0.07f * Math.max(0, wave(t, 13));
                p.eyeX = Mth.lerp(k, p.eyeX, to);
            }
            case Dim.UNLIT -> {
                // Nothing moves but the smoke.
                p.high = 1.02f;
                p.roll = p.headRoll = 0;
                p.lid = Math.min(p.lid, 0.55f);
                p.eyeX = Mth.lerp(during(t, 14, 60, 4), 0, -1);
                paws(p, 1, -0.1f, 0, 1);
            }
            default -> {
                // Yours looks the other over, stretches to one side and to the other, and sets itself.
                float looks = during(t, 2, 16, 4), a = during(t, 15, 28, 4), b = during(t, 27, 40, 4), set = keys(t, 40, 0, 47, 1);
                p.eyeX = Mth.lerp(looks, p.eyeX, 1.1f);
                p.headRoll += 8 * looks;
                p.roll += 20 * (a - b);
                p.raise[L] += 0.95f * a;
                p.raise[R] += 0.95f * b;
                p.longer[L] += 0.5f * a;
                p.longer[R] += 0.5f * b;
                p.high *= 1 - 0.2f * set + 0.03f * set * wave(t, 6);
                p.turn += way * 24 * set;
                p.eyeX = Mth.lerp(set, p.eyeX, way);
                p.bow += 5 * set;
            }
        }
    }

    static void ends(DimPose p, DimPose.Of o, float t) {
        if (o.arg == 1) {
            // Won: round and round in the air, and both paws up.
            float hop = t % 15, joy = during(t, 2, 66, 5);
            p.up += 0.27f * joy * Mth.sin(Mth.PI * Mth.clamp(hop / 10, 0, 1));
            p.high *= 1 + joy * keys(hop, 0, -0.24f, 3, 0.12f, 9, 0, 11, -0.26f, 15, -0.2f);
            p.turn += 360 * keys(t, 3, 0, 14, 1) + 16 * joy * wave(t, 30);
            paws(p, joy, 0.98f, 0, 1.4f);
            p.raise[L] += 0.1f * joy * wave(t, 5);
            p.raise[R] -= 0.1f * joy * wave(t, 5);
            p.happy = during(t, 14, 62, 2);
            p.mouth = 0.8f * joy;
            p.light += 0.5f * p.flash * joy;
            p.wickHigh += 0.4f * joy;
            return;
        }
        if (o.caller >= 0) {
            // A guest who has lost knows how to do it: a deep bow, and a nod to whoever beat it.
            float k = during(t, 6, 44, 9);
            p.bow += 38 * k;
            p.high *= 1 - 0.13f * k;
            p.raise[R] += 0.55f * k;
            p.lid = Math.min(p.lid, 1 - k);
            p.shy = 0;
            p.headUp -= 0.02f * during(t, 48, 58, 4);
            return;
        }
        // Puffed out; then never mind.
        float puff = during(t, 0, 24, 4), shrug = during(t, 24, 50, 5);
        p.high *= 1 - 0.13f * puff + 0.07f * puff * wave(t, 6);
        p.tongue = 0.55f * puff;
        p.roll += 6 * puff;
        paws(p, shrug, 0.62f, 0.1f, 1.1f);
        p.headUp -= 0.05f * shrug;
        p.headRoll += 11 * shrug;
        p.eyeY -= 0.7f * shrug;
    }

    /** How a caller's one weakness shows in how it runs, over what {@link DimPose} makes of the crossing itself. */
    static void crosses(DimPose p, DimPose.Of o, float f) {
        int what = o.arg & 15;
        p.flies = 1;
        switch (o.caller) {
            case Dim.HOPPER -> {
                if (what == 4 && f > 0.2f && f < 0.8f) {
                    // One sip, one hop, one sip.
                    p.up += 0.15f * Math.abs(wave(o.now, 9));
                    p.eyeX = o.way;
                    p.mouth *= 0.4f;
                }
            }
            case Dim.BRIGHT_ONE -> {
                if (what == 3) {
                    // Water over its lamp: it splutters across in the dark.
                    p.gutter = 0.12f;
                    p.light *= 0.45f;
                    p.lid = Math.min(p.lid, 0.4f);
                    p.mouth = 0.5f;
                }
            }
            case Dim.SHY_ONE -> {
                // The open is what it can't bear: from stop to stop, under its pot.
                p.shy = what == 0 ? 1 : 0.25f;
                if (what == 0) {
                    p.high *= 0.78f;
                    p.side += 0.014f * wave(o.now, 2.6f);
                }
            }
            case Dim.SPONGE -> {
                p.wide *= 1.06f;
                p.high *= 0.95f;
                if (what == 1 || what == 2) p.up *= 0.72f;
            }
            case Dim.UNLIT -> {
                p.lid = Math.min(p.lid, 0.55f);
                if (what == 4) {
                    // Hides its face from the light, and drinks with its back to it.
                    float k = during(f, 0.2f, 0.8f, 0.08f);
                    p.hide[o.way > 0 ? R : L] = k;
                    p.turn -= o.way * 60 * k;
                }
            }
            default -> { }
        }
    }
}
