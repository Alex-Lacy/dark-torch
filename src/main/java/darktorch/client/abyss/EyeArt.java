package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** An Ophan's eye, built out of pixels on a surface: it turns to whoever is looking and now and then blinks. */
final class EyeArt {
    private EyeArt() {}

    /** The looks an eye can have, until one is settled on. */
    enum Look {
        /** Painted flat, like the eyes on an old icon: gold leaf, a black outline and a pinprick pupil. */
        ICON,
        /** A real one: a wet ball bulging from its socket, bloodshot, turning under heavy lids. */
        BALL,
        /** No white and no lids: rings of fire turning one inside another, round a point of light that's looking at you. */
        RINGS,
        /** One great eye and a crowd of little ones round it, all blinking out of step. */
        MANY;

        /** Which one is used; running with -Ddarktorch.eyes=all shows them side by side. */
        static final String CHOSEN = System.getProperty("darktorch.eyes", "ball");

        static Look of(long place) {
            return CHOSEN.equals("all") ? values()[Math.floorMod(place, values().length)] : valueOf(CHOSEN.toUpperCase(java.util.Locale.ROOT));
        }
    }

    private static final int LEAF = 0xE2AE48, SHADE = 0x8A5B1E, LINE = 0x140C08, IVORY = 0xF4E6C4, BONE = 0xD9C39A, BLOOD = 0xA8382A, AMBER = 0xF0A02A, DEEP = 0x8E3F10, PUPIL = 0x0A0506, LID = 0x4A3420, FOLD = 0x2A1C12;

    /**
     * Draws an eye in the pose's own space, facing +z, with half-width r. The pose must run from the camera, so the way
     * to the viewer can be read back out of it.
     */
    static void draw(PoseStack.Pose pose, VertexConsumer out, Look look, float r, double time, long hash, boolean follow) {
        Vector3f eye = new Matrix4f(pose.pose()).invert().transformPosition(new Vector3f());
        float d = Math.max(0.001f, eye.length()), x = follow ? eye.x / d : 0, y = follow ? eye.y / d : 0;
        switch (look) {
            case ICON -> icon(pose, out, r, x, y, lid(time, hash));
            case BALL -> ball(pose, out, 0, 0, r, 22, x, y, lid(time, hash));
            case RINGS -> rings(pose, out, r, x, y, time + Math.floorMod(hash, 997));
            case MANY -> {
                ball(pose, out, 0, 0, r * 0.58f, 14, x, y, lid(time, hash));
                for (int k = 0; k < 8; k++) {
                    double a = (k + 0.35 * unit(hash, k)) / 8 * Math.PI * 2, far = r * (0.84 + 0.1 * unit(hash, k + 8));
                    // The small ones are a moment behind the great one, and never blink together.
                    ball(pose, out, (float) (Math.cos(a) * far), (float) (Math.sin(a) * far), r * (0.18f + 0.09f * unit(hash, k + 16)), 9, x, y, lid(time * (0.8 + 0.5 * unit(hash, k + 24)), hash + k * 131));
                }
            }
        }
    }

    private static float unit(long hash, int n) {
        return ((hash + n * 0x9E3779B97F4A7C15L) * 0xBF58476D1CE4E5B9L >>> 40) / (float) (1 << 24);
    }

    /** How far open the lids are: a slow blink every five seconds or so. */
    private static float lid(double time, long hash) {
        double beat = (time + Math.floorMod(hash, 997)) % 110;
        return beat < 3 ? 0.4f : beat < 5 ? 0 : beat < 9 ? 0.5f : 1;
    }

