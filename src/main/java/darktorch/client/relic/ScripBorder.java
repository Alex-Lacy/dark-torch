package darktorch.client.relic;

import darktorch.DarkTorchMod;
import darktorch.relic.Relics;
import darktorch.relic.Scrip;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** While the Scrip is worn, the inventory slot it keeps (the top left of the main inventory) has a stitched border, in any screen that shows it. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class ScripBorder {
    private ScripBorder() {}

    /** First draft by the Code thread (tools/draw_scrip_border.py); needs Astra's review. */
    private static final Identifier BORDER = DarkTorchMod.id("textures/gui/relic/scrip_border.png");

    @SubscribeEvent
    static void draw(ScreenEvent.Render.Foreground event) {
        var player = Minecraft.getInstance().player;
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> s) || player == null || !Relics.isWorn(player, Relics.SCRIP.get())) return;
        for (var slot : s.getMenu().slots)
            if (slot.container instanceof Inventory && slot.container == player.getInventory() && slot.getContainerSlot() == Scrip.SLOT && slot.isActive())
                event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, BORDER, s.getLeftPos() + slot.x - 1, s.getTopPos() + slot.y - 1, 0, 0, 18, 18, 18, 18);
    }
}
