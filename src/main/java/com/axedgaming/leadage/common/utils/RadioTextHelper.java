package com.axedgaming.leadage.common.utils;

import net.minecraft.network.chat.Component;

import java.util.Locale;

public final class RadioTextHelper {

    private RadioTextHelper() {}

    public static Component formatRadioMessage(int frequency, String senderName, String message) {
        return Component.literal(RadioChannelHelper.formatFrequencyBracket(frequency) + " : <" + senderName + "> - " + message);
    }

    public static String normalizeForComparison(String text) {
        if (text == null) {
            return "";
        }
        return text.trim().toLowerCase(Locale.ROOT);
    }
}
