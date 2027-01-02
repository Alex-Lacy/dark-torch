package darktorch.abyss;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

/**
 * Where the flat eyes go on a body (abyss-eyes-spec.md section 1, AL 23 December): each eye gets a random spot on a face of one of
 * the body's boxes, picked by the face's area, a random angle up to 90 degrees each way, one of the variations (a single eye or a
 * group, which is placed as a whole), a size, and 1 in 20 is in the off colour. Its middle keeps half a pixel inside its face, and
 * what hangs over folds round the corner, as in the sheets AL picked; it keeps 0.92 of the two reaches from every eye on the body. Numbers are the
 * ones in the pictures AL saw (concept-sheets/eye-mockup-source/index4.html, infest). After 400 tries in a row without room the body
 * is full and further eyes do nothing; the spec's "about 30" filled a body to only about half what the pictures showed. The layout comes from a seed, so every side places them alike and a new eye
 * never moves the old ones. Sizes are in skin pixels.
 */
public final class EyePlacer {
    private EyePlacer() {}

    public static final int TRIES = 400, OPEN = 0, HALF = 1, SHUT = 2, ODD = 3;
    static final float APART = 0.92f;
    /** How near a face's edge an eye's middle may be, in pixels: the rest of it folds round the corner onto the next face. */
    public static final float EDGE = 0.5f;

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
     * A way an eye can look: a single eye or a group, which takes one spot, one angle and one spacing radius as a whole (AL, 2 January).
     * Rows are its pieces on the eye sheet, each drawn in its own place in the cell, so laid on one another they make the group; each
     * piece blinks by itself. Sizes are half the cell, in skin pixels, small from and to and large from and to; large is how often it's
     * large. Reach is how far the drawing goes from the middle, as a share of the half cell: size times reach keeps it apart from others.
     * Read from data/darktorch/eyes/flat_eyes.json (Visual's sheet), so the list can be swapped.
     */
    public record Variation(String name, float weight, int[] rows, float reach, float[] small, float[] large, float largeShare) {}

    /** Once a body is nearly full, small single eyes fill it in: the first eight, this small. */
    /** The fill: small single eyes, drawn from these variations (Plain twice over), for the gaps once a body is nearly full. */
    static final int[] FILLERS = {0, 0, 1, 2, 4, 5, 6, 7};
    static final float[] FILL = {1.5f, 2.5f};

    public static final List<Variation> variationsFromFile = read();

    /** The variations in use. Server and client must agree, so it changes only with the mod (tests may swap it). */
    public static volatile List<Variation> variations = variationsFromFile;

    private static List<Variation> read() {
        try (var in = EyePlacer.class.getResourceAsStream("/data/darktorch/eyes/flat_eyes.json")) {
            var all = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonArray();
            List<Variation> out = new ArrayList<>();
            for (var e : all) {
                var o = e.getAsJsonObject();
                var rows = o.getAsJsonArray("rows");
                int[] r = new int[rows.size()];
                for (int i = 0; i < r.length; i++) r[i] = rows.get(i).getAsInt();
                out.add(new Variation(o.get("name").getAsString(), o.get("weight").getAsFloat(), r, o.get("reach").getAsFloat(), pair(o, "small"), pair(o, "large"), o.get("large_share").getAsFloat()));
            }
            return List.copyOf(out);
        } catch (Exception x) {
            throw new IllegalStateException("Dark Torch couldn't read its eye variations", x);
        }
    }

    private static float[] pair(com.google.gson.JsonObject o, String key) {
        var a = o.getAsJsonArray(key);
        return new float[] {a.get(0).getAsFloat(), a.get(1).getAsFloat()};
    }

    /** One placed variation: its face (by index), where on the face, its angle in degrees, size (half the cell), which variation, and whether it's the odd colour. */
    public record Eye(int face, float a, float b, float angle, float r, int variation, boolean odd, long hash) {
        public Variation kind() {
            List<Variation> all = variations;
            return all.get(Math.min(variation, all.size() - 1));
        }

        /** How far it reaches, for keeping others away. */
        public float spread() {
            return r * kind().reach();
        }
    }

    private static int pick(List<Variation> all, int upTo, RandomSource r) {
        float total = 0;
        for (int i = 0; i < upTo; i++) total += all.get(i).weight();
        float t = r.nextFloat() * total;
        for (int i = 0; i < upTo; i++) if ((t -= all.get(i).weight()) <= 0) return i;
        return upTo - 1;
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
                // After half the tries, only small single eyes, to fill the gaps.
                boolean fill = t >= TRIES / 2;
                int variation = fill ? Math.min(FILLERS[r.nextInt(FILLERS.length)], kinds.size() - 1) : pick(kinds, kinds.size(), r);
                Variation kind = kinds.get(variation);
                float[] sizes = fill ? FILL : r.nextFloat() < kind.largeShare() ? kind.large() : kind.small();
                float radius = sizes[0] + r.nextFloat() * (sizes[1] - sizes[0]), spread = radius * kind.reach();
                boolean odd = r.nextInt(20) == 0;
                float angle = (r.nextFloat() * 2 - 1) * 90, margin = EDGE, total = 0;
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
                // Nothing much wider than its face: it may fold round the edges, not swallow the box.
                if (radius > 0.75f * Math.min(f.w, f.h) + 1.2f) continue;
                float a = margin + r.nextFloat() * (f.w - 2 * margin), b = margin + r.nextFloat() * (f.h - 2 * margin);
                if (f.face && overFace(f.at(a, b), spread)) continue;
                Vector3f rest = f.restAt(a, b);
                boolean room = true;
                for (int i = 0; i < eyes.size() && room; i++) if (where.get(i).distance(rest) < APART * (eyes.get(i).spread() + spread)) room = false;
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
