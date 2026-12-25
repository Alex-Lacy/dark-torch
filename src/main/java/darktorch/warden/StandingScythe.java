package darktorch.warden;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Grave Warden's scythe, left standing where the paths of its graveyard cross, blade in the earth: whoever sees it knows that this graveyard has
 * been laid to rest. It can't be broken or taken.
 */
public class StandingScythe extends Block implements EntityBlock {
    /** Ticks it takes to come down out of the dark. */
    public static final int FALL = 8;
    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 24, 12);

    public StandingScythe(Properties properties) {
        super(properties);
    }

    /** Sends it down to stand here, or on the first clear block above. */
    public static void fall(ServerLevel level, BlockPos at) {
        for (int up = 0; up < 6; up++) {
            BlockPos p = at.above(up);
            if (level.getBlockState(p).is(GraveWardens.STANDING_SCYTHE.get())) return;
            if (!level.getBlockState(p).canBeReplaced()) continue;
            level.setBlock(p, GraveWardens.STANDING_SCYTHE.get().defaultBlockState(), UPDATE_ALL);
            level.blockEvent(p, GraveWardens.STANDING_SCYTHE.get(), 0, 0);
            level.scheduleTick(p, GraveWardens.STANDING_SCYTHE.get(), FALL);
            return;
        }
    }

    /** It strikes the ground. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.playSound(null, pos, WardenSounds.CLANG.get(), SoundSource.HOSTILE, 3, 0.5f);
        level.playSound(null, pos, WardenSounds.KNELL.get(), SoundSource.HOSTILE, 4, 0.5f);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(pos.below())), pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, 40, 0.5, 0.1, 0.5, 0.15);
        level.sendParticles(ParticleTypes.SOUL, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 12, 0.5, 0.3, 0.5, 0.04);
    }

    @Override
    protected boolean triggerEvent(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, int id, int data) {
        if (level.getBlockEntity(pos) instanceof Standing s) s.fell = level.getGameTime();
        return true;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Standing(pos, state);
    }

    /** Holds nothing: it's here so the scythe can be drawn. */
    public static class Standing extends BlockEntity {
        /** When it began to fall, for whoever was there to see it. */
        public long fell = Long.MIN_VALUE / 2;

        public Standing(BlockPos pos, BlockState state) {
            super(GraveWardens.STANDING_SCYTHE_ENTITY.get(), pos, state);
        }
    }
}
