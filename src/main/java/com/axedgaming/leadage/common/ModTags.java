package com.axedgaming.leadage.common;

import com.axedgaming.leadage.CreateLeadAge;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModTags {

    public static class Items {
        public static final TagKey<Item> LEAD = modTag("lead");
        public static final TagKey<Item> LEAD_POISONED = modTag("lead_poisoned");
        public static final TagKey<Item> LEAD_TOOLS = modTag("lead_tools");

        public static final TagKey<Item> DIFFUSION_CLOCK = modTag("diffusion/clock");
        public static final TagKey<Item> DIFFUSION_COMPASS = modTag("diffusion/compass");
        public static final TagKey<Item> DIFFUSION_WEATHER = modTag("diffusion/weather");

        public static final TagKey<Item> ORES_LEAD = commonTag("ores/lead");
        public static final TagKey<Item> RAW_MATERIALS_LEAD = commonTag("raw_materials/lead");
        public static final TagKey<Item> INGOTS_LEAD = commonTag("ingots/lead");
        public static final TagKey<Item> NUGGETS_LEAD = commonTag("nuggets/lead");
        public static final TagKey<Item> PLATES_LEAD = commonTag("plates/lead");
        public static final TagKey<Item> STORAGE_BLOCKS_LEAD = commonTag("storage_blocks/lead");

        private static TagKey<Item> modTag(String path) {
            return TagKey.create(Registries.ITEM, CreateLeadAge.asResource(path));
        }

        private static TagKey<Item> commonTag(String path) {
            return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
        }
    }

    public static class Blocks {
        public static final TagKey<Block> ORES_LEAD = commonTag("ores/lead");
        public static final TagKey<Block> STORAGE_BLOCKS_LEAD = commonTag("storage_blocks/lead");

        private static TagKey<Block> commonTag(String path) {
            return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", path));
        }
    }
}
