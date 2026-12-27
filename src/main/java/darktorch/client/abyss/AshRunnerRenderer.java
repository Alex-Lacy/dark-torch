package darktorch.client.abyss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.abyss.AshRunner;
import darktorch.client.AshRunnerAnimations;
import darktorch.client.AshRunnerModel;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The {@link AshRunner}, going from one thing it does into the next. */
final class AshRunnerRenderer extends EntityRenderer<AshRunner, AshRunnerRenderer.State> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("ash_runner"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/keter/ash_runner.png"), GLOW = DarkTorchMod.id("textures/entity/keter/ash_runner_glow.png");
    /** Keter is dark, and it has to be seen from further off than your torch shines. */
    private static final int LEAST = 7;
    private static final AshRunner.Does[] ALL = AshRunner.Does.values();
    private final Body body;

    static final class State extends LivingEntityRenderState {
        final float[] much = new float[ALL.length];
        float[] look = new float[3];
        float legs, pat;
        /** You run through it when you catch up with it, and then it isn't in your eyes. */
        boolean inside;
    }

    AshRunnerRenderer(EntityRendererProvider.Context context) {
        super(context);
        body = new Body(context.bakeLayer(LAYER));
        shadowRadius = 0.4f;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected AABB getBoundingBoxForCulling(AshRunner e, float partial) {
        return super.getBoundingBoxForCulling(e, partial).inflate(1);
    }

    @Override
    public void extractRenderState(AshRunner e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        for (AshRunner.Does d : ALL) s.much[d.ordinal()] = e.much(d, partial);
        s.look = e.look(partial);
        s.lightCoords = LightCoordsUtil.pack(Math.max(LEAST, LightCoordsUtil.block(s.lightCoords)), LightCoordsUtil.sky(s.lightCoords));
        s.legs = e.legs(partial);
        s.pat = e.pat(partial);
        s.bodyRot = e.getYRot(partial);
        s.inside = s.distanceToCameraSq < 1.7 * 1.7 && s.much[AshRunner.Does.RUNS.ordinal()] + s.much[AshRunner.Does.FLIES.ordinal()] > 0.5f;
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!s.inside) {
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.bodyRot));
            pose.scale(-1, -1, 1);
            pose.translate(0, -1.501f, 0);
            collector.submitModel(body, s, pose, RenderTypes.entityCutout(SKIN), s.lightCoords, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            collector.order(1).submitModel(body, s, pose, RenderTypes.entityTranslucentEmissive(GLOW), s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
        }
        super.submit(s, pose, collector, camera);
    }

    private static final class Body extends AshRunnerModel {
        private final KeyframeAnimation[] does;
        private final ModelPart hips, chest, head;

        Body(ModelPart root) {
            super(root);
            does = new KeyframeAnimation[] {AshRunnerAnimations.WAIT.bake(root), AshRunnerAnimations.PAT.bake(root), AshRunnerAnimations.SET.bake(root),
                    AshRunnerAnimations.RUN.bake(root), AshRunnerAnimations.FLY.bake(root), AshRunnerAnimations.BECKON.bake(root)};
            hips = root.getChild("body");
            chest = hips.getChild("chest");
            head = chest.getChild("head");
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof State s)) return;
            float all = 0;
            for (float m : s.much) all += m;
            for (int i = 0; i < does.length && all > 0; i++) {
                float m = s.much[i] / all;
                if (m > 0) does[i].apply(i == AshRunner.Does.RUNS.ordinal() ? (long) (Mth.positiveModulo(s.legs, 1f) * 500) : (long) ((i == AshRunner.Does.PATS.ordinal() ? Math.min(s.pat, 47.9f) : s.ageInTicks) * 50), m);
            }
            if (s.look[2] <= 0) return;
            // The head looks somewhere in the world, whichever way the back under it is bent.
            Quaternionf back = of(hips).mul(of(chest)), to = back.conjugate().mul(new Quaternionf().rotationZYX(0, s.look[0] * Mth.DEG_TO_RAD, s.look[1] * Mth.DEG_TO_RAD));
            Vector3f turn = of(head).slerp(to, s.look[2]).getEulerAnglesZYX(new Vector3f());
            head.setRotation(turn.x, turn.y, turn.z);
        }

        private static Quaternionf of(ModelPart p) {
            return new Quaternionf().rotationZYX(p.zRot, p.yRot, p.xRot);
        }
    }
}
