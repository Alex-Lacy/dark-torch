package darktorch.abyss;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkFluids;
import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssMap.Arc;
import darktorch.abyss.AbyssMap.Island;
import darktorch.abyss.AbyssMap.Kind;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Util;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/**
 * Builds the Abyss from its map (see {@link AbyssMap}). It never walks the full 4,064-block height: it only visits
 * the islands, rings and wood whose bounds reach the chunk.
 */
public final class AbyssGenerator extends ChunkGenerator {
    public static final MapCodec<AbyssGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)).apply(i, AbyssGenerator::new));

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    private volatile AbyssMap map;

    public AbyssGenerator(BiomeSource biomes) {
        super(biomes);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    private AbyssMap map(long worldSeed) {
        long seed = AbyssMap.abyssSeed(worldSeed);
        AbyssMap m = map;
        if (m == null || m.seed() != seed) map = m = new AbyssMap(seed);
        return m;
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState random, StructureManager structures,
            BiomeManager biomes, WorldGenRegion region, Set<Holder<Biome>> biomesInChunk) {
        int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
        int slab = Slabs.slabAt(x0, z0);
        if (!AbyssMap.built(slab)) return CompletableFuture.completedFuture(chunk);
        AbyssMap map = map(region.getSeed());
        // The game asks for one chunk at a time, and waits. Handed on like this, as many are made at once as there are cores. Nothing a
        // Builder reads may change after it's first there, and it writes to its own chunk only.
        return CompletableFuture.supplyAsync(() -> {
            new Builder(chunk, map, slab, x0, z0).build();
            return chunk;
        }, Util.backgroundExecutor().forName("buildTerrain"));
    }

    /** Fills in one chunk. Positions are virtual x and z; anything outside the chunk is quietly left out. */
    static class Builder {
        private final ChunkAccess chunk;
        final AbyssMap map;
        final int slab;
        private final int x0, z0;
        final long vx, vz;
        private final int[] top = new int[256];
        /** Whether anything in this chunk has something in it yet. */
        private boolean holding;
        /**
         * Whether this chunk is only now being made, so that a block can go straight into its section. The other way keeps two maps of the
         * ground's height with every block, that nothing here reads. The four that are read are made when the land is finished.
         */
        private final boolean raw;
        private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        Builder(ChunkAccess chunk, AbyssMap map, int slab, int x0, int z0) {
            this.chunk = chunk;
            this.holding = !(chunk instanceof net.minecraft.world.level.chunk.ProtoChunk);
            this.raw = !holding && chunk.getPersistedStatus().isBefore(ChunkStatus.TERRAIN);
            this.map = map;
            this.slab = slab;
            this.x0 = x0;
            this.z0 = z0;
            this.vx = Slabs.virtualX(x0);
            this.vz = Slabs.virtualZ(z0);
            Arrays.fill(top, Integer.MIN_VALUE);
        }

        // ---- Reading and writing ----

        /** Whether what's built now only seems to be: everything put down is the Doubt that looks like it. */
        boolean doubting;

        void put(long x, int y, long z, BlockState state) {
            if (doubting) state = Doubts.of(state);
            int lx = (int) (x - vx), lz = (int) (z - vz);
            if (lx < 0 || lx > 15 || lz < 0 || lz > 15 || y < Slabs.MIN_Y || y > Slabs.MAX_Y) return;
            pos.set(x0 + lx, y, z0 + lz);
            // What's built over a chest or an open eye takes its place, contents and all.
            if (holding && chunk.getBlockState(pos).hasBlockEntity()) chunk.removeBlockEntity(pos);
            set(pos, state);
            if (!state.isAir()) top[lz * 16 + lx] = Math.max(top[lz * 16 + lx], y);
        }

        /** For a building that fills every chunk from top to bottom: straight into the sections, for blocks with nothing in them that give no light. */
        void fast(long x, int y, long z, BlockState state) {
            int lx = (int) (x - vx), lz = (int) (z - vz);
            if (!(chunk instanceof net.minecraft.world.level.chunk.ProtoChunk)) {
                put(x, y, z, state);
                return;
            }
            chunk.getSection(chunk.getSectionIndex(y)).setBlockState(lx, y & 15, lz, state, false);
            if (state.getBlock() instanceof net.minecraft.world.level.block.FenceBlock) join(x, y, z);
            top[lz * 16 + lx] = Math.max(top[lz * 16 + lx], y);
        }

        /** Where a block finally goes: overridden to build in a world that's already there. */
        void set(BlockPos pos, BlockState state) {
            if (!raw) {
                chunk.setBlockState(pos, state);
                return;
            }
            LevelChunkSection section = chunk.getSection(chunk.getSectionIndex(pos.getY()));
            if (!state.is(Blocks.AIR) || !section.hasOnlyAir()) section.setBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15, state, false);
            // A shut eye has nothing in it, though its block is one of those that can.
            if (!state.hasBlockEntity() || state.is(AbyssBlocks.WHEEL_EYE.get()) && !state.getValue(WheelEyeBlock.OPEN)) return;
            // A bell, a skull or a banner is drawn by what's in it, and is nothing to look at without. The game makes one for each of these when the chunk's done.
            CompoundTag tag = new CompoundTag();
            tag.putString("id", "DUMMY");
            tag.putInt("x", pos.getX());
            tag.putInt("y", pos.getY());
            tag.putInt("z", pos.getZ());
            chunk.setBlockEntityNbt(tag);
            holding = true;
        }

        BlockState get(long x, int y, long z) {
            int lx = (int) (x - vx), lz = (int) (z - vz);
            if (lx < 0 || lx > 15 || lz < 0 || lz > 15 || y < Slabs.MIN_Y || y > Slabs.MAX_Y) return AIR;
            return chunk.getBlockState(pos.set(x0 + lx, y, z0 + lz));
        }

        boolean inside(long x, long z) {
            return x >= vx && x < vx + 16 && z >= vz && z < vz + 16;
        }

        /** A block with something in it: a chest's loot table, a lectern's page. */
        void put(long x, int y, long z, BlockState state, String type, java.util.function.Consumer<CompoundTag> with) {
            if (!inside(x, z)) return;
            put(x, y, z, state);
            if (doubting) return;
            CompoundTag tag = new CompoundTag();
            holding = true;
            tag.putString("id", type);
            tag.putInt("x", (int) (x - vx) + x0);
            tag.putInt("y", y);
            tag.putInt("z", (int) (z - vz) + z0);
            with.accept(tag);
            chunk.setBlockEntityNbt(tag);
        }

        /** Lays a cloth over what was last put here, with whatever is in it ({@link CoveredBlock}). */
        void cover(long x, int y, long z) {
            if (!inside(x, z)) return;
            BlockPos at = new BlockPos((int) (x - vx) + x0, y, (int) (z - vz) + z0);
            BlockState was = chunk.getBlockState(at);
            CompoundTag data = chunk.getBlockEntityNbt(at);
            put(x, y, z, AbyssBlocks.COVERED.get().defaultBlockState().setValue(CoveredBlock.LAMP, was.is(AbyssBlocks.VIGIL_LAMP.get())), "darktorch:covered", t -> {
                t.store("under", BlockState.CODEC, was);
                if (data != null) t.put("data", data.copy());
            });
        }

        /** Has a block fit itself to its neighbours once they're all there. */
        void join(long x, int y, long z) {
            if (inside(x, z) && chunk instanceof net.minecraft.world.level.chunk.ProtoChunk) chunk.markPosForPostProcessing(new BlockPos((int) (x - vx) + x0, y, (int) (z - vz) + z0));
        }

        void entity(CompoundTag tag) {
            if (chunk instanceof net.minecraft.world.level.chunk.ProtoChunk proto) proto.addEntity(tag);
        }

        /** A statue of an angel, in the middle of a block. */
        void statue(long x, int y, long z, float yaw, CityPlan.Arms arms, int wear, int court, boolean living) {
            if (!inside(x, z)) return;
            CompoundTag tag = new CompoundTag();
            var at = new net.minecraft.world.phys.Vec3(x - vx + x0 + 0.5, y, z - vz + z0 + 0.5);
            tag.putString("id", DarkTorchMod.MODID + ":malach");
            tag.store("Pos", net.minecraft.world.phys.Vec3.CODEC, at);
            tag.store("Home", net.minecraft.world.phys.Vec3.CODEC, at);
            tag.putFloat("HomeYaw", net.minecraft.util.Mth.wrapDegrees(yaw));
            tag.putInt("Arms", arms.ordinal());
            tag.putInt("Wear", wear);
            tag.putInt("Court", court);
            tag.putBoolean("Living", living);
            entity(tag);
        }

        /** Something that isn't a block, at a place in the floor's coordinates. */
        void figure(String type, net.minecraft.world.phys.Vec3 at, java.util.function.Consumer<CompoundTag> with) {
            if (!inside((long) Math.floor(at.x), (long) Math.floor(at.z))) return;
            CompoundTag tag = new CompoundTag();
            tag.putString("id", type);
            tag.store("Pos", net.minecraft.world.phys.Vec3.CODEC, new net.minecraft.world.phys.Vec3(at.x - vx + x0, at.y, at.z - vz + z0));
            with.accept(tag);
            entity(tag);
        }

        /** Someone who lives here, and stays. */
        void mob(long x, int y, long z, String type) {
            if (!inside(x, z)) return;
            CompoundTag tag = new CompoundTag();
            tag.putString("id", type);
            tag.store("Pos", net.minecraft.world.phys.Vec3.CODEC, new net.minecraft.world.phys.Vec3(x - vx + x0 + 0.5, y, z - vz + z0 + 0.5));
            tag.putBoolean("PersistenceRequired", true);
            entity(tag);
        }

        /** A grey zombie at a desk, with a book it won't look up from. */
        void reader(long x, int y, long z, float yaw) {
            if (!inside(x, z)) return;
            CompoundTag tag = new CompoundTag();
            tag.putString("id", DarkTorchMod.MODID + ":grey_zombie");
            tag.store("Pos", net.minecraft.world.phys.Vec3.CODEC, new net.minecraft.world.phys.Vec3(x - vx + x0 + 0.5, y, z - vz + z0 + 0.5));
            tag.store("Rotation", net.minecraft.world.phys.Vec2.CODEC, new net.minecraft.world.phys.Vec2(net.minecraft.util.Mth.wrapDegrees(yaw), 0));
            tag.putBoolean("PersistenceRequired", true);
            tag.putBoolean("Reads", true);
            entity(tag);
        }

        /** Letters cut large over a gate, centred on a virtual position. */
        void words(double x, double y, double z, float yaw, String key, boolean lit) {
            long bx = (long) Math.floor(x), bz = (long) Math.floor(z);
            if (!inside(bx, bz)) return;
            CompoundTag tag = new CompoundTag();
            tag.putString("id", "minecraft:text_display");
            tag.store("Pos", net.minecraft.world.phys.Vec3.CODEC, new net.minecraft.world.phys.Vec3(x - vx + x0 + 0.5, y, z - vz + z0 + 0.5));
            tag.store("Rotation", net.minecraft.world.phys.Vec2.CODEC, new net.minecraft.world.phys.Vec2(net.minecraft.util.Mth.wrapDegrees(yaw), 0));
            tag.store("text", net.minecraft.network.chat.ComponentSerialization.CODEC, net.minecraft.network.chat.Component.translatable("city.darktorch." + key).withColor(lit ? 0xFFE08A : 0x5A4A36));
            tag.store("transformation", com.mojang.math.Transformation.EXTENDED_CODEC, new com.mojang.math.Transformation(null, null, new org.joml.Vector3f(7, 7, 7), null));
            tag.putInt("background", 0);
            tag.putString("billboard", "fixed");
            if (lit) tag.store("brightness", net.minecraft.util.Brightness.CODEC, net.minecraft.util.Brightness.FULL_BRIGHT);
            entity(tag);
        }

        /** A barrel of what anybody would keep there. */
        void goods(long x, int y, long z) {
            put(x, y, z, Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP), "minecraft:barrel", t -> t.putString("LootTable", "darktorch:chests/" + AbyssMap.floorKey(slab) + "_goods"));
        }

        void chest(long x, int y, long z, Direction facing, String table) {
            chest(x, y, z, facing, table, false);
        }

        /** A chest, wet through if it holds a storm (Chesed's trap: the water is its tell). */
        void chest(long x, int y, long z, Direction facing, String table, boolean wet) {
            put(x, y, z, AbyssBlocks.chest(slab).setValue(net.minecraft.world.level.block.ChestBlock.FACING, facing)
                    .setValue(net.minecraft.world.level.block.ChestBlock.WATERLOGGED, wet), "darktorch:floor_chest",
                    t -> {
                        t.putString("LootTable", DarkTorchMod.MODID + ":chests/" + table);
                        t.putLong("LootTableSeed", AbyssMap.mix(map.seed(), x, y, z));
                    });
        }

        /** The dead Heart whose country this chunk is in, if any: the wood is grey there. */
        private Hearts.Heart dead;
        /** Call this for every table that is built, with the free place on top of it: the Eleventh's jar may stand there, one time in {@code oneIn}. See Tables. */
        void table(long x, int y, long z, int oneIn) {
            if (inside(x, z) && !doubting) Tables.add(chunk, new Tables.Place(new BlockPos((int) (x - vx) + x0, y, (int) (z - vz) + z0), oneIn));
        }

        // ---- The whole chunk ----

        void build() {
            // Made while there's nothing here, they're right already. Made by the first block set, the game reads all four thousand blocks of every column to find that out.
            for (Heightmap.Types t : new Heightmap.Types[] {Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG}) chunk.getOrCreateHeightmapUnprimed(t);
            if (slab == AbyssMap.HOD) {
                HodLand.build(this);
                heights();
                return;
            }
            if (slab >= AbyssMap.FALL) {
                if (slab == AbyssMap.MALKUTH) KingdomLand.build(this);
                else KingdomLand.roots(this);
                heights();
                return;
            }
            List<Island> islands = map.islands(slab, vx, vz, vx + 15, vz + 15, Slabs.landMinY(slab) - 40, Slabs.LAND_MAX_Y + 40);
            if (slab == AbyssMap.BINAH) sea();
            if (slab == AbyssMap.DAAT) deep();
            if (slab == AbyssMap.TIFERET) {
                Hearts.Heart h = map.hearts.at(Math.floorDiv(vx, Hearts.CELL), Math.floorDiv(vz, Hearts.CELL));
                dead = h.alive() ? null : h;
                curtain();
            }
            if (slab == AbyssMap.YESOD) {
                YesodLand.lowland(this);
                YesodSites.lows(this);
            }
            for (Island i : islands) {
                land(i);
                if (i.form().odd()) Oddities.dress(this, i);
                else {
                    doubting = i.kind() == Kind.BORROWED;
                    CountryLand.dress(this, i);
                    doubting = false;
                }
            }
            for (Arc a : map.shards(slab, vx, vz, vx + 15, vz + 15, islands)) shard(a);
            for (AbyssMap.Wheel w : map.wheels(slab, vx, vz, vx + 15, vz + 15, islands)) wheel(w);
            List<AbyssMap.Wood> tree = map.wood(vx - TUFT, vz - TUFT, vx + 15 + TUFT, vz + 15 + TUFT, Slabs.depth(slab, Slabs.MAX_Y), Slabs.depth(slab, Math.max(Slabs.MIN_Y, Slabs.downAt(slab) - 40)));
            for (AbyssMap.Wood w : tree) wood(w);
            for (AbyssMap.Wood w : tree) end(w);
            if (slab == AbyssMap.BINAH || slab == AbyssMap.DAAT) AbyssSites.landing(this, map.trunk(slab, slab == AbyssMap.BINAH ? AbyssMap.SEA_Y : Daat.ROCK_Y, vx + 8, vz + 8, 80));
            if (slab == AbyssMap.DAAT) feet();
            if (slab == AbyssMap.KETER) thornChest();
            if (slab == AbyssMap.TIFERET) for (Hearts.Heart h : map.hearts.touching(vx, vz, vx + 15, vz + 15)) CityBuilder.build(this, h);
            if (slab == AbyssMap.NETZACH) for (Hearts.Heart h : map.hearts.touching(vx, vz, vx + 15, vz + 15)) NetzachSites.root(this, h);
            // A great sword can lean out a long way over the edge.
            for (Island i : islands) if (near(i, i.kind() == Kind.BLADES || i.kind() == Kind.MOUNT ? 40 : 16)) AbyssSites.build(this, i);
            for (Island i : islands) if (near(i, 20)) {
                KingdomStones.pave(this, i);
                Ruins.build(this, i);
                KingdomStones.posts(this, i);
            }
            for (Island i : islands) if (near(i, 3)) growths(i);
            if (slab == AbyssMap.NETZACH) for (Island i : islands) if (near(i, 6)) curtains(i);
            if (slab == AbyssMap.NETZACH) webs();
            if (slab == AbyssMap.YESOD) for (Hearts.Heart h : map.hearts.touching(vx, vz, vx + 15, vz + 15)) YesodLand.trunk(this, h);
            for (Island i : islands) lookout(i);
            heights();
        }

        private void heights() {
            Heightmap ocean = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG), surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
            for (int lx = 0; lx < 16; lx++)
                for (int lz = 0; lz < 16; lz++) {
                    int y = top[lz * 16 + lx];
                    if (y == Integer.MIN_VALUE) continue;
                    BlockState s = chunk.getBlockState(pos.set(x0 + lx, y, z0 + lz));
                    ocean.update(lx, y, lz, s);
                    surface.update(lx, y, lz, s);
                }
        }

        /** One island and what stands on it, and nothing else. */
        void only(Island i) {
            land(i);
            CountryLand.dress(this, i);
            AbyssSites.build(this, i);
            Ruins.build(this, i);
            growths(i);
            lookout(i);
        }

        // ---- The Great Sea ----

        /** Da'at's two ends: the bed of the sea above it, and the Face of the Deep. */
        private void deep() {
            for (long x = vx; x < vx + 16; x++)
                for (long z = vz; z < vz + 16; z++) {
                    put(x, Daat.ROOF_Y, z, AbyssBlocks.SEABED.get().defaultBlockState());
                    put(x, Daat.DEEP_Y, z, AbyssBlocks.DEEP.get().defaultBlockState());
                }
        }

        /** Where a trunk meets the Deep its roots flare, and there's a way in on each side. */
        private void feet() {
            AbyssMap.Trunk t = map.trunk(slab, Daat.DEEP_Y + 2, vx + 8, vz + 8, 70);
            if (t == null) return;
            BlockState bark = AbyssBlocks.VEILBARK.get().defaultBlockState(), mist = AbyssBlocks.HOLLOW.get().defaultBlockState(), air = Blocks.AIR.defaultBlockState();
            for (long x = vx; x < vx + 16; x++)
                for (long z = vz; z < vz + 16; z++) {
                    double dx = x + 0.5 - t.x(), dz = z + 0.5 - t.z(), d = AbyssMap.hypot(dx, dz), a = Math.atan2(dz, dx);
                    if (d > t.r() + 16) continue;
                    // Ridges run out along the ground between the arches.
                    double ridge = 0.55 + 0.45 * Math.cos(a * 8 + Math.PI) * Math.cos(a * 3 + t.hash() % 7);
                    for (int y = 0; y < 20; y++) {
                        double k = 1 - y / 20.0;
                        if (d <= t.r() + 9 * k * k * k * ridge) put(x, Daat.DEEP_Y + 1 + y, z, bark);
                    }
                    double along = Math.max(Math.abs(dx), Math.abs(dz)), across = Math.min(Math.abs(dx), Math.abs(dz)), back = Math.max(3, t.r() - 5);
                    if (across > 2.5 || along < back) continue;
                    int high = across < 1.5 ? 5 : 4;
                    for (int y = 1; y <= high; y++) put(x, Daat.DEEP_Y + y, z, along < back + 1 ? mist : air);
                }
        }

        /** The floor of woven cloud under Tiferet: it swells and dips a little, and nothing gets through it. */
        private void curtain() {
            BlockState cloth = AbyssBlocks.TEMPLE_VEIL.get().defaultBlockState();
            for (long x = vx; x < vx + 16; x++)
                for (long z = vz; z < vz + 16; z++) {
                    int swell = (int) (AbyssMap.noise(map.seed() + 95, x / 21.0, z / 21.0) * 5);
                    for (int y = Hearts.VEIL_Y - 4; y <= Hearts.VEIL_Y - 2 + swell; y++) put(x, y, z, cloth);
                }
        }

        private void sea() {
            BlockState water = HeavyWater.BLOCK.get().defaultBlockState(), sand = AbyssBlocks.BLACK_SAND.get().defaultBlockState(), bed = AbyssBlocks.SEABED.get().defaultBlockState();
            for (long x = vx; x < vx + 16; x++)
                for (long z = vz; z < vz + 16; z++) {
                    put(x, AbyssMap.SEABED_Y, z, bed);
                    int dune = (int) (AbyssMap.noise(map.seed() + 91, x / 24.0, z / 24.0) * 6);
                    for (int y = AbyssMap.SEABED_Y + 1; y <= AbyssMap.SEA_Y; y++) put(x, y, z, y <= AbyssMap.SEABED_Y + dune ? sand : water);
                }
            for (AbyssMap.Colonnade c : map.colonnades(vx, vz, vx + 16, vz + 16)) colonnade(c);
        }

        private static final int SEA_HEAD = AbyssMap.SEA_Y + 13;

        /** How whole one of its columns is: above 0.6 it's all there. */
        private static double stands(AbyssMap.Colonnade c, int k, int row) {
            return k < 0 || k >= c.columns() ? 0 : AbyssMap.unit(AbyssMap.mix(c.hash(), k, row, 1), 0);
        }

        /** Two rows in the open sea with their feet on the bottom. The whole ones are all of a height, so where two stand together they still carry their beam, with a lamp hung under it. */
        private void colonnade(AbyssMap.Colonnade c) {
            BlockState brick = AbyssBlocks.MARAHSTONE_BRICKS.get().defaultBlockState(), rough = AbyssBlocks.MARAHSTONE.get().defaultBlockState(), dark = AbyssBlocks.DARK_MARAHSTONE.get().defaultBlockState();
            double cos = Math.cos(c.angle()), sin = Math.sin(c.angle());
            for (int row = -1; row <= 1; row += 2)
                for (int k = 0; k < c.columns(); k++) {
                    double along = (k - (c.columns() - 1) / 2.0) * 9, across = row * 6, mx = c.x() + cos * along - sin * across, mz = c.z() + sin * along + cos * across;
                    long cx = (long) Math.floor(mx), cz = (long) Math.floor(mz);
                    if (cx + 14 < vx || cx - 14 > vx + 16 || cz + 14 < vz || cz - 14 > vz + 16) continue;
                    double stands = stands(c, k, row);
                    boolean whole = stands > 0.6;
                    int top = whole ? SEA_HEAD : stands < 0.25 ? AbyssMap.SEA_Y - 30 + (int) (stands * 80) : AbyssMap.SEA_Y + 2 + (int) (stands * 14);
                    for (int dx = -3; dx <= 3; dx++)
                        for (int dz = -3; dz <= 3; dz++) {
                            int out = Math.max(Math.abs(dx), Math.abs(dz)), corner = Math.abs(dx) + Math.abs(dz);
                            for (int y = AbyssMap.SEABED_Y + 1; y <= top; y++) {
                                int up = y - AbyssMap.SEABED_Y, down = top - y;
                                // Round in the shaft, square in its foot, and spreading by steps to its head.
                                boolean foot = up < 5 || up < 8 && out < 3, head = whole && (down == 0 || down == 1 && out < 3);
                                boolean band = whole && down == 3 || up == 9;
                                if (!(foot || head || corner <= 2 || band && corner <= 3 && out < 3)) {
                                    if (whole && (down == 1 && out == 3 || down == 2 && out == 2)) step(cx + dx, y, cz + dz, dx, dz, true);
                                    continue;
                                }
                                if (!whole && y > top - 5 && AbyssMap.noise(c.hash() + k, dx / 1.7 + 9, dz / 1.7 + row * 5) * 5 < y - (top - 5)) continue;
                                put(cx + dx, y, cz + dz, head || band ? dark : hash(cx + dx, y, cz + dz, 9) < 0.2 ? rough : brick);
                            }
                        }
                    if (!whole) continue;
                    // The beam to the next, or as much as didn't fall with it.
                    boolean on = stands(c, k + 1, row) > 0.6, back = stands(c, k - 1, row) > 0.6;
                    double from = back ? 0 : -2.5, to = on ? 9 : 2.5 + 2 * AbyssMap.unit(AbyssMap.mix(c.hash(), k, row, 2), 0);
                    for (int dx = -12; dx <= 12; dx++)
                        for (int dz = -12; dz <= 12; dz++) {
                            double u = cx + dx + 0.5 - mx, v = cz + dz + 0.5 - mz, a = u * cos + v * sin, s = Math.abs(v * cos - u * sin);
                            if (a < from || a > to || s > 2.3) continue;
                            if (s < 1.6) {
                                put(cx + dx, top + 1, cz + dz, hash(cx + dx, 1, cz + dz, 9) < 0.2 ? rough : brick);
                                if (on || a < to - 1) put(cx + dx, top + 2, cz + dz, dark);
                            }
                            if (on || a < to - 2) put(cx + dx, top + 3, cz + dz, AbyssSites.block("marahstone_slab"));
                        }
                    if (on) {
                        long lx = (long) Math.floor(mx + cos * 4.5), lz = (long) Math.floor(mz + sin * 4.5);
                        put(lx, top, lz, AbyssSites.block("marahstone_wall"));
                        put(lx, top - 1, lz, AbyssBlocks.MARAH_LAMP.get().defaultBlockState());
                    }
                }
        }

        /** One of a square of steps that rise toward the middle, or hang upside down from it. */
        private void step(long x, int y, long z, int dx, int dz, boolean hangs) {
            boolean alongX = Math.abs(dx) >= Math.abs(dz);
            net.minecraft.core.Direction in = alongX ? dx > 0 ? net.minecraft.core.Direction.WEST : net.minecraft.core.Direction.EAST : dz > 0 ? net.minecraft.core.Direction.NORTH : net.minecraft.core.Direction.SOUTH;
            BlockState b = AbyssSites.block("marahstone_stairs").setValue(net.minecraft.world.level.block.StairBlock.FACING, in)
                    .setValue(net.minecraft.world.level.block.StairBlock.HALF, hangs ? net.minecraft.world.level.block.state.properties.Half.TOP : net.minecraft.world.level.block.state.properties.Half.BOTTOM);
            if (Math.abs(dx) == Math.abs(dz)) b = b.setValue(net.minecraft.world.level.block.StairBlock.SHAPE, in.getClockWise().getStepZ() == -Integer.signum(dz) ? net.minecraft.world.level.block.state.properties.StairsShape.OUTER_RIGHT : net.minecraft.world.level.block.state.properties.StairsShape.OUTER_LEFT);
            put(x, y, z, b);
        }

        // ---- Islands ----

        /** Every column of an island in this chunk. */
        interface Column {
            void at(long x, long z, int hi, int lo, double noise);
        }

        void columns(Island i, Column each) {
            Land land = lands.computeIfAbsent(i, q -> new Land(new int[256][], new double[256]));
            boolean first = !land.known;
            for (int n = 0; n < 256; n++) {
                long x = vx + (n >> 4), z = vz + (n & 15);
                if (first && (land.columns[n] = AbyssMap.column(i, x + 0.5, z + 0.5)) != null) land.noise[n] = AbyssMap.noise(i.hash() + 7, x / 9.0, z / 9.0);
                int[] c = land.columns[n];
                if (c != null) each.at(x, z, c[0], c[1], land.noise[n]);
            }
            land.known = true;
        }

        /** What an island has in this chunk. It's gone over four or five times, and there may be forty islands over each other. */
        private static final class Land {
            final int[][] columns;
            final double[] noise;
            boolean known;

            Land(int[][] columns, double[] noise) {
                this.columns = columns;
                this.noise = noise;
            }
        }

        private final java.util.Map<Island, Land> lands = new java.util.IdentityHashMap<>();

        /** Whether a column of an island stands open on a side, further down than a step or two, or further up from underneath. */
        private static boolean side(Island i, long x, long z, int hi, int lo) {
            for (int[] at : BESIDE) {
                int[] c = AbyssMap.column(i, x + at[0] + 0.5, z + at[1] + 0.5);
                if (c == null || c[0] < hi - 4 || c[1] > lo + 4) return true;
            }
            return false;
        }

        private static final int[][] BESIDE = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

        /** Whether an island's land, and so far past the end of it, comes into this chunk. */
        boolean near(Island i, double past) {
            double dx = Math.max(0, Math.max(vx - i.x(), i.x() - vx - 16)), dz = Math.max(0, Math.max(vz - i.z(), i.z() - vz - 16)), r = i.r() * 1.3 + past;
            return dx * dx + dz * dz <= r * r;
        }

        private void land(Island i) {
            if (!near(i, 3)) return;
            if (slab == AbyssMap.KETER) {
                columns(i, (x, z, hi, lo, n) -> {
                    for (int y = lo; y <= hi; y++) put(x, y, z, AbyssBlocks.CROWNSTONE.get().defaultBlockState());
                    ash(i, x, z, hi, n);
                });
                cornices(i);
            } else if (slab == AbyssMap.BINAH) {
                BlockState stone = AbyssBlocks.NIGHTSTONE.get().defaultBlockState(), sand = AbyssBlocks.BLACK_SAND.get().defaultBlockState(), weeping = Blocks.CRYING_OBSIDIAN.defaultBlockState();
                boolean weeps = i.kind() == Kind.WEEPING;
                columns(i, (x, z, hi, lo, n) -> {
                    int deep = weeps ? 0 : 1 + (int) (n * 3.4);
                    // It weeps on the outside. Through and through it was thousands of lights to a chunk, and nobody saw them.
                    boolean side = weeps && side(i, x, z, hi, lo);
                    for (int y = lo; y <= hi; y++) {
                        BlockState s = y > hi - deep && y > lo ? sand : stone;
                        if (weeps && (side || y > hi - 4 || y < lo + 4)) {
                            double vein = AbyssMap.noise(i.hash() + 11, (x + y * 0.6) / 8.0, (z - y * 0.6) / 8.0);
                            if (Math.abs(vein - 0.5) < 0.035) s = weeping;
                        }
                        put(x, y, z, s);
                    }
                });
            } else if (slab == AbyssMap.CHESED) chesed(i);
            else if (slab == AbyssMap.GEVURAH) gevurah(i);
            else if (slab == AbyssMap.TIFERET) tiferet(i);
            else if (slab == AbyssMap.NETZACH) netzach(i);
            else if (slab == AbyssMap.YESOD) YesodLand.island(this, i);
            else if (slab == AbyssMap.DAAT) {
                // Round a tree that's there, so is the island (AL, 31 December: "the whole island should be tangible for just that island").
                boolean sure = Eden.real(i) != null, pale = i.country() == Countries.KETER_DRIFTS || i.country() == Countries.TIFERET_BLACK, dark = i.country() == Countries.BINAH_WEEPING;
                BlockState stone = (sure ? AbyssBlocks.SURE_STONE : pale ? AbyssBlocks.DOUBT_PALE : dark ? AbyssBlocks.DOUBT_DARK : AbyssBlocks.DOUBT_STONE).get().defaultBlockState(), earth = (sure ? AbyssBlocks.SURE_EARTH : pale ? AbyssBlocks.DOUBT_PALE : dark ? AbyssBlocks.DOUBT_DARK : AbyssBlocks.DOUBT_EARTH).get().defaultBlockState();
                columns(i, (x, z, hi, lo, n) -> {
                    for (int y = lo; y <= hi; y++) put(x, y, z, y > hi - 1 - (int) (n * 2) ? earth : stone);
                });
            }
            else {
                BlockState stone = (i.scorched() ? AbyssBlocks.SCORCHED_SAGESTONE : AbyssBlocks.SAGESTONE).get().defaultBlockState(), starry = AbyssBlocks.STARRY_SAGESTONE.get().defaultBlockState();
                boolean field = i.kind() == Kind.STARFIELD;
                columns(i, (x, z, hi, lo, n) -> {
                    int dust = i.scorched() || i.form() == AbyssMap.Form.SLICE || i.form() == AbyssMap.Form.LENS ? 0 : 1 + (int) (n * 2.99);
                    for (int y = lo; y <= hi; y++) {
                        BlockState s = stone;
                        if (y > hi - dust && y > lo) s = AbyssBlocks.STAR_DUST.get().defaultBlockState();
                        else if (!i.scorched()) {
                            // Thin veins of specks; a starfield is full of them.
                            double vein = AbyssMap.noise(i.hash() + 11, (x + y * 0.7) / 7.0, (z - y * 0.7) / 7.0);
                            if (field ? hash(x, y, z, 3) < 0.4 : Math.abs(vein - 0.5) < 0.03 && hash(x, y, z, 3) < 0.6) s = starry;
                        } else if (y == hi && AbyssMap.noise(i.hash() + 13, x / 5.0, z / 5.0) > 0.66) s = AbyssBlocks.STAR_GLASS.get().defaultBlockState();
                        put(x, y, z, s);
                    }
                    if (field && hash(x, hi, z, 4) < 0.12) put(x, hi, z, starry);
                });
            }
        }

        /** Chesed's ground: mercystone under loam and moss, frozen over on the ice islands, blasted bare on the scarred ones. */
        private void chesed(Island i) {
            BlockState stone = AbyssBlocks.MERCYSTONE.get().defaultBlockState(), loam = AbyssBlocks.DARK_LOAM.get().defaultBlockState(), moss = AbyssBlocks.DEW_MOSS.get().defaultBlockState();
            boolean ice = i.kind() == Kind.ICE, scar = i.kind() == Kind.SCAR, weeps = i.kind() == Kind.RAIN || i.kind() == Kind.THUNDER;
            columns(i, (x, z, hi, lo, n) -> {
                int deep = scar ? 0 : 2 + (int) (n * 2.5);
                double green = AbyssMap.noise(i.hash() + 17, x / 7.0, z / 7.0), glass = AbyssMap.noise(i.hash() + 19, x / 4.0, z / 4.0);
                for (int y = lo; y <= hi; y++) {
                    BlockState s = stone;
                    if (y > hi - deep && y > lo) s = ice ? y == hi ? Blocks.SNOW_BLOCK.defaultBlockState() : Blocks.PACKED_ICE.defaultBlockState() : y == hi && green > 0.42 ? moss : loam;
                    else if (scar && y >= hi - 1 && glass > 0.6) s = AbyssBlocks.FULGURITE.get().defaultBlockState();
                    else if (weeps && y < lo + 2 && green > 0.35) s = moss;
                    put(x, y, z, s);
                }
                // The underside drips: moss and stone hang from it, and the rain starts there.
                if (weeps && hi - lo > 3 && hash(x, 0, z, 14) < 0.16) for (int k = 1, m = 1 + (int) (hash(x, 1, z, 14) * 4); k <= m; k++) put(x, lo - k, z, stone);
            });
        }

        /** Tiferet's ground: white marble with gold in it, and a short gold moss wherever it can hold on. */
        private void tiferet(Island i) {
            BlockState marble = AbyssBlocks.GILT_MARBLE.get().defaultBlockState(), moss = AbyssBlocks.SUN_MOSS.get().defaultBlockState(), gold = AbyssBlocks.GILT_MARBLE_GOLD_ORE.get().defaultBlockState(), fools = AbyssBlocks.FOOLS_GOLD_ORE.get().defaultBlockState();
            boolean grove = i.kind() == Kind.GROVE;
            // Whole veins are one or the other, so a miner can learn which is which.
            boolean liar = AbyssMap.unit(i.hash(), 51) < 0.35;
            columns(i, (x, z, hi, lo, n) -> {
                double green = AbyssMap.noise(i.hash() + 17, x / 8.0, z / 8.0);
                for (int y = lo; y <= hi; y++) {
                    BlockState s = y > hi - 1 && y > lo && green > (grove ? 0.2 : 0.47) ? moss : marble;
                    if (s == marble) {
                        double vein = AbyssMap.noise(i.hash() + 11, (x + y * 0.7) / 6.0, (z - y * 0.7) / 6.0), other = AbyssMap.noise(i.hash() + 12, (x - y * 0.5) / 5.0, (z + y * 0.8) / 5.0);
                        if (Math.abs(vein - 0.5) < 0.05 && Math.abs(other - 0.5) < 0.14) s = liar ? fools : gold;
                    }
                    put(x, y, z, s);
                }
            });
        }

        /** Netzach's ground: grey-green travertine under withered soil and dry moss, with copper and emerald in it. */
        private void netzach(Island i) {
            BlockState stone = AbyssBlocks.TRAVERTINE.get().defaultBlockState(), moss = AbyssBlocks.DRY_MOSS.get().defaultBlockState(), soil = AbyssBlocks.WITHERED_SOIL.get().defaultBlockState(),
                    copper = AbyssBlocks.TRAVERTINE_COPPER_ORE.get().defaultBlockState(), emerald = AbyssBlocks.TRAVERTINE_EMERALD_ORE.get().defaultBlockState();
            columns(i, (x, z, hi, lo, n) -> {
                double green = AbyssMap.noise(i.hash() + 17, x / 7.0, z / 7.0);
                int deep = 2 + (int) (n * 2.5);
                for (int y = lo; y <= hi; y++) {
                    BlockState s = stone;
                    if (y > hi - deep && y > lo) s = y == hi ? green > 0.24 ? moss : soil : soil;
                    else {
                        double vein = AbyssMap.noise(i.hash() + 11, (x + y * 0.7) / 6.0, (z - y * 0.7) / 6.0), other = AbyssMap.noise(i.hash() + 12, (x - y * 0.5) / 5.0, (z + y * 0.8) / 5.0);
                        if (Math.abs(vein - 0.5) < 0.05 && Math.abs(other - 0.5) < 0.13) s = copper;
                        else if (Math.abs(vein - 0.3) < 0.03 && Math.abs(other - 0.5) < 0.07) s = emerald;
                    }
                    put(x, y, z, s);
                }
            });
        }

        /** Dead vine over the edges of an island, in curtains, long enough here and there to reach the next one down. */
        private void curtains(Island i) {
            BlockState vine = AbyssBlocks.DEAD_VINE.get().defaultBlockState();
            for (long x = vx; x < vx + 16; x++)
                for (long z = vz; z < vz + 16; z++) {
                    double dx = x + 0.5 - i.x(), dz = z + 0.5 - i.z(), d = AbyssMap.hypot(dx, dz);
                    if (d > i.r() * 1.3 + 3) continue;
                    int[] own = AbyssMap.column(i, x + 0.5, z + 0.5);
                    if (own != null) {
                        // A few threads from the underside.
                        if (hash(x, own[1], z, 7) < 0.02) for (int y = own[1] - 1, end = y - 3 - (int) (hash(x, 0, z, 8) * 22); y > end && get(x, y, z).isAir(); y--) put(x, y, z, vine);
                        continue;
                    }
                    double thick = AbyssMap.noise(i.hash() + 33, dx / i.r() * 2.4 + 20, dz / i.r() * 2.4 + 20);
                    if (thick < 0.52 || hash(x, 3, z, 7) > 0.35 + thick * 0.6) continue;
                    int[] by = null;
                    for (int[] at : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                        int[] c = AbyssMap.column(i, x + at[0] + 0.5, z + at[1] + 0.5);
                        if (c != null && (by == null || c[0] > by[0])) by = c;
                    }
                    if (by == null) continue;
                    double far = AbyssMap.noise(i.hash() + 34, x / 4.0, z / 4.0);
                    int end = by[1] - 4 - (int) (far * far * 80);
                    for (int y = by[0]; y > end && y > Slabs.landMinY(slab) - 60 && get(x, y, z).isAir(); y--) put(x, y, z, vine);
                }
        }

        /** Webs from island to island, so that nobody dives through the whole floor. */
        private boolean byTrunk(long x, int y, long z) {
            AbyssMap.Trunk t = map.trunk(slab, y, x + 0.5, z + 0.5, 40);
            return t != null && AbyssMap.hypot(t.x() - x - 0.5, t.z() - z - 0.5) < t.r() + 10;
        }

        private void webs() {
            BlockState web = AbyssBlocks.STRUNG_WEB.get().defaultBlockState();
            for (Webs.Span w : Webs.over(map, vx, vz, vx + 15, vz + 15, Slabs.landMinY(slab) - 40, Slabs.LAND_MAX_Y + 40))
                for (long x = vx; x < vx + 16; x++) for (long z = vz; z < vz + 16; z++) {
                    int y = w.at(x + 0.5, z + 0.5);
                    // None close round a trunk: whoever keeps by the wood on the way down meets nothing.
                    if (y != Webs.NONE && get(x, y, z).isAir() && !byTrunk(x, y, z)) put(x, y, z, web);
                }
        }

        /** Somebody who is always in the same place: the Queen of a bower, or the girl in the wheat. */
        void someone(String who, long x, int y, long z, float yaw) {
            if (!inside(x, z)) return;
            CompoundTag tag = new CompoundTag();
            tag.putString("id", DarkTorchMod.MODID + ":" + who);
            tag.store("Pos", net.minecraft.world.phys.Vec3.CODEC, new net.minecraft.world.phys.Vec3(x - vx + x0 + 0.5, y, z - vz + z0 + 0.5));
            tag.store("Rotation", net.minecraft.world.phys.Vec2.CODEC, new net.minecraft.world.phys.Vec2(yaw, 0));
            entity(tag);
        }

        /** Something that lives in a wall, on top of the block under it. */
        void shulker(long x, int y, long z, boolean black) {
            if (!inside(x, z)) return;
            CompoundTag tag = new CompoundTag();
            tag.putString("id", "minecraft:shulker");
            tag.store("Pos", net.minecraft.world.phys.Vec3.CODEC, new net.minecraft.world.phys.Vec3(x - vx + x0 + 0.5, y, z - vz + z0 + 0.5));
            tag.putByte("Color", (byte) (black ? net.minecraft.world.item.DyeColor.BLACK : net.minecraft.world.item.DyeColor.WHITE).getId());
            tag.putBoolean("PersistenceRequired", true);
            entity(tag);
        }

        /** Gevurah's ground: red wrathstone under cinders; netherrack where there's lava, soul sand on the flats, and where it's bare, cracked stone, grit and cinders run into each other. */
        private void gevurah(Island i) {
            BlockState stone = AbyssBlocks.WRATHSTONE.get().defaultBlockState(), cinders = AbyssBlocks.CINDERS.get().defaultBlockState(), rack = Blocks.NETHERRACK.defaultBlockState(),
                    crust = AbyssBlocks.BRIMSTONE.get().defaultBlockState(), sand = Blocks.SOUL_SAND.defaultBlockState(), soil = Blocks.SOUL_SOIL.defaultBlockState(), slag = AbyssBlocks.SLAG.get().defaultBlockState(),
                    cracked = AbyssBlocks.CRACKED_WRATHSTONE.get().defaultBlockState(), grit = AbyssBlocks.WRATH_GRIT.get().defaultBlockState();
            double pool = AbyssMap.lava(i);
            boolean hot = i.kind() == Kind.CINDER || i.kind() == Kind.VENT;
            columns(i, (x, z, hi, lo, n) -> {
                double patch = AbyssMap.noise(i.hash() + 17, x / 6.0, z / 6.0), d = AbyssMap.hypot(x + 0.5 - i.x(), z + 0.5 - i.z());
                int deep = i.kind() == Kind.SOUL ? 3 : 1 + (int) (n * 2);
                // Broad drifts of grit and cinders, with cracked ground showing between them. The edges of each are ragged.
                double broad = AbyssMap.noise(i.hash() + 18, x / 15.0, z / 15.0) + (hash(x, 2, z, 14) - 0.5) * 0.12, fine = AbyssMap.noise(i.hash() + 19, x / 4.0, z / 4.0);
                BlockState bare = broad > 0.62 ? patch > 0.55 ? cinders : grit : broad < 0.36 ? patch > 0.4 ? cinders : cracked : fine > 0.66 ? cracked : fine < 0.27 ? grit : stone;
                // Hot ground is netherrack where it's freshest, with the same drifts and cracks over it.
                BlockState baked = broad > 0.55 ? patch > 0.55 ? grit : cinders : broad < 0.38 ? patch > 0.55 ? slag : cracked : fine > 0.68 ? cracked : fine < 0.27 ? cinders : rack;
                boolean burnt = pool > 0 && d < pool + 2.2 + patch * 3.4;
                for (int y = lo; y <= hi; y++) {
                    BlockState s = stone;
                    if (y > hi - deep && y > lo + 1) s = i.kind() == Kind.SOUL ? patch > 0.5 ? sand : soil : hot ? baked : i.kind() == Kind.SLAG ? slag : bare;
                    if (burnt && y >= hi - 1 && y > lo) s = crust;
                    put(x, y, z, s);
                }
                if (hi - lo > 4 && AbyssMap.noise(i.hash() + 23, x / 3.0, z / 3.0) > 0.84) for (int k = 1; k <= 1 + (int) (hash(x, 1, z, 14) * 3); k++) put(x, lo - k, z, Blocks.GLOWSTONE.defaultBlockState());
            });
        }

        double hash(long x, int y, long z, int n) {
            return AbyssMap.unit(AbyssMap.mix(map.seed(), x, y, z), n);
        }

        /** How deep ash lies here, in eighths of a block. */
        private int drift(Island i, long x, long z, double n) {
            double d = AbyssMap.hypot(x + 0.5 - i.x(), z + 0.5 - i.z());
            if (i.form().odd()) return Oddities.ash(i, x, z, n);
            if (i.kind() == Kind.POOL && d < 8) return 0;
            if (i.kind() == Kind.ARRIVAL && d < 5) return 0;
            double deep = CountryLand.ash(i.country(), n * n * 7 - 0.1), level = i.find() >= 0 ? 0 : AbyssMap.flat(i), clear = Spots.clear(i, x + 0.5, z + 0.5);
            // Round anything built, only a dusting: enough to half bury a step.
            if (level > 0) deep = 0.15 + n * 0.5 + Math.max(0, deep - 0.6) * Math.clamp((d - level) / 6, 0, 1);
            if (clear < 6) deep = Math.min(deep, 0.15 + n * 0.5 + Math.max(0, deep - 0.6) * Math.clamp(clear / 6, 0, 1));
            if (Spots.path(i, x + 0.5, z + 0.5)) deep = Math.min(deep, 0.1 + n * 0.2);
            // Something small lies on one even layer, the same that's drawn under it, so that it has no plate round it and no pit.
            double small = Spots.clearOfSmall(i, x + 0.5, z + 0.5);
            if (small < 4) deep = 0.125 + (deep - 0.125) * Math.clamp((small - 1) / 3, 0, 1);
            return (int) Math.max(0, Math.round(deep * 8));
        }

        private void ash(Island i, long x, long z, int hi, double n) {
            int deep = drift(i, x, z, n);
            if (deep == 0) return;
            int full = deep / 8, over = deep % 8;
            BlockState ash = AbyssBlocks.PALE_ASH.get().defaultBlockState();
            for (int k = 1; k <= full; k++) put(x, hi + k, z, full >= 3 && k <= full - 2 ? AbyssBlocks.PACKED_ASH.get().defaultBlockState() : ash);
            int y = hi + full;
            if (over > 0) put(x, ++y, z, ash = ash.setValue(PaleAshBlock.LAYERS, over));
            if (y > hi && trail(i, x, z)) {
                double a = trailing(i);
                put(x, y, z, PaleAshBlock.printed(ash, PaleAshBlock.Print.OLD, Math.cos(a), Math.sin(a)));
            }
        }

        /** Trails that aren't yours: on some islets, one line of prints that wavers across the ash and stops at the edge. This is which way it goes. */
        private double trailing(Island i) {
            return i.form().odd() ? OddShapes.turn(i.hash()) : i.kind() == Kind.ARRIVAL ? toCrown(i) : AbyssMap.unit(i.hash(), 41) * Math.PI * 2;
        }

        private boolean trail(Island i, long x, long z) {
            if (i.form().odd()) return Oddities.trod(i, x, z);
            boolean arrival = i.kind() == Kind.ARRIVAL;
            if (!arrival && AbyssMap.unit(i.hash(), 40) > 0.3) return false;
            double a = trailing(i), dx = x + 0.5 - i.x(), dz = z + 0.5 - i.z();
            double along = dx * Math.cos(a) + dz * Math.sin(a), side = -dx * Math.sin(a) + dz * Math.cos(a);
            if (arrival && along < 4) return false;
            double line = (AbyssMap.noise(i.hash() + 21, along / 9, 0) - 0.5) * 7;
            return Math.abs(side - line) < 0.75 && Math.floorMod((long) Math.floor(along * 0.9), 2) == 0;
        }

        private double crownwards = Double.NaN;

        /** The way from the arrival islet to the nearest crown of the Tree, which is how a new arrival faces. */
        private double toCrown(Island i) {
            if (Double.isNaN(crownwards)) {
                double[] c = map.nearestCrown(i.x(), i.z());
                crownwards = Math.atan2(c[2] - i.z(), c[0] - i.x());
            }
            return crownwards;
        }

        /** Whoever made the arrival islet's trail is still at the end of it, on the brink, facing out over the drop. */
        private void lookout(Island i) {
            if (i.kind() != Kind.ARRIVAL) return;
            double a = toCrown(i), d = 6;
            while (d < i.r() * 1.4 && AbyssMap.column(i, i.x() + Math.cos(a) * (d + 2.5), i.z() + Math.sin(a) * (d + 2.5)) != null) d++;
            double side = (AbyssMap.noise(i.hash() + 21, d / 9, 0) - 0.5) * 7;
            long x = (long) Math.floor(i.x() + Math.cos(a) * d - Math.sin(a) * side), z = (long) Math.floor(i.z() + Math.sin(a) * d + Math.cos(a) * side);
            int[] c = AbyssMap.column(i, x + 0.5, z + 0.5);
            if (c == null || !inside(x, z)) return;
            int y = c[0] + 10;
            while (y > c[0] && get(x, y, z).isAir()) y--;
            put(x, y, z, AbyssBlocks.PACKED_ASH.get().defaultBlockState());
            BlockState cast = AbyssBlocks.ASH_CAST.get().defaultBlockState().setValue(AshCastBlock.FACING, Direction.fromYRot(Math.toDegrees(a) - 90));
            put(x, y + 1, z, cast);
            put(x, y + 2, z, cast.setValue(AshCastBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
        }

        /** Ash that drifted out past the rim and has nothing under it. */
        private void cornices(Island i) {
            if (i.kind() == Kind.ARRIVAL || i.form().odd()) return;
            for (long x = vx; x < vx + 16; x++)
                for (long z = vz; z < vz + 16; z++) {
                    double dx = x + 0.5 - i.x(), dz = z + 0.5 - i.z(), d = AbyssMap.hypot(dx, dz);
                    if (d < i.r() * 0.6 || d > i.r() * 1.3 + 3 || AbyssMap.noise(i.hash() + 31, dx / i.r() * 3 + 9, dz / i.r() * 3 + 9) < 0.62) continue;
                    if (AbyssMap.column(i, x + 0.5, z + 0.5) != null) continue;
                    double k = (d - 1.6) / d;
                    int[] c = AbyssMap.column(i, i.x() + dx * k, i.z() + dz * k);
                    if (c != null && get(x, c[0] + 1, z).isAir()) put(x, c[0] + 1, z, AbyssBlocks.PALE_ASH.get().defaultBlockState());
                }
        }

        // ---- Halo shards and wheels ----

        /** Visits every block of a ring's arc in this chunk: offset across the band, distance out from its middle line, and angle. */
        private interface Ring {
            void at(long x, int y, long z, double across, double out, double angle);
        }

        private void ring(Arc a, double width, double depth, Ring each) {
            double reach = a.r() + depth + 1, half = Math.max(width, depth) / 2 + 1;
            // The ring's own bounds on each axis, much tighter than a ball for a tilted ring.
            double ey = reach * AbyssMap.hypot(a.u()[1], a.v()[1]) + half, ex = reach * AbyssMap.hypot(a.u()[0], a.v()[0]) + half, ez = reach * AbyssMap.hypot(a.u()[2], a.v()[2]) + half;
            int y0 = (int) Math.max(Slabs.MIN_Y, Math.floor(a.y() - ey)), y1 = (int) Math.min(Slabs.MAX_Y, Math.ceil(a.y() + ey));
            for (long x = Math.max(vx, (long) (a.x() - ex)); x < vx + 16 && x <= a.x() + ex; x++)
                for (long z = Math.max(vz, (long) (a.z() - ez)); z < vz + 16 && z <= a.z() + ez; z++)
                    for (int y = y0; y <= y1; y++) {
                        double px = x + 0.5 - a.x(), py = y + 0.5 - a.y(), pz = z + 0.5 - a.z();
                        double h = px * a.n()[0] + py * a.n()[1] + pz * a.n()[2];
                        if (Math.abs(h) > width / 2) continue;
                        double u = px * a.u()[0] + py * a.u()[1] + pz * a.u()[2], v = px * a.v()[0] + py * a.v()[1] + pz * a.v()[2];
                        double out = Math.sqrt(u * u + v * v) - a.r();
                        if (Math.abs(out) > depth / 2) continue;
                        double angle = Math.atan2(v, u);
                        if (angle < Math.min(0, a.from())) angle += Math.PI * 2;
                        // Broken ends are jagged: the arc stops at a different place in each part of the band.
                        double ragged = (AbyssMap.noise(a.hash() + 1, h * 0.7 + 50, out * 0.7 + 50) - 0.5) * 9 / a.r();
                        if (angle < a.from() + ragged || angle > a.to() + ragged) continue;
                        each.at(x, y, z, h, out, angle);
                    }
        }

        private void shard(Arc a) {
            BlockState stone = AbyssBlocks.HALO_STONE.get().defaultBlockState(), script = AbyssBlocks.INSCRIBED_HALO_STONE.get().defaultBlockState();
            ring(a, a.thick(), a.thick() * 0.75 + 0.6, (x, y, z, h, out, angle) -> put(x, y, z, out < -(a.thick() * 0.75 + 0.6) / 2 + 1.05 ? script : stone));
            if (a.crowned()) crown(a);
        }

        /** The Hollow Crown, left on a shard's broken upper tip. */
        private void crown(Arc a) {
            double[] at = a.upperTip();
            long x = (long) Math.floor(at[0]), z = (long) Math.floor(at[2]);
            if (!inside(x, z)) return;
            int y = (int) Math.floor(at[1]) + 12;
            while (y > at[1] - 12 && get(x, y, z).isAir()) y--;
            if (!get(x, y, z).isSolidRender()) return;
            CompoundTag frame = new CompoundTag();
            frame.putString("id", "minecraft:item_frame");
            int rx = (int) (x - vx) + x0, rz = (int) (z - vz) + z0;
            frame.store("Pos", net.minecraft.world.phys.Vec3.CODEC, new net.minecraft.world.phys.Vec3(rx + 0.5, y + 1.03, rz + 0.5));
            frame.store("block_pos", net.minecraft.core.BlockPos.CODEC, new net.minecraft.core.BlockPos(rx, y + 1, rz));
            frame.store("Facing", Direction.LEGACY_ID_CODEC, Direction.UP);
            frame.putBoolean("Invisible", true);
            frame.store("Item", net.minecraft.world.item.ItemStack.CODEC, new net.minecraft.world.item.ItemStack(darktorch.relic.Relics.HOLLOW_CROWN.get()));
            ((net.minecraft.world.level.chunk.ProtoChunk) chunk).addEntity(frame);
        }

        private void wheel(AbyssMap.Wheel w) {
            for (Arc a : new Arc[] {w.a(), w.b()}) {
                // A nest's fighting ring is 4 wide on top, with its eyes only on the band's two faces.
                boolean wide = w.nest() && a == w.a();
                double depth = wide ? AbyssMap.NEST_BAND : 2.6, face = wide ? depth / 2 - 0.8 : 0.1;
                ring(a, a.thick(), depth, (x, y, z, h, out, angle) -> {
                    if (Math.abs(out) > face && Math.abs(h) < 0.55 && Math.floorMod((long) Math.floor(angle * a.r()), 5) == 0) {
                        double[] o = {x + 0.5 - a.x(), y + 0.5 - a.y(), z + 0.5 - a.z()};
                        Direction facing = Direction.getApproximateNearest(o[0], o[1], o[2]);
                        // Eyes look out of the rim and in at the hub.
                        if (out < 0) facing = facing.getOpposite();
                        boolean open = AbyssMap.unit(AbyssMap.mix(a.hash(), (long) Math.floor(angle * a.r() / 5), out > 0 ? 1 : 2, 1), 0) < 0.34;
                        BlockState eye = AbyssBlocks.WHEEL_EYE.get().defaultBlockState().setValue(WheelEyeBlock.FACING, facing).setValue(WheelEyeBlock.OPEN, open);
                        if (open) put(x, y, z, eye, "darktorch:wheel_eye", t -> {});
                        else put(x, y, z, eye);
                    } else put(x, y, z, AbyssBlocks.WHEELWORK.get().defaultBlockState());
                });
            }
            if (w.nest()) nest(w);
            // The hub: a small platform where the axle passes through the middle.
            long hx = (long) Math.floor(w.x()), hz = (long) Math.floor(w.z());
            int hy = (int) Math.floor(w.y());
            if (Math.abs(hx - vx - 8) > 60 || Math.abs(hz - vz - 8) > 60) return;
            for (double s = -w.a().r(); s <= w.a().r(); s += 0.4)
                put((long) Math.floor(w.x() + w.axle()[0] * s), (int) Math.floor(w.y() + w.axle()[1] * s) - 1, (long) Math.floor(w.z() + w.axle()[2] * s), AbyssBlocks.WHEELWORK.get().defaultBlockState());
            for (int dx = -3; dx <= 3; dx++)
                for (int dz = -3; dz <= 3; dz++) {
                    if (dx * dx + dz * dz > 11) continue;
                    put(hx + dx, hy - 1, hz + dz, AbyssBlocks.WHEELWORK.get().defaultBlockState());
                    for (int k = 0; k < 3; k++) put(hx + dx, hy + k, hz + dz, AIR);
                }
            // On a nest the middle platform and its beam stay, as scenery and a way across, and the chest is at the hub.
            if (!w.nest()) chest(hx, hy, hz, Direction.NORTH, "chokmah_wheel");
        }

        /** A Greater Ophan's nest: the hub, its lidded chest, the Warding Eyes' stalks, and the Ophan asleep over it. */
        private void nest(AbyssMap.Wheel w) {
            darktorch.abyss.OphanNest.Layout n = darktorch.abyss.OphanNest.of(w.a());
            if (Math.abs(n.x() - vx - 8) > 40 || Math.abs(n.z() - vz - 8) > 40) return;
            darktorch.abyss.OphanNest.lay(n, this::put);
            chest(n.x(), n.y() + 1, n.z(), Direction.NORTH, "chokmah_nest");
            if (!inside(n.x(), n.z())) return;
            // The generator's columns sit at an offset from the real world's; everything the Ophan keeps is in real places.
            long dx = x0 - vx, dz = z0 - vz;
            CompoundTag e = new CompoundTag();
            e.putString("id", "darktorch:greater_ophan");
            e.store("Pos", net.minecraft.world.phys.Vec3.CODEC, new net.minecraft.world.phys.Vec3(n.x() + dx + 0.5, n.y() + 1 + darktorch.abyss.mob.GreaterOphan.HOVER, n.z() + dz + 0.5));
            e.store("Home", net.minecraft.core.BlockPos.CODEC, new net.minecraft.core.BlockPos((int) (n.x() + dx), n.y() + 1, (int) (n.z() + dz)));
            e.store("Middle", net.minecraft.world.phys.Vec3.CODEC, new net.minecraft.world.phys.Vec3(w.x() + dx, w.y(), w.z() + dz));
            e.store("Normal", net.minecraft.world.phys.Vec3.CODEC, new net.minecraft.world.phys.Vec3(w.a().n()[0], w.a().n()[1], w.a().n()[2]));
            e.putDouble("Radius", w.a().r());
            java.util.List<net.minecraft.core.BlockPos> spots = new java.util.ArrayList<>();
            for (long[] s : n.spots()) spots.add(new net.minecraft.core.BlockPos((int) (s[0] + dx), (int) s[1], (int) (s[2] + dz)));
            e.store("Spots", net.minecraft.core.BlockPos.CODEC.listOf(), spots);
            e.putInt("Pair", (int) Math.floorMod(w.hash() >>> 9, 6L));
            ((net.minecraft.world.level.chunk.ProtoChunk) chunk).addEntity(e);
        }

        // ---- The Tree ----

        /** 1 at the heart of a veil, 0 more than 32 blocks into the ramps: where a trunk's bark can be climbed. */
        static boolean veilbark(int slab, int y) {
            return Slabs.fromSeam(slab, y) <= Slabs.CORE_HALF + 32;
        }

        private void wood(AbyssMap.Wood w) {
            double ya = Slabs.yAt(slab, 0) - w.d0(), yb = Slabs.yAt(slab, 0) - w.d1();
            double grow = Math.max(w.r0(), w.r1()) * 1.12 + 1;
            int y0 = (int) Math.max(Slabs.downAt(slab) - 40, Math.floor(Math.min(ya, yb) - grow)), y1 = (int) Math.min(Slabs.MAX_Y, Math.ceil(Math.max(ya, yb) + grow));
            double ax = w.x1() - w.x0(), ay = yb - ya, az = w.z1() - w.z0(), len2 = ax * ax + ay * ay + az * az;
            Direction.Axis axis = Math.abs(ay) >= Math.abs(ax) && Math.abs(ay) >= Math.abs(az) ? Direction.Axis.Y : Math.abs(ax) >= Math.abs(az) ? Direction.Axis.X : Direction.Axis.Z;
            for (long x = Math.max(vx, (long) Math.floor(Math.min(w.x0(), w.x1()) - grow)); x < vx + 16 && x <= Math.max(w.x0(), w.x1()) + grow; x++)
                for (long z = Math.max(vz, (long) Math.floor(Math.min(w.z0(), w.z1()) - grow)); z < vz + 16 && z <= Math.max(w.z0(), w.z1()) + grow; z++) {
                    // The trunk's lumps run up and down it, so they're worked out once a column.
                    double lump = w.tier() == AbyssMap.TRUNK ? 1 + (AbyssMap.noise(map.seed() + 77, x / 6.0, z / 6.0) - 0.5) * 0.24 : 1;
                    int under = Integer.MAX_VALUE, over = Integer.MIN_VALUE;
                    for (int y = y0; y <= y1; y++) {
                        double px = x + 0.5 - w.x0(), py = y + 0.5 - ya, pz = z + 0.5 - w.z0();
                        double t = Math.clamp((px * ax + py * ay + pz * az) / len2, 0, 1);
                        // A trunk is cut square at its ends, or its top would be a dome over the crown of thorns.
                        double dx = px - ax * t, dy = py - ay * t, dz = pz - az * t;
                        double r = (w.r0() + (w.r1() - w.r0()) * t) * lump, d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        if (d <= r) {
                            under = Math.min(under, y);
                            over = y;
                        }
                        if (d <= r) put(x, y, z, bark(x, y, z, d > r - 1.5, w.tier(), axis));
                        else if (slab == AbyssMap.KETER && d < r + 1 && w.tier() != AbyssMap.TRUNK && hash(x, y, z, 9) < 0.16 && get(x, y, z).isAir()) thorn(x, y, z, dx, dy, dz, AbyssBlocks.CROWNWOOD_THORN.get());
                        else if ((slab == AbyssMap.CHOKMAH || slab == AbyssMap.GEVURAH) && d < r + 1 && r < 1.6 && w.tier() != AbyssMap.TRUNK && hash(x, y, z, 9) < 0.17 && get(x, y, z).isAir())
                            thorn(x, y, z, dx, dy, dz, slab == AbyssMap.CHOKMAH ? AbyssBlocks.STAR_TWIG.get() : AbyssBlocks.EMBER_TWIG.get());
                    }
                    if (w.tier() != AbyssMap.TRUNK && under != Integer.MAX_VALUE) hung(x, under, over, z);
                    if (slab == AbyssMap.CHESED && w.tier() != AbyssMap.TRUNK && under != Integer.MAX_VALUE && hash(x, 0, z, 12) < 0.42)
                        for (int y = under - 1, length = 1 + (int) (6 * Math.pow(hash(x, 1, z, 12), 1.6)); y >= under - length && get(x, y, z).isAir(); y--) put(x, y, z, AbyssBlocks.MERCY_BLOSSOM.get().defaultBlockState());
                    if (slab == AbyssMap.NETZACH && w.tier() != AbyssMap.TRUNK && under != Integer.MAX_VALUE && hash(x, 0, z, 12) < 0.34)
                        for (int y = under - 1, end = under - 3 - (int) (46 * Math.pow(hash(x, 1, z, 12), 2)); y >= end && get(x, y, z).isAir(); y--) put(x, y, z, AbyssBlocks.DEAD_VINE.get().defaultBlockState());
                    if (slab == AbyssMap.BINAH && w.tier() != AbyssMap.TRUNK && under != Integer.MAX_VALUE && Slabs.exactDepth(slab, under) > Slabs.seamDepth(1) + 260 && hash(x, 0, z, 12) < 0.3) {
                        int length = 5 + (int) (30 * Math.pow(hash(x, 1, z, 12), 2));
                        for (int y = under - 1; y >= under - length && y > AbyssMap.SEA_Y && get(x, y, z).isAir(); y--) put(x, y, z, AbyssBlocks.WEEPING_STRANDS.get().defaultBlockState());
                    }
                }
        }

        /** What this floor hangs from its boughs, or lays along them, apart from what comes down in curtains. */
        private void hung(long x, int under, int over, long z) {
            double roll = hash(x, 2, z, 12);
            int y = under - 1;
            if (!get(x, y, z).isAir()) return;
            if (slab == AbyssMap.BINAH && roll < 0.022) {
                int length = 2 + (int) (roll / 0.022 * 3.99);
                for (int k = 1; k <= length && get(x, y, z).isAir(); k++, y--) put(x, y, z, AbyssBlocks.GRAVE_CLOTH.get().defaultBlockState().setValue(HangingBlock.TAIL, k == length));
            } else if (slab == AbyssMap.CHESED) {
                if (roll < 0.012) put(x, y, z, AbyssBlocks.BOUGH_NEST.get().defaultBlockState().setValue(BoughNestBlock.FULL, roll < 0.008));
                if (hash(x, 3, z, 12) < 0.55 && get(x, over + 1, z).isAir()) put(x, over + 1, z, AbyssBlocks.DEW_MOSS_CARPET.get().defaultBlockState());
            } else if (slab == AbyssMap.GEVURAH && roll < 0.016) {
                int length = 3 + (int) (roll / 0.016 * 12);
                for (int k = 0; k < length && get(x, y, z).isAir(); k++, y--) put(x, y, z, Blocks.IRON_CHAIN.defaultBlockState());
                if (hash(x, 3, z, 12) < 0.4 && get(x, y, z).isAir() && get(x, y - 1, z).isAir())
                    put(x, y - 1, z, AbyssSites.block("gibbet_cage").setValue(PilloryBlock.FACING, Direction.from2DDataValue((int) (roll * 4000) & 3)));
            } else if (slab == AbyssMap.TIFERET && roll < 0.03) put(x, y, z, AbyssBlocks.MISTLETOE.get().defaultBlockState());
            else if (slab == AbyssMap.NETZACH && roll < 0.07) put(x, y, z, AbyssBlocks.BOUGH_FRUIT.get().defaultBlockState());
        }

        /** How far a tuft of leaves can reach past the end of its bough. */
        private static final int TUFT = 6;

        /** Somebody climbed all the way up here and left what they had. */
        private void thornChest() {
            int[] c = map.thornChest(Math.floorDiv(vx, (long) AbyssMap.TREE_CELL), Math.floorDiv(vz, (long) AbyssMap.TREE_CELL));
            if (c == null || !inside(c[0], c[2])) return;
            int y = c[1];
            // The head is ragged and stands higher than the trunk's own end, so it goes on top of whatever wood is at the middle of it.
            while (y < c[1] + 60 && y < Slabs.MAX_Y - 1 && !get(c[0], y, c[2]).isAir()) y++;
            while (y > c[1] - 48 && y > Slabs.MIN_Y + 1 && get(c[0], y - 1, c[2]).isAir()) y--;
            chest(c[0], y, c[2], Direction.from2DDataValue((int) (hash(c[0], 1, c[2], 40) * 4)), "keter_thorns");
            // Whoever it was left a light burning by it.
            for (int k = 0, first = (int) (hash(c[0], 2, c[2], 40) * 4); k < 4; k++) {
                Direction d = Direction.from2DDataValue(first + k & 3);
                long x = c[0] + d.getStepX(), z = c[2] + d.getStepZ();
                if (!inside(x, z)) continue;
                for (int by = y + 1; by >= y - 1; by--) if (get(x, by, z).isAir() && !get(x, by - 1, z).isAir() && get(x, by - 1, z).getBlock() instanceof RotatedPillarBlock) {
                    put(x, by, z, Blocks.LANTERN.defaultBlockState());
                    return;
                }
            }
        }

        /** How a bough ends here: broken off, a point of light, an ember, or in leaf. */
        private void end(AbyssMap.Wood w) {
            if (w.tier() == AbyssMap.TRUNK || w.r1() > 1.55) return;
            double ax = w.x1() - w.x0(), ay = w.d0() - w.d1(), az = w.z1() - w.z0(), len = Math.sqrt(ax * ax + ay * ay + az * az), cy = Slabs.yAt(slab, 0) - w.d1();
            if (len < 0.5) return;
            boolean dying = slab == AbyssMap.TIFERET && dead != null && dead.distance(w.x1(), cy, w.z1()) < 330;
            if (slab == AbyssMap.CHESED || slab == AbyssMap.NETZACH || slab == AbyssMap.TIFERET && !dying) {
                double wide = slab == AbyssMap.TIFERET ? 3.1 : 3.6 + AbyssMap.unit(Double.doubleToLongBits(w.x1()), 3) * 2.2, tall = slab == AbyssMap.TIFERET ? 3.1 : wide * (slab == AbyssMap.CHESED ? 0.42 : 0.62);
                BlockState leaf = (slab == AbyssMap.CHESED ? AbyssBlocks.MERCY_LEAVES : slab == AbyssMap.NETZACH ? AbyssBlocks.LAUREL_LEAVES : AbyssBlocks.HEARTWOOD_LEAVES).get().defaultBlockState();
                for (long x = Math.max(vx, (long) Math.floor(w.x1() - wide)); x <= Math.min(vx + 15, (long) Math.ceil(w.x1() + wide)); x++)
                    for (long z = Math.max(vz, (long) Math.floor(w.z1() - wide)); z <= Math.min(vz + 15, (long) Math.ceil(w.z1() + wide)); z++)
                        for (int y = (int) Math.floor(cy - tall); y <= Math.ceil(cy + tall); y++) {
                            double dx = (x + 0.5 - w.x1()) / wide, dy = (y + 0.5 - cy) / tall, dz = (z + 0.5 - w.z1()) / wide, d = dx * dx + dy * dy + dz * dz;
                            // The city clips its tree into balls; elsewhere it's let grow.
                            if (d < 1 && (slab == AbyssMap.TIFERET || hash(x, y, z, 14) > d * d * 0.8) && y > Slabs.MIN_Y && y < Slabs.MAX_Y && get(x, y, z).isAir()) put(x, y, z, leaf);
                        }
                return;
            }
            BlockState twig = switch (slab) {
                case AbyssMap.KETER -> AbyssBlocks.SPLINTERED_CROWNWOOD.get().defaultBlockState();
                case AbyssMap.CHOKMAH -> AbyssBlocks.STAR_TWIG.get().defaultBlockState();
                case AbyssMap.GEVURAH -> AbyssBlocks.EMBER_TWIG.get().defaultBlockState();
                default -> null;
            };
            if (twig == null) return;
            Direction out = Direction.getApproximateNearest(ax, ay, az);
            long x = (long) Math.floor(w.x1()), z = (long) Math.floor(w.z1());
            int y = (int) Math.floor(cy);
            for (int k = 0; k < 4; k++, x += out.getStepX(), y += out.getStepY(), z += out.getStepZ()) {
                if (!inside(x, z) || y <= Slabs.MIN_Y || y >= Slabs.MAX_Y) return;
                if (!get(x, y, z).isAir()) continue;
                long bx = x - out.getStepX(), bz = z - out.getStepZ();
                if (inside(bx, bz) && get(bx, y - out.getStepY(), bz).getBlock() instanceof RotatedPillarBlock) put(x, y, z, twig.setValue(ThornBlock.FACING, out));
                return;
            }
        }

        private void thorn(long x, int y, long z, double dx, double dy, double dz, Block kind) {
            Direction out = Direction.getApproximateNearest(dx, dy, dz);
            if (inside(x - out.getStepX(), z - out.getStepZ()) && get(x - out.getStepX(), y - out.getStepY(), z - out.getStepZ()).getBlock() instanceof RotatedPillarBlock)
                put(x, y, z, kind.defaultBlockState().setValue(ThornBlock.FACING, out));
        }

        /** The wood here: Crownwood, then Starwood, then Ebonwood, mixing block by block across the veils between them. */
        private BlockState bark(long x, int y, long z, boolean skin, int tier, Direction.Axis axis) {
            boolean trunk = tier == AbyssMap.TRUNK;
            if (skin && trunk && veilbark(slab, y)) return AbyssBlocks.VEILBARK.get().defaultBlockState();
            // Nobody cuts the Tree in Da'at, and all of it can be climbed.
            if (slab == AbyssMap.DAAT) return (skin ? AbyssBlocks.VEILBARK : AbyssBlocks.STRIPPED_EBONWOOD_LOG).get().defaultBlockState();
            if ((Slabs.exactDepth(slab, y) - Slabs.seamDepth(AbyssMap.TIFERET)) / 200 + 0.5 > hash(x, y, z, 5))
                return (skin ? AbyssMap.noise(map.seed() + 1310, x / 7.0 + y / 11.0, z / 7.0 - y / 13.0) > 0.5 ? AbyssBlocks.OVERGROWN_LAURELWOOD : AbyssBlocks.LAURELWOOD_LOG : AbyssBlocks.STRIPPED_LAURELWOOD_LOG).get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
            if ((Slabs.exactDepth(slab, y) - Slabs.seamDepth(AbyssMap.GEVURAH)) / 200 + 0.5 > hash(x, y, z, 5))
                return (skin ? dead != null && dead.distance(x, y, z) < 300 + hash(x, y, z, 6) * 60 ? AbyssBlocks.DEAD_HEARTWOOD_LOG : trunk ? AbyssBlocks.HEARTWOOD_LOG : AbyssBlocks.CARVED_HEARTWOOD : AbyssBlocks.STRIPPED_HEARTWOOD_LOG).get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
            if ((Slabs.exactDepth(slab, y) - Slabs.seamDepth(AbyssMap.CHESED)) / 200 + 0.5 > hash(x, y, z, 5))
                return (skin ? AbyssBlocks.EMBERWOOD_LOG : AbyssBlocks.STRIPPED_EMBERWOOD_LOG).get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
            if ((Slabs.exactDepth(slab, y) - Slabs.seamDepth(AbyssMap.DAAT)) / 200 + 0.5 > hash(x, y, z, 5))
                return (skin ? AbyssBlocks.MERCYWOOD_LOG : AbyssBlocks.STRIPPED_MERCYWOOD_LOG).get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
            if ((Slabs.exactDepth(slab, y) - Slabs.seamDepth(1)) / 200 + 0.5 > hash(x, y, z, 5))
                return (skin ? AbyssBlocks.EBONWOOD_LOG : AbyssBlocks.STRIPPED_EBONWOOD_LOG).get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
            double past = Slabs.exactDepth(slab, y) - Slabs.seamDepth(0);
            boolean star = past / 200 + 0.5 > hash(x, y, z, 5);
            Block log = star ? skin ? AbyssBlocks.STARWOOD_LOG.get() : AbyssBlocks.STRIPPED_STARWOOD_LOG.get() : AbyssBlocks.CROWNWOOD_LOG.get();
            return log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
        }

        // ---- What stands on the ground ----

        private void growths(Island i) {
            if (!Oddities.grown(i.form())) return;
            double level = i.find() >= 0 ? 0 : AbyssMap.flat(i);
            boolean seeded = slab == AbyssMap.CHOKMAH && AbyssMap.unit(i.hash(), 50) < 0.17;
            columns(i, (x, z, hi, lo, n) -> {
                double d = AbyssMap.hypot(x + 0.5 - i.x(), z + 0.5 - i.z());
                if (d < level || Spots.kept(i, x + 0.5, z + 0.5)) return;
                int y = hi;
                while (get(x, y + 1, z).getBlock() instanceof PaleAshBlock || get(x, y + 1, z).is(AbyssBlocks.PACKED_ASH.get())) y++;
                BlockState ground = get(x, y, z);
                double roll = hash(x, y, z, 1);
                if (slab == AbyssMap.CHESED && get(x, y + 1, z).isAir()) {
                    if (i.kind() == Kind.ICE) {
                        if (roll < 0.05) put(x, y + 1, z, AbyssBlocks.FROST_FERN.get().defaultBlockState());
                    } else if (i.kind() == Kind.SCAR) {
                        if (roll < 0.022) put(x, y + 1, z, AbyssBlocks.CHASHMAL_CLUSTER.get().defaultBlockState());
                    } else if (ground.is(AbyssBlocks.DEW_MOSS.get()) && roll < (i.kind() == Kind.MEADOW ? 0.16 : 0.06)) put(x, y + 1, z, AbyssBlocks.RAIN_REEDS.get().defaultBlockState());
                    else if (ground.is(AbyssBlocks.DARK_LOAM.get()) && roll < 0.2) put(x, y + 1, z, AbyssBlocks.DEW_MOSS_CARPET.get().defaultBlockState());
                } else if (slab == AbyssMap.GEVURAH && get(x, y + 1, z).isAir()) {
                    if (ground.is(Blocks.NETHERRACK) && roll < 0.02) put(x, y + 1, z, darktorch.ModBlocks.DARK_FIRE.get().defaultBlockState());
                    else if ((ground.is(AbyssBlocks.WRATHSTONE.get()) || ground.is(AbyssBlocks.CRACKED_WRATHSTONE.get()) || ground.is(AbyssBlocks.WRATH_GRIT.get())) && roll < 0.03) {
                        // Loose rock, mostly in ones and twos.
                        BlockState rock = AbyssBlocks.CRACKED_WRATHSTONE.get().defaultBlockState(), low = darktorch.abyss.AbyssSites.block("wrathstone_slab");
                        put(x, y + 1, z, roll < 0.007 ? rock : low);
                        if (roll < 0.002) put(x, y + 2, z, low);
                    } else if (ground.is(Blocks.SOUL_SOIL) && roll < 0.035) put(x, y + 1, z, Blocks.SOUL_FIRE.defaultBlockState());
                } else if (slab == AbyssMap.NETZACH && get(x, y + 1, z).isAir()) {
                    if (ground.is(AbyssBlocks.DRY_MOSS.get()) && roll < 0.14) put(x, y + 1, z, (roll < 0.03 ? AbyssBlocks.BRIAR : AbyssBlocks.DEAD_ROSE).get().defaultBlockState());
                    if (ground.is(AbyssBlocks.DRY_MOSS.get()) && roll > 0.03 && roll < 0.11) put(x, y + 1, z, (roll < 0.09 ? Blocks.SHORT_DRY_GRASS : Blocks.TALL_DRY_GRASS).defaultBlockState());
                } else if (slab == AbyssMap.TIFERET && get(x, y + 1, z).isAir()) {
                    if (ground.is(AbyssBlocks.SUN_MOSS.get()) && roll < 0.1) put(x, y + 1, z, (roll < 0.05 ? Blocks.SHORT_DRY_GRASS : roll < 0.075 ? Blocks.DANDELION : roll < 0.09 ? Blocks.OXEYE_DAISY : Blocks.TALL_DRY_GRASS).defaultBlockState());
                } else if (get(x, y + 1, z).isAir()) {
                    // Asphodels run along a graveyard's brink: pale enough to see where the ground stops.
                    if (i.kind() == Kind.GRAVEYARD) {
                        double k = (d + 2.6) / d;
                        if (roll < 0.4 && AbyssMap.column(i, i.x() + (x + 0.5 - i.x()) * k, i.z() + (z + 0.5 - i.z()) * k) == null) put(x, y + 1, z, AbyssBlocks.ASPHODEL.get().defaultBlockState());
                    } else if (slab == AbyssMap.KETER && ground.getBlock() instanceof PaleAshBlock && ground.getValue(PaleAshBlock.PRINT) == PaleAshBlock.Print.NONE) {
                        double meadow = AbyssMap.noise(i.hash() + 41, x / 8.0, z / 8.0);
                        if (ground.getValue(PaleAshBlock.LAYERS) < 7) {
                            // Something standing in a shallow drift would float: it stands on full ash only.
                        } else if (roll < 0.012) put(x, y + 1, z, AbyssBlocks.PINION.get().defaultBlockState().setValue(PinionBlock.GREAT, hash(x, y, z, 2) < 0.4));
                        else if (meadow > 0.55 && roll < 0.35) put(x, y + 1, z, AbyssBlocks.GHOST_GRASS.get().defaultBlockState());
                    } else if (slab == AbyssMap.CHOKMAH && i.scorched() && ground.is(AbyssBlocks.SCORCHED_SAGESTONE.get())) {
                        if (roll < 0.03) put(x, y + 1, z, AbyssBlocks.CINDER_BLOOM.get().defaultBlockState());
                        else if (roll < 0.06) put(x, y, z, AbyssBlocks.EMBER_SEED.get().defaultBlockState().setValue(EmberSeedBlock.SCORCHED, true));
                    } else if (slab == AbyssMap.CHOKMAH && ground.is(AbyssBlocks.STAR_DUST.get())) {
                        if (i.kind() == Kind.STARFIELD) {
                            if (roll < 0.5) put(x, y + 1, z, AbyssBlocks.STARGRASS.get().defaultBlockState());
                        } else if (roll < 0.015) put(x, y + 1, z, AbyssBlocks.COMET_THISTLE.get().defaultBlockState());
                        else if (roll < 0.032) put(x, y, z, AbyssBlocks.STARRY_SAGESTONE.get().defaultBlockState());
                        else if (seeded && roll < 0.042) put(x, y, z, AbyssBlocks.EMBER_SEED.get().defaultBlockState());
                    }
                }
                if (slab == AbyssMap.KETER && hash(x, lo, z, 6) < 0.1 && get(x, lo - 1, z).isAir() && get(x, lo, z).is(AbyssBlocks.CROWNSTONE.get()))
                    put(x, lo - 1, z, AbyssBlocks.ASH_LICHEN.get().defaultBlockState().setValue(net.minecraft.world.level.block.MultifaceBlock.getFaceProperty(Direction.UP), true));
            });
        }
    }

    // ---- The rest of a chunk generator ----

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {}

    @Override
    public int getGenDepth() {
        return Slabs.HEIGHT;
    }

    @Override
    public int getSeaLevel() {
        return Slabs.MIN_Y;
    }

    @Override
    public int getMinY() {
        return Slabs.MIN_Y;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return level.getMinY();
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        BlockState[] air = new BlockState[level.getHeight()];
        Arrays.fill(air, AIR);
        return new NoiseColumn(level.getMinY(), air);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos, SamplerContext context) {
        int slab = Slabs.slabAt(pos.getX(), pos.getZ());
        if (slab < 0) info.add("Abyss: off the slab grid");
        else info.add("Abyss slab " + slab + ", virtual " + Slabs.virtualX(pos.getX()) + " " + pos.getY() + " " + Slabs.virtualZ(pos.getZ())
                + ", depth " + Slabs.depth(slab, pos.getY()));
    }
}
