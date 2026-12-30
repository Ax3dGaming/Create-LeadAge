package com.axedgaming.leadage;

import com.axedgaming.leadage.common.ModBlocks;
import com.axedgaming.leadage.common.ModCreativeTab;
import com.axedgaming.leadage.common.ModItems;
import com.axedgaming.leadage.datagen.ModDatagen;
import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(CreateLeadAge.MODID)
public class CreateLeadAge {
    public static final String MODID = "leadage";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MODID)
            .defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    public CreateLeadAge(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);

        ModCreativeTab.register(modEventBus);
        ModBlocks.register();
        ModItems.register();

        REGISTRATE.addRawLang("itemGroup.leadage", "Create: Lead Age");
        Config.registerLang();

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.COMMON_SPEC);

        modEventBus.addListener(ModDatagen::gatherData);
    }

    public static ResourceLocation asResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
