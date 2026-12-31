package darktorch.garden.goat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;

/**
 * One pronk: from where it stands to the top of a block, by a curve that's worked out before it leaves the ground. The server and every
 * client follow the same curve, so it never slides and always lands on the block. It crouches, is in the air, and lands, in the same shares
 * as the model's PRONK.
 *
 * @param high   how far the curve bulges over the straight line between its ends
 * @param ticks  how long it all takes
 * @param style  what sort of pronk it is, as {@link GoatRecord#practised} numbers them
 * @param trick what it does on the way, or null. The client works out the same curve from it
 * @param flub   0 clean, 1 short, 2 teetering, 3 stumbling. One that falls short ends at the {@link #foot} of the ledge
 */
record Hop(Vec3 from, Vec3 to, float high, int ticks, int style, int flub, @org.jspecify.annotations.Nullable Flourish trick) {
    static final int PLAIN = 0, UP = 1, LONG = 2, DROP = 3, TWIST = 4;
    /** When it leaves the ground and when it's back on it, as shares of the whole. */
    static final float LEAVES = 0.16f, LANDS = 0.84f;
    /** How long it rocks on its feet after a stumble, in ticks; and how far from the middle of a ledge it stands when it has fallen short of it. */
    static final int RECOVERS = 16;
    static final double SHORT = 0.95;
    /** What it's drawn down by, in blocks a tick a tick. A little less than a player, so that it hangs. */
    private static final double PULL = 0.065;

    static Hop of(Vec3 from, Vec3 to, float high, int style, int flub) {
        return of(from, to, high, style, flub, null);
    }

    static Hop of(Vec3 from, Vec3 to, float high, int style, int flub, @org.jspecify.annotations.Nullable Flourish trick) {
        // The top of the curve over each end, and how long something takes to fall from there.
        double rise = to.y - from.y, top = Math.max(high + rise / 2 + rise * rise / (16 * high), Math.max(rise, 0));
        double air = Math.sqrt(2 * top / PULL) + Math.sqrt(2 * Math.max(0, top - rise) / PULL);
        int ticks = Mth.clamp((int) Math.round(air / (LANDS - LEAVES)), 9, 40);
        // One that floats takes nearly twice as long about it, and one that strikes a pose needs time to be seen in it.
        if (trick == Flourish.FLOAT) ticks = Math.min(60, ticks * 9 / 5);
        if (trick == Flourish.POSE) ticks += 8;
        return new Hop(from, to, high, ticks, style, flub, trick);
    }

    /** How far over the ground each style goes by itself. */
    static float height(int style, double across) {
        float plain = (float) (0.45 + across * 0.13);
        return switch (style) {
            case UP -> Math.max(1.5f, plain * 1.7f);
            case LONG -> Math.min(0.5f + (float) across * 0.05f, plain);
            case DROP -> plain * 1.25f;
            case TWIST -> plain * 1.2f + 0.2f;
            default -> plain;
        };
    }

    float through(float t) {
        return Mth.clamp(t / ticks, 0, 1);
    }

    /** How far through the air it is, from nought to one. */
    float aloft(float t) {
        return Mth.clamp((through(t) - LEAVES) / (LANDS - LEAVES), 0, 1);
    }

    /** Where it is after so many ticks. */
    Vec3 at(float t) {
        double u = aloft(t), rise = to.y - from.y;
        // Nearly still at the top.
        if (trick == Flourish.POSE) u = 0.5 + 0.5 * (2 * u - 1) * (0.3 + 0.7 * (2 * u - 1) * (2 * u - 1));
        // Going up it climbs first and crosses after; going down it's clear of the edge before it falls.
        double along = rise > 0 ? Math.pow(u, 1 + 0.4 * rise) : 1 - Math.pow(1 - u, 1 - 0.3 * Math.max(rise, -3));
        // The plunging kind hangs, and comes down late.
        double w = style == DROP ? Math.pow(u, 1.7) : u;
        double y = from.y + rise * w + 4 * high * w * (1 - w);
        return new Vec3(Mth.lerp(along, from.x, to.x), y, Mth.lerp(along, from.z, to.z));
    }

    /** Where one that falls short of a block comes down: on the ground at the foot of the side it came from. Null if there's no ground there. */
    static @org.jspecify.annotations.Nullable Vec3 foot(BlockGetter level, Vec3 from, BlockPos ledge) {
        Vec3 way = from.subtract(Vec3.atCenterOf(ledge)).multiply(1, 0, 1);
        if (way.lengthSqr() < 0.01) return null;
        Direction side = Direction.getApproximateNearest(way);
        BlockPos at = ledge.relative(side);
        for (int down = 0; down <= 4; down++, at = at.below())
            if (top(level, at) instanceof Vec3 t) return new Vec3(ledge.getX() + 0.5 + side.getStepX() * SHORT, t.y, ledge.getZ() + 0.5 + side.getStepZ() * SHORT);
        return null;
    }

    /** Its feet are where they'll stay. */
    boolean done(float t) {
        // A stamp begins the moment its feet are down.
        return t >= (trick == Flourish.STAMP ? (int) Math.ceil(ticks * LANDS) : ticks + (flub == 3 ? RECOVERS : 0));
    }

    /** How much higher that is than what's seen of the block. A fence stops whatever would jump it half a block over its own top. */
    static double over(BlockGetter level, BlockPos stand) {
        var s = level.getBlockState(stand);
        double high = s.getCollisionShape(level, stand).max(Direction.Axis.Y, 0.5, 0.5), seen = s.getShape(level, stand).max(Direction.Axis.Y, 0.5, 0.5);
        return high > 0 && seen > 0 ? Math.max(0, high - seen) : 0;
    }

    /** The middle of a block's top, or null if there's nothing there to stand on. */
    static @org.jspecify.annotations.Nullable Vec3 top(BlockGetter level, BlockPos stand) {
        double high = level.getBlockState(stand).getCollisionShape(level, stand).max(Direction.Axis.Y, 0.5, 0.5);
        return high > 0 && high < 2 ? new Vec3(stand.getX() + 0.5, stand.getY() + high, stand.getZ() + 0.5) : null;
    }
}
