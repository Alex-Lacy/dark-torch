package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

/**
 * One biome to a floor, in order from the top (anything deeper than the list has the last one), and one to each country of the floors that
 * have countries, by its key. Where the countries lie depends on the world's seed, which a source isn't told, so it's set when the server starts.
 */
public class AbyssBiomes extends BiomeSource implements BiomeResolver {
    public static final MapCodec<AbyssBiomes> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Biome.CODEC.listOf(1, 64).fieldOf("floors").forGetter(b -> b.floors),
            Codec.unboundedMap(Codec.STRING, Biome.CODEC).optionalFieldOf("countries", Map.of()).forGetter(b -> b.countries)).apply(i, AbyssBiomes::new));
    private final List<Holder<Biome>> floors;
    private final Map<String, Holder<Biome>> countries;
    private static volatile AbyssMap map;

    public AbyssBiomes(List<Holder<Biome>> floors, Map<String, Holder<Biome>> countries) {
        this.floors = floors;
        this.countries = countries;
    }

    static AbyssMap map() {
        return map;
    }

    /** Called before any of a world is loaded. */
    static void seed(long worldSeed) {
        map = new AbyssMap(AbyssMap.abyssSeed(worldSeed));
    }

    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.concat(floors.stream(), countries.values().stream()).distinct();
    }

    @Override
    public BiomeResolver createResolver(Climate.Sampler sampler) {
        return this;
    }

    @Override
    public Holder<Biome> getNoiseBiome(int quartX, int quartY, int quartZ) {
        int slab = Slabs.slabAt(QuartPos.toBlock(quartX), QuartPos.toBlock(quartZ));
        AbyssMap m = map;
        if (m != null && slab >= 0 && slab < AbyssMap.FLOORS && !countries.isEmpty()) {
            Countries c = Countries.at(m, slab, Slabs.virtualX(QuartPos.toBlock(quartX)) + 2, QuartPos.toBlock(quartY) + 2, Slabs.virtualZ(QuartPos.toBlock(quartZ)) + 2);
            Holder<Biome> own = c == null ? null : countries.get(c.key);
            if (own != null) return own;
        }
        return floors.get(Math.clamp(slab, 0, floors.size() - 1));
    }
}
