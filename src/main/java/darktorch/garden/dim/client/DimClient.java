package darktorch.garden.dim.client;

import darktorch.DarkTorchMod;
import darktorch.client.DimBodyModel;
import darktorch.garden.dim.DimGarden;
import darktorch.garden.dim.DimNet;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Hands the game everything the Dark Room draws (the Dark Room spec, sections 2, 6 and 8). */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class DimClient {
    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DimRenderer.LAYER, DimBodyModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(DimGarden.DIM.get(), DimRenderer::new);
    }

    @SubscribeEvent
    static void setUp(FMLClientSetupEvent event) {
        DimNet.fx = DimFx::add;
    }
}
