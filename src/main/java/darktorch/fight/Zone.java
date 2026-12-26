package darktorch.fight;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Where a blow lands, laid on the ground. The mark a player sees and the blow that comes down are the same one of these, so a mark never
 * lies. A disc goes from {@code b} (its hole) out to {@code a}; a lane runs {@code a} long and {@code b} wide from where it starts; a fan
 * reaches {@code a} and opens {@code b} degrees each side of the way it points; an arc is a fan with the nearest third of it left out.
 */
public record Zone(Kind kind, Vec3 at, float yaw, double a, double b, double below, double above) {
    public enum Kind { DISC, LANE, FAN, ARC }

    private static final double BELOW = 1.5, ABOVE = 3;

    public static Zone disc(Vec3 at, double out) {
        return new Zone(Kind.DISC, at, 0, out, 0, BELOW, ABOVE);
    }

    public static Zone ring(Vec3 at, double in, double out) {
        return new Zone(Kind.DISC, at, 0, out, in, BELOW, ABOVE);
    }

    public static Zone lane(Vec3 from, float yaw, double run, double wide) {
        return new Zone(Kind.LANE, from, yaw, run, wide, BELOW, ABOVE);
    }

    public static Zone lane(Vec3 from, Vec3 to, double wide) {
        return lane(from, yaw(to.subtract(from)), to.subtract(from).horizontalDistance(), wide);
    }

    public static Zone fan(Vec3 at, float yaw, double reach, double half) {
        return new Zone(Kind.FAN, at, yaw, reach, half, BELOW, ABOVE);
    }

    /** What a skirt sweeps: safe close in, and past the end of it. */
    public static Zone arc(Vec3 at, float yaw, double reach, double half) {
        return new Zone(Kind.ARC, at, yaw, reach, half, BELOW, ABOVE);
    }

    /** The same, reaching so far down and up. */
    public Zone tall(double below, double above) {
        return new Zone(kind, at, yaw, a, b, below, above);
    }

    public static float yaw(Vec3 way) {
        return (float) Math.toDegrees(Math.atan2(-way.x, way.z));
    }

    public Vec3 way() {
        return Vec3.directionFromRotation(0, yaw);
    }

    /** Whether any of it is on somebody. */
    public boolean holds(Entity e) {
        double foot = e.getY() - at.y;
        if (foot > above || foot + e.getBbHeight() < -below) return false;
        return holds(e.position(), e.getBbWidth() / 2);
    }

    /** Whether it's on a place, give or take. */
    public boolean holds(Vec3 p, double give) {
        double x = p.x - at.x, z = p.z - at.z, d = Math.hypot(x, z);
        switch (kind) {
            case DISC -> {
                return d <= a + give && d >= b - give;
            }
            case LANE -> {
                Vec3 w = way();
                double along = x * w.x + z * w.z, off = Math.abs(x * w.z - z * w.x);
                return along >= -give && along <= a + give && off <= b / 2 + give;
            }
            default -> {
                if (d > a + give || kind == Kind.ARC && d < a / 3 - give) return false;
                if (d <= give + 0.3) return true;
                Vec3 w = way();
                double off = Math.toDegrees(Math.acos(Math.clamp((x * w.x + z * w.z) / d, -1, 1)));
                return off <= b + Math.toDegrees(Math.atan2(give, d));
            }
        }
    }
}
