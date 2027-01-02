package darktorch.alchemy;

import darktorch.DarkTorchMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The fire under a pot: civil is gentle, martial is fierce. Which blocks are which is three block tags, so another mod's fire can be added. */
public enum Heat {
    NONE, CIVIL, MARTIAL;

    private static final TagKey<Block> GENTLE = tag("civil"), FIERCE = tag("martial"), SOUL = tag("soul");

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, DarkTorchMod.id("pot_heat/" + name));
    }

    /** What's burning right under a pot. Anything that can be lit and isn't gives none. Soul fire has no work of its own yet, and counts as civil. */
    public static Heat under(BlockGetter level, BlockPos pot) {
        BlockState s = level.getBlockState(pot.below());
        if (s.hasProperty(BlockStateProperties.LIT) && !s.getValue(BlockStateProperties.LIT)) return NONE;
        return s.is(FIERCE) ? MARTIAL : s.is(GENTLE) || s.is(SOUL) ? CIVIL : NONE;
    }
}
