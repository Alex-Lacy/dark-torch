package darktorch.client.court;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.court.Court;
import darktorch.court.Executioner;
import darktorch.court.Shackles;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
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
 * How the Executioner and the block's shackles look. STAND-INS until the art thread makes them: a giant dark-hooded man with a netherite axe,
 * posed for each action, and the four links as chain items on the block, the taut one raised. His shadows and Judgment lines are server particles.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ExecutionerClient {
    private ExecutionerClient() {}

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Court.EXECUTIONER.get(), Headsman::new);
        event.registerEntityRenderer(Court.SHACKLES.get(), ShacklesRenderer::new);
    }

    static final class HeadsmanState extends HumanoidRenderState {
        int action;
        float age;
    }

    static final class Pose extends HumanoidModel<HeadsmanState> {
        Pose(net.minecraft.client.model.geom.ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(HeadsmanState s) {
            super.setupAnim(s);
            switch (s.action) {
                case Executioner.CHOP, Executioner.RAISING -> rightArm.xRot = leftArm.xRot = (float) -Math.PI;
                case Executioner.STUCK, Executioner.BITTEN -> {
                    rightArm.xRot = leftArm.xRot = -0.9f;
                    body.xRot = 0.5f;
                }
                case Executioner.REAP -> {
                    rightArm.xRot = -1.4f;
                    rightArm.yRot = 1.2f;
                }
                case Executioner.RISING -> {
                    rightArm.xRot = 0.6f;
                    body.yRot = 0.8f;
                    rightLeg.xRot = -0.6f;
                }
                case Executioner.HEEL -> rightLeg.xRot = 0.9f;
                case Executioner.SUMMONING -> {
                    leftArm.xRot = -1.57f;
                    rightArm.xRot = 0.3f;
                }
                case Executioner.BLOODING -> {
                    leftArm.xRot = -1.0f;
                    leftArm.yRot = 0.6f;
                    rightArm.xRot = -0.8f;
                }
                case Executioner.KNEELING, Executioner.SENTENCED -> {
                    rightLeg.xRot = leftLeg.xRot = -1.5f;
                    body.xRot = 1.1f * Math.min(1, s.age / Executioner.KNEEL);
                    head.xRot = body.xRot;
                }
                default -> {}
            }
        }
    }

    static final class Headsman extends HumanoidMobRenderer<Executioner, HeadsmanState, Pose> {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/gevurah/executioner.png");

        Headsman(EntityRendererProvider.Context context) {
            super(context, new Pose(context.bakeLayer(ModelLayers.ZOMBIE)), 1.2f);
        }

        @Override public Identifier getTextureLocation(HeadsmanState state) { return SKIN; }
        @Override public HeadsmanState createRenderState() { return new HeadsmanState(); }

        @Override
        protected void scale(HeadsmanState state, PoseStack pose) {
            pose.scale(2.55f, 2.55f, 2.55f);
        }

        @Override
        public void extractRenderState(Executioner e, HeadsmanState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.action = e.action();
            s.age = e.actionAge(partial);
        }
    }

    static final class ShacklesState extends EntityRenderState {
        int taut;
        final boolean[] broken = new boolean[Shackles.LINKS];
        final ItemStackRenderState link = new ItemStackRenderState();
    }

    static final class ShacklesRenderer extends EntityRenderer<Shackles, ShacklesState> {
        private final ItemModelResolver items;

        ShacklesRenderer(EntityRendererProvider.Context context) {
            super(context);
            items = context.getItemModelResolver();
        }

        @Override public ShacklesState createRenderState() { return new ShacklesState(); }

        @Override
        public void extractRenderState(Shackles e, ShacklesState s, float partial) {
            super.extractRenderState(e, s, partial);
            s.taut = e.taut();
            for (int k = 0; k < Shackles.LINKS; k++) s.broken[k] = e.broken(k);
            items.updateForNonLiving(s.link, new ItemStack(Items.IRON_CHAIN), ItemDisplayContext.GROUND, e);
        }

        @Override
        public void submit(ShacklesState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            for (int k = 0; k < Shackles.LINKS; k++) {
                if (s.broken[k]) continue;
                pose.pushPose();
                pose.rotate(Axis.YP, (float) (k * Math.PI / 2));
                pose.translate(0, k == s.taut ? 0.35 : 0, 0.3);
                pose.scale(0.8f, 0.8f, 0.8f);
                s.link.submit(pose, collector, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                pose.popPose();
            }
        }
    }
}
