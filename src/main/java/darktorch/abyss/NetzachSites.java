package darktorch.abyss;

import static darktorch.abyss.AbyssSites.block;

import darktorch.abyss.AbyssGenerator.Builder;
import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.AbyssSites.Site;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** What was built in Netzach's gardens, and what has become of it. */
final class NetzachSites {
    private NetzachSites() {}

    private static final Direction N = Direction.NORTH, S = Direction.SOUTH, E = Direction.EAST, W = Direction.WEST;
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    /** What a camp here is. One in six is the Queen's. */
    enum Camp { BOWER, LODGE, GROTTO, MOUTH }

    static Camp camp(Island i) {
        double k = AbyssMap.unit(i.hash(), 99);
        return k < 1 / 6.0 ? Camp.BOWER : k < 0.45 ? Camp.LODGE : k < 0.72 ? Camp.GROTTO : Camp.MOUTH;
    }

    static boolean giant(Island i) {
        return AbyssMap.unit(i.hash(), 98) < 0.4;
    }

    static void build(Site s) {
        grounds(s);
        switch (s.i.kind()) {
            case HEDGES -> hedges(s);
            case FOUNTAIN -> fountain(s);
            case GLASSHOUSE -> glasshouse(s);
            case MONSTER -> {
                if (giant(s.i)) giant(s);
                else mouth(s, false);
            }
            case FALLEN -> fallen(s);
            case ROOST -> tree(s, 0, 0, 0, 17 + (int) (s.roll(0, 0, 40) * 6), 2.3, true);
            case TOWER -> tower(s);
            case SERPENT -> shrine(s);
            case MIRE -> mire(s);
            case ROOTFALL -> rootfall(s);
            case GARDEN -> garden(s);
            case CAMP -> {
                switch (camp(s.i)) {
                    case BOWER -> bower(s);
                    case LODGE -> lodge(s);
                    case GROTTO -> grotto(s);
                    case MOUTH -> mouth(s, true);
                }
            }
            default -> {}
        }
    }

    // ---- Stuff ----

    private static BlockState brick(Site s, int a, int c, int n) {
        double k = s.roll(a * 31 + n, c, 41);
        return k < 0.12 ? block("travertine") : block("travertine_bricks");
    }

    private static BlockState leaf(Block of) {
        return of.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
    }

    private static BlockState copper(Block of) {
        return of.defaultBlockState();
    }

    /** Copper as green as it gets. This floor is the only one that has it. */
    private static final BlockState VERDIGRIS = copper(Blocks.CUT_COPPER.waxed().oxidized()), PLATE = copper(Blocks.COPPER_BLOCK.waxed().oxidized()), GRATE = copper(Blocks.COPPER_GRATE.waxed().oxidized()), BARS = copper(Blocks.COPPER_BARS.waxed().oxidized());

    private static BlockState half(String id, boolean top) {
        return block(id).setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
    }

    /** The ground at a place on an island, counted from the middle's, or -99 where there's none. */
    private static int ground(Site s, int dx, int dz) {
        int[] c = AbyssMap.column(s.i, s.wx(dx, dz) + 0.5, s.wz(dx, dz) + 0.5);
        return c == null ? -99 : c[0] - s.y;
    }

    private static void vine(Site s, int dx, int dy, int dz, int length) {
        for (int k = 0; k < length; k++) {
            if (!s.b.get(s.wx(dx, dz), s.y + dy - k, s.wz(dx, dz)).isAir()) return;
            s.set(dx, dy - k, dz, block("dead_vine"));
        }
    }

    /** A round beam from one place to another, in the island's own coordinates. */
    private static void limb(Site s, double x0, double y0, double z0, double x1, double y1, double z1, double r0, double r1, BlockState log) {
        double ax = x1 - x0, ay = y1 - y0, az = z1 - z0, len = Math.sqrt(ax * ax + ay * ay + az * az);
        Direction.Axis axis = Math.abs(ay) >= Math.max(Math.abs(ax), Math.abs(az)) ? Direction.Axis.Y : Math.abs(ax) >= Math.abs(az) ? s.face(E).getAxis() : s.face(S).getAxis();
        BlockState wood = log.hasProperty(RotatedPillarBlock.AXIS) ? log.setValue(RotatedPillarBlock.AXIS, axis) : log;
        int n = Math.max(1, (int) Math.ceil(len * 1.6));
        for (int k = 0; k <= n; k++) {
            double t = k / (double) n, x = x0 + ax * t, y = y0 + ay * t, z = z0 + az * t, r = r0 + (r1 - r0) * t;
            int out = (int) Math.ceil(r);
            for (int dx = -out; dx <= out; dx++) for (int dy = -out; dy <= out; dy++) for (int dz = -out; dz <= out; dz++)
                if (r < 0.8 ? dx == 0 && dy == 0 && dz == 0 : dx * dx + dy * dy + dz * dz <= r * r) s.set((int) Math.round(x) + dx, (int) Math.round(y) + dy, (int) Math.round(z) + dz, wood);
        }
    }

    /** A dead tree standing on the ground at a place. */
    static void tree(Site s, int dx, int dz, int up, int high, double girth, boolean great) {
        BlockState log = block("laurelwood_log");
        Random r = new Random(s.i.hash() ^ dx * 7919L ^ dz * 104729L);
        double x = dx, y = up, z = dz, a = r.nextDouble() * 6.28;
        for (int side = 0; side < (great ? 6 : 3); side++) {
            double b = a + side * 6.28 / (great ? 6 : 3);
            limb(s, dx, up + girth * 1.6, dz, dx + Math.cos(b) * girth * 2.4, up - 1, dz + Math.sin(b) * girth * 2.4, Math.max(0.5, girth * 0.7), 0.4, log);
        }
        int parts = great ? 5 : 3;
        List<int[]> tips = new ArrayList<>();
        for (int k = 0; k < parts; k++) {
            double t0 = girth * (1 - k / (parts + 1.0)), t1 = girth * (1 - (k + 1) / (parts + 1.0)), nx = x + (r.nextDouble() - 0.5) * high * 0.22, nz = z + (r.nextDouble() - 0.5) * high * 0.22, ny = y + high / (double) parts;
            limb(s, x, y, z, nx, ny, nz, t0, t1, log);
            x = nx;
            y = ny;
            z = nz;
            if (k == 0) continue;
            for (int m = 0; m < (great ? 3 : 2); m++) {
                a += 2.1 + r.nextDouble();
                double len = high * (0.32 + r.nextDouble() * 0.25) * (1 - k * 0.1), rise = 0.15 + r.nextDouble() * 0.5, mx = x + Math.cos(a) * len * 0.6, mz = z + Math.sin(a) * len * 0.6, my = y + len * 0.6 * rise;
                limb(s, x, y, z, mx, my, mz, t1 * 0.7, 0.5, log);
                double b = a + (r.nextDouble() - 0.5) * 1.4, ex = mx + Math.cos(b) * len * 0.5, ez = mz + Math.sin(b) * len * 0.5, ey = my + len * (r.nextDouble() * 0.5 - 0.1);
                limb(s, mx, my, mz, ex, ey, ez, 0.5, 0.4, log);
                tips.add(new int[] {(int) Math.round(mx), (int) Math.round(my), (int) Math.round(mz)});
                tips.add(new int[] {(int) Math.round(ex), (int) Math.round(ey), (int) Math.round(ez)});
            }
        }
        if (!great || s.i.kind() != AbyssMap.Kind.ROOST) for (int[] t : tips) if (r.nextDouble() < 0.6) vine(s, t[0], t[1] - 1, t[2], 2 + r.nextInt(high / 2 + 2));
    }

