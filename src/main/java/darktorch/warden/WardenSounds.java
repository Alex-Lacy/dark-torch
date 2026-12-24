package darktorch.warden;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Grave Warden's own sounds. For now each one plays a vanilla sound (see darktorch_warden/sounds.json) under its own subtitle. */
public final class WardenSounds {
    private WardenSounds() {}

    private static final String NAMESPACE = "darktorch_warden";
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, NAMESPACE);

    public static final DeferredHolder<SoundEvent, SoundEvent>
            TOLL = sound("toll"),
            KNELL = sound("knell"),
            AMBIENT = sound("ambient"),
            FOOT = sound("foot"),
            HURT = sound("hurt"),
            DEATH = sound("death"),
            GALLOP = sound("gallop"),
            REAR = sound("rear"),
            COLLAPSE = sound("collapse"),
            BONES = sound("bones"),
            RAISE = sound("raise"),
            SWEEP = sound("sweep"),
            THROW = sound("throw"),
            CLANG = sound("clang"),
            CATCH = sound("catch"),
            MEND = sound("mend");

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String id) {
        return SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(NAMESPACE, id)));
    }

    static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }
}
