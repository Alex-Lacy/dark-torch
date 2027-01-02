package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssEyes;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** The eyes' glare (abyss-eyes-spec.md section 3): under open sky by day the edges of the screen bloom and whiten, more with more eyes. It never narrows what you see. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class EyeGlare {
    private EyeGlare() {}

    /** How far in from each edge it reaches at most, and how white the very edge is. */
    private static final float DEPTH = 0.3f, EDGE = 0.5f;
    private static float shown;

    /** What the Lid and manna do, told on the item. */
    @SubscribeEvent
    public static void tooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
        var s = event.getItemStack();
        if (s.is(darktorch.abyss.AbyssBlocks.SEWN_LID.get()) || s.is(darktorch.abyss.AbyssBlocks.MANNA.get()))
            event.getToolTip().add(net.minecraft.network.chat.Component.translatable(s.getItem().getDescriptionId() + ".does").withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    @SubscribeEvent
    public static void overlay(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, DarkTorchMod.id("eye_glare"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) return;
            float want = AbyssEyes.glare(mc.player);
            shown += Math.clamp(want - shown, -0.02f, 0.01f);
            if (shown <= 0.002f) return;
            // A slow swell, as if the light came and went.
            float swell = 0.85f + 0.15f * (float) Math.sin((mc.player.tickCount + delta.getGameTimeDeltaPartialTick(false)) / 37.0);
            int w = g.guiWidth(), h = g.guiHeight(), steps = 14;
            float depth = DEPTH * (0.4f + 0.6f * shown);
            for (int i = 0; i < steps; i++) {
                float k = 1 - i / (float) steps;
                int a = (int) (255 * EDGE * shown * swell * k * k * k);
                int c = a << 24 | 0xFFFBEA;
                int dx = Math.max(1, (int) (w * depth / steps)), dy = Math.max(1, (int) (h * depth / steps));
                int x0 = i * dx, y0 = i * dy;
                g.fill(x0, y0, w - x0, y0 + dy, c);
                g.fill(x0, h - y0 - dy, w - x0, h - y0, c);
                g.fill(x0, y0 + dy, x0 + dx, h - y0 - dy, c);
                g.fill(w - x0 - dx, y0 + dy, w - x0, h - y0 - dy, c);
            }
        });
    }
}
