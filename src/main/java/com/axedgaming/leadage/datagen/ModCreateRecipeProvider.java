package com.axedgaming.leadage.datagen;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.ModBlocks;
import com.axedgaming.leadage.common.ModItems;
import com.axedgaming.leadage.common.ModTags;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.data.recipe.CrushingRecipeGen;
import com.simibubi.create.api.data.recipe.ItemApplicationRecipeGen;
import com.simibubi.create.api.data.recipe.MixingRecipeGen;
import com.simibubi.create.api.data.recipe.PolishingRecipeGen;
import com.simibubi.create.api.data.recipe.PressingRecipeGen;
import com.simibubi.create.api.data.recipe.WashingRecipeGen;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

public class ModCreateRecipeProvider {

    public static void registerAll(
            DataGenerator generator,
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> registries
    ) {
        generator.addProvider(true, new Crushing(output, registries));
        generator.addProvider(true, new Washing(output, registries));
        generator.addProvider(true, new Pressing(output, registries));
        generator.addProvider(true, new Mixing(output, registries));
        generator.addProvider(true, new Polishing(output, registries));
        generator.addProvider(true, new ItemApplication(output, registries));
    }

    public static class Crushing extends CrushingRecipeGen {
        public Crushing(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries, CreateLeadAge.MODID);
        }

        final GeneratedRecipe LEAD_GLANCE = create("lead_glance", b -> b
                .duration(150)
                .require(ModBlocks.LEAD_GLANCE.get())
                .output(ModItems.CRUSHED_GALENA.get(), 2)
                .output(0.5F, ModItems.CRUSHED_GALENA.get(), 1)
                .output(0.3F, AllItems.ZINC_NUGGET.get(), 1)
                .output(0.75F, AllItems.EXP_NUGGET.get(), 1));

        final GeneratedRecipe RAW_GALENA = create("raw_galena", b -> b
                .duration(150)
                .require(ModItems.RAW_GALENA.get())
                .output(ModItems.CRUSHED_GALENA.get(), 1));

        final GeneratedRecipe LEAD_INGOT = create("lead_ingot", b -> b
                .duration(150)
                .require(ModItems.LEAD_INGOT.get())
                .output(ModItems.LEAD_SALT.get(), 1)
                .output(0.1F, ModItems.CERUSE.get(), 1));
    }

    public static class Washing extends WashingRecipeGen {
        public Washing(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries, CreateLeadAge.MODID);
        }

        final GeneratedRecipe CRUSHED_GALENA = create("crushed_galena", b -> b
                .require(ModItems.CRUSHED_GALENA.get())
                .output(ModItems.LEAD_NUGGET.get(), 9)
                .output(AllItems.ZINC_NUGGET.get(), 2)
                .output(0.5F, AllItems.ZINC_NUGGET.get(), 1));
    }

    public static class Pressing extends PressingRecipeGen {
        public Pressing(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries, CreateLeadAge.MODID);
        }

        final GeneratedRecipe LEAD_INGOT = create("lead_ingot", b -> b
                .require(ModItems.LEAD_INGOT.get())
                .output(ModItems.LEAD_SHEET.get(), 1));
    }

    public static class Mixing extends MixingRecipeGen {
        public Mixing(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries, CreateLeadAge.MODID);
        }

        final GeneratedRecipe LEAD_GLASS = create("lead_glass", b -> b
                .requiresHeat(HeatCondition.HEATED)
                .require(ModItems.RAW_GALENA.get())
                .require(Tags.Items.SANDS)
                .require(Tags.Items.SANDS)
                .require(Tags.Items.SANDS)
                .output(ModBlocks.LEAD_GLASS.get(), 3));
    }

    public static class Polishing extends PolishingRecipeGen {
        public Polishing(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries, CreateLeadAge.MODID);
        }

        final GeneratedRecipe LEAD_GLASS = create("lead_glass", b -> b
                .require(ModBlocks.LEAD_GLASS.get())
                .output(ModBlocks.POLISHED_LEAD_GLASS.get(), 1));
    }

    public static class ItemApplication extends ItemApplicationRecipeGen {
        public ItemApplication(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries, CreateLeadAge.MODID);
        }

        final GeneratedRecipe LEAD_CASING = woodCasingTag(
                "lead",
                () -> ModTags.Items.INGOTS_LEAD,
                ModBlocks.LEAD_CASING::get
        );
    }
}
