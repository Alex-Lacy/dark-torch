package darktorch.garden.yard;

import darktorch.ModBlocks;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** The rest of what a yard's children play on, found in ordinary blocks round home (The Yard, section 7): the nearest three of each. */
public record Things(Playthings first, List<Gate> gates, List<Pond> ponds, List<Sand> sands, List<Hide> hides, List<Climb> climbs, List<Bell> bells, List<Flowers> flowers, List<Fence> fences, List<Vec3> torches) {
    static final int MOST = 3;
    private static final int REACH = 16, BELOW = 4, ABOVE = 7, OLD = 40, POND = 96;

    /** Still water, one deep. bank: dry places beside it, one to a side; shallows: on its floor, by the first of those. */
    public record Pond(List<BlockPos> water, List<Vec3> bank, Vec3 shallows) {
        boolean holds(Vec3 at) {
            return water.contains(BlockPos.containing(at.x, water.getFirst().getY() + 0.5, at.z));
        }

        /** On the floor of it, nearest there. */
        Vec3 floor(Vec3 near) {
            return Vec3.atBottomCenterOf(water.stream().min(Comparator.comparingDouble(p -> Vec3.atBottomCenterOf(p).subtract(near).horizontalDistanceSqr())).orElseThrow());
        }
    }

    /** Bare ground: in the middle of it, and at its edge. */
    public record Sand(Vec3 middle, Vec3 edge) {}

    /** Two blocks up, with ground on two sides. */
    public record Hide(BlockPos foot, Vec3 one, Vec3 other) {}

    /**
     * @param foot beside the bottom of it
     * @param way from there to the top, up the outside
     * @param landing where she comes down if she jumps, or null if it's too high to
     */
    public record Climb(Vec3 foot, List<Vec3> way, Vec3 top, @Nullable Vec3 landing) {}

    public record Bell(BlockPos at, List<Vec3> beside) {}

    /** Three or more, close together. */
    public record Flowers(BlockPos one, BlockState kind, List<Vec3> beside) {}

    /** The top of a row of three posts or more. */
    public record Fence(List<Vec3> tops, Vec3 up, Vec3 down) {}

    private record Key(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> level, BlockPos home) {}

    private record Seen(long when, Things what) {}

    private static final Map<Key, Seen> SEEN = new HashMap<>();

    static void clear() {
        SEEN.clear();
    }

    /** What there is round her home. Looked at again once it's two seconds old: it's a lot of blocks. */
    static Things round(ServerLevel level, YardChild c) {
        Vec3 home = Moves.home(c);
        long now = level.getGameTime();
        SEEN.values().removeIf(s -> now - s.when > OLD || now < s.when);
        return SEEN.computeIfAbsent(new Key(level.dimension(), BlockPos.containing(home)), k -> new Seen(now, look(level, home))).what;
    }

    static Things look(ServerLevel level, Vec3 home) {
        List<BlockPos> water = new ArrayList<>(), bare = new ArrayList<>(), solid = new ArrayList<>(), ladders = new ArrayList<>(), bells = new ArrayList<>(), flowers = new ArrayList<>(), posts = new ArrayList<>();
        List<Vec3> torches = new ArrayList<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int x0 = Mth.floor(home.x), y0 = Mth.floor(home.y), z0 = Mth.floor(home.z);
        for (int x = x0 - REACH; x <= x0 + REACH; x++) for (int z = z0 - REACH; z <= z0 + REACH; z++) {
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            for (int y = y0 - BELOW; y <= y0 + ABOVE; y++) {
                BlockState s = level.getBlockState(p.set(x, y, z));
                if (s.isAir()) continue;
                if (s.is(Blocks.WATER)) {
                    if (s.getFluidState().isSource() && open(level, p.above()) && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) water.add(p.immutable());
                } else if (s.is(Blocks.LADDER) || s.is(Blocks.SCAFFOLDING)) ladders.add(p.immutable());
                else if (s.is(Blocks.BELL)) bells.add(p.immutable());
                else if (s.is(BlockTags.FLOWERS) && s.getCollisionShape(level, p).isEmpty()) flowers.add(p.immutable());
                else if (s.is(ModBlocks.DARK_TORCH.get()) || s.is(ModBlocks.DARK_WALL_TORCH.get())) torches.add(Vec3.atBottomCenterOf(p));
                else if (s.is(BlockTags.FENCES)) posts.add(p.immutable());
                else if (s.isCollisionShapeFullBlock(level, p)) {
                    if (sand(s) && open(level, p.above())) bare.add(p.immutable());
                    if (!s.is(BlockTags.LEAVES) && !Playthings.used(level, p, s)) solid.add(p.immutable());
                }
            }
        }
        List<Gate> gates = Gate.round(level, home, REACH - 2);
        return new Things(Playthings.round(level, home), gates.subList(0, Math.min(MOST, gates.size())),
                nearest(home, patches(water.stream().sorted(Comparator.comparingDouble(w -> Vec3.atCenterOf(w).distanceToSqr(home))).toList(), true), w -> pond(level, w), Pond::shallows), nearest(home, patches(bare, false), b -> sand(level, b), Sand::middle),
                nearest(home, solid, b -> hide(level, b), Hide::one), nearest(home, ladders, l -> climb(level, l), Climb::foot),
                nearest(home, bells, b -> bell(level, b), b -> Vec3.atCenterOf(b.at)), nearest(home, flowers, f -> flowers(level, f), f -> Vec3.atCenterOf(f.one)),
                nearest(home, posts, f -> fence(level, f), f -> f.tops.getFirst()), torches.stream().sorted(Comparator.comparingDouble(t -> t.distanceToSqr(home))).limit(MOST).toList());
    }

