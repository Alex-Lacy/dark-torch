package darktorch.garden.yard.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.YardHoopAnimations;
import darktorch.client.YardHoopModel;
import darktorch.garden.yard.GateRing;
import darktorch.garden.yard.RollingHoop;
import darktorch.garden.yard.YardToys;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** How the hoop and the rings on a gate's post are drawn. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class YardToysClient {
    private YardToysClient() {}

    private static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("garden_yard_hoop"), "main");
    private static final Identifier SKIN = DarkTorchMod.id("textures/entity/garden_yard/hoop.png");
    /** Blocks it goes for each turn of its rim. */
    private static final float ONCE_ROUND = 0.8f * (float) Math.PI;

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, YardHoopModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(YardToys.HOOP.get(), Rolling::new);
        event.registerEntityRenderer(YardToys.RING.get(), Ring::new);
    }

    static final class State extends LivingEntityRenderState {
        float yaw, rolled, fell, wide, age;
        boolean flat;
    }

    private static final class Body extends YardHoopModel {
        private final KeyframeAnimation roll, fall;

        Body(ModelPart root) {
            super(root);
            roll = YardHoopAnimations.ROLL.bake(root);
            fall = YardHoopAnimations.FALL.bake(root);
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            State s = (State) state;
            roll.apply((long) (s.rolled / ONCE_ROUND % 1 * YardHoopAnimations.ROLL.lengthInSeconds() * 1000), 1);
            if (s.flat) fall.apply((long) (s.fell * 50), 1);
        }
    }

    /** As creatures are drawn: a model's upside down, with the ground at 24. */
    private static void upright(PoseStack pose) {
        pose.scale(-1, -1, 1);
        pose.translate(0, -1.501f, 0);
    }

    private static final class Rolling extends EntityRenderer<RollingHoop, State> {
        private final Body model;

        Rolling(EntityRendererProvider.Context context) {
            super(context);
            model = new Body(context.bakeLayer(LAYER));
            shadowRadius = 0.25f;
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(RollingHoop h, State s, float partial) {
            super.extractRenderState(h, s, partial);
            // It turns off a wall at once, as it should.
            s.yaw = h.getYRot();
            s.rolled = h.rolled(partial);
            s.flat = h.flat();
            s.fell = h.fell(partial);
        }

        @Override
        public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(180 - s.yaw));
            upright(pose);
            collector.submitModel(model, s, pose, SKIN, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }
    }

    /** The same hoop, small and flat. It drops onto the post. */
    private static final class Ring extends EntityRenderer<GateRing, State> {
        private static final float LANDS = 6, FROM = 0.7f;
        private final Body model;

        Ring(EntityRendererProvider.Context context) {
            super(context);
            model = new Body(context.bakeLayer(LAYER));
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(GateRing r, State s, float partial) {
            super.extractRenderState(r, s, partial);
            s.yaw = r.getYRot();
            s.wide = r.wide();
            s.age = r.tickCount + partial;
        }

        @Override
        public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            float up = Math.max(0, 1 - s.age / LANDS);
            pose.pushPose();
            pose.translate(0, FROM * up * up, 0);
            pose.rotate(Axis.YP.rotationDegrees(s.yaw));
            // On its side round the post, with its middle where the post is.
            pose.rotate(Axis.ZP.rotationDegrees(90));
            float k = s.wide / 0.8f;
            pose.scale(k, k, k);
            pose.translate(0, -0.4f, 0);
            upright(pose);
            collector.submitModel(model, s, pose, SKIN, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }
    }
}
