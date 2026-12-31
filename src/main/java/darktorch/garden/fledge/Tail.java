package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import org.jspecify.annotations.Nullable;

/** A bird's tail, which is the last notable thing done while it was carried. A stub is plain. New ones go at the end, because they are sent by number. */
public enum Tail {
    STUB(false),
    /** Elder guardian, Wither, ender dragon, Abaddon. */
    SPINED_FAN(true), BLACK_PLUMES(true), STREAMER(true), BURNT_PINION(true),
    /** A night slept far from home, a fish caught, a ripe crop harvested, a trade with a villager. */
    CRESCENT(false), FISH(false), WHEAT(false), BOB(false),
    /** The Abyss, floor by floor: what each is for is in {@link AbyssDeeds}. Where its deed isn't a boss's end, it ranks with the peaceful ones. */
    KETER_PLUME(false), CHOKMAH_STAR(true), BINAH_VEIL(false), DAAT_FORK(false), CHESED_LOTUS(false), GEVURAH_BLADE(true), TIFERET_TWIN(true), NETZACH_STEM(true),
    HOD_ZIGZAG(true), YESOD_HORNS(false), MALKUTH_LINKS(true), PARADISE_SPRIG(false);

    /** It's for a boss, which counts above anything peaceful. */
    public final boolean boss;

    Tail(boolean boss) {
        this.boss = boss;
    }

    /** The floor of the Abyss it's for, or null. */
    public @Nullable Down floor() {
        return ordinal() < KETER_PLUME.ordinal() ? null : Down.valueOf(name().substring(0, name().indexOf('_')));
    }

    /** The same, by its name. */
    public static @Nullable Down floor(String name) {
        for (Tail t : values()) if (t.name().equals(name)) return t.floor();
        return null;
    }

    public static final Codec<Tail> CODEC = Named.codec(values());
}
