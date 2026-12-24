package darktorch.abyss;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

/** One biome to a floor, in order from the top; anything deeper than the list has the last one. */
public class AbyssBiomes extends BiomeSource implements BiomeResolver {
    public static final MapCodec<AbyssBiomes> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Biome.CODEC.listOf(1, 64).fieldOf("floors").forGetter(b -> b.floors)).apply(i, AbyssBiomes::new));
    private final List<Holder<Biome>> floors;

    public AbyssBiomes(List<Holder<Biome>> floors) {
        this.floors = floors;
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return floors.stream();
    }

    @Override
    public BiomeResolver createResolver(Climate.Sampler sampler) {
        return this;
    }

    @Override
    public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ) {
        int slab = Slabs.slabAt(QuartPos.toBlock(quartX), QuartPos.toBlock(quartZ));
        return floors.get(Math.clamp(slab, 0, floors.size() - 1));
    }
}
