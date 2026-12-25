package darktorch.abyss;

import static darktorch.abyss.AbyssSites.block;

import darktorch.abyss.CityBuilder.Frame;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The cathedral at the crown of a Heart city: one of three plans, long, cross-shaped or round, over the crypt. */
final class Cathedral {
    private Cathedral() {}

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final Direction N = Direction.NORTH, S = Direction.SOUTH, E = Direction.EAST, W = Direction.WEST;

    static void build(CityBuilder c) {
        long own = AbyssMap.mix(c.h.hash(), 7, 7, 7);
        int front = c.plan.front(), back = -Math.min(front, 26), ground = c.h.ground(c.h.tiers() - 1);
        Frame f = c.new Frame(0, ground, 0, 0, 34, own);
        int plan = (int) (AbyssMap.unit(own, 0) * 3);
        if (plan == 2) round(c, f, front);
        else nave(c, f, front, back, plan == 1);
        down(c, f);
    }

    private static BlockState wall(Frame f, int x, int up, int z) {
        return up <= 1 || up % 9 == 0 ? block("polished_bethel_stone") : block("bethel_bricks");
    }

    /** Is this block of a tall pointed window glass? k runs along the window from its middle. */
    private static boolean lancet(int k, int half, int up, int low, int high) {
        return Math.abs(k) <= half && up >= low && up <= high - Math.abs(k) * 2;
    }

    private static void floor(CityBuilder c, Frame f, int x, int z) {
        int a = Math.abs(x);
        f.set(x, 0, z, a <= 1 ? c.mosaic() : a == 2 ? block("chiseled_bethel_stone") : (x + z & 1) == 0 ? block("polished_bethel_stone") : block("bethel_stone"));
    }

    // ---- Long and cross-shaped ----

    private static void nave(CityBuilder c, Frame f, int front, int back, boolean cross) {
        BlockState glass = block("amber_glass"), pillar = block("bethel_pillar"), carved = block("chiseled_bethel_stone"), polished = block("polished_bethel_stone");
        int in = 5, out = 10, high = 23, low = 11;
        // Walls and floors.
        for (int z = back; z <= front; z++)
            for (int x = -out; x <= out; x++) {
                int a = Math.abs(x);
                floor(c, f, x, z);
                boolean end = z == back || z == front, side = a == out;
                int bay = Math.floorMod(z - back, 6) - 3;
                for (int up = 1; up <= (a <= in + 1 ? high : low); up++) {
                    BlockState s = AIR;
                    if (side) s = bay == -3 ? pillar : lancet(bay, 1, up, 3, 9) ? glass : wall(f, x, up, z);
                    else if (a == in + 1 && up > low - 1) s = bay == -3 ? pillar : lancet(bay, 1, up, low + 3, high - 2) ? glass : wall(f, x, up, z);
                    if (end) s = wall(f, x, up, z);
                    f.set(x, up, z, s);
                }
                // The aisles' flat lead, and the vault: ribs from pillar to pillar.
                if (a > in && a <= out) f.set(x, low + 1, z, a == out ? polished : block("gilded_tiles"));
                if (a <= in) f.set(x, high - (a > 3 ? 2 : a > 1 ? 1 : 0), z, bay == -3 || a == 0 ? carved : polished);
            }
        for (int z = back; z <= front; z += 6) for (int side = -1; side <= 1; side += 2) {
            if (z > back && z < front) {
                f.column(side * (in + 1), z, 1, low - 1);
                f.lantern(side * 4, low - 1, z, false);
                f.set(side * 4, low - 2, z, block("heartwood_fence"));
                // Flying buttresses, stepping down past the aisle to the ground.
                f.fill(side * (out + 1), 1, z, side * (out + 1), low, z, block("bethel_bricks"));
                f.fill(side * (out + 2), 1, z, side * (out + 2), low - 3, z, block("bethel_bricks"));
                f.stairs(side * (out + 2), low - 2, z, "bethel_brick_stairs", side > 0 ? W : E, false);
                f.fill(side * (out + 1), low + 1, z, side * (out + 1), low + 4, z, pillar);
                f.set(side * (out + 1), low + 5, z, c.gold());
                for (int k = 0; k < 4; k++) f.set(side * (out - k), low + 4 + k, z, block("bethel_bricks"));
            }
            if (z + 6 <= front) f.arch(side * (in + 1), z, side * (in + 1), z + 6, low);
        }
        // The roof.
        f.moved(0, high + 1, (front + back) / 2, 0).gable(in + 1, (front - back) / 2, 0, block("bethel_bricks"));
        if (cross) transept(c, f, high);
        front(c, f, front, high);
        // The far end: a round window over the altar.
        rose(c, f, back, 15, 5);
        altar(c, f, back + 5);
        lights(c, f, back, front, high);
        for (int z = 2; z < front - 6; z += 3) for (int side = -1; side <= 1; side += 2) for (int x = 3; x <= 4; x++) f.stairs(side * x, 1, z, "heartwood_stairs", S, false);
    }

