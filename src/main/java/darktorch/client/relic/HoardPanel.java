package darktorch.client.relic;

import darktorch.DarkTorchMod;
import darktorch.relic.Hoard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** A hoarder's row of pack, a column of nine places beside the inventory's right edge: the mouth of a face lying on its side. The menu draws what is in them. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class HoardPanel {
    private static final Identifier MOUTH = DarkTorchMod.id("textures/gui/hoard_mouth.png");

    /** How far it stands out from the inventory's edge. */
    private static final int OUT = Hoard.ROW_X - 8 + 54 - 176;

    private HoardPanel() {}

    /** Whatever's on you is listed past the face, not over the mouth. */
    @SubscribeEvent
    public static void effects(ScreenEvent.RenderInventoryMobEffects event) {
        if (!(event.getScreen() instanceof InventoryScreen s) || Minecraft.getInstance().player == null || !Hoard.rowOpen(Minecraft.getInstance().player)) return;
        if (event.getAvailableSpace() - OUT < 120) event.setCompact(true);
        // With the recipe book open there isn't the room, and they lie over its cheek.
        event.setHorizontalOffset(Math.min(event.getHorizontalOffset() + OUT, s.width - 32));
    }

    @SubscribeEvent
    public static void draw(ScreenEvent.Render.Background event) {
        if (!(event.getScreen() instanceof InventoryScreen s) || Minecraft.getInstance().player == null || !Hoard.rowOpen(Minecraft.getInstance().player)) return;
        GuiGraphicsExtractor g = event.getGuiGraphics();
        int x = s.getLeftPos() + Hoard.ROW_X - 8, y = s.getTopPos() + Hoard.ROW_Y - 4;
        g.blit(RenderPipelines.GUI_TEXTURED, MOUTH, x, y, 0, 0, 54, 170, 54, 170);
        for (Slot slot : s.getMenu().slots)
            if (slot instanceof Hoard.Place && slot.isActive()) RelicPanel.well(g, s.getLeftPos() + slot.x - 1, s.getTopPos() + slot.y - 1, 18, 18);
    }
}
