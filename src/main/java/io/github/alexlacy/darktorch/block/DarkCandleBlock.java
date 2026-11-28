package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Lights with flint and steel like any candle; a lit one drinks 3 light per candle. */
public class DarkCandleBlock extends CandleBlock implements DarkSource {
    private final Block twin;

    public DarkCandleBlock(Block twin, Properties properties) {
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
        for (Vec3 o : getParticleOffsets(state)) {
            if (random.nextFloat() < 0.4f) VoidMotes.flame(level, random, pos.getX() + o.x, pos.getY() + o.y, pos.getZ() + o.z);
        }
        VoidMotes.drift(state, level, pos, random, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5);
    }
}
