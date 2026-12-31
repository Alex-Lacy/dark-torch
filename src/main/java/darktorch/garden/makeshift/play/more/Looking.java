package darktorch.garden.makeshift.play.more;

import darktorch.garden.makeshift.Makeshift;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * What looking about costs, and how little of it a mark may do: it looks round itself at most once in {@link #EVERY} ticks, and in that time asks
 * the way at most {@link #WAYS} times. Everything a mark wants goes through here to look for a place and to go to one.
 */
public final class Looking {
    private Looking() {}

    /** Ticks from one look round to the next, and how many ways it can ask for in as long. */
    public static final int EVERY = 100, WAYS = 3;
    /** How far from home it looks, in blocks, and how far down and up. */
    public static final int FAR = 12, DOWN = 4, UP = 3;
    /** As much of a block as it can stand on. */
    private static final double FLOOR = 0.4;
    private static final String LOOKED = "looked";

    private static final class Looked {
        long at = -EVERY;
        final long[] asked = {-EVERY, -EVERY, -EVERY};
    }

    private static Looked of(Makeshift m) {
        return (Looked) m.notes.computeIfAbsent(LOOKED, k -> new Looked());
    }

    /** Whether it may look round itself now. If so, this was it. */
    public static boolean round(Makeshift m) {
        Looked l = of(m);
        long now = m.level().getGameTime();
        if (now - l.at < EVERY) return false;
        l.at = now;
        return true;
    }

    /** Whether it may ask the way once more now. If so, this was it. */
    public static boolean asks(Makeshift m) {
        long[] asked = of(m).asked;
        long now = m.level().getGameTime();
        if (now - asked[0] < EVERY) return false;
        asked[0] = asked[1];
        asked[1] = asked[2];
        asked[2] = now;
        return true;
    }

    /** Sets off for a place, by its own walk. False if it has asked too often just now, or there's no way. */
    public static boolean go(Makeshift m, Vec3 to) {
        return asks(m) && m.walk().go(m, to);
    }

    /** The whole way to a place, or null if it can't get right there, or has asked too often just now. */
    public static @Nullable Path way(Makeshift m, BlockPos to) {
        if (!asks(m)) return null;
        Path p = m.getNavigation().createPath(to, 0);
        return p != null && p.canReach() ? p : null;
    }

    /** The first of these it can really get to, looking no further than the first few. What never plans its way takes the first on trust. */
    public static @Nullable BlockPos reached(Makeshift m, List<BlockPos> places, int tries) {
        for (int i = 0; i < Math.min(tries, places.size()); i++) {
            BlockPos p = places.get(i);
            if (p.equals(m.blockPosition()) || m.walk().climbs == 0 || way(m, p) != null) return p;
        }
        return null;
    }

    /** What it looks round from: its home, or itself if it has none. */
    public static BlockPos home(Makeshift m) {
        return BlockPos.containing(m.home != null ? m.home : m.position());
    }

    /** How high what is there reaches, from 0 to 1 or a little more. */
    private static double top(Level level, BlockPos p) {
        VoxelShape s = level.getBlockState(p).getCollisionShape(level, p);
        return s.isEmpty() ? 0 : s.max(net.minecraft.core.Direction.Axis.Y);
    }

    /** Whether there's room to stand here, with something under it and no water. */
    public static boolean stands(Level level, BlockPos p) {
        return level.getFluidState(p).isEmpty() && top(level, p) == 0 && top(level, p.above()) == 0 && top(level, p.below()) > FLOOR;
    }

    /** The nearest place to stand above or below here, no more than this far off. */
    public static @Nullable BlockPos ground(Level level, BlockPos p, int most) {
        for (int y = 0; y <= most; y++) {
            if (stands(level, p.above(y))) return p.above(y);
            if (y > 0 && stands(level, p.below(y))) return p.below(y);
        }
        return null;
    }
}
