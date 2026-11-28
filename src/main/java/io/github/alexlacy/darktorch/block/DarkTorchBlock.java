package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Dark torch, dark soul torch, dark copper torch: a black flame that sinks instead of rising. */
public class DarkTorchBlock extends TorchBlock implements DarkSource {
    private final Block twin;

    public DarkTorchBlock(Block twin, Properties properties) {
        super(ParticleTypes.SMOKE, properties);
        this.twin = twin;
    }

    @Override
    public Block twin() {
        return twin;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double x = pos.getX() + 0.5, y = pos.getY() + 0.7, z = pos.getZ() + 0.5;
        VoidMotes.flame(level, random, x, y, z);
        VoidMotes.drift(state, level, pos, random, x, y, z);
    }
}
