package darktorch.abyss;

import static darktorch.abyss.AbyssMap.mix;
import static darktorch.abyss.AbyssMap.noise;
import static darktorch.abyss.AbyssMap.unit;
import static darktorch.abyss.AbyssSites.block;

import darktorch.DarkFluids;
import darktorch.abyss.AbyssGenerator.Builder;
import darktorch.abyss.CityPlan.Lot;
import darktorch.abyss.Hearts.Heart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Builds the part of a Heart and its city (see {@link CityPlan}) that lies in one chunk. */
final class CityBuilder {
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final Direction N = Direction.NORTH, S = Direction.SOUTH, E = Direction.EAST, W = Direction.WEST;

    final Builder b;
    final Heart h;
    final CityPlan plan;
    final boolean alive;
    private final BlockState stone = block("bethel_stone"), polished = block("polished_bethel_stone"), brick = block("bethel_bricks"), carved = block("chiseled_bethel_stone"), pillar = block("bethel_pillar"),
            tile = block("gilded_tiles"), glass = block("amber_glass"), plank = block("heartwood_planks"), beam = block("stripped_heartwood_log"), 
            leaf = block("heartwood_leaves"), moss = block("sun_moss"), rail = block("bethel_brick_wall"), fence = block("heartwood_fence"), bark, sealed, mosaic, lamp, gold;

    CityBuilder(Builder b, Heart h) {
        this.b = b;
        this.h = h;
        plan = CityPlan.of(h);
        alive = h.alive();
        bark = block(alive ? "heartwood_log" : "dead_heartwood_log");
        sealed = block(alive ? "sealed_heartwood" : "sealed_dead_heartwood");
        gold = block(alive ? "heart_gold" : "dead_heart_gold");
        lamp = alive ? block("street_lamp").setValue(CityBlock.CITY, true) : block("dead_street_lamp");
        mosaic = block("gold_mosaic").setValue(CityBlock.CITY, true);
    }

    static void build(Builder b, Heart h) {
        CityBuilder c = new CityBuilder(b, h);
        c.ground();
        double dx = Math.max(0, Math.max(b.vx - h.x(), h.x() - b.vx - 16)), dz = Math.max(0, Math.max(b.vz - h.z(), h.z() - b.vz - 16));
        if (dx * dx + dz * dz < Math.pow(h.r() * 0.92 + 70, 2)) c.city();
        c.canopy();
        c.root();
    }

    private boolean near(double u, double v, double reach) {
        double[] at = h.out(u, v);
        return at[0] + reach >= b.vx && at[0] - reach <= b.vx + 16 && at[1] + reach >= b.vz && at[1] - reach <= b.vz + 16;
    }

    // ---- The Heart itself, and the streets ----

    private void ground() {
        int g0 = h.ground(0), high = h.ground(h.tiers() - 1);
        double ring0 = h.ring(0), reach = h.r() + 16;
        for (long x = b.vx; x < b.vx + 16; x++)
            for (long z = b.vz; z < b.vz + 16; z++) {
                double dx = x - h.x(), dz = z - h.z(), d = AbyssMap.hypot(dx, dz);
                if (d > reach) continue;
                double[] in = h.in(x, z);
                int u = (int) Math.round(in[0]), v = (int) Math.round(in[1]);
                boolean town = d <= ring0;
                int tier = town ? plan.tier(d) : -1, g = town ? h.ground(tier) : Integer.MAX_VALUE;
                int span = (int) Math.sqrt(Math.max(0, reach * reach * 1.3 - d * d));
                int top = (int) h.y() - span;
                for (int y = (int) h.y() - span; y <= Math.min(g, (int) h.y() + span); y++) {
                    double dy = y - h.y(), far = Math.sqrt(d * d + dy * dy);
                    boolean wood = far < h.r() - 8;
                    double[] skin = null;
                    if (!wood) {
                        if (far > h.r() + 36) continue;
                        skin = Hearts.skin(h, dx, dy, dz);
                        wood = far <= skin[0];
                    }
                    if (!wood) continue;
                    top = y;
                    if (town && y > g - 3) continue;
                    BlockState s = far < h.r() - 8 || far < skin[0] - 3 ? beam : skin[1] < 0.42 && far > skin[0] - 2 ? gold : bark.setValue(RotatedPillarBlock.AXIS, skin[1] > 0.93 ? Direction.Axis.Y : Math.abs(dx) > Math.abs(dz) ? Direction.Axis.Z : Direction.Axis.X);
                    b.put(x, y, z, s);
                }
                if (!town) continue;
                // Masonry from the wood up to the street.
                for (int y = Math.max((int) h.y() + (int) (h.r() * 0.18), Math.min(top + 1, g - 2)); y < g; y++) b.put(x, y, z, d > ring0 - 3 ? brick : stone);
                b.put(x, g, z, paving(u, v, d, tier));
                if (tier > 0 && d > h.ring(tier) - 1.6) face(x, z, u, v, d, tier);
                if (d > ring0 - 3.2) wall(x, z, u, v, d, g0);
            }
    }

    private double wear(long x, int y, long z) {
        return b.hash(x, y, z, 31);
    }

