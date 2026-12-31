package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** What a player has on their back, for everyone who can see them to draw: an egg and how its shell looks, and a flier. The birds themselves are in {@link Lofts}. */
public record Sling(Optional<Shell> egg, Optional<Marks> flier) {
    public static final Sling EMPTY = new Sling(Optional.empty(), Optional.empty());

    /** The shell shows the trip so far: the colour of the deepest place, and the damage taken, as cracks. */
    public record Shell(Down down, int cracks) {
        static final Codec<Shell> CODEC = RecordCodecBuilder.create(i -> i.group(Down.CODEC.optionalFieldOf("down", Down.DUN).forGetter(Shell::down),
                Codec.INT.optionalFieldOf("cracks", 0).forGetter(Shell::cracks)).apply(i, Shell::new));
        static final StreamCodec<ByteBuf, Shell> STREAM = StreamCodec.composite(ByteBufCodecs.VAR_INT.map(n -> Named.at(Down.values(), n), Down::ordinal), Shell::down,
                ByteBufCodecs.VAR_INT, Shell::cracks, Shell::new);
    }

    static final MapCodec<Sling> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Shell.CODEC.optionalFieldOf("egg").forGetter(Sling::egg),
            Marks.CODEC.codec().optionalFieldOf("flier").forGetter(Sling::flier)).apply(i, Sling::new));
    static final StreamCodec<ByteBuf, Sling> STREAM = StreamCodec.composite(ByteBufCodecs.optional(Shell.STREAM), Sling::egg,
            ByteBufCodecs.optional(ByteBufCodecs.INT.map(Marks::unpacked, Marks::packed)), Sling::flier, Sling::new);

    boolean empty() {
        return egg.isEmpty() && flier.isEmpty();
    }

    static Sling of(Loft loft) {
        Bird egg = loft.carried(Stage.EGG), flier = loft.carried(Stage.FLIER);
        return new Sling(egg == null ? Optional.empty() : Optional.of(new Shell(loft.trip.deepest, (int) loft.trip.damage)), flier == null ? Optional.empty() : Optional.of(flier.marks));
    }
}
