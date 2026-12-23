package darktorch.raziel;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Who answers: the Book by itself, the Book in its socket in the machine, or the machine without it. */
public enum Mode {
    ALONE, SEATED, MACHINE;

    static final StreamCodec<ByteBuf, Mode> CODEC = ByteBufCodecs.VAR_INT.map(i -> values()[Math.floorMod(i, values().length)], Mode::ordinal);

    /** {@code awake}: whether it is dark enough for the Book. A Book asleep in the machine leaves the machine to answer. */
    static Mode of(boolean formed, boolean seated, boolean awake) {
        return !formed ? ALONE : seated && awake ? SEATED : MACHINE;
    }
}
