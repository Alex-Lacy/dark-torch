package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.abyss.Immured;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

/** The {@link Immured}: an ordinary skeleton with its arms crossed and its head down, a little under two blocks tall so that no part of it shows through the stone. */
final class ImmuredRenderer extends EntityRenderer<Immured, ImmuredRenderer.State> {
    private static final Identifier SKIN = Identifier.withDefaultNamespace("textures/entity/skeleton/skeleton.png");
    private static final float SIZE = 0.92f;
    private final Body body;

    static final class State extends SkeletonRenderState {
        float fallen;
    }

    ImmuredRenderer(EntityRendererProvider.Context context) {
        super(context);
        body = new Body(context.bakeLayer(ModelLayers.SKELETON));
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected AABB getBoundingBoxForCulling(Immured e, float partial) {
        return super.getBoundingBoxForCulling(e, partial).inflate(1.6);
    }

    @Override
    public void extractRenderState(Immured e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.fallen = e.fallen(partial);
        s.bodyRot = e.getYRot(partial);
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.rotate(Axis.YP.rotationDegrees(180 - s.bodyRot));
        // Over its own toes, on to its face, and then lying on the ground rather than half in it.
        pose.translate(0, s.fallen * 0.14f, 0);
        pose.rotate(Axis.XP.rotationDegrees(-88 * s.fallen));
        pose.scale(-SIZE, -SIZE, SIZE);
        pose.translate(0, -1.501f, 0);
        collector.submitModel(body, s, pose, RenderTypes.entityCutout(SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
        pose.popPose();
        super.submit(s, pose, collector, camera);
    }

    private static final class Body extends SkeletonModel<SkeletonRenderState> {
        Body(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(SkeletonRenderState state) {
            super.setupAnim(state);
            float out = state instanceof State s ? s.fallen : 0;
            head.xRot = 0.32f * (1 - out);
            head.yRot = 0.14f;
            // Crossed over its ribs, and coming loose as it goes.
            rightArm.xRot = -0.72f - 0.9f * out;
            leftArm.xRot = -0.6f - 1.3f * out;
            rightArm.yRot = -0.72f * (1 - out);
            leftArm.yRot = 0.72f * (1 - out);
            rightArm.zRot = leftArm.zRot = 0;
            rightLeg.xRot = leftLeg.xRot = 0;
        }
    }
}
