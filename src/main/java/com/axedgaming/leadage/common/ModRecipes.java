package com.axedgaming.leadage.common;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.recipe.SaltInfusionRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipes {

    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, CreateLeadAge.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SaltInfusionRecipe>> SALT_INFUSION_SERIALIZER =
            SERIALIZERS.register("salt_infusion", () -> new SimpleCraftingRecipeSerializer<>(SaltInfusionRecipe::new));

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
    }
}