    private static void icon(PoseStack.Pose pose, VertexConsumer out, float r, float lookX, float lookY, float lid) {
        int n = 24;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                double u = (i + 0.5) / n * 2 - 1, v = (j + 0.5) / n * 2 - 1, almond = 0.38 * (1 - Math.pow(Math.abs(u) / 0.84, 1.7)), open = almond * Math.max(lid, 0.02), line = almond + 0.12;
                int c;
                if (Math.abs(v) < open) {
                    double a = Math.hypot(u - lookX * 0.42, v - lookY * 0.16);
                    c = a < 0.09 ? PUPIL : a < 0.27 ? LEAF : a < 0.36 ? DEEP : a < 0.44 ? LINE : IVORY;
                } else if (Math.abs(v) < line) c = Math.abs(v) > line - 0.12 ? LINE : LEAF;
                else {
                    // Rays stand round it, and a brow line over it.
                    double t = Math.atan2(v * 1.25, u) / Math.PI * 10, off = Math.abs(t - Math.round(t));
                    double out2 = Math.hypot(u, v * 1.25);
                    if (off > 0.26 || out2 > (Math.floorMod(Math.round(t), 2) == 0 ? 1 : 0.84) || out2 < 0.5 || Math.abs(v) < line + 0.08) continue;
                    c = Math.floorMod(Math.round(t), 2) == 0 ? LEAF : SHADE;
                }
                cell(pose, out, (float) (u * r), (float) (v * r), r / n, 0.002f, 0.002f, c, 1);
            }
    }

    /** A ball in a socket, stepped like everything else here, at x, y on the surface. */
    private static void ball(PoseStack.Pose pose, VertexConsumer out, float x, float y, float r, int n, float lookX, float lookY, float lid) {
        double gx = lookX * 0.8, gy = lookY * 0.7, gz = Math.sqrt(1 - gx * gx - gy * gy);
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                double u = (i + 0.5) / n * 2 - 1, v = (j + 0.5) / n * 2 - 1, q = u * u + v * v;
                if (q > 1) continue;
                double w = Math.sqrt(1 - q), z = w * 0.55, open = (0.5 - 0.36 * u * u) * lid, light = 0.5 + 0.5 * Math.clamp(-0.35 * u + 0.6 * v + 0.6 * w, 0, 1);
                int c;
                if (v > open || v < -open) {
                    c = Math.abs(v > 0 ? v - open : -v - open) < 0.1 ? FOLD : LID;
                    z += 0.1;
                } else {
                    double a = Math.acos(Math.clamp(u * gx + v * gy + w * gz, -1, 1));
                    // Blood in the white, thickest at the corners.
                    boolean vein = n > 9 && a > 0.5 && Math.sin(Math.atan2(v, u) * 13 + q * 6) > 1.25 - q;
                    double pupil = n > 9 ? 0.11 : 0.26, iris = n > 9 ? 0.34 : 0.6;
                    c = a < pupil ? PUPIL : a < iris - 0.09 ? AMBER : a < iris ? DEEP : a < iris + 0.08 ? LINE : vein ? BLOOD : q > 0.72 ? BONE : IVORY;
                    if (n > 9 && Math.hypot(u + 0.2, v - 0.2) < 0.07) {
                        c = 0xFFFFFF;
                        light = 1;
                    }
                }
                cell(pose, out, x + (float) (u * r), y + (float) (v * r), r / n, 0, (float) (Math.floor(z * n / 2) * 2 / n * r) + 0.004f, c, (float) light);
            }
    }

    private static void rings(PoseStack.Pose pose, VertexConsumer out, float r, float lookX, float lookY, double time) {
        int n = 24;
        // In place of a blink they draw in to a point and open again.
        double beat = time % 160, wide = beat < 14 ? 0.35 + 0.65 * Math.abs(beat - 7) / 7 : 1;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                double u = (i + 0.5) / n * 2 - 1, v = (j + 0.5) / n * 2 - 1;
                if (u * u + v * v > 1) continue;
                int c = 0x080507;
                // Each ring sits deeper than the last, so they slide over each other as you pass: you look down into it.
                for (int k = 0; k < 4; k++) {
                    double deep = k * 0.11, a = u - lookX * deep, b = v - lookY * deep, far = Math.hypot(a, b) / wide, at = 0.88 - k * 0.22, turn = Math.atan2(b, a) + time * (k % 2 == 0 ? 0.02 : -0.028) * (1 + k * 0.4);
                    if (k == 3) {
                        if (far < 0.13) c = 0xFFFBE6;
                    } else if (Math.abs(far - at) < 0.062 && Math.sin(turn * (3 - k)) > -0.86) c = k == 0 ? 0xB4471A : k == 1 ? 0xF0962C : 0xFFDD82;
                }
                cell(pose, out, (float) (u * r), (float) (v * r), r / n, 0.002f, 0.002f, c, 1);
            }
    }

    /** One pixel, half as wide as h, standing out as far as z from a surface at z0. */
    private static void cell(PoseStack.Pose pose, VertexConsumer out, float x, float y, float h, float z0, float z, int rgb, float light) {
        int c = shade(rgb, light), side = shade(rgb, light * 0.72f);
        quad(pose, out, x - h, y - h, z, x + h, y - h, z, x + h, y + h, z, x - h, y + h, z, c);
        if (z - z0 < 0.005f) return;
        quad(pose, out, x - h, y - h, z0, x - h, y - h, z, x - h, y + h, z, x - h, y + h, z0, side);
        quad(pose, out, x + h, y - h, z, x + h, y - h, z0, x + h, y + h, z0, x + h, y + h, z, side);
        quad(pose, out, x - h, y - h, z0, x + h, y - h, z0, x + h, y - h, z, x - h, y - h, z, side);
        quad(pose, out, x - h, y + h, z, x + h, y + h, z, x + h, y + h, z0, x - h, y + h, z0, c);
    }

    private static int shade(int rgb, float by) {
        return 0xFF000000 | (int) ((rgb >> 16 & 255) * by) << 16 | (int) ((rgb >> 8 & 255) * by) << 8 | (int) ((rgb & 255) * by);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer out, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int c) {
        out.addVertex(pose, x0, y0, z0).setColor(c);
        out.addVertex(pose, x1, y1, z1).setColor(c);
        out.addVertex(pose, x2, y2, z2).setColor(c);
        out.addVertex(pose, x3, y3, z3).setColor(c);
    }
}
