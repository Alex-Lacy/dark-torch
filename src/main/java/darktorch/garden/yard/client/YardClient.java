package darktorch.garden.yard.client;

import darktorch.DarkTorchMod;
import darktorch.client.YardChildModel;
import darktorch.garden.yard.Yard;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** How the Yard is drawn. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class YardClient {
    private YardClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(YardChildRenderer.LAYER, YardChildModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Yard.CHILD.get(), YardChildRenderer::new);
    }
}
