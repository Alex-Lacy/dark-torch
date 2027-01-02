package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import org.jspecify.annotations.Nullable;

/** The signature moves: one for each kind of feet and one for each mark. What a makeshift has learned is kept by these numbers, so add only at the end. */
public enum Move {
    HOP, WIGGLE, STOMP, TUMBLE, ROCK, SPIN, SLINK, PARADE,
    SHADOWBOX, NOTE, CLIMB, HIDE, STARE, REPEAT,
    // By feet, and then by mark.
    WOBBLE, TIPTOE, HEAP, DUST, ORBIT, VIGIL, SHAKE, FUME, LAP, FILE, DOZE, STAND,
    SPLASH, WARM, REGAL, CARTWHEEL, ROW, DRIZZLE, PUFF, STRUT, POSE, LEAP, PLANT;

    /** How many are numbered from {@link PlayActs#MOVE}. The rest go on from {@link PlayActs#MORE_MOVES}. */
    private static final int BEFORE = 14;

    public final int act = ordinal() < BEFORE ? PlayActs.MOVE + ordinal() : PlayActs.MORE_MOVES + ordinal() - BEFORE;
    public final long bit = 1L << ordinal();

    public static Move of(Family feet) {
        return switch (feet) {
            case WOOL -> HOP;
            case HAY -> WIGGLE;
            case METAL -> STOMP;
            case STONE -> TUMBLE;
            case WOOD -> ROCK;
            case ICE -> SPIN;
            case DARK -> SLINK;
            case GILT -> PARADE;
            case SLIME -> WOBBLE;
            case GLASS -> TIPTOE;
            case LOOSE -> HEAP;
            case ASH -> DUST;
            case STAR -> ORBIT;
            case NIGHT -> VIGIL;
            case MERCY -> SHAKE;
            case WRATH -> FUME;
            case LAUREL -> LAP;
            case PAPER -> FILE;
            case DREAM -> DOZE;
            case KINGDOM -> STAND;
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
            case WAVE -> SPLASH;
            case FLAME -> WARM;
            case CROWN -> REGAL;
            case WHEEL -> CARTWHEEL;
            case OAR -> ROW;
            case RAIN -> DRIZZLE;
            case PUFF -> PUFF;
            case FAN -> STRUT;
            case LAUREL -> POSE;
            case MOON -> LEAP;
            case ROOT -> PLANT;
            case NONE -> null;
        };
    }

    public static @Nullable Move ofAct(int act) {
        int i = act - PlayActs.MOVE, more = act - PlayActs.MORE_MOVES + BEFORE;
        if (i >= 0 && i < BEFORE) return values()[i];
        return more >= BEFORE && more < values().length ? values()[more] : null;
    }

    /** Whether its feet or its mark know this by themselves. */
    public boolean ownedBy(Makeshift m) {
        return of(m.family(Makeshift.FEET)) == this || of(m.mark()) == this;
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
