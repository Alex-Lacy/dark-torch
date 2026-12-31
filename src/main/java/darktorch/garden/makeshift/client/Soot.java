package darktorch.garden.makeshift.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Mark;
import java.util.Locale;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/** The parts of a makeshift that are itself: its dots, its mitts, its feet and its mark. Sizes are in pixels. */
final class Soot {
    private Soot() {}

    // First draft by Opus: needs Astra review
    private static final Identifier SOOT = DarkTorchMod.id("textures/entity/garden_makeshift_soot.png");
    /** Where each stuff starts across the picture. Both are half of it wide. */
    private static final int DARK = 0, CREAM = 16;
    /** The picture's size, then the dots: their rims, how far they stand off the face, how high their middles are, and how far they go to look. */
    private static final float SHEET = 32, RIM = 0.5f, RAISED = 0.25f, LOW = 2.25f, LOOKS = 0.5f;

    /** Its dots: the air between their rims, how wide and tall each is (left, then right), and how much higher the left one sits. */
    private static final float[][] SHAPES = {
            {1, 1.5f, 2.5f, 1.5f, 2.5f, 0},
            {1, 1.25f, 1.75f, 1.25f, 1.75f, 0},
            {1, 1.25f, 3.25f, 1.25f, 3.25f, 0},
            {1, 2, 1.75f, 2, 1.75f, 0},
            {2, 1.25f, 2.5f, 1.25f, 2.5f, 0},
            {2, 1.25f, 1.75f, 1.25f, 1.75f, 0.5f},
            {1, 1.5f, 2.5f, 1.5f, 2.5f, 0.5f},
            {1, 1.25f, 1.75f, 1.5f, 3, 0},
            {1, 2, 2.5f, 1.25f, 1.75f, 0},
            {2, 1.25f, 3.25f, 1.25f, 1.75f, 0},
            {1, 2, 1.75f, 1.25f, 3, 0.5f},
            {2, 1.25f, 1.25f, 1.25f, 1.25f, 0}};

    /** On the front of a block this big, whose bottom middle the pose is at. */
    static void dots(PoseStack pose, SubmitNodeCollector to, int light, int shape, float size, Body b, boolean wet) {
        float[] s = SHAPES[Math.floorMod(shape, SHAPES.length)];
        float face = size / 2, across = s[1] + s[3] + 4 * RIM + s[0], x = across / 2, mid = LOW;
        to.submitCustomGeometry(pose, RenderTypes.entityCutout(SOOT), (p, out) -> {
            float left = x;
            for (int k = 0; k < 2; k++) {
                float w = s[1 + k * 2], h = s[2 + k * 2] * (1 - b.shut), cx = left - RIM - w / 2 + b.lookX * LOOKS, cy = mid + (k == 0 ? s[5] : 0) + b.lookY * LOOKS;
                left -= w + 2 * RIM + s[0];
                // Shut, it is a line on a bar.
                h = Math.max(h, 0.4f);
                box(p, out, light, CREAM, cx - w / 2 - RIM, cy - h / 2 - RIM, face - 0.1f, cx + w / 2 + RIM, cy + h / 2 + RIM, face + RAISED);
                box(p, out, light, DARK, cx - w / 2, cy - h / 2, face, cx + w / 2, cy + h / 2, face + RAISED + 0.06f);
                // Wet, it runs.
                if (wet) box(p, out, light, DARK, cx - w / 2 + 0.2f, cy - h / 2 - 1.1f, face, cx - w / 2 + 0.7f, cy - h / 2, face + RAISED + 0.08f);
            }
        });
    }

    static void mark(PoseStack pose, SubmitNodeCollector to, int light, Mark mark, float size) {
        if (mark == Mark.NONE) return;
        float z = size / 2 + 0.06f, wide = 3.5f * 5 / 7, low = size - 5.05f;
        to.submitCustomGeometry(pose, RenderTypes.entityCutout(DarkTorchMod.id("textures/entity/garden_makeshift_mark_" + mark.name().toLowerCase(Locale.ROOT) + ".png")), (p, out) -> {
            corner(p, out, light, wide, low, z, 0, 1, 0, 0, 1);
            corner(p, out, light, -wide, low, z, 1, 1, 0, 0, 1);
            corner(p, out, light, -wide, low + 5, z, 1, 0, 0, 0, 1);
            corner(p, out, light, wide, low + 5, z, 0, 0, 0, 0, 1);
        });
    }

    /** A block of soot from corner to corner. */
    static void nub(PoseStack pose, SubmitNodeCollector to, int light, float x0, float y0, float z0, float x1, float y1, float z1) {
        to.submitCustomGeometry(pose, RenderTypes.entityCutout(SOOT), (p, out) -> box(p, out, light, DARK, x0, y0, z0, x1, y1, z1));
    }

    private static void box(PoseStack.Pose p, VertexConsumer out, int light, int stuff, float x0, float y0, float z0, float x1, float y1, float z1) {
        float w = x1 - x0, h = y1 - y0, d = z1 - z0;
        side(p, out, light, stuff, w, h, 0, 0, 1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        side(p, out, light, stuff, w, h, 0, 0, -1, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
        side(p, out, light, stuff, d, h, 1, 0, 0, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
        side(p, out, light, stuff, d, h, -1, 0, 0, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        side(p, out, light, stuff, w, d, 0, 1, 0, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
        side(p, out, light, stuff, w, d, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
    }

    /** Two texels to a pixel. */
    private static void side(PoseStack.Pose p, VertexConsumer out, int light, int stuff, float w, float h, float nx, float ny, float nz, float... at) {
        float u0 = (stuff + 1) / SHEET, u1 = u0 + w * 2 / SHEET, v0 = 1 / SHEET, v1 = v0 + h * 2 / SHEET;
        corner(p, out, light, at[0], at[1], at[2], u0, v1, nx, ny, nz);
        corner(p, out, light, at[3], at[4], at[5], u1, v1, nx, ny, nz);
        corner(p, out, light, at[6], at[7], at[8], u1, v0, nx, ny, nz);
        corner(p, out, light, at[9], at[10], at[11], u0, v0, nx, ny, nz);
    }

    private static void corner(PoseStack.Pose p, VertexConsumer out, int light, float x, float y, float z, float u, float v, float nx, float ny, float nz) {
        out.addVertex(p, x, y, z).setColor(1f, 1f, 1f, 1f).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, nx, ny, nz);
    }
}
