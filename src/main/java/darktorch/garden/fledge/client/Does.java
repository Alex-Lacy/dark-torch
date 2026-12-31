package darktorch.garden.fledge.client;

import org.jspecify.annotations.Nullable;

/** What a bird is doing, as it's drawn. The first group are the server's acts, by the same names; the rest are only drawn, until something asks for them. */
enum Does {
    SIT, SLEEP, FLY_IN, CLIMB, HATCH, HOP, FAIL_HOP, STRETCH, BOB, LAY, LOOK_OUT, ROUND, STOOP, FLARE, LAND, EARLY_MISS, LATE_MISS, ON_FIST,
    SHOW_CROWN, SHOW_DOWN, SHOW_WINGS, SHOW_TAIL,
    NO_PERCH, COPY_TOPPLE, DANGLE,
    HOP_LEFT, HOP_RIGHT, SHUFFLE, GLARE, PREEN,
    SAIL, HOVER, TUMBLE, BOARD, LEAVE;

    /** Ticks from the start of hatching: the cap lifts and the chick is there; its head snaps round to its owner; the shell falls; the crown comes. */
    static final int CAP_LIFTS = 84, HOLD_BEGINS = 87, HOLD_ENDS = 107, EYES_TURN = 122, EYES_MEET = 126, SHELL_FALLS = 150, SHELL_FALLEN = 158, CROWN_COMES = 174, STARED_AT = 40;

    static Does named(@Nullable String name) {
        for (Does d : values()) if (d.name().equalsIgnoreCase(name)) return d;
        return SIT;
    }

    boolean flies() {
        return switch (this) {
            case FLY_IN, CLIMB, ROUND, STOOP, LATE_MISS, SAIL, HOVER, TUMBLE, BOARD, LEAVE -> true;
            default -> false;
        };
    }

    /** It goes from this straight into the next with no fading, because one movement starts where the other ends. */
    int fadeInto(Does next) {
        if (this == EARLY_MISS || this == HOP_LEFT || this == HOP_RIGHT || next == HATCH) return 0;
        if (next == FLARE) return this == STOOP ? 0 : 2;
        if (this == TUMBLE || next == TUMBLE || next == LEAVE) return 3;
        if (next == LAND) return this == FLARE ? 0 : 4;
        if (this == HOP || next == HOP) return 2;
        if (next == STOOP || next == CLIMB || next == ROUND) return 3;
        if (this == SLEEP || next == SLEEP) return 12;
        return 6;
    }
}
