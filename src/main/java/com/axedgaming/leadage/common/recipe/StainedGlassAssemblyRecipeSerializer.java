package com.axedgaming.leadage.common.recipe;

import com.axedgaming.leadage.common.ModItems;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.jetbrains.annotations.Nullable;

public class StainedGlassAssemblyRecipeSerializer implements RecipeSerializer<StainedGlassAssemblyRecipe> {

    @Override
    public StainedGlassAssemblyRecipe fromJson(ResourceLocation id, JsonObject json) {
        JsonArray panesArray = GsonHelper.getAsJsonArray(json, "glass_panes");
        if (panesArray.size() != 2) {
            throw new JsonSyntaxException("stained_glass_assembly recipe requires exactly 2 entries in 'glass_panes'");
        }

        Ingredient glassPane1 = Ingredient.fromJson(panesArray.get(0));
        Ingredient glassPane2 = Ingredient.fromJson(panesArray.get(1));
        boolean sameGlassPane = GsonHelper.getAsBoolean(json, "same_glass_pane", false);

        Ingredient leadCane = json.has("lead_cane")
                ? Ingredient.fromJson(json.get("lead_cane"))
                : Ingredient.of(ModItems.LEAD_CANE.get());

        String patternId = GsonHelper.getAsString(json, "pattern_id", "");

        ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));

        return new StainedGlassAssemblyRecipe(id, glassPane1, glassPane2, sameGlassPane, leadCane, patternId, result);
    }

    @Override
    public @Nullable StainedGlassAssemblyRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
        Ingredient glassPane1 = Ingredient.fromNetwork(buf);
        Ingredient glassPane2 = Ingredient.fromNetwork(buf);
        boolean sameGlassPane = buf.readBoolean();
        Ingredient leadCane = Ingredient.fromNetwork(buf);
        String patternId = buf.readUtf(64);
        ItemStack result = buf.readItem();
        return new StainedGlassAssemblyRecipe(id, glassPane1, glassPane2, sameGlassPane, leadCane, patternId, result);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buf, StainedGlassAssemblyRecipe recipe) {
        recipe.getGlassPane1().toNetwork(buf);
        recipe.getGlassPane2().toNetwork(buf);
        buf.writeBoolean(recipe.isSameGlassPane());
        recipe.getLeadCane().toNetwork(buf);
        buf.writeUtf(recipe.getPatternId(), 64);
        buf.writeItem(recipe.getResultStack());
    }
}
