package darktorch.garden.fledge;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** What a bird looks like: its four marks, and the colour its wingtips took where it was let go. */
public record Marks(Down down, Crown crown, Wings wings, Tail tail, @Nullable Down wingtips) {
    public static final Marks PLAIN = new Marks(Down.DUN, Crown.BARE, Wings.ONE, Tail.STUB, null);

    static final MapCodec<Marks> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Down.CODEC.optionalFieldOf("down", Down.DUN).forGetter(Marks::down),
            Crown.CODEC.optionalFieldOf("crown", Crown.BARE).forGetter(Marks::crown),
            Wings.CODEC.optionalFieldOf("wings", Wings.ONE).forGetter(Marks::wings),
            Tail.CODEC.optionalFieldOf("tail", Tail.STUB).forGetter(Marks::tail),
            Down.CODEC.optionalFieldOf("wingtips").forGetter(m -> Optional.ofNullable(m.wingtips)))
            .apply(i, (down, crown, wings, tail, tips) -> new Marks(down, crown, wings, tail, tips.orElse(null))));

    /** In one number, to send: eight bits of down, four of crown, four of wings, eight of tail, eight of wingtips (0 for none). */
    int packed() {
        return down.ordinal() | crown.ordinal() << 8 | wings.ordinal() << 12 | tail.ordinal() << 16 | (wingtips == null ? 0 : wingtips.ordinal() + 1) << 24;
    }

    static Marks unpacked(int n) {
        int tips = n >>> 24;
        return new Marks(Named.at(Down.values(), n & 255), Named.at(Crown.values(), n >> 8 & 15), Named.at(Wings.values(), n >> 12 & 15), Named.at(Tail.values(), n >> 16 & 255),
                tips == 0 ? null : Named.at(Down.values(), tips - 1));
    }
}
