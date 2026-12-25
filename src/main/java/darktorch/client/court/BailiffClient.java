package darktorch.client.court;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.court.Bailiff;
import darktorch.court.Court;
import darktorch.court.Stake;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * How the Bailiff, his hook and his stake look, and the chain held on the prisoner's own client. All STAND-INS until the art thread
 * makes them: a grey armoured man, the hook drawn as a chain link, the stake as iron bars, and the chain as real links.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class BailiffClient {
    private BailiffClient() {}

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Court.BAILIFF.get(), Officer::new);
        event.registerEntityRenderer(Court.HOOK.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(Court.STAKE.get(), StakeRenderer::new);
    }

    /** The chain holds you here too, so it doesn't jitter: the server's correction then never comes. */
    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.isPaused()) return;
        Stake s = Stake.holding(mc.level, mc.player);
        if (s != null) s.hold(mc.player, s.length(), false);
    }

    // ---- The chain ----

    private static final float LINK = 0.32f;

    /** Real links from one point to another (both relative to the pose), each turned a quarter from the last. */
    static void links(PoseStack pose, SubmitNodeCollector collector, int light, ItemStackRenderState link, Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        double len = d.length();
        if (len < 0.05 || link.isEmpty()) return;
        Vec3 dir = d.scale(1 / len);
        float yaw = (float) Math.atan2(dir.x, dir.z), pitch = (float) Math.acos(Math.max(-1, Math.min(1, dir.y)));
        int n = (int) Math.ceil(len / LINK);
        for (int i = 0; i < n; i++) {
            Vec3 at = from.add(d.scale((i + 0.5) / n));
            pose.pushPose();
            pose.translate(at.x, at.y, at.z);
            pose.mulPose(Axis.YP.rotation(yaw));
            pose.mulPose(Axis.XP.rotation(pitch));
            pose.mulPose(Axis.YP.rotation(i % 2 == 0 ? 0 : (float) Math.PI / 2));
            pose.scale(0.7f, 0.7f, 0.7f);
            // The ground pose lifts an item a little: put it back on the line.
            pose.translate(0, -0.125, 0);
            link.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }

    // ---- The Bailiff ----

    static final class OfficerState extends HumanoidRenderState {
        int action;
        float age;
        Vec3 hand = Vec3.ZERO, held;
        final ItemStackRenderState link = new ItemStackRenderState();
    }

    static final class Pose extends HumanoidModel<OfficerState> {
        Pose(net.minecraft.client.model.geom.ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(OfficerState s) {
            super.setupAnim(s);
            switch (s.action) {
                case Bailiff.WHIRLING -> {
                    // The hand whirls overhead; still once his aim is fixed.
                    leftArm.xRot = (float) -Math.PI;
                    leftArm.zRot = s.age < Bailiff.FIX ? 0.5f * (float) Math.sin(s.age * 1.6f) : 0;
                    if (s.age >= Bailiff.FIX) rightLeg.xRot = -0.5f;
                }
                case Bailiff.THROWN, Bailiff.DRAGGING -> leftArm.xRot = -1.4f;
                case Bailiff.KNEELING -> {
                    rightLeg.xRot = -1.5f;
                    leftLeg.xRot = 0.4f;
                    rightArm.xRot = -1.2f + 0.08f * s.age;
                }
                case Bailiff.HALTING -> {
                    // "Halt": the chain arm out flat, palm at your chest; the cudgel low at the hip.
                    leftArm.xRot = -1.57f;
                    rightArm.xRot = 0.4f;
                }
                default -> {}
            }
        }
    }

    static final class Officer extends HumanoidMobRenderer<Bailiff, OfficerState, Pose> {
        private static final Identifier SKIN = DarkTorchMod.id("textures/entity/gevurah/bailiff.png");
        private final ItemModelResolver items;

        Officer(EntityRendererProvider.Context context) {
            super(context, new Pose(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5f);
            items = context.getItemModelResolver();
        }

        @Override public Identifier getTextureLocation(OfficerState state) { return SKIN; }
        @Override public OfficerState createRenderState() { return new OfficerState(); }

        @Override
        public void extractRenderState(Bailiff b, OfficerState s, float partial) {
            super.extractRenderState(b, s, partial);
            s.action = b.action();
            s.age = b.actionAge(partial);
            Vec3 at = b.getPosition(partial);
            s.hand = b.hand().subtract(b.position());
            Entity held = b.held();
            s.held = held == null ? null : held.getPosition(partial).add(0, held.getBbHeight() * 0.5, 0).subtract(at);
            items.updateForNonLiving(s.link, new ItemStack(Items.IRON_CHAIN), ItemDisplayContext.GROUND, b);
        }

        @Override
        public void submit(OfficerState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            if (s.held != null) links(pose, collector, s.lightCoords, s.link, s.hand, s.held);
        }

        @Override
        public boolean shouldRender(Bailiff b, Frustum frustum, double x, double y, double z, float partial) {
            return b.held() != null || super.shouldRender(b, frustum, x, y, z, partial);
        }
    }

    // ---- The stake ----

    static final class StakeState extends EntityRenderState {
        Vec3 to;
        final ItemStackRenderState stake = new ItemStackRenderState(), link = new ItemStackRenderState();
    }

    static final class StakeRenderer extends EntityRenderer<Stake, StakeState> {
        private final ItemModelResolver items;

        StakeRenderer(EntityRendererProvider.Context context) {
            super(context);
            items = context.getItemModelResolver();
        }

        @Override public StakeState createRenderState() { return new StakeState(); }

        @Override
        public void extractRenderState(Stake stake, StakeState s, float partial) {
            super.extractRenderState(stake, s, partial);
            Entity p = stake.prisoner();
            s.to = p == null ? null : p.getPosition(partial).add(0, p.getBbHeight() * 0.5, 0).subtract(stake.getPosition(partial));
            items.updateForNonLiving(s.stake, new ItemStack(Items.IRON_BARS), ItemDisplayContext.GROUND, stake);
            items.updateForNonLiving(s.link, new ItemStack(Items.IRON_CHAIN), ItemDisplayContext.GROUND, stake);
        }

        @Override
        public void submit(StakeState s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            super.submit(s, pose, collector, camera);
            pose.pushPose();
            pose.scale(1.6f, 1.6f, 1.6f);
            s.stake.submit(pose, collector, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
            if (s.to != null) links(pose, collector, s.lightCoords, s.link, new Vec3(0, 0.5, 0), s.to);
        }

        @Override
        public boolean shouldRender(Stake stake, Frustum frustum, double x, double y, double z, float partial) {
            return true;
        }

        @Override
        protected AABB getBoundingBoxForCulling(Stake stake, float partial) {
            return super.getBoundingBoxForCulling(stake, partial).inflate(Stake.LONGEST);
        }
    }
}
