package darktorch.garden.makeshift.doing;

import darktorch.garden.makeshift.Makeshift;

/** One thing a makeshift does. Each makeshift has its own of each, so it can remember things between ticks. All of it runs on the server. */
public interface Doing {
    /** Whether it would do this now. Asked every 10 to 20 ticks, until something before it in the list says yes. */
    boolean wants(Makeshift m);

    default void start(Makeshift m) {}

    /** {@code t} counts from 0. */
    default void tick(Makeshift m, int t) {}

    boolean done(Makeshift m, int t);

    /** It's done, or something it would rather do has come up. */
    default void stop(Makeshift m) {}

    /** What it looks like from the moment it starts: one of {@link Acts}. */
    default int act() {
        return Acts.NONE;
    }

    /** What it's about to look like, for a habit that comes before it: its {@link #act}, unless it only looks like itself later on. */
    default int leadsTo() {
        return act();
    }

    /** Whether it sees this through, whatever else comes up. */
    default boolean holds() {
        return false;
    }
}
