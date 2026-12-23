package darktorch.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import top.theillusivec4.curios.api.CuriosApi;

/** Curios calls, kept in their own class so it only loads when Curios is installed. */
public final class CuriosCompat {
    private CuriosCompat() {}

    public static boolean wears(LivingEntity entity, Item item) {
        var inventory = CuriosApi.getCuriosInventoryOrNull(entity);
        return inventory != null && inventory.isEquipped(item);
    }

    /** Everything in the entity's Curios slots. */
    public static java.util.List<net.minecraft.world.item.ItemStack> worn(LivingEntity entity) {
        var inventory = CuriosApi.getCuriosInventoryOrNull(entity);
        if (inventory == null) return java.util.List.of();
        return inventory.findCurios(s -> !s.isEmpty()).stream().map(r -> r.stack()).toList();
    }
}
