package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/** One thing that hangs by itself under a bough: a ball of mistletoe, a fruit. */
public class Mistletoe extends StrandsBlock {
    public Mistletoe(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState above = level.getBlockState(pos.above());
        return !above.is(this) && (super.canSurvive(state, level, pos) || above.is(AbyssBlocks.LAUREL_LEAVES.get()) || above.is(AbyssBlocks.HEARTWOOD_LEAVES.get()));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {}
}
