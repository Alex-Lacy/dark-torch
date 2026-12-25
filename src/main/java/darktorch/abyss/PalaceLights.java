package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** What lights the King's palaces, besides the slits in the crown: candles under a roof, and drops of glass out in the rain. */
final class PalaceLights {
    private PalaceLights() {}

    /** Three candles in a cage of marble. The flames are in the model; near by, they also smoke. */
    static final class Cage extends Block {
        private static final double[][] WICKS = {{3.6, 9, 5}, {10.8, 11, 3.8}, {7.6, 7.4, 11.4}};

        Cage(Properties properties) {
            super(properties);
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (random.nextInt(6) != 0) return;
            double[] w = WICKS[random.nextInt(3)];
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + w[0] / 16, pos.getY() + w[1] / 16, pos.getZ() + w[2] / 16, 0, 0, 0);
        }
    }

    /** A drop of glass with a light in it, standing on a dish or hanging. */
    static final class Drop extends Block {
        static final BooleanProperty HANGING = BlockStateProperties.HANGING;
        private static final VoxelShape STANDING = Block.box(2, 0, 2, 14, 15.6, 14), HUNG = Block.box(3, 0, 3, 13, 16, 13);

        Drop(Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(HANGING, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(HANGING);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(HANGING, context.getClickedFace() == Direction.DOWN);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return state.getValue(HANGING) ? HUNG : STANDING;
        }
    }
}
