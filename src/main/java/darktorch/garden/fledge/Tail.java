package darktorch.garden.fledge;

import com.mojang.serialization.Codec;

/** A bird's tail, which is what was beaten while it was carried. A stub is plain. */
public enum Tail {
    STUB, SPINED_FAN, BLACK_PLUMES, STREAMER, BURNT_PINION;

    public static final Codec<Tail> CODEC = Named.codec(values());
}
