package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.Heads;
import darktorch.garden.makeshift.game.Stack;
import darktorch.garden.makeshift.life.Living;
import darktorch.garden.makeshift.play.Knocked;
import darktorch.garden.makeshift.play.PlayActs;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * One makeshift having others come to a place. Each is led by one other at a time, and only by one with the same owner; never one that is asleep,
 * sitting where it was told to, a crew's, or in a game. It is over within thirty seconds, and each still has the home it had.
 */
public final class MarksTwoHerds {
    private MarksTwoHerds() {}

    /** Ticks that anybody is led for at most, whatever was asked for. */
    public static final int LONGEST = 600;
    /** Ticks after it is let go before it has surely stopped going there, which is when it would take that place for its home. */
    private static final int STOPS = 2;
    private static final String LED = "marktwo.led";

    private static final class Led {
        final @Nullable Vec3 home;
        Makeshift leader;
        Vec3 to;
        long began, until, freed = -1;

        Led(Makeshift leader, @Nullable Vec3 home, long began) {
            this.leader = leader;
            this.home = home;
            this.began = began;
        }
    }

    private static @Nullable Led of(Makeshift m) {
        return m.notes.get(LED) instanceof Led l ? l : null;
    }

    /** Whether somebody is leading it now. */
    public static boolean led(Makeshift m) {
        return of(m) instanceof Led l && l.freed < 0;
    }

    /** Whether this one could lead that one, now. */
    public static boolean may(Makeshift leader, Makeshift follower) {
        if (leader == follower || leader.isRemoved() || follower.isRemoved() || leader.owner == null || !leader.owner.equals(follower.owner) || leader.level() != follower.level()) return false;
        if (!willing(follower) || Crew.member(leader)) return false;
        if (of(follower) instanceof Led l && l.freed < 0) return l.leader == leader;
        return follower.sent == null && !leads(follower) && !Knocked.sliding(follower) && PlayActs.free(follower);
    }

    private static boolean willing(Makeshift m) {
        return !m.sits() && !Crew.member(m) && !Living.asleep(m) && !Living.busy(m) && !m.headOut() && !Heads.playing(m) && Stack.of(m) == null && !Stack.fallen(m) && m.block(Makeshift.FEET) != null;
    }

    /** One that others are on their way to, or stand round, isn't called away itself. */
    private static boolean leads(Makeshift m) {
        return m.notes.get(MarksTwoPart.LEADS) instanceof Long until && m.level().getGameTime() < until;
    }

    /** Has it go there by its own walk, and stay led for that many ticks. False if it won't. */
    public static boolean lead(Makeshift leader, Makeshift follower, Vec3 to, int ticks) {
        if (!may(leader, follower)) return false;
        long now = follower.level().getGameTime();
        Led l = of(follower);
        if (l == null) follower.notes.put(LED, l = new Led(leader, follower.home, now));
        else if (l.freed >= 0) {
            l.freed = -1;
            l.began = now;
            l.leader = leader;
        }
        l.until = Math.min(l.began + LONGEST, now + ticks);
        l.to = to;
        follower.sent = to;
        return true;
    }

    /** Lets it go again, wherever it has got to. */
    public static void free(Makeshift follower) {
        if (!(of(follower) instanceof Led l) || l.freed >= 0) return;
        if (follower.sent == l.to) follower.sent = null;
        l.freed = follower.level().getGameTime();
    }

    /** Every tick, for every makeshift. */
    static void tick(Makeshift m) {
        if (!(of(m) instanceof Led l)) return;
        long now = m.level().getGameTime();
        if (m.sent != null && m.sent != l.to) {
            // A player has told it where to go. That is its home now.
            m.notes.remove(LED);
            return;
        }
        if (l.freed < 0 && (now >= l.until || l.leader.isRemoved() || !willing(m))) free(m);
        if (l.freed < 0 || now < l.freed + STOPS) return;
        m.home = l.home;
        m.notes.remove(LED);
    }
}
