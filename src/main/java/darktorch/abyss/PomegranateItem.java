package darktorch.abyss;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Heals and feeds you completely. Then you belong below for a while: see {@link Netzach#BOUND}. */
public class PomegranateItem extends Item {
    public static final int LASTS = 20 * 60 * 5;

    public PomegranateItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity eater) {
        if (eater instanceof ServerPlayer) {
            eater.setHealth(eater.getMaxHealth());
            eater.addEffect(new MobEffectInstance(Netzach.BOUND, LASTS, 0, false, false, true));
        }
        return super.finishUsingItem(stack, level, eater);
    }
}
