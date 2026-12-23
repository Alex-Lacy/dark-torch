package darktorch.client.raziel;

import darktorch.DarkTorchMod;
import darktorch.raziel.Letters;
import darktorch.raziel.Raziel;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

/** The player's side of the Book of Raziel. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class RazielClient {
    private RazielClient() {}

    @SubscribeEvent
    public static void letters(RegisterClientPayloadHandlersEvent event) {
        event.register(Letters.Open.TYPE, (m, c) -> Minecraft.getInstance().gui.setScreen(new RazielScreen(m)));
        event.register(Letters.Reply.TYPE, (m, c) -> {
            if (Minecraft.getInstance().gui.screen() instanceof RazielScreen s) s.reply(m);
        });
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Raziel.TYPE.get(), RazielRenderer::new);
    }
}
