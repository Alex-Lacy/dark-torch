package io.github.alexlacy.darktorch.armor;

import com.mojang.serialization.MapCodec;
import io.github.alexlacy.darktorch.ModBlocks;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Armor piece in the middle, seven dark (or abyssal) wool round it, and a dark (or abyssal) core in the
 * bottom middle: the same piece back, darkened. The piece is copied, not remade, so it keeps its damage
 * (crafting doesn't repair it), enchantments and trims. Dark armor can be taken on to abyssal.
 */
public class DarkenArmorRecipe extends CustomRecipe {
    public static final DarkenArmorRecipe INSTANCE = new DarkenArmorRecipe();
    public static final RecipeSerializer<DarkenArmorRecipe> SERIALIZER = new RecipeSerializer<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE));

    /** The tier this grid darkens its armor to, or 0 if it isn't the recipe. */
    private static int tier(CraftingInput in) {
        if (in.width() != 3 || in.height() != 3) return 0;
        ItemStack core = in.getItem(1, 2);
        int tier = core.is(ModBlocks.DARK_CORE.get()) ? DarkArmor.DARK : core.is(ModBlocks.ABYSSAL_CORE.get()) ? DarkArmor.ABYSSAL : 0;
        if (tier == 0) return 0;
        Item wool = (tier == DarkArmor.ABYSSAL ? ModBlocks.ABYSSAL_WOOL : ModBlocks.DARK_WOOL).get().asItem();
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                if (x == 1 && (y == 1 || y == 2)) continue;
                if (!in.getItem(x, y).is(wool)) return 0;
            }
        }
        ItemStack armor = in.getItem(1, 1);
        if (armor.getCount() != 1 || !DarkArmor.isArmor(armor) || DarkArmor.tier(armor) >= tier) return 0;
        return tier;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return tier(input) > 0;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        int tier = tier(input);
        if (tier == 0) return ItemStack.EMPTY;
        ItemStack out = input.getItem(1, 1).copyWithCount(1);
        out.set(DarkArmor.TIER.get(), tier);
        return out;
    }

    @Override
    public RecipeSerializer<DarkenArmorRecipe> getSerializer() {
        return SERIALIZER;
    }
}
