package darktorch.garden.dim;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TintedGlassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Dusk Glass (the Dark Room spec, section 3): clear to look through, but light and darkness both stop at it, as at
 * vanilla's tinted glass. Closing a nook with it is what makes the nook a home. What clicks on it do is in {@link Hands}.
 */
public class DuskGlassBlock extends TintedGlassBlock {
    /** Whether its top edge has a dark rail: only under another block. With air above, a player standing over a low window sees in past that edge, and it would cross the Dims' eyes. */
    public static final BooleanProperty RAIL = BooleanProperty.create("rail");

    public DuskGlassBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(RAIL, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RAIL);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(RAIL, !context.getLevel().getBlockState(context.getClickedPos().above()).isAir());
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos beside, BlockState neighbour, RandomSource random) {
        return side == Direction.UP ? state.setValue(RAIL, !neighbour.isAir()) : state;
    }

    /** Its item, which carries the design's one line of text: the warning that comes before the first lamp is placed. */
    static final class Pane extends BlockItem {
        Pane(DuskGlassBlock block, Properties properties) {
            super(block, properties);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
            super.appendHoverText(stack, context, display, out, flag);
            out.accept(Component.translatable(getDescriptionId() + ".tip").withStyle(ChatFormatting.GRAY));
        }
    }
}
