package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import org.jspecify.annotations.Nullable;

/** A way of coming down to the fist. Every flier knows the stoop, and learns the others where it's let go. New ones go at the end. */
public enum Manoeuvre {
    STOOP(null), DROP(null), SKIM(null), STALL(null),
    SPIRAL(Down.EMBER), HANG(Down.VIOLET), ASHFALL(Down.KETER), SHOOTING_STAR(Down.CHOKMAH), HUSH(Down.BINAH), FALSE_START(Down.DAAT), SQUALL(Down.CHESED),
    VERDICT(Down.GEVURAH), MIRROR(Down.TIFERET), SECOND_LIFE(Down.NETZACH), CORRIDOR(Down.HOD), TIDE(Down.YESOD), LANDFALL(Down.MALKUTH), HOMECOMING(Down.PARADISE);

    /** The dimension or floor that teaches it. The overworld's go by the kind of spot: {@link Places#teaches}. */
    final @Nullable Down taughtAt;

    Manoeuvre(@Nullable Down taughtAt) {
        this.taughtAt = taughtAt;
    }

    public static final Codec<Manoeuvre> CODEC = Named.codec(values());
}
