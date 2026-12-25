package darktorch.client.relic;

import darktorch.DarkTorchMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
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

    private static final Identifier LEAF = DarkTorchMod.id("textures/gui/relic/gold_leaf.png");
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
            // On an ellipse just inside the screen's edge, its tip outward: straight ahead is the top, and what is to your right is on the right.
            g.pose().pushMatrix();
            g.pose().translate((float) (w / 2.0 + Math.sin(a) * (w / 2.0 - 18)), (float) (h / 2.0 - Math.cos(a) * (h / 2.0 - 18)));
            g.pose().rotate((float) a);
            g.blit(RenderPipelines.GUI_TEXTURED, LEAF, -8, -8, 0, 0, 16, 16, 16, 16);
            g.pose().popMatrix();
        });
    }
}
