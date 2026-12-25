package darktorch.client.relic;

import darktorch.DarkTorchMod;
import darktorch.relic.Hoard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** A hoarder's row of pack, drawn as a column of nine places beside the inventory's right edge. The menu draws what is in them. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class HoardPanel {
    private HoardPanel() {}

    @SubscribeEvent
    public static void draw(ScreenEvent.Render.Background event) {
        if (!(event.getScreen() instanceof InventoryScreen s) || Minecraft.getInstance().player == null || !Hoard.rowOpen(Minecraft.getInstance().player)) return;
        GuiGraphicsExtractor g = event.getGuiGraphics();
        int x = s.getLeftPos() + Hoard.ROW_X - 8, y = s.getTopPos() + Hoard.ROW_Y - 4;
        RelicPanel.frame(g, x, y, 32, Hoard.ROW * 18 + 8);
        for (Slot slot : s.getMenu().slots)
            if (slot instanceof Hoard.Place && slot.isActive()) RelicPanel.well(g, s.getLeftPos() + slot.x - 1, s.getTopPos() + slot.y - 1, 18, 18);
    }
}
