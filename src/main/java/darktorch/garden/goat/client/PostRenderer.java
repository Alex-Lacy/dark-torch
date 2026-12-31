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
    /** The kid's own blanket, for when it's lying over the post. */
    private final net.minecraft.client.model.geom.ModelPart blanket;
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/garden/goat/garden_goat_kid.png");
    private static final Identifier[] BANDS = {band("front"), band("middle"), band("back")};
    /** Of a knot that belongs to one with the bell on. */
    private static final int GREY = 0xFF8E8C88;

    private static Identifier band(String at) {
        return DarkTorchMod.id("textures/entity/garden/goat/garden_goat_kid_band_" + at + ".png");
    }

    static final class State extends BlockEntityRenderState {
        final int[] knots = new int[GoatPost.KNOTS * 2], cuts = new int[GoatPost.KNOTS];
        final Direction[] sides = new Direction[GoatPost.KNOTS];
        java.util.List<Integer> draped = java.util.List.of();
    }

    PostRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context context) {
        blanket = context.bakeLayer(KidRenderer.LAYER).createPartLookup().apply("blanket");
        blanket.setPos(0, 0, 0);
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
        s.draped = k.draped();
        for (int i = 0; i < s.knots.length; i++) s.knots[i] = k.knot(i);
        for (int i = 0; i < GoatPost.KNOTS; i++) {
            s.cuts[i] = Math.min(CUTS, k.notches(i));
            s.sides[i] = GoatPost.side(k.getBlockState(), i);
        }
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector to, CameraRenderState camera) {
        if (!s.draped.isEmpty()) drapes(s, pose, to);
        for (int i = 0; i < GoatPost.KNOTS; i++) {
            int foot = s.knots[i + GoatPost.KNOTS];
            if (foot != GoatPost.NONE && foot != GoatPost.LOOSE) {
                int light = s.lightCoords, tint = foot == GoatPost.WHITE ? -1 : GREY;
                pose.pushPose();
                pose.translate(0.5f, 0, 0.5f);
                pose.rotate(Axis.YP.rotationDegrees(-s.sides[i].toYRot()));
                to.submitCustomGeometry(pose, RenderTypes.entityCutout(white), (p, out) -> face(p, out, -2.4f, 0, 2.4f, 5.6f, OUT + 0.7f * PIXEL, 3 / 16f, 3 / 16f, 12 / 16f, 14 / 16f, light, tint));
                pose.popPose();
            }
            if (s.knots[i] == GoatPost.NONE) continue;
            // Closer together when there's a knot under them.
            float rise = foot == GoatPost.NONE ? 1 : 0.24f;
            int cuts = s.cuts[i], light = s.lightCoords;
            pose.pushPose();
            pose.translate(0.5f, 0, 0.5f);
            // Drawn on the south side, and turned to its own.
            pose.rotate(Axis.YP.rotationDegrees(-s.sides[i].toYRot()));
            if (s.knots[i] != GoatPost.LOOSE) to.submitCustomGeometry(pose, RenderTypes.entityCutout(s.knots[i] == GoatPost.WHITE ? white : red), (p, out) -> knot(p, out, light));
            if (cuts > 0) to.submitCustomGeometry(pose, RenderTypes.entityCutout(notch), (p, out) -> {
                for (int c = 0; c < cuts; c++) {
                    float x = c < COLUMN ? -1.6f : 0.3f, y = 7.2f - (c % COLUMN) * 0.8f * rise;
                    face(p, out, x, y - 0.65f * rise, x + 1.3f, y, OUT, 5 / 16f, 7 / 16f, 11 / 16f, 10 / 16f, light);
                }
            });
            pose.popPose();
        }
    }

    /** Hung over the top, a little askew, as she shrugged it off. */
    private void drapes(State s, PoseStack pose, SubmitNodeCollector to) {
        pose.pushPose();
        pose.translate(0.5f, 0.68f, 0.5f);
        pose.rotate(Axis.YP.rotationDegrees(24));
        pose.scale(-0.9f, -0.9f, 0.9f);
        to.submitModelPart(blanket, pose, RenderTypes.entityCutout(SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, null);
        for (int k = 0; k < 3; k++) to.order(1 + k).submitModelPart(blanket, pose, RenderTypes.entityTranslucent(BANDS[k]), s.lightCoords, OverlayTexture.NO_OVERLAY, null, 0xFF000000 | s.draped.get(k));
        pose.popPose();
    }

    /** A bow tied round the post, that stands out from the wood and hangs a little over its edges. Seen from behind too, past those edges. */
    private static void knot(PoseStack.Pose p, VertexConsumer out, int light) {
        face(p, out, -3.4f, 7.6f, 3.4f, 15.6f, OUT + 0.7f * PIXEL, 3 / 16f, 3 / 16f, 12 / 16f, 14 / 16f, light);
    }

    /** Facing south, in pixels. */
    private static void face(PoseStack.Pose p, VertexConsumer out, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int light) {
        face(p, out, x0, y0, x1, y1, z, u0, v0, u1, v1, light, -1);
    }

    private static void face(PoseStack.Pose p, VertexConsumer out, float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1, int light, int tint) {
        corner(p, out, x0 * PIXEL, y0 * PIXEL, z, u0, v1, light, tint, 0, 0, 1);
        corner(p, out, x1 * PIXEL, y0 * PIXEL, z, u1, v1, light, tint, 0, 0, 1);
        corner(p, out, x1 * PIXEL, y1 * PIXEL, z, u1, v0, light, tint, 0, 0, 1);
        corner(p, out, x0 * PIXEL, y1 * PIXEL, z, u0, v0, light, tint, 0, 0, 1);
    }

    private static void corner(PoseStack.Pose p, VertexConsumer out, float x, float y, float z, float u, float v, int light, int tint, float nx, float ny, float nz) {
        out.addVertex(p, x, y, z).setColor(tint).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, nx, ny, nz);
    }
}
