package darktorch.garden.makeshift.play.client.more;

import static darktorch.garden.makeshift.client.Body.*;
import static darktorch.garden.makeshift.play.client.Hold.*;
import static darktorch.garden.makeshift.play.client.more.FamiliesOnePoses.*;

import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.play.more.LooseSlump;
import darktorch.garden.makeshift.walk.more.LoosePour;

/** Sand and earth: it falls into a heap and heaps itself up out of it. */
public final class LoosePoses {
    private LoosePoses() {}

    /** Low, and heaped, and when in the cycle each is. */
    private static final float LOW = 0.7f, HEAPED = 1.25f, SUNK = 0.45f, UP = 0.62f, STILL = 0.75f;
    /** Pixels further on for each pixel up, as it pours. */
    private static final float POURS = 0.45f;
    /** How flat it is on the ground, knocked, and just after something has gone over it. */
    private static final float FLAT = 0.42f, PRESSED = 0.32f;

    public static final WalkPose WALK = LoosePoses::pours;
    private static final float STRIDE = new LoosePour().stride;

    private static void pours(Body b, float p, WalkPose.Going g) {
        float w = g.walking(), sinks = smooth(part(p, 0, SUNK)) * (1 - smooth(part(p, SUNK, UP)));
        b.forward = STRIDE * smooth(part(p, 0.08f, UP));
        b.squash(some(w, keys(p, 0, 1, SUNK, LOW, UP, HEAPED, STILL, 1)));
        // Leaning on as it goes, and square again by the time it is heaped.
        b.pour = POURS * bump(part(p, 0.05f, UP)) * w;
        b.stub *= 1 - 0.8f * sinks * w;
        b.squash(1 - 0.4f * bump(part(g.landed(), 0, 8)));
    }

    /** Down to {@code flat}, and up again, a little too far. */
    private static void slumps(Body b, float t, float down, float rises, float ends, float flat) {
        float tall = keys(t, 0, 1, down, flat, rises, flat, rises + (ends - rises) * 0.6f, 1.1f, ends, 1);
        b.squash(tall);
        b.stub *= Math.clamp((tall - flat) / (1 - flat), 0, 1);
        float lies = held(t, 0, down, rises, ends);
        b.askew *= 1 - 0.6f * lies;
        b.shut = 0;
        // On top of the heap, its dots look about as if nothing had happened.
        b.lookY = Math.max(b.lookY, 0.4f * lies);
    }

    public static void pat(Body b, float t) {
        slumps(b, t, 5, 13, 28, 0.5f);
    }

    public static void knocked(Body b, float t) {
        still(b);
        float on = 1 - part(t, LooseSlump.LIES - 1, LooseSlump.LIES);
        slumps(b, t, LooseSlump.DROPS, LooseSlump.LIES - LooseSlump.RISES, LooseSlump.LIES, FLAT);
        b.lookX = 0.8f * wave(t / 26) * held(t, 8, 12, 24, 30) * on;
    }

    /** Flat already, it is pressed a little flatter, and its dots go up after whoever went over. */
    static void slidOver(Body b, float t) {
        still(b);
        float tall = keys(t, 0, FLAT, 4, PRESSED, 10, FLAT, LooseSlump.LIES - LooseSlump.RISES, FLAT, LooseSlump.LIES - 3, 1.1f, LooseSlump.LIES, 1);
        b.squash(tall);
        b.stub *= Math.clamp((tall - FLAT) / (1 - FLAT), 0, 1);
        b.shut = 0;
        b.lookY = held(t, 0, 3, 20, 30);
        b.dotsWide = held(t, 0, 3, 14, 22);
    }

    /** Down, and up as high as it can make itself, to get onto something. */
    static void gathers(Body b, float t) {
        still(b);
        b.squash(keys(t, 0, 1, 7, LOW, 16, HEAPED, 20, 1));
        b.lookY = Math.max(b.lookY, held(t, 0, 4, 15, 20));
    }

    /** A flat pile, then a tall one that quivers, and settles. */
    static void heap(Body b, float t, float light) {
        float high = 1.12f + 0.13f * Math.min(1, light * 1.5f), low = 0.35f + 0.12f * (1 - light), tall = keys(t, 0, 1, 12, low, 28, high, 36, high, 44, 1);
        b.squash(tall);
        b.squash(1 + 0.05f * wave(t / 3) * held(t, 27, 29, 34, 38));
        b.stub *= Math.clamp((tall - low) / (1 - low), 0, 1);
        b.up += 3 * light * bump(part(t, 22, 32));
        b.shut *= 1 - held(t, 8, 12, 16, 20);
        mitts(b, held(t, 20, 27, 35, 42), 6, 5, 0);
    }
}
