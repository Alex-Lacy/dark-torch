package darktorch.garden.makeshift;

import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.parts.GameParts;
import darktorch.garden.makeshift.parts.PlayParts;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

/**
 * The soot picture on a makeshift's brow, which is what it wants. They are sent and kept by number, so add only at the end. Each has a picture,
 * cream outline and all, at {@code textures/entity/garden_makeshift_mark_<name>.png}, and what it wants is a {@link Doing} named in
 * {@code PlayParts.WANTS} or {@code GameParts.WANTS}.
 */
public enum Mark {
    NONE, FIST, BELL, LADDER, DARK, EYE, WAVE, FLAME, ECHO, CROWN, WHEEL, OAR, RAIN, PUFF, FAN, LAUREL, MOON, ROOT;

    /** Makes the thing it wants to do, one for each makeshift. Null if nothing has been written for it yet. */
    public @Nullable Supplier<Doing> want() {
        Supplier<Doing> w = PlayParts.WANTS.get(this);
        return w != null ? w : GameParts.WANTS.get(this);
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public static Mark of(int i) {
        return i >= 0 && i < values().length ? values()[i] : NONE;
    }
}
