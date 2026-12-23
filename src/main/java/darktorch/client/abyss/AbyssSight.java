package darktorch.client.abyss;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Vector3f;

/**
 * Seeing in the Abyss. Without the sight of a full abyssal set or the Abyssal Halo, only what glows (or what a star
 * lights) shows. With it you see the land itself, as far as the floor allows, in the floor's own colour.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class AbyssSight {
    private AbyssSight() {}

    /** How the land looks to someone who sees: the light on an unlit block, the haze, and where it starts and ends. */
    private record Look(Vector3f light, float r, float g, float b, float near, float far) {}

    private static final Look KETER = new Look(new Vector3f(0.74f, 0.73f, 0.77f), 0.085f, 0.082f, 0.098f, 20, 126);
    private static final Look CHOKMAH = new Look(new Vector3f(0.52f, 0.56f, 0.66f), 0.024f, 0.027f, 0.043f, 14, 92);

    private static Look look(int slab) {
        return slab == AbyssMap.KETER ? KETER : CHOKMAH;
    }

    /** The slab the camera is in, or -1 if it isn't in the Abyss. */
    static int slab() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null || level.dimension() != Abyss.LEVEL) return -1;
        return Slabs.slabAt((long) Math.floor(mc.player.getX()), (long) Math.floor(mc.player.getZ()));
    }

    /** Eases between seeing and not, so gear going on or off doesn't snap. */
    private static float sight;
    private static long last;

    private static float sight() {
        long now = System.nanoTime();
        float dt = Math.min(0.25f, (now - last) / 1e9f), target = darktorch.client.Abyss.seesThrough() ? 1 : 0;
        last = now;
        sight += Math.clamp(target - sight, -dt * 1.5f, dt * 1.5f);
        return sight;
    }

    public static void lightmap(LightmapRenderState state) {
        int slab = slab();
        if (slab < 0) return;
        float s = sight();
        state.ambientColor = new Vector3f(look(slab).light).mul(s);
        state.skyFactor = 0;
        state.nightVisionEffectIntensity = 0;
        // Brightness lifts shadows, which would undo the dark; keep it where it does nothing.
        state.brightness = 0;
        state.blockFactor += flare() * 1.2f;
    }

    /** How bright the nearest star's flare is here, 0 to 1. */
    static float flare() {
        Minecraft mc = Minecraft.getInstance();
        AbyssMap map = AbyssLight.client();
        if (map == null || mc.player == null || slab() != AbyssMap.CHOKMAH) return 0;
        Vec3 p = virtual(mc.player.getEyePosition());
        AbyssMap.Star star = map.nearestStar(AbyssMap.CHOKMAH, p.x, p.y, p.z, 90);
        return star == null ? 0 : star.flare(mc.level.getGameTime() + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
    }

    /** A real position moved to the shared coordinates the map uses. */
    static Vec3 virtual(Vec3 real) {
        double fx = Math.floor(real.x), fz = Math.floor(real.z);
        return new Vec3(Slabs.virtualX((long) fx) + real.x - fx, real.y, Slabs.virtualZ((long) fz) + real.z - fz);
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog event) {
        int slab = slab();
        if (slab < 0) return;
        Look look = look(slab);
        event.setNearPlaneDistance(look.near);
        event.setFarPlaneDistance(look.far);
    }

    @SubscribeEvent
    public static void fogColour(ViewportEvent.ComputeFogColor event) {
        int slab = slab();
        if (slab < 0) return;
        Look look = look(slab);
        event.setRed(look.r * sight);
        event.setGreen(look.g * sight);
        event.setBlue(look.b * sight);
    }
}
