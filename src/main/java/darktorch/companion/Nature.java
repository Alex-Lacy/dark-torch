package darktorch.companion;

import net.minecraft.util.ByIdMap;
import java.util.function.IntFunction;

/** Which of the sefirot of feeling the Eleventh takes after. Set when it hatches, changed only by the forgetting. */
public enum Nature {
    /** Chesed. */
    KIND(0x3FA9FF, 1.0f),
    /** Gevurah. */
    FIERCE(0xD01838, 0.88f),
    /** Netzach. */
    STUBBORN(0x58E0A0, 0.8f),
    /** Hod, read as "Splendour". */
    SHOWOFF(0xFFA014, 1.12f),
    /** Yesod. */
    DREAMY(0x9A4DF5, 1.2f);

    public final int colour;
    /** How high its voice is. */
    public final float pitch;

    Nature(int colour, float pitch) {
        this.colour = colour;
        this.pitch = pitch;
    }

    private static final IntFunction<Nature> BY_ID = ByIdMap.continuous(Nature::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);

    public static Nature byId(int id) {
        return BY_ID.apply(id);
    }

    public String key() {
        return "companion.darktorch.nature." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
