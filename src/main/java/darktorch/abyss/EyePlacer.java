package darktorch.abyss;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

/**
 * Where the flat eyes go on a body (abyss-eyes-spec.md section 1, AL 23 December): each eye gets a random spot on a face of one of
 * the body's boxes, picked by the face's area, a random angle up to 90 degrees each way, one of the variations (a single eye or a
 * group, which is placed as a whole), a size, and 1 in 20 is in the off colour. It keeps its radius inside its face, so it
 * never folds over an edge, and at least 0.92 of the two radii from every eye already placed anywhere on the body. Numbers are the
 * ones in the pictures AL saw (concept-sheets/eye-mockup-source/index4.html, infest). After 400 tries in a row without room the body
 * is full and further eyes do nothing; the spec's "about 30" filled a body to only about half what the pictures showed. The layout comes from a seed, so every side places them alike and a new eye
 * never moves the old ones. Sizes are in skin pixels.
 */
public final class EyePlacer {
    private EyePlacer() {}

    public static final int TRIES = 400, PLAIN = 0, HALF = 2, SHUT = 3;
    static final float APART = 0.92f;

    /**
     * A face of a box, in its part's own pixels: a corner, the two edges from it (unit length), its size along them, its outward
     * normal, and how far out the skin's outer layer stands. Rest is where the same corner and edges are with the body at rest,
     * to keep eyes on different parts apart. Tag names what it belongs to (the drawing side uses it to find the part again).
     */
    public record Face(int tag, Vector3f o, Vector3f u, Vector3f v, float w, float h, Vector3f n, float out, Vector3f ro, Vector3f ru, Vector3f rv, boolean face) {
        float area() {
            return w * h;
        }

        Vector3f at(float a, float b) {
            return new Vector3f(o).add(new Vector3f(u).mul(a)).add(new Vector3f(v).mul(b));
        }

        Vector3f restAt(float a, float b) {
            return new Vector3f(ro).add(new Vector3f(ru).mul(a)).add(new Vector3f(rv).mul(b));
        }
    }

    /**
     * One eye in a variation: where it sits from the variation's middle and how big it is, in the variation's radius, and which column
     * of the eye sheet it's drawn from. A group (a few small ones, one big one and a crowd, a stack) has several; each blinks by itself.
     */
    public record Member(float dx, float dy, float scale, int cell) {}

    /**
     * A way an eye can look. It takes one spot, one angle and one spacing radius as a whole. Weight is how often it's picked; sizes are
     * the radius in skin pixels, small from and to, then large from and to, and large is how often it's large. This list is data:
     * Visual's agreed sheet replaces it (AL, 2 January: each variation replaces the single eye at its spot).
     */
    public record Variation(String name, float weight, float[] sizes, float large, List<Member> members) {
        static Variation single(String name, float weight, int cell) {
            return new Variation(name, weight, SIZES, 0.3f, List.of(new Member(0, 0, 1, cell)));
        }
    }

    /** The sizes in the pictures AL saw: small from, small to, large from, large to. */
    public static final float[] SIZES = {1.5f, 2.2f, 2.5f, 3.3f};

    /** Until the new sheet is agreed: the eleven single eyes of the 23 December sheet, a third of them plain. */
    public static final List<Variation> FIRST = List.of(Variation.single("plain", 1 / 3f + 2 / 33f, PLAIN), Variation.single("wide", 2 / 33f, 1), Variation.single("half_asleep", 2 / 33f, HALF),
            Variation.single("shut", 2 / 33f, SHUT), Variation.single("slit", 2 / 33f, 4), Variation.single("goat", 2 / 33f, 5), Variation.single("two_pupils", 2 / 33f, 6), Variation.single("star", 2 / 33f, 7),
            Variation.single("blind", 2 / 33f, 8), Variation.single("bloodshot", 2 / 33f, 9), Variation.single("weeping", 2 / 33f, 10));

    /** The variations in use. Server and client must agree, so it changes only with the mod. */
    public static volatile List<Variation> variations = FIRST;

    /** One placed variation: its face (by index), where on the face, its angle in degrees, radius, which variation, whether it's the odd colour. */
    public record Eye(int face, float a, float b, float angle, float r, int variation, boolean odd, long hash) {
        public Variation kind() {
            List<Variation> all = variations;
            return all.get(Math.min(variation, all.size() - 1));
        }
    }

    private static int pick(List<Variation> all, RandomSource r) {
        float total = 0;
        for (Variation v : all) total += v.weight();
        float t = r.nextFloat() * total;
        for (int i = 0; i < all.size(); i++) if ((t -= all.get(i).weight()) <= 0) return i;
        return all.size() - 1;
    }

