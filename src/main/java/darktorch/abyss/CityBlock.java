package darktorch.abyss;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Something a Heart city would call its own. Taking it is theft, but only while it still stands where the city put it. */
public class CityBlock extends Block {
    public static final BooleanProperty CITY = BooleanProperty.create("city");

    public CityBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CITY, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CITY);
    }
}
