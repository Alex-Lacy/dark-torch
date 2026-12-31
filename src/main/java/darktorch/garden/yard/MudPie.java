package darktorch.garden.yard;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A mud pie a stone child has made (The Yard, section 8): one more perch, till there's nobody near to play on it. It drops nothing. */
public final class MudPie extends Block {
    private static final int LOOKS = 100, LEFT = Lives.SEEN;
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 10, 14);

    MudPie(BlockBehaviour.Properties p) {
        super(p);
    }

    static void put(ServerLevel level, BlockPos at) {
        level.setBlockAndUpdate(at, YardToys.MUD_PIE.get().defaultBlockState());
        level.scheduleTick(at, YardToys.MUD_PIE.get(), LOOKS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.players().stream().anyMatch(p -> p.blockPosition().closerThan(pos, LEFT))) level.scheduleTick(pos, this, LOOKS);
        else level.removeBlock(pos, false);
    }
}
