package io.github.alexlacy.darktorch.compat;

import io.github.alexlacy.darktorch.DarkTorchMod;
import io.github.alexlacy.darktorch.ModBlocks;
import io.github.alexlacy.darktorch.armor.DarkArmor;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import java.util.ArrayList;
import java.util.List;

/**
 * JEI: darkening armor is a custom crafting recipe (it copies the piece, enchantments and trims and all),
 * which JEI can't show by itself, so this lists it as ordinary shaped recipes, one for each vanilla piece.
 * Loaded by JEI only; Dark Torch never touches this class without it.
 */
@JeiPlugin
public final class DarkTorchJei implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return DarkTorchMod.id("jei");
    }

    /** Dark and abyssal pieces are listed apart from the plain ones (and from each other). */
    @Override
    public void registerItemSubtypes(mezz.jei.api.registration.ISubtypeRegistration registration) {
        java.util.Set<net.minecraft.world.item.Item> armor = new java.util.LinkedHashSet<>();
        for (ItemStack stack : DarkArmor.examples()) armor.add(stack.getItem());
        for (var item : armor) registration.registerFromDataComponentTypes(item, DarkArmor.TIER.get());
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var factory = registration.getVanillaRecipeFactory();
        List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
        for (ItemStack out : DarkArmor.examples()) {
            boolean abyssal = DarkArmor.tier(out) == DarkArmor.ABYSSAL;
            CraftingRecipe recipe = factory.createShapedRecipeBuilder(CraftingBookCategory.EQUIPMENT, new SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(out)))
                    .pattern("WWW").pattern("WAW").pattern("WCW")
                    .define('W', Ingredient.of((abyssal ? ModBlocks.ABYSSAL_WOOL : ModBlocks.DARK_WOOL).get()))
                    .define('A', Ingredient.of(out.getItem()))
                    .define('C', Ingredient.of(abyssal ? ModBlocks.ABYSSAL_CORE.get() : ModBlocks.DARK_CORE.get()))
                    .build();
            String piece = BuiltInRegistries.ITEM.getKey(out.getItem()).getPath();
            recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, DarkTorchMod.id("jei/" + (abyssal ? "abyssal_" : "dark_") + piece)), recipe));
        }
        registration.addRecipes(RecipeTypes.CRAFTING, recipes);
    }
}
