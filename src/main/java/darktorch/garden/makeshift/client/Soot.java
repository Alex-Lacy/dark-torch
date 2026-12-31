package darktorch.garden.makeshift.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Mark;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/** The parts of a makeshift that are itself: its dots, its mitts, its feet and its mark. Sizes are in pixels. */
final class Soot {
    private Soot() {}

    // First draft by Opus: needs Astra review
    private static final Identifier SOOT = DarkTorchMod.id("textures/entity/garden_makeshift_soot.png");
    /** Where each stuff starts across the picture. Both are half of it wide. */
    private static final int DARK = 0, CREAM = 16;
    /** The picture's size, then the dots: their rims, how far they stand off the face, how high their middles are, and how far they go to look. */
    private static final float SHEET = 32, RIM = 0.5f, RAISED = 0.4f, LOW = 2.3f, LOOKS = 0.5f;
    /** Wide with surprise, a dot is half as wide again and half as tall again, and never less than this wide and tall. The two draw together, reach this far past the edges of the face, and stand this much further off it. */
    private static final float WIDER = 1.5f, WIDEST_LEAST = 2.2f, TALLEST_LEAST = 3.1f, TOGETHER = 0.4f, PAST = 0.4f, POPS = 0.7f;
    /** Shut, a dot is a line this tall. Wet, each runs this far down, one side further than the other. */
    private static final float LINE = 0.4f;
    private static final float[] RUNS = {1.3f, 0.9f};
    /** The star some have in one dot: how thick, how far its points reach, how long it takes to twinkle, and how big a dot has to be to hold a whole one. */
    private static final float GLINT = 0.28f, POINTS = 0.6f, TWINKLE = 50, ROOMY = 2;
    /** How thick the edge of its feet and mitts is in the dark, and the light at which it starts and at which it is all there. */
    private static final float EDGE = 0.3f, LIT = 10, GLOOM = 5;
    /** A mark: how wide and tall, and how high up the face it starts. */
    private static final float MARK_WIDE = 5, MARK_TALL = 3.5f, MARK_LOW = 4.45f;

    /** A sprout: how tall its stalk is and half how thick, how far each half of a leaf reaches, half how broad it is, and how thick. */
    private static final float SPROUT = 3, STALK = 0.4f, LEAF = 1.4f, BROAD = 0.8f, THICK = 0.8f;

    /** Its dots: the air between their rims, how wide and tall each is (left, then right), and how much higher the left one sits. */
    private static final float[][] SHAPES = {
            // A plain pair, two beads, two tall ones, two wide ones.
            {1, 1.5f, 2.5f, 1.5f, 2.5f, 0},
            {1, 1.1f, 1.1f, 1.1f, 1.1f, 0},
            {1, 1.1f, 3.2f, 1.1f, 3.2f, 0},
            {1, 2.25f, 1.4f, 2.25f, 1.4f, 0},
            // Two great round ones, a plain pair far apart, two beads far apart and crooked.
            {1, 2.25f, 2.75f, 2.25f, 2.75f, 0},
            {2, 1.4f, 2, 1.4f, 2, 0},
            {2, 1.1f, 1.1f, 1.1f, 1.1f, 0.75f},
            // Odd pairs: great and little, little and tall, wide and tall, tall ones crooked, squares crooked.
            {1, 2.25f, 2.75f, 1.1f, 1.1f, 0},
            {1, 1.1f, 1.1f, 1.25f, 3.2f, 0},
            {1, 2.25f, 1.4f, 1.1f, 3, 0},
            {2, 1.1f, 2.75f, 1.1f, 2.75f, 0.75f},
            {1, 1.9f, 1.9f, 1.9f, 1.9f, 0.75f}};

    /** On the front of a block this big, whose bottom middle the pose is at. */
    static void dots(PoseStack pose, SubmitNodeCollector to, int light, int shape, float size, Body b, float wet, boolean star, boolean starLast, float twinkle) {
        float[] s = SHAPES[Math.floorMod(shape, SHAPES.length)];
        float wide = b.dotsWide, face = size / 2, gap = Mth.lerp(wide, s[0], TOGETHER);
        float[] w2 = {Math.max(s[1] * WIDER, WIDEST_LEAST), Math.max(s[3] * WIDER, WIDEST_LEAST)};
        // No wider than there is room for.
        float fits = Math.min(1, (size + 2 * PAST - 4 * RIM - TOGETHER) / (w2[0] + w2[1]));
        float[] wides = {Mth.lerp(wide, s[1], w2[0] * fits), Mth.lerp(wide, s[3], w2[1] * fits)};
        float across = wides[0] + wides[1] + 4 * RIM + gap;
        to.submitCustomGeometry(pose, RenderTypes.entityCutout(SOOT), (p, out) -> {
            float left = across / 2;
            for (int k = 0; k < 2; k++) {
                float w = wides[k], full = Mth.lerp(wide, s[2 + k * 2], Math.max(s[2 + k * 2] * WIDER, TALLEST_LEAST)), open = full * (1 - b.shut - b.shutEach[k]);
                float cx = left - RIM - w / 2 + b.lookX * LOOKS, cy = LOW + (k == 0 ? s[5] : 0) - s[5] / 2 + b.lookY * LOOKS;
                left -= w + 2 * RIM + gap;
                // It swells upward where there is no more room below.
                cy = Mth.lerp(wide, cy, Math.max(cy, full / 2 + RIM));
                // Shut, it is a line on a bar.
                float h = Math.max(open, LINE), front = face + RAISED + POPS * wide;
                box(p, out, light, CREAM, cx - w / 2 - RIM, cy - h / 2 - RIM, face - 0.1f, cx + w / 2 + RIM, cy + h / 2 + RIM, front);
                box(p, out, light, DARK, cx - w / 2, cy - h / 2, face, cx + w / 2, cy + h / 2, front + 0.06f);
                if (wet > 0) for (int i = 0; i < 2; i++) {
                    float x = cx + (i == 0 ? 1 : -1) * (w / 2 - 0.25f), low = cy - h / 2 - RUNS[(i + k) % 2] * wet;
                    box(p, out, light, DARK, x - 0.25f, low, face, x + 0.25f, cy - h / 2, front + 0.08f);
                }
                // Somebody who has stood in a summit, and in the other dot, in the last.
                if ((k == 1 ? star : starLast) && open > 0.8f) {
                    // Up in its corner, where light would catch it, and clear of the middle so that it's never a pupil.
                    float fit = Math.clamp(Math.min(w, h) / ROOMY, 0.5f, 1), far = fit * POINTS * (0.8f + 0.2f * Body.wave(twinkle / TWINKLE)), thin = GLINT / 2 * (0.4f + 0.6f * fit), x = cx - w / 2 + POINTS * 0.8f * fit, y = cy + h / 2 - POINTS * 0.8f * fit;
                    box(p, out, light, CREAM, x - far, y - thin, front, x + far, y + thin, front + 0.12f);
                    box(p, out, light, CREAM, x - thin, y - far, front, x + thin, y + far, front + 0.12f);
                }
            }
        });
    }

