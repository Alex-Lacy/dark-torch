package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.game.Climb;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.Heads;
import darktorch.garden.makeshift.game.Stack;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.play.Habits;
import darktorch.garden.makeshift.play.PlayActs;
import darktorch.garden.makeshift.doing.Doing;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * One makeshift leading others about. It sends each somewhere, and they go by their own walks and wait there. A makeshift is led by one other at a
 * time, only by one of its own owner's, and never while it sleeps, sits where it was told to, plays or belongs to a crew. Nobody is led for longer
 * than {@link #LONGEST}, and whoever was has the same home after as before.
 */
public final class Herds {
    private Herds() {}

    /** Ticks one can be led for in all, and how long it is let alone after that. */
    public static final int LONGEST = 600, REST = 300;
    /** Ticks between sending one somewhere and sending it on, and how far off the next place must be to be worth it. */
    private static final int AGAIN = Looking.EVERY / Looking.WAYS + 1;
    private static final double ELSEWHERE = 0.6;
    /** As near as counts as there, once it has stopped. */
    private static final double THERE = 1.4;
    /** Ticks after it is let go in which being sent can still have moved its home. */
    private static final int SETTLES = 3;
    private static final String LED = "herd", LEADS = "herd.leads", RESTS = "herd.rests", HOME = "herd.home";

    private static final class Led {
        final Makeshift leader;
        final @Nullable Vec3 home;
        final long began;
        long until, sent;
        Vec3 to;

        Led(Makeshift leader, @Nullable Vec3 home, long now, Vec3 to) {
            this.leader = leader;
            this.home = home;
            began = sent = now;
            this.to = to;
        }
    }

    private record Home(Vec3 at, long until) {}

    /** Sends one somewhere, for this many ticks from now at most. Ask again to lead it on, or for longer. False if it won't be led. */
    public static boolean lead(Makeshift leader, Makeshift follower, Vec3 to, int ticks) {
        if (ticks <= 0 || !may(leader, follower)) return false;
        long now = follower.level().getGameTime();
        Led l = of(follower);
        if (l == null) {
            // Let go only just now, its home may not be back where it was yet.
            l = new Led(leader, follower.notes.remove(HOME) instanceof Home h ? h.at : follower.home, now, to);
            follower.notes.put(LED, l);
            led(leader, true).add(follower);
            follower.sent = to;
        } else if (now - l.sent >= AGAIN && l.to.distanceTo(to) > ELSEWHERE) {
            l.sent = now;
            follower.sent = l.to = to;
        }
        l.until = Math.min(now + ticks, l.began + LONGEST);
        return true;
    }

    /** Lets one go. It stays about where it is, and its home is what it was. */
    public static void free(Makeshift follower) {
        if (!(follower.notes.remove(LED) instanceof Led l)) return;
        led(l.leader, false).remove(follower);
        long now = follower.level().getGameTime();
        if (now >= l.began + LONGEST) follower.notes.put(RESTS, now + REST);
        if (l.home != null) follower.notes.put(HOME, new Home(l.home, now + SETTLES));
        if (follower.sent == l.to) follower.sent = null;
        // What it was given to do for as long as it was led is over too.
        if (follower.act() >= MarksOne.FIRST && PlayActs.echoes(follower.act()) && PlayActs.length(follower.act()) == 0) follower.act(0);
    }

    /** Whether somebody is leading it. */
    public static boolean led(Makeshift m) {
        return of(m) != null;
    }

    public static @Nullable Makeshift leader(Makeshift m) {
        Led l = of(m);
        return l == null ? null : l.leader;
    }

    /** Everyone it is leading. */
    public static List<Makeshift> all(Makeshift leader) {
        return List.copyOf(led(leader, false));
    }

    /** Whether one that is led has got to where it was sent. */
    public static boolean there(Makeshift m) {
        Led l = of(m);
        return l != null && m.sent == null && l.to.subtract(m.position()).horizontalDistance() < THERE;
    }

    /** Whether one could be led by the other now. */
    public static boolean may(Makeshift leader, Makeshift m) {
        if (leader == m || leader.owner == null || !leader.owner.equals(m.owner) || leader.level() != m.level() || led(leader) || !led(m, false).isEmpty() || !fit(m)) return false;
        Led l = of(m);
        if (l != null) return l.leader == leader;
        return m.sent == null && !(m.notes.get(RESTS) instanceof Long rests && m.level().getGameTime() < rests);
    }

    /** Whoever could be led and is this near, the nearest first and whoever dawdles last. */
    public static List<Makeshift> others(Makeshift leader, double within) {
        List<Makeshift> all = leader.level().getEntitiesOfClass(Makeshift.class, leader.getBoundingBox().inflate(within), o -> o.distanceTo(leader) <= within && may(leader, o));
        return all.stream().sorted(Comparator.comparing((Makeshift o) -> o.habit() == Habits.DAWDLES).thenComparingDouble(o -> o.distanceToSqr(leader))).toList();
    }

    /** Whether it is up and about, and free to go anywhere. */
    private static boolean fit(Makeshift m) {
        return !m.isRemoved() && m.block(Makeshift.FEET) != null && !m.sits() && !Crew.member(m) && !Living.asleep(m) && !Living.busy(m) && !m.headOut() && !Heads.playing(m)
                && Stack.of(m) == null && !Stack.fallen(m) && !m.notes.containsKey(Climb.ON) && PlayActs.free(m) && m.act() != PlayActs.STATUE;
    }

    private static @Nullable Led of(Makeshift m) {
        return m.notes.get(LED) instanceof Led l ? l : null;
    }

    @SuppressWarnings("unchecked")
    private static Set<Makeshift> led(Makeshift leader, boolean keep) {
        if (keep) return (Set<Makeshift>) leader.notes.computeIfAbsent(LEADS, k -> new HashSet<Makeshift>());
        return leader.notes.get(LEADS) instanceof Set<?> s ? (Set<Makeshift>) s : new HashSet<>();
    }

    /** For every makeshift, every tick, after it has done whatever it does. */
    static void tick(Makeshift m) {
        long now = m.level().getGameTime();
        Led l = of(m);
        if (l != null) {
            // Called somewhere else by somebody with more of a say, or whoever led it is gone.
            boolean away = m.sent != null && m.sent != l.to;
            if (now >= l.until || away || l.leader.isRemoved() || l.leader.level() != m.level() || !fit(m)) free(m);
            else if (l.home != null) m.home = l.home;
        }
        if (m.notes.get(HOME) instanceof Home h) {
            if (m.sent == null) m.home = h.at;
            if (m.sent != null || now >= h.until) m.notes.remove(HOME);
        }
    }

    /** Where it was sent, it waits, and does whatever it is given to do there. */
    static final class Waits implements Doing {
        @Override
        public boolean wants(Makeshift m) {
            return led(m);
        }

        @Override
        public void start(Makeshift m) {
            m.walk().halt(m);
        }

        @Override
        public boolean done(Makeshift m, int t) {
            return !led(m);
        }
    }
}
