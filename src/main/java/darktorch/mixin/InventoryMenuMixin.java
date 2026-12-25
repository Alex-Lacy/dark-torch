package darktorch.mixin;

import darktorch.relic.Hoard;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The row of pack a hoarder gains: nine places at the end of the inventory's own menu, there only while the row is open. */
@Mixin(InventoryMenu.class)
abstract class InventoryMenuMixin extends AbstractContainerMenu {
    protected InventoryMenuMixin(MenuType<?> type, int id) {
        super(type, id);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void darktorch$row(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
        for (int i = 0; i < Hoard.ROW; i++) addSlot(new Hoard.Place(owner, i, Hoard.ROW_X, Hoard.ROW_Y + i * 18));
    }
}
