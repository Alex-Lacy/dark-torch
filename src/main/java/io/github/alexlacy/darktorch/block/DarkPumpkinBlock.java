package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Dark jack o'lantern. Not a carved pumpkin as far as golems are concerned. */
public class DarkPumpkinBlock extends CarvedPumpkinBlock implements DarkSource {
    private final Block twin;

    public DarkPumpkinBlock(Block twin, Properties properties) {
        super(properties);
        this.twin = twin;
    }

    @Override
    public Block twin() {
        return twin;
    }

    /** No golem or copper-golem building: a dark jack o'lantern only drinks light. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        VoidMotes.drift(state, level, pos, random);
    }
}
