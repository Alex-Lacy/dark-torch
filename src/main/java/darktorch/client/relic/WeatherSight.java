package darktorch.client.relic;

import darktorch.DarkTorchMod;
import darktorch.relic.Relics;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * The Weather Eye (relics/build-entries/06-gevurah.md): the world goes grey, and every projectile in flight within 48 blocks shows
 * where it will land: a white ring for others' shots, a thin grey one for your own, red for one that will hit you. The marks are
 * drawn over the grey, so they keep their colour.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class WeatherSight {
    private WeatherSight() {}

    static final double SEES = 48;
    private static final Identifier GREY = DarkTorchMod.id("weather_eye");

    private static final List<darktorch.relic.WeatherEye.Mark> MARKS = new ArrayList<>();

    static boolean wears(@Nullable Player p) {
        return p != null && Relics.isWorn(p, Relics.WEATHER_EYE.get());
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        boolean on = wears(mc.player);
        Identifier now = mc.gameRenderer.spectatedEntityPostEffect();
        if (on && now == null) mc.gameRenderer.setSpectatedEntityPostEffect(GREY);
        else if (!on && GREY.equals(now)) mc.gameRenderer.clearSpectatedEntityPostEffect();
        MARKS.clear();
        if (!on) return;
        for (Entity e : mc.level.getEntities((Entity) null, mc.player.getBoundingBox().inflate(SEES), e -> e instanceof Projectile && e.isAlive())) {
            if (e instanceof AbstractArrow a && a.getDeltaMovement().lengthSqr() < 1e-4) continue;
            var m = darktorch.relic.WeatherEye.land((Projectile) e, mc.player);
            if (m != null) MARKS.add(m);
        }
    }

    @SubscribeEvent
    public static void overlay(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.CROSSHAIR, DarkTorchMod.id("weather_marks"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (MARKS.isEmpty() || mc.player == null) return;
            Camera cam = mc.gameRenderer.mainCamera();
            for (var m : MARKS) {
                if (m.ground()) for (int k = 0; k < 16; k++) {
                    double a = k * Math.PI / 8;
                    dot(g, cam, m.at().add(Math.cos(a) * 0.6, 0.05, Math.sin(a) * 0.6), m.colour(), 1);
                }
                else {
                    dot(g, cam, m.at(), m.colour(), 2);
                    dot(g, cam, m.at().add(0, 0.35, 0), m.colour(), 1);
                    dot(g, cam, m.at().add(0, -0.35, 0), m.colour(), 1);
                }
            }
        });
    }

    /** A point of the world, on the screen. */
    private static void dot(GuiGraphicsExtractor g, Camera cam, Vec3 at, int colour, int r) {
        Vec3 rel = at.subtract(cam.position());
        Vector3fc f = cam.forwardVector(), u = cam.upVector(), l = cam.leftVector();
        double z = rel.x * f.x() + rel.y * f.y() + rel.z * f.z();
        if (z < 0.1) return;
        double x = -(rel.x * l.x() + rel.y * l.y() + rel.z * l.z()), y = rel.x * u.x() + rel.y * u.y() + rel.z * u.z();
        int w = g.guiWidth(), h = g.guiHeight();
        double scale = h / 2.0 / Math.tan(Math.toRadians(cam.getFov()) / 2);
        int sx = (int) (w / 2.0 + x / z * scale), sy = (int) (h / 2.0 - y / z * scale);
        g.fill(sx - r, sy - r, sx + r, sy + r, colour);
    }
}
