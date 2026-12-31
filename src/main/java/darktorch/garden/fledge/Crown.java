package darktorch.garden.fledge;

import com.mojang.serialization.Codec;

/** What a bird has on its head, which is how whoever carried it fared: unhit, hit, battered, or dead. */
public enum Crown {
    BARE, HALO, CAP, SHARD, CROOKED;

    public static final Codec<Crown> CODEC = Named.codec(values());
}
