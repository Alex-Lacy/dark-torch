package darktorch.relic;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;

/** A Page of Raziel: one of twelve short notes on what waits further down. Fire and explosions don't harm it. */
public final class PageItem extends RelicItem {
    public static final int PAGES = 12;
    private static final String[] NUMERALS = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII"};

    PageItem(Properties properties) {
        super(properties, Grade.HUSK, false);
    }

    /** One of the twelve, from 0. A lectern can hold it open like any written page. */
    public static ItemStack page(int which) {
        ItemStack stack = new ItemStack(Relics.PAGE_OF_RAZIEL.get());
        stack.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough("Page of Raziel, " + NUMERALS[which]), "Raziel", 0,
                List.of(Filterable.passThrough(Component.translatable("page.darktorch.raziel." + (which + 1)))), true));
        return stack;
    }

    @Override
    public void inventoryTick(ItemStack stack, net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity owner, net.minecraft.world.entity.EquipmentSlot slot) {
        // From a command, a chest or the creative tab it comes blank, and settles on one of the twelve.
        if (!stack.has(DataComponents.WRITTEN_BOOK_CONTENT)) stack.set(DataComponents.WRITTEN_BOOK_CONTENT, page(level.getRandom().nextInt(PAGES)).get(DataComponents.WRITTEN_BOOK_CONTENT));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer p) p.openItemGui(p.getItemInHand(hand), hand);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        out.accept(grade.title());
        out.accept(Component.translatable("item.darktorch.page_of_raziel.does").withStyle(ChatFormatting.GRAY));
    }
}
