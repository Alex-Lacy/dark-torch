package io.github.alexlacy.darktorch.client;

import io.github.alexlacy.darktorch.DarkTorchMod;
import io.github.alexlacy.darktorch.ModParticles;
import io.github.alexlacy.darktorch.darkness.DarknessEvents;
import it.unimi.dsi.fastutil.longs.LongIterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.SectionPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import io.github.alexlacy.darktorch.darkness.DarknessField;
import net.minecraft.world.phys.Vec3;

/**
 * Client-only: particle providers, re-meshing chunks when the darkness around them changes, and the
 * black fog that closes in when you walk into an abyssal core.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class DarkTorchClient {
    private DarkTorchClient() {}

    @SubscribeEvent
    public static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.VOID_MOTE.get(), VoidMoteParticle.Provider::new);
        event.registerSpriteSet(ModParticles.DARK_FLAME.get(), DarkFlameParticle.Provider::new);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        DarknessEvents.clientRedraw = sections -> {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) return;
            LongIterator it = sections.iterator();
            while (it.hasNext()) {
                long s = it.nextLong();
                level.setSectionDirtyWithNeighbors(SectionPos.x(s), SectionPos.y(s), SectionPos.z(s));
            }
        };
    }

    /** How far into a core the camera is (0..1), eased so the fog rolls in rather than snapping. */
    private static float inCore;
    private static long lastNanos;

    private static float coreFog() {
        long now = System.nanoTime();
        float dt = lastNanos == 0 ? 0f : Math.min(0.25f, (now - lastNanos) / 1e9f);
        lastNanos = now;
        float target = 0f;
        Minecraft mc = Minecraft.getInstance();
        DarknessField field = DarknessField.client();
        if (mc.player != null && field != null && !field.isEmpty()) {
            Vec3 eye = mc.player.getEyePosition();
            int depth = field.abyssAt((int) Math.floor(eye.x), (int) Math.floor(eye.y), (int) Math.floor(eye.z));
            target = Math.min(1f, depth / 4f);
        }
        // Closes in over about half a second, lifts a little slower.
        float rate = target > inCore ? 4f : 2.5f;
        inCore += (target - inCore) * Math.min(1f, rate * dt);
        if (inCore < 0.002f && target == 0f) inCore = 0f;
        return inCore;
    }

    @SubscribeEvent
    public static void fogColour(ViewportEvent.ComputeFogColor event) {
        float k = coreFog();
        if (k <= 0f) return;
        float keep = 1f - k;
        event.setRed(event.getRed() * keep);
        event.setGreen(event.getGreen() * keep);
        event.setBlue(event.getBlue() * keep);
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog event) {
        float k = inCore;
        if (k <= 0f) return;
        // Deep in a core you see about three blocks into pure black.
        event.setNearPlaneDistance(event.getNearPlaneDistance() * (1f - k));
        event.setFarPlaneDistance(event.getFarPlaneDistance() + (3.5f - event.getFarPlaneDistance()) * k);
    }
}
