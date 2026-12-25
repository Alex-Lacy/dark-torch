package darktorch.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A place in a player's own pack asks the pack how big a stack may be, so a hoarder's bigger stacks work in menus too. */
@Mixin(Slot.class)
abstract class SlotMixin {
    @Shadow @Final public Container container;

    @Inject(method = "getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I", at = @At("HEAD"), cancellable = true)
    private void darktorch$hoard(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (container instanceof Inventory inv && darktorch.relic.Hoard.level(inv.player) > 0) cir.setReturnValue(((Container) inv).getMaxStackSize(stack));
    }
}
