package darktorch.garden.goat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.garden.goat.GoatPost;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The knots on a fold post, a goat to a side, and under each its record cut into the wood. */
final class PostRenderer implements BlockEntityRenderer<GoatPost.Knotted, PostRenderer.State> {
    /** Cuts to a side, at most, and to a column. */
    private static final int CUTS = 16, COLUMN = 8;
    private static final float PIXEL = 1 / 16f, OUT = 2 * PIXEL + 0.004f;
    private final Identifier red, white, notch;

    static final class State extends BlockEntityRenderState {
        final int[] knots = new int[3], cuts = new int[3];
        final Direction[] sides = new Direction[3];
    }

    PostRenderer() {
        red = art("knot_red");
        white = art("knot_white");
        notch = art("notch");
    }

    private static Identifier art(String name) {
        return DarkTorchMod.id("textures/block/garden_goat_" + name + ".png");
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(GoatPost.Knotted k, State s, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaks) {
        BlockEntityRenderer.super.extractRenderState(k, s, partial, camera, breaks);
        for (int i = 0; i < 3; i++) {
            s.knots[i] = k.knot(i);
            s.cuts[i] = Math.min(CUTS, k.notches(i));
            s.sides[i] = GoatPost.side(k.getBlockState(), i);
        }
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector to, CameraRenderState camera) {
        for (int i = 0; i < 3; i++) {
            if (s.knots[i] == GoatPost.NONE) continue;
            int cuts = s.cuts[i], light = s.lightCoords;
            pose.pushPose();
            pose.translate(0.5f, 0, 0.5f);
            // Drawn on the south side, and turned to its own.
            pose.rotate(Axis.YP.rotationDegrees(-s.sides[i].toYRot()));
            if (s.knots[i] != GoatPost.LOOSE) to.submitCustomGeometry(pose, RenderTypes.entityCutout(s.knots[i] == GoatPost.WHITE ? white : red), (p, out) -> knot(p, out, light));
            if (cuts > 0) to.submitCustomGeometry(pose, RenderTypes.entityCutout(notch), (p, out) -> {
                for (int c = 0; c < cuts; c++) {
                    float x = c < COLUMN ? -1.6f : 0.3f, y = 7.2f - (c % COLUMN) * 0.8f;
                    face(p, out, x, y - 0.65f, x + 1.3f, y, OUT, 5 / 16f, 7 / 16f, 11 / 16f, 10 / 16f, light);
                }
            });
            pose.popPose();
        }
    }

    /** A bow tied round the post, that stands out from the wood and hangs a little over its edges. Seen from behind too, past those edges. */
    private static void knot(PoseStack.Pose p, VertexConsumer out, int light) {
        face(p, out, -3.4f, 7.6f, 3.4f, 15.6f, OUT + 0.7f * PIXEL, 3 / 16f, 3 / 16f, 12 / 16f, 14 / 16f, light);
    }

    /** Facing south, in pixels. */
    private static void face(PoseStack.Pose p, VertexConsumer out, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int light) {
        corner(p, out, x0 * PIXEL, y0 * PIXEL, z, u0, v1, light, 0, 0, 1);
        corner(p, out, x1 * PIXEL, y0 * PIXEL, z, u1, v1, light, 0, 0, 1);
        corner(p, out, x1 * PIXEL, y1 * PIXEL, z, u1, v0, light, 0, 0, 1);
        corner(p, out, x0 * PIXEL, y1 * PIXEL, z, u0, v0, light, 0, 0, 1);
    }

    private static void corner(PoseStack.Pose p, VertexConsumer out, float x, float y, float z, float u, float v, int light, float nx, float ny, float nz) {
        out.addVertex(p, x, y, z).setColor(1f, 1f, 1f, 1f).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, nx, ny, nz);
    }
}
