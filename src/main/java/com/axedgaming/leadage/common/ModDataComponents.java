package com.axedgaming.leadage.common;

import com.axedgaming.leadage.CreateLeadAge;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {

    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CreateLeadAge.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> LEAD_POISONED =
            DATA_COMPONENTS.registerComponentType("lead_poisoned", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> RADIO_FREQUENCY =
            DATA_COMPONENTS.registerComponentType("radio_frequency", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> TICKET_MESSAGE =
            DATA_COMPONENTS.registerComponentType("ticket_message", builder -> builder
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8));

    public static void register(IEventBus bus) {
        DATA_COMPONENTS.register(bus);
    }
}
