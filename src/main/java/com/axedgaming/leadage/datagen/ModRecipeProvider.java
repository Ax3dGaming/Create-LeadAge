package com.axedgaming.leadage.datagen;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.ModBlocks;
import com.axedgaming.leadage.common.ModItems;
import com.axedgaming.leadage.common.recipe.SaltInfusionRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        /* Crafting */
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.LEAD_BLOCK.get())
                .pattern("III")
                .pattern("III")
                .pattern("III")
                .define('I', ModItems.LEAD_INGOT.get())
                .unlockedBy("has_lead_ingot", has(ModItems.LEAD_INGOT.get()))
                .save(output, CreateLeadAge.asResource("crafting/lead_block"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.LEAD_INGOT.get(), 9)
                .requires(ModBlocks.LEAD_BLOCK.get())
                .unlockedBy("has_lead_block", has(ModBlocks.LEAD_BLOCK.get()))
                .save(output, CreateLeadAge.asResource("crafting/lead_ingot_from_lead_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LEAD_INGOT.get())
                .pattern("NNN")
                .pattern("NNN")
                .pattern("NNN")
                .define('N', ModItems.LEAD_NUGGET.get())
                .unlockedBy("has_lead_nugget", has(ModItems.LEAD_NUGGET.get()))
                .save(output, CreateLeadAge.asResource("crafting/lead_ingot_from_nuggets"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.LEAD_NUGGET.get(), 9)
                .requires(ModItems.LEAD_INGOT.get())
                .unlockedBy("has_lead_ingot", has(ModItems.LEAD_INGOT.get()))
                .save(output, CreateLeadAge.asResource("crafting/lead_nugget"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.LEAD_PLATES.get())
                .pattern("SS")
                .pattern("SS")
                .define('S', ModItems.LEAD_SHEET.get())
                .unlockedBy("has_lead_sheet", has(ModItems.LEAD_SHEET.get()))
                .save(output, CreateLeadAge.asResource("crafting/lead_plates"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.LEAD_BRICK_STAIRS.get(), 4)
                .pattern("B  ")
                .pattern("BB ")
                .pattern("BBB")
                .define('B', ModBlocks.LEAD_BRICKS.get())
                .unlockedBy("has_lead_bricks", has(ModBlocks.LEAD_BRICKS.get()))
                .save(output, CreateLeadAge.asResource("crafting/lead_brick_stairs"));

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.LEAD_BRICK_SLAB.get(), 6)
                .pattern("BBB")
                .define('B', ModBlocks.LEAD_BRICKS.get())
                .unlockedBy("has_lead_bricks", has(ModBlocks.LEAD_BRICKS.get()))
                .save(output, CreateLeadAge.asResource("crafting/lead_brick_slab"));

        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.LEAD_BARS.get(), 16)
                .pattern("III")
                .pattern("III")
                .define('I', ModItems.LEAD_INGOT.get())
                .unlockedBy("has_lead_ingot", has(ModItems.LEAD_INGOT.get()))
                .save(output, CreateLeadAge.asResource("crafting/lead_bars"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DIVING_WEIGHT.get(), 2)
                .pattern("NNN")
                .pattern("NNN")
                .define('N', ModItems.LEAD_NUGGET.get())
                .unlockedBy("has_lead_nugget", has(ModItems.LEAD_NUGGET.get()))
                .save(output, CreateLeadAge.asResource("crafting/diving_weight"));

        /* Lead Tools */
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.LEAD_PICKAXE.get())
                .pattern("III")
                .pattern(" S ")
                .pattern(" S ")
                .define('I', ModItems.LEAD_INGOT.get())
                .define('S', Items.STICK)
                .unlockedBy("has_lead_ingot", has(ModItems.LEAD_INGOT.get()))
                .save(output, CreateLeadAge.asResource("crafting/lead_pickaxe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.LEAD_AXE.get())
                .pattern("II")
                .pattern("IS")
                .pattern(" S")
                .define('I', ModItems.LEAD_INGOT.get())
                .define('S', Items.STICK)
                .unlockedBy("has_lead_ingot", has(ModItems.LEAD_INGOT.get()))
                .save(output, CreateLeadAge.asResource("crafting/lead_axe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.LEAD_SHOVEL.get())
                .pattern("I")
                .pattern("S")
                .pattern("S")
                .define('I', ModItems.LEAD_INGOT.get())
                .define('S', Items.STICK)
                .unlockedBy("has_lead_ingot", has(ModItems.LEAD_INGOT.get()))
                .save(output, CreateLeadAge.asResource("crafting/lead_shovel"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.LEAD_SWORD.get())
                .pattern("I")
                .pattern("I")
                .pattern("S")
                .define('I', ModItems.LEAD_INGOT.get())
                .define('S', Items.STICK)
                .unlockedBy("has_lead_ingot", has(ModItems.LEAD_INGOT.get()))
                .save(output, CreateLeadAge.asResource("crafting/lead_sword"));

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.LEAD_HOE.get())
                .pattern("II")
                .pattern(" S")
                .pattern(" S")
                .define('I', ModItems.LEAD_INGOT.get())
                .define('S', Items.STICK)
                .unlockedBy("has_lead_ingot", has(ModItems.LEAD_INGOT.get()))
                .save(output, CreateLeadAge.asResource("crafting/lead_hoe"));

        /* Special Recipe: Salt Infusion */
        SpecialRecipeBuilder.special(SaltInfusionRecipe::new)
                .save(output, CreateLeadAge.asResource("salt_infusion"));

        /* Smelting & Blasting */
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModItems.RAW_GALENA.get()),
                        RecipeCategory.MISC,
                        ModItems.LEAD_INGOT.get(),
                        0.7F,
                        200
                )
                .unlockedBy("has_raw_galena", has(ModItems.RAW_GALENA.get()))
                .save(output, CreateLeadAge.asResource("smelting/lead_ingot_from_smelting_raw_galena"));

        SimpleCookingRecipeBuilder.blasting(
                        Ingredient.of(ModItems.RAW_GALENA.get()),
                        RecipeCategory.MISC,
                        ModItems.LEAD_INGOT.get(),
                        0.7F,
                        100
                )
                .unlockedBy("has_raw_galena", has(ModItems.RAW_GALENA.get()))
                .save(output, CreateLeadAge.asResource("blasting/lead_ingot_from_blasting_raw_galena"));

        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModItems.CRUSHED_GALENA.get()),
                        RecipeCategory.MISC,
                        ModItems.LEAD_INGOT.get(),
                        0.7F,
                        200
                )
                .unlockedBy("has_crushed_galena", has(ModItems.CRUSHED_GALENA.get()))
                .save(output, CreateLeadAge.asResource("smelting/lead_ingot_from_smelting_crushed_galena"));

        SimpleCookingRecipeBuilder.blasting(
                        Ingredient.of(ModItems.CRUSHED_GALENA.get()),
                        RecipeCategory.MISC,
                        ModItems.LEAD_INGOT.get(),
                        0.7F,
                        100
                )
                .unlockedBy("has_crushed_galena", has(ModItems.CRUSHED_GALENA.get()))
                .save(output, CreateLeadAge.asResource("blasting/lead_ingot_from_blasting_crushed_galena"));

        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModItems.LEAD_SALT.get()),
                        RecipeCategory.MISC,
                        ModItems.LEAD_INGOT.get(),
                        0.7F,
                        200
                )
                .unlockedBy("has_lead_salt", has(ModItems.LEAD_SALT.get()))
                .save(output, CreateLeadAge.asResource("smelting/lead_ingot_from_smelting_lead_salt"));

        SimpleCookingRecipeBuilder.blasting(
                        Ingredient.of(ModItems.LEAD_SALT.get()),
                        RecipeCategory.MISC,
                        ModItems.LEAD_INGOT.get(),
                        0.7F,
                        100
                )
                .unlockedBy("has_lead_salt", has(ModItems.LEAD_SALT.get()))
                .save(output, CreateLeadAge.asResource("blasting/lead_ingot_from_blasting_lead_salt"));

        /* Stonecutting */
        SingleItemRecipeBuilder.stonecutting(
                        Ingredient.of(ModItems.LEAD_SHEET.get()),
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.LEAD_BRICKS.get(),
                        2
                )
                .unlockedBy("has_lead_sheet", has(ModItems.LEAD_SHEET.get()))
                .save(output, CreateLeadAge.asResource("stonecutting/cutting_lead_sheet_for_bricks"));

        SingleItemRecipeBuilder.stonecutting(
                        Ingredient.of(ModItems.LEAD_SHEET.get()),
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.LEAD_TILES.get(),
                        2
                )
                .unlockedBy("has_lead_sheet", has(ModItems.LEAD_SHEET.get()))
                .save(output, CreateLeadAge.asResource("stonecutting/cutting_lead_sheet_for_tiles"));

        SingleItemRecipeBuilder.stonecutting(
                        Ingredient.of(ModBlocks.LEAD_BRICKS.get()),
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.LEAD_BRICK_STAIRS.get(),
                        1
                )
                .unlockedBy("has_lead_bricks", has(ModBlocks.LEAD_BRICKS.get()))
                .save(output, CreateLeadAge.asResource("stonecutting/cutting_lead_bricks_for_stairs"));

        SingleItemRecipeBuilder.stonecutting(
                        Ingredient.of(ModBlocks.LEAD_BRICKS.get()),
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.LEAD_BRICK_SLAB.get(),
                        2
                )
                .unlockedBy("has_lead_bricks", has(ModBlocks.LEAD_BRICKS.get()))
                .save(output, CreateLeadAge.asResource("stonecutting/cutting_lead_bricks_for_slab"));

        SingleItemRecipeBuilder.stonecutting(
                        Ingredient.of(ModBlocks.LEAD_GLASS.get()),
                        RecipeCategory.BUILDING_BLOCKS,
                        ModBlocks.TILED_LEAD_GLASS.get(),
                        1
                )
                .unlockedBy("has_lead_glass", has(ModBlocks.LEAD_GLASS.get()))
                .save(output, CreateLeadAge.asResource("stonecutting/cutting_lead_glass"));

        SingleItemRecipeBuilder.stonecutting(
                        Ingredient.of(ModItems.LEAD_INGOT.get()),
                        RecipeCategory.DECORATIONS,
                        ModBlocks.LEAD_LADDER.get(),
                        2
                )
                .unlockedBy("has_lead_ingot", has(ModItems.LEAD_INGOT.get()))
                .save(output, CreateLeadAge.asResource("stonecutting/lead_ladder_from_lead_ingot"));
    }
}
