package darktorch.client.relic;

import darktorch.DarkTorchMod;
import darktorch.relic.Relics;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.jspecify.annotations.Nullable;

/** The Crown of the Wood's pointer: a gold leaf at the edge of the screen, toward wherever the king is on this floor. */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class CrownPointer {
    private CrownPointer() {}

    private static @Nullable Vec3 king;
    private static long seen;

    static void seen(Vec3 at) {
        king = at;
        seen = Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime();
    }

    @SubscribeEvent
    public static void overlay(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, DarkTorchMod.id("crown_pointer"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null || king == null || mc.level.getGameTime() - seen > 50) return;
            Vec3 to = king.subtract(mc.player.position());
            double yaw = Math.toDegrees(Math.atan2(-to.x, to.z)) - mc.player.getYRot();
            double a = Math.toRadians(yaw);
            int w = g.guiWidth(), h = g.guiHeight();
            // On an ellipse just inside the screen's edge; straight ahead is the top.
            int x = (int) (w / 2 - Math.sin(a) * (w / 2 - 18)) - 8, y = (int) (h / 2 - Math.cos(a) * (h / 2 - 18)) - 8;
            g.item(new ItemStack(Relics.CROWN_OF_THE_WOOD.get()), x, y);
        });
    }
}
