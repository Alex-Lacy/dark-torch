package darktorch.garden.makeshift.life;

import darktorch.abyss.AbyssBlocks;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The kinds of country a wild makeshift comes from, and what each wears: blocks at home there, and never metal or ore. Kept by number, and the floors follow from 6: add only at the end. */
public enum Country {
    /** Anywhere that isn't one of the others. */
    HOME(Blocks.HAY_BLOCK, Blocks.OAK_LOG, Blocks.PUMPKIN),
    SAND(Blocks.TERRACOTTA, Blocks.SAND, Blocks.SANDSTONE),
    SNOW(Blocks.PACKED_ICE, Blocks.SNOW_BLOCK, Blocks.SPRUCE_LOG),
    WET(Blocks.MOSS_BLOCK, Blocks.JUNGLE_LOG, Blocks.MELON),
    DEEP(Blocks.DEEPSLATE, Blocks.TUFF, Blocks.DRIPSTONE_BLOCK),
    SHORE(Blocks.DRIED_KELP_BLOCK, Blocks.SANDSTONE, Blocks.CLAY),
    // The floors of the Abyss.
    CHOKMAH(AbyssBlocks.STARRY_SAGESTONE, AbyssBlocks.STARWOOD_LOG, AbyssBlocks.STAR_DUST),
    BINAH(AbyssBlocks.NIGHTSTONE, AbyssBlocks.TIDEWOOD, AbyssBlocks.BLACK_SAND),
    CHESED(AbyssBlocks.DEW_MOSS, AbyssBlocks.MERCYSTONE, AbyssBlocks.MERCYWOOD_LOG),
    GEVURAH(AbyssBlocks.WRATHSTONE, AbyssBlocks.WRATHSTONE_BRICKS, AbyssBlocks.EMBERWOOD_LOG),
    TIFERET(AbyssBlocks.GILT_MARBLE, AbyssBlocks.HEARTWOOD_LOG, AbyssBlocks.GILT_MARBLE),
    YESOD(AbyssBlocks.VIOLET_ROCK, AbyssBlocks.HORN, AbyssBlocks.MOON_SALT);

    /** Blocks under the sea's level before it counts as deep. */
    private static final int UNDER = 8;

    /** Feet, belly, head. */
    private final List<Supplier<? extends Block>> wears;

    Country(Block feet, Block belly, Block head) {
        this(() -> feet, () -> belly, () -> head);
    }

    Country(Supplier<? extends Block> feet, Supplier<? extends Block> belly, Supplier<? extends Block> head) {
        wears = List.of(feet, belly, head);
    }

    public BlockState wears(int place) {
        return wears.get(place).get().defaultBlockState();
    }

    public static boolean deep(int y, int sea, boolean sky) {
        return y < sea - UNDER && !sky;
    }

    /** Never one of the floors. */
    public static Country at(ServerLevel level, BlockPos p) {
        if (deep(p.getY(), level.getSeaLevel(), level.canSeeSky(p.above()))) return DEEP;
        Holder<Biome> b = level.getBiome(p);
        if (b.value().coldEnoughToSnow(p, level.getSeaLevel())) return SNOW;
        if (b.is(Biomes.DESERT) || b.is(BiomeTags.IS_BADLANDS)) return SAND;
        if (b.is(BiomeTags.IS_JUNGLE) || b.is(Biomes.SWAMP) || b.is(Biomes.MANGROVE_SWAMP)) return WET;
        if (b.is(BiomeTags.IS_BEACH) || b.is(BiomeTags.IS_OCEAN) || b.is(Biomes.STONY_SHORE)) return SHORE;
        return HOME;
    }
}
