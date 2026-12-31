package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What a player has asked of the loft's birds (spec 14), kept for them on the server.
 *
 * @param quiet softer sounds and fewer of them, for this player
 * @param gentle no flashes, for this player
 * @param flock their own birds overhead can be seen, by anybody
 * @param wholeCatch the page's gentle catch: for them all of the window counts as on the beat
 */
public record Settings(boolean quiet, boolean gentle, boolean flock, boolean wholeCatch) {
    public Settings(boolean quiet, boolean gentle, boolean flock) {
        this(quiet, gentle, flock, false);
    }

    /** The gentle ones, until they say otherwise. */
    public static final Settings FIRST = new Settings(true, true, true);

    static final Codec<Settings> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.optionalFieldOf("quiet", true).forGetter(Settings::quiet),
            Codec.BOOL.optionalFieldOf("no_flashes", true).forGetter(Settings::gentle),
            Codec.BOOL.optionalFieldOf("flock", true).forGetter(Settings::flock),
            Codec.BOOL.optionalFieldOf("gentle_catch", false).forGetter(Settings::wholeCatch)).apply(i, Settings::new));

    static final StreamCodec<ByteBuf, Settings> STREAM = StreamCodec.composite(ByteBufCodecs.BOOL, Settings::quiet, ByteBufCodecs.BOOL, Settings::gentle, ByteBufCodecs.BOOL, Settings::flock, ByteBufCodecs.BOOL, Settings::wholeCatch, Settings::new);
}