    // First draft by Opus: needs Astra review
    /** A stalk with a leaf to each side, that far up out of the top of a block this big. */
    static void sprout(PoseStack pose, SubmitNodeCollector to, int light, float up, float size) {
        float top = size + SPROUT * up, leaf = LEAF * up, broad = BROAD * up, thick = THICK * up;
        nub(pose, to, light, -STALK, size, -STALK, STALK, top - thick, STALK);
        // Each leaf goes up a step on its way out, the one a little higher than the other.
        for (int side = -1; side <= 1; side += 2) {
            float low = top - 2 * thick - (side < 0 ? 0 : 0.4f * up), a = side * (STALK - 0.1f), b = side * (STALK + leaf), c = side * (STALK + 2 * leaf);
            nub(pose, to, light, Math.min(a, b), low, -broad, Math.max(a, b), low + thick, broad);
            nub(pose, to, light, Math.min(b, c) - (side < 0 ? 0 : 0.3f), low + thick * 0.7f, -broad, Math.max(b, c) + (side < 0 ? 0.3f : 0), low + thick * 1.7f, broad);
        }
    }

    // First draft by Opus: needs Astra review
    static Identifier picture(Mark mark) {
        return DarkTorchMod.id("textures/entity/garden_makeshift_mark_" + mark.id() + ".png");
    }

    /** On its brow, above its dots. */
    static void mark(PoseStack pose, SubmitNodeCollector to, int light, Mark mark, float size) {
        if (mark == Mark.NONE) return;
        float z = size / 2 + 0.06f, wide = MARK_WIDE / 2, low = MARK_LOW, high = MARK_LOW + MARK_TALL;
        to.submitCustomGeometry(pose, RenderTypes.entityCutout(picture(mark)), (p, out) -> {
            corner(p, out, light, -wide, low, z, 0, 1, 0, 0, 1);
            corner(p, out, light, wide, low, z, 1, 1, 0, 0, 1);
            corner(p, out, light, wide, high, z, 1, 0, 0, 0, 1);
            corner(p, out, light, -wide, high, z, 0, 0, 0, 0, 1);
        });
    }

    /** A block of soot from corner to corner. Where there is little light it has a thin cream edge, or it would be black on black. */
    static void nub(PoseStack pose, SubmitNodeCollector to, int light, float x0, float y0, float z0, float x1, float y1, float z1) {
        to.submitCustomGeometry(pose, RenderTypes.entityCutout(SOOT), (p, out) -> box(p, out, light, DARK, x0, y0, z0, x1, y1, z1));
        float e = EDGE * gloom(light);
        // A little bigger and inside out, so that whichever way it is seen only its outline shows.
        if (e > 0) to.submitCustomGeometry(pose, RenderTypes.entityCutoutCull(SOOT), (p, out) -> box(p, out, light, CREAM, x1 + e, y1 + e, z1 + e, x0 - e, y0 - e, z0 - e));
    }

    /** 0 where it is light enough to see soot by, 1 where it isn't, by the light of the place and the time of day. */
    private static float gloom(int light) {
        ClientLevel level = Minecraft.getInstance().level;
        int by = Math.max(LightCoordsUtil.block(light), LightCoordsUtil.sky(light) - (level == null ? 0 : level.getSkyDarken()));
        return Math.clamp((LIT - by) / (LIT - GLOOM), 0, 1);
    }

    /** From corner to corner. With the first corner the greater one, it is inside out. */
    private static void box(PoseStack.Pose p, VertexConsumer out, int light, int stuff, float x0, float y0, float z0, float x1, float y1, float z1) {
        float w = Math.abs(x1 - x0), h = Math.abs(y1 - y0), d = Math.abs(z1 - z0);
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
