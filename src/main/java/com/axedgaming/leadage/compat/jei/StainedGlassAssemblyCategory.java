package com.axedgaming.leadage.compat.jei;

import com.axedgaming.leadage.LeadAge;
import com.axedgaming.leadage.common.ModBlocks;
import com.axedgaming.leadage.common.items.StainedGlassPatternItem;
import com.axedgaming.leadage.common.recipe.StainedGlassAssemblyRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class StainedGlassAssemblyCategory implements IRecipeCategory<StainedGlassAssemblyRecipe> {

    public static final RecipeType<StainedGlassAssemblyRecipe> RECIPE_TYPE =
            RecipeType.create(LeadAge.MOD_ID, "stained_glass_assembly", StainedGlassAssemblyRecipe.class);

    private static final ResourceLocation FURNACE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/container/furnace.png");

    private static final int WIDTH = 156;
    private static final int HEIGHT = 64;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slotDrawable;
    private final IDrawable arrowDrawable;

    public StainedGlassAssemblyCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.STAINED_GLASS_TABLE.get()));
        this.slotDrawable = guiHelper.getSlotDrawable();
        this.arrowDrawable = guiHelper.createDrawable(FURNACE_TEXTURE, 79, 34, 24, 17);
    }

    @Override
    public RecipeType<StainedGlassAssemblyRecipe> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.leadage.stained_glass_assembly");
    }

    @Override
    @SuppressWarnings("removal")
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, StainedGlassAssemblyRecipe recipe, IFocusGroup focuses) {
        // 2x2 diagonal layout on the left:
        // [Glass Pane 1] [Lead Cane 1]
        // [Lead Cane 2 ] [Glass Pane 2]
        builder.addSlot(RecipeIngredientRole.INPUT, 12, 12)
                .addIngredients(recipe.getGlassPane1());
        builder.addSlot(RecipeIngredientRole.INPUT, 34, 12)
                .addIngredients(recipe.getLeadCane());

        builder.addSlot(RecipeIngredientRole.INPUT, 12, 34)
                .addIngredients(recipe.getLeadCane());
        builder.addSlot(RecipeIngredientRole.INPUT, 34, 34)
                .addIngredients(recipe.getGlassPane2());

        // Output stained glass after the arrow
        builder.addSlot(RecipeIngredientRole.OUTPUT, 92, 23)
                .addItemStack(recipe.getResultStack());

        // Optional pattern in the top-right corner (catalyst = not consumed)
        if (recipe.requiresPattern()) {
            builder.addSlot(RecipeIngredientRole.CATALYST, 132, 6)
                    .addItemStack(StainedGlassPatternItem.createStack(recipe.getPatternId()));
        }
    }

    @Override
    public void draw(StainedGlassAssemblyRecipe recipe, IRecipeSlotsView recipeSlotsView,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        // 2x2 ingredient slots
        slotDrawable.draw(graphics, 11, 11);
        slotDrawable.draw(graphics, 33, 11);
        slotDrawable.draw(graphics, 11, 33);
        slotDrawable.draw(graphics, 33, 33);

        // Vanilla furnace arrow
        arrowDrawable.draw(graphics, 59, 23);

        // Output slot
        slotDrawable.draw(graphics, 91, 22);

        // Pattern slot in top-right corner
        slotDrawable.draw(graphics, 131, 5);
    }
}
