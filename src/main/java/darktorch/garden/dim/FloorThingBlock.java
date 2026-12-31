package darktorch.garden.dim;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * One of the Abyss's light-things lying in a cell (the Dark Room spec, sections 4 and 10), where it draws its floor's
 * deep kind. It has no item of its own: the thing itself is set down through the glass, and comes back out as it was.
 */
public class FloorThingBlock extends Block {
    /** Which floor's thing it is, Keter 0 to Malkuth 10. */
    public static final IntegerProperty FLOOR = IntegerProperty.create("floor", 0, 10);
    /** The way it lies: to the glass. */
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.core.Direction> FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 6, 12);

    public FloorThingBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FLOOR, 0).setValue(FACING, net.minecraft.core.Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FLOOR, FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(Sparks.thing(state.getValue(FLOOR)));
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return Sparks.thing(state.getValue(FLOOR));
    }
}
