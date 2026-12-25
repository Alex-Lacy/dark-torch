package darktorch.client.court;

import com.mojang.blaze3d.vertex.PoseStack;
import darktorch.DarkTorchMod;
import darktorch.court.Court;
import darktorch.court.SeraphCoal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.joml.Matrix4f;

/** The Seraph's coal, tumbling and then glowing hotter where it has stuck; and what the cleansed see for a while. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class CoalClient {
    private CoalClient() {}

    private static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("seraphs_coal"), "main");
    private static final Identifier CRUST = DarkTorchMod.id("textures/entity/gevurah/seraphs_coal.png"), HOT = DarkTorchMod.id("textures/entity/gevurah/seraphs_coal_hot.png");
    private static final Identifier RING = DarkTorchMod.id("textures/gui/cleansed.png");
    /** How strong the ring round the view is, and the ticks it takes to come and to go. */
    private static final float RING_SEEN = 0.55f, RING_IN = 5, RING_OUT = 30;

    /** Where the coal on your own chest is drawn from your eyes, in blocks. */
    private static final double AHEAD = 1.1, BELOW = 0.95;

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, CoalClient::lump);
    }

    @SubscribeEvent
    static void ring(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, DarkTorchMod.id("cleansed"), (g, delta) -> {
            var player = Minecraft.getInstance().player;
            MobEffectInstance clean = player == null ? null : player.getEffect(Court.CLEANSED);
            if (clean == null) return;
            float left = clean.getDuration() - delta.getGameTimeDeltaPartialTick(false), gone = SeraphCoal.GRACE - left;
            float seen = RING_SEEN * Mth.clamp(gone / RING_IN, 0, 1) * Mth.clamp(left / RING_OUT, 0, 1);
            if (seen > 0) g.blit(RenderPipelines.GUI_TEXTURED, RING, 0, 0, 0, 0, g.guiWidth(), g.guiHeight(), g.guiWidth(), g.guiHeight(), (int) (seen * 255) << 24 | 0xFFFFFF);
        });
    }

    /** One lump with knobs on it, most of a block across. */
    private static LayerDefinition lump() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition coal = mesh.getRoot().addOrReplaceChild("coal", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -4, -4, 10, 8, 8), PartPose.ZERO);
        coal.addOrReplaceChild("top", CubeListBuilder.create().texOffs(20, 3).addBox(-3, -2, -3, 6, 4, 6), PartPose.offsetAndRotation(-0.6f, -4.2f, 0.4f, 0.12f, 0.5f, -0.1f));
        coal.addOrReplaceChild("side", CubeListBuilder.create().texOffs(33, 11).addBox(-2, -3, -3.5f, 4, 6, 7), PartPose.offsetAndRotation(4.6f, 0.8f, -0.6f, 0.2f, 0.3f, 0.25f));
        coal.addOrReplaceChild("chin", CubeListBuilder.create().texOffs(4, 17).addBox(-3.5f, -2.5f, -2, 7, 5, 4), PartPose.offsetAndRotation(-1.2f, 0.9f, -3.9f, -0.15f, 0.2f, 0.3f));
        coal.addOrReplaceChild("back", CubeListBuilder.create().texOffs(30, 14).addBox(-3, -3, -2, 6, 6, 4), PartPose.offsetAndRotation(0.4f, 0.6f, 4, 0.1f, -0.35f, -0.2f));
        return LayerDefinition.create(mesh, 64, 32);
    }

    static final class State extends EntityRenderState {
        /** Mine: stuck to whoever is looking, through their own eyes. */
        boolean stuck, mine;
        Vec3 ahead = Vec3.ZERO, above = Vec3.ZERO;
        float age, turn;
    }

    private static final class Lump extends EntityModel<State> {
        Lump(ModelPart root) {
            super(root, RenderTypes::entityTranslucent);
        }
    }

    static final class Draw extends EntityRenderer<SeraphCoal, State> {
        private final Lump lump;

        Draw(EntityRendererProvider.Context context) {
            super(context);
            lump = new Lump(context.bakeLayer(LAYER));
        }

        @Override public State createRenderState() { return new State(); }
        @Override protected int getBlockLightLevel(SeraphCoal coal, net.minecraft.core.BlockPos pos) { return 15; }

        @Override
        public void extractRenderState(SeraphCoal coal, State s, float partial) {
            super.extractRenderState(coal, s, partial);
            s.stuck = coal.stuck();
            s.age = s.stuck ? coal.stuckAge(partial) : 0;
            s.turn = coal.flown(partial);
            Minecraft mc = Minecraft.getInstance();
            s.mine = coal.stuckOn(mc.getCameraEntity()) && mc.options.getCameraType().isFirstPerson();
            if (!s.mine) return;
            float yaw = mc.getCameraEntity().getViewYRot(partial), pitch = mc.getCameraEntity().getViewXRot(partial);
            s.ahead = Vec3.directionFromRotation(pitch, yaw);
            s.above = Vec3.directionFromRotation(pitch - 90, yaw);
        }

        @Override
        public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            float hot = Mth.clamp(s.age / SeraphCoal.FUSE, 0, 1);
            // It beats with its own quickening tick, and swells just before it bursts.
            float beat = s.stuck ? 0.5f + 0.5f * Mth.sin(s.age * (0.35f + hot * 0.6f)) : 0;
            float glow = Mth.clamp(0.1f + hot * 0.65f + beat * (0.12f + 0.25f * hot), 0, 1), swell = 1 + 0.05f * beat * hot + 0.22f * Mth.square(Mth.clamp((s.age - SeraphCoal.FUSE + 10) / 10, 0, 1));
            pose.pushPose();
            // It would fill its wearer's eyes, so they see only the top of it, at the foot of their view.
            if (s.mine) {
                Vec3 at = camera.pos.add(s.ahead.scale(AHEAD)).subtract(s.above.scale(BELOW));
                pose.translate(at.x - s.x, at.y - s.y, at.z - s.z);
            } else pose.translate(0, 0.25, 0);
            pose.mulPose(new Matrix4f().rotateY(s.turn * 0.21f).rotateX(s.turn * 0.37f));
            pose.scale(-swell, -swell, swell);
            collector.submitModel(lump, s, pose, lump.renderType(CRUST), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1, null, s.outlineColor);
            pose.scale(1.015f, 1.015f, 1.015f);
            collector.order(1).submitModel(lump, s, pose, lump.renderType(HOT), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, (int) (glow * 255) << 24 | 0xFFFFFF, null, 0);
            pose.popPose();
            super.submit(s, pose, collector, camera);
        }
    }
}
