package darktorch.garden.fledge.client;

import java.util.Map;
import org.jspecify.annotations.Nullable;

/** The colour each place gives (spec 3.1), by the name of its {@code Down}, so that adding or moving constants changes nothing here. */
final class Palette {
    /** The stray, which has been nowhere. */
    static final int STRAY = 0xFF9B9186;
    private static final int FLAT = 0;

    /** Body, breast ({@link #FLAT} if it's all one colour), and the outer wing after a release there. */
    record Place(int body, int breast, int outer) {
        boolean twoTone() {
            return breast != FLAT;
        }
    }

    private static final Place DUN = flat(0xB08A5A);
    private static final Map<String, Place> PLACES = Map.ofEntries(
            Map.entry("DUN", DUN), Map.entry("SOOT", flat(0x24211F)), Map.entry("SLATE", flat(0x5E6672)), Map.entry("BRINE", flat(0x2F8F8C)),
            Map.entry("FROST", flat(0xDDEBF2)), Map.entry("EMBER", flat(0xE0561F)), Map.entry("VIOLET", flat(0xD9A8E6)), Map.entry("PALE_VIOLET", flat(0xD9A8E6)),
            Map.entry("KETER", two(0xF7F4EA, 0x8F8A84)), Map.entry("CHOKMAH", two(0x747A88, 0xF2E27A)), Map.entry("BINAH", two(0x14252B, 0xDAD8CE)),
            Map.entry("DAAT", two(0xC0C0C0, 0x2B2B2B)), Map.entry("CHESED", two(0x3F78C9, 0x8FE3DA)), Map.entry("GEVURAH", two(0x8E1420, 0xF08A1D)),
            Map.entry("TIFERET", two(0xEDB51F, 0xFFF6D2)), Map.entry("NETZACH", two(0x3E8E3A, 0xB8703F)), Map.entry("HOD", two(0xE07A24, 0xF1E6CC)),
            Map.entry("YESOD", two(0x6F5BB0, 0xF1F0FF)), Map.entry("MALKUTH", two(0x7A3E22, 0x8B8C46)),
            Map.entry("PARADISE", new Place(0xFFFFF8E1, 0xFFF0C95A, 0xFF6FBF3A)));

    private Palette() {}

    private static Place flat(int body) {
        return new Place(0xFF000000 | body, FLAT, 0xFF000000 | body);
    }

    private static Place two(int body, int breast) {
        return new Place(0xFF000000 | body, 0xFF000000 | breast, 0xFF000000 | breast);
    }

    static Place of(@Nullable String down) {
        return down == null ? DUN : PLACES.getOrDefault(down, DUN);
    }

    static boolean knows(String down) {
        return PLACES.containsKey(down);
    }
}
