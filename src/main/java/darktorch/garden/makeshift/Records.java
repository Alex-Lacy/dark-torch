package darktorch.garden.makeshift;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

/**
 * Every somebody the world has, and what each owner has found. The part that looks after living with makeshifts keeps these with the world;
 * until it does, they last only as long as the server runs. Everyone else reads and writes through here.
 */
public final class Records {
    private Records() {}

    /** What one player has found, for the page. */
    public static final class Finds {
        /** Bits: crews beaten, stamps carved (by mark number), kinds of country and floor whose somebody they have met. */
        public int crews, stamps, met;
        public int tallestStack;
        transient Runnable changed = () -> {};

        public void changed() {
            changed.run();
        }
    }

    private static final Map<UUID, Record> ALL = new HashMap<>();
    private static final Map<UUID, Finds> FINDS = new HashMap<>();

    /** The record a body is the view of. A body without one is given one of its own, wild. */
    public static Record of(Makeshift m) {
        if (m.record == null) {
            Record r = new Record();
            r.dots = m.dots();
            r.habit = m.habit();
            m.record = r.id;
            ALL.put(r.id, r);
        }
        return ALL.computeIfAbsent(m.record, id -> {
            Record r = new Record();
            r.id = id;
            return r;
        });
    }

    public static @Nullable Record get(ServerLevel level, UUID id) {
        return ALL.get(id);
    }

    public static Finds finds(ServerLevel level, UUID player) {
        return FINDS.computeIfAbsent(player, p -> new Finds());
    }

    /** Two makeshifts have shared something: a knock passed on, a climb, a duet, a nap side by side, a game. */
    public static void shared(Makeshift a, Makeshift b) {
        if (a == b || a.level().isClientSide()) return;
        Record ra = of(a), rb = of(b);
        ra.friends.merge(rb.id, 1, Integer::sum);
        rb.friends.merge(ra.id, 1, Integer::sum);
        ra.changed();
        rb.changed();
    }
}
