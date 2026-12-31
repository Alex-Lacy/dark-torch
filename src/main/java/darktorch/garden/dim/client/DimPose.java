package darktorch.garden.dim.client;

import darktorch.garden.dim.Dim;
import darktorch.garden.dim.Kind;
import net.minecraft.util.Mth;

/**
 * How a Dim holds itself at one moment (the Dark Room spec, sections 2, 5.1, 7, 8.2 and 9): every movement it has, written as numbers
 * over time. Lengths are in blocks, angles in degrees and times in ticks. Right means the viewer's right as they look in at the glass.
 */
final class DimPose {
    static final int L = 0, R = 1;
    /** One turn of a want's acting: eyes, lean, two pats, the mime, a look at the player, back, and a rest. */
    static final float MIME = 136;
    private static final float PAT = 14, OWN = 30, OWN_ENDS = 74, ASK = 78, ASK_ENDS = 94;

    /** Height against its usual one; the width answers it. */
    float high = 1, wide = 1, deep = 1;
    float side, up, out;
    /** Pressed on the glass: 1 puts the front of its belly right on it. pivot: how high in the body it turns when it bows. */
    float touch, pivot;
    /** Its lean to the right, its bow toward the glass, and its turn to the right. */
    float roll, bow, turn;
    /** Added to its stage, so that a body can swell or stretch for a moment. */
    float grown;
    float eyeX, eyeY, lid = 1, eyeWide = 1, eyeRoll;
    float headUp, headSide, headRoll;
    float wick, wickHigh = 1;
    /** For each paw: how far it is raised from resting on the belly (1 is straight up), how far it reaches forward (1 is level), and how much longer it is. */
    final float[] raise = new float[2], reach = new float[2], longer = {1, 1};
    float belly = 1, light = 1, tongue, mouth, bubbles, snow, smoke, balance;
    final float[] bit = new float[5], bitHigh = {1, 1, 1, 1, 1}, bitLight = {1, 1, 1, 1, 1};
    /** Hangs from the ceiling: 0 to 1. */
    float hung;
    boolean still;

    /** What it is posing from. */
    static final class Of {
        Kind kind = Kind.STUB;
        int id, act, arg;
        float now, into, hop = -1, hopLength = 9, hopSide;
        boolean asleep, outline, looksAtPlayer, looksAtSpot;
        float lookX, lookY, spot;
    }

    // ---- Time ----

    /** Goes through pairs of time and value, easing between them. */
    static float keys(float t, float... k) {
        if (t <= k[0]) return k[1];
        for (int i = 2; i < k.length; i += 2)
            if (t < k[i]) {
                float f = (t - k[i - 2]) / (k[i] - k[i - 2]);
                return Mth.lerp(f * f * (3 - 2 * f), k[i - 1], k[i + 1]);
            }
        return k[k.length - 1];
    }

    static float wave(float t, float every) {
        return Mth.sin(t * Mth.TWO_PI / every);
    }

    /** 1 at once, swinging down to rest. */
    static float ring(float t, float every, float lasts) {
        return t < 0 || t > lasts ? 0 : Mth.cos(t * Mth.TWO_PI / every) * (1 - t / lasts) * (1 - t / lasts);
    }

    /** On between a and b, with soft ends. */
    static float during(float t, float a, float b, float soft) {
        return Math.min(Mth.smoothstep(Mth.clamp((t - a) / soft, 0, 1)), Mth.smoothstep(Mth.clamp((b - t) / soft, 0, 1)));
    }

