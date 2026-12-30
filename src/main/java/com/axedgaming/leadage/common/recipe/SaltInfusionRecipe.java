package com.axedgaming.leadage.common.recipe;

import com.axedgaming.leadage.common.ModDataComponents;
import com.axedgaming.leadage.common.ModRecipes;
import com.axedgaming.leadage.common.items.SaltItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class SaltInfusionRecipe extends CustomRecipe {

    public SaltInfusionRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        int saltCount = 0;
        int foodCount = 0;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) continue;

            if (stack.getItem() instanceof SaltItem) {
                saltCount++;
            } else if (stack.has(DataComponents.FOOD)) {
                foodCount++;
            } else {
                return false;
            }
        }

        return saltCount == 1 && foodCount == 1;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack food = ItemStack.EMPTY;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty() && stack.has(DataComponents.FOOD)) {
                food = stack;
                break;
            }
        }

        if (food.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack result = food.copyWithCount(1);
        result.set(ModDataComponents.LEAD_POISONED, true);
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.SALT_INFUSION_SERIALIZER.get();
    }
}
