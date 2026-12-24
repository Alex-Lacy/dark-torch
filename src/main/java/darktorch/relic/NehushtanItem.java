package darktorch.relic;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

/** Nehushtan in the hand: set it down to stand it up. Named and described as a relic is. */
public final class NehushtanItem extends BlockItem {
    NehushtanItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withColor(Grade.ASSIAH.colour);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        out.accept(Grade.ASSIAH.title());
        out.accept(Component.translatable("item.darktorch.nehushtan.does").withStyle(ChatFormatting.GRAY));
        out.accept(Component.translatable("item.darktorch.nehushtan.lore").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
