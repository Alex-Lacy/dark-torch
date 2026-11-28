package io.github.alexlacy.darktorch.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.alexlacy.darktorch.endgame.WatchingEye;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A Watching Eye: one great eye that always faces you, inside a small spinning violet wheel. */
final class WatchingEyeRenderer extends EntityRenderer<WatchingEye, WatchingEyeRenderer.State> {
    static final class State extends EntityRenderState {
        boolean charging;
        float hurt;
    }

    WatchingEyeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(WatchingEye eye, State s, float partial) {
        super.extractRenderState(eye, s, partial);
        s.charging = eye.charging();
        s.hurt = eye.hurtTime > 0 ? eye.hurtTime / 10f : 0f;
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0, s.boundingBoxHeight / 2, 0);
        Vector3f right = camera.orientation.transform(new Vector3f(1, 0, 0));
        Vector3f up = camera.orientation.transform(new Vector3f(0, 1, 0));
        float t = s.ageInTicks;
        float size = 0.55f + (s.charging ? 0.12f : 0f) + 0.04f * Mth.sin(t * 0.3f);
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(AbaddonRenderer.EYE),
                (p, vc) -> AbaddonRenderer.eye(p, vc, new Vector3f(), right, up, size, 1f, s.charging, 1f));
        Quaternionf plane = new Quaternionf().rotateY(t * 0.08f).rotateX(1.1f + 0.3f * Mth.sin(t * 0.05f));
        int r = (int) (150 + 105 * s.hurt), g = (int) (70 + 150 * s.hurt), b = 255;
        collector.submitCustomGeometry(pose, RenderTypes.lightning(), (p, vc) -> {
            for (int k = 0; k < 32; k++) {
                float a0 = k * Mth.TWO_PI / 32, a1 = (k + 1) * Mth.TWO_PI / 32;
                Vector3f i0 = rim(plane, 0.72f, a0), o0 = rim(plane, 0.86f, a0), i1 = rim(plane, 0.72f, a1), o1 = rim(plane, 0.86f, a1);
                for (Vector3f[] q : new Vector3f[][] {{i0, o0, o1, i1}, {i1, o1, o0, i0}})
                    for (Vector3f v : q) vc.addVertex(p, v.x, v.y, v.z).setColor(r, g, b, 200);
            }
        });
        pose.popPose();
        super.submit(s, pose, collector, camera);
    }

    private static Vector3f rim(Quaternionf plane, float radius, float a) {
        return plane.transform(new Vector3f(radius * Mth.cos(a), 0, radius * Mth.sin(a)));
    }
}
