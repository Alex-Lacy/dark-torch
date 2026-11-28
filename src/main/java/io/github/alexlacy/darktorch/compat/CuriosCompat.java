package io.github.alexlacy.darktorch.compat;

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
}
