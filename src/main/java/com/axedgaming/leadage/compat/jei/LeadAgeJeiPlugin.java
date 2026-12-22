package com.axedgaming.leadage.compat.jei;

import com.axedgaming.leadage.LeadAge;
import com.axedgaming.leadage.common.ModBlocks;
import com.axedgaming.leadage.common.ModRecipes;
import com.axedgaming.leadage.common.recipe.StainedGlassAssemblyRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.List;

@JeiPlugin
public class LeadAgeJeiPlugin implements IModPlugin {

    private static final ResourceLocation PLUGIN_UID = LeadAge.asResource("jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new StainedGlassAssemblyCategory(registration.getJeiHelpers().getGuiHelper())
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (Minecraft.getInstance().level == null) {
            return;
        }

        RecipeManager recipeManager = Minecraft.getInstance().level.getRecipeManager();
        List<StainedGlassAssemblyRecipe> recipes = recipeManager.getAllRecipesFor(
                ModRecipes.STAINED_GLASS_ASSEMBLY_TYPE.get()
        );

        registration.addRecipes(StainedGlassAssemblyCategory.RECIPE_TYPE, recipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(
                new ItemStack(ModBlocks.STAINED_GLASS_TABLE.get()),
                StainedGlassAssemblyCategory.RECIPE_TYPE
        );
    }
}
