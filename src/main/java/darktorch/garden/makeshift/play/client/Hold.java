package darktorch.garden.makeshift.play.client;

import static darktorch.garden.makeshift.client.Body.*;

import darktorch.garden.makeshift.client.Body;
import java.util.Arrays;
import net.minecraft.util.Mth;

/** Ways of holding a makeshift that the poses of play share. */
public final class Hold {
    private Hold() {}

    /** Half as wide as a block is, in pixels. */
    private static final float HALF = 3.5f;

    /** Stood still, whatever its walk was doing with it. It goes on looking where it was. */
    public static void still(Body b) {
        b.forward = b.up = b.lean = b.turn = b.tip = b.edge = b.pour = 0;
        for (float[] none : new float[][] {b.gap, b.x, b.z, b.turned, b.pitched, b.rolled, b.bottom, b.stubZ, b.stubUp}) Arrays.fill(none, 0);
        Arrays.fill(b.tall, 1);
        Arrays.fill(b.wide, 1);
        Arrays.fill(b.deep, 1);
        Arrays.fill(b.hidden, false);
        b.apart = false;
        b.stub = STUB;
    }

    /** One mitt out by this much: to its left, up from the middle of its belly, and forward. */
    public static void mitt(Body b, int which, float out, float x, float y, float z) {
        b.mittOut[which] = out;
        b.mittX[which] = which == 0 ? x : -x;
        b.mittY[which] = y;
        b.mittZ[which] = z;
    }

    public static void mitts(Body b, float out, float x, float y, float z) {
        mitt(b, 0, out, x, y, z);
        mitt(b, 1, out, x, y, z);
    }

    /** Both mitts over its dots, however squashed it is already. */
    public static void covers(Body b, float out) {
        mitts(b, out, 1.7f, 3 * b.tall[BELLY] + 2.6f * b.tall[HEAD], 5);
    }

    /** Tipped over by this many degrees, on its face if more than none and its back if less, without going into the ground. */
    public static void falls(Body b, float degrees) {
        float s = Mth.sin(degrees * Mth.DEG_TO_RAD);
        b.lean += degrees;
        for (int i = 0; i < 3; i++) b.z[i] -= HALF * s;
    }

    /** 0, up to 1 between {@code a} and {@code b}, and back to 0 between {@code c} and {@code d}. */
    public static float held(float t, float a, float b, float c, float d) {
        return smooth(part(t, a, b)) * (1 - smooth(part(t, c, d)));
    }

    /** A shake that dies away. */
    public static float shake(float t, float every, float lasts) {
        return wave(t / every) * (1 - part(t, 0, lasts));
    }
}
