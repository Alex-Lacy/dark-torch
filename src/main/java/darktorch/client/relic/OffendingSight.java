package darktorch.client.relic;

import darktorch.DarkTorchMod;
import darktorch.relic.Relics;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** The Offending Eye's price: once the right eye is put out, the right half of the view is black for good. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class OffendingSight {
    private OffendingSight() {}

    @SubscribeEvent
    public static void overlay(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, DarkTorchMod.id("offending_sight"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || !Relics.eyeOut(mc.player)) return;
            int w = g.guiWidth(), h = g.guiHeight(), soft = Math.max(1, w / 40);
            g.fill(w / 2 + soft, 0, w, h, 0xFF000000);
            // A soft edge at the middle rather than a hard line.
            for (int i = 0; i < soft; i++) g.fill(w / 2 + i, 0, w / 2 + i + 1, h, (int) (255 * (i + 1) / (float) (soft + 1)) << 24);
        });
    }
}
