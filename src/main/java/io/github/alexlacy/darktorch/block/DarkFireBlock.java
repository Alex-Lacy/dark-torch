package io.github.alexlacy.darktorch.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Dark fire and abyssal fire: black flames that burn like soul fire (they sit on any solid top, never
 * spread and never burn out) but drink the light ordinary fire would give. Lit with a darkness striker,
 * or left behind by a dark creeper's blast.
 */
public class DarkFireBlock extends BaseFireBlock implements DarkSource {
    private final Block twin;

    public DarkFireBlock(Block twin, Properties properties) {
        super(properties, 2.0f);
        this.twin = twin;
    }

    @Override
    public Block twin() {
        return twin;
    }

    @Override
    protected boolean canBurn(BlockState state) {
        return true;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction,
                                     BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(24) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS,
                    0.6f + random.nextFloat() * 0.4f, 0.5f + random.nextFloat() * 0.3f, false);
        }
        for (int i = 0; i < 2; i++) {
            VoidMotes.flame(level, random, pos.getX() + random.nextDouble(), pos.getY() + 0.3 + random.nextDouble() * 0.6, pos.getZ() + random.nextDouble());
        }
        VoidMotes.drift(state, level, pos, random, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5);
    }
}