    static float chance(int id, int n) {
        int h = id * 73856093 ^ n * 19349663;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 0xFFFF) / 65535f;
    }

    private void paws(float raised, float forward) {
        raise[L] = raise[R] = raised;
        reach[L] = reach[R] = forward;
    }

    // ---- The whole of it ----

    static DimPose of(Of o) {
        DimPose p = new DimPose();
        p.idle(o);
        if (o.asleep) {
            p.sleep(o);
            return p;
        }
        p.look(o);
        if (o.hop >= 0) p.hop(o);
        p.act(o, o.into);
        p.blink(o);
        return p;
    }

    private void idle(Of o) {
        float t = o.now + o.id * 17 % 97;
        float breath = wave(t, 46);
        high += 0.028f * breath;
        belly += 0.02f * breath;
        roll += 1.1f * wave(t, 171);
        wick += 5 * wave(t, 58) + 2 * wave(t, 23);
        for (int i = 0; i < 2; i++) raise[i] += 0.02f * breath;
        switch (o.kind) {
            case PLUME -> { for (int i = 0; i < 4; i++) bit[i] = 0.9f * i * wave(t - i * 7, 44); }
            case FIN -> { bit[0] = 6 * wave(t, 40); bit[1] = -bit[0]; }
            case FAN -> { for (int i = 0; i < 5; i++) bit[i] = (i - 2) * 1.5f * breath; }
            case CROWN -> { for (int i = 0; i < 5; i++) bitLight[i] = 0.88f + 0.12f * wave(t + i * 13, 70); }
            case COAL -> { for (int i = 0; i < 3; i++) bitLight[i] = 0.85f + 0.25f * wave(t - i * 14, 64); }
            case STAIR -> { for (int i = 0; i < 3; i++) bitHigh[i] = 1 + 0.18f * wave(t + i * 9, 17); }
            case DRIFT -> { for (int i = 1; i < 4; i++) bit[i] = t * 2 + i * 40; }
            default -> { }
        }
        // Now and then it shifts its weight.
        float beat = o.now % 150 + 0, when = 40 + 60 * chance(o.id, (int) (o.now / 150));
        if (!o.outline) roll += 4 * during(beat, when, when + 26, 6) * (chance(o.id, 7 + (int) (o.now / 150)) < 0.5f ? -1 : 1);
    }

    private void blink(Of o) {
        int n = (int) (o.now / 80);
        float t = o.now % 80 - 10 - 60 * chance(o.id, n);
        float shut = during(t, 0, 5, 1.5f);
        if (chance(o.id, n + 31) < 0.3f) shut = Math.max(shut, during(t, 7, 12, 1.5f));
        lid = Math.min(lid, 1 - shut);
    }

    private void look(Of o) {
        if (o.looksAtPlayer || o.looksAtSpot) {
            eyeX += o.lookX;
            eyeY += o.lookY;
            turn += 9 * o.lookX;
            headRoll += 1.5f * o.lookX;
            return;
        }
        int n = (int) (o.now / 64);
        float a = glance(o.id, n - 1), b = glance(o.id, n), f = Mth.clamp((o.now % 64) / 4, 0, 1);
        eyeX += Mth.lerp(f, a, b);
        eyeY += 0.35f * Mth.lerp(f, glance(o.id, n + 99), glance(o.id, n + 100));
    }

    private static float glance(int id, int n) {
        float c = chance(id, n);
        return c < 0.45f ? 0 : c < 0.72f ? -0.8f : 0.8f;
    }

    private void sleep(Of o) {
        float breath = wave(o.now + o.id * 7, 70);
        lid = 0;
        high = 0.8f + 0.05f * breath;
        roll = 5;
        wick = 20 + 4 * breath;
        light = 0.6f;
        eyeY = 0.4f;
        paws(-0.1f, 0);
    }

    // ---- The hop ----

    /** Flatten to two thirds, spring, tuck, land flat, overshoot and settle. There is no room overhead, so the squash does the work. */
    private void hop(Of o) {
        float f = o.hop / o.hopLength, after = o.hop - o.hopLength, way = Math.signum(o.hopSide);
        if (after > 14) return;
        still = true;
        high *= after < 0 ? keys(f, 0, 1, 0.2f, 0.62f, 0.4f, 1.1f, 0.62f, 0.86f, 0.8f, 0.95f, 0.9f, 0.64f, 1, 0.72f) : 1 - 0.28f * ring(after, 8, 14);
        up += after < 0 ? 0.2f * Mth.sin(Mth.PI * Mth.clamp((f - 0.2f) / 0.65f, 0, 1)) : 0;
        roll += after < 0 ? way * keys(f, 0, 0, 0.2f, -8, 0.42f, 17, 0.7f, 3, 0.9f, -7, 1, -5) : -5 * way * ring(after, 9, 14);
        turn += after < 0 ? way * keys(f, 0, 0, 0.15f, 28, 0.8f, 30, 1, 14) : way * 14 * Math.max(0, 1 - after / 6);
        eyeX += way * (after < 0 ? 1 : Math.max(0, 1 - after / 5));
        wick += after < 0 ? way * keys(f, 0, 0, 0.2f, 14, 0.45f, -44, 0.8f, -10, 1, 34) : way * 34 * ring(after, 7, 14);
        float fly = after < 0 ? during(f, 0.25f, 0.9f, 0.15f) : 0;
        raise[L] += 0.55f * fly;
        raise[R] += 0.55f * fly;
        if (after < 0 && f < 0.24f || after < 0 && f > 0.86f) lid = Math.min(lid, 0.55f);
    }

    /** How far along its hop it has gone, 0 to 1. */
    static float along(float hop, float length) {
        float f = Mth.clamp((hop / length - 0.2f) / 0.65f, 0, 1);
        return f * f * (3 - 2 * f) * 0.5f + f * 0.5f;
    }

    // ---- What it does ----

    private void act(Of o, float t) {
        int way = o.arg < 0 ? -1 : 1;
        switch (o.act) {
            case Dim.SIGNATURE -> signature(o.kind, t);
            case Dim.FACE_PRESS -> press(t, 1);
            case Dim.LEAN_IN -> { press(t, 0.8f); paws(during(t, 3, 1e9f, 5) * 0.75f, during(t, 3, 1e9f, 5) * 0.5f); }
            case Dim.MIME -> mime(o, t);
            case Dim.PAWS_ON_GLASS -> {
                float k = keys(t, 0, 0, 5, 1);
                touch = 0.75f * k;
                bow += 7 * k;
                raise[L] += k * (0.66f + 0.04f * wave(t, 12));
                raise[R] += k * (0.66f - 0.04f * wave(t, 12));
                reach[L] = reach[R] = 0.35f * k;
                eyeWide += 0.18f * k;
                high *= 1 + 0.06f * k + 0.03f * wave(t, 10) * k;
                wickHigh += 0.15f * k;
            }
            case Dim.LOOK_AWAY -> {
                float k = during(t, 0, 34, 6);
                turn += way * 36 * k;
                headRoll += way * 5 * k;
                eyeX = Mth.lerp(k, eyeX, way * 1.1f);
                eyeY = Mth.lerp(k, eyeY, -0.4f);
                lid = Math.min(lid, 1 - 0.45f * k);
                wick -= way * 14 * k;
            }
            case Dim.PUFF -> {
                grown += 1.3f * keys(t, 0, 0, 3, -0.4f, 8, 1, 18, 0.9f, 24, 0);
                lid = Math.min(lid, 1 - 0.8f * during(t, 6, 20, 4));
                high *= 1 + 0.05f * keys(t, 0, 0, 5, 1, 24, 0);
                light += 0.45f * during(t, 3, 22, 5);
                wickHigh += 0.4f * during(t, 4, 20, 4);
                for (int i = 0; i < 5; i++) bitLight[i] = 1.2f;
            }
            case Dim.WAVE -> {
                float k = during(t, 0, 40, 6);
                raise[R] += k * (0.92f + 0.2f * wave(t, 8));
                longer[R] += 0.35f * k;
                roll -= 7 * k;
                headRoll += 5 * k * wave(t, 16);
                high *= 1 + 0.05f * k * Math.abs(wave(t, 16));
            }
            case Dim.DRINK -> {
                float k = during(t, 0, 26, 4);
                bow += 6 * k;
                out += 0.08f * k;
                mouth = during(t, 1, 18, 2);
                headUp += 0.02f * k * wave(t, 5);
                belly += 0.16f * during(t, 8, 26, 6) * (1 + 0.5f * wave(t, 6));
                light += 0.4f * during(t, 8, 30, 5);
                grown += 0.5f * during(t, 10, 26, 6);
                lid = Math.min(lid, 1 - 0.85f * during(t, 18, 30, 4));
                wickHigh += 0.25f * during(t, 12, 28, 5);
            }
            case Dim.JUMP -> {
                high *= keys(t, 0, 1, 1.5f, 0.62f, 4, 1.12f, 6, 0.9f, 8, 0.7f, 11, 1.08f, 14, 1);
                up += 0.24f * Mth.sin(Mth.PI * Mth.clamp((t - 1.5f) / 6, 0, 1));
                eyeWide += 0.4f * during(t, 0, 14, 3);
                paws(0.8f * during(t, 1.5f, 9, 2), 0);
                wick += 26 * ring(t - 3, 6, 12);
                wickHigh += 0.4f * during(t, 2, 10, 2);
            }
            case Dim.GROW_ROUND, Dim.GROW_LONG -> grow(t, o.act == Dim.GROW_ROUND);
            case Dim.RAP -> {
                float k = during(t, 0, 24, 4), knock = Math.max(during(t, 5, 9, 1.8f), during(t, 11, 15, 1.8f));
                touch = 0.7f * k + 0.3f * knock;
                raise[R] += k * 0.78f;
                reach[R] = k * (0.15f + 0.85f * knock);
                longer[R] += 0.4f * k;
                roll -= 5 * k;
                bow += 3 * k + 7 * knock;
                eyeWide += 0.12f * k;
                high *= 1 - 0.06f * knock;
                wick += 12 * knock;
            }
            case Dim.TUMBLE -> {
                // Knocked over backward, all the way round, and sat blinking.
                float f = Mth.clamp((t - 1) / 11, 0, 1), over = f * f * (3 - 2 * f);
                pivot = 0.33f;
                bow -= 360 * over;
                up += 0.07f * Mth.sin(Mth.PI * over);
                out -= 0.1f * Mth.sin(Mth.PI * over);
                high *= keys(t, 0, 0.8f, 3, 0.72f, 10, 0.72f, 12, 0.66f, 16, 1.1f, 19, 0.96f, 22, 1);
                wide *= 1 - 0.12f * during(t, 2, 12, 3);
                paws(0.8f * during(t, 0, 14, 3), 0);
                eyeWide += 0.3f * during(t, 0, 24, 3);
                eyeX += during(t, 12, 28, 2) * Mth.cos(t * 0.9f);
                eyeY += during(t, 12, 28, 2) * Mth.sin(t * 0.9f);
                headRoll += 9 * ring(t - 12, 9, 18);
                wick += 40 * ring(t - 11, 7, 18);
            }
            case Dim.RASPBERRY -> {
                float k = during(t, 0, 26, 4);
                touch = 0.6f * k;
                bow += 9 * k;
                tongue = k * (1 + 0.18f * wave(t, 2.6f));
                lid = Math.min(lid, 1 - 0.72f * k);
                headRoll += k * (6 + 1.6f * wave(t, 2.6f));
                raise[L] += k * 0.86f;
                raise[R] += k * 0.86f;
                wick += 9 * k * wave(t, 5);
            }
            case Dim.BOW -> {
                float k = during(t, 2, 36, 9);
                bow += 40 * k;
                high *= 1 - 0.14f * k;
                lid = Math.min(lid, 1 - k);
                raise[R] += 0.5f * k;
                raise[L] -= 0.1f * k;
                wick += 12 * k;
                wickHigh -= 0.1f * k;
            }
            case Dim.FEINT -> {
                // The body lies and the wick tells the truth.
                float k = Math.abs(o.arg) > 1 ? keys(t, 0, 0, 5, 1, 11, 1, 16, -1, 22, -1, 26, 0) : keys(t, 0, 0, 5, 1, 14, 1, 18, 0);
                roll += way * 20 * k;
                side += way * 0.09f * k;
                headRoll += way * 6 * k;
                wick -= way * 62 * k;
                wickHigh += 0.2f * Math.abs(k);
                eyeX += way * 0.7f * k;
                high *= 1 - 0.12f * Math.abs(k);
                for (int i = 0; i < 2; i++) raise[i] += 0.15f * Math.abs(k);
            }
            case Dim.PAWS_UP -> {
                float k = keys(t, 0, 0, 5, 1);
                paws(k * 0.98f, 0);
                longer[L] = longer[R] = 1 + 0.35f * k;
                high *= 1 + 0.03f * k;
                still = true;
            }
            case Dim.HEAD_TILT -> {
                float k = during(t, 0, 34, 5);
                headRoll += way * 17 * k;
                headUp -= 0.01f * k;
                eyeWide += 0.14f * k;
                roll += way * 4 * k;
                wick += way * 12 * k;
            }
            case Dim.FLOP -> {
                high *= keys(t, 0, 1, 3, 1.1f, 8, 0.42f, 11, 0.52f, 14, 0.46f, 44, 0.48f, 52, 1.08f, 57, 1);
                float k = during(t, 5, 50, 4);
                paws(-0.15f * k + 0.45f * k, 0);
                lid = Math.min(lid, 1 - 0.7f * k);
                wick += 55 * k;
                tongue = 0.6f * during(t, 14, 44, 6);
            }
            case Dim.SHRUG -> {
                float k = during(t, 0, 24, 5);
                paws(0.6f * k, 0.1f * k);
                headUp -= 0.05f * k;
                headRoll += 9 * k;
                eyeY -= 0.8f * k;
                high *= 1 + 0.05f * k;
            }
            case Dim.BUMP -> {
                float b = bounce(t, 20);
                side += way * 0.17f * b;
                roll += way * (9 * b - 5 * during(t % 20, 10, 18, 3));
                high *= 1 - 0.12f * b;
                belly += 0.12f * b;
                wick -= way * 26 * b;
            }
            case Dim.SWAY -> {
                float k = during(t, 0, 80, 10) * wave(t, 40);
                roll += 13 * k;
                headRoll -= 5 * k;
                wick += 14 * wave(t - 5, 40);
                side += 0.05f * k;
            }
            case Dim.LEAN_ON -> {
                float k = during(t, 0, 80, 10);
                roll += way * 17 * k;
                side += way * 0.14f * k;
                lid = Math.min(lid, 1 - 0.6f * k);
                headRoll += way * 8 * k;
            }
            case Dim.SAG -> {
                float k = during(t, 8, 80, 10);
                high *= 1 - 0.2f * k;
                roll += way * 6 * k;
                eyeX += -way * k;
                eyeY -= 0.4f * k;
            }
            case Dim.COPY -> {
                float k = during(t, 0, 80, 8);
                eyeX = Mth.lerp(k, eyeX, way);
                roll += 9 * k * wave(t - 6, 40);
                raise[way > 0 ? R : L] += k * 0.35f * Math.max(0, wave(t - 6, 40));
            }
            case Dim.SHUFFLE -> {
                float b = Math.abs(wave(t, 14)) * during(t, 0, 35, 4);
                roll += 8 * wave(t, 14) * during(t, 0, 35, 4);
                up += 0.035f * b;
                side += way * 0.1f * during(t, 0, 35, 12);
            }
            case Dim.PAT_WALL -> {
                float k = during(t, 0, 36, 6);
                side += way * 0.12f * k;
                pat(way, k, t);
                eyeX = Mth.lerp(k, eyeX, way);
                turn += way * 18 * k;
            }
            case Dim.SHOW_PAGE -> {
                float k = during(t, 0, 60, 6);
                paws(0.42f * k, 0.75f * k);
                eyeY = Mth.lerp(k, eyeY, 0.9f);
                bow += 8 * k;
            }
            default -> { }
        }
    }

    /** Toward and back, quick at the meeting. */
    private static float bounce(float t, float every) {
        return t > every * 4 ? 0 : Math.max(0, wave(t, every));
    }

    private void press(float t, float much) {
        float k = keys(t, 0, 0, 2, -0.25f, 5, 1.25f, 8, 0.9f, 11, 1) * much;
        touch = Mth.clamp(k, 0, 1);
        deep *= 1 - 0.42f * Math.max(0, k);
        wide *= 1 + 0.08f * k;
        high *= 1 - 0.2f * k;
        paws(0.84f * Math.max(0, k), 0);
        eyeWide += 0.5f * k;
        eyeRoll += 12 * k;
        headUp -= 0.015f * k;
        // It slides about a little, as a face on glass does.
        side += 0.014f * k * wave(t, 34);
        roll += 2.5f * k * wave(t, 52);
        light += 0.2f * k;
        wick += 10 * ring(t - 5, 7, 14);
    }

    private void grow(float t, boolean round) {
        // Two stages over, held for half a second, and settled.
        float k = keys(t, 0, 0, 3, -0.5f, 8, 2.35f, 10, 1.9f, 12, 2, 21, 2, 25, -0.3f, 28, 0.15f, 31, 0);
        grown += round ? k : -k;
        eyeWide += (round ? 0.16f : 0.38f) * during(t, 4, 24, 4);
        light += 0.35f * during(t, 5, 24, 5);
        if (round) {
            // And it bumps the glass.
            touch = Math.max(during(t, 7, 11, 2), 0.7f * during(t, 13, 17, 2));
            roll += 5 * during(t, 8, 22, 3) * wave(t, 6);
            paws(0.45f * during(t, 5, 23, 4), 0);
            wick += 22 * ring(t - 7, 6, 16);
        } else {
            paws(0.9f * during(t, 6, 23, 4), 0);
            wickHigh += 0.2f * during(t, 5, 23, 4);
            headRoll += 3 * during(t, 8, 22, 3) * wave(t, 9);
            wick += 14 * ring(t - 7, 6, 16);
        }
    }

    private void pat(int way, float k, float t) {
        int paw = way > 0 ? R : L;
        float tap = Math.max(0, wave(t, 8));
        raise[paw] += k * (0.55f - 0.13f * tap);
        longer[paw] += k * (0.5f + 0.25f * tap);
    }

    // ---- Its own idle, one for each kind ----

    private void signature(Kind kind, float t) {
        switch (kind) {
            case STUB, TWIN -> {
                // Rocks back, tips right over, and rights itself.
                float r = keys(t, 0, 0, 7, -9, 14, 13, 22, -17, 31, 84, 34, 74, 37, 80, 52, 80, 60, -14, 65, 7, 70, 0);
                roll += r;
                side -= 0.004f * Mth.clamp(r, 0, 90);
                high *= keys(t, 0, 1, 28, 1, 33, 0.86f, 37, 1, 52, 0.93f, 60, 1.08f, 66, 1);
                eyeWide += 0.3f * during(t, 25, 56, 4);
                raise[L] += 0.7f * during(t, 24, 56, 3) + 0.2f * during(t, 38, 52, 3) * wave(t, 7);
                raise[R] += 0.8f * during(t, 24, 56, 3) - 0.2f * during(t, 38, 52, 3) * wave(t, 7);
                wick += -0.35f * r + 20 * ring(t - 31, 7, 14);
                eyeX += -0.9f * during(t, 38, 54, 3);
            }
            case FORK, DRIFT -> {
                float k = during(t, 0, 84, 12);
                roll += 15 * k * wave(t, 42);
                headRoll += 9 * k * wave(t - 6, 42);
                wick += 22 * k * wave(t - 11, 42);
                high *= 1 + 0.07f * k * wave(t, 21);
                lid = Math.min(lid, 1 - 0.35f * k);
            }
            case FAN -> {
                float k = keys(t, 0, 0, 6, -0.25f, 14, 1.1f, 18, 1, 36, 1, 44, -0.35f, 50, 0.1f, 55, 0);
                high *= 1 - 0.36f * k;
                wide *= 1 + 0.12f * k;
                for (int i = 0; i < 5; i++) { bit[i] += (i - 2) * 13 * k; bitHigh[i] = 1 + 0.35f * k; }
                paws(0.5f * Math.max(0, k), 0);
                lid = Math.min(lid, 1 - 0.4f * during(t, 14, 38, 4));
            }
            case VEE -> {
                bit[0] += 46 * ring(t - 4, 7, 14) - 20 * during(t, 0, 6, 2) - 26 * during(t, 36, 52, 3);
                bit[1] += -46 * ring(t - 20, 7, 14) + 20 * during(t, 16, 22, 2) + 26 * during(t, 36, 52, 3);
                headRoll += -5 * during(t, 2, 14, 3) + 5 * during(t, 18, 30, 3);
                eyeX += -0.7f * during(t, 2, 14, 3) + 0.7f * during(t, 18, 30, 3);
                eyeWide += 0.12f * during(t, 2, 30, 3);
            }
            case HOOP -> {
                float k = keys(t, 0, 0, 6, 0, 13, 1, 72, 1, 77, 0);
                high *= keys(t, 0, 1, 5, 0.68f, 10, 1.1f, 14, 1.03f, 74, 1, 79, 0.66f, 83, 1.08f, 87, 1);
                hung = k;
                roll += k * 19 * wave(t - 13, 30) * during(t, 13, 76, 8);
                paws(0.35f * k * (1 + 0.5f * wave(t, 15)), 0);
                eyeWide += 0.15f * k;
            }
            case STAIR -> {
                float k = keys(t, 0, 0, 26, 1, 40, 1, 47, -0.18f, 52, 0.05f, 56, 0);
                high *= 1 - 0.36f * k;
                wide *= 1 + 0.06f * k;
                lid = Math.min(lid, 1 - 0.75f * Math.max(0, k));
                headRoll += 5 * k;
                for (int i = 0; i < 3; i++) bitHigh[i] += 0.7f * during(t, 44, 56, 3);
            }
            case PLUME -> {
                high *= keys(t, 0, 1, 12, 1.08f, 16, 0.72f, 20, 1.05f, 25, 1);
                belly += 0.12f * during(t, 2, 15, 5);
                grown += 0.8f * during(t, 2, 16, 5);
                mouth = during(t, 14, 22, 2);
                smoke = Mth.clamp((t - 15) / 26, 0, 1);
                eyeY -= during(t, 18, 40, 4);
            }
            case SPIRE -> {
                balance = during(t, 4, 60, 4);
                float w = during(t, 4, 60, 6);
                high *= 1 - 0.16f * w;
                roll += 7 * w * wave(t, 26);
                headRoll -= 9 * w * wave(t, 26);
                eyeY -= 1.1f * w;
                paws(0.55f * w, 0);
                raise[L] += 0.15f * w * wave(t, 26);
                raise[R] -= 0.15f * w * wave(t, 26);
            }
            case CROWN -> {
                for (int i = 0; i < 5; i++) {
                    float on = t - 4 - i * 7;
                    bitLight[i] = 0.6f + (on > 0 ? 0.7f * Math.max(0, 1 - on / 16) : 0) + 0.4f * during(t, 44, 90, 6);
                    bitHigh[i] = 1 + 0.4f * ring(on, 6, 12);
                    if (on > 0 && on < 7) eyeX = (i - 2) * 0.5f;
                }
                eyeY -= 1f * during(t, 2, 42, 4);
            }
            case FIN -> {
                float k = during(t, 0, 60, 6);
                bit[0] += 26 * k * wave(t, 12);
                bit[1] += -26 * k * wave(t - 2, 12);
                up += 0.05f * k * (0.5f + 0.5f * wave(t, 24));
                roll += 6 * k * wave(t, 30);
                high *= 1 + 0.05f * k * wave(t, 12);
            }
            case CAP -> {
                for (int i = 0; i < 4; i++) {
                    float on = t - 4 - i * 13;
                    headUp += on > 0 && on < 13 ? 0.02f * Mth.sin(on / 13 * Mth.PI) : 0;
                    bitHigh[0] += 0.45f * ring(on, 7, 13);
                    high *= 1 - 0.1f * during(on, 0, 6, 2);
                }
                lid = Math.min(lid, 1 - 0.4f * during(t, 4, 54, 4));
            }
            case GRIN -> {
                bitLight[1] = keys(t, 0, 1, 4, 0.12f, 10, 0.12f, 16, 1.25f, 60, 1);
                bitLight[2] = keys(t, 0, 1, 4, 0.12f, 20, 0.12f, 28, 1.25f, 60, 1);
                headRoll += -6 * during(t, 9, 20, 4) + 6 * during(t, 20, 46, 4);
                lid = Math.min(lid, 1 - 0.45f * during(t, 26, 50, 4));
                high *= 1 + 0.05f * during(t, 26, 48, 4);
            }
            case CROAK -> {
                for (int i = 0; i < 2; i++) {
                    float k = during(t, 4 + i * 26, 26 + i * 26, 7);
                    belly += 0.34f * k;
                    grown += 0.9f * k;
                    headUp += 0.012f * k;
                    lid = Math.min(lid, 1 - 0.5f * k);
                }
                mouth = during(t, 24, 29, 1.5f) + during(t, 50, 55, 1.5f);
            }
            case TEAR -> {
                bitHigh[1] = t < 10 ? 1 + 0.06f * t : t < 30 ? 1 : keys(t, 30, 0.1f, 56, 1);
                // The drip's fall is kept in bit[1] as units downward.
                bit[1] = t < 10 ? 0 : t < 30 ? Math.min(24, 0.34f * (t - 10) * (t - 10)) : 0;
                bitLight[1] = t > 19 && t < 31 ? 0 : 1;
                eyeX += 0.8f * during(t, 4, 26, 3);
                eyeY += keys(t, 0, 0, 5, -1, 11, -0.8f, 17, 1.1f, 26, 1.1f, 31, 0);
                headRoll += 6 * during(t, 4, 26, 4);
            }
            case COAL -> {
                for (int i = 0; i < 3; i++) bitLight[i] = 0.25f + 1.05f * during(t, 6 + i * 12, 30 + i * 12, 9);
                high *= 1 + 0.05f * during(t, 6, 54, 12);
                lid = Math.min(lid, 1 - 0.4f * during(t, 8, 54, 8));
            }
        }
    }

    // ---- Acting out a want ----

    private void mime(Of o, float all) {
        float t = all % MIME, spot = Math.abs(o.spot) < 0.1f ? 1 : o.spot;
        int way = spot < 0 ? -1 : 1;
        float there = Math.max(during(t, 0, OWN, 4), during(t, ASK_ENDS, MIME, 5) * 0.8f);
        eyeX = Mth.lerp(there, eyeX, way * 1.15f);
        turn += way * 16 * there;
        float lean = during(t, 8, OWN + 2, 5);
        // Next to the spot it keeps to its own cell, or it would lean into the very thing it's showing.
        boolean near = Math.abs(o.spot) > 0.1f && Math.abs(o.spot) < 1.4f;
        roll += way * (near ? 7 : 11) * lean;
        side += way * (near ? -0.13f : 0.07f) * lean;
        pat(way, during(t, PAT - 2, OWN, 3), t - PAT);
        // Turned to whoever's watching, and held: "you see?"
        float ask = during(t, ASK, ASK_ENDS, 3);
        eyeX = Mth.lerp(ask, eyeX, o.lookX);
        eyeY = Mth.lerp(ask, eyeY, o.lookY);
        eyeWide += 0.22f * ask;
        headRoll += 9 * ask;
        high *= 1 + 0.05f * ask;
        float m = t - OWN, on = during(t, OWN, OWN_ENDS, 4);
        if (on > 0) want(o.arg, m, on, way);
    }

    /** The middle of a want's acting: m runs from 0 to 44. */
    private void want(int want, float m, float on, int way) {
        switch (want) {
            case 0 -> {
                // Feels out a small room round itself: this wall, that wall, the ceiling, and curls up in it.
                float a = during(m, 0, 11, 3), b = during(m, 11, 22, 3), c = during(m, 22, 33, 3), d = during(m, 33, 44, 3);
                raise[L] += 0.5f * a + 0.95f * c;
                raise[R] += 0.5f * b + 0.95f * c;
                longer[L] += 0.7f * a + 0.6f * c;
                longer[R] += 0.7f * b + 0.6f * c;
                side += 0.09f * (b - a);
                eyeX += b - a;
                eyeY -= c;
                roll += 8 * (b - a);
                high *= 1 + 0.06f * c - 0.3f * d;
                lid = Math.min(lid, 1 - d);
            }
            case 1 -> {
                // Cold feet: shivers and rubs its paws.
                side += 0.013f * on * wave(m, 2.4f);
                headRoll += 2.5f * on * wave(m, 2.6f);
                high *= 1 - 0.13f * on;
                wide *= 1 - 0.05f * on;
                raise[L] += on * (0.12f + 0.12f * wave(m, 5));
                raise[R] += on * (0.12f - 0.12f * wave(m, 5));
                reach[L] = reach[R] = 0.35f * on;
                eyeY += 0.7f * on;
                lid = Math.min(lid, 1 - 0.4f * on);
            }
            case 2 -> {
                // Looks up, reaches, hangs by its paws, swings, and drops.
                float k = keys(m, 0, 0, 8, 0, 13, 1, 35, 1, 39, 0);
                eyeY -= 1.2f * during(m, 0, 38, 3);
                eyeX *= 1 - on;
                paws(during(m, 3, 39, 3), 0);
                longer[L] = longer[R] = 1 + 0.75f * during(m, 3, 39, 4);
                high *= keys(m, 0, 1, 7, 0.72f, 11, 1.06f, 14, 0.9f, 36, 0.9f, 40, 0.66f, 43, 1.05f, 46, 1);
                hung = k * 0.8f;
                roll += 17 * k * wave(m - 13, 13);
                wick += -16 * k * wave(m - 13, 13);
            }
            case 3 -> {
                // On tiptoe, with a paw to shade its eyes, looking up.
                high *= 1 + 0.12f * on;
                raise[R] += on * 0.72f;
                reach[R] = 0.3f * on;
                longer[R] += 0.45f * on;
                eyeY -= 1.2f * on;
                eyeX = Mth.lerp(on, eyeX, wave(m, 30));
                roll += 4 * on * wave(m, 11);
                headRoll += 5 * on * wave(m, 30);
            }
            case 4 -> {
                // Holds its nose, fills its cheeks, goes under, blows bubbles, and comes up shaking.
                float hold = during(m, 0, 36, 3), dive = keys(m, 8, 0, 12, -0.05f, 18, 1, 30, 1, 35, -0.1f, 38, 0);
                raise[R] += 0.4f * hold;
                reach[R] = 0.25f * hold;
                longer[R] += 0.05f * hold;
                raise[L] += 0.95f * during(m, 9, 34, 4) + 0.12f * during(m, 9, 34, 4) * wave(m, 6);
                longer[L] += 0.4f * during(m, 9, 34, 4);
                grown += 1.1f * during(m, 3, 13, 3);
                lid = Math.min(lid, 1 - during(m, 5, 34, 3));
                up -= 0.36f * dive;
                side += 0.03f * during(m, 16, 32, 3) * wave(m, 9);
                high *= keys(m, 0, 1, 6, 1.08f, 11, 0.86f, 18, 1, 32, 1, 36, 1.14f, 40, 0.95f, 44, 1);
                bubbles = Mth.clamp((m - 13) / 25, 0, 1);
                headRoll += 11 * during(m, 35, 44, 2) * wave(m, 4);
                wick += 30 * during(m, 35, 44, 2) * wave(m, 4);
            }
            case 5 -> {
                // Draws a dome over its head with both paws.
                float up_ = keys(m, 0, 0, 10, 1, 26, 0.36f, 30, 1, 42, 0.36f);
                raise[L] += on * up_;
                raise[R] += on * up_;
                longer[L] = longer[R] = 1 + 0.75f * on;
                eyeY -= on * up_;
                eyeX *= 1 - on;
                high *= 1 - 0.1f * on * (1 - up_);
            }
            case 6 -> {
                // Points down, and digs.
                float point = during(m, 0, 13, 3), dig = during(m, 13, 44, 4);
                eyeY += 1.1f * on;
                bow += 18 * dig;
                raise[R] += -0.1f * point + dig * 0.3f * Math.max(0, wave(m, 7));
                raise[L] += dig * 0.3f * Math.max(0, -wave(m, 7));
                longer[R] += 0.6f * point + 0.4f * dig;
                longer[L] += 0.4f * dig;
                reach[R] = 0.3f * point + dig * (0.4f + 0.3f * wave(m, 7));
                reach[L] = dig * (0.4f - 0.3f * wave(m, 7));
                high *= 1 - 0.14f * dig + 0.04f * dig * wave(m, 3.5f);
                roll += 6 * dig * wave(m, 7);
            }
            case 7 -> {
                // Touches it, yanks back a scorched paw, and blows on it.
                int paw = way > 0 ? R : L;
                float touch = during(m, 0, 7, 2.5f), burnt = during(m, 7, 44, 2);
                raise[paw] += 0.35f * touch + burnt * (0.5f + 0.12f * during(m, 7, 18, 2) * wave(m, 2.6f));
                longer[paw] += 0.8f * touch;
                reach[paw] = 0.35f * burnt;
                up += 0.17f * Mth.sin(Mth.PI * Mth.clamp((m - 7) / 7, 0, 1));
                side -= way * 0.1f * burnt;
                high *= keys(m, 6, 1, 8, 1.1f, 14, 0.78f, 18, 1);
                eyeWide += 0.4f * during(m, 7, 18, 2);
                eyeX = Mth.lerp(during(m, 16, 44, 3), eyeX, way * 0.6f);
                eyeY += 0.7f * during(m, 16, 44, 3);
                mouth = during(m, 18, 27, 2) + during(m, 30, 39, 2);
                headRoll += way * 8 * during(m, 16, 42, 3);
            }
            case 8 -> {
                // Snow comes down on its head, and it shakes it off.
                float shake = during(m, 17, 34, 3);
                snow = Mth.clamp(m / 44, 0.001f, 1);
                eyeY -= during(m, 0, 15, 3);
                high *= 1 - 0.12f * during(m, 8, 18, 3);
                headRoll += 18 * shake * wave(m, 4.4f);
                turn += 12 * shake * wave(m, 4.4f);
                wick += 40 * shake * wave(m - 1, 4.4f);
                lid = Math.min(lid, 1 - shake);
                paws(0.18f * during(m, 8, 40, 4), 0.2f * on);
            }
            case 9 -> {
                // Your Dim, long: pats the place beside it, and stretches.
                pat(way, during(m, 0, 16, 3), m);
                float k = keys(m, 16, 0, 22, 2.2f, 38, 2, 44, 0);
                grown -= k;
                paws(raise[L] + 0.42f * k, 0);
            }
            case 10 -> {
                pat(way, during(m, 0, 16, 3), m);
                float k = keys(m, 16, 0, 22, 2.2f, 38, 2, 44, 0);
                grown += k;
                raise[L] += 0.25f * k;
                raise[R] += 0.25f * k;
            }
            default -> { }
        }
    }
}
