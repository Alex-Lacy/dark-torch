package darktorch.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import darktorch.abyss.AbyssRules;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Veilbark is a full block, so it can't be a ladder of its own: whoever is pressed against it counts as on one. */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @ModifyReturnValue(method = "onClimbable", at = @At("RETURN"))
    private boolean darktorch$veilbark(boolean climbing) {
        return climbing || AbyssRules.onVeilbark((LivingEntity) (Object) this);
    }
}
