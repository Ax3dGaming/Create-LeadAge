package com.axedgaming.leadage;

import com.axedgaming.leadage.common.ModAttachments;
import com.axedgaming.leadage.common.ModBlockEntities;
import com.axedgaming.leadage.common.ModBlocks;
import com.axedgaming.leadage.common.ModCreativeTab;
import com.axedgaming.leadage.common.ModDataComponents;
import com.axedgaming.leadage.common.ModEffects;
import com.axedgaming.leadage.common.ModEntities;
import com.axedgaming.leadage.common.ModGameRules;
import com.axedgaming.leadage.common.ModItems;
import com.axedgaming.leadage.common.ModRecipes;
import com.axedgaming.leadage.common.ModTags;
import com.axedgaming.leadage.common.network.ModNetworking;
import com.axedgaming.leadage.datagen.ModDatagen;
import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.providers.ProviderType;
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

        ModDataComponents.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModEffects.register(modEventBus);
        ModEntities.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModCreativeTab.register(modEventBus);

        ModGameRules.register();
        ModBlocks.register();
        ModBlockEntities.register();
        ModItems.register();

        registerEnglishLang();
        Config.registerLang();
        REGISTRATE.addDataGenerator(ProviderType.ITEM_TAGS, prov -> prov.addTag(ModTags.Items.LEAD_POISONED));

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.COMMON_SPEC);

        modEventBus.addListener(ModNetworking::register);
        modEventBus.addListener(ModDatagen::gatherData);
    }

    private static void registerEnglishLang() {
        REGISTRATE.addRawLang("itemGroup.leadage", "Create: Lead Age");

        /* Entities */
        REGISTRATE.addRawLang("entity.leadage.lead_soldier", "Lead Soldier");

        /* Effects */
        REGISTRATE.addRawLang("effect.leadage.masking", "Masking");
        REGISTRATE.addRawLang("effect.leadage.saturnism", "Saturnism");

        /* Tooltips */
        REGISTRATE.addRawLang("tooltip.leadage.hint", "§8Hold [§7Shift§8] for Summary");
        REGISTRATE.addRawLang("tooltip.leadage.hint_pressed", "§8Hold [§fShift§8] for Summary");
        REGISTRATE.addRawLang("tooltip.leadage.when_used", "§7When Used");
        REGISTRATE.addRawLang("tooltip.leadage.diving_weight.summary",
                "§2Allows you to turn §aheavier§2\ndepending on how many Diving Weights you hold.\n\n§2The more you hold, the heavier you'll get\nup to§a %1$s §aDiving Weights§2.\n\n§2Use it to sink faster, reduce your jumps\nor gain better control of your movements\nwhile using Diving Leggings.");
        REGISTRATE.addRawLang("tooltip.leadage.diving_weight.when_held", "§7When Held");
        REGISTRATE.addRawLang("tooltip.leadage.diving_weight.effect", "§2Makes you §aheavier§2.");
        REGISTRATE.addRawLang("tooltip.leadage.salt.summary",
                "§2Turns §aGrass into Dirt\n§2and §aFarmland into Coarse Dirt§2\nin a §a%1$s §2blocks radius.\n§2When combined with §aany type of food,\n§2makes it §apoisoned with lead");
        REGISTRATE.addRawLang("tooltip.leadage.ceruse.summary", "§2Usable on you or on someone");
        REGISTRATE.addRawLang("tooltip.leadage.ceruse.used",
                "§aMakes your skin white§2, §ahides your nametag§2,\nand §areduces the distance where mobs\nfollow you to %1$s §ablocks.\n§2For §a%2$s§as");
        REGISTRATE.addRawLang("tooltip.leadage.soldier_head.summary",
                "§aLead Soldiers §2are strong golems\nable to perform multiple tasks.\nWhen given a sword, they'll be able\nto §ahunt nearby animals§2, and\n§awill attack monsters §2when wearing\na §aLeather Tunic§2. They also are\ngreat looking §aTrain Drivers§2.");
        REGISTRATE.addRawLang("tooltip.leadage.soldier_head.place",
                "§7When placed on Block Of Lead\n §2Creates a §aLead Soldier§2.");

        /* Saturnism wake-up messages */
        REGISTRATE.addRawLang("message.leadage.saturnism.none", "§aSaturnism: §20");
        REGISTRATE.addRawLang("message.leadage.saturnism.low", "§aSaturnism: §e%1$s");
        REGISTRATE.addRawLang("message.leadage.saturnism.mid", "§aSaturnism: §6%1$s");
        REGISTRATE.addRawLang("message.leadage.saturnism.high", "§aSaturnism: §c%1$s");
    }

    public static ResourceLocation asResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
