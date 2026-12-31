package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** How many can be at it at once (The Yard, section 5): sixteen up in one place, and five of those going about. The rest sit and watch. Whoever's playing with a player comes first. */
final class Caps {
    private Caps() {}

    static final int AWAKE = 16, MOVING = 5;
    /** Blocks across that count as one place, and ticks sat before she may try again. */
    private static final double PLACE = 24;
    private static final int SITS = 60;

    /** Since when each has been busy with something, by the game's time. */
    private static final Map<YardChild, Long> BUSY = new WeakHashMap<>();
    private static final Map<YardChild, Watch> WATCHING = new WeakHashMap<>();

    /** For how long she's been at whatever it is. For tests. */
    static long since(YardChild c) {
        return c.level().getGameTime() - BUSY.getOrDefault(c, c.level().getGameTime());
    }

    static void clear() {
        BUSY.clear();
        WATCHING.clear();
    }

    /** Whether she's been sat down to watch, and is at it still: somebody else's game may have had her up out of it since. */
    static boolean sits(YardChild c) {
        Watch w = WATCHING.get(c);
        return w != null && !w.over && c.playing() == YardChild.Play.GAME && c.level().getGameTime() - w.last <= 1;
    }

    /** Those who are in something with a player, which sees to its own numbers. */
    private static boolean first(YardChild c) {
        HoopGame g = HoopGame.of(c);
        return g != null && g.played() || Statues.in(c) || FieldDay.in(c) || Guest.with(c);
    }

    static void tick(ServerLevel level, List<YardChild> all) {
        List<YardChild> left = new ArrayList<>(all);
        while (!left.isEmpty()) {
            Vec3 at = Moves.home(left.getFirst());
            List<YardChild> here = left.stream().filter(c -> Moves.home(c).distanceTo(at) <= PLACE).toList();
            left.removeAll(here);
            if (here.size() > MOVING) one(level, here);
        }
    }

    private static void one(ServerLevel level, List<YardChild> here) {
        long now = level.getGameTime();
        for (YardChild c : here) {
            if (c.playing() == null || sits(c)) BUSY.remove(c);
            else BUSY.putIfAbsent(c, now);
        }
        // Whoever began first goes on.
        List<YardChild> order = here.stream().sorted(Comparator.<YardChild>comparingInt(c -> first(c) ? 0 : 1).thenComparingLong(c -> BUSY.getOrDefault(c, Long.MAX_VALUE)).thenComparingInt(YardChild::getId)).toList();
        // Those with a player see to their own numbers, and whoever's in the air can't be stopped: only what's left over is anybody else's.
        int moving = Math.min(MOVING, (int) here.stream().filter(Caps::first).count()) + (int) here.stream().filter(c -> !first(c) && c.airborne()).count();
        YardChild seen = null;
        for (int i = 0; i < order.size(); i++) {
            YardChild c = order.get(i);
            boolean room = i < AWAKE;
            if (first(c)) {
                if (seen == null) seen = c;
                continue;
            }
            if (sits(c)) {
                WATCHING.get(c).over(room, seen);
                continue;
            }
            if (c.airborne()) {
                if (seen == null) seen = c;
                continue;
            }
            boolean busy = c.playing() != null;
            if (busy && room && moving < MOVING) {
                moving++;
                if (seen == null) seen = c;
                continue;
            }
            if (!busy && room) continue;
            Watch w = new Watch(seen, now);
            WATCHING.put(c, w);
            c.starts(List.of(w), null);
        }
    }

    private static final class Watch implements Step {
        private @Nullable YardChild who;
        private int t;
        private long last;
        private boolean room = true, over;

        Watch(@Nullable YardChild who, long now) {
            this.who = who;
            last = now;
        }

        void over(boolean room, @Nullable YardChild who) {
            this.room = room;
            this.who = who;
        }

        @Override
        public How tick(YardChild c, ServerLevel level) {
            last = level.getGameTime();
            if (t++ == 0) c.does(Acts.SIT);
            if (who != null && !who.isRemoved()) c.faces(who.position(), 8);
            if (t < SITS || !room) return How.GOING;
            over = true;
            return How.DONE;
        }

        @Override
        public boolean waits() {
            return true;
        }
    }
}
