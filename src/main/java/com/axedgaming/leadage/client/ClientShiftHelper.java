package com.axedgaming.leadage.client;

import net.minecraft.client.gui.screens.Screen;

public final class ClientShiftHelper {

    public static boolean hasShiftDown() {
        return Screen.hasShiftDown();
    }

    private ClientShiftHelper() {}
}
