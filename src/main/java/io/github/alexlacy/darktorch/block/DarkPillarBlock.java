package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Dark froglights. */
public class DarkPillarBlock extends RotatedPillarBlock implements DarkSource {
    private final Block twin;

    public DarkPillarBlock(Block twin, Properties properties) {
        super(properties);
        this.twin = twin;
    }

    @Override
    public Block twin() {
        return twin;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        VoidMotes.drift(state, level, pos, random);
    }
}
