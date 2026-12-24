package darktorch.abyss;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** A great white feather standing in the ash where a wing shed it. Great ones stand twice as tall. */
public class PinionBlock extends AbyssPlantBlock {
    public static final BooleanProperty GREAT = BooleanProperty.create("great");

    public PinionBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(GREAT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(GREAT);
    }
}
