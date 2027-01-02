package darktorch.alchemy;

import darktorch.relic.Grade;
import darktorch.relic.RelicItem;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** A receipt: a page that says how to make one great work. Carried, never used up. Which one it is, is a component, so a new one needs no new item. */
public final class ReceiptItem extends RelicItem {
    private static final int MOST_LINES = 8;

    ReceiptItem(Properties properties) {
        super(properties, Grade.ASSIAH, false);
    }

    public static ItemStack of(Identifier receipt) {
        ItemStack s = new ItemStack(Alchemy.RECEIPT.get());
        s.set(Alchemy.RECEIPT_OF, receipt);
        return s;
    }

    private static String key(ItemStack stack) {
        Identifier id = stack.get(Alchemy.RECEIPT_OF);
        return id == null ? null : "receipt." + id.getNamespace() + "." + id.getPath();
    }

    @Override
    public Component getName(ItemStack stack) {
        String key = key(stack);
        return key == null ? super.getName(stack) : Component.translatable("item.darktorch.receipt.of", Component.translatable(key)).withColor(grade.colour);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        String key = key(stack);
        if (key == null) return;
        for (int i = 1; i <= MOST_LINES && net.minecraft.locale.Language.getInstance().has(key + "." + i); i++)
            out.accept(Component.translatable(key + "." + i).withStyle(ChatFormatting.WHITE));
    }
}
