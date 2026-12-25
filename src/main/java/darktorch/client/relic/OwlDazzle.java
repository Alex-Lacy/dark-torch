package darktorch.client.relic;

import darktorch.DarkTorchMod;
import darktorch.relic.Relics;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** The Owl's Eye's price: in daylight or light of 12 or more, the edges of your view wash out pale. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class OwlDazzle {
    private OwlDazzle() {}

    static final int STRONG = 12;
    /** How far in from each edge the wash reaches, as a share of the screen, and how pale it is at the very edge. */
    private static final float DEPTH = 0.22f, EDGE = 0.55f;
    private static float shown;

    @SubscribeEvent
    public static void overlay(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, DarkTorchMod.id("owl_dazzle"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) return;
            boolean on = Relics.isWorn(mc.player, Relics.OWLS_EYE.get()) && light(mc) >= STRONG;
            shown = Math.clamp(shown + (on ? 0.03f : -0.05f), 0f, 1f);
            if (shown <= 0) return;
            int w = g.guiWidth(), h = g.guiHeight(), steps = 12;
            for (int i = 0; i < steps; i++) {
                float k = 1 - i / (float) steps;
                int a = (int) (255 * EDGE * shown * k * k);
                int c = a << 24 | 0xF4F0E0;
                int dx = (int) (w * DEPTH / steps), dy = (int) (h * DEPTH / steps);
                int x0 = i * dx, y0 = i * dy;
                g.fill(x0, y0, w - x0, y0 + dy, c);
                g.fill(x0, h - y0 - dy, w - x0, h - y0, c);
                g.fill(x0, y0 + dy, x0 + dx, h - y0 - dy, c);
                g.fill(w - x0 - dx, y0 + dy, w - x0, h - y0 - dy, c);
            }
        });
    }

    /** The light at the eyes: block light, or sky light by day. */
    private static int light(Minecraft mc) {
        BlockPos at = BlockPos.containing(mc.player.getEyePosition());
        int block = mc.level.getBrightness(LightLayer.BLOCK, at);
        int sky = mc.level.isBrightOutside() ? mc.level.getBrightness(LightLayer.SKY, at) : 0;
        return Math.max(block, sky);
    }
}
