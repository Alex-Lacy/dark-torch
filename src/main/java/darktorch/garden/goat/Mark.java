package darktorch.garden.goat;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/** What a goat can take from its owner, and where on its body that shows (goat concept, section 4). Saved by name, so the order may change. */
public enum Mark implements StringRepresentable {
    // Troubles of the overworld.
    BURNED(Place.FLEECE), BLASTED(Place.FLEECE), DROWNED(Place.FLEECE), FROZEN(Place.FLEECE), SCULKED(Place.FLEECE),
    FELL(Place.LEGS), WEBBED(Place.LEGS), MAULED(Place.LEGS),
    STRUCK(Place.HORNS), SHOT(Place.HORNS), THROWN(Place.HORNS), PRICKED(Place.HORNS), WHEEL(Place.HORNS),
    DARK(Place.EYES), DIZZY(Place.EYES), HUNGRY(Place.EYES),
    // One to each floor climbed out of.
    CHOKMAH(Place.EYES), BINAH(Place.LEGS), DAAT(Place.FLEECE), CHESED(Place.FLEECE), GEVURAH(Place.FLEECE), TIFERET(Place.HORNS),
    NETZACH(Place.HORNS), HOD(Place.FLEECE), YESOD(Place.EYES), MALKUTH(Place.FLEECE);

    /** The four places a mark is worn, one mark to each. */
    public enum Place { HORNS, FLEECE, LEGS, EYES }

    public static final Codec<Mark> CODEC = StringRepresentable.fromEnum(Mark::values);
    public final Place place;

    Mark(Place place) {
        this.place = place;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Which mark is worn at a place, out of the number the client is sent: eight bits to a place, nought for none. */
    public static @org.jspecify.annotations.Nullable Mark worn(int packed, Place at) {
        int i = packed >> at.ordinal() * 8 & 0xFF;
        return i == 0 || i > values().length ? null : values()[i - 1];
    }
}