    /** The arms of the cross, and a dome where they meet. */
    private static void transept(CityBuilder c, Frame f, int high) {
        BlockState glass = block("amber_glass"), polished = block("polished_bethel_stone");
        int arm = 18, half = 5;
        for (int side = -1; side <= 1; side += 2)
            for (int k = 6; k <= arm; k++)
                for (int z = -half - 1; z <= half + 1; z++) {
                    int x = side * k;
                    boolean wall = Math.abs(z) == half + 1, end = k == arm;
                    f.set(x, 0, z, Math.abs(z) <= 1 ? c.mosaic() : polished);
                    for (int up = 1; up <= high; up++) {
                        BlockState s = AIR;
                        if (wall && k > 9) s = k % 5 == 0 ? block("bethel_pillar") : lancet(k % 5 - 2, 0, up, 4, high - 5) ? glass : wall(f, x, up, z);
                        if (wall && k <= 9 && up > 12) s = wall(f, x, up, z);
                        if (end) s = lancet(z, 3, up, 4, high - 3) && Math.abs(z) % 2 == 1 || z == 0 && up > 3 && up < high - 2 ? glass : wall(f, x, up, z);
                        if (!wall && !end && up == high) s = polished;
                        f.set(x, up, z, s);
                    }
                }
        for (int side = 1; side <= 3; side += 2) f.moved((2 - side) * 12, high + 1, 0, side).gable(half + 1, 6, 0, block("bethel_bricks"));
        Frame d = f.moved(0, 0, 0, 0);
        for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
            double q = Math.hypot(x, z);
            if (q < 6.4) for (int up = high - 2; up < high + 8; up++) d.set(x, up, z, AIR);
            else if (q < 7.8) for (int up = high; up < high + 12; up++) d.set(x, up, z, up > high + 7 && up < high + 11 && (x + z & 1) == 0 ? glass : up == high + 11 ? block("chiseled_bethel_stone") : block("bethel_bricks"));
            if (q < 6.4) for (int up = high + 8; up < high + 12; up++) d.set(x, up, z, AIR);
        }
        d.dome(7, high + 12);
        for (int up = high + 5; up < high + 14; up++) d.set(0, up, 0, Blocks.IRON_CHAIN.defaultBlockState());
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.abs(x) + Math.abs(z) == 2) d.set(x, high + 4, z, c.lamp());
        d.set(0, high + 4, 0, block("chiseled_bethel_stone"));
        for (int k = -1; k <= 1; k += 2) {
            d.set(k, high + 4, 0, block("chiseled_bethel_stone"));
            d.set(0, high + 4, k, block("chiseled_bethel_stone"));
        }
    }

    /** Two towers and a great door between them. */
    private static void front(CityBuilder c, Frame f, int front, int high) {
        BlockState brick = block("bethel_bricks"), polished = block("polished_bethel_stone"), pillar = block("bethel_pillar"), glass = block("amber_glass"), carved = block("chiseled_bethel_stone");
        int tall = 36;
        for (int side = -1; side <= 1; side += 2) {
            Frame t = f.moved(side * 10, 0, front - 2, 0);
            for (int x = -4; x <= 4; x++)
                for (int z = -4; z <= 4; z++) {
                    int a = Math.abs(x), b = Math.abs(z), edge = Math.max(a, b), least = Math.min(a, b);
                    for (int up = 1; up <= tall; up++) {
                        BlockState s = AIR;
                        if (edge == 4) {
                            s = least == 4 ? pillar : up % 9 == 0 || up == 1 ? polished : brick;
                            int level = up % 9;
                            if (least <= 1 && up > 9 && level > 1 && level < 8 - least * 2) s = up > 27 ? AIR : glass;
                            if (least == 0 && up < 9 && up > 2 && up < 7) s = glass;
                        } else if (up % 9 == 0) s = block("heartwood_planks");
                        if (x == 0 && z == -3 && up < 28) s = Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, S);
                        t.set(x, up, z, s);
                    }
                    if (edge == 4) t.set(x, tall + 1, z, (x + z & 1) == 0 ? carved : AIR);
                }
            t.fill(-side * 4, 1, -1, -side * 4, 3, 0, AIR);
            t.set(0, 32, 0, Blocks.BELL.defaultBlockState().setValue(net.minecraft.world.level.block.BellBlock.ATTACHMENT, net.minecraft.world.level.block.state.properties.BellAttachType.CEILING));
            t.set(0, 33, 0, block("stripped_heartwood_log"));
            for (int k = 0; k < 5; k++) for (int side2 = -1; side2 <= 1; side2 += 2) for (int q = -4; q <= 4; q++) if (k == 0 && Math.abs(q) == 4) t.fill(q, tall + 1, side2 * 4, q, tall + 4, side2 * 4, pillar);
            t.cone(4.6, tall + 1, 2.6);
            for (int up = 14; up < 34; up += 9) t.lantern(2, up, 2, false);
        }
        // The door: a deep pointed arch, ring within ring.
        for (int z = front; z <= front + 2; z++)
            for (int x = -5; x <= 5; x++)
                for (int up = 1; up <= 13; up++) {
                    int deep = front + 2 - z;
                    double half = (up <= 6 ? 4.2 : 4.2 - (up - 6) * 0.72) - deep * 0.9;
                    f.set(x, up, z, Math.abs(x) <= half ? AIR : Math.abs(x) <= half + 1 ? carved : up == 13 ? AIR : brick);
                }
        for (int x = -5; x <= 5; x++) f.set(x, 0, front + 1, polished);
        for (int x = -5; x <= 5; x++) f.set(x, 0, front + 2, polished);
        rose(c, f, front, 18, 4);
        for (int side = -1; side <= 1; side += 2) {
            f.fill(side * 6, 1, front + 3, side * 6, 3, front + 3, pillar);
            f.set(side * 6, 4, front + 3, c.lamp());
        }
    }

    /** A round window of six petals. */
    private static void rose(CityBuilder c, Frame f, int z, int up, int r) {
        for (int x = -r; x <= r; x++)
            for (int y = -r; y <= r; y++) {
                double d = Math.hypot(x, y), a = Math.atan2(y, x);
                if (d > r + 0.4) continue;
                f.set(x, up + y, z, d > r - 0.7 ? block("chiseled_bethel_stone") : d < 0.6 ? c.gold() : Math.abs(Math.sin(a * 3)) < 0.22 ? block("bethel_pillar") : block("amber_glass"));
            }
    }

    /** The altar, and behind it the angel standing on the dragon's neck. */
    private static void altar(CityBuilder c, Frame f, int z) {
        BlockState polished = block("polished_bethel_stone"), carved = block("chiseled_bethel_stone"), brick = block("bethel_bricks");
        f.fill(-4, 1, z - 4, 4, 1, z + 2, polished);
        for (int x = -4; x <= 4; x++) f.stairs(x, 1, z + 3, "polished_bethel_stone_stairs", N, false);
        f.fill(-2, 2, z, 2, 2, z + 1, carved);
        f.fill(-2, 3, z, 2, 3, z + 1, block("polished_bethel_stone_slab"));
        for (int side = -1; side <= 1; side += 2) f.set(side * 2, 4, z, Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, 3).setValue(net.minecraft.world.level.block.CandleBlock.LIT, c.alive));
        // The dragon, coiled.
        for (int k = 0; k < 40; k++) {
            double a = k * 0.32, r = 3.2 - k * 0.035;
            int x = (int) Math.round(Math.cos(a) * r), zz = z - 3 + (int) Math.round(Math.sin(a) * r * 0.45), y = 2 + k / 14;
            f.set(x, y, zz, k > 36 ? c.gold() : block("bethel_stone"));
        }
        // The angel: ten high, wings half spread, sword driven down.
        for (int y = 5; y <= 13; y++) {
            int half = y < 8 ? 1 : y < 11 ? 1 : 0;
            f.fill(-half, y, z - 3, half, y, z - 3, y == 13 ? polished : brick);
        }
        f.set(0, 14, z - 3, carved);
        for (int side = -1; side <= 1; side += 2) for (int k = 1; k <= 5; k++) for (int y = 0; y <= 6 - k / 2; y++) f.set(side * (1 + k), 8 + k - (y > 3 ? y - 3 : 0) + (y > 3 ? 0 : y) - 1, z - 4, polished);
        f.fill(0, 4, z - 2, 0, 9, z - 2, c.gold());
        f.fill(-1, 9, z - 2, 1, 9, z - 2, carved);
        f.chest(3, 2, z - 2, S, c.alive ? "tiferet_treasury" : "tiferet_dead");
    }

    private static void lights(CityBuilder c, Frame f, int back, int front, int high) {
        for (int z = back + 9; z < front - 3; z += 6) {
            if (Math.abs(z) < 7 && high > 0 && z == 0) continue;
            for (int up = 14; up < high; up++) f.set(0, up, z, Blocks.IRON_CHAIN.defaultBlockState());
            for (int x = -1; x <= 1; x++) for (int k = -1; k <= 1; k++) if (Math.abs(x) + Math.abs(k) == 1) f.set(x, 13, z + k, c.lamp());
            f.set(0, 13, z, block("chiseled_bethel_stone"));
        }
    }

    // ---- Round ----

    private static void round(CityBuilder c, Frame f, int front) {
        BlockState glass = block("amber_glass"), pillar = block("bethel_pillar"), carved = block("chiseled_bethel_stone"), polished = block("polished_bethel_stone"), brick = block("bethel_bricks");
        double r = Math.min(front - 2, 24), inner = r - 7;
        int low = 13, high = 25;
        for (int x = (int) -r - 1; x <= r + 1; x++)
            for (int z = (int) -r - 1; z <= r + 1; z++) {
                double d = Math.hypot(x, z), a = Math.atan2(z, x) * 12 / Math.PI;
                if (d > r + 0.4) continue;
                double near = Math.abs(a - Math.round(a));
                boolean rib = near < 0.2, pane = near > 0.36;
                f.set(x, 0, z, Math.abs(Math.sin(Math.atan2(z, x) * 3)) < 0.12 && d > 3 || d < 3 || d > inner - 1.5 && d < inner - 0.5 ? c.mosaic() : (x + z & 1) == 0 ? polished : block("bethel_stone"));
                for (int up = 1; up <= high; up++) {
                    BlockState s = AIR;
                    if (d > r - 0.8 && up <= low) s = rib ? pillar : pane && up > 3 && up < 11 ? glass : wall(f, x, up, z);
                    else if (d > inner && up == low) s = carved;
                    else if (d > inner && up > low) {
                        if (up > low + 1 || d > r - 0.8) continue;
                        s = block("gilded_tiles");
                    }
                    if (d <= inner && d > inner - 0.9 && (up >= low - 1)) s = rib ? pillar : pane && up > low + 3 && up < high - 1 ? glass : wall(f, x, up, z);
                    f.set(x, up, z, s);
                }
            }
        for (int k = 0; k < 12; k++) {
            double a = k * Math.PI / 6;
            f.column((int) Math.round(Math.cos(a) * (inner - 0.5)), (int) Math.round(Math.sin(a) * (inner - 0.5)), 1, low - 1);
            double q = a + Math.PI / 12;
            int x = (int) Math.round(Math.cos(q) * (r + 1)), z = (int) Math.round(Math.sin(q) * (r + 1));
            if (z > r - 4) continue;
            f.fill(x, 1, z, x, low + 3, z, pillar);
            f.set(x, low + 4, z, c.gold());
        }
        f.dome(inner, high + 1);
        // The porch.
        int z0 = (int) r - 1;
        for (int x = -6; x <= 6; x++) for (int z = z0; z <= front + 1; z++) for (int up = 1; up <= 11; up++) f.set(x, up, z, up <= 9 && Math.abs(x) <= 4 ? AIR : z > z0 && Math.abs(x) < 6 && up < 10 ? AIR : z > z0 && up < 10 ? AIR : up == 11 && Math.abs(x) == 6 ? carved : up >= 10 ? polished : brick);
        for (int side = -1; side <= 1; side += 2) for (int z = z0 + 2; z <= front + 1; z += 3) f.column(side * 6, z, 1, 9);
        for (int side = -1; side <= 1; side += 2) f.column(side * 3, front + 1, 1, 9);
        f.moved(0, 12, (z0 + front) / 2 + 1, 0).gable(6, (front - z0) / 2, 0, brick);
        altar(c, f, (int) -inner + 7);
        for (int up = 17; up < high + (int) inner; up++) f.set(0, up, 0, Blocks.IRON_CHAIN.defaultBlockState());
        for (int k = 0; k < 24; k++) f.set((int) Math.round(Math.cos(k * Math.PI / 12) * 4), 16, (int) Math.round(Math.sin(k * Math.PI / 12) * 4), k % 2 == 0 ? c.lamp() : carved);
        f.fill(-3, 16, 0, 3, 16, 0, block("stripped_heartwood_log").setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, Direction.Axis.X));
    }

    /** Two stairs down from the aisles to the crypt. */
    private static void down(CityBuilder c, Frame f) {
        for (int side = -1; side <= 1; side += 2)
            for (int k = 0; k < 13; k++) {
                int z = 4 - k;
                for (int x = 8; x <= 9; x++) {
                    for (int up = -k; up <= Math.min(3, -k + 5); up++) if (up <= 0) f.set(side * x, up, z, AIR);
                    f.stairs(side * x, -k - 1 + 0, z, "polished_bethel_stone_stairs", S, false);
                    if (k < 12) f.set(side * x, -k - 2, z, block("bethel_bricks"));
                }
                if (k < 6) {
                    f.set(side * 7, 1, z, block("bethel_brick_wall"));
                    f.set(side * 7, 0, z, block("polished_bethel_stone"));
                }
            }
    }
}
