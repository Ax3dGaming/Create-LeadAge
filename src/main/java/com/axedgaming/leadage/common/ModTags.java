package com.axedgaming.leadage.common;

import com.axedgaming.leadage.LeadAge;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {
    public static class Items {
        public static final TagKey<Item> LEAD =
                TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(LeadAge.MOD_ID, "lead"));

        public static final TagKey<Item> LEAD_POISONED =
                TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(LeadAge.MOD_ID, "lead_poisoned"));

        public static final TagKey<Item> LEAD_TOOLS =
                TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(LeadAge.MOD_ID, "lead_tools"));

        public static final TagKey<Item> DIFFUSION_CLOCK =
                TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(LeadAge.MOD_ID, "diffusion/clock"));

        public static final TagKey<Item> DIFFUSION_COMPASS =
                TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(LeadAge.MOD_ID, "diffusion/compass"));

        public static final TagKey<Item> DIFFUSION_WEATHER =
                TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(LeadAge.MOD_ID, "diffusion/weather"));
    }
}