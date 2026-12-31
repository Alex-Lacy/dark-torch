package darktorch.garden.fledge.client;

import darktorch.garden.fledge.Down;
import darktorch.garden.fledge.FledgeBird;
import darktorch.garden.fledge.Marks;
import darktorch.garden.fledge.Stage;
import darktorch.garden.fledge.Tail;
import org.jspecify.annotations.Nullable;

/** What a bird looks like, apart from what it's doing. Places are kept by the name of their {@code Down}; a mark that wasn't inherited comes from the bird's own. */
record BirdLook(boolean chick, boolean stray, String down, Head crown, boolean crownKept, String crownFrom, int pairs, boolean wingsKept, String wingsFrom,
        String tail, boolean tailKept, String tailFrom, @Nullable String wingOuter, boolean order) {
    enum Head {
        BARE, HALO, CAP, SHARD, CROOKED;

        static Head named(String name) {
            for (Head h : values()) if (h.name().equalsIgnoreCase(name)) return h;
            return BARE;
        }
    }

    /** What it is doing, and the game time it began, or -1 if nobody said. */
    record Doing(Does does, long since) {}

    /** The only place that reads a body. */
    static BirdLook of(FledgeBird bird) {
        return of(bird.marks(), bird.stage() == Stage.CHICK, bird.stray());
    }

    static Doing doing(FledgeBird bird) {
        return new Doing(Does.named(bird.act().name()), bird.actStart());
    }

    static BirdLook of(Marks m, boolean chick, boolean stray) {
        return new BirdLook(chick, stray, m.down().name(), Head.named(m.crown().name()), m.crownKept(), m.crownFrom().name(), m.wings().ordinal() + 1, m.wingsKept(), m.wingsFrom().name(),
                m.tail().name(), m.tailKept(), m.tailFrom().name(), m.wingOuter() == null ? null : m.wingOuter().name(), !stray && m.order() != null);
    }

    int body() {
        return stray ? Palette.STRAY : Palette.of(down).body();
    }

    int wings() {
        return wingsKept ? Palette.of(wingsFrom).body() : body();
    }

    /** Before it is first let go, the outer boards are the colour of the inner. */
    int tips() {
        return wingOuter == null ? wings() : Palette.of(wingOuter).outer();
    }

    int tailRoot() {
        if (tailKept) return Palette.of(tailFrom).body();
        // The Abyss's tails are all of their own floor.
        Down floor = Tail.floor(tail);
        return floor == null ? body() : Palette.of(floor.name()).body();
    }

    /** The part of the model that is its tail. Those of the Abyss go by their own names. */
    String tailPart() {
        return "tail_" + switch (tail) {
            case "CRESCENT" -> "crescent";
            case "FISH", "FISH_TAIL", "FORKED" -> "fish";
            case "WHEAT", "WHEAT_EAR" -> "wheat";
            case "BOB" -> "bob";
            case "SPINED_FAN", "FAN" -> "fan";
            case "BLACK_PLUMES", "THREE_PLUMES", "PLUMES" -> "plumes";
            case "STREAMER" -> "streamer";
            case "BURNT_PINION", "SCORCHED_FEATHER", "FEATHER" -> "feather";
            case "STUB" -> "stub";
            default -> tail.toLowerCase(java.util.Locale.ROOT);
        };
    }
}
