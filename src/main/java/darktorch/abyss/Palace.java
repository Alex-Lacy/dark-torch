package darktorch.abyss;

import static darktorch.abyss.AbyssMap.mix;
import static darktorch.abyss.AbyssMap.noise;
import static darktorch.abyss.AbyssMap.unit;
import static darktorch.abyss.AbyssSites.block;

import darktorch.DarkFluids;
import darktorch.king.King;
import darktorch.king.ThroneHall;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * A palace of the King of Tithes, on a great island of its own in Chesed (abyss-chesed-spec.md section 10.2). One straight way runs
 * from the brink through the gatehouse and the forecourt, up a stair, and through the hall's gate to the throne. The throne hall is
 * {@link ThroneHall}'s; everything round it is here.
 *
 * <p>In its own frame x runs across, y up from the paving (0), and z from the gate (low) to the back. What stands at a place depends
 * on nothing but that place and the island, so each chunk works out its own columns.
 */
final class Palace {
    /** How far out the ground is level, how high anything reaches, and where the curtain wall runs. */
    static final double LEVEL = 86;
    static final int HIGH = 66, SIDE = 44, END = 60;
    /** The hall's near corner. Its floor is level with the top of the terrace. */
    static final BlockPos HALL = new BlockPos(-12, 4, -8);
    private static final int HALL_BACK = HALL.getZ() + ThroneHall.LONG - 1, HALL_TOP = HALL.getY() + ThroneHall.HIGH;
    /** The rooms down each side: how near the middle and how far out, and the walls between them. */
    private static final int ROOM_IN = 30, ROOM_OUT = 42;
    private static final int[] ROOM_WALLS = {-35, -12, 12, 35};

    /** A round tower: where, how wide, how high its roof is, what it stands on, which way its door is, and whether the top has come down. */
    record Tower(int x, int z, int r, int top, int foot, int doorX, int doorZ, boolean fallen) {}

    private final AbyssMap.Island i;
    final long h;
    private final Rotation turn;
    private final Tower[] towers;
    private final boolean leftRuns;
    /** What stands round the hall instead, or null for the walls and towers here. */
    private final PalaceGrounds other;
    final BlockState air = Blocks.AIR.defaultBlockState(), marble = block("palace_marble"), polished = block("polished_palace_marble"), carved = block("chiseled_palace_marble"), lamp = block("palace_lamp"), pillar = block("palace_marble_pillar"),
            drop = block("raindrop_lamp"), slab = block("palace_marble_slab"), base = block("polished_mercystone"), brick = block("mercystone_bricks"), mossy = block("mossy_mercystone_bricks"), moss = block("dew_moss"), log = block("mercywood_log"), plank = block("mercywood_planks"),
            blue = Blocks.WOOL.blue().defaultBlockState(), pale = Blocks.WOOL.lightBlue().defaultBlockState(), white = Blocks.WOOL.white().defaultBlockState(), gold = Blocks.WOOL.yellow().defaultBlockState();

    private Palace(AbyssMap.Island i, int turned) {
        this.i = i;
        h = i.hash();
        turn = Rotation.values()[turned];
        // One of the four at the corners has lost its top.
        int down = (int) (unit(h, 300) * 4);
        towers = new Tower[] {
                new Tower(-SIDE, -END, 7, 34, 0, 1, 1, down == 0), new Tower(SIDE, -END, 7, 34, 0, -1, 1, down == 1), new Tower(-SIDE, END, 7, 38, 0, 1, -1, down == 2), new Tower(SIDE, END, 7, 38, 0, -1, -1, down == 3),
                new Tower(-SIDE, 0, 6, 27, 0, 1, 0, false), new Tower(SIDE, 0, 6, 27, 0, -1, 0, false),
                new Tower(-11, -END, 6, 31, 0, 0, 1, false), new Tower(11, -END, 6, 31, 0, 0, 1, false),
                new Tower(-17, -8, 5, 41, 4, -1, 0, false), new Tower(17, -8, 5, 41, 4, 1, 0, false), new Tower(-17, HALL_BACK, 5, 48, 4, -1, 0, false), new Tower(17, HALL_BACK, 5, 48, 4, 1, 0, false)};
        leftRuns = unit(h, 301) < 0.5;
        int plan = AbyssMap.palacePlan(i);
        other = plan == PalaceGrounds.WALLED ? null : new PalaceGrounds(this, plan);
    }

