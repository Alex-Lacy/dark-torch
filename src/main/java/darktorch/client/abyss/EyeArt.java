package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** An Ophan's eye, drawn in flat pixels on a surface: it turns to whoever is looking and now and then blinks. */
final class EyeArt {
    private EyeArt() {}

    private static final int BRONZE = 0xFF6B4A20, WHITE = 0xFFFFF4DA, AMBER = 0xFFF2A32C, DEEP = 0xFFB3611A, PUPIL = 0xFF120A08;

    /**
     * Draws an eye in the pose's own space, flat in x and y and facing +z, with half-width r. The pose must run from
     * the camera, so the way to the viewer can be read back out of it.
     */
    static void draw(PoseStack.Pose pose, VertexConsumer out, float r, double time, long hash, boolean follow) {
        Vector3f eye = new Matrix4f(pose.pose()).invert().transformPosition(new Vector3f());
        float d = Math.max(0.001f, eye.length()), lookX = follow ? Math.clamp(eye.x / d * 1.4f, -1, 1) : 0, lookY = follow ? Math.clamp(eye.y / d * 1.4f, -1, 1) : 0;
        double beat = (time + Math.floorMod(hash, 997)) % 110;
        float lid = beat < 3 ? 0.35f : beat < 5 ? 0.08f : beat < 8 ? 0.45f : 1;
        // Eight pixels wide, lens-shaped: rows get shorter toward the lids.
        float p = r / 4;
        int[] half = {2, 3, 4, 4, 3, 2};
        for (int row = 0; row < 6; row++) {
            float y0 = (row - 3) * p * lid, y1 = (row - 2) * p * lid;
            rect(pose, out, -(half[row] + 0.8f) * p, y0 - 0.5f * p, (half[row] + 0.8f) * p, y1 + 0.5f * p, 0.002f, BRONZE);
            rect(pose, out, -half[row] * p, y0, half[row] * p, y1, 0.004f, WHITE);
        }
        float ix = Math.round(lookX * 2.2f) * p, iy = Math.round(lookY * 1.2f) * p * lid;
        rect(pose, out, ix - 1.5f * p, iy - 2 * p * lid, ix + 1.5f * p, iy + 2 * p * lid, 0.006f, AMBER);
        rect(pose, out, ix - 2 * p, iy - 1 * p * lid, ix + 2 * p, iy + 1 * p * lid, 0.0061f, DEEP);
        rect(pose, out, ix - 1 * p, iy - 1 * p * lid, ix + 1 * p, iy + 1 * p * lid, 0.008f, PUPIL);
    }

    private static void rect(PoseStack.Pose pose, VertexConsumer out, float x0, float y0, float x1, float y1, float z, int colour) {
        out.addVertex(pose, x0, y0, z).setColor(colour);
        out.addVertex(pose, x1, y0, z).setColor(colour);
        out.addVertex(pose, x1, y1, z).setColor(colour);
        out.addVertex(pose, x0, y1, z).setColor(colour);
    }
}
