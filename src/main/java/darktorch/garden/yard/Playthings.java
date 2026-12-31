package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** What the yard children can play on, found in ordinary blocks round their home (The Yard, section 4). Bare earth, sand, snow and leaves are country, and not playthings. */
public record Playthings(List<Slide> slides, List<Perch> perches) {
    /** How far from home, along and up and down. */
    static final int REACH = 16, BELOW = 6, ABOVE = 10;
    static final int FEWEST = 2, LONGEST = 8;
    /** How finely a slide's line is laid over its steps, in blocks, and ticks down it: some, and more for each step. */
    private static final double FINE = 1 / 32.0;
    private static final int TICKS = 10, A_STEP = 5;

    /**
     * Steps in a straight line with room over them.
     * @param down which way it goes
     * @param base the ground right before the lowest step
     * @param steps where to stand on each, the lowest first
     * @param foot where she lands
     * @param rest where she stops the first time, a little further on if there's room, so that the block she leaves isn't in the way after
     */
    public record Slide(Direction down, Vec3 base, List<Vec3> steps, Vec3 foot, Vec3 rest) {
        public Vec3 head() {
            return steps.getLast();
        }

        /** Down it from the top, touching each step's edge and never inside one. Null if something's in the way. */
        Hops.@Nullable Arc path(Level level, boolean first) {
            return path(level, first, 0);
        }

        /** Quick, quicker and quickest. */
        private static final double[] HEAVY = {1, 0.85, 0.7, 0.55};

        /** heavy: how many steps that way whoever goes down it is. She's quicker for each, and from the second she only gets faster, and stops dead at the foot. */
        Hops.@Nullable Arc path(Level level, boolean first, int heavy) {
            Vec3 head = head(), end = first ? rest : foot, way = new Vec3(down.getStepX(), 0, down.getStepZ());
            double length = end.subtract(head).horizontalDistance();
            int n = (int) Math.round(length / FINE);
            double[] y = new double[n + 1];
            for (int i = 0; i <= n; i++) y[i] = under(level, head.add(way.scale(i * FINE)), end.y, head.y);
            y[n] = end.y;
            // It leaves the top step's edge at one, and the lowest step's at the other.
            int top = 0, last = 0;
            for (int i = 0; i <= n; i++) {
                if (y[i] > head.y - 0.01) top = i;
                if (y[i] > end.y + 0.01) last = i;
            }
            double steep = last > top ? (head.y - y[last]) / ((last - top) * FINE) : 1;
            int lands = Math.min(n, last + Math.max(1, (int) Math.ceil((y[last] - end.y) / Math.max(0.25, steep) / FINE)));
            taut(y, lands);
            // Along the line itself, so that it's as quick down the steep of it as along the flat.
            double[] far = new double[n + 1];
            for (int i = 1; i <= n; i++) far[i] = far[i - 1] + Math.hypot(FINE, y[i] - y[i - 1]);
            int ticks = (int) Math.round((TICKS + A_STEP * steps.size()) * HEAVY[Mth.clamp(heavy, 0, 3)]);
            Vec3[] at = new Vec3[ticks + 1];
            for (int t = 0, i = 0; t <= ticks; t++) {
                double k = Math.pow(t / (double) ticks, 1.25), want = far[n] * k * k * (heavy > 1 ? 1 : 3 - 2 * k);
                while (i < n - 1 && far[i + 1] < want) i++;
                double f = Mth.clamp((want - far[i]) / (far[i + 1] - far[i]), 0, 1), s = (i + f) * FINE;
                at[t] = new Vec3(head.x + way.x * s, Mth.lerp(f, y[i], y[i + 1]), head.z + way.z * s);
            }
            at[0] = head;
            at[ticks] = end;
            // From tick to tick she goes straight, which cuts the corners of the line a little, so it's lifted there.
            for (int tries = 0; tries < 8; tries++) {
                boolean clear = true;
                for (int i = 1; i <= ticks; i++) {
                    if (Hops.between(level, at[i - 1], at[i], null) == null) continue;
                    clear = false;
                    if (i > 1) at[i - 1] = at[i - 1].add(0, 0.02, 0);
                    if (i < ticks) at[i] = at[i].add(0, 0.02, 0);
                }
                if (clear) return new Hops.Arc(at);
            }
            return null;
        }

        /** The highest thing under her there. */
        private static double under(Level level, Vec3 at, double low, double high) {
            double r = Hops.WIDE / 2 - 0.002, top = low;
            AABB below = new AABB(at.x - r, low, at.z - r, at.x + r, high, at.z + r);
            for (BlockPos p : BlockPos.betweenClosed(Mth.floor(below.minX), Mth.floor(low), Mth.floor(below.minZ), Mth.floor(below.maxX), Mth.floor(high), Mth.floor(below.maxZ)))
                for (AABB part : level.getBlockState(p).getCollisionShape(level, p).toAabbs()) {
                    AABB there = part.move(p);
                    if (there.intersects(below) && there.maxY < high + 0.01) top = Math.max(top, there.maxY);
                }
            return top;
        }

        /** Pulls the line tight over the steps, as far as where it lands. */
        private static void taut(double[] y, int to) {
            for (int i = 0; i < to; ) {
                int next = i + 1;
                for (int j = i + 2; j <= to; j++) if ((y[j] - y[i]) / (j - i) >= (y[next] - y[i]) / (next - i)) next = j;
                for (int j = i + 1; j < next; j++) y[j] = Mth.lerp((j - i) / (double) (next - i), y[i], y[next]);
                i = next;
            }
        }
    }

    /**
     * One block alone.
     * @param top where to stand on it
     * @param beside the ground on each side that has any
     */
    public record Perch(Vec3 top, List<Vec3> beside) {
        /** Where whoever's butted from this side comes down, or null if there's nowhere. */
        Hops.@Nullable Arc off(Level level, Vec3 from) {
            return off(level, from, 2);
        }

