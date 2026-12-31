package darktorch.garden.yard;

/** Movements of the floor parts and the camp games, numbered after {@link Acts}' own. {@code client/YardToysClient} says how each is drawn. */
public final class Poses {
    private Poses() {}

    /** Skipping, a jump to catch something, a low flick over water, copying somebody, king of the castle, a statue in the sun, a throw, sleepwalking, and patting mud flat. */
    public static final int SKIP = Acts.OTHERS + 1, SNATCH = Acts.OTHERS + 2, SKIM = Acts.OTHERS + 3, COPY = Acts.OTHERS + 4, KING = Acts.OTHERS + 5, STATUE = Acts.OTHERS + 6, THROW = Acts.OTHERS + 7, SLEEPWALK = Acts.OTHERS + 8, KNEAD = Acts.OTHERS + 9;
    /** What they do for the yard: a bucket tipped out and one looked into, a note block struck, down on a plate with both feet and a look to that side, a bell rung with all of her, a wave with the other hand, and sand patted. */
    public static final int POUR = Acts.OTHERS + 10, PEER = Acts.OTHERS + 11, STRIKE = Acts.OTHERS + 12, STAMP_LEFT = Acts.OTHERS + 13, STAMP_RIGHT = Acts.OTHERS + 14, RING = Acts.OTHERS + 15, WAVE_LEFT = Acts.OTHERS + 16, PAT_SAND = Acts.OTHERS + 17;
    /** Flat on her front onto something, and lying there on it; and for how long. */
    public static final int FLOP = Acts.OTHERS + 18, FLOPPED = Acts.OTHERS + 19, LIES = 28;
    /** Yes. */
    public static final int NOD = Acts.OTHERS + 20;
    /** Ticks into a flick or a throw that it leaves her hand, how long either takes, and one turn of the vine. */
    public static final int LETS_GO = 8, THROWS = 18, TURN = 16;
}
