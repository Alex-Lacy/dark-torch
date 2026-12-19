package io.github.alexlacy.darktorch.abyss;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/**
 * Placeholder terrain for the Abyss prototype: floating stone islands and basalt "trunks", made from virtual x,
 * global depth and virtual z (see {@link Slabs}), so they carry on across the veils between slabs. It never walks
 * the full 4,064-block height: it only visits the islands and trunks whose bounds reach the chunk.
 */
public final class AbyssGenerator extends ChunkGenerator {
    public static final MapCodec<AbyssGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)).apply(i, AbyssGenerator::new));

    /** Island cells (one island at most per cell) and their size limits. */
    static final int CELL = 48, MAX_R = 14, MAX_TOP = 4, MAX_BOTTOM = 12;
    static final float ISLAND_CHANCE = 0.35f;
    /** Trunk grid: at most one trunk per cell, radius 2. */
    static final int TRUNK_CELL = 320, TRUNK_R = 2;
    static final float TRUNK_CHANCE = 0.5f;

    private static final BlockState ISLAND = Blocks.STONE.defaultBlockState(), TRUNK = Blocks.POLISHED_BASALT.defaultBlockState();

    public AbyssGenerator(BiomeSource biomes) {
        super(biomes);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    // ---- Terrain ----

    private static long mix(long seed, long a, long b, long c) {
        long h = seed ^ 0x9E3779B97F4A7C15L;
        h = (h ^ a * 0xBF58476D1CE4E5B9L) * 0x94D049BB133111EBL;
        h = (h ^ b * 0xC2B2AE3D27D4EB4FL) * 0xBF58476D1CE4E5B9L;
        h = (h ^ c * 0x165667B19E3779F9L) * 0x94D049BB133111EBL;
        return h ^ (h >>> 31);
    }

    private static int bits(long h, int shift, int bound) {
        return (int) (((h >>> shift) & 0xffffL) * bound >>> 16);
    }

    private static float chance(long h, int shift) {
        return ((h >>> shift) & 0xffffL) / 65536f;
    }

    /** The centre (virtual x, z) of the first trunk found in the trunk cells near the origin, or null. */
    public static long[] firstTrunk(long seed) {
        for (long tx = 0; tx < 8; tx++)
            for (long tz = 0; tz < 8; tz++) {
                long h = mix(seed, tx, 0x7475726EL, tz);
                if (chance(h, 0) >= TRUNK_CHANCE) continue;
                return new long[] {tx * TRUNK_CELL + bits(h, 16, TRUNK_CELL - 2 * TRUNK_R) + TRUNK_R, tz * TRUNK_CELL + bits(h, 32, TRUNK_CELL - 2 * TRUNK_R) + TRUNK_R};
            }
        return null;
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState random, StructureManager structures,
            BiomeManager biomes, WorldGenRegion region, Set<Holder<Biome>> biomesInChunk) {
        long seed = region.getSeed();
        int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
        int slab = Slabs.slabAt(x0, z0);
        if (slab < 0) return CompletableFuture.completedFuture(chunk);
        long vx0 = Slabs.virtualX(x0), vz0 = Slabs.virtualZ(z0);
        int[] top = new int[256];
        Arrays.fill(top, Integer.MIN_VALUE);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        // Trunks: straight through the whole slab, veils included, so they show the seam lines up.
        for (long tx = Math.floorDiv(vx0 - TRUNK_R - TRUNK_CELL, TRUNK_CELL); tx <= Math.floorDiv(vx0 + 15 + TRUNK_R, TRUNK_CELL); tx++)
            for (long tz = Math.floorDiv(vz0 - TRUNK_R - TRUNK_CELL, TRUNK_CELL); tz <= Math.floorDiv(vz0 + 15 + TRUNK_R, TRUNK_CELL); tz++) {
                long h = mix(seed, tx, 0x7475726EL, tz);
                if (chance(h, 0) >= TRUNK_CHANCE) continue;
                long cx = tx * TRUNK_CELL + bits(h, 16, TRUNK_CELL - 2 * TRUNK_R) + TRUNK_R, cz = tz * TRUNK_CELL + bits(h, 32, TRUNK_CELL - 2 * TRUNK_R) + TRUNK_R;
                for (int lx = 0; lx < 16; lx++)
                    for (int lz = 0; lz < 16; lz++) {
                        long dx = vx0 + lx - cx, dz = vz0 + lz - cz;
                        if (dx * dx + dz * dz > TRUNK_R * TRUNK_R) continue;
                        for (int y = Slabs.MIN_Y; y <= Slabs.MAX_Y; y++) chunk.setBlockState(pos.set(x0 + lx, y, z0 + lz), TRUNK);
                        top[lz * 16 + lx] = Slabs.MAX_Y;
                    }
            }

        // Islands: cells by virtual x, global depth and virtual z; only those that can reach this chunk.
        long dMin = Slabs.depth(slab, Slabs.LAND_MAX_Y), dMax = Slabs.depth(slab, Slabs.LAND_MIN_Y);
        for (long ix = Math.floorDiv(vx0 - MAX_R, CELL); ix <= Math.floorDiv(vx0 + 15 + MAX_R, CELL); ix++)
            for (long iz = Math.floorDiv(vz0 - MAX_R, CELL); iz <= Math.floorDiv(vz0 + 15 + MAX_R, CELL); iz++)
                for (long id = Math.floorDiv(dMin - MAX_BOTTOM, CELL); id <= Math.floorDiv(dMax + MAX_TOP, CELL); id++) {
                    long h = mix(seed, ix, id, iz);
                    if (chance(h, 0) >= ISLAND_CHANCE) continue;
                    long cx = ix * CELL + bits(h, 16, CELL), cz = iz * CELL + bits(h, 32, CELL), cd = id * CELL + bits(h, 48, CELL);
                    long h2 = mix(seed, ix ^ 0x51, id, iz ^ 0x37);
                    int rx = 5 + bits(h2, 0, MAX_R - 4), rz = 5 + bits(h2, 16, MAX_R - 4);
                    int up = 2 + bits(h2, 32, MAX_TOP - 1), down = 4 + bits(h2, 48, MAX_BOTTOM - 3);
                    int cy = (int) Slabs.yAt(slab, cd);
                    for (int lx = 0; lx < 16; lx++) {
                        double fx = (double) (vx0 + lx - cx) / rx;
                        if (fx * fx > 1) continue;
                        for (int lz = 0; lz < 16; lz++) {
                            double fz = (double) (vz0 + lz - cz) / rz;
                            double d = fx * fx + fz * fz;
                            if (d > 1) continue;
                            int hi = cy + (int) Math.round(up * (1 - d)), lo = cy - (int) Math.round(down * (1 - Math.sqrt(d)));
                            hi = Math.min(hi, Slabs.LAND_MAX_Y);
                            lo = Math.max(lo, Slabs.LAND_MIN_Y);
                            for (int y = lo; y <= hi; y++) chunk.setBlockState(pos.set(x0 + lx, y, z0 + lz), ISLAND);
                            if (hi >= lo && hi > top[lz * 16 + lx]) top[lz * 16 + lx] = hi;
                        }
                    }
                }

        Heightmap ocean = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG), surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        for (int lx = 0; lx < 16; lx++)
            for (int lz = 0; lz < 16; lz++) {
                int y = top[lz * 16 + lx];
                if (y == Integer.MIN_VALUE) continue;
                BlockState s = chunk.getBlockState(pos.set(x0 + lx, y, z0 + lz));
                ocean.update(lx, y, lz, s);
                surface.update(lx, y, lz, s);
            }
        return CompletableFuture.completedFuture(chunk);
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
        Arrays.fill(air, Blocks.AIR.defaultBlockState());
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
