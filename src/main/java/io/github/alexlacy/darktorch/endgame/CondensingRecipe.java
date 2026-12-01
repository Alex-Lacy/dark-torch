package io.github.alexlacy.darktorch.endgame;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.alexlacy.darktorch.DarkTorchMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/**
 * An Essence Condenser recipe (data/&lt;namespace&gt;/recipe/*.json, type darktorch:condensing): a set of
 * ingredients, each fed in as one stack of at least its count, in any order, and what comes out once all are in.
 * <pre>
 * {"type": "darktorch:condensing",
 *  "ingredients": [{"ingredient": "darktorch:world_essence", "count": 64}, ...],
 *  "result": {"id": "darktorch:universal_essence"}}
 * </pre>
 */
public record CondensingRecipe(List<Part> ingredients, ItemStackTemplate result) implements Recipe<CondensingRecipe.Input> {
    /** One ingredient and how many of it go in at once. */
    public record Part(Ingredient ingredient, int count) {
        public static final Codec<Part> CODEC = RecordCodecBuilder.create(i -> i.group(
                Ingredient.CODEC.fieldOf("ingredient").forGetter(Part::ingredient),
                Codec.intRange(1, 9999).optionalFieldOf("count", 1).forGetter(Part::count)).apply(i, Part::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Part> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, Part::ingredient, ByteBufCodecs.VAR_INT, Part::count, Part::new);
    }

    /** What has been fed in so far. */
    public record Input(List<ItemStack> fed) implements RecipeInput {
        @Override public ItemStack getItem(int i) { return fed.get(i); }
        @Override public int size() { return fed.size(); }
    }

    public static final MapCodec<CondensingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Part.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(CondensingRecipe::ingredients),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(CondensingRecipe::result)).apply(i, CondensingRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, CondensingRecipe> STREAM_CODEC = StreamCodec.composite(
            Part.STREAM_CODEC.apply(ByteBufCodecs.list()), CondensingRecipe::ingredients, ItemStackTemplate.STREAM_CODEC, CondensingRecipe::result,
            CondensingRecipe::new);

    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, DarkTorchMod.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, DarkTorchMod.MODID);
    public static final DeferredRegister<RecipeBookCategory> BOOK = DeferredRegister.create(Registries.RECIPE_BOOK_CATEGORY, DarkTorchMod.MODID);
    public static final DeferredHolder<RecipeType<?>, RecipeType<CondensingRecipe>> TYPE = TYPES.register("condensing",
            () -> RecipeType.simple(DarkTorchMod.id("condensing")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CondensingRecipe>> SERIALIZER = SERIALIZERS.register("condensing",
            () -> new RecipeSerializer<>(CODEC, STREAM_CODEC));
    public static final DeferredHolder<RecipeBookCategory, RecipeBookCategory> CATEGORY = BOOK.register("condensing", RecipeBookCategory::new);

    /** The recipes the server sent this client (for JEI), sorted by id. */
    public static volatile List<CondensingRecipe> received = List.of();

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        SERIALIZERS.register(modBus);
        BOOK.register(modBus);
    }

    /** True when every ingredient is among what was fed, each in a stack of at least its count. */
    @Override
    public boolean matches(Input input, Level level) {
        for (Part p : ingredients) {
            boolean found = false;
            for (ItemStack s : input.fed()) if (p.ingredient().test(s) && s.getCount() >= p.count()) { found = true; break; }
            if (!found) return false;
        }
        return true;
    }

    @Override public ItemStack assemble(Input input) { return result.create(); }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean showNotification() { return false; }
    @Override public String group() { return ""; }
    @Override public RecipeSerializer<CondensingRecipe> getSerializer() { return SERIALIZER.get(); }
    @Override public RecipeType<CondensingRecipe> getType() { return TYPE.get(); }
    @Override public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }
    @Override public RecipeBookCategory recipeBookCategory() { return CATEGORY.get(); }
}