    // ---- Gardens ----

    /** The ordinary ground: what's left of a parterre, a bench, a figure nobody can put a name to, and dead trees. */
    private static void garden(Site s) {
        double k = AbyssMap.unit(s.i.hash(), 97), r = s.i.r();
        if (k < 0.45 && r > 17) {
            // Box hedges in a pattern, cut low.
            int reach = 13;
            boolean diamond = k < 0.2;
            for (int x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++) {
                int d = diamond ? Math.abs(x) + Math.abs(z) : Math.max(Math.abs(x), Math.abs(z));
                if (d > reach || d < 3 || d % 4 != 0 && !(diamond && d > 5 && x == z) || x == 0 || z == 0 || s.roll(x, z, 42) < 0.22) continue;
                int up = ground(s, x, z);
                if (up > -50) s.set(x, up + 1, z, block("bramble_hedge"));
            }
            int up = ground(s, 0, 0);
            if (up > -50) figure(s, 0, up, 0);
        }
        // Everything here is dead but one weed, and that won't lie still. Over a thousand gardens go by in twenty minutes, so it's in very few.
        if (s.roll(0, 5, 43) * 1300 < 1) {
            int x = 3, z = -4, up = ground(s, x, z);
            if (up > -50) {
                s.set(x, up, z, block("withered_soil"));
                s.set(x, up + 1, z, Blocks.AIR.defaultBlockState());
                RelicSites.lay(s.b, s.wx(x, z), s.y + up + 1, s.wz(x, z), RelicSites.SEED);
            }
        }
        int trees = r < 16 ? 1 : 2 + (int) (s.roll(0, 1, 43) * 3);
        for (int t = 0; t < trees; t++) {
            double a = (t + s.roll(t, 2, 43) * 0.6) / trees * Math.PI * 2, d = 9 + s.roll(t, 3, 43) * 8;
            int x = (int) Math.round(Math.cos(a) * d), z = (int) Math.round(Math.sin(a) * d), up = ground(s, x, z);
            if (up > -50) tree(s, x, z, up, 7 + (int) (s.roll(t, 4, 43) * 7), 1, false);
        }
        if (k > 0.8) {
            int x = 5, z = 3, up = ground(s, x, z);
            if (up > -50) for (int e = -1; e <= 1; e++) s.stairs(x + e, up + 1, z, "polished_travertine_stairs", N);
        }
    }

    /** How far apart the pieces of an island's grounds are, and how far off one can reach. */
    private static final int PLOT = 15, PLOT_REACH = 15;

    /** What the rest of the island has on it, out past whatever stands in the middle. The whole floor was one garden once. */
    private static void grounds(Site s) {
        double clear = switch (s.i.kind()) {
            case HEDGES, MIRE -> 30;
            case GARDEN -> 15;
            case GLASSHOUSE, FOUNTAIN, FALLEN, MONSTER -> 26;
            case ROOTFALL -> 99;
            default -> 19;
        }, r = s.i.r() * 0.86;
        int n = (int) (r / PLOT);
        for (int px = -n; px <= n; px++) for (int pz = -n; pz <= n; pz++) {
            int x = px * PLOT + (int) (s.roll(px, pz, 101) * 9) - 4, z = pz * PLOT + (int) (s.roll(px, pz, 102) * 9) - 4;
            double d = AbyssMap.hypot(x, z);
            if (d < clear || d > r) continue;
            long wx = s.wx(x, z), wz = s.wz(x, z);
            if (wx < s.b.vx - PLOT_REACH || wx > s.b.vx + 16 + PLOT_REACH || wz < s.b.vz - PLOT_REACH || wz > s.b.vz + 16 + PLOT_REACH) continue;
            int up = ground(s, x, z);
            if (up < -50) continue;
            double k = s.roll(px, pz, 103);
            if (k < 0.3) tree(s, x, z, up, 7 + (int) (s.roll(px, pz, 104) * 9), 1, false);
            else if (k < 0.52) walk(s, x, z, s.roll(px, pz, 105) < 0.5);
            else if (k < 0.6) figure(s, x, up, z);
            else if (k < 0.68) basin(s, x, up, z);
            else if (k < 0.76) pergola(s, x, up, z, s.roll(px, pz, 105) < 0.5);
            else if (k < 0.86) thicket(s, x, z);
        }
    }

    /** Two rows of hedge with a way between them, gone wild, and gaps where something has pushed through. */
    private static void walk(Site s, int x, int z, boolean along) {
        for (int k = -6; k <= 6; k++) for (int side = -2; side <= 2; side += 4) {
            int a = along ? x + k : x + side, b = along ? z + side : z + k, up = ground(s, a, b);
            double wild = AbyssMap.noise(s.i.hash() + 106, a / 3.0, b / 3.0);
            if (up > -50 && wild > 0.24) s.fill(a, up + 1, b, a, up + 1 + (int) (wild * 3.4), b, block("bramble_hedge"));
        }
    }

