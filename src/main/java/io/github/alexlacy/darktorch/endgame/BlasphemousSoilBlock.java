package io.github.alexlacy.darktorch.endgame;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Blasphemous Soil: ground that ignores what the world allows. Whatever grows on it (saplings, flowers,
 * mushrooms, grass; it counts as dirt) is forced on, in any light, about as if bone-mealed every couple of
 * minutes. With Dominion, it's in #dominion:ignores_growth_lock for Dominion to honour.
 */
public class BlasphemousSoilBlock extends Block {
    public BlasphemousSoilBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos above = pos.above();
        BlockState plant = level.getBlockState(above);
        if (!(plant.getBlock() instanceof BonemealableBlock b) || random.nextInt(2) != 0) return;
        if (!b.isValidBonemealTarget(level, above, plant, BonemealSource.INTERACTION)) return;
        b.performBonemeal(level, random, above, plant, BonemealSource.INTERACTION);
        level.sendParticles(ParticleTypes.SOUL, above.getX() + 0.5, above.getY() + 0.3, above.getZ() + 0.5, 4, 0.3, 0.2, 0.3, 0.01);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(6) == 0)
            level.addParticle(ParticleTypes.CRIMSON_SPORE, pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), 0, 0, 0);
    }
}
