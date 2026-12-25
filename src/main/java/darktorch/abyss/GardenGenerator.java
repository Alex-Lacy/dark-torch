package darktorch.abyss;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

/** Makes Paradise, chunk by chunk, from {@link Garden} by way of {@link GardenLand}. */
public final class GardenGenerator extends ChunkGenerator {
    public static final MapCodec<GardenGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)).apply(i, GardenGenerator::new));

    private volatile AbyssMap map;

    public GardenGenerator(BiomeSource biomes) {
        super(biomes);
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState random, StructureManager structures,
            BiomeManager biomes, WorldGenRegion region, Set<Holder<Biome>> biomesInChunk) {
        long seed = AbyssMap.abyssSeed(region.getSeed());
        AbyssMap m = map;
        if (m == null || m.seed() != seed) map = m = new AbyssMap(seed);
        int x = chunk.getPos().getMinBlockX(), z = chunk.getPos().getMinBlockZ();
        // Past this the shared builder would take it for somewhere else in the Abyss. Nobody walks a thousand miles.
        if (Slabs.slabAt(x, z) == 0) GardenLand.build(new AbyssGenerator.Builder(chunk, m, 0, x, z));
        return CompletableFuture.completedFuture(chunk);
    }

    /** For the tests: the chunk the first of a find stands in, as it is when it's only just made. */
    public static ChunkAccess made(net.minecraft.server.level.ServerLevel level, String find) {
        AbyssMap m = new AbyssMap(1);
        Garden.Site s = m.garden.pieces(-1500, -1500, 1500, 1500).stream().filter(p -> Finds.ALL.get(p.find()).name().equals(find)).findFirst().orElseThrow();
        var at = new net.minecraft.world.level.ChunkPos(s.x() >> 4, s.z() >> 4);
        ChunkAccess chunk = new net.minecraft.world.level.chunk.ProtoChunk(at, net.minecraft.world.level.chunk.UpgradeData.EMPTY, LevelHeightAccessor.create(0, 256), level.palettedContainerFactory(), null);
        GardenLand.build(new AbyssGenerator.Builder(chunk, m, 0, at.getMinBlockX(), at.getMinBlockZ()));
        return chunk;
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {}

    @Override
    public int getGenDepth() {
        return 256;
    }

    @Override
    public int getSeaLevel() {
        return Garden.LEVEL;
    }

    @Override
    public int getMinY() {
        return 0;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return Garden.LEVEL;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState random) {
        BlockState[] air = new BlockState[level.getHeight()];
        Arrays.fill(air, Blocks.AIR.defaultBlockState());
        return new NoiseColumn(level.getMinY(), air);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos, net.minecraft.world.level.levelgen.densityfunction.SamplerContext context) {}

    /** The orchard, the river and the marble. */
    public static final class Lands extends BiomeSource implements BiomeResolver {
        public static final MapCodec<Lands> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Biome.CODEC.listOf(3, 3).fieldOf("lands").forGetter(b -> b.lands)).apply(i, Lands::new));
        private final List<Holder<Biome>> lands;

        public Lands(List<Holder<Biome>> lands) {
            this.lands = lands;
        }

        @Override
        protected MapCodec<? extends BiomeSource> codec() {
            return CODEC;
        }

        @Override
        protected Stream<Holder<Biome>> collectPossibleBiomes() {
            return lands.stream();
        }

        @Override
        public BiomeResolver createResolver(Climate.Sampler sampler) {
            return this;
        }

        @Override
        public Holder<Biome> getNoiseBiome(int x, int y, int z) {
            AbyssMap m = AbyssBiomes.map();
            return lands.get(m == null ? 0 : m.garden.land(QuartPos.toBlock(x) + 2, QuartPos.toBlock(z) + 2).ordinal());
        }
    }
}
