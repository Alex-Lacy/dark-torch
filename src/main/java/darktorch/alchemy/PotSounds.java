package darktorch.alchemy;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The pot's own sounds: Minecraft's, under subtitles that say what the pot is doing (see darktorch_alchemy/sounds.json). */
public final class PotSounds {
    private PotSounds() {}

    private static final String NAMESPACE = "darktorch_alchemy";
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, NAMESPACE);

    public static final DeferredHolder<SoundEvent, SoundEvent>
            // What goes in.
            WAITS = sound("waits"), GULPS = sound("gulps"), POWDER = sound("powder"), ASH = sound("ash"), CANCELS = sound("cancels"), PAGE = sound("page"), BLOOD = sound("blood"),
            // What doesn't, and why.
            SPITS = sound("spits"), FULL = sound("full"), PAST = sound("past"), UNREADY = sound("unready"),
            // How it's coming along.
            HUMS = sound("hums"), BEATS = sound("beats"), RINGS = sound("rings"), SOURS = sound("sours"), SPOILS = sound("spoils"), PLOPS = sound("plops"),
            DIPS = sound("dips"),
            // Laid under one of the others, which speaks for both: these have no subtitle.
            SWIRL = sound("swirl"), GLINT = sound("glint"), QUENCH = sound("quench"), POP = sound("pop");

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String id) {
        return SOUNDS.register("pot." + id, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(NAMESPACE, "pot." + id)));
    }

    static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }
}
