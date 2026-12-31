package darktorch.garden.fledge;

import com.mojang.serialization.Codec;

/** How many pairs of wings a bird has, which is how far its trip went. */
public enum Wings {
    ONE, TWO, THREE;

    public static final Codec<Wings> CODEC = Named.codec(values());
}
