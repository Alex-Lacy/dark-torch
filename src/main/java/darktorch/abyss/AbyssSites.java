package darktorch.abyss;

import java.util.ArrayList;
import java.util.List;

import darktorch.DarkFluids;
import darktorch.abyss.AbyssGenerator.Builder;
import darktorch.abyss.AbyssMap.Island;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;

/** The built things of the Abyss: what stands in the level middle of an island. Each chunk builds the part inside it. */
final class AbyssSites {

    private AbyssSites() {}

    static void build(Builder b, Island i) {
        if (i.find() >= 0) {
            b.doubting = i.slab() == AbyssMap.DAAT;
            finds(b, i);
            if (b.doubting && i.find() != Finds.stacked(i.slab())) coffer(new Site(b, i), 5, FindSites.real(i.find()));
            b.doubting = false;
            return;
        }
        finds(b, i);
        if (i.slab() == AbyssMap.NETZACH) {
            NetzachSites.build(new Site(b, i));
            return;
        }
        if (i.slab() == AbyssMap.YESOD) {
            YesodSites.build(new Site(b, i));
            return;
        }
        double reach = AbyssMap.flat(i) + 4;
        if (reach == 4) switch (i.kind()) {
            case WEEPING, LOAM, RAIN, THUNDER, SCAR, MEADOW, BLADES, SCORCHED -> {}
            default -> { return; }
        }
        Site s = new Site(b, i);
        switch (i.kind()) {
            case ARRIVAL -> arrival(s);
            case POOL -> pool(s);
            case REMNANT -> {
                switch (AbyssPlaces.remnant(i)) {
                    case 0, 3, 4 -> KeterRemnants.build(s, AbyssPlaces.remnant(i));
                    case 1 -> doorway(s);
                    case 2 -> stair(s);
                    default -> casts(s);
                }
            }
            case STACKS -> stacks(s);
            case CAMP -> camp(s);
            case TARN -> tarn(s);
            case GRAVEYARD -> graveyard(s);
            case WEEPING -> spires(s);
            case BARROW -> barrow(s);
            case LOAM, RAIN -> {
                if (AbyssMap.court(s.i)) {
                    fountain(s);
                    return;
                }
                puddles(s);
                needles(s);
                crystals(s);
            }
            case MEADOW -> puddles(s);
            case THUNDER -> crystals(s);
            case SCAR -> {
                needles(s);
                crystals(s);
            }
            case ICE -> frozen(s);
            case SHRINE -> shrine(s);
            case HOSPICE -> hospice(s);
            case PALACE -> Palace.build(s);
            case SCORCHED -> {
                fumaroles(s);
                pillories(s);
            }
            case CINDER, VENT -> {
                lava(s);
                fumaroles(s);
            }
            case BLADES -> {
                fumaroles(s);
                blades(s);
            }
            case SLAG -> {
                lava(s);
                heaps(s);
                forge(s);
                fumaroles(s);
                petards(s);
            }
            case TRIAL -> ring(s);
            case STATUES -> statues(s);
            case GROVE -> grove(s);
            case DOUBT, DOUBT_CAMP, DOUBT_WOOD, DOUBT_GROVE, BORROWED -> doubt(s, i);
            default -> {}
        }
    }

    /** Everything small that's on an island, each where it found room. */
    private static void finds(Builder b, Island i) {
        java.util.List<Spots.Spot> all = Spots.of(i);
        for (int n = 0; n < all.size(); n++) {
            Spots.Spot s = all.get(n);
            FindSites.build(new Site(b, i, (long) Math.floor(s.x()), s.y(), (long) Math.floor(s.z()), s.hash()), s.find(), n == 0 && i.find() >= 0);
        }
    }

    // ---- The Ferryman's piers ----

    /** A stone deck round a trunk and a pier running out from it: over the water in Binah, off a bare rock in Da'at. */
    static void landing(Builder b, AbyssMap.Trunk t) {
        if (t == null) return;
        Daat.Landing l = Daat.landing(t, b.slab);
        boolean rock = b.slab == AbyssMap.DAAT;
        BlockState deck = block("polished_nightstone"), edge = block("nightstone_bricks"), old = block("cracked_nightstone_bricks"), under = block("nightstone");
        double r = t.r() * 1.15;
        for (long x = b.vx; x < b.vx + 16; x++)
            for (long z = b.vz; z < b.vz + 16; z++) {
                double dx = x + 0.5 - t.x(), dz = z + 0.5 - t.z(), d = AbyssMap.hypot(dx, dz), along = dx * l.dx() + dz * l.dz(), across = Math.abs(dx * l.dz() + dz * l.dx());
                double ragged = AbyssMap.noise(t.hash(), x / 5.0, z / 5.0);
                // The way down starts where the path meets the trunk: a gap in the rock, a lamp either side of it, and more lamps in the bark below.
                if (rock && along > 0 && along > t.r() - 1 && along < t.r() + 2.6) {
                    if (across < 1) continue;
                    if (across > 1 && across < 2 && along > t.r() + 1.6) b.put(x, l.y() + 2, z, block("marah_lamp"));
                }
                if (rock && along >= t.r() && along < t.r() + 1 && across > 1 && across < 2) for (int y = l.y() - 14; y > Daat.DEEP_Y + 40; y -= 26) b.put(x, y, z, block("marah_lamp"));
                boolean pier = along > 0 && along < r + 13 && across < 2;
                if (!pier && d > r + (rock ? 5 + ragged * 5 : 4.4)) continue;
                boolean rim = pier ? across > 1 : d > r + 3.4;
                int deep = rock ? pier && d > r + 8 ? 1 : 2 + (int) (Math.max(0, 1 - (d - r) / 10) * 9 * ragged) : pier && d > r + 5 ? 1 : 4;
                if (b.get(x, l.y() + 1, z).is(AbyssBlocks.VEILBARK.get()) || b.get(x, l.y() + 1, z).is(AbyssBlocks.EBONWOOD_LOG.get()) || b.get(x, l.y() + 1, z).is(AbyssBlocks.STRIPPED_EBONWOOD_LOG.get())) continue;
                for (int k = 0; k <= deep; k++) b.put(x, l.y() + 1 - k, z, k > 0 ? under : rock && !pier ? under : rim ? b.hash(x, 0, z, 90) < 0.3 ? old : edge : deck);
                for (int k = along > 0 && along < t.r() + 2.6 && across < 2 && rock ? 3 : 2; k < 6; k++) b.put(x, l.y() + k, z, Blocks.AIR.defaultBlockState());
                // A low broken wall runs round the rock and down the pier: in the grey you wouldn't see the edge.
                if (rock && (pier ? across > 1 && d > r + 4 && along < r + 12 : d > r + 4 + ragged * 5) && b.hash(x, 1, z, 90) < 0.86) b.put(x, l.y() + 2, z, block("nightstone_brick_wall"));
                // Piles stand in the water under the pier, and a pair of lamps at its end.
                if (pier && across > 1 && Math.floorMod((long) Math.floor(along - r), 5) == 1) {
                    for (int k = 1; k < 9; k++) b.put(x, l.y() + 1 - k, z, edge);
                    b.put(x, l.y() + 2, z, block("nightstone_brick_wall"));
                    if (along > r + 9) b.put(x, l.y() + 3, z, block("marah_lamp"));
                }
            }
        if (rock) lie(b, l, r);
    }

