package darktorch.garden.fledge;

import com.mojang.serialization.Codec;

/** The way a bird has of coming down, learned where it was let go. */
public enum Manoeuvre {
    PLAIN, DROP, SKIM, STALL, SPIRAL;

    public static final Codec<Manoeuvre> CODEC = Named.codec(values());
}