    /** A small dry fountain. */
    private static void basin(Site s, int x, int up, int z) {
        for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) {
            double d = AbyssMap.hypot(a, b);
            if (d > 3.3) continue;
            s.set(x + a, up, z + b, d > 2.4 ? block("travertine_bricks") : s.roll(x + a, z + b, 107) < 0.4 ? block("dry_moss") : block("polished_travertine"));
            s.set(x + a, up + 1, z + b, d > 2.4 && s.roll(x + a, z + b, 108) < 0.85 ? half("travertine_brick_slab", false) : AIR);
        }
        s.set(x, up + 1, z, block("polished_travertine"));
        s.set(x, up + 2, z, block("travertine_wall"));
        s.set(x, up + 3, z, VERDIGRIS);
    }

    /** Posts and what's left of the beams over them, with dead vine hanging where there were roses. */
    private static void pergola(Site s, int x, int up, int z, boolean along) {
        for (int k = -6; k <= 6; k += 3) for (int side = -2; side <= 2; side += 4) {
            int a = along ? x + k : x + side, b = along ? z + side : z + k, floor = ground(s, a, b);
            if (floor > -50 && floor <= up + 3) s.fill(a, floor + 1, b, a, up + 4, b, block("travertine_pillar"));
        }
        for (int k = -7; k <= 7; k++) for (int side = -2; side <= 2; side++) {
            int a = along ? x + k : x + side, b = along ? z + side : z + k;
            if (Math.abs(side) == 2 ? s.roll(a, b, 109) < 0.86 : k % 3 == 0 && s.roll(a, b, 109) < 0.7) s.set(a, up + 5, b, s.i.hash() % 2 == 0 ? VERDIGRIS : block("stripped_laurelwood_log").setValue(RotatedPillarBlock.AXIS, (Math.abs(side) == 2) == along ? s.face(E).getAxis() : s.face(S).getAxis()));
            else if (Math.abs(side) == 1 && s.roll(a, b, 110) < 0.35) vine(s, a, up + 5, b, 1 + (int) (s.roll(a, b, 111) * 4));
        }
    }

    /** Where a bed was, and the brambles have it now. */
    private static void thicket(Site s, int x, int z) {
        for (int a = -5; a <= 5; a++) for (int b = -5; b <= 5; b++) {
            double d = AbyssMap.hypot(a, b) / 5.2 + (AbyssMap.noise(s.i.hash() + 112, (x + a) / 2.5, (z + b) / 2.5) - 0.5) * 1.1;
            int up = ground(s, x + a, z + b);
            if (d < 0.8 && up > -50) s.fill(x + a, up + 1, z + b, x + a, up + 1 + (int) ((0.8 - d) * 3.2), z + b, block("bramble_hedge"));
        }
    }

    /** A statue worn down to a shape, some of it missing. */
    private static void figure(Site s, int x, int up, int z) {
        s.fill(x - 1, up, z - 1, x + 1, up + 1, z + 1, block("travertine_bricks"));
        for (int d = -1; d <= 1; d++) for (int e = -1; e <= 1; e++) s.set(x + d, up + 2, z + e, half("polished_travertine_slab", false));
        s.set(x, up + 2, z, block("chiseled_travertine"));
        int high = 1 + (int) (s.roll(x, z, 44) * 3.5);
        for (int k = 1; k <= high; k++) s.set(x, up + 2 + k, z, k < 3 ? block("polished_travertine") : block("travertine_wall"));
        if (high < 3) {
            // The rest of it is lying about.
            s.set(x + 3, ground(s, x + 3, z + 1) + 1, z + 1, half("polished_travertine_slab", false));
            s.set(x + 2, ground(s, x + 2, z + 3) + 1, z + 3, block("travertine_wall"));
        }
    }

    // ---- Hedge mazes ----

    private static final int CELLS = 11;

    /** Which walls of a maze are open: [cell x][cell z][0 east, 1 south]. Null cells are outside its round edge. */
    static boolean[][][] maze(Island i) {
        boolean[][][] open = new boolean[CELLS][CELLS][];
        for (int x = 0; x < CELLS; x++) for (int z = 0; z < CELLS; z++) if (AbyssMap.hypot(x - 5, z - 5) < 5.3) open[x][z] = new boolean[2];
        Random r = new Random(i.hash());
        boolean[][] seen = new boolean[CELLS][CELLS];
        // The middle nine cells are one room.
        for (int x = 4; x <= 6; x++) for (int z = 4; z <= 6; z++) {
            seen[x][z] = true;
            if (x < 6) open[x][z][0] = true;
            if (z < 6) open[x][z][1] = true;
        }
        List<int[]> way = new ArrayList<>();
        way.add(new int[] {5, 6});
        boolean left = false;
        while (!way.isEmpty()) {
            int[] at = way.getLast();
            List<int[]> next = new ArrayList<>();
            // The room has only one way out of it.
            if (!(at[0] == 5 && at[1] == 6 && left)) for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int x = at[0] + d[0], z = at[1] + d[1];
                if (x >= 0 && z >= 0 && x < CELLS && z < CELLS && open[x][z] != null && !seen[x][z]) next.add(new int[] {x, z});
            }
            if (next.isEmpty()) {
                way.removeLast();
                continue;
            }
            int[] to = next.get(r.nextInt(next.size()));
            left = true;
            seen[to[0]][to[1]] = true;
            if (to[0] != at[0]) open[Math.min(to[0], at[0])][at[1]][0] = true;
            else open[at[0]][Math.min(to[1], at[1])][1] = true;
            way.add(to);
        }
        // Time has made a few ways through that weren't in the plan.
        for (int k = 0; k < 7; k++) {
            int x = r.nextInt(CELLS - 1), z = r.nextInt(CELLS - 1);
            boolean[] c = open[x][z];
            if (c != null && !(x >= 3 && x <= 6 && z >= 3 && z <= 6)) if (k % 2 == 0 ? open[x + 1][z] != null : open[x][z + 1] != null) c[k % 2] = true;
        }
        return open;
    }

    private static void hedges(Site s) {
        boolean[][][] open = maze(s.i);
        for (int x = -23; x <= 23; x++) for (int z = -23; z <= 23; z++) {
            // Cells are three wide with a hedge between; cell n's middle is at 4 (n - 5).
            int cx = Math.floorDiv(x + 22, 4), cz = Math.floorDiv(z + 22, 4), mx = Math.floorMod(x + 22, 4), mz = Math.floorMod(z + 22, 4);
            boolean here = in(open, cx, cz), wall;
            if (mx != 0 && mz != 0) wall = false;
            else if (mx == 0 && mz == 0) wall = here || in(open, cx - 1, cz) || in(open, cx, cz - 1) || in(open, cx - 1, cz - 1);
            else if (mx == 0) wall = (here || in(open, cx - 1, cz)) && !(here && in(open, cx - 1, cz) && open[cx - 1][cz][0]);
            else wall = (here || in(open, cx, cz - 1)) && !(here && in(open, cx, cz - 1) && open[cx][cz - 1][1]);
            // Inside the room there are no posts left standing.
            if (Math.abs(x) < 6 && Math.abs(z) < 6) wall = false;
            // Two ways in.
            if (Math.abs(x) < 2 && Math.abs(z) > 20) wall = false;
            if (!wall) {
                if (here && s.roll(x, z, 45) < 0.05) s.set(x, 1, z, block("briar"));
                continue;
            }
            int high = 3 + (int) (AbyssMap.noise(s.i.hash() + 46, x / 3.0, z / 3.0) * 2.7);
            for (int k = 1; k <= high; k++) if (k < 3 || s.roll(x * 5 + k, z, 47) < 0.85) s.set(x, k, z, block("bramble_hedge"));
        }
        for (int side = -1; side <= 1; side += 2) {
            for (int e = -1; e <= 1; e += 2) {
                s.fill(e * 2, 1, side * 22, e * 2, 4, side * 22, block("travertine_bricks"));
                s.set(e * 2, 5, side * 22, block("travertine_wall"));
            }
            s.fill(-1, 4, side * 22, 1, 4, side * 22, VERDIGRIS);
        }
        // The middle: what somebody hid there.
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) if (AbyssMap.hypot(x, z) < 4.4) s.set(x, 0, z, s.roll(x, z, 48) < 0.25 ? block("dry_moss") : block("travertine_bricks"));
        s.fill(-1, 1, -1, 1, 1, 1, block("polished_travertine"));
        for (int k = 0; k < 4; k++) s.fill(k < 2 ? 3 : -3, 1, k % 2 == 0 ? 3 : -3, k < 2 ? 3 : -3, 2 + k, k % 2 == 0 ? 3 : -3, block("travertine_brick_wall"));
        s.chest(0, 2, 0, S, "netzach_maze");
    }

    private static boolean in(boolean[][][] open, int x, int z) {
        return x >= 0 && z >= 0 && x < CELLS && z < CELLS && open[x][z] != null;
    }

    // ---- Dry fountains ----

    private static void fountain(Site s) {
        BlockState smooth = block("polished_travertine"), bricks = block("travertine_bricks");
        // Two channels run off it, with an urn at each step.
        for (int side = -1; side <= 1; side += 2) for (int z = 8; z <= 15; z++) {
            for (int x = -2; x <= 2; x++) {
                boolean edge = Math.abs(x) == 2;
                s.set(x, -1, side * z, bricks);
                s.set(x, 0, side * z, edge ? bricks : s.roll(x, z * side, 49) < 0.3 ? half("travertine_brick_slab", false) : AIR);
                if (edge) s.set(x, 1, side * z, z % 4 == 0 ? smooth : half("polished_travertine_slab", false));
                if (edge && z % 4 == 0) s.set(x, 2, side * z, s.roll(x, z * side, 50) < 0.6 ? Blocks.DECORATED_POT.defaultBlockState() : AIR);
            }
        }
        for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
            double d = AbyssMap.hypot(x, z);
            if (d > 10.2) continue;
            if (d > 8.6) {
                s.set(x, 0, z, bricks);
                if (Math.abs(x) > 1 && s.roll(x, z, 51) > 0.08) s.set(x, 1, z, s.roll(x, z, 52) < 0.25 ? half("polished_travertine_slab", false) : smooth);
                else s.set(x, 1, z, AIR);
                continue;
            }
            s.set(x, -2, z, bricks);
            s.set(x, -1, z, (int) (d * 1.3) % 3 == 0 ? smooth : brick(s, x, z, 1));
            s.set(x, 0, z, s.roll(x, z, 53) < 0.1 ? Blocks.LEAF_LITTER.defaultBlockState() : AIR);
            for (int k = 1; k <= 3; k++) s.set(x, k, z, AIR);
            // Three bowls, one over another, each cracked through somewhere.
            int bowl = d < 1.3 ? 8 : d < 2.3 ? 6 : d < 4.3 ? 3 : -9;
            if (d < 1.3) s.fill(x, 0, z, x, 7, z, smooth);
            if (d < 2.3 && d > 1.3) s.fill(x, 0, z, x, 1, z, block("chiseled_travertine"));
            if (d < 4.3 && s.roll(x, z, 54) > 0.1) s.set(x, 3, z, d > 3.3 ? half("polished_travertine_slab", true) : half("polished_travertine_slab", false));
            if (d > 3.3 && d < 4.3 && s.roll(x, z, 55) > 0.2) s.set(x, 4, z, half("polished_travertine_slab", false));
            if (d < 2.3 && s.roll(x, z, 56) > 0.1) s.set(x, 6, z, half("polished_travertine_slab", true));
            if (bowl == 3 && d > 3.3 && s.roll(x, z, 57) < 0.4) vine(s, x, 2, z, 1 + (int) (s.roll(x, z, 58) * 3));
        }
        s.set(0, 8, 0, GRATE);
        s.set(0, 9, 0, block("travertine_wall"));
        for (Direction d : new Direction[] {N, S, E, W}) {
            // Bronze mouths that nothing comes out of.
            int x = d.getStepX(), z = d.getStepZ();
            s.set(x * 2, 5, z * 2, PLATE);
        }
    }

    // ---- Glasshouses ----

    private static void glasshouse(Site s) {
        Block[] green = {Blocks.AZALEA, Blocks.FLOWERING_AZALEA, Blocks.FERN, Blocks.CRIMSON_ROOTS, Blocks.WARPED_ROOTS, Blocks.WARPED_FUNGUS, Blocks.CRIMSON_FUNGUS, Blocks.TORCHFLOWER, Blocks.ALLIUM, Blocks.POPPY, Blocks.LILY_OF_THE_VALLEY};
        for (int x = -7; x <= 7; x++) for (int z = -13; z <= 13; z++) {
            int roof = roof(x);
            boolean side = Math.abs(x) == 7, end = Math.abs(z) == 13, rib = Math.floorMod(z, 4) == 1 || end, path = Math.abs(x) < 2;
            s.set(x, 0, z, side || end || path ? block("travertine_bricks") : Blocks.MOSS_BLOCK.defaultBlockState());
            for (int y = 1; y < roof; y++) s.set(x, y, z, AIR);
            double gone = AbyssMap.noise(s.i.hash() + 59, x / 3.0 + 40, z / 3.0);
            for (int y = 1; y <= roof; y++) {
                boolean shell = y == roof || y > roof(Math.min(7, Math.abs(x) + 1)) - (side ? roof : 0) || end;
                if (!shell) continue;
                if (end && path && y < 5) continue;
                boolean frame = rib && (!end || x % 3 == 0 || y == roof) || y == roof && x == 0 || y == 5 && end || side && y == 4;
                BlockState b = y == 1 && (side || end) ? block("travertine_bricks") : frame ? VERDIGRIS : gone + s.roll(x * 7 + y, z, 60) * 0.35 > 0.72 ? null : pane(s, x * 7 + y, z);
                if (b != null) s.set(x, y, z, b);
            }
            if (side || end || path) continue;
            double k = s.roll(x, z, 61);
            // It's still going, all of it, in there.
            if (k < 0.55) s.set(x, 1, z, green[(int) (s.roll(x, z, 62) * green.length)].defaultBlockState());
            else if (k < 0.6) s.set(x, 1, z, Blocks.PITCHER_PLANT.defaultBlockState());
            if (k < 0.6 && k >= 0.55) s.set(x, 2, z, Blocks.PITCHER_PLANT.defaultBlockState().setValue(net.minecraft.world.level.block.DoublePlantBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
        }
        for (int z = -11; z <= 11; z += 4) {
            if (s.roll(0, z, 63) < 0.6) s.set(0, roof(0) - 1, z, Blocks.SPORE_BLOSSOM.defaultBlockState());
            for (int side = -1; side <= 1; side += 2) if (s.roll(side, z, 64) < 0.5) vine(s, side * 5, roof(5) - 1, z, 2 + (int) (s.roll(side, z, 65) * 3));
        }
        // A potting bench at the far end, and what was being kept.
        s.fill(-3, 1, -11, 3, 1, -11, half("laurelwood_slab", true));
        s.set(-3, 1, -10, Blocks.COMPOSTER.defaultBlockState());
        s.set(3, 1, -10, Blocks.WATER_CAULDRON.defaultBlockState().setValue(net.minecraft.world.level.block.LayeredCauldronBlock.LEVEL, 3));
        s.set(-2, 2, -11, Blocks.POTTED_AZALEA.defaultBlockState());
        s.table(1, 2, -11, Tables.CAMP_TABLE);
        s.chest(0, 1, -9, S, "netzach_glasshouse", 0.5);
    }

    private static int roof(int x) {
        return 4 + (int) Math.round(6 * Math.sqrt(Math.max(0, 1 - x * x / 51.0)));
    }

    private static BlockState pane(Site s, int a, int c) {
        return (s.roll(a, c, 66) < 0.3 ? Blocks.STAINED_GLASS.green() : s.roll(a, c, 66) < 0.4 ? Blocks.STAINED_GLASS.lightGray() : Blocks.GLASS).defaultBlockState();
    }

    // ---- The stone monsters ----

    /** Travertine that's been in a wood too long. */
    private static BlockState carved(Site s, int x, int y, int z) {
        double k = AbyssMap.noise(s.i.hash() + 67, (x + y) / 3.0, (z - y) / 3.0);
        return k > 0.7 ? block("dry_moss") : block("travertine");
    }

    /** A face as big as a house, with its mouth open. There's a table inside, as there is in the one at Bomarzo. In a camp there's also a lamp out in front. */
    private static void mouth(Site s, boolean camp) {
        for (int x = -11; x <= 11; x++) for (int z = -15; z <= -1; z++) for (int y = 0; y <= 16; y++) {
            double skull = q(x / 9.5, (y - 6) / 8.5, (z + 9) / 6.8), brow = q(x / 8.5, (y - 12) / 2.2, (z + 4) / 2.6), nose = q(x / 1.9, (y - 9) / 3.0, (z + 2.6) / 2.2), jaw = q(x / 6.5, (y - 0.5) / 2.2, (z + 3.5) / 3.0),
                    cheek = q((Math.abs(x) - 6) / 3.0, (y - 6) / 3.0, (z + 4.4) / 2.4), hair = q(x / 11.0, (y - 13) / 3.6, (z + 10) / 6.0);
            boolean stone = Math.min(Math.min(Math.min(skull, brow), Math.min(nose, jaw)), Math.min(cheek, hair)) < 1;
            boolean throat = q(x / 4.8, (y - 2.6) / 3.6, (z + 3) / 5.5) < 1, room = q(x / 6.4, (y - 3) / 4.4, (z + 9.5) / 4.8) < 1, eye = q((Math.abs(x) - 3.9) / 1.7, (y - 9.7) / 1.5, (z + 2.6) / 2.6) < 1;
            if (y == 0) {
                if (room || throat) s.set(x, 0, z, block("travertine_bricks"));
                continue;
            }
            if (throat || room || eye) s.set(x, y, z, AIR);
            else if (stone) s.set(x, y, z, carved(s, x, y, z));
        }
        // Teeth, and rims of green copper round the eyes.
        for (int x = -3; x <= 3; x += 2) {
            s.set(x, 5, -2, block("travertine_wall"));
            if (Math.abs(x) > 1) s.set(x, 1, -1, half("travertine_slab", false));
        }
        for (int e = -1; e <= 1; e += 2) {
            s.set(e * 4, 9, -5, PLATE);
            s.set(e * 4, 10, -5, PLATE);
        }
        s.fill(-1, 1, -10, 1, 1, -10, half("polished_travertine_slab", true));
        s.set(-3, 1, -10, block("polished_travertine"));
        s.set(3, 1, -10, block("polished_travertine"));
        s.table(0, 2, -10, camp ? Tables.CAMP_TABLE : 30);
        s.chest(0, 1, -12, S, camp ? "netzach_camp" : "netzach_mouth", camp ? 1 : 0.5);
        for (int k = 0; k < 9; k++) vine(s, (int) (s.roll(k, 0, 68) * 17) - 8, 13, -2 - (int) (s.roll(k, 1, 68) * 3), 3 + (int) (s.roll(k, 2, 68) * 6));
        if (camp) comforts(s, 4, -9);
    }

    private static double q(double x, double y, double z) {
        return x * x + y * y + z * z;
    }

    /** What every camp has: a lamp, a barrel, somewhere to lie down, and a bronze serpent. */
    private static void comforts(Site s, int x, int z) {
        s.set(0, 0, 0, block("polished_travertine"));
        s.set(0, 1, 0, block("vigil_lamp"));
        s.b.put(s.wx(x, z), s.y + 1, s.wz(x, z), Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP), "minecraft:barrel", t -> t.putString("LootTable", "darktorch:chests/netzach_camp_barrel"));
        s.set(5, 1, 3, block("laurelwood_fence"));
        s.set(5, 2, 3, block("bronze_serpent"));
        s.set(-2, 1, 2, block("stripped_laurelwood_log").setValue(RotatedPillarBlock.AXIS, s.face(E).getAxis()));
        s.set(-3, 1, 2, block("stripped_laurelwood_log").setValue(RotatedPillarBlock.AXIS, s.face(E).getAxis()));
        s.set(2, 1, 3, block("stripped_laurelwood_log").setValue(RotatedPillarBlock.AXIS, s.face(S).getAxis()));
    }

    /** A giant that fell on its side, half in the ground, one arm still up. */
    private static void giant(Site s) {
        for (int x = -15; x <= 15; x++) for (int y = -2; y <= 13; y++) for (int z = -9; z <= 9; z++) {
            double head = q((x + 11.5) / 3.6, (y - 1.5) / 3.6, z / 3.2), neck = q((x + 8.5) / 2.5, (y - 1) / 2.0, z / 2.0), chest = q((x + 4) / 5.6, (y - 1) / 4.6, z / 5.6), hip = q((x - 2.5) / 4.0, y / 3.6, z / 4.6),
                    leg = q((x - 9) / 7.5, y / 2.2, (z - 2.4) / 2.1), knee = q((x - 7) / 2.4, (y - 3 + Math.abs(x - 7) * 0.8) / 3.4, (z + 2.6) / 2.0), shin = q((x - 11.5) / 4.5, (y - 0.5) / 2.0, (z + 2.6) / 1.9),
                    lying = q((x + 3) / 6.0, y / 1.7, (z + 6.6) / 1.7), beard = q((x + 9) / 2.4, (y - 0.5) / 2.2, (z - 1.8) / 2.2);
            double all = Math.min(Math.min(Math.min(head, neck), Math.min(chest, hip)), Math.min(Math.min(Math.min(leg, knee), Math.min(shin, lying)), beard));
            if (all < 1) s.set(x, y, z, carved(s, x, y, z));
        }
        BlockState stone = block("travertine");
        limb(s, -5, 3, 4, -7, 8, 6, 1.7, 1.4, stone);
        limb(s, -7, 8, 6, -5, 12, 7, 1.4, 1.1, stone);
        for (int f = -1; f <= 2; f++) limb(s, -5, 13, 7 + f * 0.6, -4 + f, 15, 7 + f, 0.5, 0.4, block("travertine_wall"));
        // It has somebody's chest under its hand.
        s.chest(-3, 1, -9, N, "netzach_mouth", 0.5);
        for (int k = 0; k < 7; k++) vine(s, -8 + k, 2 + (k % 3), -6, 4);
    }

    // ---- Trees ----

    /** One of the great trees, down. What it held on to came up with it. */
    private static void fallen(Site s) {
        BlockState log = block("laurelwood_log").setValue(RotatedPillarBlock.AXIS, s.face(E).getAxis()), heart = block("stripped_laurelwood_log").setValue(RotatedPillarBlock.AXIS, s.face(E).getAxis());
        for (int x = -11; x <= 24; x++) {
            double r = 4.6 - (x + 11) * 0.055, hollow = x > 14 ? 9 : r - 1.6;
            for (int y = -1; y <= 9; y++) for (int z = -5; z <= 5; z++) {
                double d = AbyssMap.hypot(y - 4, z);
                if (d > r - s.roll(x * 3 + y, z, 69) * 0.5) continue;
                if (x > 14 && d < r - 1.2) {
                    s.set(x, y, z, AIR);
                    continue;
                }
                s.set(x, y, z, d < hollow - 1.4 ? AIR : d < r - 1 ? heart : log);
            }
            if (s.roll(x, 0, 70) < 0.3) vine(s, x, 2, s.roll(x, 1, 70) < 0.5 ? 6 : -6, 3);
        }
        // Holes to climb in by.
        for (int z = 3; z <= 5; z++) for (int x = 3; x <= 5; x++) s.fill(x, 2, z, x, 4, z, AIR);
        // The plate of roots stands on edge, with the pit it came out of behind it.
        for (int y = -4; y <= 15; y++) for (int z = -11; z <= 11; z++) {
            double d = AbyssMap.hypot(y - 4, z), a = Math.atan2(y - 4, z), root = Math.cos(a * 7 + AbyssMap.noise(s.i.hash() + 71, a * 2 + 9, 1) * 5);
            if (d > 6 + root * 2.5 + AbyssMap.noise(s.i.hash() + 72, a * 3 + 9, 2) * 4) continue;
            for (int x = -14; x <= -11; x++) {
                if (x == -14 && (d > 6 || root < 0.2) || x == -13 && d > 7.5 && root < 0) continue;
                double k = s.roll(x * 40 + y, z, 73);
                s.set(x, y, z, root > 0.35 || d > 6.5 ? block("laurelwood_log") : k < 0.13 ? block("travertine_copper_ore") : k < 0.19 ? block("travertine_emerald_ore") : k < 0.3 ? block("travertine") : block("withered_soil"));
            }
            if (y < 2 && d > 6 && root > 0.6) limb(s, -13, y, z, -15, y - 3, z * 1.2, 0.5, 0.4, block("laurelwood_log"));
        }
        for (int x = -20; x <= -15; x++) for (int z = -7; z <= 7; z++) {
            double d = q((x + 16) / 5.0, 0, z / 7.5);
            if (d < 1) for (int k = 0; k > -4 * (1 - d); k--) if (ground(s, x, z) > -50) s.set(x, ground(s, x, z) + k, z, AIR);
        }
    }

    // ---- Towers of silence ----

    static final int TOWER = 13;

    /** The dead were laid out on top, in rings, for the birds. A stair winds up round the outside. */
    private static void tower(Site s) {
        for (int x = -12; x <= 12; x++) for (int z = -12; z <= 12; z++) {
            double d = AbyssMap.hypot(x, z);
            if (d <= 9.4) {
                for (int y = -1; y <= TOWER; y++) s.set(x, y, z, d > 8 ? brick(s, x, z, y) : block("travertine"));
                boolean pit = d < 2.4;
                if (pit) for (int y = 5; y <= TOWER; y++) s.set(x, y, z, AIR);
                if (pit) s.set(x, 5, z, s.roll(x, z, 74) < 0.5 ? Blocks.BONE_BLOCK.defaultBlockState() : AIR);
                else if (d > 8.4) {
                    s.set(x, TOWER + 1, z, brick(s, x, z, 31));
                    if (Math.abs(x) + Math.abs(z) > 0 && (x + z & 1) == 0) s.set(x, TOWER + 2, z, half("travertine_brick_slab", false));
                } else s.set(x, TOWER, z, (int) (d * 0.8) % 2 == 0 ? block("polished_travertine") : s.roll(x, z, 75) < 0.12 ? Blocks.BONE_BLOCK.defaultBlockState() : block("travertine_bricks"));
                continue;
            }
            if (d > 12) continue;
            // From the ground at the south side, once round.
            double a = Math.atan2(x, z);
            if (a < 0) a += Math.PI * 2;
            double up = a / (Math.PI * 2) * (TOWER + 1.6);
            if (up > TOWER) up = TOWER;
            int whole = (int) Math.floor(up);
            for (int y = 0; y <= whole; y++) if (y > whole - 3 || d > 11 && Math.floorMod((long) Math.floor(a * 6), 3) == 0) s.set(x, y, z, brick(s, x, z, y));
            if (up - whole >= 0.5) s.set(x, whole + 1, z, half("travertine_brick_slab", false));
        }
        // Where the stair comes in over the wall.
        for (int x = -3; x <= -1; x++) for (int z = 7; z <= 10; z++) for (int y = TOWER + 1; y <= TOWER + 3; y++) s.set(x, y, z, AIR);
    }

    // ---- The bronze serpent's shrines ----

    /** How high the dome is, so far from the middle of it. */
    private static int dome(double out) {
        return 9 + (int) Math.round(Math.sqrt(Math.max(0, 7.6 * 7.6 - out * out)) * 0.72);
    }

    private static void shrine(Site s) {
        for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) {
            double d = AbyssMap.hypot(x, z);
            if (d < 7.6) s.set(x, 0, z, d > 6.6 || (int) d == 3 ? block("polished_travertine") : brick(s, x, z, 2));
            if (d > 5.7 && d < 7.6) s.set(x, 8, z, block("polished_travertine"));
            if (d < 7.6 && d > 4 || d < 7.4 && s.roll(x, z, 76) < 0.6) {
                // The dome, less than half of it left.
                int top = dome(d), foot = Math.min(top, dome(d + 1) + 1);
                if (AbyssMap.noise(s.i.hash() + 77, x / 4.0 + 9, z / 4.0) > 0.47) s.fill(x, d > 6.6 ? 9 : foot, z, x, top, z, d < 3 ? PLATE : VERDIGRIS);
            }
        }
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4 + Math.PI / 8;
            int x = (int) Math.round(Math.cos(a) * 6.6), z = (int) Math.round(Math.sin(a) * 6.6), high = s.roll(k, 0, 78) < 0.3 ? 2 + (int) (s.roll(k, 1, 78) * 4) : 7;
            s.fill(x, 1, z, x, high, z, block("travertine_pillar"));
            if (high == 7) s.set(x, 7, z, block("chiseled_travertine"));
        }
        s.fill(-1, 1, -1, 1, 1, 1, block("polished_travertine"));
        s.set(0, 2, 0, block("chiseled_travertine"));
        s.set(0, 3, 0, block("bronze_serpent"));
        for (int[] c : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) s.set(c[0], 2, c[1], AIR);
        s.table(1, 2, 1, 30);
    }

    // ---- Where you come in ----

    /** The foot of the root and the garden's own beginning: four walks out from four arches. */
    private static void mire(Site s) {
        for (int x = -Mire.OUT; x <= Mire.OUT; x++) for (int z = -Mire.OUT; z <= Mire.OUT; z++) for (int y = -2; y <= 9; y++) {
            BlockState b = Mire.at(s.i.hash(), x, y, z);
            if (b != null) s.set(x, y, z, b.hasProperty(net.minecraft.world.level.block.StairBlock.FACING) ? b.setValue(net.minecraft.world.level.block.StairBlock.FACING, s.face(b.getValue(net.minecraft.world.level.block.StairBlock.FACING))) : b);
        }
    }

    private static void rootfall(Site s) {
        for (int x = -36; x <= 36; x++) for (int z = -36; z <= 36; z++) {
            double d = AbyssMap.hypot(x, z);
            if (d < 15 || d > 36) continue;
            int up = ground(s, x, z), along = Math.min(Math.abs(x), Math.abs(z));
            if (up < -50) continue;
            if (along < 3) {
                if (s.roll(x, z, 79) < 0.8) s.set(x, up, z, brick(s, x, z, 3));
                continue;
            }
            // Hedges either side of each walk, and round the four beds between them.
            boolean hedge = along == 4 && d < 29 || d > 27 && d < 28.2 || along > 4 && Math.abs(Math.abs(x) - Math.abs(z)) < 1 && d < 26;
            if (hedge && s.roll(x, z, 80) < 0.82) s.fill(x, up + 1, z, x, up + 1 + (int) (AbyssMap.noise(s.i.hash() + 81, x / 3.0, z / 3.0) * 2.6), z, block("bramble_hedge"));
        }
        for (int k = 0; k < 4; k++) {
            int x = k < 2 ? 19 : -19, z = k % 2 == 0 ? 8 : -8;
            figure(s, x, ground(s, x, z), z);
            figure(s, z, ground(s, z, x), x);
        }
    }

    // ---- Camps ----

    private static void lodge(Site s) {
        for (int x = -4; x <= 4; x++) for (int z = -9; z <= -3; z++) {
            boolean side = Math.abs(x) == 4, end = z == -9 || z == -3, corner = side && end;
            s.set(x, 0, z, side || end ? block("travertine_bricks") : block("laurelwood_planks"));
            for (int y = 1; y <= 4; y++) {
                BlockState b = corner ? block("laurelwood_log") : side || end ? y == 1 ? block("travertine_bricks") : block("laurelwood_planks") : AIR;
                if (z == -3 && x == 0 && y < 3) b = AIR;
                if (y == 2 && (z == -3 && Math.abs(x) == 2 || side && z == -6)) b = BARS;
                s.set(x, y, z, b);
            }
            int peak = 5 + 4 - Math.abs(x);
            if (end) for (int y = 5; y < peak; y++) s.set(x, y, z, block("laurelwood_planks"));
        }
        for (int z = -10; z <= -2; z++) for (int x = -5; x <= 5; x++) {
            if (s.roll(x, z, 82) < 0.07) continue;
            if (x == 0) s.set(x, 9, z, block("laurelwood_slab"));
            else s.stairs(x, 9 - Math.abs(x), z, "laurelwood_stairs", x < 0 ? E : W);
        }
        s.fill(-3, 1, -8, -3, 1, -7, Blocks.CARPET.green().defaultBlockState());
        s.chest(3, 1, -8, W, "netzach_camp");
        s.set(-3, 1, -4, half("laurelwood_slab", true));
        s.table(-3, 2, -4, Tables.CAMP_TABLE);
        comforts(s, 2, -8);
    }

    /** A cave that was built, as rich people's gardens had them: rough outside, a proper arch to go in by, and a round room set with bright stones, open to the sky. */
    private static void grotto(Site s) {
        for (int x = -11; x <= 11; x++) for (int z = -16; z <= -1; z++) for (int y = 0; y <= 11; y++) {
            double rough = (AbyssMap.noise(s.i.hash() + 113, (x + y * 0.6) / 2.6, (z - y * 0.8) / 2.6) - 0.5) * 0.75;
            boolean rock = q(x / 9.6, y / 9.4, (z + 8.5) / 7.0) + rough < 1;
            double in = q(x / 5.9, (y - 0.5) / 6.3, (z + 8.5) / 4.9);
            boolean way = Math.abs(x) < 2 && y < 5 && z > -6 || Math.abs(x) == 2 && y < 4 && z > -6, sky = AbyssMap.hypot(x, z + 8.5) < 1.9 && y > 4;
            if (y == 0) {
                if (in < 1 || way && z < -1) s.set(x, 0, z, AbyssMap.hypot(x, z + 8) < 2.4 ? block("dry_moss") : (int) AbyssMap.hypot(x, z + 8) == 3 ? block("polished_travertine") : block("travertine_bricks"));
            } else if (in < 1 || sky || way) s.set(x, y, z, AIR);
            else if (rock) {
                double k = s.roll(x * 40 + y, z, 114);
                // Set with whatever shone.
                s.set(x, y, z, in > 1.6 || k > 0.3 ? carved(s, x, y, z) : k < 0.05 ? block("travertine_emerald_ore") : k < 0.13 ? block("travertine_copper_ore") : k < 0.22 ? PLATE : block("polished_travertine"));
            }
        }
        // What drips from the roof was carved to look as if it dripped.
        for (int x = -5; x <= 5; x++) for (int z = -12; z <= -5; z++) if (AbyssMap.hypot(x, z + 8.5) > 2.4 && s.roll(x, z, 115) < 0.3) for (int y = 9; y > 3; y--) {
            if (!s.b.get(s.wx(x, z), s.y + y, s.wz(x, z)).isAir() && s.b.get(s.wx(x, z), s.y + y - 1, s.wz(x, z)).isAir()) {
                s.fill(x, y - 1 - (int) (s.roll(x, z, 116) * 2), z, x, y - 1, z, block("travertine_wall"));
                break;
            }
        }
        // The arch, with a green face over it that used to spit water.
        for (int e = -1; e <= 1; e += 2) {
            s.fill(e * 3, 0, -2, e * 3, 5, -2, block("travertine_bricks"));
            s.set(e * 3, 1, -2, block("polished_travertine"));
            s.set(e * 3, 5, -2, block("chiseled_travertine"));
            s.set(e * 2, 4, -2, block("travertine_bricks"));
            s.fill(e * 4, 1, -3, e * 4, 6, -3, carved(s, e * 4, 3, -3));
        }
        s.fill(-3, 6, -2, 3, 6, -2, block("polished_travertine"));
        s.fill(-2, 5, -2, 2, 5, -2, block("travertine_bricks"));
        s.fill(-3, 5, -3, 3, 7, -3, block("travertine"));
        s.fill(-1, 7, -2, 1, 8, -2, VERDIGRIS);
        s.set(0, 5, -2, PLATE);
        s.set(0, 7, -2, GRATE);
        s.set(0, 9, -2, half("travertine_brick_slab", false));
        // Somebody on a rock in the middle of the pool, or their feet.
        s.set(0, 1, -8, block("travertine"));
        s.set(0, 2, -8, block("polished_travertine"));
        if (s.roll(0, 0, 117) < 0.5) s.set(0, 3, -8, block("travertine_wall"));
        s.chest(0, 1, -12, S, "netzach_camp");
        s.set(-4, 1, -10, block("polished_travertine"));
        s.table(-4, 2, -10, Tables.CAMP_TABLE);
        for (int k = 0; k < 8; k++) vine(s, (int) (s.roll(k, 0, 118) * 13) - 6, 7, -1, 2 + (int) (s.roll(k, 1, 118) * 4));
        comforts(s, 4, -10);
    }

    /** How far out the Queen's hedge stands. What follows you stops at it. */
    static final double HEDGE = 9;

    /** The one place in Netzach that's alive. */
    private static void bower(Site s) {
        BlockState green = leaf(Blocks.AZALEA_LEAVES), bloom = leaf(Blocks.FLOWERING_AZALEA_LEAVES);
        for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
            double d = AbyssMap.hypot(x, z);
            if (d > HEDGE + 0.9) continue;
            s.set(x, -1, z, block("withered_soil"));
            s.set(x, 0, z, Blocks.MOSS_BLOCK.defaultBlockState());
            for (int y = 1; y <= 3; y++) s.set(x, y, z, AIR);
            if (d > HEDGE - 0.6) {
                if (z > 6 && Math.abs(x) < 2) continue;
                int high = 3 + (int) (AbyssMap.noise(s.i.hash() + 83, x / 2.5, z / 2.5) * 2.6);
                for (int y = 1; y <= high; y++) s.set(x, y, z, s.roll(x * 7 + y, z, 84) < 0.25 ? bloom : green);
                continue;
            }
            double k = s.roll(x, z, 85);
            if (d > 2.5 && k < 0.34) s.set(x, 1, z, (k < 0.2 ? Blocks.SHORT_GRASS : k < 0.25 ? Blocks.FERN : k < 0.29 ? Blocks.POPPY : Blocks.LILY_OF_THE_VALLEY).defaultBlockState());
        }
        // Her tree.
        BlockState log = Blocks.OAK_LOG.defaultBlockState();
        limb(s, 0, 0, -6, 0, 4, -5, 0.6, 0.6, log);
        limb(s, 0, 4, -5, 2, 6, -4, 0.6, 0.5, log);
        limb(s, 0, 4, -5, -2, 6, -6, 0.6, 0.5, log);
        for (int x = -5; x <= 5; x++) for (int z = -9; z <= -1; z++) for (int y = 5; y <= 9; y++) {
            double d = q(x / 4.8, (y - 7) / 2.2, (z + 5) / 4.2) + (s.roll(x * 9 + y, z, 86) - 0.5) * 0.4;
            if (d < 1 && s.b.get(s.wx(x, z), s.y + y, s.wz(x, z)).isAir()) s.set(x, y, z, s.roll(x * 9 + y, z, 87) < 0.12 ? bloom : green);
        }
        for (int[] f : new int[][] {{2, -3}, {-3, -5}, {3, -6}, {-1, -7}, {1, -2}}) for (int y = 8; y > 3; y--) if (s.b.get(s.wx(f[0], f[1]), s.y + y, s.wz(f[0], f[1])).getBlock() instanceof LeavesBlock && s.b.get(s.wx(f[0], f[1]), s.y + y - 1, s.wz(f[0], f[1])).isAir()) {
            s.set(f[0], y - 1, f[1], block("hanging_pomegranate"));
            break;
        }
        // A spring, and beds either side of it.
        for (int x = 4; x <= 7; x++) for (int z = -1; z <= 3; z++) {
            boolean water = x == 5 && z > -1 && z < 3 || x == 6 && z == 1;
            s.set(x, 0, z, water ? Blocks.WATER.defaultBlockState() : Blocks.FARMLAND.defaultBlockState().setValue(net.minecraft.world.level.block.FarmlandBlock.MOISTURE, 7));
            s.set(x, 1, z, AIR);
        }
        for (int z = 0; z <= 2; z++) s.set(4, 1, z, Blocks.WHEAT.defaultBlockState().setValue(net.minecraft.world.level.block.CropBlock.AGE, 7));
        s.chest(-6, 1, -2, E, "netzach_camp");
        s.set(-5, 1, 2, block("laurelwood_fence"));
        s.set(-5, 2, 2, block("bronze_serpent"));
        s.set(-3, 1, 4, block("polished_travertine_slab"));
        s.table(-3, 2, 4, Tables.CAMP_TABLE);
        s.set(0, 0, 0, block("polished_travertine"));
        s.set(0, 1, 0, block("vigil_lamp"));
        s.b.someone("garden_queen", s.wx(0, -3), s.y + 1, s.wz(0, -3), s.face(S).toYRot());
    }

    // ---- The root's own foot ----

    /** The hollow end of a root, over its landing, and dead vine that takes whoever falls down it. */
    static void root(Builder b, Hearts.Heart h) {
        double fx = Math.max(0, Math.max(b.vx - h.x(), h.x() - b.vx - 16)), fz = Math.max(0, Math.max(b.vz - h.z(), h.z() - b.vz - 16));
        if (AbyssMap.hypot(fx, fz) > 36) return;
        BlockState wood = AbyssBlocks.SEALED_HEARTWOOD.get().defaultBlockState(), dead = AbyssBlocks.SEALED_DEAD_HEARTWOOD.get().defaultBlockState(), bark = AbyssBlocks.VEILBARK.get().defaultBlockState(), vine = block("dead_vine");
        int floor = Hearts.LANDING;
        for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
            double dx = x - h.x(), dz = z - h.z(), d = AbyssMap.hypot(dx, dz), a = Math.atan2(dz, dx);
            if (d > 34) continue;
            for (int y = floor - 12; y <= Slabs.MAX_Y; y++) {
                double foot = Math.exp((floor - y) / 9.0) * 9 * (0.45 + 0.55 * Math.cos(a * 4 + Math.PI) * Math.cos(a * 4 + Math.PI)), thick = Hearts.ROOT + 1.6 * Math.sin(a * 5 + y * 0.045) + Math.sin(a * 9 - y * 0.07) + Math.min(foot, 18);
                if (d > thick) continue;
                double along = Math.max(Math.abs(dx), Math.abs(dz)), across = Math.min(Math.abs(dx), Math.abs(dz));
                boolean arch = y > floor && y <= floor + 7 - (int) (across * across * 0.35) && across < 3.6 && along > 4;
                if (y > floor && (d < Hearts.HOLLOW || arch)) {
                    boolean lining = d > Hearts.HOLLOW - 1.2 && !arch, net = y > floor + 11 && y < floor + 24 && d < Hearts.HOLLOW;
                    b.put(x, y, z, net && b.hash(x, y, z, 77) < 0.97 || lining && b.hash(x, 0, z, 78) < 0.5 ? vine : AIR);
                } else b.put(x, y, z, Slabs.fromSeam(b.slab, y) <= Slabs.CORE_HALF + 32 && d > thick - 1.5 ? bark : h.alive() ? wood : dead);
            }
        }
    }
}
