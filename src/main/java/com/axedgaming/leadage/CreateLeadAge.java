package com.axedgaming.leadage;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(CreateLeadAge.MODID)
public class CreateLeadAge {
    public static final String MODID = "leadage";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CreateLeadAge(IEventBus modEventBus, ModContainer modContainer) {
    }
}
