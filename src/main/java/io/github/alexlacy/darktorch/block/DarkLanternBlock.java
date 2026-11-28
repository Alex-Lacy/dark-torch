package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

public class DarkLanternBlock extends LanternBlock implements DarkSource {
    private final Block twin;

    public DarkLanternBlock(Block twin, Properties properties) {
        super(properties);
        this.twin = twin;
    }

    @Override
    public Block twin() {
        return twin;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double y = pos.getY() + (state.getValue(HANGING) ? 0.45 : 0.3);
        VoidMotes.drift(state, level, pos, random, pos.getX() + 0.5, y, pos.getZ() + 0.5);
    }
}