    private BlockState paving(int u, int v, double d, int tier) {
        long x = u, z = v;
        double patch = noise(h.hash() + 5, u / 7.0 + 90, v / 7.0 + 90), roll = unit(mix(h.hash(), u, 3, v), 0);
        if (!alive && roll < 0.14) return roll < 0.07 ? stone : Blocks.GRAVEL.defaultBlockState();
        int a = Math.abs(u);
        if (v > 0 && a <= 6) {
            if (a == 6) return carved;
            if (a == 5) return polished;
            // Down the middle of the avenue, a carpet of gold.
            if (a <= 1 && Math.floorMod(v, 8) < 3) return mosaic;
            return a == 0 || a == 3 && Math.floorMod(v, 8) == 1 ? carved : polished;
        }
        if (d > h.ring(tier) - (tier == 0 ? 6 : 3) || tier + 1 < h.tiers() && d < h.ring(tier + 1) + 3) return brick;
        return patch > 0.6 ? polished : patch < 0.36 ? stone : (u + v & 1) == 0 && roll < 0.3 ? polished : brick;
    }

    /** The wall that holds up a tier: pilasters, lit windows between them, and a rail along the top. */
    private void face(long x, long z, int u, int v, double d, int tier) {
        int g = h.ground(tier), low = h.ground(tier - 1);
        double round = Math.atan2(v, u) * h.ring(tier), bay = Math.floorMod((long) Math.floor(round), 7);
        boolean stair = Math.abs(u) <= (v > 0 ? 5 : 3), out = d > h.ring(tier) - 0.9;
        for (int y = low + 1; y < g; y++) {
            int up = y - low;
            BlockState s = bay == 0 ? pillar : brick;
            if (up == 1 || y == g - 1) s = polished;
            if (bay == 3 || bay == 4) {
                if (up > 2 && up < 9) s = out ? glass : gold;
                if (up == 9) s = carved;
            }
            if (!alive && out && (s == glass ? wear(x, y, z) < 0.7 : up > 3 && noise(h.hash() + 6, round / 5, y / 4.0) > 0.78)) s = AIR;
            b.put(x, y, z, s);
        }
        if (stair) return;
        b.put(x, g, z, polished);
        if (d > h.ring(tier) - 1 && (alive || wear(x, g, z) > 0.4)) soft(x, g + 1, z, rail);
    }

    /** The ring wall: battlements, a walk along the top, and slits to look out of. */
    private void wall(long x, long z, int u, int v, double d, int g) {
        if (Math.abs(u) <= 5 && v > 0 || wood(b.get(x, g + 2, z))) return;
        double out = h.ring(0) - d, round = Math.atan2(v, u) * h.ring(0);
        int bay = (int) Math.floorMod((long) Math.floor(round), 9);
        double fallen = alive ? 99 : (noise(h.hash() + 8, round / 14 + 40, 3) - 0.22) * 22;
        for (int up = 1; up <= 9; up++) {
            if (up > fallen + wear(x, up, z) * 2) return;
            BlockState s = bay == 0 ? pillar : up == 1 || up == 8 ? polished : brick;
            if (up == 9) {
                if (out > 1 || bay % 3 == 2) continue;
                s = brick;
            }
            if (up > 2 && up < 6 && bay == 4) s = out > 2 || out < 1 ? AIR : glass;
            if (up < 8 && up > 6 && out > 1.2) s = brick;
            b.put(x, g + up, z, s);
        }
        if (bay == 0 && out > 2.2 && alive) b.put(x, g + 9, z, lamp);
    }

    private static boolean wood(BlockState s) {
        return s.is(AbyssBlocks.HEARTWOOD_LOG.get()) || s.is(AbyssBlocks.DEAD_HEARTWOOD_LOG.get()) || s.is(AbyssBlocks.STRIPPED_HEARTWOOD_LOG.get());
    }

    /** Puts something whose shape depends on what's beside it, to be joined up when the chunk is finished. */
    private void soft(long x, int y, long z, BlockState s) {
        b.put(x, y, z, s);
        b.join(x, y, z);
    }

    // ---- Leaves ----

    private void canopy() {
        if (!alive) return;
        for (int k = 0; k < 6; k++)
            for (Hearts.Bough bough : Hearts.boughs(h, k))
                for (int n = 2; n <= 8; n++) {
                    double[] at = bough.at(n / 8.0);
                    long own = mix(bough.hash(), n, 6, 6);
                    double r = AbyssMap.range(own, 0, 4, 7.5) * (0.7 + 0.3 * n / 8);
                    double cx = at[0] + AbyssMap.range(own, 1, -3, 3), cy = at[1] + AbyssMap.range(own, 2, -1, 3), cz = at[2] + AbyssMap.range(own, 3, -3, 3);
                    if (cx + r < b.vx || cx - r > b.vx + 16 || cz + r < b.vz || cz - r > b.vz + 16) continue;
                    leaves(cx, cy, cz, r, 0.62);
                }
    }

