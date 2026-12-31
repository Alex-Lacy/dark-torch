package darktorch.garden.fledge;

import com.mojang.serialization.Codec;

/** The colour of a bird's down, which is the deepest place its trip reached. Dun is plain. */
public enum Down {
    DUN, FROST, BRINE, SLATE, SOOT, EMBER, VIOLET;

    public static final Codec<Down> CODEC = Named.codec(values());
}
