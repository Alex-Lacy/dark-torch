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
    TWIN(0xFFA028), DRIFT(0xC8F0FF),
    /** The other ten between-kinds (section 14), each drawn by a pair of dark lights. */
    GLINT(0xC8F0A0), SOOT(0xE8B070), BELL(0xF8D890), MOSS(0x90D860), SMOULDER(0xF05020), FROST(0xD0F0FF), ECHO_EAR(0xE87048),
    LUMP(0xF0A050), NEEDLE(0xFFFFD0), WEEP(0x7880F8),
    /** The four odd ones (section 5.3): what draws each is picked by the world's seed. */
    KNOT(0xE070C0), BLOT(0x7060E0), HUSH(0xB0C0D0), STRAY(0xC0E060),
    /** The nine deep kinds (sections 5.4 and 10), Chokmah to Malkuth; none for Keter or Da'at. */
    STAR_COUNTER(0xD8E0F0), SITTER(0x8098B8), DRIP(0x4890F0), CINDER(0xF04830), LITTLE_SUN(0xFFC830), SPROUT(0x60D050),
    ECHO(0xF4F0E0), MOON_CALF(0xE8E4F8), LAST_ONE(0xFFB868);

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
