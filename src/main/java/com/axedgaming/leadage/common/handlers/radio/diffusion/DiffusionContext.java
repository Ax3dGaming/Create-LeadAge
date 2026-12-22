package com.axedgaming.leadage.common.handlers.radio.diffusion;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public record DiffusionContext(Level level, BlockPos pos, ItemStack stack) {
}
