package darktorch.garden.makeshift.walk.more;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.walk.Walk;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Glass: four small steps on its toes, and it freezes. It never goes over an edge two blocks high or more: it looks for a way round, and with none it stops there. */
public final class GlassTiptoe extends Walk {
    /** The lowest drop it won't take, in blocks, and how much lower than it the next place can be before it stops where it is. */
    private static final int HIGH = 2;
    private static final double TOO_LOW = 1.5;
    /** How far from it it looks for a way round, and how many places it looks at. */
    private static final int WIDE = 20, MOST = 2500;

    public GlassTiptoe() {
        super(20, 16, 0.6f);
    }

    @Override
    public boolean go(Makeshift m, Vec3 to) {
        bound = to;
        BlockPos there = BlockPos.containing(to);
        Path way = m.getNavigation().createPath(there, 0);
        int drop = way == null ? 0 : drop(way, m.blockPosition().getY());
        if (drop >= 0) {
            Path round = round(m, there);
            if (round != null) way = round;
            else if (drop == 0) {
                m.getNavigation().stop();
                return false;
            } else way.truncateNodes(drop);
        }
        return m.getNavigation().moveTo(way, 1);
    }

    /** The first place on the way that is too far below the one before it, or -1. */
    private static int drop(Path way, int from) {
        int y = from;
        for (int i = 0; i < way.getNodeCount(); i++) {
            int next = way.getNode(i).y;
            if (y - next >= HIGH) return i;
            y = next;
        }
        return -1;
    }

    /** The shortest way there by single steps up and down, or null. */
    private static @Nullable Path round(Makeshift m, BlockPos to) {
        BlockPos from = m.blockPosition();
        Map<BlockPos, BlockPos> before = new HashMap<>();
        ArrayDeque<BlockPos> next = new ArrayDeque<>(List.of(from));
        before.put(from, from);
        while (!next.isEmpty() && before.size() < MOST) {
            BlockPos at = next.poll();
            if (at.equals(to)) {
                List<Node> nodes = new ArrayList<>();
                for (BlockPos p = at; !p.equals(from); p = before.get(p)) nodes.add(new Node(p.getX(), p.getY(), p.getZ()));
                return new Path(nodes.reversed(), to, true);
            }
            for (Direction d : Direction.Plane.HORIZONTAL) for (int up = 1; up >= -1; up--) {
                BlockPos p = at.relative(d).above(up);
                if (before.containsKey(p) || Math.abs(p.getX() - from.getX()) > WIDE || Math.abs(p.getZ() - from.getZ()) > WIDE || !Standing.stands(m, p)) continue;
                // Room over its head to step up, and over the edge to step down.
                if (up > 0 && !Standing.clear(m, at.above(2)) || up < 0 && !Standing.clear(m, p.above(2))) continue;
                before.put(p, at);
                next.add(p);
            }
        }
        return null;
    }

    @Override
    protected void step(Makeshift m, Vec3 to) {
        // Something under its way has gone since it planned it.
        if (m.onGround() && m.getY() - to.y > TOO_LOW) {
            m.getNavigation().stop();
            return;
        }
        super.step(m, to);
    }
}
