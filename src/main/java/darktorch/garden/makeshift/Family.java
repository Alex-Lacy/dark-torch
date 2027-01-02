package darktorch.garden.makeshift;

import darktorch.DarkTorchMod;
import darktorch.abyss.MoonBlock;
import darktorch.block.DarkSource;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a block is made of, as far as a makeshift minds: how much it weighs, and how it walks on it. A block's family is the first here whose tag,
 * {@code darktorch:garden_makeshift_family/<name>}, holds it, those of the Abyss coming before the rest, then what it sounds like, then stone.
 */
public enum Family {
    /** Before wool, which it also is. */
    DARK(1),
    WOOL(1),
    HAY(2),
    METAL(6),
    ICE(4),
    WOOD(3),
    SLIME(3),
    GLASS(3),
    LOOSE(3),
    /** Gilt marble, from the Abyss. */
    GILT(5),
    STONE(5),
    // The rest are from the floors of the Abyss. What a body has worn is kept by number, so add only at the end.
    ASH(2),
    STAR(2),
    NIGHT(5),
    MERCY(4),
    WRATH(5),
    LAUREL(3),
    PAPER(1),
    DREAM(2),
    KINGDOM(6);

    /** Blocks that never make a body, whatever they're like. */
    public static final TagKey<Block> REFUSED = tag("garden_makeshift_refused");

    /** Asked before the others: their logs, leaves and sands are also in the tags of everybody's. */
    private static final Family[] FIRST = {GILT, ASH, STAR, NIGHT, MERCY, WRATH, LAUREL, PAPER, DREAM, KINGDOM};

    private static final Map<Family, Set<SoundType>> SOUNDS = Map.of(
            HAY, Set.of(SoundType.GRASS, SoundType.WET_GRASS, SoundType.MOSS, SoundType.AZALEA_LEAVES, SoundType.CHERRY_LEAVES, SoundType.SPONGE, SoundType.WET_SPONGE),
            WOOL, Set.of(SoundType.WOOL),
            METAL, Set.of(SoundType.METAL, SoundType.IRON, SoundType.COPPER, SoundType.COPPER_BULB, SoundType.COPPER_GRATE, SoundType.NETHERITE_BLOCK),
            WOOD, Set.of(SoundType.WOOD, SoundType.NETHER_WOOD, SoundType.BAMBOO_WOOD, SoundType.CHERRY_WOOD, SoundType.STEM),
            SLIME, Set.of(SoundType.SLIME_BLOCK, SoundType.HONEY_BLOCK),
            GLASS, Set.of(SoundType.GLASS),
            LOOSE, Set.of(SoundType.SAND, SoundType.GRAVEL, SoundType.SNOW, SoundType.MUD, SoundType.SOUL_SAND, SoundType.SOUL_SOIL, SoundType.ROOTED_DIRT));

    /** What one block of it weighs, 1 to 6. */
    public final int weight;
    public final TagKey<Block> tag = tag("garden_makeshift_family/" + name().toLowerCase(Locale.ROOT));

    Family(int weight) {
        this.weight = weight;
    }

    private static TagKey<Block> tag(String path) {
        return TagKey.create(Registries.BLOCK, DarkTorchMod.id(path));
    }

    @SuppressWarnings("deprecation")
    public static Family of(BlockState b) {
        for (Family f : FIRST) if (b.is(f.tag)) return f;
        for (Family f : values()) if (b.is(f.tag)) return f;
        SoundType s = b.getSoundType();
        for (Family f : values()) if (SOUNDS.getOrDefault(f, Set.of()).contains(s)) return f;
        return STONE;
    }

    /** Whether this can be a part of a body: a plain whole block with nothing written on it, in it or shining from it. */
    public static boolean fits(ItemStack s) {
        return s.getItem() instanceof BlockItem i && s.getComponentsPatch().isEmpty() && fits(i.getBlock().defaultBlockState());
    }

    public static boolean fits(BlockState b) {
        return !b.hasBlockEntity()
                && b.getRenderShape() == RenderShape.MODEL
                && b.getFluidState().isEmpty()
                && b.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)
                && !(b.getBlock() instanceof DarkSource)
                && !(b.getBlock() instanceof MoonBlock)
                && !b.is(REFUSED);
    }
}
