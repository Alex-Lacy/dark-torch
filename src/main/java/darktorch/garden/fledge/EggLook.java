package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;

/**
 * How an egg looks, on a back or in a nest.
 *
 * @param fill the colour climbing the shell: the down so far. Null before its trip has begun
 * @param was the colour before that one, still to be drawn under it while it climbs. Null if there was none
 * @param filled how far the colour has climbed, 1 to 6, or 0 with no colour
 * @param crack 0 none, 1 across the back, 2 all the way round
 * @param capAskew whoever carried it died
 * @param peepAt the game time it last peeped, or {@link #NEVER}
 * @param kept the shape on its cap: 0 none, or the {@link Face} that's up, plus one
 * @param also the second mark it keeps, counted the same way
 */
public record EggLook(@Nullable Down fill, @Nullable Down was, int filled, int crack, boolean capAskew, long peepAt, int kept, int also) {
    public static final long NEVER = -1;

    /** One that has been nowhere. */
    static EggLook laid(Bird egg) {
        return new EggLook(null, null, 0, 0, false, NEVER, egg.kept + 1, egg.second() + 1);
    }

    static final Codec<EggLook> CODEC = RecordCodecBuilder.create(i -> i.group(
            Down.CODEC.optionalFieldOf("fill").forGetter(e -> Optional.ofNullable(e.fill)),
            Down.CODEC.optionalFieldOf("was").forGetter(e -> Optional.ofNullable(e.was)),
            Codec.INT.optionalFieldOf("filled", 0).forGetter(EggLook::filled),
            Codec.INT.optionalFieldOf("crack", 0).forGetter(EggLook::crack),
            Codec.BOOL.optionalFieldOf("cap_askew", false).forGetter(EggLook::capAskew),
            Codec.LONG.optionalFieldOf("peep_at", NEVER).forGetter(EggLook::peepAt),
            Codec.INT.optionalFieldOf("kept", 0).forGetter(EggLook::kept),
            Codec.INT.optionalFieldOf("also", 0).forGetter(EggLook::also))
            .apply(i, (fill, was, filled, crack, askew, peep, kept, also) -> new EggLook(fill.orElse(null), was.orElse(null), filled, crack, askew, peep, kept, also)));

    private static final StreamCodec<ByteBuf, Optional<Down>> DOWN = ByteBufCodecs.VAR_INT.map(n -> n == 0 ? Optional.empty() : Optional.of(Named.at(Down.values(), n - 1)), d -> d.isEmpty() ? 0 : d.get().ordinal() + 1);

    static final StreamCodec<ByteBuf, EggLook> STREAM = StreamCodec.composite(DOWN, e -> Optional.ofNullable(e.fill), DOWN, e -> Optional.ofNullable(e.was),
            ByteBufCodecs.VAR_INT, EggLook::filled, ByteBufCodecs.VAR_INT, EggLook::crack, ByteBufCodecs.BOOL, EggLook::capAskew, ByteBufCodecs.VAR_LONG, EggLook::peepAt,
            ByteBufCodecs.VAR_INT, EggLook::kept, ByteBufCodecs.VAR_INT, EggLook::also,
            (fill, was, filled, crack, askew, peep, kept, also) -> new EggLook(fill.orElse(null), was.orElse(null), filled, crack, askew, peep, kept, also));
}