    private void leaves(double cx, double cy, double cz, double r, double flat) {
        for (long x = Math.max(b.vx, (long) (cx - r)); x < b.vx + 16 && x <= cx + r; x++)
            for (long z = Math.max(b.vz, (long) (cz - r)); z < b.vz + 16 && z <= cz + r; z++)
                for (int y = (int) (cy - r * flat); y <= cy + r * flat; y++) {
                    double q = Math.sqrt(Math.pow((x - cx) / r, 2) + Math.pow((y - cy) / (r * flat), 2) + Math.pow((z - cz) / r, 2)) + (b.hash(x, y, z, 33) - 0.5) * 0.4;
                    if (q < 1 && b.get(x, y, z).isAir()) b.put(x, y, z, leaf);
                }
    }

    // ---- The way down ----

    /** The Heart's own chamber, and under it the hollow root, all the way to the crossing. */
    private void root() {
        double r = CHAMBER;
        double[] c = h.in(b.vx + 8, b.vz + 8);
        if (AbyssMap.hypot(c[0], c[1]) > 60) return;
        int bottom = Math.max(Slabs.MIN_Y, Slabs.downAt(AbyssMap.TIFERET) - 40), floor = crypt();
        for (long x = b.vx; x < b.vx + 16; x++)
            for (long z = b.vz; z < b.vz + 16; z++) {
                double dx = x - h.x(), dz = z - h.z(), d = AbyssMap.hypot(dx, dz), a = Math.atan2(dz, dx);
                double[] in = h.in(x, z);
                double shaft = AbyssMap.hypot(in[0], in[1] + SHAFT);
                if (d > 34) continue;
                for (int y = bottom; y < floor; y++) {
                    if (!alive && y >= DisputersHall.floor(h) - 2) {
                        BlockState s = DisputersHall.at(h, in[0], in[1], y);
                        if (s != null) b.put(x, y, z, s);
                        continue;
                    }
                    double dy = y - h.y(), far = Math.sqrt(d * d + dy * dy);
                    if (y > h.y()) {
                        // The shaft from the crypt's door, and the round chamber it opens into.
                        if (far < r || shaft < 3.6) b.put(x, y, z, AIR);
                        else if (far < r + 2 || shaft < 5.6) b.put(x, y, z, far < r + 1 && noise(h.hash() + 14, a * 5 + 20, y / 3.0) > 0.7 ? gold : sealed);
                        continue;
                    }
                    double wide = Hearts.HOLLOW, thick = Hearts.ROOT + 7 * Math.exp((y - h.y() + h.r()) / 26.0) + 1.6 * Math.sin(a * 5 + y * 0.045) + Math.sin(a * 9 - y * 0.07);
                    if (far < r && dy > -r + 3 || d < wide) b.put(x, y, z, AIR);
                    else if (far < r + 2 && dy > -r - 2) b.put(x, y, z, sealed);
                    else if (dy < -r && d < Math.min(thick, 32) && (dy < -h.r() * 0.7 || d < wide + 3)) b.put(x, y, z, gildedRoot(a, y, d, thick));
                }
                if (!alive) continue;
                // The core hangs in the middle, wound round with thin roots.
                for (int y = (int) h.y() - 3; y <= h.y() + 15; y++) {
                    double q = Math.sqrt(d * d + Math.pow(y - h.y() - 6, 2));
                    if (q < 7.5) b.put(x, y, z, q > 6.3 && Math.abs(Math.sin(a * 3 + (y - h.y()) * 0.5)) > 0.8 ? sealed : gold);
                }
                if (d < 1.6 && !(shaft < 3.6)) for (int y = (int) h.y() + 13; y < h.y() + r; y++) b.put(x, y, z, sealed);
            }
    }

    private BlockState gildedRoot(double a, int y, double d, double thick) {
        // Seams of gold wind down the outside: how you find the root from a distance, if the Heart is alive.
        return alive && d > thick - 1.5 && Math.abs(Math.sin(a * 2.5 + y * 0.03)) < 0.1 ? block("sealed_heartwood").setValue(RotatedPillarBlock.AXIS, Direction.Axis.X) : sealed;
    }

    /** How far behind the middle of the city the door in the crypt's floor is, and the crypt's floor. */
    static final int SHAFT = 8;
    /** How far the Heart's chamber reaches from its middle. */
    static final int CHAMBER = 22;

    static int crypt(Heart h) {
        return h.ground(h.tiers() - 1) - 13;
    }

    private int crypt() {
        return crypt(h);
    }

    // ---- The city ----

    /** A place to build in: a middle, a ground level, and a quarter turn. In a dead city it also decides what has fallen. */
    final class Frame {
        final int u, y, v, turn;
        final long hash;
        /** How high this building was; what's left of it in a dead city depends on it. */
        final double tall;

        Frame(int u, int y, int v, int turn, double tall, long hash) {
            this.u = u;
            this.y = y;
            this.v = v;
            this.turn = turn;
            this.tall = tall;
            this.hash = hash;
        }

        Frame moved(int x, int up, int z, int more) {
            int[] at = at(x, z);
            return new Frame(at[0], y + up, at[1], turn + more & 3, tall, hash + x * 31L + z * 7L + 1);
        }

