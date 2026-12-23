package darktorch.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import darktorch.abyss.Gevurah;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A full stomach heals nothing in Gevurah: as far as eating goes, nobody there is hurt. */
@Mixin(FoodData.class)
abstract class FoodDataMixin {
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isHurt()Z"))
    private boolean darktorch$openWounds(boolean hurt, @Local(argsOnly = true) ServerPlayer player) {
        return hurt && !Gevurah.open(player);
    }
}
