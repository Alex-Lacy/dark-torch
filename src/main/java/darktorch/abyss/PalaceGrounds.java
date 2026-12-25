package darktorch.abyss;

import static darktorch.abyss.AbyssMap.hypot;
import static darktorch.abyss.AbyssMap.noise;
import static darktorch.abyss.AbyssMap.unit;
import static darktorch.abyss.AbyssSites.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The King of Tithes has more palaces than one, and he didn't build the same one twice. Round the same throne hall there's a walled one with towers
 * ({@link Palace}'s own), a round one with an open colonnade and domes, and one that goes up in steps with gardens on them. The same frame as Palace's.
 */
final class PalaceGrounds {
    static final int WALLED = 0, ROUND = 1, STEPPED = 2;

    private final Palace p;
    private final long h;
    private final int plan;
    private final BlockState air = Blocks.AIR.defaultBlockState(), water = Blocks.WATER.defaultBlockState(), falls = water.setValue(LiquidBlock.LEVEL, 8), lip = water.setValue(LiquidBlock.LEVEL, 1),
            carpet = block("dew_moss_carpet"), blossom = block("mercy_blossom"), leaves = block("mercy_leaves");
    private final Palace.Tower high;

    PalaceGrounds(Palace p, int plan) {
        this.p = p;
        this.plan = plan;
        h = p.h;
        int side = unit(h, 320) < 0.5 ? -1 : 1;
        high = plan == STEPPED ? new Palace.Tower(side * 44, 53, 7, 57, 5, -side, 0, false) : null;
    }

    /** How far across and back from the middle anything stands. */
    int wide() {
        return plan == ROUND ? 66 : 68;
    }

    int back() {
        return 82;
    }

    /** What stands at a place outside the hall and its terrace, or null to leave it as it is. */
    BlockState at(int x, int y, int z) {
        return plan == ROUND ? round(x, y, z) : stepped(x, y, z);
    }

    void furnish(AbyssSites.Site s) {
        for (int k = 0; k < 6; k++) {
            boolean sure = (k + (int) (unit(h, 302) * 6)) % 6 < 3;
            if (!sure && unit(h, 303 + k) >= 0.5) continue;
            if (plan == STEPPED) {
                int side = k < 3 ? -1 : 1;
                s.chest(side * DEEP, 1, VAULTS[k % 3], side < 0 ? Direction.EAST : Direction.WEST, "chesed_palace");
            } else if (k < DOMES) {
                // At the back of each dome's floor, facing the door.
                int[] c = dome(k);
                double dx = c[0], dz = c[1] - MIDDLE, d = hypot(dx, dz);
                s.chest(c[0] + (int) Math.round(dx / d * 5), 1, c[1] + (int) Math.round(dz / d * 5), Direction.getApproximateNearest((float) -dx, 0, (float) -dz), "chesed_palace");
            }
        }
    }

    // ---- The round palace ----

    /** The middle of everything is the middle of the hall. The colonnade stands between these two, and the moat outside it. */
    private static final int MIDDLE = 14, INNER = 48, OUTER = 54, MOAT = 59, BANK = 64, ROW = 50, DOMES = 5;

    /** Domed rooms on the ring, all the way round from one side of the gate to the other. */
    private static int[] dome(int k) {
        double a = Math.PI * 2 * (k + 1) / (DOMES + 1);
        return new int[] {(int) Math.round(Math.sin(a) * 51), (int) Math.round(MIDDLE - Math.cos(a) * 51)};
    }

    private BlockState round(int x, int y, int z) {
        int a = Math.abs(x), dz = z - MIDDLE;
        double d = hypot(x, dz);
        BlockState s;
        if ((s = arch(x, y, z)) != null) return s;
        for (int k = 0; k < DOMES; k++) {
            int[] c = dome(k);
            if (Math.abs(x - c[0]) <= 9 && Math.abs(z - c[1]) <= 9 && (s = domed(k, x, y, z, x - c[0], z - c[1])) != null) return s;
        }
        double turned = Math.atan2(x, -dz) / (Math.PI * 2);
        if (d > INNER - 1.5 && d < OUTER + 1.5) return colonnade(x, y, z, d, turned);
        if (y == 0) return pavement(x, z, a, d, turned);
        if (d >= OUTER && d < BANK + 1) return y == 1 && Math.abs(d - (BANK + 0.2)) < 0.7 && a > 5 && p.roll(x, 1, z, 30) > 0.15 ? p.slab : y < 14 ? air : null;
        if (d >= BANK) {
            // Before the gate, an avenue of columns.
            if (a == 6 && z < 0 && Math.floorMod(z, 6) == 0) {
                int up = p.roll(x, 3, z, 31) < 0.6 ? 9 : 1 + (int) (p.roll(x, 4, z, 31) * 6);
                return y <= up ? AbyssBlocks.soaked(up == 9 ? AbyssBlocks.column(y - 1, 8) : AbyssBlocks.brokenColumn(y - 1, up - 1), y - 1) : null;
            }
            return null;
        }
        // Clipped trees in the lawn, one to a sector.
        for (int k = 0; k < 16; k++) {
            double t = Math.PI * 2 * (k + 0.5) / 16;
            int tx = (int) Math.round(Math.sin(t) * 40), tz = (int) Math.round(MIDDLE - Math.cos(t) * 40);
            if (!pool(t / (Math.PI * 2)) && Math.abs(x - tx) <= 2 && Math.abs(z - tz) <= 2 && (s = p.growing(x - tx, y, z - tz, 500 + k)) != null) return s;
        }
        return y < 12 ? air : null;
    }

    /** Along each side of the hall the lawn is water. Turns are counted from the gate. */
    private static boolean pool(double turned) {
        double t = Math.abs(turned - Math.floor(turned + 0.5));
        return t > 0.16 && t < 0.34;
    }

    private BlockState pavement(int x, int z, int a, double d, double turned) {
        if (d >= MOAT && d < BANK) {
            boolean bridge = a <= 4 && z < 0 || Math.abs(z - MIDDLE) <= 2;
            return bridge ? a == 4 && z < 0 || Math.abs(z - MIDDLE) == 2 && z != MIDDLE ? p.base : p.polished : water;
        }
        if (d >= MOAT - 1 && d < BANK + 1) return p.polished;
        if (d >= BANK) return a <= 5 && z < 0 ? a == 5 ? p.base : (x + z & 1) == 0 ? p.polished : p.marble : null;
        if (a <= 4 && z < 0) return a == 4 ? p.base : a == 0 && Math.floorMod(z, 4) == 0 ? p.marble : p.polished;
        if (d >= 35 && d < 45) {
            boolean kerb = d < 36 || d >= 44;
            // Sixteen spokes of dark stone cross the lawn.
            double spoke = Math.abs(turned * 16 - Math.rint(turned * 16)) / 16 * Math.PI * 2 * d;
            if (spoke < 0.75) return p.base;
            return kerb ? p.polished : pool(turned) ? water : p.moss;
        }
        if (noise(h + 12, x / 8.0, z / 8.0) > 0.7) return p.moss;
        return ((int) Math.floor(d) & 3) == 0 ? p.base : p.roll(x, 0, z, 4) < 0.5 ? p.marble : p.polished;
    }

    /** Two rings of columns with a flat roof on them, open to both sides. In places it has come down. */
    private BlockState colonnade(int x, int y, int z, double d, double turned) {
        if (Math.abs(x) <= 12 && z < 0) return y == 0 ? pavement(x, z, Math.abs(x), d, turned) : y < 14 ? air : null;
        if (y == 0) return d < INNER - 0.5 || d > OUTER + 0.5 ? p.base : Math.abs(d - 51) < 0.8 ? p.base : p.polished;
        double down = noise(h + 40, Math.sin(turned * Math.PI * 2) * 7, Math.cos(turned * Math.PI * 2) * 7);
        boolean gone = down > 0.63;
        int k = (int) Math.rint(turned * ROW);
        for (int r = INNER; r <= OUTER; r += OUTER - INNER) {
            double t = Math.PI * 2 * k / ROW;
            if (x != (int) Math.round(Math.sin(t) * r) || z != (int) Math.round(MIDDLE - Math.cos(t) * r) || y > 10) continue;
            if (!gone) return AbyssBlocks.soaked(AbyssBlocks.column(y - 1, 9), y - 1);
            int up = 1 + (int) (p.roll(k, r, 0, 32) * 7);
            return y <= up ? AbyssBlocks.soaked(AbyssBlocks.brokenColumn(y - 1, up - 1), y - 1) : air;
        }
        if (gone) return y == 1 && p.roll(x, 1, z, 33) < 0.05 ? AbyssBlocks.fallenColumn(p.roll(x, 2, z, 33) < 0.5 ? Direction.Axis.X : Direction.Axis.Z) : y < 14 ? air : null;
        boolean beam = Math.abs(d - INNER) <= 1 || Math.abs(d - OUTER) <= 1;
        if (y == 11) return beam ? p.polished : p.roll(x, y, z, 34) < 0.02 ? p.drop.setValue(PalaceLights.Drop.HANGING, true) : air;
        if (y == 12) return beam ? p.carved : p.marble;
        if (y == 13) return Math.abs(d - INNER) < 0.6 || Math.abs(d - OUTER) < 0.6 ? p.polished : air;
        return y < 11 ? air : null;
    }

    /** The gate stands by itself: nothing joins it, and nothing could be kept out by it. */
    private BlockState arch(int x, int y, int z) {
        int a = Math.abs(x), in = Math.abs(z + 37);
        if (a > 12 || in > 5 || y == 0 || y > 25) return null;
        // Cloths down the front of both legs.
        if (z == -41 && a >= 7 && a <= 9 && y <= 17 && y >= 4 + (int) (p.roll(x, 1, z, 7) * 3)) return p.cloth(17 - y, a - 8, 14);
        if (y >= 20) {
            // On top, a row of points like a crown's.
            int off = Math.abs(a % 6 - 3), up = 20 + (3 - off) * 2 - (off > 0 ? 1 : 0);
            return y == 20 && in <= 4 ? p.polished : in == 3 && a <= 12 && y <= up ? y == up ? p.marble : p.polished : null;
        }
        if (in > 3) return in == 4 && a <= 12 && a >= 5 && (y <= 2 || y == 19) ? y == 19 ? p.carved : p.base : null;
        int open = y <= 9 ? 4 : y == 10 ? 3 : y == 11 ? 3 : y == 12 ? 2 : y == 13 ? 0 : -1;
        if (a <= open) return a == 0 && y == 13 && in == 0 ? p.drop.setValue(PalaceLights.Drop.HANGING, true) : air;
        if (in == 3 && (a == 5 || a == 11) && y > 2 && y < 18) return AbyssBlocks.column(y - 3, 14);
        if (in == 3 && a <= open + 1) return p.carved;
        if (in == 3 && a <= 4 && y >= 14 && y < 19) return p.emblem(a, y - 14);
        return a == 12 ? null : y == 14 || y == 18 ? p.polished : p.wall(x, y, z, 0);
    }

    /** A round room under a dome with a hole in the top, for the rain to come in by. */
    private BlockState domed(int k, int x, int y, int z, int dx, int dz) {
        double d = hypot(dx, dz), tx = -(x - dx), tz = MIDDLE - (z - dz), n = hypot(tx, tz);
        if (d > 9) return null;
        if (y == 0) return d < 1.5 ? p.carved : d < 3 ? p.base : d > 7.5 ? p.base : (dx + dz & 1) == 0 ? p.polished : p.marble;
        double ahead = (dx * tx + dz * tz) / n, aside = Math.abs(dx * tz - dz * tx) / n, turned = Math.atan2(dz, dx) / (Math.PI * 2) + 0.5;
        boolean rib = Math.abs(turned * 8 - Math.rint(turned * 8)) < 0.12;
        if (y <= 9) {
            if (d > 7.6) return y < 14 ? d < 8.6 && rib && y <= 8 ? p.pillar : air : null;
            if (d > 6.5) {
                // A door toward the hall, and one along the colonnade at each side.
                if (aside <= 1.4 && ahead > 0 && y <= 4 || Math.abs(ahead) <= 1.4 && y <= 4) return air;
                if (y >= 5 && y <= 7 && Math.abs(turned * 8 + 0.5 - Math.rint(turned * 8 + 0.5)) < 0.09) return darktorch.king.King.WINDOW.get().defaultBlockState().setValue(darktorch.king.HallWindowBlock.LIT, true);
                return y == 9 ? p.polished : p.wall(x, y, z, 0);
            }
            return inside(k, x, y, z, d, ahead, aside, turned);
        }
        double shell = hypot(d, y - 10);
        if (y == 10 && d > 6.5 && d <= 8.6) return p.polished;
        if (y == 11 && d > 7.6 && d <= 8.6) return (x + z & 1) == 0 ? p.polished : null;
        if (d < 1.6 && y > 15) return y > 18 ? null : air;
        if (shell <= 7.6 && shell > 6.6) return rib ? p.polished : p.marble;
        if (y == 18 && d >= 1.6 && d < 2.8) return p.carved;
        return shell <= 6.6 ? air : null;
    }

    private BlockState inside(int k, int x, int y, int z, double d, double ahead, double aside, double turned) {
        boolean back = ahead < 1.5 && Math.abs(ahead) > 1.6, left = p.roll(x, 5, z, 35) > 0.2;
        if (y > 4) return air;
        // Whatever the rain has filled, under the hole.
        if (d < 2.6) return k == 1 || k == 3 ? y == 1 ? d > 1.6 ? p.slab : water : air : y == 1 && d < 1 ? p.polished : y == 2 && d < 1 ? p.carved : air;
        if (!back) return air;
        return switch ((k + (int) (unit(h, 321) * 5)) % 5) {
            case 0 -> d > 5.4 && y <= 3 && aside > 1.5 && left ? Blocks.BOOKSHELF.defaultBlockState() : air;
            case 1 -> d > 4.6 && d < 5.6 && y == 1 && aside > 1.5 && left ? block("mercywood_slab") : air;
            case 2 -> d > 4.4 && y == 1 && aside > 1.5 && Math.floorMod(x, 3) != 0 && left ? Math.floorMod(x, 3) == 1 ? p.white : p.pale : air;
            case 3 -> d > 5.2 && y == 1 && aside > 1.5 && (x + z & 1) == 0 && left ? Blocks.DECORATED_POT.defaultBlockState() : air;
            default -> d > 5.2 && y == 1 && aside > 1.5 && left && (x + z) % 3 == 0 ? p.candles(x, z) : air;
        };
    }

    // ---- The stepped palace ----

    private static final int STEP = 5, DEEP = 43;
    private static final int[] VAULTS = {-10, 0, 32};
    /** Where water comes down the steps at each side, and where the stairs go up. */
    private static final int WATER_A = 8, WATER_B = 24, STAIR = 16;

    /** How many steps up the ground is here. The sides and the back rise away from the hall, and the sides come down again toward the road. */
    private static int tier(int x, int z) {
        int a = Math.abs(x);
        if (a > 65 || z > 80 || hypot(x, z) > 83) return 0;
        int side = a < 30 ? 0 : (a - 30) / 9 + 1, back = z < 50 ? 0 : (z - 50) / 8 + 1;
        if (z < -20) side = Math.min(side, z < -56 ? 0 : (z + 56) / 9);
        return Math.min(4, Math.max(side, back));
    }

    private BlockState stepped(int x, int y, int z) {
        int a = Math.abs(x);
        BlockState s = p.tower(high, x, y, z);
        if (s != null) return s;
        int k = tier(x, z), top = k * STEP;
        // Which way is up from here, and how far in from the last edge: along the sides it's across, and along the back it's away.
        boolean side = z < 50, straight = side ? a >= 30 && z >= -20 : a < 30;
        int in = side ? (a - 30) % 9 : (z - 50) % 8, along = side ? z : x;
        boolean channel = straight && (side ? z == WATER_A || z == WATER_B : a == 10), stair = straight && (side ? Math.abs(z - STAIR) <= 1 : a <= 1);
        if (k == 0) {
            if (y > 0 && y <= STEP && spills(x, z)) return y == STEP ? lip : falls;
            return ground(x, y, z);
        }
        if (stair && in < STEP) {
            int step = top - STEP + in + 1;
            if (y == step) return block(Math.abs(side ? z - STAIR : x) == 1 ? "palace_marble_stairs" : "mercystone_brick_stairs").setValue(StairBlock.FACING, side ? x < 0 ? Direction.WEST : Direction.EAST : Direction.SOUTH);
            if (y > step) return y <= top + 3 ? air : null;
        }
        if (y < top) {
            BlockState v = vault(x, y, z, a);
            return v != null ? v : edge(x, z, k) ? face(x, y, z, k, along) : p.base;
        }
        boolean edge = edge(x, z, k);
        if (y == top) return channel ? water : edge ? p.polished : bed(x, z, k) ? p.moss : (x + z & 1) == 0 ? p.polished : p.marble;
        if (spills(x, z) && tier(x, z) < 4 && y <= top + STEP) return y == top + STEP ? lip : falls;
        if (channel) return null;
        if (y == top + 1 && edge) return stair ? null : Math.floorMod(along, 6) == 0 ? p.polished : p.slab;
        if (y == top + 2 && edge && Math.floorMod(along, 12) == 0 && !stair) return p.roll(x, 2, z, 36) < 0.5 ? p.drop : p.slab;
        // What grows over the edge above and hangs down the wall.
        if (!stair && above(x, z, k) && !spills(x, z)) {
            int from = top + STEP + 1, hang = (int) (noise(h + 41, x / 3.0, z / 3.0) * 9) - 2;
            if (y <= from && y > from - hang && y > top) return leaves;
        }
        // A row of clipped trees along every step, and flowers between them.
        int row = side ? 30 + (k - 1) * 9 + 5 : 50 + (k - 1) * 8 + 5, at = Math.floorDiv(along + 5, 10) * 10;
        boolean tree = straight && Math.abs(at - (side ? STAIR : 0)) > 4 && Math.abs(at - (side ? WATER_A : 10)) > 2 && (side ? Math.abs(at - WATER_B) > 2 : at != -10) && p.roll(at, k, side ? 1 : 2, 37) < 0.75;
        if (tree) {
            BlockState g = p.growing((side ? a : z) - row, y - top, along - at, 900 + at * 8 + k * 2 + (x < 0 ? 1 : 0));
            if (g != null) return g;
        }
        if (y == top + 1 && bed(x, z, k)) return p.roll(x, 1, z, 38) < 0.25 ? blossom : p.roll(x, 1, z, 39) < 0.4 ? carpet : null;
        return null;
    }

    private static boolean edge(int x, int z, int k) {
        return tier(x + 1, z) < k || tier(x - 1, z) < k || tier(x, z + 1) < k || tier(x, z - 1) < k;
    }

    /** True at the foot of the next step up. */
    private static boolean above(int x, int z, int k) {
        return tier(x + 1, z) > k || tier(x - 1, z) > k || tier(x, z + 1) > k || tier(x, z - 1) > k;
    }

    /** Just inside the parapet, and along the foot of the wall. */
    private static boolean bed(int x, int z, int k) {
        return !edge(x, z, k) && (edge(x + 1, z, k) || edge(x - 1, z, k) || edge(x, z + 1, k) || edge(x, z - 1, k) || above(x, z, k));
    }

    /** True where a channel on the step above comes over its edge. */
    private static boolean spills(int x, int z) {
        int a = Math.abs(x);
        return (z == WATER_A || z == WATER_B) && a >= 29 && (a - 29) % 9 == 0 && a < 57 || a == 10 && z >= 49 && (z - 49) % 8 == 0 && z < 74;
    }

    private BlockState face(int x, int y, int z, int k, int along) {
        int up = Math.floorMod(y - 1, STEP);
        if (Math.floorMod(along, 6) == 0) return p.pillar;
        return up == STEP - 2 ? p.polished : up == 0 ? p.base : p.wall(x, y + 4, z, 0);
    }

    /** Low rooms under the steps at each side, with doors to the court. */
    private BlockState vault(int x, int y, int z, int a) {
        if (y < 1 || y > 4 || a < 30 || a > DEEP + 1) return null;
        for (int n = 0; n < VAULTS.length; n++) {
            int in = z - VAULTS[n], far = Math.abs(in);
            if (far > 4) continue;
            if (a == 30) return far <= 1 && y <= 3 ? air : far <= 2 ? p.carved : null;
            if (far == 4 || a == DEEP + 1) return p.brick;
            // The roof comes down at the sides.
            if (y == 4 && far == 3) return block("mercystone_brick_stairs").setValue(StairBlock.FACING, in < 0 ? Direction.NORTH : Direction.SOUTH).setValue(StairBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP);
            boolean left = p.roll(x, 6, z, 40) > 0.25;
            int which = (n + (x < 0 ? 0 : 3) + (int) (unit(h, 322) * 6)) % 6;
            if (y == 1 && far == 3 && a > 31 && left) switch (which) {
                case 0 -> { return a % 2 == 0 ? Blocks.BARREL.defaultBlockState() : air; }
                case 1 -> { return a % 4 < 2 ? a % 4 == 0 ? p.white : p.pale : air; }
                case 2 -> { return a % 3 == 0 ? Blocks.DECORATED_POT.defaultBlockState() : air; }
                case 3 -> { return a % 5 != 0 ? Blocks.BOOKSHELF.defaultBlockState() : air; }
                case 4 -> { return a % 3 == 0 ? Blocks.CAULDRON.defaultBlockState() : a % 3 == 1 ? p.plank : air; }
                default -> { return a % 4 == 0 ? p.candles(x, z) : air; }
            }
            if (y == 2 && far == 3 && a > 31 && left && which == 3 && a % 5 != 0) return p.roll(x, 7, z, 40) < 0.6 ? Blocks.BOOKSHELF.defaultBlockState() : air;
            if (y == 4 && in == 0 && a % 6 == 0) return p.drop.setValue(PalaceLights.Drop.HANGING, true);
            return air;
        }
        return null;
    }

    /** Between the steps: two long pools up to the hall's stair, with trees beside them, and a low rail along the front of it all. */
    private BlockState ground(int x, int y, int z) {
        int a = Math.abs(x);
        if (z < -61 || a > 65) return a <= 4 && z < 0 && y == 0 ? p.paving(x, z) : null;
        if (z <= -58) {
            if (z != -59 || a <= 5) return y == 0 ? p.paving(x, z) : y < 12 ? air : null;
            if (y == 0) return p.base;
            boolean post = Math.floorMod(a, 7) == 6;
            if (a == 6 && y <= 7) return AbyssBlocks.column(y - 1, 6);
            if (a == 6 && y == 8) return p.drop;
            return y == 1 ? p.polished : y == 2 ? post ? p.polished : p.slab : y == 3 && post ? p.slab : null;
        }
        if (hypot(x, z) > 83 || z > 49 && a > 29) return null;
        if (y == 0) {
            if (a >= 9 && a <= 16 && z >= -54 && z <= -25) return a == 9 || a == 16 || z == -54 || z == -25 ? p.base : water;
            // The water off the steps runs to a gutter along the foot of them.
            if (a == 29 && z >= -10 && z <= 46 || z == 49 && a <= 12) return spills(x, z) || a == 29 && z >= WATER_A && z <= WATER_B || z == 49 && a <= 10 ? water : p.base;
            return p.paving(x, z);
        }
        if (a >= 18 && a <= 22 && z >= -56 && z <= -20) {
            int at = Math.floorDiv(z + 4, 9) * 9;
            BlockState g = p.growing(a - 20, y, z - at, 700 + at * 2 + (x < 0 ? 1 : 0));
            if (g != null) return g;
        }
        return y < 12 ? air : null;
    }
}
