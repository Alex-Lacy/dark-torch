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
    /** The most pieces any tuft has. */
    static final int PIECES = 7;
    private static final float PAT = 14, OWN = 30, OWN_ENDS = 74, ASK = 78, ASK_ENDS = 96;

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
    /** For each paw: how far it is held over its own eye, whatever the build. */
    final float[] hide = new float[2];
    float belly = 1, light = 1, tongue, mouth, bubbles, snow, smoke, balance;
    /** For each piece of its tuft: its turn in degrees, how far it has moved to the right and up in pixels, and its height, width and light. */
    final float[] bit = new float[PIECES], bitX = new float[PIECES], bitY = new float[PIECES], bitHigh = ones(), bitWide = ones(), bitLight = ones();
    /** Eyes shut in delight, the page it holds up, how much of its own size it is, and how flat it lies in the heap. */
    float happy, page, size = 1, heap;
    /** One small bright thing loose in the cell: how lit it is, where it is in pixels from the middle of the floor, its size and its colour. */
    float speck, speckX, speckY, speckBig = 1;
    int speckColour = 0xFFFFFF;
    /** Hangs from the ceiling: 0 to 1. */
    float hung;
    boolean still, smokeHigh;
    /** The build it draws in the air beside it, as a stage: how much of the line there is, how lit it is, and how far off its middle is in pixels. */
    float drawn, drawnLit, drawnX;
    int drawnAs;
    /** The ladder it climbs to say "high up": how lit that is, and how far it has climbed, in pixels. */
    float ladder, climbed;
    /** How far it is gone to a black shape, with a light behind it; and how much of its tuft's light is left. */
    float shade, behind, gutter = 1;
    /** Still the candle it was: how big. How far its wick has bent. And how far the candle beside it has caught, while it lights that. */
    float candle, bend = 1, lights;
    /** Its paw's print on the glass, the shadow it helps to throw, how far a scarf flies out, and how deep it sits under its pot. */
    float print, cast, flies, shy;
    /** What it draws in chalk while it asks ({@link DimIcons}): which, how much of it, how lit, and where its middle is in pixels. */
    int icon = -1;
    float iconDrawn, iconLit, iconX, iconY;
    /** How much its flashes are turned down to, for this player. */
    float flash = 1;

    private static float[] ones() {
        float[] f = new float[PIECES];
        java.util.Arrays.fill(f, 1);
        return f;
    }

    /** What it is posing from. */
    static final class Of {
        Kind kind = Kind.STUB;
        int id, act, arg;
        float now, into, hop = -1, hopLength = 9, hopSide;
        boolean asleep, outline, looksAtPlayer, looksAtSpot;
        float lookX, lookY, spot;
        /** Someone is hopping over it: how near, 0 to 1, how far past, and which side they are on. And how much it is over someone itself. */
        float under, sprung, underSide, over;
        /** How far it leans to the right, and toward the glass, for a light in the room: each from 0 to 1, and to -1 for the left. */
        float leanX, leanOut;
        /** Who the plain one copies, and that one's number; and for the star-counter, which way your Dim is and how many sparks it has. */
        Kind copies = Kind.STUB;
        int copiesArg, sparksWay, sparks;
        float flash = 1;
        /** In a Run: how far across a cell it is, 0 to 1, or -1 between cells; which way it runs, 1 the viewer's right; and whether it has the side of the lane next to the glass. */
        float crossing = -1;
        int way;
        boolean front;
        /** Its knacks, its bond and its bearing, whether it is an elder, and which caller it is, or -1 (section 17). */
        int spring, slip, bond, bearing, caller = -1;
        boolean elder;
        /** How dark the row has gone for somebody who grows up in it: then nobody does anything but look. */
        float hush;
        /** Whether somebody in the row is teaching, acting something out or growing up, so that it had better sit still. */
        boolean watching;
        /** For one who watches: how near the runners are, 0 to 1. */
        float passes;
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
        p.flash = o.flash;
        p.idle(o);
        if (o.asleep) {
            p.sleep(o);
            return p;
        }
        p.look(o);
        if (o.act == Dim.RUN_CELL) p.crosses(o);
        else if (o.hop >= 0) p.hop(o);
        if (o.elder) DimRaised.sits(p, o);
        // Whatever burned in the Unlit is out, and has been smoking ever since.
        if (o.caller == Dim.UNLIT) {
            p.smoke = o.now % 46 / 46;
            p.smokeHigh = true;
        }
        if (rests(o) && !o.outline && (o.bond != 0 || o.bearing != 0)) DimRaised.bonds(p, o, o.now + o.id * 17 % 97);
        p.act(o, o.into);
        if (o.hush > 0) {
            p.eyeWide += 0.18f * o.hush;
            p.eyeX = Mth.lerp(o.hush, p.eyeX, o.lookX);
            p.roll *= 1 - 0.7f * o.hush;
        }
        p.ducks(o);
        p.blink(o);
        p.watches(o);
        return p;
    }

    private void idle(Of o) {
        float t = o.now + o.id * 17 % 97;
        float breath = wave(t, 46);
        high += 0.04f * breath;
        belly += 0.035f * breath;
        roll += 2.2f * wave(t, 121);
        headRoll += 1.6f * wave(t - 9, 121);
        wick += 8 * wave(t, 58) + 3 * wave(t, 23);
        for (int i = 0; i < 2; i++) raise[i] += 0.035f * breath;
        // One with Slip puts its own tuft out now and then, looks about, and lets it up again.
        if (o.slip >= 4 && o.caller < 0) {
            float c = (o.now + o.id * 53 % 400) % 330, out_ = during(c, 0, 26, 5);
            gutter = 1 - out_ * Math.min(0.9f, 0.35f + 0.05f * o.slip);
            eyeWide += 0.15f * out_;
            headRoll += 5 * out_ * wave(c, 26);
        }
        switch (o.kind) {
            case PLUME -> { for (int i = 0; i < 4; i++) bit[i] = 0.9f * i * wave(t - i * 7, 44); }
            case FIN -> { bit[0] = 6 * wave(t, 40); bit[1] = -bit[0]; bit[2] = 4 * wave(t - 6, 40); }
            case FAN -> { for (int i = 0; i < 5; i++) bit[i] = (i - 2) * 1.5f * breath; }
            case CROWN -> { for (int i = 0; i < 5; i++) bitLight[i] = 0.88f + 0.12f * wave(t + i * 13, 70); }
            case COAL -> { for (int i = 0; i < 3; i++) bitLight[i] = 0.85f + 0.25f * wave(t - i * 14, 64); }
            case SMOULDER -> bitLight[1] = 0.8f + 0.3f * wave(t, 52);
            case STAIR -> { for (int i = 0; i < 3; i++) bitHigh[i] = 1 + 0.18f * wave(t + i * 9, 17); }
            case NEEDLE -> { bitHigh[1] = 1 + 0.16f * wave(t, 13); bitWide[1] = 1 - 0.1f * wave(t, 13); }
            case SOOT -> bitHigh[1] = 1 + 0.2f * wave(t, 15);
            case DRIFT -> { for (int i = 1; i < 4; i++) bit[i] = t * 2 + i * 40; }
            case BLOT -> { for (int i = 0; i < 3; i++) { bitX[i] = 1.2f * wave(t + i * 21, 83); bitY[i] = wave(t + i * 17, 67); } }
            case STRAY -> { bitX[0] = 2.5f * wave(t, 90); bitY[0] = 1.2f * wave(t, 41); }
            case STAR_COUNTER -> { for (int i = 0; i < 5; i++) bitLight[i] = 0.8f + 0.3f * wave(t + i * 29, 37 + i * 5); }
            case CINDER -> { bitHigh[0] = 1 + 0.08f * wave(t, 11); bitHigh[1] = 1 + 0.14f * wave(t + 5, 9); bitY[3] = wave(t, 34); }
            case LITTLE_SUN -> { for (int i = 0; i < 7; i++) { bit[i] = 5 * wave(t, 130); bitHigh[i] = 1 + 0.025f * wave(t + i * 11, 40); } }
            case ECHO -> { for (int i = 0; i < 3; i++) bitX[i] = (i + 1) * 0.8f * wave(t - i * 8, 48); }
            case MOON_CALF -> bit[0] = 5 * wave(t, 88);
            case DRIP -> bitHigh[1] = 1 + 0.08f * breath;
            default -> { }
        }
        // One that has found which way it faces fidgets less.
        if (rests(o) && !o.watching && !o.elder && Math.abs(o.bond) < 5 && o.bearing == 0) fidget(o);
    }

    /** Nothing in particular is asked of it. */
    static boolean rests(Of o) {
        return o.hop < 0 && !o.asleep && (o.act == Dim.IDLE || o.into > 120 && switch (o.act) {
            case Dim.SIGNATURE, Dim.PUFF, Dim.WAVE, Dim.LOOK_AWAY, Dim.TUMBLE, Dim.RASPBERRY, Dim.BOW, Dim.JUMP, Dim.GROW_ROUND, Dim.GROW_LONG, Dim.DRINK, Dim.SHRUG,
                 Dim.SHUFFLE, Dim.PAT_WALL, Dim.HEAD_TILT, Dim.FLOP, Dim.COUGH, Dim.PAT_FLOOR,
                 Dim.PAT_BESIDE, Dim.LEAF, Dim.SHADE, Dim.PALM, Dim.GROW_UP, Dim.LIGHT_WICK, Dim.KINDLE, Dim.POINT, Dim.ACT_OUT, Dim.RUN_END -> true;
            default -> false;
        });
    }

    /** What anyone does with itself between other things: a stretch, a scratch, a look round the corner. Each Dim keeps its own time. */
    private void fidget(Of o) {
        float every = 66 + 4 * (o.id % 5), time = o.now + o.id * 31 % 211;
        int n = (int) (time / every);
        float t = time % every, side_ = chance(o.id, n + 400) < 0.5f ? -1 : 1;
        int paw = side_ > 0 ? R : L;
        switch ((int) (chance(o.id, n + 200) * 7.99f)) {
            case 0 -> {
                // Up on its toes, both paws high, a yawn, and down with a wobble.
                float k = during(t, 4, 34, 9);
                high *= 1 + 0.13f * k - 0.12f * during(t, 0, 7, 3) + 0.08f * ring(t - 35, 9, 18);
                paws(raise[L] + 0.86f * k, 0);
                longer[L] = longer[R] = 1 + 0.4f * k;
                mouth = 0.9f * during(t, 13, 30, 4);
                lid = Math.min(lid, 1 - 0.95f * during(t, 11, 32, 4));
                roll += 5 * k * wave(t, 26);
            }
            case 1 -> {
                // Scratches behind its head.
                float k = during(t, 2, 40, 6);
                raise[paw] += k * (0.78f + 0.09f * wave(t, 4.5f));
                longer[paw] += 0.45f * k;
                headRoll += side_ * k * (15 + 2 * wave(t, 4.5f));
                roll -= side_ * 6 * k;
                lid = Math.min(lid, 1 - 0.55f * k);
                wick += side_ * 9 * k * wave(t, 4.5f);
            }
            case 2 -> {
                // Rocks from side to side.
                float k = during(t, 0, 54, 8);
                roll += 14 * k * wave(t, 26);
                headRoll -= 8 * k * wave(t, 26);
                side += 0.06f * k * wave(t, 26);
                wick += 14 * k * wave(t - 5, 26);
                raise[L] += 0.3f * k * Math.max(0, wave(t, 26));
                raise[R] += 0.3f * k * Math.max(0, -wave(t, 26));
            }
            case 3 -> {
                // Pats its belly, first one paw and then the other, looking down at it.
                float k = during(t, 0, 46, 5);
                for (int i = 0; i < 2; i++) {
                    float b = Math.max(0, wave(t + i * 5.5f, 11));
                    raise[i] += k * (0.08f + 0.3f * b);
                    reach[i] = 0.35f * k * b;
                }
                belly += 0.09f * k * Math.max(0, wave(t + 3, 5.5f));
                headRoll += 5 * k * wave(t, 22);
                eyeY = Mth.lerp(k, eyeY, 0.9f);
            }
            case 4 -> {
                // Leans right out to see who is next door.
                float k = during(t, 0, 44, 7);
                roll += side_ * 15 * k;
                side += side_ * 0.1f * k;
                headRoll += side_ * (9 + 4 * wave(t, 17)) * k;
                turn += side_ * 20 * k;
                eyeX = Mth.lerp(k, eyeX, side_ * 1.1f);
                eyeWide += 0.18f * k;
                raise[paw] += 0.5f * k;
                wick -= side_ * 18 * k;
            }
            case 5 -> {
                // Two small hops on the spot.
                for (int i = 0; i < 2; i++) {
                    float u = t - 4 - i * 13;
                    up += 0.13f * Mth.sin(Mth.PI * Mth.clamp((u - 2) / 7, 0, 1));
                    high *= keys(u, 0, 1, 2, 0.78f, 5, 1.1f, 9, 0.78f, 12, 1);
                    paws(raise[L] + 0.6f * during(u, 2, 10, 3), 0);
                    wick += 24 * ring(u - 8, 6, 10);
                }
            }
            case 6 -> {
                // Shakes itself out from the feet up.
                float k = during(t, 2, 24, 5);
                turn += 24 * k * wave(t, 4.4f);
                headRoll += 11 * k * wave(t - 1, 4.4f);
                wick += 34 * k * wave(t - 2, 4.4f);
                high *= 1 - 0.12f * during(t, 0, 8, 3) + 0.1f * ring(t - 25, 9, 16);
                paws(raise[L] + 0.32f * k, 0);
                lid = Math.min(lid, 1 - k);
            }
            default -> {
                // Slumps, nods off, and starts awake.
                float k = keys(t, 0, 0, 26, 1, 44, 1, 47, -0.25f, 52, 0);
                high *= 1 - 0.2f * k;
                headRoll += side_ * 13 * Math.max(0, k);
                lid = Math.min(lid, 1 - Mth.clamp(k * 1.15f, 0, 1));
                eyeWide += 0.4f * during(t, 45, 58, 3);
                wick += 16 * k;
            }
        }
    }

    /** Someone hops over: flat to the floor with its eyes on them, and up again with a bounce. */
    private void ducks(Of o) {
        if (o.under <= 0 && o.sprung <= 0) return;
        high = Mth.lerp(o.under, high, 0.42f) * (1 + 0.16f * o.sprung);
        wide = Mth.lerp(o.under, wide, 0.86f);
        up = Mth.lerp(o.under, up, 0) + 0.04f * o.sprung;
        roll *= 1 - o.under;
        headRoll *= 1 - o.under;
        eyeX = Mth.lerp(o.under, eyeX, o.underSide);
        eyeY = Mth.lerp(o.under, eyeY, -1);
        eyeWide += 0.25f * o.under;
        paws(Mth.lerp(o.under, raise[L], -0.1f) + 0.4f * o.sprung, 0);
        for (int i = 0; i < PIECES; i++) bitHigh[i] *= 1 - 0.5f * o.under;
    }

    private void blink(Of o) {
        int n = (int) (o.now / 80);
        float t = o.now % 80 - 10 - 60 * chance(o.id, n);
        float shut = during(t, 0, 5, 1.5f);
        if (chance(o.id, n + 31) < 0.3f) shut = Math.max(shut, during(t, 7, 12, 1.5f));
        lid = Math.min(lid, 1 - shut);
    }

    private void look(Of o) {
        // A light in the room draws its whole body over, as a plant's.
        roll += 17 * o.leanX;
        side += 0.07f * o.leanX;
        headRoll += 5 * o.leanX;
        bow += 11 * o.leanOut;
        wick += 12 * o.leanX;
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
        if (o.act == Dim.HEAP) heap(o);
        else if (o.act == Dim.LANTERN) act(o, o.into);
    }

    /** Laid flat and wide, as one brick of the heap (section 9). In the long sleeper it is the same, until {@link DimSleeper} takes it in. */
    private void heap(Of o) {
        float t = o.now;
        lid = 0;
        still = true;
        paws(-0.1f, 0);
        turn = roll = headRoll = headSide = eyeX = 0;
        wick = 0;
        int layer = o.arg & 3;
        boolean over = (o.arg & HALF) != 0;
        float breath = wave(t - layer * 21 - (over ? 11 : 0) - o.id % 3 * 7, 84), k = keys(o.into, 0, 0, 7, 1.12f, 10, 0.96f, 13, 1);
        heap = k;
        high = 1 + 0.05f * breath;
        roll = 0;
        up = layer * 0.318f * Math.min(1, k) + 0.12f * Mth.sin(Mth.PI * Mth.clamp(o.into / 10, 0, 1)) * (layer > 0 ? 1 : 0);
        side = over ? 0.5f * Math.min(1, k) : 0;
        belly = 1 + 0.06f * breath;
        light = 0.72f + 0.22f * breath;
        for (int i = 0; i < PIECES; i++) bitHigh[i] = 0.45f;
    }

    /** What the server adds to a heap's layer: for lying half a cell to the viewer's right, for being part of the one long sleeper, and for being its head. */
    static final int HALF = 4, LONG_ONE = 8, ITS_HEAD = 16;

    // ---- The hop ----

    /** Flatten to two thirds, spring, tuck, land flat, overshoot and settle. There is no room overhead, so the squash does the work. */
    private void hop(Of o) {
        float f = o.hop / o.hopLength, after = o.hop - o.hopLength, way = Math.signum(o.hopSide);
        if (after > 14) return;
        still = true;
        // The more Spring, the deeper it gathers itself and the higher it goes, tucked up small so that there is room.
        float spring = Math.min(1, o.spring / 20f), fly_ = after < 0 ? Mth.sin(Mth.PI * Mth.clamp((f - 0.2f) / 0.65f, 0, 1)) : 0;
        if (o.spring > 0 && o.over <= 0) {
            high *= 1 - 0.3f * spring * fly_ - 0.12f * spring * (after < 0 ? during(f, 0.08f, 0.3f, 0.08f) : 0);
            up += 0.24f * spring * fly_;
            wickHigh += 0.6f * spring * fly_;
        }
        high *= after < 0 ? keys(f, 0, 1, 0.2f, 0.62f, 0.4f, 1.1f, 0.62f, 0.86f, 0.8f, 0.95f, 0.9f, 0.64f, 1, 0.72f) : 1 - 0.28f * ring(after, 8, 14);
        up += after < 0 ? 0.2f * Mth.sin(Mth.PI * Mth.clamp((f - 0.2f) / 0.65f, 0, 1)) : 0;
        if (o.over > 0) {
            // Over somebody: tucked small against the ceiling, with room for them under it.
            high = Mth.lerp(o.over, high, 0.52f);
            up = Mth.lerp(o.over, up, 0.44f);
            wide = Mth.lerp(o.over, wide, 0.84f);
            eyeY += 0.7f * o.over;
            for (int i = 0; i < PIECES; i++) bitHigh[i] *= 1 - 0.45f * o.over;
        }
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

    // ---- A Run ----

    /** How far across a cell it has come, by what stands there: each thing has its own pace, so that one held up is seen to be. */
    static float crosses(int arg, float f) {
        return switch (arg) {
            case 1 -> keys(f, 0, 0, 0.16f, 0.06f, 0.86f, 0.96f, 1, 1);
            case 2 -> keys(f, 0, 0, 0.16f, 0.3f, 0.3f, 0.24f, 0.44f, 0.4f, 0.68f, 0.56f, 0.86f, 0.9f, 1, 1);
            case 4 -> keys(f, 0, 0, 0.26f, 0.42f, 0.72f, 0.46f, 1, 1);
            case 5 -> (Mth.floor(f * 4) + Mth.smoothstep(Math.min(1, (f * 4 - Mth.floor(f * 4)) * 1.6f))) / 4;
            default -> f;
        };
    }

    private void crosses(Of o) {
        float f = o.crossing, w = o.way;
        still = true;
        if (f < 0) {
            // Between two cells it trots on the spot, down on its haunches for the next.
            float trot = wave(o.now, 7);
            high *= 0.88f + 0.04f * Math.abs(trot);
            up += 0.035f * Math.abs(trot);
            eyeX += w;
            turn += 24 * w;
            roll += 7 * w;
            raise[L] += 0.2f + 0.2f * trot;
            raise[R] += 0.2f - 0.2f * trot;
            if (o.caller >= 0) DimRaised.crosses(this, o, 0);
            return;
        }
        turn += 32 * w;
        eyeX += w;
        switch (o.arg & 15) {
            case 1 -> {
                // Clean over.
                high *= keys(f, 0, 1, 0.12f, 0.68f, 0.3f, 1.16f, 0.6f, 0.92f, 0.86f, 0.98f, 0.94f, 0.7f, 1, 0.9f);
                up += 0.4f * Mth.sin(Mth.PI * Mth.clamp((f - 0.12f) / 0.78f, 0, 1));
                roll += w * keys(f, 0, 0, 0.12f, -8, 0.36f, 18, 0.7f, -4, 0.92f, -12, 1, 0);
                paws(0.2f + 0.8f * during(f, 0.2f, 0.85f, 0.12f), 0);
            }
            case 2 -> {
                // Runs into it, hangs over it kicking, and falls off the other side.
                float bump = during(f, 0.12f, 0.3f, 0.06f), on = during(f, 0.36f, 0.76f, 0.1f);
                high *= 1 - 0.3f * bump + 0.08f * on;
                wide *= 1 + 0.12f * bump;
                up += 0.36f * on;
                roll += w * (14 * bump + 32 * on - 26 * during(f, 0.74f, 0.95f, 0.07f)) + 9 * on * wave(o.now, 5);
                paws(0.3f + 0.7f * on, 0);
                raise[L] += 0.25f * on * wave(o.now, 5);
                raise[R] -= 0.25f * on * wave(o.now, 5);
                lid = Math.min(lid, 1 - 0.6f * bump);
            }
            case 3 -> {
                up += 0.24f * during(f, 0.08f, 0.94f, 0.14f) + 0.05f * wave(o.now, 9);
                roll += w * 12 + 15 * wave(o.now, 9);
                raise[L] += 0.5f + 0.5f * wave(o.now, 9);
                raise[R] += 0.5f - 0.5f * wave(o.now, 9);
                high *= 0.82f;
            }
            case 4 -> {
                float k = during(f, 0.24f, 0.76f, 0.07f), gulp = k * Math.max(0, wave(o.now, 5));
                bow += 8 * k;
                high *= 1 - 0.08f * gulp;
                belly += 0.2f * k + 0.14f * gulp;
                light += flash * 0.5f * k;
                mouth = 0.55f * k;
                bounds(f < 0.26f ? f / 0.26f : f > 0.72f ? (f - 0.72f) / 0.28f : 0, w, 0.7f);
            }
            case 5 -> {
                high *= 0.86f + 0.05f * wave(f, 0.25f);
                roll -= w * 6;
                paws(0.5f, 0.2f);
                raise[w > 0 ? R : L] += 0.35f + 0.2f * wave(f, 0.25f);
                longer[w > 0 ? R : L] += 0.6f;
                eyeWide += 0.3f;
            }
            case 6 -> {
                high *= 0.6f;
                wide *= 1.1f;
                roll += w * 14;
                lid = Math.min(lid, 0.6f);
            }
            default -> {
                bounds((f * 2) % 1, w, 1);
                if ((o.arg & 15) == 7) light += 0.8f * flash * during(f, 0, 1, 0.15f);
            }
        }
        if (o.over > 0) {
            // Over the other's back.
            high = Mth.lerp(o.over, high, 0.56f);
            up = Mth.lerp(o.over, up, 0.42f);
            for (int i = 0; i < PIECES; i++) bitHigh[i] *= 1 - 0.45f * o.over;
        }
        wick -= w * 34;
        DimRaised.crosses(this, o, f);
        if ((o.arg & 16) != 0) {
            // A clean stride.
            light += 0.7f * flash;
            wickHigh += 0.4f;
            up += 0.05f * Mth.sin(Mth.PI * f);
        }
    }

    /** Those who watch a Run sit small against the back wall, behind what the course is made of. */
    private void watches(Of o) {
        if (o.act == Dim.WATCH_RUN) {
            float k = keys(o.into, 0, 0, 8, 1);
            out -= 0.33f * k;
            size = Mth.lerp(k, 1, 0.52f);
            light *= 1 - 0.45f * k;
            // Up on its toes as they go by.
            up += 0.16f * k * o.passes * Math.abs(wave(o.now + o.id * 3, 9));
            paws(raise[L] + 0.8f * k * o.passes, 0);
        }
    }

    /** One low bound of a run, f from 0 to 1. */
    private void bounds(float f, float w, float much) {
        high *= 1 + much * keys(f, 0, -0.16f, 0.3f, 0.1f, 0.7f, 0, 1, -0.16f);
        up += much * 0.13f * Mth.sin(Mth.PI * f);
        roll += w * much * keys(f, 0, -4, 0.3f, 15, 0.8f, 2, 1, -4);
        raise[L] += 0.35f * much * Mth.sin(Mth.PI * f);
        raise[R] += 0.35f * much * Mth.sin(Mth.PI * f);
    }

    // ---- What it does ----

    private void act(Of o, float t) {
        int way = o.arg < 0 ? -1 : 1;
        switch (o.act) {
            case Dim.SIGNATURE -> {
                if (o.kind == Kind.STAR_COUNTER && o.sparks > 0) counts(o, t);
                else signature(o.kind, t);
            }
            case Dim.RUN_READY -> DimRaised.ready(this, o, t);
            case Dim.RUN_END -> DimRaised.ends(this, o, t);
            case Dim.ASK -> DimRaised.asks(this, o, t);
            case Dim.PALM -> DimRaised.palm(this, o, t);
            case Dim.GROW_UP -> DimRaised.grows(this, o, t);
            case Dim.LIGHT_WICK -> DimRaised.lights(this, o, t);
            case Dim.KINDLE -> DimRaised.kindles(this, o, t);
            case Dim.TEACH -> DimRaised.teaches(this, o, t);
            case Dim.LEARN -> DimRaised.learns(this, o, t);
            case Dim.POINT -> DimRaised.points(this, o, t);
            case Dim.ACT_OUT -> DimRaised.acts(this, o, t);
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
                light += 0.45f * flash * during(t, 3, 22, 5);
                wickHigh += 0.4f * during(t, 4, 20, 4);
                for (int i = 0; i < PIECES; i++) bitLight[i] = 1 + 0.2f * flash;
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
                if (o.arg == 1) {
                    // Only a mime, for the light in your hand: a cup that isn't there held out to you, tipped up and drained in two gulps, and held out again.
                    float cup = during(t, 0, 200, 5), sip = during(t, 9, 25, 4), gulp = Math.max(0, wave(t - 11, 7)) * during(t, 11, 25, 2), ask = during(t, 26, 200, 4);
                    // Both paws in and up, round a cup before its chest and then at its mouth.
                    paws(Mth.lerp(cup, raise[L], -0.2f - 0.19f * sip), (0.6f - 0.35f * sip) * cup);
                    longer[L] += (0.5f - 0.1f * sip) * cup;
                    longer[R] += (0.5f - 0.1f * sip) * cup;
                    bow += 7 * cup * (1 - sip) - 15 * sip;
                    out += 0.06f * cup * (1 - sip);
                    headUp += 0.03f * sip;
                    mouth = 0.5f * sip;
                    lid = Math.min(lid, 1 - 0.75f * sip);
                    high *= 1 + 0.07f * sip - 0.07f * gulp;
                    // There was nothing in it.
                    belly -= 0.12f * gulp;
                    light -= 0.25f * sip;
                    eyeX = Mth.lerp(cup, eyeX, o.lookX);
                    eyeY = Mth.lerp(cup, eyeY, o.lookY);
                    eyeWide += 0.4f * ask;
                    headRoll += 9 * ask;
                    wickHigh += 0.25f * ask;
                    break;
                }
                // Round to the light, a straw of it to the lips, and down it goes: each gulp shows in the belly.
                float k = during(t, 0, 26, 4), gulp = Math.max(0, wave(t - 7, 6)) * during(t, 6, 24, 3), full = during(t, 8, 34, 6);
                float to = Math.abs(o.spot) > 0.3f ? Math.signum(o.spot) : 0;
                turn += 27 * to * k;
                roll += 7 * to * k;
                side += 0.05f * to * k;
                eyeX = Mth.lerp(k, eyeX, to);
                eyeY = Mth.lerp(k, eyeY, 0.2f);
                bow += (to == 0 ? 6 : 3) * k;
                out += 0.08f * k;
                mouth = 0.55f * during(t, 1, 24, 2);
                headUp += 0.02f * gulp;
                headRoll -= 5 * to * k;
                high *= 1 - 0.05f * gulp + 0.08f * during(t, 26, 36, 4);
                belly += 0.13f * full + 0.14f * gulp;
                light += flash * (0.45f * full + 0.25f * gulp);
                grown += 0.95f * full;
                paws(raise[L] + 0.1f * k, 0.3f * k);
                lid = Math.min(lid, 1 - 0.5f * during(t, 5, 25, 3));
                happy = during(t, 25, 38, 2);
                wickHigh += 0.3f * during(t, 10, 34, 5);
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
                if (o.arg == 1) {
                    // Hide and seek: one knock, both paws over its eyes, and now and then a look out from under one of them.
                    float k = during(t, 0, 20, 4), knock = during(t, 5, 10, 2), hiding = during(t, 18, 104, 5), peek = during(t, 44, 58, 3) + during(t, 80, 94, 3);
                    touch = 0.7f * k * (1 - hiding) + 0.25f * hiding;
                    raise[R] += k * 0.78f * (1 - hiding);
                    reach[R] = k * (0.15f + 0.85f * knock) * (1 - hiding);
                    longer[R] = 1 + 0.4f * k * (1 - hiding);
                    hide[L] = hiding;
                    hide[R] = hiding * (1 - 0.75f * peek);
                    bow += 7 * knock;
                    side += 0.012f * hiding * wave(t, 3) * (1 - peek);
                    headRoll += 9 * peek;
                    roll += 6 * hiding * wave(t, 34);
                    eyeX = Mth.lerp(hiding, eyeX, peek * 0.4f);
                    high *= 1 - 0.07f * hiding + 0.08f * peek;
                    wick += 16 * hiding * wave(t, 17);
                    still = true;
                    return;
                }
                boolean warns = o.arg == Dim.RAP_WARNS;
                // Two knocks to ask; four, fast, to warn.
                float k = during(t, 0, warns ? 34 : 24, 4), knock = warns ? during(t, 4, 29, 2) * Math.max(0, wave(t - 4, 6)) : Math.max(during(t, 5, 9, 1.8f), during(t, 11, 15, 1.8f));
                if (warns) {
                    eyeWide += 0.35f * k;
                    wickHigh += 0.3f * k;
                    mouth = 0.5f * k;
                }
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
                // Caught! One quick roll backward, up on its feet at once, and delighted about it.
                float f = Mth.clamp(t / 7, 0, 1);
                pivot = 0.33f;
                bow -= 360 * f;
                up += 0.1f * Mth.sin(Mth.PI * f) + 0.15f * Mth.sin(Mth.PI * Mth.clamp((t - 9) / 7, 0, 1)) + 0.09f * Mth.sin(Mth.PI * Mth.clamp((t - 18) / 6, 0, 1));
                out -= 0.08f * Mth.sin(Mth.PI * f);
                high *= keys(t, 0, 0.8f, 2, 0.74f, 6, 0.74f, 8, 0.7f, 11, 1.14f, 16, 0.76f, 19, 1.08f, 24, 0.88f, 28, 1.03f, 31, 1);
                paws(keys(t, 0, 0.3f, 6, 0.3f, 10, 1, 28, 0.95f, 34, 0), 0);
                float joy = during(t, 6, 34, 2);
                longer[L] = longer[R] = 1 + 0.35f * during(t, 8, 30, 3);
                raise[L] += 0.1f * joy * wave(t, 5);
                raise[R] -= 0.1f * joy * wave(t, 5);
                happy = joy;
                mouth = 0.8f * during(t, 8, 30, 2);
                roll += 9 * during(t, 9, 33, 3) * wave(t - 9, 12);
                light += 0.4f * flash * during(t, 6, 30, 3);
                wick += 34 * ring(t - 7, 7, 20);
                wickHigh += 0.3f * during(t, 7, 28, 3);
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
                // With enough Slip it puts out the very thing that gives it away.
                float out_ = Math.min(1, o.slip / 10f) * Math.abs(k);
                wick -= way * 62 * k * (1 - 0.6f * out_);
                wickHigh += 0.2f * Math.abs(k) * (1 - out_);
                gutter = 1 - 0.85f * out_;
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
                side += way * 0.17f * b - way * 0.05f * during(t % 20, 10, 18, 3);
                roll += way * (13 * b - 9 * during(t % 20, 10, 18, 3));
                high *= 1 - 0.14f * b + 0.05f * during(t % 20, 10, 18, 3);
                raise[L] += 0.55f * b;
                raise[R] += 0.55f * b;
                happy = during(t, 4, 44, 2) * (t % 20 > 2 && t % 20 < 11 ? 1 : 0);
                belly += 0.12f * b;
                wick -= way * 26 * b;
            }
            case Dim.SWAY -> {
                float k = during(t, 0, 80, 10) * wave(t, 40);
                roll += 17 * k;
                headRoll -= 7 * k;
                paws(raise[L] + 0.5f * during(t, 0, 80, 10), 0);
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
                eyeX = Mth.lerp(k, eyeX, way);
                eyeY -= 0.4f * k;
                lid = Math.min(lid, 1 - 0.35f * k);
                raise[L] += 0.12f * k;
                raise[R] += 0.12f * k;
            }
            case Dim.COPY -> {
                // A look at what the other is doing, and the same a beat later, done a little quicker so as to end with them.
                int what = Math.abs(o.arg);
                float k = during(t, 0, BEAT + 3, 3);
                eyeX = Mth.lerp(k, eyeX, o.spot < 0 ? -1.1f : 1.1f);
                turn += (o.spot < 0 ? -12 : 12) * k;
                eyeWide += 0.2f * k;
                headRoll += (o.spot < 0 ? -7 : 7) * k;
                if (t < BEAT) return;
                float then = (t - BEAT) * COPIED / (COPIED - BEAT);
                if (what <= 1) signature(o.copies, then);
                else if (what != Dim.COPY && what != Dim.HEAP && what != Dim.LANTERN && what != Dim.MIME && what != Dim.HOLD_PAGE) {
                    int act = o.act, arg = o.arg;
                    o.act = what;
                    o.arg = o.copiesArg;
                    act(o, then);
                    o.act = act;
                    o.arg = arg;
                }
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
            case Dim.HEAP -> heap(o);
            case Dim.PAT_BESIDE -> {
                // The sitter's long, slow paw goes out to whoever is beside it.
                int paw = way > 0 ? R : L;
                float quiet = during(t, 0, 62, 4), k = during(t, 6, 58, 9);
                roll = Mth.lerp(quiet, roll, 4 * way * k);
                headRoll *= 1 - quiet;
                eyeX = Mth.lerp(quiet, eyeX, way);
                lid = Math.min(lid, 1 - 0.42f * quiet);
                raise[paw] += k * (0.56f - 0.07f * Math.max(0, wave(t - 16, 13)) * during(t, 16, 50, 3));
                longer[paw] += 1.3f * k;
            }
            case Dim.LEAF -> {
                // A knock starts it, and off comes the leaf.
                high *= keys(t, 0, 1, 1.5f, 0.66f, 4, 1.12f, 7, 0.84f, 10, 1);
                up += 0.13f * Mth.sin(Mth.PI * Mth.clamp((t - 1.5f) / 5, 0, 1));
                eyeWide += 0.4f * during(t, 0, 12, 3);
                signature(Kind.SPROUT, t + 6);
            }
            case Dim.SHADE -> {
                // Up goes a paw between the others and the light.
                int paw = way > 0 ? R : L;
                float k = during(t, 0, 80, 7);
                bit[0] -= way * 22 * k;
                bitX[0] += way * 3 * k;
                roll += way * 10 * k;
                side += way * 0.06f * k;
                headRoll += way * 9 * k;
                raise[paw] += k * (0.76f + 0.025f * wave(t, 20));
                longer[paw] += 0.95f * k;
                reach[paw] = 0.12f * k;
                eyeX = Mth.lerp(k, eyeX, way);
                lid = Math.min(lid, 1 - 0.45f * k);
                high *= 1 + 0.05f * k;
            }
            case Dim.COUGH -> {
                // Two that bring up nothing, and the third.
                float a = during(t, 1, 9, 2), b = during(t, 10, 18, 2), c = during(t, 20, 29, 2), all = a + b + 1.4f * c;
                bow += 15 * all;
                high *= 1 - 0.13f * all + 0.12f * during(t, 17, 21, 2);
                mouth = Math.min(1, all);
                lid = Math.min(lid, 1 - Math.min(1, all));
                // A paw to its mouth, inward across its belly.
                raise[R] -= 0.37f * during(t, 0, 19, 3);
                longer[R] += 0.25f * during(t, 0, 19, 3);
                belly -= 0.1f * all;
                headRoll += 4 * all * wave(t, 3);
                wick += 24 * (ring(t - 3, 5, 7) + ring(t - 12, 5, 7) + ring(t - 22, 6, 12));
                float f = Mth.clamp((t - 22) / 8, 0, 1);
                speck = t < 22 || t > 42 ? 0 : 1;
                speckX = 5 * f;
                speckY = 9 + 9 * f * (1 - f) * 2.4f - 8.4f * f;
                speckBig = 1.3f;
                speckColour = 0xFFE0A0;
                eyeY += 0.9f * during(t, 28, 70, 3);
                eyeWide += 0.3f * during(t, 28, 52, 3);
                headRoll += 9 * during(t, 34, 70, 4);
            }
            case Dim.PAT_FLOOR -> {
                // Down on one side, patting the floor there: "here". Now and then it looks up to see that you saw.
                float k = keys(t, 0, 0, 6, 1), tap = Math.max(0, wave(t, 10)), ask = during(t % 60, 34, 54, 4) * k;
                int paw = way > 0 ? R : L;
                roll += way * 13 * k;
                side += way * 0.08f * k;
                raise[paw] += k * (0.33f + 0.12f * tap);
                longer[paw] += 0.75f * k;
                bow += 5 * k;
                eyeX = Mth.lerp(k, eyeX, Mth.lerp(ask, way * 0.9f, o.lookX));
                eyeY = Mth.lerp(k, eyeY, Mth.lerp(ask, 1, o.lookY));
                eyeWide += 0.18f * ask;
                headRoll += way * (8 - 14 * ask) * k;
                high *= 1 - 0.05f * k * tap;
                wick += way * 10 * k * tap;
            }
            case Dim.HOLD_PAGE -> {
                // The page up in one paw, the other tapping at it, and a look from it to you.
                float k = keys(t, 0, 0, 4, 0.3f, 9, 1.1f, 12, 1), tap = Math.max(0, wave(t, 9)) * during(t % 70, 14, 44, 3), ask = during(t % 70, 46, 68, 4);
                page = k;
                raise[L] += k * 0.62f;
                reach[L] = 0.45f * k;
                longer[L] += 0.3f * k;
                raise[R] += k * (0.3f + 0.1f * tap);
                reach[R] = k * (0.45f + 0.3f * tap);
                longer[R] += k * (0.45f + 0.25f * tap);
                roll -= 3 * k;
                side += 0.07f * k;
                eyeX = Mth.lerp(k, eyeX, Mth.lerp(ask, -0.9f, o.lookX));
                eyeY = Mth.lerp(k, eyeY, Mth.lerp(ask, 0.5f, o.lookY));
                headRoll += k * (-6 + 13 * ask);
                eyeWide += 0.15f * ask;
                still = true;
            }
            case Dim.LANTERN -> {
                float f = o.arg == 1 ? 14 - t : t;
                high *= keys(f, 0, 1, 3, 0.6f, 5.5f, 1.22f, 9, 0.85f, 14, 0.8f);
                float go = Mth.clamp((f - 4) / 9, 0, 1);
                up += 0.42f * Mth.sin(go * Mth.HALF_PI);
                out += 0.62f * go * go;
                size = 1 - go * go * (3 - 2 * go) * 0.995f;
                paws(0.95f * during(f, 3.5f, 15, 2), 0);
                roll += 14 * go * (o.arg == 1 ? -1 : 1);
                eyeWide += 0.3f * go;
                wick += 30 * go;
                if (o.arg == 1 && t > 14) {
                    // Home, with a shake.
                    high *= 1 + 0.2f * ring(t - 14, 8, 20);
                    turn += 18 * during(t, 20, 34, 3) * wave(t, 4.4f);
                    happy = during(t, 15, 40, 2);
                }
                still = true;
            }
            default -> { }
        }
    }

    /** How far behind the copier is, and how long what it copies goes on for. */
    private static final float BEAT = 10, COPIED = 82;

    /** Which of the sparks it is counting it points at now, or -1. */
    static int counting(float t, int sparks) {
        int n = (int) ((t - 6) / 11);
        return t < 6 || n >= Math.min(5, sparks) ? -1 : n;
    }

    /** The star-counter counts the sparks round your Dim: points at each, and lights a star of its own for it. */
    private void counts(Of o, float t) {
        int many = Math.min(5, o.sparks), way = o.sparksWay < 0 ? -1 : 1, paw = way > 0 ? R : L;
        float end = 6 + 11 * many, k = during(t, 1, end + 4, 5), beat = t < 6 || t > end ? 0 : Math.max(0, wave(t - 6, 11));
        for (int i = 0; i < 5; i++) {
            float on = t - 6 - i * 11;
            boolean counted = i < many && on >= 0;
            bitLight[i] = Mth.lerp(during(t, 0, 80, 5), bitLight[i], counted ? 1 + 0.6f * Math.max(0, 1 - on / 9) : 0.35f);
            bitHigh[i] = bitWide[i] = counted ? 1 + 0.5f * ring(on, 8, 11) : 1;
        }
        turn += way * 24 * k;
        roll += way * 8 * k;
        side += way * 0.06f * k;
        eyeX = Mth.lerp(k, eyeX, way);
        eyeY = Mth.lerp(k, eyeY, -0.5f);
        raise[paw] += k * (0.6f + 0.1f * beat);
        longer[paw] += k * (0.9f + 0.4f * beat);
        headRoll += way * 6 * beat * k;
        // And turns to tell you.
        float told = during(t, end + 6, 80, 5);
        paws(Mth.lerp(told, raise[L], 0.85f), 0);
        happy = told;
        high *= 1 + 0.06f * told * Math.abs(wave(t, 9));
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
        light += 0.35f * flash * during(t, 5, 24, 5);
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
            case GLINT -> {
                // Holds still under its gem while it lifts, turns over like a coin, and catches the light.
                float k = during(t, 2, 58, 8);
                high *= 1 - 0.16f * k;
                bitY[0] += 5 * k;
                bitWide[0] = Mth.lerp(k, 1, 0.18f + 0.82f * Math.abs(wave(t + 7, 28)));
                bitLight[0] = 1 + 0.7f * k * (float) Math.pow(Math.abs(wave(t + 7, 28)), 6);
                bit[1] += 16 * k * wave(t, 14);
                bit[2] -= 16 * k * wave(t, 14);
                eyeY -= 1.2f * k;
                paws(0.5f * k, 0);
                for (int i = 0; i < 3; i++) if (t > 13 + i * 14 && t < 20 + i * 14) sparkle(7 - 6 * i, 29 - 2 * i, t - 13 - i * 14, 7, 0xF0FFE0);
            }
            case SOOT -> {
                // A tickle, a held breath, a sneeze that blows its own candle out, and a careful look until it lights again.
                float in = during(t, 3, 19, 6), sneeze = during(t, 19, 26, 1.5f);
                headUp += 0.02f * in;
                bow += -9 * in + 24 * sneeze;
                high *= 1 + 0.09f * in - 0.22f * sneeze;
                lid = Math.min(lid, 1 - 0.7f * in - 0.3f * sneeze);
                mouth = Math.max(0.5f * in, sneeze);
                smoke = t < 19 ? 0 : Mth.clamp((t - 19) / 30, 0, 1);
                bitHigh[1] = t < 20 ? 1 - 0.3f * in : keys(t, 20, 0.05f, 42, 0.05f, 46, 1.5f, 50, 1);
                bitLight[1] = t < 20 || t > 41 ? 1 : 0;
                wick += 40 * ring(t - 20, 7, 18);
                eyeX += 0.9f * during(t, 28, 46, 3);
                eyeY -= during(t, 28, 46, 3);
                headRoll += 8 * during(t, 28, 46, 3);
            }
            case BELL -> {
                // The whole of it swings, and rings each time it stops.
                float k = during(t, 0, 78, 8), at = wave(t, 26);
                roll += 21 * k * at;
                headRoll += 8 * k * wave(t - 4, 26);
                wick += 30 * k * wave(t - 7, 26);
                high *= 1 + 0.06f * k * Math.abs(at);
                bitLight[0] = 1 + 0.6f * k * (float) Math.pow(Math.abs(wave(t - 2, 26)), 4);
                bitLight[1] = 0.6f + 0.9f * k * (float) Math.pow(Math.abs(wave(t - 2, 26)), 4);
                happy = k > 0.9f ? 1 : 0;
                paws(0.35f * k, 0);
            }
            case MOSS -> {
                // A dog out of a pond.
                float k = during(t, 4, 40, 6);
                high *= 1 - 0.14f * during(t, 0, 9, 3) + 0.12f * ring(t - 41, 9, 18);
                turn += 34 * k * wave(t, 5);
                headRoll += 13 * k * wave(t - 1, 5);
                bit[1] += 46 * k * wave(t - 2, 5) - 26 * k;
                bit[2] += 46 * k * wave(t - 2, 5) + 26 * k;
                bitHigh[0] = 1 + 0.35f * ring(t - 41, 8, 16);
                lid = Math.min(lid, 1 - k);
                paws(0.3f * k, 0);
                for (int i = 0; i < 3; i++) if (t > 9 + i * 9 && t < 17 + i * 9) sparkle((i % 2 == 0 ? 1 : -1) * (6 + 1.1f * (t - 9 - i * 9)), 20 - 0.12f * (t - 9 - i * 9) * (t - 9 - i * 9), t - 9 - i * 9, 8, 0xA0F060);
            }
            case SMOULDER -> {
                // Rumbles from the bottom up, and goes off.
                float k = keys(t, 0, 0, 24, 1, 27, 0), off = t - 26;
                side += 0.022f * k * wave(t, 2.4f);
                high *= 1 - 0.24f * k + (off > 0 ? 0.26f * ring(off, 14, 22) : 0);
                wide *= 1 + 0.08f * k;
                lid = Math.min(lid, 1 - 0.75f * k);
                bitLight[1] = 0.5f + 1.1f * k + 0.7f * during(t, 26, 60, 8);
                bitHigh[0] = off < 0 ? 1 - 0.75f * k : 1 + 0.55f * ring(off, 12, 26);
                bitLight[0] = 1 + 0.5f * during(t, 25, 40, 3);
                if (off > 0) up += 0.1f * Mth.sin(Mth.PI * Mth.clamp(off / 7, 0, 1));
                eyeWide += 0.45f * during(t, 26, 42, 3);
                mouth = during(t, 26, 38, 2);
                smoke = off < 0 ? 0 : Mth.clamp(off / 34, 0, 1);
                smokeHigh = true;
                paws(0.7f * during(t, 25, 40, 3), 0);
            }
            case FROST -> {
                // Shivers, and with every shiver its points have grown. A last hard one breaks them short.
                float k = during(t, 0, 50, 6);
                side += 0.014f * k * wave(t, 2.3f);
                headRoll += 2.6f * k * wave(t, 2.5f);
                high *= 1 - 0.12f * k;
                paws(0.16f * k, 0.3f * k);
                float grew = t < 50 ? 0.6f + 0.42f * (int) Mth.clamp(t / 12, 0, 4) * 0.5f : keys(t, 50, 1.5f, 53, 0.6f, 66, 1);
                for (int i = 0; i < 3; i++) { bitHigh[i] = i == 0 ? Math.min(1.12f, grew) : grew; bitLight[i] = 0.85f + 0.3f * k * wave(t + i * 5, 12); }
                turn += 26 * during(t, 48, 60, 3) * wave(t, 4.4f);
                lid = Math.min(lid, 1 - 0.45f * k);
                snow = t < 48 ? 0 : Mth.clamp(0.42f + (t - 48) / 40, 0, 1);
            }
            case ECHO_EAR -> {
                // The dish turns this way and that, stops, and the whole of it follows what it heard.
                float k = during(t, 2, 34, 5), heard = during(t, 36, 74, 5);
                bit[1] += 38 * k * wave(t, 18) - 34 * heard;
                bitWide[1] = 1 - 0.35f * k * Math.abs(wave(t, 18)) + 0.18f * heard * Math.max(0, wave(t, 8));
                bit[0] += 24 * ring(t - 36, 8, 18);
                headRoll += -10 * k * wave(t, 36) + 17 * heard;
                roll += 7 * heard;
                eyeX = Mth.lerp(heard, eyeX, 1);
                eyeWide += 0.3f * heard;
                raise[R] += 0.82f * heard;
                longer[R] += 0.4f * heard;
                bitLight[1] = 1 + 0.5f * heard * Math.max(0, wave(t, 8));
            }
            case LUMP -> {
                // Its lump slides over to the other side, and it has to lean to keep under it.
                float a = keys(t, 0, 0, 14, 1, 34, 1, 48, 0), wob = during(t, 8, 50, 6);
                bitX[0] -= 13 * a;
                bitHigh[0] = 1 - 0.28f * (during(t, 4, 14, 4) + during(t, 36, 48, 4)) + 0.18f * ring(t - 14, 7, 14) + 0.18f * ring(t - 48, 7, 14);
                bit[0] -= 18 * a;
                roll += 12 * a - 9 * during(t, 46, 58, 5) + 4 * wob * wave(t, 9);
                headRoll -= 9 * a;
                eyeX = Mth.lerp(wob, eyeX, -a * 2 + 1);
                eyeY -= 0.9f * wob;
                raise[L] += 0.8f * a;
                raise[R] += 0.8f * during(t, 0, 12, 4) + 0.3f * a;
                bitLight[1] = 1 + 0.4f * wave(t, 18) * wob;
            }
            case NEEDLE -> {
                // Its flame hops off the point, looks round, and is caught again.
                float f = Mth.clamp((t - 8) / 26, 0, 1);
                high *= keys(t, 0, 1, 6, 0.74f, 9, 1.03f, 30, 0.86f, 34, 0.74f, 39, 1.05f, 44, 1);
                bitX[1] = 13 * Mth.sin(f * Mth.TWO_PI);
                bitY[1] = -7 * Mth.sin(f * Mth.PI) + (f > 0 && f < 1 ? 3 : 0);
                bitHigh[1] = 1 + 0.3f * ring(t - 34, 6, 14);
                eyeX += 1.2f * Mth.sin(f * Mth.TWO_PI);
                eyeY -= 0.9f * during(t, 5, 38, 3);
                headRoll += 10 * Mth.sin(f * Mth.TWO_PI);
                roll += 7 * Mth.sin(f * Mth.TWO_PI);
                paws(0.8f * during(t, 10, 40, 4), 0);
                eyeWide += 0.2f * during(t, 8, 36, 3);
                happy = during(t, 36, 56, 2);
            }
            case WEEP -> {
                // Sways like a tree by water, wells up, and dabs one eye.
                float k = during(t, 0, 80, 12), dab = during(t, 34, 66, 5);
                roll += 9 * k * wave(t, 52);
                bit[0] += 12 * k * wave(t - 8, 52);
                bit[1] += 12 * k * wave(t - 12, 52);
                bitHigh[0] = bitHigh[1] = 1 + 0.16f * k * (0.5f + 0.5f * wave(t, 26));
                raise[R] += dab * (0.76f + 0.05f * wave(t, 6));
                reach[R] = 0.2f * dab;
                longer[R] += 0.25f * dab;
                headRoll += 11 * dab;
                lid = Math.min(lid, 1 - 0.6f * k);
                eyeY += 0.6f * k;
                float fall = t - 20;
                if (fall > 0 && fall < 13) { speck = 1; speckX = -5; speckY = 13 - 0.08f * fall * fall; speckColour = 0xA8B0FF; speckBig = 0.9f; }
            }
            case KNOT -> {
                // Pulls itself tighter and tighter, and comes undone.
                float k = keys(t, 0, 0, 30, 1, 34, 1, 37, 0), pop = t - 36;
                wide *= 1 - 0.18f * k;
                high *= 1 + 0.05f * k + (pop > 0 ? 0.14f * ring(pop, 9, 22) : 0);
                bitWide[0] = bitWide[1] = pop < 0 ? 1 - 0.55f * k : 1 + 0.35f * ring(pop, 8, 22);
                bitHigh[2] = pop < 0 ? 1 + 0.35f * k : 1;
                bit[0] += pop < 0 ? 18 * k : 28 * ring(pop, 8, 22);
                bit[1] -= pop < 0 ? 18 * k : 28 * ring(pop, 8, 22);
                turn += 10 * k * wave(t, 6);
                lid = Math.min(lid, 1 - 0.85f * k);
                eyeWide += 0.35f * during(t, 36, 54, 3);
                paws(0.55f * during(t, 36, 50, 3), 0);
                raise[L] += 0.2f * k;
                raise[R] += 0.2f * k;
            }
            case BLOT -> {
                // Spreads, and the drops it threw off come back one at a time and are swallowed up.
                float k = during(t, 2, 34, 10);
                high *= 1 - 0.3f * k + 0.1f * ring(t - 40, 9, 20);
                wide *= 1 + 0.09f * k;
                for (int i = 0; i < 3; i++) {
                    float back = Mth.clamp((t - 34 - i * 9) / 8, 0, 1), sx = i == 0 ? -1 : 1;
                    float gone = k * (1 - back) + (t > 24 ? 1 - back : 0) * (1 - k);
                    if (t > 70) gone = 0;
                    bitX[i] += sx * (3 + 2 * i) * gone;
                    bitY[i] += (2 - 2 * i) * gone;
                    bitHigh[i] = 1 + 0.35f * ring(t - 42 - i * 9, 7, 14);
                }
                bitLight[3] = 1 + 0.4f * wave(t, 20) * k;
                eyeX += keys(t, 34, 0, 38, -1, 47, 1, 60, 1, 66, 0);
                eyeWide += 0.2f * during(t, 34, 66, 4);
                lid = Math.min(lid, 1 - 0.5f * k);
            }
            case HUSH -> {
                // A paw to its mouth, a look to one side and the other, and its light goes low.
                float k = during(t, 2, 70, 6);
                raise[R] = Mth.lerp(k, raise[R], -0.37f);
                reach[R] = 0;
                longer[R] += 0.3f * k;
                light *= 1 - 0.65f * k;
                bitLight[0] = 1 - 0.6f * k;
                eyeX = Mth.lerp(k, eyeX, keys(t, 8, 0, 12, -1, 28, -1, 32, 1, 48, 1, 52, 0));
                high *= 1 - 0.1f * k;
                turn += k * keys(t, 8, 0, 12, -16, 28, -16, 32, 16, 48, 16, 52, 0);
                headRoll += 7 * k;
                bit[0] += 18 * k * wave(t, 30);
                lid = Math.min(lid, 1 - 0.2f * k);
            }
            case STRAY -> {
                // Its tuft wanders off by itself. It notices, looks everywhere but the right place, and is landed on.
                float off = keys(t, 0, 0, 22, 1, 44, 1, 56, 0);
                bitX[0] += -26 * off;
                bitY[0] += -9 * off + 4 * during(t, 46, 58, 4) + 2 * off * wave(t, 12);
                bit[0] += 20 * off * wave(t, 16);
                eyeX = Mth.lerp(during(t, 10, 44, 3), eyeX, keys(t, 10, 0, 14, 1, 30, 1, 34, 0.7f));
                eyeY -= during(t, 18, 40, 3);
                headRoll += 12 * during(t, 14, 42, 5) * wave(t, 26);
                raise[R] += 0.95f * during(t, 24, 42, 4);
                longer[R] += 0.4f * during(t, 24, 42, 4);
                high *= 1 - 0.2f * ring(t - 57, 8, 14);
                eyeWide += 0.35f * during(t, 40, 64, 3);
                bit[1] += 30 * ring(t - 57, 7, 16);
            }
            case STAR_COUNTER -> {
                // Points at each star in turn. When it is counted, it lights. Then it loses count.
                for (int i = 0; i < 5; i++) {
                    float on = t - 6 - i * 11;
                    bitLight[i] = on < 0 ? 0.45f : t < 66 ? 1 + 0.6f * Math.max(0, 1 - on / 9) : 0.45f + 0.55f * Mth.clamp((t - 74 - 2 * i) / 8, 0, 1);
                    bitHigh[i] = bitWide[i] = 1 + 0.5f * ring(on, 8, 11);
                }
                float k = during(t, 2, 62, 4), at = Mth.clamp((t - 6) / 11, 0, 4), step = (int) at + Mth.smoothstep(Mth.clamp((at % 1 - 0.7f) / 0.3f, 0, 1));
                int paw = step < 2 ? L : R;
                raise[paw] += k * (0.98f - 0.13f * Math.abs(step - 2) + 0.05f * wave(t, 5.5f));
                longer[paw] += 0.6f * k;
                eyeX = Mth.lerp(k, eyeX, (step - 2) * 0.55f);
                eyeY -= 1.2f * k;
                headRoll += k * (step - 2) * 5;
                roll += k * (step - 2) * 2;
                float lost = during(t, 64, 82, 4);
                raise[R] += 0.7f * lost;
                headRoll += 14 * lost;
                eyeY += 0.4f * lost;
            }
            case SITTER -> {
                // Nothing at all for a long while, but for one eye. Then a long, slow paw goes out and pats whoever is beside it.
                float still_ = during(t, 0, 86, 4), k = during(t, 30, 80, 9);
                high = Mth.lerp(still_, high, 0.94f);
                roll *= 1 - still_;
                headRoll *= 1 - still_;
                bitY[0] += 1.2f * wave(t, 60);
                bit[0] += 3 * wave(t, 60);
                eyeX = Mth.lerp(still_, eyeX, keys(t, 14, 0, 22, 1, 84, 1, 88, 0));
                eyeY = Mth.lerp(still_, eyeY, 0);
                lid = Math.min(lid, 1 - 0.42f * still_);
                raise[R] += k * (0.56f - 0.07f * Math.max(0, wave(t - 40, 13)) * during(t, 40, 72, 3));
                longer[R] += 1.3f * k;
            }
            case DRIP -> {
                // Watches a drop come down, gets under it, and catches it in its bowl.
                float f = t - 16;
                float under = during(t, 4, 60, 8);
                side += 0.11f * under;
                eyeY += t < 29 ? -1.2f * during(t, 2, 31, 3) : 0;
                eyeX += 0.4f * under;
                paws(0.72f * during(t, 6, 34, 5), 0);
                if (t > 6 && t < 29) { speck = 1; speckX = 3.5f; speckY = f < 0 ? 31 : 31 - 0.045f * f * f; speckBig = f < 0 ? 0.3f + 0.7f * (t - 6) / 10 : 1.05f; speckColour = 0x70B8FF; }
                high *= 1 - 0.16f * ring(t - 29, 9, 20);
                bitHigh[1] = 1 + 0.75f * ring(t - 29, 8, 20);
                bitWide[1] = 1 + 0.25f * ring(t - 33, 8, 16);
                for (int i = 0; i < 2; i++) bitLight[i] = 1 + 0.5f * during(t, 29, 44, 3);
                happy = during(t, 31, 56, 2);
                roll += 8 * during(t, 31, 58, 4) * wave(t, 13);
            }
            case CINDER -> {
                // A spark falls out of its own fire. It stamps: miss, miss, got it.
                float f = t - 6;
                speck = t < 6 || t > 46 ? 0 : t < 14 || t % 3 < 2 ? 1.2f : 0.85f;
                speckX = f < 9 ? 9 : f < 20 ? 9 - 11 * during(f, 9, 1e9f, 5) : -2 + 9 * during(f, 20, 1e9f, 5);
                speckY = f < 9 ? Math.max(1.5f, 24 - 0.36f * f * f) : 1.5f + 6 * Math.abs(wave(f, 11 * 2)) * (f < 31 ? 1 : 0);
                speckColour = 0xFFB040;
                speckBig = t > 41 ? 0.6f : 1;
                float a = during(t, 13, 19, 1.8f), b = during(t, 24, 30, 1.8f), c = during(t, 38, 46, 1.8f);
                up += 0.13f * (during(t, 9, 15, 3) + during(t, 20, 26, 3)) + 0.2f * during(t, 32, 39, 3.5f);
                high *= 1 - 0.26f * a - 0.26f * b - 0.36f * c + 0.1f * during(t, 32, 38, 3);
                side += 0.13f * a - 0.1f * b + 0.1f * during(t, 33, 50, 4);
                roll += 9 * a - 9 * b;
                bow += 7 * during(t, 9, 48, 4);
                eyeX += 0.8f * during(t, 8, 19, 3) - 0.8f * during(t, 20, 30, 3) + 0.6f * during(t, 31, 46, 3);
                eyeY += 1.1f * during(t, 8, 48, 3);
                eyeWide += 0.2f * during(t, 6, 38, 3);
                bitHigh[0] = 1 + 0.25f * ring(t - 15, 6, 10) + 0.25f * ring(t - 26, 6, 10) + 0.4f * ring(t - 40, 7, 16);
                happy = during(t, 47, 66, 2);
                paws(0.6f * during(t, 47, 64, 3) + 0.3f * during(t, 9, 40, 4), 0);
                smoke = t < 44 ? 0 : Mth.clamp(0.1f + (t - 44) / 26, 0, 1);
                smokeHigh = true;
            }
            case LITTLE_SUN -> {
                // Rises, turns all its rays, and beams.
                float rise = keys(t, 0, 0, 10, -1, 26, 1, 62, 1, 74, 0), k = during(t, 12, 70, 10);
                high *= 1 + (rise < 0 ? 0.3f : 0.07f) * rise;
                for (int i = 0; i < 7; i++) {
                    bit[i] += 38 * 2 * Mth.smoothstep(Mth.clamp((t - 14) / 50, 0, 1));
                    bitHigh[i] = 1 + 0.045f * k * wave(t + i * 4, 14);
                    bitLight[i] = 0.85f + 0.4f * k;
                }
                light += 0.4f * k;
                paws(0.72f * k, 0);
                longer[L] = longer[R] = 1 + 0.3f * k;
                happy = during(t, 26, 64, 3);
                roll += 6 * k * wave(t, 24);
            }
            case SPROUT -> {
                // A leaf comes off. It watches it all the way down, sighs, strains, and has another.
                float f = t - 8;
                bitX[2] = f < 0 ? 0 : 5 * wave(f, 13) + 3 * Math.min(1, f / 10);
                bitY[2] = f < 0 ? 0 : -1.05f * f;
                bit[2] += f < 0 ? 24 * during(t, 2, 9, 2) * wave(t, 4) : 30 * wave(f, 13);
                bitHigh[2] = bitWide[2] = t < 38 ? 1 : 0.02f;
                bitLight[2] = t < 32 ? 1 : Math.max(0, 1 - (t - 32) / 6);
                if (t >= 38) {
                    bitX[2] = bitY[2] = 0;
                    bit[2] = 0;
                    bitLight[2] = 1;
                    bitHigh[2] = bitWide[2] = keys(t, 50, 0.02f, 56, 0.3f, 60, 1.35f, 64, 0.9f, 68, 1);
                }
                eyeX += 0.9f * during(t, 9, 38, 3);
                eyeY += keys(t, 8, 0, 11, -1, 34, 1.1f, 40, 0.6f, 48, 0);
                float strain = during(t, 44, 58, 4);
                high *= 1 - 0.06f * during(t, 34, 46, 5) - 0.18f * strain + 0.12f * ring(t - 59, 9, 18);
                side += 0.012f * strain * wave(t, 2.4f);
                lid = Math.min(lid, 1 - strain);
                paws(0.24f * strain + 0.7f * during(t, 59, 74, 3), 0);
                happy = during(t, 60, 78, 2);
            }
            case ECHO -> {
                // Says something to one side, and it comes back from the other, quieter each time.
                for (int i = 0; i < 3; i++) {
                    float u = t - 4 - i * 22, k = during(u, 0, 14, 4) * (1 - 0.32f * i);
                    int to = i % 2 == 0 ? 1 : -1;
                    roll += to * 16 * k;
                    headRoll += to * 10 * k;
                    raise[to > 0 ? R : L] += 0.95f * k;
                    longer[to > 0 ? R : L] += 0.35f * k;
                    mouth = Math.max(mouth, k);
                    eyeX += to * 0.8f * k;
                    for (int j = 0; j < 3; j++) {
                        bitX[j] += to * 5 * (1 - 0.3f * i) * ring(u - 3 - j * 4, 9, 18);
                        bitLight[j] = Math.max(bitLight[j], 1 + 0.6f * during(u - j * 4, 0, 9, 3) * (1 - 0.3f * i));
                    }
                }
                headRoll -= 8 * during(t, 64, 82, 5);
            }
            case MOON_CALF -> {
                // Rocks its crescent like a cradle, and looks up through it.
                float k = during(t, 0, 80, 10);
                bit[0] += 26 * k * wave(t, 40);
                bitY[0] += 1.5f * k;
                roll -= 10 * k * wave(t, 40);
                headRoll -= 7 * k * wave(t - 4, 40);
                bitLight[0] = 1 + 0.35f * k * (0.5f + 0.5f * wave(t, 20));
                high *= 1 - 0.09f * k + 0.04f * k * wave(t, 20);
                eyeY -= 1.1f * k;
                eyeWide += 0.2f * k;
                lid = Math.min(lid, 1 - 0.95f * during(t, 60, 78, 6));
                paws(0.3f * k, 0);
                raise[L] -= 0.2f * k * wave(t, 40);
                raise[R] += 0.2f * k * wave(t, 40);
            }
            case LAST_ONE -> {
                // Tips its brim over whoever is beside it and holds a paw up under that, to keep the light off them.
                float k = during(t, 2, 84, 9);
                bit[0] += -22 * k;
                bitX[0] += 3 * k;
                roll += 10 * k;
                side += 0.06f * k;
                headRoll += 9 * k;
                raise[R] += k * (0.76f + 0.025f * wave(t, 20));
                longer[R] += 0.95f * k;
                reach[R] = 0.12f * k;
                eyeX = Mth.lerp(k, eyeX, 1);
                eyeY += 0.35f * k;
                lid = Math.min(lid, 1 - 0.45f * k);
                high *= 1 + 0.05f * k;
                light += 0.15f * k;
            }
        }
    }

    /** A small bright thing at a place in the cell, for t of so many ticks. */
    private void sparkle(float x, float y, float t, float lasts, int colour) {
        speck = 1;
        speckX = x;
        speckY = y;
        speckBig = 1.2f * Mth.sin(Mth.PI * Mth.clamp(t / lasts, 0.05f, 0.95f));
        speckColour = colour;
    }

    // ---- Acting out a want ----

    private void mime(Of o, float all) {
        // Room to play is wanted all about it and not at a spot, so that begins at once.
        if (o.arg == 0) all += OWN;
        float t = all % MIME, spot = Math.abs(o.spot) < 0.1f ? 1 : o.spot;
        int way = spot < 0 ? -1 : 1;
        // Its eyes go over in eight ticks, there and back. The last two seconds are a rest.
        float there = Math.max(during(t, 0, OWN, 8), during(t, ASK_ENDS - 2, MIME + 8, 8) * 0.8f);
        there = Math.max(there, during(t + MIME, MIME - 8, MIME + 8, 8) * 0.8f);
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
        if (o.arg >= 12) {
            icon = DimRaised.LESSON + o.arg - 11;
            iconX = 32 * way;
            iconDrawn = Mth.clamp((m + 3) / 13, 0, 1);
            iconLit = during(t, OWN, ASK_ENDS + 8, 4);
        }
        if (o.arg == 9 || o.arg == 10) {
            // The drawing stays up while it asks.
            drawn = Mth.clamp((m - 2) / 23, 0, 1);
            drawnLit = during(t, OWN, MIME - 3, 5) * (1.15f + 0.1f * wave(t, 18));
            drawnX = 32 * way * Mth.clamp(Math.abs(o.spot), 0.9f, 1.05f);
            drawnAs = o.arg == 9 ? -2 : 2;
        }
    }

    private void jumps(float hop, float on) {
        up += 0.32f * hop;
        high *= 1 + 0.1f * hop - (hop > 0 ? 0 : 0.2f * on);
        raise[L] += 0.5f * hop;
        raise[R] += 0.5f * hop;
        wick -= 10 * hop;
    }

    /** Leans in with its mouth open, and swells with it. */
    private void sips(float k, float m, int way) {
        k = Mth.clamp(k, 0, 1);
        bow += 13 * k;
        roll += way * 6 * k;
        mouth = Math.max(mouth, 0.9f * k);
        belly += 0.1f * k * (0.5f + 0.5f * wave(m, 6));
        eyeY += 0.4f * k;
        reach[L] = Math.max(reach[L], 0.6f * k);
        reach[R] = Math.max(reach[R], 0.6f * k);
    }

    /** Its own light goes out, and it feels its way with both paws and wide eyes. */
    private void gropes(float k, float m, int way) {
        light *= 1 - 0.8f * k;
        gutter *= 1 - 0.7f * k;
        eyeWide += 0.4f * k;
        eyeX = Mth.lerp(k, eyeX, wave(m, 14));
        for (int i = 0; i < 2; i++) {
            raise[i] += k * (0.45f + 0.2f * wave(m + i * 5, 10));
            longer[i] += 0.8f * k;
        }
        high *= 1 - 0.06f * k;
    }

    /** The middle of a want's acting: m runs from 0 to 44. */
    private void want(int want, float m, float on, int way) {
        switch (want) {
            case 0 -> {
                // No room! Shoves at the wall on one side and on the other, is squeezed thin between them, and then shows how much it would like: this much.
                float a = during(m, 0, 10, 2.5f), b = during(m, 9, 19, 2.5f), thin = during(m, 17, 29, 3), wide_ = during(m, 28, 45, 3);
                float shove = Math.max(0, wave(m, 4.5f));
                side += 0.13f * (b - a) + 0.012f * thin * wave(m, 2.4f);
                roll += 13 * (b - a) + (2 + 2 * shove) * (b - a);
                eyeX = Mth.lerp(Math.max(a, b), eyeX, b > a ? 1 : -1);
                raise[L] += 0.42f * a + 0.38f * thin;
                raise[R] += 0.42f * b + 0.38f * thin;
                longer[L] += (0.5f + 0.4f * shove) * a + 0.25f * thin;
                longer[R] += (0.5f + 0.4f * shove) * b + 0.25f * thin;
                grown -= 2 * thin;
                wide *= 1 - 0.16f * thin;
                high *= 1 + 0.1f * thin - 0.07f * wide_;
                lid = Math.min(lid, 1 - 0.7f * thin);
                raise[L] = Mth.lerp(wide_, raise[L], 0.5f + 0.06f * wave(m, 7));
                raise[R] = Mth.lerp(wide_, raise[R], 0.5f + 0.06f * wave(m, 7));
                longer[L] += 1.3f * wide_;
                longer[R] += 1.3f * wide_;
                eyeX = Mth.lerp(wide_, eyeX, 0);
                eyeWide += 0.35f * wide_;
                roll += 6 * wide_ * wave(m, 9);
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
                // Climbs a ladder, paw over paw, past the clouds and up to the ceiling. There it looks down, and clings on.
                float climb = Mth.clamp((m - 1) / 25, 0, 1), step = Mth.sin(climb * 4 * Mth.TWO_PI) * during(m, 1, 27, 3), there = during(m, 26, 45, 3);
                ladder = during(m, -1, 46, 3);
                climbed = 62 * climb + 1.2f * step;
                up += 0.27f * Mth.smoothstep(climb) * during(m, -1, 45, 3);
                high *= 1 - 0.27f * on;
                raise[L] = Mth.lerp(on, raise[L], 0.84f + 0.13f * step);
                raise[R] = Mth.lerp(on, raise[R], 0.84f - 0.13f * step);
                longer[L] += on * (0.35f + 0.35f * step);
                longer[R] += on * (0.35f - 0.35f * step);
                roll += 9 * step;
                headRoll -= 5 * step;
                eyeX *= 1 - on;
                eyeY = Mth.lerp(on, eyeY, Mth.lerp(there, -1.2f, 1.2f));
                eyeWide += 0.4f * there;
                side += 0.012f * there * wave(m, 2.6f);
                wick += 14 * there * wave(m, 5);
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
            // Your Dim, long or round, beside it: it draws that in the air there, and becomes it itself for a moment.
            case 9, 10 -> {
                int paw = way > 0 ? R : L;
                float line = during(m, 0, 27, 3), k = keys(m, 26, 0, 31, 2.2f, 40, 2, 45, 0);
                raise[paw] += line * (0.52f + 0.3f * wave(m - 7, 26));
                longer[paw] += line * 0.95f;
                eyeX = Mth.lerp(line, eyeX, way * 1.1f);
                eyeY = Mth.lerp(line, eyeY, 0.6f * wave(m + 6, 26));
                roll += way * 6 * line;
                grown += want == 9 ? -k : k;
                raise[L] += 0.3f * k;
                raise[R] += 0.3f * k;
            }
            case 11 -> {
                // Cups a pot in its paws, and then is the fern growing out of it: up from low down, and hanging over to both sides.
                float pot = during(m, 0, 14, 3), grow = keys(m, 13, 0, 25, 1, 40, 1, 44, 0);
                raise[L] += 0.12f * pot;
                raise[R] += 0.12f * pot;
                reach[L] = reach[R] = 0.6f * pot;
                eyeY += pot - 1.1f * during(m, 14, 26, 3);
                eyeX *= 1 - on;
                high *= keys(m, 0, 1, 6, 0.9f, 13, 0.68f, 25, 1.13f, 40, 1.08f, 44, 1);
                for (int i = 0; i < 2; i++) {
                    raise[i] += grow * keys(m, 14, 0.3f, 22, 0.95f, 27, 0.68f) + 0.05f * grow * wave(m + i * 4, 11);
                    longer[i] += 1.05f * grow;
                }
                wickHigh += 0.3f * grow;
                roll += 7 * grow * wave(m, 22);
            }
            // What a caller wants of a course before it will race: things to jump, to sip at, to grope through, and one of each. It is drawn in the cell that could have it.
            case 12 -> {
                float hop = Math.max(0, wave(m, 15));
                jumps(hop, on);
            }
            case 13 -> {
                sips(during(m, 3, 20, 3) + during(m, 23, 42, 3), m, way);
            }
            case 14 -> {
                gropes(on, m, way);
            }
            case 15 -> {
                jumps(Mth.sin(Mth.PI * Mth.clamp((m - 2) / 9, 0, 1)), on);
                sips(during(m, 11, 22, 2), m, way);
                float under = during(m, 22, 33, 3);
                raise[R] += 0.4f * under;
                reach[R] = 0.25f * under;
                lid = Math.min(lid, 1 - under);
                grown += under;
                up -= 0.2f * under;
                gropes(during(m, 33, 45, 2), m, way);
            }
            default -> { }
        }
    }
}
