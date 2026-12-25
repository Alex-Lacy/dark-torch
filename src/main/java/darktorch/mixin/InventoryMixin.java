package darktorch.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** A hoarder's pack holds bigger stacks (Pareidolia's hoarding boon): the pack asks this when it adds or merges. */
@Mixin(Inventory.class)
abstract class InventoryMixin {
    @Shadow @Final public Player player;

    public int getMaxStackSize(ItemStack stack) {
        int usual = Math.min(((Inventory) (Object) this).getMaxStackSize(), stack.getMaxStackSize());
        return darktorch.relic.Hoard.most(player, stack, usual);
    }
}
