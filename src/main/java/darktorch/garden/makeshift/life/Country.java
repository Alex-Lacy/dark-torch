package darktorch.garden.makeshift.life;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The kinds of country a wild makeshift comes from, and what each wears: blocks at home there, and never metal or ore. Kept by number, and the floors follow from 6. */
public enum Country {
    /** Anywhere that isn't one of the others. */
    HOME(Blocks.HAY_BLOCK, Blocks.OAK_LOG, Blocks.PUMPKIN),
    SAND(Blocks.TERRACOTTA, Blocks.SAND, Blocks.SANDSTONE),
    SNOW(Blocks.PACKED_ICE, Blocks.SNOW_BLOCK, Blocks.SPRUCE_LOG),
    WET(Blocks.MOSS_BLOCK, Blocks.JUNGLE_LOG, Blocks.MELON),
    DEEP(Blocks.DEEPSLATE, Blocks.TUFF, Blocks.DRIPSTONE_BLOCK),
    SHORE(Blocks.DRIED_KELP_BLOCK, Blocks.SANDSTONE, Blocks.CLAY);

    /** Blocks under the sea's level before it counts as deep. */
    private static final int UNDER = 8;

    /** Feet, belly, head. */
    private final Block[] wears;

    Country(Block... wears) {
        this.wears = wears;
    }

    public BlockState wears(int place) {
        return wears[place].defaultBlockState();
    }

    static boolean deep(int y, int sea, boolean sky) {
        return y < sea - UNDER && !sky;
    }

    static Country at(ServerLevel level, BlockPos p) {
        if (deep(p.getY(), level.getSeaLevel(), level.canSeeSky(p.above()))) return DEEP;
        Holder<Biome> b = level.getBiome(p);
        if (b.value().coldEnoughToSnow(p, level.getSeaLevel())) return SNOW;
        if (b.is(Biomes.DESERT) || b.is(BiomeTags.IS_BADLANDS)) return SAND;
        if (b.is(BiomeTags.IS_JUNGLE) || b.is(Biomes.SWAMP) || b.is(Biomes.MANGROVE_SWAMP)) return WET;
        if (b.is(BiomeTags.IS_BEACH) || b.is(BiomeTags.IS_OCEAN) || b.is(Biomes.STONY_SHORE)) return SHORE;
        return HOME;
    }
}
