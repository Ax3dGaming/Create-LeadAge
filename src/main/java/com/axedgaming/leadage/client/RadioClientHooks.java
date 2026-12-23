package com.axedgaming.leadage.client;

import com.axedgaming.leadage.client.screen.RadioFrequencyScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public class RadioClientHooks {

    public static void openItemFrequencyScreen(InteractionHand hand, int currentFrequency, ItemStack displayItem) {
        Minecraft.getInstance().setScreen(new RadioFrequencyScreen(hand, currentFrequency, displayItem));
    }

    public static void openBlockFrequencyScreen(BlockPos pos, int currentFrequency, ItemStack displayItem) {
        Minecraft.getInstance().setScreen(new RadioFrequencyScreen(pos, currentFrequency, displayItem));
    }

    public static void openAnalyserFrequencyScreen(BlockPos pos, int currentFrequency, boolean allFormatting, boolean allContent, ItemStack displayItem) {
        Minecraft.getInstance().setScreen(new RadioFrequencyScreen(pos, currentFrequency, allFormatting, allContent, displayItem));
    }
}
