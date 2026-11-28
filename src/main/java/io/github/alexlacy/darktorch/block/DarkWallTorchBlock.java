package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;

public class DarkWallTorchBlock extends WallTorchBlock implements DarkSource {
    private final Block twin;

    public DarkWallTorchBlock(Block twin, Properties properties) {
        super(ParticleTypes.SMOKE, properties);
        this.twin = twin;
    }

    @Override
    public Block twin() {
        return twin;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Direction away = state.getValue(FACING).getOpposite();
        double x = pos.getX() + 0.5 + 0.27 * away.getStepX();
        double y = pos.getY() + 0.92;
        double z = pos.getZ() + 0.5 + 0.27 * away.getStepZ();
        VoidMotes.flame(level, random, x, y, z);
        VoidMotes.drift(state, level, pos, random, x, y, z);
    }
}
