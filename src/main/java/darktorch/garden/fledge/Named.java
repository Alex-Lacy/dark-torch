package darktorch.garden.fledge;

import com.mojang.serialization.Codec;
import java.util.Locale;

/** Saves an enum by its name, so constants can be added or moved. A name nobody knows any more reads as the first, the plain one. */
final class Named {
    private Named() {}

    static <E extends Enum<E>> Codec<E> codec(E[] all) {
        return Codec.STRING.xmap(name -> {
            for (E e : all) if (e.name().equalsIgnoreCase(name)) return e;
            return all[0];
        }, e -> e.name().toLowerCase(Locale.ROOT));
    }

    /** For a number that came over the network. */
    static <E> E at(E[] all, int i) {
        return i >= 0 && i < all.length ? all[i] : all[0];
    }
}
