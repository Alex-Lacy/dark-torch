package darktorch.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The Shoes of Peace: pressure plates and tripwires don't know the wearer is there, unless they sneak on purpose. */
@Mixin(Entity.class)
abstract class EntityMixin {
    @Inject(method = "isIgnoringBlockTriggers", at = @At("HEAD"), cancellable = true)
    private void darktorch$shoesOfPeace(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof Player p && darktorch.relic.ShoesOfPeace.unheard(p)) cir.setReturnValue(true);
    }
}
