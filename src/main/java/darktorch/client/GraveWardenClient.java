package darktorch.client;

import darktorch.DarkTorchMod;
import darktorch.warden.GraveWardens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Tells the game how to draw the Grave Warden, its scythe and its skeletons. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class GraveWardenClient {
    private GraveWardenClient() {}

    @SubscribeEvent
    static void models(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GraveWardenRenderer.LAYER, GraveWardenModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GraveWardens.GRAVE_WARDEN.get(), GraveWardenRenderer::new);
        event.registerEntityRenderer(GraveWardens.WARDEN_SCYTHE.get(), GraveWardenRenderer.Thrown::new);
        event.registerEntityRenderer(GraveWardens.GRAVE_SKELETON.get(), GraveWardenRenderer.Skeleton::new);
        event.registerBlockEntityRenderer(GraveWardens.STANDING_SCYTHE_ENTITY.get(), c -> new WardenYard.Standing(c.entityModelSet().bakeLayer(GraveWardenRenderer.LAYER)));
    }
}
