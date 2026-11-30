package io.github.alexlacy.darktorch.armor;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

/** A dark or abyssal version of a vanilla armor piece: the same stats, with its own look and icon. */
public final class DarkArmorItem extends Item {
    public final int tier;
    /** The vanilla piece it was made from, e.g. iron_helmet. */
    public final String base;

    DarkArmorItem(int tier, String base, Properties properties) {
        super(properties);
        this.tier = tier;
        this.base = base;
    }

    public Item vanilla() {
        return BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(base));
    }
}
