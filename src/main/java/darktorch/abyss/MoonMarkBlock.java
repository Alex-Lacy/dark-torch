package darktorch.abyss;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Violet rock with the Moon let into it in one of its phases, so that a row of them is a month. */
public class MoonMarkBlock extends Block {
    public static final IntegerProperty PHASE = MoonDialBlock.PHASE;

    public MoonMarkBlock(BlockBehaviour.Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(PHASE, 0));
    }

    /** The mark for a place along a row, a new Moon every eight. */
    static BlockState at(long along) {
        return AbyssBlocks.CRESCENT_VIOLET_ROCK.get().defaultBlockState().setValue(PHASE, (int) Math.floorMod(along, 8L));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PHASE);
    }

    /** Set in a row, each is a day further on than the last. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return at((long) context.getClickedPos().getX() + context.getClickedPos().getZ());
    }
}
