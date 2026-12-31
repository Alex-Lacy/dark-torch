package darktorch.client.abyss;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Eden;
import darktorch.abyss.kin.TreeSerpent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Lays the tree serpent's lengths along the way it goes. It winds up round its tree and down again, and now and then it comes down to the
 * ground, goes round the clearing in long bends and climbs back. Every length goes just where its head went, as a snake's do. It never leaves
 * its track, so the whole of it is worked out once: a long loop, up the tree and out over the ground.
 */
final class SerpentCoils implements Actors.Tweak<TreeSerpent> {
    private static final int COILS = 26;
    /** How far apart its lengths are, and how far apart the marks along its way, in blocks. */
    private static final float APART = 0.25f, STEP = 0.1f;
    /** How fast it goes, in blocks a tick: round the tree, and over the ground. */
    private static final double CLIMBS = 0.018, CRAWLS = 0.045;

    /** The way it goes, marked out evenly, how much of it is on the tree, and where it's got to. */
    static final class Way {
        Vec3[] marks = {};
        double tree, at, was, speed;
        int rests, made = -1000, ticked;

        Vec3 mark(double along) {
            double k = Mth.positiveModulo(along / STEP, marks.length);
            int i = (int) k;
            return marks[i % marks.length].lerp(marks[(i + 1) % marks.length], k - i);
        }

        double length() {
            return marks.length * STEP;
        }

        /** 1 on the ground and 0 up the tree. */
        boolean ground(double along) {
            return Mth.positiveModulo(along, length()) > tree;
        }
    }

    private final java.util.Map<TreeSerpent, Way> ways = new java.util.WeakHashMap<>();

    // ---- The way ----

    private static Way way(TreeSerpent e) {
        boolean winds = e.winds();
        long seed = e.blockPosition().asLong() * 31;
        List<Vec3> by = new ArrayList<>();
        double tree = 0;
        if (winds) {
            // Up close to the bark and down a little off it, so it never goes through itself.
            int n = 220;
            for (int i = 0; i <= n; i++) {
                double k = i / (double) n, turn = k * Mth.TWO_PI * 5, up = Math.sin(Math.PI * k), out = 0.74 + 0.28 * Mth.smoothstep((float) Mth.clamp((k - 0.42) / 0.16, 0, 1));
                double c = Math.cos(turn), s = Math.sin(turn);
                // Rounder than the trunk and squarer than a ring.
                out /= Math.pow(Math.pow(c, 4) + Math.pow(s, 4), 0.25);
                by.add(new Vec3(c * out, 0.14 + 3.6 * Math.pow(up, 1.3), s * out));
            }
        }
        List<Vec3> marks = new ArrayList<>(even(by, false));
        tree = marks.size() * STEP;
        // Out over the ground and round. It leaves the tree and comes back to it the way it was already going.
        int m = 14;
        List<Vec3> round = new ArrayList<>();
        if (winds) round.add(new Vec3(1.0, 0, 0.8));
        for (int i = winds ? 1 : 0; i < (winds ? m : m + 1); i++) {
            double k = i / (double) m, a = Mth.TWO_PI * k + (winds ? 0.6 : 0), wide = winds ? 1.5 + 2.4 * Math.sin(Math.PI * k) : 1.9;
            wide += (roll(seed, i % m) - 0.5) * 1.1;
            round.add(new Vec3(Math.cos(a) * wide, 0, Math.sin(a) * wide));
        }
        if (winds) round.add(new Vec3(0.95, 0, -0.75));
        List<Vec3> flat = even(round(e.level(), e.position(), smooth(round, winds ? marks.getLast() : null, winds ? marks.getFirst() : null)), false);
        double far = flat.size() * STEP;
        // A snake pushes itself along sideways: its bends stay where they are on the ground while it runs through them.
        List<Vec3> bends = new ArrayList<>();
        int waves = Math.max(3, (int) Math.round(far / 2.1));
        for (int i = 0; i < flat.size(); i++) {
            double k = i / (double) flat.size();
            Vec3 to = flat.get(Math.min(flat.size() - 1, i + 1)).subtract(flat.get(Math.max(0, i - 1)));
            double l = Math.max(1e-6, Math.hypot(to.x, to.z)), ends = winds ? Mth.clamp(Math.min(k, 1 - k) * far / 1.6, 0, 1) : 1;
            double side = 0.3 * ends * Math.sin(Mth.TWO_PI * waves * k);
            // Where it goes close by a root it goes straighter.
            Vec3 p = flat.get(i);
            for (int tries = 0; tries < 4 && wood(e.level(), e.position(), p.x - to.z / l * side, p.z + to.x / l * side, 0.24); tries++) side *= tries < 3 ? 0.5 : 0;
            bends.add(p.add(-to.z / l * side, 0, to.x / l * side));
        }
        for (int n = 0; n < 4; n++) for (int i = 1; i + 1 < bends.size(); i++) bends.set(i, bends.get(i).lerp(bends.get(i - 1).add(bends.get(i + 1)).scale(0.5), 0.6));
        // It lies on whatever is there, and eases over the edges.
        List<Vec3> lies = new ArrayList<>();
        double[] under = new double[bends.size()], high = new double[bends.size()];
        for (int i = 0; i < high.length; i++) under[i] = floor(e.level(), e.position(), bends.get(i));
        // It's up before it comes to an edge, and down only once it's past one.
        for (int i = 0; i < high.length; i++) {
            high[i] = under[i];
            for (int d = -2; d <= 2; d++) if (i + d >= 0 && i + d < high.length) high[i] = Math.max(high[i], under[i + d]);
        }
        for (int i = 0; i < high.length; i++) {
            double sum = 0, much = 0;
            for (int d = -5; d <= 5; d++) {
                int j = winds ? Mth.clamp(i + d, 0, high.length - 1) : Math.floorMod(i + d, high.length);
                double w = 6 - Math.abs(d);
                sum += high[j] * w;
                much += w;
            }
            double y = Math.max(sum / much, high[i]) + 0.14;
            Vec3 p = bends.get(i);
            // Onto the tree and off it without a jump.
            if (winds) y = Mth.lerp(Mth.clamp(Math.min(i, high.length - 1 - i) * STEP / 0.8, 0, 1), 0.14, y);
            lies.add(new Vec3(p.x, Math.max(y, high[i] + 0.14), p.z));
        }
        marks.addAll(lies);
        Way w = new Way();
        List<Vec3> all = even(marks, true);
        w.marks = all.toArray(new Vec3[0]);
        w.tree = winds ? tree : 0;
        return w;
    }

