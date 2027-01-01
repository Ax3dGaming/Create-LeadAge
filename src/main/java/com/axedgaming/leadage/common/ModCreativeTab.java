package com.axedgaming.leadage.common;

import com.axedgaming.leadage.CreateLeadAge;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTab {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateLeadAge.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LEAD_AGE_TAB =
            TABS.register("leadage", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.leadage"))
                    .icon(() -> ModItems.RAW_GALENA.asStack())
                    .displayItems((params, output) -> {
                        /* Items */
                        output.accept(ModItems.RAW_GALENA);
                        output.accept(ModItems.CRUSHED_GALENA);
                        output.accept(ModItems.LEAD_INGOT);
                        output.accept(ModItems.LEAD_NUGGET);
                        output.accept(ModItems.LEAD_SHEET);
                        output.accept(ModItems.LEAD_SALT);
                        output.accept(ModItems.CERUSE);
                        output.accept(ModItems.DIVING_WEIGHT);
                        output.accept(ModItems.INCOMPLETE_LEAD_SOLDIER_HEAD);
                        output.accept(ModBlocks.LEAD_SOLDIER_HEAD);
                        output.accept(ModItems.LEAD_SOLDIER_SPAWN_EGG);

                        /* Tools */
                        output.accept(ModItems.LEAD_PICKAXE);
                        output.accept(ModItems.LEAD_AXE);
                        output.accept(ModItems.LEAD_SHOVEL);
                        output.accept(ModItems.LEAD_SWORD);
                        output.accept(ModItems.LEAD_HOE);

                        /* Blocks */
                        output.accept(ModBlocks.LEAD_GLANCE);
                        output.accept(ModBlocks.LEAD_BLOCK);
                        output.accept(ModBlocks.LEAD_BRICKS);
                        output.accept(ModBlocks.LEAD_BRICK_STAIRS);
                        output.accept(ModBlocks.LEAD_BRICK_SLAB);
                        output.accept(ModBlocks.LEAD_TILES);
                        output.accept(ModBlocks.LEAD_PLATES);
                        output.accept(ModBlocks.LEAD_GLASS);
                        output.accept(ModBlocks.POLISHED_LEAD_GLASS);
                        output.accept(ModBlocks.TILED_LEAD_GLASS);
                        output.accept(ModBlocks.LEAD_BARS);
                        output.accept(ModBlocks.LEAD_LADDER);
                        output.accept(ModBlocks.LEAD_CASING);

                        /* Radio */
                        output.accept(ModBlocks.RADIO);
                        output.accept(ModItems.PORTABLE_RADIO);
                        output.accept(ModBlocks.RADIO_ANALYSER);
                        output.accept(ModBlocks.DIFFUSION_STATION);
                        output.accept(ModItems.TICKET);
                    })
                    .build());

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }
}