        int[] at(int x, int z) {
            return switch (turn) {
                case 0 -> new int[] {u + x, v + z};
                case 1 -> new int[] {u - z, v + x};
                case 2 -> new int[] {u - x, v - z};
                default -> new int[] {u + z, v - x};
            };
        }

        double roll(int a, int c, int n) {
            return unit(mix(hash, a, c, n), 0);
        }

        void set(int x, int up, int z, BlockState s) {
            int[] c = at(x, z);
            double[] w = h.out(c[0], c[1]);
            long wx = (long) w[0], wz = (long) w[1];
            if (!b.inside(wx, wz)) return;
            if (!alive && up > 0 && !s.isAir() && (s = ruined(x, up, z, s)) == null) return;
            b.put(wx, y + up, wz, s.rotate(Rotation.values()[turn + h.turn() & 3]));
            if (s.getBlock() instanceof net.minecraft.world.level.block.WallBlock || s.getBlock() instanceof net.minecraft.world.level.block.CrossCollisionBlock || s.getBlock() instanceof StairBlock) b.join(wx, y + up, wz);
        }

        /** A relic lying here while nobody has it. */
        void lay(int x, int up, int z, String relic) {
            int[] c = at(x, z);
            double[] w = h.out(c[0], c[1]);
            RelicSites.lay(b, (long) w[0], y + up, (long) w[1], relic);
        }

        BlockState get(int x, int up, int z) {
            int[] c = at(x, z);
            double[] w = h.out(c[0], c[1]);
            return b.get((long) w[0], y + up, (long) w[1]);
        }

        private BlockState ruined(int x, int up, int z, BlockState s) {
            double roll = roll(x * 64 + z, up, 40), left = tall * (noise(hash + 3, x / 5.0 + 50, z / 5.0 + 50) * 1.5 - 0.12);
            if (tall > 0 && up > Math.max(2, left) + roll * 1.6) return null;
            if (s == glass) return roll < 0.72 ? null : s;
            if (s == leaf || s.getBlock() instanceof LanternBlock || s.is(Blocks.CANDLE)) return null;
            if (s == lamp && roll < 0.4) return null;
            if (roll < 0.05 && !(s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock)) return null;
            return s == brick && roll < 0.25 ? stone : s;
        }