    // ---- Round the roots ----

    /** How large the squares are that it looks for its way over, how many there are each way from its foot, and how near it goes to a root. */
    private static final double SQUARE = 0.25, CLEAR = 0.34;
    private static final int REACH = 26, ACROSS = REACH * 2 + 1;

    /** Whether a root, or anything else it can't go over, stands within so much of there. What it winds round itself is at 0, 0. */
    private static boolean wood(Level level, Vec3 from, double x, double z, double near) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int foot = Mth.floor(from.y + 0.01);
        for (int bx = Mth.floor(from.x + x - near); bx <= Mth.floor(from.x + x + near); bx++) for (int bz = Mth.floor(from.z + z - near); bz <= Mth.floor(from.z + z + near); bz++) for (int y = 0; y <= 3; y++) {
            var s = level.getBlockState(at.set(bx, foot + y, bz));
            // It goes up over the mound, but not over a root, and not up anything as high as itself.
            if (!earth(s) ? whole(s) : y >= 2) return true;
        }
        return false;
    }

    /** Ground, of the sort Da'at has or any other. Nothing on Da'at is opaque to the game, there or not, so it has to be asked for by name. */
    private static boolean earth(BlockState s) {
        return s.isSolidRender() || s.is(AbyssBlocks.DOUBT_EARTH) || s.is(AbyssBlocks.SURE_EARTH) || s.is(AbyssBlocks.DOUBT_STONE) || s.is(AbyssBlocks.SURE_STONE);
    }

    /** Roots, trunks and hedges. */
    private static boolean whole(BlockState s) {
        return s.getBlock() instanceof Eden.Wood || WHOLE.stream().anyMatch(b -> b.get() == s.getBlock());
    }

    private static final List<net.neoforged.neoforge.registries.DeferredBlock<?>> WHOLE = List.of(AbyssBlocks.DOUBT_BARK, AbyssBlocks.DOUBT_DARK_BARK, AbyssBlocks.DOUBT_CROWN, AbyssBlocks.DOUBT_GLOW, AbyssBlocks.DOUBT_LOG,
            AbyssBlocks.DOUBT_LEAVES, AbyssBlocks.DOUBT_PLANKS, AbyssBlocks.DOUBT_BRICKS, AbyssBlocks.SURE_LOG, AbyssBlocks.SURE_LEAVES);

    /** The same way over the ground, but going round whatever it can't go over. */
    private static List<Vec3> round(Level level, Vec3 from, List<Vec3> by) {
        boolean clear = true;
        for (Vec3 p : by) clear &= !wood(level, from, p.x, p.z, CLEAR);
        if (clear) return by;
        boolean[] wood = new boolean[ACROSS * ACROSS];
        for (int i = 0; i < wood.length; i++) wood[i] = wood(level, from, (i % ACROSS - REACH) * SQUARE, (i / ACROSS - REACH) * SQUARE, CLEAR);
        // The places on its old way that are free are kept to, and it finds its own way from each to the next.
        List<Vec3> on = new ArrayList<>(List.of(by.getFirst()));
        for (int i = 1; i < by.size() - 1; i++) if (i % 12 == 0 && !wood[square(by.get(i))]) on.add(by.get(i));
        on.add(by.getLast());
        List<Vec3> out = new ArrayList<>();
        for (int i = 0; i + 1 < on.size(); i++) {
            List<Vec3> leg = find(wood, square(on.get(i)), square(on.get(i + 1)));
            out.add(on.get(i));
            if (leg.size() > 2) out.addAll(leg.subList(1, leg.size() - 1));
        }
        out.add(by.getLast());
        // No sharp corners, as long as rounding them off doesn't take it back into the wood.
        out = even(out, false);
        out.add(by.getLast());
        for (int n = 0; n < 24; n++) for (int i = 1; i + 1 < out.size(); i++) {
            Vec3 mid = out.get(i).lerp(out.get(i - 1).add(out.get(i + 1)).scale(0.5), 0.7);
            if (!wood(level, from, mid.x, mid.z, 0.28)) out.set(i, mid);
        }
        return out;
    }

    private static int square(Vec3 p) {
        return (Mth.clamp((int) Math.round(p.z / SQUARE), -REACH, REACH) + REACH) * ACROSS + Mth.clamp((int) Math.round(p.x / SQUARE), -REACH, REACH) + REACH;
    }

    /** The shortest way from one square to another. Through wood only if there's no other. */
    private static List<Vec3> find(boolean[] wood, int a, int b) {
        float[] far = new float[wood.length];
        int[] back = new int[wood.length];
        java.util.Arrays.fill(far, Float.MAX_VALUE);
        far[a] = 0;
        back[a] = -1;
        var next = new java.util.PriorityQueue<float[]>((p, q) -> Float.compare(p[1], q[1]));
        next.add(new float[] {a, 0});
        while (!next.isEmpty()) {
            float[] n = next.poll();
            int i = (int) n[0], x = i % ACROSS, z = i / ACROSS;
            if (i == b) break;
            if (n[1] > far[i]) continue;
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0 || x + dx < 0 || x + dx >= ACROSS || z + dz < 0 || z + dz >= ACROSS) continue;
                int j = (z + dz) * ACROSS + x + dx;
                float to = far[i] + (dx != 0 && dz != 0 ? 1.4142f : 1) * (wood[j] ? 200 : 1);
                if (to >= far[j]) continue;
                far[j] = to;
                back[j] = i;
                next.add(new float[] {j, to});
            }
        }
        List<Vec3> way = new ArrayList<>();
        for (int i = b; i >= 0; i = back[i]) way.add(new Vec3((i % ACROSS - REACH) * SQUARE, 0, (i / ACROSS - REACH) * SQUARE));
        return way.reversed();
    }

    /** How high the ground is there, over its feet: what can be seen, real or not, up to a block and a half above and three below. */
    private static double floor(Level level, Vec3 from, Vec3 p) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int foot = Mth.floor(from.y + 0.01);
        for (int y = 1; y >= -4; y--) {
            at.set(from.x + p.x, foot + y, from.z + p.z);
            var s = level.getBlockState(at);
            if (!earth(s) && !whole(s)) continue;
            return foot + y + 1 - from.y;
        }
        return 0;
    }

    private static double roll(long seed, int n) {
        return new java.util.SplittableRandom(seed + n * 7919L).nextDouble();
    }

    /** A bending line through some places, going on from the end of what came before and into the start of what's next. */
    private static List<Vec3> smooth(List<Vec3> by, Vec3 before, Vec3 after) {
        List<Vec3> p = new ArrayList<>(by);
        if (before != null) p.add(0, new Vec3(before.x, 0, before.z));
        if (after != null) p.add(new Vec3(after.x, 0, after.z));
        List<Vec3> out = new ArrayList<>();
        int n = p.size();
        boolean closed = before == null;
        for (int i = 0; i < n - 1; i++) {
            Vec3 a = i > 0 ? p.get(i - 1) : closed ? p.get(n - 2) : p.get(0), b = p.get(i), c = p.get(i + 1), d = i + 2 < n ? p.get(i + 2) : closed ? p.get(1) : c;
            for (int k = 0; k < 16; k++) {
                float t = k / 16f;
                out.add(new Vec3(Mth.catmullrom(t, (float) a.x, (float) b.x, (float) c.x, (float) d.x), 0, Mth.catmullrom(t, (float) a.z, (float) b.z, (float) c.z, (float) d.z)));
            }
        }
        out.add(p.getLast());
        return out;
    }

    /** The same line with its marks all as far apart. */
    private static List<Vec3> even(List<Vec3> by, boolean closed) {
        List<Vec3> out = new ArrayList<>();
        if (by.isEmpty()) return out;
        double over = 0;
        for (int i = 0; i < by.size() - (closed ? 0 : 1); i++) {
            Vec3 a = by.get(i), b = by.get((i + 1) % by.size());
            double l = a.distanceTo(b);
            for (; over < l; over += STEP) out.add(a.lerp(b, over / l));
            over -= l;
        }
        return out;
    }

    // ---- Going ----

    /** A tick of it: it starts and stops slowly, rests a good while on the tree and a little on the ground, and holds still for somebody near. */
    private static void goes(TreeSerpent e, Way w) {
        w.was = w.at;
        boolean down = w.ground(w.at), lies = w.rests > 0;
        if (lies) w.rests--;
        else {
            int turn = new java.util.SplittableRandom(e.getId() * 31L + e.tickCount).nextInt(down ? 260 : 420);
            if (turn == 0) w.rests = down ? 50 + e.tickCount % 40 : 160 + e.tickCount % 160;
        }
        double to = lies ? 0 : (down ? CRAWLS : CLIMBS) * (1 - 0.75 * e.minds);
        w.speed += Mth.clamp(to - w.speed, -0.002, 0.001);
        w.at += Math.max(0, w.speed);
    }

    @Override
    public Consumer<ModelPart> of(TreeSerpent e, float partial) {
        Way w = ways.computeIfAbsent(e, x -> new Way());
        if (e.tickCount - w.made > 200 || w.marks.length == 0) {
            Way next = way(e);
            boolean first = w.marks.length == 0;
            if (first) w.at = w.was = e.getId() * 3.7 % Math.max(1, next.tree);
            w.marks = next.marks;
            w.tree = next.tree;
            w.made = e.tickCount;
            if (first) w.ticked = e.tickCount;
        }
        for (int n = 0; w.ticked < e.tickCount && n < 20; n++, w.ticked++) goes(e, w);
        w.ticked = e.tickCount;
        double head = Mth.lerp(partial, w.was, w.at);
        float minds = Mth.smoothstep(Mth.lerp(partial, e.minded, e.minds));
        var near = minds > 0.01f ? e.level().getNearestPlayer(e, 14) : null;
        Vec3 look = near == null ? null : near.getEyePosition(partial).subtract(e.getPosition(partial));
        // On the ground it only lifts its head to look; on the tree it leans out.
        double out = w.ground(head) ? 0.25 : 0.75, up = w.ground(head) ? 0.55 : 0.2;
        Vec3[] at = new Vec3[COILS + 2];
        for (int i = 0; i < at.length; i++) {
            // The head is the first of them, and the last is only for the tail to point from.
            Vec3 p = w.mark(head - (i - 1) * APART);
            if (look != null && i < 7) {
                float s = Mth.square((7 - i) / 7f) * minds;
                p = p.add(new Vec3(p.x, 0, p.z).normalize().scale(0.3 * s * out)).add(look.subtract(p).multiply(1, w.ground(head) ? 0 : 1, 1).normalize().scale(out * s)).add(0, up * s, 0);
            }
            at[i] = p;
        }
        Vec3 face = look == null ? Vec3.ZERO : look.subtract(at[0]).normalize().scale(minds * 2);
        return root -> {
            for (int i = 0; i < COILS; i++) lay(root.getChild("coil_" + i), at[i + 1], at[i].subtract(at[i + 2 < at.length ? i + 2 : i + 1]));
            lay(root.getChild("head"), at[0], at[0].subtract(at[1]).normalize().add(face));
        };
    }

    /** The model hangs upside down and faces the other way. */
    private static void lay(ModelPart part, Vec3 at, Vec3 to) {
        part.setPos((float) at.x * 16, 24 - (float) at.y * 16, (float) -at.z * 16);
        Vec3 d = new Vec3(to.x, -to.y, -to.z).normalize();
        part.xScale = part.yScale = 1.35f;
        part.setRotation((float) Math.asin(Mth.clamp(d.y, -1, 1)), (float) Math.atan2(-d.x, -d.z), 0);
    }
}
