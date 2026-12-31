package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * How a hoop rolls (The Yard, section 6): straight and slower and slower, off anything solid as light goes off a mirror, down steps, and flat
 * once it's slow. The hoop itself and a child working out where to send it both ask this, so what she plans is what it does.
 */
final class Roll {
    /** What it keeps of its speed each tick, and off a wall; how slow it falls over; how fast it can go. */
    static final double KEEPS = 0.96, BOUNCES = 0.85, FALLS = 0.03, MOST = 0.95;
    private static final double HALF = 0.2, TALL = 0.75, STEP = 0.15, KERB = 0.13, PULL = 0.06, SINKS = 1.2;

    /** Off a block: where its middle was, which way that side of the block faces, and which block. */
    record Bounce(Vec3 at, Direction.Axis off, BlockPos block) {}

    private final Level level;
    Vec3 at;
    private double vx, vz, vy;
    /** Everywhere it has been, closely enough that nothing's missed between, and what it has come off, with how much of the way was done by then. */
    final List<Vec3> way = new ArrayList<>();
    final List<Bounce> bounces = new ArrayList<>();
    private final List<Integer> when = new ArrayList<>();
    double far;
    private boolean over;

    Roll(Level level, Vec3 from, Vec3 speed) {
        this.level = level;
        at = from;
        double v = speed.horizontalDistance(), k = v > MOST ? MOST / v : 1;
        vx = speed.x * k;
        vz = speed.z * k;
        way.add(from);
    }

    /** How fast to send it for it to stop so far away on the flat. */
    static double speed(double far) {
        return Math.min(MOST, far * (1 - KEEPS) + FALLS * 0.98);
    }

    /** How far it would go. */
    static double reaches(double speed) {
        return Math.max(0, speed - FALLS) / (1 - KEEPS);
    }

    boolean over() {
        return over;
    }

    Vec3 speed() {
        return new Vec3(vx, 0, vz);
    }

    /** How many bounces there had been when it was this far along its way. */
    List<Bounce> before(int point) {
        List<Bounce> b = new ArrayList<>();
        for (int i = 0; i < bounces.size(); i++) if (when.get(i) <= point) b.add(bounces.get(i));
        return b;
    }

    private static AABB box(Vec3 v) {
        return new AABB(v.x - HALF, v.y + 0.02, v.z - HALF, v.x + HALF, v.y + TALL, v.z + HALF);
    }

    static boolean room(Level level, Vec3 at) {
        return Hops.inTheWay(level, box(at), null) == null;
    }

    void tick() {
        if (over) return;
        int n = Math.max(1, Mth.ceil(Math.hypot(vx, vz) / STEP));
        for (int i = 0; i < n; i++) {
            across(Direction.Axis.X, vx / n);
            across(Direction.Axis.Z, vz / n);
            way.add(at);
        }
        vy = Math.min(SINKS, vy + PULL);
        double down = level.isLoaded(BlockPos.containing(at)) ? Shapes.collide(Direction.Axis.Y, box(at).move(0, -0.02, 0), level.getBlockCollisions(null, box(at).expandTowards(0, -vy - 0.1, 0)), -vy) : 0;
        boolean falling = down < -1.0E-5;
        if (falling) {
            at = at.add(0, down, 0);
            way.add(at);
        }
        if (down > -vy + 1.0E-5) vy = 0;
        double keeps = level.getFluidState(BlockPos.containing(at)).isEmpty() ? KEEPS : 0.8;
        vx *= keeps;
        vz *= keeps;
        if (!falling && Math.hypot(vx, vz) < FALLS || at.y < level.getMinY() - 8) {
            vx = vz = 0;
            over = true;
        }
    }

    private void across(Direction.Axis axis, double by) {
        if (by == 0) return;
        Vec3 to = axis == Direction.Axis.X ? at.add(by, 0, 0) : at.add(0, 0, by);
        BlockPos hit = Hops.inTheWay(level, box(to), null);
        if (hit != null) {
            // Over the edge of a carpet, and no more than that.
            Vec3 up = to.add(0, KERB, 0);
            if (Hops.inTheWay(level, box(up), null) == null) {
                far += Math.abs(by);
                at = up;
                return;
            }
            bounces.add(new Bounce(at, axis, hit.immutable()));
            when.add(way.size());
            if (axis == Direction.Axis.X) vx = -vx * BOUNCES;
            else vz = -vz * BOUNCES;
            return;
        }
        far += Math.abs(by);
        at = to;
    }

    /** All of it at once, to see where it would go. */
    Roll run() {
        for (int t = 0; t < 300 && !over; t++) tick();
        return this;
    }
}
