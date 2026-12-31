package darktorch.garden.dim;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The Dark Room's own sounds (the Dark Room spec, sections 6 and 11): Minecraft's sounds under names of ours, so that
 * the page's sound slider can tell them from everything else (see darktorch_garden_dim/sounds.json).
 */
public final class DimSounds {
    private DimSounds() {}

    public static final String NAMESPACE = "darktorch_garden_dim";
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, NAMESPACE);

    public static final DeferredHolder<SoundEvent, SoundEvent> TAP = sound("tap"), KNOCK = sound("knock"), RAP = sound("rap"), FEED = sound("feed"),
            CHIME = sound("chime"), SIP = sound("sip"), POP = sound("pop"), PUT = sound("put"), RING = sound("ring"), WARN = sound("warn");

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(NAMESPACE, name)));
    }

    static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }
}