    static void build(AbyssSites.Site s) {
        AbyssGenerator.Builder b = s.b;
        Palace p = new Palace(s.i, s.turn);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (long wx = b.vx; wx < b.vx + 16; wx++)
            for (long wz = b.vz; wz < b.vz + 16; wz++) {
                long ox = wx - s.x, oz = wz - s.z;
                int x = (int) switch (s.turn) { case 0 -> ox; case 1 -> oz; case 2 -> -ox; default -> -oz; }, z = (int) switch (s.turn) { case 0 -> oz; case 1 -> -ox; case 2 -> -oz; default -> ox; };
                if (Math.abs(x) > (p.other == null ? SIDE + 9 : p.other.wide()) || z > (p.other == null ? END + 9 : p.other.back())) continue;
                if (z < -END - 9) {
                    p.road(b, wx, wz, x, z);
                    continue;
                }
                for (int y = 0; y <= HIGH; y++) {
                    BlockState t = p.at(x, y, z);
                    if (t == null) continue;
                    t = t.rotate(p.turn);
                    if (t.getBlock() instanceof net.minecraft.world.level.block.EntityBlock e && !FloorChestBlock.is(t)) {
                        BlockEntity be = e.newBlockEntity(at.set(0, 0, 0), t);
                        if (be != null) {
                            b.put(wx, s.y + y, wz, t, net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType()).toString(), tag -> {});
                            continue;
                        }
                    }
                    b.put(wx, s.y + y, wz, t);
                }
            }
        if (p.other != null) p.other.furnish(s);
        // Three chests for certain, and up to three more, each in a room of its own.
        else for (int k = 0; k < 6; k++) {
            int room = (k + (int) (unit(p.h, 302) * 6)) % 6, side = room < 3 ? -1 : 1, z = p.middle(room % 3);
            if (k < 3 || unit(p.h, 303 + k) < 0.5) s.chest(side * (ROOM_OUT - 1), 1, z + 8, side < 0 ? Direction.EAST : Direction.WEST, "chesed_palace");
        }
        b.mob(s.wx(-20, -26), s.y + 1, s.wz(-20, -26), "darktorch:sister_of_mercy");
        b.mob(s.wx(21, -30), s.y + 1, s.wz(21, -30), "darktorch:sister_of_mercy");
    }

    double roll(int x, int y, int z, int n) {
        return unit(mix(h, x, y * 31L + n, z), 0);
    }

    private int middle(int room) {
        return (ROOM_WALLS[room] + ROOM_WALLS[room + 1]) / 2;
    }

    // ---- The way in ----

    /** Worn paving from the brink to the gate, between the stumps of pillars. */
    private void road(AbyssGenerator.Builder b, long wx, long wz, int x, int z) {
        int a = Math.abs(x);
        if (a > 7) return;
        int[] c = AbyssMap.column(i, wx + 0.5, wz + 0.5);
        if (c == null) return;
        if (a <= 3 && roll(x, 0, z, 1) > 0.14 + Math.max(0, -z - 110) / 90.0) b.put(wx, c[0], wz, a == 3 ? base : (x + z & 1) == 0 ? polished : marble);
        // A piece or two of some of the columns lies where it fell.
        if (a == 7 && Math.floorMod(z, 9) >= 2 && Math.floorMod(z, 9) <= 3 && roll(x, 2, Math.floorDiv(z, 9), 2) < 0.4) b.put(wx, c[0] + 1, wz, AbyssBlocks.fallenColumn(Direction.Axis.Z).rotate(turn));
        if (a == 6 && Math.floorMod(z, 9) == 0) for (int y = 0, high = 1 + (int) (roll(x, 1, z, 2) * 8); y <= high; y++) b.put(wx, c[0] + y, wz, AbyssBlocks.soaked(high > 6 ? AbyssBlocks.column(y, high) : AbyssBlocks.brokenColumn(y, high), y));
    }

    // ---- What stands where ----

    /** What stands at a place, or null to leave it as it is. */
    private BlockState at(int x, int y, int z) {
        int hx = x - HALL.getX(), hy = y - HALL.getY(), hz = z - HALL.getZ();
        if (hx >= 0 && hx < ThroneHall.WIDE && hy >= 0 && hy < ThroneHall.HIGH && hz >= 0 && hz < ThroneHall.LONG) return ThroneHall.template(hx, hy, hz);
        BlockState s = crown(x, y, z);
        if (s != null || (s = front(x, y, z)) != null || (s = flank(x, y, z)) != null) return s;
        // The last four are the hall's own.
        for (int k = other == null ? 0 : towers.length - 4; k < towers.length; k++) if ((s = tower(towers[k], x, y, z)) != null) return s;
        if (other != null) {
            if (z == HALL.getZ() - 6 && (s = banner(x, y, z)) != null) return s;
            boolean near = Math.abs(x) <= 22 && z >= -18 && z <= HALL_BACK + 6;
            if (near && y > 0 && (s = terrace(x, y, z)) != null) return s;
            return near ? y == 0 ? paving(x, z) : y < 12 ? air : null : other.at(x, y, z);
        }
        if ((s = banner(x, y, z)) != null) return s;
        if ((s = curtain(x, y, z)) != null) return s;
        if (Math.abs(x) >= SIDE || Math.abs(z) >= END) return y > 0 && y < 12 && Math.abs(x) < SIDE + 3 && Math.abs(z) < END + 3 ? air : null;
        if (y == 0) return paving(x, z);
        if ((s = terrace(x, y, z)) != null) return s;
        if ((s = rooms(x, y, z)) != null) return s;
        if ((s = court(x, y, z)) != null) return s;
        if ((s = garden(x, y, z)) != null) return s;
        return y < 12 ? air : null;
    }

    /** White above, blue-grey at the foot, with moss where the rain gets at it. */
    BlockState wall(int x, int y, int z, int foot) {
        int up = y - foot;
        if (up <= 3) return up == 3 ? base : noise(h + 11, (x + z) / 5.0, y / 3.0) > 0.62 ? mossy : brick;
        return roll(x, y, z, 3) < 0.12 ? polished : marble;
    }

    BlockState paving(int x, int z) {
        int a = Math.abs(x);
        // At the foot of the stair, a round of dark stone with a star of eight points in it.
        double d = AbyssMap.hypot(x, z + 24);
        if (d < 6.3) return d > 5.3 ? base : a == 0 || z == -24 || a == Math.abs(z + 24) ? d < 1 ? carved : base : d > 4.3 ? marble : polished;
        if (a <= 4 && z < -18) return a == 4 ? base : a == 0 && Math.floorMod(z, 4) == 0 ? marble : polished;
        double worn = noise(h + 12, x / 8.0, z / 8.0);
        if (worn > 0.66) return moss;
        return roll(x, 0, z, 4) < 0.1 ? base : (x + z & 1) == 0 ? polished : marble;
    }

    // ---- Towers ----

    BlockState tower(Tower t, int x, int y, int z) {
        int dx = x - t.x, dz = z - t.z;
        double d = AbyssMap.hypot(dx, dz);
        if (d > t.r + 1.5 || y < t.foot) return null;
        double turned = Math.atan2(dz, dx) / (Math.PI * 2) + 0.5;
        if (t.fallen) {
            // It broke on a slant, and the stair goes up to the break.
            double left = t.top * 0.5 + (dx * t.doorX + dz * t.doorZ) * 0.9 + noise(h + 13, dx / 3.0, dz / 3.0) * 5;
            if (y > left) return null;
        }
        boolean shell = d <= t.r + 0.5 && d > t.r - 1;
        if (y > t.top) {
            // The top of every tower is a crown: eight points, round a rod.
            if (dx == 0 && dz == 0) return y <= t.top + 5 ? pillar : y == t.top + 6 ? Blocks.LIGHTNING_ROD.waxed().unaffected().defaultBlockState() : null;
            if (d <= t.r + 0.5) return y <= t.top + 2 ? air : null;
            double point = Math.abs(((turned * 8 + 0.5) % 1) - 0.5) * 2;
            int high = 2 + (int) Math.round(point * 5);
            return y - t.top <= high ? y - t.top == high && point > 0.7 ? marble : polished : null;
        }
        if (d > t.r + 0.5) {
            // It flares out at the top to carry the crown, and at the foot to stand on.
            if (y >= t.top - 1) return y == t.top ? marble : polished;
            return y < t.foot + 3 && y > 0 ? y == t.foot + 2 ? base : brick : null;
        }
        if (shell) {
            boolean door = dx * t.doorX + dz * t.doorZ > 0 && (t.doorX == 0 ? Math.abs(dx) <= 1 : t.doorZ == 0 ? Math.abs(dz) <= 1 : Math.abs(dx * t.doorZ - dz * t.doorX) <= 1);
            if (door && y > t.foot && y <= t.foot + 3) return air;
            // Through to the walk along the top of the curtain wall.
            if (t.foot == 0 && y >= 12 && y <= 14 && (dx == 0 && dz * t.z < 0 || dx == 0 && t.z == 0 || dz == 0 && t.z != 0 && (t.r == 6 ? dx * t.x > 0 : dx * t.x < 0))) return air;
            int up = Math.floorMod(y - t.foot, 8);
            boolean slit = Math.abs(((turned * 8 + 0.25) % 1) - 0.5) < 0.09 && (up == 4 || up == 5) && y > t.foot + 6 && y < t.top - 3;
            if (slit) return King.WINDOW.get().defaultBlockState().setValue(darktorch.king.HallWindowBlock.LIT, roll((int) (turned * 8 + 0.25), y / 8, t.x * 100 + t.z, 5) < 0.6);
            if (y == t.top - 1 || y > 10 && up == 0) return polished;
            return wall(x, y, z, t.foot);
        }
        if (y == t.foot) return polished;
        // A stair winds up round a post, eight steps to a turn.
        if (d < 1) return pillar;
        int step = Math.floorMod(y - t.foot - 1 - (int) (turned * 8), 8), left = t.top - y;
        if (step == 0 && d > 1 && y < t.top) return polished;
        if (y == t.top) return step >= 1 && step <= 4 && d > 1 ? air : polished;
        return left >= 0 ? air : null;
    }

    // ---- The curtain wall and the gatehouse ----

    private BlockState curtain(int x, int y, int z) {
        int ax = Math.abs(x), az = Math.abs(z);
        boolean across = Math.abs(az - END) <= 1 && ax <= SIDE, along = Math.abs(ax - SIDE) <= 1 && az <= END;
        if (!across && !along) return ledge(x, y, z);
        if (z < 0 && across && ax <= 5) {
            // Over the gate, a storey more, and a tall round-headed arch through it all.
            if (y == 0) return ax <= 3 ? polished : carved;
            if (ax == 0 && y == 9 && z == -END + 1) return drop.setValue(PalaceLights.Drop.HANGING, true);
            // The portcullis is up for good, with its teeth still showing.
            if (ax <= 3 && y <= (ax == 3 ? 7 : ax == 2 ? 8 : 9)) return z == -END && y >= 7 - (ax & 1) ? Blocks.IRON_BARS.defaultBlockState().setValue(net.minecraft.world.level.block.CrossCollisionBlock.EAST, true).setValue(net.minecraft.world.level.block.CrossCollisionBlock.WEST, true) : air;
            if (ax <= 4 && y <= 10 && z == -END - 1) return carved;
            if (z == -END - 1 && (y == 11 || y == 18)) return carved;
            if (z == -END - 1 && y > 11 && y < 18 && ax <= 4) return emblem(ax, y - 13);
            if (y == 21) return z == -END ? air : (x & 1) == 0 ? polished : null;
            return y < 20 ? wall(x, y, z, 0) : y == 20 ? polished : null;
        }
        int t = across ? x : z;
        double worn = noise(h + 14 + (across ? z < 0 ? 0 : 1 : x < 0 ? 2 : 3), t / 9.0, 0.5);
        int top = worn > 0.74 ? 11 - (int) ((worn - 0.74) * 45) - (int) (roll(x, 0, z, 6) * 2) : 13;
        boolean outer = across ? az == END + 1 : ax == SIDE + 1, walk = across ? az == END : ax == SIDE;
        if (y > top) return y < 16 ? air : null;
        if (y >= 12) return outer && (y == 12 || Math.floorMod(t, 4) < 2) ? polished : air;
        if (y == 11) return polished;
        // Shallow arches down the outside.
        if (outer && Math.floorMod(t, 6) == 0 && y > 3) return pillar;
        return wall(x, y, z, 0);
    }

    /** A crown in white stone on dark. */
    BlockState emblem(int a, int up) {
        if (a > 3 || up < 0) return base;
        boolean crown = up <= 1 || up == 2 && a != 2 || (up == 3) && (a == 0 || a == 3) || up == 4 && a == 0;
        return !crown ? base : polished;
    }

    /** The wall walk stands out over the wall on a row of brackets. */
    private BlockState ledge(int x, int y, int z) {
        int ax = Math.abs(x), az = Math.abs(z);
        boolean gate = az == END + 2 && z < 0 && ax <= 5;
        if (gate) return y == 20 ? polished : y == 19 && (x & 1) == 0 ? polished : null;
        if (y != 10 && y != 11 || !(az == END + 2 && ax <= SIDE) && !(ax == SIDE + 2 && az <= END)) return null;
        int t = az == END + 2 ? x : z;
        if (noise(h + 14 + (az == END + 2 ? z < 0 ? 0 : 1 : x < 0 ? 2 : 3), t / 9.0, 0.5) > 0.74) return null;
        return y == 11 ? polished : (t & 1) == 0 ? base : null;
    }

    // ---- Banners ----

    /** Long cloths down the towers beside both gates and down the front of the wall: storm blue, with a crown and a bolt. Their ends are in rags. */
    private BlockState banner(int x, int y, int z) {
        int a = Math.abs(x), k, top, low;
        if (z == -END - 7 && Math.abs(a - 11) <= 1) {
            k = a - 11;
            top = 26;
            low = 6;
        } else if (z == -END - 2 && a >= 23 && a <= 33 && Math.abs((a - 23) % 8 - 1) <= 1 && a != 26) {
            k = (a - 23) % 8 - 1;
            top = 10;
            low = 3;
        } else if (z == HALL.getZ() - 6 && Math.abs(a - 17) <= 1) {
            k = a - 17;
            top = 36;
            low = 14;
        } else return null;
        int down = top - y;
        if (down < 0 || y < low + (int) (roll(x, 1, z, 7) * 4)) return null;
        return cloth(down, k, top - low);
    }

    /** One block of a cloth: how far down it, which third across, and how long it is. */
    BlockState cloth(int down, int k, int length) {
        if (down == 0) return log.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        if (down == 2) return k == 0 ? gold : blue;
        if (down == 3) return gold;
        // One stroke of lightning, bent twice.
        String bolt = "001011010110100111001011010110100";
        if (down >= 6 && down < 17 && (length > 16 || down < 9 && length > 6)) return bolt.charAt((down - 6) * 3 + k + 1) == '1' ? white : blue;
        return down % 6 == 5 ? pale : blue;
    }

    // ---- The hall's own ground, and the crown on its roof ----

    private BlockState terrace(int x, int y, int z) {
        int a = Math.abs(x);
        if (y <= 4 && a <= 22 && z >= -14 && z <= HALL_BACK + 6) return y == 4 ? a == 22 || z == -14 ? polished : (x + z & 1) == 0 ? polished : marble : a == 22 && Math.floorMod(z, 5) == 0 ? pillar : wall(x, y, z, 0);
        // The stair, as wide as the gate towers, with a block at each side of it.
        if (z >= -18 && z <= -15 && y <= 4) {
            int step = z + 19;
            // A dark strip goes up it at each side of the way in.
            if (a <= 8) return y < step ? marble : y == step ? block(a == 4 ? "mercystone_brick_stairs" : "palace_marble_stairs").setValue(StairBlock.FACING, Direction.SOUTH) : null;
            if (a <= 10) return y == 4 ? carved : polished;
        }
        // Drops of light on each of those blocks, at two heights.
        if (a >= 9 && a <= 10 && z >= -17 && z <= -16 && y <= 7) {
            boolean tall = a == 9 == (z == -16);
            return y == 5 ? base : y == 6 ? tall ? polished : drop : tall ? drop : air;
        }
        // A low wall round the edge, broken here and there.
        if (y == 5 && a <= 22 && z >= -14 && z <= HALL_BACK + 6 && (a == 22 || z == HALL_BACK + 6 || z == -14 && a > 10) && roll(x, y, z, 8) > 0.2) return slab;
        return null;
    }

    /** The roof is a crown: a band with a slit of light in it under every point, and the points stand tall at the corners. */
    private BlockState crown(int x, int y, int z) {
        int up = y - HALL_TOP, a = Math.abs(x);
        if (up < 0 || a > 12 || z < HALL.getZ() || z > HALL_BACK) return null;
        boolean end = z == HALL.getZ() || z == HALL_BACK;
        if (a != 12 && !end) return null;
        int along = end ? a % 8 : Math.floorMod(z - HALL.getZ(), 11), wide = end ? 8 : 11, off = Math.min(along, wide - along);
        if (end && a > 8) off = Math.min(a - 8, 12 - a);
        boolean corner = a == 12 && end;
        int point = corner ? 15 : end && a == 0 ? 16 : 12;
        int high = Math.max(2, point - off * (off > 2 ? 3 : 2) - (off > 0 ? 1 : 0));
        if (corner || off == 0) {
            if (up >= 3 && up <= 5) return lamp;
        }
        if (up > high) return null;
        return up == 0 ? carved : up == high ? carved : up == 1 ? polished : marble;
    }

    /** How far out the great arch over the hall's gate reaches, by height over the hall's floor. */
    private static int arch(int up) {
        return up <= 8 ? 6 : up > 14 ? -1 : new int[] {6, 5, 5, 4, 3, 1}[up - 9];
    }

    /** The front of the hall: a pointed arch in two orders round the gate and the round window, and a tall window at each side in a frame of its own. */
    private BlockState front(int x, int y, int z) {
        int a = Math.abs(x), up = y - HALL.getY(), out = HALL.getZ() - z;
        if (out < 1 || out > 2 || a > 11 || up < 1 || up >= ThroneHall.HIGH) return null;
        int w = arch(up);
        if (out == 2) {
            if (a > w || a <= arch(up + 1) && a < w) return up == 15 && (a & 1) == 0 ? polished : null;
            return up <= 8 ? AbyssBlocks.column(up - 1, 7) : a <= 1 ? carved : polished;
        }
        if (up == 15) return carved;
        // The inner order is dark, so that the arch has a shadow in it at any light.
        if (a < w && (a == w - 1 || a > arch(up + 1) - 1)) return up == 1 || up == 8 ? polished : base;
        if (a == w || a < w && up > 13) return marble;
        if (a < w) return null;
        if (up <= 2) return base;
        if (up == 14) return (x & 1) == 0 ? polished : null;
        if (a == 7 || a == 11) return AbyssBlocks.column(up - 3, 10);
        return up == 3 || up == 12 || up == 11 && a != 9 ? polished : null;
    }

    /** Down the outside of the hall: a buttress at every pillar, a ledge under each window, and a line of stone along the top. */
    private BlockState flank(int x, int y, int z) {
        int a = Math.abs(x), up = y - HALL.getY(), hz = z - HALL.getZ();
        if (a < 13 || a > 15 || up < 1 || up >= ThroneHall.HIGH || hz < 4 || hz > ThroneHall.LONG - 5) return null;
        boolean buttress = hz % 8 == 0;
        if (a == 13 && up == 15) return polished;
        if (a == 13 && up == 14) return (hz & 1) == 0 ? polished : null;
        if (buttress && up <= new int[] {13, 8, 4}[a - 13]) return up == new int[] {13, 8, 4}[a - 13] ? block("palace_marble_stairs").setValue(StairBlock.FACING, x < 0 ? Direction.EAST : Direction.WEST) : up <= 2 ? base : up == 8 ? polished : marble;
        if (a != 13) return null;
        int in = Math.abs(hz % 8 - 4);
        return up <= 2 ? base : hz < 32 && in <= 1 && (up == 3 || up == 10) ? polished : null;
    }

    // ---- The rooms down each side ----

    private BlockState rooms(int x, int y, int z) {
        int a = Math.abs(x), side = x < 0 ? 0 : 3;
        if (z < ROOM_WALLS[0] || z > ROOM_WALLS[3] || a < ROOM_IN - 4) return null;
        double hole = noise(h + 15 + side, a / 5.0, z / 6.0);
        if (a < ROOM_IN) {
            // A covered walk along the front of them.
            if (y == 6) return a == ROOM_IN - 4 ? polished : hole > 0.68 ? air : slab.setValue(SlabBlock.TYPE, SlabType.TOP);
            if (a == ROOM_IN - 4 && Math.floorMod(z, 5) == 0 && y < 6) return AbyssBlocks.column(AbyssBlocks.SLENDER_PALACE_COLUMN.get(), y - 1, 4);
            // Someone still leaves candles along the wall.
            if (y == 1 && a == ROOM_IN - 1 && hole < 0.62 && roll(x, 1, z, 20) < 0.12) return candles(x, z);
            return y < 12 ? air : null;
        }
        int room = z < ROOM_WALLS[1] ? 0 : z < ROOM_WALLS[2] ? 1 : 2, mid = middle(room), in = z - mid;
        if (y == 8) return hole > 0.62 ? air : z % 5 == 0 ? log.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X) : slab;
        if (y > 8) return y == 9 && a == ROOM_IN && hole < 0.62 ? (z & 1) == 0 ? polished : air : y < 12 ? air : null;
        if (a == ROOM_IN) {
            if (Math.abs(in) <= 1 && y <= 4) return Math.abs(in) == 1 && y == 4 ? carved : air;
            if (Math.abs(in) > 3 && Math.floorMod(in, 4) == 1 && (y == 3 || y == 4)) return air;
            return wall(x, y, z, 0);
        }
        for (int w : ROOM_WALLS) if (z == w) return a >= 35 && a <= 36 && y <= 3 && w != ROOM_WALLS[0] && w != ROOM_WALLS[3] ? air : wall(x, y, z, 0);
        BlockState s = room(side + room, a, y, in, x < 0 ? Direction.WEST : Direction.EAST);
        if (s != null) return s;
        // Candles in the corners, and on the altar and the scales' tables.
        BlockState under = y == 2 ? room(side + room, a, 1, in, x < 0 ? Direction.WEST : Direction.EAST) : null;
        boolean corner = y == 1 && a >= 40 && Math.abs(in) >= 8 && roll(x, 1, z, 21) < 0.4;
        return hole <= 0.62 && (corner || under == polished && roll(x, 2, z, 21) < 0.7) ? candles(x, z) : air;
    }

    /** A few candles together, now and then burnt out. */
    BlockState candles(int x, int z) {
        return Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2 + (int) (roll(x, 0, z, 22) * 3)).setValue(CandleBlock.LIT, roll(x, 0, z, 23) < 0.8);
    }

    /** What's left in a room. The tower at the middle of each side comes into the middle ones. */
    private BlockState room(int which, int a, int y, int in, Direction out) {
        boolean left = roll(which, a, in, 9) > 0.25;
        int far = Math.abs(in);
        switch (Math.floorMod(which + (int) (unit(h, 310) * 6), 6)) {
            case 0 -> { // Where they ate: one long table and its benches.
                if (a == 36 && far <= 7 && far > 1) return y == 1 ? left ? block("mercywood_fence") : null : y == 2 && left ? block("mercywood_slab") : null;
                if ((a == 34 || a == 38) && far <= 7 && far > 1 && y == 1 && left) return block("mercywood_stairs").setValue(StairBlock.FACING, a == 34 ? out.getOpposite() : out);
            }
            case 1 -> { // Where they slept.
                if (y == 1 && far > 2 && far < 10 && in % 3 == 0 && (a == 32 || a == 33) && left) return a == 32 ? white : pale;
                if (y == 1 && far > 6 && in % 3 == 0 && (a == 39 || a == 38) && in < 0) return a == 39 ? white : pale;
            }
            case 2 -> { // The kitchen.
                if (in == -9 && a > 32 && a < 40) return y == 1 ? a % 3 == 0 ? Blocks.SMOKER.defaultBlockState().setValue(net.minecraft.world.level.block.AbstractFurnaceBlock.FACING, Direction.SOUTH) : a % 3 == 1 ? Blocks.CAULDRON.defaultBlockState() : base : y == 6 ? base : null;
                if (y == 1 && a == 35 && far > 3 && far < 7) return plank;
                if (in == 9 && a < 37 && a > 32 && y <= 1 + a % 2 && left) return Blocks.HAY_BLOCK.defaultBlockState();
            }
            case 3 -> { // The chapel: benches before a small altar.
                if (in == -9 && a >= 35 && a <= 37) return y == 1 ? polished : y == 2 && a == 36 ? carved : null;
                if (y == 1 && in > -6 && in < 8 && far > 1 && in % 3 == 0 && a != 36 && a > 32 && a < 40 && left) return block("mercywood_stairs").setValue(StairBlock.FACING, Direction.SOUTH);
            }
            case 4 -> { // The counting room, where the tithes were weighed.
                if (far > 3 && in % 3 == 0 && a >= 34 && a <= 36) return y == 1 ? polished : y == 2 && left ? slab : null;
                if (y <= 2 && in < -7 && a > 32 && a < 41 && a % 2 == 0 && left) return Blocks.DECORATED_POT.defaultBlockState();
            }
            default -> { // Books, what the rain has left of them.
                if (far > 3 && in % 4 == 0 && a > 32 && a < 37 && y <= 3) return roll(a, y, in, 10) < 0.55 ? Blocks.BOOKSHELF.defaultBlockState() : roll(a, y, in, 11) < 0.5 ? plank : null;
            }
        }
        return null;
    }

    // ---- The forecourt and the garden ----

    private BlockState court(int x, int y, int z) {
        if (z > -19 || z < -END + 2) return null;
        int a = Math.abs(x);
        // Two rows of pillars, joined along the top where both still stand.
        if (a == 6 && z >= -55 && z <= -21) {
            int k = Math.floorMod(z + 55, 6), n = Math.floorDiv(z + 55, 6);
            boolean one = stands(x, n), next = stands(x, n + 1) && z + 6 - k <= -21;
            if (k == 0) {
                if (one) return y <= 9 ? AbyssBlocks.soaked(AbyssBlocks.column(y - 1, 8), y - 1) : y == 10 ? polished : null;
                int high = 1 + (int) (roll(x, n, 0, 12) * 6);
                return y <= high ? AbyssBlocks.soaked(AbyssBlocks.brokenColumn(y - 1, high - 1), y - 1) : null;
            }
            if (one && next && y == 10) return polished;
            // The beam runs a block past the last column.
            if (y == 10 && (k == 1 && one && n > 0 && stands(x, n - 1) || k == 5 && next && stands(x, n + 2) && z + 7 <= -21)) return polished;
            // A drop of light on a low post in every second gap. Some are gone.
            if (k == 3 && y <= 2 && (n & 1) == 0) return y == 1 ? polished : roll(x, n, 0, 17) < 0.65 ? drop : air;
            return null;
        }
        // Beside some of the broken ones, what fell off them.
        if (a == 8 && y == 1 && z >= -55 && z <= -21) {
            int side = x < 0 ? -6 : 6, k = Math.floorMod(z + 55, 6), n = Math.floorDiv(z + 55, 6);
            if (k >= 1 && k <= 3 && !stands(side, n) && (k < 3 || roll(side, n, 1, 12) < 0.5) && roll(side, n, 2, 12) < 0.7) return AbyssBlocks.fallenColumn(Direction.Axis.Z);
        }
        // Beds along the way, a kerb round each, and what still grows there.
        int bed = z < -45 ? -50 : -26;
        if (a >= 9 && a <= 13 && Math.abs(z - bed) <= 4) {
            boolean kerb = a == 9 || a == 13 || Math.abs(z - bed) == 4;
            if (y == 1) return kerb ? polished : moss;
            if (y == 2 && kerb) return (a == 9 || a == 13) && Math.abs(z - bed) == 4 ? polished : null;
            return growing(a - 11, y - 1, z - bed, x < 0 ? bed : -bed);
        }
        return fountain(a - 18, y, z + 38, x < 0 == leftRuns);
    }

    /** A small clipped tree in the middle of a bed, or its stump, and moss round it. */
    BlockState growing(int dx, int up, int dz, int which) {
        boolean lives = roll(which, 0, 0, 18) < 0.7;
        if (dx == 0 && dz == 0 && up <= 1) return log;
        if (lives && up >= 2 && up <= 6 && AbyssMap.hypot(dx, dz) < new double[] {2.3, 1.9, 1.5, 1.1, 0.5}[up - 2]) return moss;
        return up == 1 && roll(which * 9 + dx, 1, dz, 19) < 0.4 ? block("dew_moss_carpet") : null;
    }

    private boolean stands(int x, int n) {
        return roll(x, n, 0, 13) > 0.35;
    }

    /** A round fountain of three basins. One of the two still runs, with brightwater. */
    private BlockState fountain(int dx, int y, int dz, boolean runs) {
        double d = AbyssMap.hypot(dx, dz);
        if (d > 6.5 || y > 8) return null;
        BlockState water = DarkFluids.BRIGHTWATER_BLOCK.get().defaultBlockState(), falls = water.setValue(LiquidBlock.LEVEL, 8), thin = water.setValue(LiquidBlock.LEVEL, 1);
        if (d < 1) return y <= 6 ? pillar : y == 7 && runs ? water : null;
        if (y == 1) return d > 5.4 ? polished : runs ? water : roll(dx, 1, dz, 14) < 0.3 ? block("dew_moss_carpet") : null;
        if (y == 4 && d < 3.5) return d > 2.4 ? carved : marble;
        if (y == 5 && d < 3.5 && d > 2.4 && (Math.abs(dx) > 0 && Math.abs(dz) > 0)) return slab;
        if (!runs) return null;
        boolean spout = dx == 0 || dz == 0;
        if (d < 2.4) return y == 7 && d < 1.2 ? thin : y == 5 || y == 6 && d < 1.2 ? d < 1.2 ? falls : thin : null;
        if (y == 5 && spout && d < 4.5) return thin;
        return spout && d > 3.5 && d < 4.5 && y > 1 && y < 5 ? falls : null;
    }

    /** Behind the hall, a long basin that the rain keeps full. */
    private BlockState garden(int x, int y, int z) {
        int a = Math.abs(x), dz = Math.abs(z - 51);
        if (z < HALL_BACK + 7) return null;
        if (a <= 20 && dz <= 4 && y == 1) return a == 20 || dz == 4 ? roll(x, 1, z, 15) < 0.12 ? null : polished : Blocks.WATER.defaultBlockState();
        if (a <= 20 && dz <= 4 && y == 2 && (a == 20 || a % 8 == 0) && dz == 4) return slab;
        if (a > 24 && a < 36 && y == 1 && roll(x, 1, z, 16) < 0.12) return block("dew_moss_carpet");
        return null;
    }
}
