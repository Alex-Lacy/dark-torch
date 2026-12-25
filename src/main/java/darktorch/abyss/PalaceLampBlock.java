package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** The lamps of the King's palaces. A spark of the storm is shut in each, and now and then it shows at a face. */
public class PalaceLampBlock extends Block {
    public PalaceLampBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(9) != 0) return;
        Direction d = Direction.getRandom(random);
        if (level.getBlockState(pos.relative(d)).isSolidRender()) return;
        double x = random.nextDouble() - 0.5, y = random.nextDouble() - 0.5, z = random.nextDouble() - 0.5;
        level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5 + (d.getStepX() == 0 ? x : d.getStepX() * 0.55), pos.getY() + 0.5 + (d.getStepY() == 0 ? y : d.getStepY() * 0.55), pos.getZ() + 0.5 + (d.getStepZ() == 0 ? z : d.getStepZ() * 0.55), 0, 0, 0);
    }
}
