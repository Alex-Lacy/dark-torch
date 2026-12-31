package darktorch.garden.dim.client;

import darktorch.DarkTorchMod;
import darktorch.garden.dim.DimGarden;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class DimClient {
    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DimRenderer.LAYER, DimModel::create);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(DimGarden.DIM.get(), DimRenderer::new);
    }
}
