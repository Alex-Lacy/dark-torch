package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import java.util.ArrayDeque;
import net.minecraft.world.phys.Vec3;

/** What a mark may cost: it looks round itself once in five seconds at most, and asks the way to somewhere three times in that. */
public final class MarksTwoLooking {
    private MarksTwoLooking() {}

    public static final int EVERY = 100, PATHS = 3;
    private static final String LOOKED = "marktwo.looked", ASKED = "marktwo.asked";

    /** Whether it may look round now. If so, that was its look. */
    public static boolean looks(Makeshift m) {
        long now = m.level().getGameTime();
        if (m.notes.get(LOOKED) instanceof Long at && now < at + EVERY) return false;
        m.notes.put(LOOKED, now);
        return true;
    }

    /** How many more times it may ask the way just now. */
    public static int left(Makeshift m) {
        ArrayDeque<Long> asked = asked(m);
        while (!asked.isEmpty() && asked.peek() + EVERY <= m.level().getGameTime()) asked.poll();
        return PATHS - asked.size();
    }

    /** Whether it may ask the way now. If so, that was one of its times. */
    public static boolean asks(Makeshift m) {
        if (left(m) <= 0) return false;
        asked(m).add(m.level().getGameTime());
        return true;
    }

    /** Sets off there, if it may ask the way. */
    public static boolean go(Makeshift m, Vec3 to) {
        if (!asks(m)) return false;
        m.walk().go(m, to);
        return true;
    }

    /** Told to by an operator, it may look at once. */
    static void afresh(Makeshift m) {
        m.notes.remove(LOOKED);
    }

    @SuppressWarnings("unchecked")
    private static ArrayDeque<Long> asked(Makeshift m) {
        return (ArrayDeque<Long>) m.notes.computeIfAbsent(ASKED, k -> new ArrayDeque<Long>());
    }
}
