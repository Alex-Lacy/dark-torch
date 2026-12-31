package darktorch.garden.fledge;

import com.mojang.serialization.Codec;

/** How grown a bird is. */
public enum Stage {
    EGG, CHICK, FLIER;

    public static final Codec<Stage> CODEC = Named.codec(values());
}
