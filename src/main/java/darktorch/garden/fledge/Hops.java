package darktorch.garden.fledge;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Ways over the ground for a bird that hops: where it can stand, and from landing to landing round whatever is between, other birds too. */
final class Hops {
    private Hops() {}

    /** One hop goes no further than this; it gets up on a hay bale, and down from something higher. */
    static final double LONG = 0.9, UP = 1.05, DOWN = 3.05;
    /** The room a bird takes, and how far apart two of them stay (blocks). */
    private static final double WIDE = 0.24, TALL = 0.75;
    static final double APART = 0.75;
    /** Looked at along a straight stretch this often; and it goes no further out of its way than this. */
    private static final double LOOKS = 0.25;
    private static final int FAR = 40, MOST = 4000;

    /** Where feet would stand at this spot, starting from about that height, or null if there's no room or no ground there. */
    static @Nullable Vec3 stand(ServerLevel level, double x, double y, double z) {
        for (int by = Mth.floor(y + UP); by >= Mth.floor(y - DOWN) - 1; by--) {
            BlockPos under = BlockPos.containing(x, by, z);
            if (!level.isLoaded(under)) return null;
            var floor = level.getBlockState(under).getCollisionShape(level, under);
            if (floor.isEmpty()) continue;
            double top = by + floor.max(Direction.Axis.Y);
            if (top - y > UP || y - top > DOWN) {
                if (top - y > UP) continue;
                return null;
            }
            Vec3 at = new Vec3(x, top, z);
            if (!level.getFluidState(BlockPos.containing(x, top + 0.05, z)).isEmpty()) return null;
            return level.noCollision(new AABB(x - WIDE, top + 0.01, z - WIDE, x + WIDE, top + TALL, z + WIDE)) ? at : null;
        }
        return null;
    }

    private static boolean free(Vec3 at, List<Vec3> others) {
        for (Vec3 o : others) if (Math.abs(o.y - at.y) < 1 && o.subtract(at).horizontalDistance() < APART) return false;
        return true;
    }

    /** Whether it can hop straight from one place to another. */
    private static boolean straight(ServerLevel level, Vec3 from, Vec3 to, List<Vec3> others) {
        double far = to.subtract(from).horizontalDistance();
        int n = (int) Math.ceil(far / LOOKS);
        double y = from.y;
        for (int i = 1; i <= n; i++) {
            Vec3 at = from.lerp(to, (double) i / n), on = stand(level, at.x, y, at.z);
            if (on == null || !free(on, others)) return false;
            y = on.y;
        }
        return Math.abs(y - to.y) < 0.1;
    }

    /** The places it lands on its way, the last of them where it's going; or null if it can't hop there. {@code others}: where birds are that it goes round. */
    static @Nullable List<Vec3> way(ServerLevel level, Vec3 from, Vec3 to, List<Vec3> others) {
        // One it stands beside already, or that sits beside where it's going, isn't in the way.
        List<Vec3> round = others.stream().filter(o -> o.subtract(from).horizontalDistance() >= APART && o.subtract(to).horizontalDistance() >= APART).toList();
        List<Vec3> turns = straight(level, from, to, round) ? List.of(from, to) : around(level, from, to, round);
        if (turns == null) return null;
        List<Vec3> out = new ArrayList<>();
        Vec3 at = from;
        for (int i = 1; i < turns.size(); i++) {
            Vec3 next = turns.get(i);
            int n = Math.max(1, (int) Math.ceil(next.subtract(at).horizontalDistance() / LONG));
            Vec3 a = at;
            double y = at.y;
            for (int j = 1; j < n; j++) {
                Vec3 p = a.lerp(next, (double) j / n), on = stand(level, p.x, y, p.z);
                Vec3 lands = on == null ? new Vec3(p.x, y, p.z) : on;
                out.add(lands);
                y = lands.y;
            }
            out.add(next);
            at = next;
        }
        return out;
    }

    private record Step(BlockPos cell, double cost) {}

    /** From the middle of one block to the next, by the shortest way there is, and then with the corners cut. */
    private static @Nullable List<Vec3> around(ServerLevel level, Vec3 from, Vec3 to, List<Vec3> others) {
        Map<Long, Vec3> on = new HashMap<>();
        Map<Long, Double> cost = new HashMap<>();
        Map<Long, Long> came = new HashMap<>();
        PriorityQueue<Step> open = new PriorityQueue<>(Comparator.comparingDouble(Step::cost));
        long first = key(Mth.floor(from.x), Mth.floor(from.z)), last = key(Mth.floor(to.x), Mth.floor(to.z));
        on.put(first, from);
        cost.put(first, 0.0);
        open.add(new Step(BlockPos.containing(from.x, 0, from.z), 0));
        while (!open.isEmpty() && on.size() < MOST) {
            BlockPos c = open.poll().cell;
            long k = key(c.getX(), c.getZ());
            if (k == last && Math.abs(on.get(k).y - to.y) <= UP) break;
            Vec3 at = on.get(k);
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                int x = c.getX() + dx, z = c.getZ() + dz;
                if (dx == 0 && dz == 0 || Math.abs(x - from.x) > FAR || Math.abs(z - from.z) > FAR) continue;
                Vec3 s = stand(level, x + 0.5, at.y, z + 0.5);
                if (s == null || !free(s, others)) continue;
                // Not through the corner of a wall.
                if (dx != 0 && dz != 0 && (stand(level, x + 0.5, at.y, c.getZ() + 0.5) == null || stand(level, c.getX() + 0.5, at.y, z + 0.5) == null)) continue;
                long n = key(x, z);
                double by = cost.get(k) + Math.sqrt(dx * dx + dz * dz) + Math.abs(s.y - at.y) * 0.5;
                if (cost.getOrDefault(n, Double.MAX_VALUE) <= by) continue;
                cost.put(n, by);
                came.put(n, k);
                on.put(n, s);
                open.add(new Step(new BlockPos(x, 0, z), by + Math.hypot(x + 0.5 - to.x, z + 0.5 - to.z)));
            }
        }
        if (!came.containsKey(last) && first != last) return null;
        List<Vec3> cells = new ArrayList<>();
        for (Long k = last; k != null && !k.equals(first); k = came.get(k)) cells.addFirst(on.get(k));
        cells.addFirst(from);
        if (cells.size() > 1) cells.removeLast();
        cells.add(to);
        List<Vec3> out = new ArrayList<>(List.of(from));
        for (int i = 0; i < cells.size() - 1; ) {
            int j = cells.size() - 1;
            while (j > i + 1 && !straight(level, cells.get(i), cells.get(j), others)) j--;
            out.add(cells.get(j));
            i = j;
        }
        return out;
    }

    private static long key(int x, int z) {
        return BlockPos.asLong(x, 0, z);
    }
}
