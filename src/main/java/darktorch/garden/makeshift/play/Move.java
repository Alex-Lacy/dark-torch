package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import org.jspecify.annotations.Nullable;

/** The signature moves: one for each kind of feet and one for each mark. What a makeshift has learned is kept by these numbers, so add only at the end. */
public enum Move {
    HOP, WIGGLE, STOMP, TUMBLE, ROCK, SPIN, SLINK, PARADE,
    SHADOWBOX, NOTE, CLIMB, HIDE, STARE, REPEAT;

    public final int act = PlayActs.MOVE + ordinal();
    public final int bit = 1 << ordinal();

    public static Move of(Family feet) {
        return switch (feet) {
            case WOOL -> HOP;
            case HAY, SLIME -> WIGGLE;
            case METAL -> STOMP;
            case STONE, LOOSE -> TUMBLE;
            case WOOD -> ROCK;
            case ICE, GLASS -> SPIN;
            case DARK -> SLINK;
            case GILT -> PARADE;
        };
    }

    public static @Nullable Move of(Mark mark) {
        return switch (mark) {
            case FIST -> SHADOWBOX;
            case BELL -> NOTE;
            case LADDER -> CLIMB;
            case DARK -> HIDE;
            case EYE -> STARE;
            case ECHO -> REPEAT;
            default -> null;
        };
    }

    public static @Nullable Move ofAct(int act) {
        int i = act - PlayActs.MOVE;
        return i >= 0 && i < values().length ? values()[i] : null;
    }

    /** Whether its feet or its mark know this by themselves. */
    public boolean ownedBy(Makeshift m) {
        return of(m.family(Makeshift.FEET)) == this || of(m.mark()) == this;
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
