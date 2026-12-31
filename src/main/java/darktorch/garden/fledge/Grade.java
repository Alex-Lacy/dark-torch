package darktorch.garden.fledge;

import com.mojang.serialization.Codec;

/** How well a bird flies one way of coming down. Only its owner's catches raise it, and nothing ever lowers it. Sent by number: new ones go at the end. */
public enum Grade {
    ROUGH, CLEAN, FLOURISHED;

    static final Codec<Grade> CODEC = Named.codec(values());

    /** Ticks its landing takes over and above the plain one: a stumble and a hop, or a bow. */
    int landsLonger() {
        return switch (this) {
            case ROUGH -> Flair.STUMBLE;
            case CLEAN -> 0;
            case FLOURISHED -> Flair.BOW;
        };
    }

    /** What a chick keeps of a way it copies from a bird that flies it like this. */
    Grade taught() {
        return this == FLOURISHED ? CLEAN : ROUGH;
    }
}
