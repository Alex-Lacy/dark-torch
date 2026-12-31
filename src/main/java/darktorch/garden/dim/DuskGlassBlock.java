package darktorch.garden.dim;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.TintedGlassBlock;

/**
 * Dusk Glass (the Dark Room spec, section 3): clear to look through, but light and darkness both stop at it, as at
 * vanilla's tinted glass. Closing a nook with it is what makes the nook a home. What clicks on it do is in {@link Hands}.
 */
public class DuskGlassBlock extends TintedGlassBlock {
    public DuskGlassBlock(Properties properties) {
        super(properties);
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
