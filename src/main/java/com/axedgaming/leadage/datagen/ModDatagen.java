package com.axedgaming.leadage.datagen;

import com.axedgaming.leadage.CreateLeadAge;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

public class ModDatagen {

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        if (event.includeClient()) {
            generator.addProvider(true, new ModFrenchLangProvider(output));
        }

        if (event.includeServer()) {
            generator.addProvider(true, new ModRecipeProvider(output, lookupProvider));
            ModCreateRecipeProvider.registerAll(generator, output, lookupProvider);
            generator.addProvider(true, new ModWorldGenProvider(output, lookupProvider));
        }

        CreateLeadAge.LOGGER.info("Registered Lead Age datagen providers.");
    }
}
