package com.axedgaming.leadage.common.items.radio;

import com.axedgaming.leadage.common.utils.RadioChannelHelper;
import net.minecraft.world.item.ItemStack;

public interface IRadioFrequencyItem {

    default int getFrequency(ItemStack stack) {
        return RadioChannelHelper.getFrequency(stack);
    }

    default void setFrequency(ItemStack stack, int frequency) {
        RadioChannelHelper.setFrequency(stack, frequency);
    }

    default boolean canTransmit(ItemStack stack) {
        return false;
    }
}
