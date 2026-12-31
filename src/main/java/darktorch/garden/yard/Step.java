package darktorch.garden.yard;

import net.minecraft.server.level.ServerLevel;

/**
 * One thing a {@link YardChild} does on the way to something: a hop, a look, a turn at a game. She does the ones she's been given one after
 * another. A step object is for one child, once. Common ones are in {@link Steps}.
 */
public interface Step {
    enum How {
        /** More of it next tick. */
        GOING,
        /** Over, and she goes on to the next. */
        DONE,
        /** It can't be done. The rest is dropped: she looks at what stopped her, and whoever set her on it is told. */
        REFUSED
    }

    /** Once a tick, on the server, from when its turn comes. */
    How tick(YardChild child, ServerLevel level);

    /** Whether she's off the ground, or halfway through something that has to finish. Nothing can interrupt her while this is so. */
    default boolean moving() {
        return false;
    }

    /** Whether she's waiting on purpose. Otherwise ten seconds in one step puts her back home as stuck. */
    default boolean waits() {
        return false;
    }
}
