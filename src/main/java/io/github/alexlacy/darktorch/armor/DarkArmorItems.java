package io.github.alexlacy.darktorch.armor;

import io.github.alexlacy.darktorch.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dark Torch's own dark and abyssal armor items, one of each tier for every vanilla armor piece
 * (darktorch:dark_iron_helmet, darktorch:abyssal_turtle_helmet, ...). Each has its vanilla piece's material,
 * so the same armor, toughness, durability, enchanting and repair, with the dark or abyssal look when worn.
 * Their icons are generated at build time (tools/dark_armor.py), as are the item tags they share with
 * their vanilla pieces (trims, enchantments, piglins, powder snow).
 */
public final class DarkArmorItems {
    private DarkArmorItems() {}

    private record ArmorSet(String prefix, String look, ArmorMaterial material, ArmorType[] types) {}

    private static final ArmorType[] ALL = {ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS};
    private static final ArmorSet[] SETS = {
            new ArmorSet("leather", "leather", ArmorMaterials.LEATHER, ALL),
            new ArmorSet("chainmail", "chainmail", ArmorMaterials.CHAINMAIL, ALL),
            new ArmorSet("copper", "copper", ArmorMaterials.COPPER, ALL),
            new ArmorSet("golden", "gold", ArmorMaterials.GOLD, ALL),
            new ArmorSet("iron", "iron", ArmorMaterials.IRON, ALL),
            new ArmorSet("diamond", "diamond", ArmorMaterials.DIAMOND, ALL),
            new ArmorSet("netherite", "netherite", ArmorMaterials.NETHERITE, ALL),
            new ArmorSet("turtle", "turtle_scute", ArmorMaterials.TURTLE_SCUTE, new ArmorType[] {ArmorType.HELMET}),
    };

    /** "dark_iron_helmet" -> its item, in creative-tab order (every dark piece, then every abyssal one). */
    private static final Map<String, DeferredItem<DarkArmorItem>> ITEMS = new LinkedHashMap<>();

    static void register() {
        for (int tier : new int[] {DarkArmor.DARK, DarkArmor.ABYSSAL}) {
            String prefix = tier == DarkArmor.ABYSSAL ? "abyssal_" : "dark_";
            for (ArmorSet set : SETS) {
                ArmorMaterial m = set.material();
                ArmorMaterial dark = new ArmorMaterial(m.durability(), m.defense(), m.enchantmentValue(), m.equipSound(), m.toughness(),
                        m.knockbackResistance(), m.repairIngredient(), DarkArmor.look(prefix + set.look()));
                for (ArmorType type : set.types()) {
                    String base = set.prefix() + "_" + type.getName();
                    String id = prefix + base;
                    boolean netherite = set.prefix().equals("netherite");
                    ITEMS.put(id, ModBlocks.ITEMS.registerItem(id, p -> new DarkArmorItem(tier, base, p), p -> {
                        p = p.humanoidArmor(dark, type).rarity(tier == DarkArmor.ABYSSAL ? Rarity.RARE : Rarity.UNCOMMON);
                        return netherite ? p.fireResistant() : p;
                    }));
                }
            }
        }
    }

    /** Dark Torch's version of a vanilla armor piece at a tier, or null if it has none (modded armor). */
    public static Item of(Item vanilla, int tier) {
        var key = BuiltInRegistries.ITEM.getKey(vanilla);
        if (!"minecraft".equals(key.getNamespace())) return null;
        DeferredItem<DarkArmorItem> item = ITEMS.get((tier == DarkArmor.ABYSSAL ? "abyssal_" : "dark_") + key.getPath());
        return item == null ? null : item.get();
    }

    /** One of every piece, dark ones first. */
    public static List<ItemStack> all() {
        List<ItemStack> out = new ArrayList<>();
        for (var item : ITEMS.values()) out.add(new ItemStack(item.get()));
        return out;
    }
}
