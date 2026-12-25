package darktorch.relic;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

/** A relic that is set down to work: named in its grade's colour and described as a relic is. */
public class PlacedRelicItem extends BlockItem {
    final Grade grade;

    PlacedRelicItem(Block block, Properties properties, Grade grade) {
        super(block, properties);
        this.grade = grade;
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withColor(grade.colour);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        out.accept(grade.title());
        // Its name is the block's, but what it does is written under the item's own key.
        String key = "item.darktorch." + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(this).getPath();
        out.accept(Component.translatable(key + ".does").withStyle(ChatFormatting.GRAY));
        out.accept(Component.translatable(key + ".lore").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
