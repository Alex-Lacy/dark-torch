package io.github.alexlacy.darktorch;

import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * A shapeless recipe that turns a filled bucket into another filled bucket (dark water, dark lava,
 * brightwater). Written like minecraft:crafting_shapeless, but the input bucket is used up rather than
 * handed back empty, since the result is the bucket: otherwise every craft would make a spare bucket.
 */
public record BucketRecipe(ShapelessRecipe inner) implements CraftingRecipe {
    public static final RecipeSerializer<BucketRecipe> SERIALIZER = new RecipeSerializer<>(
            ShapelessRecipe.MAP_CODEC.xmap(BucketRecipe::new, BucketRecipe::inner),
            ShapelessRecipe.STREAM_CODEC.map(BucketRecipe::new, BucketRecipe::inner));

    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(
            net.minecraft.core.registries.Registries.RECIPE_SERIALIZER, DarkTorchMod.MODID);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BucketRecipe>> HOLDER =
            SERIALIZERS.register("bucket_shapeless", () -> SERIALIZER);

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return NonNullList.withSize(input.size(), ItemStack.EMPTY);
    }

    @Override public boolean matches(CraftingInput input, Level level) { return inner.matches(input, level); }
    @Override public ItemStack assemble(CraftingInput input) { return inner.assemble(input); }
    @Override public boolean isSpecial() { return inner.isSpecial(); }
    @Override public boolean showNotification() { return inner.showNotification(); }
    @Override public String group() { return inner.group(); }
    @Override public CraftingBookCategory category() { return inner.category(); }
    @Override public PlacementInfo placementInfo() { return inner.placementInfo(); }
    @Override public List<RecipeDisplay> display() { return inner.display(); }
    @Override public RecipeSerializer<BucketRecipe> getSerializer() { return SERIALIZER; }
}
