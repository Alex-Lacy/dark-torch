package darktorch.client.relic;

import com.mojang.blaze3d.platform.InputConstants;
import darktorch.DarkTorchMod;
import darktorch.relic.RelicItem;
import darktorch.relic.RelicNet;
import darktorch.relic.RelicSlot;
import darktorch.relic.Relics;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** The relic panel beside the inventory: fourteen places in two columns, and which relic each of the three keys works. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class RelicPanel {
    private RelicPanel() {}

    private static final int CELL = 18, ROWS = 7, EDGE = 7, WIDE = EDGE * 2 + CELL * 2 + 2, HIGH = 166;
    private static final int TAB_W = 14, TAB_H = 16;

    private static boolean open = read();
    /** A place that was just refused, and when, so it can shake. */
    private static int refused = -1;
    private static long refusedAt;

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("darktorch-relic-panel.txt");
    }

    private static boolean read() {
        try {
            return !Files.exists(file()) || !Files.readString(file()).trim().equals("shut");
        } catch (IOException e) {
            return true;
        }
    }

    private static void toggle() {
        open = !open;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        try {
            Files.writeString(file(), open ? "open" : "shut");
        } catch (IOException e) {
            DarkTorchMod.LOGGER.warn("Couldn't remember whether the relic panel was open", e);
        }
    }

    /** The inventory screen the panel belongs beside, or null. */
    private static AbstractContainerScreen<?> host(Screen screen) {
        if (!Relics.ours() || Minecraft.getInstance().player == null) return null;
        if (screen instanceof InventoryScreen s) return s;
        return screen instanceof CreativeModeInventoryScreen c && c.isInventoryOpen() ? c : null;
    }

    private static int left(AbstractContainerScreen<?> s) {
        int x = s.getLeftPos();
        // An open recipe book keeps its place next to the inventory.
        if (s instanceof AbstractRecipeBookScreen<?> && x > (s.width - s.getImageWidth()) / 2 + 10) x -= 150;
        return Math.max(TAB_W, x - WIDE - 2);
    }

    private static int top(AbstractContainerScreen<?> s) {
        return s.getTopPos() + (s.getImageHeight() - HIGH) / 2;
    }

    /** Where a place's 16 by 16 square is. */
    private static int placeX(int left, int place) {
        return left + EDGE + 1 + place / ROWS * (CELL + 2);
    }

    private static int placeY(int top, int place) {
        return top + EDGE + 1 + place % ROWS * CELL;
    }

    private static int at(AbstractContainerScreen<?> s, double mx, double my) {
        if (!open) return -1;
        for (int i = 0; i < RelicSlot.PLACES.size(); i++) {
            int x = placeX(left(s), i), y = placeY(top(s), i);
            if (mx >= x - 1 && mx < x + 17 && my >= y - 1 && my < y + 17) return i;
        }
        return -1;
    }

    private static boolean onTab(AbstractContainerScreen<?> s, double mx, double my) {
        int x = tabX(s), y = top(s) + 4;
        return mx >= x && mx < x + TAB_W && my >= y && my < y + TAB_H;
    }

    private static int tabX(AbstractContainerScreen<?> s) {
        return open ? left(s) - TAB_W : left(s) + WIDE + 2 - TAB_W + 2;
    }

    private static boolean onPanel(AbstractContainerScreen<?> s, double mx, double my) {
        return open && mx >= left(s) && mx < left(s) + WIDE && my >= top(s) && my < top(s) + HIGH;
    }

    // ---- Drawing ----

    @SubscribeEvent
    public static void draw(ScreenEvent.Render.Foreground event) {
        AbstractContainerScreen<?> s = host(event.getScreen());
        if (s == null) return;
        GuiGraphicsExtractor g = event.getGuiGraphics();
        int mx = event.getMouseX(), my = event.getMouseY(), x = left(s), y = top(s);
        tab(g, tabX(s), y + 4, onTab(s, mx, my));
        if (onTab(s, mx, my)) g.setTooltipForNextFrame(Component.translatable(open ? "relic.darktorch.panel.close" : "relic.darktorch.panel.open"), mx, my);
        if (!open) return;
        Minecraft mc = Minecraft.getInstance();
        frame(g, x, y, WIDE, HIGH);
        List<ItemStack> worn = Relics.places(mc.player);
        int over = at(s, mx, my);
        for (int i = 0; i < worn.size(); i++) {
            int sx = placeX(x, i), sy = placeY(y, i);
            long since = System.currentTimeMillis() - refusedAt;
            if (i == refused && since < 300) sx += (int) Math.round(Math.sin(since / 18.0) * 2);
            ItemStack stack = worn.get(i);
            well(g, sx - 1, sy - 1, 18, 18);
            if (stack.isEmpty()) {
                g.blit(RenderPipelines.GUI_TEXTURED, icon(RelicSlot.PLACES.get(i)), sx, sy, 0, 0, 16, 16, 16, 16);
            } else {
                int colour = 0xFF000000 | (stack.getItem() instanceof RelicItem r ? r.grade.colour : 0xFFF2C14E);
                outline(g, sx - 1, sy - 1, 18, 18, colour);
                g.item(stack, sx, sy);
                g.itemDecorations(mc.font, stack, sx, sy);
            }
            if (i == over) g.fill(sx, sy, sx + 16, sy + 16, 0x60FFFFFF);
        }
        keys(g, mc, x, y, worn, mx, my);
        ItemStack carried = s.getMenu().getCarried();
        if (over < 0 || !carried.isEmpty()) return;
        ItemStack stack = worn.get(over);
        if (stack.isEmpty()) g.setTooltipForNextFrame(RelicSlot.PLACES.get(over).title(), mx, my);
        else g.setTooltipForNextFrame(mc.font, stack, mx, my);
    }

    /** The three keys along the foot, each with the relic it works. */
    private static void keys(GuiGraphicsExtractor g, Minecraft mc, int x, int y, List<ItemStack> worn, int mx, int my) {
        List<ItemStack> powers = RelicKeys.powers(worn);
        for (int k = 0; k < 3; k++) {
            int kx = x + EDGE - 1 + k * 14, ky = y + HIGH - 25;
            boolean set = k < powers.size();
            well(g, kx, ky, 13, 18);
            var pose = g.pose();
            if (set) {
                pose.pushMatrix();
                pose.translate(kx + 1.5f, ky + 0.5f);
                pose.scale(0.62f, 0.62f);
                g.item(powers.get(k), 0, 0);
                pose.popMatrix();
            }
            Component name = RelicKeys.KEYS[k].getTranslatedKeyMessage();
            pose.pushMatrix();
            pose.translate(kx + 6.5f, ky + 11.5f);
            pose.scale(0.7f, 0.7f);
            g.text(mc.font, name, -mc.font.width(name) / 2, 0, set ? 0xFFFFFFFF : 0xFF6F6F6F, set);
            pose.popMatrix();
            if (mx >= kx && mx < kx + 13 && my >= ky && my < ky + 18)
                g.setTooltipForNextFrame(set ? powers.get(k).getHoverName() : Component.translatable("relic.darktorch.panel.key"), mx, my);
        }
    }

    private static Identifier icon(RelicSlot slot) {
        return DarkTorchMod.id("textures/gui/relic/" + slot.id() + ".png");
    }

    private static void tab(GuiGraphicsExtractor g, int x, int y, boolean over) {
        frame(g, x, y, TAB_W + 2, TAB_H);
        g.blit(RenderPipelines.GUI_TEXTURED, DarkTorchMod.id("textures/gui/relic/tab.png"), x + 3, y + 3, 0, 0, 9, 10, 9, 10, over ? 0xFFFFE08A : 0xFFFFFFFF);
    }

    /** A raised plate, drawn as the inventory's own frame is. */
    private static void frame(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x + 2, y, x + w - 2, y + h, 0xFF000000);
        g.fill(x, y + 2, x + w, y + h - 2, 0xFF000000);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF000000);
        g.fill(x + 1, y + 2, x + w - 1, y + h - 2, 0xFF555555);
        g.fill(x + 2, y + 1, x + w - 2, y + h - 1, 0xFF555555);
        g.fill(x + 1, y + 2, x + w - 3, y + h - 3, 0xFFFFFFFF);
        g.fill(x + 2, y + 1, x + w - 3, y + h - 3, 0xFFFFFFFF);
        g.fill(x + 3, y + 3, x + w - 3, y + h - 3, 0xFFC6C6C6);
    }

    /** A sunken slot. */
    private static void well(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFFFFFFFF);
        g.fill(x, y, x + w - 1, y + h - 1, 0xFF373737);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF8B8B8B);
    }

    private static void outline(GuiGraphicsExtractor g, int x, int y, int w, int h, int colour) {
        g.fill(x, y, x + w, y + 1, colour);
        g.fill(x, y + h - 1, x + w, y + h, colour);
        g.fill(x, y + 1, x + 1, y + h - 1, colour);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, colour);
    }

    // ---- Clicking ----

    @SubscribeEvent
    public static void press(ScreenEvent.MouseButtonPressed.Pre event) {
        AbstractContainerScreen<?> s = host(event.getScreen());
        if (s == null) return;
        double mx = event.getMouseX(), my = event.getMouseY();
        if (onTab(s, mx, my)) {
            toggle();
            event.setCanceled(true);
            return;
        }
        boolean quick = event.getMouseButtonEvent().hasShiftDown();
        if (onPanel(s, mx, my)) {
            event.setCanceled(true);
            int place = at(s, mx, my);
            if (place >= 0 && (event.getButton() == InputConstants.MOUSE_BUTTON_LEFT || event.getButton() == InputConstants.MOUSE_BUTTON_RIGHT)) click(s, place, quick);
            return;
        }
        // Shift-click on a relic in the inventory puts it on.
        var slot = s.getHoveredSlot();
        dragging = slot != null && !s.getMenu().getCarried().isEmpty();
        if (open && quick && event.getButton() == InputConstants.MOUSE_BUTTON_LEFT && s instanceof InventoryScreen && slot != null && Relics.wearable(slot.getItem()) && slot.getItem().getCount() == 1
                && slot.container == Minecraft.getInstance().player.getInventory()) {
            ClientPacketDistributor.sendToServer(new RelicNet.Wear(slot.index));
            event.setCanceled(true);
        }
    }

    /** Whether the button went down on a slot with something held, which starts vanilla's drag to share a stack out. */
    private static boolean dragging;

    /** Letting go over the panel isn't letting go outside the window, which would throw what's held. */
    @SubscribeEvent
    public static void release(ScreenEvent.MouseButtonReleased.Pre event) {
        AbstractContainerScreen<?> s = host(event.getScreen());
        boolean drag = dragging;
        dragging = false;
        // A drag that ends over the panel is still vanilla's to finish, or it would stay under way.
        if (s != null && !drag && (onPanel(s, event.getMouseX(), event.getMouseY()) || onTab(s, event.getMouseX(), event.getMouseY()))) event.setCanceled(true);
    }

    private static void click(AbstractContainerScreen<?> s, int place, boolean quick) {
        ItemStack held = s.getMenu().getCarried(), on = Relics.places(Minecraft.getInstance().player).get(place);
        if (!held.isEmpty() && !quick && !RelicSlot.PLACES.get(place).takes(held)) {
            refused = place;
            refusedAt = System.currentTimeMillis();
            Minecraft.getInstance().player.sendOverlayMessage(Component.translatable("relic.darktorch.panel.refused"));
            return;
        }
        if (s instanceof CreativeModeInventoryScreen) {
            if (quick) {
                ClientPacketDistributor.sendToServer(new RelicNet.Click(place, true));
                return;
            }
            ClientPacketDistributor.sendToServer(new RelicNet.Set(place, held.isEmpty() ? ItemStack.EMPTY : held.copyWithCount(1)));
            s.getMenu().setCarried(on.copy());
        } else ClientPacketDistributor.sendToServer(new RelicNet.Click(place, quick));
    }
}
