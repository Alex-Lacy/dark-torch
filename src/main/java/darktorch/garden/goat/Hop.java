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
 * @param flub   0 clean, 1 short and scrabbling, 2 teetering, 3 stumbling
 */
record Hop(Vec3 from, Vec3 to, float high, int ticks, int style, int flub) {
    static final int PLAIN = 0, UP = 1, LONG = 2, DROP = 3, TWIST = 4;
    /** When it leaves the ground and when it's back on it, as shares of the whole. */
    static final float LEAVES = 0.16f, LANDS = 0.84f;
    /** How long a flub takes to get over, in ticks; how much of that the first kind scrabbles for before it drops back; and how far short it falls: its front over the edge and the rest of it not. */
    static final int RECOVERS = 26, SCRABBLES = 16;
    static final double SHORT = 0.62;
    /** What it's drawn down by, in blocks a tick a tick. A little less than a player, so that it hangs. */
    private static final double PULL = 0.065;

    static Hop of(Vec3 from, Vec3 to, float high, int style, int flub) {
        // The top of the curve over each end, and how long something takes to fall from there.
        double rise = to.y - from.y, top = Math.max(high + rise / 2 + rise * rise / (16 * high), Math.max(rise, 0));
        double air = Math.sqrt(2 * top / PULL) + Math.sqrt(2 * Math.max(0, top - rise) / PULL);
        return new Hop(from, to, high, Mth.clamp((int) Math.round(air / (LANDS - LEAVES)), 9, 40), style, flub);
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
        // Going up it climbs first and crosses after; going down it's clear of the edge before it falls.
        double along = rise > 0 ? Math.pow(u, 1 + 0.4 * rise) : 1 - Math.pow(1 - u, 1 - 0.3 * Math.max(rise, -3));
        // The plunging kind hangs, and comes down late.
        double w = style == DROP ? Math.pow(u, 1.7) : u;
        double y = from.y + rise * w + 4 * high * w * (1 - w);
        if (flub != 1) return new Vec3(Mth.lerp(along, from.x, to.x), y, Mth.lerp(along, from.z, to.z));
        // It falls short, with its front feet on the edge, scrabbles there, and hops back to where it was.
        Vec3 edge = to.subtract(back());
        double home = Mth.clamp((t - ticks - SCRABBLES) / (RECOVERS - SCRABBLES), 0, 1);
        if (home > 0) return edge.lerp(from, home).add(0, 4 * 0.45 * home * (1 - home), 0);
        return new Vec3(Mth.lerp(along, from.x, edge.x), y, Mth.lerp(along, from.z, edge.z));
    }

    /** Where it stands when it's all over. */
    Vec3 ends() {
        return flub == 1 ? from : to;
    }

    private Vec3 back() {
        Vec3 way = to.subtract(from).multiply(1, 0, 1);
        return way.lengthSqr() < 1.0E-4 ? Vec3.ZERO : way.normalize().scale(Math.min(SHORT, way.length()));
    }

    /** Its feet are where they'll stay. */
    boolean done(float t) {
        return t >= ticks + (flub == 0 || flub == 3 ? 0 : RECOVERS);
    }

    /** The middle of a block's top, or null if there's nothing there to stand on. */
    static @org.jspecify.annotations.Nullable Vec3 top(BlockGetter level, BlockPos stand) {
        double high = level.getBlockState(stand).getCollisionShape(level, stand).max(Direction.Axis.Y, 0.5, 0.5);
        return high > 0 && high < 2 ? new Vec3(stand.getX() + 0.5, stand.getY() + high, stand.getZ() + 0.5) : null;
    }
}
