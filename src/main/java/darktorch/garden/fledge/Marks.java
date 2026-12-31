package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * What a bird looks like: its four marks, where the trips went that earned three of them (its own trip, or for a mark kept from a parent an
 * ancestor's), which of the four were kept (nothing shows of a kept down), and the colour its outer wings took where it was let go (null before it ever was).
 */
public record Marks(Down down, Crown crown, Wings wings, Tail tail, Down crownFrom, Down wingsFrom, Down tailFrom, boolean crownKept, boolean wingsKept, boolean tailKept,
        boolean downKept, @Nullable Down wingOuter) {
    public static final Marks PLAIN = new Marks(Down.DUN, Crown.BARE, Wings.ONE, Tail.STUB, null);

    /** All four earned on its own trip. */
    public Marks(Down down, Crown crown, Wings wings, Tail tail, @Nullable Down wingOuter) {
        this(down, crown, wings, tail, down, down, down, false, false, false, false, wingOuter);
    }

    /** Let go somewhere: its outer wings take the colour of the place, unless they have one from somewhere deeper. */
    Marks released(Down at) {
        if (wingOuter != null && at.depth < wingOuter.depth) return this;
        return new Marks(down, crown, wings, tail, crownFrom, wingsFrom, tailFrom, crownKept, wingsKept, tailKept, downKept, at);
    }

    /** These, but with one of them kept from a parent. It still belongs to the trip that first earned it. */
    Marks keeping(Face face, Marks parent) {
        return switch (face) {
            case CROWN -> new Marks(down, parent.crown, wings, tail, parent.crownFrom, wingsFrom, tailFrom, true, wingsKept, tailKept, downKept, wingOuter);
            case DOWN -> new Marks(parent.down, crown, wings, tail, crownFrom, wingsFrom, tailFrom, crownKept, wingsKept, tailKept, true, wingOuter);
            case WINGS -> new Marks(down, crown, parent.wings, tail, crownFrom, parent.wingsFrom, tailFrom, crownKept, true, tailKept, downKept, wingOuter);
            case TAIL -> new Marks(down, crown, wings, parent.tail, crownFrom, wingsFrom, parent.tailFrom, crownKept, wingsKept, true, downKept, wingOuter);
        };
    }

    /** The order bird that these are the marks of, or null. */
    public @Nullable Order order() {
        return Order.of(this);
    }

    static final MapCodec<Marks> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Down.CODEC.optionalFieldOf("down", Down.DUN).forGetter(Marks::down),
            Crown.CODEC.optionalFieldOf("crown", Crown.BARE).forGetter(Marks::crown),
            Wings.CODEC.optionalFieldOf("wings", Wings.ONE).forGetter(Marks::wings),
            Tail.CODEC.optionalFieldOf("tail", Tail.STUB).forGetter(Marks::tail),
            Down.CODEC.optionalFieldOf("crown_from").forGetter(m -> Optional.of(m.crownFrom)),
            Down.CODEC.optionalFieldOf("wings_from").forGetter(m -> Optional.of(m.wingsFrom)),
            Down.CODEC.optionalFieldOf("tail_from").forGetter(m -> Optional.of(m.tailFrom)),
            Codec.BOOL.optionalFieldOf("crown_kept", false).forGetter(Marks::crownKept),
            Codec.BOOL.optionalFieldOf("wings_kept", false).forGetter(Marks::wingsKept),
            Codec.BOOL.optionalFieldOf("tail_kept", false).forGetter(Marks::tailKept),
            Codec.BOOL.optionalFieldOf("down_kept", false).forGetter(Marks::downKept),
            Down.CODEC.optionalFieldOf("wingtips").forGetter(m -> Optional.ofNullable(m.wingOuter)))
            .apply(i, (down, crown, wings, tail, cf, wf, tf, ck, wk, tk, dk, outer) -> new Marks(down, crown, wings, tail, cf.orElse(down), wf.orElse(down), tf.orElse(down), ck, wk, tk, dk, outer.orElse(null))));

    /** In one number, to send: from the bottom, eight bits of down, four of crown, four of wings, eight of tail, eight for each of the three trips, one for each kept (the down's last), and eight of outer wing (0 for none). */
    long packed() {
        return down.ordinal() | (long) crown.ordinal() << 8 | (long) wings.ordinal() << 12 | (long) tail.ordinal() << 16
                | (long) crownFrom.ordinal() << 24 | (long) wingsFrom.ordinal() << 32 | (long) tailFrom.ordinal() << 40
                | (crownKept ? 1L << 48 : 0) | (wingsKept ? 1L << 49 : 0) | (tailKept ? 1L << 50 : 0) | (downKept ? 1L << 51 : 0)
                | (wingOuter == null ? 0 : wingOuter.ordinal() + 1L) << 52;
    }

    static Marks unpacked(long n) {
        int outer = bits(n, 52, 255);
        return new Marks(down(bits(n, 0, 255)), Named.at(Crown.values(), bits(n, 8, 15)), Named.at(Wings.values(), bits(n, 12, 15)), Named.at(Tail.values(), bits(n, 16, 255)),
                down(bits(n, 24, 255)), down(bits(n, 32, 255)), down(bits(n, 40, 255)), bits(n, 48, 1) == 1, bits(n, 49, 1) == 1, bits(n, 50, 1) == 1, bits(n, 51, 1) == 1, outer == 0 ? null : down(outer - 1));
    }

    private static int bits(long n, int from, int mask) {
        return (int) (n >>> from) & mask;
    }

    private static Down down(int n) {
        return Named.at(Down.values(), n);
    }
}
