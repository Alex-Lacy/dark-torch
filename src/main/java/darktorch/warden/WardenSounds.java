package darktorch.warden;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Grave Warden's own sounds: Minecraft sounds under its own subtitles (see darktorch_warden/sounds.json), with our own recordings laid over them. */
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

    /**
     * Our own sounds (AL approved 2026-12-23), each laid over the Minecraft sound it plays with at pitch 1, while
     * that one is turned down in sounds.json. The files hold the balance between the two.
     */
    public static final DeferredHolder<SoundEvent, SoundEvent>
            BELL = sound("bell"),
            APPEAR = sound("appear"),
            REAR_CRY = sound("rear_cry"),
            REAR_STAMP = sound("rear_stamp"),
            CHARGE_SWELL = sound("charge_swell"),
            HOOF = sound("hoof"),
            CHARGE_HIT = sound("charge_hit"),
            SCYTHE_RAISE = sound("scythe_raise"),
            SCYTHE_SWING = sound("scythe_swing"),
            CLIMB = sound("climb"),
            CLIMB_BONES = sound("climb_bones"),
            HORSE_FALL = sound("horse_fall"),
            BONES_BREAK = sound("bones_break"),
            BONES_THUD = sound("bones_thud");

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String id) {
        return SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(NAMESPACE, id)));
    }

    static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }
}
