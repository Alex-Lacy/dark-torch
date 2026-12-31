package darktorch.garden.fledge.client;

import darktorch.garden.fledge.FledgeBird;
import darktorch.garden.fledge.Marks;
import darktorch.garden.fledge.Stage;
import org.jspecify.annotations.Nullable;

/** What a bird looks like, apart from what it's doing. Places are kept by the name of their {@code Down}; a mark that wasn't inherited comes from the bird's own. */
record BirdLook(boolean chick, boolean stray, String down, Head crown, boolean crownKept, String crownFrom, int pairs, boolean wingsKept, String wingsFrom,
        String tail, boolean tailKept, String tailFrom, @Nullable String wingOuter) {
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
        // seam: down(), crown(), wings(), tail(), crownFrom(), wingsFrom(), tailFrom(), crownKept(), wingsKept(), tailKept(), wingOuter() and stray() replace marks()
        return of(bird.marks(), bird.stage() == Stage.CHICK);
    }

    static Doing doing(FledgeBird bird) {
        // seam: new Doing(Does.named(bird.act().name()), bird.actStart())
        return new Doing(switch (bird.act()) {
            case FledgeBird.FLYING_IN -> Does.FLY_IN;
            case FledgeBird.CLIMBING -> Does.CLIMB;
            default -> Does.SIT;
        }, -1);
    }

    /** Marks with no origins: all its own. */
    static BirdLook of(Marks marks, boolean chick) {
        String down = marks.down().name();
        // seam: a bird that is plain in everything passes for the stray until stray() says
        return new BirdLook(chick, !chick && marks.equals(Marks.PLAIN), down, Head.named(marks.crown().name()), false, down, marks.wings().ordinal() + 1, false, down,
                marks.tail().name(), false, down, marks.wingtips() == null ? null : marks.wingtips().name());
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
        return tailKept ? Palette.of(tailFrom).body() : body();
    }

    /** The part of the model that is its tail. The Abyss tails of spec 3.4 have no shapes yet, and show as the stub. */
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
            default -> "stub";
        };
    }
}
