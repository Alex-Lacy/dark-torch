package darktorch.garden.yard;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** Who comes for a Field Day (The Yard, section 11), in the order they come: three children alike in build and dress, and the thing they're best at. */
enum School {
    HILL(1, List.of(Part.LEAF_HAT), "", FieldDay.Kind.SLIDE, List.of(Part.LEAF_HAT), 14, 3, Scratch.Of.STEPS),
    POND(-1, List.of(Part.BUCKET, Part.BOAT), "", FieldDay.Kind.POND, List.of(Part.BUCKET), 17, 4, Scratch.Of.WATER),
    NIGHT(0, List.of(Part.SCARF, Part.MASK), "binah", FieldDay.Kind.HIDE, List.of(Part.SCARF, Part.MASK), 20, 5, Scratch.Of.PERCH),
    // Their rain hats and frogs, and the rest that come from the floors, aren't parts yet: they wear what's nearest.
    RAIN(2, List.of(Part.LEAF_HAT, Part.BOAT), "chesed", FieldDay.Kind.OVER, List.of(Part.LEAF_HAT), 26, 6, Scratch.Of.WATER),
    FORGE(-3, List.of(Part.HORNS), "gevurah", FieldDay.Kind.PERCH, List.of(Part.HORNS), 29, 7, Scratch.Of.PERCH),
    PAPER(3, List.of(Part.FEATHER), "hod", FieldDay.Kind.THROW, List.of(Part.FEATHER), 32, 8, Scratch.Of.HOOP),
    OLD(0, List.of(Part.SCARF, Part.BELL), "old", FieldDay.Kind.HIDE, List.of(Part.SCARF), 35, 9, Scratch.Of.PERCH);

    final int lean, score, rally;
    /** One for each of them, round and round. */
    final List<Part> wears;
    /** What they're cut from: the end of the name of a child's skin, or nothing for field stone. */
    final String stone;
    final FieldDay.Kind best;
    final List<Part> suits;
    final Scratch.Of picture;

    School(int lean, List<Part> wears, String stone, FieldDay.Kind best, List<Part> suits, int score, int rally, Scratch.Of picture) {
        this.lean = lean;
        this.wears = wears;
        this.stone = stone;
        this.best = best;
        this.suits = suits;
        this.score = score;
        this.rally = rally;
        this.picture = picture;
    }

    String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    /** What's learned from them. */
    String trick() {
        return "school_" + id();
    }

    static @Nullable School of(int n) {
        return n < 0 || n >= values().length ? null : values()[n];
    }
}