    /** The first eyes of a body with this seed, as many as fit, up to most. */
    public static List<Eye> layout(List<Face> faces, long seed, int most) {
        List<Variation> kinds = variations;
        List<Eye> eyes = new ArrayList<>();
        List<Vector3f> where = new ArrayList<>();
        RandomSource r = RandomSource.create(seed);
        for (int k = 0; k < most; k++) {
            Eye placed = null;
            Vector3f at = null;
            // Each try is a new eye: its size, look and spot are drawn again, so a large one that won't fit doesn't stop a small one.
            for (int t = 0; t < TRIES && placed == null; t++) {
                int variation = pick(kinds, r);
                Variation kind = kinds.get(variation);
                float[] sizes = kind.sizes();
                boolean large = r.nextFloat() < kind.large();
                float radius = large ? sizes[2] + r.nextFloat() * (sizes[3] - sizes[2]) : sizes[0] + r.nextFloat() * (sizes[1] - sizes[0]);
                boolean odd = r.nextInt(20) == 0;
                float angle = (r.nextFloat() * 2 - 1) * 90, margin = radius, total = 0;
                for (Face f : faces) if (f.w >= 2 * margin && f.h >= 2 * margin) total += f.area();
                if (total <= 0) continue;
                float pick = r.nextFloat() * total;
                int fi = -1;
                for (int i = 0; i < faces.size(); i++) {
                    Face f = faces.get(i);
                    if (f.w < 2 * margin || f.h < 2 * margin) continue;
                    fi = i;
                    pick -= f.area();
                    if (pick <= 0) break;
                }
                Face f = faces.get(fi);
                float a = margin + r.nextFloat() * (f.w - 2 * margin), b = margin + r.nextFloat() * (f.h - 2 * margin);
                if (f.face && overFace(f.at(a, b), radius)) continue;
                Vector3f rest = f.restAt(a, b);
                boolean room = true;
                for (int i = 0; i < eyes.size() && room; i++) if (where.get(i).distance(rest) < APART * (eyes.get(i).r() + radius)) room = false;
                if (room) {
                    placed = new Eye(fi, a, b, angle, radius, variation, odd, seed * 1_000_003L + k);
                    at = rest;
                }
            }
            // No room after all those tries: the body is full, and further eyes do nothing.
            if (placed == null) break;
            eyes.add(placed);
            where.add(at);
        }
        return eyes;
    }

    /** Whether an eye there would cover the face's own eyes, on the front of a humanoid head (head pixels, y down, eyes at rows 4 and 5). */
    static boolean overFace(Vector3f at, float r) {
        float dx = Math.max(0, Math.abs(at.x) - 3.2f), dy = Math.max(0, Math.max(-4.2f - at.y, at.y + 2.8f));
        return dx * dx + dy * dy < r * r;
    }

    // ---- The player's body ----

    /** The player's six parts, in the order HumanoidModel names them: head, body, right arm, left arm, right leg, left leg. */
    public static final int HEAD = 0, BODY = 1, RIGHT_ARM = 2, LEFT_ARM = 3, RIGHT_LEG = 4, LEFT_LEG = 5;

    private static final List<Face> WIDE = player(false), SLIM = player(true);

    /** The player's faces, for wide or slim arms. */
    public static List<Face> playerFaces(boolean slim) {
        return slim ? SLIM : WIDE;
    }

    /** The faces of the player's boxes that show: no undersides, no tops but the head's and the shoulders'. */
    private static List<Face> player(boolean slim) {
        List<Face> out = new ArrayList<>();
        float aw = slim ? 3 : 4;
        // part, pivot, box min, box size, outer layer
        float[][] parts = {
                {HEAD, 0, 0, 0, -4, -8, -4, 8, 8, 8, 0.5f},
                {BODY, 0, 0, 0, -4, 0, -2, 8, 12, 4, 0.25f},
                {RIGHT_ARM, -5, 2, 0, -aw + 1, -2, -2, aw, 12, 4, 0.25f},
                {LEFT_ARM, 5, 2, 0, -1, -2, -2, aw, 12, 4, 0.25f},
                {RIGHT_LEG, -1.9f, 12, 0, -2, 0, -2, 4, 12, 4, 0.25f},
                {LEFT_LEG, 1.9f, 12, 0, -2, 0, -2, 4, 12, 4, 0.25f}};
        for (float[] p : parts) {
            int part = (int) p[0];
            Vector3f pivot = new Vector3f(p[1], p[2], p[3]), min = new Vector3f(p[4], p[5], p[6]), size = new Vector3f(p[7], p[8], p[9]);
            boolean top = part == HEAD || part == RIGHT_ARM || part == LEFT_ARM;
            box(out, part, pivot, min, size, p[10], top, part == HEAD);
        }
        return List.copyOf(out);
    }

    /** A box's faces: front (-z), back (+z), the two sides, and the top (-y) if it shows. */
    public static void box(List<Face> out, int tag, Vector3f pivot, Vector3f min, Vector3f size, float over, boolean top, boolean head) {
        Vector3f max = new Vector3f(min).add(size);
        Vector3f X = new Vector3f(1, 0, 0), Y = new Vector3f(0, 1, 0), Z = new Vector3f(0, 0, 1);
        add(out, tag, pivot, new Vector3f(min.x, min.y, min.z), X, Y, size.x, size.y, new Vector3f(0, 0, -1), over, head);
        add(out, tag, pivot, new Vector3f(min.x, min.y, max.z), X, Y, size.x, size.y, new Vector3f(0, 0, 1), over, false);
        add(out, tag, pivot, new Vector3f(min.x, min.y, min.z), Z, Y, size.z, size.y, new Vector3f(-1, 0, 0), over, false);
        add(out, tag, pivot, new Vector3f(max.x, min.y, min.z), Z, Y, size.z, size.y, new Vector3f(1, 0, 0), over, false);
        if (top) add(out, tag, pivot, new Vector3f(min.x, min.y, min.z), X, Z, size.x, size.z, new Vector3f(0, -1, 0), over, false);
    }

    private static void add(List<Face> out, int tag, Vector3f pivot, Vector3f o, Vector3f u, Vector3f v, float w, float h, Vector3f n, float over, boolean face) {
        out.add(new Face(tag, o, u, v, w, h, n, over, new Vector3f(o).add(pivot), u, v, face));
    }

    /** How many eyes fit on a player with this seed (wide arms): past it, no more grow. */
    public static int fits(long seed) {
        return layout(WIDE, seed, AbyssEyes.MOST).size();
    }
}
