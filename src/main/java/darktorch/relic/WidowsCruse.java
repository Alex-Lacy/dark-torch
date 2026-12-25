package darktorch.relic;

import darktorch.abyss.AbyssBlocks;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/**
 * The Widow's Cruse (relics/build-entries/05-chesed.md): while worn it fills with a Flask of Anointing Oil every 10 minutes,
 * holding 3. Its key takes one to hand. The flasks it makes are worth nothing to the Tithe Coffer.
 */
public final class WidowsCruse extends RelicItem implements RelicItem.Power {
    static final int EVERY = 20 * 60 * 10, MOST = 3;

    public WidowsCruse(Properties properties) {
        super(properties, Grade.ASSIAH, false);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        out.accept(Component.translatable("item.darktorch.widows_cruse.holds", stack.getOrDefault(Relics.FLASKS.get(), 0), MOST).withStyle(ChatFormatting.GOLD));
    }

    /** Every second, for a wearer: another flask when its time has come. */
    static void tick(ServerPlayer p) {
        if (!Relics.isWorn(p, Relics.WIDOWS_CRUSE.get())) return;
        long now = p.level().getGameTime();
        for (ItemStack s : Relics.worn(p)) {
            if (!s.is(Relics.WIDOWS_CRUSE.get())) continue;
            int have = s.getOrDefault(Relics.FLASKS.get(), 0);
            Long next = s.get(Relics.SPENT.get());
            if (have >= MOST) {
                if (next != null) Relics.change(p, Relics.WIDOWS_CRUSE.get(), st -> st.remove(Relics.SPENT.get()));
            } else if (next == null) {
                Relics.change(p, Relics.WIDOWS_CRUSE.get(), st -> st.set(Relics.SPENT.get(), now + EVERY));
            } else if (now >= next) {
                Relics.change(p, Relics.WIDOWS_CRUSE.get(), st -> {
                    st.set(Relics.FLASKS.get(), have + 1);
                    st.set(Relics.SPENT.get(), now + EVERY);
                });
            }
            return;
        }
    }

    @Override
    public boolean power(ServerPlayer p, ItemStack stack) {
        int have = stack.getOrDefault(Relics.FLASKS.get(), 0);
        if (have <= 0) return false;
        stack.set(Relics.FLASKS.get(), have - 1);
        if (have >= MOST) stack.set(Relics.SPENT.get(), p.level().getGameTime() + EVERY);
        ItemStack flask = new ItemStack(AbyssBlocks.ANOINTING_OIL.get());
        flask.set(Relics.CRUSE_MADE.get(), true);
        if (!p.getInventory().add(flask)) p.drop(flask, false, net.minecraft.util.Prediction.SERVER_ONLY);
        p.level().playSound(null, p.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.8f, 0.9f);
        return true;
    }
}
