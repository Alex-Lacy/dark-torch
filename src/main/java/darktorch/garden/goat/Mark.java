package darktorch.garden.goat;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/** What a goat can take from its owner, and where on its body that shows (goat concept, section 4). Saved by name, so the order may change. */
public enum Mark implements StringRepresentable {
    BURNED(Place.FLEECE), BLASTED(Place.FLEECE), DROWNED(Place.FLEECE), FROZEN(Place.FLEECE),
    FELL(Place.LEGS), WEBBED(Place.LEGS), MAULED(Place.LEGS),
    STRUCK(Place.HORNS), SHOT(Place.HORNS),
    THE_DARK(Place.EYES), POISONED(Place.EYES), STARVED(Place.EYES);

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
