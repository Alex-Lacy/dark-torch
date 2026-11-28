package io.github.alexlacy.darktorch.endgame;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;

/**
 * Where the angel gear can be worn: its own armor slot, or (with Curios installed) a Curios slot, the
 * halos in "head" and the Divine Wings in "back", which leaves the real helmet and chestplate free.
 */
public final class Worn {
    private Worn() {}

    private static final boolean CURIOS = ModList.get().isLoaded("curios");

    public static boolean has(LivingEntity entity, Item item, EquipmentSlot slot) {
        return entity.getItemBySlot(slot).is(item) || inCurios(entity, item);
    }

    /** True if the item sits in one of the entity's Curios slots (false without Curios). */
    public static boolean inCurios(LivingEntity entity, Item item) {
        return CURIOS && io.github.alexlacy.darktorch.compat.CuriosCompat.wears(entity, item);
    }

    public static boolean curiosLoaded() {
        return CURIOS;
    }
}