    /**
     * The first thing on the rock: a chest on a little mound of what the islands are made of, beside the way to the trunk. Neither is there, and whoever
     * reaches for it learns so with stone under their feet (AL, 31 December: "a false chest on a small false pedestal").
     */
    private static void lie(Builder b, Daat.Landing l, double r) {
        long cx = (long) Math.floor(l.trunk().x() + l.dx() * (r + 3) + l.dz() * 4.5), cz = (long) Math.floor(l.trunk().z() + l.dz() * (r + 3) - l.dx() * 4.5);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            int out = Math.max(Math.abs(dx), Math.abs(dz));
            if (out == 2 && Math.abs(dx) + Math.abs(dz) > 3) continue;
            // The rock goes on under it, whatever its edge does there.
            for (int k = 0; k <= 1; k++) b.put(cx + dx, l.y() + 1 - k, cz + dz, block("nightstone"));
            for (int k = 2; k < 5; k++) b.put(cx + dx, l.y() + k, cz + dz, Blocks.AIR.defaultBlockState());
            if (out < 2) b.put(cx + dx, l.y() + 2, cz + dz, block(Math.abs(dx) + Math.abs(dz) == 2 ? "doubt_stone" : "doubt_earth"));
        }
        // It faces whoever comes in off the pier.
        Direction to = Direction.getApproximateNearest(l.dx(), 0, l.dz());
        b.put(cx, l.y() + 3, cz, block("doubt_chest").setValue(net.minecraft.world.level.block.ChestBlock.FACING, to), "darktorch:floor_chest", t -> {});
    }

    // ---- Tiferet's islands ----

    /** Two or three facing pairs left standing on an island of their own, with whatever was built round them mostly gone. */
    private static void statues(Site s) {
        int pairs = 2 + (int) (s.roll(0, 0, 85) * 1.99);
        for (int k = 0; k < pairs; k++) {
            int z = (k * 2 - pairs + 1) * 4;
            double roll = s.roll(k, 1, 85);
            CityPlan.Arms one = roll < 0.4 ? CityPlan.Arms.SWORD : roll < 0.65 ? CityPlan.Arms.SPEAR : roll < 0.85 ? CityPlan.Arms.BOW : CityPlan.Arms.TRUMPET;
            for (int side = -1; side <= 1; side += 2) {
                s.fill(side * 5 - 1, 1, z - 1, side * 5 + 1, 1, z + 1, block("polished_bethel_stone_slab"));
                s.set(side * 5, 1, z, block("chiseled_bethel_stone"));
                double worn = s.roll(k, 2 + side, 86);
                float yaw = side > 0 ? 90 : -90;
                s.b.statue(s.wx(side * 5, z), s.y + 2, s.wz(side * 5, z), yaw + s.turn * 90, side < 0 && one == CityPlan.Arms.SPEAR ? CityPlan.Arms.SHIELD : one, worn < 0.2 ? 2 : worn < 0.6 ? 1 : 0, -1, false);
            }
        }
        for (int x = -3; x <= 3; x++) for (int z = -9; z <= 9; z++) if (s.roll(x, z, 87) < 0.75) s.set(x, 0, z, Math.abs(x) == 3 ? block("chiseled_bethel_stone") : s.roll(x, z, 88) < 0.5 ? block("polished_bethel_stone") : block("bethel_bricks"));
        for (int side = -1; side <= 1; side += 2) for (int z = -9; z <= 9; z += 6) {
            int high = 1 + (int) (s.roll(side, z, 89) * 7);
            s.fill(side * 8, 1, z, side * 8, high, z, block("bethel_pillar"));
            if (high > 6) s.set(side * 8, high + 1, z, block("chiseled_bethel_stone"));
        }
        if (s.roll(1, 1, 90) < 0.5) s.chest(0, 1, -9, S, "tiferet_dead");
    }

    /**
     * The grove of the King of the Wood, as it was at Nemi: one tree with gold leaves standing at the edge of a still lake, with its
     * back to it, and before it a half circle of trodden earth. {@link Grove} knows where the tree is and which way it faces.
     */
    private static void grove(Site s) {
        BlockState gold = block("gold_leaves"), log = block("heartwood_log"), moss = block("sun_moss"), marble = block("gilt_marble"), water = DarkFluids.BRIGHTWATER_BLOCK.get().defaultBlockState();
        for (int x = -24; x <= 24; x++) for (int z = -24; z <= 24; z++) {
            double d = AbyssMap.hypot(x, z), ragged = s.roll(x / 2, z / 2, 91) * 1.6;
            if (AbyssMap.column(s.i, s.wx(x, z) + 0.5, s.wz(x, z) + 0.5) == null) continue;
            double lake = AbyssMap.hypot(x * 0.8, z + 11.5) + ragged * 0.5, ground = AbyssMap.hypot(x, z - 0.5);
            if (d > 20.5) continue;
            for (int up = 1; up <= 7; up++) s.set(x, up, z, Blocks.AIR.defaultBlockState());
            for (int k = -2; k < 0; k++) s.set(x, k, z, marble);
            boolean trodden = z > -1 && ground < 12.3 - ragged * 0.4;
            if (lake < 9.2 && z < -2) {
                // Knee deep, and one step deeper in the middle.
                boolean deep = lake < 5.5;
                s.set(x, -2, z, marble);
                s.set(x, -1, z, deep ? water : s.roll(x, z, 96) < 0.3 ? Blocks.SAND.defaultBlockState() : marble);
                s.set(x, 0, z, water);
            } else if (trodden) {
                double n = s.roll(x, z, 97);
                s.set(x, 0, z, ground > 10.8 && n < 0.45 ? moss : n < 0.62 ? Blocks.PACKED_MUD.defaultBlockState() : n < 0.92 ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.ROOTED_DIRT.defaultBlockState());
            } else {
                s.set(x, 0, z, moss);
                if (s.roll(x, z, 98) < 0.07 && d < 20) s.set(x, 1, z, s.roll(x, z, 99) < 0.5 ? Blocks.SHORT_DRY_GRASS.defaultBlockState() : Blocks.DEAD_BUSH.defaultBlockState());
            }
        }
        // The tree: thick at the foot, leaning a little over the ground, and nothing else near it.
        for (int x = -2; x <= 1; x++) for (int z = -3; z <= 0; z++) {
            boolean ex = x == -2 || x == 1, ez = z == -3 || z == 0;
            int high = ex && ez ? 0 : ex || ez ? 1 + (int) (s.roll(x, z, 100) * 2) : 11;
            for (int up = 0; up <= high; up++) s.set(x, up, z, up > 0 && (ex || ez) ? block("heartwood_log") : log);
        }
        int[][] limbs = {{5, 8, 3}, {-5, 7, 4}, {1, 9, 6}, {-6, 8, -3}, {5, 9, -5}, {-1, 10, -7}};
        for (int[] l : limbs) for (int k = 1; k <= 10; k++) {
            double t = k / 10.0;
            s.set((int) Math.round(l[0] * t - 0.5), (int) Math.round(6 + (l[1] - 6) * t), (int) Math.round(-1.5 + (l[2] + 1.5) * t), log);
        }
        for (int[] l : limbs) crown(s, l[0], l[1] + 1, l[2], 3.6, 2.4, gold);
        crown(s, 0, 12, -1, 4.8, 3, gold);
        // Boughs that hang low enough to break, either side of the ground and never over the middle of it.
        for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 3; k++) {
            int x = side * (5 + k), z = 2 - k * 2, low = 3 + k % 2;
            for (int up = low; up < 8; up++) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                // A single tip, and broader the higher it goes.
                int off = Math.abs(dx) + Math.abs(dz);
                if (off == 0 || s.roll(x * 9 + dx * 3 + dz, up, 101) < (up - low) * 0.28 - (off - 1) * 0.3) s.set(x + dx, up, z + dz, gold);
            }
        }
        // Old heartwood stands round the far side of the lake and thins out towards the front.
        for (int k = 0; k < 9; k++) {
            double a = Math.PI * (0.94 + k * 0.139) + (s.roll(k, 0, 92) - 0.5) * 0.12, d = 17.6 + s.roll(k, 1, 92) * 2;
            int x = (int) Math.round(Math.cos(a) * d), z = (int) Math.round(Math.sin(a) * d), high = 6 + (int) (s.roll(k, 2, 92) * 5);
            if (AbyssMap.column(s.i, s.wx(x, z) + 0.5, s.wz(x, z) + 0.5) == null) continue;
            s.fill(x, 0, z, x, high, z, log);
            crown(s, x, high, z, 3.1, 2.2, block("heartwood_leaves"));
        }
    }

    private static void crown(Site s, int x, int y, int z, double wide, double tall, BlockState leaf) {
        int w = (int) Math.ceil(wide), t = (int) Math.ceil(tall);
        for (int dx = -w; dx <= w; dx++) for (int dz = -w; dz <= w; dz++) for (int dy = -t; dy <= t; dy++) {
            double q = Math.sqrt((dx * dx + dz * dz) / (wide * wide) + dy * dy / (tall * tall)) + (s.roll((x + dx) * 9 + dy, (z + dz) * 9 - dy, 93) - 0.5) * 0.45;
            if (q < 1 && s.b.get(s.wx(x + dx, z + dz), s.y + y + dy, s.wz(x + dx, z + dz)).isAir()) s.set(x + dx, y + dy, z + dz, leaf);
        }
    }

    // ---- Doubts ----

    private static void doubt(Site s, Island i) {
        boolean sure = Eden.real(i) != null;
        BlockState log = block(sure ? "sure_log" : "doubt_log"), leaf = block(sure ? "sure_leaves" : "doubt_leaves"), wood = block("doubt_planks");
        if (i.kind() != AbyssMap.Kind.BORROWED) for (int k = 0; k < 9; k++) {
            int dx = (int) (s.roll(k, 0, 80) * 13) - 6, dz = (int) (s.roll(k, 1, 80) * 13) - 6;
            if (Math.abs(dx) + Math.abs(dz) > 2 && s.roll(k, 2, 80) < 0.7) s.set(dx, 1, dz, block("doubt_bush"));
        }
        if (i.kind() == AbyssMap.Kind.DOUBT_CAMP) {
            // A lean-to, open towards the chest, with a lamp hung in it.
            for (int dx = -2; dx <= 2; dx++) {
                for (int k = 0; k < 4; k++) s.set(dx, 4 - k, -2 - k, wood);
                s.set(dx, 4, -1, wood);
            }
            for (int side = -2; side <= 2; side += 4) s.fill(side, 1, -1, side, 3, -1, log);
            s.set(0, 3, -1, block("doubt_lantern"));
        } else if (i.kind() == AbyssMap.Kind.DOUBT_WOOD || i.kind() == AbyssMap.Kind.DOUBT_GROVE) for (int k = 0, n = i.kind() == AbyssMap.Kind.DOUBT_WOOD ? 6 : 11; k < n; k++) {
            // A few trees about, or a ring of them round one that stands alone.
            double a = (k + s.roll(k, 3, 81) * (n == 6 ? 0.6 : 0.3)) * Math.PI * 2 / n, d = n == 6 ? 4.5 + s.roll(k, 4, 81) * 3 : 14.5 + s.roll(k, 4, 81) * 2;
            int dx = (int) Math.round(Math.cos(a) * d), dz = (int) Math.round(Math.sin(a) * d), high = 4 + (int) (s.roll(k, 5, 81) * 3);
            for (int y = high - 2; y <= high + 1; y++) {
                int w = y > high - 1 ? 1 : 2;
                // Those of a ring lean in toward the one in the middle.
                int inX = n == 11 ? -(int) Math.signum(Math.round(dx / 10.0)) : 0, inZ = n == 11 ? -(int) Math.signum(Math.round(dz / 10.0)) : 0;
                for (int ox = -w; ox <= w; ox++) for (int oz = -w; oz <= w; oz++) if (Math.abs(ox) + Math.abs(oz) < w * 2) s.set(dx + ox + inX, y, dz + oz + inZ, leaf);
            }
            s.fill(dx, 0, dz, dx, high, dz, log);
        }
        if (i.kind() == AbyssMap.Kind.DOUBT_GROVE) Eden.build(s);
        // At the foot of a Tree of Knowledge there's always one that's there, with the serpent on it. Nothing on an island that's there is a Doubt.
        if (Eden.real(i) == Eden.Tree.KNOWLEDGE) coffer(s, 1, 1);
        else if (s.roll(0, 0, 82) < 0.88) coffer(s, 1, sure ? 1 : 1 / 12.0);
        else if (i.kind() == AbyssMap.Kind.DOUBT) belt(s);
    }

    /** The mark of a belt in the dust of an island that isn't there. Once in a long while the Belt of Truth is in it, and nothing else on the island is real. */
    private static void belt(Site s) {
        BlockState mark = block("doubt_stone");
        for (int dx = -5; dx <= 5; dx++) for (int dz = -2; dz <= 2; dz++) {
            s.set(dx, 1, dz, Blocks.AIR.defaultBlockState());
            // A strap across, and the square of its buckle round the middle.
            boolean buckle = Math.max(Math.abs(dx), Math.abs(dz)) == 2 && Math.abs(dx) <= 2, strap = dz == 0 && Math.abs(dx) > 2;
            if (buckle || strap) s.set(dx, 0, dz, mark);
        }
        if (s.roll(0, 2, 82) * 18 < 1) RelicSites.lay(s.b, s.wx(0, 0), s.y + 1, s.wz(0, 0), "belt_of_truth");
    }

    /** Da'at's chests: so much of the time there, and otherwise not. */
    private static void coffer(Site s, int z, double real) {
        boolean doubting = s.b.doubting;
        s.b.doubting = false;
        if (s.roll(0, 1, 82) < real) s.chest(0, 1, z, S, "daat");
        else s.b.put(s.wx(0, z), s.y + 1, s.wz(0, z), block("doubt_chest").setValue(net.minecraft.world.level.block.ChestBlock.FACING, s.face(S)), "darktorch:floor_chest", t -> {});
        s.b.doubting = doubting;
    }

    /** Our blocks by name. Building asks for them thousands of times a chunk. */
    private static final java.util.concurrent.ConcurrentHashMap<String, BlockState> BLOCKS = new java.util.concurrent.ConcurrentHashMap<>();

    static BlockState block(String id) {
        BlockState known = BLOCKS.get(id);
        if (known == null) BLOCKS.put(id, known = find(id));
        return known;
    }

    private static BlockState find(String id) {
        return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("darktorch", id)).defaultBlockState();
    }

    /** Places blocks round an island's middle, turned a quarter turn or more by its hash. dy 1 is the first block above the ground. */
    static final class Site {
        final Builder b;
        final Island i;
        final long x, z, hash;
        final int y, turn;

        Site(Builder b, Island i) {
            this(b, i, (long) Math.floor(i.x()), (int) Math.floor(i.y()), (long) Math.floor(i.z()), i.hash());
        }

        /** A place on an island other than its middle, with a hash of its own. */
        Site(Builder b, Island i, long x, int y, long z, long hash) {
            this.b = b;
            this.i = i;
            this.x = x;
            this.y = y;
            this.z = z;
            this.hash = hash;
            turn = (int) (AbyssMap.unit(hash, 61) * 4);
        }

        /** One that faces a way of somebody's choosing. */
        Site(Builder b, Island i, long x, int y, long z, long hash, int turn) {
            this.b = b;
            this.i = i;
            this.x = x;
            this.y = y;
            this.z = z;
            this.hash = hash;
            this.turn = turn;
        }

        long wx(int dx, int dz) {
            return x + switch (turn) { case 0 -> dx; case 1 -> -dz; case 2 -> -dx; default -> dz; };
        }

        long wz(int dx, int dz) {
            return z + switch (turn) { case 0 -> dz; case 1 -> dx; case 2 -> -dz; default -> -dx; };
        }

        Direction face(Direction d) {
            for (int k = 0; k < turn; k++) d = d.getClockWise();
            return d;
        }

        void set(int dx, int dy, int dz, BlockState s) {
            b.put(wx(dx, dz), y + dy, wz(dx, dz), s);
        }

        void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) {
            for (int dx = x0; dx <= x1; dx++) for (int dy = y0; dy <= y1; dy++) for (int dz = z0; dz <= z1; dz++) set(dx, dy, dz, s);
        }

        void stairs(int dx, int dy, int dz, String id, Direction up) {
            set(dx, dy, dz, block(id).setValue(StairBlock.FACING, face(up)));
        }

        double roll(int a, int c, int n) {
            return AbyssMap.unit(AbyssMap.mix(hash, a, c, n), 0);
        }

        /** Clears whatever stands over a rectangle, down to the ash lying on its floor. */
        void clear(int x0, int z0, int x1, int z1, int up) {
            fill(x0, 2, z0, x1, up, z1, Blocks.AIR.defaultBlockState());
        }

        /** Lays a cloth over what's here, and somebody kneels facing it, that way off. */
        void cover(int dx, int dy, int dz, int kx, int ky, int kz, Direction facing) {
            b.cover(wx(dx, dz), y + dy, wz(dx, dz));
            b.put(wx(kx, kz), y + ky, wz(kx, kz), block("mourner").setValue(MournerBlock.FACING, face(facing)), "darktorch:mourner", t -> {});
        }

        void chest(int dx, int dy, int dz, Direction facing, String table) {
            b.chest(wx(dx, dz), y + dy, wz(dx, dz), face(facing), table);
        }

        /** A chest so much of the time, and otherwise a barrel of ordinary things. */
        void chest(int dx, int dy, int dz, Direction facing, String table, double share) {
            if (roll(dx * 31 + dy, dz, 380) < share) chest(dx, dy, dz, facing, table);
            else b.goods(wx(dx, dz), y + dy, wz(dx, dz));
        }

        void chest(int dx, int dy, int dz, Direction facing, String table, boolean wet) {
            b.chest(wx(dx, dz), y + dy, wz(dx, dz), face(facing), table, wet);
        }

        /** The free place on top of a table. */
        void table(int dx, int dy, int dz, int oneIn) {
            b.table(wx(dx, dz), y + dy, wz(dx, dz), oneIn);
        }
    }

    private static final Direction N = Direction.NORTH, S = Direction.SOUTH, E = Direction.EAST, W = Direction.WEST;

    /** The way home: a ring laid flat in the ash like a fallen halo. Stand in it and it lifts you out (see AbyssRules). */
    private static void arrival(Site s) {
        for (int dx = -5; dx <= 5; dx++)
            for (int dz = -5; dz <= 5; dz++) {
                double d = AbyssMap.hypot(dx, dz);
                if (d > 4.6) continue;
                s.set(dx, 0, dz, d > 3.4 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : d > 2.4 ? block("inscribed_halo_stone") : block("polished_crownstone"));
                for (int k = 1; k < 4; k++) s.set(dx, k, dz, Blocks.AIR.defaultBlockState());
            }
    }

    private static void pool(Site s) {
        double wide = 2.6 + 2 * AbyssMap.unit(s.i.hash(), 62);
        for (int dx = -7; dx <= 7; dx++)
            for (int dz = -7; dz <= 7; dz++) {
                double d = AbyssMap.hypot(dx, dz) + (AbyssMap.noise(s.i.hash() + 63, dx / 2.5, dz / 2.5) - 0.5) * 1.8;
                if (d > wide + 1.8) continue;
                s.set(dx, -3, dz, block("crownstone"));
                s.set(dx, -2, dz, block("crownstone"));
                if (d <= wide) {
                    s.set(dx, -1, dz, d < wide - 1.4 ? DarkFluids.BRIGHTWATER_BLOCK.get().defaultBlockState() : block("crownstone"));
                    s.set(dx, 0, dz, DarkFluids.BRIGHTWATER_BLOCK.get().defaultBlockState());
                } else {
                    s.set(dx, -1, dz, block("crownstone"));
                    s.set(dx, 0, dz, block("polished_crownstone"));
                }
            }
    }

    private static void doorway(Site s) {
        s.clear(-3, -2, 3, 2, 8);
        s.fill(-3, 0, -2, 3, 0, 2, block("crownstone_bricks"));
        s.fill(-2, 1, 0, -2, 5, 0, block("halo_stone"));
        s.fill(2, 1, 0, 2, 5, 0, block("halo_stone"));
        s.fill(-1, 6, 0, 1, 6, 0, block("inscribed_halo_stone"));
        s.set(-3, 1, 0, block("halo_stone"));
        s.set(3, 1, 0, block("halo_stone"));
        s.set(-2, 6, 0, block("halo_stone"));
        s.set(2, 6, 0, block("halo_stone"));
        s.set(0, 7, 0, block("halo_stone"));
        for (int dx = -1; dx <= 1; dx++) s.set(dx, 1, 0, block("crownstone_brick_slab"));
    }

    private static void stair(Site s) {
        s.clear(-2, -8, 2, 8, 16);
        for (int k = 0; k < 13; k++) {
            int width = k > 10 ? 0 : 1;
            for (int dx = -1; dx <= width; dx++) {
                if (k > 8 && s.roll(dx, k, 1) < 0.35) continue;
                s.stairs(dx, 1 + k, 7 - k, "crownstone_brick_stairs", N);
                if (k > 0) s.set(dx, k, 7 - k, block("crownstone_bricks"));
            }
            if (k < 6) for (int y = 1; y < k; y++) s.fill(-1, y, 7 - k, 1, y, 7 - k, block("crownstone_bricks"));
        }
    }

    private static void casts(Site s) {
        int n = 2 + (int) (AbyssMap.unit(s.i.hash(), 64) * 4);
        for (int k = 0; k < n; k++) {
            // A line of them, all walking the same way.
            int dx = (int) Math.round((s.roll(k, 1, 6) - 0.5) * 3), dz = -5 + k * 2 + (int) (s.roll(k, 2, 6) * 2);
            s.set(dx, 0, dz, block("packed_ash"));
            s.set(dx, 3, dz, Blocks.AIR.defaultBlockState());
            for (int y = 3; y <= 5; y++) s.set(dx, y, dz, Blocks.AIR.defaultBlockState());
            BlockState cast = block("ash_cast").setValue(AshCastBlock.FACING, s.face(S));
            s.set(dx, 1, dz, cast);
            s.set(dx, 2, dz, cast.setValue(AshCastBlock.HALF, DoubleBlockHalf.UPPER));
        }
    }

    // ---- Chokmah ----

    /** A ruined library: long aisles of stone shelves, some fallen against each other like dominoes. */
    private static void stacks(Site s) {
        BlockState shelf = block("sage_shelf"), brick = block("sagestone_bricks");
        for (int dx = -22; dx <= 22; dx++)
            for (int dz = -20; dz <= 20; dz++)
                if (AbyssMap.hypot(dx, dz) < 23 && s.roll(dx, dz, 1) < 0.86) s.set(dx, 0, dz, block((dx + dz & 3) == 0 ? "sagestone_bricks" : "polished_sagestone"));
        for (int a = -3; a <= 3; a++) {
            int cx = a * 6;
            int half = (int) Math.sqrt(Math.max(0, 20 * 20 - cx * cx)) - 2;
            int high = 6 + (int) (s.roll(a, 0, 2) * 5);
            boolean fallen = a != 0 && s.roll(a, 1, 2) < 0.4;
            int lean = a > 0 ? 1 : -1;
            for (int dz = -half; dz <= half; dz++) {
                if (Math.abs(dz) < 3 || Math.floorMod(dz, 11) == 0) continue;
                double broken = AbyssMap.noise(s.i.hash() + 70 + a, dz / 4.0, 0);
                int top = (int) (high * (0.45 + 0.75 * broken));
                for (int y = 1; y <= Math.min(high, top); y++) {
                    int off = fallen ? lean * (y * 2 / 3) : 0;
                    boolean end = Math.floorMod(dz, 11) == 1 || Math.floorMod(dz, 11) == 10;
                    s.set(cx + off, y, dz, end ? brick : shelf);
                }
            }
        }
        // The reading place in the middle: a lectern, desks, and one tall lantern-stand of a dead lamp.
        boolean page = AbyssMap.unit(s.i.hash(), 65) < 0.34;
        BlockState lectern = Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, s.face(S)).setValue(LecternBlock.HAS_BOOK, page);
        s.b.put(s.wx(0, 0), s.y + 2, s.wz(0, 0), lectern, "minecraft:lectern", t -> {
            if (!page) return;
            t.store("Book", net.minecraft.world.item.ItemStack.CODEC, darktorch.relic.PageItem.page((int) Math.floorMod(s.i.hash() >>> 9, (long) darktorch.relic.PageItem.PAGES)));
        });
        s.fill(-1, 1, -1, 1, 1, 1, block("chiseled_sagestone"));
        for (int dx = -1; dx <= 1; dx++) s.stairs(dx, 1, 2, "sagestone_brick_stairs", N);
        // In most of them somebody's still at it.
        if (AbyssMap.unit(s.i.hash(), 67) < 0.7) {
            for (int dx = 3; dx <= 4; dx++) s.set(dx, 1, -1, block("sagestone_brick_slab").setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP));
            s.fill(3, 1, 0, 4, 2, 1, Blocks.AIR.defaultBlockState());
            s.b.reader(s.wx(3, 0), s.y + 1, s.wz(3, 0), s.face(N).toYRot());
        }
        s.chest(8, 1, 0, W, "chokmah_stacks");
        if (AbyssMap.unit(s.i.hash(), 66) < 0.5) s.chest(-14, 1, 0, E, "chokmah_stacks");
    }

    /** Someone's camp: a low ring of wall, a sloped roof against one side, and a lamp that truly shines. */
    private static void camp(Site s) {
        int slab = s.i.slab();
        boolean cell = slab == AbyssMap.GEVURAH;
        String wood = cell ? "emberwood" : slab == AbyssMap.TIFERET ? "heartwood" : slab == AbyssMap.BINAH ? "ebonwood" : slab == AbyssMap.CHESED ? "mercywood" : "starwood", stone = cell ? "wrathstone" : slab == AbyssMap.TIFERET ? "bethel_stone" : slab == AbyssMap.BINAH ? "nightstone" : slab == AbyssMap.CHESED ? "mercystone" : "sagestone",
                floor = cell ? "gevurah" : slab == AbyssMap.TIFERET ? "tiferet" : slab == AbyssMap.BINAH ? "binah" : slab == AbyssMap.CHESED ? "chesed" : "chokmah";
        for (int dx = -7; dx <= 7; dx++)
            for (int dz = -7; dz <= 7; dz++) {
                double d = AbyssMap.hypot(dx, dz);
                if (d > 7.2 || d < 6.1 || dz > 5 && Math.abs(dx) < 2) continue;
                int high = 1 + (int) (AbyssMap.noise(s.i.hash() + 80, dx / 2.5, dz / 2.5) * 3.2);
                s.fill(dx, 0, dz, dx, high, dz, block(stone.replace("_stone", "") + "_bricks"));
            }
        if (cell) {
            cell(s);
            return;
        }
        if (slab == AbyssMap.CHESED) {
            if (tent(s.i)) tent(s);
            else shelter(s);
        } else for (int dx = -3; dx <= 3; dx++) {
            // The lean-to.
            for (int k = 0; k < 4; k++) s.stairs(dx, 4 - k, -5 + k, wood + "_stairs", N);
            s.set(dx, 1, -5, block(wood + "_planks"));
            s.set(dx, 2, -5, block(wood + "_planks"));
            s.set(dx, 3, -5, block(wood + "_planks"));
        }
        if (slab != AbyssMap.CHESED) {
            s.fill(-3, 1, -4, -3, 2, -4, block(wood + "_fence"));
            s.fill(3, 1, -4, 3, 2, -4, block(wood + "_fence"));
            s.set(-1, 1, -4, Blocks.CARPET.gray().defaultBlockState());
            s.set(-1, 1, -3, Blocks.CARPET.gray().defaultBlockState());
        }
        s.chest(1, 1, -4, S, floor + "_camp");
        s.b.put(s.wx(2, -4), s.y + 1, s.wz(2, -4), Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP), "minecraft:barrel",
                t -> t.putString("LootTable", "darktorch:chests/" + floor + "_camp_barrel"));
        s.set(0, 0, 0, block("polished_" + stone));
        s.set(0, 1, 0, block("vigil_lamp"));
        if (slab == AbyssMap.BINAH && covered(s.i, 1, -4)) s.cover(1, 1, -4, 1, 1, -3, N);
        if (CoveredBlock.born(s.i)) s.cover(0, 1, 0, 0, 1, 1, N);
        // The one thing that works on lightning.
        if (slab == AbyssMap.CHESED) {
            s.fill(5, 1, 0, 5, 3, 0, block("mercywood_fence"));
            s.set(5, 4, 0, Blocks.LIGHTNING_ROD.waxed().unaffected().defaultBlockState());
        }
        s.set(-2, 1, 1, block("stripped_" + wood + "_log").setValue(RotatedPillarBlock.AXIS, s.face(E).getAxis()));
        s.set(2, 1, 1, block("stripped_" + wood + "_log").setValue(RotatedPillarBlock.AXIS, s.face(S).getAxis()));
        // One log to sit on, and one to eat off.
        s.table(2, 2, 1, Tables.CAMP_TABLE);
    }

    /** Whether a camp in Chesed is a tent for the sick, or only a roof to keep the rain off. */
    static boolean tent(AbyssMap.Island i) {
        return AbyssMap.unit(i.hash(), 99) < 0.5;
    }

    /** Four posts and a wide roof. */
    private static void shelter(Site s) {
        for (int dx = -3; dx <= 3; dx++) for (int dz = -5; dz <= -1; dz++) {
            boolean rim = Math.abs(dx) == 3 || dz == -5 || dz == -1;
            if (rim) s.set(dx, 4, dz, block("mercywood_slab"));
            else s.set(dx, 5, dz, block("mercywood_slab"));
        }
        for (int dx = -2; dx <= 2; dx++) for (int dz = -4; dz <= -2; dz++) if (Math.abs(dx) == 2 && dz != -3) {
            s.fill(dx, 1, dz, dx, 3, dz, block("mercywood_fence"));
            s.set(dx, 4, dz, block("mercywood_planks"));
        }
        for (int dx = -2; dx <= 1; dx++) s.set(dx, 0, -3, block("mercywood_planks"));
        s.set(-1, 1, -4, Blocks.CARPET.lightBlue().defaultBlockState());
        s.set(-1, 1, -3, Blocks.CARPET.lightBlue().defaultBlockState());
    }

    /** Canvas over two cots, shut at the back. */
    private static void tent(Site s) {
        BlockState canvas = Blocks.WOOL.white().defaultBlockState(), stripe = Blocks.WOOL.lightBlue().defaultBlockState();
        for (int dz = -5; dz <= -2; dz++) {
            BlockState cloth = dz == -4 ? stripe : canvas;
            for (int side = -1; side <= 1; side += 2) {
                s.fill(side * 3, 1, dz, side * 3, 2, dz, cloth);
                s.set(side * 2, 3, dz, cloth);
                s.set(side, 4, dz, cloth);
            }
            s.set(0, 5, dz, block("mercywood_log").setValue(RotatedPillarBlock.AXIS, s.face(S).getAxis()));
            s.set(0, 4, dz, Blocks.AIR.defaultBlockState());
        }
        s.fill(-2, 1, -6, 2, 2, -6, canvas);
        s.fill(-1, 3, -6, 1, 3, -6, canvas);
        s.set(0, 4, -6, canvas);
        for (int side = -1; side <= 1; side += 2) {
            s.set(side * 2, 1, -4 + (side < 0 ? 0 : 1), Blocks.WOOL.white().defaultBlockState());
            s.set(side * 2, 1, -3 + (side < 0 ? 0 : 1), Blocks.WOOL.lightGray().defaultBlockState());
        }
    }

    /** A paved court, open to the sky, with a fountain of brightwater still running in the middle of it. */
    private static void fountain(Site s) {
        BlockState water = DarkFluids.BRIGHTWATER_BLOCK.get().defaultBlockState(), falls = water.setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, 8), runs = water.setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, 1);
        for (int dx = -9; dx <= 9; dx++)
            for (int dz = -9; dz <= 9; dz++) {
                double d = AbyssMap.hypot(dx, dz);
                int most = Math.max(Math.abs(dx), Math.abs(dz));
                s.fill(dx, 1, dz, dx, 7, dz, Blocks.AIR.defaultBlockState());
                s.fill(dx, -2, dz, dx, -1, dz, block("palace_marble"));
                s.set(dx, 0, dz, block(most == 9 || (dx == 0 || dz == 0) && d > 5 ? "chiseled_palace_marble" : s.roll(dx, dz, 72) < 0.12 ? "dew_moss" : (dx + dz & 1) == 0 ? "polished_palace_marble" : "palace_marble"));
                if (most == 9 && (Math.abs(dx) > 1 && Math.abs(dz) > 1) && s.roll(dx, dz, 73) < 0.75) s.set(dx, 1, dz, block("palace_marble_slab"));
                // The basin: a rim to sit on, and two deep inside it.
                if (d < 4.6 && d >= 3.5) s.set(dx, 1, dz, block("polished_palace_marble"));
                else if (d < 3.5) {
                    s.set(dx, 0, dz, water);
                    s.set(dx, -1, dz, block("chiseled_palace_marble"));
                    s.set(dx, 1, dz, water);
                }
            }
        s.fill(0, 0, 0, 0, 3, 0, block("palace_marble_pillar"));
        s.set(0, 4, 0, water);
        for (Direction d : new Direction[] {N, S, E, W}) {
            s.set(d.getStepX(), 4, d.getStepZ(), runs);
            s.set(d.getStepX(), 3, d.getStepZ(), falls);
            s.set(d.getStepX(), 2, d.getStepZ(), falls);
        }
        for (int k = 0; k < 4; k++) {
            int dx = k < 2 ? -7 : 7, dz = k % 2 == 0 ? -7 : 7, high = 2 + (int) (s.roll(k, 0, 74) * 5);
            s.fill(dx, 1, dz, dx, high, dz, block("palace_marble_pillar"));
            if (high > 5) s.set(dx, high + 1, dz, block("chiseled_palace_marble"));
        }
        s.chest(0, 1, -7, S, "chesed_hospice");
    }

    // ---- Gevurah ----

    /** A cage with its door hanging open, and the lamp inside it: whoever this was built to hold, it keeps you safe now. */
    private static void cell(Site s) {
        BlockState bars = Blocks.IRON_BARS.defaultBlockState(), post = block("wrathstone_brick_wall");
        for (int dx = -3; dx <= 3; dx++)
            for (int dz = -3; dz <= 3; dz++) {
                boolean x = Math.abs(dx) == 3, z = Math.abs(dz) == 3;
                s.set(dx, 0, dz, block("wrathstone_bricks"));
                if (x || z) s.set(dx, 4, dz, block("wrathstone_brick_slab"));
                if (!x && !z) {
                    // Bars overhead, most of them.
                    if (s.roll(dx, dz, 90) < 0.8) s.set(dx, 4, dz, bars.setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true).setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true));
                    continue;
                }
                if (dz == 3 && dx == 0) continue;
                for (int y = 1; y <= 3; y++) {
                    BlockState b = bars;
                    for (Direction d : x ? new Direction[] {N, S} : new Direction[] {E, W}) b = b.setValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(s.face(d)), true);
                    s.set(dx, y, dz, x && z ? post : b);
                }
            }
        s.set(0, 3, 3, bars.setValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(s.face(E)), true).setValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(s.face(W)), true));
        // The door, swung back outside.
        for (int y = 1; y <= 2; y++) s.set(1, y, 4, bars.setValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(s.face(N)), true).setValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(s.face(S)), true));
        s.set(-2, 1, -2, Blocks.WOOL.gray().defaultBlockState());
        s.set(-2, 1, -1, Blocks.WOOL.red().defaultBlockState());
        s.set(0, 0, 0, block("polished_wrathstone"));
        s.set(0, 1, 0, block("vigil_lamp"));
        s.chest(2, 1, -2, W, "gevurah_camp");
        s.b.put(s.wx(2, -1), s.y + 1, s.wz(2, -1), Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP), "minecraft:barrel",
                t -> t.putString("LootTable", "darktorch:chests/gevurah_camp_barrel"));
        s.table(2, 2, -1, Tables.CAMP_TABLE);
        s.set(-5, 1, 1, Blocks.ANVIL.defaultBlockState().setValue(net.minecraft.world.level.block.AnvilBlock.FACING, s.face(E)));
        s.set(-5, 1, -1, Blocks.CAULDRON.defaultBlockState());
        s.set(5, 1, 1, block("stripped_emberwood_log").setValue(RotatedPillarBlock.AXIS, s.face(S).getAxis()));
    }

    /** A pool of dark lava let into the level middle of an island. */
    private static void lava(Site s) {
        double wide = AbyssMap.lava(s.i);
        int n = (int) wide + 1;
        for (int dx = -n; dx <= n; dx++)
            for (int dz = -n; dz <= n; dz++) {
                double d = AbyssMap.hypot(dx, dz) + (AbyssMap.noise(s.i.hash() + 63, dx / 3.0, dz / 3.0) - 0.5) * 2;
                if (d > wide) continue;
                int deep = d > wide - 1.5 ? 1 : 3;
                for (int k = 0; k <= 4; k++) s.b.put(s.x + dx, s.y - k, s.z + dz, k < deep ? DarkFluids.DARK_LAVA_BLOCK.get().defaultBlockState() : block("brimstone"));
                for (int k = 1; k <= 3; k++) s.b.put(s.x + dx, s.y + k, s.z + dz, Blocks.AIR.defaultBlockState());
            }
    }

    private static void fumaroles(Site s) {
        for (AbyssMap.Fumarole f : AbyssMap.fumaroles(s.i)) {
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++) {
                    boolean mouth = dx == 0 && dz == 0;
                    s.b.put(f.x() + dx, f.y() - 1, f.z() + dz, block("wrathstone"));
                    if (mouth || dx == 0 || dz == 0) s.b.put(f.x() + dx, f.y(), f.z() + dz, mouth ? DarkFluids.DARK_LAVA_BLOCK.get().defaultBlockState() : block("brimstone"));
                }
            for (int k = 1; k <= 14; k++) s.b.put(f.x(), f.y() + k, f.z(), Blocks.AIR.defaultBlockState());
        }
    }

    /** The Nether's ores among the rest, as they are from Gevurah down. */
    private static BlockState deepOre(double roll) {
        if (roll < 0.3) return Blocks.NETHER_QUARTZ_ORE.defaultBlockState();
        if (roll < 0.4) return Blocks.NETHER_GOLD_ORE.defaultBlockState();
        return roll > 0.994 ? Blocks.ANCIENT_DEBRIS.defaultBlockState() : ore((roll - 0.4) / 0.594);
    }

    /**
     * Where two armies left their swords: giants' and ordinary ones. The giants' run from a little over your head to the height of towers, and
     * stand, lean, lie or stick up broken. Between them everything smaller grows as thick as grass, with ways to walk winding through it.
     */
    private static void blades(Site s) {
        for (Stood o : stood(s)) greatSword(s, o.a, o.c, o.x, o.z, o.shows);
        net.minecraft.world.level.block.Block brimstone = block("brimstone").getBlock();
        BlockState grass = block("swordgrass");
        for (long x = s.b.vx; x < s.b.vx + 16; x++)
            for (long z = s.b.vz; z < s.b.vz + 16; z++) {
                int[] g = AbyssMap.column(s.i, x + 0.5, z + 0.5);
                if (g == null) continue;
                double way = Math.abs(AbyssMap.noise(s.i.hash() + 63, x / 13.0, z / 13.0) - 0.5), thick = AbyssMap.noise(s.i.hash() + 64, x / 6.0, z / 6.0), roll = s.roll((int) (x - s.x), (int) (z - s.z), 65), tall = s.roll((int) (x - s.x), (int) (z - s.z), 66);
                if (way < 0.035 || roll > 0.14 + 0.8 * thick || !s.b.get(x, g[0] + 1, z).isAir()) continue;
                BlockState ground = s.b.get(x, g[0], z);
                if (ground.isAir() || !ground.getFluidState().isEmpty() || ground.is(brimstone)) continue;
                // Low at the sides of a path, and tallest in the thick of it.
                double most = Math.min(1, (way - 0.035) * 14 + 0.3);
                s.b.put(x, g[0] + 1, z, grass.setValue(SwordgrassBlock.SIZE, tall < 0.34 || most < 0.4 ? 1 : tall < 0.64 || most < 0.6 ? 2 : tall < 0.86 || most < 0.8 ? 3 : 4));
            }
    }

    /** Where one of an island's great swords stands, how much of it shows, how much room it takes, and its two numbers. */
    private record Stood(int a, int c, double x, double z, double shows, double room) {}

    /** The swords of islands lately built on: every chunk of an island needs the lot, and finding room for hundreds is slow. */
    private static final com.google.common.cache.Cache<Island, List<Stood>> STOOD = com.google.common.cache.CacheBuilder.newBuilder().maximumSize(1000).expireAfterAccess(java.time.Duration.ofMinutes(1)).build();

    private static List<Stood> stood(Site s) {
        List<Stood> known = STOOD.getIfPresent(s.i);
        if (known == null) STOOD.put(s.i, known = stand(s, s.i));
        return known;
    }

    private static List<Stood> stand(Site s, Island i) {
        List<Stood> out = new ArrayList<>();
        for (int k = 0, n = 2 + (int) (AbyssMap.unit(i.hash(), 60) * 2); k < n; k++) {
            double a = (k + 0.6 * s.roll(k, 0, 60)) / n * Math.PI * 2, d = i.r() * (0.2 + 0.4 * s.roll(k, 1, 60));
            stand(out, i, k, 1, s.x + 0.5 + Math.cos(a) * d, s.z + 0.5 + Math.sin(a) * d, 17 + 8 * s.roll(k, 2, 60));
        }
        // Then the rest, the big ones first, each where there's room for it.
        for (int pass = 0; pass < 3; pass++)
            for (int k = 0, n = (int) (i.r() * i.r() * (pass == 0 ? 0.012 : pass == 1 ? 0.05 : 0.14)); k < n; k++) {
                double a = s.roll(k, pass, 61) * Math.PI * 2, d = i.r() * 1.2 * Math.sqrt(s.roll(k, pass, 62)), size = s.roll(k, pass, 64);
                stand(out, i, k, 10 + pass, s.x + 0.5 + Math.cos(a) * d, s.z + 0.5 + Math.sin(a) * d, pass == 0 ? 10 + 6 * size : pass == 1 ? 5 + 5 * size : 2.4 + 2.6 * size);
            }
        return out;
    }

    private static void stand(List<Stood> stood, Island i, int a, int c, double x, double z, double shows) {
        double room = 1.1 + shows * 0.16;
        for (Stood o : stood) if ((o.x - x) * (o.x - x) + (o.z - z) * (o.z - z) < (room + o.room) * (room + o.room)) return;
        int[] foot = AbyssMap.column(i, x, z);
        if (foot != null && foot[1] <= foot[0] - 2) stood.add(new Stood(a, c, x, z, shows, room));
    }

    /** One of the giants' at x, z, showing about this much steel. What it is and how it stands come from its two numbers. */
    private static void greatSword(Site s, int a, int c, double x, double z, double shows) {
        double reach = shows * 1.4 + 4;
        if (x < s.b.vx - reach || x > s.b.vx + 16 + reach || z < s.b.vz - reach || z > s.b.vz + 16 + reach) return;
        int[] foot = AbyssMap.column(s.i, x, z);
        long rx = (long) Math.floor(x), rz = (long) Math.floor(z);
        double how = shows > 16 ? 0 : s.roll(a, c, 70), pick = s.roll(a, c, 71), lean = (shows > 16 ? 0.08 : 0.42) * s.roll(a, c, 72) + (shows > 16 ? 0.04 : 0), to = s.roll(a, c, 73) * Math.PI * 2, turn = s.roll(a, c, 74) * Math.PI * 2, old = s.roll(a, c, 75);
        GreatSword.Style style = pick < 0.28 ? GreatSword.Style.LONG : pick < 0.46 ? GreatSword.Style.BROAD : pick < 0.6 ? GreatSword.Style.FLAME : pick < 0.72 ? GreatSword.Style.FALCHION : pick < 0.82 ? GreatSword.Style.SAW : pick < 0.91 ? GreatSword.Style.NEEDLE : GreatSword.Style.LEAF;
        double wide = 0.06 + shows * (0.066 + 0.03 * s.roll(a, c, 76)), sunk = 0.8 + wide * 2;
        Vec3 up = new Vec3(Math.sin(lean) * Math.cos(to), Math.cos(lean), Math.sin(lean) * Math.sin(to)), at = new Vec3(x - rx, 0, z - rz), edge = new Vec3(Math.cos(turn), 0, Math.sin(turn));
        int skin = old < 0.5 ? 0 : old < 0.72 ? 1 : 2;
        boolean brass = s.roll(a, c, 77) < 0.6;
        GreatSword sword;
        int lift = 0;
        if (how < 0.62) sword = new GreatSword(style, at.subtract(up.scale(sunk)), up, edge.cross(up).normalize(), shows + sunk, wide, 0, 99, skin, brass);
        // Snapped off short of the hilt, and what's left of it points at you.
        else if (how < 0.79) sword = new GreatSword(style, at.add(up.scale(shows * 0.8)), up.scale(-1), edge.cross(up).normalize(), shows * 2, wide, 0, shows * 0.8 + sunk, skin, brass);
        // A stump that ends in a break.
        else if (how < 0.88) sword = new GreatSword(style, at.subtract(up.scale(sunk)), up, edge.cross(up).normalize(), shows * 2, wide, 0, sunk + shows * 0.55, skin, brass);
        else {
            // On the ground where it fell, a little up at the hilt.
            Vec3 along = new Vec3(Math.cos(to), 0.05, Math.sin(to)).normalize();
            int[] tip = AbyssMap.column(s.i, x - along.x * shows * 0.5, z - along.z * shows * 0.5), end = AbyssMap.column(s.i, x + along.x * shows * 0.6, z + along.z * shows * 0.6);
            if (tip == null || end == null) return;
            lift = Math.max(0, Math.max(tip[0], end[0]) - foot[0]);
            sword = new GreatSword(style, at.add(0, 0.2, 0).subtract(along.scale(shows * 0.5)), along, along.cross(new Vec3(-along.z, 0, along.x)).normalize(), shows, wide, 0, 99, skin, brass);
        }
        int y = foot[0] + 1 + lift;
        var cells = sword.cells((int) (s.b.vx - rx), (int) (s.b.vz - rz), (int) (s.b.vx + 15 - rx), (int) (s.b.vz + 15 - rz));
        for (var e : cells.long2IntEntrySet()) {
            long px = rx + BlockPos.getX(e.getLongKey()), pz = rz + BlockPos.getZ(e.getLongKey());
            int py = y + BlockPos.getY(e.getLongKey());
            if ((px != rx || pz != rz || py != y) && s.b.get(px, py, pz).isAir()) s.b.put(px, py, pz, GreatSwordBlock.piece(e.getIntValue()));
        }
        s.b.put(rx, y, rz, GreatSwordBlock.piece(cells.getOrDefault(0L, 0b0000_1111)).setValue(GreatSwordBlock.ROOT, true), "darktorch:great_sword", t -> t.store("Sword", GreatSword.CODEC, sword));
        // Ore comes up round the feet of some of them.
        if (s.roll(a, c, 69) < 0.45) for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++) {
                int[] g = AbyssMap.column(s.i, rx + dx + 0.5, rz + dz + 0.5);
                double o = s.roll((int) (rx - s.x) + dx, (int) (rz - s.z) + dz, 78);
                if (g != null && AbyssMap.hypot(dx, dz) < 1.2 + wide * 0.6 && o < 0.4) s.b.put(rx + dx, g[0], rz + dz, deepOre(o / 0.4));
            }
    }

    /** What some vast forge tipped out: black heaps standing in the lava, loose from top to bottom, with metal all through them. */
    private static void heaps(Site s) {
        int n = 3 + (int) (AbyssMap.unit(s.i.hash(), 64) * 4);
        for (int k = 0; k < n; k++) {
            double a = (k + s.roll(k, 0, 70) * 0.5) / n * Math.PI * 2, d = 8 + 7 * s.roll(k, 1, 70), wide = 4 + 4.5 * s.roll(k, 2, 70), high = 5 + 7 * s.roll(k, 3, 70);
            int cx = (int) (Math.cos(a) * d), cz = (int) (Math.sin(a) * d), reach = (int) wide + 1;
            for (int dx = -reach; dx <= reach; dx++)
                for (int dz = -reach; dz <= reach; dz++) {
                    double q = (AbyssMap.hypot(dx, dz) + (AbyssMap.noise(s.i.hash() + 65 + k, dx / 3.0, dz / 3.0) - 0.5) * 2) / wide;
                    if (q >= 1) continue;
                    int top = (int) Math.round(high * (1 - q));
                    for (int y = -3; y <= top; y++) {
                        double o = s.roll(cx + dx + 53 * y, cz + dz, 71);
                        s.b.put(s.x + cx + dx, s.y + y, s.z + cz + dz, o < 0.004 ? Blocks.IRON_BLOCK.defaultBlockState() : o < 0.085 ? deepOre((o - 0.004) / 0.081) : block("slag"));
                    }
                }
        }
    }

    /** Where the smithy stands from the middle of a slag island, or null if the shore's too thin for it. */
    static int[] forgeAt(Island i) {
        double a = AbyssMap.unit(i.hash(), 66) * Math.PI * 2;
        int cx = (int) (Math.cos(a) * 22), cz = (int) (Math.sin(a) * 22);
        return AbyssMap.column(i, Math.floor(i.x()) + cx + Math.cos(a) * 5, Math.floor(i.z()) + cz + Math.sin(a) * 5) == null ? null : new int[] {cx, cz};
    }

    /** What guards the forge's chest. In TIPPED a loose stone tips the pot as well as the lid. */
    enum ForgeTrap { TIPPED, POT, MAIDEN, NONE }

    /** Half the forges have a chest, and only they are worth a trap. */
    private static boolean forgeChest(Island i) {
        return AbyssMap.unit(i.hash(), 381) < 0.5;
    }

    static ForgeTrap forgeTrap(Island i) {
        double pick = AbyssMap.unit(i.hash(), 68);
        return !forgeChest(i) ? ForgeTrap.NONE : pick < 0.25 ? ForgeTrap.TIPPED : pick < 0.6 ? ForgeTrap.POT : pick < 0.85 ? ForgeTrap.MAIDEN : ForgeTrap.NONE;
    }

    /** The middle of a slag island's minefield, from the island's own, or null. */
    static double[] minefield(Island i) {
        if (AbyssMap.unit(i.hash(), 67) >= 0.6) return null;
        double a = AbyssMap.unit(i.hash(), 66) * Math.PI * 2 + Math.PI + (AbyssMap.unit(i.hash(), 72) - 0.5) * 1.6;
        return new double[] {Math.cos(a) * 23, Math.sin(a) * 23};
    }

    /** Which way from the middle of an island its pillory row stands, or NaN. */
    static double pilloryRow(Island i) {
        return i.r() < 18 || AbyssMap.unit(i.hash(), 73) >= 0.16 ? Double.NaN : AbyssMap.unit(i.hash(), 74) * Math.PI * 2;
    }

    /**
     * Gevurah's trial ring (abyss-gevurah-spec.md 11.1): rough standing stones round an iron gong on a frame, and the rewards chest beside it.
     * Strike the gong and you alone go to the arena (darktorch.court.trial.Trial).
     */
    private static void ring(Site s) {
        BlockState stone = block("wrathstone"), cracked = block("cracked_wrathstone"), post = block("stripped_emberwood_log");
        for (int dx = -10; dx <= 10; dx++)
            for (int dz = -10; dz <= 10; dz++) if (dx * dx + dz * dz <= 110) s.fill(dx, 1, dz, dx, 11, dz, Blocks.AIR.defaultBlockState());
        // Nine rough stones, no two alike, one of them fallen. Every other one has a fire kept on its head, which is what's seen from the air.
        for (int k = 0; k < 9; k++) {
            double a = k * Math.PI * 2 / 9 + s.roll(k, 0, 90) * 0.2, cx = Math.cos(a) * 8.2, cz = Math.sin(a) * 8.2, wide = 1.15 + s.roll(k, 2, 90) * 0.35, lean = (s.roll(k, 3, 90) - 0.5) * 0.24;
            int high = k == 4 ? 1 : k % 2 == 0 ? 7 + (int) (s.roll(k, 1, 90) * 3) : 4 + (int) (s.roll(k, 1, 90) * 3);
            if (k == 4) {
                for (int d = -3; d <= 2; d++) for (int w = 0; w <= 1; w++) s.set((int) Math.round(cx - Math.sin(a) * d + Math.cos(a) * w), 1, (int) Math.round(cz + Math.cos(a) * d + Math.sin(a) * w), s.roll(d + 9, w, 91) < 0.4 ? cracked : stone);
                continue;
            }
            for (int y = 1; y <= high; y++) {
                double r = wide * (1 - 0.45 * y / high), mx = cx - Math.sin(a) * lean * y, mz = cz + Math.cos(a) * lean * y;
                for (int dx = (int) Math.floor(mx - 2); dx <= mx + 2; dx++)
                    for (int dz = (int) Math.floor(mz - 2); dz <= mz + 2; dz++) if (AbyssMap.hypot(dx - mx, dz - mz) <= Math.max(r, 0.72)) s.set(dx, y, dz, s.roll(dx * 31 + dz, y, 91) < 0.35 ? cracked : stone);
            }
            if (k % 2 == 1) continue;
            int tx = (int) Math.round(cx - Math.sin(a) * lean * high), tz = (int) Math.round(cz + Math.cos(a) * lean * high);
            s.set(tx, high, tz, Blocks.NETHERRACK.defaultBlockState());
            s.set(tx, high + 1, tz, Blocks.FIRE.defaultBlockState());
        }
        // The frame: two posts and a beam, with the gong hanging in it.
        for (int y = 1; y <= 3; y++) {
            s.set(-1, y, 0, post);
            s.set(1, y, 0, post);
        }
        s.set(-1, 4, 0, post.setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, s.face(Direction.EAST).getAxis()));
        s.set(0, 4, 0, post.setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, s.face(Direction.EAST).getAxis()));
        s.set(1, 4, 0, post.setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, s.face(Direction.EAST).getAxis()));
        s.set(0, 3, 0, Blocks.IRON_CHAIN.defaultBlockState());
        s.set(0, 2, 0, block("trial_gong").setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_AXIS, s.face(Direction.EAST).getAxis()));
        s.b.put(s.wx(2, 2), s.y + 1, s.wz(2, 2), block("trial_rewards"), "darktorch:trial_rewards", t -> {});
    }

    /** What's left of the smithy, up on the shore: two walls, a cold hearth, an anvil, and a chest that wants paying. */
    private static void forge(Site s) {
        int[] c = forgeAt(s.i);
        if (c == null) return;
        int cx = c[0], cz = c[1];
        BlockState brick = block("wrathstone_bricks");
        for (int dx = -4; dx <= 4; dx++)
            for (int dz = -4; dz <= 4; dz++) {
                for (int y = -4; y <= 0; y++) s.b.put(s.x + cx + dx, s.y + y, s.z + cz + dz, y == 0 && s.roll(dx, dz, 72) < 0.8 ? brick : block("wrathstone"));
                for (int y = 1; y <= 6; y++) s.b.put(s.x + cx + dx, s.y + y, s.z + cz + dz, Blocks.AIR.defaultBlockState());
                if (dx != -4 && dz != -4) continue;
                int high = 1 + (int) (AbyssMap.noise(s.i.hash() + 74, dx / 2.5, dz / 2.5) * 5);
                for (int y = 1; y <= high; y++) s.b.put(s.x + cx + dx, s.y + y, s.z + cz + dz, brick);
            }
        long x = s.x + cx, z = s.z + cz;
        for (int dx = -3; dx <= -1; dx++) s.b.put(x + dx, s.y + 1, z - 3, block("polished_wrathstone"));
        s.b.put(x - 2, s.y + 2, z - 3, Blocks.CAULDRON.defaultBlockState());
        s.b.put(x + 1, s.y + 1, z - 1, Blocks.DAMAGED_ANVIL.defaultBlockState().setValue(net.minecraft.world.level.block.AnvilBlock.FACING, Direction.EAST));
        // Pinned out on the bench beside the hearth.
        if (s.roll(3, 0, 72) * 180 < 1) RelicSites.lay(s.b, x - 1, s.y + 2, z - 3, "fletchers_pattern");
        if (!forgeChest(s.i)) s.b.put(x - 3, s.y + 1, z + 1, Blocks.GRINDSTONE.defaultBlockState().setValue(net.minecraft.world.level.block.GrindstoneBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR));
        else s.b.put(x - 3, s.y + 1, z + 1, block("blood_chest").setValue(BloodChestBlock.FACING, Direction.EAST), "darktorch:blood_chest", t -> {
            t.putString("LootTable", "darktorch:chests/gevurah_forge");
            t.putLong("LootTableSeed", s.i.hash());
        });
        // Whoever left it didn't mean it to be opened by anyone else.
        ForgeTrap trap = forgeTrap(s.i);
        if (trap == ForgeTrap.TIPPED || trap == ForgeTrap.POT) {
            for (int y = 1; y <= 8; y++) s.b.put(x - 4, s.y + y, z + 1, block("stripped_emberwood_log"));
            for (int dx = -4; dx <= -1; dx++) s.b.put(x + dx, s.y + 9, z + 1, block("stripped_emberwood_log").setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
            s.b.put(x - 2, s.y + 5, z + 1, block("crucible").setValue(CrucibleBlock.FACING, Direction.EAST), "darktorch:crucible", t -> {});
            // The chest's own lid tips it. In some there's a loose stone on the way there that does it too.
            if (trap == ForgeTrap.TIPPED) s.b.put(x - 1, s.y, z + 1, block("crucible_plate"));
        } else if (trap == ForgeTrap.MAIDEN) {
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = 0; dz <= 2; dz++)
                    if (dx == 0 && dz == 1) s.b.put(x, s.y, z + 1, block("maiden").setValue(MaidenBlock.AXIS, Direction.Axis.X), "darktorch:maiden", t -> {});
                    else s.b.put(x + dx, s.y, z + dz, block(dz == 1 ? "wrathstone_bricks" : "maiden_holes"));
        }
    }

    /** A minefield on the shore, across the lava from the forge: kegs sunk in slag, and ore lying between them to bring you in. */
    private static void petards(Site s) {
        double[] m = minefield(s.i);
        if (m == null) return;
        double mx = s.x + 0.5 + m[0], mz = s.z + 0.5 + m[1];
        for (int k = 0, n = 11 + (int) (s.roll(1, 0, 79) * 6); k < n; k++) {
            double t = s.roll(k, 1, 79) * Math.PI * 2, d = 6.5 * Math.sqrt(s.roll(k, 2, 79));
            long x = (long) Math.floor(mx + Math.cos(t) * d), z = (long) Math.floor(mz + Math.sin(t) * d);
            for (int[] o : new int[][] {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                int[] g = AbyssMap.column(s.i, x + o[0] + 0.5, z + o[1] + 0.5);
                if (g == null || g[1] > g[0] - 2 || !s.b.inside(x + o[0], z + o[1])) continue;
                BlockState ground = s.b.get(x + o[0], g[0], z + o[1]);
                if (ground.isAir() || !ground.getFluidState().isEmpty() || ground.is(block("brimstone").getBlock()) || !s.b.get(x + o[0], g[0] + 1, z + o[1]).isAir()) continue;
                s.b.put(x + o[0], g[0], z + o[1], block("slag"));
                if (o[0] == 0 && o[1] == 0) s.b.put(x, g[0] + 1, z, block("petard").setValue(PetardBlock.LIVE, true), "darktorch:petard", tag -> {});
                else if (o[0] == 1 && k % 2 == 0) s.b.put(x + 1, g[0] + 1, z, deepOre(s.roll(k, 3, 79)));
            }
        }
    }

    /** A line of stocks and cages along an island's edge, all of them empty. */
    private static void pillories(Site s) {
        double middle = pilloryRow(s.i);
        if (Double.isNaN(middle)) return;
        int n = 5 + (int) (AbyssMap.unit(s.i.hash(), 75) * 4), worn = s.roll(0, 2, 81) < HELMETS ? (int) (s.roll(1, 2, 81) * n) : -1;
        for (int k = 0; k < n; k++) {
            double a = middle + (k - (n - 1) / 2.0) * 4 / s.i.r(), c = Math.cos(a), t = Math.sin(a), d = s.i.r() * 1.5;
            int[] g = null;
            while (d > 6 && ((g = AbyssMap.column(s.i, s.x + 0.5 + c * d, s.z + 0.5 + t * d)) == null || g[0] - g[1] < 2)) d -= 0.5;
            if (g == null || d <= 6) continue;
            d -= 1.2;
            long x = (long) Math.floor(s.x + 0.5 + c * d), z = (long) Math.floor(s.z + 0.5 + t * d);
            g = AbyssMap.column(s.i, x + 0.5, z + 0.5);
            if (g == null || g[0] - g[1] < 2) continue;
            int y = g[0];
            Direction out = Direction.getApproximateNearest(c, 0, t), in = out.getOpposite();
            if (k == worn || s.roll(k, 0, 81) < 0.6) {
                s.b.put(x, y + 1, z, block("pillory").setValue(PilloryBlock.FACING, in));
                if (k == worn) helmet(s, x, y + 1, z, in);
                continue;
            }
            // A gallows arm held out over the edge, with the cage on a chain under it.
            for (int h = 1; h <= 5; h++) s.b.put(x, y + h, z, block("stripped_emberwood_log"));
            for (int h = 1; h <= 2; h++) s.b.put(x + out.getStepX() * h, y + 5, z + out.getStepZ() * h, block("stripped_emberwood_log").setValue(RotatedPillarBlock.AXIS, out.getAxis()));
            long cx = x + out.getStepX() * 2, cz = z + out.getStepZ() * 2;
            s.b.put(cx, y + 4, cz, Blocks.IRON_CHAIN.defaultBlockState());
            s.b.put(cx, y + 2, cz, block("gibbet_cage").setValue(PilloryBlock.FACING, s.roll(k, 1, 81) < 0.5 ? in : in.getClockWise()));
        }
    }

    /** In some rows somebody's helmet is still locked in, with nobody in it. In one row in a thousand something looks out through its slit. */
    private static void helmet(Site s, long x, int y, long z, Direction faces) {
        if (!s.b.inside(x, z)) return;
        s.b.figure("minecraft:armor_stand", new Vec3(x + 0.5, y - HELMET_SINKS, z + 0.5), t -> {
            t.store("Rotation", net.minecraft.world.phys.Vec2.CODEC, new net.minecraft.world.phys.Vec2(faces.toYRot(), 0));
            for (String so : new String[] {"Invisible", "NoGravity", "NoBasePlate", "Invulnerable"}) t.putBoolean(so, true);
            net.minecraft.nbt.CompoundTag worn = new net.minecraft.nbt.CompoundTag();
            worn.store("head", net.minecraft.world.item.ItemStack.CODEC, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
            t.put("equipment", worn);
            if (s.roll(2, 2, 81) * 700 * HELMETS < 1) t.store("Tags", com.mojang.serialization.Codec.STRING.listOf(), java.util.List.of(RelicSites.tag("weather_eye")));
        });
    }

    /** How many rows have a helmet in them, and how far into the ground whoever would be wearing it is. */
    private static final double HELMETS = 0.3, HELMET_SINKS = 0.72;

    // ---- Chesed ----

    /** Every ore the game has, at about the rarity it has at home. Tin too, where another mod brings it. */
    private static BlockState ore(double roll) {
        if (roll < 0.34) return Blocks.DEEPSLATE_COAL_ORE.defaultBlockState();
        if (roll < 0.58) return Blocks.DEEPSLATE_IRON_ORE.defaultBlockState();
        if (roll < 0.76) return tin(roll).orElse(Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState());
        if (roll < 0.86) return Blocks.DEEPSLATE_REDSTONE_ORE.defaultBlockState();
        if (roll < 0.92) return Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState();
        if (roll < 0.96) return Blocks.DEEPSLATE_LAPIS_ORE.defaultBlockState();
        return roll < 0.992 ? Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState() : Blocks.DEEPSLATE_EMERALD_ORE.defaultBlockState();
    }

    private static java.util.Optional<BlockState> tin(double roll) {
        if (roll < 0.67) return java.util.Optional.empty();
        var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "ores/tin"));
        for (var h : BuiltInRegistries.BLOCK.getTagOrEmpty(tag)) return java.util.Optional.of(h.value().defaultBlockState());
        return java.util.Optional.empty();
    }

    /** One vein in eight still has a storm's charge in it. */
    private static BlockState ore(double roll, boolean live) {
        return live ? LiveOreBlock.of(ore(roll)) : ore(roll);
    }

    private static boolean live(Site s, int vein, int kind) {
        return s.roll(vein, kind, 91) < 0.125;
    }

    /** Where the first of an island's spires with a live vein in it stands, from its middle, or nothing. */
    static int @org.jspecify.annotations.Nullable [] liveSpire(AbyssMap.Island i) {
        if (i.kind() != AbyssMap.Kind.SCAR && i.kind() != AbyssMap.Kind.LOAM && i.kind() != AbyssMap.Kind.RAIN || AbyssMap.court(i) || roll(i, 0, 0, 67) > (i.kind() == AbyssMap.Kind.SCAR ? 0.8 : 0.3)) return null;
        for (int k = 0, n = 1 + (int) (roll(i, 0, 1, 67) * 3); k < n; k++) {
            if (roll(i, k, 1, 91) >= 0.125) continue;
            double a = (k + roll(i, k, 0, 68)) / n * Math.PI * 2, d = i.r() * (0.2 + 0.4 * roll(i, k, 1, 68));
            return new int[] {(int) (Math.cos(a) * d), (int) (Math.sin(a) * d)};
        }
        return null;
    }

    /** Whether somebody has covered the chest there. */
    static boolean covered(AbyssMap.Island i, int dx, int dz) {
        return roll(i, dx, dz, 77) < CoveredBlock.CHESTS;
    }

    private static double roll(AbyssMap.Island i, int a, int c, int n) {
        return AbyssMap.unit(AbyssMap.mix(i.hash(), a, c, n), 0);
    }

    /** Which of an island's pools has the lotus heart in it, or -1. */
    static int heart(AbyssMap.Island i) {
        double roll = AbyssMap.unit(i.hash(), 92);
        return i.kind() == AbyssMap.Kind.MEADOW ? roll < 0.5 ? (int) (roll * 8) : -1 : i.kind() == AbyssMap.Kind.LOAM && roll < 0.07 ? 0 : -1;
    }

    /** Where that pool is, from the island's middle. */
    static int[] lotus(AbyssMap.Island i) {
        int k = heart(i), n = i.kind() == AbyssMap.Kind.MEADOW ? 4 : 1 + (int) (roll(i, 0, 0, 60) * 2);
        double a = (k + roll(i, k, 0, 61)) / n * Math.PI * 2, d = i.r() * 0.5 * Math.sqrt(roll(i, k, 1, 61));
        return new int[] {(int) (Math.cos(a) * d), (int) (Math.sin(a) * d)};
    }

    /** Nodes: on scarred ground mostly, and as often under an island as on it. Whether each is there, and which way up. */
    static java.util.List<int[]> nodes(AbyssMap.Island i) {
        double some = i.kind() == AbyssMap.Kind.SCAR ? 0.75 : i.kind() == AbyssMap.Kind.LOAM || i.kind() == AbyssMap.Kind.THUNDER ? 0.12 : 0;
        java.util.List<int[]> all = new java.util.ArrayList<>();
        for (int k = 0; k < 2; k++) {
            if (AbyssMap.unit(i.hash(), 93 + k * 4) >= (k == 0 ? some : some * 0.5)) continue;
            double a = AbyssMap.unit(i.hash(), 94 + k * 4) * Math.PI * 2, d = i.r() * (0.3 + 0.4 * AbyssMap.unit(i.hash(), 95 + k * 4));
            all.add(new int[] {(int) Math.round(Math.cos(a) * d), (int) Math.round(Math.sin(a) * d), AbyssMap.unit(i.hash(), 96 + k * 4) < 0.5 ? 1 : 0});
        }
        return all;
    }

    private static void crystals(Site s) {
        for (int[] n : nodes(s.i)) {
            int[] c = AbyssMap.column(s.i, s.x + n[0] + 0.5, s.z + n[1] + 0.5);
            if (c == null) continue;
            boolean hung = n[2] == 1;
            s.b.put(s.x + n[0], hung ? c[1] - 1 : c[0] + 1, s.z + n[1], AbyssBlocks.CHASHMAL_NODE.get().defaultBlockState().setValue(ChashmalNodeBlock.HANGING, hung), "darktorch:chashmal_node", t -> {});
        }
    }

    /** Pools of dark water sunk in the loam, with lotus on them. Some have ore glinting on the bottom. */
    record Pool(int x, int z, double wide, int k, int y) {}

    private static final Past.Kept<Island, List<Pool>> POOLS = new Past.Kept<>(4096);

    /** An island's pools of dark water: where each is from its middle, how wide, and how high its water stands. */
    static List<Pool> pools(Island i) {
        if (switch (i.kind()) { case LOAM, RAIN -> AbyssMap.court(i); case MEADOW -> false; default -> true; }) return List.of();
        return POOLS.get(i, () -> {
            List<Pool> all = new ArrayList<>();
            long mx = (long) Math.floor(i.x()), mz = (long) Math.floor(i.z());
            int n = i.kind() == AbyssMap.Kind.MEADOW ? 4 : 1 + (int) (roll(i, 0, 0, 60) * 2);
            for (int k = 0; k < n; k++) {
                double a = (k + roll(i, k, 0, 61)) / n * Math.PI * 2, d = i.r() * 0.5 * Math.sqrt(roll(i, k, 1, 61)), wide = 2 + 2.6 * roll(i, k, 2, 61);
                int cx = (int) (Math.cos(a) * d), cz = (int) (Math.sin(a) * d);
                int[] middle = AbyssMap.column(i, mx + cx + 0.5, mz + cz + 0.5);
                if (middle == null) continue;
                int low = middle[0];
                // The lowest ground round the pool is where its water stands.
                for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) {
                    if (AbyssMap.hypot(dx, dz) > wide + 1.6) continue;
                    int[] c = AbyssMap.column(i, mx + cx + dx + 0.5, mz + cz + dz + 0.5);
                    if (c == null || c[1] > middle[0] - 4) low = Integer.MIN_VALUE;
                    else if (low != Integer.MIN_VALUE) low = Math.min(low, c[0]);
                }
                if (low != Integer.MIN_VALUE) all.add(new Pool(cx, cz, wide, k, low));
            }
            return List.copyOf(all);
        });
    }

    /** Whether one of them has taken the ground from a place. */
    static boolean pooled(Island i, long x, long z) {
        for (Pool p : pools(i)) {
            int dx = (int) (x - (long) Math.floor(i.x())) - p.x, dz = (int) (z - (long) Math.floor(i.z())) - p.z;
            if (Math.abs(dx) <= 6 && Math.abs(dz) <= 6 && AbyssMap.hypot(dx, dz) + (AbyssMap.noise(i.hash() + 64 + p.k, dx / 2.5, dz / 2.5) - 0.5) * 1.6 <= p.wide) return true;
        }
        return false;
    }

    private static void puddles(Site s) {
        for (Pool p : pools(s.i)) {
            int k = p.k, cx = p.x, cz = p.z, low = p.y;
            double wide = p.wide;
            // Every chunk the island is in asks.
            if (s.x + cx + 6 < s.b.vx || s.x + cx - 6 > s.b.vx + 15 || s.z + cz + 6 < s.b.vz || s.z + cz - 6 > s.b.vz + 15) continue;
            boolean ore = s.roll(k, 3, 61) < 0.3, live = live(s, k, 0), heart = heart(s.i) == k;
            for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) {
                double q = AbyssMap.hypot(dx, dz) + (AbyssMap.noise(s.i.hash() + 64 + k, dx / 2.5, dz / 2.5) - 0.5) * 1.6;
                if (q > wide) continue;
                long x = s.x + cx + dx, z = s.z + cz + dz;
                int deep = q < wide - 1.5 ? 2 : 1;
                for (int y = low + 1; y <= low + 5; y++) s.b.put(x, y, z, Blocks.AIR.defaultBlockState());
                for (int y = low; y > low - deep; y--) s.b.put(x, y, z, DarkFluids.DARK_WATER_BLOCK.get().defaultBlockState());
                double o = s.roll(cx + dx, cz + dz, 65);
                s.b.put(x, low - deep, z, ore && o < 0.22 ? ore(o / 0.22, live) : block("dark_loam"));
                if (heart && dx == 0 && dz == 0) s.b.put(x, low - deep, z, AbyssBlocks.LOTUS_HEART.get().defaultBlockState(), "darktorch:lotus_heart", t -> {});
                if (s.roll(cx + dx, cz + dz, 66) < (heart ? 0.62 : s.i.kind() == AbyssMap.Kind.MEADOW ? 0.3 : 0.14)) s.b.put(x, low + 1, z, block("blue_lotus"));
            }
        }
    }

    /** Storm spires: thin needles of stone veined with ore, which are the first thing lightning finds. */
    private static void needles(Site s) {
        if (s.roll(0, 0, 67) > (s.i.kind() == AbyssMap.Kind.SCAR ? 0.8 : 0.3)) return;
        for (int k = 0, n = 1 + (int) (s.roll(0, 1, 67) * 3); k < n; k++) {
            double a = (k + s.roll(k, 0, 68)) / n * Math.PI * 2, d = s.i.r() * (0.2 + 0.4 * s.roll(k, 1, 68));
            int cx = (int) (Math.cos(a) * d), cz = (int) (Math.sin(a) * d), high = 6 + (int) (s.roll(k, 2, 68) * 9);
            int[] c = AbyssMap.column(s.i, s.x + cx + 0.5, s.z + cz + 0.5);
            if (c == null) continue;
            boolean live = live(s, k, 1);
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                int tall = (int) (high * (1 - AbyssMap.hypot(dx, dz) / 2.4) + s.roll(cx + dx, cz + dz, 69) * 1.5);
                for (int y = -2; y <= tall; y++) {
                    double o = s.roll(cx + dx + 41 * y, cz + dz, 70);
                    s.b.put(s.x + cx + dx, c[0] + y, s.z + cz + dz, o < 0.13 ? ore(o / 0.13, live) : block("mercystone"));
                }
            }
        }
    }

    /** A frozen lake, clear enough to see what's under it. */
    private static void frozen(Site s) {
        double wide = 6 + 2.5 * AbyssMap.unit(s.i.hash(), 62);
        boolean live = live(s, 0, 2);
        for (int dx = -9; dx <= 9; dx++)
            for (int dz = -9; dz <= 9; dz++) {
                double d = AbyssMap.hypot(dx, dz) + (AbyssMap.noise(s.i.hash() + 63, dx / 3.0, dz / 3.0) - 0.5) * 3;
                if (d > wide) continue;
                double o = s.roll(dx, dz, 71);
                s.set(dx, 0, dz, Blocks.ICE.defaultBlockState());
                for (int y = -1; y >= -3; y--) s.set(dx, y, dz, d > wide - 1.5 ? Blocks.PACKED_ICE.defaultBlockState() : Blocks.ICE.defaultBlockState());
                s.set(dx, -2 - (int) (o * 40) % 2, dz, o < 0.12 ? ore(o / 0.12, live) : Blocks.BLUE_ICE.defaultBlockState());
                s.fill(dx, 1, dz, dx, 4, dz, Blocks.AIR.defaultBlockState());
            }
    }

    /** Honi's Circle: a small round pavilion, a circle cut in its floor, and a lightning rod standing indoors. */
    private static void shrine(Site s) {
        for (int dx = -6; dx <= 6; dx++)
            for (int dz = -6; dz <= 6; dz++) {
                double d = AbyssMap.hypot(dx, dz);
                if (d > 6.4) continue;
                s.fill(dx, 1, dz, dx, 10, dz, Blocks.AIR.defaultBlockState());
                s.set(dx, 0, dz, block(d > 5.4 ? "palace_marble" : d > 3.4 && d < 4.5 ? "chiseled_palace_marble" : "polished_palace_marble"));
                // A shallow dome, stepped, with an eye left open over nothing.
                if (d > 5.4) s.set(dx, 6, dz, block("palace_marble"));
                else if (d > 3.6) s.set(dx, 7, dz, block("palace_marble"));
                else s.set(dx, 8, dz, block("palace_marble_slab"));
            }
        for (int k = 0; k < 8; k++) {
            int dx = (int) Math.round(Math.cos(k * Math.PI / 4) * 5.6), dz = (int) Math.round(Math.sin(k * Math.PI / 4) * 5.6);
            s.fill(dx, 1, dz, dx, 5, dz, block("palace_marble_pillar"));
        }
        s.set(0, 1, 0, block("chiseled_palace_marble"));
        s.set(0, 2, 0, Blocks.LIGHTNING_ROD.waxed().unaffected().defaultBlockState());
        // At the foot of the rod, in the middle of the circle.
        if (s.roll(0, 9, 70) * 6 < 1) RelicSites.lay(s.b, s.wx(0, 1), s.y + 1, s.wz(0, 1), "golden_link_chesed");
    }

    /** A long ruined hall of empty cots. Whoever ran it left the medicine. */
    private static void hospice(Site s) {
        for (int dx = -5; dx <= 5; dx++)
            for (int dz = -11; dz <= 11; dz++) {
                boolean wall = Math.abs(dx) == 5 || Math.abs(dz) == 11, door = dz == 11 && Math.abs(dx) < 2;
                s.fill(dx, 1, dz, dx, 9, dz, Blocks.AIR.defaultBlockState());
                s.set(dx, 0, dz, block(s.roll(dx, dz, 72) < 0.3 ? "mossy_mercystone_bricks" : "mercystone_bricks"));
                if (wall && !door) {
                    int high = 2 + (int) (AbyssMap.noise(s.i.hash() + 73, dx / 3.0, dz / 3.0) * 4.5);
                    for (int y = 1; y <= high; y++) if (!(y == 2 && Math.abs(dx) == 5 && Math.floorMod(dz, 4) == 2)) s.set(dx, y, dz, block(Math.abs(dx) == 5 && Math.floorMod(dz, 4) == 0 ? y == 3 ? "chiseled_mercystone" : "mercystone_pillar" : s.roll(dx * 9 + y, dz, 74) < 0.35 ? "mossy_mercystone_bricks" : "mercystone_bricks"));
                }
                // What's left of the roof.
                if (!wall && dz % 5 == 0) s.set(dx, 6, dz, block("mercywood_log").setValue(RotatedPillarBlock.AXIS, s.face(E).getAxis()));
                else if (AbyssMap.noise(s.i.hash() + 75, dx / 4.0, dz / 4.0) > 0.58) s.set(dx, 7, dz, block("mercywood_slab"));
            }
        for (int dz = -8; dz <= 8; dz += 4)
            for (int side = -1; side <= 1; side += 2) {
                if (s.roll(side, dz, 76) < 0.2) continue;
                s.set(side * 4, 1, dz, Blocks.WOOL.white().defaultBlockState());
                s.set(side * 3, 1, dz, Blocks.WOOL.lightBlue().defaultBlockState());
                s.fill(side * 4, 2, dz, side * 4, 2, dz, Blocks.CARPET.white().defaultBlockState());
            }
        // PROVISIONAL, not yet approved by AL (abyss-relics.md section 28): Nehushtan stands in the middle of the ward,
        // working where it stands, and is anyone's who takes it up with an empty hand.
        s.b.put(s.wx(0, 0), s.y + 1, s.wz(0, 0), darktorch.relic.Relics.NEHUSHTAN_BLOCK.get().defaultBlockState(), "darktorch:nehushtan", t -> {});
        s.chest(-2, 1, -10, S, "chesed_hospice");
        // One hospice in three keeps a storm in its second chest (abyss-chesed-spec.md 7): wet, and better for it.
        if (s.roll(1, 1, 78) < 1 / 3.0) s.chest(2, 1, -10, S, ChesedStorms.STORM_CHEST, true);
        else s.chest(2, 1, -10, S, "chesed_hospice");
        if (s.roll(0, 0, 77) < 0.5) s.chest(4, 1, 10, W, "chesed_hospice");
    }

    // ---- Binah ----

    /** A small still pool of heavy water, shelving down to its middle so that whatever walks in can walk out. */
    private static void tarn(Site s) {
        for (int dx = -9; dx <= 9; dx++)
            for (int dz = -9; dz <= 9; dz++) {
                double d = AbyssMap.hypot(dx, dz) + (AbyssMap.noise(s.i.hash() + 63, dx / 3.0, dz / 3.0) - 0.5) * 3;
                if (d > 8.5) continue;
                int deep = d > 7 ? 0 : (int) Math.min(4, (7 - d) * 0.8 + 1);
                for (int k = -deep - 2; k <= 0; k++) s.set(dx, k, dz, k <= -deep ? k == -deep ? block("black_sand") : block("nightstone") : HeavyWater.BLOCK.get().defaultBlockState());
            }
    }

    /** Spires of plain obsidian, with the violet veins of the island running round their feet. */
    private static void spires(Site s) {
        int n = 3 + (int) (AbyssMap.unit(s.i.hash(), 62) * 4);
        for (int k = 0; k < n; k++) {
            double a = (k + s.roll(k, 0, 5)) / n * Math.PI * 2, d = s.i.r() * 0.55 * Math.sqrt(s.roll(k, 1, 5));
            int cx = (int) (Math.cos(a) * d), cz = (int) (Math.sin(a) * d), high = 6 + (int) (s.roll(k, 2, 5) * 15);
            double wide = 1.4 + high * 0.09;
            for (int dx = -4; dx <= 4; dx++)
                for (int dz = -4; dz <= 4; dz++) {
                    int tall = (int) (high * (1 - AbyssMap.hypot(dx, dz) / (wide + 0.6)) + s.roll(cx + dx, cz + dz, 9) * 2);
                    for (int y = -5; y <= tall; y++) s.set(cx + dx, y, cz + dz, s.roll(cx + dx + 37 * y, cz + dz, 10) < 0.06 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.OBSIDIAN.defaultBlockState());
                }
        }
    }

    private static void graveyard(Site s) {
        int r = GravePlan.YARD, layout = GravePlan.layout(s.i);
        boolean house = GravePlan.mausoleum(s.i);
        BlockState brick = block("nightstone_bricks"), cracked = block("cracked_nightstone_bricks"), soil = block("gravesoil"), bones = block("buried_bones"), stone = block("headstone"), iron = block("mourning_iron_fence");
        s.clear(-r, -r, r, r, 9);
        if (GravePlan.unmarked(s.i)) {
            unmarked(s);
            return;
        }
        // The fence, on a low kerb, with a pillar each corner and one gate; round a chapel, a wall instead.
        for (int k = -r; k <= r; k++) {
            boolean pillar = Math.abs(k) == r, gate = Math.abs(k) < 2;
            for (int side = -1; side <= 1; side += 2) {
                if (layout == GravePlan.CHAPEL) {
                    wall(s, k, side * r, side < 0 && gate, brick, cracked);
                    wall(s, side * r, k, false, brick, cracked);
                    continue;
                }
                rail(s, k, side * r, E, W, pillar, side < 0 && gate, brick, iron);
                rail(s, side * r, k, N, S, pillar, false, brick, iron);
            }
        }
        for (int side = -2; side <= 2; side += 4) {
            s.fill(side, 0, -r, side, 4, -r, block("nightstone_pillar"));
            s.set(side, 5, -r, block("marah_lamp"));
        }
        s.fill(-1, 4, -r, 1, 4, -r, iron.setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true));
        // Terraces: the ground steps up four times from the gate, each step faced with brick, the path climbing them by stairs.
        if (layout == GravePlan.TERRACES)
            for (int dz = -r + 1; dz < r; dz++) {
                int h = GravePlan.terrace(dz);
                boolean face = h != GravePlan.terrace(dz + 1);
                for (int dx = -r + 1; dx < r; dx++) {
                    if (h > 0) s.fill(dx, 1, dz, dx, h - 1, dz, block("nightstone"));
                    if (h > 0) s.set(dx, h, dz, s.roll(dx, dz, 3) < 0.8 ? soil : block("nightstone"));
                    if (face) s.set(dx, h + 1, dz, Math.abs(dx) < 2 ? Blocks.AIR.defaultBlockState() : s.roll(dx, dz, 4) < 0.2 ? cracked : brick);
                }
                if (face) for (int dx = -1; dx <= 1; dx++) s.stairs(dx, h + 1, dz, "nightstone_stairs", S);
            }
        // Paths of worn brick: up from the gate, and one across.
        int end = layout == GravePlan.CHAPEL ? -11 : layout == GravePlan.RING ? -4 : 9;
        for (int dz = -r + 1; dz <= end; dz++) for (int dx = -1; dx <= 1; dx++) {
            int h = layout == GravePlan.TERRACES ? GravePlan.terrace(dz) : 0;
            if (s.roll(dx, dz, 1) < 0.86 && !(layout == GravePlan.TERRACES && GravePlan.terrace(dz) != GravePlan.terrace(dz + 1))) s.set(dx, h, dz, s.roll(dx, dz, 2) < 0.25 ? cracked : brick);
        }
        if (layout == GravePlan.ROWS || layout == GravePlan.TERRACES)
            for (int dx = -r + 1; dx < r; dx++) if (s.roll(dx, 50, 1) < 0.7) s.set(dx, layout == GravePlan.TERRACES ? GravePlan.terrace(2) : 0, 2, s.roll(dx, 50, 2) < 0.3 ? cracked : brick);
        // A ring: a round walk, and a mourning figure on a plinth in the middle under a lamp.
        if (layout == GravePlan.RING) {
            for (int dx = -11; dx <= 11; dx++)
                for (int dz = -11; dz <= 11; dz++) {
                    double d = AbyssMap.hypot(dx, dz);
                    if (d > 10 && d < 11.5 && s.roll(dx, dz, 1) < 0.8) s.set(dx, 0, dz, s.roll(dx, dz, 2) < 0.25 ? cracked : brick);
                    if (d < 2.6) s.set(dx, 1, dz, block("polished_nightstone"));
                }
            s.b.put(s.wx(0, 0), s.y + 2, s.wz(0, 0), block("mourner").setValue(MournerBlock.FACING, s.face(N)), "darktorch:mourner", t -> {});
            for (int side = -2; side <= 2; side += 4) {
                s.fill(side, 2, 0, side, 4, 0, block("nightstone_pillar"));
                s.set(side, 5, 0, block("marah_lamp"));
            }
        }
        GravePlan.Plot covered = GravePlan.covered(s.i);
        for (GravePlan.Plot p : GravePlan.plots(s.i)) {
            int u = p.dy();
            s.set(p.dx(), u, p.dz(), block("nightstone"));
            s.set(p.dx(), u + 1, p.dz(), stone.setValue(HeadstoneBlock.FACING, s.face(Graves.FRONT)).setValue(HeadstoneBlock.SHAPE, p.shape()).setValue(HeadstoneBlock.BLANK, p.open()));
            int gz = p.dz() - 1;
            s.set(p.dx(), u - 2, gz, block("nightstone"));
            if (p.open()) {
                s.fill(p.dx(), u - 1, gz, p.dx(), u + 1, gz, Blocks.AIR.defaultBlockState());
                // The earth from it, heaped to one side.
                s.set(p.dx() + 1, u + 1, gz, block("gravesoil"));
                continue;
            }
            s.set(p.dx(), u - 1, gz, bones.setValue(BuriedBonesBlock.RICH, p.equals(covered)));
            s.set(p.dx(), u, gz, soil);
            s.set(p.dx(), u + 1, gz, block("asphodel"));
            if (p.equals(covered)) s.b.cover(s.wx(p.dx(), p.dz()), s.y + u + 1, s.wz(p.dx(), p.dz()));
            if (p.mourned()) s.b.put(s.wx(p.dx(), gz - 1), s.y + u + 1, s.wz(p.dx(), gz - 1), block("mourner").setValue(MournerBlock.FACING, s.face(S)), "darktorch:mourner", t -> {});
        }
        if (layout == GravePlan.CHAPEL) mausoleum(s, -20, 0, house);
        else if (house) mausoleum(s, 0, layout == GravePlan.TERRACES ? GravePlan.terrace(10) : 0, true);
    }

    /** Black sand, and asphodels in rows with nothing to say why ({@link GravePlan#unmarked}). */
    private static void unmarked(Site s) {
        int r = GravePlan.YARD;
        BlockState sand = block("black_sand"), rock = block("nightstone"), rich = block("buried_bones").setValue(BuriedBonesBlock.RICH, true);
        for (int dx = -r; dx <= r; dx++)
            for (int dz = -r; dz <= r; dz++) {
                s.set(dx, -1, dz, rock);
                s.set(dx, 0, dz, sand);
                s.set(dx, 1, dz, Blocks.AIR.defaultBlockState());
            }
        for (GravePlan.Plot p : GravePlan.plots(s.i)) {
            s.set(p.dx(), -2, p.dz() - 1, rock);
            s.set(p.dx(), -1, p.dz() - 1, rich);
            s.set(p.dx(), 1, p.dz() - 1, block("asphodel"));
        }
    }

    /** A graveyard wall: three high, capped, one gate. */
    private static void wall(Site s, int dx, int dz, boolean gate, BlockState brick, BlockState cracked) {
        s.set(dx, 0, dz, brick);
        if (gate) return;
        for (int y = 1; y <= 3; y++) s.set(dx, y, dz, s.roll(dx * 3 + y, dz, 22) < 0.18 ? cracked : brick);
        s.set(dx, 4, dz, block("nightstone_brick_slab"));
    }

    private static void rail(Site s, int dx, int dz, Direction a, Direction b, boolean pillar, boolean gate, BlockState brick, BlockState iron) {
        s.set(dx, 0, dz, brick);
        if (gate) return;
        if (pillar) {
            s.fill(dx, 1, dz, dx, 3, dz, brick);
            s.set(dx, 4, dz, block("nightstone_slab"));
            return;
        }
        BlockState bar = iron;
        for (Direction d : new Direction[] {a, b}) bar = bar.setValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(s.face(d)), true);
        s.set(dx, 1, dz, bar);
        // A length of it has come down here and there.
        if (s.roll(dx / 3, dz / 3, 21) > 0.12) s.set(dx, 2, dz, bar);
    }

    /** A small house of the dead across the end of the path, moved {@code o} along and {@code u} up: its own dead in the walls, and (sometimes) a chest. */
    private static void mausoleum(Site s, int o, int u, boolean chest) {
        BlockState brick = block("nightstone_bricks"), polished = block("polished_nightstone"), pillar = block("nightstone_pillar");
        s.fill(-4, u, 10 + o, 4, u, 16 + o, polished);
        for (int dx = -4; dx <= 4; dx++)
            for (int dz = 10; dz <= 16; dz++) {
                boolean wall = Math.abs(dx) == 4 || dz == 10 || dz == 16;
                for (int y = 1; y <= 5; y++) s.set(dx, u + y, dz + o, wall ? s.roll(dx * 7 + y, dz, 31) < 0.15 ? block("cracked_nightstone_bricks") : brick : Blocks.AIR.defaultBlockState());
            }
        s.fill(0, u + 1, 10 + o, 0, u + 3, 10 + o, Blocks.AIR.defaultBlockState());
        for (int side = -2; side <= 2; side += 4) s.fill(side, u + 1, 9 + o, side, u + 5, 9 + o, pillar);
        s.fill(-4, u + 6, 9 + o, 4, u + 6, 9 + o, block("nightstone_brick_slab"));
        // A pitched roof, its ridge running front to back.
        for (int dz = 9; dz <= 17; dz++)
            for (int k = 0; k < 5; k++) {
                s.stairs(-5 + k, u + 5 + k, dz + o, "nightstone_stairs", E);
                s.stairs(5 - k, u + 5 + k, dz + o, "nightstone_stairs", W);
                if (dz == 10 || dz == 16) s.fill(-4 + k, u + 5 + k, dz + o, 4 - k, u + 5 + k, dz + o, brick);
            }
        for (int dz = 9; dz <= 17; dz++) s.set(0, u + 10, dz + o, block("nightstone_slab"));
        for (int side = -4; side <= 4; side += 8)
            for (int dz = 12; dz <= 14; dz += 2)
                for (int y = 1; y <= 3; y += 2) if (s.roll(side + y, dz, 32) < 0.75) s.set(side, u + y, dz + o, block("buried_bones"));
        s.set(0, u + 1, 15 + o, block("chiseled_nightstone"));
        for (int side = -3; side <= 3; side += 6) s.set(side, u + 5, 10 + o, block("chiseled_nightstone"));
        if (chest) {
            s.chest(0, u + 2, 15 + o, N, "binah_mausoleum");
            if (covered(s.i, 0, 15 + o)) s.cover(0, u + 2, 15 + o, 0, u + 1, 14 + o, S);
        }
        else s.set(0, u + 2, 15 + o, block("marah_lamp"));
        s.set(-3, u + 1, 15 + o, block("marah_lamp"));
        s.set(3, u + 1, 15 + o, block("marah_lamp"));
    }

    /** One great burial mound. A short passage, sealed with brick, leads to a single chamber and a stone coffin. */
    private static void barrow(Site s) {
        double wide = 15.5;
        for (int dx = -17; dx <= 17; dx++)
            for (int dz = -17; dz <= 17; dz++) {
                double d = AbyssMap.hypot(dx, dz) / wide;
                int high = d >= 1 ? 0 : (int) Math.round(9 * Math.sqrt(1 - d * d) + (AbyssMap.noise(s.i.hash() + 64, dx / 4.0, dz / 4.0) - 0.5) * 1.6);
                for (int y = 1; y <= high; y++) s.set(dx, y, dz, y > high - 2 ? block("gravesoil") : block("nightstone"));
            }
        BlockState brick = block("nightstone_bricks"), air = Blocks.AIR.defaultBlockState();
        s.fill(-4, 0, -4, 4, 5, 4, brick);
        s.fill(-3, 1, -3, 3, 4, 3, air);
        for (int x = -3; x <= 3; x += 6) for (int z = -3; z <= 3; z += 6) s.fill(x, 1, z, x, 4, z, block("nightstone_pillar"));
        // The passage, and the stones across it.
        s.fill(-2, 0, -16, 2, 4, -4, brick);
        s.fill(-1, 1, -17, 1, 3, -4, air);
        s.fill(-1, 1, -13, 1, 3, -12, block("cracked_nightstone_bricks"));
        s.fill(-2, 5, -16, 2, 5, -15, block("nightstone_brick_slab"));
        // The coffin.
        s.fill(-1, 1, 1, 1, 1, 2, block("polished_nightstone"));
        s.fill(-1, 1, 1, 0, 1, 1, block("buried_bones"));
        s.fill(0, 1, 2, 1, 1, 2, block("buried_bones"));
        s.fill(-1, 2, 1, 1, 2, 2, block("nightstone_slab"));
        s.chest(0, 1, 3, N, "binah_barrow");
        if (covered(s.i, 0, 3)) s.cover(0, 1, 3, 0, 1, 2, S);
        s.set(-2, 1, 3, block("marah_lamp"));
        s.set(2, 1, 3, block("marah_lamp"));
    }
}
