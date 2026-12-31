package darktorch.garden.fledge.client;

import darktorch.DarkTorchMod;
import darktorch.garden.fledge.Fledge;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** What the loft needs on a screen. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class FledgeClient {
    private FledgeClient() {}

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Fledge.BIRD.get(), FledgeBirdRenderer::new);
    }
}
