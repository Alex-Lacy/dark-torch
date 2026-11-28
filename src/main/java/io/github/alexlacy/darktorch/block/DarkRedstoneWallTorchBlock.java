package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedstoneWallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;

public class DarkRedstoneWallTorchBlock extends RedstoneWallTorchBlock implements DarkSource {
    private final Block twin;

    public DarkRedstoneWallTorchBlock(Block twin, Properties properties) {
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
        Direction away = state.getValue(FACING).getOpposite();
        VoidMotes.drift(state, level, pos, random, pos.getX() + 0.5 + 0.27 * away.getStepX(), pos.getY() + 0.92, pos.getZ() + 0.5 + 0.27 * away.getStepZ());
    }
}
