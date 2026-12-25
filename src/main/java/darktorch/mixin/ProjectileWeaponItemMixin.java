package darktorch.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The Full Quiver: a plain arrow or a one-star rocket shot by its wearer isn't spent (and, like Infinity's, can't be picked up). */
@Mixin(ProjectileWeaponItem.class)
abstract class ProjectileWeaponItemMixin {
    @ModifyVariable(method = "useAmmo", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static boolean darktorch$fullQuiver(boolean infinite, ItemStack weapon, ItemStack projectile, LivingEntity holder) {
        return infinite || darktorch.relic.FullQuiver.free(holder, projectile);
    }
}
