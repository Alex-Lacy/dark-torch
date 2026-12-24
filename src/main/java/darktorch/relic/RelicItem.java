package darktorch.relic;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** A relic: named in its grade's colour, saying where it's worn and what it does, and put on by using it. */
public class RelicItem extends Item {
    public final Grade grade;
    /** Only one can be in a world at a time (RelicRegister). */
    public final boolean unique;

    public RelicItem(Properties properties, Grade grade, boolean unique) {
        super(properties);
        this.grade = grade;
        this.unique = unique;
    }

    /** A worn relic that does something when asked, with one of the three relic keys. */
    public interface Power {
        /** Returns whether it did anything. */
        boolean power(ServerPlayer player, ItemStack stack);

        /** Its key held for two seconds. Returns whether it did anything. */
        default boolean hold(ServerPlayer player, ItemStack stack) {
            return false;
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withColor(grade.colour);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        var line = grade.title();
        if (unique) line.append(Component.translatable("relic.darktorch.unique").withStyle(ChatFormatting.GRAY));
        for (RelicSlot slot : RelicSlot.values())
            if (slot.takes(stack)) line.append(Component.literal("  ").append(slot.title()).withStyle(ChatFormatting.DARK_GRAY));
        out.accept(line);
        out.accept(Component.translatable(getDescriptionId() + ".does").withStyle(ChatFormatting.GRAY));
        out.accept(Component.translatable(getDescriptionId() + ".lore").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return putOn(level, player, player.getItemInHand(hand));
    }

    /** Puts a held thing on in its relic slot, handing back whatever it replaces. */
    static InteractionResult putOn(Level level, Player player, ItemStack stack) {
        if (!Relics.wearable(stack)) return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        ItemStack back = Relics.putOn(p, stack.copyWithCount(1));
        if (back == null) return InteractionResult.FAIL;
        stack.shrink(1);
        level.playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_GOLD.value(), SoundSource.PLAYERS, 0.8f, 1.2f);
        if (stack.isEmpty()) return InteractionResult.SUCCESS_SERVER.heldItemTransformedTo(back);
        if (!back.isEmpty() && !player.getInventory().add(back)) player.drop(back, false, net.minecraft.util.Prediction.SERVER_ONLY);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Fallen out of the bottom of a world, an item is only thrown away, so a one-of-a-kind relic is given back first. */
    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (unique && entity.getY() < entity.level().getMinY() - 64) {
            RelicRegister.vanished(entity);
            entity.discard();
            return true;
        }
        return super.onEntityItemUpdate(stack, entity);
    }

    @Override
    public void onDestroyed(ItemEntity entity, DamageSource source) {
        super.onDestroyed(entity, source);
        if (unique && entity.level() instanceof net.minecraft.server.level.ServerLevel level) RelicRegister.of(level).lost(this);
    }
}
