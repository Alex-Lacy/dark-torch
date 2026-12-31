package darktorch.garden.goat.client;

import darktorch.DarkTorchMod;
import darktorch.client.GoatKidModel;
import darktorch.garden.goat.Scapegoats;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** What a client needs to draw the goats. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class GoatClient {
    private GoatClient() {}

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(KidRenderer.LAYER, GoatKidModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Scapegoats.KID.get(), KidRenderer::new);
        event.registerBlockEntityRenderer(Scapegoats.KNOTTED.get(), c -> new PostRenderer());
    }
}
