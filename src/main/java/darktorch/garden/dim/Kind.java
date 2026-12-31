package darktorch.garden.dim;

/**
 * The kinds of Dim (spec section 5.1): one for each family of dark light. The head and tuft say which kind
 * a Dim is and never change; the tuft burns in the kind's colour. Server rules for lures and wants live in
 * {@code Arrivals}; this enum is only what both sides must agree on.
 */
public enum Kind {
    STUB(0xFFA028), FORK(0x38D8E8), FAN(0x58D870), VEE(0xF03828), HOOP(0xFFE8B0), STAIR(0xFFF078), PLUME(0xFF6030),
    SPIRE(0xF8F8FF), CROWN(0xFFD820), FIN(0x40E8D0), CAP(0xFFA890), GRIN(0xFF9010), CROAK(0xE8C050), TEAR(0xA050F0), COAL(0xD82818),
    /** The first two between-kinds (section 5.2). */
    TWIN(0xFFA028), DRIFT(0xC8F0FF);

    /** The colour its tuft burns (0xRRGGBB). A Croak's follows its froglight and is synced separately. */
    public final int tuft;

    Kind(int tuft) {
        this.tuft = tuft;
    }

    public static Kind of(int ordinal) {
        Kind[] all = values();
        return all[Math.floorMod(ordinal, all.length)];
    }
}
