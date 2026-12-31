package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.doing.Doing;
import org.jspecify.annotations.Nullable;

/**
 * Plays its signature moves and what it has learned, in turn, each after a moment's warning. {@link Learning} says when one is due. However many
 * it knows, what it was born to do is never crowded out: when moves have taken more than their share, its habit comes first.
 */
public final class Performs implements Doing {
    /** How many of its feet's and its mark's own moves go by before one it has learned has its turn. */
    private static final int TURNS = 3;
    /** Notes: how many of its own it has played since the last learned one, and when it last began each, which Learning keeps. */
    private static final String OWN = "performs.own", PLAYED = "performed";
    /** The note that one of its own is to go first, how many ticks that holds good, and how many there are at least from one move to the next. */
    private static final String FIRST = "performs.first";
    private static final int ASKED = 200, APART = 55;
    /** Ticks since it last played one of its own before that goes ahead of its habit. */
    private static final int WAITS = 340;

    public static boolean ready(Makeshift m) {
        return PlayActs.idle(m) && m.onGround() && !Knocked.sliding(m) && (Learning.due(m) || asked(m));
    }

    /** One of its own would soon be due, and what its mark wants is going to take a while: that one goes first. */
    public static void first(Makeshift m) {
        m.notes.put(FIRST, m.level().getGameTime());
    }

    private static boolean asked(Makeshift m) {
        long now = m.level().getGameTime();
        if (!(m.notes.get(FIRST) instanceof Long at) || now - at > ASKED || !(m.notes.get(PLAYED) instanceof long[] played)) return false;
        for (long each : played) if (now - each < APART) return false;
        return true;
    }

    /** Whether one of its own moves has waited long enough, or been asked for, to go before its habit. */
    static boolean waits(Makeshift m) {
        if (asked(m)) return true;
        if (!(m.notes.get(PLAYED) instanceof long[] played)) return false;
        for (Move move : Move.values()) if (move.ownedBy(m) && m.level().getGameTime() - played[move.ordinal()] > WAITS) return true;
        return false;
    }

    /** Whichever of its own it has left longest. */
    private static Move own(Makeshift m, long[] played) {
        Move own = null;
        for (Move move : Move.values()) if (move.ownedBy(m) && (own == null || played[move.ordinal()] < played[own.ordinal()])) own = move;
        return own != null ? own : Learning.next(m);
    }

    /** What its mark wants can go on for minutes. Then it plays one in the middle of that, whatever it is standing there doing. */
    public static void within(Makeshift m) {
        // Only over what lasts until something ends it.
        if (m.act() != 0 && !(PlayActs.ours(m.act()) && PlayActs.length(m.act()) == 0)) return;
        if (m.onGround() && !Knocked.sliding(m) && !Learning.performing(m) && Learning.due(m)) next(m);
    }

    private static void next(Makeshift m) {
        // What its feet or its mark know has waited long enough by then to go before even that.
        if (Habits.owed(m) && !waits(m)) Habits.shows(m);
        else {
            boolean asked = asked(m);
            Move left = left(m), move = left != null ? left : asked ? own(m, (long[]) m.notes.get(PLAYED)) : Learning.next(m);
            if (Learning.tell(m, move)) m.notes.put(OWN, move.ownedBy(m) ? own(m) + 1 : 0);
        }
    }

    private static int own(Makeshift m) {
        return m.notes.get(OWN) instanceof Integer n ? n : 0;
    }

    /** What it has learned and not played for longest, when its own have had more than their turn: a good deal more, if any of them is waiting again already. */
    private static @Nullable Move left(Makeshift m) {
        if (own(m) < (waits(m) ? TURNS + 2 : TURNS) || !(m.notes.get(PLAYED) instanceof long[] played)) return null;
        Move left = null;
        for (Move move : Move.values()) if (!move.ownedBy(m) && Learning.knows(m, move) && (left == null || played[move.ordinal()] < played[left.ordinal()])) left = move;
        return left;
    }

    @Override
    public boolean wants(Makeshift m) {
        return ready(m);
    }

    @Override
    public void start(Makeshift m) {
        next(m);
    }

    @Override
    public boolean done(Makeshift m, int t) {
        return !Learning.performing(m) && !Habits.showing(m);
    }

    @Override
    public boolean holds() {
        return true;
    }
}
