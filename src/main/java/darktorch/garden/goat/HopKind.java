package darktorch.garden.goat;

import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import org.jspecify.annotations.Nullable;

/** The five shapes a hop can have (goat concept, section 6), as {@link GoatRecord#practised} and {@link GoatRecord#tries} number them. */
enum HopKind {
    PLAIN, UP, LONG, DROP, TWIST;

    /** Blocks: a gap that's long, and a fall that's a drop. */
    static final int FAR = 3, DEEP = 2;

    /**
     * What shape a hop is, from one block to another. Falling counts before climbing, and then the gap, and then the turn.
     *
     * @param before the way the last hop went, or null if there was none
     */
    static HopKind of(BlockPos from, BlockPos to, @Nullable BlockPos before) {
        int rise = to.getY() - from.getY();
        if (rise <= -DEEP) return DROP;
        if (rise >= 1) return UP;
        if (gap(from, to) >= FAR) return LONG;
        return turns(way(from, to), before) ? TWIST : PLAIN;
    }

    /** The way a hop goes, over the ground. */
    static BlockPos way(BlockPos from, BlockPos to) {
        return new BlockPos(to.getX() - from.getX(), 0, to.getZ() - from.getZ());
    }

    /** A quarter turn or more. */
    static boolean turns(BlockPos way, @Nullable BlockPos before) {
        return before != null && !flat(way) && !flat(before) && way.getX() * before.getX() + way.getZ() * before.getZ() <= 0;
    }

    private static boolean flat(BlockPos way) {
        return way.getX() == 0 && way.getZ() == 0;
    }

    /** The empty blocks between the edges of two, over the ground. */
    static double gap(BlockPos a, BlockPos b) {
        return Math.hypot(Math.max(0, Math.abs(a.getX() - b.getX()) - 1), Math.max(0, Math.abs(a.getZ() - b.getZ()) - 1));
    }

    /** How a try of this kind goes, counting from one: short and scrabbling, then teetering, then a stumble, and clean from the eighth on. Anybody can do a plain one. */
    int flub(int nth) {
        return this == PLAIN || nth > 7 ? 0 : nth <= 3 ? 1 : nth <= 6 ? 2 : 3;
    }

    /** Whether a hop that went like that is one it can do. */
    static boolean lands(int flub) {
        return flub == 0 || flub == 3;
    }

    /** One more try of this kind: its flub. The record remembers the last forty. A plain one teaches it nothing. */
    int tries(GoatRecord g) {
        if (this == PLAIN) return 0;
        // With the bell on it has learnt all it will.
        if (g.fixed()) return flub(g.tries[ordinal()] + 1);
        int flub = flub(++g.tries[ordinal()]);
        g.practised.add(ordinal());
        while (g.practised.size() > GoatRecord.REMEMBERS) g.practised.removeFirst();
        return flub;
    }

    /** One that has landed this kind clean shows it to others, and it has more to show whoever hasn't seen it this often. */
    static final int CLEAN = 7, COPIES = 6;

    /** One more try of this kind that it copied from another goat. That goes no further than the sixth, and never into how it moves every day: the rest comes from its owner. */
    void copies(GoatRecord g) {
        if (this != PLAIN && !g.fixed() && g.tries[ordinal()] < COPIES) g.tries[ordinal()]++;
    }

    static @Nullable HopKind named(String name) {
        return List.of(values()).stream().filter(k -> k.name().toLowerCase(Locale.ROOT).equals(name)).findFirst().orElse(null);
    }
}
