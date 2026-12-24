package darktorch.client;

import darktorch.DarkTorchMod;
import darktorch.endgame.Endgame;
import darktorch.endgame.WingGauge;
import darktorch.endgame.Worn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** The Divine Wings' flight gauge: a thin bar over the hotbar, in the one free row between the hearts and the experience bar. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class WingBar {
    private WingBar() {}

    @SubscribeEvent
    public static void layer(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, DarkTorchMod.id("wing_gauge"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer p = mc.player;
            if (p == null || p.isCreative() || p.isSpectator() || mc.options.hideGui) return;
            if (!Worn.has(p, Endgame.DIVINE_WINGS.get(), EquipmentSlot.CHEST)) return;
            float left = WingGauge.CLIENT.get(p.getId());
            if (left >= 1f && !p.getAbilities().flying) return;
            int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - 30, w = 182;
            g.fill(x, y, x + w, y + 1, 0x80101018);
            int full = Math.round(w * left);
            // Pale gold while there's flight in it; dull once it's nearly spent.
            g.fill(x, y, x + full, y + 1, left > 0.2f ? 0xFFFFE6A8 : 0xFFB0703C);
        });
    }
}
