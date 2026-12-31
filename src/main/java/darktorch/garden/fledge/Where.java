package darktorch.garden.fledge;

import com.mojang.serialization.Codec;

/** Where a bird is. Only one in its nest has a body the loft keeps; one on the wheel is drawn, not stood anywhere. */
public enum Where {
    NEST, CARRIED, FLYING, WHEEL;

    public static final Codec<Where> CODEC = Named.codec(values());
}
