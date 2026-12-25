package darktorch.mixin.client;

import darktorch.relic.Hoard;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A hoarder's row of pack sits beside the inventory: a click on it is on a place, not outside, which would throw what is held. */
@Mixin({AbstractContainerScreen.class, AbstractRecipeBookScreen.class})
abstract class ClickedOutsideMixin {
    @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
    private void darktorch$row(double mx, double my, int left, int top, CallbackInfoReturnable<Boolean> cir) {
        for (Slot s : ((AbstractContainerScreen<?>) (Object) this).getMenu().slots)
            if (s instanceof Hoard.Place && s.isActive() && mx >= left + s.x - 1 && mx < left + s.x + 17 && my >= top + s.y - 1 && my < top + s.y + 17) {
                cir.setReturnValue(false);
                return;
            }
    }
}
