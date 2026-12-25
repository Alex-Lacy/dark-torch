package darktorch.client.court;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.court.Accuser;
import darktorch.court.Court;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * How the Accuser looks. A STAND-IN until the art thread makes him: a tall red-robed man with paper for his scroll and a blaze rod for his iron,
 * one red dye hung under the scroll for each seal, and a pose for each of his actions. The marks, pillars and brands are drawn by {@link FireMarkClient}.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class AccuserClient {
    private AccuserClient() {}

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Court.ACCUSER.get(), Prosecutor::new);
    }

    static final class ProsecutorState extends HumanoidRenderState {
        int action, seals, line;
        float age;
        final ItemStackRenderState seal = new ItemStackRenderState();
    }

    static final class Pose extends HumanoidModel<ProsecutorState> {
        Pose(net.minecraft.client.model.geom.ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(ProsecutorState s) {
            super.setupAnim(s);
            switch (s.action) {
                case Accuser.OPENING -> {
                    // The iron planted, the scroll falling open.
                    leftArm.xRot = 0.3f;
                    rightArm.xRot = -0.9f * Math.min(1, s.age / Accuser.OPEN);
                }
                case Accuser.READING -> {
                    // A straight arm at you on each line, dropped between.
                    rightArm.xRot = -1.0f;
                    float into = s.age % Accuser.LINE;
                    leftArm.xRot = into < 10 ? -1.57f : 0.2f;
                }
                case Accuser.HOLDING -> rightArm.xRot = -1.2f;
                case Accuser.SWEARING -> {
                    leftArm.xRot = rightArm.xRot = (float) -Math.PI;
                }
                case Accuser.STAMPING -> {
                    // Bent double, both hands on the iron, brand end down.
                    body.xRot = 0.9f * Math.min(1, s.age / 8);
                    head.xRot = body.xRot;
                    leftArm.xRot = rightArm.xRot = -0.6f;
                }
                case Accuser.TIPPING -> {
                    head.xRot = 0.5f;
                    leftArm.xRot = -1.2f;
                    leftArm.zRot = -1.0f;
                }
                case Accuser.SWEEPING -> {
                    leftArm.xRot = -1.4f;
                    leftArm.zRot = 1.2f;
                }
                case Accuser.ENTERING -> head.xRot = 0.3f;
                default -> {}
            }
        }
    }

    static final class Prosecutor extends HumanoidMobRenderer<Accuser, ProsecutorState, Pose> {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/gevurah/accuser.png");
        private final ItemModelResolver items;

        Prosecutor(EntityRendererProvider.Context context) {
            super(context, new Pose(context.bakeLayer(ModelLayers.ZOMBIE)), 0.7f);
            items = context.getItemModelResolver();
        }

        @Override public Identifier getTextureLocation(ProsecutorState state) { return SKIN; }
        @Override public ProsecutorState createRenderState() { return new ProsecutorState(); }

        @Override
        protected void scale(ProsecutorState state, PoseStack pose) {
            pose.scale(1.4f, 1.4f, 1.4f);
        }

        @Override
        public void extractRenderState(Accuser a, ProsecutorState s, float partial) {
            super.extractRenderState(a, s, partial);
            s.action = a.action();
            s.age = a.actionAge(partial);
            s.seals = a.seals();
            s.line = a.line();
            items.updateForNonLiving(s.seal, new ItemStack(Items.REDSTONE), ItemDisplayContext.GROUND, a);
        }

        @Override
        public void submit(ProsecutorState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            boolean rolled = s.action != Accuser.READING && s.action != Accuser.HOLDING && s.action != Accuser.OPENING;
            if (!rolled) return;
            // The seals hang from the rolled scroll at his right side: one for each line of the next reading.
            pose.pushPose();
            pose.rotate(Axis.YP, (float) Math.toRadians(180 - s.bodyRot));
            for (int i = 0; i < s.seals; i++) {
                pose.pushPose();
                pose.translate(-0.55 - (i % 3) * 0.14, 1.15 - (i / 3) * 0.16, 0.1);
                pose.scale(0.45f, 0.45f, 0.45f);
                s.seal.submit(pose, collector, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                pose.popPose();
            }
            pose.popPose();
        }
    }
}