        void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) {
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int up = y0; up <= y1; up++) set(x, up, z, s);
        }

        void stairs(int x, int up, int z, String id, Direction rise, boolean upside) {
            set(x, up, z, block(id).setValue(StairBlock.FACING, rise).setValue(StairBlock.HALF, upside ? Half.TOP : Half.BOTTOM));
        }

        /** A shut door that somebody walking {@code in} would push. */
        void door(int x, int up, int z, Direction in) {
            BlockState s = block("heartwood_door").setValue(net.minecraft.world.level.block.DoorBlock.FACING, in);
            set(x, up, z, s);
            set(x, up + 1, z, s.setValue(net.minecraft.world.level.block.DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
        }

        void slab(int x, int up, int z, String id, boolean top) {
            set(x, up, z, block(id).setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM));
        }

        void lantern(int x, int up, int z, boolean hanging) {
            set(x, up, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, hanging));
        }

        void chest(int x, int up, int z, Direction facing, String table) {
            int[] c = at(x, z);
            double[] w = h.out(c[0], c[1]);
            Direction f = facing;
            for (int k = turn + h.turn() & 3; k > 0; k--) f = f.getClockWise();
            b.chest((long) w[0], y + up, (long) w[1], f, table);
        }

        /** Says there's a table under a place that is left empty. */
        void table(int x, int up, int z) {
            int[] c = at(x, z);
            double[] w = h.out(c[0], c[1]);
            b.table((long) w[0], y + up, (long) w[1], Tables.COMMON_TABLE);
        }

        /** A column with a foot and a head. */
        void column(int x, int z, int from, int high) {
            fill(x, from, z, x, from + high - 1, z, pillar);
            set(x, from, z, carved);
            set(x, from + high - 1, z, carved);
        }

        /** An arch between two columns, along x or z, with its crown at a height. */
        void arch(int x0, int z0, int x1, int z1, int up) {
            boolean along = z0 == z1;
            int n = along ? x1 - x0 : z1 - z0;
            for (int k = 1; k < n; k++) {
                int x = along ? x0 + k : x0, z = along ? z0 : z0 + k;
                set(x, up, z, brick);
                if (k == 1) stairs(x, up - 1, z, "bethel_brick_stairs", along ? W : N, true);
                if (k == n - 1) stairs(x, up - 1, z, "bethel_brick_stairs", along ? E : S, true);
            }
            set(x0, up, z0, brick);
            set(x1, up, z1, brick);
        }

        /** A pitched roof, its ridge running along z, over walls hw and hd out from the middle. */
        void gable(int hw, int hd, int up, BlockState ends) {
            for (int k = 0; k <= hw + 1; k++) {
                int x = hw + 1 - k;
                for (int z = -hd - 1; z <= hd + 1; z++) {
                    if (x == 0) {
                        set(0, up + k, z, tile);
                        slab(0, up + k + 1, z, "gilded_tile_slab", false);
                        continue;
                    }
                    stairs(x, up + k, z, "gilded_tile_stairs", W, false);
                    stairs(-x, up + k, z, "gilded_tile_stairs", E, false);
                    if (Math.abs(z) == hd + 1 && k > 0) {
                        stairs(x, up + k - 1, z, "gilded_tile_stairs", E, true);
                        stairs(-x, up + k - 1, z, "gilded_tile_stairs", W, true);
                    }
                }
                if (k > 0) for (int side = -hd; side <= hd; side += 2 * hd) for (int q = -x; q <= x; q++) if (Math.abs(q) < x || x == 0) set(q, up + k, side, x == 0 ? tile : ends);
            }
        }

        /** A pointed round roof. */
        void cone(double r, int up, double steep) {
            int high = (int) Math.ceil(r * steep);
            for (int k = 0; k <= high; k++) {
                double at = r * (1 - k / (double) high), next = r * (1 - (k + 1.6) / high);
                for (int x = (int) -r - 1; x <= r + 1; x++)
                    for (int z = (int) -r - 1; z <= r + 1; z++) {
                        double d = AbyssMap.hypot(x, z);
                        if (d <= at && d > next) set(x, up + k, z, tile);
                    }
            }
            set(0, up + high, 0, tile);
            set(0, up + high + 1, 0, gold);
            set(0, up + high + 2, 0, rail);
        }

        /** A dome of tiles with gold ribs. */
        void dome(double r, int up) {
            for (int x = (int) -r - 1; x <= r + 1; x++)
                for (int z = (int) -r - 1; z <= r + 1; z++)
                    for (int k = 0; k <= r + 1; k++) {
                        double d = Math.sqrt(x * x + z * z + k * k * 1.0);
                        if (d > r + 0.4 || d <= r - 1.1) continue;
                        double a = Math.atan2(z, x) * 8 / Math.PI;
                        set(x, up + k, z, k == 0 ? polished : Math.abs(a - Math.round(a)) < 0.14 ? gold : tile);
                    }
            fill(0, up + (int) r, 0, 0, up + (int) r + 2, 0, pillar);
            set(0, up + (int) r + 3, 0, gold);
        }

        void ring(double r, int y0, int y1, BlockState s) {
            for (int x = (int) -r - 1; x <= r + 1; x++) for (int z = (int) -r - 1; z <= r + 1; z++) {
                double d = AbyssMap.hypot(x, z);
                if (d <= r + 0.3 && d > r - 0.8) for (int k = y0; k <= y1; k++) set(x, k, z, s);
            }
        }

        void disc(double r, int up, BlockState s) {
            for (int x = (int) -r - 1; x <= r + 1; x++) for (int z = (int) -r - 1; z <= r + 1; z++) if (AbyssMap.hypot(x, z) <= r + 0.3) set(x, up, z, s);
        }

        /** A tree with golden leaves in a round bed. */
        void tree(int x, int z) {
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if (dx != 0 || dz != 0) set(x + dx, 1, z + dz, block("bethel_brick_slab"));
            set(x, 0, z, moss);
            int high = 5 + (int) (roll(x, z, 50) * 3);
            fill(x, 1, z, x, high, z, bark);
            if (!alive) return;
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) for (int dy = -2; dy <= 2; dy++) {
                double q = Math.sqrt((dx * dx + dz * dz) / 9.5 + dy * dy / 5.0) + (roll(x * 9 + dx, z * 9 + dz, 60 + dy) - 0.5) * 0.45;
                if (q < 1 && (dx != 0 || dz != 0 || dy > 0)) set(x + dx, high + dy, z + dz, leaf);
            }
        }
    }

    private void city() {
        int top = h.tiers() - 1;
        for (int k = 1; k <= top; k++) {
            flight(k, 1, 5);
            flight(k, -1, 3);
        }
        gate();
        bridge();
        for (int a : new int[] {30, 150, 210, 270, 330}) {
            double q = Math.toRadians(a), d = h.ring(0) - 2;
            int u = (int) Math.round(Math.cos(q) * d), v = (int) Math.round(Math.sin(q) * d);
            if (near(u, v, 8) && plan.lots.stream().noneMatch(l -> l.tier() == 0 && Math.abs(l.u() - u) < l.hu() + 6 && Math.abs(l.v() - v) < l.hv() + 6)) turret(new Frame(u, h.ground(0), v, 0, 24, h.hash() + a), 5, 16);
        }
        for (Lot l : plan.lots) if (near(l.u(), l.v(), Math.max(l.hw(), l.hd()) + 5)) lot(l);
        for (int[] t : plan.trees) if (near(t[0], t[1], 5)) new Frame(t[0], h.ground(t[2]), t[1], 0, 0, h.hash() + t[0] * 77L + t[1]).tree(0, 0);
        for (CityPlan.Lamp l : plan.lamps) if (near(l.u(), l.v(), 2)) {
            Frame f = new Frame(l.u(), h.ground(l.tier()), l.v(), 0, 0, h.hash() + l.u() * 77L + l.v());
            f.set(0, 1, 0, carved);
            f.fill(0, 2, 0, 0, 4, 0, rail);
            f.set(0, 5, 0, lamp);
            f.slab(0, 6, 0, "gilded_tile_slab", false);
        }
        if (near(0, 0, 42)) {
            crypt(new Frame(0, crypt(), 0, 0, 0, h.hash() + 3));
            Cathedral.build(this);
        }
        for (CityPlan.Statue s : plan.statues) if (near(s.u(), s.v(), 2)) statue(s);
        if (!alive) litter();
    }

    private void statue(CityPlan.Statue s) {
        Frame f = new Frame((int) s.u(), s.y() - 1, (int) s.v(), 0, 0, s.hash());
        f.fill(-1, 1, -1, 1, 1, 1, block("polished_bethel_stone_slab"));
        f.set(0, 1, 0, carved);
        double[] at = h.out(s.u(), s.v());
        b.statue((long) at[0], s.y() + 1, (long) at[1], s.yaw() + h.turn() * 90, s.arms(), s.wear(), s.court(), alive);
    }

    /** Rubble, webs, and what has blown in. */
    private void litter() {
        for (long x = b.vx; x < b.vx + 16; x++)
            for (long z = b.vz; z < b.vz + 16; z++) {
                double[] in = h.in(x, z);
                double d = AbyssMap.hypot(in[0], in[1]);
                if (d > h.ring(0) - 4) continue;
                int g = h.ground(plan.tier(d));
                double roll = b.hash(x, 5, z, 34);
                if (roll > 0.09 || !b.get(x, g + 1, z).isAir() || b.get(x, g, z).isAir()) continue;
                b.put(x, g + 1, z, roll < 0.03 ? block("bethel_brick_slab") : roll < 0.045 ? stone : roll < 0.055 ? Blocks.COBWEB.defaultBlockState() : roll < 0.075 ? Blocks.GRAVEL.defaultBlockState() : block("polished_bethel_stone_slab"));
            }
    }

    /** A great stair from one tier up to the next. */
    private void flight(int tier, int way, int half) {
        int low = h.ground(tier - 1), rise = h.ground(tier) - low, edge = (int) Math.floor(h.ring(tier));
        if (!near(0, way * (edge + 7), 16)) return;
        Frame f = new Frame(0, low, 0, way > 0 ? 0 : 2, 0, h.hash() + tier);
        for (int k = 0; k < rise; k++) {
            int z = edge + rise - k;
            for (int x = -half; x <= half; x++) {
                f.fill(x, 1, z, x, k, z, brick);
                f.stairs(x, k + 1, z, "polished_bethel_stone_stairs", N, false);
                for (int up = k + 2; up < k + 7; up++) f.set(x, up, z, AIR);
            }
            for (int side = -half - 1; side <= half + 1; side += 2 * half + 2) {
                f.fill(side, 1, z, side, k + 2, z, k % 4 == 0 ? pillar : brick);
                if (k % 4 == 0 && k > 0) f.set(side, k + 3, z, k % 8 == 0 ? lamp : carved);
            }
        }
        for (int x = -half; x <= half; x++) for (int z = edge - 2; z <= edge; z++) {
            f.set(x, rise, z, polished);
            f.set(x, rise + 1, z, AIR);
        }
    }

    private void turret(Frame f, int r, int high) {
        for (int x = -r - 1; x <= r + 1; x++) for (int z = -r - 1; z <= r + 1; z++) {
            double d = AbyssMap.hypot(x, z);
            if (d > r + 0.4) continue;
            for (int up = 1; up <= high; up++) {
                BlockState s = d > r - 0.9 ? up % 6 == 0 ? polished : brick : up == 1 || up % 6 == 0 ? plank : AIR;
                int side = Math.abs(x) == r || Math.abs(z) == r ? Math.min(Math.abs(x), Math.abs(z)) : 9;
                if (side == 0 && up % 6 > 1 && up % 6 < 5) s = glass;
                if (x == 0 && z == -r + 1 && up < high) s = Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, S);
                f.set(x, up, z, s);
            }
        }
        // A door to each side; whichever isn't buried in the wall is the way in.
        f.fill(-r, 2, 0, -r, 3, 0, AIR);
        f.fill(r, 2, 0, r, 3, 0, AIR);
        f.lantern(1, 5, 1, true);
        f.lantern(1, 11, 1, true);
        for (int k = 0; k < 16; k++) {
            double a = k * Math.PI / 8;
            f.set((int) Math.round(Math.cos(a) * (r + 1)), high, (int) Math.round(Math.sin(a) * (r + 1)), carved);
        }
        f.cone(r + 1.6, high + 1, 1.7);
    }

    /** The one great gate, and the city's name over it. */
    private void gate() {
        int edge = (int) h.ring(0) - 1;
        if (!near(0, edge, 20)) return;
        Frame f = new Frame(0, h.ground(0), edge, 0, 30, h.hash() + 17);
        for (int x = -9; x <= 9; x++)
            for (int z = -3; z <= 2; z++)
                for (int up = 1; up <= 17; up++) {
                    int a = Math.abs(x);
                    double arch = up <= 7 ? 4 : 4 - Math.pow((up - 7) / 4.0, 1.7) * 4;
                    if (a <= arch && up < 12) {
                        f.set(x, up, z, AIR);
                        continue;
                    }
                    f.set(x, up, z, a == Math.ceil(arch + 0.01) && up < 12 && (z == 2 || z == -3) ? carved : up == 17 && (x + 20) % 2 == 0 || up == 16 || up == 12 ? polished : up == 17 ? AIR : brick);
                }
        for (int x = -4; x <= 4; x++) f.set(x, 14, 2, mosaic);
        turret(f.moved(-10, 0, 0, 0), 5, 22);
        turret(f.moved(10, 0, 0, 0), 5, 22);
        for (int side = -5; side <= 5; side += 10) f.set(side, 5, 3, lamp);
        double[] at = h.out(0, edge + 3.2);
        b.words(at[0], h.ground(0) + 13, at[1], h.turn() * 90, h.name(), alive);
        double[] back = h.out(0, edge - 3.7);
        b.words(back[0], h.ground(0) + 13, back[1], h.turn() * 90 + 180, h.name(), alive);
    }

    /** The pilgrims' bridge: out from the gate on one long arch, to a round landing. */
    private void bridge() {
        int from = (int) h.ring(0) + 1, length = 46;
        if (!near(0, from + length / 2.0, length / 2.0 + 20)) return;
        Frame f = new Frame(0, h.ground(0), from, 0, 0, h.hash() + 18);
        for (int z = 0; z <= length; z++) {
            double k = z / (double) length, under = 3 + 15 * Math.pow(Math.abs(2 * k - 1), 2.4);
            boolean gone = !alive && z > 14 && noise(h.hash() + 18, z / 4.0, 2) > 0.62;
            for (int x = -6; x <= 6; x++) {
                int a = Math.abs(x);
                if (gone && f.roll(x, z, 2) < 0.8) continue;
                for (int d = 0; d <= under; d++) if (d < 3 || a > 3 || d > under - 1.5) f.set(x, -d, z, d == 0 ? a == 6 ? carved : a <= 1 && z % 8 < 3 ? mosaic : polished : brick);
                if (a == 6) f.set(x, 1, z, rail);
                if (a == 6 && z % 9 == 4) {
                    f.fill(x, 1, z, x, 3, z, pillar);
                    f.set(x, 4, z, lamp);
                }
            }
        }
        Frame end = f.moved(0, 0, length + 11, 0);
        for (int x = -13; x <= 13; x++)
            for (int z = -13; z <= 13; z++) {
                double d = AbyssMap.hypot(x, z);
                if (d > 12.4) continue;
                for (int k = 0; k <= Math.pow(1 - d / 13, 0.7) * 17 + 1; k++) end.set(x, -k, z, k == 0 ? d < 3 ? mosaic : d > 11 ? carved : polished : k < 3 ? brick : block("gilt_marble"));
                if (d > 11.4 && !(z < 0 && Math.abs(x) < 6) && !(z > 0 && Math.abs(x) < 4)) end.set(x, 1, z, rail);
            }
        end.lantern(0, 1, 0, false);
    }

    /** Ground for a building that stands out past the ring wall: the wall opened, a floor laid, and stone drawn in under it to the wood. */
    private void terrace(Lot l) {
        double ring = h.ring(0);
        int hu = l.hu() + 2, hv = l.hv() + 2, g = h.ground(0);
        if (l.tier() > 0 || AbyssMap.hypot(Math.abs(l.u()) + l.hu(), Math.abs(l.v()) + l.hv()) < ring - 6) return;
        for (int u = l.u() - hu; u <= l.u() + hu; u++)
            for (int v = l.v() - hv; v <= l.v() + hv; v++) {
                double d = AbyssMap.hypot(u, v);
                if (d < ring - 3.6) continue;
                int edge = Math.min(hu - Math.abs(u - l.u()), hv - Math.abs(v - l.v()));
                double[] at = h.out(u, v);
                long x = (long) at[0], z = (long) at[1];
                for (int up = 1; up <= 9; up++) b.put(x, g + up, z, AIR);
                boolean rim = edge == 0 && d > ring;
                b.put(x, g, z, rim || edge == 1 ? polished : brick);
                if (rim && (alive || wear(x, g, z) > 0.35)) soft(x, g + 1, z, rail);
                // Arches under it: thick at the piers, and thinner the further out it gets.
                double out = d - ring, deep = 3 + Math.max(0, 13 - out * 0.7) + (Math.floorMod(u + v, 7) < 2 ? 5 : 0) - (edge == 0 ? 2 : 0);
                for (int down = 1; down <= deep; down++) if (!wood(b.get(x, g - down, z))) b.put(x, g - down, z, down == 1 && rim ? carved : down > deep - 1 ? stone : brick);
            }
    }

    private void lot(Lot l) {
        double tall = switch (l.type()) {
            case HOUSE -> 13;
            case TOWER_HOUSE -> 22;
            case COURT, GARDEN, TOMBS, FOUNTAIN, THEATRE -> 0;
            case BELFRY, LIGHTHOUSE -> 34;
            case WHEEL, HAND, SHIP -> 60;
            default -> 14;
        };
        terrace(l);
        Frame f = new Frame(l.u(), h.ground(l.tier()), l.v(), l.turn(), tall, l.hash());
        switch (l.type()) {
            case HOUSE -> Buildings.house(this, f, l.hw(), l.hd());
            case TOWER_HOUSE -> Buildings.towerHouse(this, f);
            case COURT -> Buildings.court(this, f, l);
            case MARKET -> Buildings.market(this, f);
            case CLOISTER -> Buildings.cloister(this, f);
            case FOUNTAIN -> Buildings.fountain(this, f);
            case SCRIPTORIUM -> Buildings.scriptorium(this, f);
            case BELFRY -> Buildings.belfry(this, f);
            case THEATRE -> Buildings.theatre(this, f);
            case GARDEN -> Buildings.garden(this, f);
            case TOMBS -> Buildings.tombs(this, f);
            case TREASURY -> Buildings.treasury(this, f);
            case WHEEL -> Buildings.wheel(this, f);
            case LIGHTHOUSE -> Buildings.lighthouse(this, f);
            case HAND -> Buildings.hand(this, f);
            case SHIP -> Buildings.ship(this, f);
        }
    }

    /**
     * Under the cathedral: a vaulted hall, and in its floor the door to the way down, with a lamp for each trial. It's big
     * enough to be fought in. Two stairs come down into it, and three doorways lead off it to chapels for the dead.
     */
    private void crypt(Frame f) {
        for (int x = -11; x <= 11; x++)
            for (int z = -17; z <= 13; z++)
                for (int up = 0; up <= 11; up++) {
                    boolean wall = Math.abs(x) == 11 || z == -17 || z == 13;
                    double vault = 10.6 - Math.pow(Math.floorMod(x + 13, 8) - 4, 2) * 0.16;
                    f.set(x, up, z, up == 0 ? Math.abs(x) < 4 && Math.abs(z + SHAFT) < 4 ? polished : (x + z & 3) == 0 ? carved : brick : wall || up > vault ? brick : AIR);
                }
        chapel(f.moved(0, 0, 17, 0));
        chapel(f.moved(-15, 0, 9, 1));
        chapel(f.moved(15, 0, 9, 3));
        for (int x = -9; x <= 9; x += 6) for (int z = -15; z <= 11; z += 5) if (Math.abs(x) == 9 ? z != 10 : Math.abs(z + SHAFT) > 4 && z > -15) {
            f.column(x, z, 1, 8);
            if (Math.abs(x) == 9 && z % 2 == 0) f.lantern(x > 0 ? 8 : -8, 6, z, true);
        }
        for (int x = -3; x <= 3; x++)
            for (int z = -3; z <= 3; z++) {
                boolean rim = Math.abs(x) == 3 || Math.abs(z) == 3;
                f.set(x, 0, z - SHAFT, rim ? sealed : block("crypt_door"));
                for (int k = 1; k < 4; k++) f.set(x, -k, z - SHAFT, rim ? sealed : AIR);
            }
        // Three lamps over it, on the end wall.
        for (int k = -1; k <= 1; k++) {
            f.fill(k * 3 - 1, 2, -16, k * 3 + 1, 5, -16, polished);
            f.set(k * 3, 4, -16, block("trial_lamp"));
        }
        // Tombs down both sides.
        for (int side = -1; side <= 1; side += 2) for (int z = -3; z <= 2; z += 5) {
            f.fill(side * 6, 1, z, side * 7, 1, z + 2, polished);
            for (int k = 0; k < 3; k++) f.slab(side * 6, 2, z + k, "polished_bethel_stone_slab", false);
            for (int k = 0; k < 3; k++) f.slab(side * 7, 2, z + k, "polished_bethel_stone_slab", false);
        }
        f.chest(-10, 1, -15, S, alive ? "tiferet_house" : "tiferet_dead");
        f.chest(10, 1, -15, S, alive ? "tiferet_house" : "tiferet_dead");
    }

    /** A small room off the crypt, with a doorway in its near wall and someone lying in it. */
    private void chapel(Frame f) {
        for (int x = -4; x <= 4; x++)
            for (int z = -4; z <= 4; z++)
                for (int up = 0; up <= 6; up++) {
                    boolean wall = Math.abs(x) == 4 || Math.abs(z) == 4, door = z == -4 && Math.abs(x) <= 1 && up > 0 && up < (x == 0 ? 5 : 4);
                    f.set(x, up, z, up == 0 ? polished : door ? AIR : wall || up == 6 ? brick : AIR);
                }
        // Shut behind whoever's in there. The Doorkeeper uses these.
        for (int up = 1; up <= 4; up++) for (int x = -1; x <= 1; x++) if (x != 0 || up > 2) f.set(x, up, -4, x == 0 && up == 3 ? polished : brick);
        f.door(0, 1, -4, S);
        f.fill(-1, 1, 0, 1, 1, 2, polished);
        for (int x = -1; x <= 1; x++) for (int z = 0; z <= 2; z++) f.slab(x, 2, z, "polished_bethel_stone_slab", false);
        f.lantern(0, 5, -1, true);
    }

    BlockState mosaic() { return mosaic; }
    BlockState lamp() { return lamp; }
    BlockState gold() { return gold; }
}
