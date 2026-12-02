package io.github.alexlacy.darktorch.compat;

import io.github.alexlacy.darktorch.DarkTorchMod;
import io.github.alexlacy.darktorch.ModBlocks;
import io.github.alexlacy.darktorch.armor.DarkArmor;
import io.github.alexlacy.darktorch.armor.DarkArmorItems;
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

    @Override
    public void registerCategories(mezz.jei.api.registration.IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new CondensingCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipeCatalysts(mezz.jei.api.registration.IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(CondensingCategory.TYPE, io.github.alexlacy.darktorch.endgame.Endgame.ESSENCE_CONDENSER.get());
    }

    /** The condenser recipes the server sent (or, in single player before they arrive, the integrated server's own). */
    private static List<io.github.alexlacy.darktorch.endgame.CondensingRecipe> condensing() {
        var got = io.github.alexlacy.darktorch.endgame.CondensingRecipe.received;
        if (!got.isEmpty()) return got;
        var server = net.minecraft.client.Minecraft.getInstance().getSingleplayerServer();
        if (server == null) return got;
        List<io.github.alexlacy.darktorch.endgame.CondensingRecipe> out = new ArrayList<>();
        server.getRecipeManager().recipeMap().byType(io.github.alexlacy.darktorch.endgame.CondensingRecipe.TYPE.get()).forEach(h -> out.add(h.value()));
        return out;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(CondensingCategory.TYPE, condensing());
        var factory = registration.getVanillaRecipeFactory();
        List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
        for (ItemStack out : DarkArmor.examples()) {
            boolean abyssal = DarkArmor.tier(out) == DarkArmor.ABYSSAL;
            var base = ((io.github.alexlacy.darktorch.armor.DarkArmorItem) out.getItem()).vanilla();
            CraftingRecipe recipe = factory.createShapedRecipeBuilder(CraftingBookCategory.EQUIPMENT, new SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(out)))
                    .pattern("WWW").pattern("WAW").pattern("WCW")
                    .define('W', Ingredient.of((abyssal ? ModBlocks.ABYSSAL_WOOL : ModBlocks.DARK_WOOL).get()))
                    .define('A', abyssal ? Ingredient.of(base, DarkArmorItems.of(base, DarkArmor.DARK)) : Ingredient.of(base))
                    .define('C', Ingredient.of(abyssal ? ModBlocks.ABYSSAL_CORE.get() : ModBlocks.DARK_CORE.get()))
                    .build();
            String piece = BuiltInRegistries.ITEM.getKey(out.getItem()).getPath();
            recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, DarkTorchMod.id("jei/" + piece)), recipe));
        }
        // Bucket recipes are their own type (so the input bucket isn't handed back): show them as the plain
        // shapeless recipe they wrap. Read from the integrated server, as for the condenser.
        var server = net.minecraft.client.Minecraft.getInstance().getSingleplayerServer();
        if (server != null) {
            int n = 0;
            for (var h : server.getRecipeManager().recipeMap().byType(net.minecraft.world.item.crafting.RecipeType.CRAFTING)) {
                if (h.value() instanceof io.github.alexlacy.darktorch.BucketRecipe b) {
                    recipes.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, DarkTorchMod.id("jei/bucket_" + n++)), b.inner()));
                }
            }
        }
        registration.addRecipes(RecipeTypes.CRAFTING, recipes);
    }
}
