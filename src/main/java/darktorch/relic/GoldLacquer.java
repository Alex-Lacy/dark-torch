package darktorch.relic;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;

/**
 * Gold Lacquer (relics/build-entries/07-tiferet.md): used with a worn tool, weapon or piece of armour in the other hand, it
 * mends it completely and leaves gold seams on it for good. One use. Wrought's tools are left alone until that thread says yes.
 */
public final class GoldLacquer extends RelicItem {
    public GoldLacquer(Properties properties) {
        super(properties, Grade.ASSIAH, false);
    }

    /** Whether a thing can be mended by it: worn, and not one of Wrought's. */
    static boolean mends(ItemStack s) {
        return !s.isEmpty() && s.isDamageableItem() && s.isDamaged() && !net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("wrought");
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack lacquer = player.getItemInHand(hand), other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!mends(other)) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        mend(other);
        if (!player.getAbilities().instabuild) lacquer.shrink(1);
        level.playSound(null, player.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 0.7f, 1.4f);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Mends a thing whole and marks it with its gold seams. */
    static void mend(ItemStack s) {
        s.setDamageValue(0);
        if (Boolean.TRUE.equals(s.get(Relics.LACQUERED.get()))) return;
        s.set(Relics.LACQUERED.get(), true);
        ItemLore lore = s.getOrDefault(DataComponents.LORE, ItemLore.EMPTY);
        s.set(DataComponents.LORE, lore.withLineAdded(Component.translatable("item.darktorch.gold_lacquer.seams").withStyle(ChatFormatting.GOLD)));
    }
}
