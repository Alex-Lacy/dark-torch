package io.github.alexlacy.darktorch.compat;

import io.github.alexlacy.darktorch.DarkTorchMod;
import io.github.alexlacy.darktorch.endgame.CondensingRecipe;
import io.github.alexlacy.darktorch.endgame.Endgame;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI's Essence Condenser tab: the ingredients in a row (each as the stack it takes at once), an arrow, the result. */
final class CondensingCategory extends AbstractRecipeCategory<CondensingRecipe> {
    static final IRecipeType<CondensingRecipe> TYPE = IRecipeType.create(DarkTorchMod.id("condensing"), CondensingRecipe.class);
    private static final int SLOT = 18, ARROW_GAP = 6;

    private final IDrawableStatic arrow;

    CondensingCategory(IGuiHelper gui) {
        super(TYPE, Component.translatable("block.darktorch.essence_condenser"), gui.createDrawableItemLike(Endgame.ESSENCE_CONDENSER.get()),
                6 * SLOT + ARROW_GAP + 24 + ARROW_GAP + SLOT + 4, SLOT + 4);
        this.arrow = gui.getRecipeArrow();
    }

    private static int arrowX(CondensingRecipe r) {
        return r.ingredients().size() * SLOT + ARROW_GAP;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CondensingRecipe recipe, IFocusGroup focuses) {
        int x = 1;
        for (CondensingRecipe.Part p : recipe.ingredients()) {
            var slot = builder.addInputSlot(x, 3).setStandardSlotBackground();
            p.ingredient().items().forEach(h -> slot.add(new ItemStack(h, p.count())));
            x += SLOT;
        }
        builder.addOutputSlot(arrowX(recipe) + 24 + ARROW_GAP, 3).setOutputSlotBackground().add(recipe.result().create());
    }

    @Override
    public void draw(CondensingRecipe recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, arrowX(recipe), 4);
    }
}
