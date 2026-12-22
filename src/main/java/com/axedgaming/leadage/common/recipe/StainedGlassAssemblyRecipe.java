package com.axedgaming.leadage.common.recipe;

import com.axedgaming.leadage.common.ModBlocks;
import com.axedgaming.leadage.common.ModRecipes;
import com.axedgaming.leadage.common.items.StainedGlassPatternItem;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Datapack recipe for the Stained Glass Table.
 * - glass_panes: 2 Ingredients (can be same or different colors)
 * - same_glass_pane: optional boolean (true for basic patterns requiring 2 identical panes)
 * - lead_cane: Ingredient (defaults to leadage:lead_cane, 2 required)
 * - pattern_id: optional String (matches NBT "Pattern" on StainedGlassPatternItem; empty = no pattern)
 */
public class StainedGlassAssemblyRecipe implements Recipe<SimpleContainer> {

    private final ResourceLocation id;
    private final Ingredient glassPane1;
    private final Ingredient glassPane2;
    private final boolean sameGlassPane;
    private final Ingredient leadCane;
    private final String patternId;
    private final ItemStack result;

    public StainedGlassAssemblyRecipe(
            ResourceLocation id,
            Ingredient glassPane1,
            Ingredient glassPane2,
            boolean sameGlassPane,
            Ingredient leadCane,
            String patternId,
            ItemStack result
    ) {
        this.id = id;
        this.glassPane1 = glassPane1;
        this.glassPane2 = glassPane2;
        this.sameGlassPane = sameGlassPane;
        this.leadCane = leadCane;
        this.patternId = patternId != null ? patternId : "";
        this.result = result;
    }

    public Ingredient getGlassPane1() {
        return glassPane1;
    }

    public Ingredient getGlassPane2() {
        return glassPane2;
    }

    public boolean isSameGlassPane() {
        return sameGlassPane;
    }

    public Ingredient getLeadCane() {
        return leadCane;
    }

    public String getPatternId() {
        return patternId;
    }

    public boolean requiresPattern() {
        return !patternId.isEmpty();
    }

    @Override
    public boolean matches(SimpleContainer container, Level level) {
        if (container.getContainerSize() < 5) {
            return false;
        }

        // Check pattern slot (slot 4)
        ItemStack patternStack = container.getItem(4);
        if (patternId.isEmpty()) {
            if (!patternStack.isEmpty()) {
                return false;
            }
        } else {
            if (!(patternStack.getItem() instanceof StainedGlassPatternItem)) {
                return false;
            }
            if (!patternId.equals(StainedGlassPatternItem.getPatternId(patternStack))) {
                return false;
            }
        }

        // Split the 4 placed ingredients into lead canes and remaining items (glass panes)
        List<ItemStack> panes = new ArrayList<>(2);
        int caneCount = 0;

        for (int i = 0; i < 4; i++) {
            ItemStack stack = container.getItem(i);
            if (stack.isEmpty()) {
                return false;
            }

            if (leadCane.test(stack) && caneCount < 2) {
                caneCount++;
            } else {
                panes.add(stack);
            }
        }

        if (caneCount != 2 || panes.size() != 2) {
            return false;
        }

        ItemStack a = panes.get(0);
        ItemStack b = panes.get(1);

        if (sameGlassPane && !ItemStack.isSameItem(a, b)) {
            return false;
        }

        return (glassPane1.test(a) && glassPane2.test(b))
                || (glassPane1.test(b) && glassPane2.test(a));
    }

    @Override
    public ItemStack assemble(SimpleContainer container, RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return result.copy();
    }

    public ItemStack getResultStack() {
        return result.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(glassPane1);
        list.add(glassPane2);
        list.add(leadCane);
        list.add(leadCane);
        return list;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.STAINED_GLASS_TABLE.get());
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.STAINED_GLASS_ASSEMBLY_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.STAINED_GLASS_ASSEMBLY_TYPE.get();
    }
}
