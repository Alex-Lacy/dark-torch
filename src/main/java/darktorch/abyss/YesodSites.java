package darktorch.abyss;

import static darktorch.abyss.AbyssSites.block;

import darktorch.abyss.AbyssGenerator.Builder;
import darktorch.abyss.AbyssMap.Kind;
import darktorch.abyss.AbyssSites.Site;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * What stands in Yesod. All of it is on rock that stays, so at the new Moon an island is stripped to its building on a stalk. The shapes come
 * from places that were made to measure water, sleep or the sky, and the same violet stone and the same crescent run through all of them.
 */
final class YesodSites {
    private YesodSites() {}

    private static final Direction N = Direction.NORTH, S = Direction.SOUTH, E = Direction.EAST, W = Direction.WEST;
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    static void build(Site s) {
        switch (s.i.kind()) {
            case GRANARIES -> granaries(s);
            case STEPWELL -> {
                if (s.roll(0, 0, 200) < 0.55) square(s);
                else covered(s);
            }
            case DREAMING -> temple(s, true);
            case IVORY -> temple(s, false);
            case OBSERVATORY -> observatory(s);
            case MILLS -> mills(s);
            case MOUNT -> mount(s);
            case TERRACE -> terrace(s);
            case CAMP -> camp(s);
            case MOONROCK -> plain(s);
            default -> {}
        }
    }

    // ---- Stuff ----

    private static BlockState brick(Site s, int a, int b, int n) {
        double k = s.roll(a * 37 + n, b, 201);
        return block(k < 0.1 ? "polished_violet_rock" : k < 0.16 ? "violet_rock" : "violet_bricks");
    }

    private static BlockState half(String id, boolean top) {
        return block(id).setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
    }

    private static BlockState log(String id, Direction.Axis axis) {
        return block(id).setValue(RotatedPillarBlock.AXIS, axis);
    }

    private static BlockState dial() {
        return AbyssBlocks.MOON_DIAL.get().defaultBlockState();
    }

    private static void cot(Site s, int x, int y, int z, Direction along) {
        s.set(x, y, z, AbyssBlocks.DREAM_COT.get().defaultBlockState().setValue(DreamCotBlock.AXIS, s.face(along).getAxis()));
    }

    private static int ground(Site s, int dx, int dz) {
        int[] c = AbyssMap.column(s.i, s.wx(dx, dz) + 0.5, s.wz(dx, dz) + 0.5);
        return c == null ? -99 : c[0] - s.y;
    }

    /** A floor laid level in the ground, out to a distance. The month goes round its rim, a day at each eighth, and a line of brick runs in to the middle from each. */
    private static void pave(Site s, double r) {
        int out = (int) Math.ceil(r);
        for (int x = -out; x <= out; x++) for (int z = -out; z <= out; z++) {
            double d = AbyssMap.hypot(x, z);
            if (d > r) continue;
            int day = Math.floorMod((int) Math.round(Math.atan2(z, x) / (Math.PI / 4)), 8);
            double off = Math.abs(Math.sin(Math.atan2(z, x) - day * Math.PI / 4)) * d;
            boolean line = off < 0.5 || Math.abs(d - r * 0.55) < 0.5;
            s.set(x, 0, z, Math.abs(d - (r - 2.5)) < 0.5 && off < 0.5 ? MoonMarkBlock.at(day) : d > r - 1 || line ? block("violet_bricks") : block("polished_violet_rock"));
        }
    }

    /** A pillar with a foot and a head. */
    private static void pillar(Site s, int x, int y, int z, int high, String of) {
        BlockState shaft = of.equals("violet") ? block("polished_violet_rock") : log(of, Direction.Axis.Y);
        for (int k = 0; k < high; k++) s.set(x, y + k, z, k == 0 || k == high - 1 ? of.equals("violet") ? MoonMarkBlock.at(x + z) : shaft : shaft);
    }

    // ---- Granaries ----

