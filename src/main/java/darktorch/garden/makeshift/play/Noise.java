package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import java.util.function.Function;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/** The sounds a makeshift makes, which are those of its own blocks. They are only sounds: nothing in the world hears them. */
final class Noise {
    private Noise() {}

    static void make(Makeshift m, SoundEvent sound, float volume, float pitch) {
        m.level().playSound(null, m.getX(), m.getY(), m.getZ(), sound, SoundSource.NEUTRAL, volume, pitch);
    }

    /** One of its blocks, struck, stepped on or set down. */
    @SuppressWarnings("deprecation")
    static void of(Makeshift m, int place, Function<SoundType, SoundEvent> which, float volume, float pitch) {
        BlockState b = m.block(place);
        if (b == null) return;
        SoundType s = b.getSoundType();
        make(m, which.apply(s), volume * s.getVolume(), pitch * s.getPitch());
    }

    /** Its head's voice, saying one note, 0 to 24, as a note block over that block would play it. */
    static void sing(Makeshift m, int note, float volume) {
        BlockState b = m.block(Makeshift.HEAD);
        if (b == null) return;
        make(m, b.instrument().getSoundEvent().value(), volume, (float) Math.pow(2, (note - 12) / 12.0));
    }
}
