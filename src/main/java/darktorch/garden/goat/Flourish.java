package darktorch.garden.goat;

import darktorch.abyss.AbyssMap;
import org.jspecify.annotations.Nullable;

/** The trick hops that old goats teach whoever beats them: the fold's own, and one for each floor that has camps. They're only looks. None of them goes further than the plain hop would. */
public enum Flourish {
    BACKFLIP(GoatRecord.HOME, null, 1.3f), SPIN(AbyssMap.CHOKMAH, Mark.CHOKMAH, 1.2f), DIVE(AbyssMap.BINAH, Mark.BINAH, 1.4f), BOUNCE(AbyssMap.CHESED, Mark.CHESED, 0.9f), STAMP(AbyssMap.GEVURAH, Mark.GEVURAH, 1.4f),
    POSE(AbyssMap.TIFERET, Mark.TIFERET, 1.5f), SECOND(AbyssMap.NETZACH, Mark.NETZACH, 0.9f), BACKWARDS(AbyssMap.HOD, Mark.HOD, 0.9f), FLOAT(AbyssMap.YESOD, Mark.YESOD, 1.5f);

    /** Where the old goat that teaches it lives, what that one wears, and how high the hop goes at least. */
    final int floor;
    final @Nullable Mark wears;
    final float high;

    Flourish(int floor, @Nullable Mark wears, float high) {
        this.floor = floor;
        this.wears = wears;
        this.high = high;
    }

    static @Nullable Flourish of(int floor) {
        for (Flourish f : values()) if (f.floor == floor) return f;
        return null;
    }

    /** As a body is told of it: nought is none. */
    static @Nullable Flourish read(int n) {
        return n < 1 || n > values().length ? null : values()[n - 1];
    }
}
