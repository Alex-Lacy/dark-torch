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

/** Client-only: particle providers, and re-meshing chunks when the darkness around them changes. */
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
}
