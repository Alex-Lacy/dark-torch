package darktorch.garden.yard;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** How a child works out where to send a hoop: she tries it in her head first, by the same {@link Roll} it will go by. */
final class Aim {
    private Aim() {}

    /** How far in front of her it starts, and how far past the gate she means it to go. */
    static final double AHEAD = 0.55, PAST = 3.5;

    /**
     * One shot.
     * @param from where the hoop starts
     * @param at what she looks at as she lines up: the gap, or the place on a wall
     * @param wall what it's meant to come off, or null
     */
    record Shot(Vec3 from, Vec3 speed, Vec3 at, Roll.@Nullable Bounce wall) {
        Roll tried(Level level) {
            return new Roll(level, from, speed).run();
        }

        Shot turned(double degrees) {
            return new Shot(from, speed.yRot((float) Math.toRadians(degrees)), at, wall);
        }
    }

    /** What it came off on its way through a gate, or null if it went straight through. The posts themselves don't count. */
    static Roll.@Nullable Bounce banked(Gate gate, Roll roll, int passed) {
        List<Roll.Bounce> b = roll.before(passed).stream().filter(x -> !gate.post(x.block())).toList();
        return b.isEmpty() ? null : b.getFirst();
    }

    static boolean goesIn(Level level, Gate gate, Shot shot) {
        return gate.passed(shot.tried(level).way, 1) >= 0;
    }

    /** Straight through, from where she stands, or null if there's no such way. */
    static @Nullable Shot straight(Level level, Gate gate, Vec3 stands) {
        Vec3 along = new Vec3(gate.along().getStepX(), 0, gate.along().getStepZ());
        for (double off : new double[] {0, 0.3, -0.3, 0.7, -0.7}) {
            if (Math.abs(off) > gate.gap() / 2.0) continue;
            Vec3 to = gate.middle().add(along.scale(off)), way = to.subtract(stands).multiply(1, 0, 1);
            if (way.length() < 1) return null;
            Vec3 from = stands.add(way.normalize().scale(AHEAD));
            Shot s = new Shot(from, way.normalize().scale(Roll.speed(way.length() - AHEAD + PAST)), to, null);
            if (!Roll.room(level, from)) continue;
            Roll r = s.tried(level);
            int in = gate.passed(r.way, 1);
            if (in >= 0 && r.before(in).isEmpty()) return s;
        }
        return null;
    }

    /** Off the same side of the same wall as somebody else's, or null if it won't go in from here that way. */
    static @Nullable Shot bank(Level level, Gate gate, Vec3 stands, Roll.Bounce wall) {
        boolean x = wall.off() == Direction.Axis.X;
        Vec3 along = new Vec3(gate.along().getStepX(), 0, gate.along().getStepZ());
        for (double off : new double[] {0, 0.3, -0.3, 0.6, -0.6, 0.9, -0.9}) {
            Vec3 to = gate.middle().add(along.scale(off));
            // Where the gap would be if the wall were a mirror. It loses speed there, and never quite all of the way on: only its middle has to go in.
            Vec3 seen = x ? new Vec3(2 * wall.at().x - to.x, to.y, to.z) : new Vec3(to.x, to.y, 2 * wall.at().z - to.z);
            // Going one way slower than the other after it, it bends in toward the wall, so a few ways either side are tried too.
            for (int d = 0; d <= 12; d++) for (int sign = -1; sign <= 1; sign += 2) {
                if (d == 0 && sign > 0) continue;
                Vec3 way = seen.subtract(stands).multiply(1, 0, 1).yRot((float) Math.toRadians(d * sign * 1.5));
                if (way.length() < 1) continue;
                Vec3 from = stands.add(way.normalize().scale(AHEAD));
                if (!Roll.room(level, from)) break;
                double t = x ? (wall.at().x - from.x) / way.x : (wall.at().z - from.z) / way.z;
                if (!(t > 0) || t > 2) continue;
                Shot s = new Shot(from, way.normalize().scale(Roll.speed(way.length() * 1.2 + PAST)), from.add(way.scale(t)), wall);
                Roll r = s.tried(level);
                int in = gate.passed(r.way, 1);
                if (in >= 0 && same(banked(gate, r, in), wall)) return s;
            }
        }
        return null;
    }

    static boolean same(Roll.@Nullable Bounce a, Roll.Bounce b) {
        return a != null && a.off() == b.off() && Math.abs(a.off() == Direction.Axis.X ? a.at().x - b.at().x : a.at().z - b.at().z) < 0.3;
    }

    /** The same shot, a little out, so that it misses: by as little as will do it, and this many degrees more. Off the same wall if it's off one. */
    static Shot missing(Level level, Gate gate, Shot shot, double more, boolean left) {
        for (int d = 1; d <= 24; d++) for (int side = 0; side < 2; side++) {
            double turn = left == (side == 0) ? d : -d;
            if (goesIn(level, gate, shot.turned(turn))) continue;
            for (double extra = more; ; extra /= 2) {
                Shot s = shot.turned(turn + Math.signum(turn) * extra);
                Roll r = s.tried(level);
                boolean off = shot.wall == null || !r.bounces.isEmpty() && same(r.bounces.getFirst(), shot.wall);
                if (off && gate.passed(r.way, 1) < 0) return s;
                if (extra < 0.3) break;
            }
        }
        return shot;
    }

    /** One that stops at a place, or null if something's in the way of it. */
    static @Nullable Shot to(Level level, Vec3 stands, Vec3 to) {
        Vec3 way = to.subtract(stands).multiply(1, 0, 1);
        double far = way.length() - AHEAD;
        if (far < 0.2 || Roll.speed(far) >= Roll.MOST) return null;
        Vec3 from = stands.add(way.normalize().scale(AHEAD));
        if (!Roll.room(level, from)) return null;
        Shot s = new Shot(from, way.normalize().scale(Roll.speed(far)), to, null);
        Roll r = s.tried(level);
        return r.bounces.isEmpty() && r.at.distanceTo(to) < 0.5 ? s : null;
    }

    static Vec3 turned(Vec3 v, double degrees) {
        return v.yRot((float) (degrees * Mth.DEG_TO_RAD));
    }
}
