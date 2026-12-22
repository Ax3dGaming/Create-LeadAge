package com.axedgaming.leadage.client;

import com.axedgaming.leadage.client.screen.RadioFrequencyScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;

public class RadioClientHooks {

    public static void openItemFrequencyScreen(InteractionHand hand, int currentFrequency) {
        Minecraft.getInstance().setScreen(new RadioFrequencyScreen(hand, currentFrequency));
    }

    public static void openBlockFrequencyScreen(BlockPos pos, int currentFrequency){
        Minecraft.getInstance().setScreen(new RadioFrequencyScreen(pos, currentFrequency));
    }

    public static void openAnalyserFrequencyScreen(BlockPos pos, int currentFrequency, boolean allFormatting, boolean allContent) {
        Minecraft.getInstance().setScreen(new RadioFrequencyScreen(pos, currentFrequency, allFormatting, allContent));
    }
}