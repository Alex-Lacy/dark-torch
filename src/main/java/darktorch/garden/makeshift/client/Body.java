package darktorch.garden.makeshift.client;

import java.util.Arrays;
import net.minecraft.util.Mth;

/**
 * How one makeshift is held this instant. Everything is in pixels, 16 to a block, and degrees: x to its left, y up, z the way it faces. Poses
 * change this, and the renderer stacks the blocks from the bottom up, so however they squash they never overlap.
 */
public final class Body {
    public static final int FEET = 0, BELLY = 1, HEAD = 2;
    /** How big each block is drawn. */
    public static final float[] SIZE = {6, 6, 8};
    /** How long its two feet are, standing. */
    public static final float STUB = 2;
    /** How crookedly it is stacked: degrees, and pixels off the middle, the belly one way and the head the other and a little forward, so it shows from any side. */
    private static final float BELLY_TURNED = 5, HEAD_TURNED = 7, BELLY_OFF = 0.4f, HEAD_OFF = 0.5f;

    /** Forward of where it stands, with everything on it. */
    public float forward;
    /** Off the ground. */
    public float up;
    /** The whole of it, about its middle on the ground: leaning forward, and turned to its left. */
    public float lean, turn;
    /** The whole of it tipped over an edge, to its left, about a line this far to its left. */
    public float tip, edge;
    /** Poured forward: each pixel up is this many pixels further on. */
    public float pour;

    /** Each block: tall and wide (1 is as it is), air under it, moved aside and forward, and turned about the middle of its bottom. */
    public final float[] tall = new float[3], wide = new float[3], gap = new float[3], x = new float[3], z = new float[3], turned = new float[3], pitched = new float[3], rolled = new float[3];
    /** The block alone, without the dots, feet or mitts that go with it: moved up and forward, and how big about its own middle. */
    public final float[] offUp = new float[3], offOn = new float[3], size = new float[3];
    /** How big each is from front to back. At 1 it is as big that way as {@code wide} says. At anything else it is this, and {@code wide} is only from side to side. */
    public final float[] deep = new float[3];
    /** Not drawn just now. What is on it comes down onto what is under it, unless they are {@link #apart}. */
    public final boolean[] hidden = new boolean[3];
    /** Not a stack just now: each block's bottom is where {@link #bottom} says. Otherwise the renderer works that out. */
    public boolean apart;
    public final float[] bottom = new float[3];

    /**
     * How much it looks stacked by hand: 1 as it stands about, its belly turned one way and its head the other, 0 squared up. It is put on top of
     * everything else here, so a pose that wants it square only sets this.
     */
    public float askew;

    /**
     * The two feet, left then right: how long, moved forward, lifted, and swung about their tops, in degrees, with the tip going forward. Longer
     * than {@link #STUB} they thin into stilts.
     */
    public float stub;
    public final float[] stubZ = new float[2], stubUp = new float[2], stubLean = new float[2];

    /** The two mitts, left then right: 0 tucked against the belly, 1 out where {@code mittX, mittY, mittZ} say, from the middle of the belly. */
    public final float[] mittOut = new float[2], mittX = new float[2], mittY = new float[2], mittZ = new float[2];

    /** Where it looks, to its left and up, up to 1, and how far its dots are shut. */
    public float lookX, lookY, shut;
    /** How far each dot is shut besides, left then right, and how wide both go with surprise, 0 to 1: bigger both ways, and standing out from the face. */
    public final float[] shutEach = new float[2];
    public float dotsWide;
    /** How far a sprout of soot has come up out of its head, 0 to 1. */
    public float sprout;

    /** Standing. */
    public void stand() {
        forward = up = lean = turn = tip = edge = pour = lookX = lookY = shut = dotsWide = sprout = 0;
        for (float[] none : new float[][] {gap, offUp, offOn, x, z, turned, pitched, rolled, bottom, stubZ, stubUp, stubLean, mittOut, mittX, mittY, mittZ, shutEach}) Arrays.fill(none, 0);
        Arrays.fill(tall, 1);
        Arrays.fill(wide, 1);
        Arrays.fill(size, 1);
        Arrays.fill(deep, 1);
        Arrays.fill(hidden, false);
        apart = false;
        askew = 1;
        stub = STUB;
    }

    /** Squashes one block to this much of its height, and spreads it to keep it as big as it was. */
    public void squash(int block, float to) {
        tall[block] *= to;
        wide[block] /= Mth.sqrt(to);
        if (deep[block] != 1) deep[block] /= Mth.sqrt(to);
    }

    /** How big a block is from front to back, whichever way that was said. */
    public float through(int block) {
        return deep[block] == 1 ? wide[block] : deep[block];
    }

    public void squash(float to) {
        for (int i = 0; i < 3; i++) squash(i, to);
    }

    /** Set down by hand, a little crooked: {@code hand} is 1 or -1, for which way round. */
    void settle(int hand) {
        turned[BELLY] += BELLY_TURNED * askew * hand;
        turned[HEAD] -= HEAD_TURNED * askew * hand;
        x[BELLY] -= BELLY_OFF * askew * hand;
        z[BELLY] -= BELLY_OFF * askew;
        x[HEAD] += HEAD_OFF * askew * hand;
        z[HEAD] += HEAD_OFF * askew;
    }

    /** Where each block's bottom is, given which there are. */
    public void stack(boolean[] has) {
        if (apart) return;
        float y = up + stub;
        boolean first = true;
        for (int i = 0; i < 3; i++) {
            if (!has[i]) continue;
            if (hidden[i]) {
                bottom[i] = y;
                continue;
            }
            if (!first) y += gap[i];
            bottom[i] = y;
            y += SIZE[i] * tall[i];
            first = false;
        }
    }

    // ---- Shapes of movement, all from 0 to 1 ----

    /** How far {@code p} is from {@code a} to {@code b}. */
    public static float part(float p, float a, float b) {
        return Math.clamp((p - a) / (b - a), 0, 1);
    }

    public static float smooth(float t) {
        return t * t * (3 - 2 * t);
    }

    /** Quick, then slowing. */
    public static float out(float t) {
        return 1 - (1 - t) * (1 - t);
    }

    /** There and back. */
    public static float bump(float t) {
        return Mth.sin(t * Mth.PI);
    }

    public static float wave(float turns) {
        return Mth.sin(turns * Mth.TWO_PI);
    }
}