    /** Joseph's, as the old pictures have them: tall white beehives, a door in the foot of each. */
    private static void granaries(Site s) {
        pave(s, 17);
        int n = 5 + (int) (s.roll(0, 0, 210) * 3);
        for (int k = 0; k < n; k++) {
            double a = (k + 0.2 * s.roll(k, 0, 211)) / n * Math.PI * 2;
            hive(s, (int) Math.round(Math.cos(a) * 11.5), (int) Math.round(Math.sin(a) * 11.5), 10 + (int) (s.roll(k, 1, 211) * 5), k);
        }
        // The threshing floor.
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) if (AbyssMap.hypot(x, z) < 4.4) {
            s.set(x, 0, z, block("whitewash"));
            if (s.roll(x, z, 212) < 0.16) s.set(x, 1, z, s.roll(x, z, 213) < 0.4 ? Blocks.HAY_BLOCK.defaultBlockState() : block("moon_wheat"));
        }
    }

    private static void hive(Site s, int cx, int cz, int high, int k) {
        double r = 4.3;
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) for (int y = 1; y <= high; y++) {
            double t = (y - 1) / (double) high, wide = r * Math.pow(Math.max(0, 1 - Math.pow(t, 2.2)), 0.62), d = AbyssMap.hypot(x, z);
            if (d > wide) continue;
            boolean shell = d > wide - 1.25 || y >= high - 1;
            s.set(cx + x, y, cz + z, !shell ? AIR : y == 1 ? block("violet_bricks") : y == 6 && d > wide - 1.1 ? MoonMarkBlock.at(cx + x + cz + z) : block("whitewash"));
        }
        // The door looks in at the threshing floor.
        double d = AbyssMap.hypot(cx, cz);
        for (double t = 2.6; t < 5.2; t += 0.5) for (int y = 1; y <= 2; y++) s.set((int) Math.round(cx - cx / d * t), y, (int) Math.round(cz - cz / d * t), AIR);
        if (k % 3 == 0) s.chest(cx, 1, cz, Math.abs(cx) > Math.abs(cz) ? cx > 0 ? W : E : cz > 0 ? N : S, "yesod_granary");
        else for (int m = 0; m < 4; m++) s.set(cx + m % 2 * (cx > 0 ? 1 : -1), 1 + m / 2, cz, s.roll(k, m, 214) < 0.7 ? Blocks.HAY_BLOCK.defaultBlockState() : AIR);
    }

    // ---- Stepwells ----

    /** After Chand Baori, which is named for a king whose name means the Moon: steps on every side down to a small square of dark. */
    private static void square(Site s) {
        int top = 13, deep = 9;
        for (int x = -top - 3; x <= top + 3; x++) for (int z = -top - 3; z <= top + 3; z++) {
            int out = Math.max(Math.abs(x), Math.abs(z));
            if (out > top) {
                s.set(x, 0, z, brick(s, x, z, 220));
                if (out == top + 3 && Math.abs(x) > 2 && Math.abs(z) > 2) s.set(x, 1, z, block("violet_brick_wall"));
                continue;
            }
            int down = Math.min(deep, top - out + 1);
            for (int y = -down + 1; y <= 0; y++) s.set(x, y, z, AIR);
            boolean alongX = Math.abs(x) >= Math.abs(z);
            int along = alongX ? Math.abs(z) : Math.abs(x);
            Direction up = alongX ? x > 0 ? E : W : z > 0 ? S : N;
            // Little flights, set side by side, that share their landings.
            if (out > top - deep) {
                if (along == out || along % 5 == 4) s.set(x, -down, z, down % 3 == 0 ? MoonMarkBlock.at(x + z) : block("violet_bricks"));
                else s.stairs(x, -down, z, "violet_brick_stairs", up);
            } else s.set(x, -down, z, (x + z & 1) == 0 ? block("polished_violet_rock") : block("violet_bricks"));
            s.set(x, -down - 1, z, block("violet_bricks"));
        }
        s.chest(0, -deep + 1, 0, S, "yesod_stepwell");
        // The pavilion the king watched from.
        for (int x = -4; x <= 4; x += 4) for (int z = -top - 3; z <= -top; z += 3) pillar(s, x, 1, z, 5, "violet");
        s.fill(-5, 6, -top - 4, 5, 6, -top + 1, block("violet_bricks"));
        s.fill(-3, 7, -top - 3, 3, 7, -top, half("violet_brick_slab", false));
        s.fill(-1, 8, -top - 2, 1, 8, -top - 1, block("whitewash"));
        s.set(0, 1, -top - 2, dial());
    }

    /** After Adalaj: one long flight down through frame after frame of pillars, under a roof. */
    private static void covered(Site s) {
        for (int z = 17; z >= -13; z--) {
            int down = Math.clamp((15 - z) / 3 * 1, 0, 9), run = Math.floorMod(15 - z, 3);
            for (int x = -5; x <= 5; x++) {
                boolean wall = Math.abs(x) == 5;
                for (int y = -down - 1; y <= 1; y++) s.set(x, y, z, wall ? y == 1 ? block("violet_brick_wall") : brick(s, z * 3 + y, x, 221) : y <= -down ? block("polished_violet_rock") : AIR);
                if (!wall && down > 0 && run == 0 && z > -12) s.stairs(x, -down + 1, z, "violet_brick_stairs", S);
                if (!wall && run == 0 && down > 0 && z > -12) s.set(x, -down, z, block("violet_bricks"));
            }
            if (z % 5 == 0 && down > 0) {
                for (int x = -3; x <= 3; x += 6) for (int y = -down + 1; y <= 4; y++) s.set(x, y, z, y == 4 || y == 0 ? MoonMarkBlock.at(x + z) : block("polished_violet_rock"));
                s.fill(-4, 0, z, 4, 0, z, half("violet_brick_slab", true));
                s.fill(-4, 5, z, 4, 5, z, block("violet_bricks"));
            }
            if (z < 12 && z > -13 && Math.floorMod(z, 5) != 2) for (int x = -4; x <= 4; x++) s.set(x, 6, z, Math.abs(x) == 4 ? half("violet_brick_slab", false) : Math.floorMod(z, 5) == 1 && x == 0 ? AIR : block("violet_bricks"));
        }
        s.fill(-4, -8, -13, 4, -2, -13, block("violet_bricks"));
        s.set(0, -5, -13, MoonMarkBlock.at(-13));
        s.chest(0, -8, -12, S, "yesod_stepwell");
        s.set(-3, 1, 17, MoonMarkBlock.at(14));
        s.set(3, 1, 17, MoonMarkBlock.at(20));
    }

    // ---- Dreams ----

    /** A gate, and beyond it the long porch where people slept to be sent a dream. True ones come through horn, and false through ivory. */
    private static void temple(Site s, boolean horn) {
        String of = horn ? "horn" : "ivory", wall = horn ? "violet_bricks" : "whitewash";
        pave(s, 15);
        // The gate: two tusks, leaning together.
        for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 13; k++) {
            double t = k / 12.0;
            int x = (int) Math.round(side * (4.6 - 0.4 * Math.sin(t * 2) - 4 * t * t * t));
            s.set(x, 1 + k - (k > 10 ? k - 10 : 0), 12, log(of, k > 9 ? s.face(E).getAxis() : Direction.Axis.Y));
            if (k < 6) s.set(x + side, 1 + k, 12, log(of, Direction.Axis.Y));
            if (k < 3) s.set(x, 1 + k, 13, log(of, Direction.Axis.Y));
        }
        // The porch.
        for (int x = -11; x <= 11; x++) for (int z = -11; z <= -4; z++) {
            boolean back = z == -11, end = Math.abs(x) == 11 && z < -5;
            for (int y = 1; y <= 5; y++) s.set(x, y, z, back || end ? y == 4 ? MoonMarkBlock.at(x + z) : block(wall) : AIR);
            if (z == -4 && Math.abs(x) % 4 == 3) pillar(s, x, 1, z, 5, horn ? "violet" : "ivory");
            boolean gone = !horn && s.roll(x, z, 230) < 0.12;
            if (!gone) s.set(x, 6, z, z == -4 || back ? block(wall) : block("polished_violet_rock"));
            if (z > -11 && z < -4 && !gone) s.set(x, 7, z, half(horn ? "violet_brick_slab" : "whitewash_slab", false));
        }
        for (int x = -9; x <= 9; x += 3) {
            if (x == 0) continue;
            cot(s, x, 1, -9, S);
            s.set(x + 1, 1, -10, Math.floorMod(x, 2) == 0 ? Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.LIT, true) : AIR);
        }
        s.chest(0, 1, -10, S, horn ? "yesod_temple" : "yesod_ivory");
        s.set(0, 1, 0, dial());
        s.set(-7, 1, -1, block("polished_violet_rock_slab"));
        s.table(-7, 2, -1, 30);
        s.set(7, 1, 2, block("vigil_lamp"));
        s.set(-7, 1, 2, block("vigil_lamp"));
    }

    // ---- The sky, measured ----

    /** After the Jantar Mantar: a sundial as big as a house with a stair up its edge, a bowl sunk in the ground, two round buildings to read heights in, and a ring of small dials. */
    private static void observatory(Site s) {
        pave(s, 20);
        ring(s, -11, -10, false);
        ring(s, 11, -10, s.roll(0, 0, 281) < 0.6);
        for (int z = -9; z <= 5; z++) {
            int up = 5 - z;
            for (int x = -1; x <= 1; x++) {
                s.fill(x, 1, z, x, up, z, x == 0 ? block("violet_bricks") : block("whitewash"));
                if (x == 0) s.stairs(0, up + 1 - 1, z, "violet_brick_stairs", N);
                else s.set(x, up + 1, z, block("violet_brick_wall"));
            }
            // An arch through it, or it'd be a wall.
            if (z >= -7 && z <= -3) s.fill(-1, 1, z, 1, z == -7 || z == -3 ? 3 : z == -5 ? 5 : 4, z, AIR);
        }
        // The quadrants the shadow falls on.
        for (int side = -1; side <= 1; side += 2) for (int k = 0; k <= 24; k++) {
            double a = k / 24.0 * Math.PI / 2;
            int x = side * (int) Math.round(2 + 9 * Math.sin(a)), y = (int) Math.round(9 - 9 * Math.cos(a));
            for (int z = -3; z <= -1; z++) {
                s.set(x, y + 1, z, k % 6 == 0 ? MoonMarkBlock.at(x + z) : block("whitewash"));
                for (int q = y; q > 0; q--) s.set(x, q, z, block("violet_bricks"));
            }
        }
        // The bowl.
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            double d = AbyssMap.hypot(x, z);
            if (d > 4.3) continue;
            int down = (int) Math.round(Math.sqrt(Math.max(0, 19 - d * d)) - 0.6);
            for (int y = -down + 1; y <= 0; y++) s.set(x, y, z + 11 - 1, AIR);
            s.set(x, -down, z + 10, x == 0 || z == 0 ? MoonMarkBlock.at(x + z + 10) : block("whitewash"));
        }
        s.set(0, -2, 10, dial());
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4 + Math.PI / 8;
            int x = (int) Math.round(Math.cos(a) * 16.5), z = (int) Math.round(Math.sin(a) * 16.5);
            if (AbyssMap.hypot(x, z - 10) < 6) continue;
            s.set(x, 1, z, AbyssBlocks.MOON_DIAL.get().defaultBlockState().setValue(MoonDialBlock.PHASE, k));
        }
        s.chest(0, 1, -5, S, "yesod_observatory");
    }

    /** A round wall of arches as high as the pillar in its middle, with the marks on the floor and up the wall. The pillar's shadow reads the height of whatever's shining. */
    private static void ring(Site s, int cx, int cz, boolean broken) {
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
            double d = AbyssMap.hypot(x, z), a = Math.atan2(z, x);
            if (d > 5.2) continue;
            int spoke = Math.floorMod((int) Math.round(a / (Math.PI / 4)), 8);
            boolean on = Math.abs(a - Math.round(a / (Math.PI / 4)) * (Math.PI / 4)) * d < 0.6;
            if (d > 4.2) {
                // Gone on one side, with some of it left lying where it was.
                int high = broken && AbyssMap.noise(s.i.hash() + 282, x / 3.0 + 9, z / 3.0) > 0.5 ? 1 + (int) (s.roll(x, z, 283) * 3) : 7;
                boolean door = !on && spoke >= 0;
                for (int y = 1; y <= high; y++) {
                    if (door && (y < 3 || y == 5)) continue;
                    s.set(cx + x, y, cz + z, y == 7 ? block("violet_bricks") : y == 4 ? MoonMarkBlock.at(cx + x + cz + z) : block("whitewash"));
                }
                continue;
            }
            s.set(cx + x, 0, cz + z, on ? MoonMarkBlock.at(cx + x + cz + z) : (int) d == 3 ? block("violet_bricks") : block("whitewash"));
            if (d < 0.5) {
                s.fill(cx, 1, cz, cx, broken ? 4 : 7, cz, block("polished_violet_rock"));
                if (!broken) s.set(cx, 8, cz, block("violet_brick_wall"));
            }
        }
        // Slabs between the marks to stand on and read them.
        for (int k = 0; k < 4; k++) {
            int x = k < 2 ? 2 : -2, z = k % 2 == 0 ? 1 : -1;
            s.set(cx + x, 1, cz + z, block("polished_violet_rock_slab"));
            s.set(cx + z, 1, cz + x, block("polished_violet_rock_slab"));
        }
    }

    // ---- La Mancha ----

    private static void mills(Site s) {
        // The field first, and the mills on it.
        for (int x = -13; x <= 13; x++) for (int z = -13; z <= 13; z++) if (AbyssMap.hypot(x, z) < 13.4) {
            s.set(x, 0, z, block("violet_silt"));
            if (Math.floorMod(z, 5) != 0 && s.roll(x, z, 240) < 0.86) s.set(x, 1, z, block("moon_wheat"));
        }
        s.b.someone("dulcinea", s.wx(1, 0), s.y + 1, s.wz(1, 0), s.face(S).toYRot());
        mill(s, -6, -5, 0);
        if (s.roll(0, 0, 241) < 0.75) mill(s, 7, 4, 1);
    }

    private static void mill(Site s, int cx, int cz, int k) {
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) for (int y = 0; y <= 16; y++) {
            double d = AbyssMap.hypot(x, z), wide = y <= 10 ? 3.6 - y * 0.04 : 4.2 * (1 - (y - 11) / 6.0);
            if (d > wide) continue;
            boolean roof = y > 10, wall = d > wide - 1.1;
            s.set(cx + x, y, cz + z, y == 0 ? block("polished_violet_rock") : roof ? block("violet_bricks") : wall ? y == 1 ? block("violet_bricks") : block("whitewash") : y == 6 ? block("laurelwood_planks") : AIR);
        }
        for (int y = 1; y <= 2; y++) s.set(cx, y, cz + 3, AIR);
        for (int y = 1; y <= 9; y++) s.set(cx - 2, y, cz, Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, s.face(E)));
        s.set(cx + 2, 8, cz, AIR);
        // Four sails, stopped where the wind left them.
        double turn = s.roll(k, 0, 242) * Math.PI / 2;
        s.set(cx, 11, cz + 4, log("horn", s.face(S).getAxis()));
        s.set(cx, 11, cz + 5, log("horn", s.face(S).getAxis()));
        for (int arm = 0; arm < 4; arm++) {
            double a = turn + arm * Math.PI / 2, c = Math.cos(a), n = Math.sin(a);
            for (double t = 1; t <= 9; t += 0.6) {
                s.set((int) Math.round(cx + c * t), (int) Math.round(11 + n * t), cz + 5, block("laurelwood_fence"));
                if (t > 2) for (int w = 1; w <= 2; w++) if (s.roll((int) (t * 10) + arm * 200, w + k * 7, 243) < 0.8) s.set((int) Math.round(cx + c * t - n * w), (int) Math.round(11 + n * t + c * w), cz + 5, Blocks.WOOL.white().defaultBlockState());
            }
        }
        if (k == 0) s.chest(cx + 1, 7, cz - 1, S, "yesod_granary");
        else s.set(cx + 1, 1, cz - 1, Blocks.HAY_BLOCK.defaultBlockState());
    }

    // ---- The mount ----

    /** After Mont-Saint-Michel: a town wound up a rock to a church, and a causeway that drowns. */
    private static void mount(Site s) {
        for (int x = -20; x <= 20; x++) for (int z = -20; z <= 20; z++) {
            double d = AbyssMap.hypot(x, z), a = Math.atan2(z, x), lump = AbyssMap.noise(s.i.hash() + 250, x / 5.0, z / 5.0);
            if (d > 19.5) continue;
            int up = up(d);
            for (int y = 0; y <= up; y++) s.set(x, y, z, y < up ? lump > 0.55 ? block("violet_rock") : block("violet_bricks") : block("polished_violet_rock"));
            // The wall round the foot, with a walk behind the teeth of it.
            if (d > 18.4) for (int y = 1; y <= 5; y++) s.set(x, y, z, z > 16 && Math.abs(x) <= 1 && y <= 3 ? AIR : y == 5 ? (x + z & 1) == 0 ? block("violet_bricks") : AIR : y == 4 && Math.floorMod(x + z, 4) == 0 ? MoonMarkBlock.at((x + z) / 4) : block("violet_bricks"));
            else if (d > 17.6) s.set(x, 1, z, AIR);
            // Straight up from the gate, a stair through everything.
            if (Math.abs(x) <= 1 && z > 5) {
                int here = Math.clamp((17 - z) * 12 / 11, 0, 12);
                for (int y = here + 1; y <= 13; y++) if (d < 18.4) s.set(x, y, z, AIR);
                for (int y = 0; y < here; y++) s.set(x, y, z, block("violet_bricks"));
                if (d < 18.4 && here > 0) s.stairs(x, here, z, "violet_brick_stairs", N);
            }
        }
        for (int k = 0; k < 14; k++) {
            boolean low = k < 9;
            double a = low ? Math.PI / 2 + (k + 1) / 10.0 * Math.PI * 2 : Math.PI / 2 + (k - 8) / 6.0 * Math.PI * 2, r = low ? 15 : 9.5;
            house(s, (int) Math.round(Math.cos(a) * r), up(r), (int) Math.round(Math.sin(a) * r), k);
        }
        // The church.
        int f = up(0);
        for (int x = -3; x <= 3; x++) for (int z = -5; z <= 4; z++) {
            boolean side = Math.abs(x) == 3, end = z == -5 || z == 4;
            for (int y = 1; y <= 6; y++) s.set(x, f + y, z, (side || end) && !(z == 4 && x == 0 && y < 4) ? side && Math.floorMod(z, 3) == 0 && y > 2 && y < 6 ? Blocks.STAINED_GLASS.purple().defaultBlockState() : block("whitewash") : AIR);
            for (int y = 7; y <= 10 - Math.abs(x); y++) s.set(x, f + y, z, y == 10 - Math.abs(x) || end ? block("violet_bricks") : AIR);
        }
        for (int y = 7; y <= 22; y++) {
            double r = y < 13 ? 1.5 : 1.5 * (1 - (y - 13) / 10.0);
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if (AbyssMap.hypot(x, z) <= r) s.set(x, f + y, z - 1, y < 13 ? block("whitewash") : block("violet_bricks"));
        }
        s.set(0, f + 23, -1, block("violet_brick_wall"));
        s.set(0, f + 24, -1, Blocks.END_ROD.defaultBlockState());
        s.chest(0, f + 1, -4, S, "yesod_mount");
        s.set(0, f + 1, -1, dial());
        // The causeway, out over whatever is there.
        for (int z = 20; z <= 20 + 34; z++) for (int x = -2; x <= 2; x++) {
            s.set(x, 0, z, Math.abs(x) == 2 ? block("violet_bricks") : block("polished_violet_rock"));
            s.set(x, -1, z, block("violet_bricks"));
            if (z % 6 == 0) for (int y = -2; y >= -16; y--) s.set(x, y, z, block("violet_bricks"));
            for (int y = 1; y <= 3; y++) s.set(x, y, z, AIR);
        }
    }

    /** The height of the mount's ground, so far out: three terraces and the top. */
    private static int up(double d) {
        return d < 6.6 ? 12 : d < 12 ? 7 : d < 17.6 ? 2 : 0;
    }

    private static void house(Site s, int cx, int g, int cz, int k) {
        if (Math.abs(cx) < 4 && cz > 0) return;
        int high = 3 + (int) (s.roll(k, 0, 251) * 2);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            if (up(AbyssMap.hypot(cx + x, cz + z)) != g) continue;
            boolean edge = Math.abs(x) == 2 || Math.abs(z) == 2;
            for (int y = 1; y <= high; y++) s.set(cx + x, g + y, cz + z, edge ? y == 2 && (x == 0 || z == 0) ? AIR : y == 1 && x == 0 && z == 2 ? AIR : block("whitewash") : AIR);
            for (int y = 0; y <= 2 - Math.abs(x); y++) s.set(cx + x, g + high + 1 + y, cz + z, block("violet_brick_slab"));
            s.set(cx + x, g + high + 1, cz + z, block("violet_bricks"));
            if (Math.abs(x) < 2) s.set(cx + x, g + high + 2, cz + z, Math.abs(x) == 0 ? block("violet_bricks") : half("violet_brick_slab", false));
        }
        if (k % 5 == 1) s.chest(cx, g + 1, cz, S, "yesod_house");
    }

    // ---- The dark country ----

    /** On the shelf under an island: black stairs that go up to nothing, and what lives in the walls. */
    private static void terrace(Site s) {
        int y0 = -(int) (s.i.thick() + 9) - 4;
        BlockState brick = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), cracked = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), chisel = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
        int off = 15;
        for (int tier = 0; tier < 4; tier++) for (int x = -9 + tier * 2; x <= 9 - tier * 2; x++) for (int z = -7 + tier; z <= 7 - tier; z++) {
            boolean stair = Math.abs(x) <= 1 && z > 0;
            for (int y = 0; y < 3; y++) s.set(x + off, y0 + tier * 3 + y, z, stair ? AIR : y == 2 && (Math.abs(x) == 9 - tier * 2 || Math.abs(z) == 7 - tier) ? chisel : s.roll(x * 9 + y, z, 260 + tier) < 0.2 ? cracked : brick);
        }
        for (int k = 0; k < 12; k++) {
            int z = 8 - k;
            for (int x = -1; x <= 1; x++) if (z > -4) {
                for (int y = 0; y < k; y++) s.set(x + off, y0 + y, z, brick);
                s.set(x + off, y0 + k, z, Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, s.face(N)));
            }
        }
        for (int[] at : new int[][] {{-7, 3, 5}, {7, 3, 5}, {-5, 6, -5}, {5, 6, -5}, {0, 12, -1}}) if (s.roll(at[0], at[2], 261) < 0.75) s.b.shulker(s.wx(at[0] + off, at[2]), s.y + y0 + at[1], s.wz(at[0] + off, at[2]), true);
        s.chest(2 + off, y0 + 12, -2, S, "yesod_terrace");
        // The way down to it: hanging steps round the island's stalk.
        double a = 0;
        for (int y = 0; y > y0; y--, a += 0.42) for (double r = 8.6; r <= 10.6; r += 0.5) s.set((int) Math.round(Math.cos(a) * r), y, (int) Math.round(Math.sin(a) * r), Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
        for (double r = 9; r < 17; r += 0.5) for (int w = -1; w <= 1; w++) s.set((int) Math.round(r), y0 - 1, w, brick);
    }

    // ---- Camps ----

    private static void camp(Site s) {
        pave(s, 9);
        // A round white house with a dome on it.
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) for (int y = 1; y <= 8; y++) {
            double d = AbyssMap.hypot(x, z), wide = y <= 4 ? 4.4 : Math.sqrt(Math.max(0, 19.4 - (y - 4) * (y - 4) * 1.35));
            if (d > wide) continue;
            boolean shell = d > wide - 1.15 || y == 8;
            s.set(x, y, z - 3, !shell ? AIR : y == 4 ? MoonMarkBlock.at(x + z - 3) : y < 4 ? block("whitewash") : block("violet_bricks"));
        }
        for (int y = 1; y <= 3; y++) for (int x = -1; x <= 1; x++) if (y < 3 || x == 0) s.set(x, y, 1, AIR);
        s.set(-4, 2, -3, AIR);
        s.set(4, 2, -3, AIR);
        s.chest(0, 1, -6, S, "yesod_camp");
        cot(s, -2, 1, -4, S);
        cot(s, 2, 1, -4, S);
        s.set(-2, 1, -2, half("polished_violet_rock_slab", true));
        s.table(-2, 2, -2, Tables.CAMP_TABLE);
        s.b.put(s.wx(2, -2), s.y + 1, s.wz(2, -2), Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP), "minecraft:barrel", t -> t.putString("LootTable", "darktorch:chests/yesod_camp_barrel"));
        s.set(0, 1, 0 - 3, block("vigil_lamp"));
        s.set(4, 1, 5, dial());
        s.set(-3, 1, 5, Blocks.CAMPFIRE.defaultBlockState());
        s.set(-5, 1, 5, log("horn", s.face(S).getAxis()));
        s.set(-3, 1, 7, log("horn", s.face(E).getAxis()));
    }

    // ---- Ordinary ground ----

    private static void plain(Site s) {
        double k = AbyssMap.unit(s.i.hash(), 270);
        if (AbyssMap.vault(s.i)) vault(s);
        else if (k < 0.3) colony(s, 0);
        else if (k < 0.5) {
            // A ring of standing stones, each with the crescent cut in it.
            int n = 7;
            for (int j = 0; j < n; j++) {
                double a = j / (double) n * Math.PI * 2, d = 13;
                int x = (int) Math.round(Math.cos(a) * d), z = (int) Math.round(Math.sin(a) * d), up = ground(s, x, z), high = 3 + (int) (s.roll(j, 0, 271) * 3);
                if (up > -50) for (int y = 1; y <= high; y++) s.set(x, up + y, z, y == high - 1 ? MoonMarkBlock.at(x + z) : block("violet_rock"));
            }
        } else if (k < 0.72) {
            // Violet crystal on the core, where there's no Moon to take it away.
            for (int j = 0; j < 26; j++) {
                int x = (int) (s.roll(j, 1, 272) * 9) - 4, z = (int) (s.roll(j, 2, 272) * 9) - 4, up = ground(s, x, z);
                if (up < -50 || AbyssMap.hypot(x, z) > 4.4) continue;
                BlockState at = s.b.get(s.wx(x, z), s.y + up + 1, s.wz(x, z));
                if (at.isAir()) s.set(x, up + 1, z, (s.roll(j, 3, 272) < 0.4 ? Blocks.AMETHYST_CLUSTER : s.roll(j, 3, 272) < 0.7 ? Blocks.LARGE_AMETHYST_BUD : Blocks.AMETHYST_BLOCK).defaultBlockState());
            }
        }
    }

    /** Two doors, one behind the other: moonstone, shut while the Moon is bright, and shadowstone, shut while it's dark. Only at the half are both open. */
    private static void vault(Site s) {
        BlockState sealed = AbyssBlocks.SEALED_VIOLET_ROCK.get().defaultBlockState(), moon = AbyssBlocks.MOONSTONE.get().defaultBlockState().setValue(MoonBlock.LIES, Moon.DOOR), dark = AbyssBlocks.SHADOWSTONE.get().defaultBlockState().setValue(MoonBlock.Dark.WHOLE, true);
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 9; z++) {
            boolean room = Math.abs(x) <= 2 && z >= -2 && z <= 2, way = Math.abs(x) <= 1 && z > 2 && z <= 7;
            for (int y = -1; y <= 6; y++) {
                boolean skin = Math.abs(x) == 4 || z == -4 || z == 7 || y == 5, body = Math.abs(x) <= 4 && z >= -4 && z <= 7;
                if (y == 0) s.set(x, y, z, Math.abs(x) == 5 || z == -5 || z == 9 ? block("violet_bricks") : room || way ? block("polished_violet_rock") : sealed);
                else if (y < 0) s.set(x, y, z, sealed);
                else if (!body || y == 6) s.set(x, y, z, y == 6 && body && (Math.abs(x) == 4 || z == -4 || z == 7) && (x + z & 1) == 0 ? block("violet_brick_slab") : AIR);
                else if (way && y <= 3) s.set(x, y, z, z == 6 ? moon : z == 4 ? dark : AIR);
                else if (room && y <= 4) s.set(x, y, z, AIR);
                else s.set(x, y, z, !skin ? sealed : y == 4 && Math.floorMod(x + z, 3) == 0 ? MoonMarkBlock.at(x + z) : sealed);
            }
        }
        // Buttresses, and the half Moon rising out of the roof.
        for (int z : new int[] {-4, 0, 3, 7}) for (int side = -5; side <= 5; side += 10) for (int y = 1; y <= 5; y++) s.set(side, y, z, y == 5 ? block("violet_brick_slab") : block("violet_bricks"));
        for (int x = -3; x <= 3; x += 6) for (int y = 1; y <= 4; y++) s.set(x, y, -5, y == 4 ? block("violet_brick_slab") : block("violet_bricks"));
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = 0; y <= 3; y++) if (Math.sqrt(x * x + z * z + y * y) < 3.4) s.set(x, 6 + y, z, block(z < 0 ? "polished_violet_rock" : "whitewash"));
        // Beside the way in, the hours it opens: a dial stopped at each of the halves.
        for (int side = -1; side <= 1; side += 2) {
            s.set(side * 3, 1, 8, AbyssBlocks.MOON_DIAL.get().defaultBlockState().setValue(MoonDialBlock.PHASE, side < 0 ? 2 : 6));
            s.set(side * 2, 1, -2, block("ivory"));
            s.set(side * 2, 2, -2, Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
        }
        s.chest(0, 1, -2, S, "yesod_vault");
    }

    /** Hermit crabs, drawn into their stones and level with the ground. */
    private static void colony(Site s, int off) {
        double a0 = s.roll(0, off, 273) * Math.PI * 2;
        for (int k = 0; k < 9; k++) {
            double a = a0 + (s.roll(k, 1, 273) - 0.5) * 1.2, d = s.i.r() * (0.45 + 0.25 * s.roll(k, 2, 273));
            int x = (int) Math.round(Math.cos(a) * d), z = (int) Math.round(Math.sin(a) * d), up = ground(s, x, z);
            if (up > -50) s.set(x, up, z, block("hermit_crab_shell"));
        }
    }

    // ---- The lowland ----

    /** How far apart what the tide covers lies. */
    static final int LOWS = 170, LOW_REACH = 46;

    enum Low { WRECK, RIBS, COLONY, STONES }

    /** Something lying on the lowland. */
    record Find(Low kind, long x, long z, double turn, long hash) {}

    static Find find(AbyssMap map, long ix, long iz) {
        long h = AbyssMap.mix(map.seed() ^ 0x4C6F77L, ix, 9, iz);
        double k = AbyssMap.unit(h, 0);
        long x = (long) ((ix + AbyssMap.range(h, 1, 0.3, 0.7)) * LOWS), z = (long) ((iz + AbyssMap.range(h, 2, 0.3, 0.7)) * LOWS);
        for (Hearts.Heart heart : map.hearts.touching(x, z, x, z)) if (AbyssMap.hypot(heart.x() - x, heart.z() - z) < YesodLand.WELL + LOW_REACH + 14) return null;
        return new Find(k < 0.34 ? Low.WRECK : k < 0.46 ? Low.RIBS : k < 0.74 ? Low.COLONY : Low.STONES, x, z, AbyssMap.unit(h, 3) * Math.PI * 2, h);
    }

    static void lows(Builder b) {
        for (long ix = Math.floorDiv(b.vx - LOW_REACH, LOWS); ix <= Math.floorDiv(b.vx + 16 + LOW_REACH, LOWS); ix++) for (long iz = Math.floorDiv(b.vz - LOW_REACH, LOWS); iz <= Math.floorDiv(b.vz + 16 + LOW_REACH, LOWS); iz++) {
            Find f = find(b.map, ix, iz);
            if (f == null || f.x + LOW_REACH < b.vx || f.x - LOW_REACH > b.vx + 16 || f.z + LOW_REACH < b.vz || f.z - LOW_REACH > b.vz + 16) continue;
            switch (f.kind) {
                case WRECK -> wreck(b, f);
                case RIBS -> ribs(b, f);
                case COLONY -> {
                    for (int k = 0; k < 16; k++) {
                        long x = f.x + (long) (AbyssMap.unit(f.hash, 20 + k) * 22) - 11, z = f.z + (long) (AbyssMap.unit(f.hash, 40 + k) * 22) - 11;
                        b.put(x, YesodLand.low(b.map, x + 0.5, z + 0.5), z, block("hermit_crab_shell"));
                    }
                }
                case STONES -> {
                    for (int k = 0; k < 11; k++) {
                        double a = f.turn + k * 0.57, d = 3 + k * 1.7;
                        long x = f.x + Math.round(Math.cos(a) * d), z = f.z + Math.round(Math.sin(a) * d);
                        int g = YesodLand.low(b.map, x + 0.5, z + 0.5), high = 2 + (int) (AbyssMap.unit(f.hash, 60 + k) * 6);
                        for (int y = 1; y <= high; y++) b.put(x, g + y, z, y == high ? MoonMarkBlock.at(x + z) : block("violet_rock"));
                    }
                }
            }
        }
    }

    /** A ship lying over on her side, where the water put her down. */
    private static void wreck(Builder b, Find f) {
        double c = Math.cos(f.turn), n = Math.sin(f.turn), tip = 0.55, tc = Math.cos(tip), tn = Math.sin(tip);
        int g = YesodLand.low(b.map, f.x + 0.5, f.z + 0.5);
        for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
            double dx = x - f.x, dz = z - f.z, along = dx * c + dz * n, side = -dx * n + dz * c;
            if (Math.abs(along) > 19 || Math.abs(side) > 13) continue;
            for (int y = -3; y < 13; y++) {
                double u = side * tc + (y - 1) * tn, v = -side * tn + (y - 1) * tc, t = along / 18, beam = 5.4 * Math.sqrt(Math.max(0, 1 - t * t * (t > 0 ? 1 : 0.55))), keel = -1 + Math.pow(Math.abs(t), 3) * 4.5;
                double hull = beam * Math.pow(Math.clamp((v - keel) / 6.5, 0, 1), 0.45);
                boolean broken = AbyssMap.noise(f.hash + 1, along / 4 + 30, (v + side) / 4 + 30) > 0.7;
                if (v < keel || v > 6 + (Math.abs(t) > 0.72 ? 1.5 : 0) || Math.abs(u) > hull + 0.2) continue;
                boolean plank = Math.abs(u) > hull - 1.15 || v < keel + 1.1, rib = Math.floorMod((int) Math.floor(along), 4) == 0 && Math.abs(u) > hull - 2, deck = Math.abs(v - 4) < 0.55 && Math.abs(along) > 5;
                if (rib && !(broken && v > 3)) b.put(x, g + y, z, block("stripped_laurelwood_log"));
                else if ((plank || deck) && !broken) b.put(x, g + y, z, block("laurelwood_planks"));
                else if (!plank) b.put(x, g + y, z, v < keel + 2 + AbyssMap.noise(f.hash + 2, x / 4.0, z / 4.0) ? block("violet_silt") : AIR);
            }
            // The mast lies over with her.
            if (Math.abs(along - 1) < 0.8) for (int y = 0; y < 16; y++) {
                double u = side * tc + (y - 1) * tn, v = -side * tn + (y - 1) * tc;
                if (Math.abs(u) < 0.72 && v > 0 && v < 17) b.put(x, g + y, z, block("laurelwood_log"));
            }
        }
        long cx = f.x + Math.round(-c * 8), cz = f.z + Math.round(-n * 8);
        for (int y = 9; y > -4; y--) if (b.inside(cx, cz) && !b.get(cx, g + y - 1, cz).isAir() && b.get(cx, g + y, cz).isAir() && y < 5) {
            b.chest(cx, g + y, cz, Direction.fromYRot(Math.toDegrees(f.turn)), "yesod_wreck");
            break;
        }
    }

    /** What the tide leaves sometimes: a rib cage with room in it for a ship. */
    private static void ribs(Builder b, Find f) {
        double c = Math.cos(f.turn), n = Math.sin(f.turn);
        BlockState bone = Blocks.BONE_BLOCK.defaultBlockState();
        for (int k = -9; k <= 9; k++) {
            double t = k / 9.0, high = 17 * Math.sqrt(Math.max(0.08, 1 - t * t * 0.86)), wide = high * 0.62, along = k * 4, bend = Math.sin(k * 0.21 + 1) * 5;
            long sx = f.x + Math.round(c * along - n * bend), sz = f.z + Math.round(n * along + c * bend);
            int g = YesodLand.low(b.map, f.x + 0.5, f.z + 0.5) - 2;
            // The spine, half sunk, and a pair of ribs to each bone of it.
            for (int d = -1; d <= 1; d++) for (int e = -1; e <= 1; e++) for (int y = -1; y <= 1; y++) if (Math.abs(d) + Math.abs(e) + Math.abs(y) < 3) b.put(sx + d, g + y, sz + e, bone);
            for (int side = -1; side <= 1; side += 2) for (double a = 0; a <= 1; a += 0.02) {
                if (a > 0.55 + 0.42 * AbyssMap.unit(f.hash, 90 + k * 2 + side)) break;
                double out = Math.sin(a * Math.PI * 0.93) * wide, up = (1 - Math.cos(a * Math.PI * 0.93)) * high * 0.5;
                long x = Math.round(sx - n * out * side), z = Math.round(sz + c * out * side);
                b.put(x, g + (int) Math.round(up), z, bone);
                if (a < 0.5) b.put(x, g + (int) Math.round(up) + 1, z, bone);
            }
        }
        // The skull, and something lodged in the jaw.
        double along = 44;
        long hx = f.x + Math.round(c * along), hz = f.z + Math.round(n * along);
        int g = YesodLand.low(b.map, f.x + 0.5, f.z + 0.5) - 1;
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) for (int y = 0; y <= 8; y++) {
            double l = x * c + z * n, w = -x * n + z * c, long1 = l / 6.5, wide = w / (4.4 - l * 0.28), up = (y - 3) / (l > 1 ? 2.6 : 4.2), d = long1 * long1 + wide * wide + up * up;
            if (d > 1 || d < 0.52) continue;
            boolean eye = l > -3 && l < 0.5 && y > 3 && y < 6 && Math.abs(w) > 2;
            if (!eye && !(y > 1 && y < 3 && l > 1)) b.put(hx + x, g + y, hz + z, bone);
        }
        b.chest(hx, g + 1, hz, Direction.NORTH, "yesod_ribs");
    }

    // ---- The Pit ----

    static final int PIT = YesodLand.LOW + 44;

    /** Joseph was thrown into one: "the pit was empty, there was no water in it." It's there for the three darkest phases, and no others. */
    static void pits(Builder b) {
        for (long hx = Math.floorDiv(b.vx - 700, Hearts.CELL); hx <= Math.floorDiv(b.vx + 700, Hearts.CELL); hx++) for (long hz = Math.floorDiv(b.vz - 700, Hearts.CELL); hz <= Math.floorDiv(b.vz + 700, Hearts.CELL); hz++) {
            long[] at = AbyssMap.pit(b.map.hearts.at(hx, hz));
            if (at[0] + 30 < b.vx || at[0] - 30 > b.vx + 16 || at[1] + 30 < b.vz || at[1] - 30 > b.vz + 16) continue;
            BlockState dark = AbyssBlocks.SHADOWSTONE.get().defaultBlockState().setValue(MoonBlock.Dark.WHOLE, true);
            for (long x = b.vx; x < b.vx + 16; x++) for (long z = b.vz; z < b.vz + 16; z++) {
                int dx = (int) (x - at[0]), dz = (int) (z - at[1]), out = Math.max(Math.abs(dx), Math.abs(dz));
                if (out > 27) continue;
                int down = out > 20 ? 0 : Math.min(17, 20 - out);
                for (int y = 0; y <= down; y++) b.put(x, PIT - y, z, y == down || out > 25 && y < 2 ? dark : AIR);
                for (int y = 1; y <= 2; y++) b.put(x, PIT - down - y, z, dark);
                // Every fourth step carries on up as a fin, so the stairs come in flights.
                int along = Math.abs(dx) >= Math.abs(dz) ? Math.abs(dz) : Math.abs(dx);
                if (out <= 20 && down < 17 && along % 6 == 5) b.put(x, PIT - down + 1, z, dark);
                if (out == 27 && (Math.abs(dx) + Math.abs(dz)) % 4 == 0) b.put(x, PIT + 1, z, dark);
            }
            b.put(at[0], PIT - 16, at[1], Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState());
            b.chest(at[0], PIT - 15, at[1], Direction.SOUTH, "yesod_pit");
        }
    }
}
