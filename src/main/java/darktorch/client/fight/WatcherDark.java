package darktorch.client.fight;

import darktorch.DarkTorchMod;
import darktorch.fight.Watcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** The dark that closes in round what you see as the Watcher comes up behind you. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
final class WatcherDark {
    private WatcherDark() {}

    private static float near, was;

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        was = near;
        float to = 0;
        if (mc.level != null && mc.player != null && (near > 0 || mc.player.tickCount % 5 == 0))
            for (Entity e : mc.level.getEntitiesOfClass(Watcher.class, mc.player.getBoundingBox().inflate(48))) to = Math.max(to, ((Watcher) e).near(mc.player));
        near = Math.abs(to - near) < 0.01f ? to : Mth.lerp(0.15f, near, to);
    }

    @SubscribeEvent
    static void layers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, DarkTorchMod.id("watcher"), (graphics, delta) -> {
            float n = Mth.lerp(delta.getGameTimeDeltaPartialTick(false), was, near);
            if (n > 0.01f) draw(graphics, n * (0.9f + 0.1f * Mth.sin(System.currentTimeMillis() % 1000 / 1000f * Mth.TWO_PI)));
        });
    }

    private static void draw(GuiGraphicsExtractor graphics, float n) {
        int w = graphics.guiWidth(), h = graphics.guiHeight(), all = 48;
        float deep = 0.08f + 0.16f * n;
        for (int k = 0; k < all; k++) {
            // Each is over all of the ones inside it, so they add up toward the edge.
            int x = (int) (w * deep * (k + 1) / all), y = (int) (h * deep * (k + 1) / all), c = (int) (255 * 0.05f * n + 0.5f) << 24;
            graphics.fill(0, 0, x, h, c);
            graphics.fill(w - x, 0, w, h, c);
            graphics.fill(x, 0, w - x, y, c);
            graphics.fill(x, h - y, w - x, h, c);
        }
    }
}
