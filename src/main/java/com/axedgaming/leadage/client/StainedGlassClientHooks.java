package com.axedgaming.leadage.client;

import com.axedgaming.leadage.client.screen.StainedGlassPatternScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;

public class StainedGlassClientHooks {

    public static void openPatternScreen(InteractionHand hand, String currentPatternId) {
        Minecraft.getInstance().setScreen(new StainedGlassPatternScreen(hand, currentPatternId));
    }
}
