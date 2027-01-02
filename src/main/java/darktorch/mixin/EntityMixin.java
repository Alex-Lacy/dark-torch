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
        if ((Object) this instanceof Player p && (darktorch.relic.ShoesOfPeace.unheard(p) || darktorch.relic.HodRelics.glory(p))) cir.setReturnValue(true);
    }

    /** The Reading-Glass: on its wearer's screen, nothing beyond 24 blocks is outlined. Before the Wedjat, which it overrules. */
    @Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
    private void darktorch$readingGlass(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (self.level().isClientSide() && darktorch.relic.ReadingGlass.blurred(self)) cir.setReturnValue(false);
    }

    /** The Wedjat: on its wearer's screen, and on the screens of those it outlines, the outline shows through walls. */
    @Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
    private void darktorch$wedjat(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (self.level().isClientSide() && darktorch.relic.Wedjat.outlined(self)) cir.setReturnValue(true);
    }

    /** Scent and Keen Sight, from the pot: on the drinker's own screen only. */
    @Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
    private void darktorch$scent(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (self.level().isClientSide() && darktorch.alchemy.Scent.outlined(self)) cir.setReturnValue(true);
    }
}