    /** The first few that turn out to be one, the nearest first, and none too close to one there is already. */
    private static <T, R> List<R> nearest(Vec3 home, List<T> from, Function<T, @Nullable R> make, Function<R, Vec3> where) {
        List<R> found = new ArrayList<>();
        for (T t : from.stream().sorted(Comparator.comparingDouble(t -> Vec3.atCenterOf(t instanceof BlockPos b ? b : (BlockPos) ((List<?>) t).getFirst()).distanceToSqr(home))).toList()) {
            R r = make.apply(t);
            if (r == null || found.stream().anyMatch(f -> where.apply(f).distanceTo(where.apply(r)) < 1.6)) continue;
            found.add(r);
            if (found.size() == MOST) break;
        }
        return found;
    }

    private static boolean open(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty();
    }

    /** To play in. Dug earth isn't. */
    static boolean sand(BlockState s) {
        return s.is(Blocks.SAND) || s.is(Blocks.RED_SAND);
    }

    /** To draw on. */
    static boolean bare(BlockState s) {
        return s.is(BlockTags.SAND) || s.is(BlockTags.DIRT) || s.is(Blocks.GRAVEL);
    }

    /** What touches what, side to side. */
    private static List<List<BlockPos>> patches(List<BlockPos> of, boolean pond) {
        Set<BlockPos> left = new LinkedHashSet<>(of);
        List<List<BlockPos>> all = new ArrayList<>();
        // Out from the block nearest home, so that of a big pond it's the near end that's played in.
        while (!left.isEmpty()) {
            BlockPos first = left.iterator().next();
            left.remove(first);
            List<BlockPos> patch = new ArrayList<>();
            Deque<BlockPos> next = new ArrayDeque<>(List.of(first));
            while (!next.isEmpty()) {
                BlockPos p = next.poll();
                patch.add(p);
                for (Direction d : Direction.Plane.HORIZONTAL) if (left.remove(p.relative(d))) next.add(p.relative(d));
            }
            if (patch.size() >= 4) all.add(pond && patch.size() > POND ? List.copyOf(patch.subList(0, POND)) : patch);
        }
        return all;
    }

    private static List<Vec3> sides(ServerLevel level, BlockPos p, int low, int high) {
        List<Vec3> all = new ArrayList<>();
        Hops.Tops tops = new Hops.Tops(level, p.getY() + low - 1, p.getY() + high);
        for (Direction d : Direction.Plane.HORIZONTAL) for (Vec3 v : tops.in(p.getX() + d.getStepX(), p.getZ() + d.getStepZ())) if (v.y >= p.getY() + low && v.y <= p.getY() + high) {
            all.add(v);
            break;
        }
        return all;
    }

    private static @Nullable Pond pond(ServerLevel level, List<BlockPos> water) {
        Set<BlockPos> all = Set.copyOf(water);
        Predicate<BlockPos> two = p -> all.contains(p) && all.contains(p.east()) && all.contains(p.south()) && all.contains(p.east().south());
        if (water.stream().noneMatch(two)) return null;
        double x = water.stream().mapToInt(BlockPos::getX).average().orElse(0) + 0.5, z = water.stream().mapToInt(BlockPos::getZ).average().orElse(0) + 0.5;
        List<Vec3> bank = new ArrayList<>();
        // The one nearest the middle of each side.
        for (Direction d : Direction.Plane.HORIZONTAL) water.stream().map(p -> p.relative(d)).filter(p -> !all.contains(p)).map(p -> Vec3.atBottomCenterOf(p).add(0, 1, 0)).filter(v -> Hops.stands(level, v))
                .min(Comparator.comparingDouble(v -> v.subtract(x, v.y, z).horizontalDistanceSqr())).ifPresent(v -> {
                    if (!bank.contains(v)) bank.add(v);
                });
        if (bank.isEmpty()) return null;
        Pond some = new Pond(water, bank, bank.getFirst());
        return new Pond(water, List.copyOf(bank), some.floor(bank.getFirst()));
    }

