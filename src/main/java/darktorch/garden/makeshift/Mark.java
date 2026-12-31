package darktorch.garden.makeshift;

import darktorch.garden.makeshift.doing.Doing;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

/**
 * The soot picture on a makeshift's brow, which is what it wants. To add one: a line at the end here (they are sent by number) with the
 * {@link Doing} it wants, and a 7 by 7 picture, cream outline and all, at {@code textures/entity/garden_makeshift_mark_<name>.png}.
 */
public enum Mark {
    NONE(null);

    /** Makes the thing it wants to do, one for each makeshift. */
    public final @Nullable Supplier<Doing> want;

    Mark(@Nullable Supplier<Doing> want) {
        this.want = want;
    }

    public static Mark of(int i) {
        return i >= 0 && i < values().length ? values()[i] : NONE;
    }
}