        /** most: how many blocks off, at best. */
        Hops.@Nullable Arc off(Level level, Vec3 from, int most) {
            Vec3 way = top.subtract(from).multiply(1, 0, 1).normalize();
            Hops.Tops tops = new Hops.Tops(level, Mth.floor(top.y) - 5, Mth.floor(top.y));
            for (int far = most; far >= 1; far--) {
                Vec3 to = top.add(way.scale(far));
                for (Vec3 at : tops.in(Mth.floor(to.x), Mth.floor(to.z))) {
                    // Room to lie down in.
                    if (at.y > top.y || Hops.inTheWay(level, Hops.box(at).inflate(Math.abs(way.x) * 0.3, 0, Math.abs(way.z) * 0.3), null) != null) continue;
                    Hops.Arc arc = Hops.hop(level, top, at);
                    if (arc != null) return arc;
                }
            }
            return null;
        }
    }

    public static Playthings round(Level level, Vec3 home) {
        Hops.Tops tops = new Hops.Tops(level, Mth.floor(home.y) - BELOW, Mth.floor(home.y) + ABOVE);
        List<Slide> slides = new ArrayList<>();
        List<Perch> perches = new ArrayList<>();
        int x0 = Mth.floor(home.x), z0 = Mth.floor(home.z);
        for (int x = x0 - REACH; x <= x0 + REACH; x++) for (int z = z0 - REACH; z <= z0 + REACH; z++) for (Vec3 at : tops.in(x, z)) {
            for (Direction up : Direction.Plane.HORIZONTAL) {
                Slide s = slide(level, tops, at, up);
                if (s != null) slides.add(s);
            }
            Perch p = perch(level, tops, at);
            if (p != null) perches.add(p);
        }
        return new Playthings(slides, perches);
    }

    private static BlockPos under(Vec3 at) {
        return BlockPos.containing(at.x, at.y - 0.01, at.z);
    }

    /** A block that's for something else: whatever opens, or keeps something in it, or is there to be tuned. Nobody plays on those. */
    static boolean used(Level level, BlockPos p, BlockState s) {
        return s.hasBlockEntity() || s.getMenuProvider(level, p) != null || s.is(net.minecraft.world.level.block.Blocks.NOTE_BLOCK);
    }

    private static boolean built(Level level, Vec3 at) {
        BlockPos p = under(at);
        BlockState s = level.getBlockState(p);
        return !used(level, p, s) && !s.is(BlockTags.DIRT) && !s.is(BlockTags.SUBSTRATE_OVERWORLD) && !s.is(BlockTags.SAND) && !s.is(BlockTags.SNOW) && !s.is(BlockTags.LEAVES);
    }

    /** The place in the next column along that's this much higher, and in line. */
    private static @Nullable Vec3 next(Hops.Tops tops, Vec3 from, Direction way, double... higher) {
        BlockPos p = under(from);
        for (Vec3 at : tops.in(p.getX() + way.getStepX(), p.getZ() + way.getStepZ())) {
            double off = way.getAxis() == Direction.Axis.X ? at.z - p.getZ() - 0.5 : at.x - p.getX() - 0.5;
            if (Math.abs(off) > 0.01) continue;
            for (double h : higher) if (Math.abs(at.y - from.y - h) < 0.01) return at;
        }
        return null;
    }

    private static @Nullable Slide slide(Level level, Hops.Tops tops, Vec3 base, Direction up) {
        BlockPos p = under(base);
        if (Math.abs(base.x - p.getX() - 0.5) > 0.01 || Math.abs(base.z - p.getZ() - 0.5) > 0.01) return null;
        Direction down = up.getOpposite();
        if (next(tops, base, down, -0.5, -1) != null) return null; // it goes on down, so this isn't the ground
        List<Vec3> steps = new ArrayList<>();
        for (Vec3 at = base; steps.size() <= LONGEST; ) {
            // The top of a stair before the half below it.
            Vec3 n = next(tops, at, up, 1);
            if (n == null) n = next(tops, at, up, 0.5);
            if (n == null || !built(level, n)) break;
            BlockPos c = under(n);
            if (Hops.inTheWay(level, new AABB(c.getX() + 0.01, n.y + 0.01, c.getZ() + 0.01, c.getX() + 0.99, n.y + 2, c.getZ() + 0.99), null) != null) break;
            steps.add(n);
            at = n;
        }
        if (steps.size() < FEWEST || steps.size() > LONGEST) return null;
        Vec3 foot = next(tops, base, down, 0);
        Vec3 rest = foot == null ? null : next(tops, foot, down, 0);
        if (foot == null) foot = base;
        Slide s = new Slide(down, base, List.copyOf(steps), foot, rest == null ? foot : rest);
        if (s.path(level, true) == null) s = new Slide(down, base, s.steps, foot, foot);
        return s.path(level, false) == null ? null : s;
    }

    private static @Nullable Perch perch(Level level, Hops.Tops tops, Vec3 top) {
        BlockPos p = under(top);
        if (Math.abs(top.x - p.getX() - 0.5) > 0.01 || Math.abs(top.z - p.getZ() - 0.5) > 0.01 || top.y - p.getY() < 0.6 || !built(level, top)) return null;
        List<Vec3> beside = new ArrayList<>();
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos q = p.relative(d);
            if (!level.getBlockState(q).getCollisionShape(level, q).isEmpty()) return null;
            for (Vec3 at : tops.in(q.getX(), q.getZ())) if (Math.abs(at.y - p.getY()) < 0.01) beside.add(at);
        }
        return beside.isEmpty() ? null : new Perch(top, List.copyOf(beside));
    }
}
