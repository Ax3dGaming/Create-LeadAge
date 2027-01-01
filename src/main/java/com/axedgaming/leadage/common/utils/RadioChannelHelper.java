package com.axedgaming.leadage.common.utils;

import com.axedgaming.leadage.common.ModDataComponents;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public final class RadioChannelHelper {

    private RadioChannelHelper() {}

    public static int getFrequency(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return RadioConstants.DEFAULT_FREQUENCY;
        }
        Integer freq = stack.get(ModDataComponents.RADIO_FREQUENCY.get());
        if (freq == null) {
            return RadioConstants.DEFAULT_FREQUENCY;
        }
        return RadioConstants.clampFrequency(freq);
    }

    public static void setFrequency(ItemStack stack, int frequency) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        stack.set(ModDataComponents.RADIO_FREQUENCY.get(), RadioConstants.clampFrequency(frequency));
    }

    public static String formatFrequency(int frequency) {
        return String.format(Locale.ROOT, "%.1f MHz", frequency / 10.0D);
    }

    public static String formatFrequencyBracket(int frequency) {
        return "[" + formatFrequency(frequency) + "]";
    }
}
