package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import org.jspecify.annotations.Nullable;

/** The ten order birds (spec 11): a floor's down, its tail and one crown, all of them earned on one trip. New ones go at the end, because they are sent by number. */
public enum Order {
    LIVING_ONE(Down.KETER, Tail.KETER_PLUME, Crown.HALO), STAR_SEER(Down.CHOKMAH, Tail.CHOKMAH_STAR, Crown.CAP), VALIANT_ONE(Down.BINAH, Tail.BINAH_VEIL, Crown.CROOKED),
    AMBER_ONE(Down.CHESED, Tail.CHESED_LOTUS, Crown.HALO), BURNING_ONE(Down.GEVURAH, Tail.GEVURAH_BLADE, Crown.SHARD), MESSENGER(Down.TIFERET, Tail.TIFERET_TWIN, Crown.CROOKED),
    EVERLASTING(Down.NETZACH, Tail.NETZACH_STEM, Crown.CROOKED), MORNING_SINGER(Down.HOD, Tail.HOD_ZIGZAG, Crown.CAP), ARK_WING(Down.YESOD, Tail.YESOD_HORNS, Crown.HALO),
    NEIGHBOUR(Down.MALKUTH, Tail.MALKUTH_LINKS, Crown.SHARD);

    public final Down down;
    public final Tail tail;
    public final Crown crown;

    Order(Down down, Tail tail, Crown crown) {
        this.down = down;
        this.tail = tail;
        this.crown = crown;
    }

    /** Which of them somebody with these marks is, or null. Its wings may be a parent's, but the other three are its own. */
    static @Nullable Order of(Marks m) {
        if (m.downKept() || m.crownKept() || m.tailKept()) return null;
        for (Order o : values()) if (o.down == m.down() && o.tail == m.tail() && o.crown == m.crown()) return o;
        return null;
    }

    public static final Codec<Order> CODEC = Named.codec(values());
}
