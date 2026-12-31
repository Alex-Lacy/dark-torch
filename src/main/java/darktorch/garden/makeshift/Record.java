package darktorch.garden.makeshift;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * One somebody, for good: what a pair of dots keeps whatever body it wears. The server keeps these with the world, and a body is only a view
 * of one. Change a field and call {@link #changed()}.
 */
public final class Record {
    /** Where the somebody is: up and about (or napping), folded into its owner's pack, or sitting at home as bare dots. */
    public static final int AWAKE = 0, POCKETED = 1, BARE = 2;

    public UUID id = UUID.randomUUID();
    /** Null while it is wild. */
    public @Nullable UUID owner;
    /** Goes up each time the dots come home without their item. An item with an older number does nothing. */
    public int serial;
    public int dots, habit;
    /** One bit for each signature move it has learned. Never cleared. */
    public int learned;
    /** Pats toward learning each signature move, and times it has watched its best friend do each. */
    public final int[] pats = new int[32], watched = new int[32];
    public int mark;
    /** Feet, belly, head. Null where it has none. */
    public final @Nullable BlockState[] blocks = new BlockState[3];
    public @Nullable GlobalPos home;
    public int state = AWAKE;
    /** How much play it has shared with each other somebody. Never goes down. */
    public final Map<UUID, Integer> friends = new HashMap<>();
    /** Heads: points its owner has won from it, points it has won, and the longest rally. */
    public int headsWon, headsLost, longestRally;
    public int tallestStack;
    public boolean star;
    /** One bit for each family it has worn, in each place, and one for each mark. */
    public final long[] worn = new long[3];
    public long marksWorn;
    public @Nullable String name;
    /** Which kind of country or floor it came from, for the page. */
    public int from;

    /** Set by whoever keeps the records. */
    transient Runnable changed = () -> {};

    public void changed() {
        changed.run();
    }

    /** The other somebody it has shared most with, if that is at least five times. */
    public @Nullable UUID bestFriend() {
        UUID best = null;
        int most = 4;
        for (var e : friends.entrySet()) if (e.getValue() > most) {
            most = e.getValue();
            best = e.getKey();
        }
        return best;
    }
}
