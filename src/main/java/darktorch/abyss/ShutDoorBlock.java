package darktorch.abyss;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** One piece of the carving across Malkuth's shut door, three wide and six tall, counted from the top left as you face it. */
public class ShutDoorBlock extends HorizontalDirectionalBlock {
    public static final int WIDE = 3, TALL = 6;
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, WIDE * TALL - 1);

    public ShutDoorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }
}
