package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Mercy Blossom: pale blue flowers in hanging clusters, always running with water and always shedding. */
public class BlossomBlock extends StrandsBlock {
    public BlossomBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(14) == 0 && level.getBlockState(pos.below()).isAir())
            level.addParticle(random.nextBoolean() ? ParticleTypes.FALLING_WATER : ParticleTypes.SNOWFLAKE, pos.getX() + random.nextDouble(), pos.getY(), pos.getZ() + random.nextDouble(), 0, -0.02, 0);
    }
}
