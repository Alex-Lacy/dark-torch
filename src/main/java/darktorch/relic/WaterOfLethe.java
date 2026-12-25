package darktorch.relic;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/**
 * Water of Lethe (relics/build-entries/10-yesod.md): drink, and one permanent change the Abyss has made of you is washed
 * away. Of the changes the entry names, only the Fruit is built, so that is the one it takes. You also forget: your Star
 * Charts go blank and Ariadne's knot is untied. Provisional, for AL's review.
 */
public final class WaterOfLethe extends RelicItem {
    public WaterOfLethe(Properties properties) {
        super(properties, Grade.ASSIAH, false);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 32;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (!(user instanceof ServerPlayer p)) return stack;
        drink(p);
        stack.consume(1, p);
        return stack;
    }

    /** Returns whether a fruit was undone. */
    public static boolean drink(ServerPlayer p) {
        boolean fruit = false;
        for (darktorch.abyss.Eden.Tree t : darktorch.abyss.Eden.Tree.values()) fruit |= darktorch.abyss.Eden.ate(p, t);
        if (fruit) darktorch.abyss.Eden.forget(p);
        forget(p);
        p.level().playSound(null, p.blockPosition(), SoundEvents.GENERIC_DRINK.value(), SoundSource.PLAYERS, 1f, 0.6f);
        p.sendOverlayMessage(Component.translatable(fruit ? "item.darktorch.water_of_lethe.undone" : "item.darktorch.water_of_lethe.nothing"));
        return fruit;
    }

    /** Your Star Charts go blank, and Ariadne's knot is untied: carried or worn. */
    static void forget(ServerPlayer p) {
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) blank(inv.getItem(i));
        List<ItemStack> places = Relics.places(p);
        for (int i = 0; i < places.size(); i++) {
            ItemStack s = places.get(i);
            if (!s.isEmpty() && s.has(Relics.AIM.get()) && (s.is(Relics.STAR_CHART.get()) || s.is(Relics.ARIADNES_THREAD.get()))) {
                ItemStack now = s.copy();
                now.remove(Relics.AIM.get());
                Relics.put(p, i, now);
            }
        }
    }

    private static void blank(ItemStack s) {
        if (s.is(Relics.STAR_CHART.get()) || s.is(Relics.ARIADNES_THREAD.get())) s.remove(Relics.AIM.get());
    }
}
