package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Works as a redstone torch; drinks light while lit (powered torches go out and stop absorbing). */
public class DarkRedstoneTorchBlock extends RedstoneTorchBlock implements DarkSource {
    private final Block twin;

    public DarkRedstoneTorchBlock(Block twin, Properties properties) {
        super(properties);
        this.twin = twin;
    }

    @Override
    public Block twin() {
        return twin;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        VoidMotes.drift(state, level, pos, random, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5);
    }
}
