package darktorch.client.raziel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import darktorch.raziel.RazielBlock;
import darktorch.raziel.RazielBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * What moves and glows on the Book of Raziel: the letters on the tablet, the two crossed rings, and the eye. The glow is
 * drawn here at full brightness and not by the block's model, because the mod paints block faces black inside an abyssal
 * core, where a machine with the Book in it may well stand.
 */
final class RazielRenderer implements BlockEntityRenderer<RazielBlockEntity, RazielRenderer.State> {
    private static final Identifier EYE = texture("eye"), LETTERS = texture("letters"), RING = texture("ring");
    private static final float PX = 1 / 16f;
    private static final float EYE_HEIGHT = 26 * PX, EYE_HALF = 3.2f * PX;
    private static final int SIDES = 32;
    /** Rows of letters on the tablet's face, and in the texture, which holds the face twice over so that it can scroll. */
    private static final float FACE_LOW = 9 * PX, FACE_HIGH = 19 * PX, FACE_HALF = 4 * PX, FACE_OUT = 1.5f * PX + 0.004f;

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath("darktorch_raziel", "textures/entity/raziel/" + name + ".png");
    }

    static final class State extends BlockEntityRenderState {
        float facing, open, turn, glow, pupil, scroll, thrown;
        /** How far the eye has turned from straight ahead to you. */
        float follow;
        Vec3 toCamera = Vec3.ZERO;
    }

    RazielRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(RazielBlockEntity b, State s, float partial, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(b, s, partial, camera, breaking);
        s.facing = b.getBlockState().getValue(RazielBlock.FACING).toYRot();
        s.open = Mth.lerp(partial, b.openO, b.open);
        s.turn = Mth.lerp(partial, b.turnO, b.turn);
        s.glow = Mth.lerp(partial, b.glowO, b.glow);
        s.thrown = b.thrown(partial);
        s.pupil = Mth.lerp(partial, b.pupilO, b.pupil);
        // The letters run with the rings, and stand still when he is only watching.
        s.scroll = b.mood() == RazielBlockEntity.Mood.ANSWERING ? s.turn / 360f * 2f % 1f : 0f;
        s.toCamera = camera.subtract(Vec3.atLowerCornerOf(b.getBlockPos()).add(0.5, EYE_HEIGHT, 0.5));
        double far = RazielBlockEntity.follows();
        s.follow = (float) Mth.clamp((far + 1.5 - s.toCamera.length()) / 1.5, 0, 1) * s.open;
    }

    @Override
    public AABB getRenderBoundingBox(RazielBlockEntity b) {
        return new AABB(b.getBlockPos()).expandTowards(0, 1.2, 0).inflate(1);
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5f, 0f, 0.5f);
        Quaternionf front = new Quaternionf().rotationY(-s.facing * Mth.DEG_TO_RAD);
        int glow = (int) (255 * Mth.clamp(s.glow, 0f, 1f));
        if (glow > 2) collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(LETTERS), (p, vc) -> {
            float v = s.scroll * 0.5f;
            for (int side = 1; side >= -1; side -= 2) {
                Quaternionf q = side == 1 ? front : new Quaternionf(front).rotateY(Mth.PI);
                quad(p, vc, q, new Vector3f(-FACE_HALF, FACE_LOW, FACE_OUT), new Vector3f(FACE_HALF, FACE_LOW, FACE_OUT), new Vector3f(FACE_HALF, FACE_HIGH, FACE_OUT),
                        new Vector3f(-FACE_HALF, FACE_HIGH, FACE_OUT), 0, 1, v + 0.5f, v, glow << 24 | 0xFFFFFF, LightCoordsUtil.FULL_BRIGHT);
            }
        });

        pose.translate(0f, EYE_HEIGHT, 0f);
        float turn = s.turn * Mth.DEG_TO_RAD;
        Quaternionf outer = new Quaternionf(front).rotateY(turn).rotateZ(0.42f).rotateX(Mth.HALF_PI);
        Quaternionf inner = new Quaternionf(front).rotateY(-turn).rotateZ(-0.42f).rotateX(Mth.HALF_PI).rotateY(0.6f).rotateX(Mth.HALF_PI * 0.6f);
        // The metal itself, in whatever light there is, then its glow over that.
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(RING), (p, vc) -> {
            ring(p, vc, outer, 6 * PX, 0.5f * PX, 0xFFFFFFFF, s.lightCoords);
            ring(p, vc, inner, 4.5f * PX, 0.5f * PX, 0xFFFFFFFF, s.lightCoords);
        });
        if (glow > 2) collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(RING), (p, vc) -> {
            ring(p, vc, outer, 6 * PX, 0.53f * PX, glow << 24 | 0xFFFFFF, LightCoordsUtil.FULL_BRIGHT);
            ring(p, vc, inner, 4.5f * PX, 0.53f * PX, glow << 24 | 0xFFFFFF, LightCoordsUtil.FULL_BRIGHT);
        });

        // A seal breaking: each ring throws off rings of light that widen and fade.
        if (s.thrown > 0 && s.thrown < 1) collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(RING), (p, vc) -> {
            for (int i = 0; i < 3; i++) {
                float t = s.thrown * 1.3f - i * 0.15f;
                if (t <= 0 || t >= 1) continue;
                float out = (6 + 17 * (1 - (1 - t) * (1 - t))) * PX;
                int light = (int) (230 * (1 - t)) << 24 | 0xBFDCFF;
                ring(p, vc, outer, out, 0.35f * PX, light, LightCoordsUtil.FULL_BRIGHT);
                ring(p, vc, inner, out * 0.8f, 0.35f * PX, light, LightCoordsUtil.FULL_BRIGHT);
            }
        });

        // Straight ahead, or at you when you are near.
        Quaternionf look = new Quaternionf(front);
        if (s.toCamera.lengthSqr() > 0.01) {
            float yaw = (float) Math.atan2(s.toCamera.x, s.toCamera.z), pitch = (float) -Math.atan2(s.toCamera.y, s.toCamera.horizontalDistance());
            look.slerp(new Quaternionf().rotationYXZ(yaw, pitch, 0f), s.follow);
        }
        float open = Math.max(0.05f, s.open);
        int light = s.glow > 0.02f ? LightCoordsUtil.FULL_BRIGHT : s.lightCoords;
        int lid = s.glow > 0.02f ? (int) (255 * Math.max(0.35f, s.glow)) << 24 | 0xFFFFFF : 0xFF16306B;
        var type = s.glow > 0.02f ? RenderTypes.entityTranslucentEmissive(EYE) : RenderTypes.entityCutout(EYE);
        collector.submitCustomGeometry(pose, type, (p, vc) -> {
            for (int side = 1; side >= -1; side -= 2) {
                // It narrows whole, so half shut it still has its lids. The back looks the same, so it is an eye from everywhere.
                Quaternionf q = side == 1 ? look : new Quaternionf(look).rotateY(Mth.PI);
                float h = EYE_HALF * open;
                quad(p, vc, q, new Vector3f(-EYE_HALF, -h, 0.01f), new Vector3f(EYE_HALF, -h, 0.01f), new Vector3f(EYE_HALF, h, 0.01f), new Vector3f(-EYE_HALF, h, 0.01f),
                        0f, 0.5f, 1f, 0f, lid, light);
                if (s.open < 0.2f) continue;
                float w = EYE_HALF * s.pupil;
                quad(p, vc, q, new Vector3f(-w, -h, 0.02f), new Vector3f(w, -h, 0.02f), new Vector3f(w, h, 0.02f), new Vector3f(-w, h, 0.02f), 0.5f, 1f, 1f, 0f, lid, light);
            }
        });
        pose.popPose();
    }

    /** A square-edged hoop in the xz plane, turned by {@code q}. */
    private static void ring(PoseStack.Pose p, VertexConsumer vc, Quaternionf q, float radius, float half, int argb, int light) {
        float[][] corners = {{radius - half, -half}, {radius + half, -half}, {radius + half, half}, {radius - half, half}};
        for (int k = 0; k < SIDES; k++) {
            float a0 = k * Mth.TWO_PI / SIDES, a1 = (k + 1) * Mth.TWO_PI / SIDES;
            for (int c = 0; c < 4; c++) {
                float[] m = corners[c], n = corners[(c + 1) % 4];
                quad(p, vc, q, at(m, a0), at(m, a1), at(n, a1), at(n, a0), k / 8f % 1f, k / 8f % 1f + 0.125f, 0f, 1f, argb, light);
            }
        }
    }

    private static Vector3f at(float[] radiusAndHeight, float angle) {
        return new Vector3f(Mth.cos(angle) * radiusAndHeight[0], radiusAndHeight[1], Mth.sin(angle) * radiusAndHeight[0]);
    }

    private static void quad(PoseStack.Pose p, VertexConsumer vc, Quaternionf q, Vector3f a, Vector3f b, Vector3f c, Vector3f d, float u0, float u1, float vLow, float vHigh, int argb, int light) {
        Vector3f normal = q.transform(new Vector3f(b).sub(a).cross(new Vector3f(d).sub(a)).normalize());
        vertex(p, vc, q.transform(a), u0, vLow, argb, light, normal);
        vertex(p, vc, q.transform(b), u1, vLow, argb, light, normal);
        vertex(p, vc, q.transform(c), u1, vHigh, argb, light, normal);
        vertex(p, vc, q.transform(d), u0, vHigh, argb, light, normal);
    }

    private static void vertex(PoseStack.Pose p, VertexConsumer vc, Vector3f v, float u, float t, int argb, int light, Vector3f n) {
        vc.addVertex(p, v.x, v.y, v.z).setColor(argb).setUv(u, t).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, n.x, n.y, n.z);
    }
}
