package darktorch.garden.fledge;

import com.mojang.serialization.Codec;

/**
 * The colour of a bird's down, which is where its trip went: the kinds of place in the overworld, the Nether, the End, and each floor of the
 * Abyss. Those before the Abyss are one flat colour; those of the Abyss have a breast of another. New ones go at the end, because they are sent by number.
 */
public enum Down {
    DUN(0, 0xB08A5A), FROST(0, 0xDDEBF2), BRINE(0, 0x2F8F8C), SLATE(0, 0x5E6672), SOOT(0, 0x24211F),
    EMBER(1, 0xE0561F), VIOLET(2, 0xD9A8E6),
    KETER(3, 0xF7F4EA, 0x8F8A84), CHOKMAH(4, 0x747A88, 0xF2E27A), BINAH(5, 0x14252B, 0xDAD8CE), DAAT(6, 0xC0C0C0, 0x2B2B2B),
    CHESED(7, 0x3F78C9, 0x8FE3DA), GEVURAH(8, 0x8E1420, 0xF08A1D), TIFERET(9, 0xEDB51F, 0xFFF6D2), NETZACH(10, 0x3E8E3A, 0xB8703F),
    HOD(11, 0xE07A24, 0xF1E6CC), YESOD(12, 0x6F5BB0, 0xF1F0FF), MALKUTH(13, 0x7A3E22, 0x8B8C46), PARADISE(14, 0xFFF8E1, 0xF0C95A, 0x6FBF3A);

    /** The stray's own grey, body and wings. No trip gives it. */
    public static final int STRAY_COLOUR = 0x9B9186;

    /** How deep the place is, shallowest 0. The deepest a trip reached decides, whatever the distance. */
    public final int depth;
    /** Colours, 0xRRGGBB: the body, the breast (the same as the body where it's flat), and the outer wing after being let go there. */
    public final int body, breast, outer;

    Down(int depth, int flat) {
        this(depth, flat, flat);
    }

    Down(int depth, int body, int breast) {
        this(depth, body, breast, breast);
    }

    Down(int depth, int body, int breast, int outer) {
        this.depth = depth;
        this.body = body;
        this.breast = breast;
        this.outer = outer;
    }

    /** It has a breast of its own colour, which only the Abyss gives. */
    public boolean twoTone() {
        return breast != body;
    }

    public static final Codec<Down> CODEC = Named.codec(values());
}
