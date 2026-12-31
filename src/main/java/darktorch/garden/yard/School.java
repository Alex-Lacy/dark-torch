package darktorch.garden.yard;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** Who comes for a Field Day (The Yard, section 11), in the order they come: three children alike in build and dress, and the thing they're best at. */
enum School {
    HILL(1, List.of(Part.LEAF_HAT), "", FieldDay.Kind.SLIDE, List.of(Part.LEAF_HAT), 11, 3, Scratch.Of.SCHOOL_HILL),
    POND(-1, List.of(Part.BUCKET, Part.BOAT), "", FieldDay.Kind.POND, List.of(Part.BUCKET), 17, 4, Scratch.Of.SCHOOL_POND),
    NIGHT(0, List.of(Part.SCARF, Part.MASK), "binah", FieldDay.Kind.HIDE, List.of(Part.SCARF, Part.MASK), 20, 5, Scratch.Of.SCHOOL_NIGHT),
    RAIN(2, List.of(Part.FROG, Part.RAIN_HAT), "chesed", FieldDay.Kind.OVER, List.of(Part.FROG, Part.LEAF_HAT), 27, 6, Scratch.Of.SCHOOL_RAIN),
    FORGE(-3, List.of(Part.HORNS, Part.TONGS), "gevurah", FieldDay.Kind.PERCH, List.of(Part.SHELL_HAT, Part.HORNS, Part.RAVEN), 31, 7, Scratch.Of.SCHOOL_FORGE),
    PAPER(3, List.of(Part.PAPER_BIRD, Part.PAPER_HAT), "hod", FieldDay.Kind.THROW, List.of(Part.PAPER_BIRD, Part.LEAF_HAT), 35, 8, Scratch.Of.SCHOOL_PAPER),
    OLD(0, List.of(Part.SMALL_SERPENT, Part.MINERS_CANDLE, Part.MOON_BALL), "old", FieldDay.Kind.HIDE, List.of(Part.SCARF, Part.SMALL_SERPENT), 38, 9, Scratch.Of.SCHOOL_OLD);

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

    /** One of them, the nth, in what they wear. */
    YardChild child(net.minecraft.server.level.ServerLevel level, int n) {
        YardChild c = Yard.CHILD.get().create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        c.addTag(Tricks.PASSING);
        c.freed(true);
        c.face(2);
        c.leaning(lean);
        Part p = wears.get(n % wears.size());
        c.wear(p.place, p, Math.min(Part.LARGEST, 1 + ordinal() / 2));
        List<Temperament> as = List.of(Temperament.BOLD, Temperament.CAREFUL, Temperament.KIND);
        c.temperament(as.get((n + ordinal()) % as.size()));
        c.setData(FieldDay.STONE, ordinal() + 1);
        return c;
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
