package io.github.alexlacy.darktorch;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    private ModSounds() {}

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, DarkTorchMod.MODID);

    /**
     * Played instead of the game's music near Abaddon: "Holy, Holy, Holy" (tune Nicea, John B. Dykes),
     * piano and organ, recorded by Rev. Clyde McLennan (smallchurchmusic.com, rights with Hymnary.org),
     * used under its permission for non-commercial use. See CREDITS.md.
     */
    public static final DeferredHolder<SoundEvent, SoundEvent> ABADDON_MUSIC = SOUNDS.register("music.abaddon",
            () -> SoundEvent.createVariableRangeEvent(DarkTorchMod.id("music.abaddon")));

    public static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }
}
