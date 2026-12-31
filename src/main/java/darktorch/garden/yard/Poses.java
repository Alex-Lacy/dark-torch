package darktorch.garden.yard;

/** Movements of the floor parts and the camp games, numbered after {@link Acts}' own. {@code client/YardToysClient} says how each is drawn. */
public final class Poses {
    private Poses() {}

    /** Skipping, a jump to catch something, a low flick over water, copying somebody, king of the castle, a statue in the sun, a throw, sleepwalking, and patting mud flat. */
    public static final int SKIP = Acts.OTHERS + 1, SNATCH = Acts.OTHERS + 2, SKIM = Acts.OTHERS + 3, COPY = Acts.OTHERS + 4, KING = Acts.OTHERS + 5, STATUE = Acts.OTHERS + 6, THROW = Acts.OTHERS + 7, SLEEPWALK = Acts.OTHERS + 8, KNEAD = Acts.OTHERS + 9;
    /** Ticks into a flick or a throw that it leaves her hand, how long either takes, and one turn of the vine. */
    public static final int LETS_GO = 8, THROWS = 18, TURN = 16;
}
