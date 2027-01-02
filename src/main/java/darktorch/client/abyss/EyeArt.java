package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/** An Ophan's eye, built out of pixels on a surface: it turns to whoever is looking and now and then blinks. */
final class EyeArt {
    private EyeArt() {}

    /** The looks an eye can have. The round one is the usual. */
    enum Look {
        /** Painted flat, for where a round one won't fit: a black outline, gold leaf and a pinprick pupil. */
        ICON,
        /** A real one: a wet ball bulging from its socket, bloodshot, turning under heavy lids the colour of whatever it sits in. */
        BALL;

        /** Which one is used; -Ddarktorch.eyes=icon shows the flat one everywhere, and all shows both side by side. */
        static final String CHOSEN = System.getProperty("darktorch.eyes", "ball");

        static Look of(long place) {
            return CHOSEN.equals("all") ? values()[Math.floorMod(place, values().length)] : valueOf(CHOSEN.toUpperCase(java.util.Locale.ROOT));
        }
    }

    private static final int LEAF = 0xE2AE48, LINE = 0x140C08, IVORY = 0xF4E6C4, BONE = 0xD9C39A, BLOOD = 0xA8382A, AMBER = 0xF0A02A, DEEP = 0x8E3F10, ODD = 0x9CC8E8, ODD_DEEP = 0x3C6488, PUPIL = 0x0A0506;

    /** Lids to match the wheels, Chokmah's grey creatures, and skin. */
    static final int WHEEL = 0x4A5672, GREY = 0x8492AE, SKIN = 0x8A5A44;

    /**
     * Draws an eye in the pose's own space, facing +z, with half-width r. The pose must run from the camera, so the way
     * to the viewer can be read back out of it. The lids are lit as their surroundings are; the eye itself always shows.
     */
    static void draw(PoseStack.Pose pose, VertexConsumer out, Look look, float r, double time, long hash, boolean follow, int lids, int light) {
        draw(pose, out, look, r, time, hash, follow ? Vec3.ZERO : null, lids, light);
    }

    /** As above, shut for good (a closed lid, which stays), or with the odd iris: pale where the rest are amber. */
    static void draw(PoseStack.Pose pose, VertexConsumer out, Look look, float r, double time, long hash, boolean follow, int lids, int light, boolean shut, boolean odd) {
        if (!shut && !odd) {
            draw(pose, out, look, r, time, hash, follow, lids, light);
            return;
        }
        int lidColour = shade(lids, 0.65f + 0.35f * Math.max(LightCoordsUtil.block(light), LightCoordsUtil.sky(light)) / 15f);
        Vector3f eye = new Matrix4f(pose.pose()).invert().transformPosition(new Vector3f());
        float d = Math.max(0.001f, eye.length()), x = follow ? eye.x / d : 0, y = follow ? eye.y / d : 0;
        float lid = shut ? 0 : lid(time, hash);
        int iris = odd ? ODD : AMBER, deep = odd ? ODD_DEEP : DEEP;
        switch (look) {
            case ICON -> icon(pose, out, r, x, y, lid);
            case BALL -> ball(pose, out, r, x, y, lid, lidColour, iris, deep);
        }
    }

    /** As above, but looking at something: a place measured from the camera, or null to look at nothing. */
    static void draw(PoseStack.Pose pose, VertexConsumer out, Look look, float r, double time, long hash, @Nullable Vec3 at, int lids, int light) {
        int lidColour = shade(lids, 0.65f + 0.35f * Math.max(LightCoordsUtil.block(light), LightCoordsUtil.sky(light)) / 15f);
        Vector3f eye = new Matrix4f(pose.pose()).invert().transformPosition(at == null ? new Vector3f() : at.toVector3f());
        float d = Math.max(0.001f, eye.length()), x = at != null ? eye.x / d : 0, y = at != null ? eye.y / d : 0;
        switch (look) {
            case ICON -> icon(pose, out, r, x, y, lid(time, hash));
            case BALL -> ball(pose, out, r, x, y, lid(time, hash), lidColour);
        }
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
                double u = (i + 0.5) / n * 2 - 1, v = (j + 0.5) / n * 2 - 1, almond = 0.44 * (1 - Math.pow(Math.abs(u), 1.7)), open = almond * Math.max(lid, 0.02), line = almond + 0.12;
                int c;
                if (Math.abs(v) < open) {
                    double a = Math.hypot(u - lookX * 0.42, v - lookY * 0.16);
                    c = a < 0.09 ? PUPIL : a < 0.27 ? LEAF : a < 0.36 ? DEEP : a < 0.44 ? LINE : IVORY;
                } else if (Math.abs(v) < line) c = Math.abs(v) > line - 0.12 ? LINE : LEAF;
                else continue;
                cell(pose, out, (float) (u * r), (float) (v * r), r / n, 0.002f, 0.002f, c, 1);
            }
    }

    /** A ball in a socket, stepped like everything else here. */
    private static void ball(PoseStack.Pose pose, VertexConsumer out, float r, float lookX, float lookY, float lid, int lids) {
        ball(pose, out, r, lookX, lookY, lid, lids, AMBER, DEEP);
    }

    private static void ball(PoseStack.Pose pose, VertexConsumer out, float r, float lookX, float lookY, float lid, int lids, int iris, int deep) {
        int n = 22;
        double gx = lookX * 0.8, gy = lookY * 0.7, gz = Math.sqrt(1 - gx * gx - gy * gy);
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                double u = (i + 0.5) / n * 2 - 1, v = (j + 0.5) / n * 2 - 1, q = u * u + v * v;
                if (q > 1) continue;
                double w = Math.sqrt(1 - q), z = w * 0.55, open = (0.5 - 0.36 * u * u) * lid, light = 0.5 + 0.5 * Math.clamp(-0.35 * u + 0.6 * v + 0.6 * w, 0, 1);
                int c;
                if (v > open || v < -open) {
                    c = Math.abs(v > 0 ? v - open : -v - open) < 0.1 ? shade(lids, 0.5f) : lids;
                    z += 0.1;
                } else {
                    double a = Math.acos(Math.clamp(u * gx + v * gy + w * gz, -1, 1));
                    // Blood in the white, thickest at the corners.
                    boolean vein = a > 0.5 && Math.sin(Math.atan2(v, u) * 13 + q * 6) > 1.25 - q;
                    c = a < 0.11 ? PUPIL : a < 0.25 ? iris : a < 0.34 ? deep : a < 0.42 ? LINE : vein ? BLOOD : q > 0.72 ? BONE : IVORY;
                    if (Math.hypot(u + 0.2, v - 0.2) < 0.07) {
                        c = 0xFFFFFF;
                        light = 1;
                    }
                }
                cell(pose, out, (float) (u * r), (float) (v * r), r / n, -0.35f * r, (float) (Math.floor(z * n / 2) * 2 / n * r) + 0.004f, c, (float) light);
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
        darktorch.client.Shaders.finish(out.addVertex(pose, x0, y0, z0).setColor(c));
        darktorch.client.Shaders.finish(out.addVertex(pose, x1, y1, z1).setColor(c));
        darktorch.client.Shaders.finish(out.addVertex(pose, x2, y2, z2).setColor(c));
        darktorch.client.Shaders.finish(out.addVertex(pose, x3, y3, z3).setColor(c));
    }
}
