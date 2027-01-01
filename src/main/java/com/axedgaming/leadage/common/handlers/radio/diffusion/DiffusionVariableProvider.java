package com.axedgaming.leadage.common.handlers.radio.diffusion;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Defines a group of diffusion variables unlocked by an item tag.
 * Other mods can register their own providers via {@link DiffusionVariableRegistry#register(DiffusionVariableProvider)}
 * or add items to existing tags via datapacks.
 */
public record DiffusionVariableProvider(
        ResourceLocation id,
        TagKey<Item> itemTag,
        String displayNameKey,
        List<DiffusionVariable> variables
) {

    public boolean matches(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(itemTag);
    }
}
