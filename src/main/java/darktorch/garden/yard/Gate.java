package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Two posts with a gap between them, and flat ground on either side (The Yard, section 4).
 * @param a the post further west or north
 * @param along the way from it to the other
 * @param gap blocks between them, from one to three
 */
public record Gate(BlockPos a, Direction along, int gap) {
    static final int WIDEST = 3, FLAT = 3;

    public BlockPos b() {
        return a.relative(along, gap + 1);
    }

    /** On the ground in the middle of the gap. */
    public Vec3 middle() {
        return Vec3.atBottomCenterOf(a).add(new Vec3(along.getStepX(), 0, along.getStepZ()).scale((gap + 1) / 2.0));
    }

    /** Straight through it. */
    public Vec3 through() {
        return new Vec3(along.getStepZ(), 0, along.getStepX());
    }

    /** Which side of it that is: 1 or -1. */
    int side(Vec3 at) {
        return at.subtract(middle()).dot(through()) >= 0 ? 1 : -1;
    }

    /** A thin upright thing: a fence, a wall, or anything of that shape. */
    static boolean post(Level level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        if (s.isAir()) return false;
        if (s.is(BlockTags.FENCES) || s.is(BlockTags.WALLS)) return true;
        VoxelShape shape = s.getCollisionShape(level, p);
        if (shape.isEmpty()) return false;
        AABB b = shape.bounds();
        return b.minY < 0.01 && b.maxY > 0.9 && b.getXsize() < 0.7 && b.getZsize() < 0.7;
    }

    private static boolean floor(Level level, BlockPos p) {
        return level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP);
    }

    private static boolean open(Level level, BlockPos p) {
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty();
    }

    private static @Nullable Gate from(Level level, BlockPos a, Direction along) {
        for (int gap = 0; gap <= WIDEST; gap++) {
            BlockPos q = a.relative(along, gap + 1);
            if (open(level, q)) continue;
            if (gap == 0 || !post(level, q) || !floor(level, q)) return null;
            Gate g = new Gate(a.immutable(), along, gap);
            return g.clear(level) ? g : null;
        }
        return null;
    }

    private boolean clear(Level level) {
        Direction across = along.getClockWise();
        for (int i = 1; i <= gap; i++) for (int k = -FLAT; k <= FLAT; k++) {
            BlockPos p = a.relative(along, i).relative(across, k);
            if (!open(level, p) || !floor(level, p)) return false;
        }
        return true;
    }

    /** Whether it's still there as it was. */
    public boolean stands(Level level) {
        return equals(post(level, a) && floor(level, a) ? from(level, a, along) : null);
    }

    /** Every one near a place, the nearest first. */
    public static List<Gate> round(Level level, Vec3 at, int reach) {
        List<Gate> found = new ArrayList<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int x0 = Mth.floor(at.x), y0 = Mth.floor(at.y + 0.01), z0 = Mth.floor(at.z);
        for (int x = x0 - reach; x <= x0 + reach; x++) for (int z = z0 - reach; z <= z0 + reach; z++) {
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            for (int y = y0 - 4; y <= y0 + 4; y++) {
                if (level.getBlockState(p.set(x, y, z)).isAir() || !post(level, p) || !floor(level, p)) continue;
                for (Direction d : new Direction[] {Direction.EAST, Direction.SOUTH}) {
                    Gate g = from(level, p.immutable(), d);
                    if (g != null) found.add(g);
                }
            }
        }
        found.sort(Comparator.comparingDouble(g -> g.middle().distanceToSqr(at)));
        return found;
    }

    /** The one this block is a post of, or null. */
    public static @Nullable Gate at(Level level, BlockPos post) {
        if (!post(level, post)) return null;
        // However high up the post it was.
        BlockPos foot = post;
        while (post(level, foot.below()) && post.getY() - foot.getY() < 4) foot = foot.below();
        for (Gate g : round(level, Vec3.atBottomCenterOf(foot), WIDEST + 1)) if (g.a.equals(foot) || g.b().equals(foot)) return g;
        return null;
    }

    /** Where along a way it goes between the posts, or -1. The way is asked, not where the hoop is each tick, so a fast one isn't missed. */
    int passed(List<Vec3> way, int from) {
        Vec3 m = middle(), n = through();
        for (int i = Math.max(1, from); i < way.size(); i++) {
            Vec3 p = way.get(i - 1), q = way.get(i);
            double dp = p.subtract(m).dot(n), dq = q.subtract(m).dot(n);
            if (dp >= 0 == dq >= 0) continue;
            Vec3 c = p.lerp(q, dp / (dp - dq)).subtract(m);
            if (Math.abs(c.x * along.getStepX() + c.z * along.getStepZ()) < (gap + 1) / 2.0 && c.y > -0.3 && c.y < 1.2) return i;
        }
        return -1;
    }

    boolean post(BlockPos p) {
        return p.getX() == a.getX() && p.getZ() == a.getZ() || p.getX() == b().getX() && p.getZ() == b().getZ();
    }
}
