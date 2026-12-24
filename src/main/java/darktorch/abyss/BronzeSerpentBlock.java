package darktorch.abyss;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A copper snake wound round a pole. Looking at it cures the serpents' bite: see {@link Serpents}. */
public class BronzeSerpentBlock extends Block {
    private static final VoxelShape SHAPE = Block.column(10, 0, 16);

    public BronzeSerpentBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
