package darktorch.garden.fledge.client;

import darktorch.DarkTorchMod;
import darktorch.client.FledgeChickModel;
import darktorch.client.FledgeEggModel;
import darktorch.client.FledgeFlierModel;
import darktorch.client.FledgeFlockModel;
import darktorch.garden.fledge.Fledge;
import darktorch.garden.fledge.FledgePage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

/** What the loft needs on a screen. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class FledgeClient {
    /** For drawing birds where there is no renderer to ask, as on one's own hand. Made again whenever models are loaded. */
    private static BirdArt birds;

    private FledgeClient() {}

    static BirdArt birds() {
        return birds;
    }

    @SubscribeEvent
    static void shapes(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BirdArt.CHICK, FledgeChickModel::createBodyLayer);
        event.registerLayerDefinition(BirdArt.FLIER, FledgeFlierModel::createBodyLayer);
        event.registerLayerDefinition(BirdArt.FAR, FledgeFlockModel::createBodyLayer);
        event.registerLayerDefinition(EggArt.LAYER, FledgeEggModel::createBodyLayer);
    }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Fledge.BIRD.get(), FledgeBirdRenderer::new);
        event.registerEntityRenderer(Fledge.FLOCK.get(), FlockRenderer::new);
        FledgePage.opens = page -> {
            Minecraft mc = Minecraft.getInstance();
            mc.gui.setScreen(new PageScreen(page, mc.gui.screen() instanceof PageScreen before ? before : null));
        };
        NestBoxRenderer.register(event);
    }

    @SubscribeEvent
    static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(Fledge.DOWN.get(), Puff.Provider::new);
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.AddLayers event) {
        birds = new BirdArt(event.getContext().getModelSet());
        for (var skin : event.getSkins()) {
            AvatarRenderer<AbstractClientPlayer> player = event.getPlayerRenderer(skin);
            if (player != null) player.addLayer(new SlingLayer(player, event.getContext().getModelSet()));
        }
    }

    @SubscribeEvent
    static void states(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new SlingLayer.Reader());
    }

    @SubscribeEvent
    static void hand(RenderHandEvent event) {
        FistBird.hand(event);
    }

    @SubscribeEvent
    static void left(ClientPlayerNetworkEvent.LoggingOut event) {
        Motion.forget();
        Flourish.forget();
        SlingLook.forget();
        EggArt.forget();
        FistBird.forget();
        Fists.forget();
        Puff.forget();
        FledgeShow.forget();
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        FledgeShow.tick();
        Fists.tick();
        Puff.watch();
    }

    @SubscribeEvent
    static void commands(RegisterClientCommandsEvent event) {
        if (!FMLEnvironment.isProduction()) FledgeShow.register(event);
    }
}
