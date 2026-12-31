package darktorch.garden.yard.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.garden.yard.Prop;
import darktorch.garden.yard.Yard;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** What a child plays with at a camp: the item, small, lying down or up and bobbing. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class PropClient extends EntityRenderer<Prop, PropClient.State> {
    static final class State extends EntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        boolean flat, lit;
        float size, yaw;
    }

    private final ItemModelResolver items;

    private PropClient(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemModelResolver();
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Yard.PROP.get(), PropClient::new);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Prop p, State s, float partial) {
        super.extractRenderState(p, s, partial);
        items.updateForNonLiving(s.item, p.what(), ItemDisplayContext.FIXED, p);
        s.flat = p.flat();
        s.lit = p.lit();
        s.size = p.size();
        s.yaw = Mth.rotLerp(partial, p.yRotO, p.getYRot());
    }

    @Override
    public void submit(State s, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0, s.flat ? 0.04 : 0.25 * s.size + 0.05 + 0.03 * Mth.sin(s.ageInTicks * 0.2f), 0);
        pose.rotate(Axis.YP.rotationDegrees(s.lit ? s.ageInTicks * 6 : 180 - s.yaw));
        if (s.flat) pose.rotate(Axis.XP.rotationDegrees(90));
        pose.scale(s.size, s.size, s.size);
        s.item.submit(pose, collector, s.lit ? LightCoordsUtil.FULL_BRIGHT : s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
        pose.popPose();
        super.submit(s, pose, collector, camera);
    }
}
