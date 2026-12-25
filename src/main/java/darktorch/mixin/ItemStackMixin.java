package darktorch.mixin;

import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The Belt of Truth: gear its wearer has stops at one durability. */
@Mixin(ItemStack.class)
abstract class ItemStackMixin {
    @ModifyVariable(method = "applyDamage(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int darktorch$belt(int damage, int same, @Nullable LivingEntity entity, Consumer<ItemStack> onBreak) {
        return entity == null ? damage : darktorch.relic.BeltOfTruth.spare((ItemStack) (Object) this, damage, entity);
    }
}