    private static @Nullable Sand sand(ServerLevel level, List<BlockPos> bare) {
        double x = bare.stream().mapToInt(BlockPos::getX).average().orElse(0) + 0.5, z = bare.stream().mapToInt(BlockPos::getZ).average().orElse(0) + 0.5;
        List<Vec3> all = bare.stream().map(p -> Vec3.atBottomCenterOf(p).add(0, 1, 0)).filter(v -> Hops.stands(level, v)).sorted(Comparator.comparingDouble(v -> v.subtract(x, v.y, z).horizontalDistanceSqr())).toList();
        return all.size() < 2 ? null : new Sand(all.getFirst(), all.getLast());
    }

    private static @Nullable Hide hide(ServerLevel level, BlockPos foot) {
        if (!level.getBlockState(foot.above()).isCollisionShapeFullBlock(level, foot.above()) || Playthings.used(level, foot.above(), level.getBlockState(foot.above()))) return null;
        for (Direction d : new Direction[] {Direction.NORTH, Direction.WEST}) {
            Vec3 one = Vec3.atBottomCenterOf(foot.relative(d)), other = Vec3.atBottomCenterOf(foot.relative(d.getOpposite()));
            if (Hops.stands(level, one) && Hops.stands(level, other)) return new Hide(foot, one, other);
        }
        return null;
    }

    private static @Nullable Climb climb(ServerLevel level, BlockPos foot) {
        BlockState s = level.getBlockState(foot);
        if (level.getBlockState(foot.below()).is(s.getBlock())) return null;
        int high = 1;
        while (high <= 6 && level.getBlockState(foot.above(high)).is(s.getBlock())) high++;
        if (high < 2 || high > 5) return null;
        boolean ladder = s.getBlock() instanceof LadderBlock;
        List<Direction> from = ladder ? List.of(s.getValue(LadderBlock.FACING)) : Direction.Plane.HORIZONTAL.stream().toList();
        for (Direction d : from) {
            // In front of the rungs, and up onto what they're fixed to; or up the outside of the scaffolding, onto that.
            Vec3 stands = Vec3.atBottomCenterOf(ladder ? foot : foot.relative(d)), top = Vec3.atBottomCenterOf((ladder ? foot.relative(d.getOpposite()) : foot).above(high));
            if (!Hops.stands(level, stands) || !Hops.stands(level, top)) continue;
            List<Vec3> way = List.of(stands, new Vec3(stands.x, top.y + 0.02, stands.z), top);
            if (!Moves.clear(level, Moves.along(0.2, way))) continue;
            Vec3 lands = null;
            if (high < 5) for (Direction out : new Direction[] {d, d.getClockWise(), d.getCounterClockWise(), d.getOpposite()}) for (int far = 2; far >= 1 && lands == null; far--) {
                Vec3 at = new Vec3(top.x, stands.y, top.z).add(new Vec3(out.getStepX(), 0, out.getStepZ()).scale(far));
                if (Hops.stands(level, at) && Hops.hop(level, top, at) != null) lands = at;
            }
            return new Climb(stands, way, top, lands);
        }
        return null;
    }

    private static @Nullable Bell bell(ServerLevel level, BlockPos p) {
        if (!(level.getBlockState(p).getBlock() instanceof BellBlock)) return null;
        List<Vec3> beside = sides(level, p, -2, 0);
        return beside.isEmpty() ? null : new Bell(p, beside);
    }

    private static @Nullable Flowers flowers(ServerLevel level, BlockPos p) {
        int n = 0;
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, 0, -1), p.offset(1, 0, 1))) if (level.getBlockState(q).is(BlockTags.FLOWERS)) n++;
        List<Vec3> beside = sides(level, p, 0, 0);
        return n < 3 || beside.isEmpty() ? null : new Flowers(p, level.getBlockState(p), beside);
    }

    private static @Nullable Fence fence(ServerLevel level, BlockPos p) {
        for (Direction d : new Direction[] {Direction.EAST, Direction.SOUTH}) {
            if (level.getBlockState(p.relative(d.getOpposite())).is(BlockTags.FENCES)) continue;
            List<Vec3> tops = new ArrayList<>();
            for (BlockPos q = p; tops.size() < 10 && level.getBlockState(q).is(BlockTags.FENCES) && open(level, q.above()) && open(level, q.above(2)); q = q.relative(d)) tops.add(Vec3.atBottomCenterOf(q).add(0, 1.5, 0));
            if (tops.size() < 3) continue;
            Vec3 along = new Vec3(d.getStepX(), 0, d.getStepZ()), up = tops.getFirst().subtract(along).add(0, -1.5, 0), down = tops.getLast().add(along).add(0, -1.5, 0);
            if (Hops.stands(level, up) && Hops.stands(level, down)) return new Fence(tops, up, down);
        }
        return null;
    }
}
